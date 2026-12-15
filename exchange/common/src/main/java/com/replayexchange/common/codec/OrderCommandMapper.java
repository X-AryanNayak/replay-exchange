package com.replayexchange.common.codec;

import java.math.BigDecimal;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import org.agrona.MutableDirectBuffer;

/** Converts order fields to the shared command format; prices remain exact integer paise. */
public final class OrderCommandMapper {
  /** Prevents instances of this shared utility; callers use its named operations directly. */
  private OrderCommandMapper() {}

  /**
   * Encode application fields for the engine, preserving optional-tag presence.
   *
   * @param tags FIX application fields; framing and session sequence belong to QuickFIX/J
   * @param session configured session number
   * @param instrument published instrument index, or -1 for an unknown symbol
   * @param clientId collision-checked client identity
   * @param originalId earlier client identity for cancel/replace
   * @param time current simulated time in milliseconds
   * @param buffer caller-owned command storage
   */
  public static void encode(
      Map<Integer, String> tags,
      int session,
      int instrument,
      long clientId,
      long originalId,
      long time,
      MutableDirectBuffer buffer) {
    long flags = 0;
    for (char flag : tags.getOrDefault(18, "").replace(" ", "").toCharArray())
      flags |= ExecutionInstructions.bit(flag);
    long presence = 0;
    int[] optional = {44, 99, 111, 110, 126, 211};
    long[] bits = {
      OptionalOrderFields.PRICE,
      OptionalOrderFields.STOP,
      OptionalOrderFields.MAX_FLOOR,
      OptionalOrderFields.MIN_QTY,
      OptionalOrderFields.EXPIRY,
      OptionalOrderFields.PEG_OFFSET
    };
    for (int index = 0; index < optional.length; index++)
      if (tags.containsKey(optional[index])) presence |= bits[index];
    long expiry =
        tags.containsKey(126)
            ? LocalDateTime.parse(
                    tags.get(126), DateTimeFormatter.ofPattern("yyyyMMdd-HH:mm:ss[.SSS]"))
                .toInstant(ZoneOffset.UTC)
                .toEpochMilli()
            : 0;
    if (tags.containsKey(432) && !tags.containsKey(126)) {
      expiry =
          LocalDate.parse(tags.get(432), DateTimeFormatter.BASIC_ISO_DATE)
              .atTime(15, 30)
              .atZone(ZoneId.of("Asia/Kolkata"))
              .toInstant()
              .toEpochMilli();
      presence |= OptionalOrderFields.EXPIRY;
    }
    int kind =
        switch (tags.get(35)) {
          case "D" -> 1;
          case "F" -> 2;
          case "G" -> 3;
          case "H" -> 4;
          default -> throw new IllegalArgumentException("Unsupported order message");
        };
    OrderCommandCodec.encode(
        buffer,
        0,
        kind,
        session,
        instrument,
        tags.get(54).charAt(0),
        tags.getOrDefault(40, "1").charAt(0),
        tags.getOrDefault(59, "0").charAt(0),
        clientId,
        originalId,
        integer(tags.getOrDefault(38, "0")),
        paise(tags.get(44)),
        paise(tags.get(99)),
        integer(tags.getOrDefault(111, "0")),
        flags,
        time,
        integer(tags.getOrDefault(110, "0")),
        expiry,
        ExecutionInstructions.accountId(tags.getOrDefault(1, "")),
        paise(tags.get(211)),
        presence);
  }

  /**
   * Fractional/out-of-range exchange quantities become zero so engine risk validation rejects them.
   *
   * @param value value supplied for this operation
   * @return integer result
   */
  private static long integer(String value) {
    try {
      return new BigDecimal(value).longValueExact();
    } catch (ArithmeticException failure) {
      return 0;
    }
  }

  /**
   * Reject sub-paise prices through the engine's price gate instead of rounding a requested price.
   *
   * @param value value supplied for this operation
   * @return paise result
   */
  private static long paise(String value) {
    if (value == null) return 0;
    try {
      return new BigDecimal(value).movePointRight(2).longValueExact();
    } catch (ArithmeticException failure) {
      return 0;
    }
  }
}
