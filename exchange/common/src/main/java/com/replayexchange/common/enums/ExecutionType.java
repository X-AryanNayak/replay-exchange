package com.replayexchange.common.enums;

/** Domain names for ExecutionType; binary codecs use explicit wire values, never enum ordinals. */
public enum ExecutionType {
  NEW,
  TRADE,
  CANCELED,
  REPLACED,
  REJECTED,
  EXPIRED,
  RESTATED,
  STATUS
}
