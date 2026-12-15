package com.replayexchange.common.enums;

/** Domain names for OrderType; binary codecs use explicit wire values, never enum ordinals. */
public enum OrderType {
  MARKET,
  LIMIT,
  STOP,
  STOP_LIMIT,
  LIMIT_OR_BETTER,
  MIT,
  MARKET_TO_LIMIT,
  PEGGED
}
