package com.replayexchange.matchingengine.service;

import com.replayexchange.common.codec.ExecutionInstructions;
import com.replayexchange.common.codec.OrderCommandCodec;
import com.replayexchange.common.repository.sharedmemory.SharedClockView;
import com.replayexchange.common.repository.sharedmemory.SharedInstrumentTable;
import com.replayexchange.matchingengine.config.EngineConfiguration;
import com.replayexchange.matchingengine.model.BookOrderPosition;
import com.replayexchange.matchingengine.model.OrderBook;
import com.replayexchange.matchingengine.model.OrderRecord;
import com.replayexchange.matchingengine.model.PriceLadder;
import com.replayexchange.matchingengine.model.PriceLevel;
import com.replayexchange.matchingengine.model.PriceLevelPool;
import com.replayexchange.matchingengine.model.StopTriggerHeap;
import com.replayexchange.matchingengine.repository.ActiveOrderPool;
import com.replayexchange.matchingengine.repository.OrderHistoryRepository;
import com.replayexchange.matchingengine.service.publication.EventSink;
import com.replayexchange.matchingengine.service.workflow.OrderLifecycleBehavior;
import com.replayexchange.matchingengine.service.workflow.OrderProcessingContext;
import com.replayexchange.matchingengine.service.workflow.OrderValidator;
import com.replayexchange.matchingengine.service.workflow.OrderWorkflow;
import com.replayexchange.matchingengine.service.workflow.OrderWorkflowCompiler;
import java.util.List;
import org.agrona.DirectBuffer;

/**
 * Owns book mutation, pooled storage and canonical accounting on one engine thread.
 *
 * <p>Execution flow: validate without mutation; reserve identity and acknowledge; execute the
 * compiled behaviors; publish fills and residual state; then activate stops and notify
 * book-sensitive behaviors. New TIF policy belongs in OrderLifecycleBehavior implementations.
 *
 * <p>Contexts, queues and rejection records are reused. Extensions must not retain contexts or
 * mutate intrusive links directly. Kernel operations update depth, history and accounting together.
 */
public final class OrderMatchingService {
  /** Optional audit observer; null keeps ordinary matching allocation-free. */
  public ExchangeInspectionService inspection;

  public final SharedInstrumentTable instruments;
  public final SharedClockView clock;
  public final EngineConfiguration configuration;
  public final OrderHistoryRepository ledger;
  private final ActiveOrderPool orderPool;
  private PriceLevelPool priceLevelPool;
  private final EventSink eventSink;
  private final OrderWorkflow[] pipelines;
  private final OrderValidator[] fallbackValidators;
  private final OrderBook[] books = new OrderBook[50];
  private final OrderProcessingContext commandContext = new OrderProcessingContext(),
      triggerContext = new OrderProcessingContext(),
      lifecycleContext = new OrderProcessingContext();
  private final OrderRecord rejection = new OrderRecord();
  private final OrderRecord pricingPreview = new OrderRecord();
  private final BookOrderPosition[] triggerQueue;
  private final BookOrderPosition[] preflightQueue;
  private final long[] preflightLeaves;
  private final BookOrderPosition[] bookChangeSlots;
  private int triggerRead, triggerWrite;
  private final int liveCapacity;
  private BookOrderPosition firstLive;
  private long priority, tradeId, rejectedId;
  private boolean isRunning, isEnded;

  /**
   * Preallocate active slots and history; compile supplied extensions before any order is accepted.
   *
   * @param instruments published definitions
   * @param clock simulation clock
   * @param configuration startup facts
   * @param validators discovered checks
   * @param behaviors discovered workflows
   * @param eventSink output port
   * @param liveCapacity simultaneous orders
   * @param historyCapacity accepted order identities per run
   */
  public OrderMatchingService(
      SharedInstrumentTable instruments,
      SharedClockView clock,
      EngineConfiguration configuration,
      List<OrderValidator> validators,
      List<OrderLifecycleBehavior> behaviors,
      EventSink eventSink,
      int liveCapacity,
      int historyCapacity) {
    this.instruments = instruments;
    this.clock = clock;
    this.configuration = configuration;
    this.eventSink = eventSink;
    this.liveCapacity = liveCapacity;
    orderPool = new ActiveOrderPool(liveCapacity);
    ledger = new OrderHistoryRepository(historyCapacity, historyCapacity * 4);
    triggerQueue = new BookOrderPosition[liveCapacity];
    preflightQueue = new BookOrderPosition[liveCapacity];
    preflightLeaves = new long[liveCapacity];
    bookChangeSlots = new BookOrderPosition[liveCapacity];
    pipelines = new OrderWorkflowCompiler().compile(configuration, validators, behaviors);
    fallbackValidators =
        validators.stream()
            .sorted(java.util.Comparator.comparing(OrderValidator::gate))
            .toArray(OrderValidator[]::new);
  }

