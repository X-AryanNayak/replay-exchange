package com.replayexchange.matchingengine.service.publication;

import com.replayexchange.matchingengine.model.OrderBook;
import com.replayexchange.matchingengine.model.OrderRecord;

/** Allocation-free output port; tests substitute capture sinks without changing matching code. */
public interface EventSink {
  /**
   * Publish an order report after accounting assertions.
   *
   * @param order state
   * @param eventType canonical event family
   * @param execType FIX-neutral execution code
   * @param rejectCode canonical reason
   * @param lastQty fill units
   * @param lastPrice paise
   * @param tradeId shared match ID
   * @param time simulated epoch
   */
  void report(
      OrderRecord order,
      int eventType,
      int execType,
      int rejectCode,
      long lastQty,
      long lastPrice,
      long tradeId,
      long time);

  /**
   * Publish a complete depth snapshot.
   *
   * @param instrument table index
   * @param book current book
   * @param time epoch
   */
  void depth(int instrument, OrderBook book, long time);

  /**
   * Publish an engine/control event.
   *
   * @param eventType family
   * @param correlation request ID
   * @param time epoch
   */
  void control(int eventType, long correlation, long time);
}
