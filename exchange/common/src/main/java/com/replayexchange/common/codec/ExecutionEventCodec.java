package com.replayexchange.common.codec;

import java.nio.ByteOrder;
import org.agrona.DirectBuffer;
import org.agrona.MutableDirectBuffer;

/**
 * Version-one ExecutionEventCodec layout. Encode into caller-owned storage; all offsets are
 * relative to the record.
 */
public final class ExecutionEventCodec {
  public static final int LENGTH = 128;
  public static final int ORDER = 1,
      TRADE = 2,
      WARNING = 3,
      CONTROL_ACK = 4,
      HEARTBEAT = 5,
      RESET = 6,
      CANCEL_REJECT = 7;
  private static final ByteOrder WIRE_ORDER = ByteOrder.LITTLE_ENDIAN;

  /** Prevents instances of this shared utility; callers use its named operations directly. */
  private ExecutionEventCodec() {}

  /**
   * Encode all fields after clearing padding. Returns the fixed record length.
   *
   * @param buffer caller-owned target
   * @param offset record start
   * @param eventType canonical eventType value
   * @param sessionId canonical sessionId value
   * @param instrumentIdx canonical instrumentIdx value
   * @param execType canonical execType value
   * @param ordStatus canonical ordStatus value
   * @param rejectCode canonical rejectCode value
   * @param orderId canonical orderId value
   * @param clOrdIdHash canonical clOrdIdHash value
   * @param origClOrdIdHash canonical origClOrdIdHash value
   * @param execId canonical execId value
   * @param lastQty canonical lastQty value
   * @param lastPx canonical lastPx value
   * @param cumQty canonical cumQty value
   * @param leavesQty canonical leavesQty value
   * @param avgPx canonical avgPx value
   * @param simTimeMs canonical simTimeMs value
   * @param sequence canonical sequence value
   * @param tradeId canonical tradeId value
   * @return encoded bytes
   */
  public static int encode(
      MutableDirectBuffer buffer,
      int offset,
      int eventType,
      int sessionId,
      int instrumentIdx,
      int execType,
      int ordStatus,
      int rejectCode,
      long orderId,
      long clOrdIdHash,
      long origClOrdIdHash,
      long execId,
      long lastQty,
      long lastPx,
      long cumQty,
      long leavesQty,
      long avgPx,
      long simTimeMs,
      long sequence,
      long tradeId) {
    buffer.setMemory(offset, LENGTH, (byte) 0);
    buffer.putInt(offset + 0, eventType, WIRE_ORDER);
    buffer.putInt(offset + 4, sessionId, WIRE_ORDER);
    buffer.putInt(offset + 8, instrumentIdx, WIRE_ORDER);
    buffer.putInt(offset + 12, execType, WIRE_ORDER);
    buffer.putInt(offset + 16, ordStatus, WIRE_ORDER);
    buffer.putInt(offset + 20, rejectCode, WIRE_ORDER);
    buffer.putLong(offset + 24, orderId, WIRE_ORDER);
    buffer.putLong(offset + 32, clOrdIdHash, WIRE_ORDER);
    buffer.putLong(offset + 40, origClOrdIdHash, WIRE_ORDER);
    buffer.putLong(offset + 48, execId, WIRE_ORDER);
    buffer.putLong(offset + 56, lastQty, WIRE_ORDER);
    buffer.putLong(offset + 64, lastPx, WIRE_ORDER);
    buffer.putLong(offset + 72, cumQty, WIRE_ORDER);
    buffer.putLong(offset + 80, leavesQty, WIRE_ORDER);
    buffer.putLong(offset + 88, avgPx, WIRE_ORDER);
    buffer.putLong(offset + 96, simTimeMs, WIRE_ORDER);
    buffer.putLong(offset + 104, sequence, WIRE_ORDER);
    buffer.putLong(offset + 112, tradeId, WIRE_ORDER);
    return LENGTH;
  }

  /**
   * Decode eventType.
   *
   * @param buffer source
   * @param offset record start
   * @return field value
   */
  public static int eventType(DirectBuffer buffer, int offset) {
    return buffer.getInt(offset + 0, WIRE_ORDER);
  }

  /**
   * Decode sessionId.
   *
   * @param buffer source
   * @param offset record start
   * @return field value
   */
  public static int sessionId(DirectBuffer buffer, int offset) {
    return buffer.getInt(offset + 4, WIRE_ORDER);
  }

