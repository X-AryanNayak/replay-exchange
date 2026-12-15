import { describe, it, expect, vi } from "vitest";
import { render, screen, fireEvent, waitFor } from "@testing-library/react";
import { FixMonitor } from "./FixMonitor";
import { useWorkspace } from "../shared/store/store";
import { request } from "../shared/lib/api";
vi.mock("../shared/lib/api", () => ({ request: vi.fn() }));
vi.mock("../shared/components/Charts", () => ({ MarketChart: () => null }));
vi.mock("../shared/components/DataTable", () => ({
  DataTable: ({ data, columns, onRow, label }: any) => (
    <table aria-label={label}>
      <tbody>
        {data.map((row: any, index: number) => (
          <tr key={index} onClick={() => onRow?.(row)}>
            {columns.map((column: any, columnIndex: number) => (
              <td key={columnIndex}>
                {column.cell ? column.cell({ row: { original: row } }) : null}
              </td>
            ))}
          </tr>
        ))}
      </tbody>
    </table>
  ),
}));
describe("FIX tab transitions", () => {
  it("clears incompatible rows immediately and never opens execution drawers", async () => {
    useWorkspace.getState().set({
      sessions: [
        {
          id: 1,
          configuration: { name: "Sa" },
          telemetry: {},
          counters: {},
        },
      ],
    });
    const event = {
      orderId: 12,
      execId: 7,
      simTimeMs: 1,
      execType: 70,
      ordStatus: 50,
      lastQty: 1,
      lastPx: 10000,
      cumQty: 1,
      leavesQty: 0,
      avgPx: 10000,
    };
    vi.mocked(request).mockResolvedValueOnce({
      items: [{ state: event, metadata: { symbol: "TCS", side: 1 } }],
      total: 1,
    });
    render(<FixMonitor />);
    fireEvent.click(screen.getByText("Sa"));
    await waitFor(() =>
      expect(
        screen.getByRole("table", { name: "Session orders" }).textContent,
      ).toContain("TCS"),
    );
    vi.mocked(request).mockResolvedValueOnce({ items: [event], total: 1 });
    fireEvent.mouseDown(screen.getByRole("tab", { name: "Executions" }), {
      button: 0,
      ctrlKey: false,
    });
    await waitFor(() =>
      expect(
        screen
          .getByRole("table", { name: "executions" })
          .querySelectorAll("tr"),
      ).toHaveLength(1),
    );
    fireEvent.click(
      screen.getByRole("table", { name: "executions" }).querySelector("tr")!,
    );
    expect(screen.queryByRole("dialog")).not.toBeInTheDocument();
    vi.mocked(request).mockImplementation(() => new Promise(() => {}));
    fireEvent.mouseDown(screen.getByRole("tab", { name: "Orders" }), {
      button: 0,
      ctrlKey: false,
    });
    expect(
      screen
        .getByRole("table", { name: "Session orders" })
        .querySelectorAll("tr"),
    ).toHaveLength(0);
    vi.mocked(request).mockResolvedValueOnce({
      items: [{ raw: "8=FIX.4.4|35=0|", seqNum: 1, simTimeMs: 1 }],
      total: 1,
    });
    fireEvent.mouseDown(screen.getByRole("tab", { name: "Session messages" }), {
      button: 0,
      ctrlKey: false,
    });
    await waitFor(() =>
      expect(
        screen.getByRole("button", { name: "Copy FIX Message" }),
      ).toBeInTheDocument(),
    );
    const message = screen.getByText("8=FIX.4.4|35=0|");
    const copy = screen.getByRole("button", { name: "Copy FIX Message" });
    expect(message.closest(".message-copy")).toContainElement(copy);
    expect(
      message.compareDocumentPosition(copy) & Node.DOCUMENT_POSITION_FOLLOWING,
    ).toBeTruthy();
    fireEvent.click(message);
    expect(screen.queryByRole("dialog")).not.toBeInTheDocument();
  });
});

it("keeps lifecycle events and explains market cancellations without a duplicate summary", async () => {
  useWorkspace.getState().set({
    sessions: [
      { id: 1, configuration: { name: "Sa" }, telemetry: {}, counters: {} },
    ],
  });
  const event = {
    eventType: 1,
    orderId: 12,
    execId: 7,
    simTimeMs: 1,
    execType: 52,
    ordStatus: 52,
    lastQty: 0,
    cumQty: 5,
    leavesQty: 0,
    rejectCode: 0,
  };
  vi.mocked(request).mockResolvedValueOnce({
    items: [
      {
        state: event,
        metadata: { symbol: "TCS", ordType: "1", tif: "0", qty: 25 },
      },
    ],
    total: 1,
  });
  render(<FixMonitor />);
  fireEvent.click(screen.getByText("Sa"));
  const row = await screen.findByText("TCS");
  vi.mocked(request).mockResolvedValueOnce([event]);
  fireEvent.click(row);
  expect(await screen.findByText(/Market orders cannot rest/)).toBeVisible();
  expect(screen.getByText("Cancellation")).toBeVisible();
  expect(screen.getByText("Fill prices")).toBeVisible();
  expect(screen.queryByText("View in Trace")).toBeNull();
});

it("keeps monitor connectivity separate from frozen market time", async () => {
  useWorkspace.getState().set({ fixConnection: "connected", sessions: [] });
  vi.stubGlobal(
    "fetch",
    vi.fn(async (url: string) => ({
      ok: true,
      json: async () =>
        url === "/api/trading"
          ? {
              context: {
                status: {
                  state: "FROZEN",
                  clock: {
                    simTime: Date.parse("2026-12-15T09:31:35+05:30"),
                    windowStart: 1,
                  },
                },
              },
              algorithms: [],
            }
          : { sessions: {}, orders: [] },
    })),
  );
  try {
    render(<FixMonitor />);
    expect(
      await screen.findByText(/Monitor connected .*09:31:35 IST/),
    ).toBeVisible();
  } finally {
    vi.unstubAllGlobals();
  }
});
