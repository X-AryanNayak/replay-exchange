import { Pagination, dashboardPageSize } from "../shared/components/Pagination";
import { SectionTabs } from "../shared/components/SectionTabs";
import { SearchSelect } from "../shared/components/SearchSelect";
import { TimeWindowPicker } from "../shared/components/TimeWindowPicker";
import { twapWindow, planTwap, getActiveOrders } from "./tradingRules";
import type { Trace } from "../shared/hooks/useOrderEvidence";
import { useEffect, useRef, useState } from "react";
import { Badge, Button, ErrorNotice } from "../shared/components/ui";
import { Modal } from "../shared/components/Modal";
import { InfoHelp } from "../shared/components/InfoHelp";
import type { useTradingData } from "../shared/hooks/useTradingData";

const istTime = (timestamp: number) =>
  new Date(timestamp + 19800000).toISOString().slice(11, 19);
const instant = (value: string, day: number) =>
  Date.parse(
    new Date(day + 19800000).toISOString().slice(0, 10) +
      "T" +
      value +
      "+05:30",
  );
/** Manual and scheduled submissions share the same selected-instrument and connection controls. */
function OrderComposer({
  mode,
  action = "NEW",
  data,
  isPreview,
  sessions,
  orders,
  onInspect,
}: {
  mode: "manual" | "twap";
  action?: "NEW" | "REPLACE" | "CANCEL";
  data: ReturnType<typeof useTradingData>;
  isPreview: boolean;
  sessions: Record<string, boolean>;
  orders: Trace[];
  onInspect: (id: string) => void;
}) {
  const { context, setJobs, compatibility, pollError } = data;
  const [session, setSession] = useState("Sa");
  const [symbol, setSymbol] = useState("");
  const [originalId, setOriginalId] = useState("");
  const [side, setSide] = useState("1");
  const [quantity, setQuantity] = useState("1");
  const [priceType, setPriceType] = useState("LIMIT");
  const [price, setPrice] = useState("");
  const [stopPrice, setStopPrice] = useState("");
  const [lifetime, setLifetime] = useState("DAY");
  const [expiry, setExpiry] = useState("");
  const [selection, setSelection] = useState<{
    runId: string;
    start: number;
    end: number;
  }>();
  const [error, setError] = useState("");
  const [receipt, setReceipt] = useState<Trace | null>(null);
  const [busy, setBusy] = useState(false);
  const instrument = context.instruments.find((item) => item.symbol === symbol);
  useEffect(() => {
    if (!context.instruments.some((item) => item.symbol === symbol))
      setSymbol(context.instruments[0]?.symbol ?? "");
  }, [context.instruments, symbol]);
  useEffect(() => {
    if (
      mode === "manual" &&
      action !== "NEW" &&
      orders.some(
        (order) =>
          order.session === session &&
          order.clientId === originalId &&
          order.sent[55] === symbol,
      )
    )
      return;
    const item = context.instruments.find((item) => item.symbol === symbol);
    if (item) {
      setQuantity(String(item.lotSize));
      setPrice(item.prevClose ? String(item.prevClose / 100) : "");
    }
  }, [symbol, context.runId, action, mode]);
  useEffect(() => {
    if (!context.runId) return;
    const clock = context.status.clock;
    setSelection(undefined);
    setExpiry(istTime(clock.windowEnd));
    setReceipt(null);
  }, [context.runId]);
  useEffect(() => {
    if (action === "NEW") return;
    const original = orders.find(
      (order) => order.session === session && order.clientId === originalId,
    );
    if (original) {
      setSymbol(original.sent[55]);
      setSide(original.sent[54]);
      setQuantity(original.sent[38] ?? "1");
      setPrice(original.sent[44] ?? "");
      setPriceType(
        (
          {
            "1": "MARKET",
            "2": "LIMIT",
            "3": "STOP",
            "4": "STOP_LIMIT",
            J: "MIT",
          } as Record<string, string>
        )[original.sent[40]] ?? "LIMIT",
      );
      setStopPrice(original.sent[99] ?? "");
      setLifetime(
        (
          {
            "0": "DAY",
            "1": "GTC",
            "3": "IOC",
            "4": "FOK",
            "6": "GTD",
          } as Record<string, string>
        )[original.sent[59] ?? "0"] ?? "DAY",
      );
    }
  }, [originalId, session, action]);
  const priceCode: Record<string, string> = {
    MARKET: "1",
    LIMIT: "2",
    STOP: "3",
    STOP_LIMIT: "4",
    MIT: "J",
  };
  const lifetimeCodes: Record<string, string> = {
    DAY: "0",
    IOC: "3",
    FOK: "4",
    GTC: "1",
    GTD: "6",
  };
  const supportedLifetimes = Object.keys(lifetimeCodes).filter(
    (value) =>
      !compatibility.length ||
      compatibility.some(
        (row) =>
          row.enabled &&
          row["ord-type"] === priceCode[priceType] &&
          row.versions.includes(
            ["Re", "Ma"].includes(session) ? "4.2" : "4.4",
          ) &&
          row.segments.includes(instrument?.segment ?? "CASH") &&
          row.tifs.includes(lifetimeCodes[value]),
      ),
  );
  useEffect(() => {
    if (!supportedLifetimes.includes(lifetime))
      setLifetime(supportedLifetimes[0] ?? "DAY");
  }, [priceType, session, symbol, compatibility, lifetime]);
  const activeOrders = getActiveOrders(orders).filter(
    (order) => order.session === session,
  );
  const hasActiveOriginal = activeOrders.some(
    (order) => order.clientId === originalId,
  );
  const { simTime, windowEnd } = context.status.clock;
  const { start: startTime, end: endTime } = twapWindow(
    simTime,
    windowEnd,
    selection?.runId === context.runId ? selection : undefined,
  );
  const isValidWindow =
    startTime > simTime && endTime > startTime && endTime <= windowEnd;
  const plan = planTwap(
    Number(quantity),
    instrument?.lotSize ?? 0,
    startTime,
    endTime,
  );
  const canSubmit =
    !isPreview &&
    !busy &&
    !pollError &&
    (mode !== "manual" || action === "NEW" || hasActiveOriginal) &&
    (mode !== "twap" || (isValidWindow && plan.length > 0)) &&
    !!instrument &&
    !!sessions[session] &&
    (context.status.state === "RUNNING" ||
      (mode === "twap" && context.status.state === "FROZEN"));
  async function submit(event: React.FormEvent) {
    event.preventDefault();
    if (!canSubmit) return;
    setBusy(true);
    setError("");
    try {
      const order = {
        session,
        symbol,
        side,
        quantity: Number(quantity),
        action: mode === "twap" ? "NEW" : action,
        originalId,
        priceType,
        price: ["LIMIT", "STOP_LIMIT"].includes(priceType)
          ? price || null
          : null,
        stopPrice: ["STOP", "STOP_LIMIT", "MIT"].includes(priceType)
          ? stopPrice || null
          : null,
        lifetime: mode === "twap" ? "DAY" : lifetime,
        expiry: expiry ? instant(expiry, context.status.clock.simTime) : null,
      };
      const response = await fetch(
        mode === "twap" ? "/api/trading/twap" : "/api/trading/orders",
        {
          method: "POST",
          headers: { "Content-Type": "application/json" },
          body: JSON.stringify(
            mode === "twap"
              ? {
                  order,
                  start: startTime,
                  end: endTime,
                }
              : order,
          ),
        },
      );
      const result = await response.json();
      if (!response.ok) throw new Error(result.message ?? "Submission failed");
      if (mode === "manual") setReceipt(result);
      else setJobs((previous) => [...previous, result]);
    } catch (failure) {
      setError(String(failure));
    } finally {
      setBusy(false);
    }
  }
  const confirmed =
    orders.find((order) => order.clientId === receipt?.clientId) ?? receipt;
  const confirmationTitle =
    confirmed?.status === "FAIL"
      ? "Order Request Failed"
      : confirmed?.status === "PASS"
        ? confirmed.sent[35] === "G"
          ? "Order Modified Successfully"
          : confirmed.sent[35] === "F"
            ? "Order Canceled Successfully"
            : "Order Placed Successfully"
        : "Order Submitted";
  return (
    <section
      className="panel trading-form-panel"
      aria-label={
        mode === "manual"
          ? `${action === "NEW" ? "New" : action === "REPLACE" ? "Modify" : "Cancel"} orders`
          : "Algorithms"
      }
    >
      {mode === "manual" && (
        <h2>
          {action === "NEW"
            ? "New"
            : action === "REPLACE"
              ? "Modify"
              : "Cancel"}
        </h2>
      )}
      {mode === "twap" && (
        <div className="composer-heading">
          <SectionTabs
            label="Algorithm"
            value="twap"
            onChange={() => {}}
            options={[{ value: "twap", label: "TWAP" }]}
          />
          <InfoHelp label="About TWAP">
            Enter the total quantity for the whole run. TWAP divides it into
            nearly equal whole-lot orders spread across the chosen time window.
            Freeze pauses new slices. Stopping does not cancel orders already
            sent.
          </InfoHelp>
        </div>
      )}
      <form className="trading-form" onSubmit={submit}>
        <div className="composer-fields">
          <label>
            Connection
            <select
              value={session}
              onChange={(event) => setSession(event.target.value)}
            >
              {["Sa", "Re", "Ga", "Ma"].map((name) => (
                <option key={name} value={name}>
                  {name}
                  {sessions[name] ? "" : " · Offline"}
                </option>
              ))}
            </select>
          </label>
          <label>
            Instrument
            <select
              value={symbol}
              disabled={mode === "manual" && action !== "NEW"}
              onChange={(event) => setSymbol(event.target.value)}
            >
              <option value="" disabled>
                Select an active instrument
              </option>
              {context.instruments.map((item) => (
                <option key={item.symbol}>{item.symbol}</option>
              ))}
            </select>
          </label>
          {mode === "manual" && action !== "NEW" && (
            <SearchSelect
              label="Active order"
              value={originalId}
              onChange={setOriginalId}
              placeholder="Search active orders"
              options={activeOrders.map((order) => ({
                value: order.clientId,
                label: `${order.sent[55]} · ${order.sent[54] === "1" ? "Buy" : "Sell"} ${order.sent[38]} · ${order.sent[44] ? "₹" + order.sent[44] : "Market"} · …${order.clientId.slice(-8)}`,
                description: `Client ID: ${order.clientId}`,
              }))}
            />
          )}
          <label className={`order-side side-${side}`}>
            Side
            <select
              value={side}
              disabled={mode === "manual" && action !== "NEW"}
              onChange={(event) => setSide(event.target.value)}
            >
              <option value="1">Buy</option>
              <option value="2">Sell</option>
            </select>
          </label>
          {(mode === "twap" || action !== "CANCEL") && (
            <>
              <label>
                {action === "REPLACE" && mode === "manual"
                  ? "New Total Quantity"
                  : mode === "twap"
                    ? "Total Quantity"
                    : "Quantity"}
                <input
                  required
                  type="number"
                  min={instrument?.lotSize ?? 1}
                  step={instrument?.lotSize ?? 1}
                  max="1000000000"
                  value={quantity}
                  onChange={(event) => setQuantity(event.target.value)}
                />
                <small>Lot Size {instrument?.lotSize ?? "—"}</small>
              </label>
              <label>
                Price Type
                <select
                  value={priceType}
                  onChange={(event) => setPriceType(event.target.value)}
                >
                  <option value="MARKET">Market</option>
                  <option value="LIMIT">Limit</option>
                  {mode === "manual" && (
                    <>
                      <option value="STOP">Stop</option>
                      <option value="STOP_LIMIT">Stop Limit</option>
                      <option value="MIT">Market If Touched</option>
                    </>
                  )}
                </select>
              </label>
              {["LIMIT", "STOP_LIMIT"].includes(priceType) && (
                <label>
                  Limit Price · ₹
                  <input
                    required
                    type="number"
                    min={(instrument?.tickSize ?? 1) / 100}
                    step={(instrument?.tickSize ?? 1) / 100}
                    value={price}
                    onChange={(event) => setPrice(event.target.value)}
                  />
                  <small>Tick Size ₹{(instrument?.tickSize ?? 0) / 100}</small>
                </label>
              )}
              {["STOP", "STOP_LIMIT", "MIT"].includes(priceType) && (
                <label>
                  Trigger Price · ₹
                  <input
                    required
                    type="number"
                    step={(instrument?.tickSize ?? 1) / 100}
                    value={stopPrice}
                    onChange={(event) => setStopPrice(event.target.value)}
                  />
                </label>
              )}
              {mode === "manual" && (
                <label className="order-lifetime">
                  Lifetime
                  <select
                    value={lifetime}
                    onChange={(event) => setLifetime(event.target.value)}
                  >
                    {supportedLifetimes.map((value) => (
                      <option key={value} value={value}>
                        {(
                          {
                            DAY: "Day",
                            IOC: "Immediate or cancel",
                            FOK: "Fill or kill",
                            GTC: "Good till cancelled",
                            GTD: "Good till date",
                          } as Record<string, string>
                        )[value] ?? value}{" "}
                        ({value})
                      </option>
                    ))}
                  </select>
                </label>
              )}
              {mode === "manual" && lifetime === "GTD" && (
                <label>
                  Expiry · IST
                  <input
                    required
                    type="time"
                    step="1"
                    value={expiry}
                    onChange={(event) => setExpiry(event.target.value)}
                  />
                </label>
              )}
            </>
          )}
          {mode === "twap" && (
            <TimeWindowPicker
              start={startTime}
              end={endTime}
              min={simTime}
              max={windowEnd}
              plan={plan}
              onChange={(start, end) =>
                setSelection({ runId: context.runId, start, end })
              }
            />
          )}
          <ErrorNotice message={error} onDismiss={() => setError("")} />
          {!context.instruments.length && (
            <p className="trading-note">
              Start a simulation to load its selected instruments.
            </p>
          )}
          {context.status.state === "FROZEN" && mode === "manual" && (
            <p className="trading-note">
              Resume the simulation before sending an order.{" "}
              <a href="/exchange">Open Market controls</a>
            </p>
          )}
        </div>
        <div className="trading-submit">
          <Button variant="primary" disabled={!canSubmit}>
            {busy
              ? "Submitting…"
              : mode === "twap"
                ? "Start TWAP"
                : action === "NEW"
                  ? "Place Order"
                  : action === "REPLACE"
                    ? "Modify Order"
                    : "Cancel Order"}
          </Button>
        </div>
      </form>
      <Modal
        isOpen={!!receipt}
        onOpenChange={(isOpen) => {
          if (!isOpen) setReceipt(null);
        }}
        title={confirmationTitle}
        description={
          receipt
            ? `${receipt.sent[55]} · ${receipt.sent[54] === "1" ? "Buy" : "Sell"} ${receipt.sent[38]} · ${receipt.session} · Client ID ${receipt.clientId}. Verification: ${receipt.status}.`
            : ""
        }
        closeLabel="Close Order Confirmation"
        actions={
          <>
            <Button onClick={() => setReceipt(null)}>Done</Button>
            <Button
              variant="primary"
              onClick={() => receipt && onInspect(receipt.clientId)}
            >
              View in Trace
            </Button>
          </>
        }
      />
    </section>
  );
}

