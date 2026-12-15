package com.replayexchange.matchingengine.repository;

import com.replayexchange.matchingengine.model.OrderRecord;

/**
 * Fixed-capacity session/ClOrdID index and retained order records; never overwrites history on
 * exhaustion.
 */
public final class OrderHistoryRepository {
  private final long[] keys;
  private final int[] sessions, recordIndices;
  private final boolean[] isOccupied;
  private final OrderRecord[] records;
  private final int mask;
  private int aliases, recordCount;

  /**
   * Reserve identity and history storage.
   *
   * @param maxOrders accepted order identities per run
   * @param maxAliases all seen request IDs per run
   */
  public OrderHistoryRepository(int maxOrders, int maxAliases) {
    int capacity = 1;
    while (capacity < maxAliases * 2) capacity <<= 1;
    keys = new long[capacity];
    sessions = new int[capacity];
    recordIndices = new int[capacity];
    isOccupied = new boolean[capacity];
    mask = capacity - 1;
    records = new OrderRecord[maxOrders];
    for (int index = 0; index < maxOrders; index++) records[index] = new OrderRecord();
  }

  /**
   * Locate a key using collision-resolving open addressing.
   *
   * @param session session
   * @param key client ID key
   * @return table offset
   */
  private int locate(int session, long key) {
    long mixed = key ^ (key >>> 33) ^ ((long) session * 0x9e3779b97f4a7c15L);
    int index = (int) (mixed ^ (mixed >>> 32)) & mask;
    while (isOccupied[index] && (keys[index] != key || sessions[index] != session))
      index = (index + 1) & mask;
    return index;
  }

  /**
   * Check uniqueness without allocating.
   *
   * @param session owner
   * @param key request identity
   * @return seen
   */
  public boolean contains(int session, long key) {
    return isOccupied[locate(session, key)];
  }

  /**
   * Reserve a request ID, including rejected requests, and associate an optional order.
   *
   * @param session owner
   * @param key request identity
   * @param order existing order or null
   * @return false on duplicate/exhaustion
   */
  public boolean remember(int session, long key, OrderRecord order) {
    int index = locate(session, key);
    if (isOccupied[index] || aliases >= keys.length / 2) return false;
    isOccupied[index] = true;
    keys[index] = key;
    sessions[index] = session;
    recordIndices[index] = order == null ? -1 : (int) order.orderId - 1;
    aliases++;
    return true;
  }

  /**
   * Bind a reserved ID after order allocation.
   *
   * @param session owner
   * @param key ID
   * @param order accepted order
   */
  public void bind(int session, long key, OrderRecord order) {
    int index = locate(session, key);
    if (!isOccupied[index]) throw new IllegalStateException("Unreserved client ID");
    recordIndices[index] = (int) order.orderId - 1;
  }

  /**
   * Lookup active or terminal order by any accepted client-ID alias.
   *
   * @param session owner
   * @param key ID
   * @return record or null
   */
  public OrderRecord find(int session, long key) {
    int index = locate(session, key);
    return isOccupied[index] && recordIndices[index] >= 0 ? records[recordIndices[index]] : null;
  }

  /**
   * Allocate a retained record.
   *
   * @return record or null on run-history capacity exhaustion
   */
  public OrderRecord create() {
    if (recordCount == records.length) return null;
    OrderRecord order = records[recordCount++];
    order.clear();
    order.orderId = recordCount;
    return order;
  }

  /**
   * Read a ledger entry for lifecycle scans.
   *
   * @param index zero-based index
   * @return retained state
   */
  public OrderRecord get(int index) {
    return records[index];
  }

  /**
   * Count accepted identities.
   *
   * @return count
   */
  public int size() {
    return recordCount;
  }

  /** Release all identities only on coordinated RESET. */
  public void reset() {
    java.util.Arrays.fill(isOccupied, false);
    for (int index = 0; index < recordCount; index++) records[index].clear();
    aliases = recordCount = 0;
  }
}
