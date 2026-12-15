# Finding a problem or making a change

Start with the visible symptom in the tables below. File paths are relative to the project root. A service is one running part of the application. A request is a message asking it to do something. A log is the text record of what it did and any errors it found.

## First checks

1. Record which work area is affected, the instrument, simulated time and order ID if there is one. For a fill, also record its execution report ID.
2. Check whether the screen reports a lost connection. A configured connection is not necessarily connected.
3. If one order is wrong, open Trace and compare Sent, In the exchange and Returned for that same request. A rejected order and an unavailable service need different fixes.
4. Read the corresponding file from the tables below. For running-service failures, read its log in `runtime/logs/`.
5. Reproduce with a small example. Change one thing, then run the relevant checks. Do not hide missing evidence by showing a success message.

## Screen map

All paths in this table start with `ui/src/`.

| Visible part or desired change | File to inspect | What it controls |
| --- | --- | --- |
| Market / FIX / Algo / Trace navigation | `App.tsx` | Work-area links, route choice and browser title |
| Startup and sample-data preview | `main.tsx`, `preview.ts` | Start the screen, load clearly labeled sample data |
| General spacing, colors and layout | `styles.css`, `shared/components/controls.css` | Overall presentation and common interaction styles |
| Setup step rail, review, start and reset | `simulation/setup/SetupWizard.tsx` | Setup progression and final review |
| Instrument search, selected list, file import and details popup | `simulation/setup/InstrumentStep.tsx` | Instrument selection and permitted metadata edits |
| Source-date calendar | `simulation/setup/TradingDatePicker.tsx` | Calendar choices and previous/next month buttons |
| Time-window chart, lists and slider | `simulation/setup/WindowStep.tsx` | The full-session slider and dropdowns set the visible chart range |
| Valid setup times and interval calculations | `simulation/setup/tradingWindow.ts` | Time conversion and bounds |
| Behavior chart, preset choice, advanced icon and parameter panel | `simulation/setup/BehaviorStep.tsx` | Reconstruction settings per instrument |
| Behavior preview calculation | `simulation/setup/trajectory.ts` | Example path between historical checkpoints |
| Watchlist, market chart, depth, freeze and market event buttons | `simulation/market/MarketView.tsx` | Live market page and completed-run controls |
| Checkpoint monitoring beneath market depth | `simulation/market/AnchorMonitor.tsx` | Per-instrument checkpoint outcomes and pages |
| Manual and algorithm sections | `orders/OrdersWorkspace.tsx` | Two-column composition and link to Trace |
| New / Modify / Cancel, TWAP, confirmations and run cards | `orders/TradingPanel.tsx` | Form state, submission, algorithm refresh and stop |
| Active order filtering and quantity preview | `orders/tradingRules.ts` | Latest accepted order identities and whole-batch split |
| FIX sessions, history, order search and vertical lifecycle | `fix-monitor/FixMonitor.tsx` | Monitoring views, selection and fill report IDs |
| Fill price chart and quantity bars | `fix-monitor/ExecutionPriceChart.tsx` | Plot all fills, including identical timestamps |
| Verification order search and the three evidence columns | `verification/OrderWorkbench.tsx` | Select one request and compare its evidence |
| Scheduled slices joining actual session orders | `fix-monitor/sessionOrders.ts` | Disabled future rows, reported order identity and duplicate prevention |
| Shared trading context and job refresh | `shared/hooks/useTradingData.ts` | Current run, time, settings and TWAP progress |
| Repeated verification refresh | `shared/hooks/useOrderEvidence.ts` | Counts, connection states, traces and errors |
| Market/control connections and updates | `shared/hooks/useBackend.ts` | Load service data and receive live updates |
| Shared workspace data and selected instrument | `shared/store/store.ts` | Current screen data and updates from services |
| Calling local services and turning replies into values | `shared/lib/api.ts` | Request destinations and response handling |
| Rupees, quantities, percentages and time labels | `shared/lib/format.ts` | Consistent displayed values |
| Readable order states and rejection reasons | `shared/lib/orderLabels.ts` | Translation from returned field values to labels |
| Shared price charts | `shared/components/Charts.tsx` | Chart creation, updates, markers and cleanup |
| Common tables | `shared/components/DataTable.tsx` | Column-header sorting and filters, pagination, disabled scheduled rows and scrolling |
| Instrument filter popup | `shared/components/InstrumentFilter.tsx` | Search and choose the current instrument |
| Search borders and icons | `shared/components/SearchField.tsx`, `shared/components/controls.css` | Shared search frame, neutral focus indication |
| Searchable active-order choice | `shared/components/SearchSelect.tsx` | Filtering, selection and keyboard navigation |
| TWAP start/end controls | `shared/components/TimeWindowPicker.tsx` | Future IST dropdowns and the whole-lot execution preview |
| Reusable tab headers | `shared/components/SectionTabs.tsx` | Selected tab, labels and keyboard behavior |
| Icon-only actions and their tooltips | `shared/components/IconButton.tsx` | Accessible name and hover/focus explanation |
| Informational help popup | `shared/components/InfoHelp.tsx` | Top-corner explanatory control |
| Ordinary popup shell and close button | `shared/components/Modal.tsx` | Title, description, focus and dismiss behavior |
| Popup action alignment | `shared/components/DialogActions.tsx`, `shared/components/controls.css` | Center a single action; space multiple actions |
| Buttons, labels, status badges, errors and confirmations | `shared/components/ui.tsx` | Common controls and consequential-action confirmation |
| Copy ID and copied feedback | `shared/components/CopyFeedback.tsx` | Clipboard action and visible result |
| Summary number blocks | `shared/components/Metric.tsx` | Number and its label |
| Advanced numeric settings | `shared/components/NumericParameter.tsx` | Bounds, slider and numeric entry |
| Setup review sections | `shared/components/ReviewCard.tsx` | Repeated review layout |
| Exact evidence field/value rows | `shared/components/KeyValueList.tsx` | Display returned values without losing their names |
| Shapes of values passed around the UI | `types.ts` | Names and required fields shared by screen files |

