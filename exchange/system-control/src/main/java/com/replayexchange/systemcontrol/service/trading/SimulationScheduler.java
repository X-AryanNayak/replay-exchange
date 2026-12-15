package com.replayexchange.systemcontrol.service.trading;

import com.fasterxml.jackson.databind.*;
import com.replayexchange.common.codec.ControlCommandCodec;
import com.replayexchange.common.enums.MarketEventKind;
import com.replayexchange.common.repository.sharedmemory.EventReader;
import com.replayexchange.common.repository.sharedmemory.SharedClockView;
import com.replayexchange.common.repository.sharedmemory.SharedInstrumentTable;
import com.replayexchange.common.repository.sharedmemory.SharedMemoryConnection;
import com.replayexchange.common.repository.sharedmemory.SharedMemoryInitializer;
import com.replayexchange.systemcontrol.model.HistoricalReplay;
import com.replayexchange.systemcontrol.model.PriceBand;
import com.replayexchange.systemcontrol.service.PriceConversion;
import com.replayexchange.systemcontrol.service.SimulationSetupService;
import com.replayexchange.systemcontrol.service.clock.SimulationClockService;
import com.replayexchange.systemcontrol.service.reporting.EventLogRecorder;
import com.replayexchange.systemcontrol.service.reporting.ExcelExportService;
import jakarta.annotation.PreDestroy;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.function.Supplier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Owns all control/anchor/ambient writes on one executor; HTTP threads submit serialized
 * operations.
 */
@Service
public class SimulationScheduler {
  private String tradingRunId = "";
  private final ScheduledExecutorService executor =
      Executors.newSingleThreadScheduledExecutor(
          Thread.ofPlatform().name("simulation-writer").factory());
  private final ExecutorService exportExecutor =
      Executors.newSingleThreadExecutor(Thread.ofVirtual().name("excel-export").factory());
  private final SharedMemoryInitializer shmInitializer = new SharedMemoryInitializer();
  private final SharedMemoryConnection shmChannel;
  private final SharedClockView sharedClockView;
  private final SharedInstrumentTable instrumentTable;
  private final EventReader eventReader;
  private final SimulationClockService simulationClockService;
  private final CommandPublisher commandPublisher;
  private final EventLogRecorder eventLogRecorder;
  private final ExcelExportService excelExportService = new ExcelExportService();
  private final List<SystemTrader> systemTraders;
  private final ObjectMapper objectMapper;
  private final SimulationSetupService setupService;
  private final boolean isManualClock;
  private final Path exportDirectory;
  private TraderContext context;
  private SimulationSetupService.Request request;
  private String failure;
  private long startCorrelation, endCorrelation, endRequestedNanos;
  private boolean isStarting, isEnding, isFinalExportScheduled;
  private boolean isDrainingFinalOrders;
  private boolean isResetting;
  private long resetCorrelation;
  private final Map<Integer, MarketEventKind> eventKindsByInstrument = new HashMap<>();
  private volatile String finalExport;
  private volatile String exportFailure;

  /**
   * Initialize IPC and attach an independent recorder before accepting setup.
   *
   * @param shmDirectory shared root
   * @param exportDirectory output root
   * @param isManualClock disable automatic stepping/traders
   * @param systemTraders discovered strategy components
   * @param objectMapper mapper
   * @param setupService config facts
   * @throws java.io.IOException initialization failure
   */
  public SimulationScheduler(
      @Value("${replay-exchange.shm-dir}") String shmDirectory,
      @Value("${replay-exchange.export-dir}") String exportDirectory,
      @Value("${replay-exchange.is-manual-clock}") boolean isManualClock,
      List<SystemTrader> systemTraders,
      ObjectMapper objectMapper,
      SimulationSetupService setupService)
      throws java.io.IOException {
    this.objectMapper = objectMapper;
    this.setupService = setupService;
    this.isManualClock = isManualClock;
    this.exportDirectory = Path.of(exportDirectory);
    this.systemTraders =
        systemTraders.stream().sorted(Comparator.comparingInt(SystemTrader::priority)).toList();
    shmInitializer.allocateAll(Path.of(shmDirectory));
    shmChannel = new SharedMemoryConnection(Path.of(shmDirectory));
    sharedClockView = new SharedClockView(shmChannel.buffer("clock.dat"));
    instrumentTable = new SharedInstrumentTable(shmChannel.buffer("instruments.dat"));
    simulationClockService = new SimulationClockService(sharedClockView);
    commandPublisher = new CommandPublisher(shmChannel);
    eventReader = new EventReader(shmChannel);
    eventLogRecorder = new EventLogRecorder(objectMapper);
    executor.scheduleAtFixedRate(this::onTick, 0, 100, TimeUnit.MILLISECONDS);
  }

