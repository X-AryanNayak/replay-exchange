package com.replayexchange.sdk.execution;

import com.replayexchange.sdk.client.OrderTransport;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.*;

/**
 * Register-before-send correlation with independent per-session IDs, bounded waits and transport
 * failures.
 */
public final class OrderRunner implements AutoCloseable {
  private record Key(String session, String clientId) {}

  private final ConcurrentMap<Key, OrderEvaluator> evaluators = new ConcurrentHashMap<>();
  private final java.util.Set<Key> usedIds = ConcurrentHashMap.newKeySet();
  private final OrderTransport transport;
  private volatile boolean isClosed;

  /**
   * Inject the same transport that forwards incoming reports to receive.
   *
   * @param transport transport supplied for this operation
   */
  public OrderRunner(OrderTransport transport) {
    this.transport = transport;
  }

  /**
   * Registers expectations atomically before send; completed IDs remain reserved for this runner's
   * session.
   *
   * @param request request supplied for this operation
   * @param expectation expectation supplied for this operation
   * @param timeout timeout supplied for this operation
   * @return submit result
   */
  public synchronized CompletableFuture<Map<Integer, String>> submit(
      OrderRequest request, OrderExpectation expectation, Duration timeout) {
    return submit(request, expectation, timeout, false);
  }

  /**
   * Submit a deliberately repeated identity only when its declared outcome is a rejection.
   *
   * @param request request supplied for this operation
   * @param expectation expectation supplied for this operation
   * @param timeout timeout supplied for this operation
   * @param isExpectedDuplicate is expected duplicate supplied for this operation
   * @return submit result
   */
  public synchronized CompletableFuture<Map<Integer, String>> submit(
      OrderRequest request,
      OrderExpectation expectation,
      Duration timeout,
      boolean isExpectedDuplicate) {
    if (isExpectedDuplicate
        && !"8".equals(expectation.terminal().requiredTags().get(39))
        && !"9".equals(expectation.terminal().requiredTags().get(35)))
      throw new IllegalArgumentException(
          "Identity reuse requires an explicit rejection expectation");
    if (isClosed) throw new IllegalStateException("Runner closed");
    if (timeout.isZero() || timeout.isNegative())
      throw new IllegalArgumentException("Positive timeout required");
    var key = new Key(request.session(), request.clientId());
    if (evaluators.containsKey(key))
      throw new IllegalArgumentException(
          "An evaluation is already pending for this client order ID");
    // Status queries refer to an existing identity; new/cancel/replace attempts remain unique.
    if (!request.tags().get(35).equals("H") && !usedIds.add(key) && !isExpectedDuplicate)
      throw new IllegalArgumentException("ClOrdID already used in session");
    var evaluator = new OrderEvaluator(request, expectation);
    evaluators.put(key, evaluator);
    evaluator
        .result()
        .orTimeout(timeout.toMillis(), TimeUnit.MILLISECONDS)
        .whenComplete((result, failure) -> evaluators.remove(key, evaluator));
    try {
      transport.send(request);
    } catch (Exception failure) {
      evaluator.result().completeExceptionally(failure);
    }
    return evaluator.result();
  }

  /**
   * Route only by exact session and current request ClOrdID; unsolicited reports cannot satisfy
   * another order.
   *
   * @param session session supplied for this operation
   * @param tags tags supplied for this operation
   */
  public void receive(String session, Map<Integer, String> tags) {
    var evaluator = evaluators.get(new Key(session, tags.get(11)));
    if (evaluator != null) evaluator.receive(tags);
  }

  /**
   * Disconnect/session reject fails outstanding orders rather than allowing a misleading success.
   *
   * @param session session supplied for this operation
   * @param failure failure supplied for this operation
   */
  public void failSession(String session, Throwable failure) {
    evaluators.forEach(
        (key, evaluator) -> {
          if (key.session().equals(session)) evaluator.result().completeExceptionally(failure);
        });
  }

  /** Cancels outstanding evaluations; never leaves an algorithm waiting indefinitely. */
  public synchronized void close() {
    isClosed = true;
    evaluators
        .values()
        .forEach(
            evaluator ->
                evaluator
                    .result()
                    .completeExceptionally(new CancellationException("Runner closed")));
    evaluators.clear();
  }
}