The local screen server's destination map is in `ui/vite.config.ts`. If a request reaches the wrong service, check this file before changing business behavior. UI checks are in neighboring `.test.ts` and `.test.tsx` files. `ui/src/test-setup.ts` supplies their simulated browser facilities.

## Backend map

For Java files below, the full path is the named module followed by `src/main/java/com/replayexchange/`, the indicated group, and the file. For example, `system-control: systemcontrol/service/SimulationSetupService.java` means `exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/SimulationSetupService.java`. The blueprint lists every full path.

| Symptom or targeted change | Owner and files |
| --- | --- |
| Launch, stop, cleanup, browser pages or service readiness | `scripts/workspace.py`; Windows entry buttons are `scripts/start.bat`, `stop.bat`, `cleanup.bat` |
| Downloaded price history or provider date errors | `exchange/yahoo-client/fetcher.py`, `main.py`; then system-control `systemcontrol/client/YahooHistoryClient.java` |
| Search catalogue or instrument identification | system-control `systemcontrol/service/InstrumentCatalogue.java` |
| Allowed source dates or holidays | system-control `systemcontrol/service/TradingHolidayCalendar.java` |
| Uploaded price file rejected | system-control `systemcontrol/service/CsvImportService.java` |
| Wrong selected instruments, source alignment or setup readiness | system-control `systemcontrol/service/SimulationSetupService.java`, `controller/SetupController.java` |
| Rupee/paise conversion | system-control `systemcontrol/service/PriceConversion.java`; common `common/codec/OrderCommandMapper.java` |
| Simulation start, freeze, resume, reset or end | system-control `systemcontrol/controller/ControlController.java`, `service/SimulationSetupService.java`, `service/clock/SimulationClockService.java` |
| Background order timing | system-control `systemcontrol/service/trading/SimulationScheduler.java`, `CommandPublisher.java` |
| Price path or background behavior | same trading folder: `ReplayPath.java`, `EventPath.java`, `LiquidityProvider.java`, `NoiseTrader.java`, `AnchorTrader.java`; settings in `exchange/config/trader-presets.yml` |
| Missing or wrong spreadsheet export | system-control `systemcontrol/service/reporting/ExcelExportService.java`, `EventLogRecorder.java`, `controller/ExportController.java` |
| Manual order fields or supported combinations | trading/order-service `trading/service/TradingService.java`, `dto/TradingOrder.java`, `controller/TradingController.java` |
| TWAP total, pieces or schedule | trading/order-service `trading/service/TwapPlan.java`; repeated sending, pause, stop and budget checks in `TradingService.java` |
| Verification timeout, incorrect PASS or missing evidence | trading/order-service `trading/service/OrderVerificationService.java`; exchange/order-verification `verification/service/evaluation/ExchangeStateEvaluator.java` |
| Incorrect outgoing order fields | trading/order-sdk `sdk/execution/OrderRequest.java`, `sdk/order/`, `sdk/client/OrderCommandEncoder.java` |
| Participant connection or returned report collection | trading/order-sdk `sdk/client/FixClient.java`; trading/order-service `trading/service/OrderVerificationService.java` |
| Expected report comparison | trading/order-sdk `sdk/execution/OrderEvaluator.java`, `ExpectedReport.java`, `OrderExpectation.java` |
| Exchange-side connections or incoming messages | order-gateway `ordergateway/service/OrderGatewayService.java`, `model/GatewaySession.java` |
| Wrong execution report field, version or report ID | order-gateway `ordergateway/service/FixReportService.java` |
| Missing connection status or raw messages | order-gateway `ordergateway/controller/GatewayStatusController.java`, `service/OrderGatewayService.java` |
| Wrong matching, partial fill, remaining shares or modification | matching-engine `matchingengine/service/OrderMatchingService.java` |
| Incorrect acceptance/rejection | matching-engine `matchingengine/service/validation/`; allowed rules in `exchange/config/compat-matrix.yml` |
| Rule not found or conflicting behavior at startup | matching-engine `matchingengine/service/workflow/OrderWorkflowCompiler.java`; selections in `exchange/config/order-profiles.yml` |
| IOC, FOK, expiry, triggers, hidden quantity or additional conditions | matching-engine `matchingengine/service/workflow/behavior/`; detailed examples in the order-lifecycles guide |
| Waiting-order priority or price levels | matching-engine `matchingengine/model/OrderBook.java`, `PriceLadder.java`, `PriceLevel.java`, `OrderRecord.java` |
| Triggered orders not waking | matching-engine `matchingengine/model/StopTriggerHeap.java` and the stop/trigger behaviors |
| Active order allocation or terminal history | matching-engine `matchingengine/repository/ActiveOrderPool.java`, `OrderHistoryRepository.java` |
| Trade value or average price arithmetic | matching-engine `matchingengine/service/calculation/TradeValueAccumulator.java` |
| Exchange inspection disagrees with history | matching-engine `matchingengine/service/ExchangeInspectionService.java`, `controller/EngineInspectionController.java` |
| Missing engine events | matching-engine `matchingengine/service/publication/EventPublisher.java`, `OrderProcessingLoop.java` |
| Garbled or missing cross-service fields | common `common/codec/`; both sender and reader must agree on field position and units |
| Missing shared run files or incompatible layouts | common `common/repository/sharedmemory/`, `common/config/SharedMemoryPaths.java` |
| Incorrect rule-file location or loading | common `common/config/ConfigurationFiles.java` |
| Chart or order history lags behind exchange | market-data `marketdata/service/EngineEventTailer.java`, `controller/websocket/ConflatedBroadcaster.java` |
| Wrong candles, depth or order totals | market-data `marketdata/repository/CandleAggregator.java`, `DepthSnapshotStore.java`, `OrderHistoryStore.java`, `SessionStatusStore.java` |
| FIX history search or a lifecycle result missing | market-data `marketdata/controller/FixHistoryController.java`, `repository/OrderHistoryStore.java` |
| Live browser stream disconnected | market-data `marketdata/controller/websocket/MarketWebSocketHandler.java`, `FixWebSocketHandler.java`, `SocketClients.java`, `WebSocketConfiguration.java` |
| Allowed connections, accounts or message versions | `exchange/config/fix-sessions.yml` |
| Rejection labels or message reason numbers | `exchange/config/reject-codes.yml`; readable UI names in `ui/src/shared/lib/orderLabels.ts` |

