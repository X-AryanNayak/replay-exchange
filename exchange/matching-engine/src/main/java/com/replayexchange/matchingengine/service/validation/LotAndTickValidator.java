package com.replayexchange.matchingengine.service.validation;

import com.replayexchange.common.codec.OptionalOrderFields;
import com.replayexchange.matchingengine.service.workflow.OrderProcessingContext;
import com.replayexchange.matchingengine.service.workflow.OrderValidator;
import com.replayexchange.matchingengine.service.workflow.ValidationStage;
import org.springframework.stereotype.Component;

/** Check positive bounded quantity, lot/tick alignment and optional quantity-field semantics. */
@Component
public final class LotAndTickValidator implements OrderValidator {
  /**
   * Stable registration ID.
   *
   * @return YAML name
   */
  public String id() {
    return "lot_and_tick";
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
    long lot = context.book.lotSize, tick = context.book.tickSize;
    if (context.side != '1' && context.side != '2') return 11;
    if (context.quantity <= 0 || context.quantity % lot != 0) return 13;
    if (context.quantity > 1_000_000_000L) return 3;
    if (context.has(OptionalOrderFields.PRICE) && (context.price <= 0 || context.price % tick != 0))
      return 3;
    if (context.has(OptionalOrderFields.STOP)
        && (context.stopPrice <= 0 || context.stopPrice % tick != 0)) return 3;
    if (context.has(OptionalOrderFields.MAX_FLOOR)
        && (context.maxFloor <= 0
            || context.maxFloor > context.quantity
            || context.maxFloor % lot != 0
            || context.maxFloor < (context.quantity + 9) / 10)) return 13;
    if (context.has(OptionalOrderFields.MIN_QTY)
        && (context.minQty <= 0 || context.minQty > context.quantity || context.minQty % lot != 0))
      return 13;
    return 0;
  }
}
