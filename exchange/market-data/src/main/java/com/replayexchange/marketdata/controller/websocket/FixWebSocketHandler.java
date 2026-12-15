package com.replayexchange.marketdata.controller.websocket;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.replayexchange.marketdata.repository.SessionStatusStore;
import jakarta.annotation.PreDestroy;
import java.util.*;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.*;
import org.springframework.web.socket.handler.TextWebSocketHandler;

/**
 * Read-only FIX Dashboard stream; historical pages remain available through REST after reconnect.
 */
@Component
public class FixWebSocketHandler extends TextWebSocketHandler {
  private final SocketClients socketClients;
  private final SessionStatusStore sessionStatusStore;

  /**
   * Bind serialization and session projection.
   *
   * @param objectMapper serializer
   * @param sessionStatusStore sessions
   */
  public FixWebSocketHandler(ObjectMapper objectMapper, SessionStatusStore sessionStatusStore) {
    socketClients = new SocketClients(objectMapper);
    this.sessionStatusStore = sessionStatusStore;
  }

  /**
   * Send initial session state.
   *
   * @param session socket
   */
  @Override
  public void afterConnectionEstablished(WebSocketSession session) {
    socketClients.add(session);
    socketClients.send(
        session.getId(), Map.of("t", "snapshot", "sessions", sessionStatusStore.snapshot()));
  }

  /**
   * Reject all client mutations.
   *
   * @param session socket
   * @param message ignored request
   */
  @Override
  protected void handleTextMessage(WebSocketSession session, TextMessage message) {
    socketClients.send(
        session.getId(), Map.of("t", "error", "detail", "FIX Dashboard is read-only"));
  }

  /**
   * Release a closed socket.
   *
   * @param session socket
   * @param status close reason
   */
  @Override
  public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
    socketClients.remove(session.getId());
  }

  /**
   * Deliver a batch in order.
   *
   * @param deltas projection changes
   */
  public void broadcast(List<Object> deltas) {
    if (!deltas.isEmpty())
      socketClients.broadcast(
          null, Map.of("t", "delta", "events", deltas, "sessions", sessionStatusStore.snapshot()));
  }

  /** Close all browser writers. */
  @PreDestroy
  public void close() {
    socketClients.close();
  }
}
