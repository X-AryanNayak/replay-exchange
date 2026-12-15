package com.replayexchange.matchingengine.model;

/** Shared fixed pool bounds live price levels by the maximum number of live orders. */
public final class PriceLevelPool {
  private final PriceLevel[] levels;
  private final int[] freeIndices;
  private int freeCount;

  /**
   * Preallocate level objects.
   *
   * @param capacity maximum active levels
   */
  public PriceLevelPool(int capacity) {
    levels = new PriceLevel[capacity];
    freeIndices = new int[capacity];
    freeCount = capacity;
    for (int index = 0; index < capacity; index++) {
      levels[index] = new PriceLevel();
      levels[index].poolIndex = index;
      freeIndices[index] = index;
    }
  }

  /**
   * Borrow a cleared price level.
   *
   * @return level
   * @throws IllegalStateException exhausted
   */
  public PriceLevel acquire() {
    if (freeCount == 0) throw new IllegalStateException("Price-level pool exhausted");
    return levels[freeIndices[--freeCount]];
  }

  /**
   * Release an empty level.
   *
   * @param level detached level
   */
  public void release(PriceLevel level) {
    int index = level.poolIndex;
    level.clear();
    freeIndices[freeCount++] = index;
  }
}
