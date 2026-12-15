package com.replayexchange.sdk.order;

import java.util.Map;

/** FIX D lifecycle block; references are independent of price and time-in-force. */
public record NewOrder() implements MessageAxis {

  /**
   * Adds lifecycle fields; replacement quantity remains the new total, never a delta.
   *
   * @param tags tags supplied for this operation
   */
  public void apply(Map<Integer, String> tags) {
    tags.put(35, "D");
  }
}
