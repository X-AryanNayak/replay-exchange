package com.replayexchange.matchingengine.service.validation;

import com.replayexchange.common.codec.OptionalOrderFields;
import com.replayexchange.matchingengine.service.workflow.OrderProcessingContext;
import com.replayexchange.matchingengine.service.workflow.OrderValidator;
import com.replayexchange.matchingengine.service.workflow.ValidationStage;
import org.springframework.stereotype.Component;

/** Enforce fixed ladder bounds and current circuit limits before any book mutation. */
@Component
public final class PriceBandValidator implements OrderValidator {
  /**
   * Stable registration ID.
   *
   * @return YAML name
   */
  public String id() {
    return "price_band";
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
    // Administrative band bypass cannot bypass the fixed ladder's memory envelope.
    if (context.has(OptionalOrderFields.PRICE)
        && !context.book.own(context.side).contains(context.price)) return 3;
    if (com.replayexchange.common.codec.ExecutionInstructions.has(context.flags, 'c')) return 0;
    long lower = context.engine.instruments.getLowerBand(context.instrument),
        upper = context.engine.instruments.getUpperBand(context.instrument);
    if (context.has(OptionalOrderFields.PRICE)
        && (context.price < lower
            || context.price > upper
            || !context.book.own(context.side).contains(context.price))) return 3;
    if (context.has(OptionalOrderFields.STOP)
        && (context.stopPrice < lower || context.stopPrice > upper)) return 3;
    return 0;
  }
}
