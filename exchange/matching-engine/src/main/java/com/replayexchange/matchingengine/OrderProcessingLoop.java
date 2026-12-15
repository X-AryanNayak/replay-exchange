package com.replayexchange.matchingengine;

import com.replayexchange.common.codec.ControlCommandCodec;
import com.replayexchange.common.codec.OrderCommandCodec;
import com.replayexchange.common.codec.OrderHistoryCodec;
import com.replayexchange.common.repository.sharedmemory.SharedClockView;
import com.replayexchange.common.repository.sharedmemory.SharedInstrumentTable;
import com.replayexchange.common.repository.sharedmemory.SharedMemoryConnection;
import com.replayexchange.matchingengine.service.OrderMatchingService;
import com.replayexchange.matchingengine.service.publication.EventSink;
import org.agrona.DirectBuffer;
import org.agrona.concurrent.BackoffIdleStrategy;
import org.agrona.concurrent.broadcast.BroadcastTransmitter;
import org.agrona.concurrent.ringbuffer.OneToOneRingBuffer;

/**
 * Single engine thread consumes CONTROL, ANCHOR, AMBIENT and GATEWAY in bounded priority batches.
 */
public final class OrderProcessingLoop implements Runnable {
  private final OrderMatchingService matchingCore;
  private final SharedClockView clock;
  private final SharedInstrumentTable instruments;
  private final OneToOneRingBuffer controlPipe, anchorPipe, ambientPipe, gatewayPipe;
  private final BroadcastTransmitter transmitter;
  private final EventSink eventSink;
  private volatile boolean isRunning = true;
  private long lastClock = -1, lastHeartbeat;
  private final org.agrona.concurrent.MessageHandler controlHandler = this::control;
  private final org.agrona.concurrent.MessageHandler systemHandler =
      (type, buffer, offset, length) -> order(type, buffer, offset, length, true);
  private final org.agrona.concurrent.MessageHandler gatewayHandler =
      (type, buffer, offset, length) -> order(type, buffer, offset, length, false);

  /**
   * Bind all views before advertising readiness.
   *
   * @param channel shared mappings
   * @param matchingCore initialized kernel
   * @param eventSink sole event writer
   */
  public OrderProcessingLoop(
      SharedMemoryConnection channel, OrderMatchingService matchingCore, EventSink eventSink) {
    this.matchingCore = matchingCore;
    this.eventSink = eventSink;
    clock = new SharedClockView(channel.buffer("clock.dat"));
    instruments = new SharedInstrumentTable(channel.buffer("instruments.dat"));
    transmitter = channel.transmitter();
    controlPipe = channel.pipe("pipe_control.dat");
    anchorPipe = channel.pipe("pipe_anchor.dat");
    ambientPipe = channel.pipe("pipe_ambient.dat");
    gatewayPipe = channel.pipe("pipe_gateway.dat");
  }

  /**
   * Run deterministic batches; expiration precedes orders submitted at the new simulated timestamp.
   */
  public void run() {
    BackoffIdleStrategy idleStrategy = new BackoffIdleStrategy(100, 10, 1000, 100000);
    while (isRunning) {
      int count = controlPipe.read(controlHandler, 10);
      long time = clock.simTimeMs();
      if (time != lastClock) {
        matchingCore.onClock();
        lastClock = time;
      }
      count += anchorPipe.read(systemHandler, 50);
      count += ambientPipe.read(systemHandler, 50);
      count += gatewayPipe.read(gatewayHandler, 50);
      if (matchingCore.inspection != null)
        matchingCore.inspection.processRequests(
            gatewayPipe.consumerPosition(), gatewayPipe.producerPosition());
      long now = System.nanoTime();
      if (now - lastHeartbeat >= 500_000_000L) {
        eventSink.control(5, 0, time);
        lastHeartbeat = now;
      }
      idleStrategy.idle(count);
    }
  }

  /**
   * Validate envelopes before decoding or relaying cold metadata.
   *
   * @param type IPC family
   * @param buffer bytes
   * @param offset record
   * @param length bytes
   * @param isSystem trusted source
   */
  private void order(int type, DirectBuffer buffer, int offset, int length, boolean isSystem) {
    if (type == OrderHistoryCodec.TYPE && !isSystem) {
      OrderHistoryCodec.decode(buffer, offset, length);
      transmitter.transmit(type, buffer, offset, length);
      return;
    }
    if (type != 1 || length != OrderCommandCodec.LENGTH)
      throw new IllegalArgumentException("Malformed order IPC record");
    matchingCore.onOrderCommand(buffer, offset, isSystem);
  }

  /**
   * Apply one control command fully before acknowledging it.
   *
   * @param type IPC family
   * @param buffer bytes
   * @param offset record
   * @param length bytes
   */
  private void control(int type, DirectBuffer buffer, int offset, int length) {
    if (type == OrderHistoryCodec.TYPE) {
      OrderHistoryCodec.decode(buffer, offset, length);
      transmitter.transmit(type, buffer, offset, length);
      return;
    }
    if (type != 1 || length != ControlCommandCodec.LENGTH)
      throw new IllegalArgumentException("Malformed control IPC record");
    int command = ControlCommandCodec.commandType(buffer, offset);
    int instrument = ControlCommandCodec.instrumentIdx(buffer, offset);
    switch (command) {
      case ControlCommandCodec.START -> matchingCore.start();
      case ControlCommandCodec.HALT -> matchingCore.halt();
      case ControlCommandCodec.RESUME -> matchingCore.resume();
      case ControlCommandCodec.END_OF_DAY -> matchingCore.end();
      case ControlCommandCodec.RESET -> matchingCore.reset();
      case ControlCommandCodec.WIDEN_BAND -> {
        if (matchingCore.book(instrument) == null)
          throw new IllegalArgumentException("Unknown band instrument");
        instruments.updateState(
            instrument,
            ControlCommandCodec.referenceClose(buffer, offset),
            ControlCommandCodec.lowerBand(buffer, offset),
            ControlCommandCodec.upperBand(buffer, offset),
            instruments.getStatus(instrument));
      }
      default -> throw new IllegalArgumentException("Unknown control command");
    }
    eventSink.control(4, ControlCommandCodec.correlationId(buffer, offset), clock.simTimeMs());
  }

  /**
   * Request graceful shutdown; mappings are closed by MatchingEngineApplication after run returns.
   */
  public void stop() {
    isRunning = false;
  }
}
