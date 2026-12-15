import { expect, it } from "vitest";
import { sessionOrders } from "./sessionOrders";
import type { TradingJob } from "../shared/hooks/useTradingData";
import type { Trace } from "../shared/hooks/useOrderEvidence";
it("shows the exact scheduled slice quantities and replaces a sent slice without duplicates", () => {
  const job: TradingJob = {
    id: "job",
    status: "SCHEDULED",
    error: "",
    submittedQuantity: 0,
    children: [],
    slices: [
      { at: 1000, quantity: 75 },
      { at: 61000, quantity: 50 },
    ],
    order: {
      session: "Sa",
      symbol: "TCS",
      side: "1",
      quantity: 125,
      priceType: "LIMIT",
      price: "100.05",
      lifetime: "DAY",
    },
  };
  let rows = sessionOrders([], [job], [], "Sa");
  expect(rows.map((row) => row.metadata?.qty)).toEqual([75, 50]);
  expect(rows.every((row) => row.schedule?.isPending)).toBe(true);
  expect(rows[0].metadata?.price).toBe(10005);
  expect(sessionOrders([], [job], [], "Re")).toEqual([]);
  const trace: Trace = {
    id: "child",
    clientId: "order-1",
    session: "Sa",
    status: "PASS",
    sent: {},
    returned: [{ 35: "8", 37: "42", 39: "0", 151: "75" }],
    errors: [],
  };
  job.children = ["child"];
  job.submittedQuantity = 75;
  rows = sessionOrders([], [job], [trace], "Sa");
  expect(rows[0].state.orderId).toBe(42);
  expect(rows[0].schedule?.isPending).toBe(false);
  const actual = { state: rows[0].state, metadata: rows[0].metadata };
  rows = sessionOrders([actual], [job], [trace], "Sa");
  expect(rows).toHaveLength(2);
  expect(rows[0]).toEqual(actual);
  job.status = "STOPPED";
  expect(sessionOrders([actual], [job], [trace], "Sa")).toHaveLength(1);
});
