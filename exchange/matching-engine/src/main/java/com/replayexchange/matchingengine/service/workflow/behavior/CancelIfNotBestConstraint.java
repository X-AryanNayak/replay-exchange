package com.replayexchange.matchingengine.service.workflow.behavior;

import com.replayexchange.matchingengine.service.workflow.BehaviorCategory;
import com.replayexchange.matchingengine.service.workflow.OrderLifecycleBehavior;
import com.replayexchange.matchingengine.service.workflow.OrderProcessingContext;
import com.replayexchange.matchingengine.service.workflow.ProcessingStage;
import org.springframework.stereotype.Component;

/** Cancel orders whose effective price falls behind the current best quote on their own side. */
@Component
public final class CancelIfNotBestConstraint implements OrderLifecycleBehavior {
  /**
   * Stable extension identity.
   *
   * @return YAML registration
   */
  public String id() {
    return "cancel_if_not_best";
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
    if (stage == ProcessingStage.PRE_MATCH) {
      var best = context.book.own(context.side).best();
      if (best != null
          && (context.side == '1'
              ? context.order.slot.effectivePrice < best.price
              : context.order.slot.effectivePrice > best.price))
        context.engine.cancelUnfilled(context);
    }
  }

  /**
   * Apply this workflow's lifecycle policy to a live order.
   *
   * @param context order and clock
   */
  public void onBookChange(OrderProcessingContext context) {
    run(ProcessingStage.PRE_MATCH, context);
  }
}
