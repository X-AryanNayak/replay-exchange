# Shared business settings

This folder describes which order rules and participant connections the simulator uses.

## What it handles

It holds settings only; it is not a running service.

## How it connects

The engine reads allowed combinations and chosen behaviors. The gateway and trading service read participant settings. Simulation control reads background-trader presets.

Used at startup and when setting up a simulation.

## Use and checks

Edit the intended file, run checks and restart the services to apply startup rules. Adding a permitted combination does not create its trading behavior.

compat-matrix.yml: allowed combinations. order-profiles.yml: behavior selection. fix-sessions.yml: participant connections. reject-codes.yml: rejection reasons. trader-presets.yml: background trading settings.

## Find a specific file

See the [complete file and function guide](../../docs/blueprint.md), [problem-to-file map](../../docs/debugging-guide.md), [order lifecycle guide](../../docs/order-lifecycles.md) and [algorithm guide](../../docs/algo-development.md).

See also [backend data structures](../../docs/data-structures.md) for storage choices and examples.
