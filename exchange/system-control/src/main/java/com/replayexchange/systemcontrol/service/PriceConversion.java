package com.replayexchange.systemcontrol.service;

import java.math.*;

/** Exact decimal boundary conversions; stochastic models never store monetary doubles. */
public final class PriceConversion {
  /**
   * Convert decimal rupees to integer paise.
   *
   * @param value decimal text
   * @return exact paise
   * @throws ArithmeticException excess precision or overflow
   */
  public static long paise(String value) {
    return new BigDecimal(value).movePointRight(2).longValueExact();
  }

  /**
   * Interpolate using a decimal fraction and round to the tick.
   *
   * @param from paise
   * @param to paise
   * @param fraction unit fraction
   * @param tick tick paise
   * @return aligned paise
   */
  public static long blend(long from, long to, double fraction, long tick) {
    return BigDecimal.valueOf(from)
            .add(BigDecimal.valueOf(to - from).multiply(BigDecimal.valueOf(fraction)))
            .divide(BigDecimal.valueOf(tick), 0, RoundingMode.HALF_UP)
            .longValueExact()
        * tick;
  }

  /**
   * Apply a percent change and align to the tick.
   *
   * @param base paise
   * @param percent signed percentage
   * @param tick tick paise
   * @return aligned paise
   */
  public static long percent(long base, double percent, long tick) {
    return BigDecimal.valueOf(base)
            .multiply(BigDecimal.ONE.add(BigDecimal.valueOf(percent).movePointLeft(2)))
            .divide(BigDecimal.valueOf(tick), 0, RoundingMode.HALF_UP)
            .longValueExact()
        * tick;
  }

  /** Prevents instances of this shared utility; callers use its named operations directly. */
  private PriceConversion() {}
}
