const timeFormatter = new Intl.DateTimeFormat("en-GB", {
  timeZone: "Asia/Kolkata",
  hour: "2-digit",
  minute: "2-digit",
  second: "2-digit",
  hour12: false,
});
/** Render exchange time in IST without shifting the underlying UTC timestamp. */
export const time = (timestamp: number, seconds = false) =>
  timestamp ? timeFormatter.format(timestamp).slice(0, seconds ? 8 : 5) : "—";
/** Format a rupee amount after the caller converts it from paise. */
export const money = (value?: number) =>
  value === undefined || !Number.isFinite(value)
    ? "—"
    : new Intl.NumberFormat("en-IN", {
        minimumFractionDigits: 2,
        maximumFractionDigits: 2,
      }).format(value);
/** Round to a whole number and group digits using Indian conventions. */
export const number = (value: number) =>
  new Intl.NumberFormat("en-IN", { maximumFractionDigits: 0 }).format(value);
const dayFormatter = new Intl.DateTimeFormat("en-CA", {
  timeZone: "Asia/Kolkata",
  year: "numeric",
  month: "2-digit",
  day: "2-digit",
});
/** Return the trading date in IST for an epoch timestamp in milliseconds. */
export const tradingDay = (timestamp: number) => dayFormatter.format(timestamp);
/** Yahoo accepts completed dates in a 60-calendar-day window including today. */
export function downloadDays(holidays: string[], now = Date.now()) {
  const days: string[] = [];
  for (let offset = 1; offset < 60; offset++) {
    const day = tradingDay(now - offset * 86400000);
    if (
      ![0, 6].includes(new Date(day + "T12:00:00Z").getUTCDay()) &&
      !holidays.includes(day)
    )
      days.push(day);
  }
  return days;
}
/** Decode the FIX order status and preserve unknown characters. */
export const statusName = (code: number) =>
  ({
    "0": "New",
    "1": "Partially filled",
    "2": "Filled",
    "4": "Cancelled",
    "5": "Replaced",
    "8": "Rejected",
    C: "Expired",
  })[String.fromCharCode(code)] ?? String.fromCharCode(code);
/** Decode the FIX execution type and preserve unknown characters. */
export const executionName = (code: number) =>
  ({
    "0": "Accepted",
    F: "Trade",
    "4": "Cancelled",
    "5": "Replaced",
    "8": "Rejected",
    C: "Expired",
    I: "Status",
    D: "Restated",
  })[String.fromCharCode(code)] ?? String.fromCharCode(code);
/** Clamp visual interpolation to one sync interval; disconnected clocks must never run indefinitely. */
export function interpolateClock(
  sync: {
    simTime: number;
    receivedAt: number;
    isFrozen: boolean;
    windowEnd: number;
  },
  now: number,
) {
  return Math.min(
    sync.windowEnd || Infinity,
    sync.simTime +
      (sync.isFrozen ? 0 : Math.max(0, Math.min(1100, now - sync.receivedAt))),
  );
}
