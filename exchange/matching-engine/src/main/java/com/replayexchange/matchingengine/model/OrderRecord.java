package com.replayexchange.matchingengine.model;

import com.replayexchange.matchingengine.service.calculation.TradeValueAccumulator;

/** Preallocated per-run ledger record retained after its active-book slot is released. */
public final class OrderRecord {
  /** Stable positive identity within this run; separate from the recyclable active slot. */
  public long orderId;

  /** Latest accepted client-ID correlation key. */
  public long clOrdId;

  /** Previous accepted key for solicited chain reports. */
  public long origClOrdId;

  /** Accepted total units, including already executed units. */
  public long quantity;

  /** Explicit limit or peg cap/floor in paise; zero when absent. */
  public long price;

  /** Parked trigger threshold in paise. */
  public long stopPrice;

  /** Maximum visible iceberg slice; zero means fully displayed. */
  public long maxFloor;

  /** Aggregate minimum executable entry quantity; zero means unrestricted. */
  public long minQty;

  /** Absolute simulated GTD expiry in epoch milliseconds. */
  public long expiry;

  /** Canonical ExecInst bitmask. */
  public long flags;

  /** Configured positive account hash or negative system identity. */
  public long accountId;

  /** Total actually executed units; STP decrements do not increase this. */
  public long cumQty;

  /** Remaining executable units; zero for terminal orders. */
  public long leavesQty;

  /** TradeValueAccumulator divided by cumulative units, truncated to integer paise. */
  public long averagePrice;

  /** Signed peg offset or trailing distance in paise. */
  public long pegOffset;

  /** Optional field presence independent of zero-valued payloads. */
  public long presenceMask;

  /** Monotonic queue priority; replenishments and repricing assign a new value. */
  public long priority;

  /** Most favorable reference observed by a trailing-stop peg. */
  public long trailingReference;

  /** Owner session; negative IDs are trusted system traders. */
  public int sessionId;

  /** Shared instrument-table index. */
  public int instrument;

  /** Canonical ASCII buy or sell code. */
  public int side;

  /** Original ASCII order type, retained after triggering. */
  public int ordType;

  /** ASCII time-in-force selecting the compiled policy. */
  public int tif;

  /** Canonical ASCII order state for the next report. */
  public int status;

  /** Whether this stop has entered ordinary matching. */
  public boolean isTriggered;

  /** Active pooled slot, or null after termination. */
  public BookOrderPosition slot;

  /** Exact cumulative execution notional; retained with terminal history. */
  public final TradeValueAccumulator notional = new TradeValueAccumulator();

  /** Reset every field before a coordinated run reset reuses this ledger entry. */
  public void clear() {
    orderId =
        clOrdId =
            origClOrdId =
                quantity = price = stopPrice = maxFloor = minQty = expiry = flags = accountId = 0;
    cumQty = leavesQty = averagePrice = pegOffset = presenceMask = priority = trailingReference = 0;
    sessionId = instrument = side = ordType = tif = status = 0;
    isTriggered = false;
    slot = null;
    notional.clear();
  }
}
