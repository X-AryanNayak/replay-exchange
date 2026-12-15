package com.replayexchange.common.codec;

import java.nio.ByteOrder;
import org.agrona.DirectBuffer;
import org.agrona.MutableDirectBuffer;

/**
 * Version-one OrderCommandCodec layout. Encode into caller-owned storage; all offsets are relative
 * to the record.
 */
public final class OrderCommandCodec {
  public static final int LENGTH = 160;
  public static final int NEW = 1,
      CANCEL = 2,
      REPLACE = 3,
      STATUS = 4,
      SESSION_DROPPED = 5,
      DONT_KNOW_TRADE = 6;
  private static final ByteOrder WIRE_ORDER = ByteOrder.LITTLE_ENDIAN;

  /** Prevents instances of this shared utility; callers use its named operations directly. */
  private OrderCommandCodec() {}

  /**
   * Encode all fields after clearing padding. Returns the fixed record length.
   *
   * @param buffer caller-owned target
   * @param offset record start
   * @param commandType canonical commandType value
   * @param sessionId canonical sessionId value
   * @param instrumentIdx canonical instrumentIdx value
   * @param side canonical side value
   * @param ordType canonical ordType value
   * @param tif canonical tif value
   * @param clOrdIdHash canonical clOrdIdHash value
   * @param origClOrdIdHash canonical origClOrdIdHash value
   * @param qty canonical qty value
   * @param price canonical price value
   * @param stopPx canonical stopPx value
   * @param maxFloor canonical maxFloor value
   * @param execInstBitmask canonical execInstBitmask value
   * @param timestampMs canonical timestampMs value
   * @param minQty canonical minQty value
   * @param expireTimeMs canonical expireTimeMs value
   * @param accountId canonical accountId value
   * @param pegOffset canonical pegOffset value
   * @param presenceMask canonical presenceMask value
   * @return encoded bytes
   */
  public static int encode(
      MutableDirectBuffer buffer,
      int offset,
      int commandType,
      int sessionId,
      int instrumentIdx,
      int side,
      int ordType,
      int tif,
      long clOrdIdHash,
      long origClOrdIdHash,
      long qty,
      long price,
      long stopPx,
      long maxFloor,
      long execInstBitmask,
      long timestampMs,
      long minQty,
      long expireTimeMs,
      long accountId,
      long pegOffset,
      long presenceMask) {
    buffer.setMemory(offset, LENGTH, (byte) 0);
    buffer.putInt(offset + 0, commandType, WIRE_ORDER);
    buffer.putInt(offset + 4, sessionId, WIRE_ORDER);
    buffer.putInt(offset + 8, instrumentIdx, WIRE_ORDER);
    buffer.putInt(offset + 12, side, WIRE_ORDER);
    buffer.putInt(offset + 16, ordType, WIRE_ORDER);
    buffer.putInt(offset + 20, tif, WIRE_ORDER);
    buffer.putLong(offset + 24, clOrdIdHash, WIRE_ORDER);
    buffer.putLong(offset + 32, origClOrdIdHash, WIRE_ORDER);
    buffer.putLong(offset + 40, qty, WIRE_ORDER);
    buffer.putLong(offset + 48, price, WIRE_ORDER);
    buffer.putLong(offset + 56, stopPx, WIRE_ORDER);
    buffer.putLong(offset + 64, maxFloor, WIRE_ORDER);
    buffer.putLong(offset + 72, execInstBitmask, WIRE_ORDER);
    buffer.putLong(offset + 80, timestampMs, WIRE_ORDER);
    buffer.putLong(offset + 88, minQty, WIRE_ORDER);
    buffer.putLong(offset + 96, expireTimeMs, WIRE_ORDER);
    buffer.putLong(offset + 104, accountId, WIRE_ORDER);
    buffer.putLong(offset + 112, pegOffset, WIRE_ORDER);
    buffer.putLong(offset + 120, presenceMask, WIRE_ORDER);
    return LENGTH;
  }

  /**
   * Decode commandType.
   *
   * @param buffer source
   * @param offset record start
   * @return field value
   */
  public static int commandType(DirectBuffer buffer, int offset) {
    return buffer.getInt(offset + 0, WIRE_ORDER);
  }

  /**
   * Decode sessionId.
   *
   * @param buffer source
   * @param offset record start
   * @return field value
   */
  public static int sessionId(DirectBuffer buffer, int offset) {
    return buffer.getInt(offset + 4, WIRE_ORDER);
  }

