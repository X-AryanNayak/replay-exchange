import { orderStatus } from "../lib/orderLabels";
const labels: Record<string, string> = {
  "1": "Account",
  "6": "Average fill price · ₹",
  "11": "Client order ID",
  "14": "Filled quantity",
  "17": "Execution ID",
  "31": "Last fill price · ₹",
  "32": "Last fill quantity",
  "35": "Message type",
  "37": "Order ID",
  "38": "Total quantity",
  "39": "Order status",
  "40": "Price type",
  "41": "Original client ID",
  "44": "Limit price · ₹",
  "54": "Side",
  "55": "Instrument",
  "59": "Lifetime",
  "60": "Transaction time · UTC",
  "150": "Execution type",
  "151": "Remaining quantity",
  avgPxPaise: "Average fill price · ₹",
  pricePaise: "Limit price · ₹",
  cumQty: "Filled quantity",
  leavesQty: "Remaining quantity",
  quantity: "Total quantity",
  orderId: "Order ID",
  currentClientKey: "Internal client key",
  queuePosition: "Queue position",
  hasSeenClientId: "Request received",
  hasOrderRecord: "Order recorded",
  isActive: "Active order",
  isInOrderBook: "Resting in order book",
  isInStopQueue: "Waiting for trigger",
  status: "Order status",
};
const codes: Record<string, Record<string, string>> = {
  "35": {
    D: "New order",
    G: "Modify",
    F: "Cancel",
    "8": "Execution report",
    "9": "Cancel rejected",
    A: "Logon",
    "0": "Heartbeat",
  },
  "40": {
    "1": "Market",
    "2": "Limit",
    "3": "Stop",
    "4": "Stop limit",
    J: "Market if touched",
  },
  "54": { "1": "Buy", "2": "Sell" },
  "59": {
    "0": "Day",
    "1": "Good till cancelled",
    "3": "Immediate or cancel",
    "4": "Fill or kill",
    "6": "Good till date",
  },
  "150": {
    "0": "Accepted",
    F: "Trade",
    "4": "Cancelled",
    "5": "Replaced",
    "8": "Rejected",
  },
};
function display(key: string, value: unknown) {
  const raw = String(value);
  if (key.endsWith("Paise")) return (Number(value) / 100).toFixed(2);
  if (key === "39" || key === "status") return orderStatus(raw);
  if (typeof value === "boolean") return value ? "Yes" : "No";
  return codes[key]?.[raw] ?? raw;
}
/** Human-readable evidence with the unchanged original keys and values available for protocol inspection. */
export function KeyValueList({ values }: { values: Record<string, unknown> }) {
  return (
    <>
      <dl className="verification-tags">
        {Object.entries(values).map(([key, value]) => (
          <div key={key}>
            <dt title={key}>
              {labels[key] ?? key.replace(/([a-z])([A-Z])/g, "$1 $2")}
            </dt>
            <dd>{display(key, value)}</dd>
          </div>
        ))}
      </dl>
      <details className="raw-evidence">
        <summary>Original fields and values</summary>
        <pre>{JSON.stringify(values, null, 2)}</pre>
      </details>
    </>
  );
}
