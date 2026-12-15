import { useEffect } from "react";
import { request } from "../lib/api";
import { useWorkspace } from "../store/store";
import type { Replay, RunStatus } from "../../types";
/** Poll lifecycle and restore active inputs; socket reconnection always resubscribes for fresh snapshots.
 * @param isPreview Explicit visual-preview mode never contacts or mutates backend services.
 */
export function useBackend(isPreview: boolean) {
  useEffect(() => {
    if (isPreview) return;
    let isDisposed = false;
    let pollTimer: ReturnType<typeof setTimeout>;
    let hasConfiguration = false;
    const poll = async () => {
      try {
        const status = await request<RunStatus>("/api/run/status");
        if (isDisposed) return;
        useWorkspace.getState().set({ status });
        if (status.state === "IDLE") {
          if (hasConfiguration) useWorkspace.getState().clear();
          hasConfiguration = false;
        } else if (!hasConfiguration) {
          const data = await request<{ replay?: Replay }>(
            "/api/run/configuration",
          );
          if (!isDisposed && data.replay) {
            const state = useWorkspace.getState();
            state.set({
              replay: data.replay,
              selectedSymbol:
                state.selectedSymbol ||
                data.replay.instruments[0]?.instrument.symbol ||
                "",
              subscribedSymbols: state.subscribedSymbols.length
                ? state.subscribedSymbols
                : data.replay.instruments.map((item) => item.instrument.symbol),
            });
            hasConfiguration = true;
          }
        }
      } catch {
        /* A separate connection strip retains the last truthful state during outages. */
      } finally {
        if (!isDisposed) pollTimer = setTimeout(poll, 1500);
      }
    };
    void poll();
    return () => {
      isDisposed = true;
      clearTimeout(pollTimer);
    };
  }, [isPreview]);
  useEffect(() => {
    if (isPreview) return;
    let isDisposed = false;
    let retryTimer: ReturnType<typeof setTimeout>;
    let socket: WebSocket;
    let previousSymbols: string[] = [];
    const connect = () => {
      useWorkspace.getState().set({ connection: "connecting" });
      socket = new WebSocket(
        `${location.protocol === "https:" ? "wss" : "ws"}://${location.host}/ws/market`,
      );
      socket.onopen = () => {
        useWorkspace
          .getState()
          .set({ connection: "connected", streamFailure: null });
        previousSymbols = [];
        sync();
      };
      socket.onmessage = (event) => {
        try {
          useWorkspace.getState().ingest(JSON.parse(event.data));
        } catch {
          useWorkspace.getState().set({
            streamFailure: "Unreadable market stream. Reconnect to recover.",
          });
        }
      };
      socket.onclose = () => {
        if (!isDisposed) {
          useWorkspace.getState().set({ connection: "offline" });
          retryTimer = setTimeout(connect, 2000);
        }
      };
    };
    const sync = () => {
      if (socket?.readyState !== WebSocket.OPEN) return;
      const symbols = useWorkspace.getState().subscribedSymbols;
      const added = symbols.filter(
        (symbol) => !previousSymbols.includes(symbol),
      );
      const removed = previousSymbols.filter(
        (symbol) => !symbols.includes(symbol),
      );
      if (removed.length)
        socket.send(
          JSON.stringify({ action: "unsubscribe", symbols: removed }),
        );
      if (added.length)
        socket.send(JSON.stringify({ action: "subscribe", symbols: added }));
      previousSymbols = [...symbols];
    };
    const unsubscribe = useWorkspace.subscribe((state) => {
      if (state.subscribedSymbols !== previousSymbols) sync();
    });
    connect();
    return () => {
      isDisposed = true;
      clearTimeout(retryTimer);
      unsubscribe();
      socket?.close();
    };
  }, [isPreview]);
  useEffect(() => {
    if (isPreview) return;
    let isDisposed = false;
    let socket: WebSocket;
    let timer: ReturnType<typeof setTimeout>;
    const connect = () => {
      socket = new WebSocket(
        `${location.protocol === "https:" ? "wss" : "ws"}://${location.host}/ws/fix`,
      );
      socket.onopen = () =>
        useWorkspace.getState().set({ fixConnection: "connected" });
      socket.onmessage = (event) => {
        try {
          const data = JSON.parse(event.data);
          if (data.sessions)
            useWorkspace.getState().set({
              sessions: data.sessions,
              fixRevision: useWorkspace.getState().fixRevision + 1,
            });
        } catch {
          /* Invalid frames leave the last REST-backed page intact. */
        }
      };
      socket.onclose = () => {
        if (!isDisposed) {
          useWorkspace.getState().set({ fixConnection: "offline" });
          timer = setTimeout(connect, 2000);
        }
      };
    };
    connect();
    return () => {
      isDisposed = true;
      clearTimeout(timer);
      socket?.close();
    };
  }, [isPreview]);
}
