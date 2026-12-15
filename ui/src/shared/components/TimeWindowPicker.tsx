import { Field } from "./ui";
import { time } from "../lib/format";
/** Choose minute-spaced times only inside the current simulation window, with an exact session-end option. */
export function TimeWindowPicker({
  start,
  end,
  min,
  max,
  plan = [],
  onChange,
}: {
  start: number;
  end: number;
  min: number;
  max: number;
  plan?: { quantity: number }[];
  onChange: (start: number, end: number) => void;
}) {
  const first = (Math.floor(min / 60000) + 1) * 60000;
  const choices: number[] = [];
  for (let stamp = first; stamp < max; stamp += 60000) choices.push(stamp);
  if (max > min) choices.push(max);
  const valid = choices.length >= 2;
  const starts = choices.filter((stamp) => stamp < max);
  const ends = choices.filter((stamp) => stamp > start);
  if (!valid)
    return (
      <p className="trading-note" role="status">
        No future scheduling window remains.
      </p>
    );
  const quantities = plan.map((slice) => slice.quantity);
  const format = (n: number) => n.toLocaleString("en-US");
  const low = Math.min(...quantities),
    high = Math.max(...quantities);
  return (
    <fieldset
      aria-label="Execution window"
      className="time-window-picker trading-note"
    >
      <div className="time-window-fields">
        <Field label="Start Time (IST)">
          <select
            aria-label="TWAP start time"
            value={starts.includes(start) ? start : ""}
            onChange={(event) => {
              const next = Number(event.target.value);
              onChange(
                next,
                end > next
                  ? end
                  : (choices.find((stamp) => stamp > next) ?? max),
              );
            }}
          >
            <option value="" disabled>
              Choose a future time
            </option>
            {starts.map((stamp) => (
              <option key={stamp} value={stamp}>
                {time(stamp, true)}
              </option>
            ))}
          </select>
        </Field>
        <Field label="End Time (IST)">
          <select
            aria-label="TWAP end time"
            value={ends.includes(end) ? end : ""}
            onChange={(event) => onChange(start, Number(event.target.value))}
          >
            <option value="" disabled>
              Choose an end time
            </option>
            {ends.map((stamp) => (
              <option key={stamp} value={stamp}>
                {time(stamp, true)}
              </option>
            ))}
          </select>
        </Field>
      </div>
      <div className="twap-plan" role="status">
        {plan.length ? (
          <>
            <div>
              Total Quantity
              <strong>
                {format(quantities.reduce((sum, value) => sum + value, 0))}
              </strong>
            </div>
            <div>
              Orders<strong>{plan.length}</strong>
            </div>
            <div>
              Qty / Order
              <strong>
                {low === high
                  ? format(low)
                  : format(low) + "\u2013" + format(high)}
              </strong>
            </div>
          </>
        ) : (
          <span>Choose a valid total to preview the split.</span>
        )}
      </div>
    </fieldset>
  );
}
