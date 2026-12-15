package com.replayexchange.matchingengine.service.workflow.behavior;

import com.replayexchange.common.codec.OptionalOrderFields;
import com.replayexchange.matchingengine.service.workflow.BehaviorCategory;
import com.replayexchange.matchingengine.service.workflow.OrderLifecycleBehavior;
import com.replayexchange.matchingengine.service.workflow.OrderProcessingContext;
import com.replayexchange.matchingengine.service.workflow.ProcessingStage;
import org.springframework.stereotype.Component;

/**
 * Validate an available reference before admission, then route and reprice through the kernel peg
 * operations.
 */
@Component
public final class PeggedPricing implements OrderLifecycleBehavior {
  /**
   * React to a complete quote/trade change through the kernel's repricing operation.
   *
   * @param context live pegged order
   */
  public void onBookChange(OrderProcessingContext context) {
    context.engine.repricePeg(context);
  }

  /**
   * Stable extension identity.
   *
   * @return YAML registration
   */
  public String id() {
    return "pricing_pegged";
  }

  /**
   * Declare the composition role.
   *
   * @return exclusive slot or shared constraint
   */
  public BehaviorCategory slot() {
    return BehaviorCategory.PRICING;
  }

  /**
   * Apply only this behavior's stage; all book changes use the matching kernel's
   * invariant-preserving operations.
   *
   * @param stage ordered execution stage
   * @param context current command
   */
  public void run(ProcessingStage stage, OrderProcessingContext context) {
    if (stage == ProcessingStage.ROUTING) context.engine.peg(context);
  }

  /**
   * Validate this workflow before admission.
   *
   * @param context command
   * @return canonical reason or zero
   */
  public int validate(OrderProcessingContext context) {
    if (context.has(OptionalOrderFields.STOP)
        || context.pegOffset == Long.MIN_VALUE
        || context.pegOffset % context.book.tickSize != 0) return 11;
    if (com.replayexchange.common.codec.ExecutionInstructions.has(context.flags, 'a'))
      return context.pegOffset != 0 && Math.abs(context.pegOffset) < context.book.lastPrice
          ? 0
          : 11;
    if (com.replayexchange.common.codec.ExecutionInstructions.has(context.flags, 'd')
        && !context.has(OptionalOrderFields.PRICE)) return 11;
    return context.engine.previewPegPrice(context) > 0 ? 0 : 11;
  }
}
