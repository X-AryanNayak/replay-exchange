package com.replayexchange.sdk;

import static org.junit.jupiter.api.Assertions.*;

import com.replayexchange.sdk.order.CancelOrder;
import com.replayexchange.sdk.order.LifetimeAxis;
import com.replayexchange.sdk.order.NewOrder;
import com.replayexchange.sdk.order.PriceAxis;
import com.replayexchange.sdk.order.ReplaceOrder;
import com.replayexchange.sdk.execution.ExpectedReport;
import com.replayexchange.sdk.execution.OrderEvaluator;
import com.replayexchange.sdk.execution.OrderExpectation;
import com.replayexchange.sdk.execution.OrderRequest;
import com.replayexchange.sdk.execution.OrderRunner;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;

class OrderBlocksTest {
  @Test
  void dayRequestsUseCorrectQuantityPriceAndLifetimeTags() {
    var market = request("market", PriceAxis.market(), LifetimeAxis.day()).tags();
    var limit =
        request("limit", PriceAxis.limit(new BigDecimal("100.05")), LifetimeAxis.day()).tags();
    for (var tags : List.of(market, limit)) {
      assertEquals("25", tags.get(38));
      assertEquals("0", tags.get(59));
    }
    assertEquals("1", market.get(40));
    assertFalse(market.containsKey(44));
    assertEquals("2", limit.get(40));
    assertEquals("100.05", limit.get(44));
  }

  /**
   * Verifies that request. A disagreement fails the automated check.
   *
   * @param id id supplied for this operation
   * @param price price supplied for this operation
   * @param lifetime lifetime supplied for this operation
   * @return request result
   */
  static OrderRequest request(String id, PriceAxis price, LifetimeAxis lifetime) {
    return OrderRequest.compose(
        "Sa", "FIX.4.4", id, "TCS", '1', 25, Instant.EPOCH, new NewOrder(), price, lifetime);
  }

  /**
   * Verifies that report. A disagreement fails the automated check.
   *
   * @param id id supplied for this operation
   * @param exec exec supplied for this operation
   * @param status status supplied for this operation
   * @param cumulative cumulative supplied for this operation
   * @param leaves leaves supplied for this operation
   * @return report result
   */
  static Map<Integer, String> report(
      String id, String exec, String status, long cumulative, long leaves) {
    var tags = new HashMap<Integer, String>();
    tags.put(35, "8");
    tags.put(11, id);
    tags.put(17, exec + "-" + cumulative);
    tags.put(37, "123");
    tags.put(150, exec);
    tags.put(39, status);
    tags.put(14, "" + cumulative);
    tags.put(151, "" + leaves);
    tags.put(6, cumulative == 0 ? "0" : "100");
    return tags;
  }

  /**
   * Verifies that market omits price and limit requires one. A disagreement fails the automated
   * check.
   */
  @Test
  void marketOmitsPriceAndLimitRequiresOne() {
    assertFalse(request("a", PriceAxis.market(), LifetimeAxis.ioc()).tags().containsKey(44));
    assertEquals(
        "100.05",
        request("a", PriceAxis.limit(new BigDecimal("100.05")), LifetimeAxis.ioc()).tags().get(44));
    assertThrows(IllegalArgumentException.class, () -> PriceAxis.limit(BigDecimal.ZERO));
  }

  /**
   * Verifies that lifecycle composition and42 fields are independent. A disagreement fails the
   * automated check.
   */
  @Test
  void lifecycleCompositionAnd42FieldsAreIndependent() {
    var request =
        OrderRequest.compose(
            "Re",
            "FIX.4.2",
            "replacement",
            "TCS",
            '1',
            50,
            Instant.EPOCH,
            new ReplaceOrder("original"),
            PriceAxis.limit(new BigDecimal("100")),
            LifetimeAxis.day());
    assertEquals("G", request.tags().get(35));
    assertEquals("original", request.tags().get(41));
    assertEquals("50", request.tags().get(38));
    assertEquals("1", request.tags().get(21));
    var cancel =
        OrderRequest.compose(
            "Re",
            "FIX.4.2",
            "cancel",
            "TCS",
            '1',
            50,
            Instant.EPOCH,
            new CancelOrder("replacement"),
            null,
            null);
    assertFalse(cancel.tags().containsKey(40));
    assertFalse(cancel.tags().containsKey(44));
    assertThrows(IllegalArgumentException.class, () -> request.withTags(Map.of(34, "100")));
  }

