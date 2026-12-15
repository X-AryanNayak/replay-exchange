package com.replayexchange.matchingengine.service.workflow.behavior;

import com.replayexchange.common.codec.OptionalOrderFields;
import com.replayexchange.matchingengine.service.workflow.BehaviorCategory;
import com.replayexchange.matchingengine.service.workflow.OrderLifecycleBehavior;
import com.replayexchange.matchingengine.service.workflow.OrderProcessingContext;
import com.replayexchange.matchingengine.service.workflow.ProcessingStage;
import org.springframework.stereotype.Component;

/**
 * Reject explicit price/stop fields and sweep within current price-band protection; residuals
 * cancel.
 */
@Component
public final class MarketPricing implements OrderLifecycleBehavior {
  /**
   * Stable extension identity.
   *
   * @return YAML registration
   */
  public String id() {
    return "pricing_market";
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
    if (stage == ProcessingStage.ROUTING) context.engine.market(context);
  }

  /**
   * Validate this workflow before admission.
   *
   * @param context command
   * @return canonical reason or zero
   */
  public int validate(OrderProcessingContext context) {
    return !context.has(OptionalOrderFields.PRICE) && !context.has(OptionalOrderFields.STOP)
        ? 0
        : 11;
  }
}
