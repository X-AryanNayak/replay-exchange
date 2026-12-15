package com.replayexchange.sdk.order;

import java.util.Map;

/** FIX G lifecycle block; references are independent of price and time-in-force. */
public record ReplaceOrder(String originalClientOrderId) implements MessageAxis {
  public ReplaceOrder {
    if (originalClientOrderId == null || originalClientOrderId.isBlank())
      throw new IllegalArgumentException("Original client ID is required");
  }

  /**
   * Adds lifecycle fields; replacement quantity remains the new total, never a delta.
   *
   * @param tags tags supplied for this operation
   */
  public void apply(Map<Integer, String> tags) {
    tags.put(35, "G");
    tags.put(41, originalClientOrderId);
  }
}
