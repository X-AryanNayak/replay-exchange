package com.replayexchange.systemcontrol.service.trading;

/** A read-only fair-value path; implementations never change engine prices. */
public interface PathProvider {
  /**
   * Evaluate the path.
   *
   * @param instrument table index
   * @param time epoch ms
   * @return tick-aligned paise
   */
  long priceAt(int instrument, long time);
}