  /**
   * Serialize a short operation onto the sole pipe-writer thread.
   *
   * @param action operation
   * @param <T> result type
   * @return result
   */
  private <T> T invoke(Supplier<T> action) {
    try {
      return executor.submit(action::get).get();
    } catch (InterruptedException error) {
      Thread.currentThread().interrupt();
      throw new IllegalStateException("Interrupted", error);
    } catch (ExecutionException error) {
      if (error.getCause() instanceof RuntimeException runtime) throw runtime;
      throw new IllegalStateException(error.getCause());
    }
  }

  /**
   * Publish a prepared run, then wait asynchronously for START acknowledgement.
   *
   * @param prepared validated run
   * @param request original config
   * @return STARTING status
   */
  public Map<String, Object> start(
      SimulationSetupService.Prepared prepared, SimulationSetupService.Request request) {
    return invoke(
        () -> {
          if (context != null)
            throw new IllegalStateException(
                "A run already exists; restart all services for a new simulation");
          if (request.windowStart() == null || !prepared.errors().isEmpty())
            throw new IllegalArgumentException(
                "Choose a valid window and fix all instrument errors");
          if (!eventLogRecorder.isEngineReady())
            throw new IllegalStateException(
                "Engine is not ready; start the engine before starting a simulation");
          long marketHeartbeat = shmChannel.buffer("clock.dat").getLongVolatile(64);
          if (Math.abs(System.currentTimeMillis() - marketHeartbeat) > 3000)
            throw new IllegalStateException("Market-data service is not ready");
          JsonNode config = setupService.presets();
          long lead = config.path("anchor").path("lead_s").asLong() * 1000,
              tolerance = config.path("anchor").path("tolerance_s").asLong() * 1000;
          int slices = config.path("anchor").path("slices").asInt();
          if (request.anchor() != null) {
            lead = Math.round(request.anchor().leadSeconds() * 1000);
            tolerance = Math.round(request.anchor().toleranceSeconds() * 1000);
            slices = request.anchor().slices();
          }
          long pinMs = config.path("events").path("pin_interval_s").asLong() * 1000;
          if (lead <= 0 || tolerance < 0 || slices < 1 || pinMs <= 0)
            throw new IllegalArgumentException("Invalid anchor timing configuration");
          this.request = request;
          var replay = prepared.replay();
          tradingRunId = java.util.UUID.randomUUID().toString();
          context =
              new TraderContext(
                  replay,
                  prepared.parameters(),
                  commandPublisher,
                  eventLogRecorder,
                  new Random(replay.seed()),
                  new HashMap<>(),
                  new ReplayPath(replay),
                  Math.min(lead, replay.intervalMs() / 3),
                  tolerance,
                  slices,
                  pinMs);
          for (int index = 0; index < replay.instruments().size(); index++) {
            var series = replay.instruments().get(index);
            var instrument = series.instrument();
            instrumentTable.writeInstrument(
                index,
                instrument.symbol(),
                (byte) instrument.segment().ordinal(),
                instrument.tickSize(),
                instrument.lotSize(),
                series.initialReference(),
                PriceConversion.percent(
                    series.initialReference(), -instrument.bandPercent(), instrument.tickSize()),
                PriceConversion.percent(
                    series.initialReference(), instrument.bandPercent(), instrument.tickSize()),
                (byte) 1);
            instrumentTable.contract(
                index,
                instrument.underlying(),
                instrument.expiry(),
                instrument.strike(),
                instrument.putCall() == null ? -1 : instrument.putCall());
            var envelope = PriceBand.forSeries(series);
            instrumentTable.envelope(index, envelope.lower(), envelope.upper());
          }
          instrumentTable.publishCount(replay.instruments().size());
          sharedClockView.window(replay.start(), replay.end(), replay.intervalMs());
          sharedClockView.writeClock(replay.start(), true, (byte) 0);
          systemTraders.forEach(trader -> trader.reset(context));
          startCorrelation =
              commandPublisher.control(ControlCommandCodec.START, -1, replay.start(), 0, 0, 0);
          isStarting = true;
          endRequestedNanos = System.nanoTime();
          eventLogRecorder.notice("START_REQUESTED", replay.start(), "seed=" + replay.seed());
          return statusInternal();
        });
  }

