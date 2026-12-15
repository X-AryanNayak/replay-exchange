/** Exchange metadata. Monetary fields use integer paise at REST boundaries. */
export interface Instrument {
  symbol: string;
  segment: "CASH" | "FUT" | "OPT";
  underlying: string;
  expiry: number;
  strike: number;
  putCall: number | null;
  lotSize: number;
  tickSize: number;
  bandPercent: number;
  prevClose: number | null;
  circuitPercent: number;
  rallyPercent: number;
}
/** Historical candle; ts is its UTC opening time in milliseconds. */
export interface Candle {
  ts: number;
  o: number;
  h: number;
  l: number;
  c: number;
  v: number;
}
export interface Selection {
  /** Historical source date; replay aligns instruments by exchange time. */
  day?: string;
  instrument: Instrument;
  source: "CSV" | "YAHOO";
  reference: string;
}
export interface InstrumentRow extends Selection {
  id: string;
  status: "Pending" | "Fetching" | "Parsed OK" | "Error";
  errors: string[];
  candles: Candle[];
}
export interface Parameters {
  sigma: number;
  kappa: number;
  lambda: number;
  p_marketable: number;
  mm_levels: number;
  mm_spacing_ticks: number;
  size_mean: number;
  size_sigma: number;
  cancel_rate: number;
}
export interface Anchor {
  lead_s: number;
  tolerance_s: number;
  slices: number;
}
export interface SetupRequest {
  instruments: Selection[];
  day: string;
  intervalMinutes: number;
  windowStart: number | null;
  windowEnd: number | null;
  preset: string;
  parameters: Parameters | null;
  overrides: Record<string, Parameters>;
  seed: number;
  anchor: Anchor;
}
export interface Series {
  instrument: Instrument;
  candles: Candle[];
  initialReference: number;
}
export interface Replay {
  instruments: Series[];
  start: number;
  end: number;
  intervalMs: number;
  seed: number;
}
export interface Prepared {
  replay: Replay;
  parameters: Parameters[];
  errors: string[];
}
export interface Notice {
  kind: string;
  simTimeMs: number;
  detail: string;
}
export interface RunStatus {
  state:
    | "IDLE"
    | "STARTING"
    | "RUNNING"
    | "FROZEN"
    | "ENDING"
    | "ENDED"
    | "RESETTING"
    | "FAILED";
  engineReady: boolean;
  clock: {
    simTime: number;
    isFrozen: boolean;
    phase: number;
    windowStart: number;
    windowEnd: number;
    intervalMs: number;
  };
  failure: string | null;
  finalExport: string | null;
  exportFailure: string | null;
  events: {
    symbol: string;
    kind: string;
    phase: string;
    ends_at: number;
    target: number;
  }[];
  statistics: {
    trades: number;
    clientOrders: number;
    anchorHits: number;
    anchorMisses: number;
  };
  notices: Notice[];
}
export interface Presets {
  presets: Record<string, Parameters>;
  anchor: Anchor;
}
/** Browser stream prices are decimal rupees, unlike REST instrument/history prices. */
export interface Quote {
  bids: [number, number, number][];
  asks: [number, number, number][];
  price?: number;
  quantity?: number;
  candles: Candle[];
}
export interface ClockSync {
  simTime: number;
  receivedAt: number;
  isFrozen: boolean;
  windowStart: number;
  windowEnd: number;
}
export interface EngineEvent {
  eventType: number;
  sessionId: number;
  instrumentIdx: number;
  execType: number;
  ordStatus: number;
  rejectCode: number;
  orderId: number;
  clOrdIdHash: number;
  origClOrdIdHash: number;
  execId: number;
  lastQty: number;
  lastPx: number;
  cumQty: number;
  leavesQty: number;
  avgPx: number;
  simTimeMs: number;
  sequence: number;
  tradeId: number;
}
export interface OrderView {
  state: EngineEvent;
  metadata: Record<string, unknown> | null;
}
export interface FixSession {
  id: number;
  configuration: Record<string, unknown>;
  telemetry: Record<string, unknown>;
  counters: Record<string, number>;
}
export interface Page<T> {
  items: T[];
  total: number;
  offset: number;
  limit: number;
}