## Local service addresses and logs

These numbers identify local listening doors. The browser calls the UI server, which forwards requests to the owning service.

| Part | Local port | Launcher log under `runtime/logs/` |
| --- | --- | --- |
| Screen | 5173 | `ui.log` |
| Historical download helper | 8001 | `yahoo.log` |
| Simulation control | 8080 | `system-control.log` |
| Market data and FIX history | 8081 | `market-data.log` |
| Engine inspection | 8082 | `engine.log` |
| Order entry, TWAP and Verification | 8083 | `order-verification.log` (the launcher retains this older log name) |
| Exchange connection status | 8084 | `order-gateway.log` |
| Participant order connection | 9876 | `order-gateway.log` |

Logs are replaced at launch. Orders, schedules and simulation state are local to the run. Do not use yesterday's run ID as evidence for today's request.

## Useful checks

Run commands from the project root unless stated otherwise.

| Change | Check |
| --- | --- |
| Screen behavior | `npm --prefix ui test` |
| Screen builds and types agree | `npm --prefix ui run build` |
| Java business behavior and integration between its modules | `mvn verify` |
| Launcher routes and ownership rules | `python -m unittest discover -s scripts -p test_workspace.py` |
| Download formatting with controlled replies | `exchange/yahoo-client/.venv/Scripts/python -m unittest discover -s exchange/yahoo-client` |
| Real simulator order connection and verification | After packaging: `python exchange/integration-tests/verify_order_workbench.py` |
| Matching with controlled internal instructions | After packaging: `python exchange/integration-tests/verify_engine.py` |
| Clock and automatic background trading | After packaging: `python exchange/integration-tests/verify_engine.py --automatic` |
| Service behavior with a small stand-in engine | After packaging: `python exchange/integration-tests/verify_backend.py` |

