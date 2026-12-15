package com.replayexchange.ordergateway.controller;

import com.replayexchange.ordergateway.service.OrderGatewayService;
import java.util.Map;
import org.springframework.web.bind.annotation.*;

/** Read-only gateway connectivity, backlog and bounded raw-message evidence. */
@RestController
public class GatewayStatusController {
  private final OrderGatewayService gatewayService;

  /**
   * Use the running gateway rather than a separate optimistic health flag.
   *
   * @param gatewayService gateway service supplied for this operation
   */
  public GatewayStatusController(OrderGatewayService gatewayService) {
    this.gatewayService = gatewayService;
  }

  /**
   * Return actual session connection state and command backlog; never changes exchange state.
   *
   * @return the current connection and order-verification evidence
   */
  @GetMapping("/api/gateway/status")
  public Map<String, Object> status() {
    return gatewayService.status();
  }
}
