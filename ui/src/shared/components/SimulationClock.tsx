import { time } from "../lib/format";
import { useWorkspace } from "../store/store";

const labels: Record<string, string> = {
  IDLE: "Awaiting simulation",
  STARTING: "Starting",
  RUNNING: "Live",
  FROZEN: "Frozen",
  ENDING: "Ending",
  ENDED: "Ended",
  RESETTING: "Resetting",
  FAILED: "Failed",
};

/** Read existing snapshots only. FIX connectivity is independent of simulation state. */
export function SimulationClock({
  status,
  offline = false,
  monitorConnected,
}: {
  status?: {
    state: string;
    clock: { simTime: number; windowStart: number };
  } | null;
  offline?: boolean;
  monitorConnected?: boolean;
}) {
  const sync = useWorkspace((s) => s.clock);
  const state = status?.state ?? "IDLE";
  const clock = status?.clock;
  const synced =
    state === "RUNNING" &&
    sync &&
    clock &&
    sync.windowStart === clock.windowStart;
  const marketTime = synced
    ? Math.max(sync.simTime, clock.simTime)
    : clock?.simTime;
  const monitor = monitorConnected !== undefined;
  const label = monitor
    ? monitorConnected
      ? "Monitor connected"
      : "Monitor reconnecting"
    : offline
      ? "Disconnected"
      : (labels[state] ?? state);
  const tone = monitor
    ? monitorConnected
      ? "green"
      : "amber"
    : offline || state === "FAILED"
      ? "red"
      : state === "RUNNING"
        ? "green"
        : state === "FROZEN"
          ? "amber"
          : "";
  return (
    <>
      <span className={`status-dot ${tone}`} aria-hidden="true" />
      <small role="status">
        {label}
        {!offline && state !== "IDLE" && marketTime
          ? ` \u00b7 ${time(marketTime, true)} IST`
          : ""}
      </small>
    </>
  );
}