The process checks start isolated local services and write their own evidence. Read their options before using them alongside an existing run. Passing finite checks does not establish every possible sequence of orders, network failures or long-running load. Download checks with controlled replies do not prove the external provider is available now.

## Desktop routes and panel ownership

App.tsx maps /exchange, /fix-dashboard, /order-dashboard and /trace; legacy bookmarks redirect. scripts/workspace.py opens those four URLs. Setup and Market use bounded viewport layouts in styles.css and shared/components/controls.css. Selected Instruments scrolls inside its table. Advanced occupies a separate 350 px column. The chart resizes horizontally. FIX and TWAP pagination share Pagination.tsx. Check twapWindow in tradingRules.ts for expired starts and planTwap for lot-aware previews. The market control strip occupies the centre column only. At both depth settings, inspect the scrollable checkpoint table and its pagination in AnchorMonitor.tsx. In Time Range, compare the handles and shaded boundaries with the full-session axis after resizing.

TradingPanel.tsx keeps New, Modify, Cancel and TWAP composers mounted so drafts survive dashboard tab switches. The Algo Orders runs list owns vertical overflow. FIX message copy uses horizontal text/action layout and lifecycle panels share the remaining viewport height. Trace follows the latest submission by default. OrderWorkbench.tsx keys its evidence panels by order ID so polling preserves the exchange state disclosure. Check SimulationClock.tsx for the common IST readout.

OrdersWorkspace.tsx combines failures from /api/trading and /api/verification. Check both endpoints if the connection alert persists. Individual command and TWAP errors remain separate.

For cash CSV checkpoint errors, compare every close in paise with the tick from CsvImportService.metadata. The supported ticks are 10, 5 and 1 paise. Keep the original prices when reproducing the issue.

Historical downloads require an exact NSE CM catalogue symbol/reference pair in SimulationSetupService. InstrumentCatalogue checks for the literal substring `EQ` in the original NSE cash symbol before stripping a trailing `-EQ`. It excludes BSE, indices and derivatives. CSV remains independent. SimulationScheduler.validateEventWindow rejects sessions of 15 minutes or less and events that cannot finish. Market reads configured event duration for matching button rules.
