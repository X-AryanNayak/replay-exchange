package com.replayexchange.trading;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Local order workbench: sends real FIX orders and reconciles reports with exchange-owned evidence.
 */
@SpringBootApplication
public class TradingApplication {
  /**
   * Start the local HTTP workbench and its configured FIX clients.
   *
   * @param arguments arguments supplied for this operation
   */
  public static void main(String[] arguments) {
    SpringApplication.run(TradingApplication.class, arguments);
  }
}
