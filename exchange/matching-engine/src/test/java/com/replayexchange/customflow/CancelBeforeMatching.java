package com.replayexchange.customflow;

import com.replayexchange.matchingengine.service.workflow.BehaviorCategory;
import com.replayexchange.matchingengine.service.workflow.OrderLifecycleBehavior;
import com.replayexchange.matchingengine.service.workflow.OrderProcessingContext;
import com.replayexchange.matchingengine.service.workflow.ProcessingStage;
import org.springframework.stereotype.Component;

/** Test-only external plugin; this is not a production implementation of FIX GTX. */
@Component
public final class CancelBeforeMatching implements OrderLifecycleBehavior {
  /**
   * Verifies that id. A disagreement fails the automated check.
   *
   * @return id result
   */
  public String id() {
    return "tif_custom_test";
  }

  /**
   * Verifies that slot. A disagreement fails the automated check.
   *
   * @return slot result
   */
  public BehaviorCategory slot() {
    return BehaviorCategory.TIME_IN_FORCE;
  }

  /**
   * Verifies that run. A disagreement fails the automated check.
   *
   * @param stage stage supplied for this operation
   * @param context context supplied for this operation
   */
  public void run(ProcessingStage stage, OrderProcessingContext context) {
    if (stage == ProcessingStage.PRE_MATCH) context.engine.cancelUnfilled(context);
  }
}
