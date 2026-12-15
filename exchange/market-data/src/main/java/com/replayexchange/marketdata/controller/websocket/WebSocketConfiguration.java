package com.replayexchange.marketdata.controller.websocket;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.*;

/** Registers plain JSON WebSocket endpoints for the two later frontends. */
@Configuration
@EnableWebSocket
public class WebSocketConfiguration implements WebSocketConfigurer {
  private final MarketWebSocketHandler marketWebSocketHandler;
  private final FixWebSocketHandler fixWebSocketHandler;
  private final String[] allowedOrigins;

  /**
   * Bind endpoint handlers and explicit local frontend origins.
   *
   * @param marketWebSocketHandler market
   * @param fixWebSocketHandler FIX
   * @param origins comma-separated origins
   */
  public WebSocketConfiguration(
      MarketWebSocketHandler marketWebSocketHandler,
      FixWebSocketHandler fixWebSocketHandler,
      @Value("${replay-exchange.allowed-origins}") String origins) {
    this.marketWebSocketHandler = marketWebSocketHandler;
    this.fixWebSocketHandler = fixWebSocketHandler;
    allowedOrigins = origins.split(",");
  }

  /**
   * Register both handlers.
   *
   * @param registry Spring endpoint registry
   */
  @Override
  public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
    registry.addHandler(marketWebSocketHandler, "/ws/market").setAllowedOrigins(allowedOrigins);
    registry.addHandler(fixWebSocketHandler, "/ws/fix").setAllowedOrigins(allowedOrigins);
  }
}
