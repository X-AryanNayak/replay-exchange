package com.replayexchange.verification;

import static org.junit.jupiter.api.Assertions.*;

import com.replayexchange.sdk.client.OrderScenarioExchange;
import com.replayexchange.sdk.order.CancelOrder;
import com.replayexchange.sdk.order.LifetimeAxis;
import com.replayexchange.sdk.order.MessageAxis;
import com.replayexchange.sdk.order.NewOrder;
import com.replayexchange.sdk.order.PriceAxis;
import com.replayexchange.sdk.order.ReplaceOrder;
import com.replayexchange.verification.service.evaluation.ExchangeStateEvaluator;
import com.replayexchange.sdk.execution.ExpectedReport;
import com.replayexchange.sdk.execution.OrderExpectation;
import com.replayexchange.sdk.execution.OrderRequest;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.*;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class EngineCompositionTest {
  static final Instant START = Instant.parse("2026-12-01T03:45:00Z");

  /**
   * Verifies that exchange. A disagreement fails the automated check.
   *
   * @return exchange result
   */
  static OrderScenarioExchange exchange() throws Exception {
    return new OrderScenarioExchange(
        Path.of("../config"),
        List.of(
            new OrderScenarioExchange.TradingInstrument("TCS", (byte) 0, 5, 1, 10000, 9000, 11000)),
        START,
        START.plusSeconds(600));
  }

  /**
   * Verifies that order. A disagreement fails the automated check.
   *
   * @param session session supplied for this operation
   * @param id id supplied for this operation
   * @param side side supplied for this operation
   * @param quantity quantity supplied for this operation
   * @param message message supplied for this operation
   * @param price price supplied for this operation
   * @param lifetime lifetime supplied for this operation
   * @return order result
   */
  static OrderRequest order(
      String session,
      String id,
      char side,
      long quantity,
      MessageAxis message,
      PriceAxis price,
      LifetimeAxis lifetime) {
    return OrderRequest.compose(
        session,
        session.equals("Sa") ? "FIX.4.4" : "FIX.4.2",
        id,
        "TCS",
        side,
        quantity,
        START,
        message,
        price,
        lifetime);
  }

  /**
   * Verifies that submit. A disagreement fails the automated check.
   *
   * @param exchange exchange supplied for this operation
   * @param order order supplied for this operation
   * @param expectation expectation supplied for this operation
   * @return submit result
   */
  static Map<Integer, String> submit(
      OrderScenarioExchange exchange, OrderRequest order, OrderExpectation expectation) {
    var report = exchange.runner().submit(order, expectation, Duration.ofSeconds(2)).join();
    String status = report.get(39);
    String location =
        report.get(35).equals("9")
            ? "UNCHANGED"
            : status.equals("8")
                ? "REJECTED"
                : Set.of("2", "4", "C").contains(status) ? "TERMINAL" : "ACTIVE";
    var evidence =
        new com.fasterxml.jackson.databind.ObjectMapper()
            .valueToTree(exchange.inspect(order.session(), order.clientId()));
    var errors = new ExchangeStateEvaluator().differences(evidence, report, location);
    assertEquals(List.of(), errors);
    return report;
  }

  /**
   * Verifies that ioc fok liquidity matrix uses real matching. A disagreement fails the automated
   * check.
   *
   * @param tif tif supplied for this operation
   * @param liquidity liquidity supplied for this operation
   * @param expectedFill expected fill supplied for this operation
   */
  @ParameterizedTest
  @CsvSource({"3,0,0", "3,10,10", "3,25,25", "3,40,25", "4,0,0", "4,10,0", "4,25,25", "4,40,25"})
  void iocFokLiquidityMatrixUsesRealMatching(int tif, long liquidity, long expectedFill)
      throws Exception {
    for (boolean isMarket : List.of(false, true))
      for (String client : List.of("Sa", "Re"))
        try (var exchange = exchange()) {
          String maker = client.equals("Sa") ? "Re" : "Sa";
          if (liquidity > 0)
            submit(
                exchange,
                order(
                    maker,
                    "maker",
                    '2',
                    liquidity,
                    new NewOrder(),
                    PriceAxis.limit(new BigDecimal("100")),
                    LifetimeAxis.day()),
                OrderExpectation.resting(liquidity));
          var result =
              submit(
                  exchange,
                  order(
                      client,
                      "taker",
                      '1',
                      25,
                      new NewOrder(),
                      isMarket ? PriceAxis.market() : PriceAxis.limit(new BigDecimal("100")),
                      tif == 3 ? LifetimeAxis.ioc() : LifetimeAxis.fok()),
                  tif == 3
                      ? OrderExpectation.ioc(25, expectedFill)
                      : OrderExpectation.fok(25, expectedFill == 25));
          assertEquals("" + expectedFill, result.get(14));
          assertEquals("0", result.get(151));
        }
  }

  /**
   * Verifies that cancel replace and obsolete alias use same blocks. A disagreement fails the
   * automated check.
   */
  @Test
  void cancelReplaceAndObsoleteAliasUseSameBlocks() throws Exception {
    try (var exchange = exchange()) {
      submit(
          exchange,
          order(
              "Sa",
              "new",
              '1',
              25,
              new NewOrder(),
              PriceAxis.limit(new BigDecimal("99")),
              LifetimeAxis.day()),
          OrderExpectation.resting(25));
      submit(
          exchange,
          order(
              "Sa",
              "replace",
              '1',
              20,
              new ReplaceOrder("new"),
              PriceAxis.limit(new BigDecimal("99")),
              LifetimeAxis.day()),
          OrderExpectation.replaced("FIX.4.4", 20, 0, "new"));
      submit(
          exchange,
          order("Sa", "badcancel", '1', 20, new CancelOrder("new"), null, null),
          OrderExpectation.cancelRejected(20, "1", "1"));
      submit(
          exchange,
          order("Sa", "cancel", '1', 20, new CancelOrder("replace"), null, null),
          OrderExpectation.cancelled(20, 0, "replace"));
    }
  }

  /**
   * Verifies that stop ioc and off tick limit are explicit negative scenarios. A disagreement fails
   * the automated check.
   */
  @Test
  void stopIocAndOffTickLimitAreExplicitNegativeScenarios() throws Exception {
    try (var exchange = exchange()) {
      submit(
          exchange,
          order(
              "Sa",
              "bad-combination",
              '1',
              25,
              new NewOrder(),
              PriceAxis.stop(new BigDecimal("101")),
              LifetimeAxis.ioc()),
          OrderExpectation.rejected(25, "11"));
      var rejected =
          exchange
              .runner()
              .submit(
                  order(
                      "Sa",
                      "offtick",
                      '1',
                      25,
                      new NewOrder(),
                      PriceAxis.limit(new BigDecimal("100.01")),
                      LifetimeAxis.day()),
                  new OrderExpectation(
                      new ExpectedReport(Map.of(35, "8", 39, "8", 151, "0"), Set.of()),
                      0,
                      25,
                      false),
                  Duration.ofSeconds(2))
              .join();
      assertEquals("8", rejected.get(150));
    }
  }
}
