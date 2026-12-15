package com.replayexchange.matchingengine.service.workflow.behavior;

import com.replayexchange.matchingengine.service.workflow.BehaviorCategory;
import com.replayexchange.matchingengine.service.workflow.OrderLifecycleBehavior;
import com.replayexchange.matchingengine.service.workflow.OrderProcessingContext;
import com.replayexchange.matchingengine.service.workflow.ProcessingStage;
import org.springframework.stereotype.Component;

/**
 * Require the complete remaining quantity before matching; retry resting orders when liquidity
 * changes.
 */
@Component
public final class AllOrNoneConstraint implements OrderLifecycleBehavior {
  /**
   * Wake a resting AON when accumulated opposite liquidity can satisfy the whole order.
   *
   * @param context live order
   */
  public void onBookChange(OrderProcessingContext context) {
    context.engine.activateIfFillable(context, context.order.leavesQty);
  }

  /**
   * Stable extension identity.
   *
   * @return YAML registration
   */
  public String id() {
    return "all_or_none";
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
        && context.engine.available(context) < context.order.leavesQty)
      context.shouldSkipMatching = true;
  }
}
