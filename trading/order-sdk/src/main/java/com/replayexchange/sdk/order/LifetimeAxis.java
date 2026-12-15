package com.replayexchange.sdk.order;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Map;

/** Time-in-force block; GTD requires an explicit expiry rather than an implicit wall clock. */
public record LifetimeAxis(Map<Integer, String> tags) {
  public LifetimeAxis {
    tags = Map.copyOf(tags);
    if (!tags.containsKey(59)) throw new IllegalArgumentException("TimeInForce required");
  }

  /**
   * Remain live until the simulated session ends.
   *
   * @return day result
   */
  public static LifetimeAxis day() {
    return new LifetimeAxis(Map.of(59, "0"));
  }

  /**
   * Cancel any residual quantity after the immediate sweep.
   *
   * @return ioc result
   */
  public static LifetimeAxis ioc() {
    return new LifetimeAxis(Map.of(59, "3"));
  }

  /**
   * Execute all requested quantity atomically or cancel without a fill.
   *
   * @return fok result
   */
  public static LifetimeAxis fok() {
    return new LifetimeAxis(Map.of(59, "4"));
  }

  /**
   * Persist until explicitly cancelled, subject to exchange support.
   *
   * @return gtc result
   */
  public static LifetimeAxis gtc() {
    return new LifetimeAxis(Map.of(59, "1"));
  }

  /**
   * Expire at the supplied UTC simulation instant.
   *
   * @param expiry expiry supplied for this operation
   * @return gtd result
   */
  public static LifetimeAxis gtd(Instant expiry) {
    return new LifetimeAxis(
        Map.of(
            59,
            "6",
            126,
            DateTimeFormatter.ofPattern("yyyyMMdd-HH:mm:ss.SSS")
                .withZone(ZoneOffset.UTC)
                .format(expiry)));
  }
}
