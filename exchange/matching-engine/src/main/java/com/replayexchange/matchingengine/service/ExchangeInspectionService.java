package com.replayexchange.matchingengine.service;

import com.replayexchange.matchingengine.model.BookOrderPosition;
import com.replayexchange.matchingengine.model.OrderRecord;
import com.replayexchange.matchingengine.service.workflow.OrderProcessingContext;
import java.util.*;
import java.util.concurrent.*;

/**
 * Read-only evidence captured by the matching thread, never by an HTTP thread traversing live
 * books. Retains the latest 1,000 client commands. System-trader traffic does not allocate trace
 * records. A retained rejection identity is distinct from an admitted order or a live queue entry.
 */
public final class ExchangeInspectionService {
  private record Key(int session, long clientId) {}

  private record Query(int session, long clientId, CompletableFuture<Map<String, Object>> result) {}

  private final OrderMatchingService engine;
  private final ArrayBlockingQueue<Query> queries = new ArrayBlockingQueue<>(128);
  private final LinkedHashMap<Key, Map<String, Object>> receipts = new LinkedHashMap<>();
  private final LinkedHashMap<Key, List<Map<String, Object>>> lifecycles = new LinkedHashMap<>();
  private final List<Map<String, Object>> steps = new ArrayList<>();
  private Map<String, Object> before;
  private Map<String, Object> originalBefore;
  private Key active;
  private long processedCommands, consumerPosition, producerPosition, generation, observations;

  /**
   * Attach to one engine; production callers must execute all capture methods on its owner thread.
   *
   * @param engine engine supplied for this operation
   */
  public ExchangeInspectionService(OrderMatchingService engine) {
    this.engine = engine;
  }

  /**
   * Queue an HTTP inspection; overload fails explicitly instead of delaying matching indefinitely.
   *
   * @param session session supplied for this operation
   * @param clientId client id supplied for this operation
   * @return an owner-thread snapshot of order accounting, queue membership and processing decisions
   */
  public CompletableFuture<Map<String, Object>> inspect(int session, long clientId) {
    var result = new CompletableFuture<Map<String, Object>>();
    if (!queries.offer(new Query(session, clientId, result)))
      result.completeExceptionally(new IllegalStateException("Inspection queue is full"));
    return result;
  }

  /**
   * Drain a bounded batch between matching batches; each response sees an atomic exchange state.
   *
   * @param consumer consumer supplied for this operation
   * @param producer producer supplied for this operation
   */
  public void processRequests(long consumer, long producer) {
    consumerPosition = consumer;
    producerPosition = producer;
    for (int index = 0; index < 8; index++) {
      var query = queries.poll();
      if (query == null) break;
      if (query.result().isDone()) continue;
      try {
        query.result().complete(snapshot(query.session(), query.clientId()));
      } catch (RuntimeException failure) {
        query.result().completeExceptionally(failure);
      }
    }
  }

  /**
   * Capture prior state before validation, including whether an ID was already reserved.
   *
   * @param context context supplied for this operation
   */
  public void begin(OrderProcessingContext context) {
    active = context.sessionId > 0 ? new Key(context.sessionId, context.clOrdId) : null;
    if (active == null) return;
    steps.clear();
    before = orderState(context.sessionId, context.clOrdId);
    originalBefore = orderState(context.sessionId, context.origClOrdId);
    step(context, "RECEIVED", "Shared-memory command consumed", 0);
  }

  /**
   * Append a validation or processing decision; bound unusually large extension workflows.
   *
   * @param context context supplied for this operation
   * @param stage stage supplied for this operation
   * @param responsibility responsibility supplied for this operation
   * @param reason reason supplied for this operation
   */
  public void step(
      OrderProcessingContext context, String stage, String responsibility, int reason) {
    if (active == null
        || context.sessionId != active.session()
        || context.clOrdId != active.clientId()
        || steps.size() >= 256) return;
    steps.add(
        Map.of(
            "stage",
            stage,
            "responsibility",
            responsibility,
            "reason",
            reason,
            "simTime",
            engine.clock.simTimeMs(),
            "state",
            orderState(context.sessionId, context.clOrdId)));
  }

