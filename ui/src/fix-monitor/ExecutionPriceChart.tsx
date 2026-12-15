import { useEffect, useRef, useState } from "react";
import type { EngineEvent } from "../types";
import { time, money, number } from "../shared/lib/format";
/** Plot every execution at its actual timestamp and price, retaining same-time fills and IDs. */
export function ExecutionPriceChart({ fills }: { fills: EngineEvent[] }) {
  const containerRef = useRef<HTMLDivElement>(null);
  const [chartWidth, setChartWidth] = useState(600);
  // Match SVG coordinates to the panel so labels keep their size at every viewport.
  useEffect(() => {
    const element = containerRef.current;
    if (!element) return;
    const observer = new ResizeObserver(([entry]) =>
      setChartWidth(Math.max(280, entry.contentRect.width)),
    );
    observer.observe(element);
    return () => observer.disconnect();
  }, []);
  const sorted = [...fills].sort(
    (a, b) => a.simTimeMs - b.simTimeMs || a.sequence - b.sequence,
  );
  const first = sorted[0].simTimeMs,
    last = sorted.at(-1)!.simTimeMs;
  const span = Math.max(1000, last - first);
  const lowerTime = first - span * 0.05,
    upperTime = last + span * 0.05;
  const prices = sorted.map((fill) => fill.lastPx / 100);
  const low = Math.min(...prices),
    high = Math.max(...prices);
  const padding = Math.max(0.05, (high - low) * 0.12);
  const min = low - padding,
    max = high + padding;
  const x = (timestamp: number) =>
    36 +
    ((timestamp - lowerTime) / (upperTime - lowerTime)) * (chartWidth - 116);
  const y = (price: number) => 250 - ((price - min) / (max - min)) * 224;
  const maxVolume = Math.max(...sorted.map((fill) => fill.lastQty));
  return (
    <div className="execution-price-chart" ref={containerRef}>
      <svg
        viewBox={`0 0 ${chartWidth} 360`}
        preserveAspectRatio="xMidYMid meet"
        role="img"
        aria-label="Execution prices and quantities at actual execution times"
      >
        {[0, 1, 2, 3, 4].map((index) => {
          const price = min + ((max - min) * index) / 4;
          return (
            <g key={index}>
              <line
                x1="36"
                x2={chartWidth - 80}
                y1={y(price)}
                y2={y(price)}
                stroke="#263044"
              />
              <text x={chartWidth - 70} y={y(price) + 4}>
                {money(price)}
              </text>
            </g>
          );
        })}
        <polyline
          points={sorted
            .map((fill) => `${x(fill.simTimeMs)},${y(fill.lastPx / 100)}`)
            .join(" ")}
          fill="none"
          stroke="#b9a4dc"
          strokeDasharray="3 3"
        />
        {sorted.map((fill) => (
          <g
            key={fill.sequence}
            tabIndex={0}
            aria-label={`ExecID ${fill.execId}, ${number(fill.lastQty)} at ₹${money(fill.lastPx / 100)}`}
          >
            <title>{`ExecID ${fill.execId} · ${time(fill.simTimeMs, true)} · ${number(fill.lastQty)} at ₹${money(fill.lastPx / 100)}`}</title>
            <rect
              x={x(fill.simTimeMs) - 3}
              y={325 - (fill.lastQty / maxVolume) * 55}
              width="6"
              height={(fill.lastQty / maxVolume) * 55}
              fill="#6ee7b755"
            />
            <text x={x(fill.simTimeMs)} y="265" textAnchor="middle">
              {number(fill.lastQty)}
            </text>
            <circle
              cx={x(fill.simTimeMs)}
              cy={y(fill.lastPx / 100)}
              r="4"
              fill="#b9a4dc"
            />
          </g>
        ))}
        {(last - first < 1000
          ? [2]
          : chartWidth < 480
            ? [0, 2, 4]
            : [0, 1, 2, 3, 4]
        ).map((index) => {
          const timestamp = lowerTime + ((upperTime - lowerTime) * index) / 4;
          return (
            <text key={index} x={x(timestamp)} y="348" textAnchor="middle">
              {time(timestamp, true)}
            </text>
          );
        })}
        <text x="8" y="290">
          Qty
        </text>
      </svg>
    </div>
  );
}
