package com.replayexchange.systemcontrol.controller;

import com.replayexchange.systemcontrol.client.YahooHistoryClient;
import com.replayexchange.systemcontrol.service.CsvImportService;
import com.replayexchange.systemcontrol.service.SimulationSetupService;
import com.replayexchange.systemcontrol.service.trading.SimulationScheduler;
import java.util.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/** Setup APIs operate independently of the matching engine until the explicit start action. */
@RestController
@RequestMapping("/api")
public class SetupController {
  private final SimulationSetupService setupService;
  private final CsvImportService csvMarketDataSource;
  private final YahooHistoryClient yahooMarketDataSource;
  private final SimulationScheduler simulationScheduler;

  /**
   * Inject setup dependencies.
   *
   * @param setupService loader
   * @param csvMarketDataSource uploads
   * @param yahooMarketDataSource HTTP source
   * @param simulationScheduler run owner
   */
  public SetupController(
      SimulationSetupService setupService,
      CsvImportService csvMarketDataSource,
      YahooHistoryClient yahooMarketDataSource,
      SimulationScheduler simulationScheduler) {
    this.setupService = setupService;
    this.csvMarketDataSource = csvMarketDataSource;
    this.yahooMarketDataSource = yahooMarketDataSource;
    this.simulationScheduler = simulationScheduler;
  }

  /**
   * Fetch only NSE cash-market holidays; cache successful responses for six hours.
   *
   * @return ISO dates from the CM section, excluding derivative calendars
   */
  @GetMapping("/setup/holidays")
  public Object holidays() {
    return holidayCalendar.dates();
  }

  private final com.replayexchange.systemcontrol.service.TradingHolidayCalendar holidayCalendar =
      new com.replayexchange.systemcontrol.service.TradingHolidayCalendar();

  /**
   * Check Python readiness.
   *
   * @return availability
   */
  @GetMapping("/setup/yahoo-status")
  public Map<String, Boolean> yahooStatus() {
    return Map.of("available", yahooMarketDataSource.isServiceHealthy());
  }

  /**
   * Search NSE CM listings whose master symbols contain EQ.
   *
   * @param q search text
   * @return matching companies
   */
  @GetMapping("/instruments/search")
  public Object search(@RequestParam(defaultValue = "") String q) {
    return setupService.search(q);
  }

  /**
   * Read preset values for the wizard.
   *
   * @return presets
   */
  @GetMapping("/setup/presets")
  public Object presets() {
    return setupService.presets();
  }

  /**
   * Parse an upload and return row errors.
   *
   * @param file CSV
   * @param intervalMinutes 1 or 5
   * @return parsed preview
   */
  @PostMapping("/setup/csv")
  public Object csv(
      @RequestParam MultipartFile file, @RequestParam(defaultValue = "5") int intervalMinutes) {
    return csvMarketDataSource.parse(file, intervalMinutes);
  }

  /**
   * Release a removed upload.
   *
   * @param id upload ID
   */
  @DeleteMapping("/setup/csv/{id}")
  public void remove(@PathVariable String id) {
    csvMarketDataSource.remove(id);
  }

  /**
   * Validate full-day previews or the selected slice.
   *
   * @param request setup selections
   * @return prepared preview and errors
   */
  @PostMapping("/setup/validate")
  public Object validate(@RequestBody SimulationSetupService.Request request) {
    return setupService.prepare(request);
  }

  /**
   * Prepare all data before asking the writer to start.
   *
   * @param request reviewed setup
   * @return lifecycle state
   */
  @PostMapping("/setup/start")
  public Object start(@RequestBody SimulationSetupService.Request request) {
    return simulationScheduler.start(setupService.prepare(request), request);
  }

  /**
   * Read current run state.
   *
   * @return status
   */
  @GetMapping("/run/status")
  public Object status() {
    return simulationScheduler.status();
  }

  /**
   * Restore active instrument metadata and targets without re-fetching source data.
   *
   * @return reviewed run configuration, or an empty object when idle
   */
  @GetMapping("/run/configuration")
  public Object configuration() {
    return simulationScheduler.runConfiguration();
  }

  /**
   * Return the only symbols allowed for manual and algorithmic trading in the active run.
   *
   * @return atomically captured instruments and simulation clock
   */
  @GetMapping("/run/trading-context")
  public Object tradingContext() {
    return simulationScheduler.tradingContext();
  }

  /**
   * Reset a completed run through the engine handshake.
   *
   * @return reset progress
   */
  @PostMapping("/setup/reset")
  public Object reset() {
    return simulationScheduler.reset();
  }
}