  /**
   * Persist after matching, stop activation and depth publication have finished for this command.
   *
   * @param context context supplied for this operation
   */
  public void finish(OrderProcessingContext context) {
    if (active == null) return;
    step(context, "COMPLETED", "Order processing finished", context.rejectCode);
    var receipt = new LinkedHashMap<String, Object>();
    receipt.put("sessionId", context.sessionId);
    receipt.put("clientKey", Long.toString(context.clOrdId));
    receipt.put("commandType", context.commandType);
    receipt.put("generation", generation);
    receipt.put("sequence", ++processedCommands);
    receipt.put("before", before);
    receipt.put("after", orderState(context.sessionId, context.clOrdId));
    receipt.put("originalBefore", originalBefore);
    receipt.put("originalAfter", orderState(context.sessionId, context.origClOrdId));
    receipt.put("steps", List.copyOf(steps));
    receipt.put("invariantErrors", invariantErrors());
    receipts.put(active, Collections.unmodifiableMap(receipt));
    while (receipts.size() > 1000) receipts.remove(receipts.keySet().iterator().next());
    active = null;
  }

  /**
   * Clear stale evidence when the run resets; generation distinguishes identities reused in a new
   * run.
   */
  public void reset() {
    receipts.clear();
    lifecycles.clear();
    steps.clear();
    active = null;
    processedCommands = 0;
    generation++;
  }

  /**
   * Read a receipt and current state from the owner thread; missing/evicted evidence is never a
   * pass.
   *
   * @param session session supplied for this operation
   * @param clientId client id supplied for this operation
   * @return snapshot result
   */
  public Map<String, Object> snapshot(int session, long clientId) {
    var result = new LinkedHashMap<String, Object>();
    result.put("generation", generation);
    result.put("observation", ++observations);
    result.put(
        "lifecycle", List.copyOf(lifecycles.getOrDefault(new Key(session, clientId), List.of())));
    result.put("receipt", receipts.getOrDefault(new Key(session, clientId), Map.of()));
    result.put("current", orderState(session, clientId));
    result.put(
        "sharedMemory",
        Map.of(
            "consumerPosition",
            consumerPosition,
            "producerPosition",
            producerPosition,
            "pendingBytes",
            producerPosition - consumerPosition,
            "meaning",
            "Commands travel through shared memory; live queues and retained records belong to the"
                + " matching engine."));
    result.put("invariantErrors", invariantErrors());
    return Collections.unmodifiableMap(result);
  }

  /**
   * Retain actual execution decisions, including passive fills and expiry after the submitted
   * command finishes.
   *
   * @param order order supplied for this operation
   * @param family family supplied for this operation
   * @param execution execution supplied for this operation
   * @param reason reason supplied for this operation
   * @param quantity quantity supplied for this operation
   * @param price price supplied for this operation
   */
  public void execution(
      OrderRecord order, int family, int execution, int reason, long quantity, long price) {
    if (order.sessionId <= 0) return;
    var key = new Key(order.sessionId, order.clOrdId);
    var entries = lifecycles.computeIfAbsent(key, ignored -> new ArrayList<>());
    entries.add(
        Map.of(
            "family",
            family,
            "execution",
            String.valueOf((char) execution),
            "reason",
            reason,
            "quantity",
            quantity,
            "pricePaise",
            price,
            "cumQty",
            order.cumQty,
            "leavesQty",
            order.leavesQty,
            "simTime",
            engine.clock.simTimeMs()));
    if (entries.size() > 256) entries.removeFirst();
    while (lifecycles.size() > 1000) lifecycles.remove(lifecycles.keySet().iterator().next());
  }

