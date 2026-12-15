package com.replayexchange.matchingengine.service.workflow.behavior;

import com.replayexchange.common.codec.OptionalOrderFields;
import com.replayexchange.matchingengine.service.workflow.BehaviorCategory;
import com.replayexchange.matchingengine.service.workflow.OrderLifecycleBehavior;
import com.replayexchange.matchingengine.service.workflow.OrderProcessingContext;
import com.replayexchange.matchingengine.service.workflow.ProcessingStage;
import org.springframework.stereotype.Component;

/** Match only the current best opposite level and rest any residual at its executed price. */
@Component
public final class MarketToLimitPricing implements OrderLifecycleBehavior {
  /**
   * Stable extension identity.
   *
   * @return YAML registration
   */
  public String id() {
    return "pricing_market_to_limit";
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
    if (stage == ProcessingStage.ROUTING) context.engine.marketToLimit(context);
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
