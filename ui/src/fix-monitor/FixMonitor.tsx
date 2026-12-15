import { SimulationClock } from "../shared/components/SimulationClock";
import { useTradingData } from "../shared/hooks/useTradingData";
import { useOrderEvidence } from "../shared/hooks/useOrderEvidence";
import { sessionOrders, type SessionOrder } from "./sessionOrders";
import { IconButton } from "../shared/components/IconButton";
import { Metric } from "../shared/components/Metric";
import { SearchField } from "../shared/components/SearchField";
import { CopyFeedback } from "../shared/components/CopyFeedback";
import { dashboardPageSize } from "../shared/components/Pagination";
import { useEffect, useState } from "react";
import * as Tabs from "@radix-ui/react-tabs";
import { ChevronLeft, ChevronRight, Network, FileCode2 } from "lucide-react";
import type { ColumnDef } from "@tanstack/react-table";
import { useWorkspace } from "../shared/store/store";
import { request } from "../shared/lib/api";
import {
  money,
  number,
  time,
  statusName,
  executionName,
} from "../shared/lib/format";
import {
  Badge,
  Button,
  ErrorNotice,
  EmptyState,
} from "../shared/components/ui";
import { DataTable } from "../shared/components/DataTable";
import { ExecutionPriceChart } from "./ExecutionPriceChart";
import { engineReason } from "../shared/lib/orderLabels";
import type { FixSession, OrderView, EngineEvent, Page } from "../types";
type Message = Record<string, unknown>;
const messageSequence = (row: Message) =>
  row.seqNum ?? String(row.raw ?? "").match(/(?:^|\x01|\|)34=(\d+)/)?.[1];
const value = (item: unknown) =>
  item === undefined || item === null || item === "" ? "—" : String(item);
