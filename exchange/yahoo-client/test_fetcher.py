"""Test the Yahoo client without contacting the provider."""

import unittest
from unittest.mock import patch
from datetime import datetime, timedelta
import pandas as pd
from fetcher import fetch_intraday, IST, _fetch_completed_day
from yfinance.exceptions import YFRateLimitError
from main import health, fetch
from fastapi import HTTPException


class FetchContractTest(unittest.TestCase):
    """Check provider requests and response handling with offline fixtures."""

    def setUp(self):
        """Isolate successful-response cache entries between provider scenarios."""
        _fetch_completed_day.cache_clear()

    def test_only_nse_cm_tickers_reach_provider(self):
        day = (datetime.now(IST).date() - timedelta(days=2)).isoformat()
        with patch(
            "fetcher._fetch_completed_day", return_value={"ok": True}
        ) as fetch_day:
            self.assertEqual(fetch_intraday("TCS.NS", day, "5m"), {"ok": True})
            for symbol in ["532540.BO", "^NSEI", "^NSEBANK"]:
                with self.assertRaisesRegex(ValueError, "NSE CM"):
                    fetch_intraday(symbol, day, "5m")
            fetch_day.assert_called_once_with("TCS.NS", day, "5m")

    def test_rate_limit_is_readable_and_not_cached(self):
        """A rejected download must be retried, never reused as successful data."""
        day = (datetime.now(IST).date() - timedelta(days=2)).isoformat()
        with patch("fetcher.yf.Ticker") as ticker:
            ticker.return_value.history.side_effect = YFRateLimitError()
            for _ in range(2):
                with self.assertRaisesRegex(RuntimeError, "temporarily limiting"):
                    fetch_intraday("TCS.NS", day, "5m")
            self.assertEqual(ticker.call_count, 2)

    def test_retention_rejects_today_and_expired_days(self):
        """Only completed days within the provider retention window are accepted."""
        for offset in [0, 60]:
            day = (datetime.now(IST).date() - timedelta(days=offset)).isoformat()
            with self.assertRaisesRegex(ValueError, "completed day"):
                fetch_intraday("TCS.NS", day, "5m")

    def test_normalized_prices_previous_close_and_timezone(self):
        day = (datetime.now(IST).date() - timedelta(days=2)).isoformat()
        frame = pd.DataFrame(
            {
                "Open": [100.1],
                "High": [101.0],
                "Low": [99.0],
                "Close": [100.5],
                "Volume": [20],
            },
            index=pd.DatetimeIndex([day + " 09:15:00"], tz=IST),
        )
        with patch("fetcher.yf.Ticker") as ticker:
            ticker.return_value.history.side_effect = [frame, frame]
            result = fetch_intraday("TCS.NS", day, "5m")
            result["candles"][0]["v"] = 999
            cached = fetch_intraday("TCS.NS", day, "5m")
            self.assertEqual(cached["candles"][0]["v"], 20)
            self.assertEqual(ticker.return_value.history.call_count, 2)
        self.assertEqual(result["prevClose"], "100.50")
        self.assertTrue(result["candles"][0]["ts"].endswith("+05:30"))

    def test_invalid_interval_and_symbol(self):
        for symbol, interval in [("TCS.NS", "1m"), ("TCS", "5m")]:
            with self.assertRaises(ValueError):
                fetch_intraday(symbol, "2026-11-01", interval)

    def test_health_and_upstream_error(self):
        self.assertEqual(health()["status"], "ok")
        with patch("main.fetch_intraday", side_effect=RuntimeError("Unavailable")):
            with self.assertRaises(HTTPException) as context:
                fetch("TCS.NS", "2026-11-01")
            self.assertEqual(context.exception.status_code, 502)


if __name__ == "__main__":
    unittest.main()
