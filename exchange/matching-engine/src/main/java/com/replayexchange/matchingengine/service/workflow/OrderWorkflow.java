package com.replayexchange.matchingengine.service.workflow;

/** Immutable array plan created at startup; flag/field predicates are primitive mask checks. */
public record OrderWorkflow(OrderValidator[] validators, Selection[] selections) {
  /** One precompiled behavior predicate; zero masks mean unconditional. */
  public record Selection(OrderLifecycleBehavior behavior, long flagMask, long presenceMask) {
    /**
     * Decide whether this optional behavior applies.
     *
     * @param context command
     * @return selected
     */
    public boolean applies(OrderProcessingContext context) {
      return (flagMask == 0 || (context.flags & flagMask) != 0)
          && (presenceMask == 0 || context.has(presenceMask));
    }
  }

  /**
   * Validate in gate order, then run stages until a terminal decision.
   *
   * @param context reusable command
   * @return canonical rejection or zero
   */
  public int execute(OrderProcessingContext context) {
    for (OrderValidator validator : validators)
      if (validator.gate() != ValidationStage.ORDER_STATE) {
        int reason = validator.validate(context);
        if (context.engine.inspection != null)
          context.engine.inspection.step(
              context, "VALIDATION", validator.getClass().getSimpleName(), reason);
        if (reason != 0) return reason;
      }
    for (Selection selection : selections)
      if (selection.applies(context)) {
        int reason = selection.behavior().validate(context);
        if (context.engine.inspection != null)
          context.engine.inspection.step(
              context,
              "BEHAVIOR_VALIDATION",
              selection.behavior().getClass().getSimpleName(),
              reason);
        if (reason != 0) return reason;
      }
    for (OrderValidator validator : validators)
      if (validator.gate() == ValidationStage.ORDER_STATE) {
        int reason = validator.validate(context);
        if (context.engine.inspection != null)
          context.engine.inspection.step(
              context, "VALIDATION", validator.getClass().getSimpleName(), reason);
        if (reason != 0) return reason;
      }
    for (ProcessingStage stage : STAGES)
      for (Selection selection : selections)
        if (!context.isDone && selection.applies(context)) {
          selection.behavior().run(stage, context);
          if (context.engine.inspection != null)
            context.engine.inspection.step(
                context,
                stage.name(),
                selection.behavior().getClass().getSimpleName(),
                context.rejectCode);
        }
    return context.rejectCode;
  }

  /**
   * Continue a triggered order without revalidating its identity or sending another New
   * acknowledgement.
   *
   * @param context existing triggered order
   */
  public void resume(OrderProcessingContext context) {
    for (ProcessingStage stage : STAGES)
      if (stage != ProcessingStage.ADMISSION)
        for (Selection selection : selections)
          if (!context.isDone && selection.applies(context))
            selection.behavior().run(stage, context);
  }

  private static final ProcessingStage[] STAGES = ProcessingStage.values();
}
