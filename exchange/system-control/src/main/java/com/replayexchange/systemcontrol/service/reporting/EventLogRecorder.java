package com.replayexchange.systemcontrol.service.reporting;

import com.fasterxml.jackson.databind.*;
import com.replayexchange.common.codec.ExecutionEventCodec;
import com.replayexchange.common.model.DepthSnapshot;
import com.replayexchange.common.model.ExecutionEvent;
import java.util.*;

/**
 * Independent control-side event log. Snapshots are immutable; missing records invalidate export
 * completeness.
 */
public final class EventLogRecorder {
  private final List<ExecutionEvent> events = new ArrayList<>();
  private final List<DepthSnapshot> depths = new ArrayList<>();
  private final List<JsonNode> histories = new ArrayList<>();
  private final List<Map<String, Object>> notices = new ArrayList<>();
  private final Map<Integer, DepthSnapshot> latestDepthByInstrument = new HashMap<>();
  private final Map<Integer, Long> lastPriceByInstrument = new HashMap<>();
  private final Map<Long, ExecutionEvent> latestOrderByKey = new HashMap<>();
  private final Set<Long> acknowledgements = new HashSet<>();
  private long heartbeatNanos;
  private String failure;
  private long totalTrades, totalClientOrders, anchorHits, anchorMisses, latestTradeId;
  private final ObjectMapper objectMapper;

  /**
   * Bind JSON metadata decoding.
   *
   * @param objectMapper mapper
   */
  public EventLogRecorder(ObjectMapper objectMapper) {
    this.objectMapper = objectMapper;
  }

  /**
   * Append one event and update trader feedback.
   *
   * @param event immutable event
   */
  public synchronized void accept(ExecutionEvent event) {
    if (event.eventType() == ExecutionEventCodec.RESET) {
      events.clear();
      depths.clear();
      histories.clear();
      notices.clear();
      latestDepthByInstrument.clear();
      lastPriceByInstrument.clear();
      latestOrderByKey.clear();
      acknowledgements.clear();
      failure = null;
      totalTrades = totalClientOrders = anchorHits = anchorMisses = latestTradeId = 0;
      return;
    }
    if (event.eventType() == ExecutionEventCodec.HEARTBEAT) {
      heartbeatNanos = System.nanoTime();
      return;
    }
    // Participant reports share one monotonic trade ID; count each exchange match once.
    if (event.eventType() == ExecutionEventCodec.TRADE && event.tradeId() != latestTradeId) {
      totalTrades++;
      latestTradeId = event.tradeId();
    }
    if (event.sessionId() > 0
        && event.eventType() == ExecutionEventCodec.ORDER
        && (event.execType() == '0' || event.execType() == '8')) totalClientOrders++;
    if (event.eventType() == ExecutionEventCodec.CONTROL_ACK) acknowledgements.add(event.execId());
    else {
      events.add(event);
      if (event.sessionId() < 0) latestOrderByKey.put(event.clOrdIdHash(), event);
    }
    if (event.eventType() == ExecutionEventCodec.TRADE && event.lastQty() > 0)
      lastPriceByInstrument.put(event.instrumentIdx(), event.lastPx());
  }

  /**
   * Replace the current whole-depth view.
   *
   * @param depth snapshot
   */
  public synchronized void depth(DepthSnapshot depth) {
    latestDepthByInstrument.put(depth.instrumentIdx(), depth);
  }

  /**
   * Capture top ten at a candle boundary.
   *
   * @param time candle close timestamp
   */
  public synchronized void checkpoint(long time) {
    depths.removeIf(depth -> depth.simTimeMs() == time);
    for (var depth : latestDepthByInstrument.values())
      depths.add(
          new DepthSnapshot(
              depth.instrumentIdx(), time, depth.sequence(), depth.bids(), depth.asks()));
  }

  /**
   * Decode and append cold-path metadata.
   *
   * @param json history document
   */
  public synchronized void history(String json) {
    try {
      histories.add(objectMapper.readTree(json));
    } catch (java.io.IOException error) {
      throw new IllegalArgumentException("Malformed history JSON", error);
    }
  }

  /**
   * Record an operational event.
   *
   * @param kind event label
   * @param time simulated time
   * @param detail description
   */
  public synchronized void notice(String kind, long time, String detail) {
    notices.add(Map.of("kind", kind, "simTimeMs", time, "detail", detail));
    if (kind.equals("ANCHOR_HIT")) anchorHits++;
    if (kind.equals("ANCHOR_MISS")) anchorMisses++;
  }

  /**
   * Read constant-time run counters for the dashboard without copying the export log.
   *
   * @return actual trades, client submissions and anchor outcomes
   */
  public synchronized Map<String, Long> statistics() {
    return Map.of(
        "trades",
        totalTrades,
        "clientOrders",
        totalClientOrders,
        "anchorHits",
        anchorHits,
        "anchorMisses",
        anchorMisses);
  }

  /**
   * Read a bounded operational feed so polling cost does not grow with the run.
   *
   * @return latest 40 notices in chronological order
   */
  public synchronized List<Map<String, Object>> recentNotices() {
    return List.copyOf(notices.subList(Math.max(0, notices.size() - 40), notices.size()));
  }

  /**
   * Mark stream completeness permanently lost.
   *
   * @param message fault
   */
  public synchronized void fail(String message) {
    failure = message;
  }

  /**
   * Read completeness failure.
   *
   * @return null while complete
   */
  public synchronized String failure() {
    return failure;
  }

  /**
   * Check recent engine heartbeat.
   *
   * @return true within three wall-clock seconds
   */
  public synchronized boolean isEngineReady() {
    return heartbeatNanos > 0 && System.nanoTime() - heartbeatNanos < 3_000_000_000L;
  }

  /**
   * Check a processed control command.
   *
   * @param correlation command key
   * @return acknowledged
   */
  public synchronized boolean isAcknowledged(long correlation) {
    return acknowledgements.contains(correlation);
  }

  /**
   * Read actual LTP.
   *
   * @param instrument index
   * @param fallback initial reference
   * @return paise
   */
  public synchronized long lastPrice(int instrument, long fallback) {
    return lastPriceByInstrument.getOrDefault(instrument, fallback);
  }

  /**
   * Read latest depth.
   *
   * @param instrument index
   * @return snapshot or null
   */
  public synchronized DepthSnapshot depth(int instrument) {
    return latestDepthByInstrument.get(instrument);
  }

  /**
   * Read remaining quantity for a submitted order.
   *
   * @param id correlation
   * @return -1 pending acknowledgement, else remaining
   */
  public synchronized long leaves(long id) {
    var event = latestOrderByKey.get(id);
    return event == null ? -1 : event.leavesQty();
  }

  /**
   * Take an export snapshot.
   *
   * @return immutable run log
   */
  public synchronized Snapshot snapshot() {
    return new Snapshot(
        List.copyOf(events),
        List.copyOf(depths),
        List.copyOf(histories),
        List.copyOf(notices),
        failure);
  }

  /** Consistent event lists captured under one monitor. */
  public record Snapshot(
      List<ExecutionEvent> events,
      List<DepthSnapshot> depths,
      List<JsonNode> histories,
      List<Map<String, Object>> notices,
      String failure) {}
}
