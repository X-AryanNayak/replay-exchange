package com.replayexchange.common.repository.sharedmemory;

import com.replayexchange.common.codec.DepthCodec;
import com.replayexchange.common.codec.ExecutionEventCodec;
import com.replayexchange.common.codec.OrderHistoryCodec;
import com.replayexchange.common.model.DepthSnapshot;
import com.replayexchange.common.model.ExecutionEvent;
import java.util.function.Consumer;
import org.agrona.concurrent.broadcast.CopyBroadcastReceiver;

/** A bounded poll adapter that never hides broadcast loss from consumers. */
public final class EventReader {
  private final CopyBroadcastReceiver receiver;
  private volatile String failure;

  /**
   * Create a cursor before the engine starts publishing.
   *
   * @param channel live mappings
   */
  public EventReader(SharedMemoryConnection channel) {
    receiver = channel.receiver();
  }

  /**
   * Poll available records and route by protocol type.
   *
   * @param events canonical events
   * @param depths top-ten snapshots
   * @param histories JSON metadata
   * @return processed records
   * @throws IllegalStateException loss or malformed protocol; caller must mark history incomplete
   */
  public int poll(
      Consumer<ExecutionEvent> events, Consumer<DepthSnapshot> depths, Consumer<String> histories) {
    if (failure != null) throw new IllegalStateException(failure);
    try {
      return receiver.receive(
          (type, buffer, offset, length) -> {
            if (type == DepthCodec.TYPE && length == DepthCodec.LENGTH)
              depths.accept(DepthSnapshot.decode(buffer, offset));
            else if (type == OrderHistoryCodec.TYPE)
              histories.accept(OrderHistoryCodec.decode(buffer, offset, length));
            else if (type == 1 && length == ExecutionEventCodec.LENGTH)
              events.accept(ExecutionEvent.decode(buffer, offset));
            else
              throw new IllegalStateException("Unknown IPC type or length: " + type + "/" + length);
          });
    } catch (RuntimeException error) {
      failure = "Event stream incomplete: " + error.getMessage();
      throw new IllegalStateException(failure, error);
    }
  }

  /**
   * Read the terminal stream error.
   *
   * @return null while healthy
   */
  public String failure() {
    return failure;
  }
}