  /**
   * Allocate instrument ladders at START and publish initial empty depth.
   *
   * @throws IllegalStateException an earlier run has not been reset
   */
  public void start() {
    if (isRunning || isEnded)
      throw new IllegalStateException("RESET required before another START");
    priceLevelPool = new PriceLevelPool(liveCapacity);
    for (int index = 0; index < instruments.count(); index++) {
      long tick = instruments.tickSize(index), reference = instruments.referenceClose(index);
      long lower = instruments.envelopeLower(index), upper = instruments.envelopeUpper(index);
      books[index] =
          new OrderBook(
              lower,
              upper,
              tick,
              instruments.lotSize(index),
              reference,
              liveCapacity,
              priceLevelPool);
      eventSink.depth(index, books[index], clock.simTimeMs());
    }
    isRunning = true;
  }

  /**
   * Read an initialized book.
   *
   * @param index table slot
   * @return book or null
   */
  public OrderBook book(int index) {
    return index >= 0 && index < 50 ? books[index] : null;
  }

  /**
   * Read exchange admission state.
   *
   * @return true only during continuous execution
   */
  public boolean isTrading() {
    return isRunning && !isEnded && !clock.isFrozen();
  }

  /**
   * Read end-of-day lifecycle state.
   *
   * @return ended
   */
  public boolean isEnded() {
    return isEnded;
  }

  /**
   * Process one binary command through common gates and its compiled composition.
   *
   * @param buffer command bytes
   * @param offset record start
   * @param isSystemPipe trusted control-owned source
   */
  public void onOrderCommand(DirectBuffer buffer, int offset, boolean isSystemPipe) {
    OrderProcessingContext context = commandContext;
    context.decode(buffer, offset, this);
    if (inspection != null) inspection.begin(context);
    try {
      if ((context.sessionId < 0) != isSystemPipe) {
        reject(context, 15);
        return;
      }
      if (context.commandType == OrderCommandCodec.SESSION_DROPPED) {
        sessionDropped(context.sessionId);
        return;
      }
      context.version = configuration.version(context.sessionId);
      context.book = book(context.instrument);
      context.target =
          ledger.find(
              context.sessionId, context.commandType == 4 ? context.clOrdId : context.origClOrdId);
      if (isSystemPipe && context.commandType == 2 && context.target != null)
        context.side = context.target.side;
      int key =
          OrderWorkflowCompiler.key(
              context.commandType,
              context.commandType == 2 || context.commandType == 4 || context.commandType == 6
                  ? 0
                  : context.ordType,
              context.commandType == 2 || context.commandType == 4 || context.commandType == 6
                  ? '0'
                  : context.tif);
      OrderWorkflow pipeline = key < 0 ? null : pipelines[key];
      int reason;
      if (pipeline == null) {
        reason = 0;
        for (OrderValidator validator : fallbackValidators) {
          reason = validator.validate(context);
          if (reason != 0) break;
        }
        if (reason == 0) reason = 11;
      } else reason = pipeline.execute(context);
      if (reason != 0) reject(context, reason);
      drainTriggers();
      refreshPegs();
      drainTriggers();
      publishDepth();
    } finally {
      if (inspection != null) inspection.finish(context);
    }
  }

  /**
   * Allocate a new ledger record and active slot only after all validation passed.
   *
   * <p>Reserve the immutable session/client identity first, link the live slot, copy accepted
   * fields, then emit New before matching. Terminal records stay in the ledger even after their
   * slot is recycled, so later status requests cannot accidentally refer to a different order.
   *
   * @param context validated command
   */
  public void admit(OrderProcessingContext context) {
    if (orderPool.available() == 0) {
      context.rejectCode = 3;
      context.isDone = true;
      return;
    }
    OrderRecord order = ledger.create();
    if (order == null) {
      context.rejectCode = 3;
      context.isDone = true;
      return;
    }
    if (!ledger.remember(context.sessionId, context.clOrdId, order)) {
      context.rejectCode = 3;
      context.isDone = true;
      return;
    }
    BookOrderPosition slot = orderPool.acquire();
    order.slot = slot;
    slot.state = order;
    slot.liveNext = firstLive;
    if (firstLive != null) firstLive.livePrevious = slot;
    firstLive = slot;
    order.sessionId = context.sessionId;
    order.instrument = context.instrument;
    order.side = context.side;
    order.ordType = context.ordType;
    order.clOrdId = context.clOrdId;
    order.quantity = context.quantity;
    order.cumQty = 0;
    order.leavesQty = context.quantity;
    assignMutable(order, context);
    order.priority = ++priority;
    order.status = '0';
    context.order = order;
    context.isReserved = true;
    report(order, 1, '0', 0, 0, 0, 0);
  }

  /**
   * Copy accepted mutable fields without touching accounting or identity.
   *
   * @param order destination
   * @param context validated replacement/new command
   */
  private void assignMutable(OrderRecord order, OrderProcessingContext context) {
    order.price = context.price;
    order.stopPrice = context.stopPrice;
    order.maxFloor = context.maxFloor;
    order.minQty = context.minQty;
    order.expiry = context.expiry;
    order.flags = context.flags;
    order.accountId = context.accountId;
    order.pegOffset = context.pegOffset;
    order.presenceMask = context.presenceMask;
    order.tif = context.tif;
  }

