package com.replayexchange.sdk.order;

import java.util.Map;

/** FIX F lifecycle block; references are independent of price and time-in-force. */
public record CancelOrder(String originalClientOrderId) implements MessageAxis {
  public CancelOrder {
    if (originalClientOrderId == null || originalClientOrderId.isBlank())
      throw new IllegalArgumentException("Original client ID is required");
  }

  /**
   * Adds lifecycle fields; replacement quantity remains the new total, never a delta.
   *
   * @param tags tags supplied for this operation
   */
  public void apply(Map<Integer, String> tags) {
    tags.put(35, "F");
    tags.put(41, originalClientOrderId);
  }
}
