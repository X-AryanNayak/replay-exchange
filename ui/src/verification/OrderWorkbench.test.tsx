import { afterEach, expect, it, vi } from "vitest";
import {
  cleanup,
  fireEvent,
  render,
  screen,
  waitFor,
  within,
} from "@testing-library/react";
import { OrderWorkbench } from "./OrderWorkbench";
import { OrdersWorkspace } from "../orders/OrdersWorkspace";
vi.mock("../fix-monitor/FixMonitor", () => ({ FixMonitor: () => null }));
const manual = (name = "New") =>
  within(screen.getByRole("region", { name: `${name} orders` }));
afterEach(() => {
  cleanup();
  vi.unstubAllGlobals();
});
const trace = {
  id: "1",
  clientId: "copied-client",
  session: "Sa",
  status: "PASS",
  sent: { "11": "copied-client", "55": "TCS" },
  returned: [
    { 35: "8", 37: "101", 11: "copied-client", 39: "0", 151: "75", 38: "75" },
  ],
  errors: [],
};
function api(otherSymbolFirst = false) {
  vi.stubGlobal(
    "fetch",
    vi.fn().mockImplementation(async (url: string) => ({
      ok: true,
      json: async () =>
        url === "/api/trading/orders"
          ? trace
          : url === "/api/trading"
            ? {
                context: {
                  runId: "run",
                  instruments: [
                    ...(otherSymbolFirst
                      ? [
                          {
                            symbol: "INFY",
                            lotSize: 1,
                            tickSize: 5,
                            prevClose: 20000,
                          },
                        ]
                      : []),
                    {
                      symbol: "TCS",
                      lotSize: 25,
                      tickSize: 5,
                      prevClose: 10000,
                    },
                  ],
                  status: {
                    state: "RUNNING",
                    clock: {
                      simTime: 1796355900000,
                      windowStart: 1796355900000,
                      windowEnd: 1796378400000,
                    },
                  },
                },
                algorithms: [],
              }
            : {
                sessions: { Sa: true, Re: true, Ga: true, Ma: true },
                orders: [
                  {
                    ...trace,
                    sent: {
                      ...trace.sent,
                      "38": "75",
                      "54": "1",
                      "40": "4",
                      "44": "101",
                      "99": "100",
                      "59": "0",
                    },
                  },
                ],
                sent: 1,
                passed: 1,
                failed: 0,
                waiting: 0,
              },
    })),
  );
}
it("keeps preview submissions disabled without a composer drawer", () => {
  const fetchMock = vi.fn();
  vi.stubGlobal("fetch", fetchMock);
  render(<OrdersWorkspace isPreview />);
  expect(screen.getByRole("button", { name: "Place Order" })).toBeDisabled();
  expect(screen.queryByText("Compose order")).not.toBeInTheDocument();
  expect(fetchMock).not.toHaveBeenCalled();
});
it("restricts symbols to the active run and renders message-specific fields", async () => {
  api();
  render(<OrdersWorkspace />);
  await waitFor(() =>
    expect(screen.getByRole("button", { name: "Place Order" })).toBeEnabled(),
  );
  expect(manual().getByRole("combobox", { name: "Instrument" })).toHaveValue(
    "TCS",
  );
  fireEvent.change(manual().getByRole("combobox", { name: "Price Type" }), {
    target: { value: "MARKET" },
  });
  expect(manual().queryByLabelText(/Limit Price/)).not.toBeInTheDocument();

  expect(
    manual("Cancel").getByRole("combobox", { name: "Active order" }),
  ).toBeInTheDocument();
  expect(
    manual("Cancel").queryByLabelText("Price Type"),
  ).not.toBeInTheDocument();
});
it("filters evidence by copied client ID without silently showing a different order", async () => {
  api();
  render(<OrderWorkbench />);
  await waitFor(() =>
    expect(
      screen.getByRole("heading", { name: "copied-client" }),
    ).toBeInTheDocument(),
  );
  expect(screen.getByRole("searchbox")).toHaveValue("copied-client");
  expect(screen.queryByRole("combobox")).toBeNull();
  expect(screen.queryByRole("table")).toBeNull();
  fireEvent.change(
    screen.getByRole("searchbox", { name: "Client / exchange order ID" }),
    {
      target: { value: "101" },
    },
  );
  expect(
    screen.getByRole("heading", { name: "copied-client" }),
  ).toBeInTheDocument();
  fireEvent.change(
    screen.getByRole("searchbox", { name: "Client / exchange order ID" }),
    {
      target: { value: "missing" },
    },
  );
  expect(
    screen.queryByRole("heading", { name: "copied-client" }),
  ).not.toBeInTheDocument();
  expect(screen.getByText(/No matching orders/)).toBeInTheDocument();
});

