package com.replayexchange.matchingengine.service.validation;

import com.replayexchange.matchingengine.service.workflow.OrderProcessingContext;
import com.replayexchange.matchingengine.service.workflow.OrderValidator;
import com.replayexchange.matchingengine.service.workflow.ValidationStage;
import org.springframework.stereotype.Component;

/**
 * Check known sessions, instrument availability, trading phase and permitted account identity
 * first.
 */
@Component
public final class InstrumentStatusValidator implements OrderValidator {
  /**
   * Stable registration ID.
   *
   * @return YAML name
   */
  public String id() {
    return "instrument_status";
  }

  /**
   * Owning gate.
   *
   * @return gate precedence
   */
  public ValidationStage gate() {
    return ValidationStage.MARKET;
  }

  /**
   * Validate only fields owned by this gate; later checks cannot mask earlier failures.
   *
   * @param context decoded command
   * @return canonical reason or zero
   */
  public int validate(OrderProcessingContext context) {
    if (context.version == 0) return 15;
    if (context.book == null) return 1;
    if (context.commandType == 4 || context.commandType == 6) return 0;
    if (!context.engine.isTrading()
        || context.engine.instruments.getStatus(context.instrument) != 1) return 2;
    return context.engine.configuration.accountAllowed(context.sessionId, context.accountId)
        ? 0
        : 15;
  }
}
