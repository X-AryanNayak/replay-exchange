package com.replayexchange.trading.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.replayexchange.sdk.execution.OrderRequest;
import com.replayexchange.trading.dto.TradingOrder;
import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.*;
import org.junit.jupiter.api.Test;

/** Follow planned quantities all the way to the outgoing order fields without a real exchange. */
class TwapSubmissionTest {
  @Test
  void sendsOnlyEachSliceAndNeverRepeatsTheParentTotal() throws Exception {
    var mapper = new ObjectMapper();
    var context =
        (ObjectNode)
            mapper.readTree(
                """
        {"runId":"run-one","status":{"state":"RUNNING","clock":{"simTime":1000,"windowEnd":500000}},
         "instruments":[{"symbol":"TCS","segment":"CASH","lotSize":25,"tickSize":5}]}
        """);
    var server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
    server.createContext(
        "/api/run/trading-context",
        exchange -> {
          byte[] body = context.toString().getBytes(StandardCharsets.UTF_8);
          exchange.sendResponseHeaders(200, body.length);
          try (var output = exchange.getResponseBody()) {
            output.write(body);
          }
        });
    server.start();
    var verification = mock(OrderVerificationService.class);
    when(verification.version("Sa")).thenReturn("FIX.4.4");
    when(verification.status()).thenReturn(mapper.readTree("{\"orders\":[]}"));
    List<OrderRequest> sent = new ArrayList<>();
    when(verification.submitTrading(any(), anyLong()))
        .thenAnswer(
            invocation -> {
              sent.add(invocation.getArgument(0));
              return Map.of("id", "child-" + sent.size());
            });
    Path config = Path.of("../../exchange/config").toAbsolutePath().normalize();
    try (var service =
        new TradingService(
            verification,
            "http://127.0.0.1:" + server.getAddress().getPort(),
            config.toString(),
            false)) {
      var order =
          new TradingOrder("Sa", "TCS", "1", 175, "NEW", null, "MARKET", null, null, "DAY", null);
      service.start(new TradingService.TwapRequest(order, 1000, 181000));
      var clock = (ObjectNode) context.path("status").path("clock");
      service.tick();
      service.tick(); // Same clock time cannot send the next slice early.
      assertEquals(1, sent.size());
      ((ObjectNode) context.path("status")).put("state", "FROZEN");
      clock.put("simTime", 61000);
      service.tick();
      assertEquals(1, sent.size());
      ((ObjectNode) context.path("status")).put("state", "RUNNING");
      service.tick();
      clock.put("simTime", 121000);
      service.tick();
      service.tick();
      assertEquals(
          List.of("75", "50", "50"), sent.stream().map(request -> request.tags().get(38)).toList());
      assertEquals(
          175, sent.stream().mapToLong(request -> Long.parseLong(request.tags().get(38))).sum());
      assertEquals(3, sent.stream().map(OrderRequest::clientId).distinct().count());
      assertEquals(175L, service.jobs().getFirst().get("submittedQuantity"));
      assertEquals("SUBMITTED", service.jobs().getFirst().get("status"));
      assertThrows(
          IllegalArgumentException.class,
          () -> service.start(new TradingService.TwapRequest(order, 0, 181000)));
      assertThrows(
          IllegalArgumentException.class,
          () -> service.start(new TradingService.TwapRequest(order, 130000, 500001)));
    } finally {
      server.stop(0);
    }
  }
}
