# How orders work

This guide follows one order from the screen to the exchange and back. A lifecycle means the steps an order goes through: arrival, checks, acceptance or rejection, trades, changes, and its final outcome. All trading here is inside the simulator.

## The three choices

An order is built from three independent choices, called the three axes in the file names.

| Choice | Question | Available choices in the order screen |
| --- | --- | --- |
| Action | What should happen? | New, Modify, Cancel |
| Price rule | At what price may it trade? | Market, Limit, Stop, Stop Limit, Market If Touched |
| Lifetime | How long may it remain available? | DAY, IOC, FOK, GTC, GTD, where the combination is supported |

A market order accepts available prices. A limit order sets the highest buying price or lowest selling price. A stop order waits for a trigger price; a stop-limit order then follows a limit price. Market If Touched uses the opposite trigger direction from a stop order. A trigger is a price condition that must be reached before trading begins.

DAY lasts for the simulated trading day. IOC means trade what is available immediately, then cancel the remainder. FOK means trade the entire quantity immediately or cancel the whole order. GTC remains available until cancellation under the simulator's rules; it does not survive an application restart. GTD ends at a chosen deadline.

The action tabs select the first choice. Price Type and Lifetime select the other two. Connection, instrument, buy or sell, quantity and prices describe the order itself. Modify requires the latest active request for that order. Its quantity is the new total, including shares already traded. Cancel needs an active order but does not ask for a new price rule or lifetime. The underlying library also supports asking for an order's status.

The building blocks live in `trading/order-sdk/src/main/java/com/replayexchange/sdk/order/`. `MessageAxis.java` defines the action, `PriceAxis.java` the price rule, and `LifetimeAxis.java` the lifetime. `execution/OrderRequest.java` puts these choices together. FIX is the agreed message format used between a participant and the simulated exchange. Its numbered fields are labels on the message, like fields on a form.

## Follow a new order

1. In Algo, choose New in the left panel. Choose a connection and an instrument from the running simulation.
2. Enter Buy or Sell, a total quantity, the price rule and lifetime. Quantities must be whole multiples of the instrument's allowed batch size. Prices must follow its allowed price step.
3. `ui/src/orders/TradingPanel.tsx` sends the form to `TradingController.java` in `trading/order-service`.
4. `TradingService.java` obtains the current simulation, checks the form and builds the three choices. It gives this request a fresh client order ID, which is the participant's name for this request.
5. `OrderVerificationService.java` records the starting evidence and sends the request using `FixClient.java` in `trading/order-sdk`.
6. `OrderGatewayService.java` in `exchange/order-gateway` receives the participant message and passes a standard internal instruction to the exchange.
7. `OrderProcessingLoop.java` gives the instruction to `OrderMatchingService.java`. Only this exchange owner changes the active orders and waiting queues.
8. The exchange checks the instrument, allowed quantity and price steps, price limits, supported combination and request identity. A failed new request gets a rejection and must not enter the waiting orders.
9. If accepted, the selected behavior admits the order, decides where it belongs, checks trading conditions, matches it, and handles anything left over. These five steps are named `ADMISSION`, `ROUTING`, `PRE_MATCH`, `MATCH` and `RESIDUAL` in `ProcessingStage.java`.
10. Matching chooses the best available price first and earlier waiting orders first at the same price. Each trade updates the traded and remaining quantities.
11. The exchange publishes the result. `FixReportService.java` sends a message back to the participant. `market-data` prepares the screen's order history and prices.
12. Verification compares the returned message with a fresh view from inside the exchange. PASS means the observed result agrees at that checkpoint. It does not mean that every share has traded or that a waiting order can never change later.

## Identity and the visible trail

There are three different names to follow. The client order ID identifies a participant request. The exchange order ID identifies the exchange's order. An execution report ID identifies one result message, including a fill. The vertical order trail shows the execution report ID for fills, so two fills of the same order remain distinguishable. FIX field 11 carries the client request ID, field 37 the exchange order ID, and field 17 the execution report ID. These numbers are lookup labels, not quantities.

Modify creates a new request ID and points to the latest accepted request ID. The exchange checks the old order is still active, keeps its instrument and buy/sell direction, and checks the new total against already traded shares. A failed modification must leave the original order unchanged. Cancel removes the remaining tradable quantity; it cannot undo trades already made. The active-order search uses the latest accepted results on the selected connection, while the server checks again at submission because an order can finish while the form is open.

## How existing rules are assembled

The rule files are under `exchange/config/`:

- `order-profiles.yml` chooses named behaviors for the action, price rule, lifetime and optional conditions.
- `compat-matrix.yml` says which combinations are allowed for each instrument group and message version.
- `reject-codes.yml` gives names and message numbers for rejection reasons.

