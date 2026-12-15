package com.replayexchange.sdk.order;

import java.math.BigDecimal;
import java.util.Map;

/** Pricing block. Monetary arguments are decimal rupees, independent of IPC paise encoding. */
public record PriceAxis(Map<Integer, String> tags) {
  public PriceAxis {
    tags = Map.copyOf(tags);
    if (!tags.containsKey(40)) throw new IllegalArgumentException("OrderType required");
  }

  /**
   * Market orders deliberately have no Price tag.
   *
   * @return market result
   */
  public static PriceAxis market() {
    return new PriceAxis(Map.of(40, "1"));
  }

  /**
   * Limit orders require a positive price, so callers cannot accidentally omit it.
   *
   * @param price price supplied for this operation
   * @return limit result
   */
  public static PriceAxis limit(BigDecimal price) {
    return new PriceAxis(Map.of(40, "2", 44, positive(price)));
  }

  /**
   * Stop-market orders carry only their trigger, not a limit price.
   *
   * @param trigger trigger supplied for this operation
   * @return stop result
   */
  public static PriceAxis stop(BigDecimal trigger) {
    return new PriceAxis(Map.of(40, "3", 99, positive(trigger)));
  }

  /**
   * Stop-limit orders carry both trigger and limit price.
   *
   * @param trigger trigger supplied for this operation
   * @param price price supplied for this operation
   * @return stop limit result
   */
  public static PriceAxis stopLimit(BigDecimal trigger, BigDecimal price) {
    return new PriceAxis(Map.of(40, "4", 99, positive(trigger), 44, positive(price)));
  }

  /**
   * Market-if-touched exposes the trigger separately from execution price.
   *
   * @param trigger trigger supplied for this operation
   * @return market if touched result
   */
  public static PriceAxis marketIfTouched(BigDecimal trigger) {
    return new PriceAxis(Map.of(40, "J", 99, positive(trigger)));
  }

  /**
   * Converts a positive decimal without exponent notation or binary rounding.
   *
   * @param price price supplied for this operation
   * @return positive result
   */
  private static String positive(BigDecimal price) {
    if (price == null || price.signum() <= 0)
      throw new IllegalArgumentException("Positive price required");
    return price.toPlainString();
  }
}
