package com.replayexchange.systemcontrol.service.trading;

import com.replayexchange.systemcontrol.dto.BackgroundTraderSettings;
import com.replayexchange.systemcontrol.model.HistoricalReplay;
import com.replayexchange.systemcontrol.service.reporting.EventLogRecorder;
import java.util.*;
import java.util.random.RandomGenerator;

/** Run-local dependencies supplied to every trader, keeping trader implementations composable. */
public record TraderContext(
    HistoricalReplay replay,
    List<BackgroundTraderSettings> parameters,
    CommandPublisher publisher,
    EventLogRecorder recorder,
    RandomGenerator random,
    Map<Integer, EventPath> eventsByInstrument,
    PathProvider replayPath,
    long anchorLeadMs,
    long anchorToleranceMs,
    int anchorSlices,
    long eventPinMs) {
  /**
   * Evaluate the current event/replay path.
   *
   * @param instrument index
   * @param time epoch
   * @return paise
   */
  public long fairValue(int instrument, long time) {
    return eventsByInstrument.getOrDefault(instrument, null) == null
        ? replayPath.priceAt(instrument, time)
        : eventsByInstrument.get(instrument).priceAt(instrument, time);
  }

  /**
   * Sample a bounded log-normal number of whole lots.
   *
   * @param index instrument
   * @return units
   */
  public long quantity(int index) {
    var parameters = this.parameters.get(index);
    long lots =
        Math.max(
            1,
            Math.min(
                100000,
                (long)
                    Math.exp(
                        parameters.sizeMean() + parameters.sizeSigma() * random.nextGaussian())));
    return Math.multiplyExact(lots, replay.instruments().get(index).instrument().lotSize());
  }
}
