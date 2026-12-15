package com.replayexchange.common.enums;

/** Domain names for OrderStatus; binary codecs use explicit wire values, never enum ordinals. */
public enum OrderStatus {
  NEW,
  PARTIALLY_FILLED,
  FILLED,
  DONE_FOR_DAY,
  CANCELED,
  REPLACED,
  PENDING_CANCEL,
  STOPPED,
  REJECTED,
  SUSPENDED,
  PENDING_NEW,
  CALCULATED,
  EXPIRED,
  ACCEPTED_FOR_BIDDING,
  PENDING_REPLACE
}
