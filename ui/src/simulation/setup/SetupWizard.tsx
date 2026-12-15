import { ReviewCard } from "../../shared/components/ReviewCard";
import { useEffect, useState } from "react";
import {
  Check,
  ChevronLeft,
  ChevronRight,
  Database,
  Clock3,
  SlidersHorizontal,
  ClipboardCheck,
  ShieldCheck,
  Play,
  RefreshCw,
} from "lucide-react";
import { longestSharedWindow } from "./tradingWindow";
import { InstrumentStep } from "./InstrumentStep";
import { WindowStep } from "./WindowStep";
import { BehaviorStep } from "./BehaviorStep";
import { Button, ErrorNotice } from "../../shared/components/ui";
import { request, post } from "../../shared/lib/api";
import { downloadDays } from "../../shared/lib/format";
import { useWorkspace } from "../../shared/store/store";
import type {
  InstrumentRow,
  Presets,
  Parameters,
  Prepared,
  SetupRequest,
  RunStatus,
  Anchor,
} from "../../types";
const steps = [
  { title: "Instruments", description: "Choose your market", icon: Database },
  { title: "Time Range", description: "Slice the trading day", icon: Clock3 },
  {
    title: "Behaviour",
    description: "Shape the activity",
    icon: SlidersHorizontal,
  },
  {
    title: "Review",
    description: "Ready when you are",
    icon: ClipboardCheck,
  },
];
/** Orchestrate four validated steps. Start is the only action that mutates matching state. */
export function SetupWizard() {
  const [step, setStep] = useState(0);
  useEffect(() => {
    globalThis.scrollTo?.(0, 0);
  }, [step]);
  const [rows, setRows] = useState<InstrumentRow[]>([]);
  const [interval, setInterval] = useState(5);
  const [downloadDay, setDownloadDay] = useState(
    () => downloadDays([])[0] ?? "",
  );
  const [presets, setPresets] = useState<Presets | null>(null);
  const preset = "Normal";
  const [parameters, setParameters] = useState<Parameters | null>(null);
  const [overrides, setOverrides] = useState<Record<string, Parameters>>({});
  const [anchor, setAnchor] = useState<Anchor>({
    lead_s: 10,
    tolerance_s: 3,
    slices: 4,
  });
  const [seed, setSeed] = useState(42);
  const [prepared, setPrepared] = useState<Prepared | null>(null);
  const [window, setWindow] = useState<[number, number]>([0, 0]);
  const [isBusy, setIsBusy] = useState(false);
  const [isUploading, setIsUploading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const status = useWorkspace((state) => state.status);
  const connection = useWorkspace((state) => state.connection);
  const loadPresets = () =>
    request<Presets>("/api/setup/presets")
      .then((data) => {
        setPresets(data);
        setParameters(data.presets.Normal);
        setAnchor(data.anchor);
      })
      .catch(() =>
        setError(
          "Control service is unavailable. Start the backend, then retry the connection.",
        ),
      );
  // Presets come from the owning service so labels and sliders never disguise unsupported defaults.
  useEffect(() => {
    void loadPresets();
  }, []);
  const payload = (isFullDay = false): SetupRequest => ({
    instruments: rows.map(
      ({ instrument, source, reference, day: sourceDay }) => ({
        instrument,
        source,
        reference,
        day: sourceDay,
      }),
    ),
    day: rows[0]?.day || downloadDay,
    intervalMinutes: interval,
    windowStart: isFullDay ? null : window[0],
    windowEnd: isFullDay ? null : window[1],
    preset,
    parameters,
    overrides,
    seed,
    anchor,
  });
  const handleNext = async () => {
    if (
      step === 0 &&
      rows.some((row) => row.source === "CSV" && !row.reference)
    ) {
      return;
    }
    setError(null);
    setIsBusy(true);
    if (step === 0)
      setRows(rows.map((row) => ({ ...row, status: "Fetching", errors: [] })));
    try {
      const result = await post<Prepared>(
        "/api/setup/validate",
        payload(step === 0),
      );
      if (step === 0) {
        // Partial validation results must remain visible even when another instrument fails.
        setRows(
          rows.map((row) => {
            const series = result.replay.instruments.find(
              (item) => item.instrument.symbol === row.instrument.symbol,
            );
            const errors = result.errors
              .filter((message) =>
                message.startsWith(row.instrument.symbol + ":"),
              )
              .map((message) =>
                message.slice(row.instrument.symbol.length + 1).trim(),
              );
            return {
              ...row,
              candles: series?.candles ?? [],
              status: series && !errors.length ? "Parsed OK" : "Error",
              errors: errors.length
                ? errors
                : series
                  ? []
                  : ["Data could not be validated. Retry or upload a CSV."],
            };
          }),
        );
      }
      if (result.errors.length) {
        const general = result.errors.filter(
          (message) =>
            step !== 0 ||
            !rows.some((row) =>
              message.startsWith(row.instrument.symbol + ":"),
            ),
        );
        if (general.length) setError(general.join("\n"));
        return;
      }
      if (step === 0) {
        setPrepared(result);
        const sharedWindow = longestSharedWindow(result.replay);
        if (!sharedWindow) {
          setError(
            "The selected instruments have no shared candle. Choose another date or replace their CSV files.",
          );
          return;
        }
        setWindow(sharedWindow);
      }
      setStep(step + 1);
    } catch (error) {
      if (step !== 0) setError((error as Error).message);
      if (step === 0)
        setRows((current) =>
          current.map((row) =>
            row.status === "Fetching"
              ? { ...row, status: "Error", errors: [(error as Error).message] }
              : row,
          ),
        );
    } finally {
      setIsBusy(false);
    }
  };
  const handleStart = async () => {
    setIsBusy(true);
    setError(null);
    try {
      const status = await post<RunStatus>("/api/setup/start", payload());
      useWorkspace.getState().set({ status });
    } catch (error) {
      setError((error as Error).message);
    } finally {
      setIsBusy(false);
    }
  };
  return (
    <div className="wizard-layout">
      <aside className="wizard-sidebar">
        <nav aria-label="Setup progress">
          {steps.map((item, index) => (
            <button
              key={item.title}
              disabled={index >= step || isBusy}
              onClick={() => {
                setError(null);
                setStep(index);
              }}
              className={`step-item ${index === step ? "active" : ""} ${index < step ? "complete" : ""}`}
              aria-current={index === step ? "step" : undefined}
            >
              <span className="step-number">
                {index < step ? <Check size={16} /> : index + 1}
              </span>
              <span>
                <strong>{item.title}</strong>
              </span>
            </button>
          ))}
        </nav>
      </aside>
      <main className="wizard-main">
        <div className="wizard-content">
          {step === 0 && (
            <InstrumentStep
              rows={rows}
              setRows={setRows}
              interval={interval}
              onInterval={setInterval}
              day={downloadDay}
              onDay={setDownloadDay}
              isBusy={isBusy}
              onUploading={setIsUploading}
              onError={setError}
            />
          )}
          {step === 1 && prepared && (
            <WindowStep
              replay={prepared.replay}
              window={window}
              onChange={setWindow}
            />
          )}
          {step === 2 && presets && parameters && (
            <BehaviorStep
              replay={prepared!.replay}
              window={window}
              presets={presets}
              parameters={parameters}
              overrides={overrides}
              onOverrides={setOverrides}
              rows={rows}
              seed={seed}
              onSeed={setSeed}
              anchor={anchor}
              onAnchor={setAnchor}
            />
          )}
          {step === 3 && (
            <>
              <div className="section-title">
                <h1>Review & Start</h1>
                <p>
                  Review your simulation. No orders have been submitted yet.
                </p>
              </div>
              <div className="review-grid">
                <ReviewCard
                  icon={<Database />}
                  title="Your Market"
                  value={rows.length}
                  unit={rows.length === 1 ? "instrument" : "instruments"}
                />
                <ReviewCard
                  icon={<Clock3 />}
                  title="Trading Window"
                  value={`${Math.floor((window[1] - window[0]) / 3600000)}h ${Math.round(((window[1] - window[0]) % 3600000) / 60000)}m`}
                  unit="duration"
                />
                <ReviewCard
                  icon={<SlidersHorizontal />}
                  title="Market Behaviour"
                  value={
                    ["Normal", "Volatile"].find((name) =>
                      rows.every(
                        (row) =>
                          JSON.stringify(
                            overrides[row.instrument.symbol] ?? parameters,
                          ) === JSON.stringify(presets?.presets[name]),
                      ),
                    ) ?? "Custom"
                  }
                />
              </div>
              <div className="readiness panel">
                <div>
                  <ShieldCheck size={22} />
                  <h2>Ready Checks</h2>
                </div>
                <span>
                  <i
                    className={`status-dot ${status?.engineReady ? "green" : "amber"}`}
                  />
                  {status?.engineReady ? "Engine ready" : "Waiting for engine"}
                </span>
                <span>
                  <i
                    className={`status-dot ${connection === "connected" ? "green" : "amber"}`}
                  />
                  {connection === "connected"
                    ? "Market stream connected"
                    : "Waiting for market-data service"}
                </span>
              </div>
              <p className="muted">
                The clock advances in real time. You can freeze it at any point
                and download the current report without stopping the run.
              </p>
            </>
          )}
          <ErrorNotice message={error} onDismiss={() => setError(null)} />
          {!presets && (
            <Button
              variant="ghost"
              onClick={() => {
                setError(null);
                void loadPresets();
              }}
            >
              <RefreshCw size={16} />
              Retry connection
            </Button>
          )}
        </div>
        <footer className="wizard-footer compact-navigation">
          <Button
            className="round-navigation"
            aria-label="Previous step"
            title="Previous"
            disabled={step === 0 || isBusy || isUploading}
            onClick={() => {
              setStep(step - 1);
              setError(null);
            }}
          >
            <ChevronLeft size={25} /> Previous
          </Button>
          <Button
            className="round-navigation"
            variant="primary"
            aria-label={step === 3 ? "Start simulation" : "Next step"}
            title={step === 3 ? "Start simulation" : "Next"}
            isLoading={isBusy}
            disabled={
              isUploading ||
              !rows.length ||
              rows.some((row) => row.source === "CSV" && !row.reference) ||
              !presets ||
              (step === 3 &&
                (!status?.engineReady || connection !== "connected"))
            }
            onClick={() => void (step === 3 ? handleStart() : handleNext())}
          >
            {!isBusy &&
              (step === 3 ? <Play size={20} /> : <ChevronRight size={25} />)}
            {step === 3
              ? "Start simulation"
              : step === 0
                ? "Download & Continue"
                : "Continue"}
          </Button>
        </footer>
      </main>
    </div>
  );
}
