import { useOrderEvidence } from "../shared/hooks/useOrderEvidence";
import { KeyValueList } from "../shared/components/KeyValueList";
import { SearchField } from "../shared/components/SearchField";
import {
  orderStatus,
  engineReason,
  readableError,
} from "../shared/lib/orderLabels";
import { SimulationClock } from "../shared/components/SimulationClock";
import { useWorkspace } from "../shared/store/store";
import { useState, useEffect } from "react";
import { Badge, ErrorNotice } from "../shared/components/ui";
/** Follow new submissions unless a URL or typed identity pins a request. */
export function OrderWorkbench({ isPreview = false }: { isPreview?: boolean }) {
  const { snapshot, connectionError } = useOrderEvidence(isPreview);
  const status = useWorkspace((s) => s.status);
  const offline = useWorkspace((s) => s.connection === "offline");
  const [pinned, setPinned] = useState("");
  const [mobilePane, setMobilePane] = useState("sent");
  const [query, setQuery] = useState(
    () => new URLSearchParams(location.search).get("order") ?? "",
  );
  const key = query.trim().toLowerCase();
  const normalize = (value: unknown) => String(value ?? "").toLowerCase();
  const exchangeIds = (order: (typeof snapshot.orders)[number]) => [
    order.exchange?.receipt.after.orderId,
    ...order.returned.map((report) => report[37]),
  ];
  const selected = !key
    ? snapshot.orders.at(-1)
    : (snapshot.orders.find((order) => order.id === pinned) ??
      snapshot.orders.find((order) => normalize(order.clientId) === key) ??
      snapshot.orders
        .filter((order) =>
          exchangeIds(order).some((id) => normalize(id) === key),
        )
        .at(-1) ??
      snapshot.orders
        .filter((order) =>
          [order.clientId, order.sent[41], ...exchangeIds(order)].some((id) =>
            normalize(id).includes(key),
          ),
        )
        .at(-1));
  useEffect(() => {
    if (key && selected && !pinned) setPinned(selected.id);
  }, [key, selected?.id, pinned]);
  return (
    <section className="verification-workspace" data-mobile-pane={mobilePane}>
      <header className="verification-toolbar">
        <div className="fix-title">
          <h1>Trace</h1>
          <SimulationClock status={status} offline={offline} />
        </div>
        <div className="verification-counts">
          <Badge tone="blue">{snapshot.sent} Sent</Badge>
          <Badge tone="green">{snapshot.passed} Passed</Badge>
          <Badge tone="red">{snapshot.failed} Failed</Badge>
          <Badge tone="amber">{snapshot.waiting} Waiting</Badge>
        </div>
      </header>
      <div className="verification-selection">
        <label htmlFor="verification-order">Client / exchange order ID</label>
        <SearchField
          label="Client / exchange order ID"
          id="verification-order"
          placeholder="Paste a client order ID or exchange order ID"
          value={key ? query : (selected?.clientId ?? "")}
          onFocus={(event) => event.target.select()}
          onChange={(event) => {
            const value = event.target.value;
            setQuery(value);
            setPinned("");
            if (!value.trim() && location.search) {
              const url = new URL(location.href);
              url.searchParams.delete("order");
              history.replaceState(history.state, "", url);
            }
          }}
        />
        <ErrorNotice message={connectionError} />
      </div>
      <nav className="verification-mobile-tabs" aria-label="Order evidence">
        {[
          ["sent", "Sent"],
          ["exchange", "In the exchange"],
          ["returned", "Returned"],
        ].map(([value, label]) => (
          <button
            key={value}
            aria-pressed={mobilePane === value}
            onClick={() => setMobilePane(value)}
          >
            {label}
          </button>
        ))}
      </nav>
      <div className="verification-columns" key={selected?.id}>
        <article data-pane="sent">
          <header>
            <span>01</span>
            <h2>Sent</h2>
            <small>{selected?.session ?? "Client request"}</small>
          </header>
          <div className="verification-panel-body">
            {selected ? (
              <>
                <h3>{selected.clientId}</h3>
                <KeyValueList values={selected.sent} />
              </>
            ) : (
              <p>
                {key
                  ? "No matching orders. Check the client or exchange order ID."
                  : "No orders yet. Submit an order from the Order Dashboard to see its evidence."}
              </p>
            )}
          </div>
        </article>
        <article data-pane="exchange">
          <header>
            <span>02</span>
            <h2>In The Exchange</h2>
            <small>Exchange evidence</small>
          </header>
          <div className="verification-panel-body">
            {selected?.exchange ? (
              <>
                {selected.currentStateError && (
                  <p className="verification-error">
                    {selected.currentStateError}
                  </p>
                )}
                <details open>
                  <summary>
                    {selected.currentExchange
                      ? "Current exchange state"
                      : "State after this command"}
                  </summary>
                  <KeyValueList
                    values={Object.fromEntries(
                      Object.entries(
                        selected.currentExchange?.current ??
                          selected.exchange.receipt.after,
                      ).filter(([key]) => key !== "priceLevelOrderIds"),
                    )}
                  />
                </details>
                <details>
                  <summary>Processing trail · technical details</summary>
                  <ol className="verification-trail">
                    {selected.exchange.receipt.steps.map((step, index) => (
                      <li key={index}>
                        <strong>{step.stage}</strong>
                        <span>{step.responsibility}</span>
                        {step.reason !== 0 && (
                          <small>
                            {engineReason(step.reason, step.responsibility)}
                          </small>
                        )}
                      </li>
                    ))}
                  </ol>
                </details>
                {selected.currentExchange && (
                  <>
                    <h3>Execution trail</h3>
                    <ol className="verification-trail">
                      {selected.currentExchange.lifecycle.map(
                        (event, index) => (
                          <li key={index}>
                            <strong>
                              {(
                                {
                                  "0": "Accepted",
                                  F: "Trade",
                                  "4": "Cancelled",
                                  "5": "Replaced",
                                  "8": "Rejected",
                                } as Record<string, string>
                              )[event.execution] ??
                                `Execution ${event.execution}`}
                            </strong>
                            <span>
                              Filled {event.cumQty} · remaining{" "}
                              {event.leavesQty}
                            </span>
                          </li>
                        ),
                      )}
                    </ol>
                  </>
                )}
              </>
            ) : (
              <p>
                {selected
                  ? "Waiting for the engine receipt. Missing evidence cannot pass."
                  : "Validation decisions, quantities, queue position and trigger membership appear here."}
              </p>
            )}
          </div>
        </article>
        <article data-pane="returned">
          <header>
            <span>03</span>
            <h2>Returned</h2>
            <small>Actual FIX reports</small>
          </header>
          <div className="verification-panel-body">
            {selected ? (
              <>
                <div
                  className={`verification-outcome ${selected.status.toLowerCase()}`}
                >
                  <strong>{selected.status}</strong>
                  <p>
                    {selected.status === "PASS"
                      ? "FIX reports and exchange evidence agree at this command checkpoint."
                      : selected.status === "WAITING"
                        ? "Awaiting FIX reports and exchange evidence."
                        : "Evidence did not satisfy the declared outcome."}
                  </p>
                  {selected.errors.map((item, index) => (
                    <p key={index}>
                      {readableError(item, selected.exchange?.receipt.steps)}
                    </p>
                  ))}
                </div>
                {selected.returned.map((report, index) => (
                  <details
                    key={index}
                    open={index === selected.returned.length - 1}
                  >
                    <summary>
                      Report {index + 1} · {orderStatus(report[39])}
                    </summary>
                    <KeyValueList values={report} />
                  </details>
                ))}
              </>
            ) : (
              <p>
                Actual execution reports stay separate from expected values.
                Later fills remain visible after a checkpoint passes.
              </p>
            )}
          </div>
        </article>
      </div>
    </section>
  );
}
