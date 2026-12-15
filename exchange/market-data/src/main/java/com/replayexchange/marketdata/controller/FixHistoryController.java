package com.replayexchange.marketdata.controller;

import com.replayexchange.marketdata.repository.OrderHistoryStore;
import com.replayexchange.marketdata.repository.SessionStatusStore;
import com.replayexchange.marketdata.service.EngineEventTailer;
import java.util.*;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

/** Read-only REST access to session state, order chains, executions and raw FIX messages. */
@RestController
@RequestMapping("/api/fix")
public class FixHistoryController {
  private final OrderHistoryStore orderHistoryStore;
  private final SessionStatusStore sessionStatusStore;
  private final EngineEventTailer engineEventTailer;

  /**
   * Bind projections and completeness status.
   *
   * @param orderHistoryStore orders
   * @param sessionStatusStore sessions
   * @param engineEventTailer stream
   */
  public FixHistoryController(
      OrderHistoryStore orderHistoryStore,
      SessionStatusStore sessionStatusStore,
      EngineEventTailer engineEventTailer) {
    this.orderHistoryStore = orderHistoryStore;
    this.sessionStatusStore = sessionStatusStore;
    this.engineEventTailer = engineEventTailer;
  }

  /**
   * List configured/live sessions.
   *
   * @return session rows
   */
  @GetMapping("/sessions")
  public Object sessions() {
    requireComplete();
    return sessionStatusStore.snapshot();
  }

  /**
   * List filtered current orders.
   *
   * @param sessionId owner
   * @param status single FIX status character
   * @param symbol symbol
   * @param side side
   * @param offset offset
   * @param limit size
   * @return page
   */
  @GetMapping("/sessions/{sessionId}/orders")
  public Object orders(
      @PathVariable int sessionId,
      @RequestParam(defaultValue = "") String status,
      @RequestParam(defaultValue = "") String symbol,
      @RequestParam(defaultValue = "") String side,
      @RequestParam(defaultValue = "0") int offset,
      @RequestParam(defaultValue = "100") int limit) {
    requireComplete();
    if (status.length() > 1) throw new IllegalArgumentException("Status must be a FIX character");
    return orderHistoryStore.orders(
        sessionId, status.isEmpty() ? null : (int) status.charAt(0), symbol, side, offset, limit);
  }

  /**
   * Read chronological order history.
   *
   * @param orderId engine ID
   * @return lifecycle
   */
  @GetMapping("/orders/{orderId}/events")
  public Object events(@PathVariable long orderId) {
    requireComplete();
    return orderHistoryStore.events(orderId);
  }

  /**
   * Search all sessions by exact ID.
   *
   * @param q client or engine ID
   * @return rows
   */
  @GetMapping("/search")
  public Object search(@RequestParam String q) {
    requireComplete();
    return orderHistoryStore.search(q);
  }

  /**
   * List execution reports.
   *
   * @param sessionId owner
   * @param offset offset
   * @param limit size
   * @return page
   */
  @GetMapping("/sessions/{sessionId}/executions")
  public Object executions(
      @PathVariable int sessionId,
      @RequestParam(defaultValue = "0") int offset,
      @RequestParam(defaultValue = "100") int limit) {
    requireComplete();
    return orderHistoryStore.executions(sessionId, false, offset, limit);
  }

  /**
   * List fill reports.
   *
   * @param sessionId owner
   * @param offset offset
   * @param limit size
   * @return page
   */
  @GetMapping("/sessions/{sessionId}/fills")
  public Object fills(
      @PathVariable int sessionId,
      @RequestParam(defaultValue = "0") int offset,
      @RequestParam(defaultValue = "100") int limit) {
    requireComplete();
    return orderHistoryStore.executions(sessionId, true, offset, limit);
  }

  /**
   * List raw session traffic.
   *
   * @param sessionId owner
   * @param offset offset
   * @param limit size
   * @return page
   */
  @GetMapping("/sessions/{sessionId}/messages")
  public Object messages(
      @PathVariable int sessionId,
      @RequestParam(defaultValue = "0") int offset,
      @RequestParam(defaultValue = "100") int limit) {
    requireComplete();
    return orderHistoryStore.messages(sessionId, offset, limit);
  }

  /**
   * Expose stream completeness separately from process liveness.
   *
   * @return status
   */
  @GetMapping("/status")
  public Object status() {
    return Map.of(
        "isComplete",
        engineEventTailer.failure() == null,
        "failure",
        Objects.toString(engineEventTailer.failure(), ""));
  }

  /** Prevent incomplete history from being represented as a successful query. */
  private void requireComplete() {
    if (engineEventTailer.failure() != null)
      throw new IllegalStateException(engineEventTailer.failure());
  }

  /**
   * Map invalid filters to 400.
   *
   * @param error invalid input
   * @return problem
   */
  @ExceptionHandler(IllegalArgumentException.class)
  public ResponseEntity<ProblemDetail> invalid(IllegalArgumentException error) {
    return ResponseEntity.badRequest()
        .body(ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, error.getMessage()));
  }

  /**
   * Map incomplete history to 503.
   *
   * @param error stream failure
   * @return problem
   */
  @ExceptionHandler(IllegalStateException.class)
  public ResponseEntity<ProblemDetail> incomplete(IllegalStateException error) {
    return ResponseEntity.status(503)
        .body(ProblemDetail.forStatusAndDetail(HttpStatus.SERVICE_UNAVAILABLE, error.getMessage()));
  }
}
