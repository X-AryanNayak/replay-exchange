package com.replayexchange.systemcontrol.controller;

import com.replayexchange.systemcontrol.service.reporting.ExcelExportService;
import com.replayexchange.systemcontrol.service.trading.SimulationScheduler;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.web.bind.annotation.*;

/** Streams a workbook from a stable snapshot without blocking matching or simulation scheduling. */
@RestController
public class ExportController {
  private final SimulationScheduler simulationScheduler;
  private final ExcelExportService excelExportService = new ExcelExportService();

  /**
   * Inject snapshot owner.
   *
   * @param simulationScheduler run owner
   */
  public ExportController(SimulationScheduler simulationScheduler) {
    this.simulationScheduler = simulationScheduler;
  }

  /**
   * Download current or final run data.
   *
   * @param response HTTP output
   * @throws IOException write failure
   */
  @GetMapping("/api/export.xlsx")
  public void export(HttpServletResponse response) throws IOException {
    var input = simulationScheduler.exportInput();
    response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
    response.setHeader("Content-Disposition", "attachment; filename=replay-exchange-report.xlsx");
    excelExportService.writeWorkbook(
        response.getOutputStream(), input.replay(), input.log(), input.configuration());
  }
}
