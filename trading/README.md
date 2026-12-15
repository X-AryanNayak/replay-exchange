# Participant trading tools

This folder contains the participant side of trading against the simulator.

## What it handles

It builds and sends orders, schedules TWAP and checks results. Exchange matching stays under exchange.

## How it connects

order-sdk supplies reusable order descriptions and connections. order-service uses them for screen actions and algorithms, and checks evidence from the exchange.

Used by Algo, Verification and isolated end-to-end order checks.

## Use and checks

Start the full application using scripts/start.bat from the root. Run mvn verify to build and check trading together with its exchange dependencies.

See order-sdk and order-service for their separate responsibilities.

## Find a specific file

See the [complete file and function guide](../docs/blueprint.md), [problem-to-file map](../docs/debugging-guide.md), [order lifecycle guide](../docs/order-lifecycles.md) and [algorithm guide](../docs/algo-development.md).

See also [backend data structures](../docs/data-structures.md) for storage choices and examples.
