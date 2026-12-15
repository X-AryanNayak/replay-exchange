package com.replayexchange.systemcontrol;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Starts the setup/control service; no matching or FIX acceptor is embedded. */
@SpringBootApplication
public class SystemControlApplication {
  /**
   * Boot the service.
   *
   * @param args Spring configuration overrides
   */
  public static void main(String[] args) {
    SpringApplication.run(SystemControlApplication.class, args);
  }
}