/** Read-only investigation hierarchy: sessions, filtered reports, then a single immutable order timeline. */
export function FixMonitor({ isPreview = false }: { isPreview?: boolean }) {
  const trading = useTradingData(isPreview);
  const evidence = useOrderEvidence(isPreview);
  const sessions = useWorkspace((state) => state.sessions);
  const connection = useWorkspace((state) => state.fixConnection);
  const [sessionId, setSessionId] = useState<number | null>(null);
  const [order, setOrder] = useState<OrderView | null>(null);
  const [query, setQuery] = useState("");
  const [results, setResults] = useState<OrderView[] | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [isSearching, setIsSearching] = useState(false);
  const [tab, setTab] = useState("orders");
  const [page, setPage] = useState<Page<OrderView | EngineEvent | Message>>({
    items: [],
    total: 0,
    offset: 0,
    limit: 100,
  });
  const selectedSession = sessions.find((item) => item.id === sessionId);
  // REST pages are authoritative after reconnect. A bounded poll avoids re-querying on every 250ms delta.
  useEffect(() => {
    if (sessionId === null || order || isPreview) return;
    const controller = new AbortController();
    let isDisposed = false;
    let timer: ReturnType<typeof setTimeout>;
    const refresh = async () => {
      try {
        // Fetch every page before applying shared column filters/sorts, so matching rows are never hidden on another page.
        const items: (OrderView | EngineEvent | Message)[] = [];
        let total = 0;
        do {
          const data = await request<Page<OrderView | EngineEvent | Message>>(
            `/api/fix/sessions/${sessionId}/${tab}?offset=${items.length}&limit=1000`,
            { signal: controller.signal },
          );
          items.push(...data.items);
          total = data.total;
          if (!data.items.length) break;
        } while (items.length < total && !isDisposed);
        const data = { items, total, offset: 0, limit: 1000 };
        if (!isDisposed) {
          setPage(data);
          setError(null);
        }
      } catch (error) {
        if (!isDisposed) setError((error as Error).message);
      } finally {
        if (!isDisposed) timer = setTimeout(refresh, 2000);
      }
    };
    setPage({ items: [], total: 0, offset: 0, limit: 100 });
    void refresh();
    return () => {
      isDisposed = true;
      controller.abort();
      clearTimeout(timer);
    };
  }, [sessionId, tab, order, isPreview]);
  const search = async () => {
    if (!query.trim()) return;
    setIsSearching(true);
    setError(null);
    try {
      const matches = await request<OrderView[]>(
        "/api/fix/search?q=" + encodeURIComponent(query.trim()),
      );
      setResults(matches);
      setOrder(matches.length === 1 ? matches[0] : null);
    } catch (error) {
      setError((error as Error).message);
    } finally {
      setIsSearching(false);
    }
  };
  const sessionColumns: ColumnDef<FixSession>[] = [
    {
      header: "Session",
      accessorFn: (row) => row.configuration.name,
      cell: ({ row }) => (
        <div className="symbol-cell">
          <span className="session-icon">
            <Network size={18} />
          </span>
          <div>
            <strong>{value(row.original.configuration.name)}</strong>
            <small>
              {value(row.original.configuration["sender-comp-id"])} /{" "}
              {value(row.original.configuration["target-comp-id"])}
            </small>
          </div>
        </div>
      ),
    },
    {
      header: "Version",
      accessorFn: (row) => row.configuration["fix-version"],
      cell: ({ row }) => (
        <Badge>FIX {value(row.original.configuration["fix-version"])}</Badge>
      ),
    },
    {
      header: "Connection",
      accessorFn: (row) => row.telemetry.state,
      cell: ({ row }) => (
        <Badge
          tone={
            ["ACTIVE", "CONNECTED"].includes(
              String(row.original.telemetry.state),
            )
              ? "green"
              : "neutral"
          }
        >
          {value(row.original.telemetry.state)}
        </Badge>
      ),
    },
    {
      header: "Seq in / out",
      accessorFn: (row) =>
        `${row.telemetry.inSeqNum ?? ""} / ${row.telemetry.outSeqNum ?? ""}`,
      cell: ({ row }) => (
        <span
          className="numeric"
          title="Not reported means sequence telemetry is unavailable"
        >
          {row.original.telemetry.inSeqNum == null
            ? "Not reported"
            : value(row.original.telemetry.inSeqNum)}{" "}
          /{" "}
          {row.original.telemetry.outSeqNum == null
            ? "Not reported"
            : value(row.original.telemetry.outSeqNum)}
        </span>
      ),
    },
    {
      header: "Heartbeat",
      accessorFn: (row) => Number(row.configuration["heartbeat-s"]),
      cell: ({ row }) => (
        <span className="numeric">
          {value(row.original.configuration["heartbeat-s"])}s
        </span>
      ),
    },
    {
      header: "Last activity",
      accessorFn: (row) =>
        row.telemetry.lastActivity
          ? time(Number(row.telemetry.lastActivity), true)
          : "",
      cell: ({ row }) =>
        row.original.telemetry.lastActivity
          ? time(Number(row.original.telemetry.lastActivity), true)
          : "—",
    },
    ...["total", "open", "filled", "cancelled", "rejected"].map((key) => ({
      header: key[0].toUpperCase() + key.slice(1),
      id: key,
      accessorFn: (row: FixSession) => row.counters[key] ?? 0,
      cell: ({ row }: { row: { original: FixSession } }) => (
        <span className="numeric">
          {number(row.original.counters[key] ?? 0)}
        </span>
      ),
    })),
  ];
  const orderColumns: ColumnDef<SessionOrder>[] = [
    {
      header: "Order ID",
      accessorFn: (row) => (row.schedule?.isPending ? "" : row.state.orderId),
      cell: ({ row }) => (
        <strong className="text-blue numeric">
          {row.original.schedule?.isPending
            ? "—"
            : row.original.state.orderId < 0
              ? "NONE"
              : row.original.state.orderId}
        </strong>
      ),
    },
    {
      header: "Status",
      accessorFn: (row) =>
        row.schedule?.isPending
          ? row.schedule.status
          : statusName(row.state.ordStatus),
      cell: ({ row }) => (
        <Badge
          tone={
            row.original.state.ordStatus === 50
              ? "green"
              : row.original.state.ordStatus === 56
                ? "red"
                : "neutral"
          }
        >
          {row.original.schedule?.isPending
            ? row.original.schedule.status
            : statusName(row.original.state.ordStatus)}
        </Badge>
      ),
    },
    {
      header: "Client ID",
      accessorFn: (row) => row.metadata?.clOrdId ?? row.state.clOrdIdHash,
      cell: ({ row }) => {
        const id = value(
          row.original.metadata?.clOrdId ?? row.original.state.clOrdIdHash,
        );
        return (
          <span title={id}>{id.length > 16 ? `…${id.slice(-8)}` : id}</span>
        );
      },
    },
    {
      header: "Symbol",
      accessorFn: (row) => row.metadata?.symbol,
      cell: ({ row }) => value(row.original.metadata?.symbol),
    },
    {
      header: "Side",
      accessorFn: (row) =>
        String(row.metadata?.side) === "1"
          ? "Buy"
          : String(row.metadata?.side) === "2"
            ? "Sell"
            : "",
      cell: ({ row }) => (
        <span
          className={
            String(row.original.metadata?.side) === "1"
              ? "text-green"
              : "text-red"
          }
        >
          {String(row.original.metadata?.side) === "1"
            ? "Buy"
            : String(row.original.metadata?.side) === "2"
              ? "Sell"
              : "—"}
        </span>
      ),
    },
    {
      header: "Type / TIF",
      accessorFn: (row) =>
        `${row.metadata?.ordType ?? ""} / ${row.metadata?.tif ?? ""}`,
      cell: ({ row }) =>
        (
          ({
            "1": "Market",
            "2": "Limit",
            "3": "Stop",
            "4": "Stop limit",
            J: "Market if touched",
          }) as Record<string, string>
        )[String(row.original.metadata?.ordType)] +
        " / " +
        (
          {
            "0": "Day",
            "1": "Good till cancelled",
            "3": "Immediate or cancel",
            "4": "Fill or kill",
            "6": "Good till date",
          } as Record<string, string>
        )[String(row.original.metadata?.tif)],
    },
    {
      header: "ExecInst",
      accessorFn: (row) => row.metadata?.execInst ?? "None",
      cell: ({ row }) => value(row.original.metadata?.execInst || "None"),
    },
    {
      header: "Qty",
      accessorFn: (row) => Number(row.metadata?.qty),
      cell: ({ row }) => value(row.original.metadata?.qty),
    },
    {
      header: "Price",
      accessorFn: (row) =>
        row.metadata?.price == null ? "" : Number(row.metadata.price) / 100,
      cell: ({ row }) =>
        row.original.metadata?.price
          ? money(Number(row.original.metadata.price) / 100)
          : "—",
    },
    {
      header: "Filled",
      accessorFn: (row) => row.state.cumQty,
      cell: ({ row }) => number(row.original.state.cumQty),
    },
    {
      header: "Leaves",
      accessorFn: (row) => row.state.leavesQty,
      cell: ({ row }) => number(row.original.state.leavesQty),
    },
    {
      header: "Avg price",
      accessorFn: (row) => (row.state.cumQty ? row.state.avgPx / 100 : ""),
      cell: ({ row }) =>
        row.original.state.cumQty ? money(row.original.state.avgPx / 100) : "—",
    },
    {
      header: "Time · IST",
      accessorFn: (row) => time(row.state.simTimeMs, true),
      cell: ({ row }) => time(row.original.state.simTimeMs, true),
    },
  ];
  const executionColumns: ColumnDef<EngineEvent>[] = [
    { header: "Exec ID", accessorKey: "execId" },
    { header: "Order ID", accessorKey: "orderId" },
    {
      header: "Event",
      accessorFn: (row) => executionName(row.execType),
      cell: ({ row }) => executionName(row.original.execType),
    },
    { header: "Last qty", accessorKey: "lastQty" },
    {
      header: "Last price",
      accessorFn: (row) => (row.lastQty ? row.lastPx / 100 : ""),
      cell: ({ row }) =>
        row.original.lastQty ? money(row.original.lastPx / 100) : "—",
    },
    {
      header: "Status",
      accessorFn: (row) => statusName(row.ordStatus),
      cell: ({ row }) => (
        <Badge
          tone={
            row.original.ordStatus === 50
              ? "green"
              : row.original.ordStatus === 56
                ? "red"
                : "neutral"
          }
        >
          {statusName(row.original.ordStatus)}
        </Badge>
      ),
    },
    {
      header: "Time · IST",
      accessorFn: (row) => time(row.simTimeMs, true),
      cell: ({ row }) => time(row.original.simTimeMs, true),
    },
    ...(tab === "fills"
      ? [
          {
            header: "Role",
            id: "role",
            accessorFn: () => "Not reported",
            cell: () => <span className="muted">Not reported</span>,
          },
        ]
      : []),
  ];
  const messageColumns: ColumnDef<Message>[] = [
    {
      header: "Sequence",
      accessorFn: (row) => Number(messageSequence(row)),
      cell: ({ row }) => value(messageSequence(row.original)),
    },
    {
      header: "Direction",
      accessorFn: (row) => row.direction,
      cell: ({ row }) => value(row.original.direction),
    },
    {
      header: "Message type",
      accessorFn: (row) => row.msgType,
      cell: ({ row }) =>
        (
          ({
            A: "Logon",
            "0": "Heartbeat",
            "5": "Logout",
            "8": "Execution report",
            D: "New order",
            F: "Cancel",
            G: "Modify",
          }) as Record<string, string>
        )[String(row.original.msgType)] ?? value(row.original.msgType),
    },
    {
      header: "Time · IST",
      accessorFn: (row) => time(Number(row.simTimeMs), true),
      cell: ({ row }) =>
        Number(row.original.simTimeMs) > 0
          ? time(Number(row.original.simTimeMs), true)
          : "Before simulation",
    },
    {
      header: "Raw FIX",
      accessorFn: (row) => row.raw,
      cell: ({ row }) => (
        <div className="message-copy">
          <code className="raw-preview">
            {value(row.original.raw).replace(/\x01/g, " | ")}
          </code>
          <CopyFeedback
            text={String(row.original.raw ?? "")}
            label="Copy FIX Message"
          />
        </div>
      ),
    },
  ];
  const openSession = (session: FixSession) => {
    setSessionId(session.id);
    setResults(null);
    setOrder(null);
    setTab("orders");
  };
  const isOverview = sessionId === null && !order && results === null;
  return (
    <main className="fix-workspace">
      <div className="fix-topbar">
        <div className="fix-title">
          <h1>FIX Dashboard</h1>
          <SimulationClock
            status={trading.context.status}
            monitorConnected={connection === "connected"}
            offline={!!trading.pollError}
          />
        </div>
        <form
          className="fix-search"
          onSubmit={(event) => {
            event.preventDefault();
            void search();
          }}
        >
          <SearchField
            label="Search all sessions"
            placeholder="Client ID (order-…) or exchange ID (e.g. 167)"
            value={query}
            onChange={(event) => setQuery(event.target.value)}
          />
          <Button
            type="submit"
            variant="primary"
            isLoading={isSearching}
            disabled={isPreview}
          >
            Find order
          </Button>
        </form>
      </div>
      <ErrorNotice message={error} onDismiss={() => setError(null)} />
      <ErrorNotice
        message={
          trading.pollError
            ? "Scheduled orders unavailable: " + trading.pollError
            : null
        }
      />
      {!isOverview && (
        <nav className="breadcrumbs" aria-label="FIX navigation">
          <button
            onClick={() => {
              setSessionId(null);
              setOrder(null);
              setResults(null);
            }}
          >
            Sessions
          </button>
          {selectedSession && (
            <>
              <span>/</span>
              <button
                onClick={() => {
                  setOrder(null);
                  setResults(null);
                }}
              >
                {value(selectedSession.configuration.name)} · FIX{" "}
                {value(selectedSession.configuration["fix-version"])} ·{" "}
                {value(selectedSession.telemetry.state)}
              </button>
            </>
          )}
          {results && (
            <>
              <span>/</span>
              <button onClick={() => setOrder(null)}>Search results</button>
            </>
          )}
          {order && (
            <>
              <span>/</span>
              <span>Order {order.state.orderId}</span>
            </>
          )}
        </nav>
      )}
      {order ? (
        <OrderHistory order={order} isPreview={isPreview} />
      ) : results ? (
        <section className="panel">
          <div className="panel-heading">
            <h2>Search results</h2>
            <Badge>{results.length} matches</Badge>
          </div>
          <DataTable
            pageSize={dashboardPageSize}
            data={results}
            columns={orderColumns}
            onRow={setOrder}
            label="Order search results"
          />
        </section>
      ) : isOverview ? (
        <>
          <div className="fix-metrics">
            <Metric
              label="Configured sessions"
              value={String(sessions.length)}
            />
            <Metric
              label="Open orders"
              value={number(
                sessions.reduce(
                  (sum, item) => sum + (item.counters.open ?? 0),
                  0,
                ),
              )}
            />
            <Metric
              label="Filled orders"
              value={number(
                sessions.reduce(
                  (sum, item) => sum + (item.counters.filled ?? 0),
                  0,
                ),
              )}
            />
            <Metric
              label="Rejected orders"
              value={number(
                sessions.reduce(
                  (sum, item) => sum + (item.counters.rejected ?? 0),
                  0,
                ),
              )}
            />
          </div>
          <section className="panel">
            <div className="panel-heading">
              <div>
                <h2>FIX sessions</h2>
                <p>Select a session to inspect its activity.</p>
              </div>
              <Badge>Up to 10 sessions</Badge>
            </div>

            <DataTable
              pageSize={dashboardPageSize}
              emptyMessage="Waiting for session configuration. Start the market-data service to load FIX sessions."
              data={sessions}
              columns={sessionColumns}
              onRow={openSession}
              label="FIX sessions"
            />
          </section>
        </>
      ) : (
        <section className="panel session-detail">
          <Tabs.Root
            value={tab}
            onValueChange={(next) => {
              setPage({ items: [], total: 0, offset: 0, limit: 100 });
              setTab(next);
            }}
          >
            <Tabs.List className="tabs-list" aria-label="Session records">
              {[
                ["orders", "Orders"],
                ["executions", "Executions"],
                ["fills", "Fills"],
                ["messages", "Session messages"],
              ].map(([key, label]) => (
                <Tabs.Trigger key={key} value={key}>
                  {label}
                </Tabs.Trigger>
              ))}
            </Tabs.List>
          </Tabs.Root>
          {tab === "orders" ? (
            <DataTable
              key={tab}
              data={sessionOrders(
                page.items as OrderView[],
                trading.jobs.filter(
                  (job) => !job.runId || job.runId === trading.context.runId,
                ),
                evidence.snapshot.orders,
                String(selectedSession?.configuration.name ?? ""),
              )}
              columns={orderColumns}
              onRow={setOrder}
              isRowDisabled={(row) => !!row.schedule?.isPending}
              rowClassName={(row) =>
                row.schedule?.isPending ? "scheduled-order" : ""
              }
              pageSize={dashboardPageSize}
              isVirtual
              label="Session orders"
            />
          ) : tab === "messages" ? (
            <DataTable
              key={tab}
              data={page.items as Message[]}
              columns={messageColumns}
              pageSize={dashboardPageSize}
              isVirtual
              label="Session messages"
            />
          ) : (
            <DataTable
              key={tab}
              data={page.items as EngineEvent[]}
              columns={executionColumns}
              pageSize={dashboardPageSize}
              isVirtual
              label={tab}
            />
          )}
        </section>
      )}
    </main>
  );
}
/** Display exchange lifecycle transitions with copyable order identities and matching fills. */
function OrderHistory({
  order,
  isPreview,
}: {
  order: OrderView;
  isPreview: boolean;
}) {
  const [records, setRecords] = useState<Message[]>([]);
  const [error, setError] = useState<string | null>(null);
  useEffect(() => {
    if (isPreview) return;
    let isDisposed = false;
    let timer: ReturnType<typeof setTimeout>;
    const refresh = async () => {
      try {
        const data = await request<Message[]>(
          "/api/fix/orders/" + order.state.orderId + "/events",
        );
        if (!isDisposed) {
          setRecords(data);
          setError(null);
        }
      } catch (error) {
        if (!isDisposed) setError((error as Error).message);
      } finally {
        if (!isDisposed) timer = setTimeout(refresh, 2000);
      }
    };
    void refresh();
    return () => {
      isDisposed = true;
      clearTimeout(timer);
    };
  }, [order.state.orderId, isPreview]);
  const events = records.filter(
    (record) => record.eventType !== undefined,
  ) as unknown as EngineEvent[];
  const latest =
    events.filter((event) => event.eventType !== 7).at(-1) ?? order.state;
  const total = Number(order.metadata?.qty ?? latest.cumQty + latest.leavesQty);
  const fills = events.filter(
    (event) => event.eventType === 2 && event.lastQty > 0,
  );
  return (
    <div className="order-layout">
      <section className="panel lifecycle-panel">
        <div className="panel-heading">
          <div>
            <CopyOrderId
              identity={
                latest.orderId >= 0
                  ? String(latest.orderId)
                  : String(order.metadata?.clOrdId ?? latest.clOrdIdHash)
              }
            />
            <h2>
              {value(order.metadata?.symbol)}{" "}
              <span className="muted">
                {String(order.metadata?.side) === "1"
                  ? "Buy"
                  : String(order.metadata?.side) === "2"
                    ? "Sell"
                    : ""}
              </span>
            </h2>
          </div>
          <Badge
            tone={
              latest.ordStatus === 50
                ? "green"
                : latest.ordStatus === 56
                  ? "red"
                  : "neutral"
            }
          >
            {statusName(latest.ordStatus)}
          </Badge>
        </div>
        <div className="timeline">
          <div className="timeline-track">
            <h3>Lifecycle</h3>
            <ErrorNotice message={error} onDismiss={() => setError(null)} />
            {events.map((record, index) => {
              const kind =
                record.eventType === 7
                  ? "Rejection"
                  : ((
                      {
                        48: "Arrival",
                        53: "Modification",
                        56: "Rejection",
                        52: "Cancellation",
                        70: "Fill",
                        67: "Expiry",
                        73: "Status",
                        68: "Restatement",
                      } as Record<number, string>
                    )[record.execType] ?? executionName(record.execType));
              const tone =
                kind === "Fill"
                  ? "green"
                  : kind === "Rejection"
                    ? "red"
                    : kind === "Modification"
                      ? "amber"
                      : kind === "Arrival"
                        ? "blue"
                        : "neutral";
              const identity =
                record.orderId >= 0
                  ? String(record.orderId)
                  : String(order.metadata?.clOrdId ?? record.clOrdIdHash);
              return (
                <div
                  className={`timeline-node lifecycle-${tone}`}
                  key={`${record.sequence}-${index}`}
                >
                  <i aria-hidden="true" />
                  <div className="timeline-heading">
                    <strong>{kind}</strong>
                    <span className="numeric">
                      {time(record.simTimeMs, true)}
                    </span>
                  </div>
                  {kind === "Fill" ? (
                    <div className="copy-order-id">
                      <span>Execution ID {record.execId}</span>
                      <CopyFeedback
                        text={String(record.execId)}
                        label={`Copy Execution ID ${record.execId}`}
                      />
                    </div>
                  ) : (
                    <CopyOrderId identity={identity} />
                  )}
                  {record.lastQty > 0 && (
                    <p>
                      {number(record.lastQty)} @ {money(record.lastPx / 100)}
                    </p>
                  )}
                  {kind === "Cancellation" && !record.rejectCode && (
                    <small className="muted">
                      {String(order.metadata?.tif) === "3"
                        ? "IOC cancels any unfilled quantity immediately."
                        : String(order.metadata?.tif) === "4"
                          ? "Fill or kill requires the full quantity immediately."
                          : String(order.metadata?.ordType) === "1"
                            ? "Market orders cannot rest. Any unfilled quantity is cancelled."
                            : null}
                    </small>
                  )}
                  {record.rejectCode > 0 && (
                    <small className="muted">
                      {engineReason(record.rejectCode)}
                    </small>
                  )}
                </div>
              );
            })}
            {!events.length && !error && (
              <p className="muted">Loading order history…</p>
            )}
          </div>
        </div>
      </section>
      <aside className="panel fill-plot">
        <div className="panel-heading">
          <div>
            <h2>Fill prices</h2>
            <p>Execution Price and Quantity · Hover for ExecID</p>
          </div>
        </div>
        <div className="fill-progress">
          <div>
            <strong>{number(latest.cumQty)} filled</strong>
            <span>{number(latest.leavesQty)} remaining</span>
          </div>
          <progress
            max={total || 1}
            value={latest.cumQty}
            aria-label="Filled quantity"
          />
          <small>
            Average fill ₹{latest.cumQty ? money(latest.avgPx / 100) : "—"}
          </small>
        </div>
        {fills.length ? (
          <ExecutionPriceChart fills={fills} />
        ) : (
          <EmptyState
            title="No fills yet"
            description="Executed prices will appear here after the first trade."
          />
        )}
      </aside>
    </div>
  );
}
/** Copy an order identity and display the verification hint only after a successful copy. */
function CopyOrderId({ identity }: { identity: string }) {
  return (
    <div className="copy-order-id">
      <span>Order ID {identity}</span>
      <CopyFeedback
        text={identity}
        label={`Copy Order ID ${identity}`}
        success="Copied — this order ID can be searched on the order verification dashboard"
      />
    </div>
  );
}
