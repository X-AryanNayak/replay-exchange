package com.replayexchange.matchingengine;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class IocWorkflowTest {
  /**
   * Verifies that partial fill cancels residual and never rests. A disagreement fails the automated
   * check.
   */
  @Test
  void partialFillCancelsResidualAndNeverRests() throws Exception {
    try (var fixture = new EngineFixture()) {
      fixture.order(-3, 1, '2', '2', '0', 10, 10000);
      fixture.order(1, 1, '1', '2', '3', 25, 10000);
      var order = fixture.order(1, 1);
      assertEquals(10, order.cumQty);
      assertEquals(0, order.leavesQty);
      assertEquals('4', order.status);
      assertNull(fixture.engine.book(0).bids.best());
      assertEquals(10000, order.averagePrice);
    }
  }

  /**
   * Verifies that full fill has no cancellation report. A disagreement fails the automated check.
   */
  @Test
  void fullFillHasNoCancellationReport() throws Exception {
    try (var fixture = new EngineFixture()) {
      fixture.order(-3, 1, '2', '2', '0', 25, 10000);
      fixture.order(1, 1, '1', '2', '3', 25, 10000);
      assertEquals('2', fixture.order(1, 1).status);
      assertFalse(
          fixture.reports.stream()
              .anyMatch(report -> report.session() == 1 && report.execution() == '4'));
    }
  }

  /**
   * Verifies that market ioc and fix42 use same canonical workflow. A disagreement fails the
   * automated check.
   */
  @Test
  void marketIocAndFix42UseSameCanonicalWorkflow() throws Exception {
    try (var fixture = new EngineFixture()) {
      fixture.order(-3, 1, '2', '2', '0', 10, 10000);
      fixture.order(2, 1, '1', '1', '3', 25, 0);
      assertEquals(10, fixture.order(2, 1).cumQty);
      assertEquals('4', fixture.order(2, 1).status);
    }
  }

  /**
   * Verifies that minimum quantity failure does not touch resting liquidity. A disagreement fails
   * the automated check.
   */
  @Test
  void minimumQuantityFailureDoesNotTouchRestingLiquidity() throws Exception {
    try (var fixture = new EngineFixture()) {
      fixture.order(-3, 1, '2', '2', '0', 10, 10000);
      fixture.send(1, 1, 1, 0, 0, '1', '2', '3', 25, 10000, 0, 0, 0, 15, 0);
      assertEquals(0, fixture.order(1, 1).cumQty);
      assertEquals(10, fixture.order(-3, 1).leavesQty);
    }
  }

  /**
   * Verifies that incompatible stop and disclosed quantity are rejected before acknowledgement. A
   * disagreement fails the automated check.
   */
  @Test
  void incompatibleStopAndDisclosedQuantityAreRejectedBeforeAcknowledgement() throws Exception {
    try (var fixture = new EngineFixture()) {
      fixture.send(1, 1, 1, 0, 0, '1', '3', '3', 25, 0, 10005, 0, 0, 0, 0);
      assertEquals('8', fixture.reports.getLast().execution());
      fixture.send(1, 1, 2, 0, 0, '1', '2', '3', 25, 10000, 0, 5, 0, 0, 0);
      assertEquals('8', fixture.reports.getLast().execution());
    }
  }
}
