package com.replayexchange.common.codec;

import java.nio.ByteOrder;
import org.agrona.DirectBuffer;
import org.agrona.MutableDirectBuffer;

/**
 * Version-one ControlCommandCodec layout. Encode into caller-owned storage; all offsets are
 * relative to the record.
 */
public final class ControlCommandCodec {
  public static final int LENGTH = 64;
  public static final int START = 1,
      HALT = 2,
      RESUME = 3,
      END_OF_DAY = 4,
      WIDEN_BAND = 5,
      RESET = 6;
  private static final ByteOrder WIRE_ORDER = ByteOrder.LITTLE_ENDIAN;

  /** Prevents instances of this shared utility; callers use its named operations directly. */
  private ControlCommandCodec() {}

  /**
   * Encode all fields after clearing padding. Returns the fixed record length.
   *
   * @param buffer caller-owned target
   * @param offset record start
   * @param commandType canonical commandType value
   * @param instrumentIdx canonical instrumentIdx value
   * @param timestampMs canonical timestampMs value
   * @param lowerBand canonical lowerBand value
   * @param upperBand canonical upperBand value
   * @param referenceClose canonical referenceClose value
   * @param correlationId canonical correlationId value
   * @return encoded bytes
   */
  public static int encode(
      MutableDirectBuffer buffer,
      int offset,
      int commandType,
      int instrumentIdx,
      long timestampMs,
      long lowerBand,
      long upperBand,
      long referenceClose,
      long correlationId) {
    buffer.setMemory(offset, LENGTH, (byte) 0);
    buffer.putInt(offset + 0, commandType, WIRE_ORDER);
    buffer.putInt(offset + 4, instrumentIdx, WIRE_ORDER);
    buffer.putLong(offset + 8, timestampMs, WIRE_ORDER);
    buffer.putLong(offset + 16, lowerBand, WIRE_ORDER);
    buffer.putLong(offset + 24, upperBand, WIRE_ORDER);
    buffer.putLong(offset + 32, referenceClose, WIRE_ORDER);
    buffer.putLong(offset + 40, correlationId, WIRE_ORDER);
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
   * Decode instrumentIdx.
   *
   * @param buffer source
   * @param offset record start
   * @return field value
   */
  public static int instrumentIdx(DirectBuffer buffer, int offset) {
    return buffer.getInt(offset + 4, WIRE_ORDER);
  }

  /**
   * Decode timestampMs.
   *
   * @param buffer source
   * @param offset record start
   * @return field value
   */
  public static long timestampMs(DirectBuffer buffer, int offset) {
    return buffer.getLong(offset + 8, WIRE_ORDER);
  }

  /**
   * Decode lowerBand.
   *
   * @param buffer source
   * @param offset record start
   * @return field value
   */
  public static long lowerBand(DirectBuffer buffer, int offset) {
    return buffer.getLong(offset + 16, WIRE_ORDER);
  }

  /**
   * Decode upperBand.
   *
   * @param buffer source
   * @param offset record start
   * @return field value
   */
  public static long upperBand(DirectBuffer buffer, int offset) {
    return buffer.getLong(offset + 24, WIRE_ORDER);
  }

  /**
   * Decode referenceClose.
   *
   * @param buffer source
   * @param offset record start
   * @return field value
   */
  public static long referenceClose(DirectBuffer buffer, int offset) {
    return buffer.getLong(offset + 32, WIRE_ORDER);
  }

  /**
   * Decode correlationId.
   *
   * @param buffer source
   * @param offset record start
   * @return field value
   */
  public static long correlationId(DirectBuffer buffer, int offset) {
    return buffer.getLong(offset + 40, WIRE_ORDER);
  }
}
