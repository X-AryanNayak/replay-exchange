import type { Anchor, Parameters, Replay, Series } from "../../types";

/** Calculate minute closes against each instrument's real historical checkpoints.
 * Reuse seeded random samples across edits so changes are attributable to parameters.
 * This sensitivity preview models background price pressure, not future client orders or matching results.
 * @returns Tick-aligned prices in paise, on the selected replay clock.
 */
export function calculateTrajectories(
  replay: Replay,
  window: [number, number],
  defaults: Parameters,
  overrides: Record<string, Parameters>,
  seed: number,
  anchor: Anchor,
): Series[] {
  return replay.instruments.map((series) => {
    const parameters = overrides[series.instrument.symbol] ?? defaults;
    let random =
      series.instrument.symbol
        .split("")
        .reduce(
          (hash, char) => Math.imul(hash, 31) + char.charCodeAt(0),
          seed,
        ) | 0;
    const sample = () => {
      random = (Math.imul(random, 1664525) + 1013904223) | 0;
      return ((random >>> 0) + 1) / 4294967297;
    };
    let displacement = 0;
    const tick = series.instrument.tickSize;
    const candles = [];
    const source = series.candles.filter(
      (candle) => candle.ts >= window[0] && candle.ts < window[1],
    );
    for (
      let timestamp = window[0];
      timestamp <= window[1];
      timestamp += 60000
    ) {
      const index = Math.min(
        source.length - 1,
        Math.floor((timestamp - window[0]) / replay.intervalMs),
      );
      const next = source[index];
      if (!next) continue;
      const previous = index ? source[index - 1].c : next.o;
      const fraction = Math.min(1, (timestamp - next.ts) / replay.intervalMs);
      const baseline = previous + (next.c - previous) * fraction;
      const normal =
        Math.sqrt(-2 * Math.log(sample())) * Math.cos(2 * Math.PI * sample());
      const pressure =
        Math.sqrt(parameters.lambda / 60) *
        parameters.p_marketable *
        Math.exp((parameters.size_mean - 4) / 4) *
        (1 + parameters.size_sigma / 3);
      const liquidity =
        Math.sqrt(8 / parameters.mm_levels) *
        parameters.mm_spacing_ticks *
        (1 + parameters.cancel_rate);
      displacement =
        displacement * Math.exp(-parameters.kappa) +
        ((normal * parameters.sigma * baseline) / 10000) * pressure * liquidity;
      const secondsToCheckpoint = ((1 - fraction) * replay.intervalMs) / 1000;
      const anchoring = Math.min(
        1,
        secondsToCheckpoint / Math.max(1, anchor.lead_s + anchor.tolerance_s),
      );
      const damping = Math.pow(anchoring, 1 / anchor.slices);
      // Endpoints and candle checkpoints use the observed historical close, with pressure between them.
      const isCheckpoint =
        timestamp > window[0] &&
        (timestamp - window[0]) % replay.intervalMs === 0;
      const observed = isCheckpoint
        ? timestamp === window[1]
          ? source.at(-1)!.c
          : previous
        : baseline;
      if (isCheckpoint) displacement = 0;
      const price = Math.max(
        tick,
        Math.round((observed + displacement * damping) / tick) * tick,
      );
      candles.push({
        ts: timestamp,
        o: price,
        h: price,
        l: price,
        c: price,
        v: 0,
      });
    }
    return { ...series, candles };
  });
}
