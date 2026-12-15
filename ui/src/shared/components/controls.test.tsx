import { createRef } from "react";
import { describe, it, expect, vi } from "vitest";
import { fireEvent, render, screen } from "@testing-library/react";
import { SearchFrame } from "./SearchField";
import { IconButton } from "./IconButton";
import { Modal } from "./Modal";

describe("Shared interaction surfaces", () => {
  it("forwards search anchor refs and events for composed popovers", () => {
    const ref = createRef<HTMLDivElement>();
    const click = vi.fn();
    render(
      <SearchFrame ref={ref} onClick={click} data-testid="anchor">
        <input aria-label="Symbol" />
      </SearchFrame>,
    );
    expect(ref.current).toBe(screen.getByTestId("anchor"));
    fireEvent.click(screen.getByLabelText("Symbol"));
    expect(click).toHaveBeenCalledOnce();
  });
  it("exposes an icon action name and a keyboard tooltip", async () => {
    render(
      <IconButton label="Advanced Parameters">
        <span aria-hidden="true">Icon</span>
      </IconButton>,
    );
    const button = screen.getByRole("button", { name: "Advanced Parameters" });
    fireEvent.focus(button);
    expect(await screen.findByRole("tooltip")).toHaveTextContent(
      "Advanced Parameters",
    );
    fireEvent.keyDown(button, { key: "Escape" });
    expect(screen.queryByRole("tooltip")).not.toBeInTheDocument();
  });
  it("keeps a named dismissible modal with its supplied action", () => {
    const change = vi.fn();
    render(
      <Modal
        isOpen
        onOpenChange={change}
        title="Instrument Details"
        description="RELIANCE"
        actions={<button>Save Changes</button>}
      />,
    );
    expect(
      screen.getByRole("dialog", { name: "Instrument Details" }),
    ).toBeInTheDocument();
    expect(
      screen.getByRole("button", { name: "Save Changes" }),
    ).toBeInTheDocument();
    fireEvent.click(screen.getByRole("button", { name: "Close dialog" }));
    expect(change).toHaveBeenCalledWith(false);
  });
});
