package com.replayexchange.systemcontrol.controller;

import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

/** Distinguishes invalid inputs from lifecycle conflicts without exposing Java stack traces. */
@RestControllerAdvice
public class ApiExceptionHandler {
  /**
   * Map bad domain input to a useful client response.
   *
   * @param error validation failure
   * @return 400
   */
  @ExceptionHandler(IllegalArgumentException.class)
  public ResponseEntity<ProblemDetail> invalid(IllegalArgumentException error) {
    return ResponseEntity.badRequest()
        .body(ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, error.getMessage()));
  }

  /**
   * Map unavailable runtime prerequisites.
   *
   * @param error state conflict
   * @return 409
   */
  @ExceptionHandler(IllegalStateException.class)
  public ResponseEntity<ProblemDetail> conflict(IllegalStateException error) {
    return ResponseEntity.status(409)
        .body(ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, error.getMessage()));
  }
}
