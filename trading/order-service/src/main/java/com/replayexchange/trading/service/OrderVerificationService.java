package com.replayexchange.trading.service;

import com.fasterxml.jackson.databind.*;
import com.replayexchange.common.codec.ExecutionInstructions;
import com.replayexchange.common.config.ConfigurationFiles;
import com.replayexchange.sdk.client.FixClient;
import com.replayexchange.sdk.execution.ExpectedReport;
import com.replayexchange.sdk.execution.OrderExpectation;
import com.replayexchange.sdk.execution.OrderRequest;
import com.replayexchange.trading.dto.VerificationRequest;
import com.replayexchange.verification.service.evaluation.ExchangeStateEvaluator;
import jakarta.annotation.PreDestroy;
import java.net.URI;
import java.net.http.*;
import java.nio.file.Path;
import java.time.*;
import java.util.*;
import java.util.concurrent.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import quickfix.*;

/**
 * Sends explicit per-order expectations over real FIX, retaining sent/engine/returned evidence
 * together.
 */
@Service
public final class OrderVerificationService implements AutoCloseable {
  private record SessionDefinition(int id, String version) {}

  private final Map<String, SessionDefinition> definitions = new LinkedHashMap<>();
  private final LinkedHashMap<String, Map<String, Object>> records = new LinkedHashMap<>();
  private final Map<String, String> latestRecordByIdentity = new HashMap<>();
  private final FixClient client;
  private final String inspectionUrl;
  private final ObjectMapper mapper = new ObjectMapper();
  private final HttpClient http =
      HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(2)).build();
  private final ExecutorService evaluations = Executors.newVirtualThreadPerTaskExecutor();

  /**
   * Read configured sessions and start reconnecting; readiness remains false until actual FIX
   * logon.
   *
   * @param configDirectory config directory supplied for this operation
   * @param storeDirectory store directory supplied for this operation
   * @param inspectionUrl inspection url supplied for this operation
   */
  public OrderVerificationService(
      @Value("${replay-exchange.config-dir}") String configDirectory,
      @Value("${replay-exchange.verification-store-dir}") String storeDirectory,
      @Value("${replay-exchange.inspection-url}") String inspectionUrl)
      throws Exception {
    this.inspectionUrl = inspectionUrl;
    var configuration =
        new ConfigurationFiles(Path.of(configDirectory)).read("fix-sessions.yml").path("fix");
    var settings = new SessionSettings();
    var defaults = new quickfix.Dictionary();
    defaults.setString("ConnectionType", "initiator");
    defaults.setString("NonStopSession", "Y");
    defaults.setString("SocketConnectHost", "127.0.0.1");
    defaults.setString("SocketConnectPort", configuration.path("port").asText());
    defaults.setString("FileStorePath", Path.of(storeDirectory).toAbsolutePath().toString());
    defaults.setString("ReconnectInterval", "2");
    defaults.setString("UseDataDictionary", "Y");
    settings.set(defaults);
    var aliases = new LinkedHashMap<String, SessionID>();
    for (var definition : configuration.path("sessions")) {
      String name = definition.path("name").asText(),
          version = "FIX." + definition.path("fix-version").asText();
      var id =
          new SessionID(
              version,
              definition.path("sender-comp-id").asText(),
              definition.path("target-comp-id").asText());
      var sessionSettings = new quickfix.Dictionary();
      sessionSettings.setString("HeartBtInt", definition.path("heartbeat-s").asText("30"));
      settings.set(id, sessionSettings);
      aliases.put(name, id);
      definitions.put(name, new SessionDefinition(definition.path("id").asInt(), version));
    }
    client = new FixClient(settings, aliases);
    client.observeReports(this::recordReport);
    client.start();
  }

  /**
   * Register the complete expected outcome before transmitting; return a trace identity
   * immediately.
   *
   * @param input wire fields and explicit report/location expectations
   * @return recorded submission, initially WAITING; polling exposes PASS only after both checks
   *     succeed
   */
  public synchronized Map<String, Object> submit(VerificationRequest input) {
    return submitInternal(input, false);
  }

  /**
   * Submit composed trading blocks without assuming a resting quantity or a future fill amount.
   *
   * @param request validated application fields
   * @param cumulative previously executed quantity for cancel/replace
   * @return trace registered before FIX send
   */
  public synchronized Map<String, Object> submitTrading(OrderRequest request, long cumulative) {
    return submitInternal(
        new VerificationRequest(
            request.session(),
            request.tags(),
            Map.of(),
            Set.of(),
            Long.parseLong(request.tags().get(38)),
            cumulative,
            "4".equals(request.tags().get(59)),
            "AUTO"),
        true);
  }

  /** Resolve the configured protocol for a named trading connection. */
  public String version(String session) {
    var definition = definitions.get(session);
    if (definition == null) throw new IllegalArgumentException("Unknown trading connection");
    if (!client.connections().getOrDefault(session, false))
      throw new IllegalStateException("Connection is not logged on");
    return definition.version();
  }

  /** Obtain fresh owner-thread state for validating replacements and cancellations. */
  public JsonNode inspect(String session, String clientId) {
    var definition = definitions.get(session);
    if (definition == null) throw new IllegalArgumentException("Unknown trading connection");
    try {
      return readEvidence(definition.id(), clientId);
    } catch (Exception failure) {
      throw new IllegalStateException("Exchange inspection unavailable", failure);
    }
  }

  /**
   * Resolve the exact original identity submitted by this connection; never guess across sessions.
   */
  @SuppressWarnings("unchecked")
  public synchronized Map<Integer, String> original(String session, String clientId) {
    var record = records.get(latestRecordByIdentity.get(session + ":" + clientId));
    if (record == null)
      throw new IllegalArgumentException(
          "Original client order ID was not submitted on this connection");
    return (Map<Integer, String>) record.get("sent");
  }

  private synchronized Map<String, Object> submitInternal(
      VerificationRequest input, boolean automatic) {
    var session = definitions.get(input.session());
    if (session == null) throw new IllegalArgumentException("Unknown session");
    if (!automatic
        && !Set.of("ACTIVE", "TERMINAL", "REJECTED", "UNCHANGED")
            .contains(input.expectedLocation()))
      throw new IllegalArgumentException("Expected location is required");
    if (!automatic
        && (input.expectedTags() == null
            || !input.expectedTags().containsKey(35)
            || (!input.expectedTags().containsKey(39) && !input.expectedTags().containsKey(102))))
      throw new IllegalArgumentException(
          "Expected response type and status/reject reason are required");
    var request = new OrderRequest(input.session(), session.version(), input.tags());
    if (!Set.of("D", "G", "F", "H").contains(request.tags().get(35)))
      throw new IllegalArgumentException("Choose D, G, F or H");
    for (int protectedTag : new int[] {8, 9, 10, 34, 49, 56, 52})
      if (request.tags().containsKey(protectedTag))
        throw new IllegalArgumentException("Session-owned tag " + protectedTag);
    var expectation =
        new OrderExpectation(
            new ExpectedReport(
                input.expectedTags(), input.absentTags() == null ? Set.of() : input.absentTags()),
            input.initialCumulative(),
            input.quantity(),
            input.isFillOrKill());
    String identity = input.session() + ":" + request.clientId();
    String previousKey = latestRecordByIdentity.get(identity);
    boolean isExpectedDuplicate =
        input.expectedLocation().equals("REJECTED")
            || (input.expectedLocation().equals("UNCHANGED")
                && "9".equals(input.expectedTags().get(35)));
    if (previousKey != null
        && ((!request.tags().get(35).equals("H") && !isExpectedDuplicate)
            || records.get(previousKey).get("status").equals("WAITING")))
      throw new IllegalArgumentException(
          "Client order ID already submitted or still awaiting verification");
    String key = identity + ":" + UUID.randomUUID();
    if (records.size() >= 1000)
      throw new IllegalStateException(
          "Workbench limit reached; restart verification after exporting evidence");
    final JsonNode baseline;
    try {
      baseline = readEvidence(session.id(), request.clientId());
    } catch (Exception failure) {
      throw new IllegalStateException("Cannot establish engine evidence before sending", failure);
    }
    var record = new LinkedHashMap<String, Object>();
    record.put("id", key);
    record.put("session", input.session());
    record.put("clientId", request.clientId());
    record.put("sentAt", Instant.now().toString());
    record.put("sent", request.tags());
    record.put("expected", input);
    record.put("status", "WAITING");
    record.put("returned", new ArrayList<Map<Integer, String>>());
    record.put("errors", List.of());
    records.put(key, record);
    latestRecordByIdentity.put(identity, key);
    var report =
        client.runner().submit(request, expectation, Duration.ofSeconds(10), isExpectedDuplicate);
    evaluations.submit(
        () ->
            evaluate(
                key, session.id(), request.clientId(), input.expectedLocation(), baseline, report));
    return Map.copyOf(record);
  }

  /**
   * Keep later unsolicited fills visible without rewriting a previously verified command
   * checkpoint.
   *
   * @param session session supplied for this operation
   * @param tags tags supplied for this operation
   */
  @SuppressWarnings("unchecked")
  private synchronized void recordReport(String session, Map<Integer, String> tags) {
    var record = records.get(latestRecordByIdentity.get(session + ":" + tags.get(11)));
    if (record == null) return;
    var reports = (List<Map<Integer, String>>) record.get("returned");
    if (reports.size() < 1000) reports.add(tags);
    String recordId = (String) record.get("id");
    evaluations.submit(
        () -> refreshCurrentState(recordId, definitions.get(session).id(), tags.get(11)));
  }

  /**
   * Refresh current accounting after later fills without rewriting the original command checkpoint.
   *
   * @param recordId record id supplied for this operation
   * @param sessionId session id supplied for this operation
   * @param clientId client id supplied for this operation
   */
  private void refreshCurrentState(String recordId, int sessionId, String clientId) {
    try {
      JsonNode evidence = readEvidence(sessionId, clientId);
      synchronized (this) {
        var record = records.get(recordId);
        var previous = (JsonNode) record.get("currentExchange");
        if (previous == null
            || evidence.path("observation").asLong() > previous.path("observation").asLong()) {
          record.put("currentExchange", evidence);
          if (evidence.path("invariantErrors").isEmpty()) record.remove("currentStateError");
          else record.put("currentStateError", evidence.path("invariantErrors").toString());
        }
      }
    } catch (Exception failure) {
      if (failure instanceof InterruptedException) Thread.currentThread().interrupt();
      synchronized (this) {
        records
            .get(recordId)
            .put(
                "currentStateError", "Current exchange state unavailable: " + failure.getMessage());
      }
    }
  }

  /**
   * Await a real response and then owner-thread evidence; absence, timeout or disagreement never
   * becomes PASS.
   *
   * @param key key supplied for this operation
   * @param session session supplied for this operation
   * @param clientId client id supplied for this operation
   * @param location location supplied for this operation
   * @param baseline baseline supplied for this operation
   * @param response response supplied for this operation
   */
  private void evaluate(
      String key,
      int session,
      String clientId,
      String location,
      JsonNode baseline,
      CompletableFuture<Map<Integer, String>> response) {
    try {
      var report = response.get(11, TimeUnit.SECONDS);
      JsonNode evidence = null;
      for (int attempt = 0; attempt < 20; attempt++) {
        evidence = readEvidence(session, clientId);
        if (!evidence.path("generation").equals(baseline.path("generation")))
          throw new IllegalStateException("Exchange reset during verification");
        if (evidence.path("receipt").path("sequence").asLong()
            > baseline.path("receipt").path("sequence").asLong()) break;
        if (attempt == 19)
          throw new IllegalStateException("No fresh engine receipt for this command");
        Thread.sleep(25);
      }
      List<String> errors;
      if (location.equals("AUTO")) {
        // A command can acknowledge and fill in one engine turn. Match its final accounting to
        // an actual received report rather than asserting a guessed remaining quantity.
        Map<Integer, String> matching = null;
        var after = evidence.path("receipt").path("after");
        for (int attempt = 0; attempt < 40 && matching == null; attempt++) {
          synchronized (this) {
            @SuppressWarnings("unchecked")
            var reports = (List<Map<Integer, String>>) records.get(key).get("returned");
            for (var candidate : reports) {
              if ("9".equals(candidate.get(35))
                  || "8".equals(candidate.get(39))
                  || (Long.toString(after.path("cumQty").asLong()).equals(candidate.get(14))
                      && Long.toString(after.path("leavesQty").asLong())
                          .equals(candidate.get(151)))) matching = candidate;
            }
          }
          if (matching == null) Thread.sleep(25);
        }
        if (matching == null)
          throw new IllegalStateException("No FIX report matches the command accounting");
        report = matching;
        String actualLocation =
            "9".equals(report.get(35))
                ? "UNCHANGED"
                : "8".equals(report.get(39))
                    ? "REJECTED"
                    : after.path("isActive").asBoolean() ? "ACTIVE" : "TERMINAL";
        errors =
            new ArrayList<>(
                new ExchangeStateEvaluator().differences(evidence, report, actualLocation));
        if (actualLocation.equals("REJECTED") || "9".equals(report.get(35)))
          errors.add(
              "Exchange rejected the request: "
                  + report.getOrDefault(
                      58,
                      "reason " + report.getOrDefault(103, report.getOrDefault(102, "unknown"))));
      } else errors = new ExchangeStateEvaluator().differences(evidence, report, location);
      synchronized (this) {
        var record = records.get(key);
        record.put("exchange", evidence);
        record.put("errors", errors);
        record.put("status", errors.isEmpty() ? "PASS" : "FAIL");
        record.put("checkedAt", Instant.now().toString());
      }
    } catch (Exception failure) {
      if (failure instanceof InterruptedException) Thread.currentThread().interrupt();
      // Failed report checks still need a visible exchange trail for diagnosis; never promote it to
      // PASS.
      JsonNode failedEvidence = null;
      try {
        failedEvidence = readEvidence(session, clientId);
      } catch (Exception inspectionFailure) {
        failure.addSuppressed(inspectionFailure);
      }
      synchronized (this) {
        var record = records.get(key);
        if (failedEvidence != null && failedEvidence.path("receipt").path("steps").isArray())
          record.put("exchange", failedEvidence);
        record.put("status", "FAIL");
        record.put(
            "errors",
            List.of(
                failure.getCause() == null ? failure.toString() : failure.getCause().toString()));
      }
    }
  }

  /**
   * Fetch owner-thread evidence before/after submission so a reused status identity cannot pass on
   * an old receipt.
   *
   * @param session session supplied for this operation
   * @param clientId client id supplied for this operation
   * @return read evidence result
   */
  private JsonNode readEvidence(int session, String clientId) throws Exception {
    var request =
        HttpRequest.newBuilder(
                URI.create(
                    inspectionUrl
                        + "/api/inspection/order?sessionId="
                        + session
                        + "&clientKey="
                        + ExecutionInstructions.accountId(clientId)))
            .timeout(Duration.ofSeconds(3))
            .GET()
            .build();
    var result = http.send(request, HttpResponse.BodyHandlers.ofString());
    if (result.statusCode() != 200)
      throw new IllegalStateException("Engine inspection unavailable: " + result.statusCode());
    return mapper.readTree(result.body());
  }

  /**
   * Return detached JSON evidence and counts from the same snapshot, keeping all three columns
   * aligned.
   *
   * @return the current connection and order-verification evidence
   */
  public synchronized JsonNode status() {
    long passed =
        records.values().stream().filter(record -> record.get("status").equals("PASS")).count();
    long failed =
        records.values().stream().filter(record -> record.get("status").equals("FAIL")).count();
    return mapper.valueToTree(
        Map.of(
            "sessions",
            client.connections(),
            "orders",
            List.copyOf(records.values()),
            "sent",
            records.size(),
            "passed",
            passed,
            "failed",
            failed,
            "waiting",
            records.size() - passed - failed));
  }

  /** Stop FIX clients and outstanding evidence waits when the local application exits. */
  @PreDestroy
  public void close() {
    client.close();
    evaluations.shutdownNow();
    http.close();
  }
}
