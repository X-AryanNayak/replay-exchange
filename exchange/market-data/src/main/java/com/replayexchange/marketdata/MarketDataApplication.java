package com.replayexchange.marketdata;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/** Starts the independent read model and browser streaming service. */
@SpringBootApplication
@EnableScheduling
public class MarketDataApplication {
  /**
   * Boot this service.
   *
   * @param args Spring overrides
   */
  public static void main(String[] args) {
    SpringApplication.run(MarketDataApplication.class, args);
  }
}
