import type { Replay } from "../../types";

/** Find the longest uninterrupted window present in every instrument.
 * Step 1: Intersect actual candle timestamps without filling provider gaps.
 * Step 2: Group consecutive timestamps and retain the longest run (earliest on ties).
 * @param replay Validated historical series and candle interval.
 * @returns Start-inclusive/end-exclusive bounds, or null when no candle is shared.
 */
export function longestSharedWindow(replay: Replay): [number, number] | null {
  if (!replay.instruments.length) return null;
  const timestamps = replay.instruments.map(
    (series) => new Set(series.candles.map((candle) => candle.ts)),
  );
  const shared = [...timestamps[0]]
    .filter(
      (timestamp) =>
        timestamp >= replay.start &&
        timestamp < replay.end &&
        timestamps.every((values) => values.has(timestamp)),
    )
    .sort((left, right) => left - right);
  let best: [number, number] | null = null;
  let start = 0;
  let previous = 0;
  for (let index = 0; index < shared.length; index++) {
    const timestamp = shared[index];
    if (!index || timestamp !== previous + replay.intervalMs) start = timestamp;
    const end = Math.min(timestamp + replay.intervalMs, replay.end);
    if (!best || end - start > best[1] - best[0]) best = [start, end];
    previous = timestamp;
  }
  return best;
}
