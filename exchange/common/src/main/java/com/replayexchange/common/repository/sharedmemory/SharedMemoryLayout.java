package com.replayexchange.common.repository.sharedmemory;

import java.util.LinkedHashMap;
import java.util.Map;
import org.agrona.concurrent.broadcast.BroadcastBufferDescriptor;
import org.agrona.concurrent.ringbuffer.RingBufferDescriptor;

/**
 * Versioned IPC layout. Capacities exclude Agrona trailers; all numeric fields use little endian.
 */
public final class SharedMemoryLayout {
  public static final int VERSION = 1, MAX_INSTRUMENTS = 50, MAX_SESSIONS = 10;
  public static final long PRICE_SCALE = 100L;
  public static final int CONTROL_PIPE_BYTES = 4 * 1024 * 1024,
      ANCHOR_PIPE_BYTES = 16 * 1024 * 1024,
      AMBIENT_PIPE_BYTES = 32 * 1024 * 1024,
      GATEWAY_PIPE_BYTES = 64 * 1024 * 1024,
      EVENT_BROADCAST_BYTES = 128 * 1024 * 1024,
      INSTRUMENT_STRIDE_BYTES = 256;

  /**
   * Build the complete file manifest including metadata trailers.
   *
   * @return ordered file sizes
   */
  public static Map<String, Integer> files() {
    Map<String, Integer> sizesByName = new LinkedHashMap<>();
    sizesByName.put("clock.dat", 4096);
    sizesByName.put("instruments.dat", 4096 + MAX_INSTRUMENTS * INSTRUMENT_STRIDE_BYTES);
    sizesByName.put("pipe_control.dat", CONTROL_PIPE_BYTES + RingBufferDescriptor.TRAILER_LENGTH);
    sizesByName.put("pipe_anchor.dat", ANCHOR_PIPE_BYTES + RingBufferDescriptor.TRAILER_LENGTH);
    sizesByName.put("pipe_ambient.dat", AMBIENT_PIPE_BYTES + RingBufferDescriptor.TRAILER_LENGTH);
    sizesByName.put("pipe_gateway.dat", GATEWAY_PIPE_BYTES + RingBufferDescriptor.TRAILER_LENGTH);
    sizesByName.put(
        "events_broadcast.dat", EVENT_BROADCAST_BYTES + BroadcastBufferDescriptor.TRAILER_LENGTH);
    return sizesByName;
  }

  /** Prevents instances of this shared utility; callers use its named operations directly. */
  private SharedMemoryLayout() {}
}
