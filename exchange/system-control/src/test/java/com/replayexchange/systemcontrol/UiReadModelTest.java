package com.replayexchange.systemcontrol;

import static org.junit.jupiter.api.Assertions.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.replayexchange.common.model.ExecutionEvent;
import com.replayexchange.systemcontrol.service.SimulationSetupService.AnchorSettings;
import com.replayexchange.systemcontrol.service.reporting.EventLogRecorder;
import org.junit.jupiter.api.Test;

class UiReadModelTest {
  /**
   * Verifies that anchor json uses stable wire names and rejects unbounded values. A disagreement
   * fails the automated check.
   */
  @Test
  void anchorJsonUsesStableWireNamesAndRejectsUnboundedValues() throws Exception {
    var mapper = new ObjectMapper();
    var anchor =
        mapper.readValue("{\"lead_s\":12,\"tolerance_s\":2,\"slices\":4}", AnchorSettings.class);
    assertEquals(12, anchor.leadSeconds());
    assertEquals(2, anchor.toleranceSeconds());
    assertTrue(mapper.writeValueAsString(anchor).contains("lead_s"));
    assertThrows(IllegalArgumentException.class, () -> new AnchorSettings(Double.NaN, 2, 4));
    assertThrows(IllegalArgumentException.class, () -> new AnchorSettings(12, 31, 4));
    assertThrows(IllegalArgumentException.class, () -> new AnchorSettings(12, 2, 0));
  }

  /**
   * Verifies that dashboard counts matches once and reset clears its history. A disagreement fails
   * the automated check.
   */
  @Test
  void dashboardCountsMatchesOnceAndResetClearsItsHistory() {
    var recorder = new EventLogRecorder(new ObjectMapper());
    recorder.accept(event(1, 1, '0', 0));
    recorder.accept(event(1, -1, '0', 0));
    recorder.accept(event(2, 1, 'F', 5));
    recorder.accept(event(2, -1, 'F', 5));
    recorder.accept(event(2, 1, 'F', 6));
    recorder.notice("ANCHOR_HIT", 1, "hit");
    recorder.notice("ANCHOR_MISS", 2, "miss");
    assertEquals(2, recorder.statistics().get("trades"));
    assertEquals(1, recorder.statistics().get("clientOrders"));
    assertEquals(1, recorder.statistics().get("anchorHits"));
    for (int index = 0; index < 50; index++) recorder.notice("INFO", index, "notice");
    assertEquals(40, recorder.recentNotices().size());
    recorder.accept(event(6, 0, 0, 0));
    assertTrue(recorder.statistics().values().stream().allMatch(count -> count == 0));
    assertTrue(recorder.recentNotices().isEmpty());
  }

  /**
   * Verifies that event. A disagreement fails the automated check.
   *
   * @param family family supplied for this operation
   * @param session session supplied for this operation
   * @param execution execution supplied for this operation
   * @param trade trade supplied for this operation
   * @return event result
   */
  private ExecutionEvent event(int family, int session, int execution, long trade) {
    return new ExecutionEvent(
        family, session, 0, execution, 0, 0, 1, 1, 0, 1, 10, 10000, 10, 0, 10000, 1, 1, trade);
  }
}
