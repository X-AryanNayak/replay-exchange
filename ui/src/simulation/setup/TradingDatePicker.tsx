import { useState, useEffect } from "react";
import * as Popover from "@radix-ui/react-popover";
import { CalendarDays, ChevronLeft, ChevronRight } from "lucide-react";
import { format } from "date-fns";
import { downloadDays, tradingDay } from "../../shared/lib/format";
import { Button } from "../../shared/components/ui";

/** Small two-month-navigation calendar restricted to completed NSE weekdays in the last 60 days. */
export function TradingDatePicker({
  value,
  onChange,
  holidays,
  disabled = false,
}: {
  value: string;
  onChange: (value: string) => void;
  holidays: string[];
  disabled?: boolean;
}) {
  const [isOpen, setIsOpen] = useState(false);
  const days = downloadDays(holidays);
  const selected = days.includes(value) ? value : days[0];
  const base = selected ?? tradingDay(Date.now());
  const [month, setMonth] = useState(() => new Date(base + "T12:00:00"));
  useEffect(() => setMonth(new Date(base + "T12:00:00")), [base, isOpen]);
  const earliest = new Date((days.at(-1) ?? base) + "T00:00:00");
  const latest = new Date((days[0] ?? base) + "T12:00:00");
  const first = new Date(month.getFullYear(), month.getMonth(), 1);
  return (
    <Popover.Root open={isOpen} onOpenChange={setIsOpen}>
      <Popover.Trigger asChild>
        <Button
          disabled={disabled || !selected}
          className="picker-button"
          aria-label="Trading Date"
        >
          <CalendarDays size={16} />
          {selected
            ? format(new Date(selected + "T12:00:00"), "dd MMM yyyy")
            : "No dates available"}
        </Button>
      </Popover.Trigger>
      <Popover.Portal>
        <Popover.Content
          className="popover simple-calendar"
          sideOffset={6}
          collisionPadding={12}
        >
          <div className="calendar-heading">
            <button
              type="button"
              className="button button-ghost"
              aria-label="Previous month"
              disabled={
                new Date(month.getFullYear(), month.getMonth(), 0) < earliest
              }
              onClick={() =>
                setMonth(new Date(month.getFullYear(), month.getMonth() - 1, 1))
              }
            >
              <ChevronLeft size={16} />
            </button>
            <strong>{format(month, "MMM yyyy")}</strong>
            <button
              type="button"
              className="button button-ghost"
              aria-label="Next month"
              disabled={
                new Date(month.getFullYear(), month.getMonth() + 1, 1) > latest
              }
              onClick={() =>
                setMonth(new Date(month.getFullYear(), month.getMonth() + 1, 1))
              }
            >
              <ChevronRight size={16} />
            </button>
          </div>
          <div className="calendar-days">
            {["Su", "Mo", "Tu", "We", "Th", "Fr", "Sa"].map((label) => (
              <small key={label}>{label}</small>
            ))}
            {Array.from({ length: 42 }, (_, index) => {
              const date = new Date(first);
              date.setDate(1 - first.getDay() + index);
              const iso = format(date, "yyyy-MM-dd");
              return date.getMonth() !== month.getMonth() ? (
                <span key={iso} />
              ) : (
                <button
                  key={iso}
                  disabled={!days.includes(iso)}
                  aria-label={iso}
                  aria-pressed={iso === selected}
                  onClick={() => {
                    onChange(iso);
                    setIsOpen(false);
                  }}
                >
                  {date.getDate()}
                </button>
              );
            })}
          </div>
        </Popover.Content>
      </Popover.Portal>
    </Popover.Root>
  );
}
