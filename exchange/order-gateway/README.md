# Exchange order connections

This service is the exchange-side door for participants sending orders. FIX is the agreed message format used on this connection.

## What it handles

It manages participant connections, receives messages, passes standard instructions to the engine and sends results back. It also exposes connection state and recent raw messages. The engine decides trading outcomes.

## How it connects

Participants connect from trading/order-service or another local client. Shared definitions come from common. Results come from matching-engine. market-data and the UI use its status.

Used for manual orders, TWAP children and connection monitoring.

## Use and checks

The launcher starts participant connections on port 9876 and status on port 8084. Connection settings are in exchange/config/fix-sessions.yml.

service/OrderGatewayService.java handles connections and incoming messages. service/FixReportService.java formats outgoing results. controller/GatewayStatusController.java exposes monitoring.

## Find a specific file

See the [complete file and function guide](../../docs/blueprint.md), [problem-to-file map](../../docs/debugging-guide.md), [order lifecycle guide](../../docs/order-lifecycles.md) and [algorithm guide](../../docs/algo-development.md).

See also [backend data structures](../../docs/data-structures.md) for storage choices and examples.
