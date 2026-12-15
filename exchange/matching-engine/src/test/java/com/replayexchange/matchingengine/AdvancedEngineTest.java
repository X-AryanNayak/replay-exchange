package com.replayexchange.matchingengine;

import static org.junit.jupiter.api.Assertions.*;

import com.replayexchange.common.codec.ExecutionInstructions;
import com.replayexchange.matchingengine.service.calculation.TradeValueAccumulator;
import org.junit.jupiter.api.Test;

class AdvancedEngineTest {
  /**
   * Verifies that stop triggers on real trade and runs through normal matching. A disagreement
   * fails the automated check.
   */
  @Test
  void stopTriggersOnRealTradeAndRunsThroughNormalMatching() throws Exception {
    try (var fixture = new EngineFixture()) {
      fixture.order(-3, 1, '2', '2', '0', 10, 10005);
      fixture.order(-3, 2, '2', '2', '0', 10, 10010);
      fixture.send(1, 1, 1, 0, 0, '1', '3', '0', 10, 0, 10005, 0, 0, 0, 0);
      assertNull(fixture.engine.book(0).bids.best());
      fixture.order(2, 1, '1', '2', '0', 10, 10005);
      assertEquals('2', fixture.order(1, 1).status);
      assertEquals(10010, fixture.order(1, 1).averagePrice);
    }
  }

  /**
   * Verifies that stop limit rejects wrong direction and can be cancelled while parked. A
   * disagreement fails the automated check.
   */
  @Test
  void stopLimitRejectsWrongDirectionAndCanBeCancelledWhileParked() throws Exception {
    try (var fixture = new EngineFixture()) {
      fixture.send(1, 1, 1, 0, 0, '1', '4', '0', 10, 10000, 10005, 0, 0, 0, 0);
      assertEquals('8', fixture.reports.getLast().execution());
      fixture.send(1, 1, 2, 0, 0, '1', '4', '0', 10, 10010, 10005, 0, 0, 0, 0);
      fixture.send(2, 1, 3, 2, 0, '1', 0, 0, 0, 0, 0, 0, 0, 0, 0);
      assertEquals('4', fixture.order(1, 3).status);
    }
  }

  /**
   * Verifies that gtd expiry precedes new matching at the deadline. A disagreement fails the
   * automated check.
   */
  @Test
  void gtdExpiryPrecedesNewMatchingAtTheDeadline() throws Exception {
    try (var fixture = new EngineFixture()) {
      fixture.send(1, 1, 1, 0, 0, '1', '2', '6', 10, 10000, 0, 0, 0, 0, 2000);
      fixture.clock.writeClock(2000, false, (byte) 1);
      fixture.engine.onClock();
      assertEquals('C', fixture.order(1, 1).status);
      assertNull(fixture.engine.book(0).bids.best());
    }
  }

  /**
   * Verifies that halt and disconnect only cancel opted in orders. A disagreement fails the
   * automated check.
   */
  @Test
  void haltAndDisconnectOnlyCancelOptedInOrders() throws Exception {
    try (var fixture = new EngineFixture()) {
      fixture.send(
          1, 1, 1, 0, 0, '1', '2', '0', 10, 10000, 0, 0, ExecutionInstructions.bit('K'), 0, 0);
      fixture.send(
          1, 1, 2, 0, 0, '1', '2', '0', 10, 9995, 0, 0, ExecutionInstructions.bit('Q'), 0, 0);
      fixture.order(1, 3, '1', '2', '0', 10, 9990);
      fixture.engine.halt();
      assertEquals('4', fixture.order(1, 1).status);
      assertEquals(10, fixture.order(1, 2).leavesQty);
      fixture.engine.sessionDropped(1);
      assertEquals('4', fixture.order(1, 2).status);
      assertEquals(10, fixture.order(1, 3).leavesQty);
    }
  }

  /**
   * Verifies that all or none wakes when several resting orders provide enough liquidity. A
   * disagreement fails the automated check.
   */
  @Test
  void allOrNoneWakesWhenSeveralRestingOrdersProvideEnoughLiquidity() throws Exception {
    try (var fixture = new EngineFixture()) {
      fixture.send(
          1, 1, 1, 0, 0, '1', '2', '0', 20, 10000, 0, 0, ExecutionInstructions.bit('G'), 0, 0);
      fixture.order(-3, 1, '2', '2', '0', 10, 10000);
      assertEquals(0, fixture.order(1, 1).cumQty);
      fixture.order(-3, 2, '2', '2', '0', 10, 10000);
      assertEquals('2', fixture.order(1, 1).status);
    }
  }

  /**
   * Verifies that post only cancels and cancel if not best responds to new quotes. A disagreement
   * fails the automated check.
   */
  @Test
  void postOnlyCancelsAndCancelIfNotBestRespondsToNewQuotes() throws Exception {
    try (var fixture = new EngineFixture()) {
      fixture.order(-3, 1, '2', '2', '0', 10, 10000);
      fixture.send(
          1, 1, 1, 0, 0, '1', '2', '0', 10, 10000, 0, 0, ExecutionInstructions.bit('6'), 0, 0);
      assertEquals('4', fixture.order(1, 1).status);
      assertEquals(10, fixture.order(-3, 1).leavesQty);
      fixture.send(
          1, 1, 2, 0, 0, '1', '2', '0', 10, 9990, 0, 0, ExecutionInstructions.bit('Z'), 0, 0);
      fixture.order(2, 1, '1', '2', '0', 10, 9995);
      assertEquals('4', fixture.order(1, 2).status);
    }
  }

  /**
   * Verifies that market to limit only sweeps best level and rests at executed price. A
   * disagreement fails the automated check.
   */
  @Test
  void marketToLimitOnlySweepsBestLevelAndRestsAtExecutedPrice() throws Exception {
    try (var fixture = new EngineFixture()) {
      fixture.order(-3, 1, '2', '2', '0', 10, 10000);
      fixture.order(-3, 2, '2', '2', '0', 10, 10005);
      fixture.order(1, 1, '1', 'K', '0', 25, 0);
      assertEquals(10, fixture.order(1, 1).cumQty);
      assertEquals(15, fixture.order(1, 1).leavesQty);
      assertEquals(10000, fixture.engine.book(0).bids.best().price);
    }
  }

  /**
   * Verifies that futures require whole lots and reject disclosed quantity. A disagreement fails
   * the automated check.
   */
  @Test
  void futuresRequireWholeLotsAndRejectDisclosedQuantity() throws Exception {
    try (var fixture = new EngineFixture()) {
      fixture.send(1, 1, 1, 0, 1, '1', '2', '0', 10, 10000, 0, 0, 0, 0, 0);
      assertEquals(13, fixture.reports.getLast().reason());
      fixture.send(1, 1, 2, 0, 1, '1', '2', '0', 100, 10000, 0, 25, 0, 0, 0);
      assertEquals(11, fixture.reports.getLast().reason());
    }
  }

  /**
   * Verifies that notional does not overflow at large valid products. A disagreement fails the
   * automated check.
   */
  @Test
  void notionalDoesNotOverflowAtLargeValidProducts() {
    TradeValueAccumulator notional = new TradeValueAccumulator();
    notional.add(9_000_000_000L, 2_000_000_000L);
    notional.add(8_000_000_000L, 2_000_000_000L);
    assertEquals(8_500_000_000L, notional.average(4_000_000_000L));
  }
}
