package com.replayexchange.marketdata.service;

import com.fasterxml.jackson.databind.*;
import com.replayexchange.common.codec.ExecutionEventCodec;
import com.replayexchange.common.model.DepthSnapshot;
import com.replayexchange.common.model.ExecutionEvent;
import com.replayexchange.common.repository.sharedmemory.EventReader;
import com.replayexchange.common.repository.sharedmemory.SharedClockView;
import com.replayexchange.common.repository.sharedmemory.SharedInstrumentTable;
import com.replayexchange.common.repository.sharedmemory.SharedMemoryConnection;
import com.replayexchange.marketdata.repository.CandleAggregator;
import com.replayexchange.marketdata.repository.DepthSnapshotStore;
import com.replayexchange.marketdata.repository.OrderHistoryStore;
import com.replayexchange.marketdata.repository.SessionStatusStore;
import jakarta.annotation.PreDestroy;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/** Dedicated event reader. Browser delivery cannot block the cursor or silently corrupt history. */
@Component
public class EngineEventTailer {
  private final SharedMemoryConnection shmChannel;
  private final EventReader eventReader;
  private final SharedClockView sharedClockView;
  private final SharedInstrumentTable instrumentTable;
  private final DepthSnapshotStore depthSnapshotStore;
  private final CandleAggregator candleAggregator;
  private final OrderHistoryStore orderHistoryStore;
  private final SessionStatusStore sessionStatusStore;
  private final ObjectMapper objectMapper;
  private final ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor();
  private final Set<Integer> dirtyInstruments = ConcurrentHashMap.newKeySet();
  private final ArrayBlockingQueue<Object> deltas = new ArrayBlockingQueue<>(10000);
  private final Map<String, JsonNode> marketEventsBySymbol = new ConcurrentHashMap<>();
  private final Set<String> dirtyEventSymbols = ConcurrentHashMap.newKeySet();
  private volatile String failure;
  private long lastHeartbeat;

  /**
   * Attach before a run, then poll on a dedicated reader thread.
   *
   * @param directory IPC root
   * @param depthSnapshotStore depth projection
   * @param candleAggregator candles
   * @param orderHistoryStore order projection
   * @param sessionStatusStore telemetry
   * @param objectMapper decoder
   * @throws java.io.IOException attach failure
   */
  public EngineEventTailer(
      @Value("${replay-exchange.shm-dir}") String directory,
      DepthSnapshotStore depthSnapshotStore,
      CandleAggregator candleAggregator,
      OrderHistoryStore orderHistoryStore,
      SessionStatusStore sessionStatusStore,
      ObjectMapper objectMapper)
      throws java.io.IOException {
    this.depthSnapshotStore = depthSnapshotStore;
    this.candleAggregator = candleAggregator;
    this.orderHistoryStore = orderHistoryStore;
    this.sessionStatusStore = sessionStatusStore;
    this.objectMapper = objectMapper;
    shmChannel = new SharedMemoryConnection(Path.of(directory));
    sharedClockView = new SharedClockView(shmChannel.buffer("clock.dat"));
    instrumentTable = new SharedInstrumentTable(shmChannel.buffer("instruments.dat"));
    if (sharedClockView.phaseCode() != 0) {
      shmChannel.close();
      throw new IllegalStateException(
          "Attach market-data before starting a run; late history cannot be reconstructed");
    }
    eventReader = new EventReader(shmChannel);
    executor.scheduleWithFixedDelay(this::poll, 0, 1, TimeUnit.MILLISECONDS);
  }

  /**
   * Drain bounded batches, then advertise readiness; a decoding/loss error permanently invalidates
   * this generation.
   */
  private void poll() {
    if (failure != null) return;
    try {
      for (int batch = 0;
          batch < 100 && eventReader.poll(this::event, this::depth, this::history) > 0;
          batch++) {}
      long now = System.currentTimeMillis();
      if (now - lastHeartbeat >= 500) {
        shmChannel.buffer("clock.dat").putLongVolatile(64, now);
        lastHeartbeat = now;
      }
    } catch (Exception error) {
      failure = error.getMessage();
      shmChannel.buffer("clock.dat").putLongVolatile(64, 0);
    }
  }

