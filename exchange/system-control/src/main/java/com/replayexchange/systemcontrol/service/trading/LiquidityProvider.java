package com.replayexchange.systemcontrol.service.trading;

import java.util.*;
import org.springframework.stereotype.Component;

/**
 * Seeds and refreshes bounded passive ladders; previous quotes are canceled before replacements.
 */
@Component
public class LiquidityProvider implements SystemTrader {
  private final Map<Integer, List<Long>> quotesByInstrument = new HashMap<>();
  private final Map<Integer, Long> centersByInstrument = new HashMap<>();

  /**
   * Run after anchors.
   *
   * @return priority
   */
  public int priority() {
    return 20;
  }

  /**
   * Clear prior quote identities.
   *
   * @param context new run
   */
  public void reset(TraderContext context) {
    quotesByInstrument.clear();
    centersByInstrument.clear();
  }

  /**
   * Keep each side populated around the path, refreshing at most once per simulated second.
   *
   * @param context dependencies
   * @param time epoch ms
   */
  public void onTick(TraderContext context, long time) {
    if ((time - context.replay().start()) % 1000 != 0) return;
    for (int index = 0; index < context.replay().instruments().size(); index++) {
      var instrument = context.replay().instruments().get(index).instrument();
      var parameters = context.parameters().get(index);
      long fair = context.fairValue(index, time);
      var oldQuotes = quotesByInstrument.getOrDefault(index, List.of());
      boolean hasDepleted = oldQuotes.stream().anyMatch(id -> context.recorder().leaves(id) == 0);
      if (centersByInstrument.getOrDefault(index, 0L) == fair && !hasDepleted) continue;
      for (long id : oldQuotes)
        if (context.recorder().leaves(id) != 0)
          context.publisher().cancel(false, -3, index, id, time);
      List<Long> quotes = new ArrayList<>();
      for (int level = 1; level <= parameters.levels(); level++)
        for (int side : new int[] {'1', '2'}) {
          long price =
              fair
                  + (side == '1' ? -1 : 1)
                      * level
                      * parameters.spacingTicks()
                      * instrument.tickSize();
          if (price <= 0) continue;
          quotes.add(
              context
                  .publisher()
                  .order(false, -3, index, side, '0', context.quantity(index), price, time));
        }
      quotesByInstrument.put(index, quotes);
      centersByInstrument.put(index, fair);
    }
  }
}
