package com.replayexchange.matchingengine.service.workflow.behavior;

import com.replayexchange.common.codec.OptionalOrderFields;
import com.replayexchange.matchingengine.service.workflow.BehaviorCategory;
import com.replayexchange.matchingengine.service.workflow.OrderLifecycleBehavior;
import com.replayexchange.matchingengine.service.workflow.OrderProcessingContext;
import com.replayexchange.matchingengine.service.workflow.ProcessingStage;
import org.springframework.stereotype.Component;

/**
 * Park a directionally valid stop-limit and route its fixed limit after an actual triggering print.
 */
@Component
public final class StopLimitPricing implements OrderLifecycleBehavior {
  /**
   * Stable extension identity.
   *
   * @return YAML registration
   */
  public String id() {
    return "pricing_stop_limit";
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
    if (stage == ProcessingStage.ROUTING) context.engine.stop(context, true, false);
  }

  /**
   * Validate this workflow before admission.
   *
   * @param context command
   * @return canonical reason or zero
   */
  public int validate(OrderProcessingContext context) {
    if (context.commandType == 3 && context.target != null && context.target.isTriggered)
      return context.has(OptionalOrderFields.PRICE) ? 0 : 11;
    return context.has(OptionalOrderFields.PRICE)
            && context.has(OptionalOrderFields.STOP)
            && (context.side == '1'
                ? context.stopPrice > context.book.lastPrice && context.price >= context.stopPrice
                : context.stopPrice < context.book.lastPrice && context.price <= context.stopPrice)
        ? 0
        : 11;
  }
}