  /**
   * Replace atomically after preflight checks; quantity reductions can retain FIFO position.
   *
   * <p>Reserve the new client identity before touching the target. A pure quantity reduction
   * updates visible depth in place; other changes detach and reroute with fresh priority.
   * Rejections must occur in validation, since no rollback is possible after the Replaced event is
   * published.
   *
   * @param context validated replacement
   */
  public void replace(OrderProcessingContext context) {
    OrderRecord order = context.target;
    BookOrderPosition slot = order.slot;
    if (!ledger.remember(context.sessionId, context.clOrdId, order)) {
      context.rejectCode = 3;
      context.isDone = true;
      return;
    }
    context.order = order;
    boolean canKeep =
        order.price == context.price
            && context.quantity < order.quantity
            && order.maxFloor == context.maxFloor
            && order.stopPrice == context.stopPrice
            && order.minQty == context.minQty
            && order.flags == context.flags
            && order.pegOffset == context.pegOffset
            && order.tif == context.tif
            && order.expiry == context.expiry;
    long oldDisplay = slot.displayQty;
    if (!canKeep) detach(slot);
    order.origClOrdId = order.clOrdId;
    order.clOrdId = context.clOrdId;
    order.quantity = context.quantity;
    order.leavesQty = context.quantity - order.cumQty;
    assignMutable(order, context);
    order.status = order.leavesQty == 0 ? '2' : order.cumQty == 0 ? '0' : '1';
    if (canKeep && slot.level != null) {
      slot.displayQty = Math.min(slot.displayQty, order.leavesQty);
      slot.level.quantity -= oldDisplay - slot.displayQty;
      context.book.isDirty = true;
    }
    if (!canKeep) order.priority = ++priority;
    context.hasKeptPriority = canKeep;
    report(order, 1, '5', 0, 0, 0, 0);
    if (order.leavesQty == 0) {
      terminal(order);
      context.isDone = true;
    } else if (canKeep) context.isDone = true;
  }

  /**
   * Remove an order by its latest accepted client-ID chain.
   *
   * @param context validated cancel
   */
  public void cancel(OrderProcessingContext context) {
    if (!ledger.remember(context.sessionId, context.clOrdId, context.target)) {
      context.rejectCode = 3;
      context.isDone = true;
      return;
    }
    OrderRecord order = context.target;
    order.origClOrdId = order.clOrdId;
    order.clOrdId = context.clOrdId;
    cancelOrder(order, '4');
    context.isDone = true;
  }

  /**
   * Return active or retained terminal accounting without consuming a new client-ID.
   *
   * @param context status request
   */
  public void status(OrderProcessingContext context) {
    if (context.target == null) {
      reject(context, 5);
    } else report(context.target, 1, 'I', 0, 0, 0, 0);
    context.isDone = true;
  }

  /**
   * Log a reconciliation request without changing matching state.
   *
   * @param context DK request
   */
  public void dispute(OrderProcessingContext context) {
    eventSink.control(3, context.clOrdId, clock.simTimeMs());
    context.isDone = true;
  }

  /**
   * Use explicit limit pricing.
   *
   * @param context admitted order
   */
  public void limit(OrderProcessingContext context) {
    context.order.slot.effectivePrice = context.order.price;
  }

  /**
   * Use the relevant current price band as market-price protection.
   *
   * @param context admitted order
   */
  public void market(OrderProcessingContext context) {
    context.isMarket = true;
    context.order.slot.effectivePrice =
        context.side == '1'
            ? instruments.getUpperBand(context.instrument)
            : instruments.getLowerBand(context.instrument);
  }

  /**
   * Limit MTL to the best opposite price; cancel if no quote exists.
   *
   * @param context admitted order
   */
  public void marketToLimit(OrderProcessingContext context) {
    var best = context.book.opposite(context.side).best();
    if (best == null) {
      cancelUnfilled(context);
      return;
    }
    context.isMarketToLimit = true;
    context.order.slot.effectivePrice = best.price;
    context.order.price = best.price;
  }

  /**
   * Park stop/MIT orders invisibly, or route an already triggered order into normal pricing.
   *
   * @param context admitted order
   * @param isLimit stop-limit flag
   * @param isTouched inverse trigger flag
   */
  public void stop(OrderProcessingContext context, boolean isLimit, boolean isTouched) {
    if (context.order.isTriggered) {
      if (isLimit) limit(context);
      else market(context);
      return;
    }
    BookOrderPosition slot = context.order.slot;
    boolean isRising = (context.side == '1') != isTouched;
    (isRising ? context.book.risingTriggers : context.book.fallingTriggers).add(slot);
    context.isDeferred = true;
    context.isDone = true;
  }

