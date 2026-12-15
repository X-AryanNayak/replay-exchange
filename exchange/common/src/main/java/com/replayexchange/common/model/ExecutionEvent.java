package com.replayexchange.common.model;

import com.replayexchange.common.codec.ExecutionEventCodec;
import org.agrona.DirectBuffer;

/** Immutable cold-path event; only read-side services allocate this record. */
public record ExecutionEvent(
    int eventType,
    int sessionId,
    int instrumentIdx,
    int execType,
    int ordStatus,
    int rejectCode,
    long orderId,
    long clOrdIdHash,
    long origClOrdIdHash,
    long execId,
    long lastQty,
    long lastPx,
    long cumQty,
    long leavesQty,
    long avgPx,
    long simTimeMs,
    long sequence,
    long tradeId) {
  /**
   * Decode one complete event.
   *
   * @param buffer source
   * @param offset start
   * @return immutable event
   */
  public static ExecutionEvent decode(DirectBuffer buffer, int offset) {
    return new ExecutionEvent(
        ExecutionEventCodec.eventType(buffer, offset),
        ExecutionEventCodec.sessionId(buffer, offset),
        ExecutionEventCodec.instrumentIdx(buffer, offset),
        ExecutionEventCodec.execType(buffer, offset),
        ExecutionEventCodec.ordStatus(buffer, offset),
        ExecutionEventCodec.rejectCode(buffer, offset),
        ExecutionEventCodec.orderId(buffer, offset),
        ExecutionEventCodec.clOrdIdHash(buffer, offset),
        ExecutionEventCodec.origClOrdIdHash(buffer, offset),
        ExecutionEventCodec.execId(buffer, offset),
        ExecutionEventCodec.lastQty(buffer, offset),
        ExecutionEventCodec.lastPx(buffer, offset),
        ExecutionEventCodec.cumQty(buffer, offset),
        ExecutionEventCodec.leavesQty(buffer, offset),
        ExecutionEventCodec.avgPx(buffer, offset),
        ExecutionEventCodec.simTimeMs(buffer, offset),
        ExecutionEventCodec.sequence(buffer, offset),
        ExecutionEventCodec.tradeId(buffer, offset));
  }
}
