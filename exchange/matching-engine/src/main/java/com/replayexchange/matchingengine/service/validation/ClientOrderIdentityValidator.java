package com.replayexchange.matchingengine.service.validation;

import com.replayexchange.matchingengine.service.workflow.OrderProcessingContext;
import com.replayexchange.matchingengine.service.workflow.OrderValidator;
import com.replayexchange.matchingengine.service.workflow.ValidationStage;
import org.springframework.stereotype.Component;

/**
 * Enforce session-scoped identity uniqueness, latest replacement chains and immutable target
 * fields.
 */
@Component
public final class ClientOrderIdentityValidator implements OrderValidator {
  /**
   * Stable registration ID.
   *
   * @return YAML name
   */
  public String id() {
    return "cl_ord_id";
  }

  /**
   * Owning gate.
   *
   * @return gate precedence
   */
  public ValidationStage gate() {
    return ValidationStage.ORDER_STATE;
  }

  /**
   * Validate only fields owned by this gate; later checks cannot mask earlier failures.
   *
   * @param context decoded command
   * @return canonical reason or zero
   */
  public int validate(OrderProcessingContext context) {
    if (context.commandType == 4 || context.commandType == 6) return 0;
    if (context.clOrdId == 0) return 11;
    if (context.engine.ledger.contains(context.sessionId, context.clOrdId)) return 6;
    if (context.commandType == 1) return 0;
    var target = context.target;
    if (target == null || target.clOrdId != context.origClOrdId) return 5;
    if (target.slot == null || target.leavesQty == 0) return 4;
    if (target.instrument != context.instrument
        || target.side != context.side
        || target.accountId != context.accountId) return 11;
    if (context.commandType == 2) return 0;
    if (target.ordType != context.ordType
        || context.quantity < target.cumQty
        || context.tif == '3'
        || context.tif == '4'
        || (target.isTriggered && target.stopPrice != context.stopPrice)) return 11;
    if (target.quantity == context.quantity
        && target.price == context.price
        && target.stopPrice == context.stopPrice
        && target.maxFloor == context.maxFloor
        && target.minQty == context.minQty
        && target.tif == context.tif
        && target.expiry == context.expiry
        && target.flags == context.flags
        && target.pegOffset == context.pegOffset) return 11;
    return 0;
  }
}
