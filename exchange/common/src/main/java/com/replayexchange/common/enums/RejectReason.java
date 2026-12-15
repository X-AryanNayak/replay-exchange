package com.replayexchange.common.enums;

/** Domain names for RejectReason; binary codecs use explicit wire values, never enum ordinals. */
public enum RejectReason {
  EXCHANGE_OPTION,
  UNKNOWN_SYMBOL,
  EXCHANGE_CLOSED,
  LIMIT_EXCEEDED,
  TOO_LATE,
  UNKNOWN_ORDER,
  DUPLICATE_ORDER,
  UNSUPPORTED,
  INCORRECT_QUANTITY,
  UNKNOWN_ACCOUNT,
  OTHER
}
