package com.replayexchange.matchingengine.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.replayexchange.matchingengine.service.ExchangeInspectionService;
import com.sun.net.httpserver.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;

/** Loopback-only read endpoint; HTTP workers request snapshots from the single matching thread. */
public final class EngineInspectionController implements AutoCloseable {
  private final HttpServer server;
  private final ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor();
  private final ObjectMapper mapper = new ObjectMapper();

  /**
   * Bind inspection without exposing engine mutations or memory addresses.
   *
   * @param port port supplied for this operation
   * @param inspection inspection supplied for this operation
   */
  public EngineInspectionController(int port, ExchangeInspectionService inspection)
      throws java.io.IOException {
    server = HttpServer.create(new InetSocketAddress("127.0.0.1", port), 32);
    server.setExecutor(executor);
    server.createContext(
        "/api/inspection/order",
        exchange -> {
          if (!exchange.getRequestMethod().equals("GET")) {
            reply(exchange, 405, Map.of("error", "Read-only endpoint"));
            return;
          }
          try {
            var parameters = new HashMap<String, String>();
            String query = exchange.getRequestURI().getRawQuery();
            if (query != null)
              for (String entry : query.split("&")) {
                String[] pair = entry.split("=", 2);
                if (pair.length == 2)
                  parameters.put(
                      pair[0], URLDecoder.decode(pair[1], java.nio.charset.StandardCharsets.UTF_8));
              }
            int session = Integer.parseInt(parameters.getOrDefault("sessionId", "0"));
            long clientId = Long.parseLong(parameters.getOrDefault("clientKey", "0"));
            reply(
                exchange,
                200,
                inspection
                    .inspect(session, clientId)
                    .orTimeout(2, TimeUnit.SECONDS)
                    .get(3, TimeUnit.SECONDS));
          } catch (NumberFormatException failure) {
            reply(exchange, 400, Map.of("error", "Numeric sessionId and clientKey required"));
          } catch (Exception failure) {
            reply(exchange, 503, Map.of("error", "Engine inspection is not available"));
          }
        });
    server.start();
  }

  /**
   * Serialize detached evidence; mutable engine state is never read by this HTTP worker.
   *
   * @param exchange exchange supplied for this operation
   * @param status status supplied for this operation
   * @param body body supplied for this operation
   */
  private void reply(HttpExchange exchange, int status, Object body) throws java.io.IOException {
    byte[] bytes = mapper.writeValueAsBytes(body);
    exchange.getResponseHeaders().set("Content-Type", "application/json");
    exchange.getResponseHeaders().set("Cache-Control", "no-store");
    exchange.sendResponseHeaders(status, bytes.length);
    try (var stream = exchange.getResponseBody()) {
      stream.write(bytes);
    } finally {
      exchange.close();
    }
  }

  /** Stop new reads and release worker threads when the engine shuts down. */
  public void close() {
    server.stop(0);
    executor.close();
  }
}
