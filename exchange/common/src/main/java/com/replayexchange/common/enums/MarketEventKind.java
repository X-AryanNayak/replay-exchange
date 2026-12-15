package com.replayexchange.common.enums;

/**
 * Domain names for MarketEventKind; binary codecs use explicit wire values, never enum ordinals.
 */
public enum MarketEventKind {
  CIRCUIT_UP,
  CIRCUIT_DOWN,
  RALLY,
  CRASH
}
