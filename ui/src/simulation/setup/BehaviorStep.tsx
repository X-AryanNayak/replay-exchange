import { Modal } from "../../shared/components/Modal";
import { NumericParameter } from "../../shared/components/NumericParameter";
import { IconButton } from "../../shared/components/IconButton";

import { useMemo, useState } from "react";
import { X, SlidersHorizontal } from "lucide-react";
import type {
  Parameters,
  Anchor,
  Presets,
  InstrumentRow,
  Replay,
} from "../../types";
import { ComparisonChart } from "../../shared/components/Charts";
import { InstrumentFilter } from "../../shared/components/InstrumentFilter";
import { Button, Segmented, ConfirmEvent } from "../../shared/components/ui";
import { calculateTrajectories } from "./trajectory";
/** Labels and input limits for the simulation parameters. */
export const parameterDefinitions: {
  key: keyof Parameters;
  label: string;
  min: number;
  max: number;
  step: number;
  hint: string;
}[] = [
  {
    key: "sigma",
    label: "Volatility",
    min: 0,
    max: 80,
    step: 1,
    hint: "Higher values make prices wander further from the historical path between checkpoints.",
  },
  {
    key: "kappa",
    label: "Mean Reversion",
    min: 0,
    max: 1,
    step: 0.05,
    hint: "Higher values pull wandering prices back toward the historical path more quickly.",
  },
  {
    key: "lambda",
    label: "Order Arrival Rate",
    min: 0,
    max: 200,
    step: 1,
    hint: "More orders per minute create more trading activity and price pressure. Zero stops new background orders.",
  },
  {
    key: "p_marketable",
    label: "Immediate Trade Probability",
    min: 0,
    max: 1,
    step: 0.01,
    hint: "A value of 0 waits for a matching order; 1 makes every new background order seek an immediate trade. Higher values increase price pressure.",
  },
  {
    key: "mm_levels",
    label: "Liquidity Levels",
    min: 1,
    max: 50,
    step: 1,
    hint: "More buy and sell price levels provide deeper liquidity, so incoming orders tend to move prices less.",
  },
  {
    key: "mm_spacing_ticks",
    label: "Level Spacing · Ticks",
    min: 1,
    max: 20,
    step: 1,
    hint: "Larger gaps between quoted prices let trades move the price in larger steps. Measured in minimum price increments.",
  },
  {
    key: "size_mean",
    label: "Typical Order Size",
    min: 0,
    max: 10,
    step: 0.1,
    hint: "Controls typical order size on a logarithmic scale. Raising this by 1 multiplies typical lots by about 2.7, increasing pressure on available liquidity.",
  },
  {
    key: "size_sigma",
    label: "Order Size Variation",
    min: 0,
    max: 3,
    step: 0.1,
    hint: "Higher values mix small orders with occasional much larger orders, producing less even price pressure.",
  },
  {
    key: "cancel_rate",
    label: "Cancellation Rate",
    min: 0,
    max: 1,
    step: 0.05,
    hint: "Higher values remove waiting background orders sooner, leaving less resting liquidity between trades.",
  },
];
/** Per-instrument controls recalculate historical-data-based minute trajectories on every edit. */
export function BehaviorStep({
  presets,
  parameters,
  overrides,
  onOverrides,
  rows,
  seed,
  onSeed,
  anchor,
  onAnchor,
  replay,
  window,
}: {
  presets: Presets;
  parameters: Parameters;
  overrides: Record<string, Parameters>;
  onOverrides: (value: Record<string, Parameters>) => void;
  rows: InstrumentRow[];
  seed: number;
  onSeed: (value: number) => void;
  anchor: Anchor;
  onAnchor: (value: Anchor) => void;
  replay: Replay;
  window: [number, number];
}) {
  const [selected, setSelected] = useState<string[]>(() =>
    rows[0] ? [rows[0].instrument.symbol] : [],
  );
  const symbol = selected[0] ?? rows[0]?.instrument.symbol ?? "";
  const [isAdvancedOpen, setIsAdvancedOpen] = useState(false);
  const [appliedCount, setAppliedCount] = useState(0);
  const [isResetOpen, setIsResetOpen] = useState(false);
  const active = overrides[symbol] ?? parameters;
  const update = (next: Parameters) => {
    setSelected([symbol]);
    onOverrides({ ...overrides, [symbol]: next });
  };
  const activePreset =
    ["Normal", "Volatile"].find(
      (name) =>
        JSON.stringify(presets.presets[name]) === JSON.stringify(active),
    ) ?? "";
  const trajectories = useMemo(
    () =>
      calculateTrajectories(
        replay,
        window,
        parameters,
        overrides,
        seed,
        anchor,
      ),
    [replay, window, parameters, overrides, seed, anchor],
  );
  const visible = useMemo(
    () =>
      trajectories.filter(
        (item) => !selected.length || selected.includes(item.instrument.symbol),
      ),
    [trajectories, selected],
  );
  return (
    <>
      <div className="section-title">
        <h1>Market Behaviour</h1>
        <p>
          Simulated price preview for the selected instrument. Actual trades
          depend on matching and participant orders.
        </p>
      </div>
      <div className="behaviour-layout">
        <section className="panel behaviour-panel">
          <div className="panel-heading behaviour-toolbar">
            <InstrumentFilter
              mode="single"
              symbols={rows.map((row) => row.instrument.symbol)}
              selected={selected}
              onChange={(next) => {
                setSelected(next);
                if (isAdvancedOpen && next.length !== 1)
                  setIsAdvancedOpen(false);
              }}
            />
            <div className="actions">
              <span>Preset</span>
              <Segmented
                label="Behaviour Preset"
                options={["Normal", "Volatile"]}
                value={activePreset}
                onChange={(name) => update(presets.presets[name])}
              />
              <Button
                aria-label="Advanced Parameters"
                aria-controls="advanced-parameters"
                onClick={() => {
                  if (!isAdvancedOpen) setSelected([symbol]);
                  setIsAdvancedOpen(!isAdvancedOpen);
                }}
                aria-expanded={isAdvancedOpen}
              >
                <SlidersHorizontal size={16} /> Advanced
              </Button>
            </div>
          </div>
          <div className="trajectory-chart">
            <ComparisonChart
              series={visible}
              bounds={window}
              normalize={false}
            />
          </div>
          <div className="actions centered-actions behaviour-actions">
            <Button onClick={() => setIsResetOpen(true)}>
              Reset to Default
            </Button>
            <Button
              variant="primary"
              onClick={() => {
                onOverrides(
                  Object.fromEntries(
                    rows.map((row) => [row.instrument.symbol, { ...active }]),
                  ),
                );
                setAppliedCount(rows.length);
              }}
            >
              Apply to All Instruments
            </Button>
          </div>
        </section>
        <Modal
          isOpen={appliedCount > 0}
          onOpenChange={(open) => {
            if (!open) setAppliedCount(0);
          }}
          title="Parameters Applied Successfully"
          description={`The current market behaviour parameters have been applied to ${appliedCount === 1 ? "1 instrument" : "all " + appliedCount + " instruments"}.`}
          actions={
            <Button variant="primary" onClick={() => setAppliedCount(0)}>
              Done
            </Button>
          }
        />
        {isAdvancedOpen && (
          <aside
            id="advanced-parameters"
            className="panel parameter-drawer"
            aria-label="Advanced Parameters"
          >
            <div className="panel-heading">
              <h2>Advanced Parameters</h2>
              <IconButton
                variant="ghost"
                label="Close Advanced Parameters"
                onClick={() => setIsAdvancedOpen(false)}
              >
                <X size={18} />
              </IconButton>
            </div>
            <NumericParameter
              label="Seed"
              hint="The seed makes the random preview repeatable across all instruments."
              min={0}
              max={2147483647}
              step={1}
              value={seed}
              onChange={onSeed}
            />
            {parameterDefinitions.map((definition) => (
              <NumericParameter
                {...definition}
                key={definition.key}
                value={active[definition.key]}
                onChange={(value) =>
                  update({ ...active, [definition.key]: value })
                }
              />
            ))}
            <h3>Checkpoint Timing</h3>
            <p className="muted">Applies to all instruments</p>
            <NumericParameter
              label="Lead Time · Seconds"
              hint="How early price guidance starts before a checkpoint. More time spreads the correction out."
              min={1}
              max={120}
              value={anchor.lead_s}
              onChange={(lead_s) => onAnchor({ ...anchor, lead_s })}
            />
            <NumericParameter
              label="Tolerance · Seconds"
              hint="How long after a checkpoint the engine allows a target hit to be recorded. Larger values allow more time to settle."
              min={0}
              max={30}
              value={anchor.tolerance_s}
              onChange={(tolerance_s) => onAnchor({ ...anchor, tolerance_s })}
            />
            <NumericParameter
              label="Anchor Slices"
              hint="Splits a checkpoint correction into smaller orders. More slices make the approach more gradual."
              min={1}
              max={50}
              value={anchor.slices}
              onChange={(slices) => onAnchor({ ...anchor, slices })}
            />
          </aside>
        )}
      </div>
      <ConfirmEvent
        isOpen={isResetOpen}
        onOpenChange={setIsResetOpen}
        title="Reset to Default"
        description={`Restore Normal parameters for ${symbol}?`}
        isBusy={false}
        onConfirm={() => {
          update({ ...presets.presets.Normal });
          setIsResetOpen(false);
        }}
      />
    </>
  );
}
