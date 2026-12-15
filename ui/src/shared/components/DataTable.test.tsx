import { expect, it, vi } from "vitest";
import { render, screen, fireEvent, within } from "@testing-library/react";
import { DataTable } from "./DataTable";
it("sorts numerically and filters all rows before pagination, keeping scheduled rows inert", () => {
  const open = vi.fn();
  render(
    <DataTable
      label="Orders"
      data={[
        { qty: 100, name: "Scheduled", pending: true },
        { qty: 2, name: "Second", pending: false },
        { qty: 25, name: "Outside first page", pending: false },
      ]}
      columns={[
        { header: "Qty", accessorKey: "qty" },
        { header: "Name", accessorKey: "name" },
      ]}
      pageSize={2}
      onRow={open}
      isRowDisabled={(row) => row.pending}
    />,
  );
  const table = screen.getByRole("table", { name: "Orders" });
  fireEvent.click(within(table).getByText("Scheduled"));
  expect(open).not.toHaveBeenCalled();
  fireEvent.click(screen.getByRole("button", { name: "Sort Qty" }));
  expect(within(table).getAllByRole("row")[1]).toHaveTextContent("100");
  fireEvent.click(screen.getByRole("button", { name: "Sort Qty" }));
  expect(within(table).getAllByRole("row")[1]).toHaveTextContent("2");
  fireEvent.click(screen.getByRole("button", { name: "Filter Name" }));
  fireEvent.change(screen.getByRole("searchbox", { name: "Filter Name" }), {
    target: { value: "Outside" },
  });
  expect(within(table).getByText("Outside first page")).toBeVisible();
  expect(within(table).queryByText("Second")).not.toBeInTheDocument();
  fireEvent.click(within(table).getByText("Outside first page"));
  expect(open).toHaveBeenCalledTimes(1);
});

it("keeps the selected page across refreshes and clamps it when rows disappear", () => {
  const table = (count: number) => (
    <DataTable
      label="Sessions"
      columns={[{ header: "Name", accessorKey: "name" }]}
      data={Array.from({ length: count }, (_, i) => ({ name: "Session " + i }))}
      pageSize={2}
    />
  );
  const { rerender } = render(table(4));
  fireEvent.click(screen.getByLabelText("Next Sessions page"));
  rerender(table(5));
  expect(screen.getByText("Session 2")).toBeVisible();
  rerender(table(0));
  expect(screen.getByText(/Page 1 \/ 1/)).toBeVisible();
  expect(screen.getByLabelText("Previous Sessions page")).toBeDisabled();
});
