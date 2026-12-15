import { useState, useRef, useId } from "react";
import * as Popover from "@radix-ui/react-popover";
import { Check, ChevronDown } from "lucide-react";
import { Button } from "./ui";
import { SearchField } from "./SearchField";
/** Searchable single choice. Unknown values are never silently treated as a valid selection. */
export function SearchSelect({
  label,
  value,
  onChange,
  options,
  placeholder = "Choose an option",
  disabled = false,
}: {
  label: string;
  value: string;
  onChange: (value: string) => void;
  options: { value: string; label: string; description?: string }[];
  placeholder?: string;
  disabled?: boolean;
}) {
  const listId = useId();
  const optionRefs = useRef<(HTMLButtonElement | null)[]>([]);
  const [isOpen, setIsOpen] = useState(false);
  const [query, setQuery] = useState("");
  const selected = options.find((option) => option.value === value);
  const visible = options.filter((option) =>
    `${option.label} ${option.description ?? ""}`
      .toLowerCase()
      .includes(query.toLowerCase()),
  );
  return (
    <div className="field">
      <span>{label}</span>
      <Popover.Root
        open={isOpen}
        onOpenChange={(open) => {
          setIsOpen(open);
          if (!open) setQuery("");
        }}
      >
        <Popover.Trigger asChild>
          <Button
            type="button"
            aria-controls={isOpen ? listId : undefined}
            className="search-select-trigger"
            role="combobox"
            aria-label={label}
            aria-expanded={isOpen}
            disabled={disabled}
          >
            <span title={selected?.description}>
              {selected?.label ?? placeholder}
            </span>
            <ChevronDown size={16} />
          </Button>
        </Popover.Trigger>
        <Popover.Portal>
          <Popover.Content
            className="popover search-select-options"
            sideOffset={6}
            collisionPadding={12}
          >
            <SearchField
              label={`Search ${label.toLowerCase()}`}
              value={query}
              onChange={(event) => setQuery(event.target.value)}
              placeholder="Search by symbol or ID"
              onKeyDown={(event) => {
                if (event.key === "ArrowDown" && visible.length) {
                  event.preventDefault();
                  optionRefs.current[0]?.focus();
                }
              }}
            />
            <div id={listId} role="listbox" aria-label={label}>
              {visible.map((option, index) => (
                <button
                  ref={(element) => {
                    optionRefs.current[index] = element;
                  }}
                  onKeyDown={(event) => {
                    const next =
                      event.key === "ArrowDown"
                        ? (index + 1) % visible.length
                        : event.key === "ArrowUp"
                          ? (index + visible.length - 1) % visible.length
                          : event.key === "Home"
                            ? 0
                            : event.key === "End"
                              ? visible.length - 1
                              : -1;
                    if (next >= 0) {
                      event.preventDefault();
                      optionRefs.current[next]?.focus();
                    }
                  }}
                  type="button"
                  role="option"
                  aria-selected={option.value === value}
                  key={option.value}
                  onClick={() => {
                    onChange(option.value);
                    setIsOpen(false);
                    setQuery("");
                  }}
                >
                  <span>
                    <strong>{option.label}</strong>
                    {option.description && <small>{option.description}</small>}
                  </span>
                  {option.value === value && <Check size={16} />}
                </button>
              ))}
              {!visible.length && (
                <p>
                  {options.length
                    ? "No orders match your search."
                    : "No active orders on this connection."}
                </p>
              )}
            </div>
          </Popover.Content>
        </Popover.Portal>
      </Popover.Root>
    </div>
  );
}