  /**
   * Compute a peg reference and apply offset/cap with conservative tick rounding.
   *
   * @param order pegged order
   * @return effective paise, or zero when its reference is unavailable
   */
  public long pegPrice(OrderRecord order) {
    OrderBook book = books[order.instrument];
    long reference = 0;
    long flags = order.flags;
    if (ExecutionInstructions.has(flags, 'L')) reference = book.lastPrice;
    else if (ExecutionInstructions.has(flags, 'O')) reference = book.openingPrice;
    else if (ExecutionInstructions.has(flags, 'W'))
      reference = book.totalVolume == 0 ? 0 : book.notional.average(book.totalVolume);
    else if (ExecutionInstructions.has(flags, 'd')) reference = order.price;
    else if (ExecutionInstructions.has(flags, 'M')) {
      if (book.bids.best() != null && book.asks.best() != null)
        reference = book.bids.best().price + (book.asks.best().price - book.bids.best().price) / 2;
    } else if (ExecutionInstructions.has(flags, 'P')) {
      var best = book.opposite(order.side).best();
      reference = best == null ? 0 : best.price;
    } else if (ExecutionInstructions.has(flags, 'R')) {
      var best = book.own(order.side).best();
      reference = best == null ? 0 : best.price;
    }
    if (reference == 0) return 0;
    long price;
    try {
      price = Math.addExact(reference, order.pegOffset);
    } catch (ArithmeticException error) {
      return 0;
    }
    if (order.price > 0)
      price = order.side == '1' ? Math.min(price, order.price) : Math.max(price, order.price);
    if (price <= 0) return 0;
    long tick = book.tickSize;
    price =
        order.side == '1'
            ? price - price % tick
            : price % tick == 0 ? price : price + (tick - price % tick);
    return price >= instruments.getLowerBand(order.instrument)
            && price <= instruments.getUpperBand(order.instrument)
            && book.own(order.side).contains(price)
        ? price
        : 0;
  }

  /**
   * Resolve proposed peg fields before admission so a failed replacement leaves its target intact.
   *
   * @param context proposed new or replace command
   * @return current effective price, or zero if no valid reference exists
   */
  public long previewPegPrice(OrderProcessingContext context) {
    pricingPreview.clear();
    pricingPreview.instrument = context.instrument;
    pricingPreview.side = context.side;
    assignMutable(pricingPreview, context);
    return pegPrice(pricingPreview);
  }

  /**
   * Route pegged or trailing-stop-peg orders using current real book references.
   *
   * @param context admitted order
   */
  public void peg(OrderProcessingContext context) {
    OrderRecord order = context.order;
    if (ExecutionInstructions.has(order.flags, 'a')) {
      if (order.isTriggered) {
        market(context);
        return;
      }
      order.trailingReference = context.book.lastPrice;
      order.stopPrice =
          order.side == '1'
              ? order.trailingReference + Math.abs(order.pegOffset)
              : order.trailingReference - Math.abs(order.pegOffset);
      stop(context, false, false);
      return;
    }
    long price = pegPrice(order);
    if (price == 0) {
      context.rejectCode = 11;
      context.isDone = true;
      return;
    }
    order.slot.effectivePrice = price;
  }

  /**
   * Determine whether an admitted limit would cross the opposite best.
   *
   * @param context order context
   * @return immediately marketable
   */
  public boolean crosses(OrderProcessingContext context) {
    var best = context.book.opposite(context.side).best();
    return best != null && qualifies(context.order, best.price);
  }

  /**
   * Check price and strict-limit restrictions.
   *
   * @param order aggressor
   * @param price resting price
   * @return eligible
   */
  private boolean qualifies(OrderRecord order, long price) {
    long limit = order.slot.effectivePrice;
    return (order.side == '1' ? price <= limit : price >= limit)
        && (!ExecutionInstructions.has(order.flags, 'b') || price == limit);
  }

  /**
   * Resolve whether a self-match rule applies, exempting system-to-system matching.
   *
   * @param incoming aggressor
   * @param resting resting order
   * @return STP action or NONE
   */
  private int selfTradePolicy(OrderRecord incoming, OrderRecord resting) {
    if (incoming.sessionId < 0 && resting.sessionId < 0) return 0;
    if (incoming.sessionId != resting.sessionId && incoming.accountId != resting.accountId)
      return 0;
    return configuration.stp(incoming.sessionId, incoming.flags);
  }

