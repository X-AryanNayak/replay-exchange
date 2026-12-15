package com.replayexchange.ordergateway.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.replayexchange.common.codec.ExecutionInstructions;
import com.replayexchange.common.codec.OrderCommandCodec;
import com.replayexchange.common.codec.OrderCommandMapper;
import com.replayexchange.common.codec.OrderHistoryCodec;
import com.replayexchange.common.config.ConfigurationFiles;
import com.replayexchange.common.model.ExecutionEvent;
import com.replayexchange.common.repository.sharedmemory.EventReader;
import com.replayexchange.common.repository.sharedmemory.SharedClockView;
import com.replayexchange.common.repository.sharedmemory.SharedInstrumentTable;
import com.replayexchange.common.repository.sharedmemory.SharedMemoryConnection;
import com.replayexchange.ordergateway.model.GatewaySession;
import jakarta.annotation.PreDestroy;
import java.nio.channels.*;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import org.agrona.concurrent.UnsafeBuffer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import quickfix.*;

/**
 * Local FIX acceptor. One owned worker writes the gateway SPSC pipe and reads engine reports.
 * QuickFIX/J handles the session protocol; the matching engine alone decides order
 * acceptance/fills. Any lost event or saturated command queue makes the gateway unavailable rather
 * than silently losing orders.
 */
@Service
public final class OrderGatewayService extends ApplicationAdapter implements AutoCloseable {
  private record Identity(int session, long key) {}

  private record Request(GatewaySession session, Map<Integer, String> tags, String raw) {}

  private final Map<SessionID, GatewaySession> sessions = new ConcurrentHashMap<>();
  private final Map<Integer, GatewaySession> sessionsById = new ConcurrentHashMap<>();
  private final Map<Identity, Request> requests = new ConcurrentHashMap<>();
  private final Map<Identity, ArrayDeque<Request>> attemptsByIdentity = new HashMap<>();
  private final Map<Identity, String> namesByIdentity = new ConcurrentHashMap<>();
  private final ArrayBlockingQueue<Runnable> pending = new ArrayBlockingQueue<>(10000);
  private final ConcurrentLinkedDeque<Map<String, Object>> messages = new ConcurrentLinkedDeque<>();
  private final ObjectMapper mapper = new ObjectMapper();
  private final SharedMemoryConnection connection;
  private final SharedClockView clock;
  private final SharedInstrumentTable instruments;
  private final org.agrona.concurrent.ringbuffer.OneToOneRingBuffer pipe;
  private final EventReader eventReader;
  private final SocketAcceptor acceptor;
  private final Thread worker;
  private final FileChannel leaseChannel;
  private final FileLock writerLease;
  private volatile boolean isRunning = true;
  private volatile String failure;

