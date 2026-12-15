import { act, fireEvent, render, screen } from "@testing-library/react";
import { expect, it, vi } from "vitest";
import { CopyFeedback } from "../shared/components/CopyFeedback";

it("copies the value and shows a temporary verification hint after clicking", async () => {
  vi.useFakeTimers();
  const writeText = vi.fn().mockResolvedValue(undefined);
  Object.defineProperty(navigator, "clipboard", {
    configurable: true,
    value: { writeText },
  });
  const hint =
    "This order ID can be searched on the order verification dashboard";
  render(<CopyFeedback text="153" label="Copy Order ID" success={hint} />);
  expect(screen.queryByText(hint)).not.toBeInTheDocument();
  await act(async () => {
    fireEvent.click(screen.getByRole("button", { name: "Copy Order ID" }));
  });
  expect(writeText).toHaveBeenCalledWith("153");
  expect(screen.getByRole("status")).toHaveTextContent(hint);
  act(() => {
    vi.advanceTimersByTime(4000);
  });
  expect(screen.getByRole("status")).toBeEmptyDOMElement();
  vi.useRealTimers();
});
