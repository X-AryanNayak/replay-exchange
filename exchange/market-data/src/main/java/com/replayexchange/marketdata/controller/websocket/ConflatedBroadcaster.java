package com.replayexchange.marketdata.controller.websocket;

import com.replayexchange.marketdata.service.EngineEventTailer;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** Wall-clock cadence keeps market numbers readable while simulated time can be frozen. */
@Component
public class ConflatedBroadcaster {
  private final EngineEventTailer engineEventTailer;
  private final MarketWebSocketHandler marketWebSocketHandler;
  private final FixWebSocketHandler fixWebSocketHandler;

  /**
   * Bind projections and transports.
   *
   * @param engineEventTailer changes
   * @param marketWebSocketHandler market
   * @param fixWebSocketHandler FIX
   */
  public ConflatedBroadcaster(
      EngineEventTailer engineEventTailer,
      MarketWebSocketHandler marketWebSocketHandler,
      FixWebSocketHandler fixWebSocketHandler) {
    this.engineEventTailer = engineEventTailer;
    this.marketWebSocketHandler = marketWebSocketHandler;
    this.fixWebSocketHandler = fixWebSocketHandler;
  }

  /** Publish dirty market snapshots and ordered FIX deltas every 250ms. */
  @Scheduled(fixedRate = 250)
  public void flushMarketData() {
    if (engineEventTailer.failure() == null)
      for (int index : engineEventTailer.drainDirty())
        marketWebSocketHandler.broadcastInstrument(index);
    fixWebSocketHandler.broadcast(engineEventTailer.drainDeltas());
    for (var event : engineEventTailer.drainMarketEvents())
      marketWebSocketHandler.broadcastEvent(event);
  }

  /** Publish clock synchronization even when no instruments are dirty. */
  @Scheduled(fixedRate = 1000)
  public void broadcastClock() {
    marketWebSocketHandler.broadcastClock();
  }
}
