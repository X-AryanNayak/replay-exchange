package com.replayexchange.common.repository.sharedmemory;

import org.agrona.concurrent.UnsafeBuffer;

/**
 * Fixed-width instrument definitions, published before RUNNING; engine owns dynamic band/status
 * fields.
 */
public final class SharedInstrumentTable {
  private final UnsafeBuffer buffer;

  /**
   * Bind instruments.dat.
   *
   * @param buffer mapped table
   */
  public SharedInstrumentTable(UnsafeBuffer buffer) {
    this.buffer = buffer;
  }

  /**
   * Validate the slot and locate its fixed-width record.
   *
   * @param index slot
   * @return byte offset
   */
  private int offset(int index) {
    if (index < 0 || index >= 50) throw new IllegalArgumentException("TradingInstrument index");
    return 4096 + index * 256;
  }

  /**
   * Publish one instrument before the run starts.
   *
   * @param index table slot
   * @param symbol ASCII symbol
   * @param segment 0 cash,1 future,2 option
   * @param tickSize paise
   * @param lotSize units
   * @param refClose paise
   * @param lowerBand paise
   * @param upperBand paise
   * @param status 1 active,2 halted
   */
  public void writeInstrument(
      int index,
      String symbol,
      byte segment,
      long tickSize,
      long lotSize,
      long refClose,
      long lowerBand,
      long upperBand,
      byte status) {
    if (!symbol.matches("[A-Z0-9_&.-]{1,32}")
        || tickSize <= 0
        || lotSize <= 0
        || refClose <= 0
        || lowerBand <= 0
        || upperBand < lowerBand) throw new IllegalArgumentException("Invalid instrument");
    int base = offset(index);
    buffer.setMemory(base, 256, (byte) 0);
    buffer.putStringWithoutLengthAscii(base, symbol);
    buffer.putInt(base + 32, segment);
    buffer.putLong(base + 40, tickSize);
    buffer.putLong(base + 48, lotSize);
    buffer.putLong(base + 56, refClose);
    buffer.putLong(base + 64, lowerBand);
    buffer.putLong(base + 72, upperBand);
    buffer.putIntVolatile(base + 80, status);
  }

  /**
   * Publish table size after all rows.
   *
   * @param count populated rows
   */
  public void publishCount(int count) {
    if (count < 0 || count > 50) throw new IllegalArgumentException("TradingInstrument count");
    buffer.putIntVolatile(0, count);
  }

  /**
   * Read populated size.
   *
   * @return count
   */
  public int count() {
    return buffer.getIntVolatile(0);
  }

  /**
   * Read immutable symbol.
   *
   * @param index slot
   * @return ASCII symbol
   */
  public String symbol(int index) {
    return buffer.getStringWithoutLengthAscii(offset(index), 32).replace("\0", "");
  }

  /**
   * Read lower limit.
   *
   * @param index slot
   * @return paise
   */
  public long getLowerBand(int index) {
    return buffer.getLongVolatile(offset(index) + 64);
  }

  /**
   * Read upper limit.
   *
   * @param index slot
   * @return paise
   */
  public long getUpperBand(int index) {
    return buffer.getLongVolatile(offset(index) + 72);
  }

  /**
   * Read instrument status.
   *
   * @param index slot
   * @return status code
   */
  public byte getStatus(int index) {
    return (byte) buffer.getIntVolatile(offset(index) + 80);
  }

  /**
   * Read segment code.
   *
   * @param index slot
   * @return 0 cash, 1 future, 2 option
   */
  public int segment(int index) {
    return buffer.getInt(offset(index) + 32);
  }

  /**
   * Read minimum price increment.
   *
   * @param index slot
   * @return paise
   */
  public long tickSize(int index) {
    return buffer.getLong(offset(index) + 40);
  }

  /**
   * Read quantity multiple.
   *
   * @param index slot
   * @return units
   */
  public long lotSize(int index) {
    return buffer.getLong(offset(index) + 48);
  }

  /**
   * Read the engine's current reference close.
   *
   * @param index slot
   * @return paise
   */
  public long referenceClose(int index) {
    return buffer.getLongVolatile(offset(index) + 56);
  }

  /**
   * Read the derivative underlying.
   *
   * @param index slot
   * @return symbol
   */
  public String underlying(int index) {
    return buffer.getStringWithoutLengthAscii(offset(index) + 88, 32).replace("\0", "");
  }

  /**
   * Read contract expiry.
   *
   * @param index slot
   * @return YYYYMMDD or zero for cash
   */
  public int expiry(int index) {
    return buffer.getInt(offset(index) + 120);
  }

  /**
   * Read option strike.
   *
   * @param index slot
   * @return paise
   */
  public long strike(int index) {
    return buffer.getLong(offset(index) + 128);
  }

  /**
   * Read option direction.
   *
   * @param index slot
   * @return 0 put, 1 call, -1 absent
   */
  public int putCall(int index) {
    return buffer.getInt(offset(index) + 136);
  }

  /**
   * Publish dynamic state from the engine's sole writer after consuming a control command.
   *
   * @param index slot
   * @param reference paise
   * @param lower paise
   * @param upper paise
   * @param status active/halted
   */
  public void updateState(int index, long reference, long lower, long upper, byte status) {
    if (reference <= 0 || lower <= 0 || upper < lower)
      throw new IllegalArgumentException("Invalid price bands");
    int base = offset(index);
    buffer.putLongVolatile(base + 56, reference);
    buffer.putLongVolatile(base + 64, lower);
    buffer.putLongVolatile(base + 72, upper);
    buffer.putIntVolatile(base + 80, status);
  }

  /**
   * Write derivative identifiers before publication.
   *
   * @param index slot
   * @param underlying symbol
   * @param expiry yyyymmdd
   * @param strike paise
   * @param putCall 0 put,1 call,-1 absent
   */
  public void contract(int index, String underlying, int expiry, long strike, int putCall) {
    int base = offset(index);
    if (underlying.length() > 32) throw new IllegalArgumentException("Underlying too long");
    buffer.putStringWithoutLengthAscii(base + 88, underlying);
    buffer.putInt(base + 120, expiry);
    buffer.putLong(base + 128, strike);
    buffer.putInt(base + 136, putCall);
  }

  /**
   * Reserve the complete historical/event price envelope before START.
   *
   * @param index instrument
   * @param lower tick-aligned minimum
   * @param upper tick-aligned maximum
   */
  public void envelope(int index, long lower, long upper) {
    if (lower <= 0 || upper < lower) throw new IllegalArgumentException("Invalid envelope");
    buffer.putLong(offset(index) + 144, lower);
    buffer.putLong(offset(index) + 152, upper);
  }

  /**
   * Read the reserved lower price, defaulting to one tick for direct test fixtures.
   *
   * @param index instrument
   * @return paise
   */
  public long envelopeLower(int index) {
    long value = buffer.getLong(offset(index) + 144);
    return value == 0 ? tickSize(index) : value;
  }

  /**
   * Read the reserved upper price, with a conservative fixture fallback.
   *
   * @param index instrument
   * @return paise
   */
  public long envelopeUpper(int index) {
    long value = buffer.getLong(offset(index) + 152);
    return value == 0 ? referenceClose(index) * 4 / tickSize(index) * tickSize(index) : value;
  }
}
