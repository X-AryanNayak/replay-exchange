package com.replayexchange.matchingengine.service.workflow.behavior;

import com.replayexchange.matchingengine.service.workflow.BehaviorCategory;
import com.replayexchange.matchingengine.service.workflow.OrderLifecycleBehavior;
import com.replayexchange.matchingengine.service.workflow.OrderProcessingContext;
import com.replayexchange.matchingengine.service.workflow.ProcessingStage;
import org.springframework.stereotype.Component;

/** Cancel an immediately marketable order before it can remove resting liquidity. */
@Component
public final class PostOnlyConstraint implements OrderLifecycleBehavior {
  /**
   * Stable extension identity.
   *
   * @return YAML registration
   */
  public String id() {
    return "post_only";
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
    if (stage == ProcessingStage.PRE_MATCH && context.engine.crosses(context))
      context.engine.cancelUnfilled(context);
  }
}
