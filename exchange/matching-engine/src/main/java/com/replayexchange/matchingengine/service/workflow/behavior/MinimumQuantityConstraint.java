package com.replayexchange.matchingengine.service.workflow.behavior;

import com.replayexchange.matchingengine.service.workflow.BehaviorCategory;
import com.replayexchange.matchingengine.service.workflow.OrderLifecycleBehavior;
import com.replayexchange.matchingengine.service.workflow.OrderProcessingContext;
import com.replayexchange.matchingengine.service.workflow.ProcessingStage;
import org.springframework.stereotype.Component;

/**
 * Require the aggregate minimum entry quantity before matching, allowing smaller final remainders.
 */
@Component
public final class MinimumQuantityConstraint implements OrderLifecycleBehavior {
  /**
   * Retry a resting minimum-quantity order after the opposite book changes.
   *
   * @param context live order
   */
  public void onBookChange(OrderProcessingContext context) {
    context.engine.activateIfFillable(
        context, Math.min(context.order.minQty, context.order.leavesQty));
  }

  /**
   * Stable extension identity.
   *
   * @return YAML registration
   */
  public String id() {
    return "minimum_quantity";
  }

  /**
   * Declare the composition role.
   *
   * @return exclusive slot or shared constraint
   */
  public BehaviorCategory slot() {
    return BehaviorCategory.CONSTRAINT;
  }

  /**
   * Apply only this behavior's stage; all book changes use the matching kernel's
   * invariant-preserving operations.
   *
   * @param stage ordered execution stage
   * @param context current command
   */
  public void run(ProcessingStage stage, OrderProcessingContext context) {
    if (stage == ProcessingStage.PRE_MATCH
        && context.engine.available(context)
            < Math.min(context.order.minQty, context.order.leavesQty))
      context.shouldSkipMatching = true;
  }
}
