# Blueprint: folders, files and functions

This is the complete guide to the project-owned files in this checkout. Names in backticks are exact search labels, so a reader can find the matching code. A class is a named group of data and actions. A function is one action; inputs are values supplied to it and outputs are what it gives back. Some actions instead change stored values, send a message or display a control. Small unnamed functions are identified by their source line and column.

The inventory excludes installed third-party packages, build outputs, temporary checks, logs, downloaded data, editor settings and version-control internals. These are generated or maintained outside the project source. In particular, node_modules, .venv, target, dist and runtime are not source modules. Java automatically supplies simple field readers and standard comparisons for data-record classes; these are not handwritten function bodies.

Use [the debugging guide](debugging-guide.md) to start from a screen symptom, [order lifecycles](order-lifecycles.md) to follow orders, or [algorithm development](algo-development.md) to add a strategy. The root and module READMEs explain business scope and how to run each part.

## How the parts cooperate

1. The screen asks simulation control to prepare instruments, history and a time window.
2. Simulation control starts the clock and background traders. The matching engine owns waiting orders and decides trades.
3. The trading service turns manual or algorithm decisions into ordinary participant orders. The gateway brings them into the exchange.
4. The gateway returns results, market-data updates the screens, and verification compares reports with fresh exchange evidence.
5. Shared code defines agreed values and reusable controls; page files arrange their own content.


Numbers called milliseconds are thousandths of a second. Exact code names remain in backticks as lookup labels. The [data-structures guide](data-structures.md) explains storage terms and their practical use.







## Every owned folder

- `docs/`: The five plain-language project guides.
- `exchange/`: Exchange-side services, shared settings and checks.
- `exchange/common/`: Source names for common.
- `exchange/common/src/`: The source files for this module.
- `exchange/common/src/main/`: Files used when the application runs.
- `exchange/common/src/main/java/`: Java source files.
- `exchange/common/src/main/java/com/`: Top of the shared Java naming tree.
- `exchange/common/src/main/java/com/replayexchange/`: Project Java names; the next folder identifies the owning module.
- `exchange/common/src/main/java/com/replayexchange/common/`: Source names for common.
- `exchange/common/src/main/java/com/replayexchange/common/codec/`: Read and write agreed message fields.
- `exchange/common/src/main/java/com/replayexchange/common/config/`: Load settings and connect required helpers.
- `exchange/common/src/main/java/com/replayexchange/common/enums/`: List the allowed named choices.
- `exchange/common/src/main/java/com/replayexchange/common/model/`: Describe orders, instruments or other business records.
- `exchange/common/src/main/java/com/replayexchange/common/repository/`: Keep and retrieve this module's saved or current values.
- `exchange/common/src/main/java/com/replayexchange/common/repository/sharedmemory/`: Read and write local run files shared by services.
- `exchange/common/src/test/`: Automated examples that check behavior.
- `exchange/common/src/test/java/`: Java source files.
- `exchange/common/src/test/java/com/`: Top of the shared Java naming tree.
- `exchange/common/src/test/java/com/replayexchange/`: Project Java names; the next folder identifies the owning module.
- `exchange/common/src/test/java/com/replayexchange/common/`: Source names for common.
- `exchange/config/`: Load settings and connect required helpers.
- `exchange/market-data/`: Files belonging to market-data. See its README and the entries below.
- `exchange/market-data/src/`: The source files for this module.
- `exchange/market-data/src/main/`: Files used when the application runs.
- `exchange/market-data/src/main/java/`: Java source files.
- `exchange/market-data/src/main/java/com/`: Top of the shared Java naming tree.
- `exchange/market-data/src/main/java/com/replayexchange/`: Project Java names; the next folder identifies the owning module.
- `exchange/market-data/src/main/java/com/replayexchange/marketdata/`: Source names for marketdata.
- `exchange/market-data/src/main/java/com/replayexchange/marketdata/controller/`: Receive requests and pass work to the responsible service.
- `exchange/market-data/src/main/java/com/replayexchange/marketdata/controller/websocket/`: Keep live browser connections and send updates.
- `exchange/market-data/src/main/java/com/replayexchange/marketdata/repository/`: Keep and retrieve this module's saved or current values.
- `exchange/market-data/src/main/java/com/replayexchange/marketdata/service/`: Carry out this module's business work.
- `exchange/market-data/src/main/resources/`: Settings loaded by the running Java service.
- `exchange/market-data/src/test/`: Automated examples that check behavior.
- `exchange/market-data/src/test/java/`: Java source files.
- `exchange/market-data/src/test/java/com/`: Top of the shared Java naming tree.
- `exchange/market-data/src/test/java/com/replayexchange/`: Project Java names; the next folder identifies the owning module.
- `exchange/market-data/src/test/java/com/replayexchange/marketdata/`: Source names for marketdata.
- `exchange/matching-engine/`: Files belonging to matching-engine. See its README and the entries below.
- `exchange/matching-engine/src/`: The source files for this module.
- `exchange/matching-engine/src/main/`: Files used when the application runs.
- `exchange/matching-engine/src/main/java/`: Java source files.
- `exchange/matching-engine/src/main/java/com/`: Top of the shared Java naming tree.
- `exchange/matching-engine/src/main/java/com/replayexchange/`: Project Java names; the next folder identifies the owning module.
- `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/`: Source names for matchingengine.
- `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/config/`: Load settings and connect required helpers.
- `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/controller/`: Receive requests and pass work to the responsible service.
- `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/model/`: Describe orders, instruments or other business records.
- `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/repository/`: Keep and retrieve this module's saved or current values.
- `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/`: Carry out this module's business work.
- `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/calculation/`: Precise trade calculations.
- `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/publication/`: Publish exchange results.
- `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/validation/`: Checks before accepting an order.
- `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/`: Choose and execute an order's processing steps.
- `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/`: Individual order rules.
- `exchange/matching-engine/src/main/resources/`: Settings loaded by the running Java service.
- `exchange/matching-engine/src/test/`: Automated examples that check behavior.
- `exchange/matching-engine/src/test/java/`: Java source files.
- `exchange/matching-engine/src/test/java/com/`: Top of the shared Java naming tree.
- `exchange/matching-engine/src/test/java/com/replayexchange/`: Project Java names; the next folder identifies the owning module.
- `exchange/matching-engine/src/test/java/com/replayexchange/customflow/`: Source names for customflow.
- `exchange/matching-engine/src/test/java/com/replayexchange/matchingengine/`: Source names for matchingengine.
- `exchange/order-gateway/`: Files belonging to order-gateway. See its README and the entries below.
- `exchange/order-gateway/src/`: The source files for this module.
- `exchange/order-gateway/src/main/`: Files used when the application runs.
- `exchange/order-gateway/src/main/java/`: Java source files.
- `exchange/order-gateway/src/main/java/com/`: Top of the shared Java naming tree.
- `exchange/order-gateway/src/main/java/com/replayexchange/`: Project Java names; the next folder identifies the owning module.
- `exchange/order-gateway/src/main/java/com/replayexchange/ordergateway/`: Source names for ordergateway.
- `exchange/order-gateway/src/main/java/com/replayexchange/ordergateway/controller/`: Receive requests and pass work to the responsible service.
- `exchange/order-gateway/src/main/java/com/replayexchange/ordergateway/model/`: Describe orders, instruments or other business records.
- `exchange/order-gateway/src/main/java/com/replayexchange/ordergateway/service/`: Carry out this module's business work.
- `exchange/order-gateway/src/main/resources/`: Settings loaded by the running Java service.
- `exchange/order-verification/`: Files belonging to order-verification. See its README and the entries below.
- `exchange/order-verification/src/`: The source files for this module.
- `exchange/order-verification/src/main/`: Files used when the application runs.
- `exchange/order-verification/src/main/java/`: Java source files.
- `exchange/order-verification/src/main/java/com/`: Top of the shared Java naming tree.
- `exchange/order-verification/src/main/java/com/replayexchange/`: Project Java names; the next folder identifies the owning module.
- `exchange/order-verification/src/main/java/com/replayexchange/verification/`: Compare sent requests, exchange evidence and returned reports.
- `exchange/order-verification/src/main/java/com/replayexchange/verification/service/`: Carry out this module's business work.
- `exchange/order-verification/src/main/java/com/replayexchange/verification/service/evaluation/`: Check whether recorded exchange evidence agrees with results.
- `exchange/order-verification/src/test/`: Automated examples that check behavior.
- `exchange/order-verification/src/test/java/`: Java source files.
- `exchange/order-verification/src/test/java/com/`: Top of the shared Java naming tree.
- `exchange/order-verification/src/test/java/com/replayexchange/`: Project Java names; the next folder identifies the owning module.
- `exchange/order-verification/src/test/java/com/replayexchange/verification/`: Compare sent requests, exchange evidence and returned reports.
- `exchange/integration-tests/`: Windows startup, shutdown and cleanup commands, plus their checks.
- `exchange/system-control/`: Files belonging to system-control. See its README and the entries below.
- `exchange/system-control/src/`: The source files for this module.
- `exchange/system-control/src/main/`: Files used when the application runs.
- `exchange/system-control/src/main/java/`: Java source files.
- `exchange/system-control/src/main/java/com/`: Top of the shared Java naming tree.
- `exchange/system-control/src/main/java/com/replayexchange/`: Project Java names; the next folder identifies the owning module.
- `exchange/system-control/src/main/java/com/replayexchange/systemcontrol/`: Source names for systemcontrol.
- `exchange/system-control/src/main/java/com/replayexchange/systemcontrol/client/`: Communicate with another part of the application.
- `exchange/system-control/src/main/java/com/replayexchange/systemcontrol/controller/`: Receive requests and pass work to the responsible service.
- `exchange/system-control/src/main/java/com/replayexchange/systemcontrol/dto/`: Describe values carried in a request or reply.
- `exchange/system-control/src/main/java/com/replayexchange/systemcontrol/model/`: Describe orders, instruments or other business records.
- `exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/`: Carry out this module's business work.
- `exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/clock/`: Advance and freeze simulated time.
- `exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/reporting/`: Record events and prepare spreadsheet reports.
- `exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/trading/`: Participant-side order building, sending, scheduling and checking.
- `exchange/system-control/src/main/resources/`: Settings loaded by the running Java service.
- `exchange/system-control/src/test/`: Automated examples that check behavior.
- `exchange/system-control/src/test/java/`: Java source files.
- `exchange/system-control/src/test/java/com/`: Top of the shared Java naming tree.
- `exchange/system-control/src/test/java/com/replayexchange/`: Project Java names; the next folder identifies the owning module.
- `exchange/system-control/src/test/java/com/replayexchange/systemcontrol/`: Source names for systemcontrol.
- `exchange/yahoo-client/`: Files belonging to yahoo-client. See its README and the entries below.
- `scripts/`: Windows startup, shutdown and cleanup commands, plus their checks.
- `trading/`: Participant-side order building, sending, scheduling and checking.
- `trading/order-sdk/`: Files belonging to order-sdk. See its README and the entries below.
- `trading/order-sdk/src/`: The source files for this module.
- `trading/order-sdk/src/main/`: Files used when the application runs.
- `trading/order-sdk/src/main/java/`: Java source files.
- `trading/order-sdk/src/main/java/com/`: Top of the shared Java naming tree.
- `trading/order-sdk/src/main/java/com/replayexchange/`: Project Java names; the next folder identifies the owning module.
- `trading/order-sdk/src/main/java/com/replayexchange/sdk/`: Source names for sdk.
- `trading/order-sdk/src/main/java/com/replayexchange/sdk/client/`: Communicate with another part of the application.
- `trading/order-sdk/src/main/java/com/replayexchange/sdk/execution/`: Build order requests and check their returned results.
- `trading/order-sdk/src/main/java/com/replayexchange/sdk/order/`: The action, price and lifetime building blocks.
- `trading/order-sdk/src/test/`: Automated examples that check behavior.
- `trading/order-sdk/src/test/java/`: Java source files.
- `trading/order-sdk/src/test/java/com/`: Top of the shared Java naming tree.
- `trading/order-sdk/src/test/java/com/replayexchange/`: Project Java names; the next folder identifies the owning module.
- `trading/order-sdk/src/test/java/com/replayexchange/sdk/`: Source names for sdk.
- `trading/order-service/`: Files belonging to order-service. See its README and the entries below.
- `trading/order-service/src/`: The source files for this module.
- `trading/order-service/src/main/`: Files used when the application runs.
- `trading/order-service/src/main/java/`: Java source files.
- `trading/order-service/src/main/java/com/`: Top of the shared Java naming tree.
- `trading/order-service/src/main/java/com/replayexchange/`: Project Java names; the next folder identifies the owning module.
- `trading/order-service/src/main/java/com/replayexchange/trading/`: Participant-side order building, sending, scheduling and checking.
- `trading/order-service/src/main/java/com/replayexchange/trading/controller/`: Receive requests and pass work to the responsible service.
- `trading/order-service/src/main/java/com/replayexchange/trading/dto/`: Describe values carried in a request or reply.
- `trading/order-service/src/main/java/com/replayexchange/trading/service/`: Carry out this module's business work.
- `trading/order-service/src/main/resources/`: Settings loaded by the running Java service.
- `trading/order-service/src/test/`: Automated examples that check behavior.
- `trading/order-service/src/test/java/`: Java source files.
- `trading/order-service/src/test/java/com/`: Top of the shared Java naming tree.
- `trading/order-service/src/test/java/com/replayexchange/`: Project Java names; the next folder identifies the owning module.
- `trading/order-service/src/test/java/com/replayexchange/trading/`: Participant-side order building, sending, scheduling and checking.
- `trading/order-service/src/test/java/com/replayexchange/trading/service/`: Carry out this module's business work.
- `ui/`: Browser screens and their build settings.
- `ui/src/`: The source files for this module.
- `ui/src/fix-monitor/`: Connection, order history and fill monitoring.
- `ui/src/orders/`: Manual order entry and algorithm controls.
- `ui/src/shared/`: Reusable screen controls, data connections and formatting.
- `ui/src/shared/components/`: Reusable visible controls and repeated presentation.
- `ui/src/shared/hooks/`: Reusable screen-data loading and update behavior.
- `ui/src/shared/lib/`: Formatting and request helpers.
- `ui/src/shared/store/`: The shared current screen data.
- `ui/src/simulation/`: Setup and live market screens.
- `ui/src/simulation/market/`: Monitor the running or completed simulation.
- `ui/src/simulation/setup/`: Prepare instruments, time window and background trading.
- `ui/src/verification/`: Compare sent requests, exchange evidence and returned reports.

## Every owned file and its operations

### `.gitattributes`

[Open file](../.gitattributes)

Settings or presentation for .gitattributes.

No handwritten classes or functions.

### `.gitignore`

[Open file](../.gitignore)

Settings or presentation for .gitignore.

No handwritten classes or functions.

### `docs/algo-development.md`

[Open file](../docs/algo-development.md)

Plain-language guide: algo-development.

No handwritten classes or functions.

### `docs/blueprint.md`

[Open file](../docs/blueprint.md)

Plain-language guide: blueprint.

No handwritten classes or functions.

### `docs/data-structures.md`

[Open file](../docs/data-structures.md)

Plain-language guide: data-structures.

No handwritten classes or functions.

### `docs/debugging-guide.md`

[Open file](../docs/debugging-guide.md)

Plain-language guide: debugging-guide.

No handwritten classes or functions.

### `docs/order-lifecycles.md`

[Open file](../docs/order-lifecycles.md)

Plain-language guide: order-lifecycles.

No handwritten classes or functions.

### `exchange/common/pom.xml`

[Open file](../exchange/common/pom.xml)

Settings or presentation for pom.

No handwritten classes or functions.

### `exchange/common/README.md`

[Open file](../exchange/common/README.md)

Business purpose, scope, connections and usage.

No handwritten classes or functions.

### `exchange/common/src/main/java/com/replayexchange/common/codec/ControlCommandCodec.java`

[Open file](../exchange/common/src/main/java/com/replayexchange/common/codec/ControlCommandCodec.java)

Named definitions:

- `ControlCommandCodec` (line 11): Version-one ControlCommandCodec layout. Encode into caller-owned storage; all offsets are relative to the record. /

#### `ControlCommandCodec.ControlCommandCodec`

Source: [line 22](../exchange/common/src/main/java/com/replayexchange/common/codec/ControlCommandCodec.java#L22).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Prevents instances of this shared utility; callers use its named operations directly.

#### `ControlCommandCodec.encode`

Source: [line 38](../exchange/common/src/main/java/com/replayexchange/common/codec/ControlCommandCodec.java#L38).

**Inputs:** `buffer`: caller-owned target; `offset`: record start; `commandType`: shared commandType value; `instrumentIdx`: shared instrumentIdx value; `timestampMs`: shared timestampMs value; `lowerBand`: shared lowerBand value; `upperBand`: shared upperBand value; `referenceClose`: shared referenceClose value; `correlationId`: shared correlationId value.

**Output:** encoded bytes.

**Steps:**

1. Encode all fields after clearing padding. Returns the fixed record length.

#### `ControlCommandCodec.commandType`

Source: [line 66](../exchange/common/src/main/java/com/replayexchange/common/codec/ControlCommandCodec.java#L66).

**Inputs:** `buffer`: source; `offset`: record start.

**Output:** field value.

**Steps:**

1. Locate the command type field at its agreed position in the supplied message.
2. Read and return that field using the agreed number format.

#### `ControlCommandCodec.instrumentIdx`

Source: [line 77](../exchange/common/src/main/java/com/replayexchange/common/codec/ControlCommandCodec.java#L77).

**Inputs:** `buffer`: source; `offset`: record start.

**Output:** field value.

**Steps:**

1. Locate the instrument position in the selected list field at its agreed position in the supplied message.
2. Read and return that field using the agreed number format.

#### `ControlCommandCodec.timestampMs`

Source: [line 88](../exchange/common/src/main/java/com/replayexchange/common/codec/ControlCommandCodec.java#L88).

**Inputs:** `buffer`: source; `offset`: record start.

**Output:** field value.

**Steps:**

1. Locate the time in thousandths of a second field at its agreed position in the supplied message.
2. Read and return that field using the agreed number format.

#### `ControlCommandCodec.lowerBand`

Source: [line 99](../exchange/common/src/main/java/com/replayexchange/common/codec/ControlCommandCodec.java#L99).

**Inputs:** `buffer`: source; `offset`: record start.

**Output:** field value.

**Steps:**

1. Locate the lower band field at its agreed position in the supplied message.
2. Read and return that field using the agreed number format.

#### `ControlCommandCodec.upperBand`

Source: [line 110](../exchange/common/src/main/java/com/replayexchange/common/codec/ControlCommandCodec.java#L110).

**Inputs:** `buffer`: source; `offset`: record start.

**Output:** field value.

**Steps:**

1. Locate the upper band field at its agreed position in the supplied message.
2. Read and return that field using the agreed number format.

#### `ControlCommandCodec.referenceClose`

Source: [line 121](../exchange/common/src/main/java/com/replayexchange/common/codec/ControlCommandCodec.java#L121).

**Inputs:** `buffer`: source; `offset`: record start.

**Output:** field value.

**Steps:**

1. Locate the reference close field at its agreed position in the supplied message.
2. Read and return that field using the agreed number format.

#### `ControlCommandCodec.correlationId`

Source: [line 132](../exchange/common/src/main/java/com/replayexchange/common/codec/ControlCommandCodec.java#L132).

**Inputs:** `buffer`: source; `offset`: record start.

**Output:** field value.

**Steps:**

1. Locate the correlation id field at its agreed position in the supplied message.
2. Read and return that field using the agreed number format.

### `exchange/common/src/main/java/com/replayexchange/common/codec/DepthCodec.java`

[Open file](../exchange/common/src/main/java/com/replayexchange/common/codec/DepthCodec.java)

Named definitions:

- `DepthCodec` (line 8): Atomic top-ten saved view: header plus ten bid and ten ask price/quantity/count triples.

#### `DepthCodec.header`

Source: [line 19](../exchange/common/src/main/java/com/replayexchange/common/codec/DepthCodec.java#L19).

**Inputs:** `buffer`: target; `instrument`: index; `time`: milliseconds since 1970; `sequence`: global engine sequence.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Write header; caller fills levels before transmission.

#### `DepthCodec.level`

Source: [line 36](../exchange/common/src/main/java/com/replayexchange/common/codec/DepthCodec.java#L36).

**Inputs:** `buffer`: target; `isBid`: side; `level`: zero-based level; `price`: paise; `quantity`: displayed units; `count`: orders.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Set one level.

#### `DepthCodec.number`

Source: [line 52](../exchange/common/src/main/java/com/replayexchange/common/codec/DepthCodec.java#L52).

**Inputs:** `buffer`: source; `offset`: absolute offset.

**Output:** value.

**Steps:**

1. Locate the number field at its agreed position in the supplied message.
2. Read and return that field using the agreed number format.

### `exchange/common/src/main/java/com/replayexchange/common/codec/ExecutionEventCodec.java`

[Open file](../exchange/common/src/main/java/com/replayexchange/common/codec/ExecutionEventCodec.java)

Named definitions:

- `ExecutionEventCodec` (line 11): Version-one ExecutionEventCodec layout. Encode into caller-owned storage; all offsets are relative to the record. /

#### `ExecutionEventCodec.ExecutionEventCodec`

Source: [line 23](../exchange/common/src/main/java/com/replayexchange/common/codec/ExecutionEventCodec.java#L23).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Prevents instances of this shared utility; callers use its named operations directly.

#### `ExecutionEventCodec.encode`

Source: [line 50](../exchange/common/src/main/java/com/replayexchange/common/codec/ExecutionEventCodec.java#L50).

**Inputs:** `buffer`: caller-owned target; `offset`: record start; `eventType`: shared eventType value; `sessionId`: shared sessionId value; `instrumentIdx`: shared instrumentIdx value; `execType`: shared execType value; `ordStatus`: shared ordStatus value; `rejectCode`: shared rejectCode value; `orderId`: shared orderId value; `clOrdIdHash`: shared clOrdIdHash value; `origClOrdIdHash`: shared origClOrdIdHash value; `execId`: shared execId value; `lastQty`: shared lastQty value; `lastPx`: shared lastPx value; `cumQty`: shared cumQty value; `leavesQty`: shared leavesQty value; `avgPx`: shared avgPx value; `simTimeMs`: shared simTimeMs value; `sequence`: shared sequence value; `tradeId`: shared tradeId value.

**Output:** encoded bytes.

**Steps:**

1. Encode all fields after clearing padding. Returns the fixed record length.

#### `ExecutionEventCodec.eventType`

Source: [line 100](../exchange/common/src/main/java/com/replayexchange/common/codec/ExecutionEventCodec.java#L100).

**Inputs:** `buffer`: source; `offset`: record start.

**Output:** field value.

**Steps:**

1. Locate the event type field at its agreed position in the supplied message.
2. Read and return that field using the agreed number format.

#### `ExecutionEventCodec.sessionId`

Source: [line 111](../exchange/common/src/main/java/com/replayexchange/common/codec/ExecutionEventCodec.java#L111).

**Inputs:** `buffer`: source; `offset`: record start.

**Output:** field value.

**Steps:**

1. Locate the session id field at its agreed position in the supplied message.
2. Read and return that field using the agreed number format.

#### `ExecutionEventCodec.instrumentIdx`

Source: [line 122](../exchange/common/src/main/java/com/replayexchange/common/codec/ExecutionEventCodec.java#L122).

**Inputs:** `buffer`: source; `offset`: record start.

**Output:** field value.

**Steps:**

1. Locate the instrument position in the selected list field at its agreed position in the supplied message.
2. Read and return that field using the agreed number format.

#### `ExecutionEventCodec.execType`

Source: [line 133](../exchange/common/src/main/java/com/replayexchange/common/codec/ExecutionEventCodec.java#L133).

**Inputs:** `buffer`: source; `offset`: record start.

**Output:** field value.

**Steps:**

1. Locate the result kind field at its agreed position in the supplied message.
2. Read and return that field using the agreed number format.

#### `ExecutionEventCodec.ordStatus`

Source: [line 144](../exchange/common/src/main/java/com/replayexchange/common/codec/ExecutionEventCodec.java#L144).

**Inputs:** `buffer`: source; `offset`: record start.

**Output:** field value.

**Steps:**

1. Locate the order status field at its agreed position in the supplied message.
2. Read and return that field using the agreed number format.

#### `ExecutionEventCodec.rejectCode`

Source: [line 155](../exchange/common/src/main/java/com/replayexchange/common/codec/ExecutionEventCodec.java#L155).

**Inputs:** `buffer`: source; `offset`: record start.

**Output:** field value.

**Steps:**

1. Locate the reject code field at its agreed position in the supplied message.
2. Read and return that field using the agreed number format.

#### `ExecutionEventCodec.orderId`

Source: [line 166](../exchange/common/src/main/java/com/replayexchange/common/codec/ExecutionEventCodec.java#L166).

**Inputs:** `buffer`: source; `offset`: record start.

**Output:** field value.

**Steps:**

1. Locate the order id field at its agreed position in the supplied message.
2. Read and return that field using the agreed number format.

#### `ExecutionEventCodec.clOrdIdHash`

Source: [line 177](../exchange/common/src/main/java/com/replayexchange/common/codec/ExecutionEventCodec.java#L177).

**Inputs:** `buffer`: source; `offset`: record start.

**Output:** field value.

**Steps:**

1. Locate the stored client request key field at its agreed position in the supplied message.
2. Read and return that field using the agreed number format.

#### `ExecutionEventCodec.origClOrdIdHash`

Source: [line 188](../exchange/common/src/main/java/com/replayexchange/common/codec/ExecutionEventCodec.java#L188).

**Inputs:** `buffer`: source; `offset`: record start.

**Output:** field value.

**Steps:**

1. Locate the stored original request key field at its agreed position in the supplied message.
2. Read and return that field using the agreed number format.

#### `ExecutionEventCodec.execId`

Source: [line 199](../exchange/common/src/main/java/com/replayexchange/common/codec/ExecutionEventCodec.java#L199).

**Inputs:** `buffer`: source; `offset`: record start.

**Output:** field value.

**Steps:**

1. Locate the execution report ID field at its agreed position in the supplied message.
2. Read and return that field using the agreed number format.

#### `ExecutionEventCodec.lastQty`

Source: [line 210](../exchange/common/src/main/java/com/replayexchange/common/codec/ExecutionEventCodec.java#L210).

**Inputs:** `buffer`: source; `offset`: record start.

**Output:** field value.

**Steps:**

1. Locate the quantity of this fill field at its agreed position in the supplied message.
2. Read and return that field using the agreed number format.

#### `ExecutionEventCodec.lastPx`

Source: [line 221](../exchange/common/src/main/java/com/replayexchange/common/codec/ExecutionEventCodec.java#L221).

**Inputs:** `buffer`: source; `offset`: record start.

**Output:** field value.

**Steps:**

1. Locate the price of this fill field at its agreed position in the supplied message.
2. Read and return that field using the agreed number format.

#### `ExecutionEventCodec.cumQty`

Source: [line 232](../exchange/common/src/main/java/com/replayexchange/common/codec/ExecutionEventCodec.java#L232).

**Inputs:** `buffer`: source; `offset`: record start.

**Output:** field value.

**Steps:**

1. Locate the quantity already traded field at its agreed position in the supplied message.
2. Read and return that field using the agreed number format.

#### `ExecutionEventCodec.leavesQty`

Source: [line 243](../exchange/common/src/main/java/com/replayexchange/common/codec/ExecutionEventCodec.java#L243).

**Inputs:** `buffer`: source; `offset`: record start.

**Output:** field value.

**Steps:**

1. Locate the remaining quantity field at its agreed position in the supplied message.
2. Read and return that field using the agreed number format.

#### `ExecutionEventCodec.avgPx`

Source: [line 254](../exchange/common/src/main/java/com/replayexchange/common/codec/ExecutionEventCodec.java#L254).

**Inputs:** `buffer`: source; `offset`: record start.

**Output:** field value.

**Steps:**

1. Locate the average traded price field at its agreed position in the supplied message.
2. Read and return that field using the agreed number format.

#### `ExecutionEventCodec.simTimeMs`

Source: [line 265](../exchange/common/src/main/java/com/replayexchange/common/codec/ExecutionEventCodec.java#L265).

**Inputs:** `buffer`: source; `offset`: record start.

**Output:** field value.

**Steps:**

1. Locate the simulated time in thousandths of a second field at its agreed position in the supplied message.
2. Read and return that field using the agreed number format.

#### `ExecutionEventCodec.sequence`

Source: [line 276](../exchange/common/src/main/java/com/replayexchange/common/codec/ExecutionEventCodec.java#L276).

**Inputs:** `buffer`: source; `offset`: record start.

**Output:** field value.

**Steps:**

1. Locate the sequence field at its agreed position in the supplied message.
2. Read and return that field using the agreed number format.

#### `ExecutionEventCodec.tradeId`

Source: [line 287](../exchange/common/src/main/java/com/replayexchange/common/codec/ExecutionEventCodec.java#L287).

**Inputs:** `buffer`: source; `offset`: record start.

**Output:** field value.

**Steps:**

1. Locate the trade id field at its agreed position in the supplied message.
2. Read and return that field using the agreed number format.

### `exchange/common/src/main/java/com/replayexchange/common/codec/ExecutionInstructions.java`

[Open file](../exchange/common/src/main/java/com/replayexchange/common/codec/ExecutionInstructions.java)

Named definitions:

- `ExecutionInstructions` (line 6): Stable bit assignments shared by the gateway and engine; FIX characters are not bit positions. /

#### `ExecutionInstructions.ExecutionInstructions`

Source: [line 10](../exchange/common/src/main/java/com/replayexchange/common/codec/ExecutionInstructions.java#L10).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Prevents instances of this shared utility; callers use its named operations directly.

#### `ExecutionInstructions.bit`

Source: [line 19](../exchange/common/src/main/java/com/replayexchange/common/codec/ExecutionInstructions.java#L19).

**Inputs:** `character`: FIX ExecInst character.

**Output:** bit mask.

**Steps:**

1. Resolve a wire character to its protocol bit.

#### `ExecutionInstructions.has`

Source: [line 32](../exchange/common/src/main/java/com/replayexchange/common/codec/ExecutionInstructions.java#L32).

**Inputs:** `flags`: encoded mask; `character`: flag.

**Output:** present.

**Steps:**

1. Test a flag without allocating.

#### `ExecutionInstructions.accountId`

Source: [line 42](../exchange/common/src/main/java/com/replayexchange/common/codec/ExecutionInstructions.java#L42).

**Inputs:** `account`: configured account.

**Output:** positive FNV-1a identifier; gateway must check collisions at startup.

**Steps:**

1. Compute stable account identity from configured ASCII text.

### `exchange/common/src/main/java/com/replayexchange/common/codec/OptionalOrderFields.java`

[Open file](../exchange/common/src/main/java/com/replayexchange/common/codec/OptionalOrderFields.java)

Named definitions:

- `OptionalOrderFields` (line 4): Presence bits distinguish an absent optional FIX tag from an explicitly supplied zero.

#### `OptionalOrderFields.OptionalOrderFields`

Source: [line 13](../exchange/common/src/main/java/com/replayexchange/common/codec/OptionalOrderFields.java#L13).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Prevents instances of this shared utility; callers use its named operations directly.

### `exchange/common/src/main/java/com/replayexchange/common/codec/OrderCommandCodec.java`

[Open file](../exchange/common/src/main/java/com/replayexchange/common/codec/OrderCommandCodec.java)

Named definitions:

- `OrderCommandCodec` (line 11): Version-one OrderCommandCodec layout. Encode into caller-owned storage; all offsets are relative to the record. /

#### `OrderCommandCodec.OrderCommandCodec`

Source: [line 22](../exchange/common/src/main/java/com/replayexchange/common/codec/OrderCommandCodec.java#L22).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Prevents instances of this shared utility; callers use its named operations directly.

#### `OrderCommandCodec.encode`

Source: [line 50](../exchange/common/src/main/java/com/replayexchange/common/codec/OrderCommandCodec.java#L50).

**Inputs:** `buffer`: caller-owned target; `offset`: record start; `commandType`: shared commandType value; `sessionId`: shared sessionId value; `instrumentIdx`: shared instrumentIdx value; `side`: shared side value; `ordType`: shared ordType value; `tif`: shared tif value; `clOrdIdHash`: shared clOrdIdHash value; `origClOrdIdHash`: shared origClOrdIdHash value; `qty`: shared qty value; `price`: shared price value; `stopPx`: shared stopPx value; `maxFloor`: shared maxFloor value; `execInstBitmask`: shared execInstBitmask value; `timestampMs`: shared timestampMs value; `minQty`: shared minQty value; `expireTimeMs`: shared expireTimeMs value; `accountId`: shared accountId value; `pegOffset`: shared pegOffset value; `presenceMask`: shared presenceMask value.

**Output:** encoded bytes.

**Steps:**

1. Encode all fields after clearing padding. Returns the fixed record length.

#### `OrderCommandCodec.commandType`

Source: [line 102](../exchange/common/src/main/java/com/replayexchange/common/codec/OrderCommandCodec.java#L102).

**Inputs:** `buffer`: source; `offset`: record start.

**Output:** field value.

**Steps:**

1. Locate the command type field at its agreed position in the supplied message.
2. Read and return that field using the agreed number format.

#### `OrderCommandCodec.sessionId`

Source: [line 113](../exchange/common/src/main/java/com/replayexchange/common/codec/OrderCommandCodec.java#L113).

**Inputs:** `buffer`: source; `offset`: record start.

**Output:** field value.

**Steps:**

1. Locate the session id field at its agreed position in the supplied message.
2. Read and return that field using the agreed number format.

#### `OrderCommandCodec.instrumentIdx`

Source: [line 124](../exchange/common/src/main/java/com/replayexchange/common/codec/OrderCommandCodec.java#L124).

**Inputs:** `buffer`: source; `offset`: record start.

**Output:** field value.

**Steps:**

1. Locate the instrument position in the selected list field at its agreed position in the supplied message.
2. Read and return that field using the agreed number format.

#### `OrderCommandCodec.side`

Source: [line 135](../exchange/common/src/main/java/com/replayexchange/common/codec/OrderCommandCodec.java#L135).

**Inputs:** `buffer`: source; `offset`: record start.

**Output:** field value.

**Steps:**

1. Locate the side field at its agreed position in the supplied message.
2. Read and return that field using the agreed number format.

#### `OrderCommandCodec.ordType`

Source: [line 146](../exchange/common/src/main/java/com/replayexchange/common/codec/OrderCommandCodec.java#L146).

**Inputs:** `buffer`: source; `offset`: record start.

**Output:** field value.

**Steps:**

1. Locate the ord type field at its agreed position in the supplied message.
2. Read and return that field using the agreed number format.

#### `OrderCommandCodec.tif`

Source: [line 157](../exchange/common/src/main/java/com/replayexchange/common/codec/OrderCommandCodec.java#L157).

**Inputs:** `buffer`: source; `offset`: record start.

**Output:** field value.

**Steps:**

1. Locate the lifetime field at its agreed position in the supplied message.
2. Read and return that field using the agreed number format.

#### `OrderCommandCodec.clOrdIdHash`

Source: [line 168](../exchange/common/src/main/java/com/replayexchange/common/codec/OrderCommandCodec.java#L168).

**Inputs:** `buffer`: source; `offset`: record start.

**Output:** field value.

**Steps:**

1. Locate the stored client request key field at its agreed position in the supplied message.
2. Read and return that field using the agreed number format.

#### `OrderCommandCodec.origClOrdIdHash`

Source: [line 179](../exchange/common/src/main/java/com/replayexchange/common/codec/OrderCommandCodec.java#L179).

**Inputs:** `buffer`: source; `offset`: record start.

**Output:** field value.

**Steps:**

1. Locate the stored original request key field at its agreed position in the supplied message.
2. Read and return that field using the agreed number format.

#### `OrderCommandCodec.qty`

Source: [line 190](../exchange/common/src/main/java/com/replayexchange/common/codec/OrderCommandCodec.java#L190).

**Inputs:** `buffer`: source; `offset`: record start.

**Output:** field value.

**Steps:**

1. Locate the quantity field at its agreed position in the supplied message.
2. Read and return that field using the agreed number format.

#### `OrderCommandCodec.price`

Source: [line 201](../exchange/common/src/main/java/com/replayexchange/common/codec/OrderCommandCodec.java#L201).

**Inputs:** `buffer`: source; `offset`: record start.

**Output:** field value.

**Steps:**

1. Locate the price field at its agreed position in the supplied message.
2. Read and return that field using the agreed number format.

#### `OrderCommandCodec.stopPx`

Source: [line 212](../exchange/common/src/main/java/com/replayexchange/common/codec/OrderCommandCodec.java#L212).

**Inputs:** `buffer`: source; `offset`: record start.

**Output:** field value.

**Steps:**

1. Locate the stop px field at its agreed position in the supplied message.
2. Read and return that field using the agreed number format.

#### `OrderCommandCodec.maxFloor`

Source: [line 223](../exchange/common/src/main/java/com/replayexchange/common/codec/OrderCommandCodec.java#L223).

**Inputs:** `buffer`: source; `offset`: record start.

**Output:** field value.

**Steps:**

1. Locate the max floor field at its agreed position in the supplied message.
2. Read and return that field using the agreed number format.

#### `OrderCommandCodec.execInstBitmask`

Source: [line 234](../exchange/common/src/main/java/com/replayexchange/common/codec/OrderCommandCodec.java#L234).

**Inputs:** `buffer`: source; `offset`: record start.

**Output:** field value.

**Steps:**

1. Locate the exec inst bitmask field at its agreed position in the supplied message.
2. Read and return that field using the agreed number format.

#### `OrderCommandCodec.timestampMs`

Source: [line 245](../exchange/common/src/main/java/com/replayexchange/common/codec/OrderCommandCodec.java#L245).

**Inputs:** `buffer`: source; `offset`: record start.

**Output:** field value.

**Steps:**

1. Locate the time in thousandths of a second field at its agreed position in the supplied message.
2. Read and return that field using the agreed number format.

#### `OrderCommandCodec.minQty`

Source: [line 256](../exchange/common/src/main/java/com/replayexchange/common/codec/OrderCommandCodec.java#L256).

**Inputs:** `buffer`: source; `offset`: record start.

**Output:** field value.

**Steps:**

1. Locate the min qty field at its agreed position in the supplied message.
2. Read and return that field using the agreed number format.

#### `OrderCommandCodec.expireTimeMs`

Source: [line 267](../exchange/common/src/main/java/com/replayexchange/common/codec/OrderCommandCodec.java#L267).

**Inputs:** `buffer`: source; `offset`: record start.

**Output:** field value.

**Steps:**

1. Locate the expire time ms field at its agreed position in the supplied message.
2. Read and return that field using the agreed number format.

#### `OrderCommandCodec.accountId`

Source: [line 278](../exchange/common/src/main/java/com/replayexchange/common/codec/OrderCommandCodec.java#L278).

**Inputs:** `buffer`: source; `offset`: record start.

**Output:** field value.

**Steps:**

1. Locate the account id field at its agreed position in the supplied message.
2. Read and return that field using the agreed number format.

#### `OrderCommandCodec.pegOffset`

Source: [line 289](../exchange/common/src/main/java/com/replayexchange/common/codec/OrderCommandCodec.java#L289).

**Inputs:** `buffer`: source; `offset`: record start.

**Output:** field value.

**Steps:**

1. Locate the peg offset field at its agreed position in the supplied message.
2. Read and return that field using the agreed number format.

#### `OrderCommandCodec.presenceMask`

Source: [line 300](../exchange/common/src/main/java/com/replayexchange/common/codec/OrderCommandCodec.java#L300).

**Inputs:** `buffer`: source; `offset`: record start.

**Output:** field value.

**Steps:**

1. Locate the presence mask field at its agreed position in the supplied message.
2. Read and return that field using the agreed number format.

### `exchange/common/src/main/java/com/replayexchange/common/codec/OrderCommandMapper.java`

[Open file](../exchange/common/src/main/java/com/replayexchange/common/codec/OrderCommandMapper.java)

Named definitions:

- `OrderCommandMapper` (line 10): Converts order fields to the shared command format; prices remain exact integer paise.

#### `OrderCommandMapper.OrderCommandMapper`

Source: [line 12](../exchange/common/src/main/java/com/replayexchange/common/codec/OrderCommandMapper.java#L12).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Prevents instances of this shared utility; callers use its named operations directly.

#### `OrderCommandMapper.encode`

Source: [line 25](../exchange/common/src/main/java/com/replayexchange/common/codec/OrderCommandMapper.java#L25).

**Inputs:** `tags`: FIX application fields; framing and session sequence belong to QuickFIX/J; `session`: configured session number; `instrument`: published instrument index, or -1 for an unknown symbol; `clientId`: collision-checked client identity; `originalId`: earlier client identity for cancel/replace; `time`: current simulated time in milliseconds; `buffer`: caller-owned command storage.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Encode application fields for the engine, preserving optional-tag presence.

#### `OrderCommandMapper.integer`

Source: [line 102](../exchange/common/src/main/java/com/replayexchange/common/codec/OrderCommandMapper.java#L102).

**Inputs:** `value`: value supplied for this operation.

**Output:** The calculated or stored integer number.

**Steps:**

1. Fractional/out-of-range exchange quantities become zero so engine risk validation rejects them.

#### `OrderCommandMapper.paise`

Source: [line 116](../exchange/common/src/main/java/com/replayexchange/common/codec/OrderCommandMapper.java#L116).

**Inputs:** `value`: value supplied for this operation.

**Output:** The calculated or stored paise (one hundredth of a rupee) (one hundredth of a rupee) number.

**Steps:**

1. Reject sub-paise (one hundredth of a rupee) prices through the engine's price gate instead of rounding a requested price.

### `exchange/common/src/main/java/com/replayexchange/common/codec/OrderHistoryCodec.java`

[Open file](../exchange/common/src/main/java/com/replayexchange/common/codec/OrderHistoryCodec.java)

Named definitions:

- `OrderHistoryCodec` (line 12): UTF-8 JSON envelope for cold-path order metadata, raw FIX and session telemetry. Engine alone relays it to broadcast. /

#### `OrderHistoryCodec.encode`

Source: [line 22](../exchange/common/src/main/java/com/replayexchange/common/codec/OrderHistoryCodec.java#L22).

**Inputs:** `buffer`: target; `json`: JSON text.

**Output:** byte count.

**Steps:**

1. Encode a metadata document.

#### `OrderHistoryCodec.decode`

Source: [line 39](../exchange/common/src/main/java/com/replayexchange/common/codec/OrderHistoryCodec.java#L39).

**Inputs:** `buffer`: source; `offset`: record; `length`: available bytes.

**Output:** JSON text.

**Steps:**

1. Locate the decode field at its agreed position in the supplied message.
2. Read and return that field using the agreed number format.

### `exchange/common/src/main/java/com/replayexchange/common/config/ConfigurationFiles.java`

[Open file](../exchange/common/src/main/java/com/replayexchange/common/config/ConfigurationFiles.java)

Named definitions:

- `ConfigurationFiles` (line 9): Reads external YAML once at startup; missing or malformed facts fail startup.

#### `ConfigurationFiles.ConfigurationFiles`

Source: [line 18](../exchange/common/src/main/java/com/replayexchange/common/config/ConfigurationFiles.java#L18).

**Inputs:** `directory`: external configuration directory.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Store the config root.

#### `ConfigurationFiles.read`

Source: [line 29](../exchange/common/src/main/java/com/replayexchange/common/config/ConfigurationFiles.java#L29).

**Inputs:** `name`: file name.

**Output:** parsed tree.

**Steps:**

1. Read a configuration tree.

### `exchange/common/src/main/java/com/replayexchange/common/config/SharedMemoryPaths.java`

[Open file](../exchange/common/src/main/java/com/replayexchange/common/config/SharedMemoryPaths.java)

Named definitions:

- `SharedMemoryPaths` (line 6): Resolves one shared-memory root for every process, independent of module working directories.

#### `SharedMemoryPaths.resolve`

Source: [line 13](../exchange/common/src/main/java/com/replayexchange/common/config/SharedMemoryPaths.java#L13).

**Inputs:** `name`: file name.

**Output:** absolute path.

**Steps:**

1. Resolve a known file within the configured root.

### `exchange/common/src/main/java/com/replayexchange/common/enums/ExecutionType.java`

[Open file](../exchange/common/src/main/java/com/replayexchange/common/enums/ExecutionType.java)

Named definitions:

- `ExecutionType` (line 4): Domain names for ExecutionType; binary codecs use explicit wire values, never enum ordinals.

No handwritten functions. This file defines data, choices or settings.

### `exchange/common/src/main/java/com/replayexchange/common/enums/FixVersion.java`

[Open file](../exchange/common/src/main/java/com/replayexchange/common/enums/FixVersion.java)

Named definitions:

- `FixVersion` (line 4): Domain names for FixVersion; binary codecs use explicit wire values, never enum ordinals.

No handwritten functions. This file defines data, choices or settings.

### `exchange/common/src/main/java/com/replayexchange/common/enums/MarketEventKind.java`

[Open file](../exchange/common/src/main/java/com/replayexchange/common/enums/MarketEventKind.java)

Named definitions:

- `MarketEventKind` (line 6): Domain names for MarketEventKind; binary codecs use explicit wire values, never enum ordinals. /

No handwritten functions. This file defines data, choices or settings.

### `exchange/common/src/main/java/com/replayexchange/common/enums/OrderStatus.java`

[Open file](../exchange/common/src/main/java/com/replayexchange/common/enums/OrderStatus.java)

Named definitions:

- `OrderStatus` (line 4): Domain names for OrderStatus; binary codecs use explicit wire values, never enum ordinals.

No handwritten functions. This file defines data, choices or settings.

### `exchange/common/src/main/java/com/replayexchange/common/enums/OrderType.java`

[Open file](../exchange/common/src/main/java/com/replayexchange/common/enums/OrderType.java)

Named definitions:

- `OrderType` (line 4): Domain names for OrderType; binary codecs use explicit wire values, never enum ordinals.

No handwritten functions. This file defines data, choices or settings.

### `exchange/common/src/main/java/com/replayexchange/common/enums/Phase.java`

[Open file](../exchange/common/src/main/java/com/replayexchange/common/enums/Phase.java)

Named definitions:

- `Phase` (line 4): Domain names for Phase; binary codecs use explicit wire values, never enum ordinals.

No handwritten functions. This file defines data, choices or settings.

### `exchange/common/src/main/java/com/replayexchange/common/enums/RejectReason.java`

[Open file](../exchange/common/src/main/java/com/replayexchange/common/enums/RejectReason.java)

Named definitions:

- `RejectReason` (line 4): Domain names for RejectReason; binary codecs use explicit wire values, never enum ordinals.

No handwritten functions. This file defines data, choices or settings.

### `exchange/common/src/main/java/com/replayexchange/common/enums/Segment.java`

[Open file](../exchange/common/src/main/java/com/replayexchange/common/enums/Segment.java)

Named definitions:

- `Segment` (line 4): Domain names for Segment; binary codecs use explicit wire values, never enum ordinals.

No handwritten functions. This file defines data, choices or settings.

### `exchange/common/src/main/java/com/replayexchange/common/enums/Side.java`

[Open file](../exchange/common/src/main/java/com/replayexchange/common/enums/Side.java)

Named definitions:

- `Side` (line 4): Domain names for Side; binary codecs use explicit wire values, never enum ordinals.

No handwritten functions. This file defines data, choices or settings.

### `exchange/common/src/main/java/com/replayexchange/common/enums/TimeInForce.java`

[Open file](../exchange/common/src/main/java/com/replayexchange/common/enums/TimeInForce.java)

Named definitions:

- `TimeInForce` (line 4): Domain names for TimeInForce; binary codecs use explicit wire values, never enum ordinals.

No handwritten functions. This file defines data, choices or settings.

### `exchange/common/src/main/java/com/replayexchange/common/model/DepthSnapshot.java`

[Open file](../exchange/common/src/main/java/com/replayexchange/common/model/DepthSnapshot.java)

Named definitions:

- `DepthSnapshot` (line 8): Whole-book top-ten saved view, published atomically rather than assembled across updates.
- `Level` (line 11): Displayed price level; prices are paise.

#### `DepthSnapshot.decode`

Source: [line 20](../exchange/common/src/main/java/com/replayexchange/common/model/DepthSnapshot.java#L20).

**Inputs:** `buffer`: source; `offset`: record start.

**Output:** unchangeable depth.

**Steps:**

1. Decode both sides of one saved view.

#### `DepthSnapshot.levels`

Source: [line 36](../exchange/common/src/main/java/com/replayexchange/common/model/DepthSnapshot.java#L36).

**Inputs:** `buffer`: source; `offset`: side start.

**Output:** levels.

**Steps:**

1. Copy nonempty levels in supplied best-first order.

### `exchange/common/src/main/java/com/replayexchange/common/model/ExecutionEvent.java`

[Open file](../exchange/common/src/main/java/com/replayexchange/common/model/ExecutionEvent.java)

Named definitions:

- `ExecutionEvent` (line 7): unchangeable cold-path event; only read-side services allocate this record.

#### `ExecutionEvent.decode`

Source: [line 33](../exchange/common/src/main/java/com/replayexchange/common/model/ExecutionEvent.java#L33).

**Inputs:** `buffer`: source; `offset`: start.

**Output:** unchangeable event.

**Steps:**

1. Decode one complete reported event.

### `exchange/common/src/main/java/com/replayexchange/common/repository/sharedmemory/EventReader.java`

[Open file](../exchange/common/src/main/java/com/replayexchange/common/repository/sharedmemory/EventReader.java)

Named definitions:

- `EventReader` (line 12): A bounded poll adapter that never hides broadcast loss from consumers.

#### `EventReader.EventReader`

Source: [line 21](../exchange/common/src/main/java/com/replayexchange/common/repository/sharedmemory/EventReader.java#L21).

**Inputs:** `channel`: live mappings.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Create a cursor before the engine starts publishing.

#### `EventReader.poll`

Source: [line 34](../exchange/common/src/main/java/com/replayexchange/common/repository/sharedmemory/EventReader.java#L34).

**Inputs:** `events`: shared events; `depths`: top-ten snapshots; `histories`: JSON metadata.

**Output:** processed records.

**Steps:**

1. Poll available records and route by protocol type.

#### `EventReader.unnamed function at line 39 column 11`

Source: [line 39](../exchange/common/src/main/java/com/replayexchange/common/repository/sharedmemory/EventReader.java#L39).

**Inputs:** `type`: type; `buffer`: buffer; `offset`: offset; `length`: length.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. When `type` equals `DepthCodec` → `TYPE` and `length` equals `DepthCodec` → `LENGTH`: Run `accept` with run `decode` with `buffer`, `offset`.
2. Otherwise: When `type` equals `OrderHistoryCodec` → `TYPE`: Run `accept` with run `decode` with `buffer`, `offset`, `length`. Otherwise: When `type` equals `1` and `length` equals `ExecutionEventCodec` → `LENGTH`: Run `accept` with run `decode` with `buffer`, `offset`. Otherwise: Stop with an error: create `IllegalStateException` with `Unknown IPC type or length: ` plus `type` plus `/` plus `length`.

#### `EventReader.failure`

Source: [line 60](../exchange/common/src/main/java/com/replayexchange/common/repository/sharedmemory/EventReader.java#L60).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** null while healthy.

**Steps:**

1. Read the finished stream error.

### `exchange/common/src/main/java/com/replayexchange/common/repository/sharedmemory/SharedClockView.java`

[Open file](../exchange/common/src/main/java/com/replayexchange/common/repository/sharedmemory/SharedClockView.java)

Named definitions:

- `SharedClockView` (line 6): Single-control-writer clock with a seqlock for consistent multi-field snapshots.
- `Snapshot` (line 101): unchangeable clock message contents for HTTP consumers.

#### `SharedClockView.SharedClockView`

Source: [line 14](../exchange/common/src/main/java/com/replayexchange/common/repository/sharedmemory/SharedClockView.java#L14).

**Inputs:** `buffer`: mapped clock buffer.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Bind clock.dat.

#### `SharedClockView.writeClock`

Source: [line 25](../exchange/common/src/main/java/com/replayexchange/common/repository/sharedmemory/SharedClockView.java#L25).

**Inputs:** `simTimeEpochMs`: milliseconds since 1970; `isFrozen`: freeze flag; `phaseCode`: 0 idle, 1 continuous, 2 ended.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Publish time, frozen state and phase under one generation.

#### `SharedClockView.window`

Source: [line 41](../exchange/common/src/main/java/com/replayexchange/common/repository/sharedmemory/SharedClockView.java#L41).

**Inputs:** `start`: start epoch; `end`: end epoch; `intervalMs`: candle interval.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Set unchangeable run window before starting.

#### `SharedClockView.snapshot`

Source: [line 52](../exchange/common/src/main/java/com/replayexchange/common/repository/sharedmemory/SharedClockView.java#L52).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** clock state.

**Steps:**

1. Obtain a consistent read-side saved view.

#### `SharedClockView.simTimeMs`

Source: [line 78](../exchange/common/src/main/java/com/replayexchange/common/repository/sharedmemory/SharedClockView.java#L78).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** simulated milliseconds since 1970.

**Steps:**

1. Read current time without allocation.

#### `SharedClockView.isFrozen`

Source: [line 87](../exchange/common/src/main/java/com/replayexchange/common/repository/sharedmemory/SharedClockView.java#L87).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** true when halted.

**Steps:**

1. Read freeze state.

#### `SharedClockView.phaseCode`

Source: [line 96](../exchange/common/src/main/java/com/replayexchange/common/repository/sharedmemory/SharedClockView.java#L96).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** explicit phase code.

**Steps:**

1. Read exchange phase.

### `exchange/common/src/main/java/com/replayexchange/common/repository/sharedmemory/SharedInstrumentTable.java`

[Open file](../exchange/common/src/main/java/com/replayexchange/common/repository/sharedmemory/SharedInstrumentTable.java)

Named definitions:

- `SharedInstrumentTable` (line 9): Fixed-width instrument definitions, published before RUNNING; engine owns dynamic band/status fields. /

#### `SharedInstrumentTable.SharedInstrumentTable`

Source: [line 17](../exchange/common/src/main/java/com/replayexchange/common/repository/sharedmemory/SharedInstrumentTable.java#L17).

**Inputs:** `buffer`: mapped table.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Bind instruments.dat.

#### `SharedInstrumentTable.offset`

Source: [line 27](../exchange/common/src/main/java/com/replayexchange/common/repository/sharedmemory/SharedInstrumentTable.java#L27).

**Inputs:** `index`: slot.

**Output:** byte offset.

**Steps:**

1. Validate the slot and locate its fixed-width record.

#### `SharedInstrumentTable.writeInstrument`

Source: [line 45](../exchange/common/src/main/java/com/replayexchange/common/repository/sharedmemory/SharedInstrumentTable.java#L45).

**Inputs:** `index`: table slot; `symbol`: ASCII symbol; `segment`: 0 cash,1 future,2 option; `tickSize`: paise; `lotSize`: units; `refClose`: paise; `lowerBand`: paise; `upperBand`: paise; `status`: 1 active,2 halted.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Publish one instrument before the run starts.

#### `SharedInstrumentTable.publishCount`

Source: [line 78](../exchange/common/src/main/java/com/replayexchange/common/repository/sharedmemory/SharedInstrumentTable.java#L78).

**Inputs:** `count`: populated rows.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Publish table size after all rows.

#### `SharedInstrumentTable.count`

Source: [line 88](../exchange/common/src/main/java/com/replayexchange/common/repository/sharedmemory/SharedInstrumentTable.java#L88).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** count.

**Steps:**

1. Read populated size.

#### `SharedInstrumentTable.symbol`

Source: [line 98](../exchange/common/src/main/java/com/replayexchange/common/repository/sharedmemory/SharedInstrumentTable.java#L98).

**Inputs:** `index`: slot.

**Output:** ASCII symbol.

**Steps:**

1. Read unchangeable symbol.

#### `SharedInstrumentTable.getLowerBand`

Source: [line 108](../exchange/common/src/main/java/com/replayexchange/common/repository/sharedmemory/SharedInstrumentTable.java#L108).

**Inputs:** `index`: slot.

**Output:** paise.

**Steps:**

1. Read lower limit.

#### `SharedInstrumentTable.getUpperBand`

Source: [line 118](../exchange/common/src/main/java/com/replayexchange/common/repository/sharedmemory/SharedInstrumentTable.java#L118).

**Inputs:** `index`: slot.

**Output:** paise.

**Steps:**

1. Read upper limit.

#### `SharedInstrumentTable.getStatus`

Source: [line 128](../exchange/common/src/main/java/com/replayexchange/common/repository/sharedmemory/SharedInstrumentTable.java#L128).

**Inputs:** `index`: slot.

**Output:** status code.

**Steps:**

1. Read instrument status.

#### `SharedInstrumentTable.segment`

Source: [line 138](../exchange/common/src/main/java/com/replayexchange/common/repository/sharedmemory/SharedInstrumentTable.java#L138).

**Inputs:** `index`: slot.

**Output:** 0 cash, 1 future, 2 option.

**Steps:**

1. Read segment code.

#### `SharedInstrumentTable.tickSize`

Source: [line 148](../exchange/common/src/main/java/com/replayexchange/common/repository/sharedmemory/SharedInstrumentTable.java#L148).

**Inputs:** `index`: slot.

**Output:** paise.

**Steps:**

1. Read minimum price increment.

#### `SharedInstrumentTable.lotSize`

Source: [line 158](../exchange/common/src/main/java/com/replayexchange/common/repository/sharedmemory/SharedInstrumentTable.java#L158).

**Inputs:** `index`: slot.

**Output:** units.

**Steps:**

1. Read quantity multiple.

#### `SharedInstrumentTable.referenceClose`

Source: [line 168](../exchange/common/src/main/java/com/replayexchange/common/repository/sharedmemory/SharedInstrumentTable.java#L168).

**Inputs:** `index`: slot.

**Output:** paise.

**Steps:**

1. Read the engine's current reference close.

#### `SharedInstrumentTable.underlying`

Source: [line 178](../exchange/common/src/main/java/com/replayexchange/common/repository/sharedmemory/SharedInstrumentTable.java#L178).

**Inputs:** `index`: slot.

**Output:** symbol.

**Steps:**

1. Read the derivative underlying.

#### `SharedInstrumentTable.expiry`

Source: [line 188](../exchange/common/src/main/java/com/replayexchange/common/repository/sharedmemory/SharedInstrumentTable.java#L188).

**Inputs:** `index`: slot.

**Output:** YYYYMMDD or zero for cash.

**Steps:**

1. Read contract expiry.

#### `SharedInstrumentTable.strike`

Source: [line 198](../exchange/common/src/main/java/com/replayexchange/common/repository/sharedmemory/SharedInstrumentTable.java#L198).

**Inputs:** `index`: slot.

**Output:** paise.

**Steps:**

1. Read option strike.

#### `SharedInstrumentTable.putCall`

Source: [line 208](../exchange/common/src/main/java/com/replayexchange/common/repository/sharedmemory/SharedInstrumentTable.java#L208).

**Inputs:** `index`: slot.

**Output:** 0 put, 1 call, -1 absent.

**Steps:**

1. Read option direction.

#### `SharedInstrumentTable.updateState`

Source: [line 221](../exchange/common/src/main/java/com/replayexchange/common/repository/sharedmemory/SharedInstrumentTable.java#L221).

**Inputs:** `index`: slot; `reference`: paise; `lower`: paise; `upper`: paise; `status`: active/halted.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Publish dynamic state from the engine's sole writer after consuming a control command.

#### `SharedInstrumentTable.contract`

Source: [line 240](../exchange/common/src/main/java/com/replayexchange/common/repository/sharedmemory/SharedInstrumentTable.java#L240).

**Inputs:** `index`: slot; `underlying`: symbol; `expiry`: yyyymmdd; `strike`: paise; `putCall`: 0 put,1 call,-1 absent.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Write derivative identifiers before publication.

#### `SharedInstrumentTable.envelope`

Source: [line 256](../exchange/common/src/main/java/com/replayexchange/common/repository/sharedmemory/SharedInstrumentTable.java#L256).

**Inputs:** `index`: instrument; `lower`: tick-aligned minimum; `upper`: tick-aligned maximum.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Reserve the complete historical/reported event price envelope before START.

#### `SharedInstrumentTable.envelopeLower`

Source: [line 268](../exchange/common/src/main/java/com/replayexchange/common/repository/sharedmemory/SharedInstrumentTable.java#L268).

**Inputs:** `index`: instrument.

**Output:** paise.

**Steps:**

1. Read the reserved lower price, defaulting to one tick for direct test fixtures.

#### `SharedInstrumentTable.envelopeUpper`

Source: [line 279](../exchange/common/src/main/java/com/replayexchange/common/repository/sharedmemory/SharedInstrumentTable.java#L279).

**Inputs:** `index`: instrument.

**Output:** paise.

**Steps:**

1. Read the reserved upper price, with a conservative fixture fallback.

### `exchange/common/src/main/java/com/replayexchange/common/repository/sharedmemory/SharedMemoryConnection.java`

[Open file](../exchange/common/src/main/java/com/replayexchange/common/repository/sharedmemory/SharedMemoryConnection.java)

Named definitions:

- `SharedMemoryConnection` (line 14): Maps an initialized communication between local services generation and owns its mapping/attachment lifetime.

#### `SharedMemoryConnection.SharedMemoryConnection`

Source: [line 25](../exchange/common/src/main/java/com/replayexchange/common/repository/sharedmemory/SharedMemoryConnection.java#L25).

**Inputs:** `directory`: communication between local services root.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Attach only to a compatible fully initialized directory.

#### `SharedMemoryConnection.buffer`

Source: [line 65](../exchange/common/src/main/java/com/replayexchange/common/repository/sharedmemory/SharedMemoryConnection.java#L65).

**Inputs:** `name`: manifest file.

**Output:** buffer view.

**Steps:**

1. Access a mapped atomic message storage.

#### `SharedMemoryConnection.pipe`

Source: [line 75](../exchange/common/src/main/java/com/replayexchange/common/repository/sharedmemory/SharedMemoryConnection.java#L75).

**Inputs:** `name`: pipe name.

**Output:** one-writer/one-reader ring.

**Steps:**

1. Create a ring view; only its designated thread may produce/consume.

#### `SharedMemoryConnection.receiver`

Source: [line 84](../exchange/common/src/main/java/com/replayexchange/common/repository/sharedmemory/SharedMemoryConnection.java#L84).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** copying receiver that detects overwritten events.

**Steps:**

1. Create an independent reported event cursor.

#### `SharedMemoryConnection.transmitter`

Source: [line 93](../exchange/common/src/main/java/com/replayexchange/common/repository/sharedmemory/SharedMemoryConnection.java#L93).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** broadcast writer.

**Steps:**

1. Create the engine's sole transmitter.

#### `SharedMemoryConnection.close`

Source: [line 102](../exchange/common/src/main/java/com/replayexchange/common/repository/sharedmemory/SharedMemoryConnection.java#L102).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Unmap all buffers and release the attachment lease.

### `exchange/common/src/main/java/com/replayexchange/common/repository/sharedmemory/SharedMemoryInitializer.java`

[Open file](../exchange/common/src/main/java/com/replayexchange/common/repository/sharedmemory/SharedMemoryInitializer.java)

Named definitions:

- `SharedMemoryInitializer` (line 10): Owns an exclusive process lock and initializes a fresh run; attachers hold shared leases.

#### `SharedMemoryInitializer.allocateAll`

Source: [line 20](../exchange/common/src/main/java/com/replayexchange/common/repository/sharedmemory/SharedMemoryInitializer.java#L20).

**Inputs:** `directory`: communication between local services root.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Allocate and zero all files, then publish the version marker last.

#### `SharedMemoryInitializer.close`

Source: [line 64](../exchange/common/src/main/java/com/replayexchange/common/repository/sharedmemory/SharedMemoryInitializer.java#L64).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Release the owner's lease after all writers have stopped.

### `exchange/common/src/main/java/com/replayexchange/common/repository/sharedmemory/SharedMemoryLayout.java`

[Open file](../exchange/common/src/main/java/com/replayexchange/common/repository/sharedmemory/SharedMemoryLayout.java)

Named definitions:

- `SharedMemoryLayout` (line 11): Versioned communication between local services layout. Capacities exclude Agrona trailers; all numeric fields use little endian. /

#### `SharedMemoryLayout.files`

Source: [line 26](../exchange/common/src/main/java/com/replayexchange/common/repository/sharedmemory/SharedMemoryLayout.java#L26).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** ordered file sizes.

**Steps:**

1. Build the complete file manifest including metadata trailers.

#### `SharedMemoryLayout.SharedMemoryLayout`

Source: [line 40](../exchange/common/src/main/java/com/replayexchange/common/repository/sharedmemory/SharedMemoryLayout.java#L40).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Prevents instances of this shared utility; callers use its named operations directly.

### `exchange/common/src/test/java/com/replayexchange/common/IpcContractTest.java`

[Open file](../exchange/common/src/test/java/com/replayexchange/common/IpcContractTest.java)

Named definitions:

- `IpcContractTest` (line 20): A named set of fields or actions.

#### `IpcContractTest.independentMappingsExchangeCommandsAndEvents`

Source: [line 27](../exchange/common/src/test/java/com/replayexchange/common/IpcContractTest.java#L27).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Verifies that independent mappings exchange commands and events. A disagreement fails the automated check.

#### `IpcContractTest.unnamed function at line 42 column 21`

Source: [line 42](../exchange/common/src/test/java/com/replayexchange/common/IpcContractTest.java#L42).

**Inputs:** `type`: type; `source`: source; `offset`: offset; `length`: length.

**Output:** The result of run `assertEquals` with `10000`, run `price` with `source`, `offset`.

**Steps:**

1. Run `assertEquals` with `10000`, run `price` with `source`, `offset`.

#### `IpcContractTest.unnamed function at line 49 column 52`

Source: [line 49](../exchange/common/src/test/java/com/replayexchange/common/IpcContractTest.java#L49).

**Inputs:** `depth`: depth.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Take no action; this is the default implementation.

#### `IpcContractTest.unnamed function at line 49 column 65`

Source: [line 49](../exchange/common/src/test/java/com/replayexchange/common/IpcContractTest.java#L49).

**Inputs:** `history`: history.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Take no action; this is the default implementation.

#### `IpcContractTest.unnamed function at line 61 column 13`

Source: [line 61](../exchange/common/src/test/java/com/replayexchange/common/IpcContractTest.java#L61).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Run `allocateAll` with `directory`.

#### `IpcContractTest.rejectsMissingInitialization`

Source: [line 71](../exchange/common/src/test/java/com/replayexchange/common/IpcContractTest.java#L71).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Verifies that rejects missing initialization. A disagreement fails the automated check.

#### `IpcContractTest.unnamed function at line 73 column 35`

Source: [line 73](../exchange/common/src/test/java/com/replayexchange/common/IpcContractTest.java#L73).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The result of create `SharedMemoryConnection` with `directory`.

**Steps:**

1. Create `SharedMemoryConnection` with `directory`.

#### `IpcContractTest.validatesHistoryLength`

Source: [line 77](../exchange/common/src/test/java/com/replayexchange/common/IpcContractTest.java#L77).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Verifies that validates history length. A disagreement fails the automated check.

#### `IpcContractTest.unnamed function at line 83 column 41`

Source: [line 83](../exchange/common/src/test/java/com/replayexchange/common/IpcContractTest.java#L83).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The result of run `decode` with `buffer`, `0`, `length` minus `1`.

**Steps:**

1. Run `decode` with `buffer`, `0`, `length` minus `1`.

### `exchange/config/compat-matrix.yml`

[Open file](../exchange/config/compat-matrix.yml)

Settings or presentation for compat-matrix.

No handwritten classes or functions.

### `exchange/config/fix-sessions.yml`

[Open file](../exchange/config/fix-sessions.yml)

Settings or presentation for fix-sessions.

No handwritten classes or functions.

### `exchange/config/order-profiles.yml`

[Open file](../exchange/config/order-profiles.yml)

Settings or presentation for order-profiles.

No handwritten classes or functions.

### `exchange/config/README.md`

[Open file](../exchange/config/README.md)

Business purpose, scope, connections and usage.

No handwritten classes or functions.

### `exchange/config/reject-codes.yml`

[Open file](../exchange/config/reject-codes.yml)

Settings or presentation for reject-codes.

No handwritten classes or functions.

### `exchange/config/trader-presets.yml`

[Open file](../exchange/config/trader-presets.yml)

Settings or presentation for trader-presets.

No handwritten classes or functions.

### `exchange/market-data/pom.xml`

[Open file](../exchange/market-data/pom.xml)

Settings or presentation for pom.

No handwritten classes or functions.

### `exchange/market-data/README.md`

[Open file](../exchange/market-data/README.md)

Business purpose, scope, connections and usage.

No handwritten classes or functions.

### `exchange/market-data/src/main/java/com/replayexchange/marketdata/controller/FixHistoryController.java`

[Open file](../exchange/market-data/src/main/java/com/replayexchange/marketdata/controller/FixHistoryController.java)

Named definitions:

- `FixHistoryController` (line 11): Read-only REST access to session state, order chains, executions and raw FIX messages.

#### `FixHistoryController.FixHistoryController`

Source: [line 25](../exchange/market-data/src/main/java/com/replayexchange/marketdata/controller/FixHistoryController.java#L25).

**Inputs:** `orderHistoryStore`: orders; `sessionStatusStore`: sessions; `engineEventTailer`: stream.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Bind projections and completeness status.

#### `FixHistoryController.sessions`

Source: [line 39](../exchange/market-data/src/main/java/com/replayexchange/marketdata/controller/FixHistoryController.java#L39).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** session rows.

**Steps:**

1. List configured/live sessions.

#### `FixHistoryController.orders`

Source: [line 56](../exchange/market-data/src/main/java/com/replayexchange/marketdata/controller/FixHistoryController.java#L56).

**Inputs:** `sessionId`: owner; `status`: single FIX status character; `symbol`: symbol; `side`: side; `offset`: offset; `limit`: size.

**Output:** page.

**Steps:**

1. List filtered current orders.

#### `FixHistoryController.events`

Source: [line 76](../exchange/market-data/src/main/java/com/replayexchange/marketdata/controller/FixHistoryController.java#L76).

**Inputs:** `orderId`: engine ID.

**Output:** lifecycle.

**Steps:**

1. Read chronological order history.

#### `FixHistoryController.search`

Source: [line 88](../exchange/market-data/src/main/java/com/replayexchange/marketdata/controller/FixHistoryController.java#L88).

**Inputs:** `q`: client or engine ID.

**Output:** rows.

**Steps:**

1. Search all sessions by exact ID.

#### `FixHistoryController.executions`

Source: [line 102](../exchange/market-data/src/main/java/com/replayexchange/marketdata/controller/FixHistoryController.java#L102).

**Inputs:** `sessionId`: owner; `offset`: offset; `limit`: size.

**Output:** page.

**Steps:**

1. List execution reports.

#### `FixHistoryController.fills`

Source: [line 119](../exchange/market-data/src/main/java/com/replayexchange/marketdata/controller/FixHistoryController.java#L119).

**Inputs:** `sessionId`: owner; `offset`: offset; `limit`: size.

**Output:** page.

**Steps:**

1. List fill reports.

#### `FixHistoryController.messages`

Source: [line 136](../exchange/market-data/src/main/java/com/replayexchange/marketdata/controller/FixHistoryController.java#L136).

**Inputs:** `sessionId`: owner; `offset`: offset; `limit`: size.

**Output:** page.

**Steps:**

1. List raw session traffic.

#### `FixHistoryController.status`

Source: [line 150](../exchange/market-data/src/main/java/com/replayexchange/marketdata/controller/FixHistoryController.java#L150).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** status.

**Steps:**

1. Expose stream completeness separately from process liveness.

#### `FixHistoryController.requireComplete`

Source: [line 160](../exchange/market-data/src/main/java/com/replayexchange/marketdata/controller/FixHistoryController.java#L160).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Prevent incomplete history from being represented as a successful query.

#### `FixHistoryController.invalid`

Source: [line 171](../exchange/market-data/src/main/java/com/replayexchange/marketdata/controller/FixHistoryController.java#L171).

**Inputs:** `error`: invalid input.

**Output:** problem.

**Steps:**

1. Map invalid filters to 400.

#### `FixHistoryController.incomplete`

Source: [line 183](../exchange/market-data/src/main/java/com/replayexchange/marketdata/controller/FixHistoryController.java#L183).

**Inputs:** `error`: stream failure.

**Output:** problem.

**Steps:**

1. Map incomplete history to 503.

### `exchange/market-data/src/main/java/com/replayexchange/marketdata/controller/websocket/ConflatedBroadcaster.java`

[Open file](../exchange/market-data/src/main/java/com/replayexchange/marketdata/controller/websocket/ConflatedBroadcaster.java)

Named definitions:

- `ConflatedBroadcaster` (line 8): Wall-clock cadence keeps market numbers readable while simulated time can be frozen.

#### `ConflatedBroadcaster.ConflatedBroadcaster`

Source: [line 21](../exchange/market-data/src/main/java/com/replayexchange/marketdata/controller/websocket/ConflatedBroadcaster.java#L21).

**Inputs:** `engineEventTailer`: changes; `marketWebSocketHandler`: market; `fixWebSocketHandler`: FIX.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Bind projections and transports.

#### `ConflatedBroadcaster.flushMarketData`

Source: [line 31](../exchange/market-data/src/main/java/com/replayexchange/marketdata/controller/websocket/ConflatedBroadcaster.java#L31).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Publish dirty market snapshots and ordered FIX deltas every 250ms.

#### `ConflatedBroadcaster.broadcastClock`

Source: [line 42](../exchange/market-data/src/main/java/com/replayexchange/marketdata/controller/websocket/ConflatedBroadcaster.java#L42).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Publish clock synchronization even when no instruments are dirty.

### `exchange/market-data/src/main/java/com/replayexchange/marketdata/controller/websocket/FixWebSocketHandler.java`

[Open file](../exchange/market-data/src/main/java/com/replayexchange/marketdata/controller/websocket/FixWebSocketHandler.java)

Named definitions:

- `FixWebSocketHandler` (line 12): Read-only FIX Dashboard stream; historical pages remain available through REST after reconnect.

#### `FixWebSocketHandler.FixWebSocketHandler`

Source: [line 23](../exchange/market-data/src/main/java/com/replayexchange/marketdata/controller/websocket/FixWebSocketHandler.java#L23).

**Inputs:** `objectMapper`: serializer; `sessionStatusStore`: sessions.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Bind conversion into message data and session projection.

#### `FixWebSocketHandler.afterConnectionEstablished`

Source: [line 33](../exchange/market-data/src/main/java/com/replayexchange/marketdata/controller/websocket/FixWebSocketHandler.java#L33).

**Inputs:** `session`: socket.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Send initial session state.

#### `FixWebSocketHandler.handleTextMessage`

Source: [line 46](../exchange/market-data/src/main/java/com/replayexchange/marketdata/controller/websocket/FixWebSocketHandler.java#L46).

**Inputs:** `session`: socket; `message`: ignored request.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Reject all client mutations.

#### `FixWebSocketHandler.afterConnectionClosed`

Source: [line 57](../exchange/market-data/src/main/java/com/replayexchange/marketdata/controller/websocket/FixWebSocketHandler.java#L57).

**Inputs:** `session`: socket; `status`: close reason.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Release a closed socket.

#### `FixWebSocketHandler.broadcast`

Source: [line 67](../exchange/market-data/src/main/java/com/replayexchange/marketdata/controller/websocket/FixWebSocketHandler.java#L67).

**Inputs:** `deltas`: projection changes.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Deliver a batch in order.

#### `FixWebSocketHandler.close`

Source: [line 74](../exchange/market-data/src/main/java/com/replayexchange/marketdata/controller/websocket/FixWebSocketHandler.java#L74).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Close all browser writers.

### `exchange/market-data/src/main/java/com/replayexchange/marketdata/controller/websocket/MarketWebSocketHandler.java`

[Open file](../exchange/market-data/src/main/java/com/replayexchange/marketdata/controller/websocket/MarketWebSocketHandler.java)

Named definitions:

- `MarketWebSocketHandler` (line 17): Market subscriptions receive a saved view first, followed by latest-only depth/trade/candle messages. /

#### `MarketWebSocketHandler.MarketWebSocketHandler`

Source: [line 33](../exchange/market-data/src/main/java/com/replayexchange/marketdata/controller/websocket/MarketWebSocketHandler.java#L33).

**Inputs:** `objectMapper`: serializer; `engineEventTailer`: symbols/clock; `depthSnapshotStore`: depth; `candleAggregator`: actual candles.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Bind the unchangeable read-side projections.

#### `MarketWebSocketHandler.afterConnectionEstablished`

Source: [line 50](../exchange/market-data/src/main/java/com/replayexchange/marketdata/controller/websocket/MarketWebSocketHandler.java#L50).

**Inputs:** `session`: connection.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Register a socket and send clock state.

#### `MarketWebSocketHandler.handleTextMessage`

Source: [line 63](../exchange/market-data/src/main/java/com/replayexchange/marketdata/controller/websocket/MarketWebSocketHandler.java#L63).

**Inputs:** `session`: connection; `message`: subscribe/unsubscribe JSON.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Validate the whole subscription request before changing it, then send snapshots.

#### `MarketWebSocketHandler.afterConnectionClosed`

Source: [line 104](../exchange/market-data/src/main/java/com/replayexchange/marketdata/controller/websocket/MarketWebSocketHandler.java#L104).

**Inputs:** `session`: socket; `status`: close status.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Release browser resources.

#### `MarketWebSocketHandler.marketPayloads`

Source: [line 116](../exchange/market-data/src/main/java/com/replayexchange/marketdata/controller/websocket/MarketWebSocketHandler.java#L116).

**Inputs:** `index`: instrument; `isSnapshot`: include all candles.

**Output:** messages.

**Steps:**

1. Build rupee-valued browser payloads from integer read models.

#### `MarketWebSocketHandler.unnamed function at line 125 column 20`

Source: [line 125](../exchange/market-data/src/main/java/com/replayexchange/marketdata/controller/websocket/MarketWebSocketHandler.java#L125).

**Inputs:** `level`: level.

**Output:** The result of a collection containing run `rupees` with run `price`, run `quantity`, run `orders`.

**Steps:**

1. A collection containing run `rupees` with run `price`, run `quantity`, run `orders`.

#### `MarketWebSocketHandler.unnamed function at line 129 column 20`

Source: [line 129](../exchange/market-data/src/main/java/com/replayexchange/marketdata/controller/websocket/MarketWebSocketHandler.java#L129).

**Inputs:** `level`: level.

**Output:** The result of a collection containing run `rupees` with run `price`, run `quantity`, run `orders`.

**Steps:**

1. A collection containing run `rupees` with run `price`, run `quantity`, run `orders`.

#### `MarketWebSocketHandler.rupees`

Source: [line 184](../exchange/market-data/src/main/java/com/replayexchange/marketdata/controller/websocket/MarketWebSocketHandler.java#L184).

**Inputs:** `paise`: scaled price.

**Output:** rupees.

**Steps:**

1. Convert exact paise (one hundredth of a rupee) to JSON decimal rupees.

#### `MarketWebSocketHandler.broadcastInstrument`

Source: [line 193](../exchange/market-data/src/main/java/com/replayexchange/marketdata/controller/websocket/MarketWebSocketHandler.java#L193).

**Inputs:** `index`: instrument.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Send current symbol state only to subscribers.

#### `MarketWebSocketHandler.clockPayload`

Source: [line 203](../exchange/market-data/src/main/java/com/replayexchange/marketdata/controller/websocket/MarketWebSocketHandler.java#L203).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** message contents.

**Steps:**

1. Build a clock sync with window and completeness metadata.

#### `MarketWebSocketHandler.broadcastClock`

Source: [line 218](../exchange/market-data/src/main/java/com/replayexchange/marketdata/controller/websocket/MarketWebSocketHandler.java#L218).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. shared reported event feed periodic clock sync to all clients.

#### `MarketWebSocketHandler.broadcastEvent`

Source: [line 227](../exchange/market-data/src/main/java/com/replayexchange/marketdata/controller/websocket/MarketWebSocketHandler.java#L227).

**Inputs:** `event`: relay document.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Forward a control-side market reported event to its subscribers.

#### `MarketWebSocketHandler.close`

Source: [line 232](../exchange/market-data/src/main/java/com/replayexchange/marketdata/controller/websocket/MarketWebSocketHandler.java#L232).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Close per-client writers.

### `exchange/market-data/src/main/java/com/replayexchange/marketdata/controller/websocket/SocketClients.java`

[Open file](../exchange/market-data/src/main/java/com/replayexchange/marketdata/controller/websocket/SocketClients.java)

Named definitions:

- `SocketClients` (line 12): Bounded independent socket writers prevent a slow browser from blocking other clients or the event tailer. /
- `Client` (line 16): A named set of fields or actions.

#### `Client.Client`

Source: [line 27](../exchange/market-data/src/main/java/com/replayexchange/marketdata/controller/websocket/SocketClients.java#L27).

**Inputs:** `session`: session supplied for this operation.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Associate a browser connection with its own bounded outgoing queue and subscriptions.

#### `SocketClients.SocketClients`

Source: [line 37](../exchange/market-data/src/main/java/com/replayexchange/marketdata/controller/websocket/SocketClients.java#L37).

**Inputs:** `objectMapper`: JSON mapper.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Bind conversion into message data.

#### `SocketClients.add`

Source: [line 46](../exchange/market-data/src/main/java/com/replayexchange/marketdata/controller/websocket/SocketClients.java#L46).

**Inputs:** `session`: browser connection.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Register a browser and start its sole writer.

#### `SocketClients.unnamed function at line 53 column 17`

Source: [line 53](../exchange/market-data/src/main/java/com/replayexchange/marketdata/controller/websocket/SocketClients.java#L53).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Repeat while run `isOpen`: Run `sendMessage` with create `TextMessage` with run `take`.
2. If this work fails: When `error instanceof InterruptedException`: Run `interrupt`.
3. Always finish by: Run `remove` with run `getId`.

#### `SocketClients.remove`

Source: [line 70](../exchange/market-data/src/main/java/com/replayexchange/marketdata/controller/websocket/SocketClients.java#L70).

**Inputs:** `id`: socket ID.

**Output:** No separate value; the steps above describe any changes or messages.

**Steps:**

1. Close and release a browser.

#### `SocketClients.subscribe`

Source: [line 87](../exchange/market-data/src/main/java/com/replayexchange/marketdata/controller/websocket/SocketClients.java#L87).

**Inputs:** `id`: socket; `symbol`: instrument; `shouldSubscribe`: action.

**Output:** No separate value; the steps above describe any changes or messages.

**Steps:**

1. Apply a validated subscription.

#### `SocketClients.send`

Source: [line 100](../exchange/market-data/src/main/java/com/replayexchange/marketdata/controller/websocket/SocketClients.java#L100).

**Inputs:** `id`: socket; `payload`: JSON object.

**Output:** No separate value; the steps above describe any changes or messages.

**Steps:**

1. Queue one message content; overflow closes the client so it must obtain a fresh saved view.

#### `SocketClients.broadcast`

Source: [line 117](../exchange/market-data/src/main/java/com/replayexchange/marketdata/controller/websocket/SocketClients.java#L117).

**Inputs:** `symbol`: null means all sockets; `payload`: message.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Fan out a control or symbol-specific update.

#### `SocketClients.close`

Source: [line 123](../exchange/market-data/src/main/java/com/replayexchange/marketdata/controller/websocket/SocketClients.java#L123).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Close all writers during service shutdown.

### `exchange/market-data/src/main/java/com/replayexchange/marketdata/controller/websocket/WebSocketConfiguration.java`

[Open file](../exchange/market-data/src/main/java/com/replayexchange/marketdata/controller/websocket/WebSocketConfiguration.java)

Named definitions:

- `WebSocketConfiguration` (line 8): Registers plain JSON WebSocket endpoints for the two later frontends.

#### `WebSocketConfiguration.WebSocketConfiguration`

Source: [line 22](../exchange/market-data/src/main/java/com/replayexchange/marketdata/controller/websocket/WebSocketConfiguration.java#L22).

**Inputs:** `marketWebSocketHandler`: market; `fixWebSocketHandler`: FIX; `origins`: comma-separated origins.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Bind endpoint handlers and explicit local frontend origins.

#### `WebSocketConfiguration.registerWebSocketHandlers`

Source: [line 36](../exchange/market-data/src/main/java/com/replayexchange/marketdata/controller/websocket/WebSocketConfiguration.java#L36).

**Inputs:** `registry`: Spring endpoint registry.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Register both handlers.

### `exchange/market-data/src/main/java/com/replayexchange/marketdata/MarketDataApplication.java`

[Open file](../exchange/market-data/src/main/java/com/replayexchange/marketdata/MarketDataApplication.java)

Named definitions:

- `MarketDataApplication` (line 8): Starts the independent prepared screen view and browser streaming service.

#### `MarketDataApplication.main`

Source: [line 16](../exchange/market-data/src/main/java/com/replayexchange/marketdata/MarketDataApplication.java#L16).

**Inputs:** `args`: Spring overrides.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Boot this service.

### `exchange/market-data/src/main/java/com/replayexchange/marketdata/repository/CandleAggregator.java`

[Open file](../exchange/market-data/src/main/java/com/replayexchange/marketdata/repository/CandleAggregator.java)

Named definitions:

- `CandleAggregator` (line 8): Builds actual candles, counting two participant reports for a trade only once.
- `HistoricalCandle` (line 23): Actual candle with integer paise prices and volume in units.

#### `CandleAggregator.reset`

Source: [line 16](../exchange/market-data/src/main/java/com/replayexchange/marketdata/repository/CandleAggregator.java#L16).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Clear candle and trade identity state on a coordinated reset.

#### `CandleAggregator.accept`

Source: [line 35](../exchange/market-data/src/main/java/com/replayexchange/marketdata/repository/CandleAggregator.java#L35).

**Inputs:** `event`: fill report; `start`: run start; `interval`: interval milliseconds.

**Output:** whether the projection changed.

**Steps:**

1. Add a unique trade, locate its closing-time bucket and update OHLC/volume. Boundary trades belong to the candle closing at that timestamp, including anchor prints.

#### `CandleAggregator.unnamed function at line 39 column 68`

Source: [line 39](../exchange/market-data/src/main/java/com/replayexchange/marketdata/repository/CandleAggregator.java#L39).

**Inputs:** `ignored`: ignored.

**Output:** The result of create `TreeMap<>`.

**Steps:**

1. Create `TreeMap<>`.

#### `CandleAggregator.candles`

Source: [line 64](../exchange/market-data/src/main/java/com/replayexchange/marketdata/repository/CandleAggregator.java#L64).

**Inputs:** `instrument`: index.

**Output:** ascending candles.

**Steps:**

1. Read a single-day series.

#### `CandleAggregator.lastTrade`

Source: [line 74](../exchange/market-data/src/main/java/com/replayexchange/marketdata/repository/CandleAggregator.java#L74).

**Inputs:** `instrument`: index.

**Output:** trade or null.

**Steps:**

1. Read actual last trade.

### `exchange/market-data/src/main/java/com/replayexchange/marketdata/repository/DepthSnapshotStore.java`

[Open file](../exchange/market-data/src/main/java/com/replayexchange/marketdata/repository/DepthSnapshotStore.java)

Named definitions:

- `DepthSnapshotStore` (line 8): Stores complete snapshots so readers never observe half an updated book.

#### `DepthSnapshotStore.reset`

Source: [line 13](../exchange/market-data/src/main/java/com/replayexchange/marketdata/repository/DepthSnapshotStore.java#L13).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Clear a completed run when the engine broadcasts RESET.

#### `DepthSnapshotStore.accept`

Source: [line 22](../exchange/market-data/src/main/java/com/replayexchange/marketdata/repository/DepthSnapshotStore.java#L22).

**Inputs:** `depth`: whole saved view.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Atomically replace a book.

#### `DepthSnapshotStore.get`

Source: [line 32](../exchange/market-data/src/main/java/com/replayexchange/marketdata/repository/DepthSnapshotStore.java#L32).

**Inputs:** `instrument`: index.

**Output:** saved view or null.

**Steps:**

1. Read current top ten.

### `exchange/market-data/src/main/java/com/replayexchange/marketdata/repository/OrderHistoryStore.java`

[Open file](../exchange/market-data/src/main/java/com/replayexchange/marketdata/repository/OrderHistoryStore.java)

Named definitions:

- `OrderHistoryStore` (line 9): Projects shared reports and preserves readable client-ID chains supplied by the gateway.
- `OrderView` (line 29): Current accounting and descriptive metadata.
- `Page` (line 32): Page with total count before slicing.

#### `OrderHistoryStore.reset`

Source: [line 19](../exchange/market-data/src/main/java/com/replayexchange/marketdata/repository/OrderHistoryStore.java#L19).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Clear per-run history after RESET; session connection state remains owned by the gateway.

#### `OrderHistoryStore.accept`

Source: [line 39](../exchange/market-data/src/main/java/com/replayexchange/marketdata/repository/OrderHistoryStore.java#L39).

**Inputs:** `event`: execution report.

**Output:** No separate value; the steps above describe any changes or messages.

**Steps:**

1. Append a report and replace current state.

#### `OrderHistoryStore.unnamed function at line 42 column 54`

Source: [line 42](../exchange/market-data/src/main/java/com/replayexchange/marketdata/repository/OrderHistoryStore.java#L42).

**Inputs:** `ignored`: ignored.

**Output:** The result of create `ArrayList<>`.

**Steps:**

1. Create `ArrayList<>`.

#### `OrderHistoryStore.metadata`

Source: [line 51](../exchange/market-data/src/main/java/com/replayexchange/marketdata/repository/OrderHistoryStore.java#L51).

**Inputs:** `metadata`: gateway envelope.

**Output:** No separate value; the steps above describe any changes or messages.

**Steps:**

1. Preserve raw records, then index every client-ID alias for cross-session lookup.

#### `OrderHistoryStore.unnamed function at line 55 column 46`

Source: [line 55](../exchange/market-data/src/main/java/com/replayexchange/marketdata/repository/OrderHistoryStore.java#L55).

**Inputs:** `ignored`: ignored.

**Output:** The result of create `ArrayList<>`.

**Steps:**

1. Create `ArrayList<>`.

#### `OrderHistoryStore.unnamed function at line 62 column 42`

Source: [line 62](../exchange/market-data/src/main/java/com/replayexchange/marketdata/repository/OrderHistoryStore.java#L62).

**Inputs:** `field`: field.

**Output:** The result of run `set` with run `getKey`, run `deepCopy`.

**Steps:**

1. Run `set` with run `getKey`, run `deepCopy`.

#### `OrderHistoryStore.unnamed function at line 68 column 50`

Source: [line 68](../exchange/market-data/src/main/java/com/replayexchange/marketdata/repository/OrderHistoryStore.java#L68).

**Inputs:** `ignored`: ignored.

**Output:** The result of create `LinkedHashSet<>`.

**Steps:**

1. Create `LinkedHashSet<>`.

#### `OrderHistoryStore.orders`

Source: [line 84](../exchange/market-data/src/main/java/com/replayexchange/marketdata/repository/OrderHistoryStore.java#L84).

**Inputs:** `session`: owner; `status`: ASCII status or null; `symbol`: filter; `side`: filter; `offset`: page offset; `limit`: size.

**Output:** matching page.

**Steps:**

1. List current orders after filtering, then paginate.

#### `OrderHistoryStore.search`

Source: [line 105](../exchange/market-data/src/main/java/com/replayexchange/marketdata/repository/OrderHistoryStore.java#L105).

**Inputs:** `query`: ID.

**Output:** matching rows.

**Steps:**

1. Search exact chain aliases or engine IDs.

#### `OrderHistoryStore.unnamed function at line 115 column 14`

Source: [line 115](../exchange/market-data/src/main/java/com/replayexchange/marketdata/repository/OrderHistoryStore.java#L115).

**Inputs:** `id`: id.

**Output:** The result of create `OrderView` with read `id` from `ordersById`, read `id` from `metadataByOrderId`.

**Steps:**

1. Create `OrderView` with read `id` from `ordersById`, read `id` from `metadataByOrderId`.

#### `OrderHistoryStore.events`

Source: [line 125](../exchange/market-data/src/main/java/com/replayexchange/marketdata/repository/OrderHistoryStore.java#L125).

**Inputs:** `orderId`: engine key.

**Output:** chronological records.

**Steps:**

1. Read the complete timeline.

#### `OrderHistoryStore.executions`

Source: [line 138](../exchange/market-data/src/main/java/com/replayexchange/marketdata/repository/OrderHistoryStore.java#L138).

**Inputs:** `session`: owner; `isFillsOnly`: filter; `offset`: offset; `limit`: size.

**Output:** page.

**Steps:**

1. Read executions or fills.

#### `OrderHistoryStore.unnamed function at line 143 column 17`

Source: [line 143](../exchange/market-data/src/main/java/com/replayexchange/marketdata/repository/OrderHistoryStore.java#L143).

**Inputs:** `event`: event.

**Output:** The result of run `sessionId` equals `session` and not `isFillsOnly` or run `eventType` equals `2`.

**Steps:**

1. Run `sessionId` equals `session` and not `isFillsOnly` or run `eventType` equals `2`.

#### `OrderHistoryStore.messages`

Source: [line 157](../exchange/market-data/src/main/java/com/replayexchange/marketdata/repository/OrderHistoryStore.java#L157).

**Inputs:** `session`: owner; `offset`: offset; `limit`: size.

**Output:** page.

**Steps:**

1. Read raw session messages.

#### `OrderHistoryStore.unnamed function at line 159 column 34`

Source: [line 159](../exchange/market-data/src/main/java/com/replayexchange/marketdata/repository/OrderHistoryStore.java#L159).

**Inputs:** `message`: message.

**Output:** The result of read read `sessionId` from `message` as a number equals `session`.

**Steps:**

1. Read read `sessionId` from `message` as a number equals `session`.

#### `OrderHistoryStore.counters`

Source: [line 170](../exchange/market-data/src/main/java/com/replayexchange/marketdata/repository/OrderHistoryStore.java#L170).

**Inputs:** `session`: owner.

**Output:** counters.

**Steps:**

1. Count current orders rather than counting reports.

#### `OrderHistoryStore.page`

Source: [line 202](../exchange/market-data/src/main/java/com/replayexchange/marketdata/repository/OrderHistoryStore.java#L202).

**Inputs:** `rows`: matches; `offset`: offset; `limit`: size.

**Output:** page.

**Steps:**

1. Validate bounds and slice unchangeable rows.

### `exchange/market-data/src/main/java/com/replayexchange/marketdata/repository/SessionStatusStore.java`

[Open file](../exchange/market-data/src/main/java/com/replayexchange/marketdata/repository/SessionStatusStore.java)

Named definitions:

- `SessionStatusStore` (line 13): Combines configured sessions with gateway telemetry; configuration never implies connectivity. /

#### `SessionStatusStore.SessionStatusStore`

Source: [line 26](../exchange/market-data/src/main/java/com/replayexchange/marketdata/repository/SessionStatusStore.java#L26).

**Inputs:** `directory`: YAML root; `orderHistoryStore`: counters.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Load and validate session identities before serving history.

#### `SessionStatusStore.accept`

Source: [line 62](../exchange/market-data/src/main/java/com/replayexchange/marketdata/repository/SessionStatusStore.java#L62).

**Inputs:** `message`: telemetry.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Update a configured session.

#### `SessionStatusStore.snapshot`

Source: [line 74](../exchange/market-data/src/main/java/com/replayexchange/marketdata/repository/SessionStatusStore.java#L74).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** session rows.

**Steps:**

1. Read configuration, telemetry and current counters.

#### `SessionStatusStore.unnamed function at line 77 column 9`

Source: [line 77](../exchange/market-data/src/main/java/com/replayexchange/marketdata/repository/SessionStatusStore.java#L77).

**Inputs:** `id`: id; `definition`: definition.

**Output:** The result of run `add` with a collection containing `id`, `id`, `configuration`, `definition`, `telemetry`, read `id` from `telemetryById` when run `containsKey` with `id`; otherwise a collection containing `state`, `DISCONNECTED`, `counters`, run `counters` with `id`.

**Steps:**

1. Run `add` with a collection containing `id`, `id`, `configuration`, `definition`, `telemetry`, read `id` from `telemetryById` when run `containsKey` with `id`; otherwise a collection containing `state`, `DISCONNECTED`, `counters`, run `counters` with `id`.

### `exchange/market-data/src/main/java/com/replayexchange/marketdata/service/EngineEventTailer.java`

[Open file](../exchange/market-data/src/main/java/com/replayexchange/marketdata/service/EngineEventTailer.java)

Named definitions:

- `EngineEventTailer` (line 23): Dedicated event reader. Browser delivery cannot block the cursor or silently corrupt history.

#### `EngineEventTailer.EngineEventTailer`

Source: [line 53](../exchange/market-data/src/main/java/com/replayexchange/marketdata/service/EngineEventTailer.java#L53).

**Inputs:** `directory`: communication between local services root; `depthSnapshotStore`: depth projection; `candleAggregator`: candles; `orderHistoryStore`: order projection; `sessionStatusStore`: telemetry; `objectMapper`: decoder.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Attach before a run, then poll on a dedicated reader thread.

#### `EngineEventTailer.poll`

Source: [line 82](../exchange/market-data/src/main/java/com/replayexchange/marketdata/service/EngineEventTailer.java#L82).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate value; the steps above describe any changes or messages.

**Steps:**

1. Drain bounded batches, then advertise readiness; a decoding/loss error permanently invalidates this generation.

#### `EngineEventTailer.event`

Source: [line 104](../exchange/market-data/src/main/java/com/replayexchange/marketdata/service/EngineEventTailer.java#L104).

**Inputs:** `event`: shared event.

**Output:** No separate value; the steps above describe any changes or messages.

**Steps:**

1. Route accounting and unique trade updates.

#### `EngineEventTailer.depth`

Source: [line 134](../exchange/market-data/src/main/java/com/replayexchange/marketdata/service/EngineEventTailer.java#L134).

**Inputs:** `depth`: whole book.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Replace depth and mark it dirty.

#### `EngineEventTailer.history`

Source: [line 144](../exchange/market-data/src/main/java/com/replayexchange/marketdata/service/EngineEventTailer.java#L144).

**Inputs:** `json`: envelope.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Decode and route cold-path gateway records.

#### `EngineEventTailer.enqueue`

Source: [line 164](../exchange/market-data/src/main/java/com/replayexchange/marketdata/service/EngineEventTailer.java#L164).

**Inputs:** `value`: delta.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Bound browser backlog and request a screen request refresh if exceeded.

#### `EngineEventTailer.drainDirty`

Source: [line 176](../exchange/market-data/src/main/java/com/replayexchange/marketdata/service/EngineEventTailer.java#L176).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** instrument indices.

**Steps:**

1. Remove dirty markers individually so later concurrent updates survive.

#### `EngineEventTailer.drainDeltas`

Source: [line 188](../exchange/market-data/src/main/java/com/replayexchange/marketdata/service/EngineEventTailer.java#L188).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** batch.

**Steps:**

1. Drain queued history deltas.

#### `EngineEventTailer.clock`

Source: [line 199](../exchange/market-data/src/main/java/com/replayexchange/marketdata/service/EngineEventTailer.java#L199).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** saved view.

**Steps:**

1. Read coherent clock.

#### `EngineEventTailer.symbol`

Source: [line 209](../exchange/market-data/src/main/java/com/replayexchange/marketdata/service/EngineEventTailer.java#L209).

**Inputs:** `index`: instrument.

**Output:** symbol.

**Steps:**

1. Resolve a published index.

#### `EngineEventTailer.index`

Source: [line 219](../exchange/market-data/src/main/java/com/replayexchange/marketdata/service/EngineEventTailer.java#L219).

**Inputs:** `symbol`: symbol.

**Output:** index or -1.

**Steps:**

1. Resolve an exact subscription symbol.

#### `EngineEventTailer.failure`

Source: [line 230](../exchange/market-data/src/main/java/com/replayexchange/marketdata/service/EngineEventTailer.java#L230).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** null if healthy.

**Steps:**

1. Read completeness fault.

#### `EngineEventTailer.marketEvent`

Source: [line 240](../exchange/market-data/src/main/java/com/replayexchange/marketdata/service/EngineEventTailer.java#L240).

**Inputs:** `symbol`: instrument.

**Output:** event or null.

**Steps:**

1. Read the latest reported event state for a subscription saved view.

#### `EngineEventTailer.drainMarketEvents`

Source: [line 249](../exchange/market-data/src/main/java/com/replayexchange/marketdata/service/EngineEventTailer.java#L249).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** unchangeable event documents.

**Steps:**

1. Drain changed reported event notifications.

#### `EngineEventTailer.close`

Source: [line 261](../exchange/market-data/src/main/java/com/replayexchange/marketdata/service/EngineEventTailer.java#L261).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Stop polling before releasing mappings.

### `exchange/market-data/src/main/resources/application.yml`

[Open file](../exchange/market-data/src/main/resources/application.yml)

Settings or presentation for application.

No handwritten classes or functions.

### `exchange/market-data/src/test/java/com/replayexchange/marketdata/ReadModelTest.java`

[Open file](../exchange/market-data/src/test/java/com/replayexchange/marketdata/ReadModelTest.java)

Named definitions:

- `ReadModelTest` (line 11): A named set of fields or actions.

#### `ReadModelTest.cancelRejectAddsTimelineWithoutReplacingAcceptedAccounting`

Source: [line 16](../exchange/market-data/src/test/java/com/replayexchange/marketdata/ReadModelTest.java#L16).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Verifies that cancel reject adds timeline without replacing accepted accounting. A disagreement fails the automated check.

#### `ReadModelTest.trade`

Source: [line 39](../exchange/market-data/src/test/java/com/replayexchange/marketdata/ReadModelTest.java#L39).

**Inputs:** `session`: session supplied for this operation; `id`: id supplied for this operation; `tradeId`: trade id supplied for this operation; `price`: price supplied for this operation; `time`: time supplied for this operation.

**Output:** ExecutionEvent.

**Steps:**

1. Verifies that trade. A disagreement fails the automated check.

#### `ReadModelTest.countsOneTradeAcrossTwoParticipantReportsAndKeepsBoundaryClose`

Source: [line 48](../exchange/market-data/src/test/java/com/replayexchange/marketdata/ReadModelTest.java#L48).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Verifies that counts one trade across two participant reports and keeps boundary close. A disagreement fails the automated check.

#### `ReadModelTest.searchesEveryClOrdIdAliasAndPaginatesAfterFiltering`

Source: [line 63](../exchange/market-data/src/test/java/com/replayexchange/marketdata/ReadModelTest.java#L63).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Verifies that searches every cl ord id alias and paginates after filtering. A disagreement fails the automated check.

#### `ReadModelTest.unnamed function at line 75 column 50`

Source: [line 75](../exchange/market-data/src/test/java/com/replayexchange/marketdata/ReadModelTest.java#L75).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The result of run `orders` with `1`, no value, ``, ``, -1, `20`.

**Steps:**

1. Run `orders` with `1`, no value, ``, ``, -1, `20`.

#### `ReadModelTest.preservesPriceFieldsOnStatusButClearsRemovedFieldsOnReplacement`

Source: [line 78](../exchange/market-data/src/test/java/com/replayexchange/marketdata/ReadModelTest.java#L78).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Prepare `store` from create `OrderHistoryStore`.
2. Prepare `mapper` from create `ObjectMapper`.
3. Run `accept` with run `trade` with `1`, `10`, `100`, `10000`, `1000`.
4. Run `metadata` with run `readTree` with `
      {"kind":"order","messageType":"D","orderId":10,"clOrdId":"new","price":10005,"stopPrice":9995,"execInst":"6","ordType":"4","tif":"1","qty":"100"}
      `.
5. Run `metadata` with run `readTree` with `
      {"kind":"order","messageType":"H","orderId":10,"clOrdId":"new"}
      `.
6. Prepare `retained` from run `metadata`.
7. Run `assertEquals` with `10005`, read read `price` from `retained` as a number.
8. Run `assertEquals` with `1`, read read `tif` from `retained` as text.
9. Run `assertEquals` with `6`, read read `execInst` from `retained` as text.
10. Run `metadata` with run `readTree` with `
      {"kind":"order","messageType":"G","orderId":10,"clOrdId":"replacement","origClOrdId":"new","ordType":"1","qty":"100"}
      `.
11. Prepare `changed` from run `metadata`.
12. Run `assertFalse` with run `has` with `price`.
13. Run `assertFalse` with run `has` with `stopPrice`.
14. Run `assertEquals` with `0`, read read `tif` from `changed` as text.

### `exchange/matching-engine/pom.xml`

[Open file](../exchange/matching-engine/pom.xml)

Settings or presentation for pom.

No handwritten classes or functions.

### `exchange/matching-engine/README.md`

[Open file](../exchange/matching-engine/README.md)

Business purpose, scope, connections and usage.

No handwritten classes or functions.

### `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/config/EngineConfiguration.java`

[Open file](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/config/EngineConfiguration.java)

Named definitions:

- `EngineConfiguration` (line 13): Compiles version/segment/order compatibility and session facts into primitive startup tables.

#### `EngineConfiguration.EngineConfiguration`

Source: [line 32](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/config/EngineConfiguration.java#L32).

**Inputs:** `directory`: shared YAML root.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Read all facts once; fail before allocating books if sessions or YAML are invalid.

#### `EngineConfiguration.character`

Source: [line 118](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/config/EngineConfiguration.java#L118).

**Inputs:** `node`: quoted YAML single value.

**Output:** character.

**Steps:**

1. Parse one explicit FIX character.

#### `EngineConfiguration.mask`

Source: [line 131](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/config/EngineConfiguration.java#L131).

**Inputs:** `values`: character array.

**Output:** bits.

**Steps:**

1. Compile an ExecInst list.

#### `EngineConfiguration.version`

Source: [line 143](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/config/EngineConfiguration.java#L143).

**Inputs:** `session`: owner.

**Output:** 42,44 or zero for unknown.

**Steps:**

1. Resolve configured version; negative system accounts use shared 4.4.

#### `EngineConfiguration.accountAllowed`

Source: [line 154](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/config/EngineConfiguration.java#L154).

**Inputs:** `session`: owner; `account`: positive configured hash or negative system account.

**Output:** allowed.

**Steps:**

1. Validate account identity.

#### `EngineConfiguration.stp`

Source: [line 168](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/config/EngineConfiguration.java#L168).

**Inputs:** `session`: incoming owner; `flags`: ExecInst mask.

**Output:** policy.

**Steps:**

1. Resolve self-match action after per-order overrides.

#### `EngineConfiguration.allowed`

Source: [line 183](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/config/EngineConfiguration.java#L183).

**Inputs:** `version`: 42/44; `segment`: table segment; `type`: ASCII; `tif`: ASCII.

**Output:** enabled.

**Steps:**

1. Test base combination.

#### `EngineConfiguration.any`

Source: [line 201](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/config/EngineConfiguration.java#L201).

**Inputs:** `type`: ASCII; `tif`: ASCII.

**Output:** needs compilation.

**Steps:**

1. Test whether any version/segment enables this plan.

#### `EngineConfiguration.modifiersAllowed`

Source: [line 215](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/config/EngineConfiguration.java#L215).

**Inputs:** `context`: command; `segment`: instrument segment.

**Output:** valid combination.

**Steps:**

1. Apply data-driven modifier exclusions, version constraints and privilege requirements.

#### `EngineConfiguration.compileRule`

Source: [line 247](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/config/EngineConfiguration.java#L247).

**Inputs:** `rule`: YAML row.

**Output:** flat bitmap.

**Steps:**

1. Compile modifier type/lifetime facts outside matching.

#### `EngineConfiguration.tifMask`

Source: [line 261](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/config/EngineConfiguration.java#L261).

**Inputs:** `values`: quoted characters.

**Output:** eight-bit mask.

**Steps:**

1. Compile a lifetime exclusion set.

### `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/controller/EngineInspectionController.java`

[Open file](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/controller/EngineInspectionController.java)

Named definitions:

- `EngineInspectionController` (line 11): Loopback-only read endpoint; HTTP workers request snapshots from the single matching thread.

#### `EngineInspectionController.EngineInspectionController`

Source: [line 22](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/controller/EngineInspectionController.java#L22).

**Inputs:** `port`: port supplied for this operation; `inspection`: inspection supplied for this operation.

**Output:** The described value or collection; errors stop the operation instead.

**Steps:**

1. Bind inspection without exposing engine mutations or memory addresses.

#### `EngineInspectionController.unnamed function at line 28 column 9`

Source: [line 28](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/controller/EngineInspectionController.java#L28).

**Inputs:** `exchange`: exchange.

**Output:** The displayed element and its supplied actions.

**Steps:**

1. When not run `equals` with `GET`: Run `reply` with `exchange`, `405`, a collection containing `error`, `Read-only endpoint`. Finish this operation without a separate value.
2. Prepare `parameters` from create `HashMap<String, String>`.
3. Prepare `query` from run `getRawQuery`.
4. When `query` differs from no value: For each `entry` in run `split` with `&`: Prepare `pair` from run `split` with `=`, `2`. When `pair` → `length` equals `2`: Run `put` with the item at `0` in `pair`, run `decode` with the item at `1` in `pair`, `java` → `nio` → `charset` → `StandardCharsets` → `UTF_8`.
5. Prepare `session` from run `parseInt` with read `sessionId`, `0` from `parameters`.
6. Prepare `clientId` from run `parseLong` with read `clientKey`, `0` from `parameters`.
7. Run `reply` with `exchange`, `200`, read `3`, `TimeUnit` → `SECONDS` from run `orTimeout` with `2`, `TimeUnit` → `SECONDS`.
8. If this work fails: Run `reply` with `exchange`, `400`, a collection containing `error`, `Numeric sessionId and clientKey required`.
9. If this work fails: Run `reply` with `exchange`, `503`, a collection containing `error`, `Engine inspection is not available`.

#### `EngineInspectionController.reply`

Source: [line 68](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/controller/EngineInspectionController.java#L68).

**Inputs:** `exchange`: exchange supplied for this operation; `status`: status supplied for this operation; `body`: body supplied for this operation.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Serialize detached evidence; mutable engine state is never read by this web request worker.

#### `EngineInspectionController.close`

Source: [line 81](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/controller/EngineInspectionController.java#L81).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Stop new reads and release worker threads when the engine shuts down.

### `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/MatchingEngineApplication.java`

[Open file](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/MatchingEngineApplication.java)

Named definitions:

- `MatchingEngineApplication` (line 22): Standalone Java entry point: Spring discovers extensions once, then the matching thread runs without Boot. /

#### `MatchingEngineApplication.MatchingEngineApplication`

Source: [line 24](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/MatchingEngineApplication.java#L24).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Prevents instances of this shared utility; callers use its named operations directly.

#### `MatchingEngineApplication.main`

Source: [line 32](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/MatchingEngineApplication.java#L32).

**Inputs:** `arguments`: --name=value options.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Parse paths/capacities, discover plugins, warm an isolated engine, then attach the real run.

#### `MatchingEngineApplication.unnamed function at line 80 column 19`

Source: [line 80](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/MatchingEngineApplication.java#L80).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Run `stop`.
2. Run `join` with `5000`.
3. If this work fails: Run `interrupt`.

#### `MatchingEngineApplication.positive`

Source: [line 117](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/MatchingEngineApplication.java#L117).

**Inputs:** `options`: parsed arguments; `key`: setting; `fallback`: default.

**Output:** value.

**Steps:**

1. Read a bounded positive capacity before any large allocation.

#### `MatchingEngineApplication.warmup`

Source: [line 132](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/MatchingEngineApplication.java#L132).

**Inputs:** `configuration`: facts; `validators`: checks; `behaviors`: extensions; `count`: synthetic commands.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Exercise compiled workflows on isolated buffers without publishing fake trades to real readers.

#### `MatchingEngineApplication.report`

Source: [line 158](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/MatchingEngineApplication.java#L158).

**Inputs:** `order`: order supplied for this operation; `family`: family supplied for this operation; `execution`: execution supplied for this operation; `reason`: reason supplied for this operation; `qty`: qty supplied for this operation; `price`: price supplied for this operation; `trade`: trade supplied for this operation; `time`: time supplied for this operation.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Discard warm-up execution reports so startup exercises do not appear in the live market.

#### `MatchingEngineApplication.depth`

Source: [line 176](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/MatchingEngineApplication.java#L176).

**Inputs:** `instrument`: instrument supplied for this operation; `book`: book supplied for this operation; `time`: time supplied for this operation.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Clear the changed-book marker after this isolated execution; no live browser feed is published.

#### `MatchingEngineApplication.control`

Source: [line 186](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/MatchingEngineApplication.java#L186).

**Inputs:** `family`: family supplied for this operation; `correlation`: correlation supplied for this operation; `time`: time supplied for this operation.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Ignore control notifications in this isolated warm-up or scenario sink.

### `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/model/BookOrderPosition.java`

[Open file](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/model/BookOrderPosition.java)

Named definitions:

- `BookOrderPosition` (line 4): directly linked book/trigger links are pooled independently from unchangeable historical identities.

#### `BookOrderPosition.BookOrderPosition`

Source: [line 19](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/model/BookOrderPosition.java#L19).

**Inputs:** `poolIndex`: free-stack position.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Assign the permanent pool location.

#### `BookOrderPosition.clear`

Source: [line 24](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/model/BookOrderPosition.java#L24).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Clear links before reuse; historical OrderRecord is retained separately.

### `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/model/OrderBook.java`

[Open file](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/model/OrderBook.java)

Named definitions:

- `OrderBook` (line 6): One independent instrument book, trigger heaps and actual traded reference state.

#### `OrderBook.OrderBook`

Source: [line 25](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/model/OrderBook.java#L25).

**Inputs:** `lower`: envelope minimum; `upper`: maximum; `tick`: tick paise; `lot`: units; `reference`: initial LTP reference; `capacity`: maximum live orders; `levelPool`: shared levels.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Allocate book structures at START, outside the frequently repeated matching work.

#### `OrderBook.own`

Source: [line 49](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/model/OrderBook.java#L49).

**Inputs:** `side`: ASCII side.

**Output:** ladder.

**Steps:**

1. Select the order's own side.

#### `OrderBook.opposite`

Source: [line 59](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/model/OrderBook.java#L59).

**Inputs:** `side`: ASCII side.

**Output:** ladder.

**Steps:**

1. Select the opposite side.

#### `OrderBook.trade`

Source: [line 69](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/model/OrderBook.java#L69).

**Inputs:** `price`: paise; `quantity`: units.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Record a unique match once, independently of participant reports.

### `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/model/OrderRecord.java`

[Open file](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/model/OrderRecord.java)

Named definitions:

- `OrderRecord` (line 6): Preallocated per-run ledger record retained after its active-book slot is released.

#### `OrderRecord.clear`

Source: [line 89](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/model/OrderRecord.java#L89).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Reset every field before a coordinated run reset reuses this ledger entry.

### `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/model/PriceLadder.java`

[Open file](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/model/PriceLadder.java)

Named definitions:

- `PriceLadder` (line 4): Tick-indexed array of pooled earliest first levels; every mutation is owned by the engine thread.

#### `PriceLadder.PriceLadder`

Source: [line 20](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/model/PriceLadder.java#L20).

**Inputs:** `lower`: lowest paise; `upper`: highest paise; `tickSize`: price increment; `isBid`: direction; `priceLevelPool`: shared pool.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Reserve a fixed price envelope before processing orders.

#### `PriceLadder.contains`

Source: [line 37](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/model/PriceLadder.java#L37).

**Inputs:** `price`: paise.

**Output:** within the reserved envelope.

**Steps:**

1. Check exact representation without allocating.

#### `PriceLadder.add`

Source: [line 48](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/model/PriceLadder.java#L48).

**Inputs:** `order`: unlinked order.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Append displayed quantity at tail.

#### `PriceLadder.remove`

Source: [line 76](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/model/PriceLadder.java#L76).

**Inputs:** `order`: linked slot.

**Output:** No separate value; the steps above describe any changes or messages.

**Steps:**

1. Unlink an order and reclaim an empty level.

#### `PriceLadder.consume`

Source: [line 101](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/model/PriceLadder.java#L101).

**Inputs:** `order`: resting slot; `quantity`: fill units.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Subtract a fill from displayed depth before replenishment/removal.

#### `PriceLadder.best`

Source: [line 111](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/model/PriceLadder.java#L111).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** level or null.

**Steps:**

1. Read best populated level.

#### `PriceLadder.next`

Source: [line 121](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/model/PriceLadder.java#L121).

**Inputs:** `level`: current level.

**Output:** next or null.

**Steps:**

1. Read the next worse populated level.

#### `PriceLadder.advanceBest`

Source: [line 129](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/model/PriceLadder.java#L129).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate value; the steps above describe any changes or messages.

**Steps:**

1. Repair best index after its level becomes empty.

### `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/model/PriceLevel.java`

[Open file](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/model/PriceLevel.java)

Named definitions:

- `PriceLevel` (line 4): Pooled directly linked earliest first at one tick index.

#### `PriceLevel.clear`

Source: [line 11](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/model/PriceLevel.java#L11).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Clear after the final order leaves.

### `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/model/PriceLevelPool.java`

[Open file](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/model/PriceLevelPool.java)

Named definitions:

- `PriceLevelPool` (line 4): Shared fixed pool bounds live price levels by the maximum number of live orders.

#### `PriceLevelPool.PriceLevelPool`

Source: [line 14](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/model/PriceLevelPool.java#L14).

**Inputs:** `capacity`: maximum active levels.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Preallocate level objects.

#### `PriceLevelPool.acquire`

Source: [line 31](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/model/PriceLevelPool.java#L31).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** level.

**Steps:**

1. Borrow a cleared price level.

#### `PriceLevelPool.release`

Source: [line 41](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/model/PriceLevelPool.java#L41).

**Inputs:** `level`: detached level.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Release an empty level.

### `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/model/StopTriggerHeap.java`

[Open file](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/model/StopTriggerHeap.java)

Named definitions:

- `StopTriggerHeap` (line 4): directly linked min/max trigger heap with price-time ties and O(log n) cancellation.

#### `StopTriggerHeap.StopTriggerHeap`

Source: [line 15](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/model/StopTriggerHeap.java#L15).

**Inputs:** `capacity`: maximum parked orders; `isRising`: trigger at LTP greater than or equal to price; otherwise less than or equal.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Allocate trigger storage.

#### `StopTriggerHeap.add`

Source: [line 25](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/model/StopTriggerHeap.java#L25).

**Inputs:** `slot`: unlinked order.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Insert a trigger.

#### `StopTriggerHeap.triggered`

Source: [line 39](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/model/StopTriggerHeap.java#L39).

**Inputs:** `lastPrice`: current LTP.

**Output:** eligible order or null.

**Steps:**

1. Read an eligible root without removing it.

#### `StopTriggerHeap.remove`

Source: [line 50](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/model/StopTriggerHeap.java#L50).

**Inputs:** `slot`: parked order.

**Output:** No separate value; the steps above describe any changes or messages.

**Steps:**

1. Remove any parked order by its directly linked index.

#### `StopTriggerHeap.before`

Source: [line 71](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/model/StopTriggerHeap.java#L71).

**Inputs:** `first`: slot; `second`: slot.

**Output:** first precedes second.

**Steps:**

1. Compare price and original arrival priority.

#### `StopTriggerHeap.up`

Source: [line 83](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/model/StopTriggerHeap.java#L83).

**Inputs:** `index`: heap position.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Restore parent ordering after insertion or repricing.

#### `StopTriggerHeap.down`

Source: [line 97](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/model/StopTriggerHeap.java#L97).

**Inputs:** `index`: heap position.

**Output:** No separate value; the steps above describe any changes or messages.

**Steps:**

1. Restore child ordering after removal.

#### `StopTriggerHeap.swap`

Source: [line 115](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/model/StopTriggerHeap.java#L115).

**Inputs:** `first`: index; `second`: index.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Swap slots and repair their cancellation indices.

#### `StopTriggerHeap.inspect`

Source: [line 129](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/model/StopTriggerHeap.java#L129).

**Inputs:** `queuedOrderIds`: queued order ids supplied for this operation.

**Output:** an owner-thread saved view of order accounting, queue membership and processing decisions.

**Steps:**

1. Check heap ordering and membership on the engine thread, returning plain-language failures.

### `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/OrderProcessingLoop.java`

[Open file](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/OrderProcessingLoop.java)

Named definitions:

- `OrderProcessingLoop` (line 19): Single engine thread consumes CONTROL, ANCHOR, AMBIENT and GATEWAY in bounded priority batches. /

#### `OrderProcessingLoop.systemHandler`

Source: [line 30](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/OrderProcessingLoop.java#L30).

**Inputs:** `type`: type; `buffer`: buffer; `offset`: offset; `length`: length.

**Output:** The result of run `order` with `type`, `buffer`, `offset`, `length`, yes.

**Steps:**

1. Run `order` with `type`, `buffer`, `offset`, `length`, yes.

#### `OrderProcessingLoop.gatewayHandler`

Source: [line 32](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/OrderProcessingLoop.java#L32).

**Inputs:** `type`: type; `buffer`: buffer; `offset`: offset; `length`: length.

**Output:** The result of run `order` with `type`, `buffer`, `offset`, `length`, no.

**Steps:**

1. Run `order` with `type`, `buffer`, `offset`, `length`, no.

#### `OrderProcessingLoop.OrderProcessingLoop`

Source: [line 41](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/OrderProcessingLoop.java#L41).

**Inputs:** `channel`: shared mappings; `matchingCore`: initialized matching service; `eventSink`: sole event writer.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Bind all views before advertising readiness.

#### `OrderProcessingLoop.run`

Source: [line 57](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/OrderProcessingLoop.java#L57).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Run deterministic batches; expiration precedes orders submitted at the new simulated timestamp.

#### `OrderProcessingLoop.order`

Source: [line 90](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/OrderProcessingLoop.java#L90).

**Inputs:** `type`: communication between local services family; `buffer`: bytes; `offset`: record; `length`: bytes; `isSystem`: trusted source.

**Output:** No separate value; the steps above describe any changes or messages.

**Steps:**

1. Validate envelopes before decoding or relaying cold metadata.

#### `OrderProcessingLoop.control`

Source: [line 109](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/OrderProcessingLoop.java#L109).

**Inputs:** `type`: communication between local services family; `buffer`: bytes; `offset`: record; `length`: bytes.

**Output:** No separate value; the steps above describe any changes or messages.

**Steps:**

1. Apply one control command fully before acknowledging it.

#### `OrderProcessingLoop.stop`

Source: [line 143](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/OrderProcessingLoop.java#L143).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Request graceful shutdown; mappings are closed by MatchingEngineApplication after run returns.

### `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/repository/ActiveOrderPool.java`

[Open file](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/repository/ActiveOrderPool.java)

Named definitions:

- `ActiveOrderPool` (line 6): Fixed active-order slot pool with explicit exhaustion and double-release checks.

#### `ActiveOrderPool.ActiveOrderPool`

Source: [line 16](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/repository/ActiveOrderPool.java#L16).

**Inputs:** `capacity`: maximum live orders.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Allocate all objects before matching starts.

#### `ActiveOrderPool.acquire`

Source: [line 31](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/repository/ActiveOrderPool.java#L31).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** slot, or null when full.

**Steps:**

1. Acquire one clean slot.

#### `ActiveOrderPool.release`

Source: [line 44](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/repository/ActiveOrderPool.java#L44).

**Inputs:** `slot`: finished order's slot.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Release a detached slot exactly once.

#### `ActiveOrderPool.available`

Source: [line 57](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/repository/ActiveOrderPool.java#L57).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** free slots.

**Steps:**

1. Inspect available capacity.

#### `ActiveOrderPool.reset`

Source: [line 62](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/repository/ActiveOrderPool.java#L62).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Reset only when all books have been discarded by the engine.

### `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/repository/OrderHistoryRepository.java`

[Open file](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/repository/OrderHistoryRepository.java)

Named definitions:

- `OrderHistoryRepository` (line 9): Fixed-capacity session/ClOrdID index and retained order records; never overwrites history on exhaustion. /

#### `OrderHistoryRepository.OrderHistoryRepository`

Source: [line 23](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/repository/OrderHistoryRepository.java#L23).

**Inputs:** `maxOrders`: accepted order identities per run; `maxAliases`: all seen request IDs per run.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Reserve identity and history storage.

#### `OrderHistoryRepository.locate`

Source: [line 42](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/repository/OrderHistoryRepository.java#L42).

**Inputs:** `session`: session; `key`: client ID key.

**Output:** table offset.

**Steps:**

1. Locate a key using collision-resolving open addressing.

#### `OrderHistoryRepository.contains`

Source: [line 57](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/repository/OrderHistoryRepository.java#L57).

**Inputs:** `session`: owner; `key`: request identity.

**Output:** seen.

**Steps:**

1. Check uniqueness without allocating.

#### `OrderHistoryRepository.remember`

Source: [line 69](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/repository/OrderHistoryRepository.java#L69).

**Inputs:** `session`: owner; `key`: request identity; `order`: existing order or null.

**Output:** false on duplicate/exhaustion.

**Steps:**

1. Reserve a request ID, including rejected requests, and associate an optional order.

#### `OrderHistoryRepository.bind`

Source: [line 87](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/repository/OrderHistoryRepository.java#L87).

**Inputs:** `session`: owner; `key`: ID; `order`: accepted order.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Bind a reserved ID after order allocation.

#### `OrderHistoryRepository.find`

Source: [line 100](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/repository/OrderHistoryRepository.java#L100).

**Inputs:** `session`: owner; `key`: ID.

**Output:** record or null.

**Steps:**

1. Lookup active or finished order by any accepted client-ID alias.

#### `OrderHistoryRepository.create`

Source: [line 110](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/repository/OrderHistoryRepository.java#L110).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** record or null on run-history capacity exhaustion.

**Steps:**

1. Allocate a retained record.

#### `OrderHistoryRepository.get`

Source: [line 124](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/repository/OrderHistoryRepository.java#L124).

**Inputs:** `index`: zero-based index.

**Output:** retained state.

**Steps:**

1. Read a ledger entry for order journey scans.

#### `OrderHistoryRepository.size`

Source: [line 133](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/repository/OrderHistoryRepository.java#L133).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** count.

**Steps:**

1. Count accepted identities.

#### `OrderHistoryRepository.reset`

Source: [line 138](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/repository/OrderHistoryRepository.java#L138).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Release all identities only on coordinated RESET.

### `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/calculation/TradeValueAccumulator.java`

[Open file](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/calculation/TradeValueAccumulator.java)

Named definitions:

- `TradeValueAccumulator` (line 6): Mutable unsigned 128-bit price-times-quantity accumulator; no BigInteger allocations on fills. /

#### `TradeValueAccumulator.clear`

Source: [line 10](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/calculation/TradeValueAccumulator.java#L10).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Reset before reusing a ledger entry.

#### `TradeValueAccumulator.add`

Source: [line 21](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/calculation/TradeValueAccumulator.java#L21).

**Inputs:** `price`: integer paise; `quantity`: units.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Add a positive price/quantity product using two limbs.

#### `TradeValueAccumulator.average`

Source: [line 34](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/calculation/TradeValueAccumulator.java#L34).

**Inputs:** `quantity`: positive total volume.

**Output:** integer paise average.

**Steps:**

1. Divide the accumulated total trade value exactly, truncating sub-paise (one hundredth of a rupee) averages.

### `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/ExchangeInspectionService.java`

[Open file](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/ExchangeInspectionService.java)

Named definitions:

- `ExchangeInspectionService` (line 14): Read-only evidence captured by the matching thread, never by an HTTP thread traversing live books. Retains the latest 1,000 client commands. System-trader traffic does not allocate trace records. A retained rejection identity is distinct from an admitted order or a live queue entry. /
- `Key` (line 15): A named set of fields or actions.
- `Query` (line 17): A named set of fields or actions.

#### `ExchangeInspectionService.ExchangeInspectionService`

Source: [line 34](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/ExchangeInspectionService.java#L34).

**Inputs:** `engine`: engine supplied for this operation.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Attach to one engine; production callers must execute all capture methods on its owner thread.

#### `ExchangeInspectionService.inspect`

Source: [line 45](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/ExchangeInspectionService.java#L45).

**Inputs:** `session`: session supplied for this operation; `clientId`: client id supplied for this operation.

**Output:** an owner-thread saved view of order accounting, queue membership and processing decisions.

**Steps:**

1. Queue an web request inspection; overload fails explicitly instead of delaying matching indefinitely.

#### `ExchangeInspectionService.processRequests`

Source: [line 58](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/ExchangeInspectionService.java#L58).

**Inputs:** `consumer`: consumer supplied for this operation; `producer`: producer supplied for this operation.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Drain a bounded batch between matching batches; each response sees an atomic exchange state.

#### `ExchangeInspectionService.begin`

Source: [line 78](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/ExchangeInspectionService.java#L78).

**Inputs:** `context`: context supplied for this operation.

**Output:** No separate value; the steps above describe any changes or messages.

**Steps:**

1. Capture prior state before validation, including whether an ID was already reserved.

#### `ExchangeInspectionService.step`

Source: [line 95](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/ExchangeInspectionService.java#L95).

**Inputs:** `context`: context supplied for this operation; `stage`: stage supplied for this operation; `responsibility`: responsibility supplied for this operation; `reason`: reason supplied for this operation.

**Output:** No separate value; the steps above describe any changes or messages.

**Steps:**

1. Append a validation or processing decision; bound unusually large extension workflows.

#### `ExchangeInspectionService.finish`

Source: [line 120](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/ExchangeInspectionService.java#L120).

**Inputs:** `context`: context supplied for this operation.

**Output:** No separate value; the steps above describe any changes or messages.

**Steps:**

1. Persist after matching, stop activation and depth publication have finished for this command.

#### `ExchangeInspectionService.reset`

Source: [line 144](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/ExchangeInspectionService.java#L144).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Clear stale evidence when the run resets; generation distinguishes identities reused in a new run.

#### `ExchangeInspectionService.snapshot`

Source: [line 161](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/ExchangeInspectionService.java#L161).

**Inputs:** `session`: session supplied for this operation; `clientId`: client id supplied for this operation.

**Output:** Named values describing saved view.

**Steps:**

1. Read a receipt and current state from the owner thread; missing/evicted evidence is never a pass.

#### `ExchangeInspectionService.execution`

Source: [line 196](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/ExchangeInspectionService.java#L196).

**Inputs:** `order`: order supplied for this operation; `family`: family supplied for this operation; `execution`: execution supplied for this operation; `reason`: reason supplied for this operation; `quantity`: quantity supplied for this operation; `price`: price supplied for this operation.

**Output:** No separate value; the steps above describe any changes or messages.

**Steps:**

1. Retain actual execution decisions, including passive fills and expiry after the submitted command finishes.

#### `ExchangeInspectionService.unnamed function at line 200 column 51`

Source: [line 200](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/ExchangeInspectionService.java#L200).

**Inputs:** `ignored`: ignored.

**Output:** The result of create `ArrayList<>`.

**Steps:**

1. Create `ArrayList<>`.

#### `ExchangeInspectionService.orderState`

Source: [line 230](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/ExchangeInspectionService.java#L230).

**Inputs:** `session`: session supplied for this operation; `clientId`: client id supplied for this operation.

**Output:** Named values describing order state.

**Steps:**

1. Read identity, accounting and queue location without leaking mutable engine objects to callers.

#### `ExchangeInspectionService.invariantErrors`

Source: [line 271](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/ExchangeInspectionService.java#L271).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The requested collection of consistency rule errors values.

**Steps:**

1. Independently inspect accounting, earliest first links, displayed totals and trigger-heap membership. This runs only on explicit inspection/client receipts, outside ordinary system-trader processing.

### `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/OrderMatchingService.java`

[Open file](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/OrderMatchingService.java)

Named definitions:

- `OrderMatchingService` (line 36): Owns book mutation, pooled storage and shared accounting on one engine thread. Execution flow: validate without mutation; reserve identity and acknowledge; execute the compiled behaviors; publish fills and remaining quantity state; then activate stops and notify book-sensitive behaviors. New TIF policy belongs in OrderLifecycleBehavior implementations. Contexts, queues and rejection records are reused. Extensions must not retain contexts or mutate directly linked links directly. matching service operations update depth, history and accounting together. /

#### `OrderMatchingService.OrderMatchingService`

Source: [line 77](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/OrderMatchingService.java#L77).

**Inputs:** `instruments`: published definitions; `clock`: simulation clock; `configuration`: startup facts; `validators`: discovered checks; `behaviors`: discovered workflows; `eventSink`: output port; `liveCapacity`: simultaneous orders; `historyCapacity`: accepted order identities per run.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Preallocate active slots and history; compile supplied extensions before any order is accepted.

#### `OrderMatchingService.start`

Source: [line 109](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/OrderMatchingService.java#L109).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Allocate instrument ladders at START and publish initial empty depth.

#### `OrderMatchingService.book`

Source: [line 136](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/OrderMatchingService.java#L136).

**Inputs:** `index`: table slot.

**Output:** book or null.

**Steps:**

1. Read an initialized book.

#### `OrderMatchingService.isTrading`

Source: [line 145](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/OrderMatchingService.java#L145).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** true only during continuous execution.

**Steps:**

1. Read exchange admission state.

#### `OrderMatchingService.isEnded`

Source: [line 154](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/OrderMatchingService.java#L154).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** ended.

**Steps:**

1. Read end-of-day order journey state.

#### `OrderMatchingService.onOrderCommand`

Source: [line 165](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/OrderMatchingService.java#L165).

**Inputs:** `buffer`: command bytes; `offset`: record start; `isSystemPipe`: trusted control-owned source.

**Output:** No separate value; the steps above describe any changes or messages.

**Steps:**

1. Process one binary command through common gates and its compiled composition.

#### `OrderMatchingService.admit`

Source: [line 223](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/OrderMatchingService.java#L223).

**Inputs:** `context`: validated command.

**Output:** No separate value; the steps above describe any changes or messages.

**Steps:**

1. Allocate a new ledger record and active slot only after all validation passed. Reserve the unchangeable session/client identity first, link the live slot, copy accepted fields, then emit New before matching. finished records stay in the ledger even after their slot is recycled, so later status requests cannot accidentally refer to a different order.

#### `OrderMatchingService.assignMutable`

Source: [line 268](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/OrderMatchingService.java#L268).

**Inputs:** `order`: destination; `context`: validated replacement/new command.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Copy accepted mutable fields without touching accounting or identity.

#### `OrderMatchingService.replace`

Source: [line 291](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/OrderMatchingService.java#L291).

**Inputs:** `context`: validated replacement.

**Output:** No separate value; the steps above describe any changes or messages.

**Steps:**

1. Replace atomically after check before sending or matching checks; quantity reductions can retain earliest first position. Reserve the new client identity before touching the target. A pure quantity reduction updates visible depth in place; other changes detach and reroute with fresh priority. Rejections must occur in validation, since no rollback is possible after the Replaced reported event is published.

#### `OrderMatchingService.cancel`

Source: [line 337](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/OrderMatchingService.java#L337).

**Inputs:** `context`: validated cancel.

**Output:** No separate value; the steps above describe any changes or messages.

**Steps:**

1. Remove an order by its latest accepted client-ID chain.

#### `OrderMatchingService.status`

Source: [line 355](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/OrderMatchingService.java#L355).

**Inputs:** `context`: status request.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Return active or retained finished accounting without consuming a new client-ID.

#### `OrderMatchingService.dispute`

Source: [line 367](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/OrderMatchingService.java#L367).

**Inputs:** `context`: DK request.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Log a comparison and checking request without changing matching state.

#### `OrderMatchingService.limit`

Source: [line 377](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/OrderMatchingService.java#L377).

**Inputs:** `context`: admitted order.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Use explicit limit pricing.

#### `OrderMatchingService.market`

Source: [line 386](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/OrderMatchingService.java#L386).

**Inputs:** `context`: admitted order.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Use the relevant current price band as market-price protection.

#### `OrderMatchingService.marketToLimit`

Source: [line 399](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/OrderMatchingService.java#L399).

**Inputs:** `context`: admitted order.

**Output:** No separate value; the steps above describe any changes or messages.

**Steps:**

1. Limit MTL to the best opposite price; cancel if no quote exists.

#### `OrderMatchingService.stop`

Source: [line 417](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/OrderMatchingService.java#L417).

**Inputs:** `context`: admitted order; `isLimit`: stop-limit flag; `isTouched`: inverse trigger flag.

**Output:** No separate value; the steps above describe any changes or messages.

**Steps:**

1. Park stop/MIT orders invisibly, or route an already triggered order into normal pricing.

#### `OrderMatchingService.pegPrice`

Source: [line 436](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/OrderMatchingService.java#L436).

**Inputs:** `order`: pegged order.

**Output:** effective paise, or zero when its reference is unavailable.

**Steps:**

1. Compute a peg reference and apply starting position/cap with conservative tick rounding.

#### `OrderMatchingService.previewPegPrice`

Source: [line 483](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/OrderMatchingService.java#L483).

**Inputs:** `context`: proposed new or replace command.

**Output:** current effective price, or zero if no valid reference exists.

**Steps:**

1. Resolve proposed peg fields before admission so a failed replacement leaves its target intact.

#### `OrderMatchingService.peg`

Source: [line 496](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/OrderMatchingService.java#L496).

**Inputs:** `context`: admitted order.

**Output:** No separate value; the steps above describe any changes or messages.

**Steps:**

1. Route pegged or trailing-stop-peg orders using current real book references.

#### `OrderMatchingService.crosses`

Source: [line 526](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/OrderMatchingService.java#L526).

**Inputs:** `context`: order context.

**Output:** immediately marketable.

**Steps:**

1. Determine whether an admitted limit would cross the opposite best.

#### `OrderMatchingService.qualifies`

Source: [line 538](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/OrderMatchingService.java#L538).

**Inputs:** `order`: aggressor; `price`: resting price.

**Output:** eligible.

**Steps:**

1. Check price and strict-limit restrictions.

#### `OrderMatchingService.selfTradePolicy`

Source: [line 551](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/OrderMatchingService.java#L551).

**Inputs:** `incoming`: aggressor; `resting`: resting order.

**Output:** STP action or NONE.

**Steps:**

1. Resolve whether a self-match rule applies, exempting system-to-system matching.

#### `OrderMatchingService.available`

Source: [line 570](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/OrderMatchingService.java#L570).

**Inputs:** `context`: aggressor.

**Output:** executable quantity, capped at incoming leaves.

**Steps:**

1. Read-only executable-quantity check before sending or matching used by FOK/AON/MinQty. Walk eligible levels and simulate each earliest first slice using reusable queue/quantity arrays. Icebergs rejoin the tail exactly as in matching; hidden reserves must not jump ahead of an rules against a participant trading with itself blocker. CANCEL_NEWEST and decrement policies stop the sweep; CANCEL_OLDEST skips self quotes. No resting order, price level, cumulative quantity or trade counter changes during check before sending or matching. rules against a participant trading with itself and resting minimum-size restrictions use exactly the same predicates as matching.

#### `OrderMatchingService.match`

Source: [line 632](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/OrderMatchingService.java#L632).

**Inputs:** `context`: admitted aggressor.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Match the aggressor against earliest first displayed slices; replenish icebergs at tail. For each eligible quote, apply rules against a participant trading with itself before changing accounting. Real fills reduce visible depth, update both participants and publish two reports sharing one trade ID. Replenishment moves hidden reserves behind existing peers. Triggered orders wait until this complete sweep finishes, preserving the atomicity assumed by FOK check before sending or matching.

#### `OrderMatchingService.eligibleResting`

Source: [line 691](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/OrderMatchingService.java#L691).

**Inputs:** `incoming`: aggressor; `ladder`: opposite book.

**Output:** candidate or null.

**Steps:**

1. Find the first executable resting order, skipping minimum-size constrained quotes.

#### `OrderMatchingService.fill`

Source: [line 716](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/OrderMatchingService.java#L716).

**Inputs:** `order`: participant; `quantity`: units; `price`: paise.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Update cumulative quantity and exact 128-bit total trade value.

#### `OrderMatchingService.decrement`

Source: [line 730](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/OrderMatchingService.java#L730).

**Inputs:** `order`: participant; `quantity`: overlap removed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Apply decrement-and-cancel without manufacturing a trade.

#### `OrderMatchingService.rest`

Source: [line 755](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/OrderMatchingService.java#L755).

**Inputs:** `context`: admitted remaining quantity.

**Output:** No separate value; the steps above describe any changes or messages.

**Steps:**

1. Rest a remaining quantity unless pricing requires cancellation.

#### `OrderMatchingService.display`

Source: [line 773](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/OrderMatchingService.java#L773).

**Inputs:** `order`: live order.

**Output:** displayed units.

**Steps:**

1. Compute only the visible iceberg slice.

#### `OrderMatchingService.cancelUnfilled`

Source: [line 782](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/OrderMatchingService.java#L782).

**Inputs:** `context`: order context.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Cancel an unfilled remaining quantity and stop its pipeline.

#### `OrderMatchingService.cancelOrder`

Source: [line 793](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/OrderMatchingService.java#L793).

**Inputs:** `order`: live order; `status`: C expiry or 4 cancel.

**Output:** No separate value; the steps above describe any changes or messages.

**Steps:**

1. Remove an active order and publish finished accounting.

#### `OrderMatchingService.detach`

Source: [line 806](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/OrderMatchingService.java#L806).

**Inputs:** `slot`: active slot.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Detach from either active or trigger book before reusing a slot.

#### `OrderMatchingService.terminal`

Source: [line 821](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/OrderMatchingService.java#L821).

**Inputs:** `order`: finished order.

**Output:** No separate value; the steps above describe any changes or messages.

**Steps:**

1. Release only the live slot; retain ledger fields for later status requests.

#### `OrderMatchingService.report`

Source: [line 843](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/OrderMatchingService.java#L843).

**Inputs:** `order`: participant; `family`: event family; `execution`: execution code; `reason`: reject/restatement reason; `quantity`: last quantity; `price`: last price; `matchId`: shared trade identity.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Assert accounting before every outbound report.

#### `OrderMatchingService.reject`

Source: [line 871](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/OrderMatchingService.java#L871).

**Inputs:** `context`: rejected command; `reason`: shared reason.

**Output:** No separate value; the steps above describe any changes or messages.

**Steps:**

1. Publish an isolated rejection without mutating a live target. Remember rejected IDs to prevent reuse. New-order failures use a negative internal identity (mapped to wire OrderID=NONE); cancel/replace failures use a separate reported event family and retain the target accounting. An obsolete OrigClOrdID is unknown even when an older alias resolves.

#### `OrderMatchingService.collectTriggers`

Source: [line 909](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/OrderMatchingService.java#L909).

**Inputs:** `book`: affected instrument.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Capture every trigger crossed by this trade; execute after the current atomic sweep.

#### `OrderMatchingService.collectHeap`

Source: [line 920](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/OrderMatchingService.java#L920).

**Inputs:** `heap`: trigger side; `lastPrice`: actual LTP.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Move crossed triggers to the reusable work queue.

#### `OrderMatchingService.drainTriggers`

Source: [line 934](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/OrderMatchingService.java#L934).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Resume triggered orders through routing/matching/remaining quantity extensions without a second New acceptance reply.

#### `OrderMatchingService.loadContext`

Source: [line 954](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/OrderMatchingService.java#L954).

**Inputs:** `context`: reusable destination; `order`: source.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Populate a reusable current working details from retained state for triggers and order journey hooks.

#### `OrderMatchingService.refreshPegs`

Source: [line 996](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/OrderMatchingService.java#L996).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Notify book-sensitive plugins once per external command, avoiding recursive quote feedback. saved view live slots into reusable storage before invoking callbacks: a function called after an reported event can match and release another slot, invalidating a traversal that relied on its liveNext pointer. References are cleared after use and finished slots are skipped. Newly admitted orders join the next external-command notification cycle rather than causing recursive repricing.

#### `OrderMatchingService.activateIfFillable`

Source: [line 1020](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/OrderMatchingService.java#L1020).

**Inputs:** `context`: resting order; `minimum`: required executable quantity.

**Output:** No separate value; the steps above describe any changes or messages.

**Steps:**

1. Reactivate a resting quantity-constrained order only when its complete entry threshold is available.

#### `OrderMatchingService.repricePeg`

Source: [line 1035](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/OrderMatchingService.java#L1035).

**Inputs:** `context`: existing order context.

**Output:** No separate value; the steps above describe any changes or messages.

**Steps:**

1. Reprice one pegged order after a completed book change.

#### `OrderMatchingService.lifecycle`

Source: [line 1071](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/OrderMatchingService.java#L1071).

**Inputs:** `action`: 0 clock,1 halt,2 disconnect; `session`: disconnect owner.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Invoke extension order journey hooks on a stable next pointer while cancellations unlink current slots.

#### `OrderMatchingService.onClock`

Source: [line 1091](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/OrderMatchingService.java#L1091).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Expire GTD and other registered time-dependent behaviors.

#### `OrderMatchingService.halt`

Source: [line 1096](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/OrderMatchingService.java#L1096).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Halt instruments and invoke cancellation-on-halt extensions.

#### `OrderMatchingService.resume`

Source: [line 1108](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/OrderMatchingService.java#L1108).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Resume instrument status without changing clock ownership.

#### `OrderMatchingService.sessionDropped`

Source: [line 1123](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/OrderMatchingService.java#L1123).

**Inputs:** `session`: disconnected session.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Cancel registered disconnect-sensitive orders.

#### `OrderMatchingService.end`

Source: [line 1128](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/OrderMatchingService.java#L1128).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Finalize Day/GTD order journey before acknowledging control.

#### `OrderMatchingService.reset`

Source: [line 1135](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/OrderMatchingService.java#L1135).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Clear completed run state and permit fresh START.

#### `OrderMatchingService.publishDepth`

Source: [line 1149](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/OrderMatchingService.java#L1149).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Publish only changed books after a complete command.

### `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/publication/EventPublisher.java`

[Open file](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/publication/EventPublisher.java)

Named definitions:

- `EventPublisher` (line 16): Sole broadcast writer using reusable encoding buffers and monotonically increasing sequence numbers. /

#### `EventPublisher.EventPublisher`

Source: [line 27](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/publication/EventPublisher.java#L27).

**Inputs:** `transmitter`: shared broadcast.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Bind the engine-owned transmitter.

#### `EventPublisher.report`

Source: [line 43](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/publication/EventPublisher.java#L43).

**Inputs:** `order`: current state; `eventType`: family; `execType`: shared code; `rejectCode`: reason; `lastQty`: fill units; `lastPrice`: paise; `tradeId`: match identity; `time`: epoch.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Encode and publish one report; status replies use execution report ID zero.

#### `EventPublisher.depth`

Source: [line 83](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/publication/EventPublisher.java#L83).

**Inputs:** `instrument`: table index; `book`: source; `time`: epoch.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. saved view ten visible levels per side into a single atomic record.

#### `EventPublisher.writeSide`

Source: [line 97](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/publication/EventPublisher.java#L97).

**Inputs:** `ladder`: side; `isBid`: bid flag.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Copy populated levels best-first.

#### `EventPublisher.control`

Source: [line 112](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/publication/EventPublisher.java#L112).

**Inputs:** `eventType`: family; `correlation`: command ID; `time`: epoch.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Publish order journey acceptance reply or heartbeat.

### `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/publication/EventSink.java`

[Open file](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/publication/EventSink.java)

Named definitions:

- `EventSink` (line 7): Allocation-free output port; tests substitute capture sinks without changing matching code.

#### `EventSink.report`

Source: [line 20](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/publication/EventSink.java#L20).

**Inputs:** `order`: state; `eventType`: shared event family; `execType`: FIX-neutral execution code; `rejectCode`: shared reason; `lastQty`: fill units; `lastPrice`: paise; `tradeId`: shared match ID; `time`: simulated epoch.

**Output:** No separate returned value; any changes are listed in the steps.

**Steps:**

1. Publish an order report after accounting assertions.

#### `EventSink.depth`

Source: [line 37](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/publication/EventSink.java#L37).

**Inputs:** `instrument`: table index; `book`: current book; `time`: epoch.

**Output:** No separate returned value; any changes are listed in the steps.

**Steps:**

1. Publish a complete depth saved view.

#### `EventSink.control`

Source: [line 46](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/publication/EventSink.java#L46).

**Inputs:** `eventType`: family; `correlation`: request ID; `time`: epoch.

**Output:** No separate returned value; any changes are listed in the steps.

**Steps:**

1. Publish an engine/control reported event.

### `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/validation/ClientOrderIdentityValidator.java`

[Open file](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/validation/ClientOrderIdentityValidator.java)

Named definitions:

- `ClientOrderIdentityValidator` (line 12): Enforce session-scoped identity uniqueness, latest replacement chains and unchangeable target fields. /

#### `ClientOrderIdentityValidator.id`

Source: [line 19](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/validation/ClientOrderIdentityValidator.java#L19).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** YAML name.

**Steps:**

1. Stable registration ID.

#### `ClientOrderIdentityValidator.gate`

Source: [line 28](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/validation/ClientOrderIdentityValidator.java#L28).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** gate precedence.

**Steps:**

1. Owning gate.

#### `ClientOrderIdentityValidator.validate`

Source: [line 38](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/validation/ClientOrderIdentityValidator.java#L38).

**Inputs:** `context`: decoded command.

**Output:** shared reason or zero.

**Steps:**

1. Validate only fields owned by this gate; later checks cannot mask earlier failures.

### `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/validation/InstrumentStatusValidator.java`

[Open file](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/validation/InstrumentStatusValidator.java)

Named definitions:

- `InstrumentStatusValidator` (line 12): Check known sessions, instrument availability, trading phase and permitted account identity first. /

#### `InstrumentStatusValidator.id`

Source: [line 19](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/validation/InstrumentStatusValidator.java#L19).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** YAML name.

**Steps:**

1. Stable registration ID.

#### `InstrumentStatusValidator.gate`

Source: [line 28](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/validation/InstrumentStatusValidator.java#L28).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** gate precedence.

**Steps:**

1. Owning gate.

#### `InstrumentStatusValidator.validate`

Source: [line 38](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/validation/InstrumentStatusValidator.java#L38).

**Inputs:** `context`: decoded command.

**Output:** shared reason or zero.

**Steps:**

1. Validate only fields owned by this gate; later checks cannot mask earlier failures.

### `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/validation/LotAndTickValidator.java`

[Open file](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/validation/LotAndTickValidator.java)

Named definitions:

- `LotAndTickValidator` (line 10): Check positive bounded quantity, lot/tick alignment and optional quantity-field semantics.

#### `LotAndTickValidator.id`

Source: [line 17](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/validation/LotAndTickValidator.java#L17).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** YAML name.

**Steps:**

1. Stable registration ID.

#### `LotAndTickValidator.gate`

Source: [line 26](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/validation/LotAndTickValidator.java#L26).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** gate precedence.

**Steps:**

1. Owning gate.

#### `LotAndTickValidator.validate`

Source: [line 36](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/validation/LotAndTickValidator.java#L36).

**Inputs:** `context`: decoded command.

**Output:** shared reason or zero.

**Steps:**

1. Validate only fields owned by this gate; later checks cannot mask earlier failures.

### `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/validation/OrderCombinationValidator.java`

[Open file](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/validation/OrderCombinationValidator.java)

Named definitions:

- `OrderCombinationValidator` (line 12): Reject disabled version, segment, type, TIF and modifier combinations using compiled configuration. /

#### `OrderCombinationValidator.id`

Source: [line 19](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/validation/OrderCombinationValidator.java#L19).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** YAML name.

**Steps:**

1. Stable registration ID.

#### `OrderCombinationValidator.gate`

Source: [line 28](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/validation/OrderCombinationValidator.java#L28).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** gate precedence.

**Steps:**

1. Owning gate.

#### `OrderCombinationValidator.validate`

Source: [line 38](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/validation/OrderCombinationValidator.java#L38).

**Inputs:** `context`: decoded command.

**Output:** shared reason or zero.

**Steps:**

1. Validate only fields owned by this gate; later checks cannot mask earlier failures.

### `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/validation/PriceBandValidator.java`

[Open file](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/validation/PriceBandValidator.java)

Named definitions:

- `PriceBandValidator` (line 10): Enforce fixed ladder bounds and current circuit limits before any book mutation.

#### `PriceBandValidator.id`

Source: [line 17](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/validation/PriceBandValidator.java#L17).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** YAML name.

**Steps:**

1. Stable registration ID.

#### `PriceBandValidator.gate`

Source: [line 26](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/validation/PriceBandValidator.java#L26).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** gate precedence.

**Steps:**

1. Owning gate.

#### `PriceBandValidator.validate`

Source: [line 36](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/validation/PriceBandValidator.java#L36).

**Inputs:** `context`: decoded command.

**Output:** shared reason or zero.

**Steps:**

1. Validate only fields owned by this gate; later checks cannot mask earlier failures.

### `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/AllOrNoneConstraint.java`

[Open file](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/AllOrNoneConstraint.java)

Named definitions:

- `AllOrNoneConstraint` (line 13): Require the complete remaining quantity before matching; retry resting orders when shares available to trade changes. /

#### `AllOrNoneConstraint.onBookChange`

Source: [line 20](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/AllOrNoneConstraint.java#L20).

**Inputs:** `context`: live order.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Wake a resting AON when accumulated opposite shares available to trade can satisfy the whole order.

#### `AllOrNoneConstraint.id`

Source: [line 29](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/AllOrNoneConstraint.java#L29).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** YAML registration.

**Steps:**

1. Stable extension identity.

#### `AllOrNoneConstraint.slot`

Source: [line 38](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/AllOrNoneConstraint.java#L38).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** exclusive slot or shared constraint.

**Steps:**

1. Declare the composition role.

#### `AllOrNoneConstraint.run`

Source: [line 49](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/AllOrNoneConstraint.java#L49).

**Inputs:** `stage`: ordered execution stage; `context`: current command.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Apply only this behavior's current processing step; all book changes use the matching matching service's consistency rule-preserving operations.

### `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/CancelHandler.java`

[Open file](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/CancelHandler.java)

Named definitions:

- `CancelHandler` (line 12): Resolve a validated latest client-ID chain, cancel its remaining quantity and retain finished accounting. /

#### `CancelHandler.id`

Source: [line 19](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/CancelHandler.java#L19).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** YAML registration.

**Steps:**

1. Stable extension identity.

#### `CancelHandler.slot`

Source: [line 28](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/CancelHandler.java#L28).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** exclusive slot or shared constraint.

**Steps:**

1. Declare the composition role.

#### `CancelHandler.run`

Source: [line 39](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/CancelHandler.java#L39).

**Inputs:** `stage`: ordered execution stage; `context`: current command.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Apply only this behavior's current processing step; all book changes use the matching matching service's consistency rule-preserving operations.

### `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/CancelIfNotBestConstraint.java`

[Open file](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/CancelIfNotBestConstraint.java)

Named definitions:

- `CancelIfNotBestConstraint` (line 10): Cancel orders whose effective price falls behind the current best quote on their own side.

#### `CancelIfNotBestConstraint.id`

Source: [line 17](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/CancelIfNotBestConstraint.java#L17).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** YAML registration.

**Steps:**

1. Stable extension identity.

#### `CancelIfNotBestConstraint.slot`

Source: [line 26](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/CancelIfNotBestConstraint.java#L26).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** exclusive slot or shared constraint.

**Steps:**

1. Declare the composition role.

#### `CancelIfNotBestConstraint.run`

Source: [line 37](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/CancelIfNotBestConstraint.java#L37).

**Inputs:** `stage`: ordered execution stage; `context`: current command.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Apply only this behavior's current processing step; all book changes use the matching matching service's consistency rule-preserving operations.

#### `CancelIfNotBestConstraint.onBookChange`

Source: [line 53](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/CancelIfNotBestConstraint.java#L53).

**Inputs:** `context`: order and clock.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Apply this workflow's order journey policy to a live order.

### `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/CancelOnDisconnect.java`

[Open file](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/CancelOnDisconnect.java)

Named definitions:

- `CancelOnDisconnect` (line 10): Cancel opted-in orders when their owning external session disconnects.

#### `CancelOnDisconnect.id`

Source: [line 17](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/CancelOnDisconnect.java#L17).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** YAML registration.

**Steps:**

1. Stable extension identity.

#### `CancelOnDisconnect.slot`

Source: [line 26](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/CancelOnDisconnect.java#L26).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** exclusive slot or shared constraint.

**Steps:**

1. Declare the composition role.

#### `CancelOnDisconnect.run`

Source: [line 37](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/CancelOnDisconnect.java#L37).

**Inputs:** `stage`: ordered execution stage; `context`: current command.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Apply only this behavior's current processing step; all book changes use the matching matching service's consistency rule-preserving operations.

#### `CancelOnDisconnect.onDisconnect`

Source: [line 44](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/CancelOnDisconnect.java#L44).

**Inputs:** `context`: order and clock.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Apply this workflow's order journey policy to a live order.

### `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/CancelOnHalt.java`

[Open file](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/CancelOnHalt.java)

Named definitions:

- `CancelOnHalt` (line 10): Cancel only orders carrying the configured halt-sensitive flag when the exchange halts.

#### `CancelOnHalt.id`

Source: [line 17](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/CancelOnHalt.java#L17).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** YAML registration.

**Steps:**

1. Stable extension identity.

#### `CancelOnHalt.slot`

Source: [line 26](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/CancelOnHalt.java#L26).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** exclusive slot or shared constraint.

**Steps:**

1. Declare the composition role.

#### `CancelOnHalt.run`

Source: [line 37](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/CancelOnHalt.java#L37).

**Inputs:** `stage`: ordered execution stage; `context`: current command.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Apply only this behavior's current processing step; all book changes use the matching matching service's consistency rule-preserving operations.

#### `CancelOnHalt.onHalt`

Source: [line 44](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/CancelOnHalt.java#L44).

**Inputs:** `context`: order and clock.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Apply this workflow's order journey policy to a live order.

### `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/DayOrderPolicy.java`

[Open file](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/DayOrderPolicy.java)

Named definitions:

- `DayOrderPolicy` (line 11): Rest eligible residuals during the run and expire them when control completes end-of-day.

#### `DayOrderPolicy.id`

Source: [line 18](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/DayOrderPolicy.java#L18).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** YAML registration.

**Steps:**

1. Stable extension identity.

#### `DayOrderPolicy.slot`

Source: [line 27](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/DayOrderPolicy.java#L27).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** exclusive slot or shared constraint.

**Steps:**

1. Declare the composition role.

#### `DayOrderPolicy.run`

Source: [line 38](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/DayOrderPolicy.java#L38).

**Inputs:** `stage`: ordered execution stage; `context`: current command.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Apply only this behavior's current processing step; all book changes use the matching matching service's consistency rule-preserving operations.

#### `DayOrderPolicy.validate`

Source: [line 48](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/DayOrderPolicy.java#L48).

**Inputs:** `context`: command.

**Output:** shared reason or zero.

**Steps:**

1. Validate this workflow before admission.

#### `DayOrderPolicy.onClock`

Source: [line 57](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/DayOrderPolicy.java#L57).

**Inputs:** `context`: order and clock.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Apply this workflow's order journey policy to a live order.

### `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/FillOrKillPolicy.java`

[Open file](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/FillOrKillPolicy.java)

Named definitions:

- `FillOrKillPolicy` (line 11): Fill-or-kill extension: check before acting executable shares available to trade before any book mutation.

#### `FillOrKillPolicy.id`

Source: [line 18](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/FillOrKillPolicy.java#L18).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** stable ID.

**Steps:**

1. YAML registration identifier.

#### `FillOrKillPolicy.slot`

Source: [line 27](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/FillOrKillPolicy.java#L27).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** exclusive slot.

**Steps:**

1. Claim one time-in-force role.

#### `FillOrKillPolicy.validate`

Source: [line 37](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/FillOrKillPolicy.java#L37).

**Inputs:** `context`: command.

**Output:** shared reason or zero.

**Steps:**

1. Reject expiry fields because FOK completes immediately.

#### `FillOrKillPolicy.run`

Source: [line 50](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/FillOrKillPolicy.java#L50).

**Inputs:** `stage`: current stage; `context`: admitted order.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Count executable shares available to trade using the matching service's price, rules against a participant trading with itself and resting-size predicates.
2. Cancel without touching resting orders if the entire quantity cannot execute.
3. Let the unchanged matcher fill a successful check before sending or matching atomically on its sole thread.

### `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/GoodUntilCancelledPolicy.java`

[Open file](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/GoodUntilCancelledPolicy.java)

Named definitions:

- `GoodUntilCancelledPolicy` (line 13): Rest eligible residuals across end-of-day until explicit cancellation or coordinated run reset. /

#### `GoodUntilCancelledPolicy.id`

Source: [line 20](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/GoodUntilCancelledPolicy.java#L20).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** YAML registration.

**Steps:**

1. Stable extension identity.

#### `GoodUntilCancelledPolicy.slot`

Source: [line 29](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/GoodUntilCancelledPolicy.java#L29).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** exclusive slot or shared constraint.

**Steps:**

1. Declare the composition role.

#### `GoodUntilCancelledPolicy.run`

Source: [line 40](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/GoodUntilCancelledPolicy.java#L40).

**Inputs:** `stage`: ordered execution stage; `context`: current command.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Apply only this behavior's current processing step; all book changes use the matching matching service's consistency rule-preserving operations.

#### `GoodUntilCancelledPolicy.validate`

Source: [line 50](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/GoodUntilCancelledPolicy.java#L50).

**Inputs:** `context`: command.

**Output:** shared reason or zero.

**Steps:**

1. Validate this workflow before admission.

### `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/GoodUntilDatePolicy.java`

[Open file](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/GoodUntilDatePolicy.java)

Named definitions:

- `GoodUntilDatePolicy` (line 11): Require a future expiry, rest eligible residuals and expire before matching at the deadline.

#### `GoodUntilDatePolicy.id`

Source: [line 18](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/GoodUntilDatePolicy.java#L18).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** YAML registration.

**Steps:**

1. Stable extension identity.

#### `GoodUntilDatePolicy.slot`

Source: [line 27](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/GoodUntilDatePolicy.java#L27).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** exclusive slot or shared constraint.

**Steps:**

1. Declare the composition role.

#### `GoodUntilDatePolicy.run`

Source: [line 38](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/GoodUntilDatePolicy.java#L38).

**Inputs:** `stage`: ordered execution stage; `context`: current command.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Apply only this behavior's current processing step; all book changes use the matching matching service's consistency rule-preserving operations.

#### `GoodUntilDatePolicy.validate`

Source: [line 48](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/GoodUntilDatePolicy.java#L48).

**Inputs:** `context`: command.

**Output:** shared reason or zero.

**Steps:**

1. Validate this workflow before admission.

#### `GoodUntilDatePolicy.onClock`

Source: [line 60](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/GoodUntilDatePolicy.java#L60).

**Inputs:** `context`: order and clock.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Apply this workflow's order journey policy to a live order.

### `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/IcebergDisplay.java`

[Open file](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/IcebergDisplay.java)

Named definitions:

- `IcebergDisplay` (line 16): Declares the optional disclosed-quantity role in a compiled composition. The matching service applies MaxFloor when resting and replenishing every slice, because visible depth and directly linked earliest first links must change atomically. This marker makes that capability explicit in YAML; lot/segment/TIF validators reject invalid disclosure before admission. /

#### `IcebergDisplay.id`

Source: [line 23](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/IcebergDisplay.java#L23).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** YAML registration.

**Steps:**

1. Stable extension identity.

#### `IcebergDisplay.slot`

Source: [line 32](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/IcebergDisplay.java#L32).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** exclusive slot or shared constraint.

**Steps:**

1. Declare the composition role.

#### `IcebergDisplay.run`

Source: [line 42](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/IcebergDisplay.java#L42).

**Inputs:** `stage`: ordered execution stage; `context`: current command.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Declare display support; the matching service performs slice accounting during rest and replenishment.

### `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/ImmediateOrCancelPolicy.java`

[Open file](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/ImmediateOrCancelPolicy.java)

Named definitions:

- `ImmediateOrCancelPolicy` (line 11): Immediate-or-cancel extension: use ordinary matching and cancel every unfilled remaining quantity.

#### `ImmediateOrCancelPolicy.id`

Source: [line 18](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/ImmediateOrCancelPolicy.java#L18).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** registration ID.

**Steps:**

1. Identify this implementation to the YAML compiler.

#### `ImmediateOrCancelPolicy.slot`

Source: [line 27](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/ImmediateOrCancelPolicy.java#L27).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** exclusive role.

**Steps:**

1. Occupy the one time-in-force slot.

#### `ImmediateOrCancelPolicy.validate`

Source: [line 37](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/ImmediateOrCancelPolicy.java#L37).

**Inputs:** `context`: incoming command.

**Output:** shared reason or zero.

**Steps:**

1. Reject expiry numbered message fields before acceptance reply; IOC cannot persist to an expiry.

#### `ImmediateOrCancelPolicy.run`

Source: [line 48](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/ImmediateOrCancelPolicy.java#L48).

**Inputs:** `stage`: current pipeline stage; `context`: admitted order with updated accounting.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Leave routing and matching to the selected pricing/matcher behaviors. After the immediate sweep, cancel any remaining quantity through the matching service so it never enters the resting book.

### `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/LimitOrBetterPricing.java`

[Open file](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/LimitOrBetterPricing.java)

Named definitions:

- `LimitOrBetterPricing` (line 13): Use the same limit-price routing and resting-price execution as a modern electronic limit order. /

#### `LimitOrBetterPricing.id`

Source: [line 20](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/LimitOrBetterPricing.java#L20).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** YAML registration.

**Steps:**

1. Stable extension identity.

#### `LimitOrBetterPricing.slot`

Source: [line 29](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/LimitOrBetterPricing.java#L29).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** exclusive slot or shared constraint.

**Steps:**

1. Declare the composition role.

#### `LimitOrBetterPricing.run`

Source: [line 40](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/LimitOrBetterPricing.java#L40).

**Inputs:** `stage`: ordered execution stage; `context`: current command.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Apply only this behavior's current processing step; all book changes use the matching matching service's consistency rule-preserving operations.

#### `LimitOrBetterPricing.validate`

Source: [line 50](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/LimitOrBetterPricing.java#L50).

**Inputs:** `context`: command.

**Output:** shared reason or zero.

**Steps:**

1. Validate this workflow before admission.

### `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/LimitPricing.java`

[Open file](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/LimitPricing.java)

Named definitions:

- `LimitPricing` (line 11): Require an explicit tick-aligned price and route matching through that hard price limit.

#### `LimitPricing.id`

Source: [line 18](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/LimitPricing.java#L18).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** YAML registration.

**Steps:**

1. Stable extension identity.

#### `LimitPricing.slot`

Source: [line 27](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/LimitPricing.java#L27).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** exclusive slot or shared constraint.

**Steps:**

1. Declare the composition role.

#### `LimitPricing.run`

Source: [line 38](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/LimitPricing.java#L38).

**Inputs:** `stage`: ordered execution stage; `context`: current command.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Apply only this behavior's current processing step; all book changes use the matching matching service's consistency rule-preserving operations.

#### `LimitPricing.validate`

Source: [line 48](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/LimitPricing.java#L48).

**Inputs:** `context`: command.

**Output:** shared reason or zero.

**Steps:**

1. Validate this workflow before admission.

### `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/MarketIfTouchedPricing.java`

[Open file](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/MarketIfTouchedPricing.java)

Named definitions:

- `MarketIfTouchedPricing` (line 14): Park an inverse-direction trigger and route as protected market when a trade touches its threshold. /

#### `MarketIfTouchedPricing.id`

Source: [line 21](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/MarketIfTouchedPricing.java#L21).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** YAML registration.

**Steps:**

1. Stable extension identity.

#### `MarketIfTouchedPricing.slot`

Source: [line 30](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/MarketIfTouchedPricing.java#L30).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** exclusive slot or shared constraint.

**Steps:**

1. Declare the composition role.

#### `MarketIfTouchedPricing.run`

Source: [line 41](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/MarketIfTouchedPricing.java#L41).

**Inputs:** `stage`: ordered execution stage; `context`: current command.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Apply only this behavior's current processing step; all book changes use the matching matching service's consistency rule-preserving operations.

#### `MarketIfTouchedPricing.validate`

Source: [line 51](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/MarketIfTouchedPricing.java#L51).

**Inputs:** `context`: command.

**Output:** shared reason or zero.

**Steps:**

1. Validate this workflow before admission.

### `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/MarketPricing.java`

[Open file](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/MarketPricing.java)

Named definitions:

- `MarketPricing` (line 14): Reject explicit price/stop fields and sweep within current price-band protection; residuals cancel. /

#### `MarketPricing.id`

Source: [line 21](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/MarketPricing.java#L21).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** YAML registration.

**Steps:**

1. Stable extension identity.

#### `MarketPricing.slot`

Source: [line 30](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/MarketPricing.java#L30).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** exclusive slot or shared constraint.

**Steps:**

1. Declare the composition role.

#### `MarketPricing.run`

Source: [line 41](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/MarketPricing.java#L41).

**Inputs:** `stage`: ordered execution stage; `context`: current command.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Apply only this behavior's current processing step; all book changes use the matching matching service's consistency rule-preserving operations.

#### `MarketPricing.validate`

Source: [line 51](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/MarketPricing.java#L51).

**Inputs:** `context`: command.

**Output:** shared reason or zero.

**Steps:**

1. Validate this workflow before admission.

### `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/MarketToLimitPricing.java`

[Open file](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/MarketToLimitPricing.java)

Named definitions:

- `MarketToLimitPricing` (line 11): Match only the current best opposite level and rest any remaining quantity at its executed price.

#### `MarketToLimitPricing.id`

Source: [line 18](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/MarketToLimitPricing.java#L18).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** YAML registration.

**Steps:**

1. Stable extension identity.

#### `MarketToLimitPricing.slot`

Source: [line 27](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/MarketToLimitPricing.java#L27).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** exclusive slot or shared constraint.

**Steps:**

1. Declare the composition role.

#### `MarketToLimitPricing.run`

Source: [line 38](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/MarketToLimitPricing.java#L38).

**Inputs:** `stage`: ordered execution stage; `context`: current command.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Apply only this behavior's current processing step; all book changes use the matching matching service's consistency rule-preserving operations.

#### `MarketToLimitPricing.validate`

Source: [line 48](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/MarketToLimitPricing.java#L48).

**Inputs:** `context`: command.

**Output:** shared reason or zero.

**Steps:**

1. Validate this workflow before admission.

### `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/MinimumQuantityConstraint.java`

[Open file](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/MinimumQuantityConstraint.java)

Named definitions:

- `MinimumQuantityConstraint` (line 12): Require the aggregate minimum entry quantity before matching, allowing smaller final remainders. /

#### `MinimumQuantityConstraint.onBookChange`

Source: [line 19](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/MinimumQuantityConstraint.java#L19).

**Inputs:** `context`: live order.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Retry a resting minimum-quantity order after the opposite book changes.

#### `MinimumQuantityConstraint.id`

Source: [line 29](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/MinimumQuantityConstraint.java#L29).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** YAML registration.

**Steps:**

1. Stable extension identity.

#### `MinimumQuantityConstraint.slot`

Source: [line 38](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/MinimumQuantityConstraint.java#L38).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** exclusive slot or shared constraint.

**Steps:**

1. Declare the composition role.

#### `MinimumQuantityConstraint.run`

Source: [line 49](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/MinimumQuantityConstraint.java#L49).

**Inputs:** `stage`: ordered execution stage; `context`: current command.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Apply only this behavior's current processing step; all book changes use the matching matching service's consistency rule-preserving operations.

### `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/NewOrderHandler.java`

[Open file](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/NewOrderHandler.java)

Named definitions:

- `NewOrderHandler` (line 10): Reserve a new identity and acknowledge acceptance during ADMISSION after all validators pass.

#### `NewOrderHandler.id`

Source: [line 17](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/NewOrderHandler.java#L17).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** YAML registration.

**Steps:**

1. Stable extension identity.

#### `NewOrderHandler.slot`

Source: [line 26](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/NewOrderHandler.java#L26).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** exclusive slot or shared constraint.

**Steps:**

1. Declare the composition role.

#### `NewOrderHandler.run`

Source: [line 37](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/NewOrderHandler.java#L37).

**Inputs:** `stage`: ordered execution stage; `context`: current command.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Apply only this behavior's current processing step; all book changes use the matching matching service's consistency rule-preserving operations.

### `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/PeggedPricing.java`

[Open file](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/PeggedPricing.java)

Named definitions:

- `PeggedPricing` (line 14): Validate an available reference before admission, then route and reprice through the matching service peg operations. /

#### `PeggedPricing.onBookChange`

Source: [line 21](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/PeggedPricing.java#L21).

**Inputs:** `context`: live pegged order.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. React to a complete quote/trade change through the matching service's repricing operation.

#### `PeggedPricing.id`

Source: [line 30](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/PeggedPricing.java#L30).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** YAML registration.

**Steps:**

1. Stable extension identity.

#### `PeggedPricing.slot`

Source: [line 39](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/PeggedPricing.java#L39).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** exclusive slot or shared constraint.

**Steps:**

1. Declare the composition role.

#### `PeggedPricing.run`

Source: [line 50](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/PeggedPricing.java#L50).

**Inputs:** `stage`: ordered execution stage; `context`: current command.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Apply only this behavior's current processing step; all book changes use the matching matching service's consistency rule-preserving operations.

#### `PeggedPricing.validate`

Source: [line 60](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/PeggedPricing.java#L60).

**Inputs:** `context`: command.

**Output:** shared reason or zero.

**Steps:**

1. Validate this workflow before admission.

### `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/PostOnlyConstraint.java`

[Open file](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/PostOnlyConstraint.java)

Named definitions:

- `PostOnlyConstraint` (line 10): Cancel an immediately marketable order before it can remove resting shares available to trade.

#### `PostOnlyConstraint.id`

Source: [line 17](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/PostOnlyConstraint.java#L17).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** YAML registration.

**Steps:**

1. Stable extension identity.

#### `PostOnlyConstraint.slot`

Source: [line 26](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/PostOnlyConstraint.java#L26).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** exclusive slot or shared constraint.

**Steps:**

1. Declare the composition role.

#### `PostOnlyConstraint.run`

Source: [line 37](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/PostOnlyConstraint.java#L37).

**Inputs:** `stage`: ordered execution stage; `context`: current command.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Apply only this behavior's current processing step; all book changes use the matching matching service's consistency rule-preserving operations.

### `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/PriceTimeMatching.java`

[Open file](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/PriceTimeMatching.java)

Named definitions:

- `PriceTimeMatching` (line 13): Delegate the MATCH stage to the shared earliest first matching service unless an earlier constraint deferred execution. /

#### `PriceTimeMatching.id`

Source: [line 20](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/PriceTimeMatching.java#L20).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** YAML registration.

**Steps:**

1. Stable extension identity.

#### `PriceTimeMatching.slot`

Source: [line 29](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/PriceTimeMatching.java#L29).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** exclusive slot or shared constraint.

**Steps:**

1. Declare the composition role.

#### `PriceTimeMatching.run`

Source: [line 40](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/PriceTimeMatching.java#L40).

**Inputs:** `stage`: ordered execution stage; `context`: current command.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Apply only this behavior's current processing step; all book changes use the matching matching service's consistency rule-preserving operations.

### `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/ReplaceHandler.java`

[Open file](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/ReplaceHandler.java)

Named definitions:

- `ReplaceHandler` (line 13): Apply an atomic replacement during ADMISSION while preserving accounting and eligible earliest first priority. /

#### `ReplaceHandler.id`

Source: [line 20](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/ReplaceHandler.java#L20).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** YAML registration.

**Steps:**

1. Stable extension identity.

#### `ReplaceHandler.slot`

Source: [line 29](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/ReplaceHandler.java#L29).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** exclusive slot or shared constraint.

**Steps:**

1. Declare the composition role.

#### `ReplaceHandler.run`

Source: [line 40](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/ReplaceHandler.java#L40).

**Inputs:** `stage`: ordered execution stage; `context`: current command.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Apply only this behavior's current processing step; all book changes use the matching matching service's consistency rule-preserving operations.

### `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/StatusHandler.java`

[Open file](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/StatusHandler.java)

Named definitions:

- `StatusHandler` (line 13): Return current or retained finished accounting without creating a new order or consuming an identity. /

#### `StatusHandler.id`

Source: [line 20](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/StatusHandler.java#L20).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** YAML registration.

**Steps:**

1. Stable extension identity.

#### `StatusHandler.slot`

Source: [line 29](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/StatusHandler.java#L29).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** exclusive slot or shared constraint.

**Steps:**

1. Declare the composition role.

#### `StatusHandler.run`

Source: [line 40](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/StatusHandler.java#L40).

**Inputs:** `stage`: ordered execution stage; `context`: current command.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Apply only this behavior's current processing step; all book changes use the matching matching service's consistency rule-preserving operations.

### `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/StopLimitPricing.java`

[Open file](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/StopLimitPricing.java)

Named definitions:

- `StopLimitPricing` (line 13): Park a directionally valid stop-limit and route its fixed limit after an actual triggering print. /

#### `StopLimitPricing.id`

Source: [line 20](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/StopLimitPricing.java#L20).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** YAML registration.

**Steps:**

1. Stable extension identity.

#### `StopLimitPricing.slot`

Source: [line 29](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/StopLimitPricing.java#L29).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** exclusive slot or shared constraint.

**Steps:**

1. Declare the composition role.

#### `StopLimitPricing.run`

Source: [line 40](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/StopLimitPricing.java#L40).

**Inputs:** `stage`: ordered execution stage; `context`: current command.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Apply only this behavior's current processing step; all book changes use the matching matching service's consistency rule-preserving operations.

#### `StopLimitPricing.validate`

Source: [line 50](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/StopLimitPricing.java#L50).

**Inputs:** `context`: command.

**Output:** shared reason or zero.

**Steps:**

1. Validate this workflow before admission.

### `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/StopMarketPricing.java`

[Open file](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/StopMarketPricing.java)

Named definitions:

- `StopMarketPricing` (line 14): Park a directionally valid stop invisibly, then route it as protected market after an actual print. /

#### `StopMarketPricing.id`

Source: [line 21](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/StopMarketPricing.java#L21).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** YAML registration.

**Steps:**

1. Stable extension identity.

#### `StopMarketPricing.slot`

Source: [line 30](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/StopMarketPricing.java#L30).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** exclusive slot or shared constraint.

**Steps:**

1. Declare the composition role.

#### `StopMarketPricing.run`

Source: [line 41](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/StopMarketPricing.java#L41).

**Inputs:** `stage`: ordered execution stage; `context`: current command.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Apply only this behavior's current processing step; all book changes use the matching matching service's consistency rule-preserving operations.

#### `StopMarketPricing.validate`

Source: [line 51](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/StopMarketPricing.java#L51).

**Inputs:** `context`: command.

**Output:** shared reason or zero.

**Steps:**

1. Validate this workflow before admission.

### `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/TradeDisputeHandler.java`

[Open file](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/TradeDisputeHandler.java)

Named definitions:

- `TradeDisputeHandler` (line 10): Publish a reconciliation notification without altering completed executions or book state.

#### `TradeDisputeHandler.id`

Source: [line 17](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/TradeDisputeHandler.java#L17).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** YAML registration.

**Steps:**

1. Stable extension identity.

#### `TradeDisputeHandler.slot`

Source: [line 26](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/TradeDisputeHandler.java#L26).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** exclusive slot or shared constraint.

**Steps:**

1. Declare the composition role.

#### `TradeDisputeHandler.run`

Source: [line 37](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/TradeDisputeHandler.java#L37).

**Inputs:** `stage`: ordered execution stage; `context`: current command.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Apply only this behavior's current processing step; all book changes use the matching matching service's consistency rule-preserving operations.

### `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/BehaviorCategory.java`

[Open file](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/BehaviorCategory.java)

Named definitions:

- `BehaviorCategory` (line 4): Exclusive roles prevent conflicting behaviors; multiple independent constraints may coexist.

No handwritten functions. This file defines data, choices or settings.

### `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/OrderLifecycleBehavior.java`

[Open file](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/OrderLifecycleBehavior.java)

Named definitions:

- `OrderLifecycleBehavior` (line 14): Stateless composition extension discovered through Spring at startup, with no runtime DI lookups. Validation must be read-only and run before admission. Each run method handles only its owned stages and delegates mutations to OrderMatchingService. Lifecycle callbacks receive a borrowed context populated from the live order; they must not retain it. Implementations may cancel their current order, but must not submit unrelated commands or recursively invoke the engine loop. Register a stable id in order-profiles.yml and enable the supported combinations in compat-matrix.yml. The compiler checks missing IDs and exclusive-slot conflicts at startup. /

#### `OrderLifecycleBehavior.id`

Source: [line 20](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/OrderLifecycleBehavior.java#L20).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** stable YAML identifier.

**Steps:**

1. Registry identity.

#### `OrderLifecycleBehavior.slot`

Source: [line 27](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/OrderLifecycleBehavior.java#L27).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** slot.

**Steps:**

1. Exclusive composition role.

#### `OrderLifecycleBehavior.run`

Source: [line 35](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/OrderLifecycleBehavior.java#L35).

**Inputs:** `stage`: current pipeline stage; `context`: reusable command context.

**Output:** No separate returned value; any changes are listed in the steps.

**Steps:**

1. Execute only the stages this behavior owns; set current working details.isDone to stop the composition.

#### `OrderLifecycleBehavior.validate`

Source: [line 43](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/OrderLifecycleBehavior.java#L43).

**Inputs:** `context`: incoming command.

**Output:** reject code or zero.

**Steps:**

1. Validate workflow-specific fields before acceptance reply.

#### `OrderLifecycleBehavior.onClock`

Source: [line 52](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/OrderLifecycleBehavior.java#L52).

**Inputs:** `context`: live order.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Handle advancing simulated time or end-of-day.

#### `OrderLifecycleBehavior.onHalt`

Source: [line 59](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/OrderLifecycleBehavior.java#L59).

**Inputs:** `context`: live order.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Handle exchange halt.

#### `OrderLifecycleBehavior.onDisconnect`

Source: [line 66](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/OrderLifecycleBehavior.java#L66).

**Inputs:** `context`: live order.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Handle owner disconnect.

#### `OrderLifecycleBehavior.onBookChange`

Source: [line 73](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/OrderLifecycleBehavior.java#L73).

**Inputs:** `context`: live order.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. React to a complete book update, such as peg repricing.

### `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/OrderProcessingContext.java`

[Open file](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/OrderProcessingContext.java)

Named definitions:

- `OrderProcessingContext` (line 13): One reusable command context per engine thread; extensions operate on the public lifecycle operations. /

#### `OrderProcessingContext.decode`

Source: [line 41](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/OrderProcessingContext.java#L41).

**Inputs:** `buffer`: communication between local services bytes; `offset`: record start; `engine`: owning matching core.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Decode one command and clear all transient decisions.

#### `OrderProcessingContext.has`

Source: [line 77](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/OrderProcessingContext.java#L77).

**Inputs:** `field`: presence bit.

**Output:** field supplied.

**Steps:**

1. Resolve optional field presence, including pre-version-one system callers.

### `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/OrderValidator.java`

[Open file](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/OrderValidator.java)

Named definitions:

- `OrderValidator` (line 4): Stateless startup-discovered validation extension.

#### `OrderValidator.id`

Source: [line 10](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/OrderValidator.java#L10).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** stable YAML identifier.

**Steps:**

1. Registry identity.

#### `OrderValidator.gate`

Source: [line 17](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/OrderValidator.java#L17).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** owning gate.

**Steps:**

1. Validation precedence.

#### `OrderValidator.validate`

Source: [line 25](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/OrderValidator.java#L25).

**Inputs:** `context`: reusable command context.

**Output:** zero for valid, otherwise reject code.

**Steps:**

1. Return a shared rejection reason without mutating books.

### `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/OrderWorkflow.java`

[Open file](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/OrderWorkflow.java)

Named definitions:

- `OrderWorkflow` (line 4): unchangeable array plan created at startup; flag/field predicates are primitive mask checks.
- `Selection` (line 6): One precompiled behavior condition; zero masks mean unconditional.

#### `Selection.applies`

Source: [line 13](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/OrderWorkflow.java#L13).

**Inputs:** `context`: command.

**Output:** selected.

**Steps:**

1. Decide whether this optional behavior applies.

#### `OrderWorkflow.execute`

Source: [line 25](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/OrderWorkflow.java#L25).

**Inputs:** `context`: reusable command.

**Output:** shared rejection or zero.

**Steps:**

1. Validate in gate order, then run stages until a finished decision.

#### `OrderWorkflow.resume`

Source: [line 73](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/OrderWorkflow.java#L73).

**Inputs:** `context`: existing triggered order.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Continue a triggered order without revalidating its identity or sending another New acceptance reply.

### `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/OrderWorkflowCompiler.java`

[Open file](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/OrderWorkflowCompiler.java)

Named definitions:

- `OrderWorkflowCompiler` (line 12): Resolves all registered classes and YAML profiles once; matching uses a collision-free flat array. /

#### `OrderWorkflowCompiler.compile`

Source: [line 23](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/OrderWorkflowCompiler.java#L23).

**Inputs:** `configuration`: parsed startup facts; `validators`: discovered validators; `behaviors`: discovered behaviors.

**Output:** unchangeable plan table.

**Steps:**

1. Compile enabled compositions and reject unknown IDs, missing roles or conflicting slots.

#### `OrderWorkflowCompiler.plan`

Source: [line 70](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/OrderWorkflowCompiler.java#L70).

**Inputs:** `config`: startup facts; `validators`: gate order; `registry`: discovered behavior map; `command`: binary command; `type`: order type; `tif`: TIF.

**Output:** compiled composition.

**Steps:**

1. Build one plan in source profile order and verify exclusive slots.

#### `OrderWorkflowCompiler.matches`

Source: [line 137](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/OrderWorkflowCompiler.java#L137).

**Inputs:** `when`: profile condition; `name`: axis; `value`: ASCII.

**Output:** matches.

**Steps:**

1. Match a literal profile axis, treating absent axes as wildcards.

#### `OrderWorkflowCompiler.key`

Source: [line 152](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/OrderWorkflowCompiler.java#L152).

**Inputs:** `command`: command code; `type`: ASCII order type; `tif`: ASCII TIF.

**Output:** flat index or -1.

**Steps:**

1. Pack bounded axes without truncating ASCII bits or modifier masks.

### `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/ProcessingStage.java`

[Open file](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/ProcessingStage.java)

Named definitions:

- `ProcessingStage` (line 4): Ordered stages run for every admitted composition.

No handwritten functions. This file defines data, choices or settings.

### `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/ValidationStage.java`

[Open file](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/ValidationStage.java)

Named definitions:

- `ValidationStage` (line 4): Engine-owned validation gates; framing/dispatch remain in the future gateway.

No handwritten functions. This file defines data, choices or settings.

### `exchange/matching-engine/src/main/resources/logback.xml`

[Open file](../exchange/matching-engine/src/main/resources/logback.xml)

Settings or presentation for logback.

No handwritten classes or functions.

### `exchange/matching-engine/src/test/java/com/replayexchange/customflow/CancelBeforeMatching.java`

[Open file](../exchange/matching-engine/src/test/java/com/replayexchange/customflow/CancelBeforeMatching.java)

Named definitions:

- `CancelBeforeMatching` (line 10): Test-only external plugin; this is not a production implementation of FIX GTX.

#### `CancelBeforeMatching.id`

Source: [line 17](../exchange/matching-engine/src/test/java/com/replayexchange/customflow/CancelBeforeMatching.java#L17).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The fixed behavior name.

**Steps:**

1. Verifies that id. A disagreement fails the automated check.

#### `CancelBeforeMatching.slot`

Source: [line 26](../exchange/matching-engine/src/test/java/com/replayexchange/customflow/CancelBeforeMatching.java#L26).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The fixed job category.

**Steps:**

1. Verifies that slot. A disagreement fails the automated check.

#### `CancelBeforeMatching.run`

Source: [line 36](../exchange/matching-engine/src/test/java/com/replayexchange/customflow/CancelBeforeMatching.java#L36).

**Inputs:** `stage`: stage supplied for this operation; `context`: context supplied for this operation.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Verifies that run. A disagreement fails the automated check.

### `exchange/matching-engine/src/test/java/com/replayexchange/matchingengine/AdvancedEngineTest.java`

[Open file](../exchange/matching-engine/src/test/java/com/replayexchange/matchingengine/AdvancedEngineTest.java)

Named definitions:

- `AdvancedEngineTest` (line 9): A named set of fields or actions.

#### `AdvancedEngineTest.stopTriggersOnRealTradeAndRunsThroughNormalMatching`

Source: [line 14](../exchange/matching-engine/src/test/java/com/replayexchange/matchingengine/AdvancedEngineTest.java#L14).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Verifies that stop triggers on real trade and runs through normal matching. A disagreement fails the automated check.

#### `AdvancedEngineTest.stopLimitRejectsWrongDirectionAndCanBeCancelledWhileParked`

Source: [line 31](../exchange/matching-engine/src/test/java/com/replayexchange/matchingengine/AdvancedEngineTest.java#L31).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Verifies that stop limit rejects wrong direction and can be cancelled while parked. A disagreement fails the automated check.

#### `AdvancedEngineTest.gtdExpiryPrecedesNewMatchingAtTheDeadline`

Source: [line 46](../exchange/matching-engine/src/test/java/com/replayexchange/matchingengine/AdvancedEngineTest.java#L46).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Verifies that gtd expiry precedes new matching at the deadline. A disagreement fails the automated check.

#### `AdvancedEngineTest.haltAndDisconnectOnlyCancelOptedInOrders`

Source: [line 61](../exchange/matching-engine/src/test/java/com/replayexchange/matchingengine/AdvancedEngineTest.java#L61).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Verifies that halt and disconnect only cancel opted in orders. A disagreement fails the automated check.

#### `AdvancedEngineTest.allOrNoneWakesWhenSeveralRestingOrdersProvideEnoughLiquidity`

Source: [line 82](../exchange/matching-engine/src/test/java/com/replayexchange/matchingengine/AdvancedEngineTest.java#L82).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Verifies that all or none wakes when several resting orders provide enough shares available to trade. A disagreement fails the automated check.

#### `AdvancedEngineTest.postOnlyCancelsAndCancelIfNotBestRespondsToNewQuotes`

Source: [line 98](../exchange/matching-engine/src/test/java/com/replayexchange/matchingengine/AdvancedEngineTest.java#L98).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Verifies that post only cancels and cancel if not best responds to new quotes. A disagreement fails the automated check.

#### `AdvancedEngineTest.marketToLimitOnlySweepsBestLevelAndRestsAtExecutedPrice`

Source: [line 117](../exchange/matching-engine/src/test/java/com/replayexchange/matchingengine/AdvancedEngineTest.java#L117).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Verifies that market to limit only sweeps best level and rests at executed price. A disagreement fails the automated check.

#### `AdvancedEngineTest.futuresRequireWholeLotsAndRejectDisclosedQuantity`

Source: [line 133](../exchange/matching-engine/src/test/java/com/replayexchange/matchingengine/AdvancedEngineTest.java#L133).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Verifies that futures require whole lots and reject disclosed quantity. A disagreement fails the automated check.

#### `AdvancedEngineTest.notionalDoesNotOverflowAtLargeValidProducts`

Source: [line 147](../exchange/matching-engine/src/test/java/com/replayexchange/matchingengine/AdvancedEngineTest.java#L147).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Verifies that total trade value does not overflow at large valid products. A disagreement fails the automated check.

### `exchange/matching-engine/src/test/java/com/replayexchange/matchingengine/BaseEngineTest.java`

[Open file](../exchange/matching-engine/src/test/java/com/replayexchange/matchingengine/BaseEngineTest.java)

Named definitions:

- `BaseEngineTest` (line 7): A named set of fields or actions.

#### `BaseEngineTest.fillsAtRestingPriceAndKeepsFifo`

Source: [line 11](../exchange/matching-engine/src/test/java/com/replayexchange/matchingengine/BaseEngineTest.java#L11).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Verifies that fills at resting price and keeps fifo. A disagreement fails the automated check.

#### `BaseEngineTest.quantityReductionKeepsPriorityAndIncreaseResetsIt`

Source: [line 28](../exchange/matching-engine/src/test/java/com/replayexchange/matchingengine/BaseEngineTest.java#L28).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Verifies that quantity reduction keeps priority and increase resets it. A disagreement fails the automated check.

#### `BaseEngineTest.rejectsSupersededCancelIdentityAndRetainsTerminalStatus`

Source: [line 46](../exchange/matching-engine/src/test/java/com/replayexchange/matchingengine/BaseEngineTest.java#L46).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Verifies that rejects superseded cancel identity and retains finished status. A disagreement fails the automated check.

#### `BaseEngineTest.dayExpiresButGtcRemainsOpenAtEnd`

Source: [line 65](../exchange/matching-engine/src/test/java/com/replayexchange/matchingengine/BaseEngineTest.java#L65).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Verifies that day expires but gtc remains open at end. A disagreement fails the automated check.

#### `BaseEngineTest.emptyMarketIsAcknowledgedThenCancelled`

Source: [line 80](../exchange/matching-engine/src/test/java/com/replayexchange/matchingengine/BaseEngineTest.java#L80).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Verifies that empty market is acknowledged then cancelled. A disagreement fails the automated check.

### `exchange/matching-engine/src/test/java/com/replayexchange/matchingengine/CompatibilityCoverageTest.java`

[Open file](../exchange/matching-engine/src/test/java/com/replayexchange/matchingengine/CompatibilityCoverageTest.java)

Named definitions:

- `CompatibilityCoverageTest` (line 11): Exercise every defined FIX 4.2/4.4 order-type/TIF combination against independent policy facts. /

#### `CompatibilityCoverageTest.allOrderTypeAndTimeInForcePairsHonorConfiguredContinuousScope`

Source: [line 16](../exchange/matching-engine/src/test/java/com/replayexchange/matchingengine/CompatibilityCoverageTest.java#L16).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Verifies that all order type and time in force pairs honor configured continuous scope. A disagreement fails the automated check.

### `exchange/matching-engine/src/test/java/com/replayexchange/matchingengine/EngineFixture.java`

[Open file](../exchange/matching-engine/src/test/java/com/replayexchange/matchingengine/EngineFixture.java)

Named definitions:

- `EngineFixture` (line 19): A named set of fields or actions.
- `Report` (line 20): A named set of fields or actions.

#### `EngineFixture.EngineFixture`

Source: [line 45](../exchange/matching-engine/src/test/java/com/replayexchange/matchingengine/EngineFixture.java#L45).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Verifies that engine fixture. A disagreement fails the automated check.

#### `EngineFixture.EngineFixture`

Source: [line 54](../exchange/matching-engine/src/test/java/com/replayexchange/matchingengine/EngineFixture.java#L54).

**Inputs:** `config`: config supplied for this operation.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Verifies that engine fixture. A disagreement fails the automated check.

#### `EngineFixture.EngineFixture`

Source: [line 64](../exchange/matching-engine/src/test/java/com/replayexchange/matchingengine/EngineFixture.java#L64).

**Inputs:** `config`: config supplied for this operation; `pluginPackage`: plugin package supplied for this operation.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Verifies that engine fixture. A disagreement fails the automated check.

#### `EngineFixture.EngineFixture`

Source: [line 75](../exchange/matching-engine/src/test/java/com/replayexchange/matchingengine/EngineFixture.java#L75).

**Inputs:** `config`: config supplied for this operation; `pluginPackage`: plugin package supplied for this operation; `historyCapacity`: history capacity supplied for this operation.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Verifies that engine fixture. A disagreement fails the automated check.

#### `EngineFixture.report`

Source: [line 101](../exchange/matching-engine/src/test/java/com/replayexchange/matchingengine/EngineFixture.java#L101).

**Inputs:** `order`: order supplied for this operation; `family`: family supplied for this operation; `execution`: execution supplied for this operation; `reason`: reason supplied for this operation; `qty`: qty supplied for this operation; `price`: price supplied for this operation; `trade`: trade supplied for this operation; `time`: time supplied for this operation.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Verifies that report. A disagreement fails the automated check.

#### `EngineFixture.depth`

Source: [line 135](../exchange/matching-engine/src/test/java/com/replayexchange/matchingengine/EngineFixture.java#L135).

**Inputs:** `instrument`: instrument supplied for this operation; `book`: book supplied for this operation; `time`: time supplied for this operation.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Verifies that depth. A disagreement fails the automated check.

#### `EngineFixture.control`

Source: [line 146](../exchange/matching-engine/src/test/java/com/replayexchange/matchingengine/EngineFixture.java#L146).

**Inputs:** `family`: family supplied for this operation; `correlation`: correlation supplied for this operation; `time`: time supplied for this operation.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Verifies that control. A disagreement fails the automated check.

#### `EngineFixture.order`

Source: [line 172](../exchange/matching-engine/src/test/java/com/replayexchange/matchingengine/EngineFixture.java#L172).

**Inputs:** `session`: session supplied for this operation; `id`: id supplied for this operation; `side`: side supplied for this operation; `type`: type supplied for this operation; `tif`: tif supplied for this operation; `quantity`: quantity supplied for this operation; `price`: price supplied for this operation.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Verifies that order. A disagreement fails the automated check.

#### `EngineFixture.send`

Source: [line 195](../exchange/matching-engine/src/test/java/com/replayexchange/matchingengine/EngineFixture.java#L195).

**Inputs:** `kind`: kind supplied for this operation; `session`: session supplied for this operation; `id`: id supplied for this operation; `original`: original supplied for this operation; `instrument`: instrument supplied for this operation; `side`: side supplied for this operation; `type`: type supplied for this operation; `tif`: tif supplied for this operation; `qty`: qty supplied for this operation; `price`: price supplied for this operation; `stop`: stop supplied for this operation; `floor`: floor supplied for this operation; `flags`: flags supplied for this operation; `minimum`: minimum supplied for this operation; `expiry`: expiry supplied for this operation.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Verifies that send. A disagreement fails the automated check.

#### `EngineFixture.order`

Source: [line 245](../exchange/matching-engine/src/test/java/com/replayexchange/matchingengine/EngineFixture.java#L245).

**Inputs:** `session`: session supplied for this operation; `id`: id supplied for this operation.

**Output:** OrderRecord.

**Steps:**

1. Verifies that order. A disagreement fails the automated check.

#### `EngineFixture.close`

Source: [line 250](../exchange/matching-engine/src/test/java/com/replayexchange/matchingengine/EngineFixture.java#L250).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Verifies that close. A disagreement fails the automated check.

### `exchange/matching-engine/src/test/java/com/replayexchange/matchingengine/FokWorkflowTest.java`

[Open file](../exchange/matching-engine/src/test/java/com/replayexchange/matchingengine/FokWorkflowTest.java)

Named definitions:

- `FokWorkflowTest` (line 7): A named set of fields or actions.

#### `FokWorkflowTest.icebergReplenishmentCannotHideAnInterveningSelfTradeBlock`

Source: [line 12](../exchange/matching-engine/src/test/java/com/replayexchange/matchingengine/FokWorkflowTest.java#L12).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Verifies that iceberg replenishment cannot hide an intervening self trade block. A disagreement fails the automated check.

#### `FokWorkflowTest.insufficientLiquidityLeavesBookUntouched`

Source: [line 28](../exchange/matching-engine/src/test/java/com/replayexchange/matchingengine/FokWorkflowTest.java#L28).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Verifies that insufficient shares available to trade leaves book untouched. A disagreement fails the automated check.

#### `FokWorkflowTest.aggregatesSeveralLevelsAndFillsCompletely`

Source: [line 44](../exchange/matching-engine/src/test/java/com/replayexchange/matchingengine/FokWorkflowTest.java#L44).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Verifies that aggregates several levels and fills completely. A disagreement fails the automated check.

#### `FokWorkflowTest.countsIcebergReservesButPreservesReplenishmentFifo`

Source: [line 60](../exchange/matching-engine/src/test/java/com/replayexchange/matchingengine/FokWorkflowTest.java#L60).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Verifies that counts iceberg reserves but preserves replenishment fifo. A disagreement fails the automated check.

#### `FokWorkflowTest.selfTradeBlockCancelsBeforeAnyPartialExecution`

Source: [line 75](../exchange/matching-engine/src/test/java/com/replayexchange/matchingengine/FokWorkflowTest.java#L75).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Verifies that self trade block cancels before any partial execution. A disagreement fails the automated check.

#### `FokWorkflowTest.rejectsMinimumQuantityModifierAndSupportsFix42Market`

Source: [line 91](../exchange/matching-engine/src/test/java/com/replayexchange/matchingengine/FokWorkflowTest.java#L91).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Verifies that rejects minimum quantity modifier and supports fix42 market. A disagreement fails the automated check.

### `exchange/matching-engine/src/test/java/com/replayexchange/matchingengine/HotPathAllocationTest.java`

[Open file](../exchange/matching-engine/src/test/java/com/replayexchange/matchingengine/HotPathAllocationTest.java)

Named definitions:

- `HotPathAllocationTest` (line 10): A named set of fields or actions.

#### `HotPathAllocationTest.warmedLimitMatchPathDoesNotAllocatePerOrder`

Source: [line 15](../exchange/matching-engine/src/test/java/com/replayexchange/matchingengine/HotPathAllocationTest.java#L15).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Verifies that warmed limit match path does not allocate per order. A disagreement fails the automated check.

### `exchange/matching-engine/src/test/java/com/replayexchange/matchingengine/IocWorkflowTest.java`

[Open file](../exchange/matching-engine/src/test/java/com/replayexchange/matchingengine/IocWorkflowTest.java)

Named definitions:

- `IocWorkflowTest` (line 7): A named set of fields or actions.

#### `IocWorkflowTest.partialFillCancelsResidualAndNeverRests`

Source: [line 12](../exchange/matching-engine/src/test/java/com/replayexchange/matchingengine/IocWorkflowTest.java#L12).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Verifies that partial fill cancels remaining quantity and never rests. A disagreement fails the automated check.

#### `IocWorkflowTest.fullFillHasNoCancellationReport`

Source: [line 29](../exchange/matching-engine/src/test/java/com/replayexchange/matchingengine/IocWorkflowTest.java#L29).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Verifies that full fill has no cancellation report. A disagreement fails the automated check.

#### `IocWorkflowTest.unnamed function at line 37 column 25`

Source: [line 37](../exchange/matching-engine/src/test/java/com/replayexchange/matchingengine/IocWorkflowTest.java#L37).

**Inputs:** `report`: report.

**Output:** The result of run `session` equals `1` and run `execution` equals `4`.

**Steps:**

1. Run `session` equals `1` and run `execution` equals `4`.

#### `IocWorkflowTest.marketIocAndFix42UseSameCanonicalWorkflow`

Source: [line 45](../exchange/matching-engine/src/test/java/com/replayexchange/matchingengine/IocWorkflowTest.java#L45).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Verifies that market ioc and fix42 use same shared workflow. A disagreement fails the automated check.

#### `IocWorkflowTest.minimumQuantityFailureDoesNotTouchRestingLiquidity`

Source: [line 59](../exchange/matching-engine/src/test/java/com/replayexchange/matchingengine/IocWorkflowTest.java#L59).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Verifies that minimum quantity failure does not touch resting shares available to trade. A disagreement fails the automated check.

#### `IocWorkflowTest.incompatibleStopAndDisclosedQuantityAreRejectedBeforeAcknowledgement`

Source: [line 73](../exchange/matching-engine/src/test/java/com/replayexchange/matchingengine/IocWorkflowTest.java#L73).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Verifies that incompatible stop and disclosed quantity are rejected before acceptance reply. A disagreement fails the automated check.

### `exchange/matching-engine/src/test/java/com/replayexchange/matchingengine/OrderValidationTest.java`

[Open file](../exchange/matching-engine/src/test/java/com/replayexchange/matchingengine/OrderValidationTest.java)

Named definitions:

- `OrderValidationTest` (line 11): Boundary checks protect live state, retain identities and honor validation precedence.

#### `OrderValidationTest.exhaustedAliasCapacityCannotCancelReplacementTarget`

Source: [line 16](../exchange/matching-engine/src/test/java/com/replayexchange/matchingengine/OrderValidationTest.java#L16).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Verifies that exhausted alias capacity cannot cancel replacement target. A disagreement fails the automated check.

#### `OrderValidationTest.explicitZeroOptionalFieldsAreNotTreatedAsAbsent`

Source: [line 50](../exchange/matching-engine/src/test/java/com/replayexchange/matchingengine/OrderValidationTest.java#L50).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Verifies that explicit zero optional fields are not treated as absent. A disagreement fails the automated check.

#### `OrderValidationTest.invalidModifiersRejectBeforeAdmission`

Source: [line 86](../exchange/matching-engine/src/test/java/com/replayexchange/matchingengine/OrderValidationTest.java#L86).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Verifies that invalid modifiers reject before admission. A disagreement fails the automated check.

#### `OrderValidationTest.malformedQuantityTickBandAndExpiryHaveStableReasons`

Source: [line 111](../exchange/matching-engine/src/test/java/com/replayexchange/matchingengine/OrderValidationTest.java#L111).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Verifies that malformed quantity tick band and expiry have stable reasons. A disagreement fails the automated check.

#### `OrderValidationTest.marketGateWinsOverQuantityAndDuplicateChecks`

Source: [line 131](../exchange/matching-engine/src/test/java/com/replayexchange/matchingengine/OrderValidationTest.java#L131).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Verifies that market gate wins over quantity and duplicate checks. A disagreement fails the automated check.

#### `OrderValidationTest.rejectedIdentifiersCannotBeReused`

Source: [line 145](../exchange/matching-engine/src/test/java/com/replayexchange/matchingengine/OrderValidationTest.java#L145).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Verifies that rejected identifiers cannot be reused. A disagreement fails the automated check.

#### `OrderValidationTest.poolExhaustionRejectsWithoutOverwritingAndReleasedSlotsAreReusable`

Source: [line 159](../exchange/matching-engine/src/test/java/com/replayexchange/matchingengine/OrderValidationTest.java#L159).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Verifies that pool exhaustion rejects without overwriting and released slots are reusable. A disagreement fails the automated check.

#### `OrderValidationTest.totalQuantityBelowCumulativeAndNoOpReplacementsPreserveLiveOrder`

Source: [line 177](../exchange/matching-engine/src/test/java/com/replayexchange/matchingengine/OrderValidationTest.java#L177).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Verifies that total quantity below cumulative and no op replacements preserve live order. A disagreement fails the automated check.

#### `OrderValidationTest.gatewayCannotImpersonateSystemSession`

Source: [line 198](../exchange/matching-engine/src/test/java/com/replayexchange/matchingengine/OrderValidationTest.java#L198).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Verifies that gateway cannot impersonate system session. A disagreement fails the automated check.

#### `OrderValidationTest.resetClearsRetainedHistoryAndGtcBookOnlyAfterEnd`

Source: [line 233](../exchange/matching-engine/src/test/java/com/replayexchange/matchingengine/OrderValidationTest.java#L233).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Verifies that reset clears retained history and gtc book only after end. A disagreement fails the automated check.

### `exchange/matching-engine/src/test/java/com/replayexchange/matchingengine/PluginExtensionTest.java`

[Open file](../exchange/matching-engine/src/test/java/com/replayexchange/matchingengine/PluginExtensionTest.java)

Named definitions:

- `PluginExtensionTest` (line 11): A named set of fields or actions.

#### `PluginExtensionTest.copyConfiguration`

Source: [line 15](../exchange/matching-engine/src/test/java/com/replayexchange/matchingengine/PluginExtensionTest.java#L15).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Verifies that copy configuration. A disagreement fails the automated check.

#### `PluginExtensionTest.externalComponentAndYamlEnableAFlowWithoutKernelChanges`

Source: [line 27](../exchange/matching-engine/src/test/java/com/replayexchange/matchingengine/PluginExtensionTest.java#L27).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Verifies that external component and yaml enable aflow without matching service changes. A disagreement fails the automated check.

#### `PluginExtensionTest.unnamed function at line 43 column 9`

Source: [line 43](../exchange/matching-engine/src/test/java/com/replayexchange/matchingengine/PluginExtensionTest.java#L43).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Take no action; this is the default implementation.

#### `PluginExtensionTest.conflictingTimeInForceSlotsFailAtStartup`

Source: [line 58](../exchange/matching-engine/src/test/java/com/replayexchange/matchingengine/PluginExtensionTest.java#L58).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Verifies that conflicting time in force slots fail at startup. A disagreement fails the automated check.

#### `PluginExtensionTest.unnamed function at line 68 column 9`

Source: [line 68](../exchange/matching-engine/src/test/java/com/replayexchange/matchingengine/PluginExtensionTest.java#L68).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Take no action; this is the default implementation.

### `exchange/matching-engine/src/test/java/com/replayexchange/matchingengine/PricingAndRiskTest.java`

[Open file](../exchange/matching-engine/src/test/java/com/replayexchange/matchingengine/PricingAndRiskTest.java)

Named definitions:

- `PricingAndRiskTest` (line 13): Regression scenarios for pricing references, risk policies and atomic rejection.

#### `PricingAndRiskTest.trailingPegCannotParkImmediateTimeInForceOrders`

Source: [line 18](../exchange/matching-engine/src/test/java/com/replayexchange/matchingengine/PricingAndRiskTest.java#L18).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Verifies that trailing peg cannot park immediate time in force orders. A disagreement fails the automated check.

#### `PricingAndRiskTest.configurationWithPolicy`

Source: [line 60](../exchange/matching-engine/src/test/java/com/replayexchange/matchingengine/PricingAndRiskTest.java#L60).

**Inputs:** `policy`: policy supplied for this operation.

**Output:** Path.

**Steps:**

1. Configure a different rules against a participant trading with itself policy without modifying production configuration.

#### `PricingAndRiskTest.cancelOldestRemovesSelfQuoteAndContinuesToOtherAccount`

Source: [line 75](../exchange/matching-engine/src/test/java/com/replayexchange/matchingengine/PricingAndRiskTest.java#L75).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Verifies that cancel oldest removes self quote and continues to other account. A disagreement fails the automated check.

#### `PricingAndRiskTest.decrementAndCancelNeverManufacturesTrades`

Source: [line 91](../exchange/matching-engine/src/test/java/com/replayexchange/matchingengine/PricingAndRiskTest.java#L91).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Verifies that decrement and cancel never manufactures trades. A disagreement fails the automated check.

#### `PricingAndRiskTest.unnamed function at line 100 column 53`

Source: [line 100](../exchange/matching-engine/src/test/java/com/replayexchange/matchingengine/PricingAndRiskTest.java#L100).

**Inputs:** `report`: report.

**Output:** The result of run `family` equals `2`.

**Steps:**

1. Run `family` equals `2`.

#### `PricingAndRiskTest.unnamed function at line 103 column 25`

Source: [line 103](../exchange/matching-engine/src/test/java/com/replayexchange/matchingengine/PricingAndRiskTest.java#L103).

**Inputs:** `report`: report.

**Output:** The result of run `execution` equals `D` and run `reason` equals `5`.

**Steps:**

1. Run `execution` equals `D` and run `reason` equals `5`.

#### `PricingAndRiskTest.strictLimitSkipsBetterPricesAndFokUsesSameEligibility`

Source: [line 111](../exchange/matching-engine/src/test/java/com/replayexchange/matchingengine/PricingAndRiskTest.java#L111).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Verifies that strict limit skips better prices and fok uses same eligibility. A disagreement fails the automated check.

#### `PricingAndRiskTest.unavailablePegRejectsBeforeNewAckAndReplacementPreservesOriginal`

Source: [line 128](../exchange/matching-engine/src/test/java/com/replayexchange/matchingengine/PricingAndRiskTest.java#L128).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Verifies that unavailable peg rejects before new acceptance reply and replacement preserves original. A disagreement fails the automated check.

#### `PricingAndRiskTest.midpointPrimaryAndMarketPegsUseCurrentBookReferences`

Source: [line 149](../exchange/matching-engine/src/test/java/com/replayexchange/matchingengine/PricingAndRiskTest.java#L149).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Verifies that midpoint primary and market pegs use current book references. A disagreement fails the automated check.

#### `PricingAndRiskTest.openingAndVwapPegsUseOnlyActualPrints`

Source: [line 168](../exchange/matching-engine/src/test/java/com/replayexchange/matchingengine/PricingAndRiskTest.java#L168).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Verifies that opening and vwap pegs use only actual prints. A disagreement fails the automated check.

#### `PricingAndRiskTest.trailingSellFollowsFavorablePrintThenTriggersOnReversal`

Source: [line 186](../exchange/matching-engine/src/test/java/com/replayexchange/matchingengine/PricingAndRiskTest.java#L186).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Verifies that trailing sell follows favorable print then triggers on reversal. A disagreement fails the automated check.

#### `PricingAndRiskTest.marketIfTouchedUsesInverseStopDirection`

Source: [line 227](../exchange/matching-engine/src/test/java/com/replayexchange/matchingengine/PricingAndRiskTest.java#L227).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Verifies that market if touched uses inverse stop direction. A disagreement fails the automated check.

#### `PricingAndRiskTest.rejectedCancelHasSeparateFamilyAndStaleIdDoesNotExposeLiveState`

Source: [line 243](../exchange/matching-engine/src/test/java/com/replayexchange/matchingengine/PricingAndRiskTest.java#L243).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Verifies that rejected cancel has separate family and stale id does not expose live state. A disagreement fails the automated check.

### `exchange/order-gateway/pom.xml`

[Open file](../exchange/order-gateway/pom.xml)

Settings or presentation for pom.

No handwritten classes or functions.

### `exchange/order-gateway/README.md`

[Open file](../exchange/order-gateway/README.md)

Business purpose, scope, connections and usage.

No handwritten classes or functions.

### `exchange/order-gateway/src/main/java/com/replayexchange/ordergateway/controller/GatewayStatusController.java`

[Open file](../exchange/order-gateway/src/main/java/com/replayexchange/ordergateway/controller/GatewayStatusController.java)

Named definitions:

- `GatewayStatusController` (line 8): Read-only gateway connectivity, backlog and bounded raw-message evidence.

#### `GatewayStatusController.GatewayStatusController`

Source: [line 17](../exchange/order-gateway/src/main/java/com/replayexchange/ordergateway/controller/GatewayStatusController.java#L17).

**Inputs:** `gatewayService`: gateway service supplied for this operation.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Use the running gateway rather than a separate optimistic health flag.

#### `GatewayStatusController.status`

Source: [line 26](../exchange/order-gateway/src/main/java/com/replayexchange/ordergateway/controller/GatewayStatusController.java#L26).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** the current connection and order-verification evidence.

**Steps:**

1. Return actual session connection state and command backlog; never changes exchange state.

### `exchange/order-gateway/src/main/java/com/replayexchange/ordergateway/model/GatewaySession.java`

[Open file](../exchange/order-gateway/src/main/java/com/replayexchange/ordergateway/model/GatewaySession.java)

Named definitions:

- `GatewaySession` (line 9): Business session identity connects the configured participant to its FIX connection and default account. /

No handwritten functions. This file defines data, choices or settings.

### `exchange/order-gateway/src/main/java/com/replayexchange/ordergateway/OrderGatewayApplication.java`

[Open file](../exchange/order-gateway/src/main/java/com/replayexchange/ordergateway/OrderGatewayApplication.java)

Named definitions:

- `OrderGatewayApplication` (line 7): Starts the local FIX entry point and its read-only operational API.

#### `OrderGatewayApplication.main`

Source: [line 14](../exchange/order-gateway/src/main/java/com/replayexchange/ordergateway/OrderGatewayApplication.java#L14).

**Inputs:** `arguments`: arguments supplied for this operation.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Start configured FIX sessions after the shared-memory generation is ready.

### `exchange/order-gateway/src/main/java/com/replayexchange/ordergateway/service/FixReportService.java`

[Open file](../exchange/order-gateway/src/main/java/com/replayexchange/ordergateway/service/FixReportService.java)

Named definitions:

- `FixReportService` (line 14): Translates shared exchange reports into the participant's FIX version without redoing matching. /

#### `FixReportService.FixReportService`

Source: [line 16](../exchange/order-gateway/src/main/java/com/replayexchange/ordergateway/service/FixReportService.java#L16).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Prevents instances of this shared utility; callers use its named operations directly.

#### `FixReportService.report`

Source: [line 26](../exchange/order-gateway/src/main/java/com/replayexchange/ordergateway/service/FixReportService.java#L26).

**Inputs:** `event`: unchangeable engine report; `request`: original application fields, used only for readable identity/instrument fields; `version`: FIX.4.2 or FIX.4.4.

**Output:** outbound message; QuickFIX/J supplies framing, sequence and sending time.

**Steps:**

1. Build an execution or cancel-reject report from actual engine accounting.

### `exchange/order-gateway/src/main/java/com/replayexchange/ordergateway/service/OrderGatewayService.java`

[Open file](../exchange/order-gateway/src/main/java/com/replayexchange/ordergateway/service/OrderGatewayService.java)

Named definitions:

- `OrderGatewayService` (line 31): Local FIX acceptor. One owned worker writes the gateway one-writer/one-reader pipe and reads engine reports. QuickFIX/J handles the session protocol; the matching engine alone decides order acceptance/fills. Any lost event or saturated command queue makes the gateway unavailable rather than silently losing orders. /
- `Identity` (line 33): A named set of fields or actions.
- `Request` (line 35): A named set of fields or actions.

#### `OrderGatewayService.OrderGatewayService`

Source: [line 67](../exchange/order-gateway/src/main/java/com/replayexchange/ordergateway/service/OrderGatewayService.java#L67).

**Inputs:** `configDirectory`: shared business configuration; `sharedMemoryDirectory`: current exchange generation; `storeDirectory`: persistent FIX session sequence records.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Attach to initialized shared memory, reserve its sole gateway writer, and start configured local sessions.

#### `OrderGatewayService.fromApp`

Source: [line 141](../exchange/order-gateway/src/main/java/com/replayexchange/ordergateway/service/OrderGatewayService.java#L141).

**Inputs:** `message`: message supplied for this operation; `sessionId`: session id supplied for this operation.

**Output:** No separate value; the steps above describe any changes or messages.

**Steps:**

1. Receive a structurally valid FIX application message; queue its command without writing the one-writer, one-reader pipe here.

#### `OrderGatewayService.unnamed function at line 163 column 27`

Source: [line 163](../exchange/order-gateway/src/main/java/com/replayexchange/ordergateway/service/OrderGatewayService.java#L163).

**Inputs:** `field`: field.

**Output:** The result of run `put` with run `getTag`, run `toString`.

**Steps:**

1. Run `put` with run `getTag`, run `toString`.

#### `OrderGatewayService.unnamed function at line 174 column 13`

Source: [line 174](../exchange/order-gateway/src/main/java/com/replayexchange/ordergateway/service/OrderGatewayService.java#L174).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The result of run `submit` with `request`.

**Steps:**

1. Run `submit` with `request`.

#### `OrderGatewayService.onLogon`

Source: [line 182](../exchange/order-gateway/src/main/java/com/replayexchange/ordergateway/service/OrderGatewayService.java#L182).

**Inputs:** `sessionId`: session id supplied for this operation.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Publish connection telemetry through the engine-owned shared reported event feed path.

#### `OrderGatewayService.onLogout`

Source: [line 193](../exchange/order-gateway/src/main/java/com/replayexchange/ordergateway/service/OrderGatewayService.java#L193).

**Inputs:** `sessionId`: session id supplied for this operation.

**Output:** No separate value; the steps above describe any changes or messages.

**Steps:**

1. Notify disconnect policies on the same ordered command pipe before reporting the session offline.

#### `OrderGatewayService.unnamed function at line 198 column 9`

Source: [line 198](../exchange/order-gateway/src/main/java/com/replayexchange/ordergateway/service/OrderGatewayService.java#L198).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Prepare `buffer` from create `UnsafeBuffer` with `new byte[160]`.
2. Run `encode` with `buffer`, `0`, `5`, run `id`, `0`, `0`, `0`, `0`, `0`, `0`, `0`, `0`, `0`, `0`, `0`, run `simTimeMs`, `0`, `0`, `0`, `0`, `0`.
3. Run `write` with `1`, `buffer`, `160`.

#### `OrderGatewayService.toApp`

Source: [line 233](../exchange/order-gateway/src/main/java/com/replayexchange/ordergateway/service/OrderGatewayService.java#L233).

**Inputs:** `message`: message supplied for this operation; `sessionId`: session id supplied for this operation.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Capture sent messages after QuickFIX/J has assigned session headers.

#### `OrderGatewayService.toAdmin`

Source: [line 244](../exchange/order-gateway/src/main/java/com/replayexchange/ordergateway/service/OrderGatewayService.java#L244).

**Inputs:** `message`: message supplied for this operation; `sessionId`: session id supplied for this operation.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Capture administrative traffic separately from business reports.

#### `OrderGatewayService.fromAdmin`

Source: [line 255](../exchange/order-gateway/src/main/java/com/replayexchange/ordergateway/service/OrderGatewayService.java#L255).

**Inputs:** `message`: message supplied for this operation; `sessionId`: session id supplied for this operation.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Capture inbound administrative traffic without replacing QuickFIX/J's session validation.

#### `OrderGatewayService.identity`

Source: [line 268](../exchange/order-gateway/src/main/java/com/replayexchange/ordergateway/service/OrderGatewayService.java#L268).

**Inputs:** `session`: session supplied for this operation; `clientId`: client id supplied for this operation.

**Output:** The calculated or stored identity number.

**Steps:**

1. Bind a stable identity; collisions are an explicit failure rather than an alias to another order.

#### `OrderGatewayService.submit`

Source: [line 283](../exchange/order-gateway/src/main/java/com/replayexchange/ordergateway/service/OrderGatewayService.java#L283).

**Inputs:** `request`: request supplied for this operation.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Encode and enqueue one complete business command; readable request metadata is retained for the response.

#### `OrderGatewayService.unnamed function at line 292 column 60`

Source: [line 292](../exchange/order-gateway/src/main/java/com/replayexchange/ordergateway/service/OrderGatewayService.java#L292).

**Inputs:** `ignored`: ignored.

**Output:** The result of create `ArrayDeque<>`.

**Steps:**

1. Create `ArrayDeque<>`.

#### `OrderGatewayService.run`

Source: [line 326](../exchange/order-gateway/src/main/java/com/replayexchange/ordergateway/service/OrderGatewayService.java#L326).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Maintain the single-writer contract and surface missing execution reports on any shared reported event feed loss.

#### `OrderGatewayService.unnamed function at line 334 column 60`

Source: [line 334](../exchange/order-gateway/src/main/java/com/replayexchange/ordergateway/service/OrderGatewayService.java#L334).

**Inputs:** `depth`: depth.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Take no action; this is the default implementation.

#### `OrderGatewayService.unnamed function at line 334 column 73`

Source: [line 334](../exchange/order-gateway/src/main/java/com/replayexchange/ordergateway/service/OrderGatewayService.java#L334).

**Inputs:** `history`: history.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Take no action; this is the default implementation.

#### `OrderGatewayService.onExecution`

Source: [line 358](../exchange/order-gateway/src/main/java/com/replayexchange/ordergateway/service/OrderGatewayService.java#L358).

**Inputs:** `event`: event supplied for this operation.

**Output:** No separate value; the steps above describe any changes or messages.

**Steps:**

1. Send actual participant reports and publish searchable identities for the market-data read model.

#### `OrderGatewayService.isPrimaryResponse`

Source: [line 419](../exchange/order-gateway/src/main/java/com/replayexchange/ordergateway/service/OrderGatewayService.java#L419).

**Inputs:** `event`: event supplied for this operation; `request`: request supplied for this operation.

**Output:** whether is primary response.

**Steps:**

1. Identify a command's first business response without consuming a later passive trade or expiry.

#### `OrderGatewayService.recordWire`

Source: [line 436](../exchange/order-gateway/src/main/java/com/replayexchange/ordergateway/service/OrderGatewayService.java#L436).

**Inputs:** `message`: message supplied for this operation; `sessionId`: session id supplied for this operation; `direction`: direction supplied for this operation.

**Output:** No separate value; the steps above describe any changes or messages.

**Steps:**

1. Preserve bounded raw evidence; publication is serialized by the owned worker.

#### `OrderGatewayService.unnamed function at line 450 column 15`

Source: [line 450](../exchange/order-gateway/src/main/java/com/replayexchange/ordergateway/service/OrderGatewayService.java#L450).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The result of run `record` with `record`.

**Steps:**

1. Run `record` with `record`.

#### `OrderGatewayService.telemetry`

Source: [line 462](../exchange/order-gateway/src/main/java/com/replayexchange/ordergateway/service/OrderGatewayService.java#L462).

**Inputs:** `id`: id supplied for this operation; `state`: state supplied for this operation.

**Output:** No separate value; the steps above describe any changes or messages.

**Steps:**

1. Send session facts through the same metadata channel used by FIX history.

#### `OrderGatewayService.unnamed function at line 466 column 9`

Source: [line 466](../exchange/order-gateway/src/main/java/com/replayexchange/ordergateway/service/OrderGatewayService.java#L466).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Prepare `active` from run `lookupSession` with `id`.
2. Run `record` with a collection containing `kind`, `session`, `sessionId`, run `id`, `state`, `state`, `nextSenderSeqNum`, run `getExpectedSenderNum`, `nextTargetSeqNum`, run `getExpectedTargetNum`, `lastActivity`, run `simTimeMs`.
3. If this work fails: Stop with an error: create `IllegalStateException` with `problem`.

#### `OrderGatewayService.record`

Source: [line 494](../exchange/order-gateway/src/main/java/com/replayexchange/ordergateway/service/OrderGatewayService.java#L494).

**Inputs:** `record`: record supplied for this operation.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Serialize metadata to shared memory and keep the newest 1,000 wire records for diagnosis.

#### `OrderGatewayService.write`

Source: [line 515](../exchange/order-gateway/src/main/java/com/replayexchange/ordergateway/service/OrderGatewayService.java#L515).

**Inputs:** `type`: type supplied for this operation; `buffer`: buffer supplied for this operation; `length`: length supplied for this operation.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Bound backpressure; a full command pipe cannot silently drop an order or its audit evidence.

#### `OrderGatewayService.enqueue`

Source: [line 529](../exchange/order-gateway/src/main/java/com/replayexchange/ordergateway/service/OrderGatewayService.java#L529).

**Inputs:** `task`: task supplied for this operation.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Queue work without allowing multiple function called after an reported event threads to become one-writer, one-reader producers.

#### `OrderGatewayService.status`

Source: [line 541](../exchange/order-gateway/src/main/java/com/replayexchange/ordergateway/service/OrderGatewayService.java#L541).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** the current connection and order-verification evidence.

**Steps:**

1. Operational evidence for readiness and diagnosis; true connection state comes from QuickFIX/J.

#### `OrderGatewayService.close`

Source: [line 568](../exchange/order-gateway/src/main/java/com/replayexchange/ordergateway/service/OrderGatewayService.java#L568).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Stop sessions, join the sole writer, then release mappings and the writer lease.

### `exchange/order-gateway/src/main/resources/application.yml`

[Open file](../exchange/order-gateway/src/main/resources/application.yml)

Settings or presentation for application.

No handwritten classes or functions.

### `exchange/order-verification/pom.xml`

[Open file](../exchange/order-verification/pom.xml)

Settings or presentation for pom.

No handwritten classes or functions.

### `exchange/order-verification/README.md`

[Open file](../exchange/order-verification/README.md)

Business purpose, scope, connections and usage.

No handwritten classes or functions.

### `exchange/order-verification/src/main/java/com/replayexchange/verification/service/evaluation/ExchangeStateEvaluator.java`

[Open file](../exchange/order-verification/src/main/java/com/replayexchange/verification/service/evaluation/ExchangeStateEvaluator.java)

Named definitions:

- `ExchangeStateEvaluator` (line 8): Independently compare and check a captured command outcome with its actual execution report.

#### `ExchangeStateEvaluator.differences`

Source: [line 20](../exchange/order-verification/src/main/java/com/replayexchange/verification/service/evaluation/ExchangeStateEvaluator.java#L20).

**Inputs:** `evidence`: owner-thread inspection response for the exact session and client identity; `report`: actual FIX application fields which satisfied the caller's expected tag map; `location`: expected outcome: ACTIVE, finished, REJECTED or UNCHANGED.

**Output:** all differences; an empty list is success only when the separate report evaluator passed.

**Steps:**

1. Check retained command evidence, queue invariants, expected location and report accounting. A fresh rejection must have no admitted record; duplicate rejection must preserve its prior record.

#### `ExchangeStateEvaluator.unnamed function at line 27 column 46`

Source: [line 27](../exchange/order-verification/src/main/java/com/replayexchange/verification/service/evaluation/ExchangeStateEvaluator.java#L27).

**Inputs:** `error`: error.

**Output:** The result of run `add` with read `error` as text.

**Steps:**

1. Run `add` with read `error` as text.

#### `ExchangeStateEvaluator.unnamed function at line 28 column 45`

Source: [line 28](../exchange/order-verification/src/main/java/com/replayexchange/verification/service/evaluation/ExchangeStateEvaluator.java#L28).

**Inputs:** `error`: error.

**Output:** The result of run `add` with read `error` as text.

**Steps:**

1. Run `add` with read `error` as text.

#### `ExchangeStateEvaluator.compare`

Source: [line 87](../exchange/order-verification/src/main/java/com/replayexchange/verification/service/evaluation/ExchangeStateEvaluator.java#L87).

**Inputs:** `errors`: errors supplied for this operation; `report`: report supplied for this operation; `tag`: tag supplied for this operation; `state`: state supplied for this operation; `field`: field supplied for this operation; `divisor`: divisor supplied for this operation.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Compare decimal wire values with integer exchange accounting without floating-point rounding.

### `exchange/order-verification/src/test/java/com/replayexchange/verification/EngineCompositionTest.java`

[Open file](../exchange/order-verification/src/test/java/com/replayexchange/verification/EngineCompositionTest.java)

Named definitions:

- `EngineCompositionTest` (line 24): A named set of fields or actions.

#### `EngineCompositionTest.exchange`

Source: [line 32](../exchange/order-verification/src/test/java/com/replayexchange/verification/EngineCompositionTest.java#L32).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** OrderScenarioExchange.

**Steps:**

1. Verifies that exchange. A disagreement fails the automated check.

#### `EngineCompositionTest.order`

Source: [line 53](../exchange/order-verification/src/test/java/com/replayexchange/verification/EngineCompositionTest.java#L53).

**Inputs:** `session`: session supplied for this operation; `id`: id supplied for this operation; `side`: side supplied for this operation; `quantity`: quantity supplied for this operation; `message`: message supplied for this operation; `price`: price supplied for this operation; `lifetime`: lifetime supplied for this operation.

**Output:** OrderRequest.

**Steps:**

1. Verifies that order. A disagreement fails the automated check.

#### `EngineCompositionTest.submit`

Source: [line 82](../exchange/order-verification/src/test/java/com/replayexchange/verification/EngineCompositionTest.java#L82).

**Inputs:** `exchange`: exchange supplied for this operation; `order`: order supplied for this operation; `expectation`: expectation supplied for this operation.

**Output:** Named values describing submit.

**Steps:**

1. Verifies that submit. A disagreement fails the automated check.

#### `EngineCompositionTest.iocFokLiquidityMatrixUsesRealMatching`

Source: [line 108](../exchange/order-verification/src/test/java/com/replayexchange/verification/EngineCompositionTest.java#L108).

**Inputs:** `tif`: tif supplied for this operation; `liquidity`: shares available to trade supplied for this operation; `expectedFill`: expected fill supplied for this operation.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Verifies that ioc fok shares available to trade matrix uses real matching. A disagreement fails the automated check.

#### `EngineCompositionTest.cancelReplaceAndObsoleteAliasUseSameBlocks`

Source: [line 151](../exchange/order-verification/src/test/java/com/replayexchange/verification/EngineCompositionTest.java#L151).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Verifies that cancel replace and obsolete alias use same blocks. A disagreement fails the automated check.

#### `EngineCompositionTest.stopIocAndOffTickLimitAreExplicitNegativeScenarios`

Source: [line 191](../exchange/order-verification/src/test/java/com/replayexchange/verification/EngineCompositionTest.java#L191).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Verifies that stop ioc and off tick limit are explicit negative scenarios. A disagreement fails the automated check.

### `exchange/order-verification/src/test/java/com/replayexchange/verification/ExchangeStateEvaluatorTest.java`

[Open file](../exchange/order-verification/src/test/java/com/replayexchange/verification/ExchangeStateEvaluatorTest.java)

Named definitions:

- `ExchangeStateEvaluatorTest` (line 16): Deliberately corrupt independent evidence to prove that a correct report alone cannot pass.

#### `ExchangeStateEvaluatorTest.rejectedReportCannotHideAnAdmittedOrder`

Source: [line 20](../exchange/order-verification/src/test/java/com/replayexchange/verification/ExchangeStateEvaluatorTest.java#L20).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Fresh rejections may reserve an identity, but must not own an order record or live queue entry.

#### `ExchangeStateEvaluatorTest.missingOrCorruptEvidenceCannotPass`

Source: [line 48](../exchange/order-verification/src/test/java/com/replayexchange/verification/ExchangeStateEvaluatorTest.java#L48).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Missing, old-generation and consistency rule-breaking snapshots must fail even with a correct acceptance reply.

### `exchange/pom.xml`

[Open file](../exchange/pom.xml)

Settings or presentation for pom.

No handwritten classes or functions.

### `exchange/README.md`

[Open file](../exchange/README.md)

Business purpose, scope, connections and usage.

No handwritten classes or functions.

### `exchange/integration-tests/EngineOrderProbe.java`

[Open file](../exchange/integration-tests/EngineOrderProbe.java)

Named definitions:

- `EngineOrderProbe` (line 12): communication between local services verification client, not a FIX transport or replacement matching engine.

#### `EngineOrderProbe.main`

Source: [line 19](../exchange/integration-tests/EngineOrderProbe.java#L19).

**Inputs:** `arguments`: shared-memory directory as the first argument.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Submit five real engine orders and relay readable identities after their acknowledgements.

#### `EngineOrderProbe.unnamed function at line 59 column 15`

Source: [line 59](../exchange/integration-tests/EngineOrderProbe.java#L59).

**Inputs:** `type`: type; `source`: source; `offset`: offset; `length`: length.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. When `type` equals `1` and `length` equals `128` and run `clOrdIdHash` with `source`, `offset` equals `clientId` and run `sessionId` with `source`, `offset` equals `session` and run `execType` with `source`, `offset` equals `0`: Set the item at `0` in `acceptedOrderId` to run `orderId` with `source`, `offset`.

### `exchange/integration-tests/IpcPeer.java`

[Open file](../exchange/integration-tests/IpcPeer.java)

Named definitions:

- `IpcPeer` (line 11): Synthetic communication between local services peer for service verification only. It does not match or validate any order.

#### `IpcPeer.main`

Source: [line 17](../exchange/integration-tests/IpcPeer.java#L17).

**Inputs:** `args`: args supplied for this operation.

**Output:** No separate value; the steps above describe any changes or messages.

**Steps:**

1. Create the main from the supplied settings.

#### `IpcPeer.unnamed function at line 48 column 13`

Source: [line 48](../exchange/integration-tests/IpcPeer.java#L48).

**Inputs:** `type`: type; `source`: source; `offset`: offset; `length`: length.

**Output:** The described value or collection; errors stop the operation instead.

**Steps:**

1. When `type` equals `21`: Run `transmit` with `21`, `source`, `offset`, `length`. Finish this operation without a separate value.
2. Prepare `command` from run `commandType` with `source`, `offset`.
3. Prepare `id` from run `correlationId` with `source`, `offset`.
4. When `command` equals `6`: Run `encode` with `buffer`, `0`, `6`, `0`, `0`, `0`, `0`, `0`, `0`, `0`, `0`, `0`, `0`, `0`, `0`, `0`, `0`, run `simTimeMs`, advance the item at `0` in `sequence`, `0`. Run `transmit` with `1`, `buffer`, `0`, `128`.
5. When `command` equals `1`: Run `header` with `buffer`, `0`, run `simTimeMs`, advance the item at `0` in `sequence`. Run `level` with `buffer`, yes, `0`, `9995`, `50`, `1`. Run `level` with `buffer`, no, `0`, `10005`, `50`, `1`. Run `transmit` with `20`, `buffer`, `0`, `512`. Run `encode` with `buffer`, `0`, `2`, `1`, `0`, `F`, `1`, `0`, `10`, `123`, `0`, `100`, `10`, `10000`, `10`, `10`, `10000`, run `simTimeMs`, advance the item at `0` in `sequence`, `500`. Run `transmit` with `1`, `buffer`, `0`, `128`. Prepare `bytes` from run `encode` with `buffer`, `{\"kind\":\"order\",\"sessionId\":1,\"orderId\":10,\"clOrdId\":\"SMOKE-1\",\"symbol\":\"TCS\",\"side\":\"1\",\"rawIn\":\"35=D|11=SMOKE-1|\"}`. Run `transmit` with `21`, `buffer`, `0`, `bytes`.
6. Run `encode` with `buffer`, `0`, `4`, `0`, `0`, `0`, `0`, `0`, `0`, `0`, `0`, `id`, `0`, `0`, `0`, `0`, `0`, run `simTimeMs`, advance the item at `0` in `sequence`, `0`.
7. Run `transmit` with `1`, `buffer`, `0`, `128`.

#### `IpcPeer.unnamed function at line 135 column 46`

Source: [line 135](../exchange/integration-tests/IpcPeer.java#L135).

**Inputs:** `type`: type; `source`: source; `offset`: offset; `length`: length.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Take no action; this is the default implementation.

#### `IpcPeer.unnamed function at line 136 column 47`

Source: [line 136](../exchange/integration-tests/IpcPeer.java#L136).

**Inputs:** `type`: type; `source`: source; `offset`: offset; `length`: length.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Take no action; this is the default implementation.

### `exchange/integration-tests/README.md`

[Open file](../exchange/integration-tests/README.md)

Business purpose, scope, connections and usage.

No handwritten classes or functions.

### `exchange/integration-tests/trading_checks.py`

[Open file](../exchange/integration-tests/trading_checks.py)

#### `verify_trading`

Source: [line 7](../exchange/integration-tests/trading_checks.py#L7).

**Inputs:** `request`: request; `wait`: wait; `start`: start.

**Output:** The value produced by the described operation.

**Steps:**

1. Exercise all four clients, adaptive fill evidence, check before sending or matching validation and clock-driven TWAP.

#### `trade`

Source: [line 9](../exchange/integration-tests/trading_checks.py#L9).

**Inputs:** `session`: session; `action`: action; `original`: original; `price`: price; `quantity`: quantity; `side`: side; `price_type`: price type.

**Output:** The value produced by the described operation.

**Steps:**

1. Arrange the example for trade.
2. Run the named operation and compare its actual values with the expected values. A disagreement fails this check.

#### `unnamed function at line 57 column 33`

Source: [line 57](../exchange/integration-tests/trading_checks.py#L57).

**Inputs:** `value`: value.

**Output:** The described value or collection; errors stop the operation instead.

**Steps:**

1. Return the selected value or yes/no check described by `len(value['algorithms'][0]['children']) == 1`.

#### `unnamed function at line 15 column 50`

Source: [line 15](../exchange/integration-tests/trading_checks.py#L15).

**Inputs:** `value`: value.

**Output:** The described value or collection; errors stop the operation instead.

**Steps:**

1. Return the selected value or yes/no check described by `any((item['id'] == order['id'] and item['status'] != 'WAITING' for item in value['orders']))`.

#### `unnamed function at line 26 column 24`

Source: [line 26](../exchange/integration-tests/trading_checks.py#L26).

**Inputs:** `rows`: rows.

**Output:** The described value or collection; errors stop the operation instead.

**Steps:**

1. Return the selected value or yes/no check described by `bool(rows) and rows[0]['state']['ordStatus'] == ord('4')`.

#### `unnamed function at line 59 column 45`

Source: [line 59](../exchange/integration-tests/trading_checks.py#L59).

**Inputs:** `value`: value.

**Output:** The described value or collection; errors stop the operation instead.

**Steps:**

1. Return the selected value or yes/no check described by `value['algorithms'][0]['status'] in ('SUBMITTED', 'FAILED')`.

### `exchange/integration-tests/verify_backend.py`

[Open file](../exchange/integration-tests/verify_backend.py)

#### `launch`

Source: [line 21](../exchange/integration-tests/verify_backend.py#L21).

**Inputs:** `name`: name; `command`: command.

**Output:** The value produced by the described operation.

**Steps:**

1. Start an owned service with its own log; return its process for readiness and cleanup.

#### `request`

Source: [line 36](../exchange/integration-tests/verify_backend.py#L36).

**Inputs:** `port`: port; `path`: path; `body`: body; `method`: method; `headers`: headers.

**Output:** The value produced by the described operation.

**Steps:**

1. Send a local request and return its web request status and unmodified response bytes.

#### `wait_for`

Source: [line 51](../exchange/integration-tests/verify_backend.py#L51).

**Inputs:** `port`: port; `path`: path; `predicate`: predicate.

**Output:** The value produced by the described operation.

**Steps:**

1. Wait for a service condition; fail immediately if an owned service has already exited.

#### `websocket_snapshot`

Source: [line 67](../exchange/integration-tests/verify_backend.py#L67).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The value produced by the described operation.

**Steps:**

1. Subscribe to the real market stream and require both depth and candle saved view records.

#### `read_exact`

Source: [line 90](../exchange/integration-tests/verify_backend.py#L90).

**Inputs:** `length`: length.

**Output:** The value produced by the described operation.

**Steps:**

1. Read a complete frame section or fail on premature socket closure.

#### `unnamed function at line 51 column 36`

Source: [line 51](../exchange/integration-tests/verify_backend.py#L51).

**Inputs:** `data`: data.

**Output:** The described value or collection; errors stop the operation instead.

**Steps:**

1. Return the selected value or yes/no check described by `True`.

#### `unnamed function at line 211 column 40`

Source: [line 211](../exchange/integration-tests/verify_backend.py#L211).

**Inputs:** `data`: data.

**Output:** The described value or collection; errors stop the operation instead.

**Steps:**

1. Return the selected value or yes/no check described by `data['engineReady']`.

#### `unnamed function at line 214 column 40`

Source: [line 214](../exchange/integration-tests/verify_backend.py#L214).

**Inputs:** `data`: data.

**Output:** The described value or collection; errors stop the operation instead.

**Steps:**

1. Return the selected value or yes/no check described by `data['state'] == 'RUNNING'`.

#### `unnamed function at line 215 column 50`

Source: [line 215](../exchange/integration-tests/verify_backend.py#L215).

**Inputs:** `data`: data.

**Output:** The described value or collection; errors stop the operation instead.

**Steps:**

1. Return the selected value or yes/no check described by `len(data) == 1`.

#### `unnamed function at line 225 column 9`

Source: [line 225](../exchange/integration-tests/verify_backend.py#L225).

**Inputs:** `data`: data.

**Output:** The described value or collection; errors stop the operation instead.

**Steps:**

1. Return the selected value or yes/no check described by `data['state'] == 'ENDED' and data['finalExport']`.

#### `unnamed function at line 232 column 40`

Source: [line 232](../exchange/integration-tests/verify_backend.py#L232).

**Inputs:** `data`: data.

**Output:** The described value or collection; errors stop the operation instead.

**Steps:**

1. Return the selected value or yes/no check described by `data['state'] == 'IDLE'`.

#### `unnamed function at line 233 column 50`

Source: [line 233](../exchange/integration-tests/verify_backend.py#L233).

**Inputs:** `data`: data.

**Output:** The described value or collection; errors stop the operation instead.

**Steps:**

1. Return the selected value or yes/no check described by `len(data) == 0`.

### `exchange/integration-tests/verify_engine.py`

[Open file](../exchange/integration-tests/verify_engine.py)

#### `launch`

Source: [line 23](../exchange/integration-tests/verify_engine.py#L23).

**Inputs:** `name`: name; `command`: command.

**Output:** The value produced by the described operation.

**Steps:**

1. Start one owned process and retain its log for cleanup.

#### `request`

Source: [line 46](../exchange/integration-tests/verify_engine.py#L46).

**Inputs:** `port`: port; `path`: path; `body`: body; `method`: method; `headers`: headers.

**Output:** The value produced by the described operation.

**Steps:**

1. Send one local web request request and read its complete response.

#### `wait_for`

Source: [line 72](../exchange/integration-tests/verify_engine.py#L72).

**Inputs:** `port`: port; `path`: path; `predicate`: predicate; `timeout`: timeout.

**Output:** The value produced by the described operation.

**Steps:**

1. Poll readiness with a bounded deadline, allowing transient startup failures.

#### `websocket_snapshot`

Source: [line 96](../exchange/integration-tests/verify_engine.py#L96).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The value produced by the described operation.

**Steps:**

1. Upgrade a socket, subscribe to TCS and require depth plus a real candle. The client masks outbound frames and decodes complete server frame payloads.

#### `read_exact`

Source: [line 129](../exchange/integration-tests/verify_engine.py#L129).

**Inputs:** `length`: length.

**Output:** The value produced by the described operation.

**Steps:**

1. Read a complete frame field or fail if the socket closes early.

#### `unnamed function at line 72 column 36`

Source: [line 72](../exchange/integration-tests/verify_engine.py#L72).

**Inputs:** `data`: data.

**Output:** The described value or collection; errors stop the operation instead.

**Steps:**

1. Return the selected value or yes/no check described by `True`.

#### `unnamed function at line 250 column 40`

Source: [line 250](../exchange/integration-tests/verify_engine.py#L250).

**Inputs:** `data`: data.

**Output:** The described value or collection; errors stop the operation instead.

**Steps:**

1. Return the selected value or yes/no check described by `data['engineReady']`.

#### `unnamed function at line 253 column 40`

Source: [line 253](../exchange/integration-tests/verify_engine.py#L253).

**Inputs:** `data`: data.

**Output:** The described value or collection; errors stop the operation instead.

**Steps:**

1. Return the selected value or yes/no check described by `data['state'] == 'RUNNING'`.

#### `unnamed function at line 297 column 9`

Source: [line 297](../exchange/integration-tests/verify_engine.py#L297).

**Inputs:** `data`: data.

**Output:** The described value or collection; errors stop the operation instead.

**Steps:**

1. Return the selected value or yes/no check described by `data['state'] == 'ENDED' and data['finalExport']`.

#### `unnamed function at line 307 column 40`

Source: [line 307](../exchange/integration-tests/verify_engine.py#L307).

**Inputs:** `data`: data.

**Output:** The described value or collection; errors stop the operation instead.

**Steps:**

1. Return the selected value or yes/no check described by `data['state'] == 'IDLE'`.

#### `unnamed function at line 308 column 50`

Source: [line 308](../exchange/integration-tests/verify_engine.py#L308).

**Inputs:** `data`: data.

**Output:** The described value or collection; errors stop the operation instead.

**Steps:**

1. Return the selected value or yes/no check described by `len(data) == 0`.

#### `unnamed function at line 269 column 49`

Source: [line 269](../exchange/integration-tests/verify_engine.py#L269).

**Inputs:** `data`: data.

**Output:** The described value or collection; errors stop the operation instead.

**Steps:**

1. Return the selected value or yes/no check described by `len(data) == 1`.

#### `unnamed function at line 276 column 60`

Source: [line 276](../exchange/integration-tests/verify_engine.py#L276).

**Inputs:** `data`: data.

**Output:** The described value or collection; errors stop the operation instead.

**Steps:**

1. Return the selected value or yes/no check described by `len(data) == 1`.

#### `unnamed function at line 283 column 49`

Source: [line 283](../exchange/integration-tests/verify_engine.py#L283).

**Inputs:** `data`: data.

**Output:** The described value or collection; errors stop the operation instead.

**Steps:**

1. Return the selected value or yes/no check described by `len(data) == 1`.

### `exchange/integration-tests/verify_order_workbench.py`

[Open file](../exchange/integration-tests/verify_order_workbench.py)

#### `request`

Source: [line 23](../exchange/integration-tests/verify_order_workbench.py#L23).

**Inputs:** `port`: port; `path`: path; `body`: body; `headers`: headers.

**Output:** The value produced by the described operation.

**Steps:**

1. Send JSON or multipart data to an owned local service and decode its response.

#### `wait`

Source: [line 34](../exchange/integration-tests/verify_order_workbench.py#L34).

**Inputs:** `port`: port; `path`: path; `predicate`: predicate.

**Output:** The value produced by the described operation.

**Steps:**

1. Allow startup latency, but fail if readiness is not achieved within one minute.

#### `launch`

Source: [line 50](../exchange/integration-tests/verify_order_workbench.py#L50).

**Inputs:** `module`: module; `port`: port.

**Output:** The described value or collection; errors stop the operation instead.

**Steps:**

1. Start an isolated Java service with explicit config, communication between local services and log locations.

#### `submit`

Source: [line 77](../exchange/integration-tests/verify_order_workbench.py#L77).

**Inputs:** `session`: session; `name`: name; `tags`: tags; `expected`: expected; `location`: location; `quantity`: quantity; `cumulative`: cumulative.

**Output:** The value produced by the described operation.

**Steps:**

1. Declare a result, send its blocks over FIX, and require both report and engine evidence to pass.

#### `unnamed function at line 34 column 32`

Source: [line 34](../exchange/integration-tests/verify_order_workbench.py#L34).

**Inputs:** `value`: value.

**Output:** The described value or collection; errors stop the operation instead.

**Steps:**

1. Return the selected value or yes/no check described by `True`.

#### `unnamed function at line 113 column 9`

Source: [line 113](../exchange/integration-tests/verify_order_workbench.py#L113).

**Inputs:** `state`: state.

**Output:** The described value or collection; errors stop the operation instead.

**Steps:**

1. Return the selected value or yes/no check described by `any((item['id'] == order['id'] and item['status'] != 'WAITING' for item in state['orders']))`.

#### `unnamed function at line 148 column 36`

Source: [line 148](../exchange/integration-tests/verify_order_workbench.py#L148).

**Inputs:** `state`: state.

**Output:** The described value or collection; errors stop the operation instead.

**Steps:**

1. Return the selected value or yes/no check described by `state['engineReady']`.

#### `unnamed function at line 165 column 9`

Source: [line 165](../exchange/integration-tests/verify_order_workbench.py#L165).

**Inputs:** `state`: state.

**Output:** The described value or collection; errors stop the operation instead.

**Steps:**

1. Return the selected value or yes/no check described by `len(state['sessions']) == 4 and all(state['sessions'].values())`.

#### `unnamed function at line 204 column 36`

Source: [line 204](../exchange/integration-tests/verify_order_workbench.py#L204).

**Inputs:** `state`: state.

**Output:** The described value or collection; errors stop the operation instead.

**Steps:**

1. Return the selected value or yes/no check described by `state['state'] == 'RUNNING'`.

#### `unnamed function at line 323 column 9`

Source: [line 323](../exchange/integration-tests/verify_order_workbench.py#L323).

**Inputs:** `state`: state.

**Output:** The described value or collection; errors stop the operation instead.

**Steps:**

1. Return the selected value or yes/no check described by `all((any((order['clientId'] == name and order.get('currentExchange', {}).get('current', {}).get('cumQty') == filled and (not order['currentExchange']['current']['isActive']) for order in state['orders'])) for name, filled in (('maker-partial', 10), ('maker-fok', 25))))`.

### `exchange/system-control/pom.xml`

[Open file](../exchange/system-control/pom.xml)

Settings or presentation for pom.

No handwritten classes or functions.

### `exchange/system-control/README.md`

[Open file](../exchange/system-control/README.md)

Business purpose, scope, connections and usage.

No handwritten classes or functions.

### `exchange/system-control/src/main/java/com/replayexchange/systemcontrol/client/HistoricalDataClient.java`

[Open file](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/client/HistoricalDataClient.java)

Named definitions:

- `HistoricalDataClient` (line 11): Pluggable historical source; new sources implement this interface and register a Spring component. /
- `SourceRequest` (line 28): Source request; CSV reference is an upload ID, Yahoo reference is a plain NSE symbol.
- `LoadedSeries` (line 31): Historical data and optional previous trading close.

#### `HistoricalDataClient.name`

Source: [line 17](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/client/HistoricalDataClient.java#L17).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** unique source name.

**Steps:**

1. Source identifier used by setup requests.

#### `HistoricalDataClient.load`

Source: [line 25](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/client/HistoricalDataClient.java#L25).

**Inputs:** `request`: source-specific reference and selected date.

**Output:** unchangeable data.

**Steps:**

1. Load a series.

#### `LoadedSeries.LoadedSeries`

Source: [line 32](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/client/HistoricalDataClient.java#L32).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Set `candles` to a collection containing `candles`.

### `exchange/system-control/src/main/java/com/replayexchange/systemcontrol/client/YahooHistoryClient.java`

[Open file](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/client/YahooHistoryClient.java)

Named definitions:

- `YahooHistoryClient` (line 14): Bounded HTTP bridge to Python; Spring request threads are virtual threads.

#### `YahooHistoryClient.YahooHistoryClient`

Source: [line 27](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/client/YahooHistoryClient.java#L27).

**Inputs:** `baseUrl`: Python endpoint; `objectMapper`: JSON mapper.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Bind the local service URL.

#### `YahooHistoryClient.name`

Source: [line 38](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/client/YahooHistoryClient.java#L38).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** YAHOO.

**Steps:**

1. Identify this source.

#### `YahooHistoryClient.isServiceHealthy`

Source: [line 47](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/client/YahooHistoryClient.java#L47).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** service health.

**Steps:**

1. Check local readiness with a two-second deadline.

#### `YahooHistoryClient.load`

Source: [line 70](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/client/YahooHistoryClient.java#L70).

**Inputs:** `request`: symbol/date/interval.

**Output:** unchangeable candles.

**Steps:**

1. Fetch a normalized cash series.

### `exchange/system-control/src/main/java/com/replayexchange/systemcontrol/controller/ApiExceptionHandler.java`

[Open file](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/controller/ApiExceptionHandler.java)

Named definitions:

- `ApiExceptionHandler` (line 7): Distinguishes invalid inputs from lifecycle conflicts without exposing Java stack traces.

#### `ApiExceptionHandler.invalid`

Source: [line 15](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/controller/ApiExceptionHandler.java#L15).

**Inputs:** `error`: validation failure.

**Output:** 400.

**Steps:**

1. Map bad domain supplied request to a useful client response.

#### `ApiExceptionHandler.conflict`

Source: [line 27](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/controller/ApiExceptionHandler.java#L27).

**Inputs:** `error`: state conflict.

**Output:** 409.

**Steps:**

1. Map unavailable runtime prerequisites.

### `exchange/system-control/src/main/java/com/replayexchange/systemcontrol/controller/ControlController.java`

[Open file](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/controller/ControlController.java)

Named definitions:

- `ControlController` (line 8): Commands are serialized onto the scheduler; controller threads never write one-writer/one-reader buffers.
- `EventRequest` (line 43): Event request from the selected instrument panel.

#### `ControlController.ControlController`

Source: [line 18](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/controller/ControlController.java#L18).

**Inputs:** `simulationScheduler`: writer.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Inject run owner.

#### `ControlController.freeze`

Source: [line 27](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/controller/ControlController.java#L27).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** status.

**Steps:**

1. Freeze simulated time and halt matching.

#### `ControlController.unfreeze`

Source: [line 37](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/controller/ControlController.java#L37).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** status.

**Steps:**

1. Resume from the frozen timestamp.

#### `ControlController.event`

Source: [line 51](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/controller/ControlController.java#L51).

**Inputs:** `request`: symbol and shape.

**Output:** status.

**Steps:**

1. Install one market reported event.

#### `ControlController.step`

Source: [line 63](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/controller/ControlController.java#L63).

**Inputs:** `ticks`: 100ms steps.

**Output:** status.

**Steps:**

1. Advance the test-mode clock.

### `exchange/system-control/src/main/java/com/replayexchange/systemcontrol/controller/ExportController.java`

[Open file](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/controller/ExportController.java)

Named definitions:

- `ExportController` (line 10): Streams a workbook from a stable saved view without blocking matching or simulation scheduling.

#### `ExportController.ExportController`

Source: [line 20](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/controller/ExportController.java#L20).

**Inputs:** `simulationScheduler`: run owner.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Inject saved view owner.

#### `ExportController.export`

Source: [line 30](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/controller/ExportController.java#L30).

**Inputs:** `response`: HTTP output.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Download current or final run data.

### `exchange/system-control/src/main/java/com/replayexchange/systemcontrol/controller/SetupController.java`

[Open file](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/controller/SetupController.java)

Named definitions:

- `SetupController` (line 12): Setup APIs operate independently of the matching engine until the explicit start action.

#### `SetupController.SetupController`

Source: [line 28](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/controller/SetupController.java#L28).

**Inputs:** `setupService`: loader; `csvMarketDataSource`: uploads; `yahooMarketDataSource`: HTTP source; `simulationScheduler`: run owner.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Inject setup dependencies.

#### `SetupController.holidays`

Source: [line 42](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/controller/SetupController.java#L42).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** ISO dates from the CM section, excluding derivative calendars.

**Steps:**

1. Fetch only NSE cash-market holidays; cache successful responses for six hours.

#### `SetupController.yahooStatus`

Source: [line 55](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/controller/SetupController.java#L55).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** availability.

**Steps:**

1. Check Python readiness.

#### `SetupController.search`

Source: [line 66](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/controller/SetupController.java#L66).

**Inputs:** `q`: search text.

**Output:** matching companies.

**Steps:**

1. Search the filtered NSE catalogue.

#### `SetupController.presets`

Source: [line 76](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/controller/SetupController.java#L76).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** presets.

**Steps:**

1. Read preset values for the wizard.

#### `SetupController.csv`

Source: [line 88](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/controller/SetupController.java#L88).

**Inputs:** `file`: CSV; `intervalMinutes`: 1 or 5.

**Output:** parsed preview.

**Steps:**

1. Parse an upload and return row errors.

#### `SetupController.remove`

Source: [line 99](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/controller/SetupController.java#L99).

**Inputs:** `id`: upload ID.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Release a removed upload.

#### `SetupController.validate`

Source: [line 110](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/controller/SetupController.java#L110).

**Inputs:** `request`: setup selections.

**Output:** prepared preview and errors.

**Steps:**

1. Validate full-day previews or the selected slice.

#### `SetupController.start`

Source: [line 121](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/controller/SetupController.java#L121).

**Inputs:** `request`: reviewed setup.

**Output:** lifecycle state.

**Steps:**

1. Prepare all data before asking the writer to start.

#### `SetupController.status`

Source: [line 131](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/controller/SetupController.java#L131).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** status.

**Steps:**

1. Read current run state.

#### `SetupController.configuration`

Source: [line 141](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/controller/SetupController.java#L141).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** reviewed run configuration, or an empty object when idle.

**Steps:**

1. Restore active instrument metadata and targets without re-fetching source data.

#### `SetupController.tradingContext`

Source: [line 149](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/controller/SetupController.java#L149).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** atomically captured instruments and simulation clock.

**Steps:**

1. Return the only symbols allowed for manual and algorithmic trading in the active run.

#### `SetupController.reset`

Source: [line 157](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/controller/SetupController.java#L157).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** reset progress.

**Steps:**

1. Reset a completed run through the engine handshake.

### `exchange/system-control/src/main/java/com/replayexchange/systemcontrol/dto/BackgroundTraderSettings.java`

[Open file](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/dto/BackgroundTraderSettings.java)

Named definitions:

- `BackgroundTraderSettings` (line 6): Validated distribution parameters; monetary results are converted back to integer ticks.

#### `BackgroundTraderSettings.BackgroundTraderSettings`

Source: [line 17](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/dto/BackgroundTraderSettings.java#L17).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Reject invalid probabilities, distributions and unbounded resource requests.

### `exchange/system-control/src/main/java/com/replayexchange/systemcontrol/model/HistoricalCandle.java`

[Open file](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/model/HistoricalCandle.java)

Named definitions:

- `HistoricalCandle` (line 4): Historical candle, keyed by opening timestamp; all monetary values are paise.

#### `HistoricalCandle.HistoricalCandle`

Source: [line 6](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/model/HistoricalCandle.java#L6).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Enforce positive prices, OHLC bounds and nonnegative volume.

### `exchange/system-control/src/main/java/com/replayexchange/systemcontrol/model/HistoricalReplay.java`

[Open file](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/model/HistoricalReplay.java)

Named definitions:

- `HistoricalReplay` (line 6): unchangeable per-run historical data, separate from engine-produced candles.
- `Series` (line 13): TradingInstrument data with a reference price preceding the selected window.

#### `HistoricalReplay.HistoricalReplay`

Source: [line 8](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/model/HistoricalReplay.java#L8).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Set `instruments` to a collection containing `instruments`.

#### `Series.Series`

Source: [line 15](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/model/HistoricalReplay.java#L15).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Set `candles` to a collection containing `candles`.

#### `HistoricalReplay.reference`

Source: [line 27](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/model/HistoricalReplay.java#L27).

**Inputs:** `index`: instrument slot; `time`: simulated epoch.

**Output:** reference paise.

**Steps:**

1. Read the nearest completed close, falling back to initial reference.

### `exchange/system-control/src/main/java/com/replayexchange/systemcontrol/model/PriceBand.java`

[Open file](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/model/PriceBand.java)

Named definitions:

- `PriceBand` (line 6): Fixed tick-aligned ladder bounds covering historical prices and configured event excursions.

#### `PriceBand.forSeries`

Source: [line 15](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/model/PriceBand.java#L15).

**Inputs:** `series`: selected instrument history.

**Output:** inclusive bounds in paise.

**Steps:**

1. Inspect historical extremes, add the largest configured reported event/band margin plus ten percent, then validate capacity before setup publishes any shared state.

### `exchange/system-control/src/main/java/com/replayexchange/systemcontrol/model/TradingInstrument.java`

[Open file](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/model/TradingInstrument.java)

Named definitions:

- `TradingInstrument` (line 6): Editable instrument metadata. Monetary fields are paise; expiry uses YYYYMMDD.

#### `TradingInstrument.TradingInstrument`

Source: [line 20](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/model/TradingInstrument.java#L20).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Validate unchangeable exchange metadata before loading any run.

### `exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/clock/SimulationClockService.java`

[Open file](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/clock/SimulationClockService.java)

Named definitions:

- `SimulationClockService` (line 6): Single-thread-owned simulation clock; the scheduler supplies fixed 100ms deterministic steps.

#### `SimulationClockService.SimulationClockService`

Source: [line 17](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/clock/SimulationClockService.java#L17).

**Inputs:** `sharedClockView`: mapped clock.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Bind the shared view.

#### `SimulationClockService.start`

Source: [line 29](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/clock/SimulationClockService.java#L29).

**Inputs:** `startEpoch`: start; `endEpoch`: exclusive end; `interval`: interval ms.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Begin one selected window.

#### `SimulationClockService.tick`

Source: [line 45](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/clock/SimulationClockService.java#L45).

**Inputs:** `deltaMs`: step.

**Output:** true on first end transition.

**Steps:**

1. Advance one deterministic step, clamped at end.

#### `SimulationClockService.finish`

Source: [line 57](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/clock/SimulationClockService.java#L57).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Finish only after the engine has drained final checkpoint orders and acknowledged end-of-day.

#### `SimulationClockService.reset`

Source: [line 65](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/clock/SimulationClockService.java#L65).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Return to idle only after a coordinated engine reset has completed.

#### `SimulationClockService.freeze`

Source: [line 79](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/clock/SimulationClockService.java#L79).

**Inputs:** `shouldFreeze`: requested state.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Freeze or resume only a live run.

#### `SimulationClockService.snapshot`

Source: [line 90](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/clock/SimulationClockService.java#L90).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** clock view.

**Steps:**

1. Read current saved view.

#### `SimulationClockService.publish`

Source: [line 95](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/clock/SimulationClockService.java#L95).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Publish coherent clock fields after each state change.

### `exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/CsvImportService.java`

[Open file](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/CsvImportService.java)

Named definitions:

- `CsvImportService` (line 37): Streaming CSV parser with row-level diagnostics and bounded upload storage.
- `ParsedCsvResult` (line 49): Parsed upload; invalid files have no reusable upload ID.

#### `CsvImportService.name`

Source: [line 71](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/CsvImportService.java#L71).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** CSV.

**Steps:**

1. Identify the registered source.

#### `CsvImportService.parse`

Source: [line 93](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/CsvImportService.java#L93).

**Inputs:** `file`: multipart CSV; `intervalMinutes`: 1 or 5.

**Output:** metadata, series and row errors.

**Steps:**

1. Parse and validate one file without mutating the active run.

#### `CsvImportService.unnamed function at line 235 column 37`

Source: [line 235](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/CsvImportService.java#L235).

**Inputs:** `candle`: candle.

**Output:** The result of run `ts` is less than `opening` or run `ts` is greater than `closing`.

**Steps:**

1. Run `ts` is less than `opening` or run `ts` is greater than `closing`.

#### `CsvImportService.remove`

Source: [line 265](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/CsvImportService.java#L265).

**Inputs:** `id`: upload token.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Release an unused upload.

#### `CsvImportService.load`

Source: [line 285](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/CsvImportService.java#L285).

**Inputs:** `request`: upload reference.

**Output:** series.

**Steps:**

1. Resolve an upload; final grid checks are shared with Yahoo.

#### `CsvImportService.parseTimestamp`

Source: [line 309](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/CsvImportService.java#L309).

**Inputs:** `value`: CSV field.

**Output:** milliseconds since 1970.

**Steps:**

1. Parse IST local or starting position-aware timestamp.

#### `CsvImportService.metadata`

Source: [line 343](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/CsvImportService.java#L343).

**Inputs** include the upload filename and parsed candles.

**Output** is the instrument metadata used during setup.

1. Parse the filename and retain editable defaults for futures and options.
2. For cash, start at 10 paise. Reduce to 5 if a close is off the 10-paise grid. A close off the 5-paise grid requires 1 paise.
3. Pass this tick through setup to the simulation and order interfaces. Keep checkpoint validation enabled.

### `exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/InstrumentCatalogue.java`

[Open file](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/InstrumentCatalogue.java)

Named definitions:

- `InstrumentCatalogue` (line 13): Cached NSE CM metadata from Angel One's public instrument master. The catalogue does not imply that a historical-data provider supports every instrument. /

#### `InstrumentCatalogue.InstrumentCatalogue`

Source: [line 24](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/InstrumentCatalogue.java#L24).

**Inputs:** `mapper`: JSON reader shared with setup conversion to message data.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Set `this` → `mapper` to `mapper`.

#### `InstrumentCatalogue.unnamed function at line 32 column 55`

Source: [line 32](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/InstrumentCatalogue.java#L32).

**Inputs:** `entry`: entry.

**Output:** The result of run `equals` with `symbol` and run `equals` with `reference`.

**Steps:**

1. Run `equals` with `symbol` and run `equals` with `reference`.

#### `InstrumentCatalogue.search`

Source: [line 41](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/InstrumentCatalogue.java#L41).

**Inputs:** `query`: stock symbol, company name or index name.

**Output:** exact-symbol matches first, followed by alphabetical matches.

**Steps:**

1. Refresh at most every six hours and return bounded, ranked substring matches.

#### `InstrumentCatalogue.unnamed function at line 57 column 40`

Source: [line 57](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/InstrumentCatalogue.java#L57).

**Inputs:** `item`: item.

**Output:** The result of run `contains` with `normalized`.

**Steps:**

1. Run `contains` with `normalized`.

#### `InstrumentCatalogue.unnamed function at line 58 column 57`

Source: [line 58](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/InstrumentCatalogue.java#L58).

**Inputs:** `item`: item.

**Output:** The result of not run `equals` with `normalized`.

**Steps:**

1. Not run `equals` with `normalized`.

#### `InstrumentCatalogue.unnamed function at line 59 column 28`

Source: [line 59](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/InstrumentCatalogue.java#L59).

**Inputs:** `item`: item.

**Output:** The result of read read `symbol` from `item` as text.

**Steps:**

1. Read read `symbol` from `item` as text.

#### `InstrumentCatalogue.isReference`

Source: [line 67](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/InstrumentCatalogue.java#L67).

**Inputs:** `symbol`: simulator identity including venue/series when necessary; `reference`: requested historical provider ticker.

**Output:** whether the master supplied this exact nonempty mapping.

**Steps:**

1. Validate every provider mapping against the downloaded master.

#### `InstrumentCatalogue.unnamed function at line 68 column 69`

Source: [line 68](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/InstrumentCatalogue.java#L68).

**Inputs:** `item`: item.

**Output:** The result of run `equals` with `symbol` and run `equals` with `reference`.

**Steps:**

1. Run `equals` with `symbol` and run `equals` with `reference`.

#### `InstrumentCatalogue.parse`

Source: [line 76](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/InstrumentCatalogue.java#L76).

**Inputs:** `master`: raw provider array.

**Output:** unique simulator identities, download mappings and metadata.

**Steps:**

1. Select NSE cash listings whose raw symbols contain `EQ`, then normalize the simulator symbol and retain the download reference.

### `exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/PriceConversion.java`

[Open file](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/PriceConversion.java)

Named definitions:

- `PriceConversion` (line 6): Exact decimal boundary conversions; stochastic models never store monetary doubles.

#### `PriceConversion.paise`

Source: [line 14](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/PriceConversion.java#L14).

**Inputs:** `value`: decimal text.

**Output:** exact paise.

**Steps:**

1. Convert decimal rupees to integer paise (one hundredth of a rupee).

#### `PriceConversion.blend`

Source: [line 27](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/PriceConversion.java#L27).

**Inputs:** `from`: paise; `to`: paise; `fraction`: unit fraction; `tick`: tick paise.

**Output:** aligned paise.

**Steps:**

1. Interpolate using a decimal fraction and round to the tick.

#### `PriceConversion.percent`

Source: [line 43](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/PriceConversion.java#L43).

**Inputs:** `base`: paise; `percent`: signed percentage; `tick`: tick paise.

**Output:** aligned paise.

**Steps:**

1. Apply a percent change and align to the tick.

#### `PriceConversion.PriceConversion`

Source: [line 52](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/PriceConversion.java#L52).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Prevents instances of this shared utility; callers use its named operations directly.

### `exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/reporting/EventLogRecorder.java`

[Open file](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/reporting/EventLogRecorder.java)

Named definitions:

- `EventLogRecorder` (line 13): Independent control-side event log. Snapshots are unchangeable; missing records invalidate export completeness. /
- `Snapshot` (line 234): Consistent event lists captured under one monitor.

#### `EventLogRecorder.EventLogRecorder`

Source: [line 32](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/reporting/EventLogRecorder.java#L32).

**Inputs:** `objectMapper`: mapper.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Bind JSON metadata decoding.

#### `EventLogRecorder.accept`

Source: [line 41](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/reporting/EventLogRecorder.java#L41).

**Inputs:** `event`: unchangeable event.

**Output:** No separate value; the steps above describe any changes or messages.

**Steps:**

1. Append one reported event and update trader feedback.

#### `EventLogRecorder.depth`

Source: [line 81](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/reporting/EventLogRecorder.java#L81).

**Inputs:** `depth`: saved view.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Read latest depth.

#### `EventLogRecorder.checkpoint`

Source: [line 90](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/reporting/EventLogRecorder.java#L90).

**Inputs:** `time`: candle close timestamp.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Capture top ten at a candle boundary.

#### `EventLogRecorder.unnamed function at line 91 column 21`

Source: [line 91](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/reporting/EventLogRecorder.java#L91).

**Inputs:** `depth`: depth.

**Output:** The result of run `simTimeMs` equals `time`.

**Steps:**

1. Run `simTimeMs` equals `time`.

#### `EventLogRecorder.history`

Source: [line 103](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/reporting/EventLogRecorder.java#L103).

**Inputs:** `json`: history document.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Decode and append cold-path metadata.

#### `EventLogRecorder.notice`

Source: [line 118](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/reporting/EventLogRecorder.java#L118).

**Inputs:** `kind`: event label; `time`: simulated time; `detail`: description.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Record an operational reported event.

#### `EventLogRecorder.statistics`

Source: [line 129](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/reporting/EventLogRecorder.java#L129).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** actual trades, client submissions and anchor outcomes.

**Steps:**

1. Read constant-time run counters for the dashboard without copying the export log.

#### `EventLogRecorder.recentNotices`

Source: [line 146](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/reporting/EventLogRecorder.java#L146).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** latest 40 notices in chronological order.

**Steps:**

1. Read a bounded operational feed so polling cost does not grow with the run.

#### `EventLogRecorder.fail`

Source: [line 155](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/reporting/EventLogRecorder.java#L155).

**Inputs:** `message`: fault.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Mark stream completeness permanently lost.

#### `EventLogRecorder.failure`

Source: [line 164](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/reporting/EventLogRecorder.java#L164).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** null while complete.

**Steps:**

1. Read completeness failure.

#### `EventLogRecorder.isEngineReady`

Source: [line 173](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/reporting/EventLogRecorder.java#L173).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** true within three wall-clock seconds.

**Steps:**

1. Check recent engine heartbeat.

#### `EventLogRecorder.isAcknowledged`

Source: [line 183](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/reporting/EventLogRecorder.java#L183).

**Inputs:** `correlation`: command key.

**Output:** acknowledged.

**Steps:**

1. Check a processed control command.

#### `EventLogRecorder.lastPrice`

Source: [line 194](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/reporting/EventLogRecorder.java#L194).

**Inputs:** `instrument`: index; `fallback`: initial reference.

**Output:** paise.

**Steps:**

1. Read actual LTP.

#### `EventLogRecorder.depth`

Source: [line 204](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/reporting/EventLogRecorder.java#L204).

**Inputs:** `instrument`: index.

**Output:** saved view or null.

**Steps:**

1. Read latest depth.

#### `EventLogRecorder.leaves`

Source: [line 214](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/reporting/EventLogRecorder.java#L214).

**Inputs:** `id`: correlation.

**Output:** -1 pending acknowledgement, else remaining.

**Steps:**

1. Read remaining quantity for a submitted order.

#### `EventLogRecorder.snapshot`

Source: [line 224](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/reporting/EventLogRecorder.java#L224).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** unchangeable run log.

**Steps:**

1. Take an export saved view.

### `exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/reporting/ExcelExportService.java`

[Open file](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/reporting/ExcelExportService.java)

Named definitions:

- `ExcelExportService` (line 14): Builds streaming Excel snapshots off the simulation thread; sheets split before Excel's row limit. /
- `SheetWriter` (line 223): Maintains one logical table across Excel sheets with repeated headers.

#### `ExcelExportService.writeWorkbook`

Source: [line 24](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/reporting/ExcelExportService.java#L24).

**Inputs:** `output`: destination; `replay`: historical run; `log`: unchangeable events; `configuration`: setup saved view.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Render a stable log saved view, including actual candles and checkpoint deviations.

#### `ExcelExportService.unnamed function at line 104 column 21`

Source: [line 104](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/reporting/ExcelExportService.java#L104).

**Inputs:** `ignored`: ignored.

**Output:** The result of `new long[] { event.instrumentIdx(), open, event.lastPx(), event.lastPx(), event.lastPx(), event.lastPx(), 0, 0 }`.

**Steps:**

1. `new long[] { event.instrumentIdx(), open, event.lastPx(), event.lastPx(), event.lastPx(), event.lastPx(), 0, 0 }`.

#### `SheetWriter.SheetWriter`

Source: [line 237](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/reporting/ExcelExportService.java#L237).

**Inputs:** `workbook`: workbook supplied for this operation; `name`: name supplied for this operation; `headers`: headers supplied for this operation.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Create a named export table and write its heading row before any data rows.

#### `SheetWriter.next`

Source: [line 248](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/reporting/ExcelExportService.java#L248).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Start the next Excel sheet with repeated headers and a frozen heading row when the previous sheet is full.

#### `SheetWriter.row`

Source: [line 265](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/reporting/ExcelExportService.java#L265).

**Inputs:** `Object... values`: object... values.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Append an export row, split full sheets, preserve long identifiers as text and respect Excel cell limits.

### `exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/SimulationSetupService.java`

[Open file](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/SimulationSetupService.java)

Named definitions:

- `SimulationSetupService` (line 22): Resolves registered sources and validates a complete unchangeable run before publishing shared state. /
- `Selection` (line 52): One setup row: editable metadata plus a data source reference.
- `Request` (line 60): Setup message contents; null window returns a full-day preview, start requires a window.
- `AnchorSettings` (line 73): Per-run anchor timing; null request settings retain the shared YAML defaults.
- `Prepared` (line 91): Prepared data and per-instrument parameters; preview errors never start a partial run.

#### `SimulationSetupService.SimulationSetupService`

Source: [line 37](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/SimulationSetupService.java#L37).

**Inputs:** `sources`: discovered source components; `configDirectory`: YAML root; `objectMapper`: mapper.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Load external facts and reject duplicate source registrations.

#### `Selection.Selection`

Source: [line 54](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/SimulationSetupService.java#L54).

**Inputs:** `instrument`: instrument; `source`: source; `reference`: reference.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Preserve callers that use the run date as their source date.

#### `AnchorSettings.AnchorSettings`

Source: [line 78](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/SimulationSetupService.java#L78).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Bound timing and order slices before publishing the run.

#### `SimulationSetupService.prepare`

Source: [line 100](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/SimulationSetupService.java#L100).

**Inputs:** `request`: setup message contents.

**Output:** full-day or sliced series and validation errors.

**Steps:**

1. Validate every selected symbol and return all loading errors together.

#### `SimulationSetupService.preset`

Source: [line 222](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/SimulationSetupService.java#L222).

**Inputs:** `name`: preset.

**Output:** parameters.

**Steps:**

1. Read validated preset values.

#### `SimulationSetupService.presets`

Source: [line 237](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/SimulationSetupService.java#L237).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** configuration saved view.

**Steps:**

1. Expose editable presets and reported event timing.

#### `SimulationSetupService.search`

Source: [line 247](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/SimulationSetupService.java#L247).

**Inputs:** `query`: case-insensitive substring.

**Output:** matches.

**Steps:**

1. Search the cached NSE CM catalogue.

### `exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/trading/AnchorTrader.java`

[Open file](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/trading/AnchorTrader.java)

Named definitions:

- `AnchorTrader` (line 12): Feedback-driven anchor: sweep real shares available to trade, wait for reports, then print only inside a cleared spread. /
- `Pin` (line 17): A named set of fields or actions.

#### `AnchorTrader.priority`

Source: [line 29](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/trading/AnchorTrader.java#L29).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** priority.

**Steps:**

1. Highest trading priority.

#### `AnchorTrader.reset`

Source: [line 38](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/trading/AnchorTrader.java#L38).

**Inputs:** `context`: new run.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Clear prior checkpoint state.

#### `AnchorTrader.onTick`

Source: [line 49](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/trading/AnchorTrader.java#L49).

**Inputs:** `context`: run dependencies; `time`: milliseconds since 1970.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Advance glides using actual depth and execution feedback.

#### `AnchorTrader.finishWindow`

Source: [line 181](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/trading/AnchorTrader.java#L181).

**Inputs:** `context`: run dependencies; `time`: final milliseconds since 1970.

**Output:** all pins have completed.

**Steps:**

1. Retry the final pin against fresh feedback without advancing past the run window.

#### `AnchorTrader.finish`

Source: [line 193](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/trading/AnchorTrader.java#L193).

**Inputs:** `index`: instrument; `pin`: completed attempt.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Retire a checkpoint so the next tick cannot repeat it.

### `exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/trading/CommandPublisher.java`

[Open file](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/trading/CommandPublisher.java)

Named definitions:

- `CommandPublisher` (line 14): Scheduler-owned outbound queues. A full pipe raises an explicit run fault instead of dropping orders. /

#### `CommandPublisher.CommandPublisher`

Source: [line 26](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/trading/CommandPublisher.java#L26).

**Inputs:** `channel`: mappings.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Bind the three control-owned pipes.

#### `CommandPublisher.order`

Source: [line 45](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/trading/CommandPublisher.java#L45).

**Inputs:** `isAnchor`: priority pipe; `session`: negative system session; `instrument`: index; `side`: ASCII side; `tif`: ASCII TIF; `quantity`: units; `price`: paise; `time`: milliseconds since 1970.

**Output:** correlation key.

**Steps:**

1. Submit a privileged system order through the normal engine pipeline.

#### `CommandPublisher.cancel`

Source: [line 91](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/trading/CommandPublisher.java#L91).

**Inputs:** `isAnchor`: priority pipe; `session`: owner; `instrument`: index; `originalId`: original correlation; `time`: milliseconds since 1970.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Cancel a known system order.

#### `CommandPublisher.control`

Source: [line 129](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/trading/CommandPublisher.java#L129).

**Inputs:** `type`: command type; `instrument`: index or -1; `time`: epoch; `lower`: lower band; `upper`: upper band; `reference`: reference.

**Output:** correlation.

**Steps:**

1. Send an ordered exchange command.

#### `CommandPublisher.isDrained`

Source: [line 141](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/trading/CommandPublisher.java#L141).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** no queued orders.

**Steps:**

1. Check whether all prior system orders have been consumed.

#### `CommandPublisher.history`

Source: [line 150](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/trading/CommandPublisher.java#L150).

**Inputs:** `json`: event document, consumed as OrderHistoryCodec on the control pipe.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Relay cold-path control notifications through the sole engine shared reported event feed writer.

### `exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/trading/EventPath.java`

[Open file](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/trading/EventPath.java)

Named definitions:

- `EventPath` (line 6): Fifteen-minute override blending back into the moving replay path without a price cliff.

#### `EventPath.priceAt`

Source: [line 25](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/trading/EventPath.java#L25).

**Inputs:** `index`: instrument index; `time`: milliseconds since 1970.

**Output:** paise.

**Steps:**

1. Evaluate ramp, hold or smooth unwind.

#### `EventPath.endsAt`

Source: [line 49](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/trading/EventPath.java#L49).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** milliseconds since 1970.

**Steps:**

1. Return the override end.

#### `EventPath.phase`

Source: [line 59](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/trading/EventPath.java#L59).

**Inputs:** `time`: milliseconds since 1970.

**Output:** RAMP/HOLD/UNWIND.

**Steps:**

1. Describe current phase.

#### `EventPath.smooth`

Source: [line 70](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/trading/EventPath.java#L70).

**Inputs:** `fraction`: unit progress.

**Output:** smooth unit fraction.

**Steps:**

1. Ease with zero endpoint slope.

### `exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/trading/LiquidityProvider.java`

[Open file](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/trading/LiquidityProvider.java)

Named definitions:

- `LiquidityProvider` (line 9): Seeds and refreshes bounded passive ladders; previous quotes are canceled before replacements. /

#### `LiquidityProvider.priority`

Source: [line 19](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/trading/LiquidityProvider.java#L19).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** priority.

**Steps:**

1. Run after anchors.

#### `LiquidityProvider.reset`

Source: [line 28](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/trading/LiquidityProvider.java#L28).

**Inputs:** `context`: new run.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Clear prior quote identities.

#### `LiquidityProvider.onTick`

Source: [line 39](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/trading/LiquidityProvider.java#L39).

**Inputs:** `context`: dependencies; `time`: milliseconds since 1970.

**Output:** No separate value; the steps above describe any changes or messages.

**Steps:**

1. Keep each side populated around the path, refreshing at most once per simulated second.

#### `LiquidityProvider.unnamed function at line 46 column 57`

Source: [line 46](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/trading/LiquidityProvider.java#L46).

**Inputs:** `id`: id.

**Output:** The result of run `leaves` with `id` equals `0`.

**Steps:**

1. Run `leaves` with `id` equals `0`.

### `exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/trading/NoiseTrader.java`

[Open file](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/trading/NoiseTrader.java)

Named definitions:

- `NoiseTrader` (line 8): Seeded Poisson arrivals with mean-reverting shocks and bounded passive-order ownership.

#### `NoiseTrader.priority`

Source: [line 18](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/trading/NoiseTrader.java#L18).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** priority.

**Steps:**

1. Run after shares available to trade.

#### `NoiseTrader.reset`

Source: [line 27](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/trading/NoiseTrader.java#L27).

**Inputs:** `context`: new run.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Reset stochastic state.

#### `NoiseTrader.onTick`

Source: [line 38](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/trading/NoiseTrader.java#L38).

**Inputs:** `context`: run context; `time`: epoch.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Generate one tick's arrivals and cancellations.

#### `NoiseTrader.unnamed function at line 42 column 62`

Source: [line 42](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/trading/NoiseTrader.java#L42).

**Inputs:** `ignored`: ignored.

**Output:** The result of create `ArrayList<>`.

**Steps:**

1. Create `ArrayList<>`.

### `exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/trading/PathProvider.java`

[Open file](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/trading/PathProvider.java)

Named definitions:

- `PathProvider` (line 4): A read-only fair-value path; implementations never change engine prices.

#### `PathProvider.priceAt`

Source: [line 12](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/trading/PathProvider.java#L12).

**Inputs:** `instrument`: table index; `time`: milliseconds since 1970.

**Output:** tick-aligned paise.

**Steps:**

1. Evaluate the path.

### `exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/trading/ReplayPath.java`

[Open file](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/trading/ReplayPath.java)

Named definitions:

- `ReplayPath` (line 7): Interpolates previous close to each candle close at its closing timestamp.

#### `ReplayPath.ReplayPath`

Source: [line 15](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/trading/ReplayPath.java#L15).

**Inputs:** `replay`: prepared run.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Bind unchangeable replay data.

#### `ReplayPath.priceAt`

Source: [line 26](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/trading/ReplayPath.java#L26).

**Inputs:** `instrument`: index; `time`: milliseconds since 1970.

**Output:** paise.

**Steps:**

1. Interpolate and align to the instrument tick.

### `exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/trading/SimulationScheduler.java`

[Open file](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/trading/SimulationScheduler.java)

Named definitions:

- `SimulationScheduler` (line 30): Owns all control/anchor/ambient writes on one executor; HTTP threads submit serialized operations. /
- `ExportInput` (line 616): Export input saved view.

#### `SimulationScheduler.SimulationScheduler`

Source: [line 75](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/trading/SimulationScheduler.java#L75).

**Inputs:** `shmDirectory`: shared root; `exportDirectory`: output root; `isManualClock`: disable automatic stepping/traders; `systemTraders`: discovered strategy components; `objectMapper`: mapper; `setupService`: config facts.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Initialize communication between local services and attach an independent recorder before accepting setup.

#### `SimulationScheduler.invoke`

Source: [line 107](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/trading/SimulationScheduler.java#L107).

**Inputs:** `action`: operation.

**Output:** result.

**Steps:**

1. Serialize a short operation onto the sole pipe-writer thread.

#### `SimulationScheduler.start`

Source: [line 126](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/trading/SimulationScheduler.java#L126).

**Inputs:** `prepared`: validated run; `request`: original config.

**Output:** STARTING status.

**Steps:**

1. Publish a prepared run, then wait asynchronously for START acceptance reply.

#### `SimulationScheduler.unnamed function at line 129 column 9`

Source: [line 129](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/trading/SimulationScheduler.java#L129).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The value produced by the described operation.

**Steps:**

1. When `context` differs from no value: Stop with an error: create `IllegalStateException` with `A run already exists; restart all services for a new simulation`.
2. When run `windowStart` equals no value or not run `isEmpty`: Stop with an error: create `IllegalArgumentException` with `Choose a valid window and fix all instrument errors`.
3. When not run `isEngineReady`: Stop with an error: create `IllegalStateException` with `Engine is not ready; start the engine before starting a simulation`.
4. Prepare `marketHeartbeat` from run `getLongVolatile` with `64`.
5. When run `abs` with run `currentTimeMillis` minus `marketHeartbeat` is greater than `3000`: Stop with an error: create `IllegalStateException` with `Market-data service is not ready`.
6. Prepare `config` from run `presets`.
7. Prepare `lead` from read read `lead_s` from read `anchor` from `config` as a number times `1000`.
8. Prepare `tolerance` from read read `tolerance_s` from read `anchor` from `config` as a number times `1000`.
9. Prepare `slices` from read read `slices` from read `anchor` from `config` as a number.
10. When run `anchor` differs from no value: Set `lead` to run `round` with run `leadSeconds` times `1000`. Set `tolerance` to run `round` with run `toleranceSeconds` times `1000`. Set `slices` to run `slices`.
11. Prepare `pinMs` from read read `pin_interval_s` from read `events` from `config` as a number times `1000`.
12. When `lead` is at most `0` or `tolerance` is less than `0` or `slices` is less than `1` or `pinMs` is at most `0`: Stop with an error: create `IllegalArgumentException` with `Invalid anchor timing configuration`.
13. Set `this` → `request` to `request`.
14. Prepare `replay` from run `replay`.
15. Set `tradingRunId` to run `toString`.
16. Set `context` to create `TraderContext` with `replay`, run `parameters`, `commandPublisher`, `eventLogRecorder`, create `Random` with run `seed`, create `HashMap<>`, create `ReplayPath` with `replay`, run `min` with `lead`, run `intervalMs` divided by `3`, `tolerance`, `slices`, `pinMs`.
17. Repeat while `index` is less than run `size`: Prepare `series` from read `index` from run `instruments`. Prepare `instrument` from run `instrument`. Run `writeInstrument` with `index`, run `symbol`, run `ordinal`, run `tickSize`, run `lotSize`, run `initialReference`, run `percent` with run `initialReference`, -instrument.bandPercent(), run `tickSize`, run `percent` with run `initialReference`, run `bandPercent`, run `tickSize`, `1`. Run `contract` with `index`, run `underlying`, run `expiry`, run `strike`, -1 when run `putCall` equals no value; otherwise run `putCall`. Prepare `envelope` from run `forSeries` with `series`. Run `envelope` with `index`, run `lower`, run `upper`.
18. Run `publishCount` with run `size`.
19. Run `window` with run `start`, run `end`, run `intervalMs`.
20. Run `writeClock` with run `start`, yes, `0`.
21. Run `forEach` with the event function documented separately below.
22. Set `startCorrelation` to run `control` with `ControlCommandCodec` → `START`, -1, run `start`, `0`, `0`, `0`.
23. Set `isStarting` to yes.
24. Set `endRequestedNanos` to run `nanoTime`.
25. Run `notice` with `START_REQUESTED`, run `start`, `seed=` plus run `seed`.
26. Return run `statusInternal`.

#### `SimulationScheduler.unnamed function at line 197 column 33`

Source: [line 197](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/trading/SimulationScheduler.java#L197).

**Inputs:** `trader`: trader.

**Output:** The result of run `reset` with `context`.

**Steps:**

1. Run `reset` with `context`.

#### `SimulationScheduler.freeze`

Source: [line 213](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/trading/SimulationScheduler.java#L213).

**Inputs:** `shouldFreeze`: requested state.

**Output:** status.

**Steps:**

1. Freeze/resume with an ordered HALT/RESUME command.

#### `SimulationScheduler.unnamed function at line 215 column 9`

Source: [line 215](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/trading/SimulationScheduler.java#L215).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The value produced by the described operation.

**Steps:**

1. Run `requireRunning`.
2. Run `control` with `ControlCommandCodec` → `HALT` when `shouldFreeze`; otherwise `ControlCommandCodec` → `RESUME`, -1, run `simTimeMs`, `0`, `0`, `0`.
3. Run `freeze` with `shouldFreeze`.
4. Run `notice` with `FREEZE` when `shouldFreeze`; otherwise `UNFREEZE`, run `simTimeMs`, `User control`.
5. Return run `statusInternal`.

#### `SimulationScheduler.event`

Source: [line 238](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/trading/SimulationScheduler.java#L238).

**Inputs:** `symbol`: target; `kind`: event shape.

**Output:** status.

**Steps:**

1. Install a non-overlapping reported event path.

#### `SimulationScheduler.unnamed function at line 240 column 9`

Source: [line 240](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/trading/SimulationScheduler.java#L240).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The value produced by the described operation.

**Steps:**

1. Run `requireRunning`.
2. Prepare `index` from -1.
3. Repeat while `slot` is less than run `size`: When run `equals` with `symbol`: Set `index` to `slot`.
4. When `index` is less than `0`: Stop with an error: create `IllegalArgumentException` with `Unknown symbol`.
5. When run `containsKey` with `index`: Stop with an error: create `IllegalStateException` with `Event already active`.
6. Prepare `now` from run `simTimeMs`.
7. Prepare `instrument` from run `instrument`.
8. Prepare `eventConfig` from read `events` from run `presets`.
9. Prepare `duration` from read read `duration_s` from `eventConfig` as a number times `1000`.
10. When `duration` is at most `0` or `now` plus `duration` is greater than run `end`: Stop with an error: create `IllegalArgumentException` with `Event requires its full duration before run end`.
11. Prepare `isFast` from `kind` equals `MarketEventKind` → `RALLY` or `kind` equals `MarketEventKind` → `CRASH`.
12. Prepare `percent` from run `rallyPercent` when `isFast`; otherwise run `circuitPercent`.
13. When `kind` equals `MarketEventKind` → `CRASH` or `kind` equals `MarketEventKind` → `CIRCUIT_DOWN`: Set `percent` to -percent.
14. Prepare `base` from run `reference` with `index`, `now`.
15. Prepare `target` from run `percent` with `base`, `percent`, run `tickSize`.
16. Prepare `shape` from read `rally` when `isFast`; otherwise `circuit` from `eventConfig`.
17. Prepare `ramp` from read read `ramp_fraction` from `shape` as a number.
18. Prepare `hold` from read read `hold_end_fraction` from `shape` as a number.
19. When `ramp` is at most `0` or `hold` is at most `ramp` or `hold` is at least `1`: Stop with an error: create `IllegalArgumentException` with `Invalid event shape`.
20. Run `put` with `index`, create `EventPath` with run `replayPath`, `index`, `now`, `duration`, run `fairValue` with `index`, `now`, `target`, run `tickSize`, `ramp`, `hold`, `isFast`.
21. Run `control` with `ControlCommandCodec` → `WIDEN_BAND`, `index`, `now`, run `min` with `target`, run `percent` with `base`, -instrument.bandPercent(), run `tickSize`, run `max` with `target`, run `percent` with `base`, run `bandPercent`, run `tickSize`, `base`.
22. Run `notice` with run `name`, `now`, `symbol`.
23. Run `put` with `index`, `kind`.
24. Run `history` with run `serialize` with a collection containing `kind`, `market-event`, `t`, `event`, `sym`, `symbol`, `event`, run `name`, `starts_at`, `now`, `ends_at`, `now` plus `duration`, `ramp_fraction`, `ramp`, `hold_end_fraction`, `hold`.
25. Return run `statusInternal`.

#### `SimulationScheduler.onTick`

Source: [line 321](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/trading/SimulationScheduler.java#L321).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate value; the steps above describe any changes or messages.

**Steps:**

1. Poll feedback, advance order journey and produce one deterministic tick. Errors halt progress visibly.

#### `SimulationScheduler.unnamed function at line 354 column 35`

Source: [line 354](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/trading/SimulationScheduler.java#L354).

**Inputs:** `trader`: trader.

**Output:** The result of run `onTick` with `context`, run `start`.

**Steps:**

1. Run `onTick` with `context`, run `start`.

#### `SimulationScheduler.advance`

Source: [line 408](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/trading/SimulationScheduler.java#L408).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate value; the steps above describe any changes or messages.

**Steps:**

1. Execute one tick after prior commands have drained; this avoids publishing end-of-day ahead of final anchor orders.

#### `SimulationScheduler.step`

Source: [line 477](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/trading/SimulationScheduler.java#L477).

**Inputs:** `ticks`: number of 100ms steps.

**Output:** status.

**Steps:**

1. Step under test-mode without enabling system traders.

#### `SimulationScheduler.unnamed function at line 479 column 9`

Source: [line 479](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/trading/SimulationScheduler.java#L479).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The value produced by the described operation.

**Steps:**

1. When not `isManualClock`: Stop with an error: create `IllegalStateException` with `Manual clock requires test-mode`.
2. When `ticks` is less than `1` or `ticks` is greater than `10000`: Stop with an error: create `IllegalArgumentException` with `ticks must be 1..10000`.
3. Run `requireRunning`.
4. Repeat while `tick` is less than `ticks` and not `isEnding` and not `isDrainingFinalOrders`: Run `advance`.
5. Return run `statusInternal`.

#### `SimulationScheduler.requireRunning`

Source: [line 490](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/trading/SimulationScheduler.java#L490).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Validate order journey for user commands.

#### `SimulationScheduler.status`

Source: [line 504](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/trading/SimulationScheduler.java#L504).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** state and readiness.

**Steps:**

1. Return UI status on the owner thread.

#### `SimulationScheduler.runConfiguration`

Source: [line 513](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/trading/SimulationScheduler.java#L513).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** unchangeable active-run inputs, or an empty map before setup.

**Steps:**

1. Restore reviewed configuration and checkpoint targets after a browser reconnect.

#### `SimulationScheduler.unnamed function at line 515 column 9`

Source: [line 515](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/trading/SimulationScheduler.java#L515).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The result of a collection containing  when `context` equals no value; otherwise a collection containing `request`, `request`, `replay`, run `replay`.

**Steps:**

1. A collection containing  when `context` equals no value; otherwise a collection containing `request`, `request`, `replay`, run `replay`.

#### `SimulationScheduler.tradingContext`

Source: [line 521](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/trading/SimulationScheduler.java#L521).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** run identity, lifecycle, clock and unchangeable instrument metadata; no historical candles.

**Steps:**

1. Return active instruments and clock atomically on the run owner thread for trading clients.

#### `SimulationScheduler.unnamed function at line 522 column 19`

Source: [line 522](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/trading/SimulationScheduler.java#L522).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The result of a collection containing `runId`, `` when `context` equals no value; otherwise `tradingRunId`, `status`, run `statusInternal`, `instruments`, a collection containing  when `context` equals no value; otherwise run `toList`.

**Steps:**

1. A collection containing `runId`, `` when `context` equals no value; otherwise `tradingRunId`, `status`, run `statusInternal`, `instruments`, a collection containing  when `context` equals no value; otherwise run `toList`.

#### `SimulationScheduler.unnamed function at line 524 column 53`

Source: [line 524](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/trading/SimulationScheduler.java#L524).

**Inputs:** `series`: series.

**Output:** The result of run `instrument`.

**Steps:**

1. Run `instrument`.

#### `SimulationScheduler.reset`

Source: [line 532](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/trading/SimulationScheduler.java#L532).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** RESETTING until the engine clears state and acknowledges.

**Steps:**

1. Coordinate a new run without replacing mapped files underneath readers.

#### `SimulationScheduler.unnamed function at line 534 column 9`

Source: [line 534](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/trading/SimulationScheduler.java#L534).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The value produced by the described operation.

**Steps:**

1. When run `phaseCode` differs from `2` or `failure` differs from no value or `isResetting`: Stop with an error: create `IllegalStateException` with `Reset requires a healthy completed run`.
2. When `finalExport` equals no value and `exportFailure` equals no value: Stop with an error: create `IllegalStateException` with `Wait for final export before resetting`.
3. When not run `isEngineReady`: Stop with an error: create `IllegalStateException` with `Engine is not ready`.
4. Set `resetCorrelation` to run `control` with `ControlCommandCodec` → `RESET`, -1, run `simTimeMs`, `0`, `0`, `0`.
5. Set `isResetting` to yes.
6. Set `endRequestedNanos` to run `nanoTime`.
7. Return run `statusInternal`.

#### `SimulationScheduler.statusInternal`

Source: [line 555](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/trading/SimulationScheduler.java#L555).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** status message contents.

**Steps:**

1. Assemble a consistent status object.

#### `SimulationScheduler.unnamed function at line 582 column 15`

Source: [line 582](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/trading/SimulationScheduler.java#L582).

**Inputs:** `index`: index; `path`: path.

**Output:** The result of run `add` with a collection containing `symbol`, run `symbol`, `kind`, read `index` from `eventKindsByInstrument`, `phase`, run `phase` with run `simTimeMs`, `ends_at`, run `endsAt`, `target`, run `targetPrice`.

**Steps:**

1. Run `add` with a collection containing `symbol`, run `symbol`, `kind`, read `index` from `eventKindsByInstrument`, `phase`, run `phase` with run `simTimeMs`, `ends_at`, run `endsAt`, `target`, run `targetPrice`.

#### `SimulationScheduler.exportInput`

Source: [line 606](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/trading/SimulationScheduler.java#L606).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** unchangeable export data.

**Steps:**

1. Capture export inputs without holding the simulation thread during workbook IO.

#### `SimulationScheduler.unnamed function at line 608 column 9`

Source: [line 608](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/trading/SimulationScheduler.java#L608).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The result of create `ExportInput` with no value when `context` equals no value; otherwise run `replay`, run `snapshot`, `{}` when `request` equals no value; otherwise run `serialize` with `request`.

**Steps:**

1. Create `ExportInput` with no value when `context` equals no value; otherwise run `replay`, run `snapshot`, `{}` when `request` equals no value; otherwise run `serialize` with `request`.

#### `SimulationScheduler.serialize`

Source: [line 625](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/trading/SimulationScheduler.java#L625).

**Inputs:** `value`: configuration.

**Output:** JSON.

**Steps:**

1. Serialize reviewed setup.

#### `SimulationScheduler.scheduleFinalExport`

Source: [line 634](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/trading/SimulationScheduler.java#L634).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate value; the steps above describe any changes or messages.

**Steps:**

1. Generate the automatic final workbook only after engine finalization acceptance reply.

#### `SimulationScheduler.unnamed function at line 639 column 9`

Source: [line 639](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/trading/SimulationScheduler.java#L639).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Run `createDirectories` with `exportDirectory`.
2. Save automatic reports as `replay-exchange-report-{uuid}.xlsx`.
3. Run `writeWorkbook` with `output`, run `replay`, run `log`, run `configuration`.
4. Set `finalExport` to run `toString`.
5. If this work fails: Set `exportFailure` to run `getMessage`.

#### `SimulationScheduler.close`

Source: [line 659](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/trading/SimulationScheduler.java#L659).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Stop workers before unmapping files.

### `exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/trading/SystemTrader.java`

[Open file](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/trading/SystemTrader.java)

Named definitions:

- `SystemTrader` (line 7): Spring-discovered strategy component. All callbacks execute on the single simulation writer thread. /

#### `SystemTrader.priority`

Source: [line 13](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/trading/SystemTrader.java#L13).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** smaller runs first.

**Steps:**

1. Establish deterministic ordering.

#### `SystemTrader.reset`

Source: [line 20](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/trading/SystemTrader.java#L20).

**Inputs:** `context`: unchangeable run and live read-side feedback.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Reset component state at start.

#### `SystemTrader.onTick`

Source: [line 28](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/trading/SystemTrader.java#L28).

**Inputs:** `context`: run context; `time`: simulated milliseconds since 1970.

**Output:** No separate returned value; any changes are listed in the steps.

**Steps:**

1. Produce commands through the shared publisher.

#### `SystemTrader.finishWindow`

Source: [line 37](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/trading/SystemTrader.java#L37).

**Inputs:** `context`: run dependencies; `time`: final simulated timestamp.

**Output:** true once this trader has no remaining finalization work.

**Steps:**

1. Complete final-checkpoint work while the clock is held at the window end.

### `exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/trading/TraderContext.java`

[Open file](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/trading/TraderContext.java)

Named definitions:

- `TraderContext` (line 10): Run-local dependencies supplied to every trader, keeping trader implementations composable.

#### `TraderContext.fairValue`

Source: [line 29](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/trading/TraderContext.java#L29).

**Inputs:** `instrument`: index; `time`: epoch.

**Output:** paise.

**Steps:**

1. Evaluate the current reported event/replay path.

#### `TraderContext.quantity`

Source: [line 41](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/trading/TraderContext.java#L41).

**Inputs:** `index`: instrument.

**Output:** units.

**Steps:**

1. Sample a bounded log-normal number of whole lots.

### `exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/TradingHolidayCalendar.java`

[Open file](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/TradingHolidayCalendar.java)

Named definitions:

- `TradingHolidayCalendar` (line 13): Bounded server-side NSE calendar access avoids browser CORS and shares a successful cache.

#### `TradingHolidayCalendar.dates`

Source: [line 21](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/TradingHolidayCalendar.java#L21).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** sorted ISO cash-market holiday dates.

**Steps:**

1. Read CM dates only; a failed fetch is surfaced rather than claiming holidays are available.

### `exchange/system-control/src/main/java/com/replayexchange/systemcontrol/SystemControlApplication.java`

[Open file](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/SystemControlApplication.java)

Named definitions:

- `SystemControlApplication` (line 7): Starts the setup/control service; no matching or FIX acceptor is embedded.

#### `SystemControlApplication.main`

Source: [line 14](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/SystemControlApplication.java#L14).

**Inputs:** `args`: Spring configuration overrides.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Boot the service.

### `exchange/system-control/src/main/resources/application-test-mode.yml`

[Open file](../exchange/system-control/src/main/resources/application-test-mode.yml)

Settings or presentation for application-test-mode.

No handwritten classes or functions.

### `exchange/system-control/src/main/resources/application.yml`

[Open file](../exchange/system-control/src/main/resources/application.yml)

Settings or presentation for application.

No handwritten classes or functions.

### `exchange/system-control/src/test/java/com/replayexchange/systemcontrol/ControlContractTest.java`

[Open file](../exchange/system-control/src/test/java/com/replayexchange/systemcontrol/ControlContractTest.java)

Named definitions:

- `ControlContractTest` (line 23): A named set of fields or actions.

#### `ControlContractTest.csv`

Source: [line 34](../exchange/system-control/src/test/java/com/replayexchange/systemcontrol/ControlContractTest.java#L34).

**Inputs:** `name`: name supplied for this operation; `body`: body supplied for this operation.

**Output:** MockMultipartFile.

**Steps:**

1. Verifies that csv. A disagreement fails the automated check.

#### `ControlContractTest.csvReportsRowErrorsAndParsesContracts`

Source: [line 43](../exchange/system-control/src/test/java/com/replayexchange/systemcontrol/ControlContractTest.java#L43).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Verifies that csv reports row errors and parses contracts. A disagreement fails the automated check.

#### `ControlContractTest.csvRejectsMissingTimestampBeforeRegistration`

Source: [line 64](../exchange/system-control/src/test/java/com/replayexchange/systemcontrol/ControlContractTest.java#L64).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Verifies that slice detects missing data and preserves reference. A disagreement fails the automated check.

#### `ControlContractTest.unnamed function at line 76 column 50`

Source: [line 76](../exchange/system-control/src/test/java/com/replayexchange/systemcontrol/ControlContractTest.java#L76).

**Inputs:** `message`: message.

**Output:** The result of run `contains` with `09:20`.

**Steps:**

1. Run `contains` with `09:20`.

#### `ControlContractTest.clockFreezesAndClampsAtEnd`

Source: [line 80](../exchange/system-control/src/test/java/com/replayexchange/systemcontrol/ControlContractTest.java#L80).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Verifies that clock freezes and clamps at end. A disagreement fails the automated check.

#### `ControlContractTest.eventUnwindJoinsMovingReplay`

Source: [line 96](../exchange/system-control/src/test/java/com/replayexchange/systemcontrol/ControlContractTest.java#L96).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Verifies that reported event unwind joins moving replay. A disagreement fails the automated check.

#### `ControlContractTest.replay`

Source: [line 98](../exchange/system-control/src/test/java/com/replayexchange/systemcontrol/ControlContractTest.java#L98).

**Inputs:** `index`: index; `time`: time.

**Output:** The result of `10000` plus `time` divided by `1000`.

**Steps:**

1. `10000` plus `time` divided by `1000`.

#### `ControlContractTest.workbookContainsReadableSheetsAndExplicitCompleteness`

Source: [line 108](../exchange/system-control/src/test/java/com/replayexchange/systemcontrol/ControlContractTest.java#L108).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Verifies that workbook contains readable sheets and explicit completeness. A disagreement fails the automated check.

### `exchange/system-control/src/test/java/com/replayexchange/systemcontrol/IndependentSourceDatesTest.java`

[Open file](../exchange/system-control/src/test/java/com/replayexchange/systemcontrol/IndependentSourceDatesTest.java)

Named definitions:

- `IndependentSourceDatesTest` (line 14): Regression coverage for independently dated, complete source sessions.

#### `IndependentSourceDatesTest.upload`

Source: [line 18](../exchange/system-control/src/test/java/com/replayexchange/systemcontrol/IndependentSourceDatesTest.java#L18).

**Inputs:** `symbol`: symbol; `day`: day; `interval`: interval; `omitted`: omitted; `closing`: closing.

**Output:** CsvImportService.ParsedCsvResult.

**Steps:**

1. Build opening-stamped candles with an optional omitted row and closing observation.

#### `IndependentSourceDatesTest.differentDatesAlignToOneClockAndPreservePrices`

Source: [line 28](../exchange/system-control/src/test/java/com/replayexchange/systemcontrol/IndependentSourceDatesTest.java#L28).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Arrange the example for different dates align to one clock and preserve prices.
2. Run the named operation and compare its actual values with the expected values. A disagreement fails this check.

#### `IndependentSourceDatesTest.missingInteriorAndBoundaryCandlesFailForBothIntervals`

Source: [line 50](../exchange/system-control/src/test/java/com/replayexchange/systemcontrol/IndependentSourceDatesTest.java#L50).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Arrange the example for missing interior and boundary candles fail for both intervals.
2. Run the named operation and compare its actual values with the expected values. A disagreement fails this check.

#### `IndependentSourceDatesTest.unnamed function at line 54 column 52`

Source: [line 54](../exchange/system-control/src/test/java/com/replayexchange/systemcontrol/IndependentSourceDatesTest.java#L54).

**Inputs:** `message`: message.

**Output:** The result of run `startsWith` with `Missing candle`.

**Steps:**

1. Run `startsWith` with `Missing candle`.

#### `IndependentSourceDatesTest.completeMinuteSessionIsAcceptedWithoutPostCloseBar`

Source: [line 58](../exchange/system-control/src/test/java/com/replayexchange/systemcontrol/IndependentSourceDatesTest.java#L58).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Arrange the example for complete minute session is accepted without post close bar.
2. Run the named operation and compare its actual values with the expected values. A disagreement fails this check.

### `exchange/system-control/src/test/java/com/replayexchange/systemcontrol/InstrumentCatalogueTest.java`

[Open file](../exchange/system-control/src/test/java/com/replayexchange/systemcontrol/InstrumentCatalogueTest.java)

Named definitions:

- `checksRawNseSymbolBeforeNormalization` verifies NSE membership, the literal EQ substring, normalized symbols and provider references.
- `equalSymbolAndReferenceStillRequireMembership` rejects unknown pairs even when the supplied symbol and reference match each other.

### `exchange/system-control/src/test/java/com/replayexchange/systemcontrol/UiReadModelTest.java`

[Open file](../exchange/system-control/src/test/java/com/replayexchange/systemcontrol/UiReadModelTest.java)

Named definitions:

- `UiReadModelTest` (line 11): A named set of fields or actions.

#### `UiReadModelTest.anchorJsonUsesStableWireNamesAndRejectsUnboundedValues`

Source: [line 16](../exchange/system-control/src/test/java/com/replayexchange/systemcontrol/UiReadModelTest.java#L16).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Verifies that anchor json uses stable wire names and rejects unbounded values. A disagreement fails the automated check.

#### `UiReadModelTest.unnamed function at line 24 column 50`

Source: [line 24](../exchange/system-control/src/test/java/com/replayexchange/systemcontrol/UiReadModelTest.java#L24).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The result of create `AnchorSettings` with `Double` → `NaN`, `2`, `4`.

**Steps:**

1. Create `AnchorSettings` with `Double` → `NaN`, `2`, `4`.

#### `UiReadModelTest.unnamed function at line 25 column 50`

Source: [line 25](../exchange/system-control/src/test/java/com/replayexchange/systemcontrol/UiReadModelTest.java#L25).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The result of create `AnchorSettings` with `12`, `31`, `4`.

**Steps:**

1. Create `AnchorSettings` with `12`, `31`, `4`.

#### `UiReadModelTest.unnamed function at line 26 column 50`

Source: [line 26](../exchange/system-control/src/test/java/com/replayexchange/systemcontrol/UiReadModelTest.java#L26).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The result of create `AnchorSettings` with `12`, `2`, `0`.

**Steps:**

1. Create `AnchorSettings` with `12`, `2`, `0`.

#### `UiReadModelTest.dashboardCountsMatchesOnceAndResetClearsItsHistory`

Source: [line 33](../exchange/system-control/src/test/java/com/replayexchange/systemcontrol/UiReadModelTest.java#L33).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Verifies that dashboard counts matches once and reset clears its history. A disagreement fails the automated check.

#### `UiReadModelTest.unnamed function at line 49 column 65`

Source: [line 49](../exchange/system-control/src/test/java/com/replayexchange/systemcontrol/UiReadModelTest.java#L49).

**Inputs:** `count`: count.

**Output:** The result of `count` equals `0`.

**Steps:**

1. `count` equals `0`.

#### `UiReadModelTest.event`

Source: [line 62](../exchange/system-control/src/test/java/com/replayexchange/systemcontrol/UiReadModelTest.java#L62).

**Inputs:** `family`: family supplied for this operation; `session`: session supplied for this operation; `execution`: execution supplied for this operation; `trade`: trade supplied for this operation.

**Output:** ExecutionEvent.

**Steps:**

1. Verifies that reported event. A disagreement fails the automated check.

### `exchange/system-control/src/test/java/com/replayexchange/systemcontrol/YahooHistoryClientTest.java`

[Open file](../exchange/system-control/src/test/java/com/replayexchange/systemcontrol/YahooHistoryClientTest.java)

Named definitions:

- `YahooHistoryClientTest` (line 15): Check the real HTTP error boundary without contacting Yahoo.

#### `YahooHistoryClientTest.translatesProviderProblemsWithoutRawPayloads`

Source: [line 17](../exchange/system-control/src/test/java/com/replayexchange/systemcontrol/YahooHistoryClientTest.java#L17).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Provider detail is readable; malformed proxy responses never leak HTML into setup.

#### `YahooHistoryClientTest.unnamed function at line 27 column 11`

Source: [line 27](../exchange/system-control/src/test/java/com/replayexchange/systemcontrol/YahooHistoryClientTest.java#L27).

**Inputs:** `exchange`: exchange.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Prepare `bytes` from run `getBytes` with `StandardCharsets` → `UTF_8`.
2. Run `sendResponseHeaders` with `502`, `bytes` → `length`.
3. Run `write` with `bytes`.

#### `YahooHistoryClientTest.unnamed function at line 42 column 17`

Source: [line 42](../exchange/system-control/src/test/java/com/replayexchange/systemcontrol/YahooHistoryClientTest.java#L42).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The result of run `load` with create `SourceRequest` with `TCS`, a collection containing `2026`, `12`, `4`, `5`.

**Steps:**

1. Run `load` with create `SourceRequest` with `TCS`, a collection containing `2026`, `12`, `4`, `5`.

### `exchange/yahoo-client/fetcher.py`

[Open file](../exchange/yahoo-client/fetcher.py)

#### `price_text`

Source: [line 21](../exchange/yahoo-client/fetcher.py#L21).

**Inputs:** `value`: value.

**Output:** The price text text.

**Steps:**

1. Normalize a provider number to decimal paise (one hundredth of a rupee) without binary rounding leakage.
2. Parse its textual representation.
3. Round to a paise (one hundredth of a rupee).

#### `fetch_intraday`

Source: [line 43](../exchange/yahoo-client/fetcher.py#L43).

**Inputs:** `symbol`: symbol; `day`: day; `interval`: interval.

**Output:** Named values describing fetch intraday.

**Steps:**

1. Fetch one completed NSE cash day and its previous trading close.
2. Validate symbol, interval and retention.
3. Fetch raw intraday and daily candles.
4. Normalize IST timestamps and decimal prices.

#### `_fetch_completed_day`

Source: [line 79](../exchange/yahoo-client/fetcher.py#L79).

**Inputs:** `symbol`: symbol; `day`: day; `interval`: interval.

**Output:** Named values describing fetch completed day.

**Steps:**

1. Download and cache a successful completed-day response.
2. Retrieve candles and the previous close.
3. Validate and normalize prices and timestamps before caching.

### `exchange/yahoo-client/main.py`

[Open file](../exchange/yahoo-client/main.py)

#### `health`

Source: [line 11](../exchange/yahoo-client/main.py#L11).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** Named values describing health.

**Steps:**

1. Report local process readiness, without claiming Yahoo connectivity.
2. Read the interpreter version.
3. Return readiness metadata.

#### `fetch`

Source: [line 30](../exchange/yahoo-client/main.py#L30).

**Inputs:** `symbol`: symbol; `day`: day; `interval`: interval.

**Output:** Named values describing fetch.

**Steps:**

1. Validate and fetch candles in a worker thread so health stays responsive.
2. Delegate to the adapter.
3. Map request and upstream failures.

### `exchange/yahoo-client/README.md`

[Open file](../exchange/yahoo-client/README.md)

Business purpose, scope, connections and usage.

No handwritten classes or functions.

### `exchange/yahoo-client/requirements.txt`

[Open file](../exchange/yahoo-client/requirements.txt)

Settings or presentation for requirements.

No handwritten classes or functions.

### `exchange/yahoo-client/test_fetcher.py`

[Open file](../exchange/yahoo-client/test_fetcher.py)

Named definitions:

- `FetchContractTest` (line 13): A named group of related actions.

#### `setUp`

Source: [line 14](../exchange/yahoo-client/test_fetcher.py#L14).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The described value or collection; errors stop the operation instead.

**Steps:**

1. Isolate successful-response cache entries between provider scenarios.

#### `test_only_nse_cm_tickers_reach_provider`

Source: [line 18](../exchange/yahoo-client/test_fetcher.py#L18).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The described value or collection; errors stop the operation instead.

**Steps:**

1. Reject BSE and index symbols before making a provider request.

#### `test_rate_limit_is_readable_and_not_cached`

Source: [line 25](../exchange/yahoo-client/test_fetcher.py#L25).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The described value or collection; errors stop the operation instead.

**Steps:**

1. A rejected download must be retried, never reused as successful data.

#### `test_retention_rejects_today_and_expired_days`

Source: [line 35](../exchange/yahoo-client/test_fetcher.py#L35).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The described value or collection; errors stop the operation instead.

**Steps:**

1. Only completed days within the provider retention window are accepted.

#### `test_normalized_prices_previous_close_and_timezone`

Source: [line 42](../exchange/yahoo-client/test_fetcher.py#L42).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The described value or collection; errors stop the operation instead.

**Steps:**

1. Arrange the example for normalized prices previous close and timezone.
2. Run the named operation and compare its actual values with the expected values. A disagreement fails this check.

#### `test_invalid_interval_and_symbol`

Source: [line 64](../exchange/yahoo-client/test_fetcher.py#L64).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The described value or collection; errors stop the operation instead.

**Steps:**

1. Arrange the example for invalid interval and symbol.
2. Run the named operation and compare its actual values with the expected values. A disagreement fails this check.

#### `test_health_and_upstream_error`

Source: [line 69](../exchange/yahoo-client/test_fetcher.py#L69).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The described value or collection; errors stop the operation instead.

**Steps:**

1. Arrange the example for health and upstream error.
2. Run the named operation and compare its actual values with the expected values. A disagreement fails this check.

### `pom.xml`

[Open file](../pom.xml)

Settings or presentation for pom.

No handwritten classes or functions.

### `README.md`

[Open file](../README.md)

Business purpose, scope, connections and usage.

No handwritten classes or functions.

### `scripts/cleanup.bat`

[Open file](../scripts/cleanup.bat)

Runs `workspace.py cleanup`, waits for a key on success or failure and returns the original exit code.

No handwritten classes or functions.

### `scripts/README.md`

[Open file](../scripts/README.md)

Business purpose, scope, connections and usage.

No handwritten classes or functions.

### `scripts/start.bat`

[Open file](../scripts/start.bat)

Runs `workspace.py start`, waits for a key on success or failure and returns the original exit code.

No handwritten classes or functions.

### `scripts/stop.bat`

[Open file](../scripts/stop.bat)

Runs `workspace.py stop`, waits for a key on success or failure and returns the original exit code.

No handwritten classes or functions.

### `scripts/test_workspace.py`

[Open file](../scripts/test_workspace.py)

Named definitions:

- `WorkspaceSafetyTest` (line 8): A named group of related actions.

#### `test_startup_opens_four_dashboards_once`

Source: [line 9](../scripts/test_workspace.py#L9).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The described value or collection; errors stop the operation instead.

**Steps:**

1. Check the example named test startup opens four dashboards once.

#### `test_process_selection_keeps_other_repositories_and_runtimes`

Source: [line 14](../scripts/test_workspace.py#L14).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The value produced by the described operation.

**Steps:**

1. Arrange the example for process selection keeps other repositories and runtimes.
2. Run the named operation and compare its actual values with the expected values. A disagreement fails this check.

#### `test_cleanup_refuses_root_and_outside_and_removes_only_generated_target`

Source: [line 25](../scripts/test_workspace.py#L25).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The described value or collection; errors stop the operation instead.

**Steps:**

1. Arrange the example for cleanup refuses root and outside and removes only generated target.
2. Run the named operation and compare its actual values with the expected values. A disagreement fails this check.

#### `test_default_cleanup_preserves_reports_and_configuration`

Source: [line 39](../scripts/test_workspace.py#L39).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The described value or collection; errors stop the operation instead.

**Steps:**

1. Arrange the example for default cleanup preserves reports and configuration.
2. Run the named operation and compare its actual values with the expected values. A disagreement fails this check.

#### `process`

Source: [line 16](../scripts/test_workspace.py#L16).

**Inputs:** `command`: command; `name`: name.

**Output:** The value produced by the described operation.

**Steps:**

1. Check the example named process.

#### `unnamed function at line 48 column 247`

Source: [line 48](../scripts/test_workspace.py#L48).

**Inputs:** `path`: path.

**Output:** The described value or collection; errors stop the operation instead.

**Steps:**

1. Return the selected value or yes/no check described by `original_remove(path, root)`.

### `scripts/workspace.py`

[Open file](../scripts/workspace.py)

Start prints each service, PID, port and readiness result. The dashboard URLs follow the summary. Stop checks process identity before termination and verifies the result with a fresh inventory. Cleanup reports paths, file counts and byte totals. Run Python directly to skip the interactive BAT pause.

#### `process_inventory`

Source: [line 24](../scripts/workspace.py#L24).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The requested collection of process inventory values.

**Steps:**

1. Read Windows process identity and command lines; this query does not change processes.

#### `is_workspace_service`

Source: [line 45](../scripts/workspace.py#L45).

**Inputs:** `process`: process; `root`: root.

**Output:** A yes/no answer to is workspace service.

**Steps:**

1. Identify only Java, Python and Node service commands rooted in this checkout.

#### `stop`

Source: [line 76](../scripts/workspace.py#L76).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate value; the steps above describe any changes or messages.

**Steps:**

1. Stop all services belonging to this checkout, including services from the old launcher.
2. Resolve command lines to the repository rather than killing by executable name or port.
3. Recheck process creation identity immediately before terminating each process tree.
4. Verify no matching service survives and remove the obsolete launcher ledger.

#### `remove_generated`

Source: [line 104](../scripts/workspace.py#L104).

**Inputs:** `path`: path; `root`: root.

**Output:** No separate value; the steps above describe any changes or messages.

**Steps:**

1. Delete an explicitly selected generated path only after verifying checkout containment. Symlinks and junctions are refused so cleanup cannot traverse into another directory.

#### `cleanup`

Source: [line 133](../scripts/workspace.py#L133).

**Inputs:** `include_reports`: include reports.

**Output:** No separate value; the steps above describe any changes or messages.

**Steps:**

1. Reset generated run state after stopping services; preserve source, settings and dependencies.

#### `run_build`

Source: [line 156](../scripts/workspace.py#L156).

**Inputs:** `command`: command; `directory`: directory.

**Output:** No separate value; the steps above describe any changes or messages.

**Steps:**

1. Run a build/install command in its owning package and propagate a failed exit status.

#### `wait_ready`

Source: [line 162](../scripts/workspace.py#L162).

**Inputs:** `url`: url; `processes`: processes; `predicate`: predicate.

**Output:** No separate value; the steps above describe any changes or messages.

**Steps:**

1. Wait up to 90 seconds for an web request readiness condition, failing early on process exit.

#### `start`

Source: [line 179](../scripts/workspace.py#L179).

**Inputs:** `no_build`: no build; `no_browser`: no browser; `run_seconds`: run seconds.

**Output:** No separate value; the steps above describe any changes or messages.

**Steps:**

1. Build and start loopback-only services with isolated shared memory and persistent logs. Each child has a hidden console. The launcher returns after readiness; stop.bat owns shutdown. Any failed startup stops only the children created by this invocation.

#### `open_dashboards`

Source: [line 257](../scripts/workspace.py#L257).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate answer; four browser pages are opened.

**Steps:**

1. Open Market at /.
2. Open FIX at /fix.
3. Open Algo at /algo, then Trace at /trace.

#### `main`

Source: [line 263](../scripts/workspace.py#L263).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The calculated or stored main number.

**Steps:**

1. Route batch entry points and print concise actionable errors with nonzero exit status.

#### `launch`

Source: [line 209](../scripts/workspace.py#L209).

**Inputs:** `name`: name; `command`: command; `directory`: directory.

**Output:** No separate value; the steps above describe any changes or messages.

**Steps:**

1. Launch one owned child and atomically publish the current process ledger.

#### `unnamed function at line 231 column 71`

Source: [line 231](../scripts/workspace.py#L231).

**Inputs:** `data`: data.

**Output:** The described value or collection; errors stop the operation instead.

**Steps:**

1. Return the selected value or yes/no check described by `data.get('engineReady')`.

### `trading/order-sdk/pom.xml`

[Open file](../trading/order-sdk/pom.xml)

Settings or presentation for pom.

No handwritten classes or functions.

### `trading/order-sdk/README.md`

[Open file](../trading/order-sdk/README.md)

Business purpose, scope, connections and usage.

No handwritten classes or functions.

### `trading/order-sdk/src/main/java/com/replayexchange/sdk/client/FixClient.java`

[Open file](../trading/order-sdk/src/main/java/com/replayexchange/sdk/client/FixClient.java)

Named definitions:

- `FixClient` (line 12): QuickFIX/J owns logon, heartbeat, sequence recovery, framing and checksum; this adapter owns order correlation. /

#### `FixClient.reportObserver`

Source: [line 17](../trading/order-sdk/src/main/java/com/replayexchange/sdk/client/FixClient.java#L17).

**Inputs:** `session`: session; `tags`: tags.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Take no action for this event; this is the default behavior.

#### `FixClient.observeReports`

Source: [line 24](../trading/order-sdk/src/main/java/com/replayexchange/sdk/client/FixClient.java#L24).

**Inputs:** `observer`: observer supplied for this operation.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Subscribe to untouched application reports, including later fills after a resting checkpoint.

#### `FixClient.connections`

Source: [line 33](../trading/order-sdk/src/main/java/com/replayexchange/sdk/client/FixClient.java#L33).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** actual logged-on state for each configured FIX session.

**Steps:**

1. Actual authenticated connection state, keyed by the configured readable session name.

#### `FixClient.unnamed function at line 36 column 9`

Source: [line 36](../trading/order-sdk/src/main/java/com/replayexchange/sdk/client/FixClient.java#L36).

**Inputs:** `name`: name; `id`: id.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Prepare `session` from run `lookupSession` with `id`.
2. Run `put` with `name`, `session` differs from no value and run `isLoggedOn`.

#### `FixClient.FixClient`

Source: [line 50](../trading/order-sdk/src/main/java/com/replayexchange/sdk/client/FixClient.java#L50).

**Inputs:** `settings`: QuickFIX/J settings including local endpoint and persistent FileStorePath; `sessionsByName`: alias-to-session map used by OrderRequest.session.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Build an initiator from explicit session settings and readable aliases.

#### `FixClient.start`

Source: [line 74](../trading/order-sdk/src/main/java/com/replayexchange/sdk/client/FixClient.java#L74).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Start reconnecting asynchronously; submission remains blocked until the actual session is logged on.

#### `FixClient.runner`

Source: [line 83](../trading/order-sdk/src/main/java/com/replayexchange/sdk/client/FixClient.java#L83).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** the order submission and report-evaluation coordinator.

**Steps:**

1. Shared order submission/evaluation port for scenarios and algorithms.

#### `FixClient.send`

Source: [line 93](../trading/order-sdk/src/main/java/com/replayexchange/sdk/client/FixClient.java#L93).

**Inputs:** `request`: request supplied for this operation.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Require an authenticated FIX session and send application fields without overriding session-owned headers.

#### `FixClient.unnamed function at line 104 column 13`

Source: [line 104](../trading/order-sdk/src/main/java/com/replayexchange/sdk/client/FixClient.java#L104).

**Inputs:** `tag`: tag; `value`: value.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. When `tag` differs from `35`: Update string to `tag`, `value`.

#### `FixClient.fromApp`

Source: [line 117](../trading/order-sdk/src/main/java/com/replayexchange/sdk/client/FixClient.java#L117).

**Inputs:** `message`: message supplied for this operation; `sessionId`: session id supplied for this operation.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Route actual incoming application numbered message fields; no reconstructed or expected fields are substituted.

#### `FixClient.unnamed function at line 124 column 27`

Source: [line 124](../trading/order-sdk/src/main/java/com/replayexchange/sdk/client/FixClient.java#L124).

**Inputs:** `field`: field.

**Output:** The result of run `put` with run `getTag`, run `toString`.

**Steps:**

1. Run `put` with run `getTag`, run `toString`.

#### `FixClient.fromAdmin`

Source: [line 139](../trading/order-sdk/src/main/java/com/replayexchange/sdk/client/FixClient.java#L139).

**Inputs:** `message`: message supplied for this operation; `sessionId`: session id supplied for this operation.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Session Reject lacks client order ID; fail pending checks instead of guessing which order succeeded.

#### `FixClient.onLogout`

Source: [line 152](../trading/order-sdk/src/main/java/com/replayexchange/sdk/client/FixClient.java#L152).

**Inputs:** `sessionId`: session id supplied for this operation.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Transport loss immediately invalidates pending response waits.

#### `FixClient.alias`

Source: [line 163](../trading/order-sdk/src/main/java/com/replayexchange/sdk/client/FixClient.java#L163).

**Inputs:** `sessionId`: session id supplied for this operation.

**Output:** The alias text.

**Steps:**

1. Resolve only configured identities; an unknown session cannot impersonate another alias.

#### `FixClient.unnamed function at line 165 column 17`

Source: [line 165](../trading/order-sdk/src/main/java/com/replayexchange/sdk/client/FixClient.java#L165).

**Inputs:** `entry`: entry.

**Output:** The result of run `equals` with `sessionId`.

**Steps:**

1. Run `equals` with `sessionId`.

#### `FixClient.close`

Source: [line 172](../trading/order-sdk/src/main/java/com/replayexchange/sdk/client/FixClient.java#L172).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Logout/stop the client and release every pending evaluation.

### `trading/order-sdk/src/main/java/com/replayexchange/sdk/client/OrderCommandEncoder.java`

[Open file](../trading/order-sdk/src/main/java/com/replayexchange/sdk/client/OrderCommandEncoder.java)

Named definitions:

- `OrderCommandEncoder` (line 8): Encodes a composed request using the same conversion as real FIX order entry.

#### `OrderCommandEncoder.OrderCommandEncoder`

Source: [line 10](../trading/order-sdk/src/main/java/com/replayexchange/sdk/client/OrderCommandEncoder.java#L10).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Prevents instances of this shared utility; callers use its named operations directly.

#### `OrderCommandEncoder.encode`

Source: [line 24](../trading/order-sdk/src/main/java/com/replayexchange/sdk/client/OrderCommandEncoder.java#L24).

**Inputs:** `request`: request supplied for this operation; `buffer`: buffer supplied for this operation; `session`: session supplied for this operation; `instrument`: instrument supplied for this operation; `clientId`: client id supplied for this operation; `originalId`: original id supplied for this operation; `time`: time supplied for this operation.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Fill the caller's command message storage; deterministic scenarios may supply numeric identities directly.

### `trading/order-sdk/src/main/java/com/replayexchange/sdk/client/OrderScenarioExchange.java`

[Open file](../trading/order-sdk/src/main/java/com/replayexchange/sdk/client/OrderScenarioExchange.java)

Named definitions:

- `OrderScenarioExchange` (line 28): In-process backtesting adapter using the production matching core and behavior plugins. Inputs use the real communication between local services codec. Output tag maps are explicitly a shared projection, NOT captured FIX wire. All methods are serialized so algorithm callers cannot violate the engine's single-writer constraint. /
- `TradingInstrument` (line 30): TradingInstrument risk facts in integer paise; segment is 0 cash, 1 futures or 2 options.
- `Identity` (line 33): A named set of fields or actions.

#### `OrderScenarioExchange.OrderScenarioExchange`

Source: [line 64](../trading/order-sdk/src/main/java/com/replayexchange/sdk/client/OrderScenarioExchange.java#L64).

**Inputs:** `config`: exchange/config directory; `definitions`: controlled instrument universe; `start`: simulated start; no wall-clock dependency; `end`: simulated session end.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Load the same configuration and plugins as the production engine, then start an empty deterministic book.

#### `OrderScenarioExchange.report`

Source: [line 124](../trading/order-sdk/src/main/java/com/replayexchange/sdk/client/OrderScenarioExchange.java#L124).

**Inputs:** `order`: order supplied for this operation; `family`: family supplied for this operation; `execution`: execution supplied for this operation; `reason`: reason supplied for this operation; `quantity`: quantity supplied for this operation; `price`: price supplied for this operation; `trade`: trade supplied for this operation; `time`: time supplied for this operation.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Capture actual scenario accounting and route the resulting report to its order evaluator.

#### `OrderScenarioExchange.depth`

Source: [line 144](../trading/order-sdk/src/main/java/com/replayexchange/sdk/client/OrderScenarioExchange.java#L144).

**Inputs:** `instrument`: instrument supplied for this operation; `book`: book supplied for this operation; `time`: time supplied for this operation.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Clear the changed-book marker after this isolated execution; no live browser feed is published.

#### `OrderScenarioExchange.control`

Source: [line 155](../trading/order-sdk/src/main/java/com/replayexchange/sdk/client/OrderScenarioExchange.java#L155).

**Inputs:** `family`: family supplied for this operation; `correlation`: correlation supplied for this operation; `time`: time supplied for this operation.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Ignore control notifications in this isolated warm-up or scenario sink.

#### `OrderScenarioExchange.inspect`

Source: [line 172](../trading/order-sdk/src/main/java/com/replayexchange/sdk/client/OrderScenarioExchange.java#L172).

**Inputs:** `session`: session supplied for this operation; `clientId`: client id supplied for this operation.

**Output:** an owner-thread saved view of order accounting, queue membership and processing decisions.

**Steps:**

1. Return production owner-thread evidence for a scenario identity, without exposing mutable books.

#### `OrderScenarioExchange.runner`

Source: [line 183](../trading/order-sdk/src/main/java/com/replayexchange/sdk/client/OrderScenarioExchange.java#L183).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** the order submission and report-evaluation coordinator.

**Steps:**

1. Same submission/evaluator API as FixClient; algorithms need no adapter-specific branches.

#### `OrderScenarioExchange.send`

Source: [line 193](../trading/order-sdk/src/main/java/com/replayexchange/sdk/client/OrderScenarioExchange.java#L193).

**Inputs:** `request`: request supplied for this operation.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Encode once and invoke the real matching pipeline; numeric IDs are assigned without hashing collisions.

#### `OrderScenarioExchange.unnamed function at line 199 column 55`

Source: [line 199](../trading/order-sdk/src/main/java/com/replayexchange/sdk/client/OrderScenarioExchange.java#L199).

**Inputs:** `ignored`: ignored.

**Output:** The result of advance `nextIdentity`.

**Steps:**

1. Advance `nextIdentity`.

#### `OrderScenarioExchange.unnamed function at line 206 column 50`

Source: [line 206](../trading/order-sdk/src/main/java/com/replayexchange/sdk/client/OrderScenarioExchange.java#L206).

**Inputs:** `ignored`: ignored.

**Output:** The result of advance `nextIdentity`.

**Steps:**

1. Advance `nextIdentity`.

#### `OrderScenarioExchange.advance`

Source: [line 224](../trading/order-sdk/src/main/java/com/replayexchange/sdk/client/OrderScenarioExchange.java#L224).

**Inputs:** `time`: time supplied for this operation.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Advance expirations deterministically. Session end uses the engine's real EOD cancellation behavior.

#### `OrderScenarioExchange.reports`

Source: [line 238](../trading/order-sdk/src/main/java/com/replayexchange/sdk/client/OrderScenarioExchange.java#L238).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The requested collection of reports values.

**Steps:**

1. unchangeable shared report history for aggregate strategy analysis, including fills after a resting checkpoint.

#### `OrderScenarioExchange.capture`

Source: [line 253](../trading/order-sdk/src/main/java/com/replayexchange/sdk/client/OrderScenarioExchange.java#L253).

**Inputs:** `order`: order supplied for this operation; `family`: family supplied for this operation; `execution`: execution supplied for this operation; `reason`: reason supplied for this operation; `lastQuantity`: last quantity supplied for this operation; `lastPrice`: last price supplied for this operation.

**Output:** No separate value; the steps above describe any changes or messages.

**Steps:**

1. Project engine accounting into explicit numbered message fields; wire protocol tests must instead use FixClient's untouched reports.

#### `OrderScenarioExchange.close`

Source: [line 298](../trading/order-sdk/src/main/java/com/replayexchange/sdk/client/OrderScenarioExchange.java#L298).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Release Spring registry and fail pending expectations; books are isolated from the running UI backend.

### `trading/order-sdk/src/main/java/com/replayexchange/sdk/client/OrderTransport.java`

[Open file](../trading/order-sdk/src/main/java/com/replayexchange/sdk/client/OrderTransport.java)

Named definitions:

- `OrderTransport` (line 6): Submission port shared by live FIX clients and deterministic backtesting adapters.

#### `OrderTransport.send`

Source: [line 13](../trading/order-sdk/src/main/java/com/replayexchange/sdk/client/OrderTransport.java#L13).

**Inputs:** `request`: request supplied for this operation.

**Output:** No separate returned value; any changes are listed in the steps.

**Steps:**

1. Submit once; throw if transport cannot accept the order instead of pretending it was sent.

### `trading/order-sdk/src/main/java/com/replayexchange/sdk/execution/ExpectedReport.java`

[Open file](../trading/order-sdk/src/main/java/com/replayexchange/sdk/execution/ExpectedReport.java)

Named definitions:

- `ExpectedReport` (line 9): An expected execution-report tag map, with explicit forbidden tags for presence-sensitive checks. /

#### `ExpectedReport.ExpectedReport`

Source: [line 12](../trading/order-sdk/src/main/java/com/replayexchange/sdk/execution/ExpectedReport.java#L12).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Set `requiredTags` to a collection containing `requiredTags`.
2. Set `absentTags` to a collection containing `absentTags`.

#### `ExpectedReport.differences`

Source: [line 23](../trading/order-sdk/src/main/java/com/replayexchange/sdk/execution/ExpectedReport.java#L23).

**Inputs:** `actual`: actual supplied for this operation.

**Output:** every disagreement, or an empty list when the supplied evidence agrees.

**Steps:**

1. Checks exact text/enums and decimal-equivalent quantities/prices; missing numbered message fields fail.

#### `ExpectedReport.unnamed function at line 26 column 9`

Source: [line 26](../trading/order-sdk/src/main/java/com/replayexchange/sdk/execution/ExpectedReport.java#L26).

**Inputs:** `tag`: tag; `expected`: expected.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Prepare `received` from read `tag` from `actual`.
2. Prepare `isEqual` from run `equals` with `expected`, `received`.
3. When `received` differs from no value and run `contains` with `tag`: Set `isEqual` to run `compareTo` with create `BigDecimal` with `received` equals `0`. If this work fails: Set `isEqual` to no.
4. When not `isEqual`: Run `add` with `Tag ` plus `tag` plus `: expected ` plus `expected` plus `, received ` plus `received`.

### `trading/order-sdk/src/main/java/com/replayexchange/sdk/execution/OrderEvaluator.java`

[Open file](../trading/order-sdk/src/main/java/com/replayexchange/sdk/execution/OrderEvaluator.java)

Named definitions:

- `OrderEvaluator` (line 11): Validates every report in a request lifecycle and completes only on the expected checkpoint/finished state. /

#### `OrderEvaluator.OrderEvaluator`

Source: [line 24](../trading/order-sdk/src/main/java/com/replayexchange/sdk/execution/OrderEvaluator.java#L24).

**Inputs:** `request`: request supplied for this operation; `expectation`: expectation supplied for this operation.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Creates an isolated evaluator before an order can be submitted.

#### `OrderEvaluator.result`

Source: [line 36](../trading/order-sdk/src/main/java/com/replayexchange/sdk/execution/OrderEvaluator.java#L36).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The described value or collection; errors stop the operation instead.

**Steps:**

1. Result remains pending through acknowledgements/partial fills and fails on consistency rule violations.

#### `OrderEvaluator.receive`

Source: [line 47](../trading/order-sdk/src/main/java/com/replayexchange/sdk/execution/OrderEvaluator.java#L47).

**Inputs:** `report`: report supplied for this operation.

**Output:** No separate value; the steps above describe any changes or messages.

**Steps:**

1. Process one correlated report. Replay of the same execution report ID is idempotent; conflicting replay fails. Missing fields, quantity regression, invalid leaves and FOK partial trades fail immediately.

### `trading/order-sdk/src/main/java/com/replayexchange/sdk/execution/OrderExpectation.java`

[Open file](../trading/order-sdk/src/main/java/com/replayexchange/sdk/execution/OrderExpectation.java)

Named definitions:

- `OrderExpectation` (line 8): Per-order completion policy; exact expected fills come from the scenario's controlled shares available to trade. /

#### `OrderExpectation.OrderExpectation`

Source: [line 10](../trading/order-sdk/src/main/java/com/replayexchange/sdk/execution/OrderExpectation.java#L10).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Run `requireNonNull` with `terminal`.
2. When `initialCumulative` is less than `0` or `expectedQuantity` is less than `0` or `initialCumulative` is greater than `expectedQuantity`: Stop with an error: create `IllegalArgumentException` with `Invalid quantity expectation`.

#### `OrderExpectation.ioc`

Source: [line 24](../trading/order-sdk/src/main/java/com/replayexchange/sdk/execution/OrderExpectation.java#L24).

**Inputs:** `quantity`: quantity supplied for this operation; `filled`: filled supplied for this operation.

**Output:** OrderExpectation.

**Steps:**

1. IOC completes filled or cancelled; a partial fill followed by cancellation has OrderStatus=4, not 1.

#### `OrderExpectation.fok`

Source: [line 43](../trading/order-sdk/src/main/java/com/replayexchange/sdk/execution/OrderExpectation.java#L43).

**Inputs:** `quantity`: quantity supplied for this operation; `shouldFill`: should fill supplied for this operation.

**Output:** OrderExpectation.

**Steps:**

1. FOK cannot accept a partial fill, even if a later cancellation makes leaves zero.

#### `OrderExpectation.resting`

Source: [line 54](../trading/order-sdk/src/main/java/com/replayexchange/sdk/execution/OrderExpectation.java#L54).

**Inputs:** `quantity`: quantity supplied for this operation.

**Output:** OrderExpectation.

**Steps:**

1. A resting acceptance reply is a checkpoint, not a claim that this order will never trade later.

#### `OrderExpectation.rejected`

Source: [line 70](../trading/order-sdk/src/main/java/com/replayexchange/sdk/execution/OrderExpectation.java#L70).

**Inputs:** `quantity`: quantity supplied for this operation; `reason`: reason supplied for this operation.

**Output:** OrderExpectation.

**Steps:**

1. Assert an application-level reject including the exchange's reason.

#### `OrderExpectation.cancelled`

Source: [line 86](../trading/order-sdk/src/main/java/com/replayexchange/sdk/execution/OrderExpectation.java#L86).

**Inputs:** `quantity`: quantity supplied for this operation; `cumulative`: cumulative supplied for this operation; `originalId`: original id supplied for this operation.

**Output:** OrderExpectation.

**Steps:**

1. Cancel success retains prior executed quantity while clearing leaves.

#### `OrderExpectation.replaced`

Source: [line 117](../trading/order-sdk/src/main/java/com/replayexchange/sdk/execution/OrderExpectation.java#L117).

**Inputs:** `version`: version supplied for this operation; `quantity`: quantity supplied for this operation; `cumulative`: cumulative supplied for this operation; `originalId`: original id supplied for this operation.

**Output:** OrderExpectation.

**Steps:**

1. Replacement acceptance reply uses version-specific status and the new total quantity.

#### `OrderExpectation.cancelRejected`

Source: [line 148](../trading/order-sdk/src/main/java/com/replayexchange/sdk/execution/OrderExpectation.java#L148).

**Inputs:** `quantity`: quantity supplied for this operation; `responseTo`: response to supplied for this operation; `reason`: reason supplied for this operation.

**Output:** OrderExpectation.

**Steps:**

1. Distinguish cancel and replace rejection from a rejected new order.

### `trading/order-sdk/src/main/java/com/replayexchange/sdk/execution/OrderRequest.java`

[Open file](../trading/order-sdk/src/main/java/com/replayexchange/sdk/execution/OrderRequest.java)

Named definitions:

- `OrderRequest` (line 15): unchangeable composition result. Session identity is separate from ClOrdID to prevent cross-session collisions. /

#### `OrderRequest.OrderRequest`

Source: [line 16](../trading/order-sdk/src/main/java/com/replayexchange/sdk/execution/OrderRequest.java#L16).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Run `requireNonNull` with `session`.
2. When run `isBlank`: Stop with an error: create `IllegalArgumentException` with `Session required`.
3. When not run `contains` with `version`: Stop with an error: create `IllegalArgumentException` with `Unsupported FIX version`.
4. Set `tags` to a collection containing `tags`.
5. When not run `containsKey` with `11` or run `isBlank`: Stop with an error: create `IllegalArgumentException` with `ClOrdID required`.

#### `OrderRequest.compose`

Source: [line 43](../trading/order-sdk/src/main/java/com/replayexchange/sdk/execution/OrderRequest.java#L43).

**Inputs:** `session`: session supplied for this operation; `version`: version supplied for this operation; `clientId`: client id supplied for this operation; `symbol`: symbol supplied for this operation; `side`: side supplied for this operation; `quantity`: new total quantity for D/G; retained for FIX 4.2 cancel messages; `transactTime`: injected simulation/transport time, making backtests reproducible; `message`: message supplied for this operation; `price`: price supplied for this operation; `lifetime`: lifetime supplied for this operation.

**Output:** unchangeable application tags, excluding session-owned sequence/framing fields.

**Steps:**

1. Require a positive quantity, a nonempty symbol and Buy or Sell.
2. Apply the chosen action and add the request identity, instrument, side and transaction time.
3. Add quantity except for a status query.
4. For New or Modify, add the price and lifetime fields and any version-required handling field.
5. Return a request that keeps connection identity separate from the client order ID.

#### `OrderRequest.withTags`

Source: [line 82](../trading/order-sdk/src/main/java/com/replayexchange/sdk/execution/OrderRequest.java#L82).

**Inputs:** `additions`: additions supplied for this operation.

**Output:** OrderRequest.

**Steps:**

1. Explicit extension/negative-test escape hatch, e.g. ExecInst, MinQty, derivative identity or invalid quantity.

#### `OrderRequest.clientId`

Source: [line 98](../trading/order-sdk/src/main/java/com/replayexchange/sdk/execution/OrderRequest.java#L98).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The client id text.

**Steps:**

1. Correlation identity within one FIX session.

### `trading/order-sdk/src/main/java/com/replayexchange/sdk/execution/OrderRunner.java`

[Open file](../trading/order-sdk/src/main/java/com/replayexchange/sdk/execution/OrderRunner.java)

Named definitions:

- `OrderRunner` (line 12): Register-before-send correlation with independent per-session IDs, bounded waits and transport failures. /
- `Key` (line 13): A named set of fields or actions.

#### `OrderRunner.OrderRunner`

Source: [line 25](../trading/order-sdk/src/main/java/com/replayexchange/sdk/execution/OrderRunner.java#L25).

**Inputs:** `transport`: transport supplied for this operation.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Inject the same transport that forwards incoming reports to receive.

#### `OrderRunner.submit`

Source: [line 38](../trading/order-sdk/src/main/java/com/replayexchange/sdk/execution/OrderRunner.java#L38).

**Inputs:** `request`: request supplied for this operation; `expectation`: expectation supplied for this operation; `timeout`: timeout supplied for this operation.

**Output:** Named values describing submit.

**Steps:**

1. Submit a deliberately repeated identity only when its declared outcome is a rejection.

#### `OrderRunner.submit`

Source: [line 52](../trading/order-sdk/src/main/java/com/replayexchange/sdk/execution/OrderRunner.java#L52).

**Inputs:** `request`: request supplied for this operation; `expectation`: expectation supplied for this operation; `timeout`: timeout supplied for this operation; `isExpectedDuplicate`: is expected duplicate supplied for this operation.

**Output:** Named values describing submit.

**Steps:**

1. Submit a deliberately repeated identity only when its declared outcome is a rejection.

#### `OrderRunner.unnamed function at line 77 column 23`

Source: [line 77](../trading/order-sdk/src/main/java/com/replayexchange/sdk/execution/OrderRunner.java#L77).

**Inputs:** `result`: result; `failure`: failure.

**Output:** The result of run `remove` with `key`, `evaluator`.

**Steps:**

1. Run `remove` with `key`, `evaluator`.

#### `OrderRunner.receive`

Source: [line 93](../trading/order-sdk/src/main/java/com/replayexchange/sdk/execution/OrderRunner.java#L93).

**Inputs:** `session`: session supplied for this operation; `tags`: tags supplied for this operation.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Route only by exact session and current request client order ID; unsolicited reports cannot satisfy another order.

#### `OrderRunner.failSession`

Source: [line 104](../trading/order-sdk/src/main/java/com/replayexchange/sdk/execution/OrderRunner.java#L104).

**Inputs:** `session`: session supplied for this operation; `failure`: failure supplied for this operation.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Disconnect/session reject fails outstanding orders rather than allowing a misleading success.

#### `OrderRunner.unnamed function at line 106 column 9`

Source: [line 106](../trading/order-sdk/src/main/java/com/replayexchange/sdk/execution/OrderRunner.java#L106).

**Inputs:** `key`: key; `evaluator`: evaluator.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. When run `equals` with `session`: Run `completeExceptionally` with `failure`.

#### `OrderRunner.close`

Source: [line 112](../trading/order-sdk/src/main/java/com/replayexchange/sdk/execution/OrderRunner.java#L112).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Cancels outstanding evaluations; never leaves an algorithm waiting indefinitely.

#### `OrderRunner.unnamed function at line 117 column 13`

Source: [line 117](../trading/order-sdk/src/main/java/com/replayexchange/sdk/execution/OrderRunner.java#L117).

**Inputs:** `evaluator`: evaluator.

**Output:** The result of run `completeExceptionally` with create `CancellationException` with `Runner closed`.

**Steps:**

1. Run `completeExceptionally` with create `CancellationException` with `Runner closed`.

### `trading/order-sdk/src/main/java/com/replayexchange/sdk/order/CancelOrder.java`

[Open file](../trading/order-sdk/src/main/java/com/replayexchange/sdk/order/CancelOrder.java)

Named definitions:

- `CancelOrder` (line 6): FIX F lifecycle block; references are independent of price and time-in-force.

#### `CancelOrder.CancelOrder`

Source: [line 7](../trading/order-sdk/src/main/java/com/replayexchange/sdk/order/CancelOrder.java#L7).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. When `originalClientOrderId` equals no value or run `isBlank`: Stop with an error: create `IllegalArgumentException` with `Original client ID is required`.

#### `CancelOrder.apply`

Source: [line 17](../trading/order-sdk/src/main/java/com/replayexchange/sdk/order/CancelOrder.java#L17).

**Inputs:** `tags`: tags supplied for this operation.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Adds order journey fields; replacement quantity remains the new total, never a delta.

### `trading/order-sdk/src/main/java/com/replayexchange/sdk/order/LifetimeAxis.java`

[Open file](../trading/order-sdk/src/main/java/com/replayexchange/sdk/order/LifetimeAxis.java)

Named definitions:

- `LifetimeAxis` (line 9): Time-in-force block; GTD requires an explicit expiry rather than an implicit wall clock.

#### `LifetimeAxis.LifetimeAxis`

Source: [line 10](../trading/order-sdk/src/main/java/com/replayexchange/sdk/order/LifetimeAxis.java#L10).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Set `tags` to a collection containing `tags`.
2. When not run `containsKey` with `59`: Stop with an error: create `IllegalArgumentException` with `TimeInForce required`.

#### `LifetimeAxis.day`

Source: [line 20](../trading/order-sdk/src/main/java/com/replayexchange/sdk/order/LifetimeAxis.java#L20).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** LifetimeAxis.

**Steps:**

1. Remain live until the simulated session ends.

#### `LifetimeAxis.ioc`

Source: [line 29](../trading/order-sdk/src/main/java/com/replayexchange/sdk/order/LifetimeAxis.java#L29).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** LifetimeAxis.

**Steps:**

1. Cancel any remaining quantity quantity after the immediate sweep.

#### `LifetimeAxis.fok`

Source: [line 38](../trading/order-sdk/src/main/java/com/replayexchange/sdk/order/LifetimeAxis.java#L38).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** LifetimeAxis.

**Steps:**

1. Execute all requested quantity atomically or cancel without a fill.

#### `LifetimeAxis.gtc`

Source: [line 47](../trading/order-sdk/src/main/java/com/replayexchange/sdk/order/LifetimeAxis.java#L47).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** LifetimeAxis.

**Steps:**

1. Persist until explicitly cancelled, subject to exchange support.

#### `LifetimeAxis.gtd`

Source: [line 57](../trading/order-sdk/src/main/java/com/replayexchange/sdk/order/LifetimeAxis.java#L57).

**Inputs:** `expiry`: expiry supplied for this operation.

**Output:** LifetimeAxis.

**Steps:**

1. Expire at the supplied UTC simulation instant.

### `trading/order-sdk/src/main/java/com/replayexchange/sdk/order/MessageAxis.java`

[Open file](../trading/order-sdk/src/main/java/com/replayexchange/sdk/order/MessageAxis.java)

Named definitions:

- `MessageAxis` (line 8): Lifecycle message block. Implement another block without changing pricing or lifetime policies. /

#### `MessageAxis.apply`

Source: [line 14](../trading/order-sdk/src/main/java/com/replayexchange/sdk/order/MessageAxis.java#L14).

**Inputs:** `tags`: tags supplied for this operation.

**Output:** No separate returned value; any changes are listed in the steps.

**Steps:**

1. Adds message type and order journey references to a new request's tag map.

### `trading/order-sdk/src/main/java/com/replayexchange/sdk/order/NewOrder.java`

[Open file](../trading/order-sdk/src/main/java/com/replayexchange/sdk/order/NewOrder.java)

Named definitions:

- `NewOrder` (line 6): FIX D lifecycle block; references are independent of price and time-in-force.

#### `NewOrder.apply`

Source: [line 13](../trading/order-sdk/src/main/java/com/replayexchange/sdk/order/NewOrder.java#L13).

**Inputs:** `tags`: tags supplied for this operation.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Adds order journey fields; replacement quantity remains the new total, never a delta.

### `trading/order-sdk/src/main/java/com/replayexchange/sdk/order/PriceAxis.java`

[Open file](../trading/order-sdk/src/main/java/com/replayexchange/sdk/order/PriceAxis.java)

Named definitions:

- `PriceAxis` (line 7): Pricing block. Monetary arguments are decimal rupees, independent of communication between local services paise encoding.

#### `PriceAxis.PriceAxis`

Source: [line 8](../trading/order-sdk/src/main/java/com/replayexchange/sdk/order/PriceAxis.java#L8).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Set `tags` to a collection containing `tags`.
2. When not run `containsKey` with `40`: Stop with an error: create `IllegalArgumentException` with `OrderType required`.

#### `PriceAxis.market`

Source: [line 18](../trading/order-sdk/src/main/java/com/replayexchange/sdk/order/PriceAxis.java#L18).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** PriceAxis.

**Steps:**

1. Market orders deliberately have no Price tag.

#### `PriceAxis.limit`

Source: [line 28](../trading/order-sdk/src/main/java/com/replayexchange/sdk/order/PriceAxis.java#L28).

**Inputs:** `price`: price supplied for this operation.

**Output:** PriceAxis.

**Steps:**

1. Limit orders require a positive price, so callers cannot accidentally omit it.

#### `PriceAxis.stop`

Source: [line 38](../trading/order-sdk/src/main/java/com/replayexchange/sdk/order/PriceAxis.java#L38).

**Inputs:** `trigger`: trigger supplied for this operation.

**Output:** PriceAxis.

**Steps:**

1. Stop-market orders carry only their trigger, not a limit price.

#### `PriceAxis.stopLimit`

Source: [line 49](../trading/order-sdk/src/main/java/com/replayexchange/sdk/order/PriceAxis.java#L49).

**Inputs:** `trigger`: trigger supplied for this operation; `price`: price supplied for this operation.

**Output:** PriceAxis.

**Steps:**

1. Stop-limit orders carry both trigger and limit price.

#### `PriceAxis.marketIfTouched`

Source: [line 59](../trading/order-sdk/src/main/java/com/replayexchange/sdk/order/PriceAxis.java#L59).

**Inputs:** `trigger`: trigger supplied for this operation.

**Output:** PriceAxis.

**Steps:**

1. Market-if-touched exposes the trigger separately from execution price.

#### `PriceAxis.positive`

Source: [line 69](../trading/order-sdk/src/main/java/com/replayexchange/sdk/order/PriceAxis.java#L69).

**Inputs:** `price`: price supplied for this operation.

**Output:** The positive text.

**Steps:**

1. Converts a positive decimal without exponent notation or binary rounding.

### `trading/order-sdk/src/main/java/com/replayexchange/sdk/order/ReplaceOrder.java`

[Open file](../trading/order-sdk/src/main/java/com/replayexchange/sdk/order/ReplaceOrder.java)

Named definitions:

- `ReplaceOrder` (line 6): FIX G lifecycle block; references are independent of price and time-in-force.

#### `ReplaceOrder.ReplaceOrder`

Source: [line 7](../trading/order-sdk/src/main/java/com/replayexchange/sdk/order/ReplaceOrder.java#L7).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. When `originalClientOrderId` equals no value or run `isBlank`: Stop with an error: create `IllegalArgumentException` with `Original client ID is required`.

#### `ReplaceOrder.apply`

Source: [line 17](../trading/order-sdk/src/main/java/com/replayexchange/sdk/order/ReplaceOrder.java#L17).

**Inputs:** `tags`: tags supplied for this operation.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Adds order journey fields; replacement quantity remains the new total, never a delta.

### `trading/order-sdk/src/main/java/com/replayexchange/sdk/order/StatusRequest.java`

[Open file](../trading/order-sdk/src/main/java/com/replayexchange/sdk/order/StatusRequest.java)

Named definitions:

- `StatusRequest` (line 6): FIX H lifecycle block; references are independent of price and time-in-force.

#### `StatusRequest.apply`

Source: [line 13](../trading/order-sdk/src/main/java/com/replayexchange/sdk/order/StatusRequest.java#L13).

**Inputs:** `tags`: tags supplied for this operation.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Adds order journey fields; replacement quantity remains the new total, never a delta.

### `trading/order-sdk/src/test/java/com/replayexchange/sdk/FixClientTest.java`

[Open file](../trading/order-sdk/src/test/java/com/replayexchange/sdk/FixClientTest.java)

Named definitions:

- `FixClientTest` (line 22): A named set of fields or actions.

#### `FixClientTest.settings`

Source: [line 31](../trading/order-sdk/src/test/java/com/replayexchange/sdk/FixClientTest.java#L31).

**Inputs:** `text`: text supplied for this operation.

**Output:** SessionSettings.

**Steps:**

1. Verifies that settings. A disagreement fails the automated check.

#### `FixClientTest.sendsRealWireAndEvaluatesReceivedTags`

Source: [line 42](../trading/order-sdk/src/test/java/com/replayexchange/sdk/FixClientTest.java#L42).

**Inputs:** `version`: version supplied for this operation.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Verifies that sends real wire and evaluates received numbered message fields. A disagreement fails the automated check.

#### `FixClientTest.fromApp`

Source: [line 74](../trading/order-sdk/src/test/java/com/replayexchange/sdk/FixClientTest.java#L74).

**Inputs:** `order`: order supplied for this operation; `session`: session supplied for this operation.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Verifies that from app. A disagreement fails the automated check.

### `trading/order-sdk/src/test/java/com/replayexchange/sdk/OrderBlocksTest.java`

[Open file](../trading/order-sdk/src/test/java/com/replayexchange/sdk/OrderBlocksTest.java)

Named definitions:

- `OrderBlocksTest` (line 22): A named set of fields or actions.

#### `OrderBlocksTest.request`

Source: [line 31](../trading/order-sdk/src/test/java/com/replayexchange/sdk/OrderBlocksTest.java#L31).

**Inputs:** `id`: id supplied for this operation; `price`: price supplied for this operation; `lifetime`: lifetime supplied for this operation.

**Output:** OrderRequest.

**Steps:**

1. Verifies that request. A disagreement fails the automated check.

#### `OrderBlocksTest.report`

Source: [line 46](../trading/order-sdk/src/test/java/com/replayexchange/sdk/OrderBlocksTest.java#L46).

**Inputs:** `id`: id supplied for this operation; `exec`: exec supplied for this operation; `status`: status supplied for this operation; `cumulative`: cumulative supplied for this operation; `leaves`: leaves supplied for this operation.

**Output:** Named values describing report.

**Steps:**

1. Verifies that report. A disagreement fails the automated check.

#### `OrderBlocksTest.marketOmitsPriceAndLimitRequiresOne`

Source: [line 65](../trading/order-sdk/src/test/java/com/replayexchange/sdk/OrderBlocksTest.java#L65).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Verifies that market omits price and limit requires one. A disagreement fails the automated check.

#### `OrderBlocksTest.unnamed function at line 71 column 50`

Source: [line 71](../trading/order-sdk/src/test/java/com/replayexchange/sdk/OrderBlocksTest.java#L71).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The result of run `limit` with `BigDecimal` → `ZERO`.

**Steps:**

1. Run `limit` with `BigDecimal` → `ZERO`.

#### `OrderBlocksTest.lifecycleCompositionAnd42FieldsAreIndependent`

Source: [line 78](../trading/order-sdk/src/test/java/com/replayexchange/sdk/OrderBlocksTest.java#L78).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Verifies that order journey composition and42 fields are independent. A disagreement fails the automated check.

#### `OrderBlocksTest.unnamed function at line 110 column 50`

Source: [line 110](../trading/order-sdk/src/test/java/com/replayexchange/sdk/OrderBlocksTest.java#L110).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The result of run `withTags` with a collection containing `34`, `100`.

**Steps:**

1. Run `withTags` with a collection containing `34`, `100`.

#### `OrderBlocksTest.allPriceAndLifetimeBlocksComposeWithoutSilentlyFilteringNegativeScenarios`

Source: [line 117](../trading/order-sdk/src/test/java/com/replayexchange/sdk/OrderBlocksTest.java#L117).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Verifies that all price and lifetime blocks compose without silently filtering negative scenarios. A disagreement fails the automated check.

#### `OrderBlocksTest.expectedMapsCompareDecimalValuesAndAbsence`

Source: [line 143](../trading/order-sdk/src/test/java/com/replayexchange/sdk/OrderBlocksTest.java#L143).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Verifies that expected maps compare decimal values and absence. A disagreement fails the automated check.

#### `OrderBlocksTest.iocWaitsThroughPartialFillUntilResidualCancellation`

Source: [line 155](../trading/order-sdk/src/test/java/com/replayexchange/sdk/OrderBlocksTest.java#L155).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Verifies that ioc waits through partial fill until remaining quantity cancellation. A disagreement fails the automated check.

#### `OrderBlocksTest.wrongTerminalAndQuantityRegressionsFail`

Source: [line 176](../trading/order-sdk/src/test/java/com/replayexchange/sdk/OrderBlocksTest.java#L176).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Verifies that wrong finished and quantity regressions fail. A disagreement fails the automated check.

#### `OrderBlocksTest.missingTagsAndConflictingDuplicatesFail`

Source: [line 198](../trading/order-sdk/src/test/java/com/replayexchange/sdk/OrderBlocksTest.java#L198).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Verifies that missing numbered message fields and conflicting duplicates fail. A disagreement fails the automated check.

#### `OrderBlocksTest.fokRejectsPartialTerminalButAllowsMultipleAtomicFills`

Source: [line 219](../trading/order-sdk/src/test/java/com/replayexchange/sdk/OrderBlocksTest.java#L219).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Verifies that fok rejects partial finished but allows multiple atomic fills. A disagreement fails the automated check.

#### `OrderBlocksTest.registerBeforeSendHandlesSynchronousReportAndSessionIsolation`

Source: [line 250](../trading/order-sdk/src/test/java/com/replayexchange/sdk/OrderBlocksTest.java#L250).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Verifies that register before send handles synchronous report and session isolation. A disagreement fails the automated check.

#### `OrderBlocksTest.unnamed function at line 255 column 13`

Source: [line 255](../trading/order-sdk/src/test/java/com/replayexchange/sdk/OrderBlocksTest.java#L255).

**Inputs:** `order`: order.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Run `receive` with `other`, run `report` with run `clientId`, `4`, `4`, `0`, `0`.
2. Run `receive` with run `session`, run `report` with run `clientId`, `4`, `4`, `0`, `0`.

#### `OrderBlocksTest.unnamed function at line 266 column 11`

Source: [line 266](../trading/order-sdk/src/test/java/com/replayexchange/sdk/OrderBlocksTest.java#L266).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The result of run `submit` with `order`, run `ioc` with `25`, `0`, run `ofSeconds` with `1`.

**Steps:**

1. Run `submit` with `order`, run `ioc` with `25`, `0`, run `ofSeconds` with `1`.

#### `OrderBlocksTest.timeoutTransportFailureAndCloseCannotSucceed`

Source: [line 274](../trading/order-sdk/src/test/java/com/replayexchange/sdk/OrderBlocksTest.java#L274).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Verifies that timeout transport failure and close cannot succeed. A disagreement fails the automated check.

#### `OrderBlocksTest.unnamed function at line 276 column 39`

Source: [line 276](../trading/order-sdk/src/test/java/com/replayexchange/sdk/OrderBlocksTest.java#L276).

**Inputs:** `order`: order.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Take no action; this is the default implementation.

#### `OrderBlocksTest.unnamed function at line 293 column 13`

Source: [line 293](../trading/order-sdk/src/test/java/com/replayexchange/sdk/OrderBlocksTest.java#L293).

**Inputs:** `order`: order.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Stop with an error: create `IllegalStateException` with `offline`.

### `trading/order-service/pom.xml`

[Open file](../trading/order-service/pom.xml)

Settings or presentation for pom.

No handwritten classes or functions.

### `trading/order-service/README.md`

[Open file](../trading/order-service/README.md)

Business purpose, scope, connections and usage.

No handwritten classes or functions.

### `trading/order-service/src/main/java/com/replayexchange/trading/controller/OrderVerificationController.java`

[Open file](../trading/order-service/src/main/java/com/replayexchange/trading/controller/OrderVerificationController.java)

Named definitions:

- `OrderVerificationController` (line 11): Local workbench endpoints; inspection is read-only, submission is an explicit trading action.

#### `OrderVerificationController.OrderVerificationController`

Source: [line 21](../trading/order-service/src/main/java/com/replayexchange/trading/controller/OrderVerificationController.java#L21).

**Inputs:** `verificationService`: verification service supplied for this operation.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Inject the single owner of client connections and evidence records.

#### `OrderVerificationController.status`

Source: [line 30](../trading/order-service/src/main/java/com/replayexchange/trading/controller/OrderVerificationController.java#L30).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** the current connection and order-verification evidence.

**Steps:**

1. Return connection readiness, comparison and checking counts and every retained order trace.

#### `OrderVerificationController.submit`

Source: [line 41](../trading/order-service/src/main/java/com/replayexchange/trading/controller/OrderVerificationController.java#L41).

**Inputs:** `request`: request supplied for this operation.

**Output:** Named values describing submit.

**Steps:**

1. Send one constructed order with caller-declared expected reports and exchange location.

#### `OrderVerificationController.invalid`

Source: [line 52](../trading/order-service/src/main/java/com/replayexchange/trading/controller/OrderVerificationController.java#L52).

**Inputs:** `failure`: failure supplied for this operation.

**Output:** Named values describing invalid.

**Steps:**

1. Reject incomplete or contradictory workbench requests without sending a FIX message.

### `trading/order-service/src/main/java/com/replayexchange/trading/controller/TradingController.java`

[Open file](../trading/order-service/src/main/java/com/replayexchange/trading/controller/TradingController.java)

Named definitions:

- `TradingController` (line 10): Manual orders and algorithm schedules share one validated trading boundary.

#### `TradingController.TradingController`

Source: [line 15](../trading/order-service/src/main/java/com/replayexchange/trading/controller/TradingController.java#L15).

**Inputs:** `service`: service.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Set `this` → `service` to `service`.

#### `TradingController.status`

Source: [line 19](../trading/order-service/src/main/java/com/replayexchange/trading/controller/TradingController.java#L19).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The described value or collection; errors stop the operation instead.

**Steps:**

1. Return a collection containing `context`, run `context`, `algorithms`, run `jobs`, `compatibility`, run `compatibility`.

#### `TradingController.submit`

Source: [line 30](../trading/order-service/src/main/java/com/replayexchange/trading/controller/TradingController.java#L30).

**Inputs:** `order`: order.

**Output:** The described value or collection; errors stop the operation instead.

**Steps:**

1. Return run `submit` with `order`.

#### `TradingController.start`

Source: [line 35](../trading/order-service/src/main/java/com/replayexchange/trading/controller/TradingController.java#L35).

**Inputs:** `request`: request.

**Output:** The described value or collection; errors stop the operation instead.

**Steps:**

1. Return run `start` with `request`.

#### `TradingController.stop`

Source: [line 40](../trading/order-service/src/main/java/com/replayexchange/trading/controller/TradingController.java#L40).

**Inputs:** `id`: id.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Run `stop` with `id`.

#### `TradingController.invalid`

Source: [line 45](../trading/order-service/src/main/java/com/replayexchange/trading/controller/TradingController.java#L45).

**Inputs:** `failure`: failure.

**Output:** Named values describing invalid.

**Steps:**

1. Return run `body` with a collection containing `message`, run `getMessage`.

### `trading/order-service/src/main/java/com/replayexchange/trading/dto/TradingOrder.java`

[Open file](../trading/order-service/src/main/java/com/replayexchange/trading/dto/TradingOrder.java)

Named definitions:

- `TradingOrder` (line 9): User inputs for shared message, price and lifetime blocks; session framing is never user supplied. /

No handwritten functions. This file defines data, choices or settings.

### `trading/order-service/src/main/java/com/replayexchange/trading/dto/VerificationRequest.java`

[Open file](../trading/order-service/src/main/java/com/replayexchange/trading/dto/VerificationRequest.java)

Named definitions:

- `VerificationRequest` (line 9): Caller-defined order blocks and independently chosen expected outcome; no fill result is guessed. /

No handwritten functions. This file defines data, choices or settings.

### `trading/order-service/src/main/java/com/replayexchange/trading/service/OrderVerificationService.java`

[Open file](../trading/order-service/src/main/java/com/replayexchange/trading/service/OrderVerificationService.java)

Named definitions:

- `OrderVerificationService` (line 27): Sends explicit per-order expectations over real FIX, retaining sent/engine/returned evidence together. /
- `SessionDefinition` (line 29): A named set of fields or actions.

#### `OrderVerificationService.OrderVerificationService`

Source: [line 49](../trading/order-service/src/main/java/com/replayexchange/trading/service/OrderVerificationService.java#L49).

**Inputs:** `configDirectory`: config directory supplied for this operation; `storeDirectory`: store directory supplied for this operation; `inspectionUrl`: inspection url supplied for this operation.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Read configured sessions and start reconnecting; readiness remains false until actual FIX logon.

#### `OrderVerificationService.submit`

Source: [line 95](../trading/order-service/src/main/java/com/replayexchange/trading/service/OrderVerificationService.java#L95).

**Inputs:** `input`: wire fields and explicit report/location expectations.

**Output:** recorded submission, initially WAITING; polling exposes PASS only after both checks succeed.

**Steps:**

1. Register the complete expected outcome before transmitting; return a trace identity immediately.

#### `OrderVerificationService.submitTrading`

Source: [line 106](../trading/order-service/src/main/java/com/replayexchange/trading/service/OrderVerificationService.java#L106).

**Inputs:** `request`: validated application fields; `cumulative`: previously executed quantity for cancel/replace.

**Output:** trace registered before FIX send.

**Steps:**

1. Submit composed trading blocks without assuming a resting quantity or a future fill amount.

#### `OrderVerificationService.version`

Source: [line 121](../trading/order-service/src/main/java/com/replayexchange/trading/service/OrderVerificationService.java#L121).

**Inputs:** `session`: session.

**Output:** The version text.

**Steps:**

1. Resolve the configured protocol for a named trading connection.

#### `OrderVerificationService.inspect`

Source: [line 130](../trading/order-service/src/main/java/com/replayexchange/trading/service/OrderVerificationService.java#L130).

**Inputs:** `session`: session; `clientId`: client id.

**Output:** Named data fields describing inspect.

**Steps:**

1. Obtain fresh owner-thread state for validating replacements and cancellations.

#### `OrderVerificationService.original`

Source: [line 143](../trading/order-service/src/main/java/com/replayexchange/trading/service/OrderVerificationService.java#L143).

**Inputs:** `session`: session; `clientId`: client id.

**Output:** Named values describing original.

**Steps:**

1. Resolve the exact original identity submitted by this connection; never guess across sessions.

#### `OrderVerificationService.submitInternal`

Source: [line 152](../trading/order-service/src/main/java/com/replayexchange/trading/service/OrderVerificationService.java#L152).

**Inputs:** `input`: input; `automatic`: automatic.

**Output:** Named values describing submit internal.

**Steps:**

1. Build the submit internal display from the supplied values.

#### `OrderVerificationService.unnamed function at line 215 column 9`

Source: [line 215](../trading/order-service/src/main/java/com/replayexchange/trading/service/OrderVerificationService.java#L215).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The result of run `evaluate` with `key`, run `id`, run `clientId`, run `expectedLocation`, `baseline`, `report`.

**Steps:**

1. Run `evaluate` with `key`, run `id`, run `clientId`, run `expectedLocation`, `baseline`, `report`.

#### `OrderVerificationService.recordReport`

Source: [line 228](../trading/order-service/src/main/java/com/replayexchange/trading/service/OrderVerificationService.java#L228).

**Inputs:** `session`: session supplied for this operation; `tags`: tags supplied for this operation.

**Output:** No separate value; the steps above describe any changes or messages.

**Steps:**

1. Keep later unsolicited fills visible without rewriting a previously verified command checkpoint.

#### `OrderVerificationService.unnamed function at line 236 column 9`

Source: [line 236](../trading/order-service/src/main/java/com/replayexchange/trading/service/OrderVerificationService.java#L236).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The result of run `refreshCurrentState` with `recordId`, run `id`, read `11` from `tags`.

**Steps:**

1. Run `refreshCurrentState` with `recordId`, run `id`, read `11` from `tags`.

#### `OrderVerificationService.refreshCurrentState`

Source: [line 246](../trading/order-service/src/main/java/com/replayexchange/trading/service/OrderVerificationService.java#L246).

**Inputs:** `recordId`: record id supplied for this operation; `sessionId`: session id supplied for this operation; `clientId`: client id supplied for this operation.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Refresh current accounting after later fills without rewriting the original command checkpoint.

#### `OrderVerificationService.evaluate`

Source: [line 281](../trading/order-service/src/main/java/com/replayexchange/trading/service/OrderVerificationService.java#L281).

**Inputs:** `key`: key supplied for this operation; `session`: session supplied for this operation; `clientId`: client id supplied for this operation; `location`: location supplied for this operation; `baseline`: baseline supplied for this operation; `response`: response supplied for this operation.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Await a real response and then owner-thread evidence; absence, timeout or disagreement never becomes PASS.

#### `OrderVerificationService.readEvidence`

Source: [line 378](../trading/order-service/src/main/java/com/replayexchange/trading/service/OrderVerificationService.java#L378).

**Inputs:** `session`: session supplied for this operation; `clientId`: client id supplied for this operation.

**Output:** Named data fields describing read evidence.

**Steps:**

1. Fetch owner-thread evidence before/after submission so a reused status identity cannot pass on an old receipt.

#### `OrderVerificationService.status`

Source: [line 402](../trading/order-service/src/main/java/com/replayexchange/trading/service/OrderVerificationService.java#L402).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** the current connection and order-verification evidence.

**Steps:**

1. Return detached JSON evidence and counts from the same saved view, keeping all three columns aligned.

#### `OrderVerificationService.unnamed function at line 404 column 42`

Source: [line 404](../trading/order-service/src/main/java/com/replayexchange/trading/service/OrderVerificationService.java#L404).

**Inputs:** `record`: record.

**Output:** The result of run `equals` with `PASS`.

**Steps:**

1. Run `equals` with `PASS`.

#### `OrderVerificationService.unnamed function at line 406 column 42`

Source: [line 406](../trading/order-service/src/main/java/com/replayexchange/trading/service/OrderVerificationService.java#L406).

**Inputs:** `record`: record.

**Output:** The result of run `equals` with `FAIL`.

**Steps:**

1. Run `equals` with `FAIL`.

#### `OrderVerificationService.close`

Source: [line 424](../trading/order-service/src/main/java/com/replayexchange/trading/service/OrderVerificationService.java#L424).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Stop FIX clients and outstanding evidence waits when the local application exits.

### `trading/order-service/src/main/java/com/replayexchange/trading/service/TradingService.java`

[Open file](../trading/order-service/src/main/java/com/replayexchange/trading/service/TradingService.java)

Named definitions:

- `TradingService` (line 19): Owns manual submissions and algorithm schedules; both compose the same order SDK blocks.
- `Job` (line 30): A named set of fields or actions.
- `TwapRequest` (line 52): A named set of fields or actions.

#### `Job.snapshot`

Source: [line 38](../trading/order-service/src/main/java/com/replayexchange/trading/service/TradingService.java#L38).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** Named values describing saved view.

**Steps:**

1. Return a collection containing run `entry` with `id`, `id`, run `entry` with `runId`, `runId`, run `entry` with `status`, `status`, run `entry` with `error`, `error`, run `entry` with `order`, `order`, run `entry` with `end`, `end`, run `entry` with `slices`, `slices`, run `entry` with `children`, a collection containing `children`, run `entry` with `submittedQuantity`, `submitted`.

#### `TradingService.TradingService`

Source: [line 57](../trading/order-service/src/main/java/com/replayexchange/trading/service/TradingService.java#L57).

**Inputs:** `verification`: verification; `controlUrl`: control url; `configDirectory`: config directory.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Create a service with optional automatic ticking so submission tests can advance simulated time exactly.

#### `TradingService.TradingService`

Source: [line 67](../trading/order-service/src/main/java/com/replayexchange/trading/service/TradingService.java#L67).

**Inputs:** `verification`: verification; `controlUrl`: control url; `configDirectory`: config directory; `shouldSchedule`: should schedule.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Create a service with optional automatic ticking so submission tests can advance simulated time exactly.

#### `TradingService.compatibility`

Source: [line 80](../trading/order-service/src/main/java/com/replayexchange/trading/service/TradingService.java#L80).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** Named data fields describing compatibility.

**Steps:**

1. Publish enabled combinations so the UI and check before sending or matching share the exchange's configuration.

#### `TradingService.validateCombination`

Source: [line 84](../trading/order-service/src/main/java/com/replayexchange/trading/service/TradingService.java#L84).

**Inputs:** `input`: input; `instrument`: instrument; `version`: version.

**Output:** No separate answer when supported; an error otherwise.

**Steps:**

1. Convert the selected price and lifetime to their message values.
2. Look for an enabled row with the same message version, instrument group, price rule and lifetime.
3. Reject the request if no such row exists.

#### `TradingService.contains`

Source: [line 97](../trading/order-service/src/main/java/com/replayexchange/trading/service/TradingService.java#L97).

**Inputs:** `values`: values; `expected`: expected.

**Output:** A yes/no answer to contains.

**Steps:**

1. For each `value` in `values`: When run `equals` with `expected`: Return yes.
2. Return no.

#### `TradingService.context`

Source: [line 103](../trading/order-service/src/main/java/com/replayexchange/trading/service/TradingService.java#L103).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The current run details.

**Steps:**

1. Ask simulation control for the active run, selected instruments and clock.
2. Require a successful reply and read its fields.
3. If the service cannot answer, report that the active simulation cannot be read.

#### `TradingService.submit`

Source: [line 123](../trading/order-service/src/main/java/com/replayexchange/trading/service/TradingService.java#L123).

**Inputs:** `input`: input.

**Output:** The described value or collection; errors stop the operation instead.

**Steps:**

1. Obtain or use the current run details and validate the order.
2. For Modify or Cancel, read the original request and fresh exchange state; require matching symbol/side and the latest active identity.
3. Use the original total for cancellation; require a replacement total above shares already traded.
4. Combine action, price and lifetime with a new request ID and the current simulated time.
5. Send through the common participant and verification path.

#### `TradingService.submit`

Source: [line 127](../trading/order-service/src/main/java/com/replayexchange/trading/service/TradingService.java#L127).

**Inputs:** `input`: input; `context`: context.

**Output:** The described value or collection; errors stop the operation instead.

**Steps:**

1. Obtain or use the current run details and validate the order.
2. For Modify or Cancel, read the original request and fresh exchange state; require matching symbol/side and the latest active identity.
3. Use the original total for cancellation; require a replacement total above shares already traded.
4. Combine action, price and lifetime with a new request ID and the current simulated time.
5. Send through the common participant and verification path.

#### `TradingService.validate`

Source: [line 176](../trading/order-service/src/main/java/com/replayexchange/trading/service/TradingService.java#L176).

**Inputs:** `input`: input; `context`: context; `scheduling`: scheduling.

**Output:** The selected instrument details, or an explanation of why the request is invalid.

**Steps:**

1. Check the requested action and whether the current simulation state permits sending or scheduling.
2. Find the instrument in the active run and require Buy or Sell.
3. For Modify or Cancel, require the original client request ID.
4. For New or Modify, check positive quantity, the quantity limit and whole allowed batches.
5. Check the required price and lifetime fields, allowed price steps, and a future deadline for GTD.

#### `TradingService.checkTick`

Source: [line 215](../trading/order-service/src/main/java/com/replayexchange/trading/service/TradingService.java#L215).

**Inputs:** `price`: price; `instrument`: instrument.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Convert decimal rupees to an exact whole number of paise.
2. Require a positive price and a whole multiple of the instrument's allowed price step.
3. Explain the required price step when either check fails.

#### `TradingService.price`

Source: [line 227](../trading/order-service/src/main/java/com/replayexchange/trading/service/TradingService.java#L227).

**Inputs:** `input`: input.

**Output:** PriceAxis.

**Steps:**

1. Return `switch (Objects.toString(input.priceType(), "")) { case "MARKET" -> PriceAxis.market(); case "LIMIT" -> PriceAxis.limit(input.price()); case "STOP" -> PriceAxis.stop(input.stopPrice()); case "STOP_LIMIT" -> PriceAxis.stopLimit(input.stopPrice(), input.price()); case "MIT" -> PriceAxis.marketIfTouched(input.stopPrice()); default -> throw new IllegalArgumentException("Choose a price block"); }`.

#### `TradingService.lifetime`

Source: [line 238](../trading/order-service/src/main/java/com/replayexchange/trading/service/TradingService.java#L238).

**Inputs:** `input`: input.

**Output:** LifetimeAxis.

**Steps:**

1. Return `switch (Objects.toString(input.lifetime(), "")) { case "DAY" -> LifetimeAxis.day(); case "IOC" -> LifetimeAxis.ioc(); case "FOK" -> LifetimeAxis.fok(); case "GTC" -> LifetimeAxis.gtc(); case "GTD" -> { if (input.expiry() == null) throw new IllegalArgumentException("Expiry is required"); yield LifetimeAxis.gtd(Instant.ofEpochMilli(input.expiry())); } default -> throw new IllegalArgumentException("Choose a lifetime block"); }`.

#### `TradingService.start`

Source: [line 255](../trading/order-service/src/main/java/com/replayexchange/trading/service/TradingService.java#L255).

**Inputs:** `request`: request.

**Output:** The new TWAP job, including its exact pieces and current progress.

**Steps:**

1. Read the current simulation and validate the parent order and supported combination.
2. Require a new Market or Limit order with DAY lifetime.
3. Require the start to be at or after current simulated time and the end no later than the market window end.
4. Enforce the saved-job limit, create the whole-batch plan and attach the current run identity.
5. Save the job and return its initial view.

#### `TradingService.stop`

Source: [line 282](../trading/order-service/src/main/java/com/replayexchange/trading/service/TradingService.java#L282).

**Inputs:** `id`: id.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Find the named TWAP job or report an unknown job.
2. Change a scheduled or running job to STOPPED. Already submitted child orders are left in place.

#### `TradingService.jobs`

Source: [line 288](../trading/order-service/src/main/java/com/replayexchange/trading/service/TradingService.java#L288).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The requested collection of jobs values.

**Steps:**

1. Return run `toList`.

#### `TradingService.tick`

Source: [line 295](../trading/order-service/src/main/java/com/replayexchange/trading/service/TradingService.java#L295).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate answer; it advances saved jobs and may submit one due piece per job.

**Steps:**

1. Stop immediately if no scheduled or running job remains.
2. Read current simulated time and the latest child-order checks.
3. Stop jobs from another run or a finished simulation. Mark failed child orders as failures and wait when a child still lacks evidence.
4. Mark a fully submitted plan as SUBMITTED. Fail an unfinished plan when its window has ended.
5. Do nothing while frozen or before the next planned time.
6. Check the next piece fits within the remaining total, and build an ordinary order using that piece's quantity.
7. Submit once, record the child identity, advance the next-piece position and add its quantity to the submitted total.
8. Keep a visible failure if submission or reading the current simulation fails.

#### `TradingService.unnamed function at line 297 column 20`

Source: [line 297](../trading/order-service/src/main/java/com/replayexchange/trading/service/TradingService.java#L297).

**Inputs:** `job`: job.

**Output:** The result of run `contains` with `job` → `status`.

**Steps:**

1. Run `contains` with `job` → `status`.

#### `TradingService.close`

Source: [line 370](../trading/order-service/src/main/java/com/replayexchange/trading/service/TradingService.java#L370).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Run `shutdownNow`.
2. Run `close`.

### `trading/order-service/src/main/java/com/replayexchange/trading/service/TwapPlan.java`

[Open file](../trading/order-service/src/main/java/com/replayexchange/trading/service/TwapPlan.java)

Named definitions:

- `TwapPlan` (line 9): Deterministic one-minute-cadence TWAP plan, distributing whole lots exactly over an exclusive end. /
- `Slice` (line 12): A named set of fields or actions.

#### `TwapPlan.TwapPlan`

Source: [line 10](../trading/order-service/src/main/java/com/replayexchange/trading/service/TwapPlan.java#L10).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Take no action for this event; this is the default behavior.

#### `TwapPlan.slices`

Source: [line 15](../trading/order-service/src/main/java/com/replayexchange/trading/service/TwapPlan.java#L15).

**Inputs:** `quantity`: quantity; `lot`: lot; `start`: start; `end`: end.

**Output:** A list of send times and quantities whose sum is exactly the requested total.

**Steps:**

1. Reject a nonpositive total or batch size, a total that is not a whole number of batches, or an end that is not later than the start.
2. Count the available batches. Choose the smaller of that count, 500, and the number of minutes needed to cover the requested duration.
3. Divide batches evenly. Give one extra batch to the earliest pieces until the remainder is used.
4. Spread the send times evenly from the start to just before the end, and return the fixed plan.

### `trading/order-service/src/main/java/com/replayexchange/trading/TradingApplication.java`

[Open file](../trading/order-service/src/main/java/com/replayexchange/trading/TradingApplication.java)

Named definitions:

- `TradingApplication` (line 9): Local order workbench: sends real FIX orders and reconciles reports with exchange-owned evidence. /

#### `TradingApplication.main`

Source: [line 16](../trading/order-service/src/main/java/com/replayexchange/trading/TradingApplication.java#L16).

**Inputs:** `arguments`: arguments supplied for this operation.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Start the local web request workbench and its configured FIX clients.

### `trading/order-service/src/main/resources/application.yml`

[Open file](../trading/order-service/src/main/resources/application.yml)

Settings or presentation for application.

No handwritten classes or functions.

### `trading/order-service/src/test/java/com/replayexchange/trading/service/TradingServiceTest.java`

[Open file](../trading/order-service/src/test/java/com/replayexchange/trading/service/TradingServiceTest.java)

Named definitions:

- `TradingServiceTest` (line 11): Check execution boundaries before any FIX side effect.

#### `TradingServiceTest.twapDistributesEveryLotAndNeverSchedulesAtTheExclusiveEnd`

Source: [line 12](../trading/order-service/src/test/java/com/replayexchange/trading/service/TradingServiceTest.java#L12).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Arrange the example for twap distributes every lot and never schedules at the exclusive end.
2. Run the named operation and compare its actual values with the expected values. A disagreement fails this check.

#### `TradingServiceTest.unnamed function at line 18 column 34`

Source: [line 18](../trading/order-service/src/test/java/com/replayexchange/trading/service/TradingServiceTest.java#L18).

**Inputs:** `slice`: slice.

**Output:** The result of run `quantity` remainder after division by `25` equals `0` and run `at` is less than `181000`.

**Steps:**

1. Run `quantity` remainder after division by `25` equals `0` and run `at` is less than `181000`.

#### `TradingServiceTest.unnamed function at line 20 column 50`

Source: [line 20](../trading/order-service/src/test/java/com/replayexchange/trading/service/TradingServiceTest.java#L20).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The result of run `slices` with `26`, `25`, `0`, `1000`.

**Steps:**

1. Run `slices` with `26`, `25`, `0`, `1000`.

#### `TradingServiceTest.unnamed function at line 21 column 50`

Source: [line 21](../trading/order-service/src/test/java/com/replayexchange/trading/service/TradingServiceTest.java#L21).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The result of run `slices` with `25`, `25`, `1000`, `1000`.

**Steps:**

1. Run `slices` with `25`, `25`, `1000`, `1000`.

#### `TradingServiceTest.rejectsUnselectedSymbolsFractionalLotsAndOffTickPrices`

Source: [line 24](../trading/order-service/src/test/java/com/replayexchange/trading/service/TradingServiceTest.java#L24).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Arrange the example for rejects unselected symbols fractional lots and off tick prices.
2. Run the named operation and compare its actual values with the expected values. A disagreement fails this check.

#### `TradingServiceTest.unnamed function at line 48 column 9`

Source: [line 48](../trading/order-service/src/test/java/com/replayexchange/trading/service/TradingServiceTest.java#L48).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The result of run `validate` with create `TradingOrder` with `Sa`, `OTHER`, `1`, `25`, `NEW`, no value, `MARKET`, no value, no value, `DAY`, no value, `context`, no.

**Steps:**

1. Run `validate` with create `TradingOrder` with `Sa`, `OTHER`, `1`, `25`, `NEW`, no value, `MARKET`, no value, no value, `DAY`, no value, `context`, no.

#### `TradingServiceTest.unnamed function at line 56 column 9`

Source: [line 56](../trading/order-service/src/test/java/com/replayexchange/trading/service/TradingServiceTest.java#L56).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The result of run `validate` with create `TradingOrder` with `Sa`, `TCS`, `1`, `26`, `NEW`, no value, `MARKET`, no value, no value, `DAY`, no value, `context`, no.

**Steps:**

1. Run `validate` with create `TradingOrder` with `Sa`, `TCS`, `1`, `26`, `NEW`, no value, `MARKET`, no value, no value, `DAY`, no value, `context`, no.

#### `TradingServiceTest.unnamed function at line 64 column 9`

Source: [line 64](../trading/order-service/src/test/java/com/replayexchange/trading/service/TradingServiceTest.java#L64).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The result of run `validate` with create `TradingOrder` with `Sa`, `TCS`, `1`, `25`, `NEW`, no value, `LIMIT`, create `BigDecimal` with `100.01`, no value, `DAY`, no value, `context`, no.

**Steps:**

1. Run `validate` with create `TradingOrder` with `Sa`, `TCS`, `1`, `25`, `NEW`, no value, `LIMIT`, create `BigDecimal` with `100.01`, no value, `DAY`, no value, `context`, no.

#### `TradingServiceTest.unnamed function at line 83 column 41`

Source: [line 83](../trading/order-service/src/test/java/com/replayexchange/trading/service/TradingServiceTest.java#L83).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The result of run `validate` with `valid`, `context`, no.

**Steps:**

1. Run `validate` with `valid`, `context`, no.

### `trading/order-service/src/test/java/com/replayexchange/trading/service/TwapSubmissionTest.java`

[Open file](../trading/order-service/src/test/java/com/replayexchange/trading/service/TwapSubmissionTest.java)

Named definitions:

- `TwapSubmissionTest` (line 18): Follow planned quantities all the way to the outgoing order fields without a real exchange.

#### `TwapSubmissionTest.sendsOnlyEachSliceAndNeverRepeatsTheParentTotal`

Source: [line 19](../trading/order-service/src/test/java/com/replayexchange/trading/service/TwapSubmissionTest.java#L19).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate value; the steps above describe any changes or messages.

**Steps:**

1. Build the sends only each slice and never repeats the parent total display from the supplied values.

#### `TwapSubmissionTest.unnamed function at line 27 column 54`

Source: [line 27](../trading/order-service/src/test/java/com/replayexchange/trading/service/TwapSubmissionTest.java#L27).

**Inputs:** `exchange`: exchange.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Prepare `body` from run `getBytes` with `StandardCharsets` → `UTF_8`.
2. Run `sendResponseHeaders` with `200`, `body` → `length`.
3. Run `write` with `body`.

#### `TwapSubmissionTest.unnamed function at line 37 column 67`

Source: [line 37](../trading/order-service/src/test/java/com/replayexchange/trading/service/TwapSubmissionTest.java#L37).

**Inputs:** `invocation`: invocation.

**Output:** The value produced by the described operation.

**Steps:**

1. Run `add` with run `getArgument` with `0`.
2. Return a collection containing `id`, `child-` plus run `size`.

#### `TwapSubmissionTest.unnamed function at line 54 column 65`

Source: [line 54](../trading/order-service/src/test/java/com/replayexchange/trading/service/TwapSubmissionTest.java#L54).

**Inputs:** `request`: request.

**Output:** The result of read `38` from run `tags`.

**Steps:**

1. Read `38` from run `tags`.

#### `TwapSubmissionTest.unnamed function at line 55 column 49`

Source: [line 55](../trading/order-service/src/test/java/com/replayexchange/trading/service/TwapSubmissionTest.java#L55).

**Inputs:** `request`: request.

**Output:** The result of run `parseLong` with read `38` from run `tags`.

**Steps:**

1. Run `parseLong` with read `38` from run `tags`.

#### `TwapSubmissionTest.unnamed function at line 59 column 52`

Source: [line 59](../trading/order-service/src/test/java/com/replayexchange/trading/service/TwapSubmissionTest.java#L59).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The result of run `start` with create `TradingService.TwapRequest` with `order`, `0`, `181000`.

**Steps:**

1. Run `start` with create `TradingService.TwapRequest` with `order`, `0`, `181000`.

#### `TwapSubmissionTest.unnamed function at line 60 column 52`

Source: [line 60](../trading/order-service/src/test/java/com/replayexchange/trading/service/TwapSubmissionTest.java#L60).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The result of run `start` with create `TradingService.TwapRequest` with `order`, `130000`, `500001`.

**Steps:**

1. Run `start` with create `TradingService.TwapRequest` with `order`, `130000`, `500001`.

### `trading/pom.xml`

[Open file](../trading/pom.xml)

Settings or presentation for pom.

No handwritten classes or functions.

### `trading/README.md`

[Open file](../trading/README.md)

Business purpose, scope, connections and usage.

No handwritten classes or functions.

### `ui/index.html`

[Open file](../ui/index.html)

Settings or presentation for index.

No handwritten classes or functions.

### `ui/package-lock.json`

[Open file](../ui/package-lock.json)

Settings or presentation for package-lock.

No handwritten classes or functions.

### `ui/package.json`

[Open file](../ui/package.json)

Settings or presentation for package.

No handwritten classes or functions.

### `ui/README.md`

[Open file](../ui/README.md)

Business purpose, scope, connections and usage.

No handwritten classes or functions.

### `ui/src/App.tsx`

[Open file](../ui/src/App.tsx)

#### `App`

Source: [line 11](../ui/src/App.tsx#L11).

**Inputs:** `isPreview`: is preview.

**Output:** The displayed element and its supplied actions.

**Steps:**

1. Build the app display with Design preview, Open connected workspace.

#### `unnamed function at line 22 column 13`

Source: [line 22](../ui/src/App.tsx#L22).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Set `document` → `title` to `${view[0].toUpperCase() + view.slice(1)} | Replay Exchange`.

#### `unnamed function at line 25 column 31`

Source: [line 25](../ui/src/App.tsx#L25).

**Inputs:** `state`: state.

**Output:** The result of `state` → `status`.

**Steps:**

1. `state` → `status`.

#### `unnamed function at line 45 column 15`

Source: [line 45](../ui/src/App.tsx#L45).

**Inputs:** `item`: item.

**Output:** The displayed controls.

**Steps:**

1. The visible controls described by this function.

### `ui/src/fix-monitor/CopyFeedback.test.tsx`

[Open file](../ui/src/fix-monitor/CopyFeedback.test.tsx)

#### `unnamed function at line 5 column 79`

Source: [line 5](../ui/src/fix-monitor/CopyFeedback.test.tsx#L5).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Run `vi.useFakeTimers`.
2. Prepare `writeText` from run `vi.fn().mockResolvedValue` with `undefined`.
3. Run `Object.defineProperty` with `navigator`, `clipboard`, the grouped values `configurable`: yes, `value`: the grouped values `writeText`.
4. Prepare `hint` from `This order ID can be searched on the order verification dashboard`.
5. Run `render` with the visible controls described by this function.
6. Run `expect(screen.queryByText(hint)).not.toBeInTheDocument`.
7. Run `act` with the event function documented separately below.
8. Run `expect(writeText).toHaveBeenCalledWith` with `153`.
9. Run `expect(screen.getByRole("status")).toHaveTextContent` with `hint`.
10. Run `act` with the event function documented separately below.
11. Run `expect(screen.getByRole("status")).toBeEmptyDOMElement`.
12. Run `vi.useRealTimers`.

#### `unnamed function at line 16 column 13`

Source: [line 16](../ui/src/fix-monitor/CopyFeedback.test.tsx#L16).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Run `fireEvent.click` with run `screen.getByRole` with `button`, the grouped values `name`: `Copy Order ID`.

#### `unnamed function at line 21 column 7`

Source: [line 21](../ui/src/fix-monitor/CopyFeedback.test.tsx#L21).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Run `vi.advanceTimersByTime` with `4000`.

### `ui/src/fix-monitor/ExecutionPriceChart.test.tsx`

[Open file](../ui/src/fix-monitor/ExecutionPriceChart.test.tsx)

#### `unnamed function at line 5 column 93`

Source: [line 5](../ui/src/fix-monitor/ExecutionPriceChart.test.tsx#L5).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Prepare `base` from the grouped values `simTimeMs`: `1796356410000`, `lastQty`: `20`.
2. Prepare `{ container }` from run `render` with the visible controls described by this function.
3. Prepare `points` from run `container.querySelectorAll` with `circle`.
4. Run `expect(points).toHaveLength` with `2`.
5. Run `expect(points[0].getAttribute("cx")).toBe` with run `points[1].getAttribute` with `cx`.
6. Run `expect(points[0].getAttribute("cy")).not.toBe` with run `points[1].getAttribute` with `cy`.
7. Run `expect(screen.getByText(/ExecID 71 ·/)).toBeInTheDocument`.
8. Run `expect(screen.getByText(/ExecID 72 ·/)).toBeInTheDocument`.
9. Run `expect(container.querySelectorAll("rect")).toHaveLength` with `2`.

### `ui/src/fix-monitor/ExecutionPriceChart.tsx`

[Open file](../ui/src/fix-monitor/ExecutionPriceChart.tsx)

#### `ExecutionPriceChart`

Source: [line 5](../ui/src/fix-monitor/ExecutionPriceChart.tsx#L5).

**Inputs:** `fills`: fills.

**Output:** The displayed element and its supplied actions.

**Steps:**

1. Build the execution price chart display from the supplied values.

#### `unnamed function at line 9 column 13`

Source: [line 9](../ui/src/fix-monitor/ExecutionPriceChart.tsx#L9).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The value produced by the described operation.

**Steps:**

1. Prepare `element` from `containerRef` → `current`.
2. When not `element`: Finish this operation without a separate value.
3. Prepare `observer` from `new ResizeObserver(([entry]) => setChartWidth(Math.max(280, entry.contentRect.width)), )`.
4. Run `observer.observe` with `element`.
5. Return the event function documented separately below.

#### `unnamed function at line 12 column 41`

Source: [line 12](../ui/src/fix-monitor/ExecutionPriceChart.tsx#L12).

**Inputs:** `[entry]`: [entry].

**Output:** The result of update chart width to run `Math.max` with `280`, `entry` → `contentRect` → `width`.

**Steps:**

1. Update chart width to run `Math.max` with `280`, `entry` → `contentRect` → `width`.

#### `unnamed function at line 16 column 12`

Source: [line 16](../ui/src/fix-monitor/ExecutionPriceChart.tsx#L16).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The result of run `observer.disconnect`.

**Steps:**

1. Run `observer.disconnect`.

#### `unnamed function at line 19 column 5`

Source: [line 19](../ui/src/fix-monitor/ExecutionPriceChart.tsx#L19).

**Inputs:** `a`: a; `b`: b.

**Output:** The result of `a` → `simTimeMs` minus `b` → `simTimeMs` or `a` → `sequence` minus `b` → `sequence`.

**Steps:**

1. `a` → `simTimeMs` minus `b` → `simTimeMs` or `a` → `sequence` minus `b` → `sequence`.

#### `unnamed function at line 26 column 29`

Source: [line 26](../ui/src/fix-monitor/ExecutionPriceChart.tsx#L26).

**Inputs:** `fill`: fill.

**Output:** The result of `fill` → `lastPx` divided by `100`.

**Steps:**

1. `fill` → `lastPx` divided by `100`.

#### `x`

Source: [line 32](../ui/src/fix-monitor/ExecutionPriceChart.tsx#L32).

**Inputs:** `timestamp`: timestamp.

**Output:** The result of `36` plus `timestamp` minus `lowerTime` divided by `upperTime` minus `lowerTime` times `chartWidth` minus `116`.

**Steps:**

1. `36` plus `timestamp` minus `lowerTime` divided by `upperTime` minus `lowerTime` times `chartWidth` minus `116`.

#### `y`

Source: [line 35](../ui/src/fix-monitor/ExecutionPriceChart.tsx#L35).

**Inputs:** `price`: price.

**Output:** The result of `250` minus `price` minus `min` divided by `max` minus `min` times `224`.

**Steps:**

1. `250` minus `price` minus `min` divided by `max` minus `min` times `224`.

#### `unnamed function at line 36 column 44`

Source: [line 36](../ui/src/fix-monitor/ExecutionPriceChart.tsx#L36).

**Inputs:** `fill`: fill.

**Output:** The result of `fill` → `lastQty`.

**Steps:**

1. `fill` → `lastQty`.

#### `unnamed function at line 45 column 30`

Source: [line 45](../ui/src/fix-monitor/ExecutionPriceChart.tsx#L45).

**Inputs:** `index`: index.

**Output:** The value produced by the described operation.

**Steps:**

1. Prepare `price` from `min` plus `max` minus `min` times `index` divided by `4`.
2. Return the visible controls described by this function.

#### `unnamed function at line 64 column 18`

Source: [line 64](../ui/src/fix-monitor/ExecutionPriceChart.tsx#L64).

**Inputs:** `fill`: fill.

**Output:** The result of `${x(fill.simTimeMs)},${y(fill.lastPx / 100)}`.

**Steps:**

1. `${x(fill.simTimeMs)},${y(fill.lastPx / 100)}`.

#### `unnamed function at line 70 column 21`

Source: [line 70](../ui/src/fix-monitor/ExecutionPriceChart.tsx#L70).

**Inputs:** `fill`: fill.

**Output:** The result of the visible controls described by this function.

**Steps:**

1. The visible controls described by this function.

#### `unnamed function at line 92 column 63`

Source: [line 92](../ui/src/fix-monitor/ExecutionPriceChart.tsx#L92).

**Inputs:** `index`: index.

**Output:** The value produced by the described operation.

**Steps:**

1. Prepare `timestamp` from `lowerTime` plus `upperTime` minus `lowerTime` times `index` divided by `4`.
2. Return the visible controls described by this function.

### `ui/src/fix-monitor/FixMonitor.test.tsx`

[Open file](../ui/src/fix-monitor/FixMonitor.test.tsx)

#### `unnamed function at line 6 column 30`

Source: [line 6](../ui/src/fix-monitor/FixMonitor.test.tsx#L6).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The result of the grouped values `request`: run `vi.fn`.

**Steps:**

1. The grouped values `request`: run `vi.fn`.

#### `unnamed function at line 7 column 40`

Source: [line 7](../ui/src/fix-monitor/FixMonitor.test.tsx#L7).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The result of the grouped values `MarketChart`: the event function documented separately below.

**Steps:**

1. The grouped values `MarketChart`: the event function documented separately below.

#### `MarketChart`

Source: [line 7](../ui/src/fix-monitor/FixMonitor.test.tsx#L7).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The result of no value.

**Steps:**

1. No value.

#### `unnamed function at line 8 column 43`

Source: [line 8](../ui/src/fix-monitor/FixMonitor.test.tsx#L8).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The result of the grouped values `DataTable`: the event function documented separately below.

**Steps:**

1. The grouped values `DataTable`: the event function documented separately below.

#### `DataTable`

Source: [line 9](../ui/src/fix-monitor/FixMonitor.test.tsx#L9).

**Inputs:** `data`: data; `columns`: columns; `onRow`: on row; `label`: label.

**Output:** The result of the visible controls described by this function.

**Steps:**

1. The visible controls described by this function.

#### `unnamed function at line 12 column 19`

Source: [line 12](../ui/src/fix-monitor/FixMonitor.test.tsx#L12).

**Inputs:** `row`: row; `index`: index.

**Output:** The result of the visible controls described by this function.

**Steps:**

1. The visible controls described by this function.

#### `unnamed function at line 13 column 36`

Source: [line 13](../ui/src/fix-monitor/FixMonitor.test.tsx#L13).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The result of run `onRow` with `row`.

**Steps:**

1. Run `onRow` with `row`.

#### `unnamed function at line 14 column 26`

Source: [line 14](../ui/src/fix-monitor/FixMonitor.test.tsx#L14).

**Inputs:** `column`: column; `columnIndex`: column index.

**Output:** The result of the visible controls described by this function.

**Steps:**

1. The visible controls described by this function.

#### `unnamed function at line 25 column 33`

Source: [line 25](../ui/src/fix-monitor/FixMonitor.test.tsx#L25).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Run `it` with `clears incompatible rows immediately and never opens execution drawers`, the event function documented separately below.

#### `unnamed function at line 26 column 80`

Source: [line 26](../ui/src/fix-monitor/FixMonitor.test.tsx#L26).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Run `useWorkspace.getState().set` with the grouped values `sessions`: the grouped values the grouped values `id`: `1`, `configuration`: the grouped values `name`: `Sa`, `telemetry`: the grouped values , `counters`: the grouped values .
2. Prepare `event` from the grouped values `orderId`: `12`, `execId`: `7`, `simTimeMs`: `1`, `execType`: `70`, `ordStatus`: `50`, `lastQty`: `1`, `lastPx`: `10000`, `cumQty`: `1`, `leavesQty`: `0`, `avgPx`: `10000`.
3. Run `vi.mocked(request).mockResolvedValueOnce` with the grouped values `items`: the grouped values the grouped values `state`: `event`, `metadata`: the grouped values `symbol`: `TCS`, `side`: `1`, `total`: `1`.
4. Run `render` with the visible controls described by this function.
5. Run `fireEvent.click` with run `screen.getByText` with `Sa`.
6. Run `waitFor` with the event function documented separately below.
7. Run `vi.mocked(request).mockResolvedValueOnce` with the grouped values `items`: the grouped values `event`, `total`: `1`.
8. Run `fireEvent.mouseDown` with run `screen.getByRole` with `tab`, the grouped values `name`: `Executions`, the grouped values `button`: `0`, `ctrlKey`: no.
9. Run `waitFor` with the event function documented separately below.
10. Run `fireEvent.click` with run `screen.getByRole("table", { name: "executions" }).querySelector` with `tr`.
11. Run `expect(screen.queryByRole("dialog")).not.toBeInTheDocument`.
12. Run `vi.mocked(request).mockImplementation` with the event function documented separately below.
13. Run `fireEvent.mouseDown` with run `screen.getByRole` with `tab`, the grouped values `name`: `Orders`, the grouped values `button`: `0`, `ctrlKey`: no.
14. Run `expect(
      screen
        .getByRole("table", { name: "Session orders" })
        .querySelectorAll("tr"),
    ).toHaveLength` with `0`.
15. Run `vi.mocked(request).mockResolvedValueOnce` with the grouped values `items`: the grouped values the grouped values `raw`: `8=FIX.4.4|35=0|`, `seqNum`: `1`, `simTimeMs`: `1`, `total`: `1`.
16. Run `fireEvent.mouseDown` with run `screen.getByRole` with `tab`, the grouped values `name`: `Session messages`, the grouped values `button`: `0`, `ctrlKey`: no.
17. Run `waitFor` with the event function documented separately below.
18. Run `fireEvent.click` with run `screen.getByText` with `8=FIX.4.4|35=0|`.
19. Run `expect(screen.queryByRole("dialog")).not.toBeInTheDocument`.

#### `unnamed function at line 55 column 19`

Source: [line 55](../ui/src/fix-monitor/FixMonitor.test.tsx#L55).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The result of run `expect(.

**Steps:**

1. Run `expect(
        screen.getByRole("table", { name: "Session orders" }).textContent,
      ).toContain` with `TCS`.

#### `unnamed function at line 65 column 19`

Source: [line 65](../ui/src/fix-monitor/FixMonitor.test.tsx#L65).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The result of run `expect(.

**Steps:**

1. Run `expect(
        screen
          .getByRole("table", { name: "executions" })
          .querySelectorAll("tr"),
      ).toHaveLength` with `1`.

#### `unnamed function at line 76 column 43`

Source: [line 76](../ui/src/fix-monitor/FixMonitor.test.tsx#L76).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The result of `new Promise(() => {})`.

**Steps:**

1. `new Promise(() => {})`.

#### `unnamed function at line 76 column 61`

Source: [line 76](../ui/src/fix-monitor/FixMonitor.test.tsx#L76).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Take no action; this is the default implementation.

#### `unnamed function at line 94 column 19`

Source: [line 94](../ui/src/fix-monitor/FixMonitor.test.tsx#L94).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The result of run `expect(.

**Steps:**

1. Run `expect(
        screen.getByRole("button", { name: "Copy FIX Message" }),
      ).toBeInTheDocument`.

### `ui/src/fix-monitor/FixMonitor.tsx`

[Open file](../ui/src/fix-monitor/FixMonitor.tsx)

Named definitions:

- `Message` (line 32): A named set of fields or actions.

#### `value`

Source: [line 33](../ui/src/fix-monitor/FixMonitor.tsx#L33).

**Inputs:** `item`: item.

**Output:** The result of `—` when `item` equals `undefined` or `item` equals no value or `item` equals ``; otherwise run `String` with `item`.

**Steps:**

1. `—` when `item` equals `undefined` or `item` equals no value or `item` equals ``; otherwise run `String` with `item`.

#### `FixMonitor`

Source: [line 36](../ui/src/fix-monitor/FixMonitor.tsx#L36).

**Inputs:** `isPreview`: is preview.

**Output:** The displayed element and its supplied actions.

**Steps:**

1. Build the FIX Dashboard display with Not reported, FIX Dashboard, Search results, FIX sessions, All statuses, Both sides, Sell.

#### `unnamed function at line 39 column 33`

Source: [line 39](../ui/src/fix-monitor/FixMonitor.tsx#L39).

**Inputs:** `state`: state.

**Output:** The result of `state` → `sessions`.

**Steps:**

1. `state` → `sessions`.

#### `unnamed function at line 40 column 35`

Source: [line 40](../ui/src/fix-monitor/FixMonitor.tsx#L40).

**Inputs:** `state`: state.

**Output:** The result of `state` → `fixConnection`.

**Steps:**

1. `state` → `fixConnection`.

#### `unnamed function at line 54 column 41`

Source: [line 54](../ui/src/fix-monitor/FixMonitor.tsx#L54).

**Inputs:** `item`: item.

**Output:** The result of `item` → `id` equals `sessionId`.

**Steps:**

1. `item` → `id` equals `sessionId`.

#### `unnamed function at line 56 column 13`

Source: [line 56](../ui/src/fix-monitor/FixMonitor.tsx#L56).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The displayed controls.

**Steps:**

1. When `sessionId` equals no value or `order` or `isPreview`: Finish this operation without a separate value.
2. Prepare `controller` from `new AbortController()`.
3. Prepare `isDisposed` from no.
4. Prepare `timer` from the supplied value.
5. Prepare `refresh` from the event function documented separately below.
6. Update page to the grouped values `items`: the grouped values , `total`: `0`, `offset`: `0`, `limit`: `100`.
7. Void refresh().
8. Return the event function documented separately below.

#### `refresh`

Source: [line 61](../ui/src/fix-monitor/FixMonitor.tsx#L61).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Build the refresh display from the supplied values.

#### `unnamed function at line 88 column 12`

Source: [line 88](../ui/src/fix-monitor/FixMonitor.tsx#L88).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Set `isDisposed` to yes.
2. Run `controller.abort`.
3. Run `clearTimeout` with `timer`.

#### `search`

Source: [line 94](../ui/src/fix-monitor/FixMonitor.tsx#L94).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The displayed element and its supplied actions.

**Steps:**

1. Build the search display from the supplied values.

#### `accessorFn`

Source: [line 113](../ui/src/fix-monitor/FixMonitor.tsx#L113).

**Inputs:** `row`: row.

**Output:** The result of `row` → `raw`.

**Steps:**

1. `row` → `configuration` → `name`.

#### `cell`

Source: [line 114](../ui/src/fix-monitor/FixMonitor.tsx#L114).

**Inputs:** `row`: row.

**Output:** The displayed element and its supplied actions.

**Steps:**

1. Build the cell display from the supplied values.

#### `accessorFn`

Source: [line 131](../ui/src/fix-monitor/FixMonitor.tsx#L131).

**Inputs:** `row`: row.

**Output:** The result of `row` → `raw`.

**Steps:**

1. The item at `fix-version` in `row` → `configuration`.

#### `cell`

Source: [line 132](../ui/src/fix-monitor/FixMonitor.tsx#L132).

**Inputs:** `row`: row.

**Output:** The displayed element and its supplied actions.

**Steps:**

1. Build the cell display from the supplied values.

#### `accessorFn`

Source: [line 138](../ui/src/fix-monitor/FixMonitor.tsx#L138).

**Inputs:** `row`: row.

**Output:** The result of `row` → `raw`.

**Steps:**

1. `row` → `telemetry` → `state`.

#### `cell`

Source: [line 139](../ui/src/fix-monitor/FixMonitor.tsx#L139).

**Inputs:** `row`: row.

**Output:** The displayed element and its supplied actions.

**Steps:**

1. Build the cell display from the supplied values.

#### `accessorFn`

Source: [line 153](../ui/src/fix-monitor/FixMonitor.tsx#L153).

**Inputs:** `row`: row.

**Output:** The result of `row` → `raw`.

**Steps:**

1. `${row.telemetry.inSeqNum ?? ""} / ${row.telemetry.outSeqNum ?? ""}`.

#### `cell`

Source: [line 155](../ui/src/fix-monitor/FixMonitor.tsx#L155).

**Inputs:** `row`: row.

**Output:** The displayed element and its supplied actions.

**Steps:**

1. Build the cell display from the supplied values.

#### `accessorFn`

Source: [line 164](../ui/src/fix-monitor/FixMonitor.tsx#L164).

**Inputs:** `row`: row.

**Output:** The result of `row` → `raw`.

**Steps:**

1. Run `Number` with the item at `heartbeat-s` in `row` → `configuration`.

#### `cell`

Source: [line 165](../ui/src/fix-monitor/FixMonitor.tsx#L165).

**Inputs:** `row`: row.

**Output:** The displayed element and its supplied actions.

**Steps:**

1. Build the cell display from the supplied values.

#### `accessorFn`

Source: [line 173](../ui/src/fix-monitor/FixMonitor.tsx#L173).

**Inputs:** `row`: row.

**Output:** The result of `row` → `raw`.

**Steps:**

1. Run `time` with run `Number` with `row` → `telemetry` → `lastActivity`, yes when `row` → `telemetry` → `lastActivity`; otherwise ``.

#### `cell`

Source: [line 177](../ui/src/fix-monitor/FixMonitor.tsx#L177).

**Inputs:** `row`: row.

**Output:** The displayed element and its supplied actions.

**Steps:**

1. Build the cell display from the supplied values.

#### `unnamed function at line 182 column 65`

Source: [line 182](../ui/src/fix-monitor/FixMonitor.tsx#L182).

**Inputs:** `key`: key.

**Output:** The displayed controls.

**Steps:**

1. The grouped values `header`: run `key[0].toUpperCase` plus run `key.slice` with `1`, `id`: `key`, `accessorFn`: the event function documented separately below, `cell`: the event function documented separately below.

#### `accessorFn`

Source: [line 185](../ui/src/fix-monitor/FixMonitor.tsx#L185).

**Inputs:** `row`: row.

**Output:** The result of `row` → `raw`.

**Steps:**

1. The item at `key` in `row` → `counters` or, if missing, `0`.

#### `cell`

Source: [line 186](../ui/src/fix-monitor/FixMonitor.tsx#L186).

**Inputs:** `row`: row.

**Output:** The displayed element and its supplied actions.

**Steps:**

1. Build the cell display from the supplied values.

#### `accessorFn`

Source: [line 196](../ui/src/fix-monitor/FixMonitor.tsx#L196).

**Inputs:** `row`: row.

**Output:** The result of `row` → `raw`.

**Steps:**

1. `` when `row` → `schedule` → `isPending`; otherwise `row` → `state` → `orderId`.

#### `cell`

Source: [line 197](../ui/src/fix-monitor/FixMonitor.tsx#L197).

**Inputs:** `row`: row.

**Output:** The displayed element and its supplied actions.

**Steps:**

1. Build the cell display from the supplied values.

#### `accessorFn`

Source: [line 209](../ui/src/fix-monitor/FixMonitor.tsx#L209).

**Inputs:** `row`: row.

**Output:** The result of `row` → `raw`.

**Steps:**

1. `row` → `schedule` → `status` when `row` → `schedule` → `isPending`; otherwise run `statusName` with `row` → `state` → `ordStatus`.

#### `cell`

Source: [line 213](../ui/src/fix-monitor/FixMonitor.tsx#L213).

**Inputs:** `row`: row.

**Output:** The displayed element and its supplied actions.

**Steps:**

1. Build the cell display from the supplied values.

#### `accessorFn`

Source: [line 231](../ui/src/fix-monitor/FixMonitor.tsx#L231).

**Inputs:** `row`: row.

**Output:** The result of `row` → `raw`.

**Steps:**

1. `row` → `metadata` → `clOrdId` or, if missing, `row` → `state` → `clOrdIdHash`.

#### `cell`

Source: [line 232](../ui/src/fix-monitor/FixMonitor.tsx#L232).

**Inputs:** `row`: row.

**Output:** The displayed element and its supplied actions.

**Steps:**

1. Build the cell display from the supplied values.

#### `accessorFn`

Source: [line 237](../ui/src/fix-monitor/FixMonitor.tsx#L237).

**Inputs:** `row`: row.

**Output:** The result of `row` → `raw`.

**Steps:**

1. `row` → `metadata` → `symbol`.

#### `cell`

Source: [line 238](../ui/src/fix-monitor/FixMonitor.tsx#L238).

**Inputs:** `row`: row.

**Output:** The displayed element and its supplied actions.

**Steps:**

1. Build the cell display from the supplied values.

#### `accessorFn`

Source: [line 242](../ui/src/fix-monitor/FixMonitor.tsx#L242).

**Inputs:** `row`: row.

**Output:** The result of `row` → `raw`.

**Steps:**

1. `Buy` when run `String` with `row` → `metadata` → `side` equals `1`; otherwise `Sell` when run `String` with `row` → `metadata` → `side` equals `2`; otherwise ``.

#### `cell`

Source: [line 248](../ui/src/fix-monitor/FixMonitor.tsx#L248).

**Inputs:** `row`: row.

**Output:** The displayed element and its supplied actions.

**Steps:**

1. Build the cell display from the supplied values.

#### `accessorFn`

Source: [line 266](../ui/src/fix-monitor/FixMonitor.tsx#L266).

**Inputs:** `row`: row.

**Output:** The result of `row` → `raw`.

**Steps:**

1. `${row.metadata?.ordType ?? ""} / ${row.metadata?.tif ?? ""}`.

#### `cell`

Source: [line 268](../ui/src/fix-monitor/FixMonitor.tsx#L268).

**Inputs:** `row`: row.

**Output:** The displayed element and its supplied actions.

**Steps:**

1. Build the cell display from the supplied values.

#### `accessorFn`

Source: [line 275](../ui/src/fix-monitor/FixMonitor.tsx#L275).

**Inputs:** `row`: row.

**Output:** The result of `row` → `raw`.

**Steps:**

1. `row` → `metadata` → `execInst` or, if missing, `None`.

#### `cell`

Source: [line 276](../ui/src/fix-monitor/FixMonitor.tsx#L276).

**Inputs:** `row`: row.

**Output:** The displayed element and its supplied actions.

**Steps:**

1. Build the cell display from the supplied values.

#### `accessorFn`

Source: [line 280](../ui/src/fix-monitor/FixMonitor.tsx#L280).

**Inputs:** `row`: row.

**Output:** The result of `row` → `raw`.

**Steps:**

1. Run `Number` with `row` → `metadata` → `qty`.

#### `cell`

Source: [line 281](../ui/src/fix-monitor/FixMonitor.tsx#L281).

**Inputs:** `row`: row.

**Output:** The displayed element and its supplied actions.

**Steps:**

1. Build the cell display from the supplied values.

#### `accessorFn`

Source: [line 285](../ui/src/fix-monitor/FixMonitor.tsx#L285).

**Inputs:** `row`: row.

**Output:** The result of `row` → `raw`.

**Steps:**

1. `` when `row` → `metadata` → `price` equals no value; otherwise run `Number` with `row` → `metadata` → `price` divided by `100`.

#### `cell`

Source: [line 287](../ui/src/fix-monitor/FixMonitor.tsx#L287).

**Inputs:** `row`: row.

**Output:** The displayed element and its supplied actions.

**Steps:**

1. Build the cell display from the supplied values.

#### `accessorFn`

Source: [line 294](../ui/src/fix-monitor/FixMonitor.tsx#L294).

**Inputs:** `row`: row.

**Output:** The result of `row` → `raw`.

**Steps:**

1. `row` → `state` → `cumQty`.

#### `cell`

Source: [line 295](../ui/src/fix-monitor/FixMonitor.tsx#L295).

**Inputs:** `row`: row.

**Output:** The displayed element and its supplied actions.

**Steps:**

1. Build the cell display from the supplied values.

#### `accessorFn`

Source: [line 299](../ui/src/fix-monitor/FixMonitor.tsx#L299).

**Inputs:** `row`: row.

**Output:** The result of `row` → `raw`.

**Steps:**

1. `row` → `state` → `leavesQty`.

#### `cell`

Source: [line 300](../ui/src/fix-monitor/FixMonitor.tsx#L300).

**Inputs:** `row`: row.

**Output:** The displayed element and its supplied actions.

**Steps:**

1. Build the cell display from the supplied values.

#### `accessorFn`

Source: [line 304](../ui/src/fix-monitor/FixMonitor.tsx#L304).

**Inputs:** `row`: row.

**Output:** The result of `row` → `raw`.

**Steps:**

1. `row` → `state` → `avgPx` divided by `100` when `row` → `state` → `cumQty`; otherwise ``.

#### `cell`

Source: [line 305](../ui/src/fix-monitor/FixMonitor.tsx#L305).

**Inputs:** `row`: row.

**Output:** The displayed element and its supplied actions.

**Steps:**

1. Build the cell display from the supplied values.

#### `accessorFn`

Source: [line 310](../ui/src/fix-monitor/FixMonitor.tsx#L310).

**Inputs:** `row`: row.

**Output:** The result of `row` → `raw`.

**Steps:**

1. Run `time` with `row` → `state` → `simTimeMs`, yes.

#### `cell`

Source: [line 311](../ui/src/fix-monitor/FixMonitor.tsx#L311).

**Inputs:** `row`: row.

**Output:** The displayed element and its supplied actions.

**Steps:**

1. Build the cell display from the supplied values.

#### `accessorFn`

Source: [line 319](../ui/src/fix-monitor/FixMonitor.tsx#L319).

**Inputs:** `row`: row.

**Output:** The result of `row` → `raw`.

**Steps:**

1. Run `executionName` with `row` → `execType`.

#### `cell`

Source: [line 320](../ui/src/fix-monitor/FixMonitor.tsx#L320).

**Inputs:** `row`: row.

**Output:** The displayed element and its supplied actions.

**Steps:**

1. Build the cell display from the supplied values.

#### `accessorFn`

Source: [line 325](../ui/src/fix-monitor/FixMonitor.tsx#L325).

**Inputs:** `row`: row.

**Output:** The result of `row` → `raw`.

**Steps:**

1. `row` → `lastPx` divided by `100` when `row` → `lastQty`; otherwise ``.

#### `cell`

Source: [line 326](../ui/src/fix-monitor/FixMonitor.tsx#L326).

**Inputs:** `row`: row.

**Output:** The displayed element and its supplied actions.

**Steps:**

1. Build the cell display from the supplied values.

#### `accessorFn`

Source: [line 331](../ui/src/fix-monitor/FixMonitor.tsx#L331).

**Inputs:** `row`: row.

**Output:** The result of `row` → `raw`.

**Steps:**

1. Run `statusName` with `row` → `ordStatus`.

#### `cell`

Source: [line 332](../ui/src/fix-monitor/FixMonitor.tsx#L332).

**Inputs:** `row`: row.

**Output:** The displayed element and its supplied actions.

**Steps:**

1. Build the cell display from the supplied values.

#### `accessorFn`

Source: [line 336](../ui/src/fix-monitor/FixMonitor.tsx#L336).

**Inputs:** `row`: row.

**Output:** The result of `row` → `raw`.

**Steps:**

1. Run `time` with `row` → `simTimeMs`, yes.

#### `cell`

Source: [line 337](../ui/src/fix-monitor/FixMonitor.tsx#L337).

**Inputs:** `row`: row.

**Output:** The displayed element and its supplied actions.

**Steps:**

1. Build the cell display from the supplied values.

#### `accessorFn`

Source: [line 344](../ui/src/fix-monitor/FixMonitor.tsx#L344).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The result of `row` → `raw`.

**Steps:**

1. `Not reported`.

#### `cell`

Source: [line 345](../ui/src/fix-monitor/FixMonitor.tsx#L345).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The displayed element and its supplied actions.

**Steps:**

1. Build the cell display from the supplied values.

#### `accessorFn`

Source: [line 353](../ui/src/fix-monitor/FixMonitor.tsx#L353).

**Inputs:** `row`: row.

**Output:** The result of `row` → `raw`.

**Steps:**

1. Run `Number` with `row` → `seqNum`.

#### `cell`

Source: [line 354](../ui/src/fix-monitor/FixMonitor.tsx#L354).

**Inputs:** `row`: row.

**Output:** The displayed element and its supplied actions.

**Steps:**

1. Build the cell display from the supplied values.

#### `accessorFn`

Source: [line 358](../ui/src/fix-monitor/FixMonitor.tsx#L358).

**Inputs:** `row`: row.

**Output:** The result of `row` → `raw`.

**Steps:**

1. `row` → `direction`.

#### `cell`

Source: [line 359](../ui/src/fix-monitor/FixMonitor.tsx#L359).

**Inputs:** `row`: row.

**Output:** The displayed element and its supplied actions.

**Steps:**

1. Build the cell display from the supplied values.

#### `accessorFn`

Source: [line 363](../ui/src/fix-monitor/FixMonitor.tsx#L363).

**Inputs:** `row`: row.

**Output:** The result of `row` → `raw`.

**Steps:**

1. `row` → `msgType`.

#### `cell`

Source: [line 364](../ui/src/fix-monitor/FixMonitor.tsx#L364).

**Inputs:** `row`: row.

**Output:** The displayed element and its supplied actions.

**Steps:**

1. Build the cell display from the supplied values.

#### `accessorFn`

Source: [line 368](../ui/src/fix-monitor/FixMonitor.tsx#L368).

**Inputs:** `row`: row.

**Output:** The result of `row` → `raw`.

**Steps:**

1. Run `time` with run `Number` with `row` → `simTimeMs`, yes.

#### `cell`

Source: [line 369](../ui/src/fix-monitor/FixMonitor.tsx#L369).

**Inputs:** `row`: row.

**Output:** The displayed element and its supplied actions.

**Steps:**

1. Build the cell display from the supplied values.

#### `accessorFn`

Source: [line 373](../ui/src/fix-monitor/FixMonitor.tsx#L373).

**Inputs:** `row`: row.

**Output:** The result of `row` → `raw`.

**Steps:**

1. `row` → `raw`.

#### `cell`

Source: [line 374](../ui/src/fix-monitor/FixMonitor.tsx#L374).

**Inputs:** `row`: row.

**Output:** The displayed element and its supplied actions.

**Steps:**

1. Build the cell display from the supplied values.

#### `openSession`

Source: [line 385](../ui/src/fix-monitor/FixMonitor.tsx#L385).

**Inputs:** `session`: session.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Update session id, results, order, offset, tab.

#### `unnamed function at line 418 column 21`

Source: [line 418](../ui/src/fix-monitor/FixMonitor.tsx#L418).

**Inputs:** `event`: event.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Run `event.preventDefault`.
2. Void search().

#### `unnamed function at line 427 column 23`

Source: [line 427](../ui/src/fix-monitor/FixMonitor.tsx#L427).

**Inputs:** `event`: event.

**Output:** The result of update query to `event` → `target` → `value`.

**Steps:**

1. Update query to `event` → `target` → `value`.

#### `unnamed function at line 450 column 22`

Source: [line 450](../ui/src/fix-monitor/FixMonitor.tsx#L450).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Update session id to no value.
2. Update order to no value.
3. Update results to no value.

#### `unnamed function at line 462 column 26`

Source: [line 462](../ui/src/fix-monitor/FixMonitor.tsx#L462).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Update order to no value.
2. Update results to no value.

#### `unnamed function at line 474 column 32`

Source: [line 474](../ui/src/fix-monitor/FixMonitor.tsx#L474).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The result of update order to no value.

**Steps:**

1. Update order to no value.

#### `unnamed function at line 511 column 19`

Source: [line 511](../ui/src/fix-monitor/FixMonitor.tsx#L511).

**Inputs:** `sum`: sum; `item`: item.

**Output:** The result of `sum` plus `item` → `counters` → `open` or, if missing, `0`.

**Steps:**

1. `sum` plus `item` → `counters` → `open` or, if missing, `0`.

#### `unnamed function at line 520 column 19`

Source: [line 520](../ui/src/fix-monitor/FixMonitor.tsx#L520).

**Inputs:** `sum`: sum; `item`: item.

**Output:** The result of `sum` plus `item` → `counters` → `filled` or, if missing, `0`.

**Steps:**

1. `sum` plus `item` → `counters` → `filled` or, if missing, `0`.

#### `unnamed function at line 529 column 19`

Source: [line 529](../ui/src/fix-monitor/FixMonitor.tsx#L529).

**Inputs:** `sum`: sum; `item`: item.

**Output:** The result of `sum` plus `item` → `counters` → `rejected` or, if missing, `0`.

**Steps:**

1. `sum` plus `item` → `counters` → `rejected` or, if missing, `0`.

#### `unnamed function at line 567 column 28`

Source: [line 567](../ui/src/fix-monitor/FixMonitor.tsx#L567).

**Inputs:** `next`: next.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Update page to the grouped values `items`: the grouped values , `total`: `0`, `offset`: `0`, `limit`: `100`.
2. Update tab to `next`.

#### `unnamed function at line 578 column 21`

Source: [line 578](../ui/src/fix-monitor/FixMonitor.tsx#L578).

**Inputs:** `[key, label]`: [key, label].

**Output:** The displayed controls.

**Steps:**

1. The visible controls described by this function.

#### `unnamed function at line 591 column 19`

Source: [line 591](../ui/src/fix-monitor/FixMonitor.tsx#L591).

**Inputs:** `job`: job.

**Output:** The result of not `job` → `runId` or `job` → `runId` equals `trading` → `context` → `runId`.

**Steps:**

1. Not `job` → `runId` or `job` → `runId` equals `trading` → `context` → `runId`.

#### `unnamed function at line 598 column 30`

Source: [line 598](../ui/src/fix-monitor/FixMonitor.tsx#L598).

**Inputs:** `row`: row.

**Output:** The result of not not `row` → `schedule` → `isPending`.

**Steps:**

1. Not not `row` → `schedule` → `isPending`.

#### `unnamed function at line 599 column 29`

Source: [line 599](../ui/src/fix-monitor/FixMonitor.tsx#L599).

**Inputs:** `row`: row.

**Output:** The result of `scheduled-order` when `row` → `schedule` → `isPending`; otherwise ``.

**Steps:**

1. `scheduled-order` when `row` → `schedule` → `isPending`; otherwise ``.

#### `OrderHistory`

Source: [line 631](../ui/src/fix-monitor/FixMonitor.tsx#L631).

**Inputs:** `order`: order; `isPreview`: is preview.

**Output:** The displayed element and its supplied actions.

**Steps:**

1. Display exchange order journey transitions with copyable order identities and matching fills.

#### `unnamed function at line 640 column 13`

Source: [line 640](../ui/src/fix-monitor/FixMonitor.tsx#L640).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The displayed controls.

**Steps:**

1. When `isPreview`: Finish this operation without a separate value.
2. Prepare `isDisposed` from no.
3. Prepare `timer` from the supplied value.
4. Prepare `refresh` from the event function documented separately below.
5. Void refresh().
6. Return the event function documented separately below.

#### `refresh`

Source: [line 644](../ui/src/fix-monitor/FixMonitor.tsx#L644).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Build the refresh display from the supplied values.

#### `unnamed function at line 660 column 12`

Source: [line 660](../ui/src/fix-monitor/FixMonitor.tsx#L660).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Set `isDisposed` to yes.
2. Run `clearTimeout` with `timer`.

#### `unnamed function at line 666 column 5`

Source: [line 666](../ui/src/fix-monitor/FixMonitor.tsx#L666).

**Inputs:** `record`: record.

**Output:** The result of `record` → `eventType` differs from `undefined`.

**Steps:**

1. `record` → `eventType` differs from `undefined`.

#### `unnamed function at line 669 column 19`

Source: [line 669](../ui/src/fix-monitor/FixMonitor.tsx#L669).

**Inputs:** `event`: event.

**Output:** The result of `event` → `eventType` differs from `7`.

**Steps:**

1. `event` → `eventType` differs from `7`.

#### `unnamed function at line 672 column 5`

Source: [line 672](../ui/src/fix-monitor/FixMonitor.tsx#L672).

**Inputs:** `event`: event.

**Output:** The result of `event` → `eventType` equals `2` and `event` → `lastQty` is greater than `0`.

**Steps:**

1. `event` → `eventType` equals `2` and `event` → `lastQty` is greater than `0`.

#### `unnamed function at line 713 column 25`

Source: [line 713](../ui/src/fix-monitor/FixMonitor.tsx#L713).

**Inputs:** `record`: record; `index`: index.

**Output:** The displayed controls.

**Steps:**

1. Prepare `kind` from `Rejection` when `record` → `eventType` equals `7`; otherwise the item at `record` → `execType` in the grouped values `48`: `Arrival`, `53`: `Modification`, `56`: `Rejection`, `52`: `Cancellation`, `70`: `Fill`, `67`: `Expiry`, `73`: `Status`, `68`: `Restatement` or, if missing, run `executionName` with `record` → `execType`.
2. Prepare `tone` from `green` when `kind` equals `Fill`; otherwise `red` when `kind` equals `Rejection`; otherwise `amber` when `kind` equals `Modification`; otherwise `blue` when `kind` equals `Arrival`; otherwise `neutral`.
3. Prepare `identity` from run `String` with `record` → `orderId` when `record` → `orderId` is at least `0`; otherwise run `String` with `order` → `metadata` → `clOrdId` or, if missing, `record` → `clOrdIdHash`.
4. Return the visible controls described by this function.

#### `CopyOrderId`

Source: [line 819](../ui/src/fix-monitor/FixMonitor.tsx#L819).

**Inputs:** `identity`: identity.

**Output:** The displayed element and its supplied actions.

**Steps:**

1. Copy an order identity and display the verification hint only after a successful copy.

### `ui/src/fix-monitor/sessionOrders.test.ts`

[Open file](../ui/src/fix-monitor/sessionOrders.test.ts)

#### `unnamed function at line 5 column 95`

Source: [line 5](../ui/src/fix-monitor/sessionOrders.test.ts#L5).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Prepare `job` from the grouped values `id`: `job`, `status`: `SCHEDULED`, `error`: ``, `submittedQuantity`: `0`, `children`: the grouped values , `slices`: the grouped values the grouped values `at`: `1000`, `quantity`: `75`, the grouped values `at`: `61000`, `quantity`: `50`, `order`: the grouped values `session`: `Sa`, `symbol`: `TCS`, `side`: `1`, `quantity`: `125`, `priceType`: `LIMIT`, `price`: `100.05`, `lifetime`: `DAY`.
2. Prepare `rows` from run `sessionOrders` with the grouped values , the grouped values `job`, the grouped values , `Sa`.
3. Run `expect(rows.map((row) => row.metadata?.qty)).toEqual` with the grouped values `75`, `50`.
4. Run `expect(rows.every((row) => row.schedule?.isPending)).toBe` with yes.
5. Run `expect(rows[0].metadata?.price).toBe` with `10005`.
6. Run `expect(sessionOrders([], [job], [], "Re")).toEqual` with the grouped values .
7. Prepare `trace` from the grouped values `id`: `child`, `clientId`: `order-1`, `session`: `Sa`, `status`: `PASS`, `sent`: the grouped values , `returned`: the grouped values the grouped values `35`: `8`, `37`: `42`, `39`: `0`, `151`: `75`, `errors`: the grouped values .
8. Set `job` → `children` to the grouped values `child`.
9. Set `job` → `submittedQuantity` to `75`.
10. Set `rows` to run `sessionOrders` with the grouped values , the grouped values `job`, the grouped values `trace`, `Sa`.
11. Run `expect(rows[0].state.orderId).toBe` with `42`.
12. Run `expect(rows[0].schedule?.isPending).toBe` with no.
13. Prepare `actual` from the grouped values `state`: the item at `0` in `rows` → `state`, `metadata`: the item at `0` in `rows` → `metadata`.
14. Set `rows` to run `sessionOrders` with the grouped values `actual`, the grouped values `job`, the grouped values `trace`, `Sa`.
15. Run `expect(rows).toHaveLength` with `2`.
16. Run `expect(rows[0]).toEqual` with `actual`.
17. Set `job` → `status` to `STOPPED`.
18. Run `expect(sessionOrders([actual], [job], [trace], "Sa")).toHaveLength` with `1`.

#### `unnamed function at line 27 column 19`

Source: [line 27](../ui/src/fix-monitor/sessionOrders.test.ts#L27).

**Inputs:** `row`: row.

**Output:** The result of `row` → `metadata` → `qty`.

**Steps:**

1. `row` → `metadata` → `qty`.

#### `unnamed function at line 28 column 21`

Source: [line 28](../ui/src/fix-monitor/sessionOrders.test.ts#L28).

**Inputs:** `row`: row.

**Output:** The result of `row` → `schedule` → `isPending`.

**Steps:**

1. `row` → `schedule` → `isPending`.

### `ui/src/fix-monitor/sessionOrders.ts`

[Open file](../ui/src/fix-monitor/sessionOrders.ts)

Named definitions:

- `SessionOrder` (line 4): A named set of fields or actions.

#### `sessionOrders`

Source: [line 8](../ui/src/fix-monitor/sessionOrders.ts#L8).

**Inputs:** `orders`: exchange history rows; `jobs`: algorithm runs; `traces`: sent requests and returned reports; `session`: selected participant connection.

**Output:** Exchange orders plus scheduled or newly reported algorithm children, without duplicate rows.

**Steps:**

1. Begin with the exchange history rows.
2. Choose algorithm runs belonging to the selected connection.
3. For each planned piece, find its sent request and latest execution report.
4. Skip the piece if the same order is already present in exchange history.
5. Skip unsent pieces from stopped or finished runs.
6. Keep a future piece disabled and label it Scheduled. A sent piece awaiting its report remains disabled.
7. Once an exchange order ID is known, allow the row to open. Use the reported quantities and planned price to populate its fields.
8. Return the combined rows.

#### `unnamed function at line 15 column 33`

Source: [line 15](../ui/src/fix-monitor/sessionOrders.ts#L15).

**Inputs:** `job`: job.

**Output:** The result of `job` → `order` → `session` equals `session`.

**Steps:**

1. `job` → `order` → `session` equals `session`.

#### `unnamed function at line 16 column 24`

Source: [line 16](../ui/src/fix-monitor/sessionOrders.ts#L16).

**Inputs:** `slice`: slice; `index`: index.

**Output:** The described value or collection; errors stop the operation instead.

**Steps:**

1. Prepare `child` from run `traces.find` with the event function documented separately below.
2. Prepare `report` from run `child?.returned
        ?.filter((report) => report[35] === "8")
        .at` with -1.
3. Prepare `exchangeId` from run `Number` with the item at `37` in `report`.
4. When `child` and run `orders.some` with the event function documented separately below: Finish this operation without a separate value.
5. When not the item at `index` in `job` → `children` and not run `["SCHEDULED", "RUNNING"].includes` with `job` → `status`: Finish this operation without a separate value.
6. Prepare `isPending` from not `exchangeId` is greater than `0`.
7. The call expression using the supplied values (see the called functions in this file).

#### `unnamed function at line 17 column 33`

Source: [line 17](../ui/src/fix-monitor/sessionOrders.ts#L17).

**Inputs:** `trace`: trace.

**Output:** The result of `trace` → `id` equals the item at `index` in `job` → `children`.

**Steps:**

1. `trace` → `id` equals the item at `index` in `job` → `children`.

#### `unnamed function at line 19 column 18`

Source: [line 19](../ui/src/fix-monitor/sessionOrders.ts#L19).

**Inputs:** `report`: report.

**Output:** The result of the item at `35` in `report` equals `8`.

**Steps:**

1. The item at `35` in `report` equals `8`.

#### `unnamed function at line 25 column 11`

Source: [line 25](../ui/src/fix-monitor/sessionOrders.ts#L25).

**Inputs:** `order`: order.

**Output:** The result of run `String` with `order` → `metadata` → `clOrdId` equals `child` → `clientId` or `exchangeId` is greater than `0` and `order` → `state` → `orderId` equals `exchangeId`.

**Steps:**

1. Run `String` with `order` → `metadata` → `clOrdId` equals `child` → `clientId` or `exchangeId` is greater than `0` and `order` → `state` → `orderId` equals `exchangeId`.

### `ui/src/main.tsx`

[Open file](../ui/src/main.tsx)

No handwritten functions. This file defines data, choices or settings.

### `ui/src/orders/OrdersWorkspace.tsx`

[Open file](../ui/src/orders/OrdersWorkspace.tsx)

#### `OrdersWorkspace`

Source: [line 5](../ui/src/orders/OrdersWorkspace.tsx#L5).

**Inputs:** `isPreview`: is preview.

**Output:** The independent manual-order and algorithm composition page.

**Steps:**

1. Read the shared verification evidence and connection states.
2. Display independent manual and algorithm forms in two sections; FIX Dashboarding has its own page.
3. Open Trace with the chosen client request ID when requested.

#### `unnamed function at line 22 column 20`

Source: [line 22](../ui/src/orders/OrdersWorkspace.tsx#L22).

**Inputs:** `id`: id.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Set `location` → `href` to `/trace?order=${encodeURIComponent(id)}`.

### `ui/src/orders/TradingPanel.tsx`

[Open file](../ui/src/orders/TradingPanel.tsx)

#### `istTime`

Source: [line 12](../ui/src/orders/TradingPanel.tsx#L12).

**Inputs:** `timestamp`: an instant measured in milliseconds since 1970.

**Output:** Indian market time as hours, minutes and seconds.

**Steps:**

1. Add the Indian time difference of five hours and thirty minutes.
2. Format the shifted instant and keep its time portion.

#### `instant`

Source: [line 14](../ui/src/orders/TradingPanel.tsx#L14).

**Inputs:** `value`: a market time; `day`: an instant on the intended trading day.

**Output:** The selected Indian market time as milliseconds since 1970.

**Steps:**

1. Find the Indian calendar date for the supplied day.
2. Join that date with the chosen time and the Indian time difference.
3. Convert the combined date and time into the numeric instant used for scheduling.

#### `OrderComposer`

Source: [line 22](../ui/src/orders/TradingPanel.tsx#L22).

**Inputs:** `mode`: mode; `data`: data; `isPreview`: is preview; `sessions`: sessions; `orders`: orders; `onInspect`: on inspect.

**Output:** The manual or algorithm form with its event handlers.

**Steps:**

1. Keep this panel's connection, instrument, action, quantity, prices and times independent of the other panel.
2. Load instrument defaults when the run or instrument changes; load an active order's details for Modify or Cancel.
3. Limit lifetime choices to supported combinations and check that a TWAP window remains valid.
4. Display the manual action tabs or TWAP tab, fields, top-corner help and enabled/disabled submit action.
5. Show errors near the form and use a dismissible confirmation after a manual submission.

#### `unnamed function at line 54 column 47`

Source: [line 54](../ui/src/orders/TradingPanel.tsx#L54).

**Inputs:** `item`: item.

**Output:** The result of `item` → `symbol` equals `symbol`.

**Steps:**

1. `item` → `symbol` equals `symbol`.

#### `unnamed function at line 55 column 13`

Source: [line 55](../ui/src/orders/TradingPanel.tsx#L55).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. When not run `context.instruments.some` with the event function documented separately below: Update symbol to the item at `0` in `context` → `instruments` → `symbol` or, if missing, ``.

#### `unnamed function at line 56 column 35`

Source: [line 56](../ui/src/orders/TradingPanel.tsx#L56).

**Inputs:** `item`: item.

**Output:** The result of `item` → `symbol` equals `symbol`.

**Steps:**

1. `item` → `symbol` equals `symbol`.

#### `unnamed function at line 59 column 13`

Source: [line 59](../ui/src/orders/TradingPanel.tsx#L59).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The described value or collection; errors stop the operation instead.

**Steps:**

1. When `mode` equals `manual` and `action` differs from `NEW` and run `orders.some` with the event function documented separately below: Finish this operation without a separate value.
2. Prepare `item` from run `context.instruments.find` with the event function documented separately below.
3. When `item`: Update quantity to run `String` with `item` → `lotSize`. Update price to run `String` with `item` → `prevClose` divided by `100` when `item` → `prevClose`; otherwise ``.

#### `unnamed function at line 64 column 9`

Source: [line 64](../ui/src/orders/TradingPanel.tsx#L64).

**Inputs:** `order`: order.

**Output:** The result of `order` → `session` equals `session` and `order` → `clientId` equals `originalId` and the item at `55` in `order` → `sent` equals `symbol`.

**Steps:**

1. `order` → `session` equals `session` and `order` → `clientId` equals `originalId` and the item at `55` in `order` → `sent` equals `symbol`.

#### `unnamed function at line 71 column 43`

Source: [line 71](../ui/src/orders/TradingPanel.tsx#L71).

**Inputs:** `item`: item.

**Output:** The result of `item` → `symbol` equals `symbol`.

**Steps:**

1. `item` → `symbol` equals `symbol`.

#### `unnamed function at line 77 column 13`

Source: [line 77](../ui/src/orders/TradingPanel.tsx#L77).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The described value or collection; errors stop the operation instead.

**Steps:**

1. When not `context` → `runId`: Finish this operation without a separate value.
2. Prepare `clock` from `context` → `status` → `clock`.
3. Update start to run `istTime` with run `Math.min` with run `Math.ceil` with `clock` → `simTime` plus `1000` divided by `60000` times `60000`, `clock` → `windowEnd` minus `1000`.
4. Update end to run `istTime` with run `Math.min` with run `Math.ceil` with `clock` → `simTime` plus `300000` divided by `60000` times `60000`, `clock` → `windowEnd`.
5. Update expiry to run `istTime` with `clock` → `windowEnd`.
6. Update receipt to no value.

#### `unnamed function at line 99 column 13`

Source: [line 99](../ui/src/orders/TradingPanel.tsx#L99).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The displayed controls.

**Steps:**

1. When `action` equals `NEW`: Finish this operation without a separate value.
2. Prepare `original` from run `orders.find` with the event function documented separately below.
3. When `original`: Update symbol to the item at `55` in `original` → `sent`. Update side to the item at `54` in `original` → `sent`. Update quantity to the item at `38` in `original` → `sent` or, if missing, `1`. Update price to the item at `44` in `original` → `sent` or, if missing, ``. Update price type to the item at the item at `40` in `original` → `sent` in the grouped values `1`: `MARKET`, `2`: `LIMIT`, `3`: `STOP`, `4`: `STOP_LIMIT`, `J`: `MIT` or, if missing, `LIMIT`. Update stop price to the item at `99` in `original` → `sent` or, if missing, ``. Update lifetime to the item at the item at `59` in `original` → `sent` or, if missing, `0` in the grouped values `0`: `DAY`, `1`: `GTC`, `3`: `IOC`, `4`: `FOK`, `6`: `GTD` or, if missing, `DAY`.

#### `unnamed function at line 102 column 7`

Source: [line 102](../ui/src/orders/TradingPanel.tsx#L102).

**Inputs:** `order`: order.

**Output:** The result of `order` → `session` equals `session` and `order` → `clientId` equals `originalId`.

**Steps:**

1. `order` → `session` equals `session` and `order` → `clientId` equals `originalId`.

#### `unnamed function at line 149 column 5`

Source: [line 149](../ui/src/orders/TradingPanel.tsx#L149).

**Inputs:** `value`: value.

**Output:** The result of not `compatibility` → `length` or run `compatibility.some` with the event function documented separately below.

**Steps:**

1. Not `compatibility` → `length` or run `compatibility.some` with the event function documented separately below.

#### `unnamed function at line 152 column 9`

Source: [line 152](../ui/src/orders/TradingPanel.tsx#L152).

**Inputs:** `row`: row.

**Output:** The result of `row` → `enabled` and the item at `ord-type` in `row` equals the item at `priceType` in `priceCode` and run `row.versions.includes` with `4.2` when run `["Re", "Ma"].includes` with `session`; otherwise `4.4` and run `row.segments.includes` with `instrument` → `segment` or, if missing, `CASH` and run `row.tifs.includes` with the item at `value` in `lifetimeCodes`.

**Steps:**

1. `row` → `enabled` and the item at `ord-type` in `row` equals the item at `priceType` in `priceCode` and run `row.versions.includes` with `4.2` when run `["Re", "Ma"].includes` with `session`; otherwise `4.4` and run `row.segments.includes` with `instrument` → `segment` or, if missing, `CASH` and run `row.tifs.includes` with the item at `value` in `lifetimeCodes`.

#### `unnamed function at line 162 column 13`

Source: [line 162](../ui/src/orders/TradingPanel.tsx#L162).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. When not run `supportedLifetimes.includes` with `lifetime`: Update lifetime to the item at `0` in `supportedLifetimes` or, if missing, `DAY`.

#### `unnamed function at line 167 column 5`

Source: [line 167](../ui/src/orders/TradingPanel.tsx#L167).

**Inputs:** `order`: order.

**Output:** The result of `order` → `session` equals `session`.

**Steps:**

1. `order` → `session` equals `session`.

#### `unnamed function at line 170 column 5`

Source: [line 170](../ui/src/orders/TradingPanel.tsx#L170).

**Inputs:** `order`: order.

**Output:** The result of `order` → `clientId` equals `originalId`.

**Steps:**

1. `order` → `clientId` equals `originalId`.

#### `submit`

Source: [line 194](../ui/src/orders/TradingPanel.tsx#L194).

**Inputs:** `event`: event.

**Output:** The described value or collection; errors stop the operation instead.

**Steps:**

1. Run `event.preventDefault`.
2. When not `canSubmit`: Finish this operation without a separate value.
3. Update busy to yes.
4. Update error to ``.
5. Prepare `order` from the grouped values `session`, `symbol`, `side`, `quantity`: run `Number` with `quantity`, `action`: `NEW` when `mode` equals `twap`; otherwise `action`, `originalId`, `priceType`, `price`: `price` or no value, `stopPrice`: `stopPrice` or no value, `lifetime`: `DAY` when `mode` equals `twap`; otherwise `lifetime`, `expiry`: run `instant` with `expiry`, `context` → `status` → `clock` → `simTime` when `expiry`; otherwise no value.
6. Prepare `response` from run `fetch` with `/api/trading/twap` when `mode` equals `twap`; otherwise `/api/trading/orders`, the grouped values `method`: `POST`, `headers`: the grouped values `Content-Type`: `application/json`, `body`: run `JSON.stringify` with the grouped values `order`, `start`: run `instant` with `start`, `context` → `status` → `clock` → `simTime`, `end`: run `instant` with `end`, `context` → `status` → `clock` → `simTime` when `mode` equals `twap`; otherwise `order`.
7. Prepare `result` from run `response.json`.
8. When not `response` → `ok`: Stop with an error: `new Error(result.message ?? "Submission failed")`.
9. When `mode` equals `manual`: Update receipt to `result`.
10. Otherwise: `else setJobs((previous) => [...previous, result]);`.
11. If this work fails: Update error to run `String` with `failure`.
12. Always finish by: Update busy to no.

#### `unnamed function at line 232 column 20`

Source: [line 232](../ui/src/orders/TradingPanel.tsx#L232).

**Inputs:** `previous`: previous.

**Output:** The result of the grouped values the existing values from `previous`, `result`.

**Steps:**

1. The grouped values the existing values from `previous`, `result`.

#### `unnamed function at line 240 column 17`

Source: [line 240](../ui/src/orders/TradingPanel.tsx#L240).

**Inputs:** `order`: order.

**Output:** The result of `order` → `clientId` equals `receipt` → `clientId`.

**Steps:**

1. `order` → `clientId` equals `receipt` → `clientId`.

#### `unnamed function at line 261 column 23`

Source: [line 261](../ui/src/orders/TradingPanel.tsx#L261).

**Inputs:** `next`: next.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Update action to `next`.
2. Update error to ``.

#### `unnamed function at line 275 column 23`

Source: [line 275](../ui/src/orders/TradingPanel.tsx#L275).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Take no action; this is the default implementation.

#### `unnamed function at line 292 column 23`

Source: [line 292](../ui/src/orders/TradingPanel.tsx#L292).

**Inputs:** `event`: event.

**Output:** The result of update session to `event` → `target` → `value`.

**Steps:**

1. Update session to `event` → `target` → `value`.

#### `unnamed function at line 294 column 43`

Source: [line 294](../ui/src/orders/TradingPanel.tsx#L294).

**Inputs:** `name`: name.

**Output:** The displayed controls.

**Steps:**

1. The visible controls described by this function.

#### `unnamed function at line 307 column 23`

Source: [line 307](../ui/src/orders/TradingPanel.tsx#L307).

**Inputs:** `event`: event.

**Output:** The result of update symbol to `event` → `target` → `value`.

**Steps:**

1. Update symbol to `event` → `target` → `value`.

#### `unnamed function at line 312 column 38`

Source: [line 312](../ui/src/orders/TradingPanel.tsx#L312).

**Inputs:** `item`: item.

**Output:** The displayed controls.

**Steps:**

1. The visible controls described by this function.

#### `unnamed function at line 323 column 39`

Source: [line 323](../ui/src/orders/TradingPanel.tsx#L323).

**Inputs:** `order`: order.

**Output:** The result of the grouped values `value`: `order` → `clientId`, `label`: `${order.sent[55]} - ${order.clientId}`, `description`: `${order.sent[54] === "1" ? "Buy" : "Sell"} - ${order.sent[38]} total`.

**Steps:**

1. The grouped values `value`: `order` → `clientId`, `label`: `${order.sent[55]} - ${order.clientId}`, `description`: `${order.sent[54] === "1" ? "Buy" : "Sell"} - ${order.sent[38]} total`.

#### `unnamed function at line 335 column 23`

Source: [line 335](../ui/src/orders/TradingPanel.tsx#L335).

**Inputs:** `event`: event.

**Output:** The result of update side to `event` → `target` → `value`.

**Steps:**

1. Update side to `event` → `target` → `value`.

#### `unnamed function at line 356 column 27`

Source: [line 356](../ui/src/orders/TradingPanel.tsx#L356).

**Inputs:** `event`: event.

**Output:** The result of update quantity to `event` → `target` → `value`.

**Steps:**

1. Update quantity to `event` → `target` → `value`.

#### `unnamed function at line 364 column 27`

Source: [line 364](../ui/src/orders/TradingPanel.tsx#L364).

**Inputs:** `event`: event.

**Output:** The result of update price type to `event` → `target` → `value`.

**Steps:**

1. Update price type to `event` → `target` → `value`.

#### `unnamed function at line 386 column 29`

Source: [line 386](../ui/src/orders/TradingPanel.tsx#L386).

**Inputs:** `event`: event.

**Output:** The result of update price to `event` → `target` → `value`.

**Steps:**

1. Update price to `event` → `target` → `value`.

#### `unnamed function at line 399 column 29`

Source: [line 399](../ui/src/orders/TradingPanel.tsx#L399).

**Inputs:** `event`: event.

**Output:** The result of update stop price to `event` → `target` → `value`.

**Steps:**

1. Update stop price to `event` → `target` → `value`.

#### `unnamed function at line 408 column 29`

Source: [line 408](../ui/src/orders/TradingPanel.tsx#L408).

**Inputs:** `event`: event.

**Output:** The result of update lifetime to `event` → `target` → `value`.

**Steps:**

1. Update lifetime to `event` → `target` → `value`.

#### `unnamed function at line 410 column 43`

Source: [line 410](../ui/src/orders/TradingPanel.tsx#L410).

**Inputs:** `value`: value.

**Output:** The displayed controls.

**Steps:**

1. The visible controls described by this function.

#### `unnamed function at line 424 column 29`

Source: [line 424](../ui/src/orders/TradingPanel.tsx#L424).

**Inputs:** `event`: event.

**Output:** The result of update expiry to `event` → `target` → `value`.

**Steps:**

1. Update expiry to `event` → `target` → `value`.

#### `unnamed function at line 437 column 25`

Source: [line 437](../ui/src/orders/TradingPanel.tsx#L437).

**Inputs:** `nextStart`: next start; `nextEnd`: next end.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Update start to run `istTime` with `nextStart`.
2. Update end to run `istTime` with `nextEnd`.

#### `unnamed function at line 444 column 118`

Source: [line 444](../ui/src/orders/TradingPanel.tsx#L444).

**Inputs:** `slice`: slice.

**Output:** The result of `slice` → `quantity`.

**Steps:**

1. `slice` → `quantity`.

#### `unnamed function at line 444 column 173`

Source: [line 444](../ui/src/orders/TradingPanel.tsx#L444).

**Inputs:** `slice`: slice.

**Output:** The result of `slice` → `quantity`.

**Steps:**

1. `slice` → `quantity`.

#### `unnamed function at line 480 column 23`

Source: [line 480](../ui/src/orders/TradingPanel.tsx#L480).

**Inputs:** `isOpen`: is open.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. When not `isOpen`: Update receipt to no value.

#### `unnamed function at line 487 column 28`

Source: [line 487](../ui/src/orders/TradingPanel.tsx#L487).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The result of `receipt` and run `onInspect` with `receipt` → `clientId`.

**Steps:**

1. `receipt` and run `onInspect` with `receipt` → `clientId`.

#### `TradingPanel`

Source: [line 497](../ui/src/orders/TradingPanel.tsx#L497).

**Inputs:** `isPreview`: is preview; `sessions`: sessions; `orders`: orders; `onInspect`: on inspect.

**Output:** The displayed element and its supplied actions.

**Steps:**

1. Build the trading panel display with TWAP runs, View quantity and time of each slice.

#### `handleStop`

Source: [line 511](../ui/src/orders/TradingPanel.tsx#L511).

**Inputs:** `id`: id.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Show the selected job as stopping and clear the earlier error.
2. Send a stop request for that job.
3. Show any returned failure, then clear the stopping indicator.

#### `unnamed function at line 550 column 26`

Source: [line 550](../ui/src/orders/TradingPanel.tsx#L550).

**Inputs:** `job`: job.

**Output:** The displayed controls.

**Steps:**

1. The visible controls described by this function.

#### `unnamed function at line 570 column 28`

Source: [line 570](../ui/src/orders/TradingPanel.tsx#L570).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The result of void handleStop(job.id).

**Steps:**

1. Void handleStop(job.id).

### `ui/src/orders/tradingRules.test.ts`

[Open file](../ui/src/orders/tradingRules.test.ts)

#### `unnamed function at line 4 column 74`

Source: [line 4](../ui/src/orders/tradingRules.test.ts#L4).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Prepare `plan` from run `planTwap` with `175`, `25`, `1000`, `181000`.
2. Run `expect(plan.map((slice) => slice.quantity)).toEqual` with the grouped values `75`, `50`, `50`.
3. Run `expect(plan.reduce((sum, slice) => sum + slice.quantity, 0)).toBe` with `175`.
4. Run `expect(plan.every((slice) => slice.at < 181000)).toBe` with yes.
5. Run `expect(planTwap(26, 25, 0, 60000)).toEqual` with the grouped values .

#### `unnamed function at line 6 column 19`

Source: [line 6](../ui/src/orders/tradingRules.test.ts#L6).

**Inputs:** `slice`: slice.

**Output:** The result of `slice` → `quantity`.

**Steps:**

1. `slice` → `quantity`.

#### `unnamed function at line 7 column 22`

Source: [line 7](../ui/src/orders/tradingRules.test.ts#L7).

**Inputs:** `sum`: sum; `slice`: slice.

**Output:** The result of `sum` plus `slice` → `quantity`.

**Steps:**

1. `sum` plus `slice` → `quantity`.

#### `unnamed function at line 8 column 21`

Source: [line 8](../ui/src/orders/tradingRules.test.ts#L8).

**Inputs:** `slice`: slice.

**Output:** The result of `slice` → `at` is less than `181000`.

**Steps:**

1. `slice` → `at` is less than `181000`.

#### `unnamed function at line 11 column 73`

Source: [line 11](../ui/src/orders/tradingRules.test.ts#L11).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Prepare `trace` from the event function documented separately below.
2. Prepare `orders` from the grouped values run `trace` with `old`, the grouped values `34`: `1`, run `trace` with `changed`, the grouped values `34`: `2`, `39`: `5`, run `trace` with `rejected`, the grouped values `34`: `3`, `39`: `8`, run `trace` with `another-session`, the grouped values `34`: `1`, `Re`.
3. Run `expect(getActiveOrders(orders).map((order) => order.clientId)).toEqual` with the grouped values `changed`, `another-session`.
4. Run `orders.push` with run `trace` with `changed`, the grouped values `34`: `4`, `39`: `2`, `151`: `0`.
5. Run `expect(getActiveOrders(orders).map((order) => order.clientId)).toEqual` with the grouped values `another-session`.

#### `trace`

Source: [line 12](../ui/src/orders/tradingRules.test.ts#L12).

**Inputs:** `clientId`: client id; `report`: report; `session`: session.

**Output:** Trace.

**Steps:**

1. The grouped values `id`: `clientId`, `clientId`, `session`, `status`: `PASS`, `sent`: the grouped values `11`: `clientId`, `55`: `TCS`, `54`: `1`, `38`: `100`, `returned`: the grouped values the grouped values `35`: `8`, `37`: `7`, `11`: `clientId`, `39`: `0`, `151`: `100`, the existing values from `report`, `errors`: the grouped values .

#### `unnamed function at line 33 column 38`

Source: [line 33](../ui/src/orders/tradingRules.test.ts#L33).

**Inputs:** `order`: order.

**Output:** The result of `order` → `clientId`.

**Steps:**

1. `order` → `clientId`.

#### `unnamed function at line 38 column 38`

Source: [line 38](../ui/src/orders/tradingRules.test.ts#L38).

**Inputs:** `order`: order.

**Output:** The result of `order` → `clientId`.

**Steps:**

1. `order` → `clientId`.

### `ui/src/orders/tradingRules.ts`

[Open file](../ui/src/orders/tradingRules.ts)

#### `planTwap`

Source: [line 3](../ui/src/orders/tradingRules.ts#L3).

**Inputs:** `quantity`: quantity; `lot`: lot; `start`: start; `end`: end.

**Output:** A preview list of times and quantities; an empty list for invalid input.

**Steps:**

1. Reject an invalid whole-number total, batch size or increasing time range.
2. Choose at most 500 pieces, limited by the available whole batches and the selected duration.
3. Spread time points evenly and distribute leftover batches to the earliest pieces.

#### `unnamed function at line 24 column 40`

Source: [line 24](../ui/src/orders/tradingRules.ts#L24).

**Inputs:** `_`: ; `index`: index.

**Output:** The result of the grouped values `at`: `start` plus run `Math.floor` with `end` minus `start` times `index` divided by `count`, `quantity`: run `Math.floor` with `lots` divided by `count` plus `1` when `index` is less than `lots` remainder after division by `count`; otherwise `0` times `lot`.

**Steps:**

1. The grouped values `at`: `start` plus run `Math.floor` with `end` minus `start` times `index` divided by `count`, `quantity`: run `Math.floor` with `lots` divided by `count` plus `1` when `index` is less than `lots` remainder after division by `count`; otherwise `0` times `lot`.

#### `getActiveOrders`

Source: [line 30](../ui/src/orders/tradingRules.ts#L30).

**Inputs:** `orders`: orders.

**Output:** Active orders suitable for the selected-connection picker; the server rechecks them before sending.

**Steps:**

1. Read accepted execution reports and group them by connection and exchange order ID.
2. Ignore rejection reports and keep the newest reported sequence for each order.
3. Keep only active statuses with positive remaining quantity.
4. Use the latest reported client ID and total quantity for the selectable order.

#### `unnamed function at line 55 column 7`

Source: [line 55](../ui/src/orders/tradingRules.ts#L55).

**Inputs:** `report`: report.

**Output:** The result of run `["0", "1", "5"].includes` with the item at `39` in `report` and run `Number` with the item at `151` in `report` or, if missing, `1` is greater than `0`.

**Steps:**

1. Run `["0", "1", "5"].includes` with the item at `39` in `report` and run `Number` with the item at `151` in `report` or, if missing, `1` is greater than `0`.

#### `unnamed function at line 58 column 10`

Source: [line 58](../ui/src/orders/tradingRules.ts#L58).

**Inputs:** `order`: order; `report`: report.

**Output:** The result of the grouped values the existing values from `order`, `clientId`: the item at `11` in `report` or, if missing, `order` → `clientId`, `sent`: the grouped values the existing values from `order` → `sent`, `11`: the item at `11` in `report` or, if missing, `order` → `clientId`, `38`: the item at `38` in `report` or, if missing, the item at `38` in `order` → `sent`.

**Steps:**

1. The grouped values the existing values from `order`, `clientId`: the item at `11` in `report` or, if missing, `order` → `clientId`, `sent`: the grouped values the existing values from `order` → `sent`, `11`: the item at `11` in `report` or, if missing, `order` → `clientId`, `38`: the item at `38` in `report` or, if missing, the item at `38` in `order` → `sent`.

### `ui/src/preview.ts`

[Open file](../ui/src/preview.ts)

#### `loadDesignPreview`

Source: [line 4](../ui/src/preview.ts#L4).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The value produced by the described operation.

**Steps:**

1. Prepare `start` from run `Date.parse` with `2026-11-30T09:15:00+05:30`.
2. Prepare `interval` from `300000`.
3. Prepare `symbols` from the grouped values the grouped values `RELIANCE`, `1458.5`, the grouped values `TCS`, `4012.8`, the grouped values `INFY`, `1842.3`, the grouped values `HDFCBANK`, `1764.6`, the grouped values `ICICIBANK`, `1326.2`, the grouped values `NIFTY_FUT_20261231`, `24310`.
4. Prepare `quotes` from the grouped values .
5. Prepare `instruments` from run `symbols.map` with the event function documented separately below.
6. Prepare `now` from `start` plus `46` times `interval`.
7. Prepare `end` from `start` plus `75` times `interval`.
8. The call expression using the supplied values (see the called functions in this file).

#### `unnamed function at line 16 column 45`

Source: [line 16](../ui/src/preview.ts#L16).

**Inputs:** `[symbol, base]`: [symbol, base]; `symbolIndex`: symbol index.

**Output:** The value produced by the described operation.

**Steps:**

1. Prepare `instrument` from the grouped values `symbol`, `segment`: `FUT` when run `symbol.includes` with `FUT`; otherwise `CASH`, `underlying`: the item at `0` in run `symbol.split` with `_`, `expiry`: `20261231` when run `symbol.includes` with `FUT`; otherwise `0`, `strike`: `0`, `putCall`: no value, `lotSize`: `25` when run `symbol.includes` with `FUT`; otherwise `1`, `tickSize`: `5`, `bandPercent`: `5`, `prevClose`: run `Math.round` with `base` times `100`, `circuitPercent`: `5`, `rallyPercent`: `10`.
2. Prepare `last` from `base`.
3. Prepare `candles` from run `Array.from` with the grouped values `length`: `46`, the event function documented separately below.
4. Prepare `price` from run `Math.round` with `last` times `20` divided by `20`.
5. Set the item at `symbol` in `quotes` to the grouped values `price`, `quantity`: `125`, `candles`, `bids`: run `Array.from` with the grouped values `length`: `10`, the event function documented separately below, `asks`: run `Array.from` with the grouped values `length`: `10`, the event function documented separately below.
6. Return the grouped values `instrument`, `initialReference`: run `Math.round` with `base` times `100`, `candles`: run `candles.map` with the event function documented separately below.

#### `unnamed function at line 32 column 48`

Source: [line 32](../ui/src/preview.ts#L32).

**Inputs:** `_`: ; `index`: index.

**Output:** The value produced by the described operation.

**Steps:**

1. Prepare `open` from `last`.
2. Set `last` to `base` times `1` plus `index` times `0.00019` plus run `Math.sin` with `index` times `0.67` plus `symbolIndex` times `0.002` plus run `Math.cos` with `index` times `1.9` times `0.0007`.
3. Return the grouped values `ts`: `start` plus `index` times `interval`, `o`: `open`, `h`: run `Math.max` with `open`, `last` plus `base` times `0.0008`, `l`: run `Math.min` with `open`, `last` minus `base` times `0.0007`, `c`: `last`, `v`: run `Math.round` with `1000` plus run `Math.abs` with run `Math.sin` with `index` times `1.7` times `6200`.

#### `unnamed function at line 54 column 40`

Source: [line 54](../ui/src/preview.ts#L54).

**Inputs:** `_`: ; `index`: index.

**Output:** The result of the grouped values +(price - 0.05 - index * 0.05).toFixed(2), run `Math.round` with `400` plus run `Math.abs` with run `Math.sin` with `index` plus `2` times `3200` divided by `25` times `25`, `index` plus `3`.

**Steps:**

1. The grouped values +(price - 0.05 - index * 0.05).toFixed(2), run `Math.round` with `400` plus run `Math.abs` with run `Math.sin` with `index` plus `2` times `3200` divided by `25` times `25`, `index` plus `3`.

#### `unnamed function at line 59 column 40`

Source: [line 59](../ui/src/preview.ts#L59).

**Inputs:** `_`: ; `index`: index.

**Output:** The result of the grouped values +(price + 0.05 + index * 0.05).toFixed(2), run `Math.round` with `350` plus run `Math.abs` with run `Math.cos` with `index` plus `1` times `2800` divided by `25` times `25`, `index` plus `2`.

**Steps:**

1. The grouped values +(price + 0.05 + index * 0.05).toFixed(2), run `Math.round` with `350` plus run `Math.abs` with run `Math.cos` with `index` plus `1` times `2800` divided by `25` times `25`, `index` plus `2`.

#### `unnamed function at line 68 column 28`

Source: [line 68](../ui/src/preview.ts#L68).

**Inputs:** `candle`: candle.

**Output:** The result of the grouped values the existing values from `candle`, `o`: run `Math.round` with `candle` → `o` times `100`, `h`: run `Math.round` with `candle` → `h` times `100`, `l`: run `Math.round` with `candle` → `l` times `100`, `c`: run `Math.round` with `candle` → `c` times `100`.

**Steps:**

1. The grouped values the existing values from `candle`, `o`: run `Math.round` with `candle` → `o` times `100`, `h`: run `Math.round` with `candle` → `h` times `100`, `l`: run `Math.round` with `candle` → `l` times `100`, `c`: run `Math.round` with `candle` → `c` times `100`.

#### `unnamed function at line 83 column 36`

Source: [line 83](../ui/src/preview.ts#L83).

**Inputs:** `[symbol]`: [symbol].

**Output:** The result of `symbol`.

**Steps:**

1. `symbol`.

#### `unnamed function at line 93 column 26`

Source: [line 93](../ui/src/preview.ts#L93).

**Inputs:** `id`: id.

**Output:** The result of the grouped values `id`, `configuration`: the grouped values `name`: `ALGO` plus `id`, `sender-comp-id`: `ALGO` plus `id`, `target-comp-id`: `REPLAY_EXCHANGE`, `fix-version`: `4.4` when `id` equals `1`; otherwise `4.2`, `heartbeat-s`: `30`, `telemetry`: the grouped values `state`: `DISCONNECTED`, `counters`: the grouped values `total`: `0`, `open`: `0`, `filled`: `0`, `cancelled`: `0`, `rejected`: `0`.

**Steps:**

1. The grouped values `id`, `configuration`: the grouped values `name`: `ALGO` plus `id`, `sender-comp-id`: `ALGO` plus `id`, `target-comp-id`: `REPLAY_EXCHANGE`, `fix-version`: `4.4` when `id` equals `1`; otherwise `4.2`, `heartbeat-s`: `30`, `telemetry`: the grouped values `state`: `DISCONNECTED`, `counters`: the grouped values `total`: `0`, `open`: `0`, `filled`: `0`, `cancelled`: `0`, `rejected`: `0`.

### `ui/src/shared/components/Charts.tsx`

[Open file](../ui/src/shared/components/Charts.tsx)

#### `tickMarkFormatter`

Source: [line 34](../ui/src/shared/components/Charts.tsx#L34).

**Inputs:** `timestamp`: timestamp.

**Output:** The result of run `time` with run `Number` with `timestamp` times `1000`.

**Steps:**

1. Run `time` with run `Number` with `timestamp` times `1000`.

#### `timeFormatter`

Source: [line 37](../ui/src/shared/components/Charts.tsx#L37).

**Inputs:** `timestamp`: timestamp.

**Output:** The result of run `time` with run `Number` with `timestamp` times `1000`, yes.

**Steps:**

1. Run `time` with run `Number` with `timestamp` times `1000`, yes.

#### `MarketChart`

Source: [line 41](../ui/src/shared/components/Charts.tsx#L41).

**Inputs:** `candles`: candles; `mode`: mode; `targets`: targets; `sessionTime`: session time.

**Output:** The displayed element and its supplied actions.

**Steps:**

1. Build the market chart display from the supplied values.

#### `unnamed function at line 54 column 5`

Source: [line 54](../ui/src/shared/components/Charts.tsx#L54).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Take no action; this is the default implementation.

#### `unnamed function at line 57 column 13`

Source: [line 57](../ui/src/shared/components/Charts.tsx#L57).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The value produced by the described operation.

**Steps:**

1. When not `container` → `current`: Finish this operation without a separate value.
2. Prepare `chart` from run `createChart` with `container` → `current`, the grouped values the existing values from `options`, `autoSize`: yes.
3. Prepare `price` from run `chart.addSeries` with `CandlestickSeries`, the grouped values `upColor`: `#6ee7b7`, `downColor`: `#fca5a5`, `wickUpColor`: `#6ee7b7`, `wickDownColor`: `#fca5a5`, `borderVisible`: no when `mode` equals `Candles`; otherwise run `chart.addSeries` with `LineSeries`, the grouped values `color`: `#7baaf7`, `lineWidth`: `2`.
4. Prepare `volume` from run `chart.addSeries` with `HistogramSeries`, the grouped values `priceFormat`: the grouped values `type`: `volume`, `priceScaleId`: `volume`.
5. Run `volume
      .priceScale()
      .applyOptions` with the grouped values `scaleMargins`: the grouped values `top`: `0.83`, `bottom`: `0`.
6. Run `price
      .priceScale()
      .applyOptions` with the grouped values `scaleMargins`: the grouped values `top`: `0.1`, `bottom`: `0.23`.
7. Prepare `target` from run `chart.addSeries` with `LineSeries`, the grouped values `color`: `#b9a4dc`, `lineStyle`: `LineStyle` → `Dashed`, `lineWidth`: `1`, `pointMarkersVisible`: yes, `lastValueVisible`: no, `priceLineVisible`: no.
8. Prepare `isInitial` from yes.
9. When `sessionTime`: Prepare `day` from run `tradingDay` with `sessionTime`. Prepare `opening` from run `Date.parse` with `day` plus `T09:00:00+05:30` divided by `1000`. Prepare `closing` from run `Date.parse` with `day` plus `T16:00:00+05:30` divided by `1000`. Prepare `bounds` from run `chart.addSeries` with `LineSeries`, the grouped values `visible`: no, `priceScaleId`: `session`. Run `bounds.setData` with run `Array.from` with the grouped values `length`: `421`, the event function documented separately below. Run `chart.timeScale().applyOptions` with the grouped values `fixLeftEdge`: yes, `fixRightEdge`: yes. Run `chart.timeScale().setVisibleRange` with the grouped values `from`: `opening`, `to`: `closing`.
10. Set `update` → `current` to the event function documented separately below.
11. Return the event function documented separately below.

#### `unnamed function at line 103 column 37`

Source: [line 103](../ui/src/shared/components/Charts.tsx#L103).

**Inputs:** `_`: ; `index`: index.

**Output:** The result of the grouped values `time`: `opening` plus `index` times `60`, `value`: `0`.

**Steps:**

1. The grouped values `time`: `opening` plus `index` times `60`, `value`: `0`.

#### `unnamed function at line 114 column 22`

Source: [line 114](../ui/src/shared/components/Charts.tsx#L114).

**Inputs:** `bars`: bars; `checkpoints`: checkpoints.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Run `price.setData` with run `bars.map` with the event function documented separately below.
2. Run `volume.setData` with run `bars.map` with the event function documented separately below.
3. Run `target.setData` with run `checkpoints.map` with the event function documented separately below.
4. When `isInitial` and `bars` → `length`: When `sessionTime`: Prepare `day` from run `tradingDay` with `sessionTime`. Run `chart.timeScale().setVisibleRange` with the grouped values `from`: run `Date.parse` with `day` plus `T09:00:00+05:30` divided by `1000`, `to`: run `Date.parse` with `day` plus `T16:00:00+05:30` divided by `1000`. Otherwise: `else chart.timeScale().fitContent();`. Set `isInitial` to no.

#### `unnamed function at line 116 column 18`

Source: [line 116](../ui/src/shared/components/Charts.tsx#L116).

**Inputs:** `candle`: candle.

**Output:** The result of the grouped values `time`: `candle` → `ts` divided by `1000`, the existing values from the grouped values `open`: `candle` → `o`, `high`: `candle` → `h`, `low`: `candle` → `l`, `close`: `candle` → `c` when `mode` equals `Candles`; otherwise the grouped values `value`: `candle` → `c`.

**Steps:**

1. The grouped values `time`: `candle` → `ts` divided by `1000`, the existing values from the grouped values `open`: `candle` → `o`, `high`: `candle` → `h`, `low`: `candle` → `l`, `close`: `candle` → `c` when `mode` equals `Candles`; otherwise the grouped values `value`: `candle` → `c`.

#### `unnamed function at line 124 column 18`

Source: [line 124](../ui/src/shared/components/Charts.tsx#L124).

**Inputs:** `candle`: candle.

**Output:** The result of the grouped values `time`: `candle` → `ts` divided by `1000`, `value`: `candle` → `v`, `color`: `#6ee7b730` when `candle` → `c` is at least `candle` → `o`; otherwise `#fca5a530`.

**Steps:**

1. The grouped values `time`: `candle` → `ts` divided by `1000`, `value`: `candle` → `v`, `color`: `#6ee7b730` when `candle` → `c` is at least `candle` → `o`; otherwise `#fca5a530`.

#### `unnamed function at line 131 column 25`

Source: [line 131](../ui/src/shared/components/Charts.tsx#L131).

**Inputs:** `candle`: candle.

**Output:** The result of the grouped values `time`: `candle` → `ts` divided by `1000`, `value`: `candle` → `c`.

**Steps:**

1. The grouped values `time`: `candle` → `ts` divided by `1000`, `value`: `candle` → `c`.

#### `unnamed function at line 147 column 12`

Source: [line 147](../ui/src/shared/components/Charts.tsx#L147).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Set `update` → `current` to the event function documented separately below.
2. Run `chart.remove`.

#### `unnamed function at line 148 column 24`

Source: [line 148](../ui/src/shared/components/Charts.tsx#L148).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Take no action; this is the default implementation.

#### `unnamed function at line 152 column 13`

Source: [line 152](../ui/src/shared/components/Charts.tsx#L152).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Run `update.current` with `candles`, `targets`.

#### `ComparisonChart`

[Charts.tsx](../ui/src/shared/components/Charts.tsx) keeps the full session visible. WindowStep uses the chart coordinates of the first and last session boundaries to align the fixed IST axis, slider and shaded exclusions. Resizing or filtering instruments recalculates those coordinates. The Behaviour preview uses the native axis.

### `ui/src/shared/components/controls.css`

[Open file](../ui/src/shared/components/controls.css)

Settings or presentation for controls.

No handwritten classes or functions.

### `ui/src/shared/components/controls.test.tsx`

[Open file](../ui/src/shared/components/controls.test.tsx)

#### `unnamed function at line 8 column 41`

Source: [line 8](../ui/src/shared/components/controls.test.tsx#L8).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Run `it` with `forwards search anchor refs and events for composed popovers`, the event function documented separately below.
2. Run `it` with `exposes an icon action name and a keyboard tooltip`, the event function documented separately below.
3. Run `it` with `keeps a named dismissible modal with its supplied action`, the event function documented separately below.

#### `unnamed function at line 9 column 70`

Source: [line 9](../ui/src/shared/components/controls.test.tsx#L9).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Prepare `ref` from run `createRef`.
2. Prepare `click` from run `vi.fn`.
3. Run `render` with the visible controls described by this function.
4. Run `expect(ref.current).toBe` with run `screen.getByTestId` with `anchor`.
5. Run `fireEvent.click` with run `screen.getByLabelText` with `Symbol`.
6. Run `expect(click).toHaveBeenCalledOnce`.

#### `unnamed function at line 21 column 60`

Source: [line 21](../ui/src/shared/components/controls.test.tsx#L21).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Run `render` with the visible controls described by this function.
2. Prepare `button` from run `screen.getByRole` with `button`, the grouped values `name`: `Advanced Parameters`.
3. Run `fireEvent.focus` with `button`.
4. Run `expect(await screen.findByRole("tooltip")).toHaveTextContent` with `Advanced Parameters`.
5. Run `fireEvent.keyDown` with `button`, the grouped values `key`: `Escape`.
6. Run `expect(screen.queryByRole("tooltip")).not.toBeInTheDocument`.

#### `unnamed function at line 35 column 66`

Source: [line 35](../ui/src/shared/components/controls.test.tsx#L35).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Prepare `change` from run `vi.fn`.
2. Run `render` with the visible controls described by this function.
3. Run `expect(
      screen.getByRole("dialog", { name: "Instrument Details" }),
    ).toBeInTheDocument`.
4. Run `expect(
      screen.getByRole("button", { name: "Save Changes" }),
    ).toBeInTheDocument`.
5. Run `fireEvent.click` with run `screen.getByRole` with `button`, the grouped values `name`: `Close dialog`.
6. Run `expect(change).toHaveBeenCalledWith` with no.

### `ui/src/shared/components/CopyFeedback.tsx`

[Open file](../ui/src/shared/components/CopyFeedback.tsx)

#### `CopyFeedback`

Source: [line 5](../ui/src/shared/components/CopyFeedback.tsx#L5).

**Inputs:** `text`: text; `label`: label; `success`: success.

**Output:** The displayed element and its supplied actions.

**Steps:**

1. Build the copy feedback display from the supplied values.

#### `unnamed function at line 16 column 13`

Source: [line 16](../ui/src/shared/components/CopyFeedback.tsx#L16).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The value produced by the described operation.

**Steps:**

1. When not `feedback`: Finish this operation without a separate value.
2. Prepare `timeout` from update timeout to the event function documented separately below, `4000`.
3. Return the event function documented separately below.

#### `unnamed function at line 18 column 32`

Source: [line 18](../ui/src/shared/components/CopyFeedback.tsx#L18).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The result of update feedback to ``.

**Steps:**

1. Update feedback to ``.

#### `unnamed function at line 19 column 12`

Source: [line 19](../ui/src/shared/components/CopyFeedback.tsx#L19).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The result of run `clearTimeout` with `timeout`.

**Steps:**

1. Run `clearTimeout` with `timeout`.

#### `unnamed function at line 26 column 18`

Source: [line 26](../ui/src/shared/components/CopyFeedback.tsx#L26).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Run `navigator.clipboard.writeText` with `text`.
2. Update feedback to `success`.
3. If this work fails: Update feedback to `Copy unavailable`.
4. Update attempt to the event function documented separately below.

#### `unnamed function at line 33 column 22`

Source: [line 33](../ui/src/shared/components/CopyFeedback.tsx#L33).

**Inputs:** `value`: value.

**Output:** The result of `value` plus `1`.

**Steps:**

1. `value` plus `1`.

### `ui/src/shared/components/DataTable.test.tsx`

[Open file](../ui/src/shared/components/DataTable.test.tsx)

#### `unnamed function at line 4 column 94`

Source: [line 4](../ui/src/shared/components/DataTable.test.tsx#L4).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Prepare `open` from run `vi.fn`.
2. Run `render` with the visible controls described by this function.
3. Prepare `table` from run `screen.getByRole` with `table`, the grouped values `name`: `Orders`.
4. Run `fireEvent.click` with run `within(table).getByText` with `Scheduled`.
5. Run `expect(open).not.toHaveBeenCalled`.
6. Run `fireEvent.click` with run `screen.getByRole` with `button`, the grouped values `name`: `Sort Qty`.
7. Run `expect(within(table).getAllByRole("row")[1]).toHaveTextContent` with `100`.
8. Run `fireEvent.click` with run `screen.getByRole` with `button`, the grouped values `name`: `Sort Qty`.
9. Run `expect(within(table).getAllByRole("row")[1]).toHaveTextContent` with `2`.
10. Run `fireEvent.click` with run `screen.getByRole` with `button`, the grouped values `name`: `Filter Name`.
11. Run `fireEvent.change` with run `screen.getByRole` with `searchbox`, the grouped values `name`: `Filter Name`, the grouped values `target`: the grouped values `value`: `Outside`.
12. Run `expect(within(table).getByText("Outside first page")).toBeVisible`.
13. Run `expect(within(table).queryByText("Second")).not.toBeInTheDocument`.
14. Run `fireEvent.click` with run `within(table).getByText` with `Outside first page`.
15. Run `expect(open).toHaveBeenCalledTimes` with `1`.

#### `unnamed function at line 20 column 22`

Source: [line 20](../ui/src/shared/components/DataTable.test.tsx#L20).

**Inputs:** `row`: row.

**Output:** The result of `row` → `pending`.

**Steps:**

1. `row` → `pending`.

### `ui/src/shared/components/DataTable.tsx`

[Open file](../ui/src/shared/components/DataTable.tsx)

#### `DataTable`

Source: [line 20](../ui/src/shared/components/DataTable.tsx#L20).

**Inputs:** `data`: all rows; `columns`: names and values to show; `onRow`: optional action when a row opens; `label`: table name; `isVirtual`: draw only the nearby rows while scrolling; `pageSize`: rows per page; `showPagination`: show page buttons; `compactHeaders`: combine header controls for narrow tables; `isRowDisabled`: identify rows that cannot open; `rowClassName` and `rowStyle`: optional row appearance.

**Output:** A table with sorting, filters, optional pages and row actions.

**Steps:**

1. Remember the selected sorting order and column filters.
2. Apply filters and sorting to all supplied rows, then choose the current page.
3. When page size changes, update the number of rows shown.
4. For large scrolling tables, calculate the nearby rows and leave matching space above and below them.
5. Display each column name with sorting and filter controls. Compact headers keep these actions in one menu.
6. Display the selected rows. Disabled scheduled rows cannot open by mouse or keyboard.
7. Show an empty result message when no rows match, and page controls when requested.

#### `unnamed function at line 61 column 13`

Source: [line 61](../ui/src/shared/components/DataTable.tsx#L61).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. When `pageSize`: Run `table.setPageSize` with `pageSize`.

#### `getScrollElement`

Source: [line 67](../ui/src/shared/components/DataTable.tsx#L67).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The result of `scrollRef` → `current`.

**Steps:**

1. `scrollRef` → `current`.

#### `estimateSize`

Source: [line 68](../ui/src/shared/components/DataTable.tsx#L68).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The result of `52`.

**Steps:**

1. `52`.

#### `unnamed function at line 74 column 23`

Source: [line 74](../ui/src/shared/components/DataTable.tsx#L74).

**Inputs:** `item`: item.

**Output:** The result of the item at `item` → `index` in `rows`.

**Steps:**

1. The item at `item` → `index` in `rows`.

#### `unnamed function at line 89 column 42`

Source: [line 89](../ui/src/shared/components/DataTable.tsx#L89).

**Inputs:** `group`: group.

**Output:** The displayed controls.

**Steps:**

1. The visible controls described by this function.

#### `unnamed function at line 91 column 36`

Source: [line 91](../ui/src/shared/components/DataTable.tsx#L91).

**Inputs:** `header`: header.

**Output:** The displayed controls.

**Steps:**

1. Prepare `name` from `header` → `column` → `columnDef` → `header` when typeof header.column.columnDef.header equals `string`; otherwise `header` → `column` → `id`.
2. Prepare `sorted` from run `header.column.getIsSorted`.
3. Prepare `filtered` from not not run `header.column.getFilterValue`.
4. Return the visible controls described by this function.

#### `unnamed function at line 139 column 44`

Source: [line 139](../ui/src/shared/components/DataTable.tsx#L139).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The result of run `header.column.toggleSorting` with no.

**Steps:**

1. Run `header.column.toggleSorting` with no.

#### `unnamed function at line 147 column 44`

Source: [line 147](../ui/src/shared/components/DataTable.tsx#L147).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The result of run `header.column.toggleSorting` with yes.

**Steps:**

1. Run `header.column.toggleSorting` with yes.

#### `unnamed function at line 160 column 43`

Source: [line 160](../ui/src/shared/components/DataTable.tsx#L160).

**Inputs:** `event`: event.

**Output:** The result of run `header.column.setFilterValue` with `event` → `target` → `value`.

**Steps:**

1. Run `header.column.setFilterValue` with `event` → `target` → `value`.

#### `unnamed function at line 169 column 42`

Source: [line 169](../ui/src/shared/components/DataTable.tsx#L169).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Run `header.column.clearSorting`.
2. Run `header.column.setFilterValue` with ``.

#### `unnamed function at line 229 column 47`

Source: [line 229](../ui/src/shared/components/DataTable.tsx#L229).

**Inputs:** `event`: event.

**Output:** The result of run `header.column.setFilterValue` with `event` → `target` → `value`.

**Steps:**

1. Run `header.column.setFilterValue` with `event` → `target` → `value`.

#### `unnamed function at line 238 column 46`

Source: [line 238](../ui/src/shared/components/DataTable.tsx#L238).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The result of run `header.column.setFilterValue` with ``.

**Steps:**

1. Run `header.column.setFilterValue` with ``.

#### `unnamed function at line 265 column 26`

Source: [line 265](../ui/src/shared/components/DataTable.tsx#L265).

**Inputs:** `row`: row.

**Output:** The displayed controls.

**Steps:**

1. Prepare `disabled` from run `isRowDisabled` with `row` → `original` or, if missing, no.
2. Return the visible controls described by this function.

#### `unnamed function at line 277 column 28`

Source: [line 277](../ui/src/shared/components/DataTable.tsx#L277).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. When not `disabled`: Run `onRow` with `row` → `original`.

#### `unnamed function at line 280 column 30`

Source: [line 280](../ui/src/shared/components/DataTable.tsx#L280).

**Inputs:** `event`: event.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. When `event` → `key` equals `Enter` and not `disabled`: Run `onRow` with `row` → `original`.

#### `unnamed function at line 285 column 46`

Source: [line 285](../ui/src/shared/components/DataTable.tsx#L285).

**Inputs:** `cell`: cell.

**Output:** The result of the visible controls described by this function.

**Steps:**

1. The visible controls described by this function.

#### `unnamed function at line 322 column 24`

Source: [line 322](../ui/src/shared/components/DataTable.tsx#L322).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The result of run `table.previousPage`.

**Steps:**

1. Run `table.previousPage`.

#### `unnamed function at line 330 column 24`

Source: [line 330](../ui/src/shared/components/DataTable.tsx#L330).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The result of run `table.nextPage`.

**Steps:**

1. Run `table.nextPage`.

### `ui/src/shared/components/DialogActions.tsx`

[Open file](../ui/src/shared/components/DialogActions.tsx)

#### `DialogActions`

Source: [line 3](../ui/src/shared/components/DialogActions.tsx#L3).

**Inputs:** `children`: children.

**Output:** The displayed element and its supplied actions.

**Steps:**

1. Build the dialog actions display from the supplied values.

### `ui/src/shared/components/IconButton.tsx`

[Open file](../ui/src/shared/components/IconButton.tsx)

#### `unnamed function at line 11 column 3`

Source: [line 11](../ui/src/shared/components/IconButton.tsx#L11).

**Inputs:** `label`: label; `className`: class name; `children`: children; `...props`: ...props; `ref`: ref.

**Output:** The displayed element and its supplied actions.

**Steps:**

1. The visible controls described by this function.

### `ui/src/shared/components/InfoHelp.tsx`

[Open file](../ui/src/shared/components/InfoHelp.tsx)

#### `InfoHelp`

Source: [line 5](../ui/src/shared/components/InfoHelp.tsx#L5).

**Inputs:** `label`: label; `children`: children.

**Output:** The displayed element and its supplied actions.

**Steps:**

1. Build the info help display from the supplied values.

### `ui/src/shared/components/InstrumentFilter.tsx`

[Open file](../ui/src/shared/components/InstrumentFilter.tsx)

#### `InstrumentFilter`

Source: [line 9](../ui/src/shared/components/InstrumentFilter.tsx#L9).

**Inputs:** `symbols`: symbols; `selected`: selected; `onChange`: on change; `mode`: mode.

**Output:** The displayed element and its supplied actions.

**Steps:**

1. Build the instrument filter display with No matching instruments.

#### `unnamed function at line 23 column 34`

Source: [line 23](../ui/src/shared/components/InstrumentFilter.tsx#L23).

**Inputs:** `symbol`: symbol.

**Output:** The result of run `symbol.toLowerCase().includes` with run `query.trim().toLowerCase`.

**Steps:**

1. Run `symbol.toLowerCase().includes` with run `query.trim().toLowerCase`.

#### `choose`

Source: [line 26](../ui/src/shared/components/InstrumentFilter.tsx#L26).

**Inputs:** `symbol`: symbol.

**Output:** The described value or collection; errors stop the operation instead.

**Steps:**

1. When `isSingle`: Run `onChange` with the grouped values `symbol`. Update is open to no. Finish this operation without a separate value.
2. Prepare `current` from `selected` when `selected` → `length`; otherwise `symbols`.
3. Prepare `next` from run `current.filter` with the event function documented separately below when run `current.includes` with `symbol`; otherwise the grouped values the existing values from `current`, `symbol`.
4. When not `next` → `length`: Finish this operation without a separate value.
5. Run `onChange` with the grouped values  when `next` → `length` equals `symbols` → `length`; otherwise `next`.

#### `unnamed function at line 34 column 24`

Source: [line 34](../ui/src/shared/components/InstrumentFilter.tsx#L34).

**Inputs:** `item`: item.

**Output:** The result of `item` differs from `symbol`.

**Steps:**

1. `item` differs from `symbol`.

#### `unnamed function at line 43 column 21`

Source: [line 43](../ui/src/shared/components/InstrumentFilter.tsx#L43).

**Inputs:** `open`: open.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Update is open to `open`.
2. When not `open`: Update query to ``.

#### `unnamed function at line 72 column 23`

Source: [line 72](../ui/src/shared/components/InstrumentFilter.tsx#L72).

**Inputs:** `event`: event.

**Output:** The result of update query to `event` → `target` → `value`.

**Steps:**

1. Update query to `event` → `target` → `value`.

#### `unnamed function at line 85 column 26`

Source: [line 85](../ui/src/shared/components/InstrumentFilter.tsx#L85).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The result of run `onChange` with the grouped values .

**Steps:**

1. Run `onChange` with the grouped values .

#### `unnamed function at line 93 column 26`

Source: [line 93](../ui/src/shared/components/InstrumentFilter.tsx#L93).

**Inputs:** `symbol`: symbol.

**Output:** The displayed element and its supplied actions.

**Steps:**

1. Prepare `isSelected` from the item at `0` in `selected` or, if missing, the item at `0` in `symbols` equals `symbol` when `isSingle`; otherwise not `selected` → `length` or run `selected.includes` with `symbol`.
2. Return the visible controls described by this function.

#### `unnamed function at line 104 column 28`

Source: [line 104](../ui/src/shared/components/InstrumentFilter.tsx#L104).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The result of run `choose` with `symbol`.

**Steps:**

1. Run `choose` with `symbol`.

### `ui/src/shared/components/KeyValueList.tsx`

[Open file](../ui/src/shared/components/KeyValueList.tsx)

#### `KeyValueList`

Source: [line 2](../ui/src/shared/components/KeyValueList.tsx#L2).

**Inputs:** `values`: values.

**Output:** The displayed element and its supplied actions.

**Steps:**

1. Build the key value list display from the supplied values.

#### `unnamed function at line 5 column 35`

Source: [line 5](../ui/src/shared/components/KeyValueList.tsx#L5).

**Inputs:** `[key, value]`: [key, value].

**Output:** The displayed element and its supplied actions.

**Steps:**

1. The visible controls described by this function.

### `ui/src/shared/components/Metric.tsx`

[Open file](../ui/src/shared/components/Metric.tsx)

#### `Metric`

Source: [line 2](../ui/src/shared/components/Metric.tsx#L2).

**Inputs:** `label`: label; `value`: value.

**Output:** The displayed element and its supplied actions.

**Steps:**

1. Build the metric display from the supplied values.

### `ui/src/shared/components/Modal.tsx`

[Open file](../ui/src/shared/components/Modal.tsx)

#### `Modal`

Source: [line 8](../ui/src/shared/components/Modal.tsx#L8).

**Inputs:** `isOpen`: is open; `onOpenChange`: on open change; `title`: title; `description`: description; `closeLabel`: close label; `children`: children; `actions`: actions; `className`: class name.

**Output:** The displayed element and its supplied actions.

**Steps:**

1. Build the modal display from the supplied values.

### `ui/src/shared/components/NumericParameter.tsx`

[Open file](../ui/src/shared/components/NumericParameter.tsx)

#### `NumericParameter`

Source: [line 4](../ui/src/shared/components/NumericParameter.tsx#L4).

**Inputs:** `label`: label; `hint`: hint; `min`: min; `max`: max; `step`: step; `value`: value; `onChange`: on change.

**Output:** The displayed element and its supplied actions.

**Steps:**

1. Build the numeric parameter display from the supplied values.

#### `unnamed function at line 23 column 13`

Source: [line 23](../ui/src/shared/components/NumericParameter.tsx#L23).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The result of update draft to run `String` with `value`.

**Steps:**

1. Update draft to run `String` with `value`.

#### `bounded`

Source: [line 24](../ui/src/shared/components/NumericParameter.tsx#L24).

**Inputs:** `number`: number.

**Output:** The result of run `Number` with run `Math.min(max, Math.max(min, Math.round(number / step) * step)).toFixed` with `6`.

**Steps:**

1. Run `Number` with run `Math.min(max, Math.max(min, Math.round(number / step) * step)).toFixed` with `6`.

#### `unnamed function at line 41 column 19`

Source: [line 41](../ui/src/shared/components/NumericParameter.tsx#L41).

**Inputs:** `event`: event.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Prepare `text` from `event` → `target` → `value`.
2. Update draft to `text`.
3. Prepare `next` from run `Number` with `text`.
4. When `text` differs from `` and run `Number.isFinite` with `next` and `next` is at least `min` and `next` is at most `max`: Run `onChange` with run `bounded` with `next`.

#### `unnamed function at line 53 column 17`

Source: [line 53](../ui/src/shared/components/NumericParameter.tsx#L53).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Prepare `next` from `value` when `draft` equals `` or not run `Number.isFinite` with run `Number` with `draft`; otherwise run `bounded` with run `Number` with `draft`.
2. Update draft to run `String` with `next`.
3. Run `onChange` with `next`.

### `ui/src/shared/components/ReviewCard.tsx`

[Open file](../ui/src/shared/components/ReviewCard.tsx)

#### `ReviewCard`

Source: [line 3](../ui/src/shared/components/ReviewCard.tsx#L3).

**Inputs:** `icon`: icon; `title`: title; `value`: value; `unit`: unit; `children`: children.

**Output:** The displayed element and its supplied actions.

**Steps:**

1. Build the review card display from the supplied values.

### `ui/src/shared/components/SearchField.tsx`

[Open file](../ui/src/shared/components/SearchField.tsx)

#### `unnamed function at line 13 column 3`

Source: [line 13](../ui/src/shared/components/SearchField.tsx#L13).

**Inputs:** `children`: children; `className`: class name; `...props`: ...props; `ref`: ref.

**Output:** The displayed element and its supplied actions.

**Steps:**

1. The visible controls described by this function.

#### `unnamed function at line 28 column 3`

Source: [line 28](../ui/src/shared/components/SearchField.tsx#L28).

**Inputs:** `label`: label; `containerClassName`: container class name; `...props`: ...props; `ref`: ref.

**Output:** The displayed element and its supplied actions.

**Steps:**

1. The visible controls described by this function.

### `ui/src/shared/components/SearchSelect.tsx`

[Open file](../ui/src/shared/components/SearchSelect.tsx)

#### `SearchSelect`

Source: [line 7](../ui/src/shared/components/SearchSelect.tsx#L7).

**Inputs:** `label`: label; `value`: value; `onChange`: on change; `options`: options; `placeholder`: placeholder; `disabled`: disabled.

**Output:** A searchable single-choice control.

**Steps:**

1. Find the selected item and filter choices by the entered text.
2. Open a searchable popup from the named button.
3. Allow arrow keys, Home and End to move between choices.
4. When a choice is selected, pass its value back, close the popup and clear the search.

#### `unnamed function at line 26 column 33`

Source: [line 26](../ui/src/shared/components/SearchSelect.tsx#L26).

**Inputs:** `option`: option.

**Output:** The result of `option` → `value` equals `value`.

**Steps:**

1. `option` → `value` equals `value`.

#### `unnamed function at line 27 column 34`

Source: [line 27](../ui/src/shared/components/SearchSelect.tsx#L27).

**Inputs:** `option`: option.

**Output:** The result of run ``${option.label} ${option.description ?? ""}`.

**Steps:**

1. Run ``${option.label} ${option.description ?? ""}`
      .toLowerCase()
      .includes` with run `query.toLowerCase`.

#### `unnamed function at line 37 column 23`

Source: [line 37](../ui/src/shared/components/SearchSelect.tsx#L37).

**Inputs:** `open`: open.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Update is open to `open`.
2. When not `open`: Update query to ``.

#### `unnamed function at line 65 column 25`

Source: [line 65](../ui/src/shared/components/SearchSelect.tsx#L65).

**Inputs:** `event`: event.

**Output:** The result of update query to `event` → `target` → `value`.

**Steps:**

1. Update query to `event` → `target` → `value`.

#### `unnamed function at line 67 column 26`

Source: [line 67](../ui/src/shared/components/SearchSelect.tsx#L67).

**Inputs:** `event`: event.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. When `event` → `key` equals `ArrowDown` and `visible` → `length`: Run `event.preventDefault`. Run `optionRefs.current[0]?.focus`.

#### `unnamed function at line 75 column 28`

Source: [line 75](../ui/src/shared/components/SearchSelect.tsx#L75).

**Inputs:** `option`: option; `index`: index.

**Output:** The displayed element and its supplied actions.

**Steps:**

1. The visible controls described by this function.

#### `unnamed function at line 77 column 24`

Source: [line 77](../ui/src/shared/components/SearchSelect.tsx#L77).

**Inputs:** `element`: element.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Set the item at `index` in `optionRefs` → `current` to `element`.

#### `unnamed function at line 80 column 30`

Source: [line 80](../ui/src/shared/components/SearchSelect.tsx#L80).

**Inputs:** `event`: event.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Prepare `next` from `index` plus `1` remainder after division by `visible` → `length` when `event` → `key` equals `ArrowDown`; otherwise `index` plus `visible` → `length` minus `1` remainder after division by `visible` → `length` when `event` → `key` equals `ArrowUp`; otherwise `0` when `event` → `key` equals `Home`; otherwise `visible` → `length` minus `1` when `event` → `key` equals `End`; otherwise -1.
2. When `next` is at least `0`: Run `event.preventDefault`. Run `optionRefs.current[next]?.focus`.

#### `unnamed function at line 100 column 28`

Source: [line 100](../ui/src/shared/components/SearchSelect.tsx#L100).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Run `onChange` with `option` → `value`.
2. Update is open to no.
3. Update query to ``.

### `ui/src/shared/components/SectionTabs.tsx`

[Open file](../ui/src/shared/components/SectionTabs.tsx)

#### `SectionTabs`

Source: [line 3](../ui/src/shared/components/SectionTabs.tsx#L3).

**Inputs:** `label`: label; `value`: value; `onChange`: on change; `options`: options.

**Output:** The displayed element and its supplied actions.

**Steps:**

1. Build the section tabs display from the supplied values.

#### `unnamed function at line 17 column 22`

Source: [line 17](../ui/src/shared/components/SectionTabs.tsx#L17).

**Inputs:** `option`: option.

**Output:** The displayed element and its supplied actions.

**Steps:**

1. The visible controls described by this function.

### `ui/src/shared/components/TimeWindowPicker.test.tsx`

[Picker tests](../ui/src/shared/components/TimeWindowPicker.test.tsx) check the available minute choices, the exact session end, equal and uneven quantities, and insufficient time at close.

### `ui/src/shared/components/TimeWindowPicker.tsx`

[TimeWindowPicker](../ui/src/shared/components/TimeWindowPicker.tsx) displays two IST dropdowns and previews the whole-lot split from [tradingRules](../ui/src/orders/tradingRules.ts). The composer derives the window from simulation time and any valid manual selection. The same timestamps drive the preview and submission.

### `ui/src/shared/components/Pagination.tsx`

[Pagination](../ui/src/shared/components/Pagination.tsx) provides the common record count, page indicator and navigation buttons for the FIX dashboard and TWAP runs. The shared table applies filters and sorting before paging.

### `ui/src/shared/components/ui.test.tsx`

[Open file](../ui/src/shared/components/ui.test.tsx)

#### `unnamed function at line 4 column 51`

Source: [line 4](../ui/src/shared/components/ui.test.tsx#L4).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Run `it` with `does not trigger a market intervention before explicit confirmation`, the event function documented separately below.
2. Run `it` with `provides a cancellation path and suppresses duplicate pending actions`, the event function documented separately below.

#### `unnamed function at line 5 column 77`

Source: [line 5](../ui/src/shared/components/ui.test.tsx#L5).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Prepare `confirm` from run `vi.fn`.
2. Run `render` with the visible controls described by this function.
3. Run `expect(confirm).not.toHaveBeenCalled`.
4. Run `fireEvent.click` with run `screen.getByRole` with `button`, the grouped values `name`: `Confirm`.
5. Run `expect(confirm).toHaveBeenCalledOnce`.

#### `unnamed function at line 10 column 23`

Source: [line 10](../ui/src/shared/components/ui.test.tsx#L10).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Take no action; this is the default implementation.

#### `unnamed function at line 21 column 79`

Source: [line 21](../ui/src/shared/components/ui.test.tsx#L21).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Prepare `change` from run `vi.fn`.
2. Prepare `{ rerender }` from run `render` with the visible controls described by this function.
3. Run `fireEvent.click` with run `screen.getByRole` with `button`, the grouped values `name`: `Close Confirmation`.
4. Run `expect(change).toHaveBeenCalledWith` with no.
5. Run `rerender` with the visible controls described by this function.
6. Run `expect(
      screen.getByRole("button", { name: "Start simulation" }),
    ).toBeDisabled`.

#### `unnamed function at line 29 column 20`

Source: [line 29](../ui/src/shared/components/ui.test.tsx#L29).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Take no action; this is the default implementation.

### `ui/src/shared/components/ui.tsx`

[Open file](../ui/src/shared/components/ui.tsx)

#### `cn`

Source: [line 11](../ui/src/shared/components/ui.tsx#L11).

**Inputs:** `...values`: ...values.

**Output:** The result of run `twMerge` with run `clsx` with `values`.

**Steps:**

1. Run `twMerge` with run `clsx` with `values`.

#### `unnamed function at line 30 column 3`

Source: [line 30](../ui/src/shared/components/ui.tsx#L30).

**Inputs:** `className`: class name; `variant`: variant; `isLoading`: is loading; `children`: children; `disabled`: disabled; `...props`: ...props; `ref`: ref.

**Output:** The displayed element and its supplied actions.

**Steps:**

1. The visible controls described by this function.

#### `Segmented`

Source: [line 43](../ui/src/shared/components/ui.tsx#L43).

**Inputs:** `value`: value; `onChange`: on change; `options`: options; `label`: label.

**Output:** The displayed element and its supplied actions.

**Steps:**

1. Build the segmented display from the supplied values.

#### `unnamed function at line 59 column 22`

Source: [line 59](../ui/src/shared/components/ui.tsx#L59).

**Inputs:** `next`: next.

**Output:** The result of `next` and run `onChange` with `next`.

**Steps:**

1. `next` and run `onChange` with `next`.

#### `unnamed function at line 62 column 20`

Source: [line 62](../ui/src/shared/components/ui.tsx#L62).

**Inputs:** `option`: option.

**Output:** The displayed element and its supplied actions.

**Steps:**

1. The visible controls described by this function.

#### `Field`

Source: [line 71](../ui/src/shared/components/ui.tsx#L71).

**Inputs:** `label`: label; `hint`: hint; `children`: children.

**Output:** The displayed element and its supplied actions.

**Steps:**

1. Build the field display from the supplied values.

#### `Badge`

Source: [line 89](../ui/src/shared/components/ui.tsx#L89).

**Inputs:** `children`: children; `tone`: tone.

**Output:** The displayed element and its supplied actions.

**Steps:**

1. Build the badge display from the supplied values.

#### `ErrorNotice`

Source: [line 99](../ui/src/shared/components/ui.tsx#L99).

**Inputs:** `message`: message.

**Output:** The displayed element and its supplied actions.

**Steps:**

1. Build the error notice display from the supplied values.

#### `EmptyState`

Source: [line 107](../ui/src/shared/components/ui.tsx#L107).

**Inputs:** `title`: title; `description`: description; `children`: children.

**Output:** The displayed element and its supplied actions.

**Steps:**

1. Build the empty state display from the supplied values.

#### `Sheet`

Source: [line 128](../ui/src/shared/components/ui.tsx#L128).

**Inputs:** `isOpen`: is open; `onOpenChange`: on open change; `title`: title; `description`: description; `children`: children.

**Output:** The displayed element and its supplied actions.

**Steps:**

1. Build the sheet display from the supplied values.

#### `ConfirmEvent`

Source: [line 164](../ui/src/shared/components/ui.tsx#L164).

**Inputs:** `isOpen`: is open; `onOpenChange`: on open change; `title`: title; `description`: description; `onConfirm`: on confirm; `isBusy`: is busy.

**Output:** The displayed element and its supplied actions.

**Steps:**

1. Build the confirm event display from the supplied values.

### `ui/src/shared/hooks/useBackend.ts`

[Open file](../ui/src/shared/hooks/useBackend.ts)

#### `useBackend`

Source: [line 8](../ui/src/shared/hooks/useBackend.ts#L8).

**Inputs:** `isPreview`: is preview.

**Output:** The displayed element and its supplied actions.

**Steps:**

1. Build the use backend display from the supplied values.

#### `unnamed function at line 9 column 13`

Source: [line 9](../ui/src/shared/hooks/useBackend.ts#L9).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The displayed element and its supplied actions.

**Steps:**

1. When `isPreview`: Finish this operation without a separate value.
2. Prepare `isDisposed` from no.
3. Prepare `pollTimer` from the supplied value.
4. Prepare `hasConfiguration` from no.
5. Prepare `poll` from the event function documented separately below.
6. Void poll().
7. Return the event function documented separately below.

#### `poll`

Source: [line 14](../ui/src/shared/hooks/useBackend.ts#L14).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The displayed element and its supplied actions.

**Steps:**

1. Build the poll display from the supplied values.

#### `unnamed function at line 36 column 47`

Source: [line 36](../ui/src/shared/hooks/useBackend.ts#L36).

**Inputs:** `item`: item.

**Output:** The result of `item` → `instrument` → `symbol`.

**Steps:**

1. `item` → `instrument` → `symbol`.

#### `unnamed function at line 48 column 12`

Source: [line 48](../ui/src/shared/hooks/useBackend.ts#L48).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Set `isDisposed` to yes.
2. Run `clearTimeout` with `pollTimer`.

#### `unnamed function at line 53 column 13`

Source: [line 53](../ui/src/shared/hooks/useBackend.ts#L53).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The value produced by the described operation.

**Steps:**

1. When `isPreview`: Finish this operation without a separate value.
2. Prepare `isDisposed` from no.
3. Prepare `retryTimer` from the supplied value.
4. Prepare `socket` from the supplied value.
5. Prepare `previousSymbols` from the grouped values .
6. Prepare `connect` from the event function documented separately below.
7. Prepare `sync` from the event function documented separately below.
8. Prepare `unsubscribe` from run `useWorkspace.subscribe` with the event function documented separately below.
9. Run `connect`.
10. Return the event function documented separately below.

#### `connect`

Source: [line 59](../ui/src/shared/hooks/useBackend.ts#L59).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Run `useWorkspace.getState().set` with the grouped values `connection`: `connecting`.
2. Set `socket` to `new WebSocket( ${location.protocol === "https:" ? "wss" : "ws"}://${location.host}/ws/market, )`.
3. Set `socket` → `onopen` to the event function documented separately below.
4. Set `socket` → `onmessage` to the event function documented separately below.
5. Set `socket` → `onclose` to the event function documented separately below.

#### `unnamed function at line 64 column 23`

Source: [line 64](../ui/src/shared/hooks/useBackend.ts#L64).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Run `useWorkspace
          .getState()
          .set` with the grouped values `connection`: `connected`, `streamFailure`: no value.
2. Set `previousSymbols` to the grouped values .
3. Run `sync`.

#### `unnamed function at line 71 column 26`

Source: [line 71](../ui/src/shared/hooks/useBackend.ts#L71).

**Inputs:** `event`: event.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Run `useWorkspace.getState().ingest` with run `JSON.parse` with `event` → `data`.
2. If this work fails: Run `useWorkspace.getState().set` with the grouped values `streamFailure`: `Unreadable market stream. Reconnect to recover.`.

#### `unnamed function at line 80 column 24`

Source: [line 80](../ui/src/shared/hooks/useBackend.ts#L80).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. When not `isDisposed`: Run `useWorkspace.getState().set` with the grouped values `connection`: `offline`. Set `retryTimer` to update timeout to `connect`, `2000`.

#### `sync`

Source: [line 87](../ui/src/shared/hooks/useBackend.ts#L87).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The described value or collection; errors stop the operation instead.

**Steps:**

1. When `socket` → `readyState` differs from `WebSocket` → `OPEN`: Finish this operation without a separate value.
2. Prepare `symbols` from run `useWorkspace.getState` → `subscribedSymbols`.
3. Prepare `added` from run `symbols.filter` with the event function documented separately below.
4. Prepare `removed` from run `previousSymbols.filter` with the event function documented separately below.
5. When `removed` → `length`: Run `socket.send` with run `JSON.stringify` with the grouped values `action`: `unsubscribe`, `symbols`: `removed`.
6. When `added` → `length`: Run `socket.send` with run `JSON.stringify` with the grouped values `action`: `subscribe`, `symbols`: `added`.
7. Set `previousSymbols` to the grouped values the existing values from `symbols`.

#### `unnamed function at line 91 column 9`

Source: [line 91](../ui/src/shared/hooks/useBackend.ts#L91).

**Inputs:** `symbol`: symbol.

**Output:** The result of not run `previousSymbols.includes` with `symbol`.

**Steps:**

1. Not run `previousSymbols.includes` with `symbol`.

#### `unnamed function at line 94 column 9`

Source: [line 94](../ui/src/shared/hooks/useBackend.ts#L94).

**Inputs:** `symbol`: symbol.

**Output:** The result of not run `symbols.includes` with `symbol`.

**Steps:**

1. Not run `symbols.includes` with `symbol`.

#### `unnamed function at line 104 column 48`

Source: [line 104](../ui/src/shared/hooks/useBackend.ts#L104).

**Inputs:** `state`: state.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. When `state` → `subscribedSymbols` differs from `previousSymbols`: Run `sync`.

#### `unnamed function at line 108 column 12`

Source: [line 108](../ui/src/shared/hooks/useBackend.ts#L108).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Set `isDisposed` to yes.
2. Run `clearTimeout` with `retryTimer`.
3. Run `unsubscribe`.
4. Run `socket?.close`.

#### `unnamed function at line 115 column 13`

Source: [line 115](../ui/src/shared/hooks/useBackend.ts#L115).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The value produced by the described operation.

**Steps:**

1. When `isPreview`: Finish this operation without a separate value.
2. Prepare `isDisposed` from no.
3. Prepare `socket` from the supplied value.
4. Prepare `timer` from the supplied value.
5. Prepare `connect` from the event function documented separately below.
6. Run `connect`.
7. Return the event function documented separately below.

#### `connect`

Source: [line 120](../ui/src/shared/hooks/useBackend.ts#L120).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Set `socket` to `new WebSocket( ${location.protocol === "https:" ? "wss" : "ws"}://${location.host}/ws/fix, )`.
2. Set `socket` → `onopen` to the event function documented separately below.
3. Set `socket` → `onmessage` to the event function documented separately below.
4. Set `socket` → `onclose` to the event function documented separately below.

#### `unnamed function at line 124 column 23`

Source: [line 124](../ui/src/shared/hooks/useBackend.ts#L124).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The result of run `useWorkspace.getState().set` with the grouped values `fixConnection`: `connected`.

**Steps:**

1. Run `useWorkspace.getState().set` with the grouped values `fixConnection`: `connected`.

#### `unnamed function at line 126 column 26`

Source: [line 126](../ui/src/shared/hooks/useBackend.ts#L126).

**Inputs:** `event`: event.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Prepare `data` from run `JSON.parse` with `event` → `data`.
2. When `data` → `sessions`: Run `useWorkspace.getState().set` with the grouped values `sessions`: `data` → `sessions`, `fixRevision`: run `useWorkspace.getState` → `fixRevision` plus `1`.
3. If this work fails: 

#### `unnamed function at line 138 column 24`

Source: [line 138](../ui/src/shared/hooks/useBackend.ts#L138).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. When not `isDisposed`: Run `useWorkspace.getState().set` with the grouped values `fixConnection`: `offline`. Set `timer` to update timeout to `connect`, `2000`.

#### `unnamed function at line 146 column 12`

Source: [line 146](../ui/src/shared/hooks/useBackend.ts#L146).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Set `isDisposed` to yes.
2. Run `clearTimeout` with `timer`.
3. Run `socket?.close`.

### `ui/src/shared/hooks/useOrderEvidence.ts`

[Open file](../ui/src/shared/hooks/useOrderEvidence.ts)

Named definitions:

- `Tags` (line 2): A named set of fields or actions.
- `Trace` (line 3): A named set of fields or actions.
- `Snapshot` (line 29): A named set of fields or actions.

#### `useOrderEvidence`

Source: [line 46](../ui/src/shared/hooks/useOrderEvidence.ts#L46).

**Inputs:** `isPreview`: is preview.

**Output:** The displayed element and its supplied actions.

**Steps:**

1. Build the use order evidence display from the supplied values.

#### `unnamed function at line 50 column 13`

Source: [line 50](../ui/src/shared/hooks/useOrderEvidence.ts#L50).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The value produced by the described operation.

**Steps:**

1. When `isPreview`: Finish this operation without a separate value.
2. Prepare `isDisposed` from no.
3. Prepare `timer` from the supplied value.
4. `async function refresh() { try { const response = await fetch("/api/verification"); if (!response.ok) throw new Error("Verification service unavailable"); const value: Snapshot = await response.json(); if (!isDisposed) { setSnapshot(value); setConnectionError(""); } } catch (failure) { if (!isDisposed) setConnectionError(String(failure)); } finally { if (!isDisposed) timer = setTimeout(refresh, 700); } }`.
5. Void refresh().
6. Return the event function documented separately below.

#### `refresh`

Source: [line 54](../ui/src/shared/hooks/useOrderEvidence.ts#L54).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Prepare `response` from run `fetch` with `/api/verification`.
2. When not `response` → `ok`: Stop with an error: `new Error("Verification service unavailable")`.
3. Prepare `value` from run `response.json`.
4. When not `isDisposed`: Update snapshot to `value`. Update connection error to ``.
5. If this work fails: When not `isDisposed`: Update connection error to run `String` with `failure`.
6. Always finish by: When not `isDisposed`: Set `timer` to update timeout to `refresh`, `700`.

#### `unnamed function at line 70 column 12`

Source: [line 70](../ui/src/shared/hooks/useOrderEvidence.ts#L70).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Set `isDisposed` to yes.
2. Run `clearTimeout` with `timer`.

### `ui/src/shared/hooks/useTradingData.ts`

[Open file](../ui/src/shared/hooks/useTradingData.ts)

Named definitions:

- `TradingJob` (line 3): A named set of fields or actions.
- `Context` (line 21): A named set of fields or actions.

#### `useTradingData`

Source: [line 38](../ui/src/shared/hooks/useTradingData.ts#L38).

**Inputs:** `isPreview`: whether the screen is showing sample data.

**Output:** Current simulation details, algorithm runs, permitted combinations, a way to update the displayed runs, and any loading failure.

**Steps:**

1. Prepare empty values for the simulation, runs and permitted choices.
2. In sample preview mode, leave real services untouched.
3. Otherwise request the current trading view.
4. If the request succeeds and the screen is still open, replace its displayed values and clear the previous error.
5. If it fails, show the failure instead.
6. Wait 700 milliseconds after each attempt before refreshing again.
7. When the screen closes, stop the next refresh and ignore any late reply.

#### `unnamed function at line 51 column 13`

Source: [line 51](../ui/src/shared/hooks/useTradingData.ts#L51).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The described value or collection; errors stop the operation instead.

**Steps:**

1. When `isPreview`: Finish this operation without a separate value.
2. Prepare `disposed` from no.
3. Prepare `timer` from the supplied value.
4. Prepare `refresh` from the event function documented separately below.
5. Void refresh().
6. Return the event function documented separately below.

#### `refresh`

Source: [line 55](../ui/src/shared/hooks/useTradingData.ts#L55).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Prepare `response` from run `fetch` with `/api/trading`.
2. When not `response` → `ok`: Stop with an error: `new Error("Trading service unavailable")`.
3. Prepare `data` from run `response.json`.
4. When not `disposed`: Update context to `data` → `context`. Update jobs to `data` → `algorithms`. Update compatibility to `data` → `compatibility` or, if missing, the grouped values . Update poll error to ``.
5. If this work fails: When not `disposed`: Update poll error to run `String` with `failure`.
6. Always finish by: When not `disposed`: Set `timer` to update timeout to `refresh`, `700`.

#### `unnamed function at line 73 column 12`

Source: [line 73](../ui/src/shared/hooks/useTradingData.ts#L73).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Set `disposed` to yes.
2. Run `clearTimeout` with `timer`.

### `ui/src/shared/lib/api.ts`

[Open file](../ui/src/shared/lib/api.ts)

#### `request`

Source: [line 7](../ui/src/shared/lib/api.ts#L7).

**Inputs:** `path`: path; `init`: init.

**Output:** The described value or collection; errors stop the operation instead.

**Steps:**

1. Prepare `response` from run `fetch` with `path`, the grouped values the existing values from `init`, `headers`: the grouped values the existing values from the grouped values `Content-Type`: `application/json` when `init` → `body` and not `init` → `body` instanceof `FormData`; otherwise the grouped values , the existing values from `init` → `headers`.
2. Prepare `text` from run `response.text`.
3. Prepare `data` from the supplied value.
4. Set `data` to run `JSON.parse` with `text` when `text`; otherwise `undefined`.
5. If this work fails: Set `data` to `undefined`.
6. When not `response` → `ok`: Stop with an error: `new Error( (data as { detail?: string; message?: string })?.detail ?? (data as { message?: string })?.message ?? Service returned ${response.status}. Check that the backend is running., )`.
7. Return `data`.

#### `post`

Source: [line 36](../ui/src/shared/lib/api.ts#L36).

**Inputs:** `path`: path; `body`: body.

**Output:** The displayed element and its supplied actions.

**Steps:**

1. Build the post display from the supplied values.

#### `downloadReport`

Source: [line 43](../ui/src/shared/lib/api.ts#L43).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Prepare `response` from run `fetch` with `/api/export.xlsx`.
2. When not `response` → `ok`: Stop with an error: `new Error( "Report could not be downloaded. Check run status and try again.", )`.
3. Prepare `url` from run `URL.createObjectURL` with run `response.blob`.
4. Prepare `link` from run `document.createElement` with `a`.
5. Set `link` → `href` to `url`.
6. Set `link` → `download` to `Replay Exchange-report.xlsx`.
7. Run `link.click`.
8. Update timeout to the event function documented separately below, `1000`.

#### `unnamed function at line 54 column 14`

Source: [line 54](../ui/src/shared/lib/api.ts#L54).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The result of run `URL.revokeObjectURL` with `url`.

**Steps:**

1. Run `URL.revokeObjectURL` with `url`.

### `ui/src/shared/lib/format.test.ts`

[Open file](../ui/src/shared/lib/format.test.ts)

#### `unnamed function at line 3 column 37`

Source: [line 3](../ui/src/shared/lib/format.test.ts#L3).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Run `it` with `keeps IST conversion separate from epoch storage`, the event function documented separately below.
2. Run `it` with `interpolates at most one sync interval during an outage`, the event function documented separately below.
3. Run `it` with `never advances a frozen clock or past the window end`, the event function documented separately below.
4. Run `it` with `distinguishes unavailable prices from zero`, the event function documented separately below.

#### `unnamed function at line 4 column 58`

Source: [line 4](../ui/src/shared/lib/format.test.ts#L4).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Prepare `timestamp` from run `Date.parse` with `2026-11-30T03:45:00Z`.
2. Run `expect(time(timestamp, true)).toBe` with `09:15:00`.
3. Run `expect(tradingDay(timestamp)).toBe` with `2026-11-30`.

#### `unnamed function at line 9 column 65`

Source: [line 9](../ui/src/shared/lib/format.test.ts#L9).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Run `expect(
      interpolateClock(
        { simTime: 10000, receivedAt: 100, isFrozen: false, windowEnd: 30000 },
        10000,
      ),
    ).toBe` with `11100`.

#### `unnamed function at line 17 column 62`

Source: [line 17](../ui/src/shared/lib/format.test.ts#L17).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Run `expect(
      interpolateClock(
        { simTime: 10000, receivedAt: 100, isFrozen: true, windowEnd: 30000 },
        200,
      ),
    ).toBe` with `10000`.
2. Run `expect(
      interpolateClock(
        { simTime: 10000, receivedAt: 100, isFrozen: false, windowEnd: 10050 },
        200,
      ),
    ).toBe` with `10050`.

#### `unnamed function at line 31 column 52`

Source: [line 31](../ui/src/shared/lib/format.test.ts#L31).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Run `expect(money(undefined)).toBe` with `—`.
2. Run `expect(money(0)).toBe` with `0.00`.
3. Run `expect(money(1234.5)).toBe` with `1,234.50`.

### `ui/src/shared/lib/format.ts`

[Open file](../ui/src/shared/lib/format.ts)

#### `time`

Source: [line 9](../ui/src/shared/lib/format.ts#L9).

**Inputs:** `timestamp`: timestamp; `seconds`: seconds.

**Output:** The result of run `timeFormatter.format(timestamp).slice` with `0`, `8` when `seconds`; otherwise `5` when `timestamp`; otherwise `—`.

**Steps:**

1. Run `timeFormatter.format(timestamp).slice` with `0`, `8` when `seconds`; otherwise `5` when `timestamp`; otherwise `—`.

#### `money`

Source: [line 12](../ui/src/shared/lib/format.ts#L12).

**Inputs:** `value`: value.

**Output:** The result of `—` when `value` equals `undefined` or not run `Number.isFinite` with `value`; otherwise run `new Intl.NumberFormat("en-IN", {.

**Steps:**

1. `—` when `value` equals `undefined` or not run `Number.isFinite` with `value`; otherwise run `new Intl.NumberFormat("en-IN", {
        minimumFractionDigits: 2,
        maximumFractionDigits: 2,
      }).format` with `value`.

#### `number`

Source: [line 19](../ui/src/shared/lib/format.ts#L19).

**Inputs:** `value`: value.

**Output:** The result of run `new Intl.NumberFormat("en-IN", { maximumFractionDigits: 0 }).format` with `value`.

**Steps:**

1. Run `new Intl.NumberFormat("en-IN", { maximumFractionDigits: 0 }).format` with `value`.

#### `tradingDay`

Source: [line 22](../ui/src/shared/lib/format.ts#L22).

**Inputs:** `timestamp`: timestamp.

**Output:** The result of run `new Intl.DateTimeFormat("en-CA", {.

**Steps:**

1. Run `new Intl.DateTimeFormat("en-CA", {
    timeZone: "Asia/Kolkata",
    year: "numeric",
    month: "2-digit",
    day: "2-digit",
  }).format` with `timestamp`.

#### `statusName`

Source: [line 29](../ui/src/shared/lib/format.ts#L29).

**Inputs:** `code`: code.

**Output:** The result of the item at run `String.fromCharCode` with `code` in the grouped values `0`: `New`, `1`: `Partially filled`, `2`: `Filled`, `4`: `Cancelled`, `5`: `Replaced`, `8`: `Rejected`, `C`: `Expired` or, if missing, run `String.fromCharCode` with `code`.

**Steps:**

1. The item at run `String.fromCharCode` with `code` in the grouped values `0`: `New`, `1`: `Partially filled`, `2`: `Filled`, `4`: `Cancelled`, `5`: `Replaced`, `8`: `Rejected`, `C`: `Expired` or, if missing, run `String.fromCharCode` with `code`.

#### `executionName`

Source: [line 39](../ui/src/shared/lib/format.ts#L39).

**Inputs:** `code`: code.

**Output:** The result of the item at run `String.fromCharCode` with `code` in the grouped values `0`: `Accepted`, `F`: `Trade`, `4`: `Cancelled`, `5`: `Replaced`, `8`: `Rejected`, `C`: `Expired`, `I`: `Status`, `D`: `Restated` or, if missing, run `String.fromCharCode` with `code`.

**Steps:**

1. The item at run `String.fromCharCode` with `code` in the grouped values `0`: `Accepted`, `F`: `Trade`, `4`: `Cancelled`, `5`: `Replaced`, `8`: `Rejected`, `C`: `Expired`, `I`: `Status`, `D`: `Restated` or, if missing, run `String.fromCharCode` with `code`.

#### `interpolateClock`

Source: [line 51](../ui/src/shared/lib/format.ts#L51).

**Inputs:** `sync`: sync; `now`: now.

**Output:** The value produced by the described operation.

**Steps:**

1. Return run `Math.min` with `sync` → `windowEnd` or `Infinity`, `sync` → `simTime` plus `0` when `sync` → `isFrozen`; otherwise run `Math.max` with `0`, run `Math.min` with `1100`, `now` minus `sync` → `receivedAt`.

### `ui/src/shared/lib/orderLabels.test.ts`

[Open file](../ui/src/shared/lib/orderLabels.test.ts)

#### `unnamed function at line 3 column 68`

Source: [line 3](../ui/src/shared/lib/orderLabels.test.ts#L3).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Run `expect(
    readableError("Exchange rejected the request: reason 3", [
      { reason: 3, responsibility: "PriceBandValidator" },
    ]),
  ).toBe` with `Exchange rejected the request: Order price or trigger price is outside the allowed price band`.
2. Run `expect(orderStatus("1")).toBe` with `Partially Filled`.
3. Run `expect(orderStatus("2")).toBe` with `Filled`.

### `ui/src/shared/lib/orderLabels.ts`

[Open file](../ui/src/shared/lib/orderLabels.ts)

#### `orderStatus`

Source: [line 2](../ui/src/shared/lib/orderLabels.ts#L2).

**Inputs:** `code`: code.

**Output:** The order status text.

**Steps:**

1. Return the item at `code` or, if missing, `` in the grouped values `0`: `New`, `1`: `Partially Filled`, `2`: `Filled`, `3`: `Done for Day`, `4`: `Canceled`, `5`: `Replaced`, `6`: `Pending Cancel`, `7`: `Stopped`, `8`: `Rejected`, `9`: `Suspended`, `A`: `Pending New`, `B`: `Calculated`, `C`: `Expired`, `D`: `Accepted for Bidding`, `E`: `Pending Replace` or, if missing, `Unknown Status (${code})` when `code`; otherwise `Cancel / Replace Rejected`.

#### `engineReason`

Source: [line 27](../ui/src/shared/lib/orderLabels.ts#L27).

**Inputs:** `code`: code; `responsibility`: responsibility.

**Output:** The engine reason text.

**Steps:**

1. When `code` equals `3` and run `responsibility.includes` with `PriceBand`: Return `Order price or trigger price is outside the allowed price band`.
2. When `code` equals `3` and run `responsibility.includes` with `LotAndTick`: Return `Quantity exceeds the limit, or price does not match the instrument tick size`.
3. Return the item at `code` in the grouped values `1`: `Unknown instrument`, `2`: `Exchange is closed`, `3`: `Order exceeds an exchange limit`, `4`: `Too late to change the order`, `5`: `Order was not found`, `6`: `Duplicate order identity`, `8`: `Unsupported order instruction`, `11`: `Invalid or inconsistent order fields`, `13`: `Incorrect quantity`, `15`: `Unsupported FIX version`, `99`: `Exchange could not accept this request` or, if missing, `Unrecognized exchange rejection (${code})`.

#### `readableError`

Source: [line 50](../ui/src/shared/lib/orderLabels.ts#L50).

**Inputs:** `message`: message; `steps`: steps.

**Output:** The readable error text.

**Steps:**

1. Return run `message.replace` with `/reason (\d+)/gi`, the event function documented separately below.

#### `unnamed function at line 54 column 44`

Source: [line 54](../ui/src/shared/lib/orderLabels.ts#L54).

**Inputs:** `_`: ; `value`: value.

**Output:** The value produced by the described operation.

**Steps:**

1. Prepare `code` from run `Number` with `value`.
2. Return run `engineReason` with `code`, run `steps.find` with the event function documented separately below → `responsibility`.

#### `unnamed function at line 58 column 18`

Source: [line 58](../ui/src/shared/lib/orderLabels.ts#L58).

**Inputs:** `step`: step.

**Output:** The result of `step` → `reason` equals `code`.

**Steps:**

1. `step` → `reason` equals `code`.

### `ui/src/shared/store/store.test.ts`

[Open file](../ui/src/shared/store/store.test.ts)

#### `unnamed function at line 3 column 12`

Source: [line 3](../ui/src/shared/store/store.test.ts#L3).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The result of run `useWorkspace.getState().clear`.

**Steps:**

1. Run `useWorkspace.getState().clear`.

#### `unnamed function at line 4 column 31`

Source: [line 4](../ui/src/shared/store/store.test.ts#L4).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Run `it` with `upserts repeated candles without inventing trade prices`, the event function documented separately below.
2. Run `it` with `applies snapshots and preserves unrelated instrument references`, the event function documented separately below.
3. Run `it` with `clears all run-specific quote and subscription state on reset`, the event function documented separately below.
4. Run `it` with `surfaces stream failures instead of silently using stale data`, the event function documented separately below.

#### `unnamed function at line 5 column 65`

Source: [line 5](../ui/src/shared/store/store.test.ts#L5).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Prepare `store` from run `useWorkspace.getState`.
2. Run `store.ingest` with the grouped values `t`: `candle`, `sym`: `TCS`, `open_ts`: `1000`, `o`: `100`, `h`: `102`, `l`: `99`, `c`: `101`, `v`: `10`.
3. Run `store.ingest` with the grouped values `t`: `candle`, `sym`: `TCS`, `open_ts`: `1000`, `o`: `100`, `h`: `103`, `l`: `99`, `c`: `102`, `v`: `20`.
4. Run `expect(useWorkspace.getState().quotes.TCS.candles).toHaveLength` with `1`.
5. Run `expect(useWorkspace.getState().quotes.TCS.price).toBeUndefined`.
6. Run `expect(useWorkspace.getState().quotes.TCS.candles[0].v).toBe` with `20`.

#### `unnamed function at line 31 column 73`

Source: [line 31](../ui/src/shared/store/store.test.ts#L31).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Run `useWorkspace
      .getState()
      .ingest` with the grouped values `t`: `trade`, `sym`: `INFY`, `px`: `1500`, `qty`: `2`.
2. Prepare `old` from run `useWorkspace.getState` → `quotes` → `INFY`.
3. Run `useWorkspace.getState().ingest` with the grouped values `t`: `snapshot`, `sym`: `TCS`, `messages`: the grouped values the grouped values `t`: `depth`, `sym`: `TCS`, `bids`: the grouped values the grouped values `100`, `10`, `1`, `asks`: the grouped values the grouped values `101`, `20`, `2`, the grouped values `t`: `trade`, `sym`: `TCS`, `px`: `100.5`, `qty`: `5`.
4. Run `expect(useWorkspace.getState().quotes.TCS.price).toBe` with `100.5`.
5. Run `expect(useWorkspace.getState().quotes.INFY).toBe` with `old`.

#### `unnamed function at line 47 column 71`

Source: [line 47](../ui/src/shared/store/store.test.ts#L47).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Run `useWorkspace
      .getState()
      .set` with the grouped values `subscribedSymbols`: the grouped values `TCS`, `selectedSymbol`: `TCS`.
2. Run `useWorkspace.getState().ingest` with the grouped values `t`: `trade`, `sym`: `TCS`, `px`: `100`, `qty`: `1`.
3. Run `useWorkspace.getState().clear`.
4. Run `expect(useWorkspace.getState().quotes).toEqual` with the grouped values .
5. Run `expect(useWorkspace.getState().subscribedSymbols).toEqual` with the grouped values .

#### `unnamed function at line 56 column 71`

Source: [line 56](../ui/src/shared/store/store.test.ts#L56).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Run `useWorkspace.getState().ingest` with the grouped values `t`: `clock`, `sim_time`: `1000`, `frozen`: no, `phase`: `1`, `window_start`: `1000`, `window_end`: `2000`, `failure`: `History overwritten`.
2. Run `expect(useWorkspace.getState().streamFailure).toBe` with `History overwritten`.

### `ui/src/shared/store/store.ts`

[Open file](../ui/src/shared/store/store.ts)

Named definitions:

- `WorkspaceState` (line 9): A named set of fields or actions.

#### `unnamed function at line 26 column 52`

Source: [line 26](../ui/src/shared/store/store.ts#L26).

**Inputs:** `set`: set; `get`: get.

**Output:** The result of the grouped values `status`: no value, `replay`: no value, `quotes`: the grouped values , `clock`: no value, `sessions`: the grouped values , `connection`: `connecting`, `fixConnection`: `connecting`, `streamFailure`: no value, `fixRevision`: `0`, `selectedSymbol`: ``, `subscribedSymbols`: the grouped values , `set`: the event function documented separately below, `clear`: the event function documented separately below, `ingest`: the event function documented separately below.

**Steps:**

1. The grouped values `status`: no value, `replay`: no value, `quotes`: the grouped values , `clock`: no value, `sessions`: the grouped values , `connection`: `connecting`, `fixConnection`: `connecting`, `streamFailure`: no value, `fixRevision`: `0`, `selectedSymbol`: ``, `subscribedSymbols`: the grouped values , `set`: the event function documented separately below, `clear`: the event function documented separately below, `ingest`: the event function documented separately below.

#### `set`

Source: [line 38](../ui/src/shared/store/store.ts#L38).

**Inputs:** `values`: values.

**Output:** The result of run `set` with `values`.

**Steps:**

1. Run `set` with `values`.

#### `clear`

Source: [line 39](../ui/src/shared/store/store.ts#L39).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The result of run `set` with the grouped values `replay`: no value, `quotes`: the grouped values , `clock`: no value, `selectedSymbol`: ``, `subscribedSymbols`: the grouped values , `streamFailure`: no value.

**Steps:**

1. Run `set` with the grouped values `replay`: no value, `quotes`: the grouped values , `clock`: no value, `selectedSymbol`: ``, `subscribedSymbols`: the grouped values , `streamFailure`: no value.

#### `ingest`

Source: [line 48](../ui/src/shared/store/store.ts#L48).

**Inputs:** `raw`: raw.

**Output:** The described value or collection; errors stop the operation instead.

**Steps:**

1. Prepare `message` from `raw`.
2. When `message` → `t` equals `snapshot`: For each `child` in `message` → `messages` or, if missing, the grouped values : Run `get().ingest` with `child`. Finish this operation without a separate value.
3. When `message` → `t` equals `clock`: Run `set` with the grouped values `clock`: the grouped values `simTime`: run `Number` with `message` → `sim_time`, `receivedAt`: run `performance.now`, `isFrozen`: run `Boolean` with `message` → `frozen` or run `Number` with `message` → `phase` differs from `1`, `windowStart`: run `Number` with `message` → `window_start`, `windowEnd`: run `Number` with `message` → `window_end`, `streamFailure`: run `String` with `message` → `failure` when `message` → `failure`; otherwise no value. Finish this operation without a separate value.
4. When `message` → `t` equals `error`: Run `set` with the grouped values `streamFailure`: run `String` with `message` → `detail`. Finish this operation without a separate value.
5. Prepare `symbol` from run `String` with `message` → `sym` or, if missing, ``.
6. When not `symbol`: Finish this operation without a separate value.
7. Prepare `old` from the item at `symbol` in read the requested field from the supplied value → `quotes` or, if missing, the grouped values `bids`: the grouped values , `asks`: the grouped values , `candles`: the grouped values .
8. Prepare `quote` from `old`.
9. When `message` → `t` equals `depth`: Set `quote` to the grouped values the existing values from `old`, `bids`: `message` → `bids`, `asks`: `message` → `asks`.
10. When `message` → `t` equals `trade`: Set `quote` to the grouped values the existing values from `old`, `price`: run `Number` with `message` → `px`, `quantity`: run `Number` with `message` → `qty`.
11. When `message` → `t` equals `candle`: Prepare `candle` from the grouped values `ts`: run `Number` with `message` → `open_ts`, `o`: run `Number` with `message` → `o`, `h`: run `Number` with `message` → `h`, `l`: run `Number` with `message` → `l`, `c`: run `Number` with `message` → `c`, `v`: run `Number` with `message` → `v`. Prepare `candles` from run `old.candles.filter` with the event function documented separately below. Run `candles.push` with `candle`. Run `candles.sort` with the event function documented separately below. Set `quote` to the grouped values the existing values from `old`, `candles`.
12. When `quote` differs from `old`: Run `set` with the grouped values `quotes`: the grouped values the existing values from read the requested field from the supplied value → `quotes`, `[symbol]`: `quote`.

#### `unnamed function at line 97 column 42`

Source: [line 97](../ui/src/shared/store/store.ts#L97).

**Inputs:** `item`: item.

**Output:** The result of `item` → `ts` differs from `candle` → `ts`.

**Steps:**

1. `item` → `ts` differs from `candle` → `ts`.

#### `unnamed function at line 99 column 20`

Source: [line 99](../ui/src/shared/store/store.ts#L99).

**Inputs:** `a`: a; `b`: b.

**Output:** The result of `a` → `ts` minus `b` → `ts`.

**Steps:**

1. `a` → `ts` minus `b` → `ts`.

### `ui/src/simulation/market/AnchorMonitor.tsx`

[Open file](../ui/src/simulation/market/AnchorMonitor.tsx)

#### `AnchorMonitor`

Source: [line 7](../ui/src/simulation/market/AnchorMonitor.tsx#L7).

**Inputs:** `notices` and the `hasFailure` flag.

**Output:** The displayed element and its supplied actions.

**Steps:**

1. Keep the sortable, filterable Time, Symbol and Anchor columns at both depth settings. Use ten outcomes per page and scroll within the table.

#### `unnamed function at line 17 column 13`

Source: [line 17](../ui/src/simulation/market/AnchorMonitor.tsx#L17).

**Inputs:** `notice`: notice.

**Output:** The result of run `notice.kind.startsWith` with `ANCHOR_`.

**Steps:**

1. Run `notice.kind.startsWith` with `ANCHOR_`.

#### `outcome`

Source: [line 20](../ui/src/simulation/market/AnchorMonitor.tsx#L20).

**Inputs:** `notice`: notice.

**Output:** The described value or collection; errors stop the operation instead.

**Steps:**

1. Prepare `target` from run `/target=(\d+)/.exec` with `notice` → `detail`.
2. Return `${notice.kind === "ANCHOR_HIT" ? "Hit" : "Miss"}${target ?  · ₹${money(Number(target[1]) / 100)} : ""}`.

#### `accessorFn`

Source: [line 42](../ui/src/simulation/market/AnchorMonitor.tsx#L42).

**Inputs:** `row`: row.

**Output:** The result of the item at `0` in run `row.detail.split` with `/\s+/`.

**Steps:**

1. Run `time` with `row` → `simTimeMs`, yes.

#### `accessorFn`

Source: [line 45](../ui/src/simulation/market/AnchorMonitor.tsx#L45).

**Inputs:** `row`: row.

**Output:** The result of the item at `0` in run `row.detail.split` with `/\s+/`.

**Steps:**

1. The item at `0` in run `row.detail.split` with `/\s+/`.

#### `cell`

Source: [line 50](../ui/src/simulation/market/AnchorMonitor.tsx#L50).

**Inputs:** `row`: row.

**Output:** The displayed controls.

**Steps:**

1. The visible controls described by this function.

### `ui/src/simulation/market/MarketView.test.tsx`

[Open file](../ui/src/simulation/market/MarketView.test.tsx)

#### `unnamed function at line 6 column 43`

Source: [line 6](../ui/src/simulation/market/MarketView.test.tsx#L6).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The displayed element and its supplied actions.

**Steps:**

1. The grouped values `MarketChart`: the event function documented separately below.

#### `MarketChart`

Source: [line 7](../ui/src/simulation/market/MarketView.test.tsx#L7).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The displayed element and its supplied actions.

**Steps:**

1. Build the market chart display with Price Chart.

#### `unnamed function at line 9 column 12`

Source: [line 9](../ui/src/simulation/market/MarketView.test.tsx#L9).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The result of run `loadDesignPreview`.

**Steps:**

1. Run `loadDesignPreview`.

#### `unnamed function at line 11 column 75`

Source: [line 11](../ui/src/simulation/market/MarketView.test.tsx#L11).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Run `render` with the visible controls described by this function.
2. Run `expect(
    screen.queryByRole("button", { name: "Run Health" }),
  ).not.toBeInTheDocument`.
3. Run `expect(screen.getByRole("table", { name: "Anchor Outcomes" })).toBeVisible`.
4. Run `expect(
    screen.getByRole("button", { name: "Next Anchor Outcomes page" }),
  ).toBeVisible`.
5. Run `fireEvent.click` with run `screen.getByRole` with `button`, the grouped values `name`: `View More`.
6. Run `expect(screen.getByRole("table", { name: "Anchor Outcomes" })).toBeVisible`.
7. Run `expect(
    screen.queryByRole("button", { name: "Next Anchor Outcomes page" }),
  ).not.toBeInTheDocument`.
8. Run `expect(screen.getByText("Monitoring")).toBeVisible`.
9. Run `expect(screen.queryByRole("dialog")).not.toBeInTheDocument`.
10. Run `fireEvent.click` with run `screen.getByRole` with `button`, the grouped values `name`: `View Less`.
11. Run `expect(
    screen.getByRole("button", { name: "Next Anchor Outcomes page" }),
  ).toBeVisible`.

#### `unnamed function at line 33 column 82`

Source: [line 33](../ui/src/simulation/market/MarketView.test.tsx#L33).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Prepare `status` from run `useWorkspace.getState` → `status`.
2. Run `useWorkspace.getState().set` with the grouped values `status`: the grouped values the existing values from `status`, `state`: `ENDED`.
3. Run `render` with the visible controls described by this function.
4. Run `expect(screen.getByRole("button", { name: "New Simulation" })).toBeVisible`.
5. Run `expect(screen.getByText("ENDED")).toBeVisible`.
6. Run `expect(
    screen.queryByText(/Every execution accounted/),
  ).not.toBeInTheDocument`.

#### `unnamed function at line 44 column 55`

Source: [line 44](../ui/src/simulation/market/MarketView.test.tsx#L44).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Prepare `{ container }` from run `render` with the visible controls described by this function.
2. Run `expect(
    [...container.querySelectorAll(".events-body button")].map((button) =>
      button.textContent?.trim(),
    ),
  ).toEqual` with the grouped values `Upper Circuit`, `Lower Circuit`, `Rally`, `Crash`, `Freeze`.

#### `unnamed function at line 47 column 64`

Source: [line 47](../ui/src/simulation/market/MarketView.test.tsx#L47).

**Inputs:** `button`: button.

**Output:** The result of run `button.textContent?.trim`.

**Steps:**

1. Run `button.textContent?.trim`.

### `ui/src/simulation/market/MarketView.tsx`

[Open file](../ui/src/simulation/market/MarketView.tsx)

#### `SimulationClock`

Source: [line 35](../ui/src/simulation/market/MarketView.tsx#L35).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The displayed element and its supplied actions.

**Steps:**

1. Build the simulation clock display from the supplied values.

#### `unnamed function at line 36 column 29`

Source: [line 36](../ui/src/simulation/market/MarketView.tsx#L36).

**Inputs:** `state`: state.

**Output:** The result of `state` → `clock`.

**Steps:**

1. `state` → `clock`.

#### `unnamed function at line 37 column 31`

Source: [line 37](../ui/src/simulation/market/MarketView.tsx#L37).

**Inputs:** `state`: state.

**Output:** The result of `state` → `status`.

**Steps:**

1. `state` → `status`.

#### `unnamed function at line 41 column 13`

Source: [line 41](../ui/src/simulation/market/MarketView.tsx#L41).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The described value or collection; errors stop the operation instead.

**Steps:**

1. Prepare `frame` from the supplied value.
2. Prepare `update` from the event function documented separately below.
3. Run `update`.
4. Return the event function documented separately below.

#### `update`

Source: [line 43](../ui/src/simulation/market/MarketView.tsx#L43).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Prepare `timestamp` from run `interpolateClock` with `sync`, run `performance.now` when `sync`; otherwise `status` → `clock` → `simTime` or, if missing, `0`.
2. When `ref` → `current`: Set `ref` → `current` → `textContent` to run `time` with `timestamp`, yes.
3. Prepare `start` from `sync` → `windowStart` or, if missing, `status` → `clock` → `windowStart` or, if missing, `0`.
4. Prepare `end` from `sync` → `windowEnd` or, if missing, `status` → `clock` → `windowEnd` or, if missing, `0`.
5. When `progressRef` → `current`: Set `progressRef` → `current` → `style` → `width` to run `Math.min` with `100`, run `Math.max` with `0`, `timestamp` minus `start` divided by `end` minus `start` times `100` when `end` is greater than `start`; otherwise `0` plus `%`.
6. Set `frame` to run `requestAnimationFrame` with `update`.

#### `unnamed function at line 61 column 12`

Source: [line 61](../ui/src/simulation/market/MarketView.tsx#L61).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The result of run `cancelAnimationFrame` with `frame`.

**Steps:**

1. Run `cancelAnimationFrame` with `frame`.

#### `ClockGlyph`

Source: [line 78](../ui/src/simulation/market/MarketView.tsx#L78).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The displayed element and its supplied actions.

**Steps:**

1. Build the clock glyph display from the supplied values.

#### `MarketView`

Source: [line 82](../ui/src/simulation/market/MarketView.tsx#L82).

**Inputs:** `isPreview`: is preview.

**Output:** The displayed element and its supplied actions.

**Steps:**

1. Build the market view display with Preparing your market, Watchlist.

#### `unnamed function at line 83 column 31`

Source: [line 83](../ui/src/simulation/market/MarketView.tsx#L83).

**Inputs:** `state`: state.

**Output:** The result of `state` → `replay`.

**Steps:**

1. `state` → `replay`.

#### `unnamed function at line 84 column 31`

Source: [line 84](../ui/src/simulation/market/MarketView.tsx#L84).

**Inputs:** `state`: state.

**Output:** The result of `state` → `status`.

**Steps:**

1. `state` → `status`.

#### `unnamed function at line 85 column 31`

Source: [line 85](../ui/src/simulation/market/MarketView.tsx#L85).

**Inputs:** `state`: state.

**Output:** The result of `state` → `quotes`.

**Steps:**

1. `state` → `quotes`.

#### `unnamed function at line 86 column 33`

Source: [line 86](../ui/src/simulation/market/MarketView.tsx#L86).

**Inputs:** `state`: state.

**Output:** The result of `state` → `selectedSymbol`.

**Steps:**

1. `state` → `selectedSymbol`.

#### `unnamed function at line 87 column 35`

Source: [line 87](../ui/src/simulation/market/MarketView.tsx#L87).

**Inputs:** `state`: state.

**Output:** The result of `state` → `subscribedSymbols`.

**Steps:**

1. `state` → `subscribedSymbols`.

#### `unnamed function at line 88 column 33`

Source: [line 88](../ui/src/simulation/market/MarketView.tsx#L88).

**Inputs:** `state`: state.

**Output:** The result of `state` → `sessions`.

**Steps:**

1. `state` → `sessions`.

#### `unnamed function at line 89 column 35`

Source: [line 89](../ui/src/simulation/market/MarketView.tsx#L89).

**Inputs:** `state`: state.

**Output:** The result of `state` → `connection`.

**Steps:**

1. `state` → `connection`.

#### `unnamed function at line 90 column 32`

Source: [line 90](../ui/src/simulation/market/MarketView.tsx#L90).

**Inputs:** `state`: state.

**Output:** The result of `state` → `streamFailure`.

**Steps:**

1. `state` → `streamFailure`.

#### `unnamed function at line 103 column 13`

Source: [line 103](../ui/src/simulation/market/MarketView.tsx#L103).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The described value or collection; errors stop the operation instead.

**Steps:**

1. When not `replay`: Finish this operation without a separate value.
2. Prepare `symbols` from run `replay.instruments.map` with the event function documented separately below.
3. When `symbols` → `length` differs from `subscribed` → `length` or run `symbols.some` with the event function documented separately below: Run `useWorkspace.getState().set` with the grouped values `subscribedSymbols`: `symbols`.

#### `unnamed function at line 105 column 44`

Source: [line 105](../ui/src/simulation/market/MarketView.tsx#L105).

**Inputs:** `item`: item.

**Output:** The result of `item` → `instrument` → `symbol`.

**Steps:**

1. `item` → `instrument` → `symbol`.

#### `unnamed function at line 108 column 20`

Source: [line 108](../ui/src/simulation/market/MarketView.tsx#L108).

**Inputs:** `symbol`: symbol.

**Output:** The result of not run `subscribed.includes` with `symbol`.

**Steps:**

1. Not run `subscribed.includes` with `symbol`.

#### `unnamed function at line 121 column 29`

Source: [line 121](../ui/src/simulation/market/MarketView.tsx#L121).

**Inputs:** `item`: item.

**Output:** The result of `item` → `instrument` → `symbol` equals `selected`.

**Steps:**

1. `item` → `instrument` → `symbol` equals `selected`.

#### `unnamed function at line 139 column 42`

Source: [line 139](../ui/src/simulation/market/MarketView.tsx#L139).

**Inputs:** `item`: item.

**Output:** The result of `item` → `symbol` equals `symbol`.

**Steps:**

1. `item` → `symbol` equals `symbol`.

#### `handleAction`

Source: [line 143](../ui/src/simulation/market/MarketView.tsx#L143).

**Inputs:** `action`: action.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Update is busy to yes.
2. Update error to no value.
3. Run `action`.
4. If this work fails: Update error to `error` → `message`.
5. Always finish by: Update is busy to no.

#### `unnamed function at line 156 column 17`

Source: [line 156](../ui/src/simulation/market/MarketView.tsx#L156).

**Inputs:** `candle`: candle.

**Output:** The result of `candle` → `ts` is at least `replay` → `start` and `candle` → `ts` is less than `replay` → `end`.

**Steps:**

1. `candle` → `ts` is at least `replay` → `start` and `candle` → `ts` is less than `replay` → `end`.

#### `unnamed function at line 157 column 14`

Source: [line 157](../ui/src/simulation/market/MarketView.tsx#L157).

**Inputs:** `candle`: candle.

**Output:** The result of the grouped values the existing values from `candle`, `ts`: `candle` → `ts` plus `replay` → `intervalMs`, `c`: `candle` → `c` divided by `100`.

**Steps:**

1. The grouped values the existing values from `candle`, `ts`: `candle` → `ts` plus `replay` → `intervalMs`, `c`: `candle` → `c` divided by `100`.

#### `select`

Source: [line 163](../ui/src/simulation/market/MarketView.tsx#L163).

**Inputs:** `next`: next.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Prepare `state` from run `useWorkspace.getState`.
2. Run `state.set` with the grouped values `selectedSymbol`: `next`, `subscribedSymbols`: `state` → `subscribedSymbols` when run `state.subscribedSymbols.includes` with `next`; otherwise the grouped values the existing values from `state` → `subscribedSymbols`, `next`.

#### `unnamed function at line 201 column 22`

Source: [line 201](../ui/src/simulation/market/MarketView.tsx#L201).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The result of void handleAction(downloadReport).

**Steps:**

1. Void handleAction(downloadReport).

#### `unnamed function at line 239 column 25`

Source: [line 239](../ui/src/simulation/market/MarketView.tsx#L239).

**Inputs:** `event`: event.

**Output:** The result of update query to `event` → `target` → `value`.

**Steps:**

1. Update query to `event` → `target` → `value`.

#### `unnamed function at line 251 column 17`

Source: [line 251](../ui/src/simulation/market/MarketView.tsx#L251).

**Inputs:** `item`: item.

**Output:** The result of run `item.instrument.symbol.includes` with run `query.toUpperCase` and `segment` equals `All` or `item` → `instrument` → `segment` equals `segment`.

**Steps:**

1. Run `item.instrument.symbol.includes` with run `query.toUpperCase` and `segment` equals `All` or `item` → `instrument` → `segment` equals `segment`.

#### `unnamed function at line 255 column 20`

Source: [line 255](../ui/src/simulation/market/MarketView.tsx#L255).

**Inputs:** `item`: item.

**Output:** The displayed controls.

**Steps:**

1. Prepare `quote` from the item at `item` → `instrument` → `symbol` in `quotes`.
2. Prepare `change` from `undefined` when `quote` → `price` equals `undefined`; otherwise `quote` → `price` divided by `item` → `initialReference` divided by `100` minus `1` times `100`.
3. Return the visible controls described by this function.

#### `unnamed function at line 268 column 32`

Source: [line 268](../ui/src/simulation/market/MarketView.tsx#L268).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The result of run `select` with `item` → `instrument` → `symbol`.

**Steps:**

1. Run `select` with `item` → `instrument` → `symbol`.

#### `unnamed function at line 331 column 30`

Source: [line 331](../ui/src/simulation/market/MarketView.tsx#L331).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The result of update chart mode to `Candles`.

**Steps:**

1. Update chart mode to `Candles`.

#### `unnamed function at line 339 column 30`

Source: [line 339](../ui/src/simulation/market/MarketView.tsx#L339).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The result of update chart mode to `Line`.

**Steps:**

1. Update chart mode to `Line`.

#### `unnamed function at line 348 column 31`

Source: [line 348](../ui/src/simulation/market/MarketView.tsx#L348).

**Inputs:** `event`: event.

**Output:** The result of update should show targets to `event` → `target` → `checked`.

**Steps:**

1. Update should show targets to `event` → `target` → `checked`.

#### `unnamed function at line 358 column 53`

Source: [line 358](../ui/src/simulation/market/MarketView.tsx#L358).

**Inputs:** `key`: key.

**Output:** The displayed controls.

**Steps:**

1. The visible controls described by this function.

#### `unnamed function at line 449 column 25`

Source: [line 449](../ui/src/simulation/market/MarketView.tsx#L449).

**Inputs:** `item`: item.

**Output:** The displayed controls.

**Steps:**

1. The visible controls described by this function.

#### `unnamed function at line 453 column 32`

Source: [line 453](../ui/src/simulation/market/MarketView.tsx#L453).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The result of update event to `item`.

**Steps:**

1. Update event to `item`.

#### `unnamed function at line 472 column 26`

Source: [line 472](../ui/src/simulation/market/MarketView.tsx#L472).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The result of void handleAction(() =>
                    isEnded
                      ? post("/api/setup/reset").then(() =>
                          useWorkspace.getState().clear(),
                        )
                      : post(
                          "/api/control/" + (isFrozen ? "unfreeze" : "freeze"),
                        ),
                  ).

**Steps:**

1. Void handleAction(() =>
                    isEnded
                      ? post("/api/setup/reset").then(() =>
                          useWorkspace.getState().clear(),
                        )
                      : post(
                          "/api/control/" + (isFrozen ? "unfreeze" : "freeze"),
                        ),
                  ).

#### `unnamed function at line 473 column 37`

Source: [line 473](../ui/src/simulation/market/MarketView.tsx#L473).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The result of run `post("/api/setup/reset").then` with the event function documented separately below when `isEnded`; otherwise run `post` with `/api/control/` plus `unfreeze` when `isFrozen`; otherwise `freeze`.

**Steps:**

1. Run `post("/api/setup/reset").then` with the event function documented separately below when `isEnded`; otherwise run `post` with `/api/control/` plus `unfreeze` when `isFrozen`; otherwise `freeze`.

#### `unnamed function at line 475 column 55`

Source: [line 475](../ui/src/simulation/market/MarketView.tsx#L475).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The result of run `useWorkspace.getState().clear`.

**Steps:**

1. Run `useWorkspace.getState().clear`.

#### `unnamed function at line 500 column 35`

Source: [line 500](../ui/src/simulation/market/MarketView.tsx#L500).

**Inputs:** `session`: session.

**Output:** The result of run `["ACTIVE", "CONNECTED", "LOGGED_ON"].includes` with run `String(session.telemetry.state).toUpperCase`.

**Steps:**

1. Run `["ACTIVE", "CONNECTED", "LOGGED_ON"].includes` with run `String(session.telemetry.state).toUpperCase`.

#### `unnamed function at line 520 column 23`

Source: [line 520](../ui/src/simulation/market/MarketView.tsx#L520).

**Inputs:** `open`: open.

**Output:** The result of not `open` and update event to no value.

**Steps:**

1. Not `open` and update event to no value.

#### `unnamed function at line 524 column 20`

Source: [line 524](../ui/src/simulation/market/MarketView.tsx#L524).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The result of void handleAction(async () => {
            await post("/api/control/event", { symbol, kind: event?.kind });
            setEvent(null);
          }).

**Steps:**

1. Void handleAction(async () => {
            await post("/api/control/event", { symbol, kind: event?.kind });
            setEvent(null);
          }).

#### `unnamed function at line 525 column 29`

Source: [line 525](../ui/src/simulation/market/MarketView.tsx#L525).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Run `post` with `/api/control/event`, the grouped values `symbol`, `kind`: `event` → `kind`.
2. Update event to no value.

#### `DepthPanel`

Source: [line 535](../ui/src/simulation/market/MarketView.tsx#L535).

**Inputs:** `bids`: bids; `asks`: asks; `count`: count; `onCount`: on count.

**Output:** The displayed element and its supplied actions.

**Steps:**

1. Symmetric depth tables keep best bid/ask nearest one another; bars encode relative visible size.

#### `unnamed function at line 549 column 32`

Source: [line 549](../ui/src/simulation/market/MarketView.tsx#L549).

**Inputs:** `level`: level.

**Output:** The result of the item at `1` in `level`.

**Steps:**

1. The item at `1` in `level`.

#### `unnamed function at line 550 column 32`

Source: [line 550](../ui/src/simulation/market/MarketView.tsx#L550).

**Inputs:** `level`: level.

**Output:** The result of the item at `1` in `level`.

**Steps:**

1. The item at `1` in `level`.

#### `unnamed function at line 564 column 15`

Source: [line 564](../ui/src/simulation/market/MarketView.tsx#L564).

**Inputs:** `levels`: levels; `isBid`: is bid.

**Output:** The displayed controls.

**Steps:**

1. The visible controls described by this function.

#### `unnamed function at line 571 column 51`

Source: [line 571](../ui/src/simulation/market/MarketView.tsx#L571).

**Inputs:** `index`: index.

**Output:** The displayed controls.

**Steps:**

1. The grouped values `header`: `Bid Price` when `isBid`; otherwise `Ask Price` when `index` equals `0`; otherwise `Qty` when `index` equals `1`; otherwise `Orders`, `accessorFn`: the event function documented separately below, `cell`: the event function documented separately below.

#### `accessorFn`

Source: [line 580](../ui/src/simulation/market/MarketView.tsx#L580).

**Inputs:** `level`: level.

**Output:** The result of the item at `index` in `level`.

**Steps:**

1. The item at `index` in `level`.

#### `cell`

Source: [line 581](../ui/src/simulation/market/MarketView.tsx#L581).

**Inputs:** `row`: row.

**Output:** The displayed controls.

**Steps:**

1. The visible controls described by this function.

#### `unnamed function at line 596 column 27`

Source: [line 596](../ui/src/simulation/market/MarketView.tsx#L596).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The result of `bid-row` when `isBid`; otherwise `ask-row`.

**Steps:**

1. `bid-row` when `isBid`; otherwise `ask-row`.

#### `unnamed function at line 597 column 23`

Source: [line 597](../ui/src/simulation/market/MarketView.tsx#L597).

**Inputs:** `level`: level.

**Output:** The result of the grouped values `background`: `linear-gradient(to ${isBid ? "left" : "right"}, ${isBid ? "#6ee7b712" : "#fca5a512"} ${(level[1] / max) * 100}%, transparent ${(level[1] / max) * 100}%)`.

**Steps:**

1. The grouped values `background`: `linear-gradient(to ${isBid ? "left" : "right"}, ${isBid ? "#6ee7b712" : "#fca5a512"} ${(level[1] / max) * 100}%, transparent ${(level[1] / max) * 100}%)`.

#### `unnamed function at line 606 column 18`

Source: [line 606](../ui/src/simulation/market/MarketView.tsx#L606).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The result of run `onCount` with `Top 10` when `size` equals `5`; otherwise `Top 5`.

**Steps:**

1. Run `onCount` with `Top 10` when `size` equals `5`; otherwise `Top 5`.

### `ui/src/simulation/setup/BehaviorStep.tsx`

[Open file](../ui/src/simulation/setup/BehaviorStep.tsx)

#### `BehaviorStep`

Source: [line 99](../ui/src/simulation/setup/BehaviorStep.tsx#L99).

**Inputs:** `presets`: presets; `parameters`: parameters; `overrides`: overrides; `onOverrides`: on overrides; `rows`: rows; `seed`: seed; `onSeed`: on seed; `anchor`: anchor; `onAnchor`: on anchor; `replay`: replay; `window`: window.

**Output:** The displayed element and its supplied actions.

**Steps:**

1. Build the behavior step display with Market Behaviour, Advanced Parameters, Checkpoint Timing, Applies to all instruments.

#### `unnamed function at line 124 column 54`

Source: [line 124](../ui/src/simulation/setup/BehaviorStep.tsx#L124).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The result of the grouped values the item at `0` in `rows` → `instrument` → `symbol` when the item at `0` in `rows`; otherwise the grouped values .

**Steps:**

1. The grouped values the item at `0` in `rows` → `instrument` → `symbol` when the item at `0` in `rows`; otherwise the grouped values .

#### `update`

Source: [line 131](../ui/src/simulation/setup/BehaviorStep.tsx#L131).

**Inputs:** `next`: next.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Update selected to the grouped values `symbol`.
2. Run `onOverrides` with the grouped values the existing values from `overrides`, `[symbol]`: `next`.

#### `unnamed function at line 137 column 7`

Source: [line 137](../ui/src/simulation/setup/BehaviorStep.tsx#L137).

**Inputs:** `name`: name.

**Output:** The result of run `JSON.stringify` with the item at `name` in `presets` → `presets` equals run `JSON.stringify` with `active`.

**Steps:**

1. Run `JSON.stringify` with the item at `name` in `presets` → `presets` equals run `JSON.stringify` with `active`.

#### `unnamed function at line 141 column 5`

Source: [line 141](../ui/src/simulation/setup/BehaviorStep.tsx#L141).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The result of run `calculateTrajectories` with `replay`, `window`, `parameters`, `overrides`, `seed`, `anchor`.

**Steps:**

1. Run `calculateTrajectories` with `replay`, `window`, `parameters`, `overrides`, `seed`, `anchor`.

#### `unnamed function at line 153 column 5`

Source: [line 153](../ui/src/simulation/setup/BehaviorStep.tsx#L153).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The result of run `trajectories.filter` with the event function documented separately below.

**Steps:**

1. Run `trajectories.filter` with the event function documented separately below.

#### `unnamed function at line 155 column 9`

Source: [line 155](../ui/src/simulation/setup/BehaviorStep.tsx#L155).

**Inputs:** `item`: item.

**Output:** The result of not `selected` → `length` or run `selected.includes` with `item` → `instrument` → `symbol`.

**Steps:**

1. Not `selected` → `length` or run `selected.includes` with `item` → `instrument` → `symbol`.

#### `unnamed function at line 171 column 33`

Source: [line 171](../ui/src/simulation/setup/BehaviorStep.tsx#L171).

**Inputs:** `row`: row.

**Output:** The result of `row` → `instrument` → `symbol`.

**Steps:**

1. `row` → `instrument` → `symbol`.

#### `unnamed function at line 173 column 25`

Source: [line 173](../ui/src/simulation/setup/BehaviorStep.tsx#L173).

**Inputs:** `next`: next.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Update selected to `next`.
2. When `isAdvancedOpen` and `next` → `length` differs from `1`: Update is advanced open to no.

#### `unnamed function at line 184 column 27`

Source: [line 184](../ui/src/simulation/setup/BehaviorStep.tsx#L184).

**Inputs:** `name`: name.

**Output:** The result of run `update` with the item at `name` in `presets` → `presets`.

**Steps:**

1. Run `update` with the item at `name` in `presets` → `presets`.

#### `unnamed function at line 189 column 26`

Source: [line 189](../ui/src/simulation/setup/BehaviorStep.tsx#L189).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. When not `isAdvancedOpen`: Update selected to the grouped values `symbol`.
2. Update is advanced open to not `isAdvancedOpen`.

#### `unnamed function at line 208 column 27`

Source: [line 208](../ui/src/simulation/setup/BehaviorStep.tsx#L208).

**Inputs:** `event`: event.

**Output:** The result of run `onSeed` with run `Math.max` with `0`, run `Math.min` with `2147483647`, run `Math.trunc` with run `Number` with `event` → `target` → `value`.

**Steps:**

1. Run `onSeed` with run `Math.max` with `0`, run `Math.min` with `2147483647`, run `Math.trunc` with run `Number` with `event` → `target` → `value`.

#### `unnamed function at line 235 column 30`

Source: [line 235](../ui/src/simulation/setup/BehaviorStep.tsx#L235).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The result of update is reset open to yes.

**Steps:**

1. Update is reset open to yes.

#### `unnamed function at line 239 column 24`

Source: [line 239](../ui/src/simulation/setup/BehaviorStep.tsx#L239).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The result of run `onOverrides` with run `Object.fromEntries` with run `rows.map` with the event function documented separately below.

**Steps:**

1. Run `onOverrides` with run `Object.fromEntries` with run `rows.map` with the event function documented separately below.

#### `unnamed function at line 242 column 30`

Source: [line 242](../ui/src/simulation/setup/BehaviorStep.tsx#L242).

**Inputs:** `row`: row.

**Output:** The result of the grouped values `row` → `instrument` → `symbol`, the grouped values the existing values from `active`.

**Steps:**

1. The grouped values `row` → `instrument` → `symbol`, the grouped values the existing values from `active`.

#### `unnamed function at line 262 column 26`

Source: [line 262](../ui/src/simulation/setup/BehaviorStep.tsx#L262).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The result of update is advanced open to no.

**Steps:**

1. Update is advanced open to no.

#### `unnamed function at line 268 column 39`

Source: [line 268](../ui/src/simulation/setup/BehaviorStep.tsx#L268).

**Inputs:** `definition`: definition.

**Output:** The displayed element and its supplied actions.

**Steps:**

1. The visible controls described by this function.

#### `unnamed function at line 273 column 27`

Source: [line 273](../ui/src/simulation/setup/BehaviorStep.tsx#L273).

**Inputs:** `value`: value.

**Output:** The result of run `update` with the grouped values the existing values from `active`, `[definition.key]`: `value`.

**Steps:**

1. Run `update` with the grouped values the existing values from `active`, `[definition.key]`: `value`.

#### `unnamed function at line 286 column 25`

Source: [line 286](../ui/src/simulation/setup/BehaviorStep.tsx#L286).

**Inputs:** `lead_s`: lead s.

**Output:** The result of run `onAnchor` with the grouped values the existing values from `anchor`, `lead_s`.

**Steps:**

1. Run `onAnchor` with the grouped values the existing values from `anchor`, `lead_s`.

#### `unnamed function at line 294 column 25`

Source: [line 294](../ui/src/simulation/setup/BehaviorStep.tsx#L294).

**Inputs:** `tolerance_s`: tolerance s.

**Output:** The result of run `onAnchor` with the grouped values the existing values from `anchor`, `tolerance_s`.

**Steps:**

1. Run `onAnchor` with the grouped values the existing values from `anchor`, `tolerance_s`.

#### `unnamed function at line 302 column 25`

Source: [line 302](../ui/src/simulation/setup/BehaviorStep.tsx#L302).

**Inputs:** `slices`: slices.

**Output:** The result of run `onAnchor` with the grouped values the existing values from `anchor`, `slices`.

**Steps:**

1. Run `onAnchor` with the grouped values the existing values from `anchor`, `slices`.

#### `unnamed function at line 313 column 20`

Source: [line 313](../ui/src/simulation/setup/BehaviorStep.tsx#L313).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Run `update` with the grouped values the existing values from `presets` → `presets` → `Normal`.
2. Update is reset open to no.

### `ui/src/simulation/setup/InstrumentStep.tsx`

[Open file](../ui/src/simulation/setup/InstrumentStep.tsx)

Named definitions:

- `CatalogueInstrument` (line 18): A named set of fields or actions.

#### `StatusCell`

Source: [line 26](../ui/src/simulation/setup/InstrumentStep.tsx#L26).

**Inputs:** `row`: row.

**Output:** The displayed element and its supplied actions.

**Steps:**

1. // Keep the stateful status popover mounted when workspace heartbeat updates render the table.

#### `InstrumentStep`

Source: [line 30](../ui/src/simulation/setup/InstrumentStep.tsx#L30).

**Inputs:** `rows`: rows; `setRows`: set rows; `interval`: interval; `onInterval`: on interval; `day`: day; `onDay`: on day; `onError`: on error; `isBusy`: is busy; `onUploading`: on uploading.

**Output:** The displayed element and its supplied actions.

**Steps:**

1. Build the instrument step display with Build Your Market, Select Equity or Index, Your instruments will appear here.

#### `loadHolidays`

Source: [line 54](../ui/src/simulation/setup/InstrumentStep.tsx#L54).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Update holiday error to ``.
2. Run `request<string[]>("/api/setup/holidays")
      .then((dates) => {
        setHolidays(dates);
        setIsCalendarReady(true);
      })
      .catch` with the event function documented separately below.

#### `unnamed function at line 57 column 13`

Source: [line 57](../ui/src/simulation/setup/InstrumentStep.tsx#L57).

**Inputs:** `dates`: dates.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Update holidays to `dates`.
2. Update is calendar ready to yes.

#### `unnamed function at line 61 column 14`

Source: [line 61](../ui/src/simulation/setup/InstrumentStep.tsx#L61).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The result of update holiday error to `NSE calendar unavailable. Retry or upload CSV.`.

**Steps:**

1. Update holiday error to `NSE calendar unavailable. Retry or upload CSV.`.

#### `unnamed function at line 77 column 13`

Source: [line 77](../ui/src/simulation/setup/InstrumentStep.tsx#L77).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The value produced by the described operation.

**Steps:**

1. Prepare `controller` from `new AbortController()`.
2. Prepare `checkAvailability` from the event function documented separately below.
3. Void checkAvailability().
4. Prepare `timer` from update interval to the event function documented separately below, `10000`.
5. Return the event function documented separately below.

#### `checkAvailability`

Source: [line 79](../ui/src/simulation/setup/InstrumentStep.tsx#L79).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The result of run `request<{ available: boolean }>("/api/setup/yahoo-status", {
        signal: controller.signal,
      })
        .then((data) => setIsYahooAvailable(data.available))
        .catch` with the event function documented separately below.

**Steps:**

1. Run `request<{ available: boolean }>("/api/setup/yahoo-status", {
        signal: controller.signal,
      })
        .then((data) => setIsYahooAvailable(data.available))
        .catch` with the event function documented separately below.

#### `unnamed function at line 83 column 15`

Source: [line 83](../ui/src/simulation/setup/InstrumentStep.tsx#L83).

**Inputs:** `data`: data.

**Output:** The result of update is yahoo available to `data` → `available`.

**Steps:**

1. Update is yahoo available to `data` → `available`.

#### `unnamed function at line 84 column 16`

Source: [line 84](../ui/src/simulation/setup/InstrumentStep.tsx#L84).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. When not `controller` → `signal` → `aborted`: Update is yahoo available to no.

#### `unnamed function at line 88 column 31`

Source: [line 88](../ui/src/simulation/setup/InstrumentStep.tsx#L88).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The result of void checkAvailability().

**Steps:**

1. Void checkAvailability().

#### `unnamed function at line 89 column 12`

Source: [line 89](../ui/src/simulation/setup/InstrumentStep.tsx#L89).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Run `controller.abort`.
2. Run `clearInterval` with `timer`.

#### `unnamed function at line 94 column 13`

Source: [line 94](../ui/src/simulation/setup/InstrumentStep.tsx#L94).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The displayed element and its supplied actions.

**Steps:**

1. Update companies to the grouped values .
2. Update search error to ``.
3. When run `query.trim` → `length` is less than `1`: Update is searching to no. Finish this operation without a separate value.
4. Prepare `controller` from `new AbortController()`.
5. Update is searching to yes.
6. Prepare `timer` from update timeout to the event function documented separately below, `200`.
7. Return the event function documented separately below.

#### `unnamed function at line 103 column 30`

Source: [line 103](../ui/src/simulation/setup/InstrumentStep.tsx#L103).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Run `request<CatalogueInstrument[]>(
        "/api/instruments/search?q=" + encodeURIComponent(query.trim()),
        { signal: controller.signal },
      )
        .then((matches) => {
          if (!controller.signal.aborted) setCompanies(matches);
        })
        .catch(() => {
          if (!controller.signal.aborted)
            setSearchError(
              "Company search is unavailable. Retry or upload a CSV.",
            );
        })
        .finally` with the event function documented separately below.

#### `unnamed function at line 108 column 15`

Source: [line 108](../ui/src/simulation/setup/InstrumentStep.tsx#L108).

**Inputs:** `matches`: matches.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. When not `controller` → `signal` → `aborted`: Update companies to `matches`.

#### `unnamed function at line 111 column 16`

Source: [line 111](../ui/src/simulation/setup/InstrumentStep.tsx#L111).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. When not `controller` → `signal` → `aborted`: Update search error to `Company search is unavailable. Retry or upload a CSV.`.

#### `unnamed function at line 117 column 18`

Source: [line 117](../ui/src/simulation/setup/InstrumentStep.tsx#L117).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. When not `controller` → `signal` → `aborted`: Update is searching to no.

#### `unnamed function at line 121 column 12`

Source: [line 121](../ui/src/simulation/setup/InstrumentStep.tsx#L121).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Run `clearTimeout` with `timer`.
2. Run `controller.abort`.

#### `handleUpload`

Each CSV row keeps its original IST source date. Upload and deletion leave the download calendar unchanged. For each cash CSV, the simulator chooses the largest tick of 10, 5 or 1 paise that divides every closing price exactly. It preserves the historical prices. This simulation tick does not establish the official exchange tick. Setup validates close prices against the tick and aligns all rows to the first source date. Only derivative CSV metadata and downloaded dates can be edited. Row failures open in a portal on hover, focus or tap.

#### `unnamed function at line 150 column 13`

Source: [line 150](../ui/src/simulation/setup/InstrumentStep.tsx#L150).

**Inputs:** `row`: row.

**Output:** The result of `row` → `instrument` → `symbol` equals `parsed` → `instrument` → `symbol`.

**Steps:**

1. `row` → `instrument` → `symbol` equals `parsed` → `instrument` → `symbol`.

#### `onDrop`

Source: [line 190](../ui/src/simulation/setup/InstrumentStep.tsx#L190).

**Inputs:** `files`: files.

**Output:** The result of void handleUpload(files).

**Steps:**

1. Void handleupload(files).

#### `onDropRejected`

Source: [line 191](../ui/src/simulation/setup/InstrumentStep.tsx#L191).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The result of run `onError` with `Upload CSV files only, with no more than 50 files per selection.`.

**Steps:**

1. Run `onError` with `Upload CSV files only, with no more than 50 files per selection.`.

#### `addCompany`

Source: [line 196](../ui/src/simulation/setup/InstrumentStep.tsx#L196).

**Inputs:** `company`: company.

**Output:** The described value or collection; errors stop the operation instead.

**Steps:**

1. When not `company` → `reference`: Run `onError` with `${company.name} is listed, but historical download is unavailable. Upload ${company.symbol}.csv to use this instrument.`. Finish this operation without a separate value.
2. When not `isCalendarReady`: Run `onError` with `Load the NSE calendar before choosing a download date, or upload CSV.`. Finish this operation without a separate value.
3. When run `[0, 6].includes` with run `new Date(day + "T12:00:00").getDay` or run `holidays.includes` with `day`: Run `onError` with `Choose an available trading day before adding this instrument.`. Finish this operation without a separate value.
4. When `rows` → `length` is at least `50`: Run `onError` with `The 50-instrument limit has been reached.`. Finish this operation without a separate value.
5. When run `rows.some` with the event function documented separately below: Run `onError` with `company` → `symbol` plus ` is already selected.`. Finish this operation without a separate value.
6. Update rows to the grouped values the existing values from `rows`, the grouped values `id`: run `crypto.randomUUID`, `source`: `YAHOO`, `day`, `reference`: `company` → `reference`, `status`: `Pending`, `errors`: the grouped values , `candles`: the grouped values , `instrument`: the grouped values `symbol`: `company` → `symbol`, `segment`: `CASH`, `underlying`: `company` → `symbol`, `expiry`: `0`, `strike`: `0`, `putCall`: no value, `lotSize`: `1`, `tickSize`: `company` → `tickSize`, `bandPercent`: `5`, `prevClose`: no value, `circuitPercent`: `5`, `rallyPercent`: `10`.
7. Update is company open to no.
8. Update query to ``.

#### `unnamed function at line 220 column 19`

Source: [line 220](../ui/src/simulation/setup/InstrumentStep.tsx#L220).

**Inputs:** `row`: row.

**Output:** The result of `row` → `instrument` → `symbol` equals `company` → `symbol`.

**Steps:**

1. `row` → `instrument` → `symbol` equals `company` → `symbol`.

#### `remove`

Source: [line 253](../ui/src/simulation/setup/InstrumentStep.tsx#L253).

**Inputs:** `row`: row.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Update rows to run `rows.filter` with the event function documented separately below.
2. When `row` → `source` equals `CSV` and `row` → `reference`: Void request("/api/setup/csv/" + row.reference, {
        method: "DELETE",
      }).catch(() => {}).

#### `unnamed function at line 254 column 25`

Source: [line 254](../ui/src/simulation/setup/InstrumentStep.tsx#L254).

**Inputs:** `item`: item.

**Output:** The result of `item` → `id` differs from `row` → `id`.

**Steps:**

1. `item` → `id` differs from `row` → `id`.

#### `unnamed function at line 258 column 16`

Source: [line 258](../ui/src/simulation/setup/InstrumentStep.tsx#L258).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Take no action; this is the default implementation.

#### `accessorFn`

Source: [line 263](../ui/src/simulation/setup/InstrumentStep.tsx#L263).

**Inputs:** `row`: row.

**Output:** The result of `row` → `status`.

**Steps:**

1. `row` → `instrument` → `symbol`.

#### `cell`

Source: [line 264](../ui/src/simulation/setup/InstrumentStep.tsx#L264).

**Inputs:** `row`: row.

**Output:** The displayed element and its supplied actions.

**Steps:**

1. Build the cell display from the supplied values.

#### `accessorFn`

Source: [line 278](../ui/src/simulation/setup/InstrumentStep.tsx#L278).

**Inputs:** `row`: row.

**Output:** The result of `row` → `status`.

**Steps:**

1. `row` → `instrument` → `segment`.

#### `cell`

Source: [line 279](../ui/src/simulation/setup/InstrumentStep.tsx#L279).

**Inputs:** `row`: row.

**Output:** The displayed element and its supplied actions.

**Steps:**

1. Build the cell display from the supplied values.

#### `accessorFn`

Source: [line 281](../ui/src/simulation/setup/InstrumentStep.tsx#L281).

**Inputs:** `row`: row.

**Output:** The result of `row` → `status`.

**Steps:**

1. `row` → `day` or, if missing, `—`.

#### `accessorFn`

Source: [line 282](../ui/src/simulation/setup/InstrumentStep.tsx#L282).

**Inputs:** `row`: row.

**Output:** The result of `row` → `status`.

**Steps:**

1. `row` → `instrument` → `lotSize`.

#### `accessorFn`

Source: [line 285](../ui/src/simulation/setup/InstrumentStep.tsx#L285).

**Inputs:** `row`: row.

**Output:** The result of `row` → `status`.

**Steps:**

1. `row` → `instrument` → `tickSize` divided by `100`.

#### `cell`

Source: [line 286](../ui/src/simulation/setup/InstrumentStep.tsx#L286).

**Inputs:** `row`: row.

**Output:** The displayed element and its supplied actions.

**Steps:**

1. Build the cell display from the supplied values.

#### `accessorFn`

Source: [line 294](../ui/src/simulation/setup/InstrumentStep.tsx#L294).

**Inputs:** `row`: row.

**Output:** The result of `row` → `status`.

**Steps:**

1. `row` → `status`.

#### `cell`

Source: [line 300](../ui/src/simulation/setup/InstrumentStep.tsx#L300).

**Inputs:** `row`: row.

**Output:** The displayed element and its supplied actions.

**Steps:**

1. Build the cell display from the supplied values.

#### `unnamed function at line 307 column 24`

Source: [line 307](../ui/src/simulation/setup/InstrumentStep.tsx#L307).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The result of update editing to `row` → `original`.

**Steps:**

1. Update editing to `row` → `original`.

#### `unnamed function at line 316 column 22`

Source: [line 316](../ui/src/simulation/setup/InstrumentStep.tsx#L316).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The result of run `remove` with `row` → `original`.

**Steps:**

1. Run `remove` with `row` → `original`.

#### `unnamed function at line 330 column 26`

Source: [line 330](../ui/src/simulation/setup/InstrumentStep.tsx#L330).

**Inputs:** `value`: value.

**Output:** The result of run `onInterval` with run `Number` with `value`.

**Steps:**

1. Run `onInterval` with run `Number` with `value`.

#### `unnamed function at line 337 column 25`

Source: [line 337](../ui/src/simulation/setup/InstrumentStep.tsx#L337).

**Inputs:** `value`: value.

**Output:** The displayed controls.

**Steps:**

1. The visible controls described by this function.

#### `unnamed function at line 396 column 34`

Source: [line 396](../ui/src/simulation/setup/InstrumentStep.tsx#L396).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The result of update is company open to yes.

**Steps:**

1. Update is company open to yes.

#### `unnamed function at line 397 column 40`

Source: [line 397](../ui/src/simulation/setup/InstrumentStep.tsx#L397).

**Inputs:** `value`: value.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Update query to `value`.
2. Update is company open to yes.

#### `unnamed function at line 410 column 40`

Source: [line 410](../ui/src/simulation/setup/InstrumentStep.tsx#L410).

**Inputs:** `event`: event.

**Output:** The result of run `event.preventDefault`.

**Steps:**

1. Run `event.preventDefault`.

#### `unnamed function at line 411 column 41`

Source: [line 411](../ui/src/simulation/setup/InstrumentStep.tsx#L411).

**Inputs:** `event`: event.

**Output:** The result of run `event.preventDefault`.

**Steps:**

1. Run `event.preventDefault`.

#### `unnamed function at line 420 column 40`

Source: [line 420](../ui/src/simulation/setup/InstrumentStep.tsx#L420).

**Inputs:** `company`: company.

**Output:** The displayed controls.

**Steps:**

1. The visible controls described by this function.

#### `unnamed function at line 424 column 39`

Source: [line 424](../ui/src/simulation/setup/InstrumentStep.tsx#L424).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The result of run `addCompany` with `company`.

**Steps:**

1. Run `addCompany` with `company`.

#### `unnamed function at line 540 column 20`

Source: [line 540](../ui/src/simulation/setup/InstrumentStep.tsx#L540).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The result of update editing to no value.

**Steps:**

1. Update editing to no value.

#### `unnamed function at line 542 column 19`

Source: [line 542](../ui/src/simulation/setup/InstrumentStep.tsx#L542).

**Inputs:** `instrument`: instrument; `sourceDay`: source day.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Update rows to run `rows.map` with the event function documented separately below.
2. Update editing to no value.

#### `unnamed function at line 544 column 24`

Source: [line 544](../ui/src/simulation/setup/InstrumentStep.tsx#L544).

**Inputs:** `row`: row.

**Output:** The result of the grouped values the existing values from `row`, `instrument`, `day`: `sourceDay`, `status`: `Pending` when `row` → `reference`; otherwise `Error`, `errors`: the grouped values  when `row` → `reference`; otherwise `row` → `errors` when `row` → `id` equals `editing` → `id`; otherwise `row`.

**Steps:**

1. The grouped values the existing values from `row`, `instrument`, `day`: `sourceDay`, `status`: `Pending` when `row` → `reference`; otherwise `Error`, `errors`: the grouped values  when `row` → `reference`; otherwise `row` → `errors` when `row` → `id` equals `editing` → `id`; otherwise `row`.

#### `InstrumentStatus`

Source: [line 564](../ui/src/simulation/setup/InstrumentStep.tsx#L564).

**Inputs:** `row`: row.

**Output:** The displayed element and its supplied actions.

**Steps:**

1. Present a readable row outcome on hover or keyboard focus, outside the scrolling table.

#### `unnamed function at line 597 column 28`

Source: [line 597](../ui/src/simulation/setup/InstrumentStep.tsx#L597).

**Inputs:** `event`: event.

**Output:** The result of run `event.preventDefault`.

**Steps:**

1. Run `event.preventDefault`.

#### `unnamed function at line 598 column 29`

Source: [line 598](../ui/src/simulation/setup/InstrumentStep.tsx#L598).

**Inputs:** `event`: event.

**Output:** The result of run `event.preventDefault`.

**Steps:**

1. Run `event.preventDefault`.

#### `MetadataDialog`

Source: [line 616](../ui/src/simulation/setup/InstrumentStep.tsx#L616).

**Inputs:** `row`: Selected derivative contract.; `onClose`: Closes without modifying the contract.; `onSave`: Receives positive integral lot size and tick size in paise.; `holidays`: holidays.

**Output:** The displayed element and its supplied actions.

**Steps:**

1. Edit only derivative lot and tick sizes; preserve contract identity and all exchange defaults.

#### `save`

Source: [line 633](../ui/src/simulation/setup/InstrumentStep.tsx#L633).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The described value or collection; errors stop the operation instead.

**Steps:**

1. Prepare `lotSize` from run `Number` with `lot`.
2. Prepare `tickSize` from run `Math.round` with run `Number` with `tick` times `100`.
3. When not run `Number.isSafeInteger` with `lotSize` or `lotSize` is less than `1` or not run `Number.isSafeInteger` with `tickSize` or `tickSize` is less than `1` or not run `/^\d+(?:\.\d{1,2})?$/.test` with `tick`: Update error to `Enter a positive whole-number lot and a tick size with up to two decimal places.`. Finish this operation without a separate value.
4. Run `onSave` with the grouped values the existing values from `row` → `instrument`, `lotSize`, `tickSize`, `sourceDay`.

#### `unnamed function at line 653 column 21`

Source: [line 653](../ui/src/simulation/setup/InstrumentStep.tsx#L653).

**Inputs:** `isOpen`: is open.

**Output:** The result of not `isOpen` and run `onClose`.

**Steps:**

1. Not `isOpen` and run `onClose`.

#### `unnamed function at line 688 column 27`

Source: [line 688](../ui/src/simulation/setup/InstrumentStep.tsx#L688).

**Inputs:** `event`: event.

**Output:** The result of update lot to `event` → `target` → `value`.

**Steps:**

1. Update lot to `event` → `target` → `value`.

#### `unnamed function at line 697 column 27`

Source: [line 697](../ui/src/simulation/setup/InstrumentStep.tsx#L697).

**Inputs:** `event`: event.

**Output:** The result of update tick to `event` → `target` → `value`.

**Steps:**

1. Update tick to `event` → `target` → `value`.

### `ui/src/simulation/setup/SetupWizard.tsx`

[Open file](../ui/src/simulation/setup/SetupWizard.tsx)

#### `SetupWizard`

Source: [line 47](../ui/src/simulation/setup/SetupWizard.tsx#L47).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The displayed element and its supplied actions.

**Steps:**

1. Build the setup wizard display with Ready Checks.

#### `unnamed function at line 51 column 34`

Source: [line 51](../ui/src/simulation/setup/SetupWizard.tsx#L51).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The value produced by the described operation.

**Steps:**

1. Prepare `timestamp` from run `Date.now` minus `86400000`.
2. Repeat while run `[0, 6].includes` with run `new Date(tradingDay(timestamp) + "T12:00:00").getDay`: Set `timestamp` to `86400000`.
3. Return run `tradingDay` with `timestamp`.

#### `unnamed function at line 74 column 31`

Source: [line 74](../ui/src/simulation/setup/SetupWizard.tsx#L74).

**Inputs:** `state`: state.

**Output:** The result of `state` → `status`.

**Steps:**

1. `state` → `status`.

#### `unnamed function at line 75 column 35`

Source: [line 75](../ui/src/simulation/setup/SetupWizard.tsx#L75).

**Inputs:** `state`: state.

**Output:** The result of `state` → `connection`.

**Steps:**

1. `state` → `connection`.

#### `loadPresets`

Source: [line 76](../ui/src/simulation/setup/SetupWizard.tsx#L76).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The displayed element and its supplied actions.

**Steps:**

1. Build the load presets display from the supplied values.

#### `unnamed function at line 78 column 13`

Source: [line 78](../ui/src/simulation/setup/SetupWizard.tsx#L78).

**Inputs:** `data`: data.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Update presets to `data`.
2. Update parameters to `data` → `presets` → `Normal`.
3. Update anchor to `data` → `anchor`.

#### `unnamed function at line 83 column 14`

Source: [line 83](../ui/src/simulation/setup/SetupWizard.tsx#L83).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The result of update error to `Control service is unavailable. Start the backend, then retry the connection.`.

**Steps:**

1. Update error to `Control service is unavailable. Start the backend, then retry the connection.`.

#### `unnamed function at line 89 column 13`

Source: [line 89](../ui/src/simulation/setup/SetupWizard.tsx#L89).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Void loadPresets().

#### `payload`

Source: [line 92](../ui/src/simulation/setup/SetupWizard.tsx#L92).

**Inputs:** `isFullDay`: is full day.

**Output:** SetupRequest.

**Steps:**

1. The grouped values `instruments`: run `rows.map` with the event function documented separately below, `day`, `intervalMinutes`: `interval`, `windowStart`: no value when `isFullDay`; otherwise the item at `0` in `window`, `windowEnd`: no value when `isFullDay`; otherwise the item at `1` in `window`, `preset`, `parameters`, `overrides`, `seed`, `anchor`.

#### `unnamed function at line 94 column 7`

Source: [line 94](../ui/src/simulation/setup/SetupWizard.tsx#L94).

**Inputs:** `instrument`: instrument; `source`: source; `reference`: reference; `day`: day.

**Output:** The result of the grouped values `instrument`, `source`, `reference`, `day`: `sourceDay`.

**Steps:**

1. The grouped values `instrument`, `source`, `reference`, `day`: `sourceDay`.

#### `handleNext`

Source: [line 111](../ui/src/simulation/setup/SetupWizard.tsx#L111).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The displayed element and its supplied actions.

**Steps:**

1. Build the handle next display from the supplied values.

#### `unnamed function at line 114 column 17`

Source: [line 114](../ui/src/simulation/setup/SetupWizard.tsx#L114).

**Inputs:** `row`: row.

**Output:** The result of `row` → `source` equals `CSV` and not `row` → `reference`.

**Steps:**

1. `row` → `source` equals `CSV` and not `row` → `reference`.

#### `unnamed function at line 124 column 24`

Source: [line 124](../ui/src/simulation/setup/SetupWizard.tsx#L124).

**Inputs:** `row`: row.

**Output:** The result of the grouped values the existing values from `row`, `status`: `Fetching`, `errors`: the grouped values .

**Steps:**

1. The grouped values the existing values from `row`, `status`: `Fetching`, `errors`: the grouped values .

#### `unnamed function at line 133 column 20`

Source: [line 133](../ui/src/simulation/setup/SetupWizard.tsx#L133).

**Inputs:** `row`: row.

**Output:** The value produced by the described operation.

**Steps:**

1. Prepare `series` from run `result.replay.instruments.find` with the event function documented separately below.
2. Prepare `errors` from run `result.errors
              .filter((message) =>
                message.startsWith(row.instrument.symbol + ":"),
              )
              .map` with the event function documented separately below.
3. Return the grouped values the existing values from `row`, `candles`: `series` → `candles` or, if missing, the grouped values , `status`: `Parsed OK` when `series` and not `errors` → `length`; otherwise `Error`, `errors`: `errors` when `errors` → `length`; otherwise the grouped values  when `series`; otherwise the grouped values `Data could not be validated. Retry or upload a CSV.`.

#### `unnamed function at line 135 column 15`

Source: [line 135](../ui/src/simulation/setup/SetupWizard.tsx#L135).

**Inputs:** `item`: item.

**Output:** The result of `item` → `instrument` → `symbol` equals `row` → `instrument` → `symbol`.

**Steps:**

1. `item` → `instrument` → `symbol` equals `row` → `instrument` → `symbol`.

#### `unnamed function at line 138 column 23`

Source: [line 138](../ui/src/simulation/setup/SetupWizard.tsx#L138).

**Inputs:** `message`: message.

**Output:** The result of run `message.startsWith` with `row` → `instrument` → `symbol` plus `:`.

**Steps:**

1. Run `message.startsWith` with `row` → `instrument` → `symbol` plus `:`.

#### `unnamed function at line 141 column 20`

Source: [line 141](../ui/src/simulation/setup/SetupWizard.tsx#L141).

**Inputs:** `message`: message.

**Output:** The result of run `message.slice(row.instrument.symbol.length + 1).trim`.

**Steps:**

1. Run `message.slice(row.instrument.symbol.length + 1).trim`.

#### `unnamed function at line 177 column 17`

Source: [line 177](../ui/src/simulation/setup/SetupWizard.tsx#L177).

**Inputs:** `current`: current.

**Output:** The result of run `current.map` with the event function documented separately below.

**Steps:**

1. Run `current.map` with the event function documented separately below.

#### `unnamed function at line 178 column 23`

Source: [line 178](../ui/src/simulation/setup/SetupWizard.tsx#L178).

**Inputs:** `row`: row.

**Output:** The result of the grouped values the existing values from `row`, `status`: `Error`, `errors`: the grouped values `error` → `message` when `row` → `status` equals `Fetching`; otherwise `row`.

**Steps:**

1. The grouped values the existing values from `row`, `status`: `Error`, `errors`: the grouped values `error` → `message` when `row` → `status` equals `Fetching`; otherwise `row`.

#### `handleStart`

Source: [line 188](../ui/src/simulation/setup/SetupWizard.tsx#L188).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Build the handle start display from the supplied values.

#### `unnamed function at line 204 column 22`

Source: [line 204](../ui/src/simulation/setup/SetupWizard.tsx#L204).

**Inputs:** `item`: item; `index`: index.

**Output:** The displayed element and its supplied actions.

**Steps:**

1. The visible controls described by this function.

#### `unnamed function at line 208 column 24`

Source: [line 208](../ui/src/simulation/setup/SetupWizard.tsx#L208).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Update error to no value.
2. Update step to `index`.

#### `unnamed function at line 278 column 33`

Source: [line 278](../ui/src/simulation/setup/SetupWizard.tsx#L278).

**Inputs:** `row`: row.

**Output:** The result of `row` → `instrument` → `segment` equals `CASH`.

**Steps:**

1. `row` → `instrument` → `segment` equals `CASH`.

#### `unnamed function at line 283 column 33`

Source: [line 283](../ui/src/simulation/setup/SetupWizard.tsx#L283).

**Inputs:** `row`: row.

**Output:** The result of `row` → `instrument` → `segment` differs from `CASH`.

**Steps:**

1. `row` → `instrument` → `segment` differs from `CASH`.

#### `unnamed function at line 302 column 49`

Source: [line 302](../ui/src/simulation/setup/SetupWizard.tsx#L302).

**Inputs:** `name`: name.

**Output:** The result of run `rows.every` with the event function documented separately below.

**Steps:**

1. Run `rows.every` with the event function documented separately below.

#### `unnamed function at line 304 column 25`

Source: [line 304](../ui/src/simulation/setup/SetupWizard.tsx#L304).

**Inputs:** `row`: row.

**Output:** The result of run `JSON.stringify` with the item at `row` → `instrument` → `symbol` in `overrides` or, if missing, `parameters` equals run `JSON.stringify` with the item at `name` in `presets` → `presets`.

**Steps:**

1. Run `JSON.stringify` with the item at `row` → `instrument` → `symbol` in `overrides` or, if missing, `parameters` equals run `JSON.stringify` with the item at `name` in `presets` → `presets`.

#### `unnamed function at line 345 column 24`

Source: [line 345](../ui/src/simulation/setup/SetupWizard.tsx#L345).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Update error to no value.
2. Void loadPresets().

#### `unnamed function at line 361 column 22`

Source: [line 361](../ui/src/simulation/setup/SetupWizard.tsx#L361).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Update step to `step` minus `1`.
2. Update error to no value.

#### `unnamed function at line 381 column 22`

Source: [line 381](../ui/src/simulation/setup/SetupWizard.tsx#L381).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The result of void (step === 3 ? handleStart() : handleNext()).

**Steps:**

1. Void (step === 3 ? handleStart() : handleNext()).

### `ui/src/simulation/setup/TradingDatePicker.tsx`

[Open file](../ui/src/simulation/setup/TradingDatePicker.tsx)

#### `TradingDatePicker`

Source: [line 10](../ui/src/simulation/setup/TradingDatePicker.tsx#L10).

**Inputs:** `value`: value; `onChange`: on change; `holidays`: holidays; `disabled`: disabled.

**Output:** The displayed element and its supplied actions.

**Steps:**

1. Build the trading date picker display from the supplied values.

#### `unnamed function at line 22 column 38`

Source: [line 22](../ui/src/simulation/setup/TradingDatePicker.tsx#L22).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The result of `new Date(value + "T12:00:00")`.

**Steps:**

1. `new Date(value + "T12:00:00")`.

#### `isBlocked`

Source: [line 27](../ui/src/simulation/setup/TradingDatePicker.tsx#L27).

**Inputs:** `date`: date.

**Output:** The result of `date` is less than `earliest` or `date` is at least `today` or run `[0, 6].includes` with run `date.getDay` or run `holidays.includes` with run `format` with `date`, `yyyy-MM-dd`.

**Steps:**

1. `date` is less than `earliest` or `date` is at least `today` or run `[0, 6].includes` with run `date.getDay` or run `holidays.includes` with run `format` with `date`, `yyyy-MM-dd`.

#### `unnamed function at line 57 column 24`

Source: [line 57](../ui/src/simulation/setup/TradingDatePicker.tsx#L57).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The result of update month to `new Date(month.getFullYear(), month.getMonth() - 1, 1)`.

**Steps:**

1. Update month to `new Date(month.getFullYear(), month.getMonth() - 1, 1)`.

#### `unnamed function at line 70 column 24`

Source: [line 70](../ui/src/simulation/setup/TradingDatePicker.tsx#L70).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The result of update month to `new Date(month.getFullYear(), month.getMonth() + 1, 1)`.

**Steps:**

1. Update month to `new Date(month.getFullYear(), month.getMonth() + 1, 1)`.

#### `unnamed function at line 78 column 61`

Source: [line 78](../ui/src/simulation/setup/TradingDatePicker.tsx#L78).

**Inputs:** `label`: label.

**Output:** The result of the visible controls described by this function.

**Steps:**

1. The visible controls described by this function.

#### `unnamed function at line 81 column 41`

Source: [line 81](../ui/src/simulation/setup/TradingDatePicker.tsx#L81).

**Inputs:** `_`: ; `index`: index.

**Output:** The displayed element and its supplied actions.

**Steps:**

1. Prepare `date` from `new Date(first)`.
2. Run `date.setDate` with `1` minus run `first.getDay` plus `index`.
3. Prepare `iso` from run `format` with `date`, `yyyy-MM-dd`.
4. Return the visible controls described by this function when run `date.getMonth` differs from run `month.getMonth`; otherwise the visible controls described by this function.

#### `unnamed function at line 93 column 28`

Source: [line 93](../ui/src/simulation/setup/TradingDatePicker.tsx#L93).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Run `onChange` with `iso`.
2. Update is open to no.

### `ui/src/simulation/setup/tradingWindow.test.ts`

[Open file](../ui/src/simulation/setup/tradingWindow.test.ts)

#### `unnamed function at line 6 column 35`

Source: [line 6](../ui/src/simulation/setup/tradingWindow.test.ts#L6).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Prepare `replay` from the event function documented separately below.
2. Run `it` with `chooses the longest shared continuous interval without filling gaps`, the event function documented separately below.
3. Run `it` with `does not extend past the session when a closing observation is present`, the event function documented separately below.
4. Run `it` with `handles no overlap and a single shared candle`, the event function documented separately below.

#### `replay`

Source: [line 7](../ui/src/simulation/setup/tradingWindow.test.ts#L7).

**Inputs:** `times`: times.

**Output:** The result of the grouped values `intervalMs`: `5`, `start`: `0`, `end`: `40`, `instruments`: run `times.map` with the event function documented separately below.

**Steps:**

1. The grouped values `intervalMs`: `5`, `start`: `0`, `end`: `40`, `instruments`: run `times.map` with the event function documented separately below.

#### `unnamed function at line 12 column 30`

Source: [line 12](../ui/src/simulation/setup/tradingWindow.test.ts#L12).

**Inputs:** `values`: values.

**Output:** The result of the grouped values `candles`: run `values.map` with the event function documented separately below.

**Steps:**

1. The grouped values `candles`: run `values.map` with the event function documented separately below.

#### `unnamed function at line 13 column 29`

Source: [line 13](../ui/src/simulation/setup/tradingWindow.test.ts#L13).

**Inputs:** `ts`: ts.

**Output:** The result of the grouped values `ts`.

**Steps:**

1. The grouped values `ts`.

#### `unnamed function at line 16 column 77`

Source: [line 16](../ui/src/simulation/setup/tradingWindow.test.ts#L16).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Run `expect(
      longestSharedWindow(
        replay([
          [0, 5, 10, 20, 25],
          [0, 5, 20, 25, 30],
        ]),
      ),
    ).toEqual` with the grouped values `0`, `10`.
2. Run `expect(
      longestSharedWindow(
        replay([
          [0, 10, 15, 20],
          [0, 10, 15, 20],
        ]),
      ),
    ).toEqual` with the grouped values `10`, `25`.

#### `unnamed function at line 34 column 80`

Source: [line 34](../ui/src/simulation/setup/tradingWindow.test.ts#L34).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Prepare `source` from run `replay` with the grouped values the grouped values `0`, `5`, `10`, `15`, the grouped values `0`, `5`, `10`, `15`.
2. Set `source` → `end` to `15`.
3. Run `expect(longestSharedWindow(source)).toEqual` with the grouped values `0`, `15`.

#### `unnamed function at line 42 column 55`

Source: [line 42](../ui/src/simulation/setup/tradingWindow.test.ts#L42).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Run `expect(longestSharedWindow(replay([[0], [5]]))).toBeNull`.
2. Run `expect(longestSharedWindow(replay([]))).toBeNull`.
3. Run `expect(longestSharedWindow(replay([[5], [5, 10]]))).toEqual` with the grouped values `5`, `10`.

### `ui/src/simulation/setup/tradingWindow.ts`

[Open file](../ui/src/simulation/setup/tradingWindow.ts)

#### `longestSharedWindow`

Source: [line 9](../ui/src/simulation/setup/tradingWindow.ts#L9).

**Inputs:** `replay`: replay.

**Output:** [number, number] | null.

**Steps:**

1. When not `replay` → `instruments` → `length`: Return no value.
2. Prepare `timestamps` from run `replay.instruments.map` with the event function documented separately below.
3. Prepare `shared` from run `[...timestamps[0]]
    .filter(
      (timestamp) =>
        timestamp >= replay.start &&
        timestamp < replay.end &&
        timestamps.every((values) => values.has(timestamp)),
    )
    .sort` with the event function documented separately below.
4. Prepare `best` from no value.
5. Prepare `start` from `0`.
6. Prepare `previous` from `0`.
7. Repeat while `index` is less than `shared` → `length`: Prepare `timestamp` from the item at `index` in `shared`. When not `index` or `timestamp` differs from `previous` plus `replay` → `intervalMs`: Set `start` to `timestamp`. Prepare `end` from run `Math.min` with `timestamp` plus `replay` → `intervalMs`, `replay` → `end`. When not `best` or `end` minus `start` is greater than the item at `1` in `best` minus the item at `0` in `best`: Set `best` to the grouped values `start`, `end`. Set `previous` to `timestamp`.
8. Return `best`.

#### `unnamed function at line 12 column 5`

Source: [line 12](../ui/src/simulation/setup/tradingWindow.ts#L12).

**Inputs:** `series`: series.

**Output:** The result of `new Set(series.candles.map((candle) => candle.ts))`.

**Steps:**

1. `new Set(series.candles.map((candle) => candle.ts))`.

#### `unnamed function at line 12 column 44`

Source: [line 12](../ui/src/simulation/setup/tradingWindow.ts#L12).

**Inputs:** `candle`: candle.

**Output:** The result of `candle` → `ts`.

**Steps:**

1. `candle` → `ts`.

#### `unnamed function at line 16 column 7`

Source: [line 16](../ui/src/simulation/setup/tradingWindow.ts#L16).

**Inputs:** `timestamp`: timestamp.

**Output:** The result of `timestamp` is at least `replay` → `start` and `timestamp` is less than `replay` → `end` and run `timestamps.every` with the event function documented separately below.

**Steps:**

1. `timestamp` is at least `replay` → `start` and `timestamp` is less than `replay` → `end` and run `timestamps.every` with the event function documented separately below.

#### `unnamed function at line 19 column 26`

Source: [line 19](../ui/src/simulation/setup/tradingWindow.ts#L19).

**Inputs:** `values`: values.

**Output:** The result of run `values.has` with `timestamp`.

**Steps:**

1. Run `values.has` with `timestamp`.

#### `unnamed function at line 21 column 11`

Source: [line 21](../ui/src/simulation/setup/tradingWindow.ts#L21).

**Inputs:** `left`: left; `right`: right.

**Output:** The result of `left` minus `right`.

**Steps:**

1. `left` minus `right`.

### `ui/src/simulation/setup/trajectory.ts`

[Open file](../ui/src/simulation/setup/trajectory.ts)

#### `calculateTrajectories`

Source: [line 8](../ui/src/simulation/setup/trajectory.ts#L8).

**Inputs:** `replay`: replay; `window`: window; `defaults`: defaults; `overrides`: overrides; `seed`: seed; `anchor`: anchor.

**Output:** The requested collection of calculate trajectories values.

**Steps:**

1. Return run `replay.instruments.map` with the event function documented separately below.

#### `unnamed function at line 16 column 33`

Source: [line 16](../ui/src/simulation/setup/trajectory.ts#L16).

**Inputs:** `series`: series.

**Output:** The value produced by the described operation.

**Steps:**

1. Prepare `parameters` from the item at `series` → `instrument` → `symbol` in `overrides` or, if missing, `defaults`.
2. Prepare `random` from run `series.instrument.symbol
        .split("")
        .reduce` with the event function documented separately below, `seed` | `0`.
3. Prepare `sample` from the event function documented separately below.
4. Prepare `displacement` from `0`.
5. Prepare `tick` from `series` → `instrument` → `tickSize`.
6. Prepare `candles` from the grouped values .
7. Prepare `source` from run `series.candles.filter` with the event function documented separately below.
8. Repeat while `timestamp` is at most the item at `1` in `window`: Prepare `index` from run `Math.min` with `source` → `length` minus `1`, run `Math.floor` with `timestamp` minus the item at `0` in `window` divided by `replay` → `intervalMs`. Prepare `next` from the item at `index` in `source`. When not `next`: Continue with the next item. Prepare `previous` from the item at `index` minus `1` in `source` → `c` when `index`; otherwise `next` → `o`. Prepare `fraction` from run `Math.min` with `1`, `timestamp` minus `next` → `ts` divided by `replay` → `intervalMs`. Prepare `baseline` from `previous` plus `next` → `c` minus `previous` times `fraction`. Prepare `normal` from run `Math.sqrt` with -2 times run `Math.log` with run `sample` times run `Math.cos` with `2` times `Math` → `PI` times run `sample`. Prepare `pressure` from run `Math.sqrt` with `parameters` → `lambda` divided by `60` times `parameters` → `p_marketable` times run `Math.exp` with `parameters` → `size_mean` minus `4` divided by `4` times `1` plus `parameters` → `size_sigma` divided by `3`. Prepare `liquidity` from run `Math.sqrt` with `8` divided by `parameters` → `mm_levels` times `parameters` → `mm_spacing_ticks` times `1` plus `parameters` → `cancel_rate`. Set `displacement` to `displacement` times run `Math.exp` with -parameters.kappa plus `normal` times `parameters` → `sigma` times `baseline` divided by `10000` times `pressure` times `liquidity`. Prepare `secondsToCheckpoint` from `1` minus `fraction` times `replay` → `intervalMs` divided by `1000`. Prepare `anchoring` from run `Math.min` with `1`, `secondsToCheckpoint` divided by run `Math.max` with `1`, `anchor` → `lead_s` plus `anchor` → `tolerance_s`. Prepare `damping` from run `Math.pow` with `anchoring`, `1` divided by `anchor` → `slices`. Prepare `isCheckpoint` from `timestamp` is greater than the item at `0` in `window` and `timestamp` minus the item at `0` in `window` remainder after division by `replay` → `intervalMs` equals `0`. Prepare `observed` from run `source.at` with -1 → `c` when `timestamp` equals the item at `1` in `window`; otherwise `previous` when `isCheckpoint`; otherwise `baseline`. When `isCheckpoint`: Set `displacement` to `0`. Prepare `price` from run `Math.max` with `tick`, run `Math.round` with `observed` plus `displacement` times `damping` divided by `tick` times `tick`. Run `candles.push` with the grouped values `ts`: `timestamp`, `o`: `price`, `h`: `price`, `l`: `price`, `c`: `price`, `v`: `0`.
9. Return the grouped values the existing values from `series`, `candles`.

#### `unnamed function at line 22 column 11`

Source: [line 22](../ui/src/simulation/setup/trajectory.ts#L22).

**Inputs:** `hash`: hash; `char`: char.

**Output:** The result of run `Math.imul` with `hash`, `31` plus run `char.charCodeAt` with `0`.

**Steps:**

1. Run `Math.imul` with `hash`, `31` plus run `char.charCodeAt` with `0`.

#### `sample`

Source: [line 25](../ui/src/simulation/setup/trajectory.ts#L25).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The value produced by the described operation.

**Steps:**

1. Set `random` to run `Math.imul` with `random`, `1664525` plus `1013904223` | `0`.
2. Return `random` >>> `0` plus `1` divided by `4294967297`.

#### `unnamed function at line 33 column 7`

Source: [line 33](../ui/src/simulation/setup/trajectory.ts#L33).

**Inputs:** `candle`: candle.

**Output:** The result of `candle` → `ts` is at least the item at `0` in `window` and `candle` → `ts` is less than the item at `1` in `window`.

**Steps:**

1. `candle` → `ts` is at least the item at `0` in `window` and `candle` → `ts` is less than the item at `1` in `window`.

### `ui/src/simulation/setup/WindowStep.test.tsx`

[Open file](../ui/src/simulation/setup/WindowStep.test.tsx)

#### `unnamed function at line 7 column 43`

Source: [line 7](../ui/src/simulation/setup/WindowStep.test.tsx#L7).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The displayed element and its supplied actions.

**Steps:**

1. The grouped values `ComparisonChart`: the event function documented separately below.

#### `ComparisonChart`

Source: [line 8](../ui/src/simulation/setup/WindowStep.test.tsx#L8).

**Inputs:** `bounds`: bounds.

**Output:** The displayed element and its supplied actions.

**Steps:**

1. Build the comparison chart display from the supplied values.

#### `unnamed function at line 13 column 78`

Source: [line 13](../ui/src/simulation/setup/WindowStep.test.tsx#L13).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The displayed element and its supplied actions.

**Steps:**

1. Run `vi.stubGlobal` with `ResizeObserver`, `class { observe() {} unobserve() {} disconnect() {} }`.
2. Run `loadDesignPreview`.
3. Prepare `replay` from run `useWorkspace.getState` → `replay`.
4. `function Harness() { const [window, setWindow] = useState<[number, number]>([ replay.start, replay.end, ]); return <WindowStep replay={replay} window={window} onChange={setWindow} />; }`.
5. Run `render` with the visible controls described by this function.
6. Run `screen.getByRole("slider", { name: "Window start" }).focus`.
7. Run `fireEvent.keyDown` with run `screen.getByRole` with `slider`, the grouped values `name`: `Window start`, the grouped values `key`: `ArrowRight`.
8. Run `screen.getByRole("slider", { name: "Window end" }).focus`.
9. Run `fireEvent.keyDown` with run `screen.getByRole` with `slider`, the grouped values `name`: `Window end`, the grouped values `key`: `ArrowLeft`.
10. Run `expect(screen.getByLabelText("Start Time")).toHaveValue` with run `String` with `replay` → `start` plus `replay` → `intervalMs`.
11. Run `expect(screen.getByLabelText("End Time")).toHaveValue` with run `String` with `replay` → `end` minus `replay` → `intervalMs`.
12. Run `expect(screen.getAllByTestId("chart-window")).toHaveLength` with `1`.
13. Run `expect(screen.getByTestId("chart-window")).toHaveTextContent` with `${replay.start},${replay.end}`.
14. Run `expect(screen.getByRole("slider", { name: "Window start" })).toHaveAttribute` with `aria-valuenow`, `1`.
15. Run `expect(screen.getByRole("slider", { name: "Window end" })).toHaveAttribute` with `aria-valuenow`, run `String` with `replay` → `end` minus `replay` → `start` divided by `replay` → `intervalMs` minus `1`.
16. Run `fireEvent.change` with run `screen.getByLabelText` with `Start Time`, the grouped values `target`: the grouped values `value`: run `String` with `replay` → `start` plus `replay` → `intervalMs` times `2`.
17. Run `expect(screen.getByRole("slider", { name: "Window start" })).toHaveAttribute` with `aria-valuenow`, `2`.

#### `observe`

Source: [line 17](../ui/src/simulation/setup/WindowStep.test.tsx#L17).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Take no action for this event; this is the default behavior.

#### `unobserve`

Source: [line 18](../ui/src/simulation/setup/WindowStep.test.tsx#L18).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Take no action for this event; this is the default behavior.

#### `disconnect`

Source: [line 19](../ui/src/simulation/setup/WindowStep.test.tsx#L19).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Take no action for this event; this is the default behavior.

#### `Harness`

Source: [line 24](../ui/src/simulation/setup/WindowStep.test.tsx#L24).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The displayed element and its supplied actions.

**Steps:**

1. Build the harness display from the supplied values.

### `ui/src/simulation/setup/WindowStep.tsx`

[Open file](../ui/src/simulation/setup/WindowStep.tsx)

#### `WindowStep`

Source: [line 11](../ui/src/simulation/setup/WindowStep.tsx#L11).

**Inputs:** `replay`: replay; `window`: window; `onChange`: on change.

**Output:** The displayed element and its supplied actions.

**Steps:**

1. Build the window step display with Trading Window.

#### `unnamed function at line 26 column 5`

Source: [line 26](../ui/src/simulation/setup/WindowStep.tsx#L26).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The result of run `replay.instruments.filter` with the event function documented separately below.

**Steps:**

1. Run `replay.instruments.filter` with the event function documented separately below.

#### `unnamed function at line 28 column 9`

Source: [line 28](../ui/src/simulation/setup/WindowStep.tsx#L28).

**Inputs:** `item`: item.

**Output:** The result of not `selected` → `length` or run `selected.includes` with `item` → `instrument` → `symbol`.

**Steps:**

1. Not `selected` → `length` or run `selected.includes` with `item` → `instrument` → `symbol`.

#### `unnamed function at line 34 column 5`

Source: [line 34](../ui/src/simulation/setup/WindowStep.tsx#L34).

**Inputs:** `_`: ; `index`: index.

**Output:** The result of `replay` → `start` plus `index` times `replay` → `intervalMs`.

**Steps:**

1. `replay` → `start` plus `index` times `replay` → `intervalMs`.

#### `unnamed function at line 38 column 45`

Source: [line 38](../ui/src/simulation/setup/WindowStep.tsx#L38).

**Inputs:** `series`: series.

**Output:** The value produced by the described operation.

**Steps:**

1. Prepare `times` from `new Set(series.candles.map((candle) => candle.ts))`.
2. Repeat while `timestamp` is less than the item at `1` in `window`: When not run `times.has` with `timestamp`: Return yes.
3. Return no.

#### `unnamed function at line 39 column 46`

Source: [line 39](../ui/src/simulation/setup/WindowStep.tsx#L39).

**Inputs:** `candle`: candle.

**Output:** The result of `candle` → `ts`.

**Steps:**

1. `candle` → `ts`.

#### `unnamed function at line 60 column 45`

Source: [line 60](../ui/src/simulation/setup/WindowStep.tsx#L60).

**Inputs:** `item`: item.

**Output:** The result of `item` → `instrument` → `symbol`.

**Steps:**

1. `item` → `instrument` → `symbol`.

#### `unnamed function at line 70 column 22`

Source: [line 70](../ui/src/simulation/setup/WindowStep.tsx#L70).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The result of run `onChange` with the grouped values `replay` → `start`, `replay` → `end`.

**Steps:**

1. Run `onChange` with the grouped values `replay` → `start`, `replay` → `end`.

#### `unnamed function at line 98 column 33`

Source: [line 98](../ui/src/simulation/setup/WindowStep.tsx#L98).

**Inputs:** `timestamp`: timestamp.

**Output:** The result of run `Math.round` with `timestamp` minus `replay` → `start` divided by `interval`.

**Steps:**

1. Run `Math.round` with `timestamp` minus `replay` → `start` divided by `interval`.

#### `unnamed function at line 101 column 30`

Source: [line 101](../ui/src/simulation/setup/WindowStep.tsx#L101).

**Inputs:** `values`: values.

**Output:** The result of run `onChange` with the grouped values `replay` → `start` plus the item at `0` in `values` times `interval`, `replay` → `start` plus the item at `1` in `values` times `interval`.

**Steps:**

1. Run `onChange` with the grouped values `replay` → `start` plus the item at `0` in `values` times `interval`, `replay` → `start` plus the item at `1` in `values` times `interval`.

#### `unnamed function at line 146 column 25`

Source: [line 146](../ui/src/simulation/setup/WindowStep.tsx#L146).

**Inputs:** `event`: event.

**Output:** The result of run `onChange` with the grouped values run `Number` with `event` → `target` → `value`, the item at `1` in `window`.

**Steps:**

1. Run `onChange` with the grouped values run `Number` with `event` → `target` → `value`, the item at `1` in `window`.

#### `unnamed function at line 151 column 25`

Source: [line 151](../ui/src/simulation/setup/WindowStep.tsx#L151).

**Inputs:** `timestamp`: timestamp.

**Output:** The result of `timestamp` is less than the item at `1` in `window`.

**Steps:**

1. `timestamp` is less than the item at `1` in `window`.

#### `unnamed function at line 152 column 22`

Source: [line 152](../ui/src/simulation/setup/WindowStep.tsx#L152).

**Inputs:** `timestamp`: timestamp.

**Output:** The result of the visible controls described by this function.

**Steps:**

1. The visible controls described by this function.

#### `unnamed function at line 164 column 25`

Source: [line 164](../ui/src/simulation/setup/WindowStep.tsx#L164).

**Inputs:** `event`: event.

**Output:** The result of run `onChange` with the grouped values the item at `0` in `window`, run `Number` with `event` → `target` → `value`.

**Steps:**

1. Run `onChange` with the grouped values the item at `0` in `window`, run `Number` with `event` → `target` → `value`.

#### `unnamed function at line 169 column 25`

Source: [line 169](../ui/src/simulation/setup/WindowStep.tsx#L169).

**Inputs:** `timestamp`: timestamp.

**Output:** The result of `timestamp` is greater than the item at `0` in `window`.

**Steps:**

1. `timestamp` is greater than the item at `0` in `window`.

#### `unnamed function at line 170 column 22`

Source: [line 170](../ui/src/simulation/setup/WindowStep.tsx#L170).

**Inputs:** `timestamp`: timestamp.

**Output:** The result of the visible controls described by this function.

**Steps:**

1. The visible controls described by this function.

#### `unnamed function at line 187 column 24`

Source: [line 187](../ui/src/simulation/setup/WindowStep.tsx#L187).

**Inputs:** `item`: item.

**Output:** The result of `item` → `instrument` → `symbol`.

**Steps:**

1. `item` → `instrument` → `symbol`.

### `ui/src/styles.css`

[Open file](../ui/src/styles.css)

Settings or presentation for styles.

No handwritten classes or functions.

### `ui/src/test-setup.ts`

[Open file](../ui/src/test-setup.ts)

Named definitions:

- `TestResizeObserver` (line 6): // jsdom has no layout engine; Radix observes dimensions when tooltips mount.

#### `TestResizeObserver.observe`

Source: [line 7](../ui/src/test-setup.ts#L7).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Take no action for this event; this is the default behavior.

#### `TestResizeObserver.unobserve`

Source: [line 8](../ui/src/test-setup.ts#L8).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Take no action for this event; this is the default behavior.

#### `TestResizeObserver.disconnect`

Source: [line 9](../ui/src/test-setup.ts#L9).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Take no action for this event; this is the default behavior.

### `ui/src/types.ts`

[Open file](../ui/src/types.ts)

Named definitions:

- `Instrument` (line 2): A named set of fields or actions.
- `Candle` (line 17): A named set of fields or actions.
- `Selection` (line 25): A named set of fields or actions.
- `InstrumentRow` (line 32): A named set of fields or actions.
- `Parameters` (line 38): A named set of fields or actions.
- `Anchor` (line 49): A named set of fields or actions.
- `SetupRequest` (line 54): A named set of fields or actions.
- `Series` (line 66): A named set of fields or actions.
- `Replay` (line 71): A named set of fields or actions.
- `Prepared` (line 78): A named set of fields or actions.
- `Notice` (line 83): A named set of fields or actions.
- `RunStatus` (line 88): A named set of fields or actions.
- `Presets` (line 125): A named set of fields or actions.
- `Quote` (line 130): A named set of fields or actions.
- `ClockSync` (line 137): A named set of fields or actions.
- `EngineEvent` (line 144): A named set of fields or actions.
- `OrderView` (line 164): A named set of fields or actions.
- `FixSession` (line 168): A named set of fields or actions.
- `Page` (line 174): A named set of fields or actions.

No handwritten functions. This file defines data, choices or settings.

### `ui/src/verification/OrderWorkbench.test.tsx`

[Open file](../ui/src/verification/OrderWorkbench.test.tsx)

#### `unnamed function at line 12 column 38`

Source: [line 12](../ui/src/verification/OrderWorkbench.test.tsx#L12).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The result of the grouped values `FixMonitor`: the event function documented separately below.

**Steps:**

1. The grouped values `FixMonitor`: the event function documented separately below.

#### `FixMonitor`

Source: [line 12](../ui/src/verification/OrderWorkbench.test.tsx#L12).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The result of no value.

**Steps:**

1. No value.

#### `manual`

Source: [line 13](../ui/src/verification/OrderWorkbench.test.tsx#L13).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The result of run `within` with run `screen.getByRole` with `region`, the grouped values `name`: `Manual orders`.

**Steps:**

1. Run `within` with run `screen.getByRole` with `region`, the grouped values `name`: `Manual orders`.

#### `unnamed function at line 15 column 11`

Source: [line 15](../ui/src/verification/OrderWorkbench.test.tsx#L15).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Run `cleanup`.
2. Run `vi.unstubAllGlobals`.

#### `api`

Source: [line 30](../ui/src/verification/OrderWorkbench.test.tsx#L30).

**Inputs:** `otherSymbolFirst`: other symbol first.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Run `vi.stubGlobal` with `fetch`, run `vi.fn().mockImplementation` with the event function documented separately below.

#### `unnamed function at line 33 column 32`

Source: [line 33](../ui/src/verification/OrderWorkbench.test.tsx#L33).

**Inputs:** `url`: url.

**Output:** The result of the grouped values `ok`: yes, `json`: the event function documented separately below.

**Steps:**

1. The grouped values `ok`: yes, `json`: the event function documented separately below.

#### `json`

Source: [line 35](../ui/src/verification/OrderWorkbench.test.tsx#L35).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The result of the ternary expression using the supplied values (see the called functions in this file).

**Steps:**

1. The ternary expression using the supplied values (see the called functions in this file).

#### `unnamed function at line 95 column 68`

Source: [line 95](../ui/src/verification/OrderWorkbench.test.tsx#L95).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Prepare `fetchMock` from run `vi.fn`.
2. Run `vi.stubGlobal` with `fetch`, `fetchMock`.
3. Run `render` with the visible controls described by this function.
4. Run `expect(screen.getByRole("button", { name: "Place Order" })).toBeDisabled`.
5. Run `expect(screen.queryByText("Compose order")).not.toBeInTheDocument`.
6. Run `expect(fetchMock).not.toHaveBeenCalled`.

#### `unnamed function at line 103 column 79`

Source: [line 103](../ui/src/verification/OrderWorkbench.test.tsx#L103).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Run `api`.
2. Run `render` with the visible controls described by this function.
3. Run `waitFor` with the event function documented separately below.
4. Run `expect(manual().getByRole("combobox", { name: "Instrument" })).toHaveValue` with `TCS`.
5. Run `fireEvent.change` with run `manual().getByRole` with `combobox`, the grouped values `name`: `Price Type`, the grouped values `target`: the grouped values `value`: `MARKET`.
6. Run `expect(manual().queryByLabelText(/Limit Price/)).not.toBeInTheDocument`.
7. Run `fireEvent.mouseDown` with run `screen.getByRole` with `tab`, the grouped values `name`: `Cancel`, the grouped values `button`: `0`, `ctrlKey`: no.
8. Run `expect(
    screen.getByRole("combobox", { name: "Active order" }),
  ).toBeInTheDocument`.
9. Run `expect(manual().queryByLabelText("Price Type")).not.toBeInTheDocument`.

#### `unnamed function at line 106 column 17`

Source: [line 106](../ui/src/verification/OrderWorkbench.test.tsx#L106).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The result of run `expect(screen.getByRole("button", { name: "Place Order" })).toBeEnabled`.

**Steps:**

1. Run `expect(screen.getByRole("button", { name: "Place Order" })).toBeEnabled`.

#### `unnamed function at line 125 column 87`

Source: [line 125](../ui/src/verification/OrderWorkbench.test.tsx#L125).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Run `api`.
2. Run `render` with the visible controls described by this function.
3. Run `waitFor` with the event function documented separately below.
4. Run `fireEvent.change` with run `screen.getByRole` with `searchbox`, the grouped values `name`: `ClOrdID / OrderID`, the grouped values `target`: the grouped values `value`: `copied-client`.
5. Run `expect(
    screen.getByRole("heading", { name: "copied-client" }),
  ).toBeInTheDocument`.
6. Run `fireEvent.change` with run `screen.getByRole` with `searchbox`, the grouped values `name`: `ClOrdID / OrderID`, the grouped values `target`: the grouped values `value`: `missing`.
7. Run `expect(
    screen.queryByRole("heading", { name: "copied-client" }),
  ).not.toBeInTheDocument`.
8. Run `expect(screen.getByText(/No matching orders/)).toBeInTheDocument`.

#### `unnamed function at line 128 column 17`

Source: [line 128](../ui/src/verification/OrderWorkbench.test.tsx#L128).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The result of run `expect(.

**Steps:**

1. Run `expect(
      screen.getByRole("heading", { name: "copied-client" }),
    ).toBeInTheDocument`.

#### `unnamed function at line 154 column 104`

Source: [line 154](../ui/src/verification/OrderWorkbench.test.tsx#L154).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Run `api` with yes.
2. Run `render` with the visible controls described by this function.
3. Run `waitFor` with the event function documented separately below.
4. Run `expect(manual().getByRole("combobox", { name: "Instrument" })).toHaveValue` with `INFY`.
5. Run `fireEvent.mouseDown` with run `screen.getByRole` with `tab`, the grouped values `name`: `Modify`, the grouped values `button`: `0`, `ctrlKey`: no.
6. Run `fireEvent.click` with run `screen.getByRole` with `combobox`, the grouped values `name`: `Active order`.
7. Run `fireEvent.click` with run `screen.findByRole` with `option`, the grouped values `name`: `/TCS - copied-client/`.
8. Run `waitFor` with the event function documented separately below.
9. Run `expect(screen.getByLabelText(/New Total Quantity/)).toHaveValue` with `75`.
10. Run `expect(manual().getByRole("combobox", { name: "Price Type" })).toHaveValue` with `STOP_LIMIT`.
11. Run `expect(manual().getByLabelText(/Trigger Price/)).toHaveValue` with `100`.

#### `unnamed function at line 157 column 17`

Source: [line 157](../ui/src/verification/OrderWorkbench.test.tsx#L157).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The result of run `expect(screen.getByRole("button", { name: "Place Order" })).toBeEnabled`.

**Steps:**

1. Run `expect(screen.getByRole("button", { name: "Place Order" })).toBeEnabled`.

#### `unnamed function at line 171 column 17`

Source: [line 171](../ui/src/verification/OrderWorkbench.test.tsx#L171).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The result of run `expect(manual().getByRole("combobox", { name: "Instrument" })).toHaveValue` with `TCS`.

**Steps:**

1. Run `expect(manual().getByRole("combobox", { name: "Instrument" })).toHaveValue` with `TCS`.

#### `unnamed function at line 183 column 103`

Source: [line 183](../ui/src/verification/OrderWorkbench.test.tsx#L183).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** No separate returned value; the steps describe the changes made.

**Steps:**

1. Run `api`.
2. Run `render` with the visible controls described by this function.
3. Run `waitFor` with the event function documented separately below.
4. Run `fireEvent.click` with run `screen.getByRole` with `button`, the grouped values `name`: `Place Order`.
5. Run `waitFor` with the event function documented separately below.
6. Run `expect(
    screen.getByRole("heading", { name: "Order Placed Successfully" }),
  ).toBeInTheDocument`.
7. Run `expect(
    screen.getByRole("button", { name: "View in Verification" }),
  ).toBeInTheDocument`.
8. Run `expect(screen.queryByText("copied-client")).not.toBeInTheDocument`.
9. Run `fireEvent.click` with run `screen.getByRole` with `button`, the grouped values `name`: `Close Order Confirmation`.
10. Run `expect(screen.queryByRole("dialog")).not.toBeInTheDocument`.

#### `unnamed function at line 186 column 17`

Source: [line 186](../ui/src/verification/OrderWorkbench.test.tsx#L186).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The result of run `expect(screen.getByRole("button", { name: "Place Order" })).toBeEnabled`.

**Steps:**

1. Run `expect(screen.getByRole("button", { name: "Place Order" })).toBeEnabled`.

#### `unnamed function at line 190 column 17`

Source: [line 190](../ui/src/verification/OrderWorkbench.test.tsx#L190).

**Inputs:** No supplied values; uses surrounding settings or state where needed.

**Output:** The result of run `expect(screen.getByRole("dialog")).toBeInTheDocument`.

**Steps:**

1. Run `expect(screen.getByRole("dialog")).toBeInTheDocument`.

### `ui/src/verification/OrderWorkbench.tsx`

[Open file](../ui/src/verification/OrderWorkbench.tsx)

#### `OrderWorkbench`

The last submission in the verification snapshot supplies the default client ID. The search field accepts client or exchange IDs. A query or order link pins the matching request during refresh. Clearing it restores automatic following. Sent, In the Exchange and Returned retain the evidence, technical details and verification outcome in independently scrolling cards.

### `ui/src/shared/components/SimulationClock.tsx`

[SimulationClock](../ui/src/shared/components/SimulationClock.tsx) presents simulation status and IST from existing snapshots on Orders and Trace. FIX uses its own connection indicator alongside the market time. The component does not start another poll.

### `ui/tsconfig.json`

[Open file](../ui/tsconfig.json)

Settings or presentation for tsconfig.

No handwritten classes or functions.

### `ui/vite.config.ts`

[Open file](../ui/vite.config.ts)

No handwritten functions. This file defines data, choices or settings.

### `ui/vitest.config.ts`

[Open file](../ui/vitest.config.ts)

No handwritten functions. This file defines data, choices or settings.
