package com.replayexchange.trading.controller;

import com.replayexchange.trading.dto.TradingOrder;
import com.replayexchange.trading.service.TradingService;
import java.util.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/** Manual orders and algorithm schedules share one validated trading boundary. */
@RestController
@RequestMapping("/api/trading")
public class TradingController {
  private final TradingService service;

  /** Use the same trading service for manual orders and TWAP schedules. */
  public TradingController(TradingService service) {
    this.service = service;
  }

  /** Return the trading context, algorithm snapshots and order compatibility rules. */
  @GetMapping
  public Object status() {
    return Map.of(
        "context",
        service.context(),
        "algorithms",
        service.jobs(),
        "compatibility",
        service.compatibility());
  }

  /** Submit a manual order through the shared validation path. */
  @PostMapping("/orders")
  public Object submit(@RequestBody TradingOrder order) {
    return service.submit(order);
  }

  /** Schedule child orders against the simulation clock. */
  @PostMapping("/twap")
  public Object start(@RequestBody TradingService.TwapRequest request) {
    return service.start(request);
  }

  /** Stop future submissions for the specified TWAP job. */
  @PostMapping("/twap/{id}/stop")
  public void stop(@PathVariable String id) {
    service.stop(id);
  }

  /** Report validation and state failures as HTTP 400 responses. */
  @ExceptionHandler({IllegalArgumentException.class, IllegalStateException.class})
  public ResponseEntity<Map<String, String>> invalid(RuntimeException failure) {
    return ResponseEntity.badRequest().body(Map.of("message", failure.getMessage()));
  }
}
