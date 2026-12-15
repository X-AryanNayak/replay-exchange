package com.replayexchange.systemcontrol.service.trading;

import com.replayexchange.systemcontrol.model.HistoricalReplay;
import com.replayexchange.systemcontrol.service.PriceConversion;

/** Interpolates previous close to each candle close at its closing timestamp. */
public final class ReplayPath implements PathProvider {
  private final HistoricalReplay replay;

  /**
   * Bind immutable replay data.
   *
   * @param replay prepared run
   */
  public ReplayPath(HistoricalReplay replay) {
    this.replay = replay;
  }

  /**
   * Interpolate and align to the instrument tick.
   *
   * @param instrument index
   * @param time epoch ms
   * @return paise
   */
  public long priceAt(int instrument, long time) {
    var series = replay.instruments().get(instrument);
    long previous = series.initialReference(), previousTime = replay.start();
    for (var candle : series.candles()) {
      long closeTime = candle.ts() + replay.intervalMs();
      if (time <= closeTime)
        return PriceConversion.blend(
            previous,
            candle.c(),
            Math.max(0, Math.min(1, (double) (time - previousTime) / (closeTime - previousTime))),
            series.instrument().tickSize());
      previous = candle.c();
      previousTime = closeTime;
    }
    return previous;
  }
}
