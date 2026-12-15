package com.replayexchange.trading.service;

import static org.junit.jupiter.api.Assertions.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.replayexchange.trading.dto.TradingOrder;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

/** Check execution boundaries before any FIX side effect. */
class TradingServiceTest {
  @Test
  void twapDistributesEveryLotAndNeverSchedulesAtTheExclusiveEnd() {
    var slices = TwapPlan.slices(175, 25, 1000, 181000);
    assertEquals(3, slices.size());
    assertEquals(175, slices.stream().mapToLong(TwapPlan.Slice::quantity).sum());
    assertTrue(
        slices.stream().allMatch(slice -> slice.quantity() % 25 == 0 && slice.at() < 181000));
    assertEquals(1, TwapPlan.slices(25, 25, 1000, 1001).size());
    assertThrows(IllegalArgumentException.class, () -> TwapPlan.slices(26, 25, 0, 1000));
    assertThrows(IllegalArgumentException.class, () -> TwapPlan.slices(25, 25, 1000, 1000));
  }

  @Test
  void rejectsUnselectedSymbolsFractionalLotsAndOffTickPrices() throws Exception {
    var context =
        new ObjectMapper()
            .readTree(
                """
                {"status":{"state":"RUNNING","clock":{"simTime":1000}},"instruments":[{"symbol":"TCS","lotSize":25,"tickSize":5}]}
                """);
    var valid =
        new TradingOrder(
            "Sa",
            "TCS",
            "1",
            25,
            "NEW",
            null,
            "LIMIT",
            new BigDecimal("100.05"),
            null,
            "DAY",
            null);
    assertEquals("TCS", TradingService.validate(valid, context, false).path("symbol").asText());
    assertThrows(
        IllegalArgumentException.class,
        () ->
            TradingService.validate(
                new TradingOrder(
                    "Sa", "OTHER", "1", 25, "NEW", null, "MARKET", null, null, "DAY", null),
                context,
                false));
    assertThrows(
        IllegalArgumentException.class,
        () ->
            TradingService.validate(
                new TradingOrder(
                    "Sa", "TCS", "1", 26, "NEW", null, "MARKET", null, null, "DAY", null),
                context,
                false));
    assertThrows(
        IllegalArgumentException.class,
        () ->
            TradingService.validate(
                new TradingOrder(
                    "Sa",
                    "TCS",
                    "1",
                    25,
                    "NEW",
                    null,
                    "LIMIT",
                    new BigDecimal("100.01"),
                    null,
                    "DAY",
                    null),
                context,
                false));
    ((com.fasterxml.jackson.databind.node.ObjectNode) context.path("status"))
        .put("state", "FROZEN");
    assertThrows(
        IllegalArgumentException.class, () -> TradingService.validate(valid, context, false));
    assertNotNull(TradingService.validate(valid, context, true));
  }
}