  /**
   * Read identity, accounting and queue location without leaking mutable engine objects to callers.
   *
   * @param session session supplied for this operation
   * @param clientId client id supplied for this operation
   * @return order state result
   */
  private Map<String, Object> orderState(int session, long clientId) {
    var state = new LinkedHashMap<String, Object>();
    var order = engine.ledger.find(session, clientId);
    state.put("hasSeenClientId", engine.ledger.contains(session, clientId));
    state.put("hasOrderRecord", order != null);
    state.put("isActive", order != null && order.slot != null);
    state.put("isInOrderBook", order != null && order.slot != null && order.slot.level != null);
    state.put("isInStopQueue", order != null && order.slot != null && order.slot.triggerIndex >= 0);
    if (order != null) {
      state.put("orderId", Long.toString(order.orderId));
      state.put("currentClientKey", Long.toString(order.clOrdId));
      state.put("quantity", order.quantity);
      state.put("cumQty", order.cumQty);
      state.put("leavesQty", order.leavesQty);
      state.put("avgPxPaise", order.averagePrice);
      state.put("pricePaise", order.price);
      state.put("status", String.valueOf((char) order.status));
      state.put("priority", order.priority);
      var queue = new ArrayList<String>();
      int position = -1;
      if (order.slot != null && order.slot.level != null) {
        for (var entry = order.slot.level.head;
            entry != null && queue.size() < 10000;
            entry = entry.next) {
          if (entry == order.slot) position = queue.size() + 1;
          queue.add(Long.toString(entry.state.orderId));
        }
      }
      state.put("queuePosition", position);
      state.put("priceLevelOrderIds", List.copyOf(queue));
    }
    return Collections.unmodifiableMap(state);
  }

  /**
   * Independently inspect accounting, FIFO links, displayed totals and trigger-heap membership.
   * This runs only on explicit inspection/client receipts, outside ordinary system-trader
   * processing.
   *
   * @return invariant errors result
   */
  public List<String> invariantErrors() {
    var errors = new ArrayList<String>();
    var queued = new HashSet<Long>();
    for (int instrument = 0; instrument < engine.instruments.count(); instrument++) {
      var book = engine.book(instrument);
      if (book == null) continue;
      for (var ladder : List.of(book.bids, book.asks)) {
        for (var level = ladder.best(); level != null; level = ladder.next(level)) {
          long quantity = 0, previousPriority = -1;
          int count = 0;
          BookOrderPosition previous = null;
          for (var position = level.head; position != null; position = position.next) {
            if (++count > engine.ledger.size() + 1) {
              errors.add("Cyclic price queue");
              break;
            }
            if (!queued.add(position.state.orderId)) errors.add("Order appears in multiple queues");
            if (position.previous != previous
                || position.level != level
                || position.displayQty <= 0
                || position.displayQty > position.state.leavesQty)
              errors.add("Invalid displayed order or queue link");
            if (position.state.priority < previousPriority) errors.add("FIFO priority is reversed");
            previousPriority = position.state.priority;
            previous = position;
            quantity += position.displayQty;
          }
          if (quantity != level.quantity || count != level.count || previous != level.tail)
            errors.add("Price-level totals or tail disagree");
        }
      }
      errors.addAll(book.risingTriggers.inspect(queued));
      errors.addAll(book.fallingTriggers.inspect(queued));
    }
    for (int index = 0; index < engine.ledger.size(); index++) {
      var order = engine.ledger.get(index);
      if (order.quantity < 0
          || order.cumQty < 0
          || order.leavesQty < 0
          || order.cumQty > order.quantity
          || (order.leavesQty > 0 && order.quantity != order.cumQty + order.leavesQty))
        errors.add("Negative or inconsistent order quantity: " + order.orderId);
      if (order.slot != null && !queued.contains(order.orderId))
        errors.add("Active order has no book/trigger location: " + order.orderId);
      if (order.slot == null && queued.contains(order.orderId))
        errors.add("Terminal order remains queued: " + order.orderId);
    }
    return List.copyOf(errors);
  }
}
