package com.replayexchange.trading.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.replayexchange.trading.dto.VerificationRequest;
import com.replayexchange.trading.service.OrderVerificationService;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/** Local workbench endpoints; inspection is read-only, submission is an explicit trading action. */
@RestController
@RequestMapping("/api/verification")
public class OrderVerificationController {
  private final OrderVerificationService verificationService;

  /**
   * Inject the single owner of client connections and evidence records.
   *
   * @param verificationService verification service supplied for this operation
   */
  public OrderVerificationController(OrderVerificationService verificationService) {
    this.verificationService = verificationService;
  }

  /**
   * Return connection readiness, reconciliation counts and every retained order trace.
   *
   * @return the current connection and order-verification evidence
   */
  @GetMapping
  public JsonNode status() {
    return verificationService.status();
  }

  /**
   * Send one constructed order with caller-declared expected reports and exchange location.
   *
   * @param request request supplied for this operation
   * @return submit result
   */
  @PostMapping("/orders")
  public Map<String, Object> submit(@RequestBody VerificationRequest request) {
    return verificationService.submit(request);
  }

  /**
   * Reject incomplete or contradictory workbench requests without sending a FIX message.
   *
   * @param failure failure supplied for this operation
   * @return invalid result
   */
  @ExceptionHandler({IllegalArgumentException.class, IllegalStateException.class})
  public ResponseEntity<Map<String, String>> invalid(RuntimeException failure) {
    return ResponseEntity.badRequest().body(Map.of("message", failure.getMessage()));
  }
}
