package com.replayexchange.systemcontrol.model;

import com.replayexchange.common.enums.Segment;

/** Editable instrument metadata. Monetary fields are paise; expiry uses YYYYMMDD. */
public record TradingInstrument(
    String symbol,
    Segment segment,
    String underlying,
    int expiry,
    long strike,
    Integer putCall,
    long lotSize,
    long tickSize,
    double bandPercent,
    Long prevClose,
    double circuitPercent,
    double rallyPercent) {
  /** Validate immutable exchange metadata before loading any run. */
  public TradingInstrument {
    if (symbol == null
        || !symbol.matches("[A-Z0-9_&.-]{1,32}")
        || segment == null
        || lotSize <= 0
        || tickSize <= 0
        || !Double.isFinite(bandPercent)
        || bandPercent <= 0
        || bandPercent >= 100
        || !Double.isFinite(circuitPercent)
        || circuitPercent <= 0
        || !Double.isFinite(rallyPercent)
        || rallyPercent <= 0
        || rallyPercent >= 100) throw new IllegalArgumentException("Invalid instrument metadata");
    if (prevClose != null && prevClose <= 0)
      throw new IllegalArgumentException("Previous close must be positive");
    underlying = underlying == null ? symbol : underlying;
    if (!underlying.matches("[A-Z0-9_&.-]{1,32}"))
      throw new IllegalArgumentException("Invalid underlying");
    if (segment != Segment.CASH) {
      java.time.LocalDate.parse(
          Integer.toString(expiry), java.time.format.DateTimeFormatter.BASIC_ISO_DATE);
    }
    if (segment == Segment.OPT && (strike <= 0 || putCall == null || putCall < 0 || putCall > 1))
      throw new IllegalArgumentException("Option strike and put/call required");
  }
}