  /**
   * Read-only executable-quantity preflight used by FOK/AON/MinQty.
   *
   * <p>Walk eligible levels and simulate each FIFO slice using reusable queue/quantity arrays.
   * Icebergs rejoin the tail exactly as in matching; hidden reserves must not jump ahead of an STP
   * blocker. CANCEL_NEWEST and decrement policies stop the sweep; CANCEL_OLDEST skips self quotes.
   * No resting order, price level, cumulative quantity or trade counter changes during preflight.
   * STP and resting minimum-size restrictions use exactly the same predicates as matching.
   *
   * @param context aggressor
   * @return executable quantity, capped at incoming leaves
   */
  public long available(OrderProcessingContext context) {
    OrderRecord incoming = context.order;
    long remaining = incoming.leavesQty, available = 0;
    PriceLadder ladder = context.book.opposite(incoming.side);
    for (PriceLevel level = ladder.best(); level != null; level = ladder.next(level)) {
      if (!qualifies(incoming, level.price)) {
        if (incoming.side == '1'
            ? level.price > incoming.slot.effectivePrice
            : level.price < incoming.slot.effectivePrice) break;
        continue; // Strict-limit orders skip better prices but can execute at their exact limit.
      }
      int read = 0, write = 0, count = 0;
      for (BookOrderPosition slot = level.head; slot != null; slot = slot.next) {
        preflightQueue[write++] = slot;
        preflightLeaves[slot.poolIndex] = slot.state.leavesQty;
        count++;
      }
      write %= liveCapacity;
      // Simulate replenishment at tail: counting hidden reserves ahead of later STP blockers is not
      // atomic.
      while (count > 0) {
        BookOrderPosition slot = preflightQueue[read];
        preflightQueue[read] = null;
        read = (read + 1) % liveCapacity;
        count--;
        OrderRecord resting = slot.state;
        long leaves = preflightLeaves[slot.poolIndex], possible = Math.min(remaining, leaves);
        if ((ExecutionInstructions.has(resting.flags, 'G') && possible < leaves)
            || possible < Math.min(resting.minQty, leaves)) continue;
        int policy = selfTradePolicy(incoming, resting);
        if (policy == 1 || policy == 3) return available;
        if (policy == 2) continue;
        long displayed =
            leaves == resting.leavesQty
                ? slot.displayQty
                : resting.maxFloor > 0 ? Math.min(resting.maxFloor, leaves) : leaves;
        long quantity = Math.min(possible, displayed);
        available += quantity;
        remaining -= quantity;
        leaves -= quantity;
        if (remaining == 0) return available;
        preflightLeaves[slot.poolIndex] = leaves;
        if (leaves > 0) {
          preflightQueue[write] = slot;
          write = (write + 1) % liveCapacity;
          count++;
        }
      }
    }
    return available;
  }

  /**
   * Match the aggressor against FIFO displayed slices; replenish icebergs at tail.
   *
   * <p>For each eligible quote, apply STP before changing accounting. Real fills reduce visible
   * depth, update both participants and publish two reports sharing one trade ID. Replenishment
   * moves hidden reserves behind existing peers. Triggered orders wait until this complete sweep
   * finishes, preserving the atomicity assumed by FOK preflight.
   *
   * @param context admitted aggressor
   */
  public void match(OrderProcessingContext context) {
    OrderRecord incoming = context.order;
    OrderBook book = context.book;
    PriceLadder ladder = book.opposite(incoming.side);
    while (incoming.leavesQty > 0) {
      BookOrderPosition restingSlot = eligibleResting(incoming, ladder);
      if (restingSlot == null) break;
      OrderRecord resting = restingSlot.state;
      int policy = selfTradePolicy(incoming, resting);
      if (policy == 1) {
        cancelUnfilled(context);
        break;
      }
      if (policy == 2) {
        cancelOrder(resting, '4');
        continue;
      }
      if (policy == 3) {
        long reduction = Math.min(incoming.leavesQty, resting.leavesQty);
        decrement(incoming, reduction);
        decrement(resting, reduction);
        if (incoming.leavesQty == 0) {
          context.isDone = true;
          break;
        }
        continue;
      }
      long quantity = Math.min(incoming.leavesQty, restingSlot.displayQty),
          price = restingSlot.effectivePrice;
      ladder.consume(restingSlot, quantity);
      fill(incoming, quantity, price);
      fill(resting, quantity, price);
      book.trade(price, quantity);
      long matchId = ++tradeId;
      report(incoming, 2, 'F', 0, quantity, price, matchId);
      report(resting, 2, 'F', 0, quantity, price, matchId);
      if (resting.leavesQty == 0) terminal(resting);
      else if (restingSlot.displayQty == 0) {
        ladder.remove(restingSlot);
        restingSlot.displayQty = display(resting);
        resting.priority = ++priority;
        ladder.add(restingSlot);
      }
      collectTriggers(book);
      if (incoming.leavesQty == 0) {
        terminal(incoming);
        context.isDone = true;
        break;
      }
    }
  }

  /**
   * Find the first executable resting order, skipping minimum-size constrained quotes.
   *
   * @param incoming aggressor
   * @param ladder opposite book
   * @return candidate or null
   */
  private BookOrderPosition eligibleResting(OrderRecord incoming, PriceLadder ladder) {
    for (PriceLevel level = ladder.best(); level != null; level = ladder.next(level)) {
      if (!qualifies(incoming, level.price)) {
        if (incoming.side == '1'
            ? level.price > incoming.slot.effectivePrice
            : level.price < incoming.slot.effectivePrice) return null;
        continue;
      }
      for (BookOrderPosition slot = level.head; slot != null; slot = slot.next) {
        long quantity = Math.min(incoming.leavesQty, slot.state.leavesQty);
        if ((ExecutionInstructions.has(slot.state.flags, 'G') && quantity < slot.state.leavesQty)
            || quantity < Math.min(slot.state.minQty, slot.state.leavesQty)) continue;
        return slot;
      }
    }
    return null;
  }

