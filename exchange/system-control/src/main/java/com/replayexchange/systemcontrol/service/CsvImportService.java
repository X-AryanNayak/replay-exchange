package com.replayexchange.systemcontrol.service;



import com.replayexchange.common.enums.Segment;

import com.replayexchange.systemcontrol.client.HistoricalDataClient;

import com.replayexchange.systemcontrol.model.HistoricalCandle;

import com.replayexchange.systemcontrol.model.TradingInstrument;

import java.io.*;

import java.nio.charset.StandardCharsets;

import java.time.*;

import java.time.format.DateTimeFormatter;

import java.util.*;

import java.util.concurrent.ConcurrentHashMap;

import java.util.regex.Pattern;

import org.apache.commons.csv.*;

import org.springframework.stereotype.Component;

import org.springframework.web.multipart.MultipartFile;



/** Streaming CSV parser with row-level diagnostics and bounded upload storage. */

@Component

public class CsvImportService implements HistoricalDataClient {

  private final Map<String, ParsedCsvResult> uploadsById = new ConcurrentHashMap<>();

  private static final ZoneId IST = ZoneId.of("Asia/Kolkata");



  /** Parsed upload; invalid files have no reusable upload ID. */

  public record ParsedCsvResult(

      String uploadId,

      TradingInstrument instrument,

      List<HistoricalCandle> candles,

      List<String> errors) {}



  /**

   * Identify the registered source.

   *

   * @return CSV

   */

  public String name() {

    return "CSV";

  }



  /**

   * Parse and validate one file without mutating the active run.

   *

   * @param file multipart CSV

   * @param intervalMinutes 1 or 5

   * @return metadata, series and row errors

   */

  public synchronized ParsedCsvResult parse(MultipartFile file, int intervalMinutes) {

    if (intervalMinutes != 1 && intervalMinutes != 5)

      throw new IllegalArgumentException("Interval must be 1 or 5 minutes");

    if (uploadsById.size() >= 100)

      throw new IllegalStateException("Upload cache full; delete unused uploads");

    List<HistoricalCandle> candles = new ArrayList<>();

    List<String> errors = new ArrayList<>();

    long previous = -1;

    LocalDate day = null;

    try (var input = new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8);

        var parser =

            CSVFormat.DEFAULT

                .builder()

                .setHeader()

                .setSkipHeaderRecord(true)

                .setIgnoreEmptyLines(true)

                .setTrim(true)

                .get()

                .parse(input)) {

      if (!parser

          .getHeaderNames()

          .containsAll(List.of("timestamp", "open", "high", "low", "close")))

        throw new IllegalArgumentException("Required columns: timestamp,open,high,low,close");

      for (var row : parser) {

        if (candles.size() + errors.size() >= 2000)

          throw new IllegalArgumentException("Maximum 2000 rows per intraday file");

        try {

          long timestamp = parseTimestamp(row.get("timestamp"));

          var local = Instant.ofEpochMilli(timestamp).atZone(IST);

          if (timestamp <= previous)

            throw new IllegalArgumentException("Timestamps must strictly increase");

          if (local.getSecond() != 0

              || local.getNano() != 0

              || local.getMinute() % intervalMinutes != 0)

            throw new IllegalArgumentException("Timestamp not on interval grid");

          if (day != null && !day.equals(local.toLocalDate()))

            throw new IllegalArgumentException("Only one trading day is allowed");

          HistoricalCandle candle =

              new HistoricalCandle(

                  timestamp,

                  PriceConversion.paise(row.get("open")),

                  PriceConversion.paise(row.get("high")),

                  PriceConversion.paise(row.get("low")),

                  PriceConversion.paise(row.get("close")),

                  row.isMapped("volume") && !row.get("volume").isBlank()

                      ? Long.parseLong(row.get("volume"))

                      : 0);

          candles.add(candle);

          previous = timestamp;

          day = local.toLocalDate();

        } catch (RuntimeException error) {

          errors.add("Row " + (row.getRecordNumber() + 1) + ": " + error.getMessage());

        }

      }

    } catch (IOException error) {

      throw new IllegalArgumentException("Cannot read CSV", error);

    }

    if (candles.isEmpty()) errors.add("No valid candles");