  /**
   * Decode instrumentIdx.
   *
   * @param buffer source
   * @param offset record start
   * @return field value
   */
  public static int instrumentIdx(DirectBuffer buffer, int offset) {
    return buffer.getInt(offset + 8, WIRE_ORDER);
  }

  /**
   * Decode side.
   *
   * @param buffer source
   * @param offset record start
   * @return field value
   */
  public static int side(DirectBuffer buffer, int offset) {
    return buffer.getInt(offset + 12, WIRE_ORDER);
  }

  /**
   * Decode ordType.
   *
   * @param buffer source
   * @param offset record start
   * @return field value
   */
  public static int ordType(DirectBuffer buffer, int offset) {
    return buffer.getInt(offset + 16, WIRE_ORDER);
  }

  /**
   * Decode tif.
   *
   * @param buffer source
   * @param offset record start
   * @return field value
   */
  public static int tif(DirectBuffer buffer, int offset) {
    return buffer.getInt(offset + 20, WIRE_ORDER);
  }

  /**
   * Decode clOrdIdHash.
   *
   * @param buffer source
   * @param offset record start
   * @return field value
   */
  public static long clOrdIdHash(DirectBuffer buffer, int offset) {
    return buffer.getLong(offset + 24, WIRE_ORDER);
  }

  /**
   * Decode origClOrdIdHash.
   *
   * @param buffer source
   * @param offset record start
   * @return field value
   */
  public static long origClOrdIdHash(DirectBuffer buffer, int offset) {
    return buffer.getLong(offset + 32, WIRE_ORDER);
  }

  /**
   * Decode qty.
   *
   * @param buffer source
   * @param offset record start
   * @return field value
   */
  public static long qty(DirectBuffer buffer, int offset) {
    return buffer.getLong(offset + 40, WIRE_ORDER);
  }

  /**
   * Decode price.
   *
   * @param buffer source
   * @param offset record start
   * @return field value
   */
  public static long price(DirectBuffer buffer, int offset) {
    return buffer.getLong(offset + 48, WIRE_ORDER);
  }

  /**
   * Decode stopPx.
   *
   * @param buffer source
   * @param offset record start
   * @return field value
   */
  public static long stopPx(DirectBuffer buffer, int offset) {
    return buffer.getLong(offset + 56, WIRE_ORDER);
  }

  /**
   * Decode maxFloor.
   *
   * @param buffer source
   * @param offset record start
   * @return field value
   */
  public static long maxFloor(DirectBuffer buffer, int offset) {
    return buffer.getLong(offset + 64, WIRE_ORDER);
  }

  /**
   * Decode execInstBitmask.
   *
   * @param buffer source
   * @param offset record start
   * @return field value
   */
  public static long execInstBitmask(DirectBuffer buffer, int offset) {
    return buffer.getLong(offset + 72, WIRE_ORDER);
  }

  /**
   * Decode timestampMs.
   *
   * @param buffer source
   * @param offset record start
   * @return field value
   */
  public static long timestampMs(DirectBuffer buffer, int offset) {
    return buffer.getLong(offset + 80, WIRE_ORDER);
  }

  /**
   * Decode minQty.
   *
   * @param buffer source
   * @param offset record start
   * @return field value
   */
  public static long minQty(DirectBuffer buffer, int offset) {
    return buffer.getLong(offset + 88, WIRE_ORDER);
  }

  /**
   * Decode expireTimeMs.
   *
   * @param buffer source
   * @param offset record start
   * @return field value
   */
  public static long expireTimeMs(DirectBuffer buffer, int offset) {
    return buffer.getLong(offset + 96, WIRE_ORDER);
  }

  /**
   * Decode accountId.
   *
   * @param buffer source
   * @param offset record start
   * @return field value
   */
  public static long accountId(DirectBuffer buffer, int offset) {
    return buffer.getLong(offset + 104, WIRE_ORDER);
  }

  /**
   * Decode pegOffset.
   *
   * @param buffer source
   * @param offset record start
   * @return field value
   */
  public static long pegOffset(DirectBuffer buffer, int offset) {
    return buffer.getLong(offset + 112, WIRE_ORDER);
  }

  /**
   * Decode presenceMask.
   *
   * @param buffer source
   * @param offset record start
   * @return field value
   */
  public static long presenceMask(DirectBuffer buffer, int offset) {
    return buffer.getLong(offset + 120, WIRE_ORDER);
  }
}