  /**
   * Update cumulative quantity and exact 128-bit notional.
   *
   * @param order participant
   * @param quantity units
   * @param price paise
   */
  private void fill(OrderRecord order, long quantity, long price) {
    order.cumQty += quantity;
    order.leavesQty -= quantity;
    order.notional.add(price, quantity);
    order.averagePrice = order.notional.average(order.cumQty);
    order.status = order.leavesQty == 0 ? '2' : '1';
  }

  /**
   * Apply decrement-and-cancel without manufacturing a trade.
   *
   * @param order participant
   * @param quantity overlap removed
   */
  private void decrement(OrderRecord order, long quantity) {
    BookOrderPosition slot = order.slot;
    boolean isResting = slot.level != null;
    if (isResting) detach(slot);
    order.quantity -= quantity;
    order.leavesQty -= quantity;
    if (order.leavesQty == 0) {
      order.status = '4';
      report(order, 1, '4', 5, 0, 0, 0);
      terminal(order);
    } else {
      order.status = order.cumQty == 0 ? '0' : '1';
      report(order, 1, 'D', 5, 0, 0, 0);
      if (isResting) {
        slot.displayQty = display(order);
        books[order.instrument].own(order.side).add(slot);
      }
    }
  }

  /**
   * Rest a residual unless pricing requires cancellation.
   *
   * @param context admitted residual
   */
  public void rest(OrderProcessingContext context) {
    if (context.order.leavesQty == 0) return;
    if (context.isMarket) {
      cancelUnfilled(context);
      return;
    }
    BookOrderPosition slot = context.order.slot;
    slot.displayQty = display(context.order);
    context.book.own(context.side).add(slot);
    context.book.isDirty = true;
  }

  /**
   * Compute only the visible iceberg slice.
   *
   * @param order live order
   * @return displayed units
   */
  private static long display(OrderRecord order) {
    return order.maxFloor > 0 ? Math.min(order.maxFloor, order.leavesQty) : order.leavesQty;
  }

  /**
   * Cancel an unfilled residual and stop its pipeline.
   *
   * @param context order context
   */
  public void cancelUnfilled(OrderProcessingContext context) {
    cancelOrder(context.order, '4');
    context.isDone = true;
  }

  /**
   * Remove an active order and publish terminal accounting.
   *
   * @param order live order
   * @param status C expiry or 4 cancel
   */
  public void cancelOrder(OrderRecord order, int status) {
    if (order.slot == null) return;
    order.leavesQty = 0;
    order.status = status;
    report(order, 1, status, 0, 0, 0, 0);
    terminal(order);
  }

  /**
   * Detach from either active or trigger book before reusing a slot.
   *
   * @param slot active slot
   */
  private void detach(BookOrderPosition slot) {
    OrderBook book = books[slot.state.instrument];
    if (slot.level != null) {
      slot.level.ladder.remove(slot);
      book.isDirty = true;
    }
    if (slot.triggerIndex >= 0)
      (slot.isBuyTrigger ? book.risingTriggers : book.fallingTriggers).remove(slot);
  }

  /**
   * Release only the live slot; retain ledger fields for later status requests.
   *
   * @param order terminal order
   */
  private void terminal(OrderRecord order) {
    BookOrderPosition slot = order.slot;
    if (slot == null) return;
    detach(slot);
    if (slot.livePrevious == null) firstLive = slot.liveNext;
    else slot.livePrevious.liveNext = slot.liveNext;
    if (slot.liveNext != null) slot.liveNext.livePrevious = slot.livePrevious;
    order.slot = null;
    orderPool.release(slot);
  }

  /**
   * Assert accounting before every outbound report.
   *
   * @param order participant
   * @param family event family
   * @param execution execution code
   * @param reason reject/restatement reason
   * @param quantity last quantity
   * @param price last price
   * @param matchId shared trade identity
   */
  private void report(
      OrderRecord order,
      int family,
      int execution,
      int reason,
      long quantity,
      long price,
      long matchId) {
    if (order.cumQty < 0
        || order.leavesQty < 0
        || (order.leavesQty > 0 && order.leavesQty != order.quantity - order.cumQty)
        || (order.status == '2' && (order.cumQty != order.quantity || order.leavesQty != 0))
        || (order.cumQty == 0 && order.averagePrice != 0))
      throw new IllegalStateException("Order accounting invariant violated");
    if (inspection != null) inspection.execution(order, family, execution, reason, quantity, price);
    eventSink.report(order, family, execution, reason, quantity, price, matchId, clock.simTimeMs());
  }