  /**
   * Decode instrumentIdx.
   *
   * @param buffer source
   * @param offset record start
   * @return field value
   */
  public static int instrumentIdx(DirectBuffer buffer, int offset) {
    return buffer.getInt(offset + 8, WIRE_ORDER);
  }

  /**
   * Decode execType.
   *
   * @param buffer source
   * @param offset record start
   * @return field value
   */
  public static int execType(DirectBuffer buffer, int offset) {
    return buffer.getInt(offset + 12, WIRE_ORDER);
  }

  /**
   * Decode ordStatus.
   *
   * @param buffer source
   * @param offset record start
   * @return field value
   */
  public static int ordStatus(DirectBuffer buffer, int offset) {
    return buffer.getInt(offset + 16, WIRE_ORDER);
  }

  /**
   * Decode rejectCode.
   *
   * @param buffer source
   * @param offset record start
   * @return field value
   */
  public static int rejectCode(DirectBuffer buffer, int offset) {
    return buffer.getInt(offset + 20, WIRE_ORDER);
  }

  /**
   * Decode orderId.
   *
   * @param buffer source
   * @param offset record start
   * @return field value
   */
  public static long orderId(DirectBuffer buffer, int offset) {
    return buffer.getLong(offset + 24, WIRE_ORDER);
  }

  /**
   * Decode clOrdIdHash.
   *
   * @param buffer source
   * @param offset record start
   * @return field value
   */
  public static long clOrdIdHash(DirectBuffer buffer, int offset) {
    return buffer.getLong(offset + 32, WIRE_ORDER);
  }

  /**
   * Decode origClOrdIdHash.
   *
   * @param buffer source
   * @param offset record start
   * @return field value
   */
  public static long origClOrdIdHash(DirectBuffer buffer, int offset) {
    return buffer.getLong(offset + 40, WIRE_ORDER);
  }

  /**
   * Decode execId.
   *
   * @param buffer source
   * @param offset record start
   * @return field value
   */
  public static long execId(DirectBuffer buffer, int offset) {
    return buffer.getLong(offset + 48, WIRE_ORDER);
  }

  /**
   * Decode lastQty.
   *
   * @param buffer source
   * @param offset record start
   * @return field value
   */
  public static long lastQty(DirectBuffer buffer, int offset) {
    return buffer.getLong(offset + 56, WIRE_ORDER);
  }

  /**
   * Decode lastPx.
   *
   * @param buffer source
   * @param offset record start
   * @return field value
   */
  public static long lastPx(DirectBuffer buffer, int offset) {
    return buffer.getLong(offset + 64, WIRE_ORDER);
  }

  /**
   * Decode cumQty.
   *
   * @param buffer source
   * @param offset record start
   * @return field value
   */
  public static long cumQty(DirectBuffer buffer, int offset) {
    return buffer.getLong(offset + 72, WIRE_ORDER);
  }

  /**
   * Decode leavesQty.
   *
   * @param buffer source
   * @param offset record start
   * @return field value
   */
  public static long leavesQty(DirectBuffer buffer, int offset) {
    return buffer.getLong(offset + 80, WIRE_ORDER);
  }

  /**
   * Decode avgPx.
   *
   * @param buffer source
   * @param offset record start
   * @return field value
   */
  public static long avgPx(DirectBuffer buffer, int offset) {
    return buffer.getLong(offset + 88, WIRE_ORDER);
  }

  /**
   * Decode simTimeMs.
   *
   * @param buffer source
   * @param offset record start
   * @return field value
   */
  public static long simTimeMs(DirectBuffer buffer, int offset) {
    return buffer.getLong(offset + 96, WIRE_ORDER);
  }

  /**
   * Decode sequence.
   *
   * @param buffer source
   * @param offset record start
   * @return field value
   */
  public static long sequence(DirectBuffer buffer, int offset) {
    return buffer.getLong(offset + 104, WIRE_ORDER);
  }

  /**
   * Decode tradeId.
   *
   * @param buffer source
   * @param offset record start
   * @return field value
   */
  public static long tradeId(DirectBuffer buffer, int offset) {
    return buffer.getLong(offset + 112, WIRE_ORDER);
  }
}