  /**
   * Attach to initialized shared memory, reserve its sole gateway writer, and start configured
   * local sessions.
   *
   * @param configDirectory shared business configuration
   * @param sharedMemoryDirectory current exchange generation
   * @param storeDirectory persistent FIX session sequence records
   * @throws Exception invalid configuration, duplicate gateway, unavailable shared memory or
   *     occupied FIX port
   */
  public OrderGatewayService(
      @Value("${replay-exchange.config-dir}") String configDirectory,
      @Value("${replay-exchange.shm-dir}") String sharedMemoryDirectory,
      @Value("${replay-exchange.fix-store-dir}") String storeDirectory)
      throws Exception {
    var directory = Path.of(sharedMemoryDirectory);
    leaseChannel =
        FileChannel.open(
            directory.resolve("gateway-writer.lock"),
            StandardOpenOption.CREATE,
            StandardOpenOption.WRITE);
    writerLease = leaseChannel.tryLock();
    if (writerLease == null) {
      leaseChannel.close();
      throw new IllegalStateException("Another gateway owns the command pipe");
    }
    connection = new SharedMemoryConnection(directory);
    clock = new SharedClockView(connection.buffer("clock.dat"));
    instruments = new SharedInstrumentTable(connection.buffer("instruments.dat"));
    pipe = connection.pipe("pipe_gateway.dat");
    eventReader = new EventReader(connection);
    var configuration =
        new ConfigurationFiles(Path.of(configDirectory)).read("fix-sessions.yml").path("fix");
    var settings = new SessionSettings();
    var defaults = new quickfix.Dictionary();
    defaults.setString("ConnectionType", "acceptor");
    defaults.setString("NonStopSession", "Y");
    defaults.setString("SocketAcceptAddress", "127.0.0.1");
    defaults.setString("SocketAcceptPort", configuration.path("port").asText("9876"));
    defaults.setString("FileStorePath", Path.of(storeDirectory).toAbsolutePath().toString());
    defaults.setString("UseDataDictionary", "Y");
    settings.set(defaults);
    for (var definition : configuration.path("sessions")) {
      var sessionId =
          new SessionID(
              "FIX." + definition.path("fix-version").asText(),
              definition.path("target-comp-id").asText(),
              definition.path("sender-comp-id").asText());
      var session =
          new GatewaySession(
              definition.path("id").asInt(),
              definition.path("name").asText(),
              sessionId,
              definition.path("accounts").path(0).asText(),
              definition.path("heartbeat-s").asInt());
      sessions.put(sessionId, session);
      sessionsById.put(session.id(), session);
      settings.set(sessionId, new quickfix.Dictionary());
    }
    acceptor =
        new SocketAcceptor(
            this,
            new FileStoreFactory(settings),
            settings,
            new SLF4JLogFactory(settings),
            new DefaultMessageFactory());
    worker = new Thread(this::run, "gateway-command-and-report-worker");
    worker.setDaemon(true);
    worker.start();
    try {
      acceptor.start();
    } catch (Exception startupFailure) {
      close();
      throw startupFailure;
    }
  }

  /**
   * Receive a structurally valid FIX application message; queue its command without writing the
   * SPSC pipe here.
   *
   * @param message message supplied for this operation
   * @param sessionId session id supplied for this operation
   */
  @Override
  public void fromApp(Message message, SessionID sessionId)
      throws FieldNotFound, IncorrectDataFormat, IncorrectTagValue, UnsupportedMessageType {
    if (failure != null) throw new UnsupportedMessageType();
    String kind = message.getHeader().getString(35);
    var session = sessions.get(sessionId);
    if (!Set.of("D", "G", "F", "H").contains(kind)) {
      var rejection = new DefaultMessageFactory().create(sessionId.getBeginString(), "j");
      rejection.setString(372, kind);
      rejection.setInt(380, 3);
      rejection.setString(58, "Unsupported application message");
      try {
        Session.sendToTarget(rejection, sessionId);
      } catch (SessionNotFound exception) {
        throw new IllegalStateException(exception);
      }
      return;
    }
    var tags = new LinkedHashMap<Integer, String>();
    tags.put(35, kind);
    message
        .iterator()
        .forEachRemaining(field -> tags.put(field.getTag(), field.getObject().toString()));
    for (int required : new int[] {11, 55, 54})
      if (!tags.containsKey(required)) throw new FieldNotFound(required);
    if ((kind.equals("D") || kind.equals("G")) && !tags.containsKey(40))
      throw new FieldNotFound(40);
    if ((kind.equals("D") || kind.equals("G")) && !tags.containsKey(38))
      throw new FieldNotFound(38);
    if ((kind.equals("G") || kind.equals("F")) && !tags.containsKey(41))
      throw new FieldNotFound(41);
    tags.putIfAbsent(1, session.defaultAccount());
    var request = new Request(session, Map.copyOf(tags), message.toString());
    enqueue(() -> submit(request));
  }

  /**
   * Publish connection telemetry through the engine-owned broadcast path.
   *
   * @param sessionId session id supplied for this operation
   */
  @Override
  public void onLogon(SessionID sessionId) {
    telemetry(sessionId, "CONNECTED");
  }

