package com.replayexchange.ordergateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Starts the local FIX entry point and its read-only operational API. */
@SpringBootApplication
public class OrderGatewayApplication {
  /**
   * Start configured FIX sessions after the shared-memory generation is ready.
   *
   * @param arguments arguments supplied for this operation
   */
  public static void main(String[] arguments) {
    SpringApplication.run(OrderGatewayApplication.class, arguments);
  }
}
