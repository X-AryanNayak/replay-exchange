# Replay Exchange

Replay Exchange is a local stock-market simulator. Choose historical prices, prepare a trading day, and place orders against a working simulated exchange. Background traders keep the market active and guide it toward historical closing-price checkpoints through simulated trades. No order goes to a real-money market.

## Start and use it

Install Java 21, Maven, Python 3.12 or later, and Node.js. These programs run and build the different parts of the application. From this folder, run:

```powershell
scripts/start.bat
```

The launcher builds the application, installs its required packages, starts the local services and opens four pages at [the local workspace](http://127.0.0.1:5173/exchange):

1. **Market (`/exchange`):** choose instruments and historical data, select the time window, adjust background trading, review and start. Watch prices, depth and checkpoint outcomes; freeze, resume or start a new simulation.
2. **FIX (`/fix-dashboard`):** inspect connections, session orders and fills. Future TWAP pieces appear greyed out as Scheduled in their connection's table. Once placed, they become ordinary clickable orders. FIX is the agreed message format used to send orders and return results.
3. **Orders (`/order-dashboard`):** Manual Orders shows New, Modify and Cancel in three independent columns. Algo Orders shows TWAP beside its runs and stop controls. Drafts survive tab changes.
4. **Trace (`/trace`):** follow the latest submission or enter a client or exchange order ID to inspect Sent, In the Exchange and Returned. Clear the input to follow new requests again. PASS means these observations agree at that checkpoint; it does not mean an accepted limit order has fully traded.

Old `/`, `/fix`, `/algo`, `/orders` and `/verify` bookmarks redirect. Browser titles identify workspaces without a global navigation strip. Setup, Market, Orders and Trace fit the viewport with scrolling inside designated panels.

For each cash CSV, the simulator chooses the largest tick of 10, 5 or 1 paise that divides every closing price exactly. It preserves the historical prices. This simulation tick does not establish the official exchange tick. Downloaded instruments keep their catalogue tick. Historical CSV dates remain on their rows. The simulator aligns times to the first selected instrument's date. The download calendar defaults to the latest completed NSE trading day in its 60-day window. Hover, focus or tap a failed row's status for details.

Search and downloads accept NSE cash records whose original symbol contains `EQ` before normalization. This substring check also admits tickers such as `EQUAL-BE`. Membership does not guarantee Yahoo candles. BSE and indices are excluded from downloads; futures/options CSV remains supported. Interventions require a session longer than 15 minutes and enough remaining time. Freeze/Unfreeze remains available for short sessions.

Market orders consume available liquidity and cancel any remainder, even with DAY lifetime. Eligible Limit/DAY remainders stay on the book for later trades. The FIX lifecycle displays reported reasons and explains cancellation policies where applicable.

Manual downloads use `replay-exchange-report.xlsx`. Automatic exports use `replay-exchange-report-{uuid}.xlsx`.

The Order Dashboard shows simulation status and IST beside its heading. Its two TWAP dropdowns keep future selections and advance expired starts to the next simulation minute. The preview shows the total, order count and quantity per order. FIX tables and TWAP runs display 25 records per page with scrolling inside the panel.

TWAP divides the entered total quantity among timed pieces. For example, 175 shares in batches of 25 over three minutes become 75, 50 and 50 shares. Freeze pauses new pieces. Stop prevents future pieces; it does not cancel orders already sent. Each run uses the simulated clock and must fit before the chosen market window ends.

```powershell
scripts/start.bat --no-build
scripts/start.bat --no-browser
scripts/stop.bat
scripts/cleanup.bat
```

The Windows entry points show progress and wait for a key before closing. For automation use `python scripts/workspace.py start`, `stop` or `cleanup` directly. The launcher reports service names, PIDs, ports and startup results. Stop verifies termination and cleanup lists removals and bytes reclaimed.

`--no-build` reuses installed packages and built Java files. `--no-browser` starts without opening pages. Stop closes services belonging to this checkout. Cleanup stops them and removes old run data, logs and temporary checks while preserving source, installed packages and exported reports. Add `--include-reports` to cleanup only when you also want old exports removed.

The launcher keeps logs under `runtime/logs/` and exports under `runtime/exports/`. Each launch creates fresh shared run files. Simulation state and algorithm progress do not resume after an application restart.

## How the project fits together

| Folder | Business responsibility |
| --- | --- |
| [ui](ui/README.md) | Setup, market monitoring, order forms, FIX dashboard and verification screens |
| [exchange/system-control](exchange/system-control/README.md) | Instruments, historical data, simulation time, background traders, controls and exports |
| [exchange/matching-engine](exchange/matching-engine/README.md) | Accept or reject orders, match buyers and sellers, maintain waiting orders and record trades |
| [exchange/order-gateway](exchange/order-gateway/README.md) | Receive participant orders and send exchange results back |
| [exchange/market-data](exchange/market-data/README.md) | Prepare and stream market, connection and order-history views |
| [exchange/yahoo-client](exchange/yahoo-client/README.md) | Obtain supported historical prices from Yahoo |
| [exchange/common](exchange/common/README.md) | Shared field definitions and local communication files |
| [exchange/config](exchange/config/README.md) | Business rules, allowed combinations and participant settings |
| [exchange/order-verification](exchange/order-verification/README.md) | Check exchange evidence against reported order outcomes |
| [trading/order-sdk](trading/order-sdk/README.md) | Reusable order descriptions, sending connection and report checks |
| [trading/order-service](trading/order-service/README.md) | Manual submissions, four participant connections, TWAP and verification requests |
| [scripts](scripts/README.md) | Start, stop and clean this local workspace |
| [exchange/integration-tests](exchange/integration-tests/README.md) | Run controlled checks across actual local services |

A screen order goes to the trading service, through the participant connection and exchange gateway, into matching. The result returns to the participant, while market-data updates the visible history. Verification also reads fresh evidence from inside the exchange instead of trusting a success label alone.

## Extend it

An order combines an action, a price rule and a lifetime. Add a new exchange rule through a small behavior file and its configuration, then test how it interacts with existing rules. An algorithm should reuse the ordinary validated order path and own only its scheduling or trading decisions. Reusable screen controls belong in `ui/src/shared`; pages supply their content and arrangement.

- [Blueprint](docs/blueprint.md): folders, files, classes, function inputs and outputs, and their steps.
- [Debugging guide](docs/debugging-guide.md): visible problems and backend behavior mapped to their owning files.
- [Order lifecycles](docs/order-lifecycles.md): the three choices, order journey and three extension examples.
- [Algorithm development](docs/algo-development.md): TWAP explained and a practical path for adding another algorithm.
- [Data structures](docs/data-structures.md): every backend structure, why it is used, and examples in plain language.

The simulator covers continuous-session trading. It does not provide real settlement, margin accounts or auction trading. Historical downloads depend on provider coverage; CSV import is available for supported local data. Guiding checkpoint prices does not reproduce every historical trade, high, low or volume.

## Check a change

```powershell
mvn verify
npm --prefix ui test
npm --prefix ui run build
python -m unittest discover -s scripts -p test_workspace.py
```

After packaging, `python exchange/integration-tests/verify_order_workbench.py` exercises real local participant connections with controlled orders. Further checks and their scope are explained in the debugging guide.

The [screen README](ui/README.md#ui-review-conventions) documents the setup, dialog, table, scheduling and evidence-display conventions, plus the page-by-page visual verification checklist.
