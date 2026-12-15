package com.replayexchange.matchingengine.service.workflow;

/**
 * Stateless composition extension discovered through Spring at startup, with no runtime DI lookups.
 *
 * <p>Validation must be read-only and run before admission. Each run method handles only its owned
 * stages and delegates mutations to OrderMatchingService. Lifecycle callbacks receive a borrowed
 * context populated from the live order; they must not retain it. Implementations may cancel their
 * current order, but must not submit unrelated commands or recursively invoke the engine loop.
 *
 * <p>Register a stable id in order-profiles.yml and enable the supported combinations in
 * compat-matrix.yml. The compiler checks missing IDs and exclusive-slot conflicts at startup.
 */
public interface OrderLifecycleBehavior {
  /**
   * Registry identity.
   *
   * @return stable YAML identifier
   */
  String id();

  /**
   * Exclusive composition role.
   *
   * @return slot
   */
  BehaviorCategory slot();

  /**
   * Execute only the stages this behavior owns; set context.isDone to stop the composition.
   *
   * @param stage current pipeline stage
   * @param context reusable command context
   */
  void run(ProcessingStage stage, OrderProcessingContext context);

  /**
   * Validate workflow-specific fields before acknowledgement.
   *
   * @param context incoming command
   * @return reject code or zero
   */
  default int validate(OrderProcessingContext context) {
    return 0;
  }

  /**
   * Handle advancing simulated time or end-of-day.
   *
   * @param context live order
   */
  default void onClock(OrderProcessingContext context) {}

  /**
   * Handle exchange halt.
   *
   * @param context live order
   */
  default void onHalt(OrderProcessingContext context) {}

  /**
   * Handle owner disconnect.
   *
   * @param context live order
   */
  default void onDisconnect(OrderProcessingContext context) {}

  /**
   * React to a complete book update, such as peg repricing.
   *
   * @param context live order
   */
  default void onBookChange(OrderProcessingContext context) {}
}
