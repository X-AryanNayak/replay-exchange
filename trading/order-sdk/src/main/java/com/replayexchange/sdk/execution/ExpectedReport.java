package com.replayexchange.sdk.execution;

import java.math.BigDecimal;
import java.util.*;

/**
 * An expected execution-report tag map, with explicit forbidden tags for presence-sensitive checks.
 */
public record ExpectedReport(Map<Integer, String> requiredTags, Set<Integer> absentTags) {
  private static final Set<Integer> NUMERIC_TAGS = Set.of(6, 14, 32, 31, 38, 44, 99, 151);

  public ExpectedReport {
    requiredTags = Map.copyOf(requiredTags);
    absentTags = Set.copyOf(absentTags);
  }

  /**
   * Checks exact text/enums and decimal-equivalent quantities/prices; missing tags fail.
   *
   * @param actual actual supplied for this operation
   * @return every disagreement, or an empty list when the supplied evidence agrees
   */
  public List<String> differences(Map<Integer, String> actual) {
    var failures = new ArrayList<String>();
    requiredTags.forEach(
        (tag, expected) -> {
          String received = actual.get(tag);
          boolean isEqual = Objects.equals(expected, received);
          if (received != null && NUMERIC_TAGS.contains(tag)) {
            try {
              isEqual = new BigDecimal(expected).compareTo(new BigDecimal(received)) == 0;
            } catch (NumberFormatException ignored) {
              isEqual = false;
            }
          }
          if (!isEqual)
            failures.add("Tag " + tag + ": expected " + expected + ", received " + received);
        });
    for (int tag : absentTags)
      if (actual.containsKey(tag)) failures.add("Tag " + tag + " must be absent");
    return List.copyOf(failures);
  }
}
