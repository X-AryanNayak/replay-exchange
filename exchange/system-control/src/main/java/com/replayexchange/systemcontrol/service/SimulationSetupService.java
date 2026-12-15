package com.replayexchange.systemcontrol.service;

import com.fasterxml.jackson.databind.*;
import com.replayexchange.common.config.ConfigurationFiles;
import com.replayexchange.common.enums.Segment;
import com.replayexchange.systemcontrol.client.HistoricalDataClient;
import com.replayexchange.systemcontrol.dto.BackgroundTraderSettings;
import com.replayexchange.systemcontrol.model.HistoricalCandle;
import com.replayexchange.systemcontrol.model.HistoricalReplay;
import com.replayexchange.systemcontrol.model.PriceBand;
import com.replayexchange.systemcontrol.model.TradingInstrument;
import java.nio.file.Path;
import java.time.*;
import java.util.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Resolves registered sources and validates a complete immutable run before publishing shared
 * state.
 */
@Service
public class SimulationSetupService {
  private final Map<String, HistoricalDataClient> sourcesByName = new HashMap<>();
  private final JsonNode presets;
  private final InstrumentCatalogue catalogue;
  private final ObjectMapper objectMapper;

  /**
   * Load external facts and reject duplicate source registrations.
   *
   * @param sources discovered source components
   * @param configDirectory YAML root
   * @param objectMapper mapper
   * @throws java.io.IOException invalid config
   */
  public SimulationSetupService(
      List<HistoricalDataClient> sources,
      @Value("${replay-exchange.config-dir}") String configDirectory,
      ObjectMapper objectMapper)
      throws java.io.IOException {
    for (var source : sources)
      if (sourcesByName.put(source.name(), source) != null)
        throw new IllegalArgumentException("Duplicate data source");
    ConfigurationFiles configFiles = new ConfigurationFiles(Path.of(configDirectory));
    presets = configFiles.read("trader-presets.yml");
    catalogue = new InstrumentCatalogue(objectMapper);
    this.objectMapper = objectMapper;
  }

  /** One setup row: editable metadata plus a data source reference. */
  public record Selection(
      TradingInstrument instrument, String source, String reference, LocalDate day) {
    /** Preserve callers that use the run date as their source date. */
    public Selection(TradingInstrument instrument, String source, String reference) {
      this(instrument, source, reference, null);
    }
  }

  /** Setup payload; null window returns a full-day preview, start requires a window. */
  public record Request(
      List<Selection> instruments,
      LocalDate day,
      int intervalMinutes,
      Long windowStart,
      Long windowEnd,
      String preset,
      BackgroundTraderSettings parameters,
      Map<String, BackgroundTraderSettings> overrides,
      long seed,
      AnchorSettings anchor) {}

  /** Per-run anchor timing; null request settings retain the shared YAML defaults. */
  public record AnchorSettings(
      @com.fasterxml.jackson.annotation.JsonProperty("lead_s") double leadSeconds,
      @com.fasterxml.jackson.annotation.JsonProperty("tolerance_s") double toleranceSeconds,
      int slices) {
    /** Bound timing and order slices before publishing the run. */
    public AnchorSettings {
      if (!Double.isFinite(leadSeconds)
          || leadSeconds <= 0
          || leadSeconds > 120
          || !Double.isFinite(toleranceSeconds)
          || toleranceSeconds < 0
          || toleranceSeconds > 30
          || slices < 1
          || slices > 50) throw new IllegalArgumentException("Invalid anchor timing settings");
    }
  }

  /** Prepared data and per-instrument parameters; preview errors never start a partial run. */
  public record Prepared(
      HistoricalReplay replay, List<BackgroundTraderSettings> parameters, List<String> errors) {}

