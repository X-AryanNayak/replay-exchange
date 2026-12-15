package com.replayexchange.systemcontrol.service.reporting;

import com.replayexchange.common.codec.ExecutionEventCodec;
import com.replayexchange.systemcontrol.model.HistoricalReplay;
import java.io.*;
import java.util.*;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.streaming.*;

/**
 * Builds streaming Excel snapshots off the simulation thread; sheets split before Excel's row
 * limit.
 */
public final class ExcelExportService {
  /**
   * Render a stable log snapshot, including actual candles and checkpoint deviations.
   *
   * @param output destination
   * @param replay historical run
   * @param log immutable events
   * @param configuration setup snapshot
   * @throws IOException output error
   */
  public void writeWorkbook(
      OutputStream output,
      HistoricalReplay replay,
      EventLogRecorder.Snapshot log,
      String configuration)
      throws IOException {
    SXSSFWorkbook workbook = new SXSSFWorkbook(100);
    try {
      SheetWriter run = new SheetWriter(workbook, "Run Info", List.of("Key", "Value"));
      run.row("Configuration", configuration);
      run.row("Export time", java.time.Instant.now().toString());
      run.row("History complete", log.failure() == null);
      run.row("Failure", log.failure());
      SheetWriter orders =
          new SheetWriter(
              workbook,
              "Orders",
              List.of(
                  "Sequence",
                  "Sim time",
                  "Session",
                  "TradingInstrument",
                  "OrderID",
                  "ClOrdID key",
                  "ExecutionType",
                  "Status",
                  "CumQty",
                  "LeavesQty",
                  "AvgPx paise",
                  "Reject"));
      SheetWriter trades =
          new SheetWriter(
              workbook,
              "Executions - Trades",
              List.of(
                  "TradeID",
                  "ExecID",
                  "Sim time",
                  "Session",
                  "TradingInstrument",
                  "OrderID",
                  "Qty",
                  "Price paise",
                  "System"));
      Set<Long> tradeIds = new HashSet<>();
      Map<String, long[]> candlesByKey = new TreeMap<>();
      for (var event : log.events()) {
        orders.row(
            event.sequence(),
            event.simTimeMs(),
            event.sessionId(),
            event.instrumentIdx(),
            event.orderId(),
            event.clOrdIdHash(),
            event.execType(),
            event.ordStatus(),
            event.cumQty(),
            event.leavesQty(),
            event.avgPx(),
            event.rejectCode());
        if (event.eventType() == ExecutionEventCodec.TRADE && event.lastQty() > 0) {
          trades.row(
              event.tradeId(),
              event.execId(),
              event.simTimeMs(),
              event.sessionId(),
              event.instrumentIdx(),
              event.orderId(),
              event.lastQty(),
              event.lastPx(),
              event.sessionId() < 0);
          if (replay != null && tradeIds.add(event.tradeId())) {
            long open =
                replay.start()
                    + Math.max(0, (event.simTimeMs() - replay.start() - 1) / replay.intervalMs())
                        * replay.intervalMs();
            String key = event.instrumentIdx() + ":" + open;
            long[] candle =
                candlesByKey.computeIfAbsent(
                    key,
                    ignored ->
                        new long[] {
                          event.instrumentIdx(),
                          open,
                          event.lastPx(),
                          event.lastPx(),
                          event.lastPx(),
                          event.lastPx(),
                          0,
                          0
                        });
            candle[3] = Math.max(candle[3], event.lastPx());
            candle[4] = Math.min(candle[4], event.lastPx());
            candle[5] = event.lastPx();
            candle[6] += event.lastQty();
            candle[7]++;
          }
        }
      }
      SheetWriter market =
          new SheetWriter(
              workbook,
              "Market Data",
              List.of(
                  "Symbol",
                  "Open timestamp",
                  "Open paise",
                  "High paise",
                  "Low paise",
                  "Close paise",
                  "Volume",
                  "Trades",
                  "Target close paise",
                  "Deviation paise"));
      for (long[] candle : candlesByKey.values()) {
        int index = (int) candle[0];
        long target = replay.reference(index, candle[1] + replay.intervalMs());
        market.row(
            replay.instruments().get(index).instrument().symbol(),
            candle[1],
            candle[2],
            candle[3],
            candle[4],
            candle[5],
            candle[6],
            candle[7],
            target,
            candle[5] - target);
      }
      List<String> depthHeaders =
          new ArrayList<>(List.of("TradingInstrument", "HistoricalCandle close"));
      for (String side : List.of("Bid", "Ask"))
        for (int level = 1; level <= 10; level++)
          depthHeaders.addAll(
              List.of(side + level + " price", side + level + " qty", side + level + " orders"));
      SheetWriter depthWriter = new SheetWriter(workbook, "Depth (Top 10)", depthHeaders);
      for (var depth : log.depths()) {
        List<Object> values = new ArrayList<>(List.of(depth.instrumentIdx(), depth.simTimeMs()));
        for (var levels : List.of(depth.bids(), depth.asks()))
          for (int level = 0; level < 10; level++) {
            if (level < levels.size()) {
              var entry = levels.get(level);
              values.addAll(List.of(entry.price(), entry.quantity(), entry.orders()));
            } else values.addAll(List.of(0, 0, 0));
          }
        depthWriter.row(values.toArray());
      }
      SheetWriter events =
          new SheetWriter(workbook, "Events", List.of("Kind", "Sim time", "Detail"));
      for (var notice : log.notices())
        events.row(notice.get("kind"), notice.get("simTimeMs"), notice.get("detail"));
      SheetWriter history =
          new SheetWriter(
              workbook,
              "FIX Metadata",
              List.of(
                  "Kind",
                  "Session",
                  "OrderID",
                  "ClOrdID",
                  "Original ClOrdID",
                  "Symbol",
                  "Side",
                  "Type",
                  "TIF",
                  "Qty",
                  "Price",
                  "Priority",
                  "Raw inbound",
                  "Raw outbound",
                  "Document"));
      for (var record : log.histories())
        history.row(
            record.path("kind").asText(),
            record.path("sessionId").asText(),
            record.path("orderId").asText(),
            record.path("clOrdId").asText(),
            record.path("origClOrdId").asText(),
            record.path("symbol").asText(),
            record.path("side").asText(),
            record.path("ordType").asText(),
            record.path("tif").asText(),
            record.path("qty").asText(),
            record.path("price").asText(),
            record.path("priority").asText(),
            record.path("rawIn").asText(),
            record.path("rawOut").asText(),
            record.toString());
      workbook.write(output);
    } finally {
      try {
        workbook.close();
      } finally {
        workbook.dispose();
      }
    }
  }

