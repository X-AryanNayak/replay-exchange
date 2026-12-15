import { IconButton } from "../../shared/components/IconButton";
import { Modal } from "../../shared/components/Modal";
import { SearchFrame } from "../../shared/components/SearchField";
import { InfoHelp } from "../../shared/components/InfoHelp";
import { useEffect, useState } from "react";
import { useDropzone } from "react-dropzone";
import * as Popover from "@radix-ui/react-popover";
import { Command } from "cmdk";
import { TradingDatePicker } from "./TradingDatePicker";
import * as Tabs from "@radix-ui/react-tabs";
import { UploadCloud, Info, Pencil, Trash2 } from "lucide-react";
import type { ColumnDef, CellContext } from "@tanstack/react-table";
import type { Instrument, InstrumentRow, Candle } from "../../types";
import { request } from "../../shared/lib/api";
import { money, tradingDay, downloadDays } from "../../shared/lib/format";
import { Badge, Button, Field, ErrorNotice } from "../../shared/components/ui";
import { DataTable } from "../../shared/components/DataTable";
type CatalogueInstrument = {
  symbol: string;
  name: string;
  reference: string;
  tickSize: number;
  isIndex: boolean;
};
// Keep the stateful status popover mounted when workspace heartbeat updates render the table.
function StatusCell({ row }: CellContext<InstrumentRow, unknown>) {
  return <InstrumentStatus row={row.original} />;
}
/** Build the shared source table; additions are real API responses rather than decorative chips. */
export function InstrumentStep({
  rows,
  setRows,
  interval,
  onInterval,
  day,
  onDay,
  onError,
  isBusy = false,
  onUploading,
}: {
  rows: InstrumentRow[];
  setRows: (rows: InstrumentRow[]) => void;
  interval: number;
  onInterval: (interval: number) => void;
  day: string;
  onDay: (day: string) => void;
  onError: (message: string) => void;
  isBusy?: boolean;
  onUploading?: (busy: boolean) => void;
}) {
  const [holidays, setHolidays] = useState<string[]>([]);
  const [holidayError, setHolidayError] = useState("");
  const [isCalendarReady, setIsCalendarReady] = useState(false);
  const loadHolidays = () => {
    setHolidayError("");
    request<string[]>("/api/setup/holidays")
      .then((dates) => {
        setHolidays(dates);
        setIsCalendarReady(true);
      })
      .catch(() =>
        setHolidayError("NSE calendar unavailable. Retry or upload CSV."),
      );
  };
  // Downloads stay disabled until the exchange holiday list arrives.
  useEffect(loadHolidays, []);
  useEffect(() => {
    if (interval !== 5 || !isCalendarReady) return;
    const days = downloadDays(holidays);
    if (!days.includes(day) && day !== (days[0] ?? "")) onDay(days[0] ?? "");
  }, [holidays, isCalendarReady, interval, day, onDay]);
  const [isYahooAvailable, setIsYahooAvailable] = useState(false);
  const [isUploading, setIsUploading] = useState(false);
  const [query, setQuery] = useState("");
  const [isSearching, setIsSearching] = useState(false);
  const [searchError, setSearchError] = useState("");
  const isLocked = isBusy || isUploading;
  const [companies, setCompanies] = useState<CatalogueInstrument[]>([]);
  const [isCompanyOpen, setIsCompanyOpen] = useState(false);
  const [editing, setEditing] = useState<InstrumentRow | null>(null);
  // Availability and search are independent of matching; abort stale searches as the user types.
  useEffect(() => {
    const controller = new AbortController();
    const checkAvailability = () =>
      request<{ available: boolean }>("/api/setup/yahoo-status", {
        signal: controller.signal,
      })
        .then((data) => setIsYahooAvailable(data.available))
        .catch(() => {
          if (!controller.signal.aborted) setIsYahooAvailable(false);
        });
    void checkAvailability();
    const timer = setInterval(() => void checkAvailability(), 10000);
    return () => {
      controller.abort();
      clearInterval(timer);
    };
  }, []);
  useEffect(() => {
    setCompanies([]);
    setSearchError("");
    if (query.trim().length < 1) {
      setIsSearching(false);
      return;
    }
    const controller = new AbortController();
    setIsSearching(true);
    const timer = setTimeout(() => {
      request<CatalogueInstrument[]>(
        "/api/instruments/search?q=" + encodeURIComponent(query.trim()),
        { signal: controller.signal },
      )
        .then((matches) => {
          if (!controller.signal.aborted) setCompanies(matches);
        })
        .catch(() => {
          if (!controller.signal.aborted)
            setSearchError(
              "Company search is unavailable. Retry or upload a CSV.",
            );
        })
        .finally(() => {
          if (!controller.signal.aborted) setIsSearching(false);
        });
    }, 200);
    return () => {
      clearTimeout(timer);
      controller.abort();
    };
  }, [query]);
  const handleUpload = async (files: File[]) => {
    if (files.length + rows.length > 50) {
      onError("Choose at most 50 instruments in total.");
      return;
    }
    setIsUploading(true);
    onUploading?.(true);
    const additions: InstrumentRow[] = [];

    for (const file of files) {
      try {
        const body = new FormData();
        body.append("file", file);
        const parsed = await request<{
          uploadId: string | null;
          instrument: Instrument;
          candles: Candle[];
          errors: string[];
        }>("/api/setup/csv?intervalMinutes=" + interval, {
          method: "POST",
          body,
        });
        if (
          [...rows, ...additions].some(
            (row) => row.instrument.symbol === parsed.instrument.symbol,
          )
        ) {
          if (parsed.uploadId)
            void request("/api/setup/csv/" + parsed.uploadId, {
              method: "DELETE",
            });
          onError(
            parsed.instrument.symbol + " is already in your instruments.",
          );
          continue;
        }
        const fileDay = parsed.candles[0]
          ? tradingDay(parsed.candles[0].ts)
          : "";
        const errors = parsed.errors;
        additions.push({
          id: crypto.randomUUID(),
          instrument: parsed.instrument,
          source: "CSV",
          day: fileDay,
          reference: parsed.uploadId ?? "",
          candles: parsed.candles,
          status: errors.length ? "Error" : "Pending",
          errors,
        });
      } catch (error) {
        onError(file.name + ": " + (error as Error).message);
      }
    }
    setRows([...rows, ...additions]);

    setIsUploading(false);
    onUploading?.(false);
  };
  const { getRootProps, getInputProps, isDragActive } = useDropzone({
    accept: { "text/csv": [".csv"] },
    maxFiles: 50,
    disabled: isLocked,
    onDrop: (files) => void handleUpload(files),
    onDropRejected: () =>
      onError(
        "Upload CSV files only, with no more than 50 files per selection.",
      ),
  });
  const addCompany = (company: CatalogueInstrument) => {
    if (!company.reference) {
      onError(
        `${company.name} is listed, but historical download is unavailable. Upload ${company.symbol}.csv to use this instrument.`,
      );
      return;
    }
    if (!isCalendarReady) {
      onError(
        "Load the NSE calendar before choosing a download date, or upload CSV.",
      );
      return;
    }
    if (!downloadDays(holidays).includes(day)) {
      onError("Choose an available trading day before adding this instrument.");
      return;
    }
    if (rows.length >= 50) {
      onError("The 50-instrument limit has been reached.");
      return;
    }
    if (rows.some((row) => row.instrument.symbol === company.symbol)) {
      onError(company.symbol + " is already selected.");
      return;
    }
    setRows([
      ...rows,
      {
        id: crypto.randomUUID(),
        source: "YAHOO",
        day,
        reference: company.reference,
        status: "Pending",
        errors: [],
        candles: [],
        instrument: {
          symbol: company.symbol,
          segment: "CASH",
          underlying: company.symbol,
          expiry: 0,
          strike: 0,
          putCall: null,
          lotSize: 1,
          tickSize: company.tickSize,
          bandPercent: 5,
          prevClose: null,
          circuitPercent: 5,
          rallyPercent: 10,
        },
      },
    ]);
    setIsCompanyOpen(false);
    setQuery("");
  };
  const remove = (row: InstrumentRow) => {
    setRows(rows.filter((item) => item.id !== row.id));
    if (row.source === "CSV" && row.reference)
      void request("/api/setup/csv/" + row.reference, {
        method: "DELETE",
      }).catch(() => {});
  };
  const columns: ColumnDef<InstrumentRow>[] = [
    {
      header: "Instrument",
      accessorFn: (row) => row.instrument.symbol,
      cell: ({ row }) => (
        <div className="symbol-cell">
          <span className="instrument-mark">
            {row.original.instrument.symbol.slice(0, 2)}
          </span>
          <div>
            <strong>{row.original.instrument.symbol}</strong>
            {row.original.instrument.underlying !==
              row.original.instrument.symbol && (
              <small>{row.original.instrument.underlying}</small>
            )}
          </div>
        </div>
      ),
    },
    {
      header: "Segment",
      accessorFn: (row) => row.instrument.segment,
      cell: ({ row }) => <Badge>{row.original.instrument.segment}</Badge>,
    },
    {
      header: "Source Date",
      accessorFn: (row) => row.day ?? "—",
      cell: ({ row }) =>
        row.original.day
          ? new Date(row.original.day + "T12:00:00").toLocaleDateString(
              "en-GB",
              { day: "numeric", month: "short", year: "numeric" },
            )
          : "—",
    },
    {
      header: "Lot",
      accessorFn: (row) => row.instrument.lotSize,
      enableSorting: false,
      enableColumnFilter: false,
    },
    {
      header: "Tick",
      enableSorting: false,
      enableColumnFilter: false,
      accessorFn: (row) => row.instrument.tickSize / 100,
      cell: ({ row }) => (
        <span className="numeric">
          ₹{money(row.original.instrument.tickSize / 100)}
        </span>
      ),
    },
    {
      header: "Status",
      accessorFn: (row) => row.status,
      cell: StatusCell,
    },
    {
      header: "",
      id: "actions",
      cell: ({ row }) => (
        <div className="row-actions">
          {!(
            row.original.source === "CSV" &&
            row.original.instrument.segment === "CASH"
          ) && (
            <IconButton
              disabled={isLocked}
              variant="ghost"
              label={"Edit " + row.original.instrument.symbol}
              onClick={() => setEditing(row.original)}
            >
              <Pencil size={15} />
            </IconButton>
          )}
          <IconButton
            variant="ghost"
            disabled={isLocked}
            label={"Remove " + row.original.instrument.symbol}
            onClick={() => remove(row.original)}
          >
            <Trash2 size={15} />
          </IconButton>
        </div>
      ),
    },
  ];
  return (
    <>
      <div className="instrument-heading">
        <h1>Build Your Market</h1>
        <Tabs.Root
          value={String(interval)}
          onValueChange={(value) => onInterval(Number(value))}
        >
          <Tabs.List className="interval-tabs" aria-label="Candle interval">
            <span
              className="interval-indicator"
              style={{ transform: `translateX(${interval === 5 ? 0 : 100}%)` }}
            />
            {[5, 1].map((value) => (
              <Tabs.Trigger
                key={value}
                value={String(value)}
                disabled={isLocked || (rows.length > 0 && value !== interval)}
                title={
                  rows.length
                    ? "Remove selected instruments to change interval"
                    : undefined
                }
              >
                {value} minute
              </Tabs.Trigger>
            ))}
          </Tabs.List>
        </Tabs.Root>
      </div>
      <div className="source-options">
        {interval === 5 && (
          <div className="source-date">
            <span className="source-label">
              Trading Date{" "}
              <InfoHelp label="About Trading Dates">
                Downloads cover the past 60 days. Weekends and NSE cash-market
                holidays are unavailable. Upload CSV for older dates.
              </InfoHelp>
            </span>
            <TradingDatePicker
              value={day}
              onChange={onDay}
              holidays={holidays}
              disabled={isLocked || !isCalendarReady}
            />
            <ErrorNotice
              message={holidayError}
              onDismiss={() => setHolidayError("")}
            />
            {!isCalendarReady && (
              <small role="status">
                <button className="text-link" onClick={loadHolidays}>
                  Retry Calendar
                </button>
              </small>
            )}
          </div>
        )}
        {interval === 5 && (
          <>
            <div className="source-search">
              <span className="source-label">Select NSE EQ Instrument</span>
              <Command shouldFilter={false}>
                <Popover.Root
                  open={isCompanyOpen && query.trim().length >= 1}
                  onOpenChange={setIsCompanyOpen}
                >
                  <Popover.Anchor asChild>
                    <SearchFrame className="ticker-input">
                      <Command.Input
                        aria-label="Search NSE EQ instruments"
                        placeholder="NSE EQ Name / Ticker"
                        value={query}
                        disabled={isLocked || rows.length >= 50}
                        onFocus={() => setIsCompanyOpen(true)}
                        onValueChange={(value) => {
                          setQuery(value);
                          setIsCompanyOpen(true);
                        }}
                      />
                    </SearchFrame>
                  </Popover.Anchor>
                  <Popover.Portal>
                    <Popover.Content
                      className="popover ticker-results"
                      align="start"
                      sideOffset={4}
                      collisionPadding={12}
                      onOpenAutoFocus={(event) => event.preventDefault()}
                      onCloseAutoFocus={(event) => event.preventDefault()}
                    >
                      <Command.List aria-label="Matching companies">
                        <Command.Empty>
                          {isSearching ? (
                            "Searching…"
                          ) : searchError ? (
                            <ErrorNotice
                              message={searchError}
                              onDismiss={() => setSearchError("")}
                            />
                          ) : (
                            "No matching NSE EQ instruments."
                          )}
                        </Command.Empty>
                        {companies.map((company) => (
                          <Command.Item
                            key={company.symbol}
                            value={company.symbol}
                            onSelect={() => addCompany(company)}
                          >
                            <strong>{company.symbol}</strong>
                            <span>
                              {company.name}
                              {company.isIndex ? " · Index" : ""}
                              {!company.reference ? " · CSV Required" : ""}
                            </span>
                          </Command.Item>
                        ))}
                      </Command.List>
                    </Popover.Content>
                  </Popover.Portal>
                </Popover.Root>
              </Command>
              <small>
                {!isYahooAvailable
                  ? "Yahoo offline · CSV available"
                  : "Search by symbol or name"}
              </small>
            </div>
          </>
        )}
        <div className="source-upload">
          <div className="upload-caption">
            <span className="source-label">
              Upload CSV · Cash equities, Futures & Options
            </span>
            <Popover.Root>
              <Popover.Trigger asChild>
                <button
                  className="icon-help"
                  aria-label="CSV formats and required columns"
                >
                  <Info size={16} />
                </button>
              </Popover.Trigger>
              <Popover.Portal>
                <Popover.Content
                  className="popover csv-help"
                  sideOffset={8}
                  collisionPadding={12}
                >
                  <strong>CSV format · all segments</strong>
                  <p>
                    Required: timestamp, open, high, low, close. Volume is
                    optional.
                  </p>
                  <p>
                    Use rupee prices and IST timestamps such as 2026-12-04
                    09:15:00. Rows must follow the selected candle interval and
                    one trading date.
                  </p>
                  <p>
                    Cash (CM): SYMBOL.csv
                    <br />
                    Futures: SYMBOL_FUT_YYYYMMDD.csv
                    <br />
                    Options: SYMBOL_OPT_YYYYMMDD_STRIKE_CE.csv (or PE)
                  </p>
                  <p>
                    Futures and options are available only by CSV. Edit their
                    lot and tick sizes after upload.
                  </p>
                </Popover.Content>
              </Popover.Portal>
            </Popover.Root>
          </div>
          <div
            {...getRootProps()}
            className={`csv-drop ${isDragActive ? "drag-active" : ""}`}
          >
            <input
              {...getInputProps()}
              aria-label="Upload historical CSV files"
            />
            <UploadCloud size={23} />
            <span>
              {isUploading ? "Reading files…" : "Drop files or browse"}
            </span>
          </div>
          <div className="csv-filenames">
            <span>Cash (CM): SYMBOL.csv</span>
            <span>FUT: SYMBOL_FUT_YYYYMMDD.csv</span>
            <span>OPT: SYMBOL_OPT_YYYYMMDD_STRIKE_CE/PE.csv</span>
          </div>
        </div>
      </div>
      <section className="panel instrument-panel">
        <div className="panel-heading">
          <h2>
            Selected Instruments{" "}
            <span className="count-label">{rows.length} / 50</span>
          </h2>
          <span className="muted">
            {rows.length
              ? "Download & continue validates every selected instrument"
              : "One Date per Instrument"}
          </span>
        </div>
        {rows.length ? (
          <DataTable
            data={rows}
            columns={columns}
            label="Selected Instruments"
          />
        ) : (
          <div className="instrument-empty">
            <h3>Your instruments will appear here</h3>
            <p>Search for cash equities or upload CSV files.</p>
          </div>
        )}
      </section>
      {editing && (
        <MetadataDialog
          row={editing}
          onClose={() => setEditing(null)}
          holidays={holidays}
          onSave={(instrument, sourceDay) => {
            setRows(
              rows.map((row) =>
                row.id === editing.id
                  ? {
                      ...row,
                      instrument,
                      day: sourceDay,
                      status: row.reference ? "Pending" : "Error",
                      errors: row.reference ? [] : row.errors,
                    }
                  : row,
              ),
            );
            setEditing(null);
          }}
        />
      )}
    </>
  );
}
/** Present a readable row outcome on hover or keyboard focus, outside the scrolling table. */
function InstrumentStatus({ row }: { row: InstrumentRow }) {
  const [isOpen, setIsOpen] = useState(false);
  const tone =
    row.status === "Error"
      ? "red"
      : row.status === "Parsed OK"
        ? "green"
        : "amber";
  const label =
    row.status === "Parsed OK"
      ? "Ready"
      : row.status === "Error"
        ? "Needs attention"
        : row.status === "Fetching"
          ? "Downloading"
          : "Pending";
  return (
    <Popover.Root open={isOpen} onOpenChange={setIsOpen}>
      <Popover.Anchor asChild>
        <button
          type="button"
          onPointerEnter={(event) => {
            if (event.pointerType !== "touch") setIsOpen(true);
          }}
          onPointerLeave={(event) => {
            if (event.pointerType !== "touch") setIsOpen(false);
          }}
          onFocus={() => setIsOpen(true)}
          onBlur={() => setIsOpen(false)}
          onClick={() => setIsOpen(true)}
          onKeyDown={(event) => {
            if (event.key === "Escape") setIsOpen(false);
          }}
          aria-description={row.errors.join(" ")}
          className={`instrument-status ${tone}`}
          aria-label={`${row.instrument.symbol}: ${label}`}
        >
          <i className={`status-dot ${tone}`} />
          {label}
        </button>
      </Popover.Anchor>
      <Popover.Portal>
        <Popover.Content
          role="tooltip"
          className="popover status-explanation"
          side="top"
          sideOffset={6}
          collisionPadding={12}
          onOpenAutoFocus={(event) => event.preventDefault()}
          onCloseAutoFocus={(event) => event.preventDefault()}
        >
          {row.errors.length
            ? row.errors.join(" ")
            : row.status === "Parsed OK"
              ? "Data downloaded and validated for this trading day."
              : "Use Download & continue below to validate this instrument."}
        </Popover.Content>
      </Popover.Portal>
    </Popover.Root>
  );
}
/** Edit only derivative lot and tick sizes; preserve contract identity and all exchange defaults.
 * @param row Selected derivative contract.
 * @param onSave Receives positive integral lot size and tick size in paise.
 * @param onClose Closes without modifying the contract.
 * @returns A compact, focus-managed dialog without an internal scroll region.
 */
