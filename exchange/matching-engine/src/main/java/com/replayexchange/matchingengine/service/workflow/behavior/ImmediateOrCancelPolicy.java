package com.replayexchange.matchingengine.service.workflow.behavior;

import com.replayexchange.common.codec.OptionalOrderFields;
import com.replayexchange.matchingengine.service.workflow.BehaviorCategory;
import com.replayexchange.matchingengine.service.workflow.OrderLifecycleBehavior;
import com.replayexchange.matchingengine.service.workflow.OrderProcessingContext;
import com.replayexchange.matchingengine.service.workflow.ProcessingStage;
import org.springframework.stereotype.Component;

/** Immediate-or-cancel extension: use ordinary matching and cancel every unfilled residual. */
@Component
public final class ImmediateOrCancelPolicy implements OrderLifecycleBehavior {
  /**
   * Identify this implementation to the YAML compiler.
   *
   * @return registration ID
   */
  public String id() {
    return "tif_ioc";
  }

  /**
   * Occupy the one time-in-force slot.
   *
   * @return exclusive role
   */
  public BehaviorCategory slot() {
    return BehaviorCategory.TIME_IN_FORCE;
  }

  /**
   * Reject expiry tags before acknowledgement; IOC cannot persist to an expiry.
   *
   * @param context incoming command
   * @return canonical reason or zero
   */
  public int validate(OrderProcessingContext context) {
    return context.has(OptionalOrderFields.EXPIRY) ? 11 : 0;
  }

  /**
   * Leave routing and matching to the selected pricing/matcher behaviors. After the immediate
   * sweep, cancel any remaining quantity through the kernel so it never enters the resting book.
   *
   * @param stage current pipeline stage
   * @param context admitted order with updated accounting
   */
  public void run(ProcessingStage stage, OrderProcessingContext context) {
    if (stage == ProcessingStage.RESIDUAL) context.engine.cancelUnfilled(context);
  }
}
