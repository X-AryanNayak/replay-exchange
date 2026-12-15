package com.replayexchange.sdk.execution;

import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.CompletableFuture;

/**
 * Validates every report in a request lifecycle and completes only on the expected
 * checkpoint/terminal state.
 */
public final class OrderEvaluator {
  private final OrderRequest request;
  private final OrderExpectation expectation;
  private final CompletableFuture<Map<Integer, String>> result = new CompletableFuture<>();
  private final Map<String, Map<Integer, String>> reportsByExecutionId = new HashMap<>();
  private long cumulative;

  /**
   * Creates an isolated evaluator before an order can be submitted.
   *
   * @param request request supplied for this operation
   * @param expectation expectation supplied for this operation
   */
  public OrderEvaluator(OrderRequest request, OrderExpectation expectation) {
    this.request = request;
    this.expectation = expectation;
    this.cumulative = expectation.initialCumulative();
  }

  /**
   * Result remains pending through acknowledgements/partial fills and fails on invariant
   * violations.
   *
   * @return result result
   */
  public CompletableFuture<Map<Integer, String>> result() {
    return result;
  }

  /**
   * Process one correlated report. Replay of the same ExecID is idempotent; conflicting replay
   * fails. Missing fields, quantity regression, invalid leaves and FOK partial trades fail
   * immediately.
   *
   * @param report report supplied for this operation
   */
  public synchronized void receive(Map<Integer, String> report) {
    if (result.isDone()) return;
    try {
      if (!request.clientId().equals(report.get(11)))
        throw new IllegalArgumentException("ClOrdID does not match request");
      String kind = report.get(35);
      if (!Set.of("8", "9").contains(kind))
        throw new IllegalArgumentException("Unexpected response type " + kind);
      if (kind.equals("9")) {
        for (int tag : new int[] {37, 39, 41, 434, 102})
          if (!report.containsKey(tag))
            throw new IllegalArgumentException("Required cancel-reject tag missing: " + tag);
        if (!Objects.equals(request.tags().get(41), report.get(41)))
          throw new IllegalArgumentException(
              "Cancel rejection refers to a different original order");
      }
      if (kind.equals("8")) {
        for (int tag : new int[] {17, 37, 150, 39, 14, 151, 6})
          if (!report.containsKey(tag))
            throw new IllegalArgumentException("Required report tag missing: " + tag);
        String executionId = report.get(17);
        var previous = reportsByExecutionId.putIfAbsent(executionId, Map.copyOf(report));
        if (previous != null) {
          if (!previous.equals(report))
            throw new IllegalArgumentException("Conflicting ExecID replay");
          return;
        }
        long next = new BigDecimal(report.get(14)).longValueExact();
        long leaves = new BigDecimal(report.get(151)).longValueExact();
        if (next < cumulative
            || next > expectation.expectedQuantity()
            || leaves < 0
            || next + leaves > expectation.expectedQuantity())
          throw new IllegalArgumentException("Quantity invariant violated");
        String status = report.get(39), execution = report.get(150);
        boolean isTrade = Set.of("1", "2", "F").contains(execution);
        if (isTrade) {
          long last = new BigDecimal(report.getOrDefault(32, "-1")).longValueExact();
          if (last <= 0
              || next - cumulative != last
              || new BigDecimal(report.getOrDefault(31, "0")).signum() <= 0)
            throw new IllegalArgumentException("LastQty/LastPx does not explain fill");
        }
        // FOK may sweep multiple counterparties; only the final state must be all-or-none.
        if (Set.of("2", "4", "8", "C").contains(status) && leaves != 0)
          throw new IllegalArgumentException("Terminal order retains leaves");
        if (expectation.isFillOrKill()
            && Set.of("2", "4", "8", "C").contains(status)
            && next != 0
            && next != expectation.expectedQuantity())
          throw new IllegalArgumentException("FOK partially executed");
        if (next > cumulative && !isTrade && !request.tags().get(35).equals("H"))
          throw new IllegalArgumentException("CumQty increased without a trade");
        boolean isStatusResponse = request.tags().get(35).equals("H");
        if (!isStatusResponse
            && Set.of("4", "8", "C").contains(status)
            && !status.equals(execution))
          throw new IllegalArgumentException("Terminal ExecutionType/OrderStatus disagree");
        if (!isStatusResponse
            && status.equals("2")
            && !execution.equals(request.version().equals("FIX.4.2") ? "2" : "F"))
          throw new IllegalArgumentException("Filled ExecutionType does not match FIX version");
        if (new BigDecimal(report.get(6)).signum() < 0
            || (next > 0 && new BigDecimal(report.get(6)).signum() == 0))
          throw new IllegalArgumentException("Invalid average price");
        cumulative = next;
      }
      var differences = expectation.terminal().differences(report);
      if (differences.isEmpty()) {
        result.complete(Map.copyOf(report));
        return;
      }
      if (kind.equals("9") || Set.of("2", "4", "8", "C").contains(report.getOrDefault(39, "")))
        throw new IllegalArgumentException(String.join("; ", differences));
    } catch (RuntimeException failure) {
      result.completeExceptionally(
          new AssertionError("Order " + request.clientId() + ": " + failure.getMessage(), failure));
    }
  }
}
