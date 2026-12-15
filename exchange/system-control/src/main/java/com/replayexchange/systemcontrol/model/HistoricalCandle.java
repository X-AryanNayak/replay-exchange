package com.replayexchange.systemcontrol.model;

/** Historical candle, keyed by opening timestamp; all monetary values are paise. */
public record HistoricalCandle(long ts, long o, long h, long l, long c, long v) {
  /** Enforce positive prices, OHLC bounds and nonnegative volume. */
  public HistoricalCandle {
    if (o <= 0
        || h <= 0
        || l <= 0
        || c <= 0
        || h < Math.max(o, c)
        || l > Math.min(o, c)
        || h < l
        || v < 0) throw new IllegalArgumentException("Invalid OHLC or volume");
  }
}
