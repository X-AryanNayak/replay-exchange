package com.replayexchange.sdk.order;

import java.util.Map;

/**
 * Lifecycle message block. Implement another block without changing pricing or lifetime policies.
 */
public interface MessageAxis {
  /**
   * Adds message type and lifecycle references to a new request's tag map.
   *
   * @param tags tags supplied for this operation
   */
  void apply(Map<Integer, String> tags);
}
