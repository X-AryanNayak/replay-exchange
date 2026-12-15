import { describe, it, expect, vi } from "vitest";
import { render, screen, fireEvent } from "@testing-library/react";
import { ConfirmEvent, Button, ErrorNotice } from "./ui";
describe("Consequential and reversible controls", () => {
  it("does not trigger a market intervention before explicit confirmation", () => {
    const confirm = vi.fn();
    render(
      <ConfirmEvent
        isOpen
        onOpenChange={() => {}}
        title="Trigger rally on TCS?"
        description="Fifteen simulated minutes."
        onConfirm={confirm}
        isBusy={false}
      />,
    );
    expect(confirm).not.toHaveBeenCalled();
    fireEvent.click(screen.getByRole("button", { name: "rally on TCS" }));
    expect(confirm).toHaveBeenCalledOnce();
  });
  it("provides a cancellation path and suppresses duplicate pending actions", () => {
    const change = vi.fn();
    const { rerender } = render(
      <ConfirmEvent
        isOpen
        onOpenChange={change}
        title="Trigger rally?"
        description="Review first."
        onConfirm={() => {}}
        isBusy={false}
      />,
    );
    fireEvent.click(screen.getByRole("button", { name: "Close Confirmation" }));
    expect(change).toHaveBeenCalledWith(false);
    rerender(<Button isLoading>Start simulation</Button>);
    expect(
      screen.getByRole("button", { name: "Start simulation" }),
    ).toBeDisabled();
  });
});

it("dismisses without submitting and permits the same failure after recovery", () => {
  const dismiss = vi.fn(),
    submit = vi.fn();
  const view = (message: string | null) => (
    <form onSubmit={submit}>
      <ErrorNotice message={message} onDismiss={dismiss} />
    </form>
  );
  const { rerender } = render(view("Offline"));
  fireEvent.click(screen.getByRole("button", { name: "Dismiss error" }));
  expect(dismiss).toHaveBeenCalledOnce();
  expect(submit).not.toHaveBeenCalled();
  expect(screen.queryByRole("alert")).toBeNull();
  rerender(view("New error"));
  expect(screen.getByRole("alert")).toHaveTextContent("New error");
  rerender(view(null));
  rerender(view("Offline"));
  expect(screen.getByRole("alert")).toHaveTextContent("Offline");
});

import { SimulationClock } from "./SimulationClock";
it("renders the supplied simulation time through freeze, disconnect and end", () => {
  const clock = {
    simTime: Date.parse("2026-12-15T09:31:35+05:30"),
    windowStart: 1,
  };
  const view = (state: string, offline = false) => (
    <SimulationClock status={{ state, clock }} offline={offline} />
  );
  const { rerender } = render(view("FROZEN"));
  expect(screen.getByRole("status")).toHaveTextContent(/Frozen .*09:31:35 IST/);
  rerender(view("RUNNING", true));
  expect(screen.getByRole("status")).toHaveTextContent("Disconnected");
  rerender(view("ENDED"));
  expect(screen.getByRole("status")).toHaveTextContent(/Ended .*09:31:35 IST/);
  rerender(view("IDLE"));
  expect(screen.getByRole("status")).toHaveTextContent("Awaiting simulation");
});
