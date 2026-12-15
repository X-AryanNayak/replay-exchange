package com.replayexchange.matchingengine;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class FokWorkflowTest {
  /**
   * Verifies that iceberg replenishment cannot hide an intervening self trade block. A disagreement
   * fails the automated check.
   */
  @Test
  void icebergReplenishmentCannotHideAnInterveningSelfTradeBlock() throws Exception {
    try (var fixture = new EngineFixture()) {
      fixture.send(1, -3, 1, 0, 0, '2', '2', '0', 20, 10000, 0, 5, 0, 0, 0);
      fixture.order(1, 1, '2', '2', '0', 10, 10000);
      fixture.order(1, 2, '1', '2', '4', 15, 10000);
      assertEquals(0, fixture.order(1, 2).cumQty);
      assertEquals(20, fixture.order(-3, 1).leavesQty);
      assertEquals(10, fixture.order(1, 1).leavesQty);
    }
  }

  /**
   * Verifies that insufficient liquidity leaves book untouched. A disagreement fails the automated
   * check.
   */
  @Test
  void insufficientLiquidityLeavesBookUntouched() throws Exception {
    try (var fixture = new EngineFixture()) {
      fixture.order(-3, 1, '2', '2', '0', 10, 10000);
      fixture.order(1, 1, '1', '2', '4', 25, 10000);
      assertEquals('4', fixture.order(1, 1).status);
      assertEquals(0, fixture.order(1, 1).cumQty);
      assertEquals(10, fixture.order(-3, 1).leavesQty);
      assertEquals(10000, fixture.engine.book(0).lastPrice);
    }
  }

  /**
   * Verifies that aggregates several levels and fills completely. A disagreement fails the
   * automated check.
   */
  @Test
  void aggregatesSeveralLevelsAndFillsCompletely() throws Exception {
    try (var fixture = new EngineFixture()) {
      fixture.order(-3, 1, '2', '2', '0', 10, 10000);
      fixture.order(-3, 2, '2', '2', '0', 15, 10005);
      fixture.order(1, 1, '1', '2', '4', 25, 10005);
      assertEquals('2', fixture.order(1, 1).status);
      assertEquals(25, fixture.order(1, 1).cumQty);
      assertEquals(10003, fixture.order(1, 1).averagePrice);
    }
  }

  /**
   * Verifies that counts iceberg reserves but preserves replenishment fifo. A disagreement fails
   * the automated check.
   */
  @Test
  void countsIcebergReservesButPreservesReplenishmentFifo() throws Exception {
    try (var fixture = new EngineFixture()) {
      fixture.send(1, -3, 1, 0, 0, '2', '2', '0', 20, 10000, 0, 5, 0, 0, 0);
      fixture.order(-3, 2, '2', '2', '0', 5, 10000);
      fixture.order(1, 1, '1', '2', '4', 25, 10000);
      assertEquals('2', fixture.order(1, 1).status);
      assertEquals('2', fixture.order(-3, 2).status);
    }
  }

  /**
   * Verifies that self trade block cancels before any partial execution. A disagreement fails the
   * automated check.
   */
  @Test
  void selfTradeBlockCancelsBeforeAnyPartialExecution() throws Exception {
    try (var fixture = new EngineFixture()) {
      fixture.order(-3, 1, '2', '2', '0', 5, 9995);
      fixture.order(1, 1, '2', '2', '0', 20, 10000);
      fixture.order(1, 2, '1', '2', '4', 10, 10000);
      assertEquals(0, fixture.order(1, 2).cumQty);
      assertEquals(5, fixture.order(-3, 1).leavesQty);
      assertEquals(20, fixture.order(1, 1).leavesQty);
    }
  }

  /**
   * Verifies that rejects minimum quantity modifier and supports fix42 market. A disagreement fails
   * the automated check.
   */
  @Test
  void rejectsMinimumQuantityModifierAndSupportsFix42Market() throws Exception {
    try (var fixture = new EngineFixture()) {
      fixture.send(1, 1, 1, 0, 0, '1', '2', '4', 25, 10000, 0, 0, 0, 5, 0);
      assertEquals('8', fixture.reports.getLast().execution());
      fixture.order(-3, 1, '2', '2', '0', 25, 10000);
      fixture.order(2, 1, '1', '1', '4', 25, 0);
      assertEquals('2', fixture.order(2, 1).status);
    }
  }
}
