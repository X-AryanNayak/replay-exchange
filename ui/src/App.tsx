import { useEffect } from "react";
import { PanelTop } from "lucide-react";
import { SetupWizard } from "./simulation/setup/SetupWizard";
import { MarketView } from "./simulation/market/MarketView";
import { OrderWorkbench } from "./verification/OrderWorkbench";
import { FixMonitor } from "./fix-monitor/FixMonitor";
import { OrdersWorkspace } from "./orders/OrdersWorkspace";
import { useWorkspace } from "./shared/store/store";
import { useBackend } from "./shared/hooks/useBackend";
/** Keep Market, FIX, Algo and Trace in four independent work areas. */
export function App({ isPreview = false }: { isPreview?: boolean }) {
  useBackend(isPreview);
  useEffect(() => {
    const aliases: Record<string, string> = {
      "/": "/exchange",
      "/fix": "/fix-dashboard",
      "/algo": "/order-dashboard",
      "/orders": "/order-dashboard",
      "/verify": "/trace",
    };
    const target =
      location.hash === "#verify"
        ? "/trace"
        : location.hash === "#fix"
          ? "/fix-dashboard"
          : aliases[location.pathname];
    if (target) location.replace(target + location.search);
  }, []);
  const view =
    ["/trace", "/verify"].includes(location.pathname) ||
    location.hash === "#verify"
      ? "trace"
      : ["/order-dashboard", "/algo", "/orders"].includes(location.pathname)
        ? "algo"
        : ["/fix-dashboard", "/fix"].includes(location.pathname) ||
            location.hash === "#fix"
          ? "fix"
          : "market";
  useEffect(() => {
    document.title = `${{ market: "Exchange", fix: "FIX Dashboard", algo: "Order Dashboard", trace: "Trace" }[view]} | Replay Exchange`;
  }, [view]);
  const status = useWorkspace((state) => state.status);
  const isSetup = !status || status.state === "IDLE";
  return (
    <>
      <a href="#workspace-content" className="skip-link">
        Skip to workspace
      </a>
      {isPreview && (
        <div className="preview-banner">
          <PanelTop size={16} />
          <strong>Design preview</strong> · Sample data only. All backend
          actions are disabled.<a href="/exchange">Open connected workspace</a>
        </div>
      )}
      <div id="workspace-content">
        {isSetup && view === "market" && (
          <div hidden={view !== "market"}>
            <SetupWizard />
          </div>
        )}
        {!isSetup && view === "market" && <MarketView isPreview={isPreview} />}
        {view === "trace" && <OrderWorkbench isPreview={isPreview} />}
        {view === "fix" && <FixMonitor isPreview={isPreview} />}
        {view === "algo" && <OrdersWorkspace isPreview={isPreview} />}
      </div>
    </>
  );
}
