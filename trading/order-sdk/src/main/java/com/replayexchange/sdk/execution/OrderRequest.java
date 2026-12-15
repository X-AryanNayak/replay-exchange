package com.replayexchange.sdk.execution;

import com.replayexchange.sdk.order.LifetimeAxis;
import com.replayexchange.sdk.order.MessageAxis;
import com.replayexchange.sdk.order.PriceAxis;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Immutable composition result. Session identity is separate from ClOrdID to prevent cross-session
 * collisions.
 */
public record OrderRequest(String session, String version, Map<Integer, String> tags) {
  public OrderRequest {
    Objects.requireNonNull(session);
    if (session.isBlank()) throw new IllegalArgumentException("Session required");
    if (!Set.of("FIX.4.2", "FIX.4.4").contains(version))
      throw new IllegalArgumentException("Unsupported FIX version");
    tags = Map.copyOf(tags);
    if (!tags.containsKey(11) || tags.get(11).isBlank())
      throw new IllegalArgumentException("ClOrdID required");
  }

  /**
   * Compose the three axes and shared identity. Unsupported combinations are intentionally sent to
   * the exchange so negative scenarios can assert its reject codes; local checks only prevent
   * missing inputs.
   *
   * @param quantity new total quantity for D/G; retained for FIX 4.2 cancel messages
   * @param transactTime injected simulation/transport time, making backtests reproducible
   * @return immutable application tags, excluding session-owned sequence/framing fields
   * @param session session supplied for this operation
   * @param version version supplied for this operation
   * @param clientId client id supplied for this operation
   * @param symbol symbol supplied for this operation
   * @param side side supplied for this operation
   * @param message message supplied for this operation
   * @param price price supplied for this operation
   * @param lifetime lifetime supplied for this operation
   */
  public static OrderRequest compose(
      String session,
      String version,
      String clientId,
      String symbol,
      char side,
      long quantity,
      Instant transactTime,
      MessageAxis message,
      PriceAxis price,
      LifetimeAxis lifetime) {
    if (quantity <= 0 || symbol == null || symbol.isBlank() || (side != '1' && side != '2'))
      throw new IllegalArgumentException("Positive quantity, symbol and buy/sell side required");
    var tags = new LinkedHashMap<Integer, String>();
    message.apply(tags);
    tags.put(11, clientId);
    tags.put(55, symbol);
    tags.put(54, String.valueOf(side));
    tags.put(
        60,
        DateTimeFormatter.ofPattern("yyyyMMdd-HH:mm:ss.SSS")
            .withZone(ZoneOffset.UTC)
            .format(transactTime));
    if (!tags.get(35).equals("H")) tags.put(38, Long.toString(quantity));
    if (Set.of("D", "G").contains(tags.get(35))) {
      tags.putAll(price.tags());
      tags.putAll(lifetime.tags());
      if (version.equals("FIX.4.2")) tags.put(21, "1");
    }
    return new OrderRequest(session, version, tags);
  }

  /**
   * Explicit extension/negative-test escape hatch, e.g. ExecInst, MinQty, derivative identity or
   * invalid quantity.
   *
   * @param additions additions supplied for this operation
   * @return with tags result
   */
  public OrderRequest withTags(Map<Integer, String> additions) {
    var amended = new LinkedHashMap<>(tags);
    for (var entry : additions.entrySet()) {
      if (Set.of(8, 9, 10, 34, 35, 49, 56, 52, 11).contains(entry.getKey()))
        throw new IllegalArgumentException(
            "Identity/framing tag cannot be overridden: " + entry.getKey());
      amended.put(entry.getKey(), entry.getValue());
    }
    return new OrderRequest(session, version, amended);
  }

  /**
   * Correlation identity within one FIX session.
   *
   * @return client id result
   */
  public String clientId() {
    return tags.get(11);
  }
}
