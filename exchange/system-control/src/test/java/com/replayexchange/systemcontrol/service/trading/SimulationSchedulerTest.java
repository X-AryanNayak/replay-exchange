package com.replayexchange.systemcontrol.service.trading;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

/** Check the minimum session length and the last valid event start time. */
class SimulationSchedulerTest {
  @Test
  void rejectsShortSessionsEvenWhenEventWouldFit() {
    for (long total : new long[] {899999, 900000})
      assertThrows(
          IllegalArgumentException.class,
          () -> SimulationScheduler.validateEventWindow(0, total, 0, 1000));
    assertDoesNotThrow(() -> SimulationScheduler.validateEventWindow(0, 900001, 0, 900000));
  }

  @Test
  void allowsExactFinishButRejectsInsufficientRemainingTime() {
    assertDoesNotThrow(() -> SimulationScheduler.validateEventWindow(0, 1800000, 900000, 900000));
    assertThrows(
        IllegalArgumentException.class,
        () -> SimulationScheduler.validateEventWindow(0, 1800000, 900001, 900000));
    assertThrows(
        IllegalArgumentException.class,
        () -> SimulationScheduler.validateEventWindow(0, 1800000, 0, 0));
  }
}
