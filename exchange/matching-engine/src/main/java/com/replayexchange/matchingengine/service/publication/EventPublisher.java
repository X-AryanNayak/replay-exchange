package com.replayexchange.matchingengine.service.publication;

import com.replayexchange.common.codec.DepthCodec;
import com.replayexchange.common.codec.ExecutionEventCodec;
import com.replayexchange.matchingengine.model.OrderBook;
import com.replayexchange.matchingengine.model.OrderRecord;
import com.replayexchange.matchingengine.model.PriceLadder;
import com.replayexchange.matchingengine.model.PriceLevel;
import org.agrona.concurrent.UnsafeBuffer;
import org.agrona.concurrent.broadcast.BroadcastTransmitter;

/**
 * Sole broadcast writer using reusable encoding buffers and monotonically increasing sequence
 * numbers.
 */
public final class EventPublisher implements EventSink {
  private final BroadcastTransmitter transmitter;
  private final UnsafeBuffer eventBuffer = new UnsafeBuffer(new byte[128]),
      depthBuffer = new UnsafeBuffer(new byte[512]);
  private long sequence, executionId;

  /**
   * Bind the engine-owned transmitter.
   *
   * @param transmitter shared broadcast
   */
  public EventPublisher(BroadcastTransmitter transmitter) {
    this.transmitter = transmitter;
  }

  /**
   * Encode and publish one report; status replies use ExecID zero.
   *
   * @param order current state
   * @param eventType family
   * @param execType canonical code
   * @param rejectCode reason
   * @param lastQty fill units
   * @param lastPrice paise
   * @param tradeId match identity
   * @param time epoch
   */
  public void report(
      OrderRecord order,
      int eventType,
      int execType,
      int rejectCode,
      long lastQty,
      long lastPrice,
      long tradeId,
      long time) {
    ExecutionEventCodec.encode(
        eventBuffer,
        0,
        eventType,
        order.sessionId,
        order.instrument,
        execType,
        order.status,
        rejectCode,
        order.orderId,
        order.clOrdId,
        order.origClOrdId,
        execType == 'I' ? 0 : ++executionId,
        lastQty,
        lastPrice,
        order.cumQty,
        order.leavesQty,
        order.averagePrice,
        time,
        ++sequence,
        tradeId);
    transmitter.transmit(1, eventBuffer, 0, 128);
  }

  /**
   * Snapshot ten visible levels per side into a single atomic record.
   *
   * @param instrument table index
   * @param book source
   * @param time epoch
   */
  public void depth(int instrument, OrderBook book, long time) {
    DepthCodec.header(depthBuffer, instrument, time, ++sequence);
    writeSide(book.bids, true);
    writeSide(book.asks, false);
    transmitter.transmit(20, depthBuffer, 0, 512);
    book.isDirty = false;
  }

  /**
   * Copy populated levels best-first.
   *
   * @param ladder side
   * @param isBid bid flag
   */
  private void writeSide(PriceLadder ladder, boolean isBid) {
    PriceLevel level = ladder.best();
    for (int index = 0; index < 10 && level != null; index++) {
      DepthCodec.level(depthBuffer, isBid, index, level.price, level.quantity, level.count);
      level = ladder.next(level);
    }
  }

  /**
   * Publish lifecycle acknowledgement or heartbeat.
   *
   * @param eventType family
   * @param correlation command ID
   * @param time epoch
   */
  public void control(int eventType, long correlation, long time) {
    ExecutionEventCodec.encode(
        eventBuffer,
        0,
        eventType,
        0,
        -1,
        0,
        0,
        0,
        0,
        0,
        0,
        correlation,
        0,
        0,
        0,
        0,
        0,
        time,
        ++sequence,
        0);
    transmitter.transmit(1, eventBuffer, 0, 128);
  }
}