  /**
   * Notify disconnect policies on the same ordered command pipe before reporting the session
   * offline.
   *
   * @param sessionId session id supplied for this operation
   */
  @Override
  public void onLogout(SessionID sessionId) {
    var session = sessions.get(sessionId);
    if (session == null || !isRunning) return;
    enqueue(
        () -> {
          var buffer = new UnsafeBuffer(new byte[160]);
          OrderCommandCodec.encode(
              buffer,
              0,
              5,
              session.id(),
              0,
              0,
              0,
              0,
              0,
              0,
              0,
              0,
              0,
              0,
              0,
              clock.simTimeMs(),
              0,
              0,
              0,
              0,
              0);
          write(1, buffer, 160);
        });
    telemetry(sessionId, "DISCONNECTED");
  }

  /**
   * Capture sent messages after QuickFIX/J has assigned session headers.
   *
   * @param message message supplied for this operation
   * @param sessionId session id supplied for this operation
   */
  @Override
  public void toApp(Message message, SessionID sessionId) throws DoNotSend {
    recordWire(message, sessionId, "OUT");
  }

  /**
   * Capture administrative traffic separately from business reports.
   *
   * @param message message supplied for this operation
   * @param sessionId session id supplied for this operation
   */
  @Override
  public void toAdmin(Message message, SessionID sessionId) {
    recordWire(message, sessionId, "OUT");
  }

  /**
   * Capture inbound administrative traffic without replacing QuickFIX/J's session validation.
   *
   * @param message message supplied for this operation
   * @param sessionId session id supplied for this operation
   */
  @Override
  public void fromAdmin(Message message, SessionID sessionId) {
    recordWire(message, sessionId, "IN");
  }

  /**
   * Bind a stable identity; collisions are an explicit failure rather than an alias to another
   * order.
   *
   * @param session session supplied for this operation
   * @param clientId client id supplied for this operation
   * @return identity result
   */
  private long identity(int session, String clientId) {
    long key = ExecutionInstructions.accountId(clientId);
    var identity = new Identity(session, key);
    String existing = namesByIdentity.putIfAbsent(identity, clientId);
    if (existing != null && !existing.equals(clientId))
      throw new IllegalStateException("Client identity collision");
    return key;
  }

  /**
   * Encode and enqueue one complete business command; readable request metadata is retained for the
   * response.
   *
   * @param request request supplied for this operation
   */
  private void submit(Request request) {
    var tags = request.tags();
    int session = request.session().id();
    long clientKey = identity(session, tags.get(11));
    long original = tags.containsKey(41) ? identity(session, tags.get(41)) : 0;
    if (requests.size() >= 200000 && !requests.containsKey(new Identity(session, clientKey)))
      throw new IllegalStateException("Gateway request capacity reached; reset the run");
    requests.putIfAbsent(new Identity(session, clientKey), request);
    attemptsByIdentity
        .computeIfAbsent(new Identity(session, clientKey), ignored -> new ArrayDeque<>())
        .addLast(request);
    int instrument = -1;
    for (int index = 0; index < instruments.count(); index++)
      if (instruments.symbol(index).equals(tags.get(55))) {
        instrument = index;
        break;
      }
    var buffer = new UnsafeBuffer(new byte[160]);
    OrderCommandMapper.encode(
        tags, session, instrument, clientKey, original, clock.simTimeMs(), buffer);
    record(
        Map.of(
            "kind",
            "message",
            "sessionId",
            session,
            "direction",
            "IN",
            "msgType",
            tags.get(35),
            "clOrdId",
            tags.get(11),
            "raw",
            request.raw(),
            "simTimeMs",
            clock.simTimeMs()));
    write(1, buffer, 160);
  }

  /**
   * Maintain the single-writer contract and surface missing execution reports on any broadcast
   * loss.
   */
  private void run() {
    try {
      while (isRunning) {
        for (int count = 0; count < 50; count++) {
          var task = pending.poll();
          if (task == null) break;
          task.run();
        }
        int received = eventReader.poll(this::onExecution, depth -> {}, history -> {});
        if (received == 0) Thread.sleep(1);
      }
    } catch (InterruptedException interrupted) {
      Thread.currentThread().interrupt();
    } catch (Exception problem) {
      failure = problem.toString();
      isRunning = false;
      for (var session : sessions.keySet()) {
        try {
          var active = Session.lookupSession(session);
          if (active != null) active.disconnect("Gateway evidence incomplete", false);
        } catch (Exception ignored) {
        }
      }
    }
  }

