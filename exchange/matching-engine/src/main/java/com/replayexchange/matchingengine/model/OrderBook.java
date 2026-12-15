package com.replayexchange.matchingengine.model;

import com.replayexchange.matchingengine.service.calculation.TradeValueAccumulator;

/** One independent instrument book, trigger heaps and actual traded reference state. */
public final class OrderBook {
  public final PriceLadder bids, asks;
  public final StopTriggerHeap risingTriggers, fallingTriggers;
  public final TradeValueAccumulator notional = new TradeValueAccumulator();
  public final long tickSize, lotSize;
  public long lastPrice, openingPrice, totalVolume;
  public boolean isDirty;

  /**
   * Allocate book structures at START, outside the hot path.
   *
   * @param lower envelope minimum
   * @param upper maximum
   * @param tick tick paise
   * @param lot units
   * @param reference initial LTP reference
   * @param capacity maximum live orders
   * @param levelPool shared levels
   */
  public OrderBook(
      long lower,
      long upper,
      long tick,
      long lot,
      long reference,
      int capacity,
      PriceLevelPool levelPool) {
    tickSize = tick;
    lotSize = lot;
    lastPrice = reference;
    bids = new PriceLadder(lower, upper, tick, true, levelPool);
    asks = new PriceLadder(lower, upper, tick, false, levelPool);
    risingTriggers = new StopTriggerHeap(capacity, true);
    fallingTriggers = new StopTriggerHeap(capacity, false);
    isDirty = true;
  }

  /**
   * Select the order's own side.
   *
   * @param side ASCII side
   * @return ladder
   */
  public PriceLadder own(int side) {
    return side == '1' ? bids : asks;
  }

  /**
   * Select the opposite side.
   *
   * @param side ASCII side
   * @return ladder
   */
  public PriceLadder opposite(int side) {
    return side == '1' ? asks : bids;
  }

  /**
   * Record a unique match once, independently of participant reports.
   *
   * @param price paise
   * @param quantity units
   */
  public void trade(long price, long quantity) {
    lastPrice = price;
    if (openingPrice == 0) openingPrice = price;
    totalVolume = Math.addExact(totalVolume, quantity);
    notional.add(price, quantity);
    isDirty = true;
  }
}