  /**
   * Validate every selected symbol and return all loading errors together.
   *
   * @param request setup payload
   * @return full-day or sliced series and validation errors
   */
  public Prepared prepare(Request request) {
    if (request.instruments() == null
        || request.instruments().isEmpty()
        || request.instruments().size() > 50
        || request.day() == null)
      throw new IllegalArgumentException("Choose 1–50 instruments and a trading date");
    if (request.intervalMinutes() != 1 && request.intervalMinutes() != 5)
      throw new IllegalArgumentException("Choose 1m or 5m");
    long interval = request.intervalMinutes() * 60000L;
    List<HistoricalReplay.Series> series = new ArrayList<>();
    List<BackgroundTraderSettings> parameters = new ArrayList<>();
    List<String> errors = new ArrayList<>();
    Set<String> symbols = new HashSet<>();
    BackgroundTraderSettings defaults =
        request.parameters() != null
            ? request.parameters()
            : preset(request.preset() == null ? "Normal" : request.preset());
    long start = request.windowStart() == null ? Long.MAX_VALUE : request.windowStart(),
        end = request.windowEnd() == null ? 0 : request.windowEnd();
    if ((request.windowStart() == null) != (request.windowEnd() == null))
      throw new IllegalArgumentException("Provide both window endpoints");
    if (request.windowStart() != null
        && (end <= start
            || (end - start) % interval != 0
            || start % interval != 0
            || !Instant.ofEpochMilli(start)
                .atZone(ZoneId.of("Asia/Kolkata"))
                .toLocalDate()
                .equals(request.day())
            || !Instant.ofEpochMilli(end - 1)
                .atZone(ZoneId.of("Asia/Kolkata"))
                .toLocalDate()
                .equals(request.day())))
      throw new IllegalArgumentException("Window must span whole intervals within the chosen day");
    for (var selection : request.instruments()) {
      try {
        var instrument = selection.instrument();
        if (!symbols.add(instrument.symbol()))
          throw new IllegalArgumentException("Duplicate symbol");
        var source = sourcesByName.get(selection.source());
        if (source == null) throw new IllegalArgumentException("Unknown data source");
        if (selection.source().equals("YAHOO")
            && (instrument.segment() != Segment.CASH
                || !catalogue.isReference(instrument.symbol(), selection.reference())))
          throw new IllegalArgumentException(
              "Yahoo requires an NSE CM catalogue instrument with EQ in its master symbol and its matching provider reference");
        LocalDate sourceDay = selection.day() == null ? request.day() : selection.day();
        var loaded =
            source.load(
                new HistoricalDataClient.SourceRequest(
                    selection.reference(), sourceDay, request.intervalMinutes()));
        if (loaded.candles().isEmpty()) throw new IllegalArgumentException("No candles");
        long previous = -1;
        for (var candle : loaded.candles()) {
          if (candle.ts() <= previous
              || candle.ts() % interval != 0
              || !Instant.ofEpochMilli(candle.ts())
                  .atZone(ZoneId.of("Asia/Kolkata"))
                  .toLocalDate()
                  .equals(sourceDay))
            throw new IllegalArgumentException("Wrong day, unordered data or interval mismatch");
          if (candle.c() % instrument.tickSize() != 0)
            throw new IllegalArgumentException("Checkpoint close must align to tick size");
          previous = candle.ts();
        }
        long reference =
            instrument.prevClose() != null
                ? instrument.prevClose()
                : loaded.prevClose() != null ? loaded.prevClose() : loaded.candles().getFirst().o();
        List<HistoricalCandle> selected = new ArrayList<>();
        for (var sourceCandle : loaded.candles()) {
          // Preserve source time-of-day while aligning independently dated instruments to the run
          // clock.
          long alignedTime =
              request
                  .day()
                  .atTime(
                      Instant.ofEpochMilli(sourceCandle.ts())
                          .atZone(ZoneId.of("Asia/Kolkata"))
                          .toLocalTime())
                  .atZone(ZoneId.of("Asia/Kolkata"))
                  .toInstant()
                  .toEpochMilli();
          var candle =
              new HistoricalCandle(
                  alignedTime,
                  sourceCandle.o(),
                  sourceCandle.h(),
                  sourceCandle.l(),
                  sourceCandle.c(),
                  sourceCandle.v());
          if (request.windowStart() != null && candle.ts() < start) reference = candle.c();
          if (request.windowStart() == null || (candle.ts() >= start && candle.ts() < end))
            selected.add(candle);
        }
        if (selected.isEmpty()) throw new IllegalArgumentException("No data in selected window");
        if (request.windowStart() != null) {
          long expected = start;
          for (var candle : selected) {
            if (candle.ts() != expected)
              throw new IllegalArgumentException(
                  "Missing candle at " + Instant.ofEpochMilli(expected));
            expected += interval;
          }
          if (expected != end) throw new IllegalArgumentException("Missing candles at window end");
        } else {
          start = Math.min(start, selected.getFirst().ts());
          end =
              Math.min(
                  request
                      .day()
                      .atTime(15, 30)
                      .atZone(ZoneId.of("Asia/Kolkata"))
                      .toInstant()
                      .toEpochMilli(),
                  Math.max(end, selected.getLast().ts() + interval));
        }
        var selectedSeries = new HistoricalReplay.Series(instrument, selected, reference);
        PriceBand.forSeries(selectedSeries);
        series.add(selectedSeries);
        parameters.add(
            request.overrides() != null
                ? request.overrides().getOrDefault(instrument.symbol(), defaults)
                : defaults);
      } catch (RuntimeException error) {
        errors.add(
            (selection.instrument() == null ? "TradingInstrument" : selection.instrument().symbol())
                + ": "
                + error.getMessage());
      }
    }
    return new Prepared(
        new HistoricalReplay(series, start, end, interval, request.seed()),
        List.copyOf(parameters),
        List.copyOf(errors));
  }

  /**
   * Read validated preset values.
   *
   * @param name preset
   * @return parameters
   */
  private BackgroundTraderSettings preset(String name) {
    try {
      JsonNode values = presets.path("presets").get(name);
      if (values == null) throw new IllegalArgumentException("Unknown preset");
      return objectMapper.treeToValue(values, BackgroundTraderSettings.class);
    } catch (com.fasterxml.jackson.core.JsonProcessingException error) {
      throw new IllegalArgumentException("Invalid preset", error);
    }
  }

  /**
   * Expose editable presets and event timing.
   *
   * @return configuration snapshot
   */
  public JsonNode presets() {
    return presets.deepCopy();
  }

  /**
   * Search the cached NSE CM catalogue.
   *
   * @param query case-insensitive substring
   * @return matches
   */
  public List<JsonNode> search(String query) {
    return catalogue.search(query);
  }
}