function MetadataDialog({
  row,
  onClose,
  onSave,
  holidays,
}: {
  holidays: string[];
  row: InstrumentRow;
  onClose: () => void;
  onSave: (instrument: Instrument, day: string) => void;
}) {
  const [sourceDay, setSourceDay] = useState(
    row.source === "YAHOO" && !downloadDays(holidays).includes(row.day ?? "")
      ? (downloadDays(holidays)[0] ?? "")
      : (row.day ?? tradingDay(row.candles[0]?.ts ?? Date.now())),
  );
  const [lot, setLot] = useState(String(row.instrument.lotSize));
  const [tick, setTick] = useState(String(row.instrument.tickSize / 100));
  const [error, setError] = useState<string | null>(null);
  const save = () => {
    const lotSize = Number(lot);
    const tickSize = Math.round(Number(tick) * 100);
    if (
      !Number.isSafeInteger(lotSize) ||
      lotSize < 1 ||
      !Number.isSafeInteger(tickSize) ||
      tickSize < 1 ||
      !/^\d+(?:\.\d{1,2})?$/.test(tick)
    ) {
      setError(
        "Enter a positive whole-number lot and a tick size with up to two decimal places.",
      );
      return;
    }
    onSave({ ...row.instrument, lotSize, tickSize }, sourceDay);
  };
  return (
    <Modal
      isOpen
      onOpenChange={(isOpen) => !isOpen && onClose()}
      title="Instrument Details"
      description={`${row.instrument.symbol} \u00b7 ${row.instrument.segment}`}
      closeLabel="Close instrument details"
      actions={
        <Button
          variant="primary"
          disabled={
            row.source === "YAHOO" &&
            !downloadDays(holidays).includes(sourceDay)
          }
          onClick={save}
        >
          Save Changes
        </Button>
      }
    >
      {row.source === "YAHOO" && (
        <Field label="Trading Date">
          <TradingDatePicker
            value={sourceDay}
            onChange={setSourceDay}
            holidays={holidays}
          />
        </Field>
      )}
      {row.instrument.segment !== "CASH" && (
        <>
          <h3>Lot & Tick Size</h3>
          <div className="form-grid">
            <Field label="Lot Size">
              <input
                type="number"
                min="1"
                step="1"
                value={lot}
                onChange={(event) => setLot(event.target.value)}
              />
            </Field>
            <Field label="Tick Size · ₹">
              <input
                type="number"
                min="0.01"
                step="0.01"
                value={tick}
                onChange={(event) => setTick(event.target.value)}
              />
            </Field>
          </div>
        </>
      )}
      <ErrorNotice message={error} onDismiss={() => setError("")} />
    </Modal>
  );
}
