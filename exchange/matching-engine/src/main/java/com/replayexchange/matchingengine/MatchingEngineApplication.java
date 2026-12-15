package com.replayexchange.matchingengine;

import com.replayexchange.common.codec.OrderCommandCodec;
import com.replayexchange.common.repository.sharedmemory.SharedClockView;
import com.replayexchange.common.repository.sharedmemory.SharedInstrumentTable;
import com.replayexchange.common.repository.sharedmemory.SharedMemoryConnection;
import com.replayexchange.matchingengine.config.EngineConfiguration;
import com.replayexchange.matchingengine.service.OrderMatchingService;
import com.replayexchange.matchingengine.service.publication.EventPublisher;
import com.replayexchange.matchingengine.service.publication.EventSink;
import com.replayexchange.matchingengine.service.workflow.OrderLifecycleBehavior;
import com.replayexchange.matchingengine.service.workflow.OrderValidator;
import java.nio.file.Path;
import java.util.*;
import org.agrona.concurrent.UnsafeBuffer;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

/**
 * Standalone Java entry point: Spring discovers extensions once, then the matching thread runs
 * without Boot.
 */
public final class MatchingEngineApplication {
  /** Prevents instances of this shared utility; callers use its named operations directly. */
  private MatchingEngineApplication() {}

  /**
   * Parse paths/capacities, discover plugins, warm an isolated engine, then attach the real run.
   *
   * @param arguments --name=value options
   * @throws Exception invalid configuration or IPC attachment
   */
  public static void main(String[] arguments) throws Exception {
    Map<String, String> options = new HashMap<>();
    for (String argument : arguments) {
      if (!argument.startsWith("--") || !argument.contains("="))
        throw new IllegalArgumentException("Use --name=value");
      int separator = argument.indexOf('=');
      options.put(argument.substring(2, separator), argument.substring(separator + 1));
    }
    Path config = Path.of(options.getOrDefault("config-dir", "config")),
        shm = Path.of(options.getOrDefault("shm-dir", "shm"));
    int live = positive(options, "live-capacity", 250000),
        history = positive(options, "history-capacity", 1000000),
        warmup = positive(options, "warmup-orders", 50000);
    EngineConfiguration configuration = new EngineConfiguration(config);
    try (var registry = new AnnotationConfigApplicationContext()) {
      registry.scan("com.replayexchange.matchingengine.service");
      if (options.containsKey("plugin-packages"))
        registry.scan(options.get("plugin-packages").split(","));
      registry.refresh();
      List<OrderValidator> validators =
          List.copyOf(registry.getBeansOfType(OrderValidator.class).values());
      List<OrderLifecycleBehavior> behaviors =
          List.copyOf(registry.getBeansOfType(OrderLifecycleBehavior.class).values());
      warmup(configuration, validators, behaviors, warmup);
      try (var channel = new SharedMemoryConnection(shm)) {
        var clock = new SharedClockView(channel.buffer("clock.dat"));
        if (clock.phaseCode() != 0)
          throw new IllegalStateException("Attach engine before starting the simulation");
        EventPublisher publisher = new EventPublisher(channel.transmitter());
        OrderMatchingService core =
            new OrderMatchingService(
                new SharedInstrumentTable(channel.buffer("instruments.dat")),
                clock,
                configuration,
                validators,
                behaviors,
                publisher,
                live,
                history);
        core.inspection =
            new com.replayexchange.matchingengine.service.ExchangeInspectionService(core);
        try (var inspectionApi =
            new com.replayexchange.matchingengine.controller.EngineInspectionController(
                positive(options, "inspection-port", 8082), core.inspection)) {
          OrderProcessingLoop loop = new OrderProcessingLoop(channel, core, publisher);
          Thread engineThread = Thread.currentThread();
          Thread shutdownHook =
              new Thread(
                  () -> {
                    loop.stop();
                    try {
                      engineThread.join(5000);
                    } catch (InterruptedException error) {
                      Thread.currentThread().interrupt();
                    }
                  },
                  "engine-shutdown");
          Runtime.getRuntime().addShutdownHook(shutdownHook);
          org.slf4j.LoggerFactory.getLogger(MatchingEngineApplication.class)
              .info(
                  "Engine ready: liveCapacity={}, historyCapacity={}, behaviors={}",
                  live,
                  history,
                  behaviors.size());
          try {
            loop.run();
          } finally {
            try {
              Runtime.getRuntime().removeShutdownHook(shutdownHook);
            } catch (IllegalStateException ignored) {
            }
          }
        }
      }
    }
  }

