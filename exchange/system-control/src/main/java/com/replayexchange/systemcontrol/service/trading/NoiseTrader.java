package com.replayexchange.systemcontrol.service.trading;

import com.replayexchange.systemcontrol.service.PriceConversion;
import java.util.*;
import org.springframework.stereotype.Component;

/** Seeded Poisson arrivals with mean-reverting shocks and bounded passive-order ownership. */
@Component
public class NoiseTrader implements SystemTrader {
  private final Map<Integer, List<Long>> ordersByInstrument = new HashMap<>();
  private final Map<Integer, Double> shockByInstrument = new HashMap<>();

  /**
   * Run after liquidity.
   *
   * @return priority
   */
  public int priority() {
    return 30;
  }

  /**
   * Reset stochastic state.
   *
   * @param context new run
   */
  public void reset(TraderContext context) {
    ordersByInstrument.clear();
    shockByInstrument.clear();
  }

  /**
   * Generate one tick's arrivals and cancellations.
   *
   * @param context run context
   * @param time epoch
   */
  public void onTick(TraderContext context, long time) {
    for (int index = 0; index < context.replay().instruments().size(); index++) {
      var parameters = context.parameters().get(index);
      var instrument = context.replay().instruments().get(index).instrument();
      var orders = ordersByInstrument.computeIfAbsent(index, ignored -> new ArrayList<>());
      var iterator = orders.iterator();
      while (iterator.hasNext()) {
        long id = iterator.next();
        if (context.recorder().leaves(id) == 0) {
          iterator.remove();
          continue;
        }
        if (context.random().nextDouble() < 1 - Math.exp(-parameters.cancelRate() / 600)) {
          context.publisher().cancel(false, -4, index, id, time);
          iterator.remove();
        }
      }
      double shock = shockByInstrument.getOrDefault(index, 0.0);
      shock +=
          -parameters.kappa() * shock / 600
              + parameters.sigma() * Math.sqrt(1.0 / 600) * context.random().nextGaussian();
      shockByInstrument.put(index, shock);
      // Exponential inter-arrivals within the tick implement a Poisson count, including multiple
      // arrivals.
      double arrival = 0;
      while (parameters.arrivalRate() > 0
          && (arrival +=
                  -Math.log1p(-context.random().nextDouble()) * 60000 / parameters.arrivalRate())
              < 100) {
        int side = context.random().nextBoolean() ? '1' : '2';
        boolean isMarketable = context.random().nextDouble() < parameters.marketableProbability();
        if (!isMarketable && orders.size() >= 500) continue;
        long fair =
            PriceConversion.percent(
                context.fairValue(index, time), shock / 100, instrument.tickSize());
        long price =
            Math.max(
                instrument.tickSize(),
                fair + (side == '1' ? 1 : -1) * (isMarketable ? 10 : -1) * instrument.tickSize());
        long id =
            context
                .publisher()
                .order(
                    false,
                    -4,
                    index,
                    side,
                    isMarketable ? '3' : '0',
                    context.quantity(index),
                    price,
                    time);
        if (!isMarketable) orders.add(id);
      }
    }
  }
}
