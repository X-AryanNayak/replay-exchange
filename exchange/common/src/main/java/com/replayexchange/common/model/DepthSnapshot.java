package com.replayexchange.common.model;

import java.nio.ByteOrder;
import java.util.*;
import org.agrona.DirectBuffer;

/** Whole-book top-ten snapshot, published atomically rather than assembled across updates. */
public record DepthSnapshot(
    int instrumentIdx, long simTimeMs, long sequence, List<Level> bids, List<Level> asks) {
  /** Displayed price level; prices are paise. */
  public record Level(long price, long quantity, int orders) {}

  /**
   * Decode both sides of one snapshot.
   *
   * @param buffer source
   * @param offset record start
   * @return immutable depth
   */
  public static DepthSnapshot decode(DirectBuffer buffer, int offset) {
    return new DepthSnapshot(
        buffer.getInt(offset, ByteOrder.LITTLE_ENDIAN),
        buffer.getLong(offset + 8, ByteOrder.LITTLE_ENDIAN),
        buffer.getLong(offset + 16, ByteOrder.LITTLE_ENDIAN),
        levels(buffer, offset + 32),
        levels(buffer, offset + 272));
  }

  /**
   * Copy nonempty levels in supplied best-first order.
   *
   * @param buffer source
   * @param offset side start
   * @return levels
   */
  private static List<Level> levels(DirectBuffer buffer, int offset) {
    List<Level> levels = new ArrayList<>();
    for (int level = 0; level < 10; level++) {
      int position = offset + level * 24;
      long quantity = buffer.getLong(position + 8, ByteOrder.LITTLE_ENDIAN);
      if (quantity > 0)
        levels.add(
            new Level(
                buffer.getLong(position, ByteOrder.LITTLE_ENDIAN),
                quantity,
                buffer.getInt(position + 16, ByteOrder.LITTLE_ENDIAN)));
    }
    return List.copyOf(levels);
  }
}
