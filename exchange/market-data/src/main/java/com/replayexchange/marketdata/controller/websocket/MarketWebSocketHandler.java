package com.replayexchange.marketdata.controller.websocket;

import com.fasterxml.jackson.databind.*;
import com.replayexchange.marketdata.repository.CandleAggregator;
import com.replayexchange.marketdata.repository.DepthSnapshotStore;
import com.replayexchange.marketdata.service.EngineEventTailer;
import jakarta.annotation.PreDestroy;
import java.math.BigDecimal;
import java.util.*;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.*;
import org.springframework.web.socket.handler.TextWebSocketHandler;

/**
 * Market subscriptions receive a snapshot first, followed by conflated depth/trade/candle messages.
 */
@Component
public class MarketWebSocketHandler extends TextWebSocketHandler {
  private final SocketClients socketClients;
  private final ObjectMapper objectMapper;
  private final EngineEventTailer engineEventTailer;
  private final DepthSnapshotStore depthSnapshotStore;
  private final CandleAggregator candleAggregator;

  /**
   * Bind the immutable read-side projections.
   *
   * @param objectMapper serializer
   * @param engineEventTailer symbols/clock
   * @param depthSnapshotStore depth
   * @param candleAggregator actual candles
   */
  public MarketWebSocketHandler(
      ObjectMapper objectMapper,
      EngineEventTailer engineEventTailer,
      DepthSnapshotStore depthSnapshotStore,
      CandleAggregator candleAggregator) {
    this.objectMapper = objectMapper;
    this.socketClients = new SocketClients(objectMapper);
    this.engineEventTailer = engineEventTailer;
    this.depthSnapshotStore = depthSnapshotStore;
    this.candleAggregator = candleAggregator;
  }

  /**
   * Register a socket and send clock state.
   *
   * @param session connection
   */
  @Override
  public void afterConnectionEstablished(WebSocketSession session) {
    session.setTextMessageSizeLimit(8192);
    socketClients.add(session);
    socketClients.send(session.getId(), clockPayload());
  }

  /**
   * Validate the whole subscription request before changing it, then send snapshots.
   *
   * @param session connection
   * @param message subscribe/unsubscribe JSON
   */
  @Override
  protected void handleTextMessage(WebSocketSession session, TextMessage message) {
    try {
      JsonNode request = objectMapper.readTree(message.getPayload());
      String action = request.path("action").asText();
      if (!List.of("subscribe", "unsubscribe").contains(action)
          || !request.path("symbols").isArray()
          || request.path("symbols").size() > 50)
        throw new IllegalArgumentException("Expected subscribe/unsubscribe and up to 50 symbols");
      List<String> symbols = new ArrayList<>();
      for (var symbol : request.path("symbols")) {
        if (!symbol.isTextual() || engineEventTailer.index(symbol.asText()) < 0)
          throw new IllegalArgumentException("Unknown symbol: " + symbol.asText());
        symbols.add(symbol.asText());
      }
      for (String symbol : symbols) {
        socketClients.subscribe(session.getId(), symbol, action.equals("subscribe"));
        if (action.equals("subscribe"))
          socketClients.send(
              session.getId(),
              Map.of(
                  "t",
                  "snapshot",
                  "sym",
                  symbol,
                  "messages",
                  marketPayloads(engineEventTailer.index(symbol), true)));
      }
    } catch (Exception error) {
      socketClients.send(
          session.getId(),
          Map.of("t", "error", "detail", "Invalid subscription: " + error.getMessage()));
    }
  }

  /**
   * Release browser resources.
   *
   * @param session socket
   * @param status close status
   */
  @Override
  public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
    socketClients.remove(session.getId());
  }

  /**
   * Build rupee-valued browser payloads from integer read models.
   *
   * @param index instrument
   * @param isSnapshot include all candles
   * @return messages
   */
  private List<Object> marketPayloads(int index, boolean isSnapshot) {
    String symbol = engineEventTailer.symbol(index);
    List<Object> messages = new ArrayList<>();
    if (isSnapshot && engineEventTailer.marketEvent(symbol) != null)
      messages.add(engineEventTailer.marketEvent(symbol));
    var depth = depthSnapshotStore.get(index);
    if (depth != null) {
      var bids =
          depth.bids().stream()
              .map(level -> List.of(rupees(level.price()), level.quantity(), level.orders()))
              .toList();
      var asks =
          depth.asks().stream()
              .map(level -> List.of(rupees(level.price()), level.quantity(), level.orders()))
              .toList();
      messages.add(
          Map.of(
              "t",
              "depth",
              "sym",
              symbol,
              "bids",
              bids,
              "asks",
              asks,
              "sequence",
              depth.sequence()));
    }
    var trade = candleAggregator.lastTrade(index);
    if (trade != null)
      messages.add(
          Map.of(
              "t",
              "trade",
              "sym",
              symbol,
              "px",
              rupees(trade.lastPx()),
              "qty",
              trade.lastQty(),
              "ts",
              trade.simTimeMs(),
              "tradeId",
              trade.tradeId()));
    var candles = candleAggregator.candles(index);
    if (!isSnapshot && !candles.isEmpty()) candles = List.of(candles.getLast());
    for (var candle : candles) {
      Map<String, Object> payload = new LinkedHashMap<>();
      payload.put("t", "candle");
      payload.put("sym", symbol);
      payload.put("tf", engineEventTailer.clock().intervalMs() / 60000 + "m");
      payload.put("open_ts", candle.openTs());
      payload.put("o", rupees(candle.o()));
      payload.put("h", rupees(candle.h()));
      payload.put("l", rupees(candle.l()));
      payload.put("c", rupees(candle.c()));
      payload.put("v", candle.v());
      messages.add(payload);
    }
    return messages;
  }

  /**
   * Convert exact paise to JSON decimal rupees.
   *
   * @param paise scaled price
   * @return rupees
   */
  private static BigDecimal rupees(long paise) {
    return BigDecimal.valueOf(paise, 2);
  }

  /**
   * Send current symbol state only to subscribers.
   *
   * @param index instrument
   */
  public void broadcastInstrument(int index) {
    for (var payload : marketPayloads(index, false))
      socketClients.broadcast(engineEventTailer.symbol(index), payload);
  }

  /**
   * Build a clock sync with window and completeness metadata.
   *
   * @return payload
   */
  private Map<String, Object> clockPayload() {
    var clock = engineEventTailer.clock();
    Map<String, Object> payload = new LinkedHashMap<>();
    payload.put("t", "clock");
    payload.put("sim_time", clock.simTime());
    payload.put("frozen", clock.isFrozen());
    payload.put("rate", 1.0);
    payload.put("window_start", clock.windowStart());
    payload.put("window_end", clock.windowEnd());
    payload.put("phase", clock.phase());
    payload.put("failure", engineEventTailer.failure());
    return payload;
  }

  /** Broadcast periodic clock sync to all clients. */
  public void broadcastClock() {
    socketClients.broadcast(null, clockPayload());
  }

  /**
   * Forward a control-side market event to its subscribers.
   *
   * @param event relay document
   */
  public void broadcastEvent(JsonNode event) {
    socketClients.broadcast(event.path("sym").asText(), event);
  }

  /** Close per-client writers. */
  @PreDestroy
  public void close() {
    socketClients.close();
  }
}
