package com.replayexchange.systemcontrol.service.trading;

import com.replayexchange.common.codec.ControlCommandCodec;
import com.replayexchange.systemcontrol.service.PriceConversion;
import java.util.*;
import org.springframework.stereotype.Component;

/**
 * Feedback-driven anchor: sweep real liquidity, wait for reports, then print only inside a cleared
 * spread.
 */
@Component
public class AnchorTrader implements SystemTrader {
  private final Map<Integer, Pin> pinsByInstrument = new HashMap<>();
  private final Map<Integer, Long> completedByInstrument = new HashMap<>();

  private static final class Pin {
    long targetTime, target, startPrice, lastAttempt, eventStart;
    int slice;
    long pendingBuy, pendingSell;
    boolean hasPair;
  }

  /**
   * Highest trading priority.
   *
   * @return priority
   */
  public int priority() {
    return 10;
  }

  /**
   * Clear prior checkpoint state.
   *
   * @param context new run
   */
  public void reset(TraderContext context) {
    pinsByInstrument.clear();
    completedByInstrument.clear();
  }

  /**
   * Advance glides using actual depth and execution feedback.
   *
   * @param context run dependencies
   * @param time epoch ms
   */
  public void onTick(TraderContext context, long time) {
    for (int index = 0; index < context.replay().instruments().size(); index++) {
      var series = context.replay().instruments().get(index);
      var instrument = series.instrument();
      var event = context.eventsByInstrument().get(index);
      long nextTime;
      if (event != null) {
        nextTime =
            event.startsAt()
                + ((time - event.startsAt()) / context.eventPinMs() + 1) * context.eventPinMs();
        nextTime = Math.min(nextTime, event.endsAt());
      } else
        nextTime =
            context.replay().start()
                + ((time - context.replay().start()) / context.replay().intervalMs() + 1)
                    * context.replay().intervalMs();
      Pin pin = pinsByInstrument.get(index);
      long eventStart = event == null ? 0 : event.startsAt();
      if (pin != null && pin.eventStart != eventStart) {
        if (pin.hasPair && context.recorder().leaves(pin.pendingSell) != 0)
          context.publisher().cancel(true, -2, index, pin.pendingSell, time);
        pinsByInstrument.remove(index);
        pin = null;
      }
      if (pin == null
          && nextTime <= context.replay().end()
          && time >= nextTime - context.anchorLeadMs()
          && completedByInstrument.getOrDefault(index, 0L) < nextTime) {
        pin = new Pin();
        pin.targetTime = nextTime;
        pin.eventStart = eventStart;
        pin.target = context.fairValue(index, nextTime);
        pin.startPrice = context.recorder().lastPrice(index, series.initialReference());
        pinsByInstrument.put(index, pin);
      }
      if (pin == null) continue;
      if (time > pin.targetTime + context.anchorToleranceMs()) {
        if (pin.hasPair && context.recorder().leaves(pin.pendingSell) != 0)
          context.publisher().cancel(true, -2, index, pin.pendingSell, time);
        context
            .recorder()
            .notice("ANCHOR_MISS", time, instrument.symbol() + " target=" + pin.target);
        finish(index, pin);
        continue;
      }
      long last = context.recorder().lastPrice(index, series.initialReference());
      if (last == pin.target && time >= pin.targetTime) {
        context
            .recorder()
            .notice("ANCHOR_HIT", time, instrument.symbol() + " target=" + pin.target);
        finish(index, pin);
        continue;
      }
      if (pin.pendingBuy != 0
          && (context.recorder().leaves(pin.pendingBuy) < 0
              || context.recorder().leaves(pin.pendingSell) < 0)) continue;
      if (pin.hasPair) {
        if (context.recorder().leaves(pin.pendingSell) > 0)
          context.publisher().cancel(true, -2, index, pin.pendingSell, time);
        pin.hasPair = false;
      }
      if (time < context.replay().end() && time - pin.lastAttempt < 100) continue;
      int slice =
          Math.min(
              context.anchorSlices(),
              1
                  + (int)
                      ((time - (pin.targetTime - context.anchorLeadMs()))
                          * context.anchorSlices()
                          / Math.max(1, context.anchorLeadMs())));
      if (slice <= pin.slice && time < pin.targetTime) continue;
      pin.slice = slice;
      pin.lastAttempt = time;
      long target =
          PriceConversion.blend(
              pin.startPrice,
              pin.target,
              (double) slice / context.anchorSlices(),
              instrument.tickSize());
      var depth = context.recorder().depth(index);
      if (depth == null) continue;
      long askQty = 0, bidQty = 0;
      for (var level : depth.asks())
        if (level.price() <= target) askQty = Math.addExact(askQty, level.quantity());
      for (var level : depth.bids())
        if (level.price() >= target) bidQty = Math.addExact(bidQty, level.quantity());
      context
          .publisher()
          .control(
              ControlCommandCodec.WIDEN_BAND,
              index,
              time,
              Math.min(
                  target,
                  PriceConversion.percent(
                      context.replay().reference(index, time),
                      -instrument.bandPercent(),
                      instrument.tickSize())),
              Math.max(
                  target,
                  PriceConversion.percent(
                      context.replay().reference(index, time),
                      instrument.bandPercent(),
                      instrument.tickSize())),
              context.replay().reference(index, time));
      long lot = instrument.lotSize();
      if (askQty > 0 || bidQty > 0) {
        if (askQty > 0)
          context
              .publisher()
              .order(true, -1, index, '1', '3', ((askQty + lot - 1) / lot) * lot, target, time);
        if (bidQty > 0)
          context
              .publisher()
              .order(true, -2, index, '2', '3', ((bidQty + lot - 1) / lot) * lot, target, time);
        continue;
      }
      // No crossed levels remain in the latest whole-depth snapshot. The two ordinary orders still
      // traverse matching.
      pin.pendingSell = context.publisher().order(true, -2, index, '2', '0', lot, target, time);
      pin.pendingBuy = context.publisher().order(true, -1, index, '1', '3', lot, target, time);
      pin.hasPair = true;
    }
  }

  /**
   * Retry the final pin against fresh feedback without advancing past the run window.
   *
   * @param context run dependencies
   * @param time final epoch ms
   * @return all pins have completed
   */
  @Override
  public boolean finishWindow(TraderContext context, long time) {
    onTick(context, time);
    return pinsByInstrument.isEmpty();
  }

  /**
   * Retire a checkpoint so the next tick cannot repeat it.
   *
   * @param index instrument
   * @param pin completed attempt
   */
  private void finish(int index, Pin pin) {
    completedByInstrument.put(index, pin.targetTime);
    pinsByInstrument.remove(index);
  }
}
