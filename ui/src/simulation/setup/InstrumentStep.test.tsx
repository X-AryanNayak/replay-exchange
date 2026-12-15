import { useState } from "react";
import { it, expect, vi, afterEach } from "vitest";
import { render, screen, fireEvent, waitFor } from "@testing-library/react";
import { InstrumentStep } from "./InstrumentStep";
import { downloadDays } from "../../shared/lib/format";
import type { InstrumentRow } from "../../types";
afterEach(() => {
  vi.restoreAllMocks();
  vi.unstubAllGlobals();
});
it("keeps historical CSV dates out of the download calendar and exposes row errors outside the table", async () => {
  vi.spyOn(Date, "now").mockReturnValue(
    Date.parse("2026-12-15T09:00:00+05:30"),
  );
  vi.stubGlobal(
    "ResizeObserver",
    class {
      observe() {}
      unobserve() {}
      disconnect() {}
    },
  );
  vi.stubGlobal(
    "fetch",
    vi.fn(
      async (url: string) =>
        new Response(
          JSON.stringify(
            url.includes("holidays")
              ? ["2026-12-14"]
              : url.includes("yahoo-status")
                ? { available: true }
                : {
                    instrument: {
                      symbol: "TCS",
                      segment: "CASH",
                      tickSize: 10,
                      lotSize: 1,
                      underlying: "TCS",
                    },
                    candles: [{ ts: Date.parse("2019-03-01T09:15:00+05:30") }],
                    errors: ["Invalid checkpoint close"],
                    uploadId: null,
                  },
          ),
        ),
    ),
  );
  function Harness() {
    const [day, setDay] = useState(downloadDays([])[0]),
      [interval, setInterval] = useState(1),
      [rows, setRows] = useState<InstrumentRow[]>([]);
    return (
      <>
        <output>{day}</output>
        <InstrumentStep
          day={day}
          onDay={setDay}
          interval={interval}
          onInterval={setInterval}
          rows={rows}
          setRows={setRows}
          onError={vi.fn()}
        />
      </>
    );
  }
  render(<Harness />);
  fireEvent.change(screen.getByLabelText("Upload historical CSV files"), {
    target: { files: [new File(["sample"], "TCS.csv", { type: "text/csv" })] },
  });
  const trigger = await screen.findByRole("button", {
    name: "TCS: Needs attention",
  });
  expect(screen.getByRole("status")).toHaveTextContent("2026-12-14");
  expect(screen.queryByLabelText("Edit TCS")).toBeNull();
  fireEvent.pointerEnter(trigger);
  const tip = await screen.findByText("Invalid checkpoint close");
  expect(tip.closest("table")).toBeNull();
  fireEvent.pointerLeave(trigger);
  await waitFor(() =>
    expect(screen.queryByText("Invalid checkpoint close")).toBeNull(),
  );
  fireEvent.focus(trigger);
  expect(await screen.findByText("Invalid checkpoint close")).toBeVisible();
  fireEvent.blur(trigger);
  fireEvent.click(screen.getByLabelText("Remove TCS"));
  fireEvent.mouseDown(screen.getByRole("tab", { name: "5 minute" }), {
    button: 0,
    ctrlKey: false,
  });
  const picker = await screen.findByRole("button", { name: "Trading Date" });
  await waitFor(() => expect(picker).toHaveTextContent("11 Dec 2026"));
  fireEvent.click(picker);
  expect(screen.getByLabelText("2026-12-14")).toBeDisabled();
  expect(screen.getByLabelText("2026-12-12")).toBeDisabled();
  expect(screen.getByLabelText("2026-12-15")).toBeDisabled();
  fireEvent.click(screen.getByLabelText("Previous month"));
  fireEvent.click(screen.getByLabelText("Previous month"));
  expect(screen.getByLabelText("Previous month")).toBeDisabled();
  expect(screen.getByLabelText("2026-10-16")).toBeDisabled();
});
