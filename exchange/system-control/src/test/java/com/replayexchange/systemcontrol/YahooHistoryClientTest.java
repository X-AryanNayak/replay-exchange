package com.replayexchange.systemcontrol;

import static org.junit.jupiter.api.Assertions.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.replayexchange.systemcontrol.client.HistoricalDataClient.SourceRequest;
import com.replayexchange.systemcontrol.client.YahooHistoryClient;
import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

/** Check the real HTTP error boundary without contacting Yahoo. */
class YahooHistoryClientTest {
  /** Provider detail is readable; malformed proxy responses never leak HTML into setup. */
  @Test
  void translatesProviderProblemsWithoutRawPayloads() throws Exception {
    for (String body :
        new String[] {
          "{\"detail\":\"Yahoo is temporarily limiting downloads. Retry later.\"}",
          "<html>Bad gateway</html>"
        }) {
      var server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
      server.createContext(
          "/fetch",
          exchange -> {
            byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(502, bytes.length);
            try (var output = exchange.getResponseBody()) {
              output.write(bytes);
            }
          });
      server.start();
      try {
        var client =
            new YahooHistoryClient(
                "http://127.0.0.1:" + server.getAddress().getPort(), new ObjectMapper());
        var error =
            assertThrows(
                IllegalArgumentException.class,
                () -> client.load(new SourceRequest("TCS", LocalDate.of(2026, 12, 4), 5)));
        assertTrue(error.getMessage().startsWith("Yahoo"));
        assertFalse(error.getMessage().contains("{"));
        assertFalse(error.getMessage().contains("<html>"));
        if (body.startsWith("{")) assertTrue(error.getMessage().contains("temporarily limiting"));
      } finally {
        server.stop(0);
      }
    }
  }

  @Test
  void rejectsBseAndIndicesBeforeProviderAccess() {
    var client = new YahooHistoryClient("http://127.0.0.1:1", new ObjectMapper());
    for (String reference : new String[] {"532540.BO", "^NSEI", "TCS.NS"})
      assertTrue(
          assertThrows(
                  IllegalArgumentException.class,
                  () -> client.load(new SourceRequest(reference, LocalDate.of(2026, 12, 4), 5)))
              .getMessage()
              .contains("NSE CM"));
  }
}
