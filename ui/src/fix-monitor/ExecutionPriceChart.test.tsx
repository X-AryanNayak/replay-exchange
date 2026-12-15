import { expect, it } from "vitest";
import { render, screen } from "@testing-library/react";
import { ExecutionPriceChart } from "./ExecutionPriceChart";
import type { EngineEvent } from "../types";
it("preserves separate executions at the same timestamp with actual prices and identities", () => {
  const base = { simTimeMs: 1796356410000, lastQty: 20 };
  const { container } = render(
    <ExecutionPriceChart
      fills={
        [
          { ...base, lastPx: 132740, sequence: 1, execId: 71 },
          { ...base, lastPx: 132750, sequence: 2, execId: 72 },
        ] as EngineEvent[]
      }
    />,
  );
  const points = container.querySelectorAll("circle");
  expect(points).toHaveLength(2);
  expect(points[0].getAttribute("cx")).toBe(points[1].getAttribute("cx"));
  expect(points[0].getAttribute("cy")).not.toBe(points[1].getAttribute("cy"));
  expect(screen.getByText(/ExecID 71 ·/)).toBeInTheDocument();
  expect(screen.getByText(/ExecID 72 ·/)).toBeInTheDocument();
  expect(container.querySelectorAll("rect")).toHaveLength(2);
});
