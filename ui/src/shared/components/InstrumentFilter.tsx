import { SearchField } from "./SearchField";
import { useState } from "react";
import * as Popover from "@radix-ui/react-popover";
import { Check, ChevronDown } from "lucide-react";
import { Button } from "./ui";
/** Searchable, anchored picker shared by comparison charts and per-instrument editing.
 * Multi-select uses an empty list for all; single-select always returns one symbol.
 */
export function InstrumentFilter({
  symbols,
  selected,
  onChange,
  mode = "multiple",
}: {
  symbols: string[];
  selected: string[];
  onChange: (symbols: string[]) => void;
  mode?: "single" | "multiple";
}) {
  const [isOpen, setIsOpen] = useState(false);
  const [query, setQuery] = useState("");
  const isSingle = mode === "single";
  const visible = symbols.filter((symbol) =>
    symbol.toLowerCase().includes(query.trim().toLowerCase()),
  );
  const choose = (symbol: string) => {
    if (isSingle) {
      onChange([symbol]);
      setIsOpen(false);
      return;
    }
    const current = selected.length ? selected : symbols;
    const next = current.includes(symbol)
      ? current.filter((item) => item !== symbol)
      : [...current, symbol];
    // Avoid silently turning zero checked rows into all instruments.
    if (!next.length) return;
    onChange(next.length === symbols.length ? [] : next);
  };
  return (
    <Popover.Root
      open={isOpen}
      onOpenChange={(open) => {
        setIsOpen(open);
        if (!open) setQuery("");
      }}
    >
      <Popover.Trigger asChild>
        <Button aria-label="Filter Instruments">
          {selected.length === 1
            ? selected[0]
            : isSingle
              ? symbols[0]
              : selected.length
                ? `${selected.length} Instruments`
                : "All Instruments"}
          <ChevronDown size={15} />
        </Button>
      </Popover.Trigger>
      <Popover.Portal>
        <Popover.Content
          className="popover instrument-filter"
          align="start"
          side="bottom"
          sideOffset={4}
          collisionPadding={12}
        >
          <SearchField
            label="Search Instruments"
            placeholder="Search instruments"
            value={query}
            onChange={(event) => setQuery(event.target.value)}
          />
          <div
            className="instrument-filter-options"
            role="group"
            aria-label="Instruments"
          >
            {!isSingle && (
              <button
                type="button"
                role="checkbox"
                aria-checked={!selected.length}
                className="instrument-filter-option"
                onClick={() => onChange([])}
              >
                <span className="selection-mark">
                  {!selected.length && <Check size={13} />}
                </span>
                All Instruments
              </button>
            )}
            {visible.map((symbol) => {
              const isSelected = isSingle
                ? (selected[0] ?? symbols[0]) === symbol
                : !selected.length || selected.includes(symbol);
              return (
                <button
                  type="button"
                  role={isSingle ? "radio" : "checkbox"}
                  aria-checked={isSelected}
                  className="instrument-filter-option"
                  key={symbol}
                  onClick={() => choose(symbol)}
                >
                  <span
                    className={`selection-mark ${isSingle ? "selection-radio" : ""}`}
                  >
                    {isSelected && <Check size={13} />}
                  </span>
                  <span>{symbol}</span>
                </button>
              );
            })}
            {!visible.length && (
              <p className="muted">No matching instruments</p>
            )}
          </div>
        </Popover.Content>
      </Popover.Portal>
    </Popover.Root>
  );
}
