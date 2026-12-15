"""Local HTTP bridge; synchronous routes run in FastAPI's worker pool."""

import platform
from fastapi import FastAPI, HTTPException
from fetcher import fetch_intraday

app = FastAPI(title="Replay Exchange Yahoo", version="1.0.0")


@app.get("/health")
def health() -> dict:
    """Report local process readiness, without claiming Yahoo connectivity.

    Step 1: Read the interpreter version.
    Step 2: Return readiness metadata.

    Args:
        None.

    Returns:
        Local status and actual Python version.

    Raises:
        None.
    """
    return {"status": "ok", "python": platform.python_version()}


@app.get("/fetch")
def fetch(symbol: str, day: str, interval: str = "5m") -> dict:
    """Validate and fetch candles in a worker thread so health stays responsive.

    Step 1: Delegate to the adapter.
    Step 2: Map request and upstream failures.

    Args:
        symbol: NSE Yahoo ticker.
        day: ISO historical date.
        interval: Requested candle interval.

    Returns:
        Normalized historical series.

    Raises:
        HTTPException: 400 for invalid input/data, 502 for upstream failure.
    """
    try:
        return fetch_intraday(symbol, day, interval)

    except ValueError as error:
        raise HTTPException(status_code=400, detail=str(error)) from error

    except RuntimeError as error:
        raise HTTPException(status_code=502, detail=str(error)) from error