  /** Maintains one logical table across Excel sheets with repeated headers. */
  private static final class SheetWriter {
    private final SXSSFWorkbook workbook;
    private final String name;
    private final List<String> headers;
    private Sheet sheet;
    private int rowIndex, part;

    /**
     * Create a named export table and write its heading row before any data rows.
     *
     * @param workbook workbook supplied for this operation
     * @param name name supplied for this operation
     * @param headers headers supplied for this operation
     */
    private SheetWriter(SXSSFWorkbook workbook, String name, List<String> headers) {
      this.workbook = workbook;
      this.name = name;
      this.headers = headers;
      next();
    }

    /**
     * Start the next Excel sheet with repeated headers and a frozen heading row when the previous
     * sheet is full.
     */
    private void next() {
      part++;
      String suffix = part == 1 ? "" : " (" + part + ")";
      sheet =
          workbook.createSheet(
              name.substring(0, Math.min(name.length(), 31 - suffix.length())) + suffix);
      rowIndex = 0;
      row(headers.toArray());
      sheet.createFreezePane(0, 1);
    }

    /**
     * Append an export row, split full sheets, preserve long identifiers as text and respect Excel
     * cell limits.
     *
     * @param values values supplied for this operation
     */
    private void row(Object... values) {
      if (rowIndex >= 1_048_576) next();
      Row row = sheet.createRow(rowIndex++);
      for (int column = 0; column < values.length; column++) {
        Object value = values[column];
        if (value == null) continue;
        Cell cell = row.createCell(column);
        if (value instanceof Number number && Math.abs(number.doubleValue()) < 1e15)
          cell.setCellValue(number.doubleValue());
        else if (value instanceof Boolean flag) cell.setCellValue(flag);
        else {
          String text = value.toString();
          cell.setCellValue(text.substring(0, Math.min(text.length(), 32767)));
        }
      }
    }
  }
}