  /**
   * Freeze/resume with an ordered HALT/RESUME command.
   *
   * @param shouldFreeze requested state
   * @return status
   */
  public Map<String, Object> freeze(boolean shouldFreeze) {
    return invoke(
        () -> {
          requireRunning();
          commandPublisher.control(
              shouldFreeze ? ControlCommandCodec.HALT : ControlCommandCodec.RESUME,
              -1,
              sharedClockView.simTimeMs(),
              0,
              0,
              0);
          simulationClockService.freeze(shouldFreeze);
          eventLogRecorder.notice(
              shouldFreeze ? "FREEZE" : "UNFREEZE", sharedClockView.simTimeMs(), "User control");
          return statusInternal();
        });
  }

  /**
   * Install a non-overlapping event path.
   *
   * @param symbol target
   * @param kind event shape
   * @return status
   */
  public Map<String, Object> event(String symbol, MarketEventKind kind) {
    return invoke(
        () -> {
          requireRunning();
          int index = -1;
          for (int slot = 0; slot < context.replay().instruments().size(); slot++)
            if (context.replay().instruments().get(slot).instrument().symbol().equals(symbol))
              index = slot;
          if (index < 0) throw new IllegalArgumentException("Unknown symbol");
          if (context.eventsByInstrument().containsKey(index))
            throw new IllegalStateException("Event already active");
          long now = sharedClockView.simTimeMs();
          var instrument = context.replay().instruments().get(index).instrument();
          JsonNode eventConfig = setupService.presets().path("events");
          long duration = eventConfig.path("duration_s").asLong() * 1000;
          validateEventWindow(context.replay().start(), context.replay().end(), now, duration);
          boolean isFast = kind == MarketEventKind.RALLY || kind == MarketEventKind.CRASH;
          double percent = isFast ? instrument.rallyPercent() : instrument.circuitPercent();
          if (kind == MarketEventKind.CRASH || kind == MarketEventKind.CIRCUIT_DOWN)
            percent = -percent;
          long base = context.replay().reference(index, now),
              target = PriceConversion.percent(base, percent, instrument.tickSize());
          JsonNode shape = eventConfig.path(isFast ? "rally" : "circuit");
          double ramp = shape.path("ramp_fraction").asDouble(),
              hold = shape.path("hold_end_fraction").asDouble();
          if (ramp <= 0 || hold <= ramp || hold >= 1)
            throw new IllegalArgumentException("Invalid event shape");
          context
              .eventsByInstrument()
              .put(
                  index,
                  new EventPath(
                      context.replayPath(),
                      index,
                      now,
                      duration,
                      context.fairValue(index, now),
                      target,
                      instrument.tickSize(),
                      ramp,
                      hold,
                      isFast));
          commandPublisher.control(
              ControlCommandCodec.WIDEN_BAND,
              index,
              now,
              Math.min(
                  target,
                  PriceConversion.percent(base, -instrument.bandPercent(), instrument.tickSize())),
              Math.max(
                  target,
                  PriceConversion.percent(base, instrument.bandPercent(), instrument.tickSize())),
              base);
          eventLogRecorder.notice(kind.name(), now, symbol);
          eventKindsByInstrument.put(index, kind);
          commandPublisher.history(
              serialize(
                  Map.of(
                      "kind",
                      "market-event",
                      "t",
                      "event",
                      "sym",
                      symbol,
                      "event",
                      kind.name(),
                      "starts_at",
                      now,
                      "ends_at",
                      now + duration,
                      "ramp_fraction",
                      ramp,
                      "hold_end_fraction",
                      hold)));
          return statusInternal();
        });
  }

