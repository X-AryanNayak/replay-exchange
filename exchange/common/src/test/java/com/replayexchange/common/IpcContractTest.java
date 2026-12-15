package com.replayexchange.common;

import static org.junit.jupiter.api.Assertions.*;

import com.replayexchange.common.codec.ExecutionEventCodec;
import com.replayexchange.common.codec.OrderCommandCodec;
import com.replayexchange.common.codec.OrderHistoryCodec;
import com.replayexchange.common.model.ExecutionEvent;
import com.replayexchange.common.repository.sharedmemory.EventReader;
import com.replayexchange.common.repository.sharedmemory.SharedClockView;
import com.replayexchange.common.repository.sharedmemory.SharedInstrumentTable;
import com.replayexchange.common.repository.sharedmemory.SharedMemoryConnection;
import com.replayexchange.common.repository.sharedmemory.SharedMemoryInitializer;
import java.nio.file.Path;
import java.util.*;
import org.agrona.concurrent.UnsafeBuffer;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;

class IpcContractTest {
  @TempDir Path directory;

  /**
   * Verifies that independent mappings exchange commands and events. A disagreement fails the
   * automated check.
   */
  @Test
  void independentMappingsExchangeCommandsAndEvents() throws Exception {
    try (var owner = new SharedMemoryInitializer()) {
      owner.allocateAll(directory);
      try (var writer = new SharedMemoryConnection(directory);
          var reader = new SharedMemoryConnection(directory)) {
        var buffer = new UnsafeBuffer(new byte[160]);
        OrderCommandCodec.encode(
            buffer, 0, 1, -1, 0, 1, 2, 3, 99, 0, 10, 10000, 0, 0, 0, 5000, 0, 0, -1, 0, 0);
        assertTrue(writer.pipe("pipe_anchor.dat").write(1, buffer, 0, 160));
        assertEquals(
            1,
            reader
                .pipe("pipe_anchor.dat")
                .read(
                    (type, source, offset, length) ->
                        assertEquals(10000, OrderCommandCodec.price(source, offset))));
        var events = new EventReader(reader);
        var captured = new ArrayList<ExecutionEvent>();
        ExecutionEventCodec.encode(
            buffer, 0, 2, 1, 0, 70, 49, 0, 12, 99, 0, 44, 10, 10000, 10, 0, 10000, 5000, 1, 88);
        writer.transmitter().transmit(1, buffer, 0, 128);
        assertEquals(1, events.poll(captured::add, depth -> {}, history -> {}));
        assertEquals(88, captured.getFirst().tradeId());
        var clock = new SharedClockView(writer.buffer("clock.dat"));
        clock.window(100, 900, 300);
        clock.writeClock(400, true, (byte) 1);
        assertEquals(400, new SharedClockView(reader.buffer("clock.dat")).snapshot().simTime());
        var instruments = new SharedInstrumentTable(writer.buffer("instruments.dat"));
        instruments.writeInstrument(0, "TCS", (byte) 0, 5, 1, 10000, 9500, 10500, (byte) 1);
        instruments.publishCount(1);
        assertEquals("TCS", new SharedInstrumentTable(reader.buffer("instruments.dat")).symbol(0));
        assertThrows(
            Exception.class,
            () -> {
              try (var second = new SharedMemoryInitializer()) {
                second.allocateAll(directory);
              }
            });
      }
    }
  }

  /** Verifies that rejects missing initialization. A disagreement fails the automated check. */
  @Test
  void rejectsMissingInitialization() {
    assertThrows(Exception.class, () -> new SharedMemoryConnection(directory));
  }

  /** Verifies that validates history length. A disagreement fails the automated check. */
  @Test
  void validatesHistoryLength() {
    var buffer = new UnsafeBuffer(new byte[50]);
    int length = OrderHistoryCodec.encode(buffer, "{\"kind\":\"session\"}");
    assertEquals("{\"kind\":\"session\"}", OrderHistoryCodec.decode(buffer, 0, length));
    assertThrows(
        IllegalArgumentException.class, () -> OrderHistoryCodec.decode(buffer, 0, length - 1));
  }
}
