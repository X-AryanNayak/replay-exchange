package com.replayexchange.systemcontrol.service.trading;

import com.replayexchange.common.codec.ControlCommandCodec;
import com.replayexchange.common.codec.OrderCommandCodec;
import com.replayexchange.common.codec.OrderHistoryCodec;
import com.replayexchange.common.repository.sharedmemory.SharedMemoryConnection;
import org.agrona.concurrent.UnsafeBuffer;
import org.agrona.concurrent.ringbuffer.OneToOneRingBuffer;

/**
 * Scheduler-owned outbound queues. A full pipe raises an explicit run fault instead of dropping
 * orders.
 */
public final class CommandPublisher {
  private final OneToOneRingBuffer controlPipe, anchorPipe, ambientPipe;
  private final UnsafeBuffer buffer = new UnsafeBuffer(new byte[160]);
  private final UnsafeBuffer historyBuffer =
      new UnsafeBuffer(new byte[OrderHistoryCodec.MAX_BYTES]);
  private long nextId = 1;

  /**
   * Bind the three control-owned pipes.
   *
   * @param channel mappings
   */
  public CommandPublisher(SharedMemoryConnection channel) {
    controlPipe = channel.pipe("pipe_control.dat");
    anchorPipe = channel.pipe("pipe_anchor.dat");
    ambientPipe = channel.pipe("pipe_ambient.dat");
  }

  /**
   * Submit a privileged system order through the normal engine pipeline.
   *
   * @param isAnchor priority pipe
   * @param session negative system session
   * @param instrument index
   * @param side ASCII side
   * @param tif ASCII TIF
   * @param quantity units
   * @param price paise
   * @param time epoch ms
   * @return correlation key
   */
  public long order(
      boolean isAnchor,
      int session,
      int instrument,
      int side,
      int tif,
      long quantity,
      long price,
      long time) {
    long id = nextId++;
    OrderCommandCodec.encode(
        buffer,
        0,
        1,
        session,
        instrument,
        side,
        '2',
        tif,
        id,
        0,
        quantity,
        price,
        0,
        0,
        0,
        time,
        0,
        0,
        session,
        0,
        0);
    if (!(isAnchor ? anchorPipe : ambientPipe).write(1, buffer, 0, 160))
      throw new IllegalStateException("System order pipe full");
    return id;
  }

  /**
   * Cancel a known system order.
   *
   * @param isAnchor priority pipe
   * @param session owner
   * @param instrument index
   * @param originalId original correlation
   * @param time epoch ms
   */
  public void cancel(boolean isAnchor, int session, int instrument, long originalId, long time) {
    OrderCommandCodec.encode(
        buffer,
        0,
        2,
        session,
        instrument,
        0,
        0,
        0,
        nextId++,
        originalId,
        0,
        0,
        0,
        0,
        0,
        time,
        0,
        0,
        session,
        0,
        0);
    if (!(isAnchor ? anchorPipe : ambientPipe).write(1, buffer, 0, 160))
      throw new IllegalStateException("Cancel pipe full");
  }

  /**
   * Send an ordered exchange command.
   *
   * @param type command type
   * @param instrument index or -1
   * @param time epoch
   * @param lower lower band
   * @param upper upper band
   * @param reference reference
   * @return correlation
   */
  public long control(int type, int instrument, long time, long lower, long upper, long reference) {
    long id = nextId++;
    ControlCommandCodec.encode(buffer, 0, type, instrument, time, lower, upper, reference, id);
    if (!controlPipe.write(1, buffer, 0, 64)) throw new IllegalStateException("Control pipe full");
    return id;
  }

  /**
   * Check whether all prior system orders have been consumed.
   *
   * @return no queued orders
   */
  public boolean isDrained() {
    return anchorPipe.size() == 0 && ambientPipe.size() == 0;
  }

  /**
   * Relay cold-path control notifications through the sole engine broadcast writer.
   *
   * @param json event document, consumed as OrderHistoryCodec on the control pipe
   */
  public void history(String json) {
    int length = OrderHistoryCodec.encode(historyBuffer, json);
    if (!controlPipe.write(OrderHistoryCodec.TYPE, historyBuffer, 0, length))
      throw new IllegalStateException("Control notification pipe full");
  }
}
