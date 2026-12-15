package com.replayexchange.matchingengine;

import static org.junit.jupiter.api.Assertions.*;

import com.replayexchange.common.codec.ExecutionInstructions;
import org.junit.jupiter.api.Test;

/**
 * Exercise every defined FIX 4.2/4.4 order-type/TIF combination against independent policy facts.
 */
class CompatibilityCoverageTest {
  /**
   * Verifies that all order type and time in force pairs honor configured continuous scope. A
   * disagreement fails the automated check.
   */
  @Test
  void allOrderTypeAndTimeInForcePairsHonorConfiguredContinuousScope() throws Exception {
    try (var fixture = new EngineFixture(java.nio.file.Path.of("../config"), null, 10000)) {
      fixture.engine.inspection =
          new com.replayexchange.matchingengine.service.ExchangeInspectionService(fixture.engine);
      long identifier = 0;
      for (int session : new int[] {1, 2})
        for (int instrument = 0; instrument < 3; instrument++)
          for (char type : "123456789ABCDEFGHIJKLMNP".toCharArray())
            for (char tif = '0'; tif <= '7'; tif++) {
              long price = "247".indexOf(type) >= 0 ? 10010 : 0;
              long stop = type == '3' || type == '4' ? 10005 : type == 'J' ? 9995 : 0;
              long flags = type == 'P' ? ExecutionInstructions.bit('L') : 0;
              fixture.send(
                  1,
                  session,
                  ++identifier,
                  0,
                  instrument,
                  '1',
                  type,
                  tif,
                  25,
                  price,
                  stop,
                  0,
                  flags,
                  0,
                  tif == '6' ? 50000 : 0);
              boolean isEnabled =
                  switch (type) {
                    case '1' -> "034".indexOf(tif) >= 0;
                    case '2', '7', 'P' -> "01346".indexOf(tif) >= 0;
                    case '3', '4' -> "016".indexOf(tif) >= 0;
                    case 'J', 'K' -> session == 1 && "016".indexOf(tif) >= 0;
                    default -> false;
                  };
              var report = fixture.reports.getLast();
              assertTrue(
                  fixture.engine.inspection.invariantErrors().isEmpty(),
                  fixture.engine.inspection.invariantErrors().toString());
              var snapshot = fixture.engine.inspection.snapshot(session, identifier);
              var receipt = (java.util.Map<?, ?>) snapshot.get("receipt");
              assertFalse(receipt.isEmpty(), "Every combination needs a retained trace");
              if (!isEnabled) {
                var state = (java.util.Map<?, ?>) receipt.get("after");
                assertEquals(false, state.get("hasOrderRecord"));
                assertEquals(false, state.get("isInOrderBook"));
                assertEquals(false, state.get("isInStopQueue"));
              }
              assertEquals(
                  isEnabled,
                  report.execution() != '8',
                  "session="
                      + session
                      + " instrument="
                      + instrument
                      + " type="
                      + type
                      + " tif="
                      + tif);
              // Reclaim active slots while retaining every identity, avoiding capacity masking.
              var order = fixture.order(session, identifier);
              if (order != null && order.slot != null) fixture.engine.cancelOrder(order, '4');
            }
    }
  }
}