  /**
   * Publish an isolated rejection without mutating a live target.
   *
   * <p>Remember rejected IDs to prevent reuse. New-order failures use a negative internal identity
   * (mapped to wire OrderID=NONE); cancel/replace failures use a separate event family and retain
   * the target accounting. An obsolete OrigClOrdID is unknown even when an older alias resolves.
   *
   * @param context rejected command
   * @param reason canonical reason
   */
  public void reject(OrderProcessingContext context, int reason) {
    context.rejectCode = reason;
    if (inspection != null)
      inspection.step(context, "REJECTED", "Order rejected before further processing", reason);
    if (context.commandType != 4 && !ledger.contains(context.sessionId, context.clOrdId))
      ledger.remember(context.sessionId, context.clOrdId, null);
    if (context.order != null && context.order.slot != null) {
      context.order.leavesQty = 0;
      context.order.status = '8';
      report(context.order, 1, '8', reason, 0, 0, 0);
      terminal(context.order);
      return;
    }
    rejection.clear();
    rejection.orderId = --rejectedId;
    rejection.sessionId = context.sessionId;
    rejection.instrument = context.instrument;
    rejection.clOrdId = context.clOrdId;
    rejection.origClOrdId = context.origClOrdId;
    rejection.status = '8';
    if (context.commandType == 2 || context.commandType == 3) {
      if (context.target != null && reason != 5) {
        rejection.orderId = context.target.orderId;
        rejection.status = context.target.status;
        rejection.quantity = context.target.quantity;
        rejection.cumQty = context.target.cumQty;
        rejection.leavesQty = context.target.leavesQty;
        rejection.averagePrice = context.target.averagePrice;
      }
      report(rejection, 7, context.commandType == 2 ? 'F' : 'G', reason, 0, 0, 0);
    } else report(rejection, 1, context.commandType == 4 ? 'I' : '8', reason, 0, 0, 0);
  }

  /**
   * Capture every trigger crossed by this trade; execute after the current atomic sweep.
   *
   * @param book affected instrument
   */
  private void collectTriggers(OrderBook book) {
    collectHeap(book.risingTriggers, book.lastPrice);
    collectHeap(book.fallingTriggers, book.lastPrice);
  }

  /**
   * Move crossed triggers to the reusable work queue.
   *
   * @param heap trigger side
   * @param lastPrice actual LTP
   */
  private void collectHeap(StopTriggerHeap heap, long lastPrice) {
    BookOrderPosition slot;
    while ((slot = heap.triggered(lastPrice)) != null) {
      heap.remove(slot);
      slot.state.isTriggered = true;
      slot.state.priority = ++priority;
      triggerQueue[triggerWrite++] = slot;
    }
  }

  /**
   * Resume triggered orders through routing/matching/residual extensions without a second New
   * acknowledgement.
   */
  private void drainTriggers() {
    while (triggerRead < triggerWrite) {
      BookOrderPosition slot = triggerQueue[triggerRead];
      triggerQueue[triggerRead++] = null;
      if (slot.state == null || slot.state.slot != slot) continue;
      loadContext(triggerContext, slot.state);
      OrderWorkflow plan =
          pipelines[OrderWorkflowCompiler.key(1, slot.state.ordType, slot.state.tif)];
      plan.resume(triggerContext);
      if (triggerContext.rejectCode != 0 && slot.state != null) cancelOrder(slot.state, '4');
    }
    triggerRead = triggerWrite = 0;
  }

  /**
   * Populate a reusable context from retained state for triggers and lifecycle hooks.
   *
   * @param context reusable destination
   * @param order source
   */
  private void loadContext(OrderProcessingContext context, OrderRecord order) {
    context.engine = this;
    context.order = order;
    context.target = order;
    context.book = books[order.instrument];
    context.commandType = 1;
    context.sessionId = order.sessionId;
    context.clOrdId = order.clOrdId;
    context.origClOrdId = order.origClOrdId;
    context.accountId = order.accountId;
    context.timestamp = clock.simTimeMs();
    context.isReserved = false;
    context.instrument = order.instrument;
    context.side = order.side;
    context.ordType = order.ordType;
    context.tif = order.tif;
    context.flags = order.flags;
    context.price = order.price;
    context.stopPrice = order.stopPrice;
    context.maxFloor = order.maxFloor;
    context.minQty = order.minQty;
    context.expiry = order.expiry;
    context.quantity = order.quantity;
    context.pegOffset = order.pegOffset;
    context.presenceMask = order.presenceMask;
    context.isDone =
        context.isMarket =
            context.isDeferred =
                context.isMarketToLimit =
                    context.hasKeptPriority = context.shouldSkipMatching = false;
    context.rejectCode = 0;
    context.version = configuration.version(order.sessionId);
  }

  /**
   * Notify book-sensitive plugins once per external command, avoiding recursive quote feedback.
   *
   * <p>Snapshot live slots into reusable storage before invoking callbacks: a callback can match
   * and release another slot, invalidating a traversal that relied on its liveNext pointer.
   * References are cleared after use and terminal slots are skipped. Newly admitted orders join the
   * next external-command notification cycle rather than causing recursive repricing.
   */
  private void refreshPegs() {
    int count = 0;
    for (BookOrderPosition slot = firstLive; slot != null; slot = slot.liveNext)
      bookChangeSlots[count++] = slot;
    for (int index = 0; index < count; index++) {
      BookOrderPosition slot = bookChangeSlots[index];
      bookChangeSlots[index] = null;
      OrderRecord order = slot.state;
      if (order == null || order.slot != slot) continue;
      loadContext(lifecycleContext, order);
      OrderWorkflow plan = pipelines[OrderWorkflowCompiler.key(1, order.ordType, order.tif)];
      for (var selection : plan.selections())
        if (order.slot != null && selection.applies(lifecycleContext))
          selection.behavior().onBookChange(lifecycleContext);
    }
  }