  /**
   * Send actual participant reports and publish searchable identities for the market-data read
   * model.
   *
   * @param event event supplied for this operation
   */
  private void onExecution(ExecutionEvent event) {
    if (event.eventType() == 6) {
      requests.clear();
      attemptsByIdentity.clear();
      namesByIdentity.clear();
      messages.clear();
      for (var session : sessions.keySet())
        telemetry(
            session, Session.lookupSession(session).isLoggedOn() ? "CONNECTED" : "DISCONNECTED");
      return;
    }
    if (event.sessionId() <= 0 || !Set.of(1, 2, 7).contains(event.eventType())) return;
    var identity = new Identity(event.sessionId(), event.clOrdIdHash());
    var request = requests.get(identity);
    var attempts = attemptsByIdentity.get(identity);
    // A duplicate attempt must echo its own fields, while later passive fills retain the admitted
    // order's fields.
    if (attempts != null && !attempts.isEmpty() && isPrimaryResponse(event, attempts.peekFirst())) {
      request = attempts.removeFirst();
      if (attempts.isEmpty()) attemptsByIdentity.remove(identity);
    }
    if (request == null)
      throw new IllegalStateException("Execution has no gateway request identity");
    var outbound =
        FixReportService.report(
            event, request.tags(), request.session().sessionId().getBeginString());
    try {
      if (!Session.sendToTarget(outbound, request.session().sessionId()))
        throw new IllegalStateException("Execution could not be delivered");
    } catch (SessionNotFound problem) {
      throw new IllegalStateException(problem);
    }
    if (event.eventType() != 7) {
      var metadata = new LinkedHashMap<String, Object>();
      metadata.put("kind", "order");
      metadata.put("sessionId", event.sessionId());
      metadata.put("orderId", event.orderId());
      metadata.put("clOrdId", request.tags().get(11));
      metadata.put("origClOrdId", request.tags().getOrDefault(41, ""));
      metadata.put("symbol", request.tags().get(55));
      metadata.put("side", request.tags().get(54));
      metadata.put("messageType", request.tags().get(35));
      for (var field :
          Map.of(
                  40,
                  "ordType",
                  59,
                  "tif",
                  38,
                  "qty",
                  18,
                  "execInst",
                  111,
                  "maxFloor",
                  110,
                  "minQty")
              .entrySet())
        if (request.tags().containsKey(field.getKey()))
          metadata.put(field.getValue(), request.tags().get(field.getKey()));
      // FIX prices are rupees; screen history uses the same paise units as engine events.
      for (var field : Map.of(44, "price", 99, "stopPrice").entrySet())
        if (request.tags().containsKey(field.getKey()))
          metadata.put(
              field.getValue(),
              new java.math.BigDecimal(request.tags().get(field.getKey())).movePointRight(2));
      metadata.put("rawIn", request.raw());
      metadata.put("simTimeMs", event.simTimeMs());
      record(metadata);
    }
  }

  /**
   * Identify a command's first business response without consuming a later passive trade or expiry.
   *
   * @param event event supplied for this operation
   * @param request request supplied for this operation
   * @return whether is primary response
   */
  private boolean isPrimaryResponse(ExecutionEvent event, Request request) {
    return switch (request.tags().get(35)) {
      case "D" -> event.execType() == '0' || event.execType() == '8';
      case "G" -> event.execType() == '5' || event.eventType() == 7;
      case "F" -> event.execType() == '4' || event.eventType() == 7;
      case "H" -> event.execType() == 'I';
      default -> false;
    };
  }

