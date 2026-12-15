import { beforeEach, describe, it, expect } from "vitest";
import { useWorkspace } from "./store";
beforeEach(() => useWorkspace.getState().clear());
describe("Market projection", () => {
  it("upserts repeated candles without inventing trade prices", () => {
    const store = useWorkspace.getState();
    store.ingest({
      t: "candle",
      sym: "TCS",
      open_ts: 1000,
      o: 100,
      h: 102,
      l: 99,
      c: 101,
      v: 10,
    });
    store.ingest({
      t: "candle",
      sym: "TCS",
      open_ts: 1000,
      o: 100,
      h: 103,
      l: 99,
      c: 102,
      v: 20,
    });
    expect(useWorkspace.getState().quotes.TCS.candles).toHaveLength(1);
    expect(useWorkspace.getState().quotes.TCS.price).toBeUndefined();
    expect(useWorkspace.getState().quotes.TCS.candles[0].v).toBe(20);
  });
  it("applies snapshots and preserves unrelated instrument references", () => {
    useWorkspace
      .getState()
      .ingest({ t: "trade", sym: "INFY", px: 1500, qty: 2 });
    const old = useWorkspace.getState().quotes.INFY;
    useWorkspace.getState().ingest({
      t: "snapshot",
      sym: "TCS",
      messages: [
        { t: "depth", sym: "TCS", bids: [[100, 10, 1]], asks: [[101, 20, 2]] },
        { t: "trade", sym: "TCS", px: 100.5, qty: 5 },
      ],
    });
    expect(useWorkspace.getState().quotes.TCS.price).toBe(100.5);
    expect(useWorkspace.getState().quotes.INFY).toBe(old);
  });
  it("clears all run-specific quote and subscription state on reset", () => {
    useWorkspace
      .getState()
      .set({ subscribedSymbols: ["TCS"], selectedSymbol: "TCS" });
    useWorkspace.getState().ingest({ t: "trade", sym: "TCS", px: 100, qty: 1 });
    useWorkspace.getState().clear();
    expect(useWorkspace.getState().quotes).toEqual({});
    expect(useWorkspace.getState().subscribedSymbols).toEqual([]);
  });
  it("surfaces stream failures instead of silently using stale data", () => {
    useWorkspace.getState().ingest({
      t: "clock",
      sim_time: 1000,
      frozen: false,
      phase: 1,
      window_start: 1000,
      window_end: 2000,
      failure: "History overwritten",
    });
    expect(useWorkspace.getState().streamFailure).toBe("History overwritten");
  });
});
