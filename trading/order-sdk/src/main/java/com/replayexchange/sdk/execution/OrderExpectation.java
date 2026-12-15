package com.replayexchange.sdk.execution;

import java.util.*;

/**
 * Per-order completion policy; exact expected fills come from the scenario's controlled liquidity.
 */
public record OrderExpectation(
    ExpectedReport terminal, long initialCumulative, long expectedQuantity, boolean isFillOrKill) {
  public OrderExpectation {
    Objects.requireNonNull(terminal);
    if (initialCumulative < 0 || expectedQuantity < 0 || initialCumulative > expectedQuantity)
      throw new IllegalArgumentException("Invalid quantity expectation");
  }

  /**
   * IOC completes filled or cancelled; a partial fill followed by cancellation has OrderStatus=4,
   * not 1.
   *
   * @param quantity quantity supplied for this operation
   * @param filled filled supplied for this operation
   * @return ioc result
   */
  public static OrderExpectation ioc(long quantity, long filled) {
    if (filled < 0 || filled > quantity)
      throw new IllegalArgumentException("Invalid expected fill");
    String terminalStatus = filled == quantity ? "2" : "4";
    return new OrderExpectation(
        new ExpectedReport(
            Map.of(35, "8", 39, terminalStatus, 14, Long.toString(filled), 151, "0"), Set.of()),
        0,
        quantity,
        false);
  }

  /**
   * FOK cannot accept a partial fill, even if a later cancellation makes leaves zero.
   *
   * @param quantity quantity supplied for this operation
   * @param shouldFill should fill supplied for this operation
   * @return fok result
   */
  public static OrderExpectation fok(long quantity, boolean shouldFill) {
    var expected = ioc(quantity, shouldFill ? quantity : 0);
    return new OrderExpectation(expected.terminal(), 0, quantity, true);
  }

  /**
   * A resting acknowledgement is a checkpoint, not a claim that this order will never trade later.
   *
   * @param quantity quantity supplied for this operation
   * @return resting result
   */
  public static OrderExpectation resting(long quantity) {
    return new OrderExpectation(
        new ExpectedReport(
            Map.of(35, "8", 150, "0", 39, "0", 14, "0", 151, Long.toString(quantity)), Set.of()),
        0,
        quantity,
        false);
  }

  /**
   * Assert an application-level reject including the exchange's reason.
   *
   * @param quantity quantity supplied for this operation
   * @param reason reason supplied for this operation
   * @return rejected result
   */
  public static OrderExpectation rejected(long quantity, String reason) {
    return new OrderExpectation(
        new ExpectedReport(Map.of(35, "8", 150, "8", 39, "8", 103, reason, 151, "0"), Set.of()),
        0,
        quantity,
        false);
  }

  /**
   * Cancel success retains prior executed quantity while clearing leaves.
   *
   * @param quantity quantity supplied for this operation
   * @param cumulative cumulative supplied for this operation
   * @param originalId original id supplied for this operation
   * @return cancelled result
   */
  public static OrderExpectation cancelled(long quantity, long cumulative, String originalId) {
    return new OrderExpectation(
        new ExpectedReport(
            Map.of(
                35,
                "8",
                150,
                "4",
                39,
                "4",
                14,
                Long.toString(cumulative),
                151,
                "0",
                41,
                originalId),
            Set.of()),
        cumulative,
        quantity,
        false);
  }

  /**
   * Replacement acknowledgement uses version-specific status and the new total quantity.
   *
   * @param version version supplied for this operation
   * @param quantity quantity supplied for this operation
   * @param cumulative cumulative supplied for this operation
   * @param originalId original id supplied for this operation
   * @return replaced result
   */
  public static OrderExpectation replaced(
      String version, long quantity, long cumulative, String originalId) {
    return new OrderExpectation(
        new ExpectedReport(
            Map.of(
                35,
                "8",
                150,
                "5",
                39,
                version.equals("FIX.4.2") ? "5" : cumulative == 0 ? "0" : "1",
                14,
                Long.toString(cumulative),
                151,
                Long.toString(quantity - cumulative),
                41,
                originalId),
            Set.of()),
        cumulative,
        quantity,
        false);
  }

  /**
   * Distinguish cancel and replace rejection from a rejected new order.
   *
   * @param quantity quantity supplied for this operation
   * @param responseTo response to supplied for this operation
   * @param reason reason supplied for this operation
   * @return cancel rejected result
   */
  public static OrderExpectation cancelRejected(long quantity, String responseTo, String reason) {
    return new OrderExpectation(
        new ExpectedReport(Map.of(35, "9", 434, responseTo, 102, reason), Set.of()),
        0,
        quantity,
        false);
  }
}
