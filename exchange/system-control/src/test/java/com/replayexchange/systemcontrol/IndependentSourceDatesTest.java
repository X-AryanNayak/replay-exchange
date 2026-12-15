package com.replayexchange.systemcontrol;

import static org.junit.jupiter.api.Assertions.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.replayexchange.systemcontrol.service.CsvImportService;
import com.replayexchange.systemcontrol.service.SimulationSetupService;
import java.time.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

/** Regression coverage for independently dated, complete source sessions. */
class IndependentSourceDatesTest {
  private final CsvImportService source = new CsvImportService();

  /** Build opening-stamped candles with an optional omitted row and closing observation. */
  private CsvImportService.ParsedCsvResult upload(
      String symbol, LocalDate day, int interval, int omitted, boolean closing) {
    return upload(symbol, day, interval, omitted, closing, "100");
  }

  private CsvImportService.ParsedCsvResult upload(
      String symbol, LocalDate day, int interval, int omitted, boolean closing, String close) {
    var body = new StringBuilder("timestamp,open,high,low,close\n");
    for (int minute = 0; minute < 375 + (closing ? 1 : 0); minute += interval) {
      if (minute == omitted) continue;
      body.append(day)
          .append(' ')
          .append(LocalTime.of(9, 15).plusMinutes(minute))
          .append(":00,100,101,99,")
          .append(minute == 375 - interval ? close : "100")
          .append("\n");
    }
    return source.parse(
        new MockMultipartFile(
            "file", symbol + ".csv", "text/csv", body.toString().getBytes(StandardCharsets.UTF_8)),
        interval);
  }

  @Test
  void cashCsvUsesLargestCompatibleTickWithoutRounding() throws Exception {
    var historical = LocalDate.of(2019, 3, 1);
    var aligned = LocalDate.of(2026, 11, 30);
    var setup = new SimulationSetupService(List.of(source), "../config", new ObjectMapper());
    for (int interval : List.of(1, 5)) {
      for (var example : Map.of("100.05", 5, "100.10", 10, "100.09", 1).entrySet()) {
        String close = example.getKey();
        var csv = upload("TCS", historical, interval, -1, false, close);
        assertEquals(example.getValue().longValue(), csv.instrument().tickSize());
        var selection =
            new SimulationSetupService.Selection(
                csv.instrument(), "CSV", csv.uploadId(), historical);
        var prepared =
            setup.prepare(
                new SimulationSetupService.Request(
                    List.of(selection),
                    aligned,
                    interval,
                    null,
                    null,
                    "Normal",
                    null,
                    null,
                    42,
                    null));
        assertTrue(prepared.errors().isEmpty(), prepared.errors().toString());
        var series = prepared.replay().instruments().getFirst();
        assertEquals(example.getValue().longValue(), series.instrument().tickSize());
        assertEquals(
            new java.math.BigDecimal(close).movePointRight(2).longValueExact(),
            series.candles().getLast().c());
      }
    }
  }

  @Test
  void cashTickAccountsForLateChangesAndDerivativeDefaultsStayEditable() {
    var day = LocalDate.of(2019, 3, 1);
    var csv = upload("ADANIENT", day, 1, -1, false, "100.01");
    assertEquals(1, csv.instrument().tickSize());
    assertEquals(375, csv.candles().size());
    for (String symbol : List.of("TCS_FUT_20261231", "TCS_OPT_20261231_100_CE")) {
      assertEquals(5, upload(symbol, day, 1, -1, false, "100.01").instrument().tickSize());
    }
  }

  @Test
  void differentDatesAlignToOneClockAndPreservePrices() throws Exception {
    var firstDay = LocalDate.of(2026, 11, 30);
    var secondDay = LocalDate.of(2026, 12, 1);
    var first = upload("TCS", firstDay, 5, -1, false);
    var second = upload("RELIANCE", secondDay, 5, -1, true);
    assertTrue(first.errors().isEmpty());
    assertTrue(second.errors().isEmpty());
    var selections =
        List.of(
            new SimulationSetupService.Selection(
                first.instrument(), "CSV", first.uploadId(), firstDay),
            new SimulationSetupService.Selection(
                second.instrument(), "CSV", second.uploadId(), secondDay));
    var setup = new SimulationSetupService(List.of(source), "../config", new ObjectMapper());
    var prepared =
        setup.prepare(
            new SimulationSetupService.Request(
                selections, firstDay, 5, null, null, "Normal", null, null, 42, null));
    assertTrue(prepared.errors().isEmpty(), prepared.errors().toString());
    long start =
        firstDay.atTime(9, 15).atZone(ZoneId.of("Asia/Kolkata")).toInstant().toEpochMilli();
    assertEquals(start, prepared.replay().start());
    assertEquals(start + 375 * 60000L, prepared.replay().end());
    assertEquals(
        prepared.replay().instruments().get(0).candles().getFirst().ts(),
        prepared.replay().instruments().get(1).candles().getFirst().ts());
    var sliced =
        setup.prepare(
            new SimulationSetupService.Request(
                selections,
                firstDay,
                5,
                start + 30 * 60000L,
                start + 90 * 60000L,
                "Normal",
                null,
                null,
                42,
                null));
    assertTrue(sliced.errors().isEmpty(), sliced.errors().toString());
    assertEquals(12, sliced.replay().instruments().get(1).candles().size());
    assertEquals(10000, sliced.replay().instruments().get(1).candles().getFirst().c());
  }

  @Test
  void missingInteriorAndBoundaryCandlesFailForBothIntervals() {
    for (int interval : List.of(1, 5))
      for (int missing : List.of(0, 30, 375 - interval)) {
        var result = upload("TCS", LocalDate.of(2026, 11, 30), interval, missing, false);
        assertNull(result.uploadId());
        assertTrue(
            result.errors().stream().anyMatch(message -> message.startsWith("Missing candle")));
      }
  }

  @Test
  void completeMinuteSessionIsAcceptedWithoutPostCloseBar() {
    var result = upload("TCS", LocalDate.of(2026, 11, 30), 1, -1, false);
    assertTrue(result.errors().isEmpty(), result.errors().toString());
    assertNotNull(result.uploadId());
    assertEquals(375, result.candles().size());
  }
}
