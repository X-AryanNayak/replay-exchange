package com.replayexchange.systemcontrol.service.trading;

import com.replayexchange.systemcontrol.service.PriceConversion;

/** Fifteen-minute override blending back into the moving replay path without a price cliff. */
public record EventPath(
    PathProvider replay,
    int instrument,
    long startsAt,
    long durationMs,
    long initialPrice,
    long targetPrice,
    long tickSize,
    double rampFraction,
    double holdEndFraction,
    boolean isFast)
    implements PathProvider {
  /**
   * Evaluate ramp, hold or smooth unwind.
   *
   * @param index instrument index
   * @param time epoch ms
   * @return paise
   */
  public long priceAt(int index, long time) {
    if (index != instrument || time >= endsAt()) return replay.priceAt(index, time);
    double progress = Math.max(0, (double) (time - startsAt) / durationMs);
    if (progress < rampFraction) {
      double fraction = progress / rampFraction;
      return PriceConversion.blend(
          initialPrice,
          targetPrice,
          isFast ? 1 - Math.pow(1 - fraction, 3) : smooth(fraction),
          tickSize);
    }
    if (progress < holdEndFraction) return targetPrice;
    return PriceConversion.blend(
        targetPrice,
        replay.priceAt(index, time),
        smooth((progress - holdEndFraction) / (1 - holdEndFraction)),
        tickSize);
  }

  /**
   * Return the override end.
   *
   * @return epoch ms
   */
  public long endsAt() {
    return startsAt + durationMs;
  }

  /**
   * Describe current phase.
   *
   * @param time epoch ms
   * @return RAMP/HOLD/UNWIND
   */
  public String phase(long time) {
    double progress = (double) (time - startsAt) / durationMs;
    return progress < rampFraction ? "RAMP" : progress < holdEndFraction ? "HOLD" : "UNWIND";
  }

  /**
   * Ease with zero endpoint slope.
   *
   * @param fraction unit progress
   * @return smooth unit fraction
   */
  private static double smooth(double fraction) {
    return fraction * fraction * (3 - 2 * fraction);
  }
}
