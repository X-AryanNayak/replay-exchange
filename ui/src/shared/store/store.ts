import { create } from "zustand";
import type {
  ClockSync,
  Quote,
  RunStatus,
  Replay,
  FixSession,
} from "../../types";
interface WorkspaceState {
  status: RunStatus | null;
  replay: Replay | null;
  quotes: Record<string, Quote>;
  clock: ClockSync | null;
  sessions: FixSession[];
  connection: "connecting" | "connected" | "offline";
  fixConnection: "connecting" | "connected" | "offline";
  streamFailure: string | null;
  fixRevision: number;
  selectedSymbol: string;
  subscribedSymbols: string[];
  set: (values: Partial<WorkspaceState>) => void;
  ingest: (payload: unknown) => void;
  clear: () => void;
}
/** Shared read models use immutable per-symbol updates so background quotes do not repaint unrelated panels. */
export const useWorkspace = create<WorkspaceState>((set, get) => ({
  status: null,
  replay: null,
  quotes: {},
  clock: null,
  sessions: [],
  connection: "connecting",
  fixConnection: "connecting",
  streamFailure: null,
  fixRevision: 0,
  selectedSymbol: "",
  subscribedSymbols: [],
  set: (values) => set(values),
  clear: () =>
    set({
      replay: null,
      quotes: {},
      clock: null,
      selectedSymbol: "",
      subscribedSymbols: [],
      streamFailure: null,
    }),
  ingest: (raw: unknown) => {
    const message = raw as Record<string, unknown>;
    if (message.t === "snapshot") {
      for (const child of (message.messages as unknown[]) ?? [])
        get().ingest(child);
      return;
    }
    if (message.t === "clock") {
      set({
        clock: {
          simTime: Number(message.sim_time),
          receivedAt: performance.now(),
          isFrozen: Boolean(message.frozen) || Number(message.phase) !== 1,
          windowStart: Number(message.window_start),
          windowEnd: Number(message.window_end),
        },
        streamFailure: message.failure ? String(message.failure) : null,
      });
      return;
    }
    if (message.t === "error") {
      set({ streamFailure: String(message.detail) });
      return;
    }
    const symbol = String(message.sym ?? "");
    if (!symbol) return;
    const old = get().quotes[symbol] ?? { bids: [], asks: [], candles: [] };
    let quote = old;
    if (message.t === "depth")
      quote = {
        ...old,
        bids: message.bids as Quote["bids"],
        asks: message.asks as Quote["asks"],
      };
    if (message.t === "trade")
      quote = {
        ...old,
        price: Number(message.px),
        quantity: Number(message.qty),
      };
    if (message.t === "candle") {
      const candle = {
        ts: Number(message.open_ts),
        o: Number(message.o),
        h: Number(message.h),
        l: Number(message.l),
        c: Number(message.c),
        v: Number(message.v),
      };
      const candles = old.candles.filter((item) => item.ts !== candle.ts);
      candles.push(candle);
      candles.sort((a, b) => a.ts - b.ts);
      quote = { ...old, candles };
    }
    if (quote !== old) set({ quotes: { ...get().quotes, [symbol]: quote } });
  },
}));
