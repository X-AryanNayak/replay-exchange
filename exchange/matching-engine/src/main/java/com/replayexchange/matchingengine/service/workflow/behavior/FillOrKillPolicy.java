package com.replayexchange.matchingengine.service.workflow.behavior;

import com.replayexchange.common.codec.OptionalOrderFields;
import com.replayexchange.matchingengine.service.workflow.BehaviorCategory;
import com.replayexchange.matchingengine.service.workflow.OrderLifecycleBehavior;
import com.replayexchange.matchingengine.service.workflow.OrderProcessingContext;
import com.replayexchange.matchingengine.service.workflow.ProcessingStage;
import org.springframework.stereotype.Component;

/** Fill-or-kill extension: preflight executable liquidity before any book mutation. */
@Component
public final class FillOrKillPolicy implements OrderLifecycleBehavior {
  /**
   * YAML registration identifier.
   *
   * @return stable ID
   */
  public String id() {
    return "tif_fok";
  }

  /**
   * Claim one time-in-force role.
   *
   * @return exclusive slot
   */
  public BehaviorCategory slot() {
    return BehaviorCategory.TIME_IN_FORCE;
  }

  /**
   * Reject expiry fields because FOK completes immediately.
   *
   * @param context command
   * @return canonical reason or zero
   */
  public int validate(OrderProcessingContext context) {
    return context.has(OptionalOrderFields.EXPIRY) ? 11 : 0;
  }

  /**
   * Step 1: Count executable liquidity using the kernel's price, STP and resting-size predicates.
   * Step 2: Cancel without touching resting orders if the entire quantity cannot execute. Step 3:
   * Let the unchanged matcher fill a successful preflight atomically on its sole thread.
   *
   * @param stage current stage
   * @param context admitted order
   * @throws IllegalStateException preflight and matching disagree about executable quantity
   */
  public void run(ProcessingStage stage, OrderProcessingContext context) {
    if (stage == ProcessingStage.PRE_MATCH
        && context.engine.available(context) < context.order.leavesQty)
      context.engine.cancelUnfilled(context);
    if (stage == ProcessingStage.RESIDUAL && context.order.leavesQty != 0)
      throw new IllegalStateException("FOK preflight and matching diverged");
  }
}
