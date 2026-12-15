package com.replayexchange.systemcontrol.controller;

import com.replayexchange.common.enums.MarketEventKind;
import com.replayexchange.systemcontrol.service.trading.SimulationScheduler;
import org.springframework.web.bind.annotation.*;

/** Commands are serialized onto the scheduler; controller threads never write SPSC buffers. */
@RestController
@RequestMapping("/api/control")
public class ControlController {
  private final SimulationScheduler simulationScheduler;

  /**
   * Inject run owner.
   *
   * @param simulationScheduler writer
   */
  public ControlController(SimulationScheduler simulationScheduler) {
    this.simulationScheduler = simulationScheduler;
  }

  /**
   * Freeze simulated time and halt matching.
   *
   * @return status
   */
  @PostMapping("/freeze")
  public Object freeze() {
    return simulationScheduler.freeze(true);
  }

  /**
   * Resume from the frozen timestamp.
   *
   * @return status
   */
  @PostMapping("/unfreeze")
  public Object unfreeze() {
    return simulationScheduler.freeze(false);
  }

  /** Event request from the selected instrument panel. */
  public record EventRequest(String symbol, MarketEventKind kind) {}

  /**
   * Install one market event.
   *
   * @param request symbol and shape
   * @return status
   */
  @PostMapping("/event")
  public Object event(@RequestBody EventRequest request) {
    if (request.kind() == null) throw new IllegalArgumentException("Event kind required");
    return simulationScheduler.event(request.symbol(), request.kind());
  }

  /**
   * Advance the test-mode clock.
   *
   * @param ticks 100ms steps
   * @return status
   */
  @PostMapping("/step")
  public Object step(@RequestParam(defaultValue = "1") int ticks) {
    return simulationScheduler.step(ticks);
  }
}
