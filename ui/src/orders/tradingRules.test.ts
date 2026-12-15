import { expect, it } from "vitest";
import { twapWindow, planTwap, getActiveOrders } from "./tradingRules";
import type { Trace } from "../shared/hooks/useOrderEvidence";
it("splits the total rather than repeating it and preserves whole lots", () => {
  const plan = planTwap(175, 25, 1000, 181000);
  expect(plan.map((slice) => slice.quantity)).toEqual([75, 50, 50]);
  expect(plan.reduce((sum, slice) => sum + slice.quantity, 0)).toBe(175);
  expect(plan.every((slice) => slice.at < 181000)).toBe(true);
  expect(planTwap(26, 25, 0, 60000)).toEqual([]);
});
it("offers only current active identities and keeps sessions separate", () => {
  const trace = (
    clientId: string,
    report: Record<string, string>,
    session = "Sa",
  ): Trace => ({
    id: clientId,
    clientId,
    session,
    status: "PASS",
    sent: { 11: clientId, 55: "TCS", 54: "1", 38: "100" },
    returned: [
      { 35: "8", 37: "7", 11: clientId, 39: "0", 151: "100", ...report },
    ],
    errors: [],
  });
  const orders = [
    trace("old", { 34: "1" }),
    trace("changed", { 34: "2", 39: "5" }),
    trace("rejected", { 34: "3", 39: "8" }),
    trace("another-session", { 34: "1" }, "Re"),
  ];
  expect(getActiveOrders(orders).map((order) => order.clientId)).toEqual([
    "changed",
    "another-session",
  ]);
  orders.push(trace("changed", { 34: "4", 39: "2", 151: "0" }));
  expect(getActiveOrders(orders).map((order) => order.clientId)).toEqual([
    "another-session",
  ]);
});

it("rolls TWAP forward on the simulation clock and preserves valid selections", () => {
  const chosen = { start: 120000, end: 360000 };
  expect(twapWindow(60000, 600000, chosen)).toEqual(chosen);
  expect(twapWindow(120000, 600000, chosen)).toEqual({
    start: 180000,
    end: 360000,
  });
  expect(twapWindow(360000, 600000, chosen)).toEqual({
    start: 420000,
    end: 600000,
  });
  expect(twapWindow(540000, 600000)).toEqual({ start: 0, end: 0 });
});
