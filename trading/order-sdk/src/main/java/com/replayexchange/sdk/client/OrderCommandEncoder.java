package com.replayexchange.sdk.client;

import com.replayexchange.common.codec.OrderCommandMapper;
import com.replayexchange.sdk.execution.OrderRequest;
import org.agrona.MutableDirectBuffer;

/** Encodes a composed request using the same conversion as real FIX order entry. */
public final class OrderCommandEncoder {
  /** Prevents instances of this shared utility; callers use its named operations directly. */
  private OrderCommandEncoder() {}

  /**
   * Fill the caller's command buffer; deterministic scenarios may supply numeric identities
   * directly.
   *
   * @param request request supplied for this operation
   * @param buffer buffer supplied for this operation
   * @param session session supplied for this operation
   * @param instrument instrument supplied for this operation
   * @param clientId client id supplied for this operation
   * @param originalId original id supplied for this operation
   * @param time time supplied for this operation
   */
  public static void encode(
      OrderRequest request,
      MutableDirectBuffer buffer,
      int session,
      int instrument,
      long clientId,
      long originalId,
      long time) {
    var tags = new java.util.HashMap<>(request.tags());
    tags.putIfAbsent(1, "ACC" + session);
    OrderCommandMapper.encode(tags, session, instrument, clientId, originalId, time, buffer);
  }
}
