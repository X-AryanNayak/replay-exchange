package com.replayexchange.systemcontrol.model;

import java.util.*;

/** Immutable per-run historical data, separate from engine-produced candles. */
public record HistoricalReplay(
    List<Series> instruments, long start, long end, long intervalMs, long seed) {
  public HistoricalReplay {
    instruments = List.copyOf(instruments);
  }

  /** TradingInstrument data with a reference price preceding the selected window. */
  public record Series(
      TradingInstrument instrument, List<HistoricalCandle> candles, long initialReference) {
    public Series {
      candles = List.copyOf(candles);
    }
  }

  /**
   * Read the nearest completed close, falling back to initial reference.
   *
   * @param index instrument slot
   * @param time simulated epoch
   * @return reference paise
   */
  public long reference(int index, long time) {
    var series = instruments.get(index);
    long reference = series.initialReference();
    for (var candle : series.candles()) {
      if (candle.ts() + intervalMs > time) break;
      reference = candle.c();
    }
    return reference;
  }
}
