package com.replayexchange.trading.service;

import com.fasterxml.jackson.databind.*;
import com.replayexchange.common.codec.ExecutionInstructions;
import com.replayexchange.sdk.execution.OrderRequest;
import com.replayexchange.sdk.order.*;
import com.replayexchange.trading.dto.TradingOrder;
import jakarta.annotation.PreDestroy;
import java.math.BigDecimal;
import java.net.URI;
import java.net.http.*;
import java.time.*;
import java.util.*;
import java.util.concurrent.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/** Owns manual submissions and algorithm schedules; both compose the same order SDK blocks. */
@Service
public final class TradingService implements AutoCloseable {
  private final OrderVerificationService verification;
  private final String controlUrl;
  private final JsonNode compatibility;
  private final HttpClient http =
      HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(2)).build();
  private final ObjectMapper mapper = new ObjectMapper();
  private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
  private final Map<String, Job> jobs = new LinkedHashMap<>();

  private static final class Job {
    String id = UUID.randomUUID().toString(), runId, status = "SCHEDULED", error = "";
    TradingOrder order;
    List<TwapPlan.Slice> slices;
    List<String> children = new ArrayList<>();
    int next;
    long end, submitted;

    Map<String, Object> snapshot() {
      return Map.ofEntries(
          Map.entry("id", id),
          Map.entry("runId", runId),
          Map.entry("status", status),
          Map.entry("error", error),
          Map.entry("order", order),
          Map.entry("end", end),
          Map.entry("slices", slices),
          Map.entry("children", List.copyOf(children)),
          Map.entry("submittedQuantity", submitted));
    }
  }

  /** Parent order and simulation time window with an exclusive end. */
  public record TwapRequest(TradingOrder order, long start, long end) {}

  /**
   * Start one scheduler; connection ownership remains with the trading application's FIX service.
   */
  @org.springframework.beans.factory.annotation.Autowired
  public TradingService(
      OrderVerificationService verification,
      @Value("${replay-exchange.control-url:http://127.0.0.1:8080}") String controlUrl,
      @Value("${replay-exchange.config-dir}") String configDirectory)
      throws java.io.IOException {
    this(verification, controlUrl, configDirectory, true);
  }

  /**
   * Create a service with optional automatic ticking so submission tests can advance simulated time
   * exactly.
   */
  TradingService(
      OrderVerificationService verification,
      String controlUrl,
      String configDirectory,
      boolean shouldSchedule)
      throws java.io.IOException {
    this.verification = verification;
    this.controlUrl = controlUrl;
    compatibility =
        new com.replayexchange.common.config.ConfigurationFiles(
                java.nio.file.Path.of(configDirectory))
            .read("compat-matrix.yml")
            .path("rows");
    if (shouldSchedule)
      scheduler.scheduleWithFixedDelay(this::tick, 250, 250, TimeUnit.MILLISECONDS);
  }

  /** Publish enabled combinations so the UI and preflight share the exchange's configuration. */
  public JsonNode compatibility() {
    return compatibility.deepCopy();
  }

  private void validateCombination(TradingOrder input, JsonNode instrument, String version) {
    String type = price(input).tags().get(40), tif = lifetime(input).tags().get(59);
    for (var row : compatibility)
      if (row.path("enabled").asBoolean()
          && row.path("ord-type").asText().equals(type)
          && contains(row.path("versions"), version.substring(4))
          && contains(row.path("segments"), instrument.path("segment").asText())
          && contains(row.path("tifs"), tif)) return;
    throw new IllegalArgumentException(
        "This price and lifetime combination is not supported for the selected connection and"
            + " instrument");
  }

  private static boolean contains(JsonNode values, String expected) {
    for (var value : values) if (value.asText().equals(expected)) return true;
    return false;
  }

  /** Fetch only active instrument metadata and simulation clock from their owning service. */
  public JsonNode context() {
    try {
      var response =
          http.send(
              HttpRequest.newBuilder(URI.create(controlUrl + "/api/run/trading-context"))
                  .timeout(Duration.ofSeconds(3))
                  .GET()
                  .build(),
              HttpResponse.BodyHandlers.ofString());
      if (response.statusCode() != 200) throw new IllegalStateException("Run context unavailable");
      return mapper.readTree(response.body());
    } catch (Exception failure) {
      throw new IllegalStateException("Cannot read the active simulation", failure);
    }
  }

  /**
   * Validate membership, whole lots, tick alignment and live session before composing any FIX
   * fields.
   */
  public synchronized Map<String, Object> submit(TradingOrder input) {
    return submit(input, context());
  }

  private Map<String, Object> submit(TradingOrder input, JsonNode context) {
    var instrument = validate(input, context, false);
    String version = verification.version(input.session());
    if (!input.action().equals("CANCEL")) validateCombination(input, instrument, version);
    long cumulative = 0, quantity = input.quantity();
    if (!input.action().equals("NEW")) {
      var original = verification.original(input.session(), input.originalId());
      if (!input.symbol().equals(original.get(55)) || !input.side().equals(original.get(54)))
        throw new IllegalArgumentException("Symbol and side must match the original order");
      var state = verification.inspect(input.session(), input.originalId()).path("current");
      if (!state.path("isActive").asBoolean())
        throw new IllegalArgumentException("Original order is no longer active");
      if (!Long.toString(ExecutionInstructions.accountId(input.originalId()))
          .equals(state.path("currentClientKey").asText()))
        throw new IllegalArgumentException("Use the latest accepted client order ID");
      cumulative = state.path("cumQty").asLong();
      if (input.action().equals("CANCEL")) quantity = state.path("quantity").asLong();
      else if (quantity <= cumulative)
        throw new IllegalArgumentException(
            "Replacement total quantity must exceed filled quantity");
    }
    MessageAxis message =
        switch (input.action()) {
          case "NEW" -> new NewOrder();
          case "REPLACE" -> new ReplaceOrder(input.originalId());
          case "CANCEL" -> new CancelOrder(input.originalId());
          default -> throw new IllegalArgumentException("Unknown message block");
        };
    PriceAxis price = input.action().equals("CANCEL") ? PriceAxis.market() : price(input);
    LifetimeAxis lifetime = input.action().equals("CANCEL") ? LifetimeAxis.day() : lifetime(input);
    var request =
        OrderRequest.compose(
            input.session(),
            version,
            "order-" + UUID.randomUUID(),
            input.symbol(),
            input.side().charAt(0),
            quantity,
            Instant.ofEpochMilli(context.path("status").path("clock").path("simTime").asLong()),
            message,
            price,
            lifetime);
    return verification.submitTrading(request, cumulative);
  }

  /**
   * Validate all caller-controlled business fields before sending; exchange races remain visible
   * rejections.
   */
  static JsonNode validate(TradingOrder input, JsonNode context, boolean scheduling) {
    if (input == null
        || !Set.of("NEW", "REPLACE", "CANCEL").contains(Objects.toString(input.action(), "")))
      throw new IllegalArgumentException("Choose New, Replace or Cancel");
    String state = context.path("status").path("state").asText();
    if (!(state.equals("RUNNING") || scheduling && state.equals("FROZEN")))
      throw new IllegalArgumentException("Start or resume the simulation before sending orders");
    JsonNode instrument = null;
    for (var item : context.path("instruments"))
      if (item.path("symbol").asText().equals(input.symbol())) instrument = item;
    if (instrument == null)
      throw new IllegalArgumentException("Choose an instrument from the active setup");
    if (!Set.of("1", "2").contains(Objects.toString(input.side(), "")))
      throw new IllegalArgumentException("Choose Buy or Sell");
    if (!input.action().equals("NEW")
        && (input.originalId() == null || input.originalId().isBlank()))
      throw new IllegalArgumentException("Original client order ID is required");
    if (!input.action().equals("CANCEL")) {
      long lot = instrument.path("lotSize").asLong();
      if (input.quantity() <= 0
          || input.quantity() > 1_000_000_000L
          || lot <= 0
          || input.quantity() % lot != 0)
        throw new IllegalArgumentException(
            "Quantity must be a positive multiple of lot size " + lot);
      price(input);
      lifetime(input);
      if (Set.of("LIMIT", "STOP_LIMIT").contains(input.priceType()))
        checkTick(input.price(), instrument);
      if (Set.of("STOP", "STOP_LIMIT", "MIT").contains(input.priceType()))
        checkTick(input.stopPrice(), instrument);
      if ("GTD".equals(input.lifetime())
          && (input.expiry() == null
              || input.expiry() <= context.path("status").path("clock").path("simTime").asLong()))
        throw new IllegalArgumentException("Expiry must be after the current simulation time");
    }
    return instrument;
  }

  private static void checkTick(BigDecimal price, JsonNode instrument) {
    try {
      long paise = price.movePointRight(2).longValueExact();
      if (paise <= 0 || paise % instrument.path("tickSize").asLong() != 0)
        throw new ArithmeticException();
    } catch (ArithmeticException failure) {
      throw new IllegalArgumentException(
          "Price must be a positive multiple of tick size "
              + instrument.path("tickSize").decimalValue().movePointLeft(2));
    }
  }

  private static PriceAxis price(TradingOrder input) {
    return switch (Objects.toString(input.priceType(), "")) {
      case "MARKET" -> PriceAxis.market();
      case "LIMIT" -> PriceAxis.limit(input.price());
      case "STOP" -> PriceAxis.stop(input.stopPrice());
      case "STOP_LIMIT" -> PriceAxis.stopLimit(input.stopPrice(), input.price());
      case "MIT" -> PriceAxis.marketIfTouched(input.stopPrice());
      default -> throw new IllegalArgumentException("Choose a price block");
    };
  }

  private static LifetimeAxis lifetime(TradingOrder input) {
    return switch (Objects.toString(input.lifetime(), "")) {
      case "DAY" -> LifetimeAxis.day();
      case "IOC" -> LifetimeAxis.ioc();
      case "FOK" -> LifetimeAxis.fok();
      case "GTC" -> LifetimeAxis.gtc();
      case "GTD" -> {
        if (input.expiry() == null) throw new IllegalArgumentException("Expiry is required");
        yield LifetimeAxis.gtd(Instant.ofEpochMilli(input.expiry()));
      }
      default -> throw new IllegalArgumentException("Choose a lifetime block");
    };
  }

  /**
   * Plan TWAP in simulation time, retaining exact total quantity and the originating run identity.
   */
  public synchronized Map<String, Object> start(TwapRequest request) {
    var context = context();
    var order = request.order();
    var instrument = validate(order, context, true);
    validateCombination(order, instrument, verification.version(order.session()));
    if (!order.action().equals("NEW")
        || !"DAY".equals(order.lifetime())
        || !Set.of("MARKET", "LIMIT").contains(order.priceType()))
      throw new IllegalArgumentException("TWAP uses new market or limit orders");
    long now = context.path("status").path("clock").path("simTime").asLong();
    long end = context.path("status").path("clock").path("windowEnd").asLong();
    if (request.start() < now || request.end() > end)
      throw new IllegalArgumentException(
          "TWAP range must lie between the current simulation time and session end");
    if (jobs.size() >= 100) throw new IllegalStateException("Algorithm limit reached");
    var job = new Job();
    job.order = order;
    job.runId = context.path("runId").asText();
    job.end = request.end();
    job.slices =
        TwapPlan.slices(
            order.quantity(), instrument.path("lotSize").asLong(), request.start(), request.end());
    jobs.put(job.id, job);
    return job.snapshot();
  }

  /** Stop future slices only; already submitted orders remain explicit independent orders. */
  public synchronized void stop(String id) {
    var job = jobs.get(id);
    if (job == null) throw new IllegalArgumentException("Unknown TWAP");
    if (Set.of("SCHEDULED", "RUNNING").contains(job.status)) job.status = "STOPPED";
  }

  /** Return snapshots of all jobs while holding the scheduler lock. */
  public synchronized List<Map<String, Object>> jobs() {
    return jobs.values().stream().map(Job::snapshot).toList();
  }

  /**
   * Never submit while frozen, disconnected, stale, reset or after the requested execution window.
   */
  synchronized void tick() {
    if (jobs.values().stream()
        .noneMatch(job -> Set.of("SCHEDULED", "RUNNING").contains(job.status))) return;
    try {
      var context = context();
      var status = context.path("status");
      long now = status.path("clock").path("simTime").asLong();
      var records = verification.status().path("orders");
      for (var job : jobs.values()) {
        if (!Set.of("SCHEDULED", "RUNNING").contains(job.status)) continue;
        if (!job.runId.equals(context.path("runId").asText())
            || !Set.of("RUNNING", "FROZEN").contains(status.path("state").asText())) {
          job.status = "STOPPED";
          job.error = "Simulation ended or changed";
          continue;
        }
        boolean pending = false;
        for (var record : records)
          if (job.children.contains(record.path("id").asText())) {
            if (record.path("status").asText().equals("FAIL")) {
              job.status = "FAILED";
              job.error = "A child order failed; inspect its verification evidence";
            }
            if (record.path("status").asText().equals("WAITING")) pending = true;
          }
        if (job.status.equals("FAILED") || pending) continue;
        if (job.next == job.slices.size()) {
          job.status = "SUBMITTED";
          continue;
        }
        if (now >= job.end) {
          job.status = "FAILED";
          job.error = "Execution window ended before all slices were sent";
          continue;
        }
        if (!status.path("state").asText().equals("RUNNING") || now < job.slices.get(job.next).at())
          continue;
        try {
          var slice = job.slices.get(job.next);
          var order = job.order;
          // The parent quantity is a budget for the whole run, never a quantity to repeat per tick.
          if (slice.quantity() <= 0 || slice.quantity() > order.quantity() - job.submitted)
            throw new IllegalStateException("TWAP slice exceeds the remaining total quantity");
          var child =
              new TradingOrder(
                  order.session(),
                  order.symbol(),
                  order.side(),
                  slice.quantity(),
                  "NEW",
                  null,
                  order.priceType(),
                  order.price(),
                  null,
                  "DAY",
                  null);
          var sent = submit(child, context);
          job.children.add((String) sent.get("id"));
          job.next++;
          job.submitted += slice.quantity();
          job.status = "RUNNING";
        } catch (RuntimeException failure) {
          job.status = "FAILED";
          job.error = failure.getMessage();
        }
      }
    } catch (RuntimeException failure) {
      for (var job : jobs.values())
        if (Set.of("SCHEDULED", "RUNNING").contains(job.status)) {
          job.status = "FAILED";
          job.error = "Trading context unavailable; no further slices sent";
        }
    }
  }

  /** Stop the scheduler and close the HTTP client. */
  @PreDestroy
  public void close() {
    scheduler.shutdownNow();
    http.close();
  }
}
