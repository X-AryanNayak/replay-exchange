# Simulation control

This service prepares and runs the simulated trading day.

## What it handles

It owns instrument selection, historical imports, the chosen window, the simulated clock, background traders, market interventions, start/freeze/reset/end and spreadsheet exports. Matching belongs to matching-engine.

## How it connects

It gets downloads from yahoo-client, creates the common run files, sends background orders and controls to the engine, and reads results for monitoring and exports. It supplies current instruments and time to the trading service.

Used by the setup and Market screens, the trading service and the workspace launcher.

## Use and checks

The launcher starts it on port 8080. Run mvn -pl exchange/system-control -am test from the root for its checks.

Start with service/SimulationSetupService.java. Clock work is in service/clock, background trading in service/trading and exports in service/reporting.

## Find a specific file

See the [complete file and function guide](../../docs/blueprint.md), [problem-to-file map](../../docs/debugging-guide.md), [order lifecycle guide](../../docs/order-lifecycles.md) and [algorithm guide](../../docs/algo-development.md).

See also [backend data structures](../../docs/data-structures.md) for storage choices and examples.
