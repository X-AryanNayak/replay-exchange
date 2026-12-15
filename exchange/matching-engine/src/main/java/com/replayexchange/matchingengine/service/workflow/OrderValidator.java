package com.replayexchange.matchingengine.service.workflow;

/** Stateless startup-discovered validation extension. */
public interface OrderValidator {
  /**
   * Registry identity.
   *
   * @return stable YAML identifier
   */
  String id();

  /**
   * Validation precedence.
   *
   * @return owning gate
   */
  ValidationStage gate();

  /**
   * Return a canonical rejection reason without mutating books.
   *
   * @param context reusable command context
   * @return zero for valid, otherwise reject code
   */
  int validate(OrderProcessingContext context);
}
