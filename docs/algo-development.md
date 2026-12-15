# How to build a trading algorithm

An algorithm decides when and how much to order. The exchange decides whether those orders are valid and how they trade. Keeping these responsibilities separate allows a new algorithm to reuse the existing order checks, connections and verification.

## TWAP in ordinary language

TWAP here means splitting a total quantity into nearly equal orders spread evenly over a chosen time window. It is a submission schedule, not a promise of an achieved average price. A limit order can remain unfilled even after every scheduled piece has been sent.

The Total Quantity field is the budget for the entire run. It is not the size of each piece. The current implementation uses whole allowed batches, aims for about one piece per minute, and allows at most 500 pieces. It uses fewer pieces when there are too few batches to give every piece a positive quantity. When exact equality is impossible, the first pieces receive one extra batch. The final time is a boundary: every planned piece is before it.

For example, 175 shares with a batch size of 25 over three minutes become 75, 50 and 50 shares. The three quantities add to 175. For 100 shares with a batch size of one over five minutes, there are five orders of 20 shares. A total of 30 shares cannot be accepted when the batch size is 25.

## Where TWAP lives

| Responsibility | File |
| --- | --- |
| Independent algorithm form, total and run cards | `ui/src/orders/TradingPanel.tsx` |
| Bounded time selection | `ui/src/shared/components/TimeWindowPicker.tsx` |
| Preview of the quantity split | `ui/src/orders/tradingRules.ts` |
| Receive start, list and stop requests | `trading/order-service/src/main/java/com/replayexchange/trading/controller/TradingController.java` |
| Calculate the official schedule | `trading/order-service/src/main/java/com/replayexchange/trading/service/TwapPlan.java` |
| Validate, store and advance each run | `trading/order-service/src/main/java/com/replayexchange/trading/service/TradingService.java` |
| Send an ordinary order and check its result | `trading/order-service/src/main/java/com/replayexchange/trading/service/OrderVerificationService.java` |
| Shared order descriptions and sending connection | `trading/order-sdk/src/main/java/com/replayexchange/sdk/` |
| Check the quantity actually handed to order submission | `trading/order-service/src/test/java/com/replayexchange/trading/service/TwapSubmissionTest.java` |

## Follow one run

1. Open Algo Orders on the Order Dashboard. The TWAP composer is on the left and runs are on the right. It retains its own draft independently of the manual-order panel.
2. Select the connection, instrument, side, total quantity, and Market or Limit. Each scheduled order uses DAY lifetime.
3. Select Start Time and End Time in IST. Choices begin at the next whole minute of simulation time and include the session close as an end time. Expired starts move forward automatically. Valid manual choices remain in place while the clock advances. The server checks the actual time on receipt.
4. Review total quantity, order count and quantity per order. The last value shows a range for uneven whole-lot splits. The server calculates the official schedule.
5. `TradingService.start()` reads the active simulation, validates the order and supported combination, checks the time boundaries, and calls `TwapPlan.slices()`.
6. The plan divides quantity by batch size, decides how many pieces fit, shares the batches between them and places their times evenly before the end. It never rounds away shares.
7. The service saves the run identity, parent order, planned pieces, next piece and submitted total in a run record. These records live in the running application and do not survive its restart.
8. A repeating check calls `tick()`. It reads simulated time, not the computer's time as the trading clock. Freeze therefore pauses new submissions.
9. Before sending, it checks the run is still the same, the session has not ended, previous submitted pieces have not failed, and required evidence is no longer waiting.
10. When the next piece is due, it creates an ordinary order using that piece's quantity. A remaining-budget check prevents a piece from exceeding the total still available.
11. It uses the same submission function as a manual order. That function supplies a fresh request ID and the same instrument, quantity, price and connection checks.
12. After successful submission it records the child's identity, advances to the next piece and increases the submitted total once. Rechecking the same time does not repeat the piece.
13. Once all children have passed the submission check, the run becomes SUBMITTED. Inspect scheduled pieces and fills in FIX, and their evidence in Trace. Future pieces are greyed out in the owning connection's order table; reported orders become clickable.

The scheduler checks roughly every quarter second and sends at most one next piece per pass. Late pieces can catch up before the end; this does not guarantee exact send times. A failure, changed simulation or expired window prevents further submission. A stop request stops future pieces only. Orders already sent must be managed separately using Modify or Cancel.

## Add a new algorithm

1. Write the business rule and limits. State the total budget, allowed instruments, price rule, start/end behavior, and what to do if earlier orders remain unfilled.
2. Decide what inputs the user must supply. Name quantities clearly as totals, remaining amounts or per-order sizes. Do not reuse one field to mean two of these.
3. Add a small planning file beside `TwapPlan.java` if the schedule can be calculated in advance. Give it plain inputs and a result that is a list of times and quantities. Keep it independent of sending connections so its arithmetic can be checked directly.
4. For a strategy that reacts to changing prices or fills, add a separate strategy service in `trading/order-service`. It should own its progress and decisions, while reusing the common order submission path. The current code has no universal plug-in switch for arbitrary algorithms: the new type needs explicit service and request handling.
5. Track the originating simulation, total budget, already sent quantity, next decision, child identities, state and last failure. Give stopping a clear meaning.
6. Before every send, read the current simulation and check it is still valid. Respect freeze, market end, lost connections, prior failures and changes of run. Do not retry an uncertain send blindly: first determine whether it was already accepted, or duplicates can exceed the budget.
7. Build each child through `TradingOrder` and the common submission function. Reuse the message, price and lifetime building blocks from `order-sdk`. Do not open a separate sending connection or invent a second message formatter.
8. Add start/list/stop actions in `TradingController.java`, or a separate controller if the new algorithm warrants one. A controller is the file that receives a screen request and passes it to the service that does the work.
9. Add an algorithm tab in the right panel. Reuse shared fields, tabs, help, time selection and error controls. Keep manual-order state separate. Show the total, submitted amount, child count, current state and failure reason.
10. Add checks of both the arithmetic and the quantities actually passed into submission. Cover uneven batches, tiny totals, short windows, maximum limits, repeated checks, freeze/resume, stopping, previous failures, disconnection, reset and an expired window.
11. Run `mvn verify`, `npm --prefix ui test` and `npm --prefix ui run build`. After packaging, use the isolated process check `python exchange/integration-tests/verify_order_workbench.py` to verify real simulator connections and recorded evidence.
12. Document the meaning of completion. All pieces sent, all pieces accepted and all shares filled are different milestones.

## Example: a weighted schedule

Suppose a proposed algorithm sends half its total in the first half of the window and divides the rest into later pieces. Create a planner that takes the total, batch size, times and desired weights. Allocate whole batches, distribute leftover batches explicitly and prove that the pieces sum to the total. Use the ordinary child-order submission path and the same stop/freeze safeguards. This is a proposed extension; the current application only exposes TWAP.

## Example: wait for a fill before sending more

Suppose a proposed algorithm may have only one working order at a time. Track the current child and read its actual returned reports before deciding that it is finished. A passed submission check alone is insufficient: a limit order can be accepted while still waiting. Define whether a partial fill should wait, cancel the remainder, or change the next child's quantity. Check the sum of fills and working quantities against the overall budget before sending again. This requires a new decision service rather than changing TWAP's schedule calculation alone.