  /**
   * Verifies that all price and lifetime blocks compose without silently filtering negative
   * scenarios. A disagreement fails the automated check.
   */
  @Test
  void allPriceAndLifetimeBlocksComposeWithoutSilentlyFilteringNegativeScenarios() {
    for (var price :
        List.of(
            PriceAxis.market(),
            PriceAxis.limit(BigDecimal.TEN),
            PriceAxis.stop(BigDecimal.TEN),
            PriceAxis.stopLimit(BigDecimal.TEN, BigDecimal.ONE),
            PriceAxis.marketIfTouched(BigDecimal.TEN)))
      for (var lifetime :
          List.of(
              LifetimeAxis.day(),
              LifetimeAxis.ioc(),
              LifetimeAxis.fok(),
              LifetimeAxis.gtc(),
              LifetimeAxis.gtd(Instant.EPOCH.plusSeconds(60)))) {
        var composed = request("matrix", price, lifetime);
        assertEquals(price.tags().get(40), composed.tags().get(40));
        assertEquals(lifetime.tags().get(59), composed.tags().get(59));
      }
  }

  /**
   * Verifies that expected maps compare decimal values and absence. A disagreement fails the
   * automated check.
   */
  @Test
  void expectedMapsCompareDecimalValuesAndAbsence() {
    var expected = new ExpectedReport(Map.of(14, "10.0", 39, "4"), Set.of(44));
    assertTrue(expected.differences(Map.of(14, "10", 39, "4")).isEmpty());
    assertFalse(expected.differences(Map.of(14, "10", 39, "4", 44, "0")).isEmpty());
    assertFalse(expected.differences(Map.of(39, "4")).isEmpty());
  }

  /**
   * Verifies that ioc waits through partial fill until residual cancellation. A disagreement fails
   * the automated check.
   */
  @Test
  void iocWaitsThroughPartialFillUntilResidualCancellation() {
    var evaluator =
        new OrderEvaluator(
            request("ioc", PriceAxis.market(), LifetimeAxis.ioc()), OrderExpectation.ioc(25, 10));
    evaluator.receive(report("ioc", "0", "0", 0, 25));
    assertFalse(evaluator.result().isDone());
    var trade = report("ioc", "F", "1", 10, 15);
    trade.put(32, "10");
    trade.put(31, "100");
    evaluator.receive(trade);
    evaluator.receive(trade);
    assertFalse(evaluator.result().isDone());
    evaluator.receive(report("ioc", "4", "4", 10, 0));
    assertEquals("4", evaluator.result().join().get(39));
  }

  /**
   * Verifies that wrong terminal and quantity regressions fail. A disagreement fails the automated
   * check.
   */
  @Test
  void wrongTerminalAndQuantityRegressionsFail() {
    var evaluator =
        new OrderEvaluator(
            request("bad", PriceAxis.market(), LifetimeAxis.ioc()), OrderExpectation.ioc(25, 25));
    evaluator.receive(report("bad", "4", "4", 0, 0));
    assertTrue(evaluator.result().isCompletedExceptionally());
    var regression =
        new OrderEvaluator(
            request("bad", PriceAxis.market(), LifetimeAxis.ioc()), OrderExpectation.ioc(25, 10));
    var trade = report("bad", "F", "1", 10, 15);
    trade.put(32, "10");
    trade.put(31, "100");
    regression.receive(trade);
    regression.receive(report("bad", "4", "4", 0, 0));
    assertTrue(regression.result().isCompletedExceptionally());
  }

