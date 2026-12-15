import { expect, it, vi } from "vitest";
import { render, screen, within, fireEvent } from "@testing-library/react";
import { TimeWindowPicker } from "./TimeWindowPicker";
it("excludes elapsed times and times beyond session end without submitting the form", () => {
  const submit = vi.fn((event) => event.preventDefault()),
    change = vi.fn();
  render(
    <form onSubmit={submit}>
      <TimeWindowPicker
        plan={[{ quantity: 1250 }, { quantity: 1251 }]}
        min={61000}
        max={300000}
        start={120000}
        end={240000}
        onChange={change}
      />
    </form>,
  );
  const start = screen.getByRole("combobox", { name: "TWAP start time" });
  expect(
    within(start)
      .getAllByRole("option")
      .map((option) => option.getAttribute("value")),
  ).toEqual(["", "120000", "180000", "240000"]);
  expect(
    within(screen.getByRole("combobox", { name: "TWAP end time" }))
      .getAllByRole("option")
      .map((option) => option.getAttribute("value")),
  ).toEqual(["", "180000", "240000", "300000"]);
  expect(screen.queryByRole("slider")).toBeNull();
  expect(screen.getByText("1,250\u20131,251")).toBeInTheDocument();
  expect(screen.getByText("2,501")).toBeInTheDocument();
  fireEvent.change(screen.getByLabelText("TWAP end time"), {
    target: { value: "300000" },
  });
  expect(change).toHaveBeenCalledWith(120000, 300000);
  expect(submit).not.toHaveBeenCalled();
});

it("uses one quantity for equal slices and reports an unavailable window at close", () => {
  const { rerender } = render(
    <TimeWindowPicker
      min={0}
      max={540000}
      start={60000}
      end={540000}
      plan={Array.from({ length: 8 }, () => ({ quantity: 1250 }))}
      onChange={vi.fn()}
    />,
  );
  expect(screen.getByText("10,000")).toBeVisible();
  expect(screen.getByText("1,250")).toBeVisible();
  rerender(
    <TimeWindowPicker
      min={480000}
      max={540000}
      start={0}
      end={0}
      onChange={vi.fn()}
    />,
  );
  expect(screen.getByText(/No future scheduling/)).toBeVisible();
  expect(screen.queryByRole("combobox")).toBeNull();
});
