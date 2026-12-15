package com.replayexchange.matchingengine.model;

/** Tick-indexed array of pooled FIFO levels; every mutation is owned by the engine thread. */
public final class PriceLadder {
  private final PriceLevel[] levels;
  private final PriceLevelPool priceLevelPool;
  private final long basePrice, tickSize;
  private final boolean isBid;
  private int bestIndex = -1;

  /**
   * Reserve a fixed price envelope before processing orders.
   *
   * @param lower lowest paise
   * @param upper highest paise
   * @param tickSize price increment
   * @param isBid direction
   * @param priceLevelPool shared pool
   */
  public PriceLadder(
      long lower, long upper, long tickSize, boolean isBid, PriceLevelPool priceLevelPool) {
    if (lower <= 0 || upper < lower || tickSize <= 0 || (upper - lower) / tickSize > 2_000_000)
      throw new IllegalArgumentException("Invalid or excessive ladder envelope");
    basePrice = lower;
    this.tickSize = tickSize;
    this.isBid = isBid;
    this.priceLevelPool = priceLevelPool;
    levels = new PriceLevel[(int) ((upper - lower) / tickSize) + 1];
  }

  /**
   * Check exact representation without allocating.
   *
   * @param price paise
   * @return within the reserved envelope
   */
  public boolean contains(long price) {
    return price >= basePrice
        && (price - basePrice) % tickSize == 0
        && (price - basePrice) / tickSize < levels.length;
  }

  /**
   * Append displayed quantity at tail.
   *
   * @param order unlinked order
   */
  public void add(BookOrderPosition order) {
    if (!contains(order.effectivePrice) || order.level != null)
      throw new IllegalStateException("Order outside ladder or already linked");
    int index = (int) ((order.effectivePrice - basePrice) / tickSize);
    PriceLevel level = levels[index];
    if (level == null) {
      level = priceLevelPool.acquire();
      level.index = index;
      level.price = order.effectivePrice;
      level.ladder = this;
      levels[index] = level;
    }
    order.previous = level.tail;
    order.next = null;
    order.level = level;
    if (level.tail == null) level.head = order;
    else level.tail.next = order;
    level.tail = order;
    level.quantity = Math.addExact(level.quantity, order.displayQty);
    level.count++;
    if (bestIndex < 0 || (isBid ? index > bestIndex : index < bestIndex)) bestIndex = index;
  }

  /**
   * Unlink an order and reclaim an empty level.
   *
   * @param order linked slot
   */
  public void remove(BookOrderPosition order) {
    PriceLevel level = order.level;
    if (level == null) return;
    if (order.previous == null) level.head = order.next;
    else order.previous.next = order.next;
    if (order.next == null) level.tail = order.previous;
    else order.next.previous = order.previous;
    level.quantity -= order.displayQty;
    level.count--;
    order.level = null;
    order.previous = order.next = null;
    if (level.count == 0) {
      int index = level.index;
      levels[index] = null;
      priceLevelPool.release(level);
      if (bestIndex == index) advanceBest();
    }
  }

  /**
   * Subtract a fill from displayed depth before replenishment/removal.
   *
   * @param order resting slot
   * @param quantity fill units
   */
  public void consume(BookOrderPosition order, long quantity) {
    order.displayQty -= quantity;
    order.level.quantity -= quantity;
  }

  /**
   * Read best populated level.
   *
   * @return level or null
   */
  public PriceLevel best() {
    return bestIndex < 0 ? null : levels[bestIndex];
  }

  /**
   * Read the next worse populated level.
   *
   * @param level current level
   * @return next or null
   */
  public PriceLevel next(PriceLevel level) {
    for (int index = level.index + (isBid ? -1 : 1);
        index >= 0 && index < levels.length;
        index += isBid ? -1 : 1) if (levels[index] != null) return levels[index];
    return null;
  }

  /** Repair best index after its level becomes empty. */
  private void advanceBest() {
    for (int index = bestIndex + (isBid ? -1 : 1);
        index >= 0 && index < levels.length;
        index += isBid ? -1 : 1)
      if (levels[index] != null) {
        bestIndex = index;
        return;
      }
    bestIndex = -1;
  }
}
