package com.replayexchange.matchingengine;

import static org.junit.jupiter.api.Assertions.*;

import com.replayexchange.common.codec.ExecutionInstructions;
import com.replayexchange.common.codec.OptionalOrderFields;
import com.replayexchange.common.codec.OrderCommandCodec;
import org.junit.jupiter.api.Test;

/** Boundary checks protect live state, retain identities and honor validation precedence. */
class OrderValidationTest {
  /**
   * Verifies that exhausted alias capacity cannot cancel replacement target. A disagreement fails
   * the automated check.
   */
  @Test
  void exhaustedAliasCapacityCannotCancelReplacementTarget() throws Exception {
    try (var fixture = new EngineFixture(java.nio.file.Path.of("../config"), null, 2)) {
      fixture.order(1, 1, '1', '2', '0', 10, 10000);
      for (int identifier = 2; identifier <= 8; identifier++)
        fixture.send(
            3,
            1,
            identifier,
            identifier - 1,
            0,
            '1',
            '2',
            '0',
            10 + identifier,
            10000,
            0,
            0,
            0,
            0,
            0);
      fixture.send(3, 1, 9, 8, 0, '1', '2', '0', 30, 10000, 0, 0, 0, 0, 0);
      assertEquals(7, fixture.reports.getLast().family());
      assertEquals(3, fixture.reports.getLast().reason());
      assertEquals(8, fixture.order(1, 8).clOrdId);
      assertEquals(18, fixture.order(1, 8).leavesQty);
      assertNotNull(fixture.order(1, 8).slot);
    }
  }

  /**
   * Verifies that explicit zero optional fields are not treated as absent. A disagreement fails the
   * automated check.
   */
  @Test
  void explicitZeroOptionalFieldsAreNotTreatedAsAbsent() throws Exception {
    try (var fixture = new EngineFixture()) {
      OrderCommandCodec.encode(
          fixture.command,
          0,
          1,
          1,
          0,
          '1',
          '1',
          '0',
          1,
          0,
          10,
          0,
          0,
          0,
          0,
          1000,
          0,
          0,
          ExecutionInstructions.accountId("ACC1"),
          0,
          OptionalOrderFields.PRICE);
      fixture.engine.onOrderCommand(fixture.command, 0, false);
      assertEquals('8', fixture.reports.getLast().execution());
      assertEquals(3, fixture.reports.getLast().reason());
      assertNull(fixture.order(1, 1));
    }
  }

  /**
   * Verifies that invalid modifiers reject before admission. A disagreement fails the automated
   * check.
   */
  @Test
  void invalidModifiersRejectBeforeAdmission() throws Exception {
    try (var fixture = new EngineFixture()) {
      long[] flags = {
        ExecutionInstructions.bit('A') | ExecutionInstructions.bit('B'),
        ExecutionInstructions.bit('J') | ExecutionInstructions.bit('K'),
        ExecutionInstructions.bit('c'),
        ExecutionInstructions.bit('0'),
        ExecutionInstructions.bit('L')
      };
      for (int index = 0; index < flags.length; index++) {
        fixture.send(1, 1, index + 1, 0, 0, '1', '2', '0', 10, 10000, 0, 0, flags[index], 0, 0);
        assertEquals(11, fixture.reports.getLast().reason());
        assertNull(fixture.order(1, index + 1));
      }
      fixture.send(
          1, 2, 100, 0, 0, '1', '2', '0', 10, 10000, 0, 0, ExecutionInstructions.bit('b'), 0, 0);
      assertEquals(11, fixture.reports.getLast().reason());
    }
  }

  /**
   * Verifies that malformed quantity tick band and expiry have stable reasons. A disagreement fails
   * the automated check.
   */
  @Test
  void malformedQuantityTickBandAndExpiryHaveStableReasons() throws Exception {
    try (var fixture = new EngineFixture()) {
      fixture.order(1, 1, '1', '2', '0', 0, 10000);
      assertEquals(13, fixture.reports.getLast().reason());
      fixture.order(1, 2, '1', '2', '0', 10, 10001);
      assertEquals(3, fixture.reports.getLast().reason());
      fixture.order(1, 3, '1', '2', '0', 10, 11005);
      assertEquals(3, fixture.reports.getLast().reason());
      fixture.send(1, 1, 4, 0, 0, '1', '2', '6', 10, 10000, 0, 0, 0, 0, 1000);
      assertEquals(4, fixture.reports.getLast().reason());
      fixture.send(1, 1, 5, 0, 0, '1', '2', '0', 10, 10000, 0, 0, 0, 0, 2000);
      assertEquals(11, fixture.reports.getLast().reason());
    }
  }

