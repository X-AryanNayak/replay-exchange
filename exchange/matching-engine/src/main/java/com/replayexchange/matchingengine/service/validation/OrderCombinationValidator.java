package com.replayexchange.matchingengine.service.validation;

import com.replayexchange.matchingengine.service.workflow.OrderProcessingContext;
import com.replayexchange.matchingengine.service.workflow.OrderValidator;
import com.replayexchange.matchingengine.service.workflow.ValidationStage;
import org.springframework.stereotype.Component;

/**
 * Reject disabled version, segment, type, TIF and modifier combinations using compiled
 * configuration.
 */
@Component
public final class OrderCombinationValidator implements OrderValidator {
  /**
   * Stable registration ID.
   *
   * @return YAML name
   */
  public String id() {
    return "compat_matrix";
  }

  /**
   * Owning gate.
   *
   * @return gate precedence
   */
  public ValidationStage gate() {
    return ValidationStage.MICROSTRUCTURE;
  }

  /**
   * Validate only fields owned by this gate; later checks cannot mask earlier failures.
   *
   * @param context decoded command
   * @return canonical reason or zero
   */
  public int validate(OrderProcessingContext context) {
    if (context.commandType != 1 && context.commandType != 3) return 0;
    int segment = context.engine.instruments.segment(context.instrument);
    return context.engine.configuration.allowed(
                context.version, segment, context.ordType, context.tif)
            && context.engine.configuration.modifiersAllowed(context, segment)
        ? 0
        : 11;
  }
}
