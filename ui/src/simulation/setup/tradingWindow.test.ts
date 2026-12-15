import { describe, expect, it } from "vitest";
import { longestSharedWindow } from "./tradingWindow";
import type { Replay } from "../../types";

/** Provider gaps remain gaps; defaults select a genuine continuous intersection. */
describe("shared trading window", () => {
  const replay = (times: number[][]) =>
    ({
      intervalMs: 5,
      start: 0,
      end: 40,
      instruments: times.map((values) => ({
        candles: values.map((ts) => ({ ts })),
      })),
    }) as Replay;
  it("chooses the longest shared continuous interval without filling gaps", () => {
    expect(
      longestSharedWindow(
        replay([
          [0, 5, 10, 20, 25],
          [0, 5, 20, 25, 30],
        ]),
      ),
    ).toEqual([0, 10]);
    expect(
      longestSharedWindow(
        replay([
          [0, 10, 15, 20],
          [0, 10, 15, 20],
        ]),
      ),
    ).toEqual([10, 25]);
  });
  it("does not extend past the session when a closing observation is present", () => {
    const source = replay([
      [0, 5, 10, 15],
      [0, 5, 10, 15],
    ]);
    source.end = 15;
    expect(longestSharedWindow(source)).toEqual([0, 15]);
  });
  it("handles no overlap and a single shared candle", () => {
    expect(longestSharedWindow(replay([[0], [5]]))).toBeNull();
    expect(longestSharedWindow(replay([]))).toBeNull();
    expect(longestSharedWindow(replay([[5], [5, 10]]))).toEqual([5, 10]);
  });
});