  /**
   * Verifies that market gate wins over quantity and duplicate checks. A disagreement fails the
   * automated check.
   */
  @Test
  void marketGateWinsOverQuantityAndDuplicateChecks() throws Exception {
    try (var fixture = new EngineFixture()) {
      fixture.order(1, 1, '1', '2', '0', 10, 10000);
      fixture.engine.halt();
      fixture.order(1, 1, '1', '2', '0', 0, 10001);
      assertEquals(2, fixture.reports.getLast().reason());
      assertEquals(10, fixture.order(1, 1).leavesQty);
    }
  }

  /**
   * Verifies that rejected identifiers cannot be reused. A disagreement fails the automated check.
   */
  @Test
  void rejectedIdentifiersCannotBeReused() throws Exception {
    try (var fixture = new EngineFixture()) {
      fixture.order(1, 1, '1', '2', '0', 0, 10000);
      fixture.order(1, 1, '1', '2', '0', 10, 10000);
      assertEquals(6, fixture.reports.getLast().reason());
      assertNull(fixture.order(1, 1));
    }
  }

  /**
   * Verifies that pool exhaustion rejects without overwriting and released slots are reusable. A
   * disagreement fails the automated check.
   */
  @Test
  void poolExhaustionRejectsWithoutOverwritingAndReleasedSlotsAreReusable() throws Exception {
    try (var fixture = new EngineFixture()) {
      for (int index = 1; index <= 64; index++) fixture.order(1, index, '1', '2', '0', 10, 10000);
      fixture.order(1, 65, '1', '2', '0', 10, 10000);
      assertEquals(3, fixture.reports.getLast().reason());
      fixture.send(2, 1, 66, 1, 0, '1', 0, 0, 0, 0, 0, 0, 0, 0, 0);
      fixture.order(1, 67, '1', '2', '0', 10, 10000);
      assertEquals(10, fixture.order(1, 67).leavesQty);
      assertEquals('4', fixture.order(1, 66).status);
      assertEquals(640, fixture.engine.book(0).bids.best().quantity);
    }
  }

  /**
   * Verifies that total quantity below cumulative and no op replacements preserve live order. A
   * disagreement fails the automated check.
   */
  @Test
  void totalQuantityBelowCumulativeAndNoOpReplacementsPreserveLiveOrder() throws Exception {
    try (var fixture = new EngineFixture()) {
      fixture.order(1, 1, '2', '2', '0', 20, 10000);
      fixture.order(2, 1, '1', '2', '0', 10, 10000);
      fixture.send(3, 1, 2, 1, 0, '2', '2', '0', 5, 10000, 0, 0, 0, 0, 0);
      assertEquals(7, fixture.reports.getLast().family());
      fixture.send(3, 1, 3, 1, 0, '2', '2', '0', 20, 10000, 0, 0, 0, 0, 0);
      assertEquals(11, fixture.reports.getLast().reason());
      assertEquals(1, fixture.order(1, 1).clOrdId);
      assertEquals(10, fixture.order(1, 1).leavesQty);
      fixture.send(3, 1, 4, 1, 0, '2', '2', '0', 10, 10000, 0, 0, 0, 0, 0);
      assertEquals('2', fixture.order(1, 4).status);
      assertNull(fixture.engine.book(0).asks.best());
    }
  }

  /**
   * Verifies that gateway cannot impersonate system session. A disagreement fails the automated
   * check.
   */
  @Test
  void gatewayCannotImpersonateSystemSession() throws Exception {
    try (var fixture = new EngineFixture()) {
      OrderCommandCodec.encode(
          fixture.command,
          0,
          1,
          -3,
          0,
          '1',
          '2',
          '0',
          1,
          0,
          10,
          10000,
          0,
          0,
          0,
          1000,
          0,
          0,
          -3,
          0,
          1);
      fixture.engine.onOrderCommand(fixture.command, 0, false);
      assertEquals(15, fixture.reports.getLast().reason());
      assertNull(fixture.engine.book(0).bids.best());
    }
  }

  /**
   * Verifies that reset clears retained history and gtc book only after end. A disagreement fails
   * the automated check.
   */
  @Test
  void resetClearsRetainedHistoryAndGtcBookOnlyAfterEnd() throws Exception {
    try (var fixture = new EngineFixture()) {
      fixture.order(1, 1, '1', '2', '1', 10, 10000);
      assertThrows(IllegalStateException.class, fixture.engine::reset);
      fixture.engine.end();
      assertEquals(10, fixture.order(1, 1).leavesQty);
      fixture.engine.reset();
      assertNull(fixture.order(1, 1));
      fixture.engine.start();
      fixture.order(1, 1, '1', '2', '0', 10, 10000);
      assertEquals('0', fixture.order(1, 1).status);
    }
  }
}