  /**
   * Route accounting and unique trade updates.
   *
   * @param event canonical event
   */
  private void event(ExecutionEvent event) {
    if (event.eventType() == ExecutionEventCodec.RESET) {
      depthSnapshotStore.reset();
      candleAggregator.reset();
      orderHistoryStore.reset();
      dirtyInstruments.clear();
      deltas.clear();
      marketEventsBySymbol.clear();
      dirtyEventSymbols.clear();
      enqueue(Map.of("t", "reset"));
      return;
    }
    if (event.eventType() == ExecutionEventCodec.HEARTBEAT
        || event.eventType() == ExecutionEventCodec.CONTROL_ACK) return;
    if (event.eventType() == 1 || event.eventType() == 2 || event.eventType() == 7) {
      orderHistoryStore.accept(event);
      enqueue(event);
    }
    if (event.eventType() == 2) {
      var clock = sharedClockView.snapshot();
      if (candleAggregator.accept(event, clock.windowStart(), clock.intervalMs()))
        dirtyInstruments.add(event.instrumentIdx());
    }
  }

  /**
   * Replace depth and mark it dirty.
   *
   * @param depth whole book
   */
  private void depth(DepthSnapshot depth) {
    depthSnapshotStore.accept(depth);
    dirtyInstruments.add(depth.instrumentIdx());
  }

  /**
   * Decode and route cold-path gateway records.
   *
   * @param json envelope
   */
  private void history(String json) {
    try {
      JsonNode metadata = objectMapper.readTree(json);
      if (metadata.path("kind").asText().equals("market-event")) {
        marketEventsBySymbol.put(metadata.path("sym").asText(), metadata);
        dirtyEventSymbols.add(metadata.path("sym").asText());
      } else if (metadata.path("kind").asText().equals("session"))
        sessionStatusStore.accept(metadata);
      else orderHistoryStore.metadata(metadata);
      enqueue(metadata);
    } catch (java.io.IOException error) {
      throw new IllegalArgumentException("Malformed metadata", error);
    }
  }

  /**
   * Bound browser backlog and request a REST refresh if exceeded.
   *
   * @param value delta
   */
  private void enqueue(Object value) {
    if (!deltas.offer(value)) {
      deltas.clear();
      deltas.offer(Map.of("t", "resync", "reason", "Delta backlog exceeded; reload REST history"));
    }
  }

  /**
   * Remove dirty markers individually so later concurrent updates survive.
   *
   * @return instrument indices
   */
  public Set<Integer> drainDirty() {
    Set<Integer> result = new HashSet<>();
    for (int instrument : dirtyInstruments)
      if (dirtyInstruments.remove(instrument)) result.add(instrument);
    return result;
  }

  /**
   * Drain queued history deltas.
   *
   * @return batch
   */
  public List<Object> drainDeltas() {
    List<Object> result = new ArrayList<>();
    deltas.drainTo(result);
    return result;
  }

  /**
   * Read coherent clock.
   *
   * @return snapshot
   */
  public SharedClockView.Snapshot clock() {
    return sharedClockView.snapshot();
  }

  /**
   * Resolve a published index.
   *
   * @param index instrument
   * @return symbol
   */
  public String symbol(int index) {
    return instrumentTable.symbol(index);
  }

  /**
   * Resolve an exact subscription symbol.
   *
   * @param symbol symbol
   * @return index or -1
   */
  public int index(String symbol) {
    for (int index = 0; index < instrumentTable.count(); index++)
      if (instrumentTable.symbol(index).equals(symbol)) return index;
    return -1;
  }

  /**
   * Read completeness fault.
   *
   * @return null if healthy
   */
  public String failure() {
    return failure;
  }

  /**
   * Read the latest event state for a subscription snapshot.
   *
   * @param symbol instrument
   * @return event or null
   */
  public JsonNode marketEvent(String symbol) {
    return marketEventsBySymbol.get(symbol);
  }

  /**
   * Drain changed event notifications.
   *
   * @return immutable event documents
   */
  public List<JsonNode> drainMarketEvents() {
    List<JsonNode> notifications = new ArrayList<>();
    for (String symbol : dirtyEventSymbols)
      if (dirtyEventSymbols.remove(symbol)) notifications.add(marketEventsBySymbol.get(symbol));
    return notifications;
  }

  /**
   * Stop polling before releasing mappings.
   *
   * @throws Exception shutdown error
   */
  @PreDestroy
  public void close() throws Exception {
    executor.shutdown();
    if (!executor.awaitTermination(5, TimeUnit.SECONDS)) executor.shutdownNow();
    shmChannel.buffer("clock.dat").putLongVolatile(64, 0);
    shmChannel.close();
  }
}
