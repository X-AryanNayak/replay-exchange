package com.replayexchange.common.repository.sharedmemory;

import org.agrona.concurrent.UnsafeBuffer;

/** Single-control-writer clock with a seqlock for consistent multi-field snapshots. */
public final class SharedClockView {
  private final UnsafeBuffer buffer;

  /**
   * Bind clock.dat.
   *
   * @param buffer mapped clock buffer
   */
  public SharedClockView(UnsafeBuffer buffer) {
    this.buffer = buffer;
  }

  /**
   * Publish time, frozen state and phase under one generation.
   *
   * @param simTimeEpochMs epoch milliseconds
   * @param isFrozen freeze flag
   * @param phaseCode 0 idle, 1 continuous, 2 ended
   */
  public void writeClock(long simTimeEpochMs, boolean isFrozen, byte phaseCode) {
    long generation = buffer.getLongVolatile(0);
    buffer.putLongVolatile(0, generation + 1);
    buffer.putLong(8, simTimeEpochMs);
    buffer.putInt(16, isFrozen ? 1 : 0);
    buffer.putInt(20, phaseCode);
    buffer.putLongVolatile(0, generation + 2);
  }

  /**
   * Set immutable run window before starting.
   *
   * @param start start epoch
   * @param end end epoch
   * @param intervalMs candle interval
   */
  public void window(long start, long end, long intervalMs) {
    buffer.putLong(24, start);
    buffer.putLong(32, end);
    buffer.putLong(40, intervalMs);
  }

  /**
   * Obtain a consistent read-side snapshot.
   *
   * @return clock state
   */
  public Snapshot snapshot() {
    for (int attempt = 0; attempt < 1_000_000; attempt++) {
      long before = buffer.getLongVolatile(0);
      if ((before & 1) != 0) {
        Thread.onSpinWait();
        continue;
      }
      Snapshot result =
          new Snapshot(
              buffer.getLong(8),
              buffer.getInt(16) != 0,
              buffer.getInt(20),
              buffer.getLong(24),
              buffer.getLong(32),
              buffer.getLong(40));
      java.lang.invoke.VarHandle.acquireFence();
      if (before == buffer.getLongVolatile(0)) return result;
    }
    throw new IllegalStateException("Clock writer did not finish publishing a coherent snapshot");
  }

  /**
   * Read current time without allocation.
   *
   * @return simulated epoch ms
   */
  public long simTimeMs() {
    return buffer.getLongVolatile(8);
  }

  /**
   * Read freeze state.
   *
   * @return true when halted
   */
  public boolean isFrozen() {
    return buffer.getIntVolatile(16) != 0;
  }

  /**
   * Read exchange phase.
   *
   * @return explicit phase code
   */
  public byte phaseCode() {
    return (byte) buffer.getIntVolatile(20);
  }

  /** Immutable clock payload for HTTP consumers. */
  public record Snapshot(
      long simTime,
      boolean isFrozen,
      int phase,
      long windowStart,
      long windowEnd,
      long intervalMs) {}
}
