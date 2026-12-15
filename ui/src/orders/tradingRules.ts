import type { Trace } from "../shared/hooks/useOrderEvidence";
/** Keep manual choices while valid. Defaults follow simulation time, including freezes. */
export function twapWindow(
  now: number,
  close: number,
  selection?: { start: number; end: number },
) {
  const first = (Math.floor(now / 60000) + 1) * 60000;
  if (first >= close) return { start: 0, end: 0 };
  const start =
    selection && selection.start >= first && selection.start < close
      ? selection.start
      : first;
  const end =
    selection && selection.end > start && selection.end <= close
      ? selection.end
      : Math.min(start + 5 * 60000, close);
  return { start, end };
}
/** Preview the server's whole-lot split; the submitted quantity is always the total for the entire run. */
export function planTwap(
  quantity: number,
  lot: number,
  start: number,
  end: number,
) {
  if (
    !Number.isSafeInteger(quantity) ||
    !Number.isSafeInteger(lot) ||
    lot <= 0 ||
    quantity <= 0 ||
    quantity % lot !== 0 ||
    end <= start
  )
    return [];
  const lots = quantity / lot;
  const count = Math.min(
    lots,
    500,
    Math.max(1, Math.ceil((end - start) / 60000)),
  );
  return Array.from({ length: count }, (_, index) => ({
    at: start + Math.floor(((end - start) * index) / count),
    quantity: (Math.floor(lots / count) + (index < lots % count ? 1 : 0)) * lot,
  }));
}
/** Collapse accepted report chains by connection and exchange order ID; reject reports never replace an active identity. */
export function getActiveOrders(orders: Trace[]): Trace[] {
  const latest = new Map<
    string,
    { order: Trace; report: Record<string, string> }
  >();
  for (const order of orders)
    for (const report of order.returned ?? []) {
      if (
        report[35] !== "8" ||
        !report[37] ||
        report[37] === "NONE" ||
        report[39] === "8" ||
        report[150] === "8"
      )
        continue;
      const key = `${order.session}:${report[37]}`;
      const previous = latest.get(key);
      const sequence = Number(report[34] ?? 0),
        priorSequence = Number(previous?.report[34] ?? 0);
      if (previous && sequence && priorSequence && sequence < priorSequence)
        continue;
      latest.set(key, { order, report });
    }
  return [...latest.values()]
    .filter(
      ({ report }) =>
        ["0", "1", "5"].includes(report[39]) && Number(report[151] ?? 1) > 0,
    )
    .map(({ order, report }) => ({
      ...order,
      clientId: report[11] ?? order.clientId,
      sent: {
        ...order.sent,
        11: report[11] ?? order.clientId,
        38: report[38] ?? order.sent[38],
      },
    }));
}
