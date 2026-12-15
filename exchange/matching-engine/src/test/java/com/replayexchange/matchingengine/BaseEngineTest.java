package com.replayexchange.matchingengine;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class BaseEngineTest {
  @Test
  void marketDayFillsAvailableQuantityAndCancelsOnlyTheResidual() throws Exception {
    try (var fixture = new EngineFixture()) {
      fixture.order(-3, 1, '2', '2', '0', 25, 10000);
      fixture.order(1, 1, '1', '1', '0', 5, 0);
      assertEquals('2', fixture.order(1, 1).status);
      assertEquals(5, fixture.order(1, 1).cumQty);
      fixture.order(1, 2, '1', '1', '0', 100, 0);
      assertEquals(20, fixture.order(1, 2).cumQty);
      assertEquals('4', fixture.order(1, 2).status);
      assertEquals(0, fixture.order(1, 2).leavesQty);
    }
  }

  @Test
  void largeLimitDayRemainderTradesAgainstLaterLiquidity() throws Exception {
    try (var fixture = new EngineFixture()) {
      fixture.order(-3, 1, '2', '2', '0', 25000, 10000);
      fixture.order(1, 1, '1', '2', '0', 1_000_000_000, 10000);
      assertEquals('1', fixture.order(1, 1).status);
      assertEquals(999_975_000, fixture.order(1, 1).leavesQty);
      fixture.order(-3, 2, '2', '2', '0', 10, 10000);
      assertEquals(25010, fixture.order(1, 1).cumQty);
      assertEquals(999_974_990, fixture.order(1, 1).leavesQty);
    }
  }

  /**
   * Verifies that fills at resting price and keeps fifo. A disagreement fails the automated check.
   */
  @Test
  void fillsAtRestingPriceAndKeepsFifo() throws Exception {
    try (var fixture = new EngineFixture()) {
      fixture.order(-3, 1, '2', '2', '0', 10, 10000);
      fixture.order(-3, 2, '2', '2', '0', 10, 10000);
      fixture.order(1, 1, '1', '2', '0', 15, 10005);
      assertEquals('2', fixture.order(-3, 1).status);
      assertEquals(5, fixture.order(-3, 2).leavesQty);
      assertEquals(10000, fixture.order(1, 1).averagePrice);
      assertEquals(15, fixture.order(1, 1).cumQty);
    }
  }

  /**
   * Verifies that quantity reduction keeps priority and increase resets it. A disagreement fails
   * the automated check.
   */
  @Test
  void quantityReductionKeepsPriorityAndIncreaseResetsIt() throws Exception {
    try (var fixture = new EngineFixture()) {
      fixture.order(1, 1, '1', '2', '0', 20, 10000);
      fixture.order(2, 1, '1', '2', '0', 10, 10000);
      fixture.send(3, 1, 2, 1, 0, '1', '2', '0', 15, 10000, 0, 0, 0, 0, 0);
      fixture.order(-3, 1, '2', '2', '0', 10, 10000);
      assertEquals(10, fixture.order(1, 2).cumQty);
      fixture.send(3, 1, 3, 2, 0, '1', '2', '0', 30, 10000, 0, 0, 0, 0, 0);
      fixture.order(-3, 2, '2', '2', '0', 10, 10000);
      assertEquals('2', fixture.order(2, 1).status);
    }
  }

  /**
   * Verifies that rejects superseded cancel identity and retains terminal status. A disagreement
   * fails the automated check.
   */
  @Test
  void rejectsSupersededCancelIdentityAndRetainsTerminalStatus() throws Exception {
    try (var fixture = new EngineFixture()) {
      fixture.order(1, 1, '1', '2', '0', 20, 10000);
      fixture.send(3, 1, 2, 1, 0, '1', '2', '0', 15, 10000, 0, 0, 0, 0, 0);
      fixture.send(2, 1, 3, 1, 0, '1', 0, 0, 0, 0, 0, 0, 0, 0, 0);
      assertEquals(7, fixture.reports.getLast().family());
      assertEquals(15, fixture.order(1, 2).leavesQty);
      fixture.send(2, 1, 4, 2, 0, '1', 0, 0, 0, 0, 0, 0, 0, 0, 0);
      assertEquals('4', fixture.order(1, 4).status);
      fixture.send(4, 1, 4, 0, 0, '1', 0, 0, 0, 0, 0, 0, 0, 0, 0);
      assertEquals('I', fixture.reports.getLast().execution());
    }
  }

  /**
   * Verifies that day expires but gtc remains open at end. A disagreement fails the automated
   * check.
   */
  @Test
  void dayExpiresButGtcRemainsOpenAtEnd() throws Exception {
    try (var fixture = new EngineFixture()) {
      fixture.order(1, 1, '1', '2', '0', 10, 10000);
      fixture.order(1, 2, '1', '2', '1', 10, 9995);
      fixture.engine.end();
      assertEquals('C', fixture.order(1, 1).status);
      assertEquals(10, fixture.order(1, 2).leavesQty);
    }
  }

  /**
   * Verifies that empty market is acknowledged then cancelled. A disagreement fails the automated
   * check.
   */
  @Test
  void emptyMarketIsAcknowledgedThenCancelled() throws Exception {
    try (var fixture = new EngineFixture()) {
      fixture.order(1, 1, '1', '1', '0', 10, 0);
      assertEquals('0', fixture.reports.getFirst().execution());
      assertEquals('4', fixture.reports.getLast().execution());
    }
  }
}
