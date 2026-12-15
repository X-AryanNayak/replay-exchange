package com.replayexchange.systemcontrol.client;

import com.replayexchange.systemcontrol.model.HistoricalCandle;
import java.time.LocalDate;
import java.util.List;

/**
 * Pluggable historical source; new sources implement this interface and register a Spring
 * component.
 */
public interface HistoricalDataClient {
  /**
   * Source identifier used by setup requests.
   *
   * @return unique source name
   */
  String name();

  /**
   * Load a series.
   *
   * @param request source-specific reference and selected date
   * @return immutable data
   */
  LoadedSeries load(SourceRequest request);

  /** Source request; CSV reference is an upload ID, Yahoo reference is a plain NSE symbol. */
  record SourceRequest(String reference, LocalDate day, int intervalMinutes) {}

  /** Historical data and optional previous trading close. */
  record LoadedSeries(List<HistoricalCandle> candles, Long prevClose) {
    public LoadedSeries {
      candles = List.copyOf(candles);
    }
  }
}
