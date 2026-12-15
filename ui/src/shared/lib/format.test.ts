import { describe, it, expect } from "vitest";
import { interpolateClock, time, tradingDay, money } from "./format";
describe("Exchange time and units", () => {
  it("keeps IST conversion separate from epoch storage", () => {
    const timestamp = Date.parse("2026-11-30T03:45:00Z");
    expect(time(timestamp, true)).toBe("09:15:00");
    expect(tradingDay(timestamp)).toBe("2026-11-30");
  });
  it("interpolates at most one sync interval during an outage", () => {
    expect(
      interpolateClock(
        { simTime: 10000, receivedAt: 100, isFrozen: false, windowEnd: 30000 },
        10000,
      ),
    ).toBe(11100);
  });
  it("never advances a frozen clock or past the window end", () => {
    expect(
      interpolateClock(
        { simTime: 10000, receivedAt: 100, isFrozen: true, windowEnd: 30000 },
        200,
      ),
    ).toBe(10000);
    expect(
      interpolateClock(
        { simTime: 10000, receivedAt: 100, isFrozen: false, windowEnd: 10050 },
        200,
      ),
    ).toBe(10050);
  });
  it("distinguishes unavailable prices from zero", () => {
    expect(money(undefined)).toBe("—");
    expect(money(0)).toBe("0.00");
    expect(money(1234.5)).toBe("1,234.50");
  });
});
