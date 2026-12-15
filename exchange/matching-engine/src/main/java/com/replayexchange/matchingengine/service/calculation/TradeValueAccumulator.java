package com.replayexchange.matchingengine.service.calculation;

/**
 * Mutable unsigned 128-bit price-times-quantity accumulator; no BigInteger allocations on fills.
 */
public final class TradeValueAccumulator {
  private long high, low;

  /** Reset before reusing a ledger entry. */
  public void clear() {
    high = 0;
    low = 0;
  }

  /**
   * Add a positive price/quantity product using two limbs.
   *
   * @param price integer paise
   * @param quantity units
   */
  public void add(long price, long quantity) {
    long productLow = price * quantity;
    long previous = low;
    low += productLow;
    high += Math.multiplyHigh(price, quantity) + (Long.compareUnsigned(low, previous) < 0 ? 1 : 0);
  }

  /**
   * Divide the accumulated notional exactly, truncating sub-paise averages.
   *
   * @param quantity positive total volume
   * @return integer paise average
   */
  public long average(long quantity) {
    if (quantity == 0) return 0;
    if (quantity < 0) throw new IllegalArgumentException("Negative volume");
    long remainder = 0, quotient = 0;
    for (int bit = 127; bit >= 0; bit--) {
      long digit = bit >= 64 ? (high >>> (bit - 64)) & 1 : (low >>> bit) & 1;
      remainder = (remainder << 1) | digit;
      if (Long.compareUnsigned(remainder, quantity) >= 0) {
        remainder -= quantity;
        if (bit >= 63) throw new ArithmeticException("Average exceeds signed price range");
        quotient |= 1L << bit;
      }
    }
    return quotient;
  }
}
