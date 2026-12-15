import { beforeEach, afterEach, expect, it, vi } from "vitest";
import {
  fireEvent,
  render,
  screen,
  waitFor,
  cleanup,
} from "@testing-library/react";
import { MarketView } from "./MarketView";
import { loadDesignPreview } from "../../preview";
import { useWorkspace } from "../../shared/store/store";
vi.mock("../../shared/components/Charts", () => ({
  MarketChart: () => <div>Price Chart</div>,
}));
beforeEach(() => {
  loadDesignPreview();
  vi.stubGlobal(
    "fetch",
    vi.fn().mockResolvedValue({
      ok: true,
      text: async () => JSON.stringify({ events: { duration_s: 900 } }),
    }),
  );
});
afterEach(() => {
  cleanup();
  vi.unstubAllGlobals();
});

it("keeps paginated checkpoint history at both depth settings", () => {
  const status = useWorkspace.getState().status!;
  const notices = Array.from({ length: 11 }, (_, i) => ({
    ...status.notices[0],
    detail: "STOCK" + i + " target=10000",
    simTimeMs: status.clock.simTime + i,
  }));
  useWorkspace.getState().set({ status: { ...status, notices } });
  render(<MarketView isPreview />);
  const levels = () =>
    screen.getByRole("table", { name: "Bids" }).querySelectorAll("tbody tr")
      .length;
  expect(levels()).toBe(5);
  expect(
    screen.getByRole("button", { name: "Next Anchor Outcomes page" }),
  ).toBeEnabled();
  fireEvent.click(screen.getByRole("button", { name: "View More" }));
  expect(levels()).toBe(10);
  expect(screen.getByText("Checkpoint outcomes")).toBeVisible();
  expect(screen.getByText("STOCK10")).toBeVisible();
  expect(screen.getByText("STOCK9")).toBeVisible();
  expect(screen.getByRole("table", { name: "Anchor Outcomes" })).toBeVisible();
  expect(
    screen.getByRole("button", { name: "Next Anchor Outcomes page" }),
  ).toBeEnabled();
  fireEvent.click(screen.getByRole("button", { name: "View Less" }));
  expect(levels()).toBe(5);
  expect(screen.getByText("STOCK9")).toBeVisible();
  expect(
    screen.getByRole("button", { name: "Next Anchor Outcomes page" }),
  ).toBeEnabled();
});
it("keeps one empty checkpoint message in expanded depth", () => {
  const status = useWorkspace.getState().status!;
  useWorkspace.getState().set({ status: { ...status, notices: [] } });
  render(<MarketView isPreview />);
  fireEvent.click(screen.getByRole("button", { name: "View More" }));
  expect(screen.getByText("No checkpoint has completed yet.")).toBeVisible();
  expect(screen.getByRole("table", { name: "Anchor Outcomes" })).toBeVisible();
});

it("replaces freeze with New Simulation at the end without a completion banner", () => {
  const status = useWorkspace.getState().status!;
  useWorkspace.getState().set({ status: { ...status, state: "ENDED" } });
  render(<MarketView isPreview />);
  expect(screen.getByRole("button", { name: "New Simulation" })).toBeVisible();
  expect(screen.getByText("ENDED")).toBeVisible();
  expect(
    screen.queryByText(/Every execution accounted/),
  ).not.toBeInTheDocument();
});

it("groups circuit and rally controls before Freeze", () => {
  const { container } = render(<MarketView isPreview />);
  expect(
    [...container.querySelectorAll(".events-body button")].map((button) =>
      button.textContent?.trim(),
    ),
  ).toEqual(["Upper Circuit", "Lower Circuit", "Rally", "Crash", "Freeze"]);
});

it.each([899999, 900000, 900001])(
  "enforces total duration %i independently of freeze",
  async (duration) => {
    const status = useWorkspace.getState().status!;
    useWorkspace.getState().set({
      status: {
        ...status,
        events: [],
        clock: {
          ...status.clock,
          windowEnd: status.clock.windowStart + duration,
          simTime: status.clock.windowStart,
        },
      },
      connection: "connected",
    });
    render(<MarketView />);
    await waitFor(() => expect(fetch).toHaveBeenCalled());
    for (const name of ["Upper Circuit", "Lower Circuit", "Rally", "Crash"]) {
      if (duration <= 900000)
        expect(screen.getByRole("button", { name })).toBeDisabled();
      else
        await waitFor(() =>
          expect(screen.getByRole("button", { name })).toBeEnabled(),
        );
    }
    expect(screen.getByRole("button", { name: "Freeze" })).toBeEnabled();
  },
);
it("disables interventions when their full configured duration no longer fits", async () => {
  const status = useWorkspace.getState().status!;
  useWorkspace.getState().set({
    status: {
      ...status,
      events: [],
      clock: { ...status.clock, simTime: status.clock.windowEnd - 899999 },
    },
    connection: "connected",
  });
  render(<MarketView />);
  await waitFor(() => expect(fetch).toHaveBeenCalled());
  expect(screen.getByRole("button", { name: "Rally" })).toBeDisabled();
  expect(screen.getByRole("button", { name: "Freeze" })).toBeEnabled();
});
