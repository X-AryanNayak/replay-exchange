import { useEffect, useState } from "react";
type Tags = Record<string, string>;
export interface Trace {
  id: string;
  clientId: string;
  session: string;
  status: string;
  sent: Tags;
  returned: Tags[];
  errors: string[];
  currentStateError?: string;
  currentExchange?: {
    current: Record<string, unknown>;
    lifecycle: {
      execution: string;
      cumQty: number;
      leavesQty: number;
      simTime: number;
    }[];
  };
  exchange?: {
    receipt: {
      steps: { stage: string; responsibility: string; reason: number }[];
      after: Record<string, unknown>;
    };
    sharedMemory: Record<string, unknown>;
  };
}
export interface Snapshot {
  sessions: Record<string, boolean>;
  orders: Trace[];
  sent: number;
  passed: number;
  failed: number;
  waiting: number;
}
const empty: Snapshot = {
  sessions: {},
  orders: [],
  sent: 0,
  passed: 0,
  failed: 0,
  waiting: 0,
};
/** Poll one coherent snapshot of connections, orders and their evidence. */
export function useOrderEvidence(isPreview: boolean) {
  const [snapshot, setSnapshot] = useState<Snapshot>(empty);
  const [connectionError, setConnectionError] = useState("");
  // Refresh evidence as one atomic snapshot so column counts cannot come from different polling cycles.
  useEffect(() => {
    if (isPreview) return;
    let isDisposed = false;
    let timer: ReturnType<typeof setTimeout>;
    async function refresh() {
      try {
        const response = await fetch("/api/verification");
        if (!response.ok) throw new Error("Verification service unavailable");
        const value: Snapshot = await response.json();
        if (!isDisposed) {
          setSnapshot(value);
          setConnectionError("");
        }
      } catch (failure) {
        if (!isDisposed) setConnectionError(String(failure));
      } finally {
        if (!isDisposed) timer = setTimeout(refresh, 700);
      }
    }
    void refresh();
    return () => {
      isDisposed = true;
      clearTimeout(timer);
    };
  }, [isPreview]);
  return { snapshot, connectionError };
}
