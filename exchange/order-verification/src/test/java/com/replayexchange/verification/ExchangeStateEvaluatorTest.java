package com.replayexchange.verification;

import static org.junit.jupiter.api.Assertions.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.replayexchange.sdk.order.*;
import com.replayexchange.sdk.execution.*;
import com.replayexchange.verification.service.evaluation.ExchangeStateEvaluator;
import java.math.BigDecimal;
import java.time.Duration;
import java.util.*;
import org.junit.jupiter.api.Test;

/** Deliberately corrupt independent evidence to prove that a correct report alone cannot pass. */
class ExchangeStateEvaluatorTest {
  /**
   * Fresh rejections may reserve an identity, but must not own an order record or live queue entry.
   */
  @Test
  void rejectedReportCannotHideAnAdmittedOrder() throws Exception {
    try (var exchange = EngineCompositionTest.exchange()) {
      var request =
          EngineCompositionTest.order(
              "Sa",
              "reject",
              '1',
              25,
              new NewOrder(),
              PriceAxis.limit(new BigDecimal("100.01")),
              LifetimeAxis.day());
      var expectation =
          new OrderExpectation(
              new ExpectedReport(Map.of(35, "8", 39, "8", 151, "0"), Set.of()), 0, 25, false);
      var report = exchange.runner().submit(request, expectation, Duration.ofSeconds(2)).join();
      ObjectNode evidence = new ObjectMapper().valueToTree(exchange.inspect("Sa", "reject"));
      var evaluator = new ExchangeStateEvaluator();
      assertTrue(evaluator.differences(evidence, report, "REJECTED").isEmpty());
      ((ObjectNode) evidence.path("receipt").path("after")).put("hasOrderRecord", true);
      assertFalse(evaluator.differences(evidence, report, "REJECTED").isEmpty());
    }
  }

  /**
   * Missing, old-generation and invariant-breaking snapshots must fail even with a correct
   * acknowledgement.
   */
  @Test
  void missingOrCorruptEvidenceCannotPass() throws Exception {
    try (var exchange = EngineCompositionTest.exchange()) {
      var request =
          EngineCompositionTest.order(
              "Sa",
              "rest",
              '1',
              25,
              new NewOrder(),
              PriceAxis.limit(new BigDecimal("99")),
              LifetimeAxis.day());
      var report =
          exchange
              .runner()
              .submit(request, OrderExpectation.resting(25), Duration.ofSeconds(2))
              .join();
      ObjectNode evidence = new ObjectMapper().valueToTree(exchange.inspect("Sa", "rest"));
      var evaluator = new ExchangeStateEvaluator();
      assertTrue(evaluator.differences(evidence, report, "ACTIVE").isEmpty());
      ObjectNode incorrect = evidence.deepCopy();
      ((ObjectNode) incorrect.path("receipt").path("after")).put("leavesQty", -1);
      assertFalse(evaluator.differences(incorrect, report, "ACTIVE").isEmpty());
      incorrect = evidence.deepCopy();
      incorrect.putArray("invariantErrors").add("FIFO priority is reversed");
      assertFalse(evaluator.differences(incorrect, report, "ACTIVE").isEmpty());
      incorrect = evidence.deepCopy();
      incorrect.put("generation", 999);
      assertFalse(evaluator.differences(incorrect, report, "ACTIVE").isEmpty());
      incorrect = evidence.deepCopy();
      incorrect.putObject("receipt");
      assertFalse(evaluator.differences(incorrect, report, "ACTIVE").isEmpty());
    }
  }
}
