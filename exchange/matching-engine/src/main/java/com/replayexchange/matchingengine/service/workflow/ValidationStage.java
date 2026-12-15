package com.replayexchange.matchingengine.service.workflow;

/** Engine-owned validation gates; framing/dispatch remain in the future gateway. */
public enum ValidationStage {
  MARKET,
  MICROSTRUCTURE,
  ORDER_STATE
}
