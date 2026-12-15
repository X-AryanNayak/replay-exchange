package com.replayexchange.sdk.client;

import com.replayexchange.common.config.ConfigurationFiles;
import com.replayexchange.common.repository.sharedmemory.SharedClockView;
import com.replayexchange.common.repository.sharedmemory.SharedInstrumentTable;
import com.replayexchange.matchingengine.config.EngineConfiguration;
import com.replayexchange.matchingengine.model.OrderBook;
import com.replayexchange.matchingengine.model.OrderRecord;
import com.replayexchange.matchingengine.service.OrderMatchingService;
import com.replayexchange.matchingengine.service.publication.EventSink;
import com.replayexchange.matchingengine.service.workflow.OrderLifecycleBehavior;
import com.replayexchange.matchingengine.service.workflow.OrderValidator;
import com.replayexchange.sdk.execution.OrderRequest;
import com.replayexchange.sdk.execution.OrderRunner;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.Instant;
import java.util.*;
import org.agrona.concurrent.UnsafeBuffer;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

/**
 * In-process backtesting adapter using the production matching core and behavior plugins. Inputs
 * use the real IPC codec. Output tag maps are explicitly a canonical projection, NOT captured FIX
 * wire. All methods are serialized so algorithm callers cannot violate the engine's single-writer
 * constraint.
 */
public final class OrderScenarioExchange implements OrderTransport, AutoCloseable {
  /** TradingInstrument risk facts in integer paise; segment is 0 cash, 1 futures or 2 options. */
  public record TradingInstrument(
      String symbol, byte segment, long tick, long lot, long reference, long lower, long upper) {}

  private record Identity(int session, String clientId) {}

  private final Map<String, Integer> sessionsByName = new HashMap<>(),
      instrumentsBySymbol = new HashMap<>();
  private final Map<Integer, String> namesBySession = new HashMap<>(),
      versionsBySession = new HashMap<>();
  private final Map<Identity, Long> idsByIdentity = new HashMap<>();
  private final Map<Long, OrderRequest> requestsById = new HashMap<>();
  private final List<Map<Integer, String>> reports = new ArrayList<>();
  private final SharedClockView clock = new SharedClockView(new UnsafeBuffer(new byte[4096]));
  private final SharedInstrumentTable instruments =
      new SharedInstrumentTable(new UnsafeBuffer(new byte[4096 + 50 * 256]));
  private final AnnotationConfigApplicationContext registry =
      new AnnotationConfigApplicationContext();
  private final UnsafeBuffer buffer = new UnsafeBuffer(new byte[160]);
  private final OrderMatchingService engine;
  private final OrderRunner runner;
  private long nextIdentity, nextExecution;
  private final long endTime;
  private boolean isClosed;

  /**
   * Load the same configuration and plugins as the production engine, then start an empty
   * deterministic book.
   *
   * @param config exchange/config directory
   * @param definitions controlled instrument universe
   * @param start simulated start; no wall-clock dependency
   * @param end simulated session end
   * @throws Exception invalid configuration or instrument definitions
   */
  public OrderScenarioExchange(
      Path config, List<TradingInstrument> definitions, Instant start, Instant end)
      throws Exception {
    if (definitions.isEmpty() || definitions.size() > 50 || !end.isAfter(start))
      throw new IllegalArgumentException("Invalid replay universe/window");
    for (var session :
        new ConfigurationFiles(config).read("fix-sessions.yml").path("fix").path("sessions")) {
      int id = session.path("id").asInt();
      String name = session.path("name").asText();
      sessionsByName.put(name, id);
      namesBySession.put(id, name);
      versionsBySession.put(id, "FIX." + session.path("fix-version").asText());
    }
    for (int index = 0; index < definitions.size(); index++) {
      var item = definitions.get(index);
      if (instrumentsBySymbol.putIfAbsent(item.symbol(), index) != null
          || item.tick() <= 0
          || item.lot() <= 0
          || item.lower() > item.reference()
          || item.upper() < item.reference())
        throw new IllegalArgumentException("Invalid instrument");
      instruments.writeInstrument(
          index,
          item.symbol(),
          item.segment(),
          item.tick(),
          item.lot(),
          item.reference(),
          item.lower(),
          item.upper(),
          (byte) 1);
    }
    instruments.publishCount(definitions.size());
    endTime = end.toEpochMilli();
    clock.window(start.toEpochMilli(), endTime, 60000);
    clock.writeClock(start.toEpochMilli(), false, (byte) 1);
    registry.scan("com.replayexchange.matchingengine.service");
    registry.refresh();
    runner = new OrderRunner(this);
    engine =
        new OrderMatchingService(
            instruments,
            clock,
            new EngineConfiguration(config),
            List.copyOf(registry.getBeansOfType(OrderValidator.class).values()),
            List.copyOf(registry.getBeansOfType(OrderLifecycleBehavior.class).values()),
            new EventSink() {
              /**
               * Capture actual scenario accounting and route the resulting report to its order
               * evaluator.
               *
               * @param order order supplied for this operation
               * @param family family supplied for this operation
               * @param execution execution supplied for this operation
               * @param reason reason supplied for this operation
               * @param quantity quantity supplied for this operation
               * @param price price supplied for this operation
               * @param trade trade supplied for this operation
               * @param time time supplied for this operation
               */
              public void report(
                  OrderRecord order,
                  int family,
                  int execution,
                  int reason,
                  long quantity,
                  long price,
                  long trade,
                  long time) {
                capture(order, family, execution, reason, quantity, price);
              }

              /**
               * Clear the changed-book marker after this isolated execution; no live browser feed
               * is published.
               *
               * @param instrument instrument supplied for this operation
               * @param book book supplied for this operation
               * @param time time supplied for this operation
               */
              public void depth(int instrument, OrderBook book, long time) {
                book.isDirty = false;
              }

              /**
               * Ignore control notifications in this isolated warm-up or scenario sink.
               *
               * @param family family supplied for this operation
               * @param correlation correlation supplied for this operation
               * @param time time supplied for this operation
               */
              public void control(int family, long correlation, long time) {}
            },
            4096,
            65536);
    engine.inspection =
        new com.replayexchange.matchingengine.service.ExchangeInspectionService(engine);
    engine.start();
  }

