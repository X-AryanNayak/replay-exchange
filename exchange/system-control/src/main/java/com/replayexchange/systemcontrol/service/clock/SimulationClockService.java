package com.replayexchange.systemcontrol.service.clock;

import com.replayexchange.common.repository.sharedmemory.SharedClockView;

/** Single-thread-owned simulation clock; the scheduler supplies fixed 100ms deterministic steps. */
public final class SimulationClockService {
  private final SharedClockView sharedClockView;
  private long time, end;
  private boolean isFrozen = true;
  private byte phase;

  /**
   * Bind the shared view.
   *
   * @param sharedClockView mapped clock
   */
  public SimulationClockService(SharedClockView sharedClockView) {
    this.sharedClockView = sharedClockView;
    publish();
  }

  /**
   * Begin one selected window.
   *
   * @param startEpoch start
   * @param endEpoch exclusive end
   * @param interval interval ms
   */
  public void start(long startEpoch, long endEpoch, long interval) {
    if (startEpoch >= endEpoch) throw new IllegalArgumentException("Invalid window");
    time = startEpoch;
    end = endEpoch;
    isFrozen = false;
    phase = 1;
    sharedClockView.window(startEpoch, endEpoch, interval);
    publish();
  }

  /**
   * Advance one deterministic step, clamped at end.
   *
   * @param deltaMs step
   * @return true on first end transition
   */
  public boolean tick(long deltaMs) {
    if (deltaMs < 0) throw new IllegalArgumentException("Negative delta");
    if (isFrozen || phase != 1) return false;
    boolean wasAtEnd = time == end;
    time = Math.min(end, Math.addExact(time, deltaMs));
    publish();
    return time == end && !wasAtEnd;
  }

  /**
   * Finish only after the engine has drained final checkpoint orders and acknowledged end-of-day.
   */
  public void finish() {
    if (time != end) throw new IllegalStateException("Window has not finished");
    phase = 2;
    isFrozen = true;
    publish();
  }

  /** Return to idle only after a coordinated engine reset has completed. */
  public void reset() {
    time = 0;
    end = 0;
    phase = 0;
    isFrozen = true;
    sharedClockView.window(0, 0, 0);
    publish();
  }

  /**
   * Freeze or resume only a live run.
   *
   * @param shouldFreeze requested state
   */
  public void freeze(boolean shouldFreeze) {
    if (phase != 1) throw new IllegalStateException("No active run");
    isFrozen = shouldFreeze;
    publish();
  }

  /**
   * Read current snapshot.
   *
   * @return clock view
   */
  public SharedClockView.Snapshot snapshot() {
    return sharedClockView.snapshot();
  }

  /** Publish coherent clock fields after each state change. */
  private void publish() {
    sharedClockView.writeClock(time, isFrozen, phase);
  }
}
