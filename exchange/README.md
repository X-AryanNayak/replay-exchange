# The simulated exchange

This folder contains the parts that run the market, accept orders, match buyers and sellers, and report what happened.

## What it handles

It owns market setup, exchange rules, waiting orders, trades, market views and exports. Participant strategies live in trading; screens live in ui.

## How it connects

The trading service sends orders to order-gateway. system-control and matching-engine share the running market. market-data publishes the results for the screens.

Used whenever a simulation runs, whether orders come from the screen, TWAP, background traders or another connected participant.

## Use and checks

Use scripts/start.bat from the project root. For Java checks across the whole project, run mvn verify.

common, config, system-control, matching-engine, order-gateway, market-data, order-verification and yahoo-client each have their own README.

## Find a specific file

See the [complete file and function guide](../docs/blueprint.md), [problem-to-file map](../docs/debugging-guide.md), [order lifecycle guide](../docs/order-lifecycles.md) and [algorithm guide](../docs/algo-development.md).

See also [backend data structures](../docs/data-structures.md) for storage choices and examples.
