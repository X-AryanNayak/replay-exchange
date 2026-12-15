package com.replayexchange.matchingengine.model;

/** Intrusive book/trigger links are pooled independently from immutable historical identities. */
public final class BookOrderPosition {
  public final int poolIndex;
  public OrderRecord state;
  public BookOrderPosition previous, next;
  public BookOrderPosition livePrevious, liveNext;
  public PriceLevel level;
  public long displayQty, effectivePrice;
  public int triggerIndex = -1;
  public boolean isBuyTrigger, isAllocated;

  /**
   * Assign the permanent pool location.
   *
   * @param poolIndex free-stack position
   */
  public BookOrderPosition(int poolIndex) {
    this.poolIndex = poolIndex;
  }

  /** Clear links before reuse; historical OrderRecord is retained separately. */
  public void clear() {
    state = null;
    previous = next = livePrevious = liveNext = null;
    level = null;
    displayQty = effectivePrice = 0;
    triggerIndex = -1;
    isBuyTrigger = false;
  }
}
