package com.replayexchange.verification.service.evaluation;

import com.fasterxml.jackson.databind.JsonNode;
import java.math.BigDecimal;
import java.util.*;

/** Independently reconcile a captured command outcome with its actual execution report. */
public final class ExchangeStateEvaluator {
  /**
   * Check retained command evidence, queue invariants, expected location and report accounting. A
   * fresh rejection must have no admitted record; duplicate rejection must preserve its prior
   * record.
   *
   * @param evidence owner-thread inspection response for the exact session and client identity
   * @param report actual FIX application fields which satisfied the caller's expected tag map
   * @param location expected outcome: ACTIVE, TERMINAL, REJECTED or UNCHANGED
   * @return all differences; an empty list is success only when the separate report evaluator
   *     passed
   */
  public List<String> differences(JsonNode evidence, Map<Integer, String> report, String location) {
    var errors = new ArrayList<String>();
    var receipt = evidence.path("receipt");
    if (receipt.isMissingNode() || receipt.isEmpty())
      return List.of("No retained engine receipt for this command");
    if (!receipt.path("generation").equals(evidence.path("generation")))
      errors.add("Evidence belongs to an earlier exchange run");
    evidence.path("invariantErrors").forEach(error -> errors.add(error.asText()));
    receipt.path("invariantErrors").forEach(error -> errors.add(error.asText()));
    var after = receipt.path("after");
    var before = receipt.path("before");
    boolean isActive = after.path("isActive").asBoolean();
    boolean isQueued =
        after.path("isInOrderBook").asBoolean() || after.path("isInStopQueue").asBoolean();
    switch (location) {
      case "ACTIVE" -> {
        if (!isActive || !isQueued)
          errors.add("Expected an active order in a book or trigger queue");
      }
      case "TERMINAL" -> {
        if (!after.path("hasOrderRecord").asBoolean())
          errors.add("Completed order has no retained accounting record");
        if (!Set.of("2", "4", "C").contains(report.getOrDefault(39, "")))
          errors.add("Expected a filled, cancelled or expired report");
        if (isActive || isQueued) errors.add("Completed order remains active or queued");
      }
      case "REJECTED" -> {
        if (!"8".equals(report.get(150)) || !"8".equals(report.get(39)))
          errors.add("New-order rejection needs an execution report with rejected type and status");
        if (before.path("hasOrderRecord").asBoolean()) {
          if (!before.equals(after)) errors.add("Duplicate rejection changed the existing order");
        } else if (after.path("hasOrderRecord").asBoolean() || isActive || isQueued)
          errors.add("Rejected new order was admitted to exchange storage");
      }
      case "UNCHANGED" -> {
        if ("9".equals(report.get(35))) {
          if (!receipt.path("originalBefore").equals(receipt.path("originalAfter")))
            errors.add("Rejected cancel/replace changed the original order");
          if (after.path("hasOrderRecord").asBoolean() && !before.equals(after))
            errors.add("Rejected command changed an existing order");
        } else if (!before.equals(after)) errors.add("Read-only command changed order state");
      }
      default -> errors.add("Unknown expected exchange location");
    }
    // Rejected commands describe the attempt, not the accounting of an existing duplicate identity.
    if (after.path("hasOrderRecord").asBoolean()
        && !location.equals("REJECTED")
        && !"9".equals(report.get(35))) {
      compare(errors, report, 14, after, "cumQty", 1);
      compare(errors, report, 151, after, "leavesQty", 1);
      compare(errors, report, 6, after, "avgPxPaise", 100);
      if (!Objects.equals(report.get(37), after.path("orderId").asText()))
        errors.add("Report order identity disagrees with the engine");
    }
    return List.copyOf(errors);
  }

  /**
   * Compare decimal wire values with integer exchange accounting without floating-point rounding.
   *
   * @param errors errors supplied for this operation
   * @param report report supplied for this operation
   * @param tag tag supplied for this operation
   * @param state state supplied for this operation
   * @param field field supplied for this operation
   * @param divisor divisor supplied for this operation
   */
  private void compare(
      List<String> errors,
      Map<Integer, String> report,
      int tag,
      JsonNode state,
      String field,
      int divisor) {
    try {
      if (new BigDecimal(report.get(tag))
              .compareTo(state.path(field).decimalValue().divide(BigDecimal.valueOf(divisor)))
          != 0) errors.add("Report tag " + tag + " disagrees with engine " + field);
    } catch (RuntimeException failure) {
      errors.add("Missing or invalid accounting tag " + tag);
    }
  }
}
