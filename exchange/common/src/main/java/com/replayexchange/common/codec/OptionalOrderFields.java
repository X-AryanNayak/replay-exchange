package com.replayexchange.common.codec;

/** Presence bits distinguish an absent optional FIX tag from an explicitly supplied zero. */
public final class OptionalOrderFields {
  public static final long PRICE = 1,
      STOP = 2,
      MAX_FLOOR = 4,
      MIN_QTY = 8,
      EXPIRY = 16,
      PEG_OFFSET = 32;

  /** Prevents instances of this shared utility; callers use its named operations directly. */
  private OptionalOrderFields() {}
}
