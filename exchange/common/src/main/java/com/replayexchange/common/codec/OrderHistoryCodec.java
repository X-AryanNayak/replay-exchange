package com.replayexchange.common.codec;

import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import org.agrona.DirectBuffer;
import org.agrona.MutableDirectBuffer;

/**
 * UTF-8 JSON envelope for cold-path order metadata, raw FIX and session telemetry. Engine alone
 * relays it to broadcast.
 */
public final class OrderHistoryCodec {
  public static final int TYPE = 21, MAX_BYTES = 32768;

  /**
   * Encode a metadata document.
   *
   * @param buffer target
   * @param json JSON text
   * @return byte count
   */
  public static int encode(MutableDirectBuffer buffer, String json) {
    byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
    if (bytes.length > MAX_BYTES - 4)
      throw new IllegalArgumentException("History payload too large");
    buffer.putInt(0, bytes.length, ByteOrder.LITTLE_ENDIAN);
    buffer.putBytes(4, bytes);
    return bytes.length + 4;
  }

  /**
   * Decode a length-checked envelope.
   *
   * @param buffer source
   * @param offset record
   * @param length available bytes
   * @return JSON text
   */
  public static String decode(DirectBuffer buffer, int offset, int length) {
    int size = buffer.getInt(offset, ByteOrder.LITTLE_ENDIAN);
    if (size < 0 || size != length - 4 || length > MAX_BYTES)
      throw new IllegalArgumentException("Invalid history envelope");
    return buffer.getStringWithoutLengthUtf8(offset + 4, size);
  }
}
