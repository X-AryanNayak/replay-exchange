import type { EngineEvent, OrderView } from "../types";
import type { TradingJob } from "../shared/hooks/useTradingData";
import type { Trace } from "../shared/hooks/useOrderEvidence";
export type SessionOrder = OrderView & {
  schedule?: { key: string; status: string; isPending: boolean };
};
/** Join planned slices with real reports without inventing exchange IDs or duplicating submitted orders. */
export function sessionOrders(
  orders: OrderView[],
  jobs: TradingJob[],
  traces: Trace[],
  session: string,
): SessionOrder[] {
  const result: SessionOrder[] = [...orders];
  for (const job of jobs.filter((job) => job.order.session === session))
    job.slices.forEach((slice, index) => {
      const child = traces.find((trace) => trace.id === job.children[index]);
      const report = child?.returned
        ?.filter((report) => report[35] === "8")
        .at(-1);
      const exchangeId = Number(report?.[37]);
      if (
        child &&
        orders.some(
          (order) =>
            String(order.metadata?.clOrdId) === child.clientId ||
            (exchangeId > 0 && order.state.orderId === exchangeId),
        )
      )
        return;
      if (
        !job.children[index] &&
        !["SCHEDULED", "RUNNING"].includes(job.status)
      )
        return;
      const isPending = !(exchangeId > 0);
      result.push({
        schedule: {
          key: `${job.id}:${index}`,
          status: job.children[index] ? "Awaiting report" : "Scheduled",
          isPending,
        },
        metadata: {
          clOrdId: child?.clientId ?? "Not sent",
          symbol: job.order.symbol,
          side: job.order.side,
          qty: slice.quantity,
          price: job.order.price == null ? null : Number(job.order.price) * 100,
          ordType: job.order.priceType === "MARKET" ? "1" : "2",
          tif: "0",
          execInst: "",
        },
        state: {
          eventType: 1,
          sessionId: 0,
          instrumentIdx: 0,
          execType: 48,
          ordStatus: report?.[39]?.charCodeAt(0) ?? 48,
          rejectCode: 0,
          orderId: exchangeId > 0 ? exchangeId : 0,
          clOrdIdHash: 0,
          origClOrdIdHash: 0,
          execId: Number(report?.[17] ?? 0),
          lastQty: Number(report?.[32] ?? 0),
          lastPx: Number(report?.[31] ?? 0) * 100,
          cumQty: Number(report?.[14] ?? 0),
          leavesQty: Number(report?.[151] ?? slice.quantity),
          avgPx: Number(report?.[6] ?? 0) * 100,
          simTimeMs: slice.at,
          sequence: Number(report?.[34] ?? 0),
          tradeId: 0,
        } as EngineEvent,
      });
    });
  return result;
}
