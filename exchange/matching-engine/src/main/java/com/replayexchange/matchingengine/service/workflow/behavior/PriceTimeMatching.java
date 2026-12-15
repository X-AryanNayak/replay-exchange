package com.replayexchange.matchingengine.service.workflow.behavior;

import com.replayexchange.matchingengine.service.workflow.BehaviorCategory;
import com.replayexchange.matchingengine.service.workflow.OrderLifecycleBehavior;
import com.replayexchange.matchingengine.service.workflow.OrderProcessingContext;
import com.replayexchange.matchingengine.service.workflow.ProcessingStage;
import org.springframework.stereotype.Component;

/**
 * Delegate the MATCH stage to the shared FIFO kernel unless an earlier constraint deferred
 * execution.
 */
@Component
public final class PriceTimeMatching implements OrderLifecycleBehavior {
  /**
   * Stable extension identity.
   *
   * @return YAML registration
   */
  public String id() {
    return "match_price_time";
  }

  /**
   * Declare the composition role.
   *
   * @return exclusive slot or shared constraint
   */
  public BehaviorCategory slot() {
    return BehaviorCategory.MATCHER;
  }

  /**
   * Apply only this behavior's stage; all book changes use the matching kernel's
   * invariant-preserving operations.
   *
   * @param stage ordered execution stage
   * @param context current command
   */
  public void run(ProcessingStage stage, OrderProcessingContext context) {
    if (stage == ProcessingStage.MATCH && !context.shouldSkipMatching)
      context.engine.match(context);
  }
}
