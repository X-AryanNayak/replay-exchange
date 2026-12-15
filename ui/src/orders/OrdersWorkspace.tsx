import { useTradingData } from "../shared/hooks/useTradingData";
import { SimulationClock } from "../shared/components/SimulationClock";
import { TradingPanel } from "./TradingPanel";
import { useOrderEvidence } from "../shared/hooks/useOrderEvidence";
import { ErrorNotice } from "../shared/components/ui";
/** Compose independent manual and algorithm orders; monitoring belongs to the FIX work area. */
export function OrdersWorkspace({
  isPreview = false,
}: {
  isPreview?: boolean;
}) {
  const data = useTradingData(isPreview);
  const { snapshot, connectionError } = useOrderEvidence(isPreview);
  return (
    <div className="orders-workspace">
      <header className="orders-heading fix-title">
        <h1>Order Dashboard</h1>
        <SimulationClock
          status={data.context.status}
          offline={!!data.pollError}
        />
      </header>
      <ErrorNotice
        message={
          connectionError || data.pollError
            ? "Backend connection lost. Reconnecting automatically."
            : null
        }
      />
      <TradingPanel
        data={data}
        isPreview={isPreview}
        sessions={snapshot.sessions}
        orders={snapshot.orders}
        onInspect={(id) => {
          location.href = `/trace?order=${encodeURIComponent(id)}`;
        }}
      />
    </div>
  );
}
