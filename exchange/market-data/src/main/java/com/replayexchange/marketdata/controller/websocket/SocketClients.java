package com.replayexchange.marketdata.controller.websocket;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.*;
import java.util.concurrent.*;
import org.springframework.web.socket.*;

/**
 * Bounded independent socket writers prevent a slow browser from blocking other clients or the
 * event tailer.
 */
public final class SocketClients implements AutoCloseable {
  private final Map<String, Client> clientsById = new ConcurrentHashMap<>();
  private final ObjectMapper objectMapper;

  private static final class Client {
    final WebSocketSession session;
    final ArrayBlockingQueue<String> messages = new ArrayBlockingQueue<>(64);
    final Set<String> symbols = ConcurrentHashMap.newKeySet();
    Thread writer;

    /**
     * Associate a browser connection with its own bounded outgoing queue and subscriptions.
     *
     * @param session session supplied for this operation
     */
    Client(WebSocketSession session) {
      this.session = session;
    }
  }

  /**
   * Bind serialization.
   *
   * @param objectMapper JSON mapper
   */
  public SocketClients(ObjectMapper objectMapper) {
    this.objectMapper = objectMapper;
  }

  /**
   * Register a browser and start its sole writer.
   *
   * @param session browser connection
   */
  public void add(WebSocketSession session) {
    Client client = new Client(session);
    clientsById.put(session.getId(), client);
    client.writer =
        Thread.ofVirtual()
            .name("ws-" + session.getId())
            .start(
                () -> {
                  try {
                    while (session.isOpen())
                      session.sendMessage(new TextMessage(client.messages.take()));
                  } catch (Exception error) {
                    if (error instanceof InterruptedException) Thread.currentThread().interrupt();
                  } finally {
                    remove(session.getId());
                  }
                });
  }

  /**
   * Close and release a browser.
   *
   * @param id socket ID
   */
  public void remove(String id) {
    Client client = clientsById.remove(id);
    if (client == null) return;
    if (client.writer != null) client.writer.interrupt();
    try {
      client.session.close(CloseStatus.SESSION_NOT_RELIABLE);
    } catch (java.io.IOException ignored) {
    }
  }

  /**
   * Apply a validated subscription.
   *
   * @param id socket
   * @param symbol instrument
   * @param shouldSubscribe action
   */
  public void subscribe(String id, String symbol, boolean shouldSubscribe) {
    var client = clientsById.get(id);
    if (client == null) return;
    if (shouldSubscribe) client.symbols.add(symbol);
    else client.symbols.remove(symbol);
  }

  /**
   * Queue one payload; overflow closes the client so it must obtain a fresh snapshot.
   *
   * @param id socket
   * @param payload JSON object
   */
  public void send(String id, Object payload) {
    var client = clientsById.get(id);
    if (client == null) return;
    try {
      String json = objectMapper.writeValueAsString(payload);
      if (json.length() > 1_000_000 || !client.messages.offer(json)) remove(id);
    } catch (java.io.IOException error) {
      remove(id);
    }
  }

  /**
   * Fan out a control or symbol-specific update.
   *
   * @param symbol null means all sockets
   * @param payload message
   */
  public void broadcast(String symbol, Object payload) {
    for (var client : clientsById.values())
      if (symbol == null || client.symbols.contains(symbol)) send(client.session.getId(), payload);
  }

  /** Close all writers during service shutdown. */
  public void close() {
    for (String id : List.copyOf(clientsById.keySet())) remove(id);
  }
}
