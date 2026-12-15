import { useEffect, useState } from "react";

/** Bounded numeric control with keyboard-accessible plain-language help. */
export function NumericParameter({
  label,
  hint,
  min,
  max,
  step = 1,
  value,
  onChange,
}: {
  label: string;
  hint: string;
  min: number;
  max: number;
  step?: number;
  value: number;
  onChange: (value: number) => void;
}) {
  const [draft, setDraft] = useState(String(value));
  // Preset and instrument changes replace the draft; valid typing still updates the preview immediately.
  useEffect(() => setDraft(String(value)), [value]);
  const bounded = (number: number) =>
    Number(
      Math.min(max, Math.max(min, Math.round(number / step) * step)).toFixed(6),
    );
  return (
    <div className="numeric-parameter">
      <span>{label}</span>
      <input
        aria-label={label}
        type="number"
        min={min}
        max={max}
        step={step}
        value={draft}
        onChange={(event) => {
          const text = event.target.value;
          setDraft(text);
          const next = Number(text);
          if (
            text !== "" &&
            Number.isFinite(next) &&
            next >= min &&
            next <= max
          )
            onChange(bounded(next));
        }}
        onBlur={() => {
          const next =
            draft === "" || !Number.isFinite(Number(draft))
              ? value
              : bounded(Number(draft));
          setDraft(String(next));
          onChange(next);
        }}
      />
      <small className="parameter-hint">
        {hint} Range: {min}–{max}.
      </small>
    </div>
  );
}
