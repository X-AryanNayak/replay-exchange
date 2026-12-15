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

  public TradingController(TradingService service) {
    this.service = service;
  }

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

  @PostMapping("/orders")
  public Object submit(@RequestBody TradingOrder order) {
    return service.submit(order);
  }

  @PostMapping("/twap")
  public Object start(@RequestBody TradingService.TwapRequest request) {
    return service.start(request);
  }

  @PostMapping("/twap/{id}/stop")
  public void stop(@PathVariable String id) {
    service.stop(id);
  }

  @ExceptionHandler({IllegalArgumentException.class, IllegalStateException.class})
  public ResponseEntity<Map<String, String>> invalid(RuntimeException failure) {
    return ResponseEntity.badRequest().body(Map.of("message", failure.getMessage()));
  }
}
