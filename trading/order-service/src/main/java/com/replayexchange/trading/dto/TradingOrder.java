package com.replayexchange.trading.dto;

import java.math.BigDecimal;

/**
 * User inputs for shared message, price and lifetime blocks; session framing is never user
 * supplied.
 */
public record TradingOrder(
    String session,
    String symbol,
    String side,
    long quantity,
    String action,
    String originalId,
    String priceType,
    BigDecimal price,
    BigDecimal stopPrice,
    String lifetime,
    Long expiry) {}
