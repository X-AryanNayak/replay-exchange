package com.replayexchange.matchingengine.service.workflow;

import com.replayexchange.common.codec.OrderCommandCodec;
import com.replayexchange.matchingengine.model.OrderBook;
import com.replayexchange.matchingengine.model.OrderRecord;
import com.replayexchange.matchingengine.service.OrderMatchingService;
import org.agrona.DirectBuffer;

/**
 * One reusable command context per engine thread; extensions operate on the public lifecycle
 * operations.
 */
public final class OrderProcessingContext {
  public OrderMatchingService engine;
  public OrderBook book;
  public OrderRecord order, target;
  public int commandType, sessionId, instrument, side, ordType, tif, version, rejectCode;
  public long clOrdId,
      origClOrdId,
      quantity,
      price,
      stopPrice,
      maxFloor,
      flags,
      timestamp,
      minQty,
      expiry,
      accountId,
      pegOffset,
      presenceMask;
  public boolean isDone, isMarket, isMarketToLimit, isDeferred, isReserved, hasKeptPriority;
  public boolean shouldSkipMatching;

  /**
   * Decode one command and clear all transient decisions.
   *
   * @param buffer IPC bytes
   * @param offset record start
   * @param engine owning matching core
   */
  public void decode(DirectBuffer buffer, int offset, OrderMatchingService engine) {
    this.engine = engine;
    book = null;
    order = target = null;
    rejectCode = 0;
    isDone =
        isMarket =
            isMarketToLimit =
                isDeferred = isReserved = hasKeptPriority = shouldSkipMatching = false;
    commandType = OrderCommandCodec.commandType(buffer, offset);
    sessionId = OrderCommandCodec.sessionId(buffer, offset);
    instrument = OrderCommandCodec.instrumentIdx(buffer, offset);
    side = OrderCommandCodec.side(buffer, offset);
    ordType = OrderCommandCodec.ordType(buffer, offset);
    tif = OrderCommandCodec.tif(buffer, offset);
    clOrdId = OrderCommandCodec.clOrdIdHash(buffer, offset);
    origClOrdId = OrderCommandCodec.origClOrdIdHash(buffer, offset);
    quantity = OrderCommandCodec.qty(buffer, offset);
    price = OrderCommandCodec.price(buffer, offset);
    stopPrice = OrderCommandCodec.stopPx(buffer, offset);
    maxFloor = OrderCommandCodec.maxFloor(buffer, offset);
    flags = OrderCommandCodec.execInstBitmask(buffer, offset);
    timestamp = OrderCommandCodec.timestampMs(buffer, offset);
    minQty = OrderCommandCodec.minQty(buffer, offset);
    expiry = OrderCommandCodec.expireTimeMs(buffer, offset);
    accountId = OrderCommandCodec.accountId(buffer, offset);
    pegOffset = OrderCommandCodec.pegOffset(buffer, offset);
    presenceMask = OrderCommandCodec.presenceMask(buffer, offset);
  }

  /**
   * Resolve optional field presence, including pre-version-one system callers.
   *
   * @param field presence bit
   * @return field supplied
   */
  public boolean has(long field) {
    return (presenceMask & field) != 0
        || switch ((int) field) {
          case 1 -> price != 0;
          case 2 -> stopPrice != 0;
          case 4 -> maxFloor != 0;
          case 8 -> minQty != 0;
          case 16 -> expiry != 0;
          case 32 -> pegOffset != 0;
          default -> false;
        };
  }
}