  /**
   * Poll feedback, advance lifecycle and produce one deterministic tick. Errors halt progress
   * visibly.
   */
  private void onTick() {
    try {
      for (int batch = 0;
          batch < 100
              && eventReader.poll(
                      eventLogRecorder::accept, eventLogRecorder::depth, eventLogRecorder::history)
                  > 0;
          batch++) {}
      if (isResetting) {
        if (eventLogRecorder.isAcknowledged(resetCorrelation)) {
          simulationClockService.reset();
          instrumentTable.publishCount(0);
          context = null;
          request = null;
          isResetting = false;
          isFinalExportScheduled = false;
          finalExport = null;
          exportFailure = null;
          eventKindsByInstrument.clear();
        } else if (System.nanoTime() - endRequestedNanos > 5_000_000_000L) {
          throw new IllegalStateException("Engine RESET acknowledgement timed out");
        }
        return;
      }
      if (context == null || failure != null || sharedClockView.phaseCode() == 2) return;
      if (!eventLogRecorder.isEngineReady())
        throw new IllegalStateException("Engine heartbeat lost");
      if (isStarting) {
        if (eventLogRecorder.isAcknowledged(startCorrelation)) {
          isStarting = false;
          simulationClockService.start(
              context.replay().start(), context.replay().end(), context.replay().intervalMs());
          if (!isManualClock)
            systemTraders.forEach(trader -> trader.onTick(context, context.replay().start()));
        } else if (System.nanoTime() - endRequestedNanos > 5_000_000_000L)
          throw new IllegalStateException("Engine START acknowledgement timed out");
        return;
      }
      if (isDrainingFinalOrders) {
        if (commandPublisher.isDrained()) {
          boolean isComplete = true;
          if (!isManualClock
              && System.nanoTime() - endRequestedNanos < context.anchorToleranceMs() * 1_000_000L) {
            for (var trader : systemTraders)
              isComplete &= trader.finishWindow(context, sharedClockView.simTimeMs());
          }
          if (!isComplete || !commandPublisher.isDrained()) return;
          if (!isManualClock
              && System.nanoTime() - endRequestedNanos >= context.anchorToleranceMs() * 1_000_000L)
            eventLogRecorder.notice(
                "ANCHOR_FINAL_TOLERANCE",
                sharedClockView.simTimeMs(),
                "Final pin tolerance elapsed; inspect target deviations");
          isDrainingFinalOrders = false;
          endCorrelation =
              commandPublisher.control(
                  ControlCommandCodec.END_OF_DAY, -1, sharedClockView.simTimeMs(), 0, 0, 0);
          isEnding = true;
          endRequestedNanos = System.nanoTime();
        } else if (System.nanoTime() - endRequestedNanos > 5_000_000_000L) {
          throw new IllegalStateException("Final checkpoint orders did not drain");
        }
        return;
      }
      if (isEnding) {
        if (eventLogRecorder.isAcknowledged(endCorrelation)) {
          isEnding = false;
          simulationClockService.finish();
          eventLogRecorder.checkpoint(context.replay().end());
          scheduleFinalExport();
        } else if (System.nanoTime() - endRequestedNanos > 5_000_000_000L)
          throw new IllegalStateException("Engine END acknowledgement timed out");
        return;
      }
      if (!isManualClock) advance();
    } catch (Exception error) {
      failure = error.getMessage();
      eventLogRecorder.fail(failure);
      eventLogRecorder.notice("RUN_FAULT", sharedClockView.simTimeMs(), failure);
      if (sharedClockView.phaseCode() == 1) simulationClockService.freeze(true);
    }
  }

