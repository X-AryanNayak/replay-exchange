package com.replayexchange.matchingengine.model;

/** Pooled intrusive FIFO at one tick index. */
public final class PriceLevel {
  public BookOrderPosition head, tail;
  public long quantity, price;
  public int count, index, poolIndex;
  public PriceLadder ladder;

  /** Clear after the final order leaves. */
  public void clear() {
    head = tail = null;
    quantity = price = 0;
    count = index = 0;
    ladder = null;
  }
}
