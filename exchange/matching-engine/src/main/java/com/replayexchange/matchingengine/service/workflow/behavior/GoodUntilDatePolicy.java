package com.replayexchange.matchingengine.service.workflow.behavior;

import com.replayexchange.common.codec.OptionalOrderFields;
import com.replayexchange.matchingengine.service.workflow.BehaviorCategory;
import com.replayexchange.matchingengine.service.workflow.OrderLifecycleBehavior;
import com.replayexchange.matchingengine.service.workflow.OrderProcessingContext;
import com.replayexchange.matchingengine.service.workflow.ProcessingStage;
import org.springframework.stereotype.Component;

/** Require a future expiry, rest eligible residuals and expire before matching at the deadline. */
@Component
public final class GoodUntilDatePolicy implements OrderLifecycleBehavior {
  /**
   * Stable extension identity.
   *
   * @return YAML registration
   */
  public String id() {
    return "tif_gtd";
  }

  /**
   * Declare the composition role.
   *
   * @return exclusive slot or shared constraint
   */
  public BehaviorCategory slot() {
    return BehaviorCategory.TIME_IN_FORCE;
  }

  /**
   * Apply only this behavior's stage; all book changes use the matching kernel's
   * invariant-preserving operations.
   *
   * @param stage ordered execution stage
   * @param context current command
   */
  public void run(ProcessingStage stage, OrderProcessingContext context) {
    if (stage == ProcessingStage.RESIDUAL) context.engine.rest(context);
  }

  /**
   * Validate this workflow before admission.
   *
   * @param context command
   * @return canonical reason or zero
   */
  public int validate(OrderProcessingContext context) {
    return context.has(OptionalOrderFields.EXPIRY)
            && context.expiry > context.engine.clock.simTimeMs()
        ? 0
        : 4;
  }

  /**
   * Apply this workflow's lifecycle policy to a live order.
   *
   * @param context order and clock
   */
  public void onClock(OrderProcessingContext context) {
    if (context.order.expiry <= context.engine.clock.simTimeMs())
      context.engine.cancelOrder(context.order, 'C');
  }
}
