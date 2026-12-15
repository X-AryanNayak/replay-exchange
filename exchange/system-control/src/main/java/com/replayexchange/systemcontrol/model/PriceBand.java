package com.replayexchange.systemcontrol.model;

import com.replayexchange.systemcontrol.service.PriceConversion;

/** Fixed tick-aligned ladder bounds covering historical prices and configured event excursions. */
public record PriceBand(long lower, long upper) {
  /**
   * Inspect historical extremes, add the largest configured event/band margin plus ten percent,
   * then validate capacity before setup publishes any shared state.
   *
   * @param series selected instrument history
   * @return inclusive bounds in paise
   * @throws IllegalArgumentException the instrument needs more than two million price ticks
   */
  public static PriceBand forSeries(HistoricalReplay.Series series) {
    var instrument = series.instrument();
    long minimum = series.initialReference(), maximum = series.initialReference();
    for (var candle : series.candles()) {
      minimum = Math.min(minimum, candle.l());
      maximum = Math.max(maximum, candle.h());
    }
    double margin =
        Math.max(
                instrument.bandPercent(),
                Math.max(instrument.circuitPercent(), instrument.rallyPercent()))
            + 10;
    long lower =
        Math.max(
            instrument.tickSize(),
            PriceConversion.percent(minimum, -Math.min(90, margin), instrument.tickSize()));
    long upper = PriceConversion.percent(maximum, margin, instrument.tickSize());
    if ((upper - lower) / instrument.tickSize() > 2_000_000)
      throw new IllegalArgumentException(
          "Historical price envelope exceeds 2,000,000 ticks: " + instrument.symbol());
    return new PriceBand(lower, upper);
  }
}
