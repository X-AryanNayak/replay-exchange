import { ErrorNotice } from "../../shared/components/ui";
import { Metric } from "../../shared/components/Metric";
import { InfoHelp } from "../../shared/components/InfoHelp";
import { useMemo, useState } from "react";
import { InstrumentFilter } from "../../shared/components/InstrumentFilter";
import * as Slider from "@radix-ui/react-slider";
import type { Replay } from "../../types";
import { ComparisonChart } from "../../shared/components/Charts";
import { time } from "../../shared/lib/format";
/** Select one interval-aligned slice with synchronized slider, dropdowns and chart bounds. */
export function WindowStep({
  replay,
  window,
  onChange,
}: {
  replay: Replay;
  window: [number, number];
  onChange: (window: [number, number]) => void;
}) {
  const [plotGeometry, setPlotGeometry] = useState<{
    left: number;
    width: number;
  }>();
  const [selected, setSelected] = useState<string[]>([]);
  const visible = useMemo(
    () =>
      replay.instruments.filter(
        (item) => !selected.length || selected.includes(item.instrument.symbol),
      ),
    [replay.instruments, selected],
  );
  const timestamps = Array.from(
    { length: Math.floor((replay.end - replay.start) / replay.intervalMs) + 1 },
    (_, index) => replay.start + index * replay.intervalMs,
  );
  const interval = replay.intervalMs;
  const duration = (window[1] - window[0]) / 60000;
  const positions = window.map(
    (stamp) => (stamp - replay.start) / (replay.end - replay.start),
  );
  const plotWidth = plotGeometry?.width ?? 600;
  const plotStyle = {
    left: plotGeometry?.left ?? 0,
    width: plotGeometry?.width ?? "calc(100% - 96px)",
  };
  const tight = (positions[1] - positions[0]) * plotWidth < 210;
  // Label real candle boundaries, leaving space for both endpoint times.
  const candleMinutes = interval / 60000;
  const sessionMinutes = (replay.end - replay.start) / 60000;
  const minGap = (sessionMinutes * 96) / plotWidth;
  const step =
    [1, 2, 5, 10, 15, 30, 60, 90, 120].find(
      (n) => n >= minGap && n % candleMinutes === 0,
    ) ?? sessionMinutes;
  const ticks = [0];
  for (let minute = step; minute <= sessionMinutes - minGap; minute += step)
    ticks.push(minute);
  ticks.push(sessionMinutes);
  const missing = replay.instruments.filter((series) => {
    const times = new Set(series.candles.map((candle) => candle.ts));
    for (
      let timestamp = window[0];
      timestamp < window[1];
      timestamp += interval
    )
      if (!times.has(timestamp)) return true;
    return false;
  });
  return (
    <>
      <div className="section-title">
        <h1>Trading Window</h1>
      </div>
      <div className="panel window-panel">
        <div className="panel-heading">
          <div className="window-filter-controls">
            <InstrumentFilter
              symbols={replay.instruments.map((item) => item.instrument.symbol)}
              selected={selected}
              onChange={setSelected}
            />
            <InfoHelp label="About Chart Prices">
              Multiple instruments show percentage change from their first
              close. Select one instrument to see actual rupee prices.
            </InfoHelp>
          </div>
        </div>
        <p className="chart-caption">
          Historical closing prices ·{" "}
          {visible.map((item) => item.instrument.symbol).join(", ")}
        </p>
        <div className="slice-chart">
          <ComparisonChart
            series={visible}
            bounds={[replay.start, replay.end]}
            onPlotGeometry={setPlotGeometry}
          />
          <div className="window-shading" aria-hidden="true" style={plotStyle}>
            {positions[0] > 0 && (
              <div
                className="excluded-before"
                style={{ width: 100 * positions[0] + "%" }}
              />
            )}
            {positions[1] < 1 && (
              <div
                className="excluded-after"
                style={{ width: 100 - 100 * positions[1] + "%" }}
              />
            )}
          </div>
        </div>
        <div className="aligned-range">
          <div className="range-control" style={plotStyle}>
            <div
              className="window-axis"
              aria-label="Visible chart range in IST"
            >
              {ticks.map((minute) => {
                const stamp = replay.start + minute * 60000;
                const endpoint = minute === 0 || minute === sessionMinutes;
                return (
                  <span
                    key={stamp}
                    style={{ left: `${(100 * minute) / sessionMinutes}%` }}
                  >
                    {time(stamp)}
                    {endpoint ? " IST" : ""}
                  </span>
                );
              })}
            </div>
            <Slider.Root
              className="slider range-slider"
              min={0}
              max={timestamps.length - 1}
              step={1}
              minStepsBetweenThumbs={1}
              value={window.map((timestamp) =>
                Math.round((timestamp - replay.start) / interval),
              )}
              onValueChange={(values) =>
                onChange([
                  replay.start + values[0] * interval,
                  replay.start + values[1] * interval,
                ])
              }
            >
              <Slider.Track className="slider-track">
                <Slider.Range className="slider-range" />
              </Slider.Track>
              <Slider.Thumb
                aria-label="Window start"
                aria-valuetext={time(window[0]) + " IST"}
                className="slider-thumb"
              />
              <Slider.Thumb
                aria-label="Window end"
                aria-valuetext={time(window[1]) + " IST"}
                className="slider-thumb"
              />
            </Slider.Root>
            <div className={tight ? "range-labels tight" : "range-labels"}>
              {window.map((stamp, i) => (
                <span
                  key={i}
                  style={{
                    left: `clamp(48px, ${100 * positions[i]}%, 100% - 48px)`,
                  }}
                >
                  {i === 0 ? "Start" : "End"} {time(stamp)} IST
                </span>
              ))}
            </div>
          </div>
        </div>
        <div className="metrics-grid">
          <label className="field">
            Start Time
            <select
              aria-label="Start Time"
              value={window[0]}
              onChange={(event) =>
                onChange([Number(event.target.value), window[1]])
              }
            >
              {timestamps
                .filter((timestamp) => timestamp < window[1])
                .map((timestamp) => (
                  <option key={timestamp} value={timestamp}>
                    {time(timestamp)} IST
                  </option>
                ))}
            </select>
          </label>
          <label className="field">
            End Time
            <select
              aria-label="End Time"
              value={window[1]}
              onChange={(event) =>
                onChange([window[0], Number(event.target.value)])
              }
            >
              {timestamps
                .filter((timestamp) => timestamp > window[0])
                .map((timestamp) => (
                  <option key={timestamp} value={timestamp}>
                    {time(timestamp)} IST
                  </option>
                ))}
            </select>
          </label>
          <Metric
            label="Duration"
            value={`${Math.floor(duration / 60)}h ${duration % 60}m`}
          />
          <Metric
            label="Checkpoints"
            value={String((window[1] - window[0]) / interval)}
          />
        </div>
      </div>
      <ErrorNotice
        message={
          missing.length
            ? `Missing data in this window: ${missing.map((item) => item.instrument.symbol).join(", ")}. Choose a shorter slice or replace the source files.`
            : null
        }
      />
    </>
  );
}