  /**
   * Execute one tick after prior commands have drained; this avoids publishing end-of-day ahead of
   * final anchor orders.
   */
  private void advance() {
    if (sharedClockView.isFrozen() || sharedClockView.phaseCode() != 1) return;
    if (!commandPublisher.isDrained()) return;
    boolean hasEnded = simulationClockService.tick(100);
    long now = sharedClockView.simTimeMs();
    var iterator = context.eventsByInstrument().entrySet().iterator();
    while (iterator.hasNext()) {
      var entry = iterator.next();
      if (now >= entry.getValue().endsAt()) {
        eventLogRecorder.notice(
            "EVENT_ENDED",
            now,
            context.replay().instruments().get(entry.getKey()).instrument().symbol());
        iterator.remove();
        eventKindsByInstrument.remove(entry.getKey());
        commandPublisher.history(
            serialize(
                Map.of(
                    "kind",
                    "market-event",
                    "t",
                    "event",
                    "sym",
                    context.replay().instruments().get(entry.getKey()).instrument().symbol(),
                    "phase",
                    "ENDED",
                    "ends_at",
                    now)));
        var instrument = context.replay().instruments().get(entry.getKey()).instrument();
        long reference = context.replay().reference(entry.getKey(), now);
        commandPublisher.control(
            ControlCommandCodec.WIDEN_BAND,
            entry.getKey(),
            now,
            PriceConversion.percent(reference, -instrument.bandPercent(), instrument.tickSize()),
            PriceConversion.percent(reference, instrument.bandPercent(), instrument.tickSize()),
            reference);
      }
    }
    if ((now - context.replay().start()) % context.replay().intervalMs() == 0) {
      eventLogRecorder.checkpoint(now);
      for (int index = 0; index < context.replay().instruments().size(); index++)
        if (!context.eventsByInstrument().containsKey(index)) {
          var instrument = context.replay().instruments().get(index).instrument();
          long reference = context.replay().reference(index, now);
          commandPublisher.control(
              ControlCommandCodec.WIDEN_BAND,
              index,
              now,
              PriceConversion.percent(reference, -instrument.bandPercent(), instrument.tickSize()),
              PriceConversion.percent(reference, instrument.bandPercent(), instrument.tickSize()),
              reference);
        }
    }
    if (hasEnded) {
      // Keep the clock continuous at the final timestamp while the final anchor commands execute.
      if (!isManualClock) for (var trader : systemTraders) trader.finishWindow(context, now);
      isDrainingFinalOrders = true;
      endRequestedNanos = System.nanoTime();
      eventLogRecorder.notice("END_REQUESTED", now, "Window complete");
    } else if (!isManualClock) for (var trader : systemTraders) trader.onTick(context, now);
  }

  /**
   * Step under test-mode without enabling system traders.
   *
   * @param ticks number of 100ms steps
   * @return status
   */
  public Map<String, Object> step(int ticks) {
    return invoke(
        () -> {
          if (!isManualClock) throw new IllegalStateException("Manual clock requires test-mode");
          if (ticks < 1 || ticks > 10000)
            throw new IllegalArgumentException("ticks must be 1..10000");
          requireRunning();
          for (int tick = 0; tick < ticks && !isEnding && !isDrainingFinalOrders; tick++) advance();
          return statusInternal();
        });
  }

  /** Enforce the session boundary and enough remaining simulated time for a complete event. */
  static void validateEventWindow(long start, long end, long now, long duration) {
    if (end - start <= 900_000)
      throw new IllegalArgumentException("Interventions require a session longer than 15 minutes");
    if (duration <= 0 || duration > end - now)
      throw new IllegalArgumentException("Event requires its full duration before run end");
  }

  /** Validate lifecycle for user commands. */
  private void requireRunning() {
    if (context == null
        || isStarting
        || isEnding
        || isDrainingFinalOrders
        || sharedClockView.phaseCode() != 1
        || failure != null) throw new IllegalStateException("No healthy active simulation");
  }

  /**
   * Return UI status on the owner thread.
   *
   * @return state and readiness
   */
  public Map<String, Object> status() {
    return invoke(this::statusInternal);
  }

  /**
   * Restore reviewed configuration and checkpoint targets after a browser reconnect.
   *
   * @return immutable active-run inputs, or an empty map before setup
   */
  public Object runConfiguration() {
    return invoke(
        () -> context == null ? Map.of() : Map.of("request", request, "replay", context.replay()));
  }

  /**
   * Return active instruments and clock atomically on the run owner thread for trading clients.
   *
   * @return run identity, lifecycle, clock and immutable instrument metadata; no historical candles
   */
  public Object tradingContext() {
    return invoke(
        () ->
            Map.of(
                "runId",
                context == null ? "" : tradingRunId,
                "status",
                statusInternal(),
                "instruments",
                context == null
                    ? List.of()
                    : context.replay().instruments().stream()
                        .map(series -> series.instrument())
                        .toList()));
  }

