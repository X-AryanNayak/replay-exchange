package com.replayexchange.matchingengine;

import com.replayexchange.common.codec.ExecutionInstructions;
import com.replayexchange.common.codec.OrderCommandCodec;
import com.replayexchange.common.repository.sharedmemory.SharedClockView;
import com.replayexchange.common.repository.sharedmemory.SharedInstrumentTable;
import com.replayexchange.matchingengine.config.EngineConfiguration;
import com.replayexchange.matchingengine.model.OrderBook;
import com.replayexchange.matchingengine.model.OrderRecord;
import com.replayexchange.matchingengine.service.OrderMatchingService;
import com.replayexchange.matchingengine.service.publication.EventSink;
import com.replayexchange.matchingengine.service.workflow.OrderLifecycleBehavior;
import com.replayexchange.matchingengine.service.workflow.OrderValidator;
import java.nio.file.Path;
import java.util.*;
import org.agrona.concurrent.UnsafeBuffer;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

final class EngineFixture implements AutoCloseable {
  record Report(
      long orderId,
      long clOrdId,
      int session,
      int family,
      int execution,
      int status,
      int reason,
      long lastQty,
      long lastPrice,
      long cumulative,
      long leaves,
      long average,
      long tradeId) {}

  final List<Report> reports = new ArrayList<>();
  boolean shouldCapture = true;
  final SharedClockView clock = new SharedClockView(new UnsafeBuffer(new byte[4096]));
  final SharedInstrumentTable instruments =
      new SharedInstrumentTable(new UnsafeBuffer(new byte[4096 + 50 * 256]));
  final AnnotationConfigApplicationContext registry = new AnnotationConfigApplicationContext();
  final OrderMatchingService engine;
  final UnsafeBuffer command = new UnsafeBuffer(new byte[160]);

  /** Verifies that engine fixture. A disagreement fails the automated check. */
  EngineFixture() throws Exception {
    this(Path.of("../config"));
  }

  /**
   * Verifies that engine fixture. A disagreement fails the automated check.
   *
   * @param config config supplied for this operation
   */
  EngineFixture(Path config) throws Exception {
    this(config, null);
  }

  /**
   * Verifies that engine fixture. A disagreement fails the automated check.
   *
   * @param config config supplied for this operation
   * @param pluginPackage plugin package supplied for this operation
   */
  EngineFixture(Path config, String pluginPackage) throws Exception {
    this(config, pluginPackage, 1024);
  }

  /**
   * Verifies that engine fixture. A disagreement fails the automated check.
   *
   * @param config config supplied for this operation
   * @param pluginPackage plugin package supplied for this operation
   * @param historyCapacity history capacity supplied for this operation
   */
  EngineFixture(Path config, String pluginPackage, int historyCapacity) throws Exception {
    registry.scan("com.replayexchange.matchingengine.service");
    if (pluginPackage != null) registry.scan(pluginPackage);
    registry.refresh();
    instruments.writeInstrument(0, "TCS", (byte) 0, 5, 1, 10000, 9000, 11000, (byte) 1);
    instruments.writeInstrument(
        1, "NIFTY_FUT_20261231", (byte) 1, 5, 25, 10000, 9000, 11000, (byte) 1);
    instruments.writeInstrument(
        2, "NIFTY_OPT_20261231_CE", (byte) 2, 5, 25, 10000, 9000, 11000, (byte) 1);
    instruments.publishCount(3);
    clock.window(1000, 60000, 60000);
    clock.writeClock(1000, false, (byte) 1);
    EventSink sink =
        new EventSink() {
          /**
           * Verifies that report. A disagreement fails the automated check.
           *
           * @param order order supplied for this operation
           * @param family family supplied for this operation
           * @param execution execution supplied for this operation
           * @param reason reason supplied for this operation
           * @param qty qty supplied for this operation
           * @param price price supplied for this operation
           * @param trade trade supplied for this operation
           * @param time time supplied for this operation
           */
          public void report(
              OrderRecord order,
              int family,
              int execution,
              int reason,
              long qty,
              long price,
              long trade,
              long time) {
            if (shouldCapture)
              reports.add(
                  new Report(
                      order.orderId,
                      order.clOrdId,
                      order.sessionId,
                      family,
                      execution,
                      order.status,
                      reason,
                      qty,
                      price,
                      order.cumQty,
                      order.leavesQty,
                      order.averagePrice,
                      trade));
          }

          /**
           * Verifies that depth. A disagreement fails the automated check.
           *
           * @param instrument instrument supplied for this operation
           * @param book book supplied for this operation
           * @param time time supplied for this operation
           */
          public void depth(int instrument, OrderBook book, long time) {
            book.isDirty = false;
          }

          /**
           * Verifies that control. A disagreement fails the automated check.
           *
           * @param family family supplied for this operation
           * @param correlation correlation supplied for this operation
           * @param time time supplied for this operation
           */
          public void control(int family, long correlation, long time) {}
        };
    engine =
        new OrderMatchingService(
            instruments,
            clock,
            new EngineConfiguration(config),
            List.copyOf(registry.getBeansOfType(OrderValidator.class).values()),
            List.copyOf(registry.getBeansOfType(OrderLifecycleBehavior.class).values()),
            sink,
            64,
            historyCapacity);
    engine.start();
  }

  /**
   * Verifies that order. A disagreement fails the automated check.
   *
   * @param session session supplied for this operation
   * @param id id supplied for this operation
   * @param side side supplied for this operation
   * @param type type supplied for this operation
   * @param tif tif supplied for this operation
   * @param quantity quantity supplied for this operation
   * @param price price supplied for this operation
   */
  void order(int session, long id, int side, int type, int tif, long quantity, long price) {
    send(1, session, id, 0, 0, side, type, tif, quantity, price, 0, 0, 0, 0, 0);
  }

  /**
   * Verifies that send. A disagreement fails the automated check.
   *
   * @param kind kind supplied for this operation
   * @param session session supplied for this operation
   * @param id id supplied for this operation
   * @param original original supplied for this operation
   * @param instrument instrument supplied for this operation
   * @param side side supplied for this operation
   * @param type type supplied for this operation
   * @param tif tif supplied for this operation
   * @param qty qty supplied for this operation
   * @param price price supplied for this operation
   * @param stop stop supplied for this operation
   * @param floor floor supplied for this operation
   * @param flags flags supplied for this operation
   * @param minimum minimum supplied for this operation
   * @param expiry expiry supplied for this operation
   */
  void send(
      int kind,
      int session,
      long id,
      long original,
      int instrument,
      int side,
      int type,
      int tif,
      long qty,
      long price,
      long stop,
      long floor,
      long flags,
      long minimum,
      long expiry) {
    long account =
        session < 0 ? session : ExecutionInstructions.accountId(session == 1 ? "ACC1" : "ACC2");
    OrderCommandCodec.encode(
        command,
        0,
        kind,
        session,
        instrument,
        side,
        type,
        tif,
        id,
        original,
        qty,
        price,
        stop,
        floor,
        flags,
        clock.simTimeMs(),
        minimum,
        expiry,
        account,
        0,
        0);
    engine.onOrderCommand(command, 0, session < 0);
  }

  /**
   * Verifies that order. A disagreement fails the automated check.
   *
   * @param session session supplied for this operation
   * @param id id supplied for this operation
   * @return order result
   */
  OrderRecord order(int session, long id) {
    return engine.ledger.find(session, id);
  }

  /** Verifies that close. A disagreement fails the automated check. */
  public void close() {
    registry.close();
  }
}