  /**
   * Preserve bounded raw evidence; publication is serialized by the owned worker.
   *
   * @param message message supplied for this operation
   * @param sessionId session id supplied for this operation
   * @param direction direction supplied for this operation
   */
  private void recordWire(Message message, SessionID sessionId, String direction) {
    var session = sessions.get(sessionId);
    if (session == null || !isRunning) return;
    try {
      var record = new LinkedHashMap<String, Object>();
      record.put("kind", "message");
      record.put("sessionId", session.id());
      record.put("direction", direction);
      record.put("msgType", message.getHeader().getString(35));
      record.put("raw", message.toString());
      record.put("simTimeMs", clock.simTimeMs());
      if (message.isSetField(11)) record.put("clOrdId", message.getString(11));
      if (message.isSetField(37) && !message.getString(37).equals("NONE"))
        record.put("orderId", Long.parseLong(message.getString(37)));
      enqueue(() -> record(record));
    } catch (FieldNotFound problem) {
      throw new IllegalStateException(problem);
    }
  }

  /**
   * Send session facts through the same metadata channel used by FIX history.
   *
   * @param id id supplied for this operation
   * @param state state supplied for this operation
   */
  private void telemetry(SessionID id, String state) {
    var session = sessions.get(id);
    if (session == null || !isRunning) return;
    enqueue(
        () -> {
          try {
            var active = Session.lookupSession(id);
            record(
                Map.of(
                    "kind",
                    "session",
                    "sessionId",
                    session.id(),
                    "state",
                    state,
                    "nextSenderSeqNum",
                    active.getExpectedSenderNum(),
                    "nextTargetSeqNum",
                    active.getExpectedTargetNum(),
                    "lastActivity",
                    clock.simTimeMs()));
          } catch (Exception problem) {
            throw new IllegalStateException(problem);
          }
        });
  }

  /**
   * Serialize metadata to shared memory and keep the newest 1,000 wire records for diagnosis.
   *
   * @param record record supplied for this operation
   */
  private void record(Map<String, Object> record) {
    try {
      var buffer = new UnsafeBuffer(new byte[32768]);
      int length = OrderHistoryCodec.encode(buffer, mapper.writeValueAsString(record));
      write(OrderHistoryCodec.TYPE, buffer, length);
      if (record.get("kind").equals("message")) {
        messages.addLast(Map.copyOf(record));
        while (messages.size() > 1000) messages.pollFirst();
      }
    } catch (java.io.IOException problem) {
      throw new IllegalStateException(problem);
    }
  }

  /**
   * Bound backpressure; a full command pipe cannot silently drop an order or its audit evidence.
   *
   * @param type type supplied for this operation
   * @param buffer buffer supplied for this operation
   * @param length length supplied for this operation
   */
  private void write(int type, UnsafeBuffer buffer, int length) {
    long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(2);
    while (!pipe.write(type, buffer, 0, length)) {
      if (!isRunning || System.nanoTime() > deadline)
        throw new IllegalStateException("Engine command pipe is unavailable");
      java.util.concurrent.locks.LockSupport.parkNanos(100000);
    }
  }

  /**
   * Queue work without allowing multiple callback threads to become SPSC producers.
   *
   * @param task task supplied for this operation
   */
  private void enqueue(Runnable task) {
    if (!isRunning || !pending.offer(task)) {
      failure = "Gateway command queue is unavailable";
      throw new IllegalStateException(failure);
    }
  }

  /**
   * Operational evidence for readiness and diagnosis; true connection state comes from QuickFIX/J.
   *
   * @return the current connection and order-verification evidence
   */
  public Map<String, Object> status() {
    var rows = new ArrayList<Map<String, Object>>();
    for (var session : sessions.values()) {
      var active = Session.lookupSession(session.sessionId());
      rows.add(
          Map.of(
              "id",
              session.id(),
              "name",
              session.name(),
              "isLoggedOn",
              active != null && active.isLoggedOn()));
    }
    return Map.of(
        "isReady",
        isRunning && failure == null,
        "failure",
        failure == null ? "" : failure,
        "pendingCommands",
        pending.size(),
        "sessions",
        rows,
        "messages",
        List.copyOf(messages));
  }

  /** Stop sessions, join the sole writer, then release mappings and the writer lease. */
  @PreDestroy
  public void close() throws Exception {
    isRunning = false;
    acceptor.stop();
    worker.interrupt();
    worker.join(5000);
    connection.close();
    writerLease.release();
    leaseChannel.close();
  }
}
