package com.replayexchange.marketdata.repository;

import com.fasterxml.jackson.databind.JsonNode;
import com.replayexchange.common.model.ExecutionEvent;
import java.util.*;
import org.springframework.stereotype.Component;

/** Projects canonical reports and preserves readable client-ID chains supplied by the gateway. */
@Component
public class OrderHistoryStore {
  private final Map<Long, ExecutionEvent> ordersById = new LinkedHashMap<>();
  private final Map<Long, List<Object>> eventsByOrderId = new HashMap<>();
  private final Map<Long, JsonNode> metadataByOrderId = new HashMap<>();
  private final Map<String, Set<Long>> orderIdsByAlias = new HashMap<>();
  private final List<ExecutionEvent> executions = new ArrayList<>();
  private final List<JsonNode> messages = new ArrayList<>();

  /** Clear per-run history after RESET; session connection state remains owned by the gateway. */
  public synchronized void reset() {
    ordersById.clear();
    eventsByOrderId.clear();
    metadataByOrderId.clear();
    orderIdsByAlias.clear();
    executions.clear();
    messages.clear();
  }

  /** Current accounting and descriptive metadata. */
  public record OrderView(ExecutionEvent state, JsonNode metadata) {}

  /** Page with total count before slicing. */
  public record Page<T>(List<T> items, int total, int offset, int limit) {}

  /**
   * Append a report and replace current state.
   *
   * @param event execution report
   */
  public synchronized void accept(ExecutionEvent event) {
    if (event.sessionId() <= 0) return;
    if (event.eventType() != 7) ordersById.put(event.orderId(), event);
    eventsByOrderId.computeIfAbsent(event.orderId(), ignored -> new ArrayList<>()).add(event);
    if (event.eventType() != 7) executions.add(event);
  }

  /**
   * Preserve raw records, then index every client-ID alias for cross-session lookup.
   *
   * @param metadata gateway envelope
   */
  public synchronized void metadata(JsonNode metadata) {
    long orderId = metadata.path("orderId").asLong();
    if (metadata.path("kind").asText().equals("message")) messages.add(metadata.deepCopy());
    if (orderId == 0) return;
    eventsByOrderId.computeIfAbsent(orderId, ignored -> new ArrayList<>()).add(metadata.deepCopy());
    if (metadata.path("kind").asText().equals("order")) {
      var prior = metadataByOrderId.get(orderId);
      // Cancel/status messages omit price rules; they must not erase the accepted order
      // description.
      boolean isDescription = Set.of("D", "G").contains(metadata.path("messageType").asText());
      var merged =
          prior != null && !isDescription
              ? (com.fasterxml.jackson.databind.node.ObjectNode) prior.deepCopy()
              : com.fasterxml.jackson.databind.node.JsonNodeFactory.instance.objectNode();
      metadata
          .fields()
          .forEachRemaining(field -> merged.set(field.getKey(), field.getValue().deepCopy()));
      if (!merged.has("tif")) merged.put("tif", "0");
      metadataByOrderId.put(orderId, merged);
      for (String field : List.of("clOrdId", "origClOrdId")) {
        String alias = metadata.path(field).asText();
        if (!alias.isEmpty())
          orderIdsByAlias.computeIfAbsent(alias, ignored -> new LinkedHashSet<>()).add(orderId);
      }
    }
  }

  /**
   * List current orders after filtering, then paginate.
   *
   * @param session owner
   * @param status ASCII status or null
   * @param symbol filter
   * @param side filter
   * @param offset page offset
   * @param limit size
   * @return matching page
   */
  public synchronized Page<OrderView> orders(
      int session, Integer status, String symbol, String side, int offset, int limit) {
    List<OrderView> rows = new ArrayList<>();
    for (var event : ordersById.values()) {
      JsonNode metadata = metadataByOrderId.get(event.orderId());
      if (event.sessionId() != session || (status != null && status != event.ordStatus())) continue;
      if (!symbol.isEmpty()
          && (metadata == null || !symbol.equals(metadata.path("symbol").asText()))) continue;
      if (!side.isEmpty() && (metadata == null || !side.equals(metadata.path("side").asText())))
        continue;
      rows.add(new OrderView(event, metadata));
    }
    return page(rows, offset, limit);
  }

  /**
   * Search exact chain aliases or engine IDs.
   *
   * @param query ID
   * @return matching rows
   */
  public synchronized List<OrderView> search(String query) {
    Set<Long> ids = new LinkedHashSet<>(orderIdsByAlias.getOrDefault(query, Set.of()));
    try {
      long orderId = Long.parseLong(query);
      if (ordersById.containsKey(orderId)) ids.add(orderId);
    } catch (NumberFormatException ignored) {
      // Textual client IDs are normal.
    }
    return ids.stream()
        .filter(ordersById::containsKey)
        .map(id -> new OrderView(ordersById.get(id), metadataByOrderId.get(id)))
        .toList();
  }

  /**
   * Read the complete timeline.
   *
   * @param orderId engine key
   * @return chronological records
   */
  public synchronized List<Object> events(long orderId) {
    return List.copyOf(eventsByOrderId.getOrDefault(orderId, List.of()));
  }

  /**
   * Read executions or fills.
   *
   * @param session owner
   * @param isFillsOnly filter
   * @param offset offset
   * @param limit size
   * @return page
   */
  public synchronized Page<ExecutionEvent> executions(
      int session, boolean isFillsOnly, int offset, int limit) {
    return page(
        executions.stream()
            .filter(
                event -> event.sessionId() == session && (!isFillsOnly || event.eventType() == 2))
            .toList(),
        offset,
        limit);
  }

  /**
   * Read raw session messages.
   *
   * @param session owner
   * @param offset offset
   * @param limit size
   * @return page
   */
  public synchronized Page<JsonNode> messages(int session, int offset, int limit) {
    return page(
        messages.stream().filter(message -> message.path("sessionId").asInt() == session).toList(),
        offset,
        limit);
  }

  /**
   * Count current orders rather than counting reports.
   *
   * @param session owner
   * @return counters
   */
  public synchronized Map<String, Long> counters(int session) {
    long total = 0, open = 0, filled = 0, canceled = 0, rejected = 0;
    for (var event : ordersById.values())
      if (event.sessionId() == session) {
        total++;
        if (event.leavesQty() > 0) open++;
        if (event.ordStatus() == '2') filled++;
        if (event.ordStatus() == '4') canceled++;
        if (event.ordStatus() == '8') rejected++;
      }
    return Map.of(
        "total",
        total,
        "open",
        open,
        "filled",
        filled,
        "cancelled",
        canceled,
        "rejected",
        rejected);
  }

  /**
   * Validate bounds and slice immutable rows.
   *
   * @param rows matches
   * @param offset offset
   * @param limit size
   * @param <T> row type
   * @return page
   */
  private static <T> Page<T> page(List<T> rows, int offset, int limit) {
    if (offset < 0 || limit < 1 || limit > 1000)
      throw new IllegalArgumentException("offset >= 0 and limit 1..1000 required");
    int from = Math.min(offset, rows.size()), to = (int) Math.min((long) from + limit, rows.size());
    return new Page<>(List.copyOf(rows.subList(from, to)), rows.size(), offset, limit);
  }
}