    if (day != null) {

      long opening = day.atTime(9, 15).atZone(IST).toInstant().toEpochMilli();

      long closing = day.atTime(15, 30).atZone(IST).toInstant().toEpochMilli();

      Set<Long> timestamps = new HashSet<>();

      for (var candle : candles) timestamps.add(candle.ts());

      // Candles are opening-stamped: 15:25 is the last required five-minute bar.

      // An optional 15:30 closing observation is accepted, but never extends the replay session.

      for (long timestamp = opening; timestamp < closing; timestamp += intervalMinutes * 60000L)

        if (!timestamps.contains(timestamp)) {

          errors.add("Missing candle at " + Instant.ofEpochMilli(timestamp).atZone(IST).toLocalTime());

          break;

        }

      if (candles.stream().anyMatch(candle -> candle.ts() < opening || candle.ts() > closing))

        errors.add("Candles must be within 09:15–15:30 IST");

    }

    TradingInstrument instrument = metadata(file.getOriginalFilename(), candles);
    String uploadId = errors.isEmpty() ? UUID.randomUUID().toString() : null;

    var result =

        new ParsedCsvResult(uploadId, instrument, List.copyOf(candles), List.copyOf(errors));

    if (uploadId != null) uploadsById.put(uploadId, result);

    return result;

  }



  /**

   * Release an unused upload.

   *

   * @param id upload token

   */

  public void remove(String id) {

    uploadsById.remove(id);

  }



  /**

   * Resolve an upload; final grid checks are shared with Yahoo.

   *

   * @param request upload reference

   * @return series

   */

  public LoadedSeries load(SourceRequest request) {

    var upload = uploadsById.get(request.reference());

    if (upload == null) throw new IllegalArgumentException("Unknown upload ID");

    return new LoadedSeries(upload.candles(), upload.instrument().prevClose());

  }



  /**

   * Parse IST local or offset-aware timestamp.

   *

   * @param value CSV field

   * @return epoch milliseconds

   */

  private static long parseTimestamp(String value) {

    try {

      return OffsetDateTime.parse(value).toInstant().toEpochMilli();

    } catch (java.time.format.DateTimeParseException ignored) {

      return LocalDateTime.parse(value, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))

          .atZone(IST)

          .toInstant()

          .toEpochMilli();

    }

  }



  /**

   * Read instrument defaults from the filename and choose a compatible tick for cash uploads.

   *

   * @param filename upload name
   * @param candles unrounded source observations used to choose the cash simulation tick

   * @return defaults

   */

  private static TradingInstrument metadata(String filename, List<HistoricalCandle> candles) {

    if (filename == null || filename.contains("/") || filename.contains("\\"))

      throw new IllegalArgumentException("Invalid filename");

    var option =

        Pattern.compile("([A-Z0-9&_-]+)_OPT_(\\d{8})_(\\d+(?:\\.\\d+)?)_(CE|PE)\\.csv")

            .matcher(filename);

    var future = Pattern.compile("([A-Z0-9&_-]+)_FUT_(\\d{8})\\.csv").matcher(filename);

    String symbol = filename.replaceFirst("\\.csv$", "");

    if (option.matches())

      return new TradingInstrument(

          symbol,

          Segment.OPT,

          option.group(1),

          Integer.parseInt(option.group(2)),

          PriceConversion.paise(option.group(3)),

          option.group(4).equals("CE") ? 1 : 0,

          1,

          5,

          5,

          null,

          5,

          10);

    if (future.matches())

      return new TradingInstrument(

          symbol,

          Segment.FUT,

          future.group(1),

          Integer.parseInt(future.group(2)),

          0,

          null,

          1,

          5,

          5,

          null,

          5,

          10);

    if (!filename.matches("[A-Z0-9&_-]+\\.csv"))

      throw new IllegalArgumentException(

          "Use SYMBOL.csv, SYMBOL_FUT_YYYYMMDD.csv or SYMBOL_OPT_YYYYMMDD_STRIKE_CE.csv");

    // Simulation compatibility only. Never round checkpoints or infer official venue rules.
    long tick = 10;
    for (var candle : candles) {
      if (candle.c() % 5 != 0) {
        tick = 1;
        break;
      }
      if (candle.c() % 10 != 0) tick = 5;
    }
    return new TradingInstrument(symbol, Segment.CASH, symbol, 0, 0, null, 1, tick, 5, null, 5, 10);

  }

}

