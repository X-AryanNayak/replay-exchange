package com.replayexchange.systemcontrol.service.trading;

/**
 * Spring-discovered strategy component. All callbacks execute on the single simulation writer
 * thread.
 */
public interface SystemTrader {
  /**
   * Establish deterministic ordering.
   *
   * @return smaller runs first
   */
  int priority();

  /**
   * Reset component state at start.
   *
   * @param context immutable run and live read-side feedback
   */
  default void reset(TraderContext context) {}

  /**
   * Produce commands through the shared publisher.
   *
   * @param context run context
   * @param time simulated epoch ms
   */
  void onTick(TraderContext context, long time);

  /**
   * Complete final-checkpoint work while the clock is held at the window end.
   *
   * @param context run dependencies
   * @param time final simulated timestamp
   * @return true once this trader has no remaining finalization work
   */
  default boolean finishWindow(TraderContext context, long time) {
    return true;
  }
}
