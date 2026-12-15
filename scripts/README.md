# Starting and stopping the workspace

This folder provides the Windows entry commands for the entire local application.

## What it handles

It builds dependencies, starts services in order, checks readiness, opens the four pages, stops owned processes and cleans old run data.

## How it connects

workspace.py is called by start.bat, stop.bat and cleanup.bat. It starts the services in exchange, the order service in trading and the browser server in ui.

Used for normal local startup, shutdown and fresh-run preparation.

## Use and checks

From the root run scripts/start.bat. Use --no-build to reuse built files and --no-browser to leave browser pages closed. Run scripts/stop.bat to stop this checkout's services.

cleanup.bat stops services and removes old run files, connection stores, logs and temporary checks. It preserves source, installed dependencies and exported reports unless --include-reports is supplied. test_workspace.py checks ownership and launch behavior.

Each BAT file waits for a key on success or failure and returns the Python exit code. Automation can run these commands without a pause.

```powershell
python scripts/workspace.py start --no-browser
python scripts/workspace.py status
python scripts/workspace.py stop
python scripts/workspace.py cleanup
```

Start prints readiness, ports, PIDs and dashboard URLs. A complete existing workspace is reused. For a partial workspace, stop it before starting again. Check the named log under `runtime/logs` when readiness fails. Stop inventories owned commands and checks process creation times and termination. Cleanup lists removed, missing, preserved and failed paths, along with file and byte totals. The optional `--include-reports` flag also removes exported reports.

## Find a specific file

See the [complete file and function guide](../docs/blueprint.md), [problem-to-file map](../docs/debugging-guide.md), [order lifecycle guide](../docs/order-lifecycles.md) and [algorithm guide](../docs/algo-development.md).

See also [backend data structures](../docs/data-structures.md) for storage choices and examples.