  /**
   * Read a bounded positive capacity before any large allocation.
   *
   * @param options parsed arguments
   * @param key setting
   * @param fallback default
   * @return value
   */
  private static int positive(Map<String, String> options, String key, int fallback) {
    int value = Integer.parseInt(options.getOrDefault(key, Integer.toString(fallback)));
    if (value < 1 || value > 2_000_000)
      throw new IllegalArgumentException("Capacity must be 1..2000000: " + key);
    return value;
  }

  /**
   * Exercise compiled workflows on isolated buffers without publishing fake trades to real readers.
   *
   * @param configuration facts
   * @param validators checks
   * @param behaviors extensions
   * @param count synthetic commands
   */
  private static void warmup(
      EngineConfiguration configuration,
      List<OrderValidator> validators,
      List<OrderLifecycleBehavior> behaviors,
      int count) {
    SharedInstrumentTable instruments =
        new SharedInstrumentTable(new UnsafeBuffer(new byte[4096 + 50 * 256]));
    instruments.writeInstrument(0, "WARMUP", (byte) 0, 5, 1, 10000, 9000, 11000, (byte) 1);
    instruments.publishCount(1);
    SharedClockView clock = new SharedClockView(new UnsafeBuffer(new byte[4096]));
    clock.writeClock(1000, false, (byte) 1);
    EventSink sink =
        new EventSink() {
          /**
           * Discard warm-up execution reports so startup exercises do not appear in the live
           * market.
           *
           * @param order order supplied for this operation
           * @param family family supplied for this operation
           * @param execution execution supplied for this operation
           * @param reason reason supplied for this operation
           * @param qty qty supplied for this operation
           * @param price price supplied for this operation
           * @param trade trade supplied for this operation
           * @param time time supplied for this operation
           */
          public void report(
              com.replayexchange.matchingengine.model.OrderRecord order,
              int family,
              int execution,
              int reason,
              long qty,
              long price,
              long trade,
              long time) {}

          /**
           * Clear the changed-book marker after this isolated execution; no live browser feed is
           * published.
           *
           * @param instrument instrument supplied for this operation
           * @param book book supplied for this operation
           * @param time time supplied for this operation
           */
          public void depth(
              int instrument, com.replayexchange.matchingengine.model.OrderBook book, long time) {}

          /**
           * Ignore control notifications in this isolated warm-up or scenario sink.
           *
           * @param family family supplied for this operation
           * @param correlation correlation supplied for this operation
           * @param time time supplied for this operation
           */
          public void control(int family, long correlation, long time) {}
        };
    OrderMatchingService engine =
        new OrderMatchingService(
            instruments, clock, configuration, validators, behaviors, sink, 128, count + 1);
    engine.start();
    UnsafeBuffer command = new UnsafeBuffer(new byte[160]);
    for (int index = 0; index < count; index++) {
      OrderCommandCodec.encode(
          command,
          0,
          1,
          -3,
          0,
          index % 2 == 0 ? '2' : '1',
          '2',
          '0',
          index + 1,
          0,
          1,
          10000,
          0,
          0,
          0,
          1000,
          0,
          0,
          -3,
          0,
          1);
      engine.onOrderCommand(command, 0, true);
    }
  }
}
