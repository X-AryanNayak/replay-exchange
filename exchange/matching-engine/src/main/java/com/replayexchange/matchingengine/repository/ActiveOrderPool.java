package com.replayexchange.matchingengine.repository;

import com.replayexchange.matchingengine.model.BookOrderPosition;

/** Fixed active-order slot pool with explicit exhaustion and double-release checks. */
public final class ActiveOrderPool {
  private final BookOrderPosition[] slots;
  private final int[] freeIndices;
  private int freeCount;

  /**
   * Allocate all objects before matching starts.
   *
   * @param capacity maximum live orders
   */
  public ActiveOrderPool(int capacity) {
    slots = new BookOrderPosition[capacity];
    freeIndices = new int[capacity];
    freeCount = capacity;
    for (int index = 0; index < capacity; index++) {
      slots[index] = new BookOrderPosition(index);
      freeIndices[index] = capacity - index - 1;
    }
  }

  /**
   * Acquire one clean slot.
   *
   * @return slot, or null when full
   */
  public BookOrderPosition acquire() {
    if (freeCount == 0) return null;
    BookOrderPosition slot = slots[freeIndices[--freeCount]];
    slot.clear();
    slot.isAllocated = true;
    return slot;
  }

  /**
   * Release a detached slot exactly once.
   *
   * @param slot terminal order's slot
   */
  public void release(BookOrderPosition slot) {
    if (!slot.isAllocated || slot.level != null || slot.triggerIndex >= 0)
      throw new IllegalStateException("BehaviorCategory still linked or already released");
    slot.isAllocated = false;
    slot.clear();
    freeIndices[freeCount++] = slot.poolIndex;
  }

  /**
   * Inspect available capacity.
   *
   * @return free slots
   */
  public int available() {
    return freeCount;
  }

  /** Reset only when all books have been discarded by the engine. */
  public void reset() {
    freeCount = slots.length;
    for (int index = 0; index < slots.length; index++) {
      slots[index].clear();
      slots[index].isAllocated = false;
      freeIndices[index] = slots.length - index - 1;
    }
  }
}
