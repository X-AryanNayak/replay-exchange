package com.replayexchange.matchingengine.service.workflow;

/** Ordered stages run for every admitted composition. */
public enum ProcessingStage {
  ADMISSION,
  ROUTING,
  PRE_MATCH,
  MATCH,
  RESIDUAL
}
