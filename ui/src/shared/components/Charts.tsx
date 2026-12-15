import { useEffect, useRef } from "react";
import {
  createChart,
  CandlestickSeries,
  LineSeries,
  HistogramSeries,
  ColorType,
  LineStyle,
  type UTCTimestamp,
} from "lightweight-charts";
import type { Candle, Series } from "../../types";
import { time, tradingDay } from "../lib/format";
const colors = [
  "#7baaf7",
  "#6ee7b7",
  "#d6b4fc",
  "#f5c97a",
  "#fca5a5",
  "#75c8d4",
];
const options = {
  layout: {
    background: { type: ColorType.Solid, color: "#12161f" },
    textColor: "#94a3b8",
    fontFamily: "Inter",
    fontSize: 12,
  },
  grid: { vertLines: { color: "#1a202c" }, horzLines: { color: "#1a202c" } },
  rightPriceScale: { borderColor: "#263044" },
  timeScale: {
    borderColor: "#263044",
    timeVisible: true,
    secondsVisible: false,
    tickMarkFormatter: (timestamp: unknown) => time(Number(timestamp) * 1000),
  },
  localization: {
    timeFormatter: (timestamp: unknown) => time(Number(timestamp) * 1000, true),
  },
};
/** Stream chart keeps its zoom while prices update, with optional fixed exchange-session boundaries. */
export function MarketChart({
  candles,
  mode = "Candles",
  targets = [],
  sessionTime,
}: {
  candles: Candle[];
  mode?: string;
  targets?: Candle[];
  sessionTime?: number;
}) {
  const container = useRef<HTMLDivElement>(null);
  const update = useRef<(candles: Candle[], targets: Candle[]) => void>(
    () => {},
  );
  // The chart owns its viewport until the mode or session changes; ticks only replace series data.
  useEffect(() => {
    if (!container.current) return;
    const chart = createChart(container.current, {
      ...options,
      autoSize: true,
    });
    const price =
      mode === "Candles"
        ? chart.addSeries(CandlestickSeries, {
            upColor: "#6ee7b7",
            downColor: "#fca5a5",
            wickUpColor: "#6ee7b7",
            wickDownColor: "#fca5a5",
            borderVisible: false,
          })
        : chart.addSeries(LineSeries, { color: "#7baaf7", lineWidth: 2 });
    const volume = chart.addSeries(HistogramSeries, {
      priceFormat: { type: "volume" },
      lastValueVisible: false,
      priceLineVisible: false,
      priceScaleId: "volume",
    });
    volume
      .priceScale()
      .applyOptions({ scaleMargins: { top: 0.83, bottom: 0 } });
    price
      .priceScale()
      .applyOptions({ scaleMargins: { top: 0.1, bottom: 0.23 } });
    const target = chart.addSeries(LineSeries, {
      color: "#b9a4dc",
      lineStyle: LineStyle.Dashed,
      lineWidth: 1,
      pointMarkersVisible: true,
      lastValueVisible: false,
      priceLineVisible: false,
    });
    let isInitial = true;
    if (sessionTime) {
      const day = tradingDay(sessionTime);
      const opening = Date.parse(day + "T09:00:00+05:30") / 1000;
      const closing = Date.parse(day + "T16:00:00+05:30") / 1000;
      // A separate hidden scale anchors the final logical bar even before trades reach the close.
      // Whitespace alone does not advance the library's base index when fixRightEdge is enabled.
      const bounds = chart.addSeries(LineSeries, {
        visible: false,
        priceScaleId: "session",
      });
      bounds.setData(
        Array.from({ length: 421 }, (_, index) => ({
          time: (opening + index * 60) as UTCTimestamp,
          value: 0,
        })),
      );
      chart.timeScale().applyOptions({ fixLeftEdge: true, fixRightEdge: true });
      chart.timeScale().setVisibleRange({
        from: opening as UTCTimestamp,
        to: closing as UTCTimestamp,
      });
    }
    update.current = (bars, checkpoints) => {
      price.setData(
        bars.map((candle) => ({
          time: (candle.ts / 1000) as UTCTimestamp,
          ...(mode === "Candles"
            ? { open: candle.o, high: candle.h, low: candle.l, close: candle.c }
            : { value: candle.c }),
        })) as never,
      );
      volume.setData(
        bars.map((candle) => ({
          time: (candle.ts / 1000) as UTCTimestamp,
          value: candle.v,
          color: candle.c >= candle.o ? "#6ee7b730" : "#fca5a530",
        })),
      );
      target.setData(
        checkpoints.map((candle) => ({
          time: (candle.ts / 1000) as UTCTimestamp,
          value: candle.c,
        })),
      );
      if (isInitial && bars.length) {
        if (sessionTime) {
          const day = tradingDay(sessionTime);
          chart.timeScale().setVisibleRange({
            from: (Date.parse(day + "T09:00:00+05:30") / 1000) as UTCTimestamp,
            to: (Date.parse(day + "T16:00:00+05:30") / 1000) as UTCTimestamp,
          });
        } else chart.timeScale().fitContent();
        isInitial = false;
      }
    };
    return () => {
      update.current = () => {};
      chart.remove();
    };
  }, [mode, sessionTime]);
  useEffect(() => {
    update.current(candles, targets);
  }, [candles, targets, mode, sessionTime]);
  return (
    <div
      className="chart-container"
      ref={container}
      role="img"
      aria-label="Price and Volume Chart"
    />
  );
}
/** Historical and calculated paths share real timestamps; multiple instruments use percentage change. */
export function ComparisonChart({
  series,
  bounds,
  normalize = series.length > 1,
  onPlotWidth,
  onPlotGeometry,
}: {
  series: Series[];
  bounds?: [number, number];
  normalize?: boolean;
  onPlotWidth?: (width: number) => void;
  onPlotGeometry?: (geometry: { left: number; width: number }) => void;
}) {
  const container = useRef<HTMLDivElement>(null);
  // Rebuild when the filter or calculation changes; retain the requested session bounds.
  useEffect(() => {
    if (!container.current) return;
    const chart = createChart(container.current, {
      ...options,
      autoSize: true,
      timeScale: {
        ...options.timeScale,
        visible: !onPlotGeometry,
        lockVisibleTimeRangeOnResize: true,
      },
      handleScroll: !onPlotGeometry,
      handleScale: !onPlotGeometry,
      rightPriceScale: { ...options.rightPriceScale, minimumWidth: 96 },
    });
    series.forEach((item, index) => {
      const line = chart.addSeries(LineSeries, {
        color: colors[index % colors.length],
        lineWidth: 2,
        lastValueVisible: false,
        priceLineVisible: false,
        priceFormat: {
          type: "custom",
          formatter: (value: number) =>
            normalize
              ? value.toFixed(2) + "%"
              : "₹" +
                value.toLocaleString("en-IN", {
                  minimumFractionDigits: 2,
                  maximumFractionDigits: 2,
                }),
        },
      });
      const base = item.candles[0]?.c ?? 1;
      line.setData(
        item.candles.map((candle) => ({
          time: (candle.ts / 1000) as UTCTimestamp,
          value: normalize ? (candle.c / base - 1) * 100 : candle.c / 100,
        })),
      );
    });
    if (bounds) {
      const padding = chart.addSeries(LineSeries, {
        visible: false,
        priceScaleId: "bounds",
      });
      padding.setData(
        Array.from(
          { length: Math.floor((bounds[1] - bounds[0]) / 60000) + 1 },
          (_, index) => ({
            time: ((bounds[0] + index * 60000) / 1000) as UTCTimestamp,
            value: 0,
          }),
        ),
      );
      chart.timeScale().applyOptions({ fixLeftEdge: true, fixRightEdge: true });
      chart.timeScale().setVisibleRange({
        from: (bounds[0] / 1000) as UTCTimestamp,
        to: (bounds[1] / 1000) as UTCTimestamp,
      });
    } else chart.timeScale().fitContent();
    // A hidden native time axis reports zero width. Measure the plot pane instead.
    let frame = 0;
    const reportWidth = () => {
      const width = chart.paneSize().width;
      if (width <= 0) return;
      onPlotWidth?.(width);
      if (!bounds || !onPlotGeometry) return;
      const [start, end] = bounds.map((ms) =>
        chart.timeScale().timeToCoordinate((ms / 1000) as UTCTimestamp),
      );
      if (start == null || end == null || end <= start) return;
      onPlotGeometry({
        left: chart.priceScale("left").width() + start,
        width: end - start,
      });
    };
    const measure = () => {
      cancelAnimationFrame(frame);
      frame = requestAnimationFrame(reportWidth);
    };
    const observer = new ResizeObserver(measure);
    observer.observe(container.current);
    chart.timeScale().subscribeSizeChange(measure);
    chart.timeScale().subscribeVisibleLogicalRangeChange(measure);
    measure();
    return () => {
      observer.disconnect();
      chart.timeScale().unsubscribeSizeChange(measure);
      cancelAnimationFrame(frame);
      chart.timeScale().unsubscribeVisibleLogicalRangeChange(measure);
      chart.remove();
    };
  }, [
    series,
    bounds?.[0],
    bounds?.[1],
    normalize,
    onPlotWidth,
    onPlotGeometry,
  ]);
  return (
    <div
      className="comparison-chart"
      ref={container}
      role="img"
      aria-label={normalize ? "Normalized Price Paths" : "Closing Prices"}
    />
  );
}
