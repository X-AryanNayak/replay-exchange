package com.replayexchange.matchingengine.model;

/** Intrusive min/max trigger heap with price-time ties and O(log n) cancellation. */
public final class StopTriggerHeap {
  private final BookOrderPosition[] slots;
  private final boolean isRising;
  private int size;

  /**
   * Allocate trigger storage.
   *
   * @param capacity maximum parked orders
   * @param isRising trigger at LTP greater than or equal to price; otherwise less than or equal
   */
  public StopTriggerHeap(int capacity, boolean isRising) {
    slots = new BookOrderPosition[capacity];
    this.isRising = isRising;
  }

  /**
   * Insert a trigger.
   *
   * @param slot unlinked order
   */
  public void add(BookOrderPosition slot) {
    if (size == slots.length) throw new IllegalStateException("Trigger heap full");
    slot.isBuyTrigger = isRising;
    slots[size] = slot;
    slot.triggerIndex = size++;
    up(slot.triggerIndex);
  }

  /**
   * Read an eligible root without removing it.
   *
   * @param lastPrice current LTP
   * @return eligible order or null
   */
  public BookOrderPosition triggered(long lastPrice) {
    if (size == 0) return null;
    long trigger = slots[0].state.stopPrice;
    return (isRising ? lastPrice >= trigger : lastPrice <= trigger) ? slots[0] : null;
  }

  /**
   * Remove any parked order by its intrusive index.
   *
   * @param slot parked order
   */
  public void remove(BookOrderPosition slot) {
    int index = slot.triggerIndex;
    if (index < 0) return;
    BookOrderPosition replacement = slots[--size];
    slots[size] = null;
    slot.triggerIndex = -1;
    if (index < size) {
      slots[index] = replacement;
      replacement.triggerIndex = index;
      up(index);
      down(replacement.triggerIndex);
    }
  }

  /**
   * Compare price and original arrival priority.
   *
   * @param first slot
   * @param second slot
   * @return first precedes second
   */
  private boolean before(BookOrderPosition first, BookOrderPosition second) {
    long left = first.state.stopPrice, right = second.state.stopPrice;
    return left == right
        ? first.state.priority < second.state.priority
        : isRising ? left < right : left > right;
  }

  /**
   * Restore parent ordering after insertion or repricing.
   *
   * @param index heap position
   */
  private void up(int index) {
    while (index > 0) {
      int parent = (index - 1) / 2;
      if (!before(slots[index], slots[parent])) break;
      swap(index, parent);
      index = parent;
    }
  }

  /**
   * Restore child ordering after removal.
   *
   * @param index heap position
   */
  private void down(int index) {
    for (; ; ) {
      int left = index * 2 + 1;
      if (left >= size) return;
      int right = left + 1,
          child = right < size && before(slots[right], slots[left]) ? right : left;
      if (!before(slots[child], slots[index])) return;
      swap(index, child);
      index = child;
    }
  }

  /**
   * Swap slots and repair their cancellation indices.
   *
   * @param first index
   * @param second index
   */
  private void swap(int first, int second) {
    BookOrderPosition temporary = slots[first];
    slots[first] = slots[second];
    slots[second] = temporary;
    slots[first].triggerIndex = first;
    slots[second].triggerIndex = second;
  }

  /**
   * Check heap ordering and membership on the engine thread, returning plain-language failures.
   *
   * @param queuedOrderIds queued order ids supplied for this operation
   * @return an owner-thread snapshot of order accounting, queue membership and processing decisions
   */
  public java.util.List<String> inspect(java.util.Set<Long> queuedOrderIds) {
    var errors = new java.util.ArrayList<String>();
    for (int index = 0; index < size; index++) {
      var position = slots[index];
      if (position == null || position.triggerIndex != index || position.state.slot != position) {
        errors.add("Invalid trigger membership");
        continue;
      }
      if (!queuedOrderIds.add(position.state.orderId))
        errors.add("Order appears in multiple queues");
      if (index > 0 && before(position, slots[(index - 1) / 2]))
        errors.add("Trigger priority is reversed");
    }
    return java.util.List.copyOf(errors);
  }
}