it("preserves the original quantity and stop-limit fields when changing instruments for modification", async () => {
  api(true);
  render(<OrdersWorkspace />);
  await waitFor(() =>
    expect(screen.getByRole("button", { name: "Place Order" })).toBeEnabled(),
  );
  expect(manual().getByRole("combobox", { name: "Instrument" })).toHaveValue(
    "INFY",
  );

  fireEvent.click(
    manual("Modify").getByRole("combobox", { name: "Active order" }),
  );
  fireEvent.click(
    await screen.findByRole("option", {
      name: /TCS.*Client ID: copied-client/,
    }),
  );
  await waitFor(() =>
    expect(
      manual("Modify").getByRole("combobox", { name: "Instrument" }),
    ).toHaveValue("TCS"),
  );
  expect(screen.getByLabelText(/New Total Quantity/)).toHaveValue(75);
  expect(
    manual("Modify").getByRole("combobox", { name: "Price Type" }),
  ).toHaveValue("STOP_LIMIT");
  expect(manual("Modify").getByLabelText(/Trigger Price/)).toHaveValue(100);
});

it("shows a dismissible confirmation with a verification action instead of an inline order identity", async () => {
  api();
  render(<OrdersWorkspace />);
  await waitFor(() =>
    expect(screen.getByRole("button", { name: "Place Order" })).toBeEnabled(),
  );
  fireEvent.click(screen.getByRole("button", { name: "Place Order" }));
  await waitFor(() => expect(screen.getByRole("dialog")).toBeInTheDocument());
  expect(
    screen.getByRole("heading", { name: "Order Placed Successfully" }),
  ).toBeInTheDocument();
  expect(
    screen.getByRole("button", { name: "View in Trace" }),
  ).toBeInTheDocument();
  expect(screen.queryByText("copied-client")).not.toBeInTheDocument();
  fireEvent.click(
    screen.getByRole("button", { name: "Close Order Confirmation" }),
  );
  expect(screen.queryByRole("dialog")).not.toBeInTheDocument();
});

it("preserves independent drafts and active selections across dashboard tabs", async () => {
  api(true);
  render(<OrdersWorkspace />);
  await waitFor(() =>
    expect(screen.getByRole("button", { name: "Place Order" })).toBeEnabled(),
  );
  fireEvent.change(manual().getByLabelText(/^Quantity/), {
    target: { value: "13" },
  });
  fireEvent.click(
    manual("Modify").getByRole("combobox", { name: "Active order" }),
  );
  fireEvent.click(
    await screen.findByRole("option", {
      name: /TCS.*Client ID: copied-client/,
    }),
  );
  fireEvent.change(manual("Modify").getByLabelText(/New Total Quantity/), {
    target: { value: "100" },
  });
  fireEvent.change(
    manual("Cancel").getByRole("combobox", { name: "Connection" }),
    { target: { value: "Re" } },
  );
  fireEvent.mouseDown(screen.getByRole("tab", { name: "Algo Orders" }), {
    button: 0,
    ctrlKey: false,
  });
  expect(screen.getByText(/^Live .* IST$/)).toBeVisible();
  const algo = within(screen.getByRole("region", { name: "Algorithms" }));
  expect(
    Number((algo.getByLabelText("TWAP start time") as HTMLSelectElement).value),
  ).toBeGreaterThan(1796355900000);
  fireEvent.change(algo.getByLabelText(/^Total Quantity/), {
    target: { value: "50" },
  });
  fireEvent.mouseDown(screen.getByRole("tab", { name: "Manual Orders" }), {
    button: 0,
    ctrlKey: false,
  });
  expect(manual().getByLabelText(/^Quantity/)).toHaveValue(13);
  expect(manual("Modify").getByLabelText(/New Total Quantity/)).toHaveValue(
    100,
  );
  expect(
    manual("Modify").getByRole("combobox", { name: "Instrument" }),
  ).toHaveValue("TCS");
  expect(
    manual("Cancel").getByRole("combobox", { name: "Connection" }),
  ).toHaveValue("Re");
  fireEvent.mouseDown(screen.getByRole("tab", { name: "Algo Orders" }), {
    button: 0,
    ctrlKey: false,
  });
  expect(
    within(screen.getByRole("region", { name: "Algorithms" })).getByLabelText(
      /^Total Quantity/,
    ),
  ).toHaveValue(50);
});