  /**
   * Coordinate a new run without replacing mapped files underneath readers.
   *
   * @return RESETTING until the engine clears state and acknowledges
   */
  public Map<String, Object> reset() {
    return invoke(
        () -> {
          if (sharedClockView.phaseCode() != 2 || failure != null || isResetting)
            throw new IllegalStateException("Reset requires a healthy completed run");
          if (finalExport == null && exportFailure == null)
            throw new IllegalStateException("Wait for final export before resetting");
          if (!eventLogRecorder.isEngineReady())
            throw new IllegalStateException("Engine is not ready");
          resetCorrelation =
              commandPublisher.control(
                  ControlCommandCodec.RESET, -1, sharedClockView.simTimeMs(), 0, 0, 0);
          isResetting = true;
          endRequestedNanos = System.nanoTime();
          return statusInternal();
        });
  }

  /**
   * Assemble a consistent status object.
   *
   * @return status payload
   */
  private Map<String, Object> statusInternal() {
    Map<String, Object> status = new LinkedHashMap<>();
    status.put(
        "state",
        isResetting
            ? "RESETTING"
            : failure != null
                ? "FAILED"
                : isStarting
                    ? "STARTING"
                    : isEnding || isDrainingFinalOrders
                        ? "ENDING"
                        : sharedClockView.phaseCode() == 2
                            ? "ENDED"
                            : context == null
                                ? "IDLE"
                                : sharedClockView.isFrozen() ? "FROZEN" : "RUNNING");
    status.put("clock", sharedClockView.snapshot());
    status.put("engineReady", eventLogRecorder.isEngineReady());
    status.put("failure", failure);
    status.put("finalExport", finalExport);
    status.put("exportFailure", exportFailure);
    List<Map<String, Object>> activeEvents = new ArrayList<>();
    if (context != null)
      context
          .eventsByInstrument()
          .forEach(
              (index, path) ->
                  activeEvents.add(
                      Map.of(
                          "symbol",
                          context.replay().instruments().get(index).instrument().symbol(),
                          "kind",
                          eventKindsByInstrument.get(index),
                          "phase",
                          path.phase(sharedClockView.simTimeMs()),
                          "ends_at",
                          path.endsAt(),
                          "target",
                          path.targetPrice())));
    status.put("events", activeEvents);
    status.put("statistics", eventLogRecorder.statistics());
    status.put("notices", eventLogRecorder.recentNotices());
    return status;
  }

  /**
   * Capture export inputs without holding the simulation thread during workbook IO.
   *
   * @return immutable export data
   */
  public ExportInput exportInput() {
    return invoke(
        () ->
            new ExportInput(
                context == null ? null : context.replay(),
                eventLogRecorder.snapshot(),
                request == null ? "{}" : serialize(request)));
  }

  /** Export input snapshot. */
  public record ExportInput(
      HistoricalReplay replay, EventLogRecorder.Snapshot log, String configuration) {}

  /**
   * Serialize reviewed setup.
   *
   * @param value configuration
   * @return JSON
   */
  private String serialize(Object value) {
    try {
      return objectMapper.writeValueAsString(value);
    } catch (com.fasterxml.jackson.core.JsonProcessingException error) {
      throw new IllegalStateException(error);
    }
  }

  /** Generate the automatic final workbook only after engine finalization acknowledgement. */
  private void scheduleFinalExport() {
    if (isFinalExportScheduled) return;
    isFinalExportScheduled = true;
    var input = new ExportInput(context.replay(), eventLogRecorder.snapshot(), serialize(request));
    exportExecutor.submit(
        () -> {
          try {
            Files.createDirectories(exportDirectory);
            Path file =
                exportDirectory.resolve("replay-exchange-report-" + UUID.randomUUID() + ".xlsx");
            try (var output = Files.newOutputStream(file)) {
              excelExportService.writeWorkbook(
                  output, input.replay(), input.log(), input.configuration());
            }
            finalExport = file.toAbsolutePath().toString();
          } catch (Exception error) {
            exportFailure = error.getMessage();
          }
        });
  }

  /**
   * Stop workers before unmapping files.
   *
   * @throws Exception shutdown/IO failure
   */
  @PreDestroy
  public void close() throws Exception {
    executor.shutdown();
    if (!executor.awaitTermination(5, TimeUnit.SECONDS)) executor.shutdownNow();
    exportExecutor.shutdown();
    if (!exportExecutor.awaitTermination(30, TimeUnit.SECONDS)) exportExecutor.shutdownNow();
    shmChannel.close();
    shmInitializer.close();
  }
}
