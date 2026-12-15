# Market and order views

This service turns exchange activity into data that the screens can display.

## What it handles

It maintains price candles, depth, session counts and order history, and streams current views to connected screens. It does not decide whether an order trades.

## How it connects

It reads matching-engine events and gateway status. The Market and Algo screens receive its data through the UI server.

Used by live charts, watchlists, market depth, FIX session tables, order search and lifecycle views.

## Use and checks

The launcher starts it on port 8081. Run mvn -pl exchange/market-data -am test from the root.

service/EngineEventTailer.java reads events. repository contains the prepared views. controller/FixHistoryController.java answers order-history requests. controller/websocket sends live updates.

## Find a specific file

See the [complete file and function guide](../../docs/blueprint.md), [problem-to-file map](../../docs/debugging-guide.md), [order lifecycle guide](../../docs/order-lifecycles.md) and [algorithm guide](../../docs/algo-development.md).

See also [backend data structures](../../docs/data-structures.md) for storage choices and examples.
