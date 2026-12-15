package com.replayexchange.sdk.client;

import com.replayexchange.sdk.execution.OrderRequest;
import com.replayexchange.sdk.execution.OrderRunner;
import java.util.*;
import quickfix.*;

/**
 * QuickFIX/J owns logon, heartbeat, sequence recovery, framing and checksum; this adapter owns
 * order correlation.
 */
public final class FixClient extends ApplicationAdapter implements OrderTransport, AutoCloseable {
  private final SocketInitiator initiator;
  private final Map<String, SessionID> sessionsByName;
  private final OrderRunner runner;
  private volatile java.util.function.BiConsumer<String, Map<Integer, String>> reportObserver =
      (session, tags) -> {};

  /**
   * Subscribe to untouched application reports, including later fills after a resting checkpoint.
   *
   * @param observer observer supplied for this operation
   */
  public void observeReports(java.util.function.BiConsumer<String, Map<Integer, String>> observer) {
    reportObserver = Objects.requireNonNull(observer);
  }

  /**
   * Actual authenticated connection state, keyed by the configured readable session name.
   *
   * @return actual logged-on state for each configured FIX session
   */
  public Map<String, Boolean> connections() {
    var connections = new LinkedHashMap<String, Boolean>();
    sessionsByName.forEach(
        (name, id) -> {
          var session = Session.lookupSession(id);
          connections.put(name, session != null && session.isLoggedOn());
        });
    return Map.copyOf(connections);
  }

  /**
   * Build an initiator from explicit session settings and readable aliases.
   *
   * @param settings QuickFIX/J settings including local endpoint and persistent FileStorePath
   * @param sessionsByName alias-to-session map used by OrderRequest.session
   * @throws ConfigError invalid FIX configuration
   */
  public FixClient(SessionSettings settings, Map<String, SessionID> sessionsByName)
      throws ConfigError {
    this.sessionsByName = Map.copyOf(sessionsByName);
    this.runner = new OrderRunner(this);
    if (new HashSet<>(sessionsByName.values()).size() != sessionsByName.size())
      throw new IllegalArgumentException("Session aliases must be unique");
    var configuredSessions = new HashSet<SessionID>();
    settings.sectionIterator().forEachRemaining(configuredSessions::add);
    for (var session : sessionsByName.values())
      if (!configuredSessions.contains(session))
        throw new IllegalArgumentException("Session not configured: " + session);
    initiator =
        new SocketInitiator(
            this,
            new FileStoreFactory(settings),
            settings,
            new SLF4JLogFactory(settings),
            new DefaultMessageFactory());
  }

  /**
   * Start reconnecting asynchronously; submission remains blocked until the actual session is
   * logged on.
   */
  public void start() throws ConfigError, RuntimeError {
    initiator.start();
  }

  /**
   * Shared order submission/evaluation port for scenarios and algorithms.
   *
   * @return the order submission and report-evaluation coordinator
   */
  public OrderRunner runner() {
    return runner;
  }

  /**
   * Require an authenticated FIX session and send application fields without overriding
   * session-owned headers.
   *
   * @param request request supplied for this operation
   */
  public void send(OrderRequest request) throws SessionNotFound {
    var sessionId = sessionsByName.get(request.session());
    if (sessionId == null || !sessionId.getBeginString().equals(request.version()))
      throw new IllegalArgumentException("Unknown session/version");
    var session = Session.lookupSession(sessionId);
    if (session == null || !session.isLoggedOn())
      throw new IllegalStateException("Session is not logged on");
    var message = new DefaultMessageFactory().create(request.version(), request.tags().get(35));
    request
        .tags()
        .forEach(
            (tag, value) -> {
              if (tag != 35) message.setString(tag, value);
            });
    if (!Session.sendToTarget(message, sessionId))
      throw new IllegalStateException("FIX send refused");
  }

  /**
   * Route actual incoming application tags; no reconstructed or expected fields are substituted.
   *
   * @param message message supplied for this operation
   * @param sessionId session id supplied for this operation
   */
  @Override
  public void fromApp(Message message, SessionID sessionId)
      throws FieldNotFound, IncorrectDataFormat, IncorrectTagValue, UnsupportedMessageType {
    var tags = new LinkedHashMap<Integer, String>();
    tags.put(35, message.getHeader().getString(35));
    message
        .iterator()
        .forEachRemaining(field -> tags.put(field.getTag(), field.getObject().toString()));
    var alias = alias(sessionId);
    reportObserver.accept(alias, Map.copyOf(tags));
    if (!tags.containsKey(11))
      runner.failSession(
          alias, new IllegalStateException("Uncorrelated FIX application response: " + message));
    else runner.receive(alias, tags);
  }

  /**
   * Session Reject lacks ClOrdID; fail pending checks instead of guessing which order succeeded.
   *
   * @param message message supplied for this operation
   * @param sessionId session id supplied for this operation
   */
  @Override
  public void fromAdmin(Message message, SessionID sessionId)
      throws FieldNotFound, IncorrectDataFormat, IncorrectTagValue, RejectLogon {
    if (message.getHeader().getString(35).equals("3"))
      runner.failSession(
          alias(sessionId), new IllegalStateException("FIX session reject: " + message));
  }

  /**
   * Transport loss immediately invalidates pending response waits.
   *
   * @param sessionId session id supplied for this operation
   */
  @Override
  public void onLogout(SessionID sessionId) {
    runner.failSession(alias(sessionId), new IllegalStateException("FIX session logged out"));
  }

  /**
   * Resolve only configured identities; an unknown session cannot impersonate another alias.
   *
   * @param sessionId session id supplied for this operation
   * @return alias result
   */
  private String alias(SessionID sessionId) {
    return sessionsByName.entrySet().stream()
        .filter(entry -> entry.getValue().equals(sessionId))
        .map(Map.Entry::getKey)
        .findFirst()
        .orElseThrow();
  }

  /** Logout/stop the client and release every pending evaluation. */
  public void close() {
    initiator.stop();
    runner.close();
  }
}
