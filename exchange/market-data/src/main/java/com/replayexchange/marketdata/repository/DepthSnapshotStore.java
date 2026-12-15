package com.replayexchange.marketdata.repository;

import com.replayexchange.common.model.DepthSnapshot;
import java.util.*;
import org.springframework.stereotype.Component;

/** Stores complete snapshots so readers never observe half an updated book. */
@Component
public class DepthSnapshotStore {
  private final Map<Integer, DepthSnapshot> depthsByInstrument = new HashMap<>();

  /** Clear a completed run when the engine broadcasts RESET. */
  public synchronized void reset() {
    depthsByInstrument.clear();
  }

  /**
   * Atomically replace a book.
   *
   * @param depth whole snapshot
   */
  public synchronized void accept(DepthSnapshot depth) {
    depthsByInstrument.put(depth.instrumentIdx(), depth);
  }

  /**
   * Read current top ten.
   *
   * @param instrument index
   * @return snapshot or null
   */
  public synchronized DepthSnapshot get(int instrument) {
    return depthsByInstrument.get(instrument);
  }
}
