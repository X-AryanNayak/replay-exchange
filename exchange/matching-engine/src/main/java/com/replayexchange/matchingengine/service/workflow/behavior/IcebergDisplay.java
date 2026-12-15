package com.replayexchange.matchingengine.service.workflow.behavior;

import com.replayexchange.matchingengine.service.workflow.BehaviorCategory;
import com.replayexchange.matchingengine.service.workflow.OrderLifecycleBehavior;
import com.replayexchange.matchingengine.service.workflow.OrderProcessingContext;
import com.replayexchange.matchingengine.service.workflow.ProcessingStage;
import org.springframework.stereotype.Component;

/**
 * Declares the optional disclosed-quantity role in a compiled composition.
 *
 * <p>The kernel applies MaxFloor when resting and replenishing every slice, because visible depth
 * and intrusive FIFO links must change atomically. This marker makes that capability explicit in
 * YAML; lot/segment/TIF validators reject invalid disclosure before admission.
 */
@Component
public final class IcebergDisplay implements OrderLifecycleBehavior {
  /**
   * Stable extension identity.
   *
   * @return YAML registration
   */
  public String id() {
    return "iceberg";
  }

  /**
   * Declare the composition role.
   *
   * @return exclusive slot or shared constraint
   */
  public BehaviorCategory slot() {
    return BehaviorCategory.DISPLAY;
  }

  /**
   * Declare display support; the kernel performs slice accounting during rest and replenishment.
   *
   * @param stage ordered execution stage
   * @param context current command
   */
  public void run(ProcessingStage stage, OrderProcessingContext context) {}
}
