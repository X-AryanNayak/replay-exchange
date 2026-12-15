package com.replayexchange.common.codec;

import java.nio.ByteOrder;
import org.agrona.DirectBuffer;
import org.agrona.MutableDirectBuffer;

/** Atomic top-ten snapshot: header plus ten bid and ten ask price/quantity/count triples. */
public final class DepthCodec {
  public static final int TYPE = 20, LENGTH = 512;

  /**
   * Write header; caller fills levels before transmission.
   *
   * @param buffer target
   * @param instrument index
   * @param time epoch ms
   * @param sequence global engine sequence
   */
  public static void header(MutableDirectBuffer buffer, int instrument, long time, long sequence) {
    buffer.setMemory(0, LENGTH, (byte) 0);
    buffer.putInt(0, instrument, ByteOrder.LITTLE_ENDIAN);
    buffer.putLong(8, time, ByteOrder.LITTLE_ENDIAN);
    buffer.putLong(16, sequence, ByteOrder.LITTLE_ENDIAN);
  }

  /**
   * Set one level.
   *
   * @param buffer target
   * @param isBid side
   * @param level zero-based level
   * @param price paise
   * @param quantity displayed units
   * @param count orders
   */
  public static void level(
      MutableDirectBuffer buffer, boolean isBid, int level, long price, long quantity, int count) {
    if (level < 0 || level >= 10) throw new IllegalArgumentException("Depth level");
    int offset = 32 + (isBid ? 0 : 240) + level * 24;
    buffer.putLong(offset, price, ByteOrder.LITTLE_ENDIAN);
    buffer.putLong(offset + 8, quantity, ByteOrder.LITTLE_ENDIAN);
    buffer.putInt(offset + 16, count, ByteOrder.LITTLE_ENDIAN);
  }

  /**
   * Decode a scalar using the protocol byte order.
   *
   * @param buffer source
   * @param offset absolute offset
   * @return value
   */
  public static long number(DirectBuffer buffer, int offset) {
    return buffer.getLong(offset, ByteOrder.LITTLE_ENDIAN);
  }
}
