package com.replayexchange.trading.dto;

import java.util.Map;
import java.util.Set;

/**
 * Caller-defined order blocks and independently chosen expected outcome; no fill result is guessed.
 */
public record VerificationRequest(
    String session,
    Map<Integer, String> tags,
    Map<Integer, String> expectedTags,
    Set<Integer> absentTags,
    long quantity,
    long initialCumulative,
    boolean isFillOrKill,
    String expectedLocation) {}