/** Manual orders and algorithms retain independent drafts alongside their shared FIX Dashboard. */
export function TradingPanel({
  data,
  isPreview,
  sessions,
  orders,
  onInspect,
}: {
  data: ReturnType<typeof useTradingData>;
  isPreview: boolean;
  sessions: Record<string, boolean>;
  orders: Trace[];
  onInspect: (id: string) => void;
}) {
  const [page, setPage] = useState(0);
  const pages = Math.max(1, Math.ceil(data.jobs.length / dashboardPageSize));
  const index = Math.min(page, pages - 1);
  useEffect(() => setPage((current) => Math.min(current, pages - 1)), [pages]);
  const runs = useRef<HTMLDivElement>(null);
  useEffect(() => {
    if (runs.current) runs.current.scrollTop = 0;
  }, [index]);
  useEffect(() => setPage(0), [data.context.runId]);
  const [tab, setTab] = useState("manual");
  const [error, setError] = useState("");
  const [stoppingId, setStoppingId] = useState("");
  async function handleStop(id: string) {
    setStoppingId(id);
    setError("");
    try {
      const response = await fetch(`/api/trading/twap/${id}/stop`, {
        method: "POST",
      });
      if (!response.ok) throw new Error("Could not stop TWAP");
    } catch (failure) {
      setError(String(failure));
    } finally {
      setStoppingId("");
    }
  }
  return (
    <div className="trading-content">
      <SectionTabs
        label="Order Dashboard"
        value={tab}
        onChange={setTab}
        options={[
          { value: "manual", label: "Manual Orders" },
          { value: "algo", label: "Algo Orders" },
        ]}
      />
      <div className="manual-columns" hidden={tab !== "manual"}>
        {(["NEW", "REPLACE", "CANCEL"] as const).map((action) => (
          <OrderComposer
            key={action}
            action={action}
            mode="manual"
            data={data}
            isPreview={isPreview}
            sessions={sessions}
            orders={orders}
            onInspect={onInspect}
          />
        ))}
      </div>
      <div className="algo-columns" hidden={tab !== "algo"}>
        <OrderComposer
          mode="twap"
          data={data}
          isPreview={isPreview}
          sessions={sessions}
          orders={orders}
          onInspect={onInspect}
        />
        <section className="panel trading-jobs">
          <h2>Runs · {data.jobs.length}</h2>
          <div ref={runs} className="runs-list">
            <ErrorNotice message={error} onDismiss={() => setError("")} />
            {!data.jobs.length && (
              <p className="muted">Your scheduled runs will appear here.</p>
            )}
            {data.jobs
              .slice(index * dashboardPageSize, (index + 1) * dashboardPageSize)
              .map((job) => (
                <article key={job.id}>
                  <p>
                    {job.order.side === "1" ? "Buy" : "Sell"} ·{" "}
                    {job.order.priceType} ·{" "}
                    {job.slices.length
                      ? istTime(job.slices[0].at) +
                        "–" +
                        istTime(job.slices[job.slices.length - 1].at) +
                        " IST"
                      : "No scheduled orders"}
                  </p>
                  <header>
                    <strong>
                      {job.order.symbol} - {job.order.session}
                    </strong>
                    <Badge>
                      {data.context.status.state === "FROZEN" &&
                      job.status === "RUNNING"
                        ? "PAUSED BY SIMULATION"
                        : job.status}
                    </Badge>
                  </header>
                  <p>
                    {job.submittedQuantity} / {job.order.quantity} shares
                    submitted (not necessarily filled)
                  </p>
                  <small>
                    {job.children.length} / {job.slices.length} scheduled orders
                    sent
                  </small>
                  <ErrorNotice message={job.error} />
                  {["SCHEDULED", "RUNNING"].includes(job.status) && (
                    <Button
                      disabled={isPreview || !!stoppingId}
                      isLoading={stoppingId === job.id}
                      onClick={() => void handleStop(job.id)}
                    >
                      Stop future slices
                    </Button>
                  )}
                </article>
              ))}
          </div>
          <Pagination
            label="TWAP runs"
            count={data.jobs.length}
            pages={pages}
            index={index}
            onChange={setPage}
          />
        </section>
      </div>
    </div>
  );
}
