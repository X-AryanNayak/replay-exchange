package com.replayexchange.marketdata.repository;

import com.replayexchange.common.model.ExecutionEvent;
import java.util.*;
import org.springframework.stereotype.Component;

/** Builds actual candles, counting two participant reports for a trade only once. */
@Component
public class CandleAggregator {
  private final Set<Long> tradeIds = new HashSet<>();
  private final Map<Integer, NavigableMap<Long, HistoricalCandle>> candlesByInstrument =
      new HashMap<>();
  private final Map<Integer, ExecutionEvent> lastTradeByInstrument = new HashMap<>();

  /** Clear candle and trade identity state on a coordinated reset. */
  public synchronized void reset() {
    tradeIds.clear();
    candlesByInstrument.clear();
    lastTradeByInstrument.clear();
  }

  /** Actual candle with integer paise prices and volume in units. */
  public record HistoricalCandle(
      long openTs, long o, long h, long l, long c, long v, long trades) {}

  /**
   * Add a unique trade, locate its closing-time bucket and update OHLC/volume. Boundary trades
   * belong to the candle closing at that timestamp, including anchor prints.
   *
   * @param event fill report
   * @param start run start
   * @param interval interval milliseconds
   * @return whether the projection changed
   */
  public synchronized boolean accept(ExecutionEvent event, long start, long interval) {
    if (event.lastQty() <= 0 || interval <= 0 || !tradeIds.add(event.tradeId())) return false;
    long open = start + Math.max(0, (event.simTimeMs() - start - 1) / interval) * interval;
    var candles =
        candlesByInstrument.computeIfAbsent(event.instrumentIdx(), ignored -> new TreeMap<>());
    var previous = candles.get(open);
    long price = event.lastPx();
    candles.put(
        open,
        previous == null
            ? new HistoricalCandle(open, price, price, price, price, event.lastQty(), 1)
            : new HistoricalCandle(
                open,
                previous.o(),
                Math.max(previous.h(), price),
                Math.min(previous.l(), price),
                price,
                Math.addExact(previous.v(), event.lastQty()),
                previous.trades() + 1));
    lastTradeByInstrument.put(event.instrumentIdx(), event);
    return true;
  }

  /**
   * Read a single-day series.
   *
   * @param instrument index
   * @return ascending candles
   */
  public synchronized List<HistoricalCandle> candles(int instrument) {
    return List.copyOf(candlesByInstrument.getOrDefault(instrument, new TreeMap<>()).values());
  }

  /**
   * Read actual last trade.
   *
   * @param instrument index
   * @return trade or null
   */
  public synchronized ExecutionEvent lastTrade(int instrument) {
    return lastTradeByInstrument.get(instrument);
  }
}
