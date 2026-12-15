import { useEffect, useState } from "react";
import type { Instrument } from "../../types";
export type TradingJob = {
  id: string;
  runId?: string;
  status: string;
  error: string;
  submittedQuantity: number;
  children: string[];
  slices: { at: number; quantity: number }[];
  order: {
    symbol: string;
    session: string;
    quantity: number;
    side: string;
    priceType: string;
    price?: number | string;
    lifetime: string;
  };
};
type Context = {
  runId: string;
  instruments: Instrument[];
  status: {
    state: string;
    clock: { simTime: number; windowStart: number; windowEnd: number };
  };
};
const emptyContext: Context = {
  runId: "",
  instruments: [],
  status: {
    state: "IDLE",
    clock: { simTime: 0, windowStart: 0, windowEnd: 0 },
  },
};
/** Own trading context and algorithm refreshes once for both independent composers. */
export function useTradingData(isPreview: boolean) {
  const [context, setContext] = useState<Context>(emptyContext);
  const [jobs, setJobs] = useState<TradingJob[]>([]);
  const [compatibility, setCompatibility] = useState<
    {
      enabled: boolean;
      "ord-type": string;
      tifs: string[];
      versions: string[];
      segments: string[];
    }[]
  >([]);
  const [pollError, setPollError] = useState("");
  useEffect(() => {
    if (isPreview) return;
    let disposed = false;
    let timer: ReturnType<typeof setTimeout>;
    const refresh = async () => {
      try {
        const response = await fetch("/api/trading");
        if (!response.ok) throw new Error("Trading service unavailable");
        const data = await response.json();
        if (!disposed) {
          setContext(data.context);
          setJobs(data.algorithms);
          setCompatibility(data.compatibility ?? []);
          setPollError("");
        }
      } catch (failure) {
        if (!disposed) setPollError(String(failure));
      } finally {
        if (!disposed) timer = setTimeout(refresh, 700);
      }
    };
    void refresh();
    return () => {
      disposed = true;
      clearTimeout(timer);
    };
  }, [isPreview]);
  return { context, jobs, setJobs, compatibility, pollError };
}
