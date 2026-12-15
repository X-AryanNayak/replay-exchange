package com.replayexchange.matchingengine;

import static org.junit.jupiter.api.Assertions.*;

import com.replayexchange.common.codec.ExecutionInstructions;
import com.replayexchange.common.codec.OptionalOrderFields;
import com.replayexchange.common.codec.OrderCommandCodec;
import java.nio.file.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Regression scenarios for pricing references, risk policies and atomic rejection. */
class PricingAndRiskTest {
  /**
   * Verifies that trailing peg cannot park immediate time in force orders. A disagreement fails the
   * automated check.
   */
  @Test
  void trailingPegCannotParkImmediateTimeInForceOrders() throws Exception {
    try (var fixture = new EngineFixture()) {
      for (int tif : new int[] {'3', '4'}) {
        OrderCommandCodec.encode(
            fixture.command,
            0,
            1,
            1,
            0,
            '2',
            'P',
            tif,
            tif,
            0,
            10,
            0,
            0,
            0,
            ExecutionInstructions.bit('a'),
            1000,
            0,
            0,
            ExecutionInstructions.accountId("ACC1"),
            10,
            OptionalOrderFields.PEG_OFFSET);
        fixture.engine.onOrderCommand(fixture.command, 0, false);
        assertEquals(11, fixture.reports.getLast().reason());
        assertEquals('8', fixture.reports.getLast().execution());
        assertNull(fixture.order(1, tif));
      }
    }
  }

  @TempDir Path configurationDirectory;

  /**
   * Configure a different STP policy without modifying production configuration.
   *
   * @param policy policy supplied for this operation
   * @return configuration with policy result
   */
  private Path configurationWithPolicy(String policy) throws Exception {
    try (var files = Files.list(Path.of("../config"))) {
      for (Path file : files.toList())
        if (file.toString().endsWith(".yml"))
          Files.copy(file, configurationDirectory.resolve(file.getFileName()));
    }
    Path sessions = configurationDirectory.resolve("fix-sessions.yml");
    Files.writeString(sessions, Files.readString(sessions).replace("CANCEL_NEWEST", policy));
    return configurationDirectory;
  }

  /**
   * Verifies that cancel oldest removes self quote and continues to other account. A disagreement
   * fails the automated check.
   */
  @Test
  void cancelOldestRemovesSelfQuoteAndContinuesToOtherAccount() throws Exception {
    try (var fixture = new EngineFixture(configurationWithPolicy("CANCEL_OLDEST"))) {
      fixture.order(1, 1, '2', '2', '0', 10, 10000);
      fixture.order(2, 1, '2', '2', '0', 10, 10000);
      fixture.order(1, 2, '1', '2', '4', 10, 10000);
      assertEquals('4', fixture.order(1, 1).status);
      assertEquals('2', fixture.order(1, 2).status);
      assertEquals('2', fixture.order(2, 1).status);
    }
  }

  /**
   * Verifies that decrement and cancel never manufactures trades. A disagreement fails the
   * automated check.
   */
  @Test
  void decrementAndCancelNeverManufacturesTrades() throws Exception {
    try (var fixture = new EngineFixture(configurationWithPolicy("DECREMENT_AND_CANCEL"))) {
      fixture.order(1, 1, '2', '2', '0', 20, 10000);
      fixture.order(1, 2, '1', '2', '0', 10, 10000);
      assertEquals(10, fixture.order(1, 1).quantity);
      assertEquals(10, fixture.order(1, 1).leavesQty);
      assertEquals('4', fixture.order(1, 2).status);
      assertEquals(0, fixture.engine.book(0).totalVolume);
      assertTrue(fixture.reports.stream().noneMatch(report -> report.family() == 2));
      assertTrue(
          fixture.reports.stream()
              .anyMatch(report -> report.execution() == 'D' && report.reason() == 5));
    }
  }

  /**
   * Verifies that strict limit skips better prices and fok uses same eligibility. A disagreement
   * fails the automated check.
   */
  @Test
  void strictLimitSkipsBetterPricesAndFokUsesSameEligibility() throws Exception {
    try (var fixture = new EngineFixture()) {
      fixture.order(-3, 1, '2', '2', '0', 10, 9995);
      fixture.order(-3, 2, '2', '2', '0', 10, 10000);
      fixture.send(
          1, 1, 1, 0, 0, '1', '2', '4', 10, 10000, 0, 0, ExecutionInstructions.bit('b'), 0, 0);
      assertEquals('2', fixture.order(1, 1).status);
      assertEquals(10000, fixture.order(1, 1).averagePrice);
      assertEquals(10, fixture.order(-3, 1).leavesQty);
    }
  }

  /**
   * Verifies that unavailable peg rejects before new ack and replacement preserves original. A
   * disagreement fails the automated check.
   */
  @Test
  void unavailablePegRejectsBeforeNewAckAndReplacementPreservesOriginal() throws Exception {
    try (var fixture = new EngineFixture()) {
      fixture.send(1, 1, 1, 0, 0, '1', 'P', '0', 10, 0, 0, 0, ExecutionInstructions.bit('O'), 0, 0);
      assertEquals(1, fixture.reports.size());
      assertEquals('8', fixture.reports.getLast().execution());
      assertTrue(fixture.reports.getLast().orderId() < 0);
      fixture.send(1, 1, 2, 0, 0, '1', 'P', '0', 10, 0, 0, 0, ExecutionInstructions.bit('L'), 0, 0);
      long priority = fixture.order(1, 2).priority;
      fixture.send(3, 1, 3, 2, 0, '1', 'P', '0', 20, 0, 0, 0, ExecutionInstructions.bit('O'), 0, 0);
      assertEquals(7, fixture.reports.getLast().family());
      assertEquals(2, fixture.order(1, 2).clOrdId);
      assertEquals(10, fixture.order(1, 2).leavesQty);
      assertEquals(priority, fixture.order(1, 2).priority);
    }
  }

