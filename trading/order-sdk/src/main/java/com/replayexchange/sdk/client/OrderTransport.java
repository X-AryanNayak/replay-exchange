package com.replayexchange.sdk.client;

import com.replayexchange.sdk.execution.OrderRequest;

/** Submission port shared by live FIX clients and deterministic backtesting adapters. */
@FunctionalInterface
public interface OrderTransport {
  /**
   * Submit once; throw if transport cannot accept the order instead of pretending it was sent.
   *
   * @param request request supplied for this operation
   */
  void send(OrderRequest request) throws Exception;
}
