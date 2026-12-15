# Historical price downloads

This small service obtains past prices for supported instruments from Yahoo and returns them in the simulator's expected format.

## What it handles

It validates download inputs and normalizes times, prices and candle columns. Simulation control decides what may be used in a run.

## How it connects

system-control calls its local download address. fetcher.py uses the installed provider library. main.py receives requests and returns either prices or an explanatory failure.

Used when setup requests downloaded historical data. CSV import follows a different path in system-control.

## Use and checks

The launcher installs requirements.txt into the local .venv and starts the service on port 8001. Run .venv/Scripts/python -m unittest discover from this folder for controlled download checks.

A successful health response means this local helper is running; it does not prove Yahoo is reachable or has the requested history.

## Find a specific file

See the [complete file and function guide](../../docs/blueprint.md), [problem-to-file map](../../docs/debugging-guide.md), [order lifecycle guide](../../docs/order-lifecycles.md) and [algorithm guide](../../docs/algo-development.md).

See also [backend data structures](../../docs/data-structures.md) for storage choices and examples.
