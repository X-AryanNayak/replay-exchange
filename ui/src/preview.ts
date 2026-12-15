import { useWorkspace } from "./shared/store/store";
import type { Instrument, Series, Quote } from "./types";
/** Explicit sample-data sandbox for visual review. Never called as a fallback for a failed API. */
export function loadDesignPreview() {
  const start = Date.parse("2026-11-30T09:15:00+05:30"),
    interval = 300000;
  const symbols = [
    ["RELIANCE", 1458.5],
    ["TCS", 4012.8],
    ["INFY", 1842.3],
    ["HDFCBANK", 1764.6],
    ["ICICIBANK", 1326.2],
    ["NIFTY_FUT_20261231", 24310],
  ] as const;
  const quotes: Record<string, Quote> = {};
  const instruments: Series[] = symbols.map(([symbol, base], symbolIndex) => {
    const instrument: Instrument = {
      symbol,
      segment: symbol.includes("FUT") ? "FUT" : "CASH",
      underlying: symbol.split("_")[0],
      expiry: symbol.includes("FUT") ? 20261231 : 0,
      strike: 0,
      putCall: null,
      lotSize: symbol.includes("FUT") ? 25 : 1,
      tickSize: 5,
      bandPercent: 5,
      prevClose: Math.round(base * 100),
      circuitPercent: 5,
      rallyPercent: 10,
    };
    let last = base;
    const candles = Array.from({ length: 46 }, (_, index) => {
      const open = last;
      last =
        base *
        (1 +
          index * 0.00019 +
          Math.sin(index * 0.67 + symbolIndex) * 0.002 +
          Math.cos(index * 1.9) * 0.0007);
      return {
        ts: start + index * interval,
        o: open,
        h: Math.max(open, last) + base * 0.0008,
        l: Math.min(open, last) - base * 0.0007,
        c: last,
        v: Math.round(1000 + Math.abs(Math.sin(index * 1.7)) * 6200),
      };
    });
    const price = Math.round(last * 20) / 20;
    quotes[symbol] = {
      price,
      quantity: 125,
      candles,
      bids: Array.from({ length: 10 }, (_, index) => [
        +(price - 0.05 - index * 0.05).toFixed(2),
        Math.round((400 + Math.abs(Math.sin(index + 2)) * 3200) / 25) * 25,
        index + 3,
      ]),
      asks: Array.from({ length: 10 }, (_, index) => [
        +(price + 0.05 + index * 0.05).toFixed(2),
        Math.round((350 + Math.abs(Math.cos(index + 1)) * 2800) / 25) * 25,
        index + 2,
      ]),
    };
    return {
      instrument,
      initialReference: Math.round(base * 100),
      candles: candles.map((candle) => ({
        ...candle,
        o: Math.round(candle.o * 100),
        h: Math.round(candle.h * 100),
        l: Math.round(candle.l * 100),
        c: Math.round(candle.c * 100),
      })),
    };
  });
  const now = start + 46 * interval;
  const end = start + 75 * interval;
  useWorkspace.getState().set({
    replay: { instruments, start, end, intervalMs: interval, seed: 42 },
    quotes,
    selectedSymbol: "RELIANCE",
    subscribedSymbols: symbols.map(([symbol]) => symbol),
    connection: "connected",
    fixConnection: "connected",
    clock: {
      simTime: now,
      receivedAt: performance.now(),
      isFrozen: true,
      windowStart: start,
      windowEnd: end,
    },
    sessions: [1, 2].map((id) => ({
      id,
      configuration: {
        name: "ALGO" + id,
        "sender-comp-id": "ALGO" + id,
        "target-comp-id": "REPLAY_EXCHANGE",
        "fix-version": id === 1 ? "4.4" : "4.2",
        "heartbeat-s": 30,
      },
      telemetry: { state: "DISCONNECTED" },
      counters: { total: 0, open: 0, filled: 0, cancelled: 0, rejected: 0 },
    })),
    status: {
      state: "RUNNING",
      engineReady: true,
      clock: {
        simTime: now,
        isFrozen: false,
        phase: 1,
        windowStart: start,
        windowEnd: end,
        intervalMs: interval,
      },
      failure: null,
      finalExport: null,
      exportFailure: null,
      events: [],
      statistics: {
        trades: 2846,
        clientOrders: 0,
        anchorHits: 276,
        anchorMisses: 0,
      },
      notices: [
        {
          kind: "ANCHOR_HIT",
          simTimeMs: now - 60000,
          detail: "RELIANCE reached its checkpoint target.",
        },
        {
          kind: "MARKET_READY",
          simTimeMs: start,
          detail: "All six instruments initialized.",
        },
      ],
    },
  });
}
