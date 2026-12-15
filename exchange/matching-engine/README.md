# Matching buyers and sellers

This process decides what happens to each order inside the simulated exchange.

## What it handles

It owns active orders, price/time priority, trades, partial fills, triggers, cancellations, changes, expiry and evidence of the result. Other services cannot directly change its waiting queues.

## How it connects

It reads standard commands from common run files, applies configured behaviors and publishes events. The gateway turns events into participant replies; market-data turns them into screen data. The trading service reads its inspection view.

Used by every simulated order, including background traders and TWAP children.

## Use and checks

The launcher starts the process and its read-only inspection door on port 8082. Run mvn -pl exchange/matching-engine -am test from the root.

OrderProcessingLoop.java receives work. service/OrderMatchingService.java owns matching. service/workflow assembles rules; behavior contains individual rules. model and repository hold orders and waiting queues.

## Find a specific file

See the [complete file and function guide](../../docs/blueprint.md), [problem-to-file map](../../docs/debugging-guide.md), [order lifecycle guide](../../docs/order-lifecycles.md) and [algorithm guide](../../docs/algo-development.md).

See also [backend data structures](../../docs/data-structures.md) for storage choices and examples.