it.each(["MARKET", "LIMIT"])(
  "submits the selected %s DAY fields",
  async (priceType) => {
    api();
    render(<OrdersWorkspace />);
    await waitFor(() =>
      expect(screen.getByRole("button", { name: "Place Order" })).toBeEnabled(),
    );
    fireEvent.change(manual().getByLabelText(/^Quantity/), {
      target: { value: "100" },
    });
    fireEvent.change(manual().getByRole("combobox", { name: "Price Type" }), {
      target: { value: priceType },
    });
    fireEvent.click(screen.getByRole("button", { name: "Place Order" }));
    const call = vi
      .mocked(fetch)
      .mock.calls.find(([url]) => url === "/api/trading/orders");
    expect(JSON.parse(String(call?.[1]?.body))).toMatchObject({
      priceType,
      lifetime: "DAY",
      quantity: 100,
      price: priceType === "MARKET" ? null : "100",
    });
    await screen.findByRole("dialog");
  },
);

it("pins an explicit Trace order until cleared, then follows newly submitted orders", async () => {
  const orders = [trace, { ...trace, id: "2", clientId: "second" }];
  vi.stubGlobal(
    "fetch",
    vi.fn(async () => ({
      ok: true,
      json: async () => ({ orders: [...orders] }),
    })),
  );
  history.replaceState(null, "", "/trace?order=copied-client");
  try {
    render(<OrderWorkbench />);
    await screen.findByRole("heading", { name: "copied-client" });
    const search = screen.getByRole("searchbox");
    fireEvent.change(search, { target: { value: "" } });
    expect(search).toHaveValue("second");
    orders.push({ ...trace, id: "3", clientId: "third" });
    await waitFor(() => expect(search).toHaveValue("third"), { timeout: 2500 });
    fireEvent.change(search, { target: { value: "second" } });
    orders.push({ ...trace, id: "4", clientId: "second-copy" });
    await waitFor(() => expect(fetch).toHaveBeenCalledTimes(3), {
      timeout: 2500,
    });
    expect(screen.getByRole("heading", { name: "second" })).toBeVisible();
  } finally {
    history.replaceState(null, "", "/");
  }
});

it.each([["/api/trading"], ["/api/verification"], ["both"]])(
  "shows one connection alert during %s failure and clears on recovery",
  async (failed) => {
    api();
    const normal = fetch;
    let disconnected = true;
    vi.stubGlobal("fetch", (url: string) =>
      disconnected && (url === failed || failed === "both")
        ? Promise.reject(new Error("offline"))
        : normal(url),
    );
    render(<OrdersWorkspace />);
    const alert = await screen.findByRole("alert");
    expect(alert).toHaveTextContent(
      "Backend connection lost. Reconnecting automatically.",
    );
    fireEvent.mouseDown(screen.getByRole("tab", { name: "Algo Orders" }), {
      button: 0,
    });
    expect(screen.getByRole("alert")).toBe(alert);
    disconnected = false;
    await waitFor(() => expect(screen.queryByRole("alert")).toBeNull(), {
      timeout: 2500,
    });
  },
);
it("keeps exchange state collapsed through polls and expands on a different order", async () => {
  const exchange = {
    receipt: { steps: [], after: { orderId: 1 } },
    sharedMemory: {},
  };
  const orders = [
    { ...trace, exchange },
    {
      ...trace,
      id: "2",
      clientId: "second",
      exchange,
      currentExchange: { current: { orderId: 2 }, lifecycle: [] },
    },
  ];
  vi.stubGlobal(
    "fetch",
    vi.fn(async () => ({
      ok: true,
      json: async () => ({ orders: structuredClone(orders) }),
    })),
  );
  render(<OrderWorkbench />);
  const summary = await screen.findByText("Current exchange state");
  expect(summary.closest("details")).toHaveAttribute("open");
  fireEvent.click(summary);
  await waitFor(() => expect(fetch).toHaveBeenCalledTimes(2), {
    timeout: 2500,
  });
  expect(
    screen.getByText("Current exchange state").closest("details"),
  ).not.toHaveAttribute("open");
  fireEvent.change(screen.getByRole("searchbox"), {
    target: { value: trace.clientId },
  });
  expect(
    screen.getByText("State after this command").closest("details"),
  ).toHaveAttribute("open");
});
