import { useState } from "react";
import { expect, it, vi } from "vitest";
import { fireEvent, render, screen } from "@testing-library/react";
import { WindowStep } from "./WindowStep";
import { loadDesignPreview } from "../../preview";
import { useWorkspace } from "../../shared/store/store";
vi.mock("../../shared/components/Charts", () => ({
  ComparisonChart: ({ bounds }: { bounds: number[] }) => (
    <div data-testid="chart-window">{bounds.join(",")}</div>
  ),
}));

it("keeps both dropdowns and chart bounds synchronized with slider handles", () => {
  vi.stubGlobal(
    "ResizeObserver",
    class {
      observe() {}
      unobserve() {}
      disconnect() {}
    },
  );
  loadDesignPreview();
  const replay = useWorkspace.getState().replay!;
  function Harness() {
    const [window, setWindow] = useState<[number, number]>([
      replay.start,
      replay.end,
    ]);
    return <WindowStep replay={replay} window={window} onChange={setWindow} />;
  }
  const { container } = render(<Harness />);
  const shades = () => container.querySelectorAll(".window-shading > div");
  expect(shades()).toHaveLength(0);
  screen.getByRole("slider", { name: "Window start" }).focus();
  fireEvent.keyDown(screen.getByRole("slider", { name: "Window start" }), {
    key: "ArrowRight",
  });
  screen.getByRole("slider", { name: "Window end" }).focus();
  fireEvent.keyDown(screen.getByRole("slider", { name: "Window end" }), {
    key: "ArrowLeft",
  });
  expect(screen.getByLabelText("Start Time")).toHaveValue(
    String(replay.start + replay.intervalMs),
  );
  expect(screen.getByLabelText("End Time")).toHaveValue(
    String(replay.end - replay.intervalMs),
  );
  expect(screen.getAllByTestId("chart-window")).toHaveLength(1);
  expect(screen.getByTestId("chart-window")).toHaveTextContent(
    `${replay.start},${replay.end}`,
  );
  expect(screen.getByRole("slider", { name: "Window start" })).toHaveAttribute(
    "aria-valuenow",
    "1",
  );
  expect(screen.getByRole("slider", { name: "Window end" })).toHaveAttribute(
    "aria-valuenow",
    String((replay.end - replay.start) / replay.intervalMs - 1),
  );
  fireEvent.change(screen.getByLabelText("Start Time"), {
    target: { value: String(replay.start + replay.intervalMs * 2) },
  });
  expect(screen.getByRole("slider", { name: "Window start" })).toHaveAttribute(
    "aria-valuenow",
    "2",
  );
  expect(shades()).toHaveLength(2);
  fireEvent.change(screen.getByLabelText("End Time"), {
    target: { value: String(replay.end) },
  });
  fireEvent.change(screen.getByLabelText("Start Time"), {
    target: { value: String(replay.start) },
  });
  expect(shades()).toHaveLength(0);
  const start = replay.start + 12 * replay.intervalMs;
  const end = start + 240 * 60000;
  fireEvent.change(screen.getByLabelText("Start Time"), {
    target: { value: String(start) },
  });
  fireEvent.change(screen.getByLabelText("End Time"), {
    target: { value: String(end) },
  });
  expect(screen.getByLabelText("Window end")).toHaveAttribute(
    "aria-valuetext",
    "14:15 IST",
  );
  expect(shades()[0]).toHaveStyle({ width: "16%" });
  expect(shades()[1]).toHaveStyle({ width: "20%" });
  fireEvent.change(screen.getByLabelText("End Time"), {
    target: { value: String(start + replay.intervalMs) },
  });
  expect(screen.getByLabelText("Window end")).toHaveAttribute(
    "aria-valuetext",
    "10:20 IST",
  );
  expect(screen.getByTestId("chart-window")).toHaveTextContent(
    `${replay.start},${replay.end}`,
  );
  const axis = screen.getByLabelText("Visible chart range in IST");
  expect(axis).toHaveTextContent("09:15 IST");
  expect(axis).toHaveTextContent("15:30 IST");
  expect(screen.queryByText("Reset to full day")).not.toBeInTheDocument();
  expect(
    screen.queryByText(/longest continuous shared window/),
  ).not.toBeInTheDocument();
  expect(
    screen.queryByText(/All selected instruments have a candle/),
  ).not.toBeInTheDocument();
});