  /**
   * Verifies that midpoint primary and market pegs use current book references. A disagreement
   * fails the automated check.
   */
  @Test
  void midpointPrimaryAndMarketPegsUseCurrentBookReferences() throws Exception {
    try (var fixture = new EngineFixture()) {
      fixture.order(-3, 1, '1', '2', '0', 10, 9990);
      fixture.order(-3, 2, '2', '2', '0', 10, 10010);
      fixture.send(1, 1, 1, 0, 0, '1', 'P', '0', 10, 0, 0, 0, ExecutionInstructions.bit('M'), 0, 0);
      assertEquals(10000, fixture.order(1, 1).slot.effectivePrice);
      fixture.send(1, 1, 2, 0, 0, '1', 'P', '0', 10, 0, 0, 0, ExecutionInstructions.bit('R'), 0, 0);
      assertEquals(10000, fixture.order(1, 2).slot.effectivePrice);
      fixture.send(1, 1, 3, 0, 0, '1', 'P', '3', 10, 0, 0, 0, ExecutionInstructions.bit('P'), 0, 0);
      assertEquals(10010, fixture.order(1, 3).averagePrice);
      assertEquals('2', fixture.order(1, 3).status);
    }
  }

  /**
   * Verifies that opening and vwap pegs use only actual prints. A disagreement fails the automated
   * check.
   */
  @Test
  void openingAndVwapPegsUseOnlyActualPrints() throws Exception {
    try (var fixture = new EngineFixture()) {
      fixture.order(-3, 1, '2', '2', '0', 10, 10010);
      fixture.order(-4, 1, '1', '2', '0', 10, 10010);
      fixture.order(-3, 2, '2', '2', '0', 10, 10020);
      fixture.order(-4, 2, '1', '2', '0', 10, 10020);
      fixture.send(1, 1, 1, 0, 0, '1', 'P', '0', 10, 0, 0, 0, ExecutionInstructions.bit('O'), 0, 0);
      fixture.send(1, 1, 2, 0, 0, '1', 'P', '0', 10, 0, 0, 0, ExecutionInstructions.bit('W'), 0, 0);
      assertEquals(10010, fixture.order(1, 1).slot.effectivePrice);
      assertEquals(10015, fixture.order(1, 2).slot.effectivePrice);
    }
  }

  /**
   * Verifies that trailing sell follows favorable print then triggers on reversal. A disagreement
   * fails the automated check.
   */
  @Test
  void trailingSellFollowsFavorablePrintThenTriggersOnReversal() throws Exception {
    try (var fixture = new EngineFixture()) {
      OrderCommandCodec.encode(
          fixture.command,
          0,
          1,
          1,
          0,
          '2',
          'P',
          '0',
          1,
          0,
          10,
          0,
          0,
          0,
          ExecutionInstructions.bit('a'),
          1000,
          0,
          0,
          ExecutionInstructions.accountId("ACC1"),
          10,
          OptionalOrderFields.PEG_OFFSET);
      fixture.engine.onOrderCommand(fixture.command, 0, false);
      assertEquals(9990, fixture.order(1, 1).stopPrice);
      fixture.order(-3, 1, '2', '2', '0', 10, 10020);
      fixture.order(-4, 1, '1', '2', '0', 10, 10020);
      assertEquals(10010, fixture.order(1, 1).stopPrice);
      fixture.order(-3, 2, '1', '2', '0', 20, 10010);
      fixture.order(-4, 2, '2', '2', '0', 10, 10010);
      assertEquals('2', fixture.order(1, 1).status);
      assertEquals(10010, fixture.order(1, 1).averagePrice);
    }
  }

  /**
   * Verifies that market if touched uses inverse stop direction. A disagreement fails the automated
   * check.
   */
  @Test
  void marketIfTouchedUsesInverseStopDirection() throws Exception {
    try (var fixture = new EngineFixture()) {
      fixture.send(1, 1, 1, 0, 0, '1', 'J', '0', 10, 0, 9990, 0, 0, 0, 0);
      fixture.order(-3, 1, '1', '2', '0', 10, 9990);
      fixture.order(-3, 2, '2', '2', '0', 10, 9995);
      fixture.order(-4, 1, '2', '2', '0', 10, 9990);
      assertEquals('2', fixture.order(1, 1).status);
      assertEquals(9995, fixture.order(1, 1).averagePrice);
    }
  }

  /**
   * Verifies that rejected cancel has separate family and stale id does not expose live state. A
   * disagreement fails the automated check.
   */
  @Test
  void rejectedCancelHasSeparateFamilyAndStaleIdDoesNotExposeLiveState() throws Exception {
    try (var fixture = new EngineFixture()) {
      fixture.order(1, 1, '1', '2', '0', 20, 10000);
      fixture.send(3, 1, 2, 1, 0, '1', '2', '0', 10, 10000, 0, 0, 0, 0, 0);
      fixture.send(2, 1, 3, 1, 0, '1', 0, 0, 0, 0, 0, 0, 0, 0, 0);
      assertEquals(7, fixture.reports.getLast().family());
      assertEquals('8', fixture.reports.getLast().status());
      assertTrue(fixture.reports.getLast().orderId() < 0);
      assertEquals(10, fixture.order(1, 2).leavesQty);
    }
  }
}
