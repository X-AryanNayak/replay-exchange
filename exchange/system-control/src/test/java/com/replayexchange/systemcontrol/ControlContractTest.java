package com.replayexchange.systemcontrol;

import static org.junit.jupiter.api.Assertions.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.replayexchange.common.enums.Segment;
import com.replayexchange.common.repository.sharedmemory.SharedClockView;
import com.replayexchange.systemcontrol.service.CsvImportService;
import com.replayexchange.systemcontrol.service.SimulationSetupService;
import com.replayexchange.systemcontrol.service.clock.SimulationClockService;
import com.replayexchange.systemcontrol.service.reporting.EventLogRecorder;
import com.replayexchange.systemcontrol.service.reporting.ExcelExportService;
import com.replayexchange.systemcontrol.service.trading.EventPath;
import com.replayexchange.systemcontrol.service.trading.PathProvider;
import java.io.*;
import java.time.*;
import java.util.*;
import org.agrona.concurrent.UnsafeBuffer;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

class ControlContractTest {
  private static final long START =
      OffsetDateTime.parse("2026-11-30T09:15:00+05:30").toInstant().toEpochMilli();

  /**
   * Verifies that csv. A disagreement fails the automated check.
   *
   * @param name name supplied for this operation
   * @param body body supplied for this operation
   * @return csv result
   */
  private MockMultipartFile csv(String name, String body) {
    return new MockMultipartFile(
        "file", name, "text/csv", body.getBytes(java.nio.charset.StandardCharsets.UTF_8));
  }

  /**
   * Verifies that csv reports row errors and parses contracts. A disagreement fails the automated
   * check.
   */
  @Test
  void csvReportsRowErrorsAndParsesContracts() {
    var source = new CsvImportService();
    var result =
        source.parse(
            csv(
                "NIFTY_OPT_20261231_22500_CE.csv",
                "timestamp,open,high,low,close,volume\n"
                    + "2026-11-30 09:15:00,10,12,9,11,20\n"
                    + "2026-11-30 09:20:00,10,9,8,11,20"),
            5);
    assertEquals(Segment.OPT, result.instrument().segment());
    assertEquals(2250000, result.instrument().strike());
    assertNull(result.uploadId());
    assertTrue(result.errors().getFirst().contains("Row 3"));
  }

  /**
   * Verifies that slice detects missing data and preserves reference. A disagreement fails the
   * automated check.
   */
  @Test
  void csvRejectsMissingTimestampBeforeRegistration() throws Exception {
    var source = new CsvImportService();
    var upload =
        source.parse(
            csv(
                "TCS.csv",
                "timestamp,open,high,low,close\n"
                    + "2026-11-30 09:15:00,10,12,9,11\n"
                    + "2026-11-30 09:25:00,11,13,10,12"),
            5);
    assertNull(upload.uploadId());
    assertTrue(upload.errors().stream().anyMatch(message -> message.contains("09:20")));
  }

  /** Verifies that clock freezes and clamps at end. A disagreement fails the automated check. */
  @Test
  void clockFreezesAndClampsAtEnd() {
    var view = new SharedClockView(new UnsafeBuffer(new byte[4096]));
    var clock = new SimulationClockService(view);
    clock.start(1000, 1500, 100);
    clock.tick(100);
    clock.freeze(true);
    clock.tick(300);
    assertEquals(1100, view.simTimeMs());
    clock.freeze(false);
    assertTrue(clock.tick(500));
    assertEquals(1500, view.simTimeMs());
    assertFalse(clock.tick(500));
  }

  /** Verifies that event unwind joins moving replay. A disagreement fails the automated check. */
  @Test
  void eventUnwindJoinsMovingReplay() {
    PathProvider replay = (index, time) -> 10000 + time / 1000;
    var path = new EventPath(replay, 0, 0, 900000, 10000, 11000, 1, .45, .55, false);
    assertEquals(replay.priceAt(0, 900000), path.priceAt(0, 900000));
    assertTrue(Math.abs(path.priceAt(0, 899999) - path.priceAt(0, 900000)) <= 2);
  }

  /**
   * Verifies that workbook contains readable sheets and explicit completeness. A disagreement fails
   * the automated check.
   */
  @Test
  void workbookContainsReadableSheetsAndExplicitCompleteness() throws Exception {
    var recorder = new EventLogRecorder(new ObjectMapper());
    recorder.notice("FREEZE", 1000, "User");
    ByteArrayOutputStream output = new ByteArrayOutputStream();
    new ExcelExportService().writeWorkbook(output, null, recorder.snapshot(), "{}");
    try (var workbook = new XSSFWorkbook(new ByteArrayInputStream(output.toByteArray()))) {
      assertNotNull(workbook.getSheet("Depth (Top 10)"));
      assertEquals("FREEZE", workbook.getSheet("Events").getRow(1).getCell(0).getStringCellValue());
    }
  }
}