  /**
   * Verifies that missing tags and conflicting duplicates fail. A disagreement fails the automated
   * check.
   */
  @Test
  void missingTagsAndConflictingDuplicatesFail() {
    for (boolean isMissing : List.of(true, false)) {
      var evaluator =
          new OrderEvaluator(
              request("bad", PriceAxis.market(), LifetimeAxis.ioc()), OrderExpectation.ioc(25, 0));
      var ack = report("bad", "0", "0", 0, 25);
      if (isMissing) ack.remove(17);
      else {
        evaluator.receive(ack);
        ack.put(151, "24");
      }
      evaluator.receive(ack);
      assertTrue(evaluator.result().isCompletedExceptionally());
    }
  }

  /**
   * Verifies that fok rejects partial terminal but allows multiple atomic fills. A disagreement
   * fails the automated check.
   */
  @Test
  void fokRejectsPartialTerminalButAllowsMultipleAtomicFills() {
    var evaluator =
        new OrderEvaluator(
            request("fok", PriceAxis.market(), LifetimeAxis.fok()), OrderExpectation.fok(25, true));
    var first = report("fok", "F", "1", 10, 15);
    first.put(32, "10");
    first.put(31, "100");
    evaluator.receive(first);
    var second = report("fok", "F", "2", 25, 0);
    second.put(32, "15");
    second.put(31, "100.05");
    evaluator.receive(second);
    assertFalse(evaluator.result().isCompletedExceptionally());
    assertTrue(evaluator.result().isDone());
    var partial =
        new OrderEvaluator(
            request("bad", PriceAxis.market(), LifetimeAxis.fok()),
            OrderExpectation.fok(25, false));
    var partialTrade = report("bad", "F", "1", 10, 15);
    partialTrade.put(32, "10");
    partialTrade.put(31, "100");
    partial.receive(partialTrade);
    partial.receive(report("bad", "4", "4", 10, 0));
    assertTrue(partial.result().isCompletedExceptionally());
  }

  /**
   * Verifies that register before send handles synchronous report and session isolation. A
   * disagreement fails the automated check.
   */
  @Test
  void registerBeforeSendHandlesSynchronousReportAndSessionIsolation() {
    var reference = new AtomicReference<OrderRunner>();
    try (var runner =
        new OrderRunner(
            order -> {
              reference.get().receive("other", report(order.clientId(), "4", "4", 0, 0));
              reference.get().receive(order.session(), report(order.clientId(), "4", "4", 0, 0));
            })) {
      reference.set(runner);
      var order = request("fast", PriceAxis.market(), LifetimeAxis.ioc());
      assertEquals(
          "4",
          runner.submit(order, OrderExpectation.ioc(25, 0), Duration.ofSeconds(1)).join().get(39));
      assertThrows(
          IllegalArgumentException.class,
          () -> runner.submit(order, OrderExpectation.ioc(25, 0), Duration.ofSeconds(1)));
    }
  }

  /**
   * Verifies that timeout transport failure and close cannot succeed. A disagreement fails the
   * automated check.
   */
  @Test
  void timeoutTransportFailureAndCloseCannotSucceed() {
    try (var runner = new OrderRunner(order -> {})) {
      var result =
          runner.submit(
              request("timeout", PriceAxis.market(), LifetimeAxis.ioc()),
              OrderExpectation.ioc(25, 0),
              Duration.ofMillis(20));
      assertThrows(CompletionException.class, result::join);
      var pending =
          runner.submit(
              request("close", PriceAxis.market(), LifetimeAxis.ioc()),
              OrderExpectation.ioc(25, 0),
              Duration.ofSeconds(10));
      runner.close();
      assertTrue(pending.isCompletedExceptionally());
    }
    try (var runner =
        new OrderRunner(
            order -> {
              throw new IllegalStateException("offline");
            })) {
      assertTrue(
          runner
              .submit(
                  request("offline", PriceAxis.market(), LifetimeAxis.ioc()),
                  OrderExpectation.ioc(25, 0),
                  Duration.ofSeconds(1))
              .isCompletedExceptionally());
    }
  }
}
