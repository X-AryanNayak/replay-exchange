package com.replayexchange.marketdata.repository;

import com.fasterxml.jackson.databind.JsonNode;
import com.replayexchange.common.config.ConfigurationFiles;
import java.nio.file.Path;
import java.util.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Combines configured sessions with gateway telemetry; configuration never implies connectivity.
 */
@Component
public class SessionStatusStore {
  private final Map<Integer, JsonNode> definitionsById = new LinkedHashMap<>();
  private final Map<Integer, JsonNode> telemetryById = new HashMap<>();
  private final OrderHistoryStore orderHistoryStore;

  /**
   * Load and validate session identities before serving history.
   *
   * @param directory YAML root
   * @param orderHistoryStore counters
   * @throws java.io.IOException unreadable config
   */
  public SessionStatusStore(
      @Value("${replay-exchange.config-dir}") String directory, OrderHistoryStore orderHistoryStore)
      throws java.io.IOException {
    this.orderHistoryStore = orderHistoryStore;
    var sessions =
        new ConfigurationFiles(Path.of(directory))
            .read("fix-sessions.yml")
            .path("fix")
            .path("sessions");
    Set<String> pairs = new HashSet<>();
    for (var session : sessions) {
      int id = session.path("id").asInt();
      String version = session.path("fix-version").asText();
      String pair =
          version
              + ":"
              + session.path("sender-comp-id").asText()
              + ":"
              + session.path("target-comp-id").asText();
      if (id < 1
          || id > 10
          || definitionsById.put(id, session) != null
          || !pairs.add(pair)
          || (!version.equals("4.2") && !version.equals("4.4"))
          || session.path("heartbeat-s").asInt() <= 0)
        throw new IllegalArgumentException("Invalid or duplicate FIX session");
    }
    if (definitionsById.isEmpty())
      throw new IllegalArgumentException("At least one configured session required");
  }

  /**
   * Update a configured session.
   *
   * @param message telemetry
   */
  public synchronized void accept(JsonNode message) {
    int id = message.path("sessionId").asInt();
    if (!definitionsById.containsKey(id))
      throw new IllegalArgumentException("Unknown telemetry session");
    telemetryById.put(id, message.deepCopy());
  }

  /**
   * Read configuration, telemetry and current counters.
   *
   * @return session rows
   */
  public synchronized List<Map<String, Object>> snapshot() {
    List<Map<String, Object>> sessions = new ArrayList<>();
    definitionsById.forEach(
        (id, definition) ->
            sessions.add(
                Map.of(
                    "id",
                    id,
                    "configuration",
                    definition,
                    "telemetry",
                    telemetryById.containsKey(id)
                        ? telemetryById.get(id)
                        : Map.of("state", "DISCONNECTED"),
                    "counters",
                    orderHistoryStore.counters(id))));
    return sessions;
  }
}