  /**
   * Reactivate a resting quantity-constrained order only when its complete entry threshold is
   * available.
   *
   * @param context resting order
   * @param minimum required executable quantity
   */
  public void activateIfFillable(OrderProcessingContext context, long minimum) {
    if (context.order.slot == null
        || context.order.slot.level == null
        || available(context) < minimum) return;
    OrderRecord order = context.order;
    detach(order.slot);
    loadContext(triggerContext, order);
    pipelines[OrderWorkflowCompiler.key(1, order.ordType, order.tif)].resume(triggerContext);
  }

  /**
   * Reprice one pegged order after a completed book change.
   *
   * @param context existing order context
   */
  public void repricePeg(OrderProcessingContext context) {
    OrderRecord order = context.order;
    BookOrderPosition slot = order.slot;
    if (slot == null || order.isTriggered) return;
    if (ExecutionInstructions.has(order.flags, 'a')) {
      long last = context.book.lastPrice, old = order.trailingReference;
      if ((order.side == '1' && last < old) || (order.side == '2' && last > old)) {
        detach(slot);
        order.trailingReference = last;
        order.stopPrice =
            order.side == '1' ? last + Math.abs(order.pegOffset) : last - Math.abs(order.pegOffset);
        (order.side == '1' ? context.book.risingTriggers : context.book.fallingTriggers).add(slot);
      }
    } else if (slot.level != null) {
      long price = pegPrice(order);
      if (price == 0) cancelOrder(order, '4');
      else if (price != slot.effectivePrice) {
        detach(slot);
        order.priority = ++priority;
        slot.effectivePrice = price;
        report(order, 1, 'D', 3, 0, 0, 0);
        loadContext(triggerContext, order);
        // Rerun all pre-match constraints through the existing composition after repricing.
        pipelines[OrderWorkflowCompiler.key(1, order.ordType, order.tif)].resume(triggerContext);
        if (triggerContext.rejectCode != 0 && order.slot != null) cancelOrder(order, '4');
      }
    }
  }

  /**
   * Invoke extension lifecycle hooks on a stable next pointer while cancellations unlink current
   * slots.
   *
   * @param action 0 clock,1 halt,2 disconnect
   * @param session disconnect owner
   */
  private void lifecycle(int action, int session) {
    for (BookOrderPosition slot = firstLive; slot != null; ) {
      BookOrderPosition next = slot.liveNext;
      OrderRecord order = slot.state;
      if (action != 2 || order.sessionId == session) {
        loadContext(lifecycleContext, order);
        OrderWorkflow plan = pipelines[OrderWorkflowCompiler.key(1, order.ordType, order.tif)];
        for (var selection : plan.selections())
          if (order.slot != null && selection.applies(lifecycleContext)) {
            if (action == 0) selection.behavior().onClock(lifecycleContext);
            else if (action == 1) selection.behavior().onHalt(lifecycleContext);
            else selection.behavior().onDisconnect(lifecycleContext);
          }
      }
      slot = next;
    }
    publishDepth();
  }

  /** Expire GTD and other registered time-dependent behaviors. */
  public void onClock() {
    lifecycle(0, 0);
  }

  /** Halt instruments and invoke cancellation-on-halt extensions. */
  public void halt() {
    for (int index = 0; index < instruments.count(); index++)
      instruments.updateState(
          index,
          instruments.referenceClose(index),
          instruments.getLowerBand(index),
          instruments.getUpperBand(index),
          (byte) 2);
    lifecycle(1, 0);
  }

  /** Resume instrument status without changing clock ownership. */
  public void resume() {
    for (int index = 0; index < instruments.count(); index++)
      instruments.updateState(
          index,
          instruments.referenceClose(index),
          instruments.getLowerBand(index),
          instruments.getUpperBand(index),
          (byte) 1);
  }

  /**
   * Cancel registered disconnect-sensitive orders.
   *
   * @param session disconnected session
   */
  public void sessionDropped(int session) {
    lifecycle(2, session);
  }

  /** Finalize Day/GTD lifecycle before acknowledging control. */
  public void end() {
    isEnded = true;
    isRunning = false;
    lifecycle(0, 0);
  }

  /** Clear completed run state and permit fresh START. */
  public void reset() {
    if (inspection != null) inspection.reset();
    if (isRunning) throw new IllegalStateException("Cannot RESET an active run");
    java.util.Arrays.fill(books, null);
    firstLive = null;
    orderPool.reset();
    ledger.reset();
    triggerRead = triggerWrite = 0;
    priority = tradeId = rejectedId = 0;
    isEnded = false;
    eventSink.control(6, 0, clock.simTimeMs());
  }

  /** Publish only changed books after a complete command. */
  private void publishDepth() {
    for (int index = 0; index < instruments.count(); index++)
      if (books[index] != null && books[index].isDirty)
        eventSink.depth(index, books[index], clock.simTimeMs());
  }
}
