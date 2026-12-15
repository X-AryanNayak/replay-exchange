package com.replayexchange.matchingengine.service.workflow;

/** Exclusive roles prevent conflicting behaviors; multiple independent constraints may coexist. */
public enum BehaviorCategory {
  HANDLER,
  PRICING,
  TIME_IN_FORCE,
  MATCHER,
  DISPLAY,
  CONSTRAINT
}
