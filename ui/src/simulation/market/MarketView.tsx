import { DataTable } from "../../shared/components/DataTable";
import type { ColumnDef } from "@tanstack/react-table";
import { SearchField } from "../../shared/components/SearchField";
import { useEffect, useRef, useState } from "react";
import {
  Pause,
  Play,
  Download,
  Activity,
  Radio,
  TrendingUp,
  TrendingDown,
  ArrowUpToLine,
  ArrowDownToLine,
  RotateCcw,
  CandlestickChart,
  ChartLine,
} from "lucide-react";
import { useWorkspace } from "../../shared/store/store";
import {
  Button,
  Badge,
  ConfirmEvent,
  ErrorNotice,
  EmptyState,
  Segmented,
} from "../../shared/components/ui";
import { MarketChart } from "../../shared/components/Charts";
import { AnchorMonitor } from "./AnchorMonitor";
import { downloadReport, post, request } from "../../shared/lib/api";
import { money, number, time, interpolateClock } from "../../shared/lib/format";
import type { Candle } from "../../types";
const EMPTY_CANDLES: Candle[] = [];
/** Keep interpolation isolated from market panels; only this small clock component animates at 60fps. */
export function SimulationClock() {
  const sync = useWorkspace((state) => state.clock);
  const status = useWorkspace((state) => state.status);
  const ref = useRef<HTMLSpanElement>(null);
  const progressRef = useRef<HTMLDivElement>(null);
  // Imperative text/progress updates avoid rerendering tables and charts on every animation frame.
  useEffect(() => {
    let frame: number;
    const update = () => {
      const timestamp = sync
        ? interpolateClock(sync, performance.now())
        : (status?.clock.simTime ?? 0);
      if (ref.current) ref.current.textContent = time(timestamp, true);
      const start = sync?.windowStart ?? status?.clock.windowStart ?? 0,
        end = sync?.windowEnd ?? status?.clock.windowEnd ?? 0;
      if (progressRef.current)
        progressRef.current.style.width =
          (end > start
            ? Math.min(
                100,
                Math.max(0, ((timestamp - start) / (end - start)) * 100),
              )
            : 0) + "%";
      frame = requestAnimationFrame(update);
    };
    update();
    return () => cancelAnimationFrame(frame);
  }, [sync, status?.clock]);
  return (
    <div className="simulation-clock">
      <div>
        <ClockGlyph />
        <span ref={ref} className="numeric">
          —
        </span>
        <small>IST</small>
      </div>
      <small>
        {time(status?.clock.windowStart ?? 0)}–
        {time(status?.clock.windowEnd ?? 0)} IST · Session progress
      </small>
      <div className="clock-progress" aria-label="Simulation progress">
        <div ref={progressRef} />
      </div>
    </div>
  );
}
function ClockGlyph() {
  return <span className="clock-glyph" aria-hidden="true" />;
}
/** Persistent watchlist, central chart/depth and scoped interventions form one stable monitoring workspace. */
export function MarketView({ isPreview = false }: { isPreview?: boolean }) {
  const replay = useWorkspace((state) => state.replay);
  const status = useWorkspace((state) => state.status);
  const quotes = useWorkspace((state) => state.quotes);
  const selected = useWorkspace((state) => state.selectedSymbol);
  const subscribed = useWorkspace((state) => state.subscribedSymbols);
  const sessions = useWorkspace((state) => state.sessions);
  const connection = useWorkspace((state) => state.connection);
  const failure = useWorkspace((state) => state.streamFailure);
  const [compactPanel, setCompactPanel] = useState("Chart");
  const [query, setQuery] = useState("");
  const [segment, setSegment] = useState("All");
  const [chartMode, setChartMode] = useState("Candles");
  const [depthCount, setDepthCount] = useState("Top 5");
  const [shouldShowTargets, setShouldShowTargets] = useState(false);
  const [event, setEvent] = useState<{ kind: string; label: string } | null>(
    null,
  );
  const [isBusy, setIsBusy] = useState(false);
  const [eventDuration, setEventDuration] = useState<number | null>(null);
  useEffect(() => {
    request<{ events: { duration_s: number } }>("/api/setup/presets")
      .then((data) => setEventDuration(data.events.duration_s * 1000))
      .catch(() => setEventDuration(null));
  }, []);
  const [error, setError] = useState<string | null>(null);
  // This workspace monitors every selected instrument, including after restoring an older subscription state.
  useEffect(() => {
    if (!replay) return;
    const symbols = replay.instruments.map((item) => item.instrument.symbol);
    if (
      symbols.length !== subscribed.length ||
      symbols.some((symbol) => !subscribed.includes(symbol))
    )
      useWorkspace.getState().set({ subscribedSymbols: symbols });
  }, [replay, subscribed]);
  if (!replay || !status)
    return (
      <div className="loading-screen">
        <Activity className="pulse" />
        <h2>Preparing your market</h2>
        <p>Waiting for the engine acknowledgement and initial snapshots.</p>
      </div>
    );
  const series =
    replay.instruments.find((item) => item.instrument.symbol === selected) ??
    replay.instruments[0];
  if (!series)
    return (
      <EmptyState
        title="No active instruments"
        description="Start a simulation to open the live market."
      />
    );
  const symbol = series.instrument.symbol;
  const quote = quotes[symbol];
  const price = quote?.price;
  const change =
    price === undefined
      ? undefined
      : (price / (series.initialReference / 100) - 1) * 100;
  const isEnded = status.state === "ENDED";
  const isFrozen = status.state === "FROZEN";
  const activeEvent = status.events.find((item) => item.symbol === symbol);
  const isActive = status.state === "RUNNING" || status.state === "FROZEN";
  const canAct =
    isActive && connection === "connected" && !failure && !isPreview;
  const handleAction = async (action: () => Promise<unknown>) => {
    setIsBusy(true);
    setError(null);
    try {
      await action();
    } catch (error) {
      setError((error as Error).message);
    } finally {
      setIsBusy(false);
    }
  };
  const targets = shouldShowTargets
    ? series.candles
        .filter((candle) => candle.ts >= replay.start && candle.ts < replay.end)
        .map((candle) => ({
          ...candle,
          ts: candle.ts + replay.intervalMs,
          c: candle.c / 100,
        }))
    : EMPTY_CANDLES;
  const select = (next: string) => {
    const state = useWorkspace.getState();
    state.set({
      selectedSymbol: next,
      subscribedSymbols: state.subscribedSymbols.includes(next)
        ? state.subscribedSymbols
        : [...state.subscribedSymbols, next],
    });
  };
  const stats = status.statistics;
  return (
    <div className="market-workspace">
      <div className="market-toolbar">
        <div className="workspace-title">
          <Radio size={17} />
          <strong>{isEnded ? "Run complete" : "Live market"}</strong>
          <Badge
            tone={
              isFrozen
                ? "amber"
                : isEnded
                  ? "neutral"
                  : status.state === "FAILED"
                    ? "red"
                    : "green"
            }
          >
            {isEnded ? "ENDED" : status.state}
          </Badge>
          <span className="muted">
            {replay.intervalMs / 60000} min · {replay.instruments.length}{" "}
            {replay.instruments.length === 1 ? "instrument" : "instruments"}
          </span>
        </div>
        <SimulationClock />
        <div className="actions">
          <Button
            disabled={isPreview || isBusy}
            onClick={() => void handleAction(downloadReport)}
          >
            <Download size={16} />
            Download Excel
          </Button>
        </div>
      </div>
      {(error || failure || status.failure || connection !== "connected") && (
        <div className="market-alert">
          <ErrorNotice
            onDismiss={error ? () => setError(null) : undefined}
            message={
              error ??
              failure ??
              status.failure ??
              "Market stream disconnected. Displayed quotes are stale; reconnecting automatically."
            }
          />
        </div>
      )}
      {status.state === "FAILED" && (
        <p className="market-alert" role="status">
          This run cannot resume. Restart the local services with
          scripts/stop.bat followed by scripts/start.bat, then set up a new
          simulation.
        </p>
      )}
      <div className="compact-panel-nav">
        <Segmented
          label="Workspace panel"
          options={["Chart", "Instruments", "Events"]}
          value={compactPanel}
          onChange={setCompactPanel}
        />
      </div>
      <div className="market-grid" data-panel={compactPanel}>
        <aside className="watchlist panel">
          <div className="panel-heading">
            <h2>Watchlist</h2>
            <span className="count-label">{replay.instruments.length}</span>
          </div>
          <div className="watchlist-controls">
            <SearchField
              label="Search watchlist"
              placeholder="Find an instrument"
              value={query}
              onChange={(event) => setQuery(event.target.value)}
            />
            <Segmented
              label="Watchlist segment"
              options={[
                "All",
                ...Array.from(
                  new Set(
                    replay.instruments.map((item) => item.instrument.segment),
                  ),
                ),
              ]}
              value={segment}
              onChange={setSegment}
            />
          </div>
          <div className="watchlist-items">
            {replay.instruments
              .filter(
                (item) =>
                  item.instrument.symbol.includes(query.toUpperCase()) &&
                  (segment === "All" || item.instrument.segment === segment),
              )
              .map((item) => {
                const quote = quotes[item.instrument.symbol];
                const change =
                  quote?.price === undefined
                    ? undefined
                    : (quote.price / (item.initialReference / 100) - 1) * 100;
                return (
                  <div
                    key={item.instrument.symbol}
                    className={`watchlist-row ${selected === item.instrument.symbol ? "selected" : ""}`}
                  >
                    <button
                      className="watchlist-select"
                      onClick={() => select(item.instrument.symbol)}
                    >
                      <span>
                        <strong>{item.instrument.symbol}</strong>
                        <small>{item.instrument.segment}</small>
                      </span>
                      <span className="numeric">
                        <strong>{money(quote?.price)}</strong>
                        <small
                          className={
                            change === undefined
                              ? ""
                              : change >= 0
                                ? "text-green"
                                : "text-red"
                          }
                        >
                          {change === undefined
                            ? "Awaiting trade"
                            : (change >= 0 ? "+" : "") +
                              change.toFixed(2) +
                              "%"}
                        </small>
                      </span>
                    </button>
                  </div>
                );
              })}
          </div>
        </aside>
        <main className="market-center">
          <section className="panel price-panel">
            <div className="chart-toolbar">
              <div>
                <div className="symbol-heading">
                  <h1>{symbol}</h1>
                  <small className="instrument-segment">
                    {series.instrument.segment}
                  </small>
                </div>
                <div className="price-heading">
                  <strong className="numeric">₹{money(price)}</strong>
                  <span
                    className={
                      change === undefined
                        ? "muted"
                        : change >= 0
                          ? "text-green"
                          : "text-red"
                    }
                  >
                    {change === undefined
                      ? "Loading latest market snapshot…"
                      : (change >= 0 ? "+" : "") + change.toFixed(2) + "%"}
                  </span>
                </div>
              </div>
              <div className="chart-options">
                <div className="segmented" aria-label="Chart Mode">
                  <Button
                    aria-label="Candlestick View"
                    title="Candlestick View"
                    aria-pressed={chartMode === "Candles"}
                    onClick={() => setChartMode("Candles")}
                  >
                    <CandlestickChart size={18} /> Candles
                  </Button>
                  <Button
                    aria-label="Line View"
                    title="Line View"
                    aria-pressed={chartMode === "Line"}
                    onClick={() => setChartMode("Line")}
                  >
                    <ChartLine size={18} /> Line
                  </Button>
                </div>
                <label className="checkbox-label">
                  <input
                    type="checkbox"
                    checked={shouldShowTargets}
                    onChange={(event) =>
                      setShouldShowTargets(event.target.checked)
                    }
                  />
                  Checkpoint Targets
                </label>
              </div>
            </div>
            <div className="ohlc-strip">
              {quote?.candles.at(-1) ? (
                (["o", "h", "l", "c"] as const).map((key) => (
                  <span key={key}>
                    {key.toUpperCase()}{" "}
                    <b className="numeric">
                      {money(quote.candles.at(-1)![key])}
                    </b>
                  </span>
                ))
              ) : (
                <span>Actual trades appear here once matching begins.</span>
              )}
              <span className="chart-interval">
                {replay.intervalMs / 60000}m · IST
              </span>
            </div>
            <MarketChart
              key={symbol}
              candles={quote?.candles ?? EMPTY_CANDLES}
              mode={chartMode}
              sessionTime={replay.start}
              targets={targets}
            />
          </section>
        </main>
        <aside className="market-right">
          <DepthPanel
            bids={quote?.bids ?? []}
            asks={quote?.asks ?? []}
            count={depthCount}
            onCount={setDepthCount}
          />
          <AnchorMonitor
            notices={status.notices ?? []}
            hasFailure={!!failure}
          />
        </aside>
        <section className="market-bottom panel">
          <section className="panel events-panel">
            <div className="events-body">
              {activeEvent && (
                <div className="active-event">
                  <Badge tone="amber">{activeEvent.phase}</Badge>
                  <h3>{activeEvent.kind.replaceAll("_", " ")}</h3>
                  <strong className="numeric">
                    {Math.floor(
                      Math.max(0, activeEvent.ends_at - status.clock.simTime) /
                        60000,
                    )}
                    :
                    {String(
                      Math.floor(
                        (Math.max(
                          0,
                          activeEvent.ends_at - status.clock.simTime,
                        ) %
                          60000) /
                          1000,
                      ),
                    ).padStart(2, "0")}
                  </strong>
                  <small>remaining · pauses with the clock</small>
                </div>
              )}
              {!activeEvent && (
                <div className="event-buttons">
                  {[
                    [
                      {
                        kind: "CIRCUIT_UP",
                        label: "Upper Circuit",
                        value: "+" + series.instrument.circuitPercent + "%",
                        tone: "green",
                      },
                      {
                        kind: "CIRCUIT_DOWN",
                        label: "Lower Circuit",
                        value: "−" + series.instrument.circuitPercent + "%",
                        tone: "red",
                      },
                    ],
                    [
                      {
                        kind: "RALLY",
                        label: "Rally",
                        value: "+" + series.instrument.rallyPercent + "%",
                        tone: "green",
                      },
                      {
                        kind: "CRASH",
                        label: "Crash",
                        value: "−" + series.instrument.rallyPercent + "%",
                        tone: "red",
                      },
                    ],
                  ].map((group) => (
                    <div className="event-pair" key={group[0].kind}>
                      {group.map((item) => (
                        <button
                          key={item.kind}
                          disabled={
                            !canAct ||
                            !!activeEvent ||
                            isBusy ||
                            status.clock.windowEnd - status.clock.windowStart <=
                              900000 ||
                            eventDuration === null ||
                            status.clock.simTime + eventDuration >
                              status.clock.windowEnd
                          }
                          onClick={() => setEvent(item)}
                          className={`event-button ${item.tone}`}
                        >
                          <span>{item.label}</span>
                          {item.kind === "CIRCUIT_UP" ? (
                            <ArrowUpToLine size={16} />
                          ) : item.kind === "CIRCUIT_DOWN" ? (
                            <ArrowDownToLine size={16} />
                          ) : item.kind === "RALLY" ? (
                            <TrendingUp size={16} />
                          ) : (
                            <TrendingDown size={16} />
                          )}
                        </button>
                      ))}
                    </div>
                  ))}
                </div>
              )}
              <Button
                disabled={isPreview || isBusy || (!isEnded && !canAct)}
                onClick={() =>
                  void handleAction(() =>
                    isEnded
                      ? post("/api/setup/reset").then(() =>
                          useWorkspace.getState().clear(),
                        )
                      : post(
                          "/api/control/" + (isFrozen ? "unfreeze" : "freeze"),
                        ),
                  )
                }
              >
                {isEnded ? (
                  <RotateCcw size={16} />
                ) : isFrozen ? (
                  <Play size={16} />
                ) : (
                  <Pause size={16} />
                )}{" "}
                {isEnded ? "New Simulation" : isFrozen ? "Unfreeze" : "Freeze"}
              </Button>
            </div>
          </section>
          <div className="market-bottom-stats">
            <span>
              FIX Connections{" "}
              <b>
                {
                  sessions.filter((session) =>
                    ["ACTIVE", "CONNECTED", "LOGGED_ON"].includes(
                      String(session.telemetry.state).toUpperCase(),
                    ),
                  ).length
                }
              </b>
            </span>
            <span>
              Active Events <b>{status.events.length}</b>
            </span>
            <span>
              Trades <b>{number(stats?.trades ?? 0)}</b>
            </span>
            <span>{replay.instruments.length} Streams Selected</span>
          </div>
        </section>
      </div>
      <ConfirmEvent
        isOpen={!!event}
        onOpenChange={(open) => !open && setEvent(null)}
        title={`Trigger ${event?.label ?? "event"} on ${symbol}?`}
        description={`${event?.label} changes background trading for 15 simulated minutes. ${event?.label.includes("Circuit") ? "Prices are guided toward the circuit limit." : "Prices are guided in the selected direction."} Historical checkpoint guidance pauses during the event and resumes afterwards. Other instruments continue normally.`}
        isBusy={isBusy}
        onConfirm={() =>
          void handleAction(async () => {
            await post("/api/control/event", { symbol, kind: event?.kind });
            setEvent(null);
          })
        }
      />
    </div>
  );
}
/** Symmetric depth tables keep best bid/ask nearest one another; bars encode relative visible size. */
function DepthPanel({
  bids,
  asks,
  count,
  onCount,
}: {
  bids: [number, number, number][];
  asks: [number, number, number][];
  count: string;
  onCount: (value: string) => void;
}) {
  const size = count === "Top 5" ? 5 : 10;
  const max = Math.max(
    1,
    ...bids.slice(0, size).map((level) => level[1]),
    ...asks.slice(0, size).map((level) => level[1]),
  );
  const spread =
    bids.length && asks.length ? asks[0][0] - bids[0][0] : undefined;
  return (
    <section className="panel depth-panel">
      <div className="panel-heading">
        <h2>Market Depth</h2>
        <span className="depth-spread">Spread ₹{money(spread)}</span>
      </div>
      <div className="depth-tables">
        {[
          { levels: bids, isBid: true },
          { levels: asks, isBid: false },
        ].map(({ levels, isBid }) => (
          <DataTable
            key={String(isBid)}
            label={isBid ? "Bids" : "Asks"}
            compactHeaders
            data={levels.slice(0, size)}
            columns={
              (isBid ? [2, 1, 0] : [0, 1, 2]).map((index) => ({
                header:
                  index === 0
                    ? isBid
                      ? "Bid Price"
                      : "Ask Price"
                    : index === 1
                      ? "Qty"
                      : "Orders",
                accessorFn: (level: [number, number, number]) => level[index],
                cell: ({
                  row,
                }: {
                  row: { original: [number, number, number] };
                }) => (
                  <span
                    className={`numeric ${index === 0 ? (isBid ? "text-green" : "text-red") : ""}`}
                  >
                    {index === 0
                      ? money(row.original[index])
                      : number(row.original[index])}
                  </span>
                ),
              })) as ColumnDef<[number, number, number]>[]
            }
            rowClassName={() => (isBid ? "bid-row" : "ask-row")}
            rowStyle={(level) => ({
              background: `linear-gradient(to ${isBid ? "left" : "right"}, ${isBid ? "#6ee7b712" : "#fca5a512"} ${(level[1] / max) * 100}%, transparent ${(level[1] / max) * 100}%)`,
            })}
          />
        ))}
      </div>
      <Button
        variant="ghost"
        className="depth-more"
        onClick={() => onCount(size === 5 ? "Top 10" : "Top 5")}
      >
        {size === 5 ? "View More" : "View Less"}
      </Button>
    </section>
  );
}
