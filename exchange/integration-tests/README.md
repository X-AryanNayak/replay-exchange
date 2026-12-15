# Isolated simulation checks

These programs exercise the simulator with small controlled examples.

## What it handles

They start local test processes, send known orders or commands, and check returned results, market views, clock behavior and evidence. They are not normal market services.

## How it connects

The programs use packaged Java services, the order SDK and temporary run data. EngineOrderProbe.java and IpcPeer.java provide small Java helpers for the checks.

Used when verifying behavior across multiple running parts of the project.

## Use and checks

After mvn package at the root, run python exchange/integration-tests/verify_order_workbench.py for participant orders, verify_engine.py for matching, or verify_backend.py for service behavior. Read command options before running alongside another simulation.

trading_checks.py contains shared order checks. verify_engine.py --automatic also exercises normal clock progression and background traders.

## Find a specific file

See the [complete file and function guide](../../docs/blueprint.md), [problem-to-file map](../../docs/debugging-guide.md), [order lifecycle guide](../../docs/order-lifecycles.md) and [algorithm guide](../../docs/algo-development.md).

See also [backend data structures](../../docs/data-structures.md) for storage choices and examples.