`OrderWorkflowCompiler.java` reads the choices when the engine starts and checks that every named behavior exists. It also prevents two behaviors from claiming the same exclusive job. Several extra conditions may work together, but an order cannot have two competing price rules or lifetimes. These files take effect after a restart.

The behavior files live under `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/`. Examples include `NewOrderHandler.java`, `LimitPricing.java`, `DayOrderPolicy.java`, `ImmediateOrCancelPolicy.java`, `FillOrKillPolicy.java`, `IcebergDisplay.java` and `PriceTimeMatching.java`. The last file performs ordinary best-price, earliest-order matching. Iceberg display exposes part of an order at a time rather than all its remaining quantity.

## Adding a lifecycle rule, step by step

1. Write the business rule in plain language first. State when it accepts an order, when it rejects one, when it trades, and what happens to unfilled shares. Include time expiry, market halt and lost connection where relevant.
2. Decide whether this changes the action, price rule, lifetime, visible quantity, matching method or an extra condition. These jobs are listed in `BehaviorCategory.java`.
3. Add a behavior file implementing the contract in `OrderLifecycleBehavior.java`. In code, a contract is a list of functions a file must provide. Give it a unique name through `id()` and choose its job through `slot()`.
4. Put field checks in `validate()`. It returns zero when allowed, or a rejection reason when disallowed. These checks must not change the order or trade anything.
5. In `run()`, perform work only at the appropriate processing step. Use the existing public actions on `OrderMatchingService`, such as canceling the unfilled amount, instead of changing queue links yourself.
6. Add `onClock()`, `onHalt()`, `onDisconnect()` or `onBookChange()` only when the rule needs to react to those events. The supplied working view is reused for other orders; do not keep it after the function returns.
7. Add the rule's selection conditions and behavior name to `order-profiles.yml`. Enable only its intended combinations in `compat-matrix.yml`. An entry allowing a combination does not implement its behavior by itself.
8. Add checks for a complete fill, a partial opportunity, no available shares, invalid fields, a disallowed combination and interactions with other rules.
9. If users should choose the new rule on screen, extend the matching order building block and `TradingService` conversion, then add a choice to `TradingPanel.tsx`. Engine-only support does not automatically add a screen option.
10. Run `mvn verify` from the root, then the isolated order checks with `python exchange/integration-tests/verify_order_workbench.py` after packaging. Review both returned messages and the exchange's quantities and waiting orders.
11. Restart with the changed configuration. For an additional separately packaged behavior, make it available to the Java process and supply its package through `--plugin-packages`.

Keep rule processing short: no downloads, waiting or unrelated order submissions inside the exchange's matching work. A completely different trading method, such as collecting an auction and clearing it at one price, may require new matching operations; changing a configuration file alone is insufficient.

## Example 1: immediate or cancel

Suppose a buy request asks for 100 shares at no more than 100 rupees, but only 60 shares are available within that price.

1. Select New + Limit + IOC.
2. Ordinary checks admit the request, and matching buys the available 60 shares.
3. `ImmediateOrCancelPolicy.run()` handles the remaining-quantity step by calling `cancelUnfilled()`.
4. The remaining 40 shares are canceled and never wait in the book.
5. Check `IocWorkflowTest.java`: partial, complete and empty results must all be correct. A complete fill needs no extra cancellation.

This is an example of adding a lifetime without rewriting the matching loop.

## Example 2: fill or kill

Use the same 100-share request and only 60 available shares.

1. Select New + Limit + FOK.
2. `FillOrKillPolicy.run()` counts what can actually trade before matching changes any waiting order.
3. Because 60 is below 100, it cancels the entire request. None of the 60 available shares is consumed by this request.
4. With at least 100 eligible shares, ordinary matching fills all 100.
5. The counting step must use the same price limits, participant conflict rules, size conditions and hidden-quantity ordering as matching. Otherwise it could promise a full fill that cannot happen.
6. Check `FokWorkflowTest.java`, including hidden quantities and multiple price levels.

## Example 3: proving a new behavior can be connected

`PluginExtensionTest.java` and `src/test/java/com/replayexchange/customflow/CancelBeforeMatching.java` demonstrate an additional rule from another folder.

1. The test adds a uniquely named lifetime behavior.
2. Temporary rules select it for a test-only combination.
3. At the before-matching step, it cancels the current order.
4. The test proves that a missing behavior fails startup, the available behavior is found, and conflicting choices fail startup.
5. This example proves the connection mechanism only. Its temporary use of lifetime code 5 is not a production implementation of the market rule normally associated with that code.

Use this pattern to prove a genuinely new business rule before making it available to users. Do not rename an existing code to mean something different in production configuration.
