package com.replayexchange.common.enums;

/** Domain names for Phase; binary codecs use explicit wire values, never enum ordinals. */
public enum Phase {
  IDLE,
  CONTINUOUS,
  ENDED,
  PRE_OPEN,
  CLOSING_AUCTION,
  POST_CLOSE
}