  /**
   * Return production owner-thread evidence for a scenario identity, without exposing mutable
   * books.
   *
   * @param session session supplied for this operation
   * @param clientId client id supplied for this operation
   * @return an owner-thread snapshot of order accounting, queue membership and processing decisions
   */
  public synchronized Map<String, Object> inspect(String session, String clientId) {
    int sessionId = sessionsByName.get(session);
    return engine.inspection.snapshot(
        sessionId, idsByIdentity.getOrDefault(new Identity(sessionId, clientId), 0L));
  }

  /**
   * Same submission/evaluator API as FixClient; algorithms need no adapter-specific branches.
   *
   * @return the order submission and report-evaluation coordinator
   */
  public OrderRunner runner() {
    return runner;
  }

  /**
   * Encode once and invoke the real matching pipeline; numeric IDs are assigned without hashing
   * collisions.
   *
   * @param request request supplied for this operation
   */
  public synchronized void send(OrderRequest request) {
    if (isClosed) throw new IllegalStateException("Exchange closed");
    Integer session = sessionsByName.get(request.session());
    if (session == null || !request.version().equals(versionsBySession.get(session)))
      throw new IllegalArgumentException("Unknown session/version");
    var identity = new Identity(session, request.clientId());
    long id = idsByIdentity.computeIfAbsent(identity, ignored -> ++nextIdentity);
    requestsById.put(id, request);
    String original = request.tags().get(41);
    long originalId =
        original == null
            ? 0
            : idsByIdentity.computeIfAbsent(
                new Identity(session, original), ignored -> ++nextIdentity);
    OrderCommandEncoder.encode(
        request,
        buffer,
        session,
        instrumentsBySymbol.getOrDefault(request.tags().get(55), 49),
        id,
        originalId,
        clock.simTimeMs());
    engine.onOrderCommand(buffer, 0, false);
  }

  /**
   * Advance expirations deterministically. Session end uses the engine's real EOD cancellation
   * behavior.
   *
   * @param time time supplied for this operation
   */
  public synchronized void advance(Instant time) {
    if (isClosed || time.toEpochMilli() < clock.simTimeMs())
      throw new IllegalArgumentException("Clock must advance on an open exchange");
    clock.writeClock(Math.min(time.toEpochMilli(), endTime), false, (byte) 1);
    engine.onClock();
    if (time.toEpochMilli() >= endTime) engine.end();
  }

  /**
   * Immutable canonical report history for aggregate strategy analysis, including fills after a
   * resting checkpoint.
   *
   * @return reports result
   */
  public synchronized List<Map<Integer, String>> reports() {
    return List.copyOf(reports);
  }

  /**
   * Project engine accounting into explicit tags; wire protocol tests must instead use FixClient's
   * untouched reports.
   *
   * @param order order supplied for this operation
   * @param family family supplied for this operation
   * @param execution execution supplied for this operation
   * @param reason reason supplied for this operation
   * @param lastQuantity last quantity supplied for this operation
   * @param lastPrice last price supplied for this operation
   */
  private void capture(
      OrderRecord order, int family, int execution, int reason, long lastQuantity, long lastPrice) {
    var request = requestsById.get(order.clOrdId);
    if (request == null) return;
    boolean is42 = request.version().equals("FIX.4.2");
    var tags = new LinkedHashMap<Integer, String>();
    tags.put(35, family == 7 ? "9" : "8");
    tags.put(11, request.clientId());
    tags.put(37, order.orderId > 0 ? Long.toString(order.orderId) : "NONE");
    tags.put(39, String.valueOf((char) order.status));
    if (request.tags().containsKey(41)) tags.put(41, request.tags().get(41));
    if (family == 7) {
      tags.put(434, execution == 'F' ? "1" : "2");
      tags.put(
          102,
          Integer.toString(
              reason == 5 ? 1 : reason == 4 ? 0 : reason == 6 ? (is42 ? 2 : 6) : (is42 ? 2 : 99)));
    } else {
      tags.put(17, Long.toString(++nextExecution));
      tags.put(
          150,
          String.valueOf(
              (char) (is42 && execution == 'F' ? (order.leavesQty == 0 ? '2' : '1') : execution)));
      if (is42) {
        tags.put(20, "0");
        if (execution == '5') tags.put(39, "5");
      }
      tags.put(14, Long.toString(order.cumQty));
      tags.put(151, Long.toString(order.leavesQty));
      tags.put(6, BigDecimal.valueOf(order.averagePrice, 2).toPlainString());
      if (lastQuantity > 0) {
        tags.put(32, Long.toString(lastQuantity));
        tags.put(31, BigDecimal.valueOf(lastPrice, 2).toPlainString());
      }
      if (execution == '8') tags.put(103, Integer.toString(is42 && reason > 8 ? 0 : reason));
    }
    var report = Map.copyOf(tags);
    reports.add(report);
    runner.receive(namesBySession.get(order.sessionId), report);
  }

  /**
   * Release Spring registry and fail pending expectations; books are isolated from the running UI
   * backend.
   */
  public synchronized void close() {
    isClosed = true;
    runner.close();
    registry.close();
  }
}
