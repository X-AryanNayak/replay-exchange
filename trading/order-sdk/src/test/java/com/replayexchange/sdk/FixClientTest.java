package com.replayexchange.sdk;

import static org.junit.jupiter.api.Assertions.*;

import com.replayexchange.sdk.client.FixClient;
import com.replayexchange.sdk.order.LifetimeAxis;
import com.replayexchange.sdk.order.NewOrder;
import com.replayexchange.sdk.order.PriceAxis;
import com.replayexchange.sdk.execution.OrderExpectation;
import com.replayexchange.sdk.execution.OrderRequest;
import java.io.*;
import java.net.ServerSocket;
import java.nio.file.Path;
import java.time.*;
import java.util.*;
import java.util.concurrent.*;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import quickfix.*;

class FixClientTest {
  @TempDir Path temporary;

  /**
   * Verifies that settings. A disagreement fails the automated check.
   *
   * @param text text supplied for this operation
   * @return settings result
   */
  SessionSettings settings(String text) throws ConfigError {
    return new SessionSettings(
        new ByteArrayInputStream(text.getBytes(java.nio.charset.StandardCharsets.US_ASCII)));
  }

  /**
   * Verifies that sends real wire and evaluates received tags. A disagreement fails the automated
   * check.
   *
   * @param version version supplied for this operation
   */
  @ParameterizedTest
  @ValueSource(strings = {"FIX.4.2", "FIX.4.4"})
  void sendsRealWireAndEvaluatesReceivedTags(String version) throws Exception {
    int port;
    try (var socket = new ServerSocket(0)) {
      port = socket.getLocalPort();
    }
    String common =
        "[DEFAULT]\n"
            + "NonStopSession=Y\n"
            + "HeartBtInt=30\n"
            + "ReconnectInterval=1\n"
            + "UseDataDictionary=Y\n"
            + "[SESSION]\n"
            + "BeginString="
            + version
            + "\n";
    var received = new CompletableFuture<Message>();
    var serverSettings =
        settings(
            common
                + "ConnectionType=acceptor\nSocketAcceptAddress=127.0.0.1\nSocketAcceptPort="
                + port
                + "\nSenderCompID=REPLAY_EXCHANGE\nTargetCompID=CLIENT\n");
    var application =
        new ApplicationAdapter() {
          /**
           * Verifies that from app. A disagreement fails the automated check.
           *
           * @param order order supplied for this operation
           * @param session session supplied for this operation
           */
          @Override
          public void fromApp(Message order, SessionID session) throws FieldNotFound {
            received.complete(order);
            var response = new DefaultMessageFactory().create(version, "8");
            response.setString(11, order.getString(11));
            response.setString(37, "WIRE-1");
            response.setString(17, "EXEC-1");
            response.setString(150, "4");
            response.setString(39, "4");
            response.setString(55, order.getString(55));
            response.setString(54, order.getString(54));
            response.setString(38, order.getString(38));
            response.setString(14, "0");
            response.setString(151, "0");
            response.setString(6, "0");
            if (version.equals("FIX.4.2")) response.setString(20, "0");
            try {
              Session.sendToTarget(response, session);
            } catch (SessionNotFound failure) {
              throw new AssertionError(failure);
            }
          }
        };
    var acceptor =
        new SocketAcceptor(
            application,
            new MemoryStoreFactory(),
            serverSettings,
            new SLF4JLogFactory(serverSettings),
            new DefaultMessageFactory());
    var clientSettings =
        settings(
            common
                + "ConnectionType=initiator\nSocketConnectHost=127.0.0.1\nSocketConnectPort="
                + port
                + "\nSenderCompID=CLIENT\nTargetCompID=REPLAY_EXCHANGE\nFileStorePath="
                + temporary.resolve("store").toString().replace('\\', '/')
                + "\n");
    var clientId = new SessionID(version, "CLIENT", "REPLAY_EXCHANGE");
    acceptor.start();
    try (var client = new FixClient(clientSettings, Map.of("local", clientId))) {
      client.start();
      long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(10);
      while ((Session.lookupSession(clientId) == null
              || !Session.lookupSession(clientId).isLoggedOn())
          && System.nanoTime() < deadline) Thread.sleep(20);
      assertTrue(Session.lookupSession(clientId).isLoggedOn());
      var order =
          OrderRequest.compose(
              "local",
              version,
              "IOC-WIRE",
              "TCS",
              '1',
              25,
              Instant.now(),
              new NewOrder(),
              PriceAxis.market(),
              LifetimeAxis.ioc());
      assertEquals(
          "4",
          client
              .runner()
              .submit(order, OrderExpectation.ioc(25, 0), Duration.ofSeconds(5))
              .get(6, TimeUnit.SECONDS)
              .get(39));
      var wire = received.get(1, TimeUnit.SECONDS);
      assertEquals("D", wire.getHeader().getString(35));
      assertEquals("3", wire.getString(59));
      assertFalse(wire.isSetField(44));
      if (version.equals("FIX.4.2")) assertEquals("1", wire.getString(21));
      assertTrue(wire.getHeader().isSetField(9));
      assertTrue(wire.getTrailer().isSetField(10));
    } finally {
      acceptor.stop();
    }
  }
}
