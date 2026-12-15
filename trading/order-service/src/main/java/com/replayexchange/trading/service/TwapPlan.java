package com.replayexchange.trading.service;

import java.util.*;

/**
 * Deterministic one-minute-cadence TWAP plan, distributing whole lots exactly over an exclusive
 * end.
 */
public final class TwapPlan {
  private TwapPlan() {}

  /** Submission time in milliseconds and share quantity for one child order. */
  public record Slice(long at, long quantity) {}

  /** Split without rounding away shares or sending a fractional lot; shorter runs use one slice. */
  public static List<Slice> slices(long quantity, long lot, long start, long end) {
    if (lot <= 0 || quantity <= 0 || quantity % lot != 0 || end <= start)
      throw new IllegalArgumentException(
          "TWAP requires a positive whole-lot quantity and increasing time range");
    long lots = quantity / lot;
    int count = (int) Math.min(lots, Math.min(500, Math.max(1, (end - start + 59999) / 60000)));
    var result = new ArrayList<Slice>();
    for (int index = 0; index < count; index++)
      result.add(
          new Slice(
              start + (end - start) * index / count,
              (lots / count + (index < lots % count ? 1 : 0)) * lot));
    return List.copyOf(result);
  }
}
