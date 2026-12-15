"""Validated Yahoo adapter; prices remain decimal strings at the HTTP boundary."""

from datetime import date, datetime, timedelta
from decimal import Decimal, ROUND_HALF_UP
import re
import logging
from functools import lru_cache
from copy import deepcopy
from threading import Lock
from yfinance.exceptions import YFRateLimitError
from zoneinfo import ZoneInfo
import yfinance as yf

IST = ZoneInfo("Asia/Kolkata")
LOGGER = logging.getLogger(__name__)
FETCH_LOCK = Lock()
# Surface provider failures instead of converting them to misleading empty frames.
yf.config.debug.hide_exceptions = False


def price_text(value: object) -> str:
    """Normalize a provider number to decimal paise without binary rounding leakage.

    Step 1: Parse its textual representation.
    Step 2: Round to a paise.

    Args:
        value: Provider price.

    Returns:
        Decimal rupee string.

    Raises:
        ValueError: Nonfinite or nonpositive price.
    """
    price = Decimal(str(value))
    if not price.is_finite() or price <= 0:
        raise ValueError("Yahoo returned an invalid price; upload CSV instead")

    return str(price.quantize(Decimal("0.01"), rounding=ROUND_HALF_UP))


def fetch_intraday(symbol: str, day: str, interval: str) -> dict:
    """Fetch one completed NSE cash day and its previous trading close.

    Step 1: Validate symbol, interval and retention.
    Step 2: Fetch raw intraday and daily candles.
    Step 3: Normalize IST timestamps and decimal prices.

    Args:
        symbol: NSE symbol with .NS suffix.
        day: ISO trading date.
        interval: Only 5m is supported.

    Returns:
        Symbol, previous close and ordered candle records.

    Raises:
        ValueError: Invalid request or absent/invalid data.
        RuntimeError: Provider transport failure.
    """
    trading_day = date.fromisoformat(day)
    today = datetime.now(IST).date()
    if interval != "5m":
        raise ValueError("Yahoo supports 5m only; use CSV for 1m")

    if not re.fullmatch(r"[A-Z0-9&_-]{1,32}\.NS", symbol):
        raise ValueError("Expected an NSE CM ticker with .NS suffix")

    if not today - timedelta(days=59) <= trading_day < today:
        raise ValueError("Choose a completed day within 59 days, or upload CSV")

    # Completed days are immutable for this workspace; serialize cache misses to avoid bursts.
    with FETCH_LOCK:
        return deepcopy(_fetch_completed_day(symbol, day, interval))


@lru_cache(maxsize=256)
def _fetch_completed_day(symbol: str, day: str, interval: str) -> dict:
    """Download and cache a successful completed-day response.

    Step 1: Retrieve candles and the previous close.
    Step 2: Validate and normalize prices and timestamps before caching.

    Args:
        symbol: Validated NSE cash symbol.
        day: Validated ISO day.
        interval: Validated five-minute interval.

    Returns:
        Normalized candle payload; callers receive a defensive copy.

    Raises:
        ValueError: Missing or invalid market data.
        RuntimeError: Provider failure; failures are never cached.
    """
    trading_day = date.fromisoformat(day)
    try:
        ticker = yf.Ticker(symbol)
        intraday = ticker.history(
            start=day,
            end=str(trading_day + timedelta(days=1)),
            interval=interval,
            prepost=False,
            auto_adjust=False,
            timeout=20,
        )
        previous = ticker.history(
            start=str(trading_day - timedelta(days=30)),
            end=day,
            interval="1d",
            auto_adjust=False,
            timeout=20,
        )
    except YFRateLimitError as error:
        raise RuntimeError(
            "Yahoo is temporarily limiting downloads. Wait a few minutes and retry, or upload a CSV."
        ) from error
    except Exception as error:
        LOGGER.exception("Yahoo history request failed for %s on %s", symbol, day)
        raise RuntimeError(
            "Could not reach Yahoo market data. Check your connection and retry, or upload a CSV."
        ) from error

    if intraday.empty or previous.empty:
        raise ValueError("No candles or previous trading close; upload CSV instead")

    candles = []
    previous_timestamp = None

    for timestamp, row in intraday.iterrows():
        timestamp = timestamp.tz_convert(IST)
        if timestamp.date() != trading_day:
            continue

        if previous_timestamp is not None and timestamp <= previous_timestamp:
            raise ValueError("Yahoo returned unordered timestamps")

        previous_timestamp = timestamp
        candles.append(
            {
                "ts": timestamp.isoformat(),
                "o": price_text(row["Open"]),
                "h": price_text(row["High"]),
                "l": price_text(row["Low"]),
                "c": price_text(row["Close"]),
                "v": int(row["Volume"]),
            }
        )
    if not candles:
        raise ValueError("No candles for selected date")

    return {
        "symbol": symbol.removesuffix(".NS"),
        "prevClose": price_text(previous.iloc[-1]["Close"]),
        "candles": candles,
    }
