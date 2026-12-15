# Backend data structures, explained

A data structure is a way to organize information so the program can find, change or send it. This guide covers the structures owned or directly used by the Java and Python backend, including the small tools that start and test it. It does not inventory the private internals of installed third-party libraries.

Names in backticks match the source. The explanations describe why a structure fits its use here; they are not promises that one structure is always faster or better than every alternative.

## The basic building blocks

| Term in code | Plain meaning | Why it is used here | Example |
| --- | --- | --- | --- |
| Array, written `[]` | Numbered slots in a row | A known position can be read directly; capacity can be reserved before trading | Slot 12 holds the price level for a particular allowed price |
| `List`, `ArrayList`, Python list | An ordered collection that can grow | Preserve history or the intended order of work | TWAP pieces remain in planned time order |
| `Map`, `HashMap`, Python dict | A lookup from a key to a value | Find one record by its name or ID without scanning everything | Order ID 42 finds that order's latest state |
| `LinkedHashMap` | A lookup that also remembers insertion order | Return results in a predictable arrival order | Saved algorithm runs appear in the order they were created |
| `TreeMap` | A lookup whose keys stay sorted | Read values in key order | Time-based or price-based records can be walked in order |
| `Set`, `HashSet`, Python set | A collection with no repeated entries | Check membership and prevent double counting | Remember a trade ID so two participant reports count as one trade |
| `LinkedHashSet` | Unique values in insertion order | Keep an identity list stable while removing duplicates | Several request aliases point to the same exchange order |
| Queue, `ArrayDeque` | A waiting line, with access at its ends | Process work or replies in the intended order | Several attempts sharing an identity wait for their first response |
| Heap | A collection that keeps the next priority item easy to reach | Quickly find the next stop trigger without sorting all waiting triggers each time | A rising-price trigger at 101 becomes eligible before one at 105 |
| Linked list | Each item remembers its neighbors | Remove a known waiting order without searching the entire price level | Cancel the middle order at 100 rupees while preserving earlier orders |
| Pool | A prepared supply of reusable objects | Avoid repeatedly creating temporary objects during matching | A finished order releases its active slot for the next order |
| Record or data class | A named bundle of related fields | Keep one fact or request together with clear field names | A candle contains its time, opening/high/low/closing prices and volume |
| Enum | A fixed list of named choices | Avoid arbitrary strings for known states | Buy/Sell, order status or a processing step |
| Buffer | A block of bytes, the small units used to store data | Agree exactly where each message field belongs | One order command stores quantity at a known position |
| Memory-mapped file | A file exposed as a shared memory area | Let separate local processes read and write agreed run data | The control service publishes the simulated clock for the engine |
| Ring buffer | A fixed-size message queue whose positions wrap around | Reuse bounded storage while a producer and consumer advance | Gateway order commands travel to the engine in order |
| Broadcast buffer | One event area read independently by multiple readers | Share exchange events without making one reader consume another's copy | Market-data and the gateway both read a fill event |
| Snapshot | A detached copy of values at a point in time | Give a reader a stable answer while the owner continues working | Verification reads an order's quantities and queue position |
| Concurrent collection | A collection designed for access from different workers | Coordinate connection callbacks and service work safely | A live-connection lookup is read while connections open or close |
| Atomic value | A value updated as one indivisible action | Share a counter or flag without a partially completed update | A worker can signal that shutdown has begun |
| Future / promise | A placeholder for a result that will arrive later | Associate an eventual reply with the request waiting for it | An order waits for its matching execution report |
| Executor | A managed worker or group of workers with a work queue | Keep repeated or waiting work under one owner | The TWAP scheduler checks due work periodically |
| JSON object / `JsonNode` | Named values read from or written to a message | Handle service replies and settings with optional fields | A trading-context reply contains instruments and clock values |
| `BigDecimal`, Python `Decimal` | A decimal number that keeps decimal precision | Avoid small binary rounding changes in money values | 100.05 rupees becomes exactly 10,005 paise |
| Whole-number price and quantity | Integer counts rather than approximate fractions | Keep allowed price steps, batches and accounting exact | A five-paise tick is stored as 5 |
| Tuple | A fixed ordered group of values | Carry a short result without repeatedly inventing a new class | A Python helper returns a process and its associated log |
| Data frame | A labeled table supplied by the download library | Read provider time rows and price columns before normalization | Yahoo candle columns are turned into simulator candle records |

A one-writer/one-reader queue has exactly one producer and one consumer. That ownership is part of the design, not merely a comment: sending from extra writers would require a different coordination rule. The exchange also has one owner for its order book. Read-only screen and verification work must obtain a view from that owner rather than altering its data.

## The matching engine's main structures

### `OrderBook`: one instrument's market

Each selected instrument gets an independent `OrderBook`. It groups buy and sell price ladders, two trigger heaps, the latest and opening traded prices, total traded volume and the trade-value accumulator. This keeps TCS activity separate from RELIANCE activity. A new trade updates the traded references once, even though two participants may receive reports.

### `PriceLadder`: a slot for each allowed price

The ladder uses an array indexed by the difference between the price and the lowest reserved price, divided by the allowed price step. With a lower boundary of 100 rupees and a five-paise step, 100.10 rupees belongs two slots above the start. The ladder remembers the best populated slot. A buy ladder favors higher prices; a sell ladder favors lower prices.

This trades memory for direct price access. The supported range must be reserved and bounded: the constructor rejects invalid or excessive ranges. Empty levels do not require a live `PriceLevel` object until one is borrowed from the pool.

### `PriceLevel` and `BookOrderPosition`: the waiting line at a price

A `PriceLevel` stores its price, total visible quantity, order count and the first and last waiting positions. Each `BookOrderPosition` points to its previous and next neighbor and its level. This is called an intrusive linked list: the links are inside the order position itself, rather than separate wrapper objects.

If A arrived before B at the same price, A is at the front. Canceling B changes its neighbors' links without searching all earlier orders. An iceberg order shows only part of its remaining quantity; replenishment follows the implemented waiting-order rules rather than treating all hidden quantity as first in line.

### `ActiveOrderPool` and `PriceLevelPool`: reuse active storage

These reserve arrays of objects plus arrays of free indexes. Taking a slot removes an available index; returning it makes that index reusable. This avoids repeatedly creating short-lived objects during matching. Pool exhaustion is handled as a bounded-capacity condition, not by silently overwriting an active order.

The active position is distinct from `OrderRecord`. Reusing an active slot must not erase the finished order's history.

### `OrderRecord` and `OrderHistoryRepository`: remember the whole journey

`OrderRecord` keeps identity, requested and traded quantities, prices, state and rule choices for the run. The repository retains records after their active positions are released.

Its identity lookup uses parallel arrays: request keys, session IDs, record positions and occupied flags. A calculated starting slot is checked, then later slots are tried when different keys initially land in the same place. This is open addressing. The session is part of the key, so identical client IDs on different connections are not confused. The table does not discard old history when full.

### `StopTriggerHeap`: find the next trigger

Two heaps hold orders waiting for rising or falling traded prices. Each waiting position remembers its heap index, which allows cancellation or adjustment without a full search. Ordering uses trigger price and arrival priority. A heap's next eligible item is easy to read, while insertion and removal move through only a chain of parent/child positions. The often-used notation `O(log n)` means that this chain grows slowly as the number of items grows; it is not a fixed time guarantee.

### `TradeValueAccumulator`: exact totals over many trades

A large total of price multiplied by quantity can exceed a normal whole-number field. The accumulator keeps the wider running value needed for the implemented accounting. This avoids allowing ordinary overflow to corrupt the average price. For example, many large fills can have a valid individual price and quantity but an enormous combined trade value.

### `OrderProcessingContext` and `OrderWorkflow`: reusable work and chosen rules

The context holds the current command, order, instrument, clock, selected behaviors and completion flags. It is reused. A behavior must not save it for later, because the next order will overwrite it.

A workflow stores the behaviors chosen from configuration and applies them in the defined order. The compiler checks missing names and competing exclusive roles at startup. This turns repeated rule selection into a prepared plan, rather than rereading settings for every order.

## Shared files and message layouts

`SharedMemoryLayout` names and sizes the run files. `clock.dat` holds time and run state. `instruments.dat` holds fixed-size instrument entries. The control, anchor, ambient and gateway pipes separate different command sources. `events_broadcast.dat` carries results to independent readers. The initializer creates the agreed layout; the connection class opens and checks it.

The `*Codec` files specify positions and number formats for commands, depth, order history and execution events. A codec is simply the code that writes and reads those fields. Little endian means the least significant byte of a number is stored first; both writer and reader must agree. A layout version helps reject incompatible files instead of reading them as believable but incorrect values.

`ExecutionEvent` groups one exchange result. Its order ID, execution report ID and trade ID have different jobs. The order ID follows the order, the execution report ID follows one result, and the trade ID allows the two sides of one trade to be counted once. `DepthSnapshot` groups the visible buy and sell levels at an observation time.

## Histories, connections and schedules

The market-data service keeps maps for current orders and metadata, lists for chronological reports and raw messages, and sets of order IDs for request aliases. This supports both a current table and a complete order trail. Cancel/status messages merge with retained descriptive fields; a new or replacement description starts a fresh set of applicable fields so an old stop or limit price cannot leak into a changed order.

The gateway groups request attempts by connection and client identity and uses waiting lines for attempts that share an identity. This matters when a duplicate request is rejected: its rejection must echo its own fields while later passive fills still describe the admitted request.

The trading service's `Job` groups the parent total, planned `Slice` records, submitted child IDs, next position, run ID, submitted quantity and state. The list of slices gives the intended order; the next position prevents a repeated clock check from sending the same slice twice. The submitted total enforces the budget. For 175 shares and a batch size of 25, pieces of 75, 50 and 50 fit exactly.

Verification combines request records, received-field maps, futures for pending results and detached exchange views. It keeps the connection name separate from the client ID and compares evidence from the correct run. A report that merely looks successful is not sufficient if exchange quantities disagree.

Simulation control uses instrument and historical-candle records, per-instrument settings, clock state and background-trader work. CSV rows and downloaded provider tables are validated before they become the simulator's accepted history. Export code streams rows to a spreadsheet so it need not keep the entire finished workbook as screen data.

## Exact backend inventory

The following inventory lists each named backend definition and every declared stored field, then collection-shaped local values and Python containers. A service class can contain both business data and references to helpers; these are labeled by their declared shape. Simple numbers and flags are included inside their owning definitions. Library internals are outside this inventory, but each library collection shape used by this source is explained above or alongside its occurrence.



### `exchange/common/src/main/java/com/replayexchange/common/codec/ControlCommandCodec.java`

[Open source](../exchange/common/src/main/java/com/replayexchange/common/codec/ControlCommandCodec.java)

#### `ControlCommandCodec`

A named owner of related data and actions. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `LENGTH` | `int` | A number recording length. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `START` | `int` | A number recording start. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `HALT` | `int` | A number recording halt. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `RESUME` | `int` | A number recording resume. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `END_OF_DAY` | `int` | A number recording end of day. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `WIDEN_BAND` | `int` | A number recording widen band. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `RESET` | `int` | A number recording reset. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `WIRE_ORDER` | `ByteOrder` | A named ByteOrder value or helper for wire order. Grouping it here keeps this owner's related work together. |

Use-case: keep `LENGTH`, `START`, `HALT`, `RESUME` together while control command codec carries out its responsibility.


### `exchange/common/src/main/java/com/replayexchange/common/codec/DepthCodec.java`

[Open source](../exchange/common/src/main/java/com/replayexchange/common/codec/DepthCodec.java)

#### `DepthCodec`

A named owner of related data and actions. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `TYPE` | `int` | A number recording type. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `LENGTH` | `int` | A number recording length. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |

Use-case: keep `TYPE`, `LENGTH` together while depth codec carries out its responsibility.


### `exchange/common/src/main/java/com/replayexchange/common/codec/ExecutionEventCodec.java`

[Open source](../exchange/common/src/main/java/com/replayexchange/common/codec/ExecutionEventCodec.java)

#### `ExecutionEventCodec`

A named owner of related data and actions. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `LENGTH` | `int` | A number recording length. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `ORDER` | `int` | A number recording order. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `TRADE` | `int` | A number recording trade. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `WARNING` | `int` | A number recording warning. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `CONTROL_ACK` | `int` | A number recording control ack. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `HEARTBEAT` | `int` | A number recording heartbeat. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `RESET` | `int` | A number recording reset. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `CANCEL_REJECT` | `int` | A number recording cancel reject. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `WIRE_ORDER` | `ByteOrder` | A named ByteOrder value or helper for wire order. Grouping it here keeps this owner's related work together. |

Use-case: keep `LENGTH`, `ORDER`, `TRADE`, `WARNING` together while execution event codec carries out its responsibility.


### `exchange/common/src/main/java/com/replayexchange/common/codec/ExecutionInstructions.java`

[Open source](../exchange/common/src/main/java/com/replayexchange/common/codec/ExecutionInstructions.java)

#### `ExecutionInstructions`

A named owner of related data and actions. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `CHARACTERS` | `String` | Text or a single character naming characters. |

Use-case: keep `CHARACTERS` together while execution instructions carries out its responsibility.


### `exchange/common/src/main/java/com/replayexchange/common/codec/OptionalOrderFields.java`

[Open source](../exchange/common/src/main/java/com/replayexchange/common/codec/OptionalOrderFields.java)

#### `OptionalOrderFields`

A named owner of related data and actions. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `PRICE` | `long` | A number recording price. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `STOP` | `long` | A number recording stop. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `MAX_FLOOR` | `long` | A number recording max floor. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `MIN_QTY` | `long` | A number recording min qty. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `EXPIRY` | `long` | A number recording expiry. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `PEG_OFFSET` | `long` | A number recording peg offset. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |

Use-case: keep `PRICE`, `STOP`, `MAX_FLOOR`, `MIN_QTY` together while optional order fields carries out its responsibility.


### `exchange/common/src/main/java/com/replayexchange/common/codec/OrderCommandCodec.java`

[Open source](../exchange/common/src/main/java/com/replayexchange/common/codec/OrderCommandCodec.java)

#### `OrderCommandCodec`

A named owner of related data and actions. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `LENGTH` | `int` | A number recording length. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `NEW` | `int` | A number recording new. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `CANCEL` | `int` | A number recording cancel. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `REPLACE` | `int` | A number recording replace. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `STATUS` | `int` | A number recording status. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `SESSION_DROPPED` | `int` | A number recording session dropped. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `DONT_KNOW_TRADE` | `int` | A number recording dont know trade. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `WIRE_ORDER` | `ByteOrder` | A named ByteOrder value or helper for wire order. Grouping it here keeps this owner's related work together. |

Use-case: keep `LENGTH`, `NEW`, `CANCEL`, `REPLACE` together while order command codec carries out its responsibility.


### `exchange/common/src/main/java/com/replayexchange/common/codec/OrderCommandMapper.java`

[Open source](../exchange/common/src/main/java/com/replayexchange/common/codec/OrderCommandMapper.java)

#### `OrderCommandMapper`

A named owner of related data and actions. Its functions are described in the blueprint.

No stored fields are declared here. This definition supplies behavior or a contract rather than another persistent collection.

Use-case: choose or call the order command mapper behavior without storing a separate copy of order history here.

Temporary grouped values used by its functions:

- `OrderCommandMapper.optional` (line 37, `int[]`): Numbered slots for optional. Direct positions and a bounded layout make repeated access predictable. It exists for the current operation, rather than defining a new shared service.
- `OrderCommandMapper.bits` (line 38, `long[]`): Numbered slots for bits. Direct positions and a bounded layout make repeated access predictable. It exists for the current operation, rather than defining a new shared service.

### `exchange/common/src/main/java/com/replayexchange/common/codec/OrderHistoryCodec.java`

[Open source](../exchange/common/src/main/java/com/replayexchange/common/codec/OrderHistoryCodec.java)

#### `OrderHistoryCodec`

A named owner of related data and actions. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `TYPE` | `int` | A number recording type. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `MAX_BYTES` | `int` | A number recording max bytes. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |

Use-case: keep `TYPE`, `MAX_BYTES` together while order history codec carries out its responsibility.

Temporary grouped values used by its functions:

- `OrderHistoryCodec.bytes` (line 23, `byte[]`): Numbered slots for bytes. Direct positions and a bounded layout make repeated access predictable. It exists for the current operation, rather than defining a new shared service.

### `exchange/common/src/main/java/com/replayexchange/common/config/ConfigurationFiles.java`

[Open source](../exchange/common/src/main/java/com/replayexchange/common/config/ConfigurationFiles.java)

#### `ConfigurationFiles`

A named owner of related data and actions. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `directory` | `Path` | A named Path value or helper for directory. Grouping it here keeps this owner's related work together. |
| `mapper` | `ObjectMapper` | A key-to-value lookup for mapper. |

Use-case: keep `directory`, `mapper` together while configuration files carries out its responsibility.


### `exchange/common/src/main/java/com/replayexchange/common/config/SharedMemoryPaths.java`

[Open source](../exchange/common/src/main/java/com/replayexchange/common/config/SharedMemoryPaths.java)

#### `SharedMemoryPaths`

A named bundle of data. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `directory` | `Path` | A named Path value or helper for directory. Grouping it here keeps this owner's related work together. |

Use-case: keep `directory` together while shared memory paths carries out its responsibility.


### `exchange/common/src/main/java/com/replayexchange/common/enums/ExecutionType.java`

[Open source](../exchange/common/src/main/java/com/replayexchange/common/enums/ExecutionType.java)

#### `ExecutionType`

A fixed list of choices. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `NEW` | `named choice` | A named named choice value or helper for new. Grouping it here keeps this owner's related work together. |
| `TRADE` | `named choice` | A named named choice value or helper for trade. Grouping it here keeps this owner's related work together. |
| `CANCELED` | `named choice` | A named named choice value or helper for canceled. Grouping it here keeps this owner's related work together. |
| `REPLACED` | `named choice` | A named named choice value or helper for replaced. Grouping it here keeps this owner's related work together. |
| `REJECTED` | `named choice` | A named named choice value or helper for rejected. Grouping it here keeps this owner's related work together. |
| `EXPIRED` | `named choice` | A named named choice value or helper for expired. Grouping it here keeps this owner's related work together. |
| `RESTATED` | `named choice` | A named named choice value or helper for restated. Grouping it here keeps this owner's related work together. |
| `STATUS` | `named choice` | A named named choice value or helper for status. Grouping it here keeps this owner's related work together. |

Use-case: keep `NEW`, `TRADE`, `CANCELED`, `REPLACED` together while execution type carries out its responsibility.


### `exchange/common/src/main/java/com/replayexchange/common/enums/FixVersion.java`

[Open source](../exchange/common/src/main/java/com/replayexchange/common/enums/FixVersion.java)

#### `FixVersion`

A fixed list of choices. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `FIX42` | `named choice` | A named named choice value or helper for fix42. Grouping it here keeps this owner's related work together. |
| `FIX44` | `named choice` | A named named choice value or helper for fix44. Grouping it here keeps this owner's related work together. |

Use-case: keep `FIX42`, `FIX44` together while fix version carries out its responsibility.


### `exchange/common/src/main/java/com/replayexchange/common/enums/MarketEventKind.java`

[Open source](../exchange/common/src/main/java/com/replayexchange/common/enums/MarketEventKind.java)

#### `MarketEventKind`

A fixed list of choices. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `CIRCUIT_UP` | `named choice` | A named named choice value or helper for Upper Circuit. Grouping it here keeps this owner's related work together. |
| `CIRCUIT_DOWN` | `named choice` | A named named choice value or helper for Lower Circuit. Grouping it here keeps this owner's related work together. |
| `RALLY` | `named choice` | A named named choice value or helper for rally. Grouping it here keeps this owner's related work together. |
| `CRASH` | `named choice` | A named named choice value or helper for crash. Grouping it here keeps this owner's related work together. |

Use-case: keep `CIRCUIT_UP`, `CIRCUIT_DOWN`, `RALLY`, `CRASH` together while market event kind carries out its responsibility.


### `exchange/common/src/main/java/com/replayexchange/common/enums/OrderStatus.java`

[Open source](../exchange/common/src/main/java/com/replayexchange/common/enums/OrderStatus.java)

#### `OrderStatus`

A fixed list of choices. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `NEW` | `named choice` | A named named choice value or helper for new. Grouping it here keeps this owner's related work together. |
| `PARTIALLY_FILLED` | `named choice` | A named named choice value or helper for partially filled. Grouping it here keeps this owner's related work together. |
| `FILLED` | `named choice` | A named named choice value or helper for filled. Grouping it here keeps this owner's related work together. |
| `DONE_FOR_DAY` | `named choice` | A named named choice value or helper for done for day. Grouping it here keeps this owner's related work together. |
| `CANCELED` | `named choice` | A named named choice value or helper for canceled. Grouping it here keeps this owner's related work together. |
| `REPLACED` | `named choice` | A named named choice value or helper for replaced. Grouping it here keeps this owner's related work together. |
| `PENDING_CANCEL` | `named choice` | A named named choice value or helper for pending cancel. Grouping it here keeps this owner's related work together. |
| `STOPPED` | `named choice` | A named named choice value or helper for stopped. Grouping it here keeps this owner's related work together. |
| `REJECTED` | `named choice` | A named named choice value or helper for rejected. Grouping it here keeps this owner's related work together. |
| `SUSPENDED` | `named choice` | A named named choice value or helper for suspended. Grouping it here keeps this owner's related work together. |
| `PENDING_NEW` | `named choice` | A named named choice value or helper for pending new. Grouping it here keeps this owner's related work together. |
| `CALCULATED` | `named choice` | A named named choice value or helper for calculated. Grouping it here keeps this owner's related work together. |
| `EXPIRED` | `named choice` | A named named choice value or helper for expired. Grouping it here keeps this owner's related work together. |
| `ACCEPTED_FOR_BIDDING` | `named choice` | A named named choice value or helper for accepted for bidding. Grouping it here keeps this owner's related work together. |
| `PENDING_REPLACE` | `named choice` | A named named choice value or helper for pending replace. Grouping it here keeps this owner's related work together. |

Use-case: keep `NEW`, `PARTIALLY_FILLED`, `FILLED`, `DONE_FOR_DAY` together while order status carries out its responsibility.


### `exchange/common/src/main/java/com/replayexchange/common/enums/OrderType.java`

[Open source](../exchange/common/src/main/java/com/replayexchange/common/enums/OrderType.java)

#### `OrderType`

A fixed list of choices. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `MARKET` | `named choice` | A named named choice value or helper for market. Grouping it here keeps this owner's related work together. |
| `LIMIT` | `named choice` | A named named choice value or helper for limit. Grouping it here keeps this owner's related work together. |
| `STOP` | `named choice` | A named named choice value or helper for stop. Grouping it here keeps this owner's related work together. |
| `STOP_LIMIT` | `named choice` | A named named choice value or helper for stop limit. Grouping it here keeps this owner's related work together. |
| `LIMIT_OR_BETTER` | `named choice` | A named named choice value or helper for limit or better. Grouping it here keeps this owner's related work together. |
| `MIT` | `named choice` | A named named choice value or helper for mit. Grouping it here keeps this owner's related work together. |
| `MARKET_TO_LIMIT` | `named choice` | A named named choice value or helper for market to limit. Grouping it here keeps this owner's related work together. |
| `PEGGED` | `named choice` | A named named choice value or helper for pegged. Grouping it here keeps this owner's related work together. |

Use-case: keep `MARKET`, `LIMIT`, `STOP`, `STOP_LIMIT` together while order type carries out its responsibility.


### `exchange/common/src/main/java/com/replayexchange/common/enums/Phase.java`

[Open source](../exchange/common/src/main/java/com/replayexchange/common/enums/Phase.java)

#### `Phase`

A fixed list of choices. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `IDLE` | `named choice` | A named named choice value or helper for idle. Grouping it here keeps this owner's related work together. |
| `CONTINUOUS` | `named choice` | A named named choice value or helper for continuous. Grouping it here keeps this owner's related work together. |
| `ENDED` | `named choice` | A named named choice value or helper for ended. Grouping it here keeps this owner's related work together. |
| `PRE_OPEN` | `named choice` | A named named choice value or helper for pre open. Grouping it here keeps this owner's related work together. |
| `CLOSING_AUCTION` | `named choice` | A named named choice value or helper for closing auction. Grouping it here keeps this owner's related work together. |
| `POST_CLOSE` | `named choice` | A named named choice value or helper for post close. Grouping it here keeps this owner's related work together. |

Use-case: keep `IDLE`, `CONTINUOUS`, `ENDED`, `PRE_OPEN` together while phase carries out its responsibility.


### `exchange/common/src/main/java/com/replayexchange/common/enums/RejectReason.java`

[Open source](../exchange/common/src/main/java/com/replayexchange/common/enums/RejectReason.java)

#### `RejectReason`

A fixed list of choices. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `EXCHANGE_OPTION` | `named choice` | A named named choice value or helper for exchange option. Grouping it here keeps this owner's related work together. |
| `UNKNOWN_SYMBOL` | `named choice` | A named named choice value or helper for unknown symbol. Grouping it here keeps this owner's related work together. |
| `EXCHANGE_CLOSED` | `named choice` | A named named choice value or helper for exchange closed. Grouping it here keeps this owner's related work together. |
| `LIMIT_EXCEEDED` | `named choice` | A named named choice value or helper for limit exceeded. Grouping it here keeps this owner's related work together. |
| `TOO_LATE` | `named choice` | A named named choice value or helper for too late. Grouping it here keeps this owner's related work together. |
| `UNKNOWN_ORDER` | `named choice` | A named named choice value or helper for unknown order. Grouping it here keeps this owner's related work together. |
| `DUPLICATE_ORDER` | `named choice` | A named named choice value or helper for duplicate order. Grouping it here keeps this owner's related work together. |
| `UNSUPPORTED` | `named choice` | A named named choice value or helper for unsupported. Grouping it here keeps this owner's related work together. |
| `INCORRECT_QUANTITY` | `named choice` | A named named choice value or helper for incorrect quantity. Grouping it here keeps this owner's related work together. |
| `UNKNOWN_ACCOUNT` | `named choice` | A named named choice value or helper for unknown account. Grouping it here keeps this owner's related work together. |
| `OTHER` | `named choice` | A named named choice value or helper for other. Grouping it here keeps this owner's related work together. |

Use-case: keep `EXCHANGE_OPTION`, `UNKNOWN_SYMBOL`, `EXCHANGE_CLOSED`, `LIMIT_EXCEEDED` together while reject reason carries out its responsibility.


### `exchange/common/src/main/java/com/replayexchange/common/enums/Segment.java`

[Open source](../exchange/common/src/main/java/com/replayexchange/common/enums/Segment.java)

#### `Segment`

A fixed list of choices. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `CASH` | `named choice` | A named named choice value or helper for cash. Grouping it here keeps this owner's related work together. |
| `FUT` | `named choice` | A named named choice value or helper for fut. Grouping it here keeps this owner's related work together. |
| `OPT` | `named choice` | A named named choice value or helper for opt. Grouping it here keeps this owner's related work together. |

Use-case: keep `CASH`, `FUT`, `OPT` together while segment carries out its responsibility.


### `exchange/common/src/main/java/com/replayexchange/common/enums/Side.java`

[Open source](../exchange/common/src/main/java/com/replayexchange/common/enums/Side.java)

#### `Side`

A fixed list of choices. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `BUY` | `named choice` | A named named choice value or helper for buy. Grouping it here keeps this owner's related work together. |
| `SELL` | `named choice` | A named named choice value or helper for sell. Grouping it here keeps this owner's related work together. |

Use-case: keep `BUY`, `SELL` together while side carries out its responsibility.


### `exchange/common/src/main/java/com/replayexchange/common/enums/TimeInForce.java`

[Open source](../exchange/common/src/main/java/com/replayexchange/common/enums/TimeInForce.java)

#### `TimeInForce`

A fixed list of choices. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `DAY` | `named choice` | A named named choice value or helper for day. Grouping it here keeps this owner's related work together. |
| `GTC` | `named choice` | A named named choice value or helper for gtc. Grouping it here keeps this owner's related work together. |
| `IOC` | `named choice` | A named named choice value or helper for ioc. Grouping it here keeps this owner's related work together. |
| `FOK` | `named choice` | A named named choice value or helper for fok. Grouping it here keeps this owner's related work together. |
| `GTD` | `named choice` | A named named choice value or helper for gtd. Grouping it here keeps this owner's related work together. |

Use-case: keep `DAY`, `GTC`, `IOC`, `FOK` together while time in force carries out its responsibility.


### `exchange/common/src/main/java/com/replayexchange/common/model/DepthSnapshot.java`

[Open source](../exchange/common/src/main/java/com/replayexchange/common/model/DepthSnapshot.java)

#### `DepthSnapshot`

A named bundle of data. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `instrumentIdx` | `int` | A number recording instrument idx. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `simTimeMs` | `long` | A number recording sim time ms. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `sequence` | `long` | A number recording sequence. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `bids` | `List<Level>` | An ordered collection for bids. |
| `asks` | `List<Level>` | An ordered collection for asks. |

Use-case: keep `instrumentIdx`, `simTimeMs`, `sequence`, `bids` together while depth snapshot carries out its responsibility.

#### `Level`

A named bundle of data. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `price` | `long` | A number recording price. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `quantity` | `long` | A number recording quantity. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `orders` | `int` | A number recording orders. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |

Use-case: keep `price`, `quantity`, `orders` together while level carries out its responsibility.

Temporary grouped values used by its functions:

- `DepthSnapshot.levels` (line 37, `List<Level>`): An ordered collection for levels. It exists for the current operation, rather than defining a new shared service.

### `exchange/common/src/main/java/com/replayexchange/common/model/ExecutionEvent.java`

[Open source](../exchange/common/src/main/java/com/replayexchange/common/model/ExecutionEvent.java)

#### `ExecutionEvent`

A named bundle of data. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `eventType` | `int` | A number recording event type. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `sessionId` | `int` | A number recording session id. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `instrumentIdx` | `int` | A number recording instrument idx. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `execType` | `int` | A number recording exec type. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `ordStatus` | `int` | A number recording ord status. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `rejectCode` | `int` | A number recording reject code. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `orderId` | `long` | A number recording order id. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `clOrdIdHash` | `long` | A number recording cl ord id hash. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `origClOrdIdHash` | `long` | A number recording orig cl ord id hash. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `execId` | `long` | A number recording exec id. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `lastQty` | `long` | A number recording last qty. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `lastPx` | `long` | A number recording last px. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `cumQty` | `long` | A number recording cum qty. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `leavesQty` | `long` | A number recording leaves qty. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `avgPx` | `long` | A number recording avg px. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `simTimeMs` | `long` | A number recording sim time ms. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `sequence` | `long` | A number recording sequence. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `tradeId` | `long` | A number recording trade id. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |

Use-case: keep `eventType`, `sessionId`, `instrumentIdx`, `execType` together while execution event carries out its responsibility.


### `exchange/common/src/main/java/com/replayexchange/common/repository/sharedmemory/EventReader.java`

[Open source](../exchange/common/src/main/java/com/replayexchange/common/repository/sharedmemory/EventReader.java)

#### `EventReader`

A named owner of related data and actions. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `receiver` | `CopyBroadcastReceiver` | A named CopyBroadcastReceiver value or helper for receiver. Grouping it here keeps this owner's related work together. |
| `failure` | `String` | Text or a single character naming failure. |

Use-case: keep `receiver`, `failure` together while event reader carries out its responsibility.


### `exchange/common/src/main/java/com/replayexchange/common/repository/sharedmemory/SharedClockView.java`

[Open source](../exchange/common/src/main/java/com/replayexchange/common/repository/sharedmemory/SharedClockView.java)

#### `SharedClockView`

A named owner of related data and actions. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `buffer` | `UnsafeBuffer` | A block of message storage for buffer. |

Use-case: keep `buffer` together while shared clock view carries out its responsibility.

#### `Snapshot`

A named bundle of data. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `simTime` | `long` | A number recording sim time. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `isFrozen` | `boolean` | A yes/no flag for is frozen. |
| `phase` | `int` | A number recording phase. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `windowStart` | `long` | A number recording window start. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `windowEnd` | `long` | A number recording window end. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `intervalMs` | `long` | A number recording interval ms. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |

Use-case: keep `simTime`, `isFrozen`, `phase`, `windowStart` together while snapshot carries out its responsibility.


### `exchange/common/src/main/java/com/replayexchange/common/repository/sharedmemory/SharedInstrumentTable.java`

[Open source](../exchange/common/src/main/java/com/replayexchange/common/repository/sharedmemory/SharedInstrumentTable.java)

#### `SharedInstrumentTable`

A named owner of related data and actions. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `buffer` | `UnsafeBuffer` | A block of message storage for buffer. |

Use-case: keep `buffer` together while shared instrument table carries out its responsibility.


### `exchange/common/src/main/java/com/replayexchange/common/repository/sharedmemory/SharedMemoryConnection.java`

[Open source](../exchange/common/src/main/java/com/replayexchange/common/repository/sharedmemory/SharedMemoryConnection.java)

#### `SharedMemoryConnection`

A named owner of related data and actions. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `mappingsByName` | `Map<String, MappedByteBuffer>` | A key-to-value lookup for mappings by name. |
| `leaseChannel` | `FileChannel` | A named FileChannel value or helper for lease channel. Grouping it here keeps this owner's related work together. |
| `leaseLock` | `FileLock` | A named FileLock value or helper for lease lock. Grouping it here keeps this owner's related work together. |

Use-case: keep `mappingsByName`, `leaseChannel`, `leaseLock` together while shared memory connection carries out its responsibility.


### `exchange/common/src/main/java/com/replayexchange/common/repository/sharedmemory/SharedMemoryInitializer.java`

[Open source](../exchange/common/src/main/java/com/replayexchange/common/repository/sharedmemory/SharedMemoryInitializer.java)

#### `SharedMemoryInitializer`

A named owner of related data and actions. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `leaseChannel` | `FileChannel` | A named FileChannel value or helper for lease channel. Grouping it here keeps this owner's related work together. |
| `leaseLock` | `FileLock` | A named FileLock value or helper for lease lock. Grouping it here keeps this owner's related work together. |

Use-case: keep `leaseChannel`, `leaseLock` together while shared memory initializer carries out its responsibility.


### `exchange/common/src/main/java/com/replayexchange/common/repository/sharedmemory/SharedMemoryLayout.java`

[Open source](../exchange/common/src/main/java/com/replayexchange/common/repository/sharedmemory/SharedMemoryLayout.java)

#### `SharedMemoryLayout`

A named owner of related data and actions. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `VERSION` | `int` | A number recording version. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `MAX_INSTRUMENTS` | `int` | A number recording max instruments. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `MAX_SESSIONS` | `int` | A number recording max sessions. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `PRICE_SCALE` | `long` | A number recording price scale. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `CONTROL_PIPE_BYTES` | `int` | A number recording control pipe bytes. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `ANCHOR_PIPE_BYTES` | `int` | A number recording anchor pipe bytes. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `AMBIENT_PIPE_BYTES` | `int` | A number recording ambient pipe bytes. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `GATEWAY_PIPE_BYTES` | `int` | A number recording gateway pipe bytes. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `EVENT_BROADCAST_BYTES` | `int` | A number recording event broadcast bytes. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `INSTRUMENT_STRIDE_BYTES` | `int` | A number recording instrument stride bytes. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |

Use-case: keep `VERSION`, `MAX_INSTRUMENTS`, `MAX_SESSIONS`, `PRICE_SCALE` together while shared memory layout carries out its responsibility.

Temporary grouped values used by its functions:

- `SharedMemoryLayout.sizesByName` (line 27, `Map<String, Integer>`): A key-to-value lookup for sizes by name. It exists for the current operation, rather than defining a new shared service.

### `exchange/common/src/test/java/com/replayexchange/common/IpcContractTest.java`

[Open source](../exchange/common/src/test/java/com/replayexchange/common/IpcContractTest.java)

#### `IpcContractTest`

A named owner of related data and actions. This is a controlled test helper.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `directory` | `Path` | A named Path value or helper for directory. Grouping it here keeps this owner's related work together. |

Use-case: keep `directory` together while ipc contract test carries out its responsibility.

Temporary grouped values used by its functions:

- `IpcContractTest.buffer` (line 33, `UnsafeBuffer`): A block of message storage for buffer. It exists for the current operation, rather than defining a new shared service.
- `IpcContractTest.captured` (line 45, `ArrayList<ExecutionEvent>`): An ordered collection for captured. It exists for the current operation, rather than defining a new shared service.
- `IpcContractTest.buffer` (line 79, `UnsafeBuffer`): A block of message storage for buffer. It exists for the current operation, rather than defining a new shared service.

### `exchange/market-data/src/main/java/com/replayexchange/marketdata/controller/FixHistoryController.java`

[Open source](../exchange/market-data/src/main/java/com/replayexchange/marketdata/controller/FixHistoryController.java)

#### `FixHistoryController`

A named owner of related data and actions. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `orderHistoryStore` | `OrderHistoryStore` | A named OrderHistoryStore value or helper for order history store. Grouping it here keeps this owner's related work together. |
| `sessionStatusStore` | `SessionStatusStore` | A named SessionStatusStore value or helper for session status store. Grouping it here keeps this owner's related work together. |
| `engineEventTailer` | `EngineEventTailer` | A named EngineEventTailer value or helper for engine event tailer. Grouping it here keeps this owner's related work together. |

Use-case: keep `orderHistoryStore`, `sessionStatusStore`, `engineEventTailer` together while fix history controller carries out its responsibility.


### `exchange/market-data/src/main/java/com/replayexchange/marketdata/controller/websocket/ConflatedBroadcaster.java`

[Open source](../exchange/market-data/src/main/java/com/replayexchange/marketdata/controller/websocket/ConflatedBroadcaster.java)

#### `ConflatedBroadcaster`

A named owner of related data and actions. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `engineEventTailer` | `EngineEventTailer` | A named EngineEventTailer value or helper for engine event tailer. Grouping it here keeps this owner's related work together. |
| `marketWebSocketHandler` | `MarketWebSocketHandler` | A named MarketWebSocketHandler value or helper for market web socket handler. Grouping it here keeps this owner's related work together. |
| `fixWebSocketHandler` | `FixWebSocketHandler` | A named FixWebSocketHandler value or helper for fix web socket handler. Grouping it here keeps this owner's related work together. |

Use-case: keep `engineEventTailer`, `marketWebSocketHandler`, `fixWebSocketHandler` together while conflated broadcaster carries out its responsibility.


### `exchange/market-data/src/main/java/com/replayexchange/marketdata/controller/websocket/FixWebSocketHandler.java`

[Open source](../exchange/market-data/src/main/java/com/replayexchange/marketdata/controller/websocket/FixWebSocketHandler.java)

#### `FixWebSocketHandler`

A named owner of related data and actions. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `socketClients` | `SocketClients` | A named SocketClients value or helper for socket clients. Grouping it here keeps this owner's related work together. |
| `sessionStatusStore` | `SessionStatusStore` | A named SessionStatusStore value or helper for session status store. Grouping it here keeps this owner's related work together. |

Use-case: keep `socketClients`, `sessionStatusStore` together while fix web socket handler carries out its responsibility.


### `exchange/market-data/src/main/java/com/replayexchange/marketdata/controller/websocket/MarketWebSocketHandler.java`

[Open source](../exchange/market-data/src/main/java/com/replayexchange/marketdata/controller/websocket/MarketWebSocketHandler.java)

#### `MarketWebSocketHandler`

A named owner of related data and actions. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `socketClients` | `SocketClients` | A named SocketClients value or helper for socket clients. Grouping it here keeps this owner's related work together. |
| `objectMapper` | `ObjectMapper` | A key-to-value lookup for object mapper. |
| `engineEventTailer` | `EngineEventTailer` | A named EngineEventTailer value or helper for engine event tailer. Grouping it here keeps this owner's related work together. |
| `depthSnapshotStore` | `DepthSnapshotStore` | A named DepthSnapshotStore value or helper for depth snapshot store. Grouping it here keeps this owner's related work together. |
| `candleAggregator` | `CandleAggregator` | A named CandleAggregator value or helper for candle aggregator. Grouping it here keeps this owner's related work together. |

Use-case: keep `socketClients`, `objectMapper`, `engineEventTailer`, `depthSnapshotStore` together while market web socket handler carries out its responsibility.

Temporary grouped values used by its functions:

- `MarketWebSocketHandler.request` (line 66, `JsonNode`): A tree of named message fields for request. It exists for the current operation, rather than defining a new shared service.
- `MarketWebSocketHandler.symbols` (line 72, `List<String>`): An ordered collection for symbols. It exists for the current operation, rather than defining a new shared service.
- `MarketWebSocketHandler.messages` (line 118, `List<Object>`): An ordered collection for messages. It exists for the current operation, rather than defining a new shared service.
- `MarketWebSocketHandler.bids` (line 123, `collection or grouped value`): A named collection or grouped value value or helper for bids. Grouping it here keeps this owner's related work together. It exists for the current operation, rather than defining a new shared service.
- `MarketWebSocketHandler.asks` (line 127, `collection or grouped value`): A named collection or grouped value value or helper for asks. Grouping it here keeps this owner's related work together. It exists for the current operation, rather than defining a new shared service.
- `MarketWebSocketHandler.payload` (line 163, `Map<String, Object>`): A key-to-value lookup for payload. It exists for the current operation, rather than defining a new shared service.
- `MarketWebSocketHandler.payload` (line 205, `Map<String, Object>`): A key-to-value lookup for payload. It exists for the current operation, rather than defining a new shared service.

### `exchange/market-data/src/main/java/com/replayexchange/marketdata/controller/websocket/SocketClients.java`

[Open source](../exchange/market-data/src/main/java/com/replayexchange/marketdata/controller/websocket/SocketClients.java)

#### `SocketClients`

A named owner of related data and actions. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `clientsById` | `Map<String, Client>` | A key-to-value lookup for clients by id. |
| `objectMapper` | `ObjectMapper` | A key-to-value lookup for object mapper. |

Use-case: keep `clientsById`, `objectMapper` together while socket clients carries out its responsibility.

#### `Client`

A named owner of related data and actions. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `session` | `WebSocketSession` | A named WebSocketSession value or helper for session. Grouping it here keeps this owner's related work together. |
| `messages` | `ArrayBlockingQueue<String>` | A waiting line for messages. |
| `symbols` | `Set<String>` | Unique entries for symbols. |
| `writer` | `Thread` | A named Thread value or helper for writer. Grouping it here keeps this owner's related work together. |

Use-case: keep `session`, `messages`, `symbols`, `writer` together while client carries out its responsibility.

Temporary grouped values used by its functions:

- `SocketClients.json` (line 104, `String`): Text or a single character naming json. It exists for the current operation, rather than defining a new shared service.

### `exchange/market-data/src/main/java/com/replayexchange/marketdata/controller/websocket/WebSocketConfiguration.java`

[Open source](../exchange/market-data/src/main/java/com/replayexchange/marketdata/controller/websocket/WebSocketConfiguration.java)

#### `WebSocketConfiguration`

A named owner of related data and actions. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `marketWebSocketHandler` | `MarketWebSocketHandler` | A named MarketWebSocketHandler value or helper for market web socket handler. Grouping it here keeps this owner's related work together. |
| `fixWebSocketHandler` | `FixWebSocketHandler` | A named FixWebSocketHandler value or helper for fix web socket handler. Grouping it here keeps this owner's related work together. |
| `allowedOrigins` | `String[]` | Numbered slots for allowed origins. Direct positions and a bounded layout make repeated access predictable. |

Use-case: keep `marketWebSocketHandler`, `fixWebSocketHandler`, `allowedOrigins` together while web socket configuration carries out its responsibility.


### `exchange/market-data/src/main/java/com/replayexchange/marketdata/MarketDataApplication.java`

[Open source](../exchange/market-data/src/main/java/com/replayexchange/marketdata/MarketDataApplication.java)

#### `MarketDataApplication`

A named owner of related data and actions. Its functions are described in the blueprint.

No stored fields are declared here. This definition supplies behavior or a contract rather than another persistent collection.

Use-case: choose or call the market data application behavior without storing a separate copy of order history here.


### `exchange/market-data/src/main/java/com/replayexchange/marketdata/repository/CandleAggregator.java`

[Open source](../exchange/market-data/src/main/java/com/replayexchange/marketdata/repository/CandleAggregator.java)

#### `CandleAggregator`

A named owner of related data and actions. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `tradeIds` | `Set<Long>` | Unique entries for trade ids. |
| `candlesByInstrument` | `Map<Integer, NavigableMap<Long, HistoricalCandle>>` | A key-to-value lookup for candles by instrument. |
| `lastTradeByInstrument` | `Map<Integer, ExecutionEvent>` | A key-to-value lookup for last trade by instrument. |

Use-case: keep `tradeIds`, `candlesByInstrument`, `lastTradeByInstrument` together while candle aggregator carries out its responsibility.

#### `HistoricalCandle`

A named bundle of data. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `openTs` | `long` | A number recording open ts. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `o` | `long` | A number recording o. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `h` | `long` | A number recording h. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `l` | `long` | A number recording l. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `c` | `long` | A number recording c. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `v` | `long` | A number recording v. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `trades` | `long` | A number recording trades. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |

Use-case: keep `openTs`, `o`, `h`, `l` together while historical candle carries out its responsibility.

Temporary grouped values used by its functions:

- `CandleAggregator.candles` (line 38, `TreeMap<>`): A lookup kept in key order for candles. It exists for the current operation, rather than defining a new shared service.

### `exchange/market-data/src/main/java/com/replayexchange/marketdata/repository/DepthSnapshotStore.java`

[Open source](../exchange/market-data/src/main/java/com/replayexchange/marketdata/repository/DepthSnapshotStore.java)

#### `DepthSnapshotStore`

A named owner of related data and actions. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `depthsByInstrument` | `Map<Integer, DepthSnapshot>` | A key-to-value lookup for depths by instrument. |

Use-case: keep `depthsByInstrument` together while depth snapshot store carries out its responsibility.


### `exchange/market-data/src/main/java/com/replayexchange/marketdata/repository/OrderHistoryStore.java`

[Open source](../exchange/market-data/src/main/java/com/replayexchange/marketdata/repository/OrderHistoryStore.java)

#### `OrderHistoryStore`

A named owner of related data and actions. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `ordersById` | `Map<Long, ExecutionEvent>` | A key-to-value lookup for orders by id. |
| `eventsByOrderId` | `Map<Long, List<Object>>` | A key-to-value lookup for events by order id. |
| `metadataByOrderId` | `Map<Long, JsonNode>` | A key-to-value lookup for metadata by order id. |
| `orderIdsByAlias` | `Map<String, Set<Long>>` | A key-to-value lookup for order ids by alias. |
| `executions` | `List<ExecutionEvent>` | An ordered collection for executions. |
| `messages` | `List<JsonNode>` | An ordered collection for messages. |

Use-case: keep `ordersById`, `eventsByOrderId`, `metadataByOrderId`, `orderIdsByAlias` together while order history store carries out its responsibility.

#### `OrderView`

A named bundle of data. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `state` | `ExecutionEvent` | A named ExecutionEvent value or helper for state. Grouping it here keeps this owner's related work together. |
| `metadata` | `JsonNode` | A tree of named message fields for metadata. |

Use-case: keep `state`, `metadata` together while order view carries out its responsibility.

#### `Page`

A named bundle of data. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `items` | `List<T>` | An ordered collection for items. |
| `total` | `int` | A number recording total. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `offset` | `int` | A number recording offset. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `limit` | `int` | A number recording limit. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |

Use-case: keep `items`, `total`, `offset`, `limit` together while page carries out its responsibility.

Temporary grouped values used by its functions:

- `OrderHistoryStore.isDescription` (line 59, `boolean`): A yes/no flag for is description. It exists for the current operation, rather than defining a new shared service.
- `OrderHistoryStore.merged` (line 60, `collection or grouped value`): A named collection or grouped value value or helper for merged. Grouping it here keeps this owner's related work together. It exists for the current operation, rather than defining a new shared service.
- `OrderHistoryStore.rows` (line 86, `List<OrderView>`): An ordered collection for rows. It exists for the current operation, rather than defining a new shared service.
- `OrderHistoryStore.metadata` (line 88, `JsonNode`): A tree of named message fields for metadata. It exists for the current operation, rather than defining a new shared service.
- `OrderHistoryStore.ids` (line 106, `Set<Long>`): Unique entries for ids. It exists for the current operation, rather than defining a new shared service.

### `exchange/market-data/src/main/java/com/replayexchange/marketdata/repository/SessionStatusStore.java`

[Open source](../exchange/market-data/src/main/java/com/replayexchange/marketdata/repository/SessionStatusStore.java)

#### `SessionStatusStore`

A named owner of related data and actions. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `definitionsById` | `Map<Integer, JsonNode>` | A key-to-value lookup for definitions by id. |
| `telemetryById` | `Map<Integer, JsonNode>` | A key-to-value lookup for telemetry by id. |
| `orderHistoryStore` | `OrderHistoryStore` | A named OrderHistoryStore value or helper for order history store. Grouping it here keeps this owner's related work together. |

Use-case: keep `definitionsById`, `telemetryById`, `orderHistoryStore` together while session status store carries out its responsibility.

Temporary grouped values used by its functions:

- `SessionStatusStore.pairs` (line 35, `Set<String>`): Unique entries for pairs. It exists for the current operation, rather than defining a new shared service.
- `SessionStatusStore.sessions` (line 75, `List<Map<String, Object>>`): A key-to-value lookup for sessions. It exists for the current operation, rather than defining a new shared service.

### `exchange/market-data/src/main/java/com/replayexchange/marketdata/service/EngineEventTailer.java`

[Open source](../exchange/market-data/src/main/java/com/replayexchange/marketdata/service/EngineEventTailer.java)

#### `EngineEventTailer`

A named owner of related data and actions. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `shmChannel` | `SharedMemoryConnection` | A named SharedMemoryConnection value or helper for shm channel. Grouping it here keeps this owner's related work together. |
| `eventReader` | `EventReader` | A named EventReader value or helper for event reader. Grouping it here keeps this owner's related work together. |
| `sharedClockView` | `SharedClockView` | A named SharedClockView value or helper for shared clock view. Grouping it here keeps this owner's related work together. |
| `instrumentTable` | `SharedInstrumentTable` | A named SharedInstrumentTable value or helper for instrument table. Grouping it here keeps this owner's related work together. |
| `depthSnapshotStore` | `DepthSnapshotStore` | A named DepthSnapshotStore value or helper for depth snapshot store. Grouping it here keeps this owner's related work together. |
| `candleAggregator` | `CandleAggregator` | A named CandleAggregator value or helper for candle aggregator. Grouping it here keeps this owner's related work together. |
| `orderHistoryStore` | `OrderHistoryStore` | A named OrderHistoryStore value or helper for order history store. Grouping it here keeps this owner's related work together. |
| `sessionStatusStore` | `SessionStatusStore` | A named SessionStatusStore value or helper for session status store. Grouping it here keeps this owner's related work together. |
| `objectMapper` | `ObjectMapper` | A key-to-value lookup for object mapper. |
| `executor` | `ScheduledExecutorService` | A managed worker and its waiting work for executor. |
| `dirtyInstruments` | `Set<Integer>` | Unique entries for dirty instruments. |
| `deltas` | `ArrayBlockingQueue<Object>` | A waiting line for deltas. |
| `marketEventsBySymbol` | `Map<String, JsonNode>` | A key-to-value lookup for market events by symbol. |
| `dirtyEventSymbols` | `Set<String>` | Unique entries for dirty event symbols. |
| `failure` | `String` | Text or a single character naming failure. |
| `lastHeartbeat` | `long` | A number recording last heartbeat. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |

Use-case: keep `shmChannel`, `eventReader`, `sharedClockView`, `instrumentTable` together while engine event tailer carries out its responsibility.

Temporary grouped values used by its functions:

- `EngineEventTailer.metadata` (line 146, `JsonNode`): A tree of named message fields for metadata. It exists for the current operation, rather than defining a new shared service.
- `EngineEventTailer.result` (line 177, `Set<Integer>`): Unique entries for result. It exists for the current operation, rather than defining a new shared service.
- `EngineEventTailer.result` (line 189, `List<Object>`): An ordered collection for result. It exists for the current operation, rather than defining a new shared service.
- `EngineEventTailer.notifications` (line 250, `List<JsonNode>`): An ordered collection for notifications. It exists for the current operation, rather than defining a new shared service.

### `exchange/market-data/src/test/java/com/replayexchange/marketdata/ReadModelTest.java`

[Open source](../exchange/market-data/src/test/java/com/replayexchange/marketdata/ReadModelTest.java)

#### `ReadModelTest`

A named owner of related data and actions. This is a controlled test helper.

No stored fields are declared here. This definition supplies behavior or a contract rather than another persistent collection.

Use-case: choose or call the read model test behavior without storing a separate copy of order history here.

Temporary grouped values used by its functions:

- `ReadModelTest.mapper` (line 66, `ObjectMapper`): A key-to-value lookup for mapper. It exists for the current operation, rather than defining a new shared service.
- `ReadModelTest.mapper` (line 81, `ObjectMapper`): A key-to-value lookup for mapper. It exists for the current operation, rather than defining a new shared service.

### `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/config/EngineConfiguration.java`

[Open source](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/config/EngineConfiguration.java)

#### `EngineConfiguration`

A named owner of related data and actions. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `profiles` | `JsonNode` | A tree of named message fields for profiles. |
| `isAllowedByCombination` | `boolean[][][]` | Numbered slots for is allowed by combination. Direct positions and a bounded layout make repeated access predictable. |
| `versions` | `int[]` | Numbered slots for versions. Direct positions and a bounded layout make repeated access predictable. |
| `stpPolicies` | `int[]` | Numbered slots for stp policies. Direct positions and a bounded layout make repeated access predictable. |
| `accountsBySession` | `long[][]` | Numbered slots for accounts by session. Direct positions and a bounded layout make repeated access predictable. |
| `isAdminBySession` | `boolean[]` | Numbered slots for is admin by session. Direct positions and a bounded layout make repeated access predictable. |
| `modifiers` | `JsonNode` | A tree of named message fields for modifiers. |
| `supportedFlags` | `long` | A number recording supported flags. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `v44Flags` | `long` | A number recording v44 flags. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `adminFlags` | `long` | A number recording admin flags. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `pegFlags` | `long` | A number recording peg flags. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `incompatibleGroups` | `long[]` | Numbered slots for incompatible groups. Direct positions and a bounded layout make repeated access predictable. |
| `isPostOnlyAllowed` | `boolean[]` | Numbered slots for is post only allowed. Direct positions and a bounded layout make repeated access predictable. |
| `isDisclosureAllowed` | `boolean[]` | Numbered slots for is disclosure allowed. Direct positions and a bounded layout make repeated access predictable. |
| `aonExcludedTifs` | `int` | A number recording aon excluded tifs. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `minQtyExcludedTifs` | `int` | A number recording min qty excluded tifs. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `trailingExcludedTifs` | `int` | A number recording trailing excluded tifs. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `NONE` | `int` | A number recording none. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `CANCEL_NEWEST` | `int` | A number recording cancel newest. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `CANCEL_OLDEST` | `int` | A number recording cancel oldest. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `DECREMENT_AND_CANCEL` | `int` | A number recording decrement and cancel. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |

Use-case: keep `profiles`, `isAllowedByCombination`, `versions`, `stpPolicies` together while engine configuration carries out its responsibility.

Temporary grouped values used by its functions:

- `EngineConfiguration.matrix` (line 34, `JsonNode`): A tree of named message fields for matrix. It exists for the current operation, rather than defining a new shared service.
- `EngineConfiguration.flags` (line 57, `JsonNode`): A tree of named message fields for flags. It exists for the current operation, rather than defining a new shared service.
- `EngineConfiguration.names` (line 71, `Set<String>`): Unique entries for names. It exists for the current operation, rather than defining a new shared service.
- `EngineConfiguration.compIds` (line 72, `Set<String>`): Unique entries for comp ids. It exists for the current operation, rather than defining a new shared service.
- `EngineConfiguration.accountNamesById` (line 73, `Map<Long, String>`): A key-to-value lookup for account names by id. It exists for the current operation, rather than defining a new shared service.
- `EngineConfiguration.result` (line 248, `boolean[]`): Numbered slots for result. Direct positions and a bounded layout make repeated access predictable. It exists for the current operation, rather than defining a new shared service.

### `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/controller/EngineInspectionController.java`

[Open source](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/controller/EngineInspectionController.java)

#### `EngineInspectionController`

A named owner of related data and actions. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `server` | `HttpServer` | A named HttpServer value or helper for server. Grouping it here keeps this owner's related work together. |
| `executor` | `ExecutorService` | A managed worker and its waiting work for executor. |
| `mapper` | `ObjectMapper` | A key-to-value lookup for mapper. |

Use-case: keep `server`, `executor`, `mapper` together while engine inspection controller carries out its responsibility.

Temporary grouped values used by its functions:

- `EngineInspectionController.parameters` (line 34, `HashMap<String, String>`): A key-to-value lookup for parameters. It exists for the current operation, rather than defining a new shared service.
- `EngineInspectionController.pair` (line 38, `String[]`): Numbered slots for pair. Direct positions and a bounded layout make repeated access predictable. It exists for the current operation, rather than defining a new shared service.
- `EngineInspectionController.bytes` (line 69, `byte[]`): Numbered slots for bytes. Direct positions and a bounded layout make repeated access predictable. It exists for the current operation, rather than defining a new shared service.

### `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/MatchingEngineApplication.java`

[Open source](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/MatchingEngineApplication.java)

#### `MatchingEngineApplication`

A named owner of related data and actions. Its functions are described in the blueprint.

No stored fields are declared here. This definition supplies behavior or a contract rather than another persistent collection.

Use-case: choose or call the matching engine application behavior without storing a separate copy of order history here.

Temporary grouped values used by its functions:

- `MatchingEngineApplication.options` (line 33, `Map<String, String>`): A key-to-value lookup for options. It exists for the current operation, rather than defining a new shared service.
- `MatchingEngineApplication.validators` (line 51, `List<OrderValidator>`): An ordered collection for validators. It exists for the current operation, rather than defining a new shared service.
- `MatchingEngineApplication.behaviors` (line 53, `List<OrderLifecycleBehavior>`): An ordered collection for behaviors. It exists for the current operation, rather than defining a new shared service.
- `MatchingEngineApplication.instruments` (line 137, `SharedInstrumentTable`): A named SharedInstrumentTable value or helper for instruments. Grouping it here keeps this owner's related work together. It exists for the current operation, rather than defining a new shared service.
- `MatchingEngineApplication.clock` (line 141, `SharedClockView`): A named SharedClockView value or helper for clock. Grouping it here keeps this owner's related work together. It exists for the current operation, rather than defining a new shared service.
- `MatchingEngineApplication.command` (line 192, `UnsafeBuffer`): A block of message storage for command. It exists for the current operation, rather than defining a new shared service.

### `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/model/BookOrderPosition.java`

[Open source](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/model/BookOrderPosition.java)

#### `BookOrderPosition`

A named owner of related data and actions. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `poolIndex` | `int` | A number recording pool index. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `state` | `OrderRecord` | A named OrderRecord value or helper for state. Grouping it here keeps this owner's related work together. |
| `previous` | `BookOrderPosition` | A named BookOrderPosition value or helper for previous. Grouping it here keeps this owner's related work together. |
| `next` | `BookOrderPosition` | A named BookOrderPosition value or helper for next. Grouping it here keeps this owner's related work together. |
| `livePrevious` | `BookOrderPosition` | A named BookOrderPosition value or helper for live previous. Grouping it here keeps this owner's related work together. |
| `liveNext` | `BookOrderPosition` | A named BookOrderPosition value or helper for live next. Grouping it here keeps this owner's related work together. |
| `level` | `PriceLevel` | A named PriceLevel value or helper for level. Grouping it here keeps this owner's related work together. |
| `displayQty` | `long` | A number recording display qty. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `effectivePrice` | `long` | A number recording effective price. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `triggerIndex` | `int` | A number recording trigger index. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `isBuyTrigger` | `boolean` | A yes/no flag for is buy trigger. |
| `isAllocated` | `boolean` | A yes/no flag for is allocated. |

Use-case: keep `poolIndex`, `state`, `previous`, `next` together while book order position carries out its responsibility.


### `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/model/OrderBook.java`

[Open source](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/model/OrderBook.java)

#### `OrderBook`

A named owner of related data and actions. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `bids` | `PriceLadder` | A named PriceLadder value or helper for bids. Grouping it here keeps this owner's related work together. |
| `asks` | `PriceLadder` | A named PriceLadder value or helper for asks. Grouping it here keeps this owner's related work together. |
| `risingTriggers` | `StopTriggerHeap` | A named StopTriggerHeap value or helper for rising triggers. Grouping it here keeps this owner's related work together. |
| `fallingTriggers` | `StopTriggerHeap` | A named StopTriggerHeap value or helper for falling triggers. Grouping it here keeps this owner's related work together. |
| `notional` | `TradeValueAccumulator` | A named TradeValueAccumulator value or helper for notional. Grouping it here keeps this owner's related work together. |
| `tickSize` | `long` | A number recording tick size. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `lotSize` | `long` | A number recording lot size. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `lastPrice` | `long` | A number recording last price. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `openingPrice` | `long` | A number recording opening price. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `totalVolume` | `long` | A number recording total volume. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `isDirty` | `boolean` | A yes/no flag for is dirty. |

Use-case: keep `bids`, `asks`, `risingTriggers`, `fallingTriggers` together while order book carries out its responsibility.


### `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/model/OrderRecord.java`

[Open source](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/model/OrderRecord.java)

#### `OrderRecord`

A named owner of related data and actions. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `orderId` | `long` | A number recording order id. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `clOrdId` | `long` | A number recording cl ord id. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `origClOrdId` | `long` | A number recording orig cl ord id. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `quantity` | `long` | A number recording quantity. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `price` | `long` | A number recording price. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `stopPrice` | `long` | A number recording stop price. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `maxFloor` | `long` | A number recording max floor. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `minQty` | `long` | A number recording min qty. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `expiry` | `long` | A number recording expiry. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `flags` | `long` | A number recording flags. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `accountId` | `long` | A number recording account id. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `cumQty` | `long` | A number recording cum qty. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `leavesQty` | `long` | A number recording leaves qty. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `averagePrice` | `long` | A number recording average price. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `pegOffset` | `long` | A number recording peg offset. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `presenceMask` | `long` | A number recording presence mask. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `priority` | `long` | A number recording priority. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `trailingReference` | `long` | A number recording trailing reference. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `sessionId` | `int` | A number recording session id. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `instrument` | `int` | A number recording instrument. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `side` | `int` | A number recording side. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `ordType` | `int` | A number recording ord type. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `tif` | `int` | A number recording tif. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `status` | `int` | A number recording status. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `isTriggered` | `boolean` | A yes/no flag for is triggered. |
| `slot` | `BookOrderPosition` | A named BookOrderPosition value or helper for slot. Grouping it here keeps this owner's related work together. |
| `notional` | `TradeValueAccumulator` | A named TradeValueAccumulator value or helper for notional. Grouping it here keeps this owner's related work together. |

Use-case: keep `orderId`, `clOrdId`, `origClOrdId`, `quantity` together while order record carries out its responsibility.


### `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/model/PriceLadder.java`

[Open source](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/model/PriceLadder.java)

#### `PriceLadder`

A named owner of related data and actions. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `levels` | `PriceLevel[]` | Numbered slots for levels. Direct positions and a bounded layout make repeated access predictable. |
| `priceLevelPool` | `PriceLevelPool` | A named PriceLevelPool value or helper for price level pool. Grouping it here keeps this owner's related work together. |
| `basePrice` | `long` | A number recording base price. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `tickSize` | `long` | A number recording tick size. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `isBid` | `boolean` | A yes/no flag for is bid. |
| `bestIndex` | `int` | A number recording best index. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |

Use-case: keep `levels`, `priceLevelPool`, `basePrice`, `tickSize` together while price ladder carries out its responsibility.


### `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/model/PriceLevel.java`

[Open source](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/model/PriceLevel.java)

#### `PriceLevel`

A named owner of related data and actions. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `head` | `BookOrderPosition` | A named BookOrderPosition value or helper for head. Grouping it here keeps this owner's related work together. |
| `tail` | `BookOrderPosition` | A named BookOrderPosition value or helper for tail. Grouping it here keeps this owner's related work together. |
| `quantity` | `long` | A number recording quantity. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `price` | `long` | A number recording price. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `count` | `int` | A number recording count. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `index` | `int` | A number recording index. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `poolIndex` | `int` | A number recording pool index. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `ladder` | `PriceLadder` | A named PriceLadder value or helper for ladder. Grouping it here keeps this owner's related work together. |

Use-case: keep `head`, `tail`, `quantity`, `price` together while price level carries out its responsibility.


### `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/model/PriceLevelPool.java`

[Open source](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/model/PriceLevelPool.java)

#### `PriceLevelPool`

A named owner of related data and actions. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `levels` | `PriceLevel[]` | Numbered slots for levels. Direct positions and a bounded layout make repeated access predictable. |
| `freeIndices` | `int[]` | Numbered slots for free indices. Direct positions and a bounded layout make repeated access predictable. |
| `freeCount` | `int` | A number recording free count. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |

Use-case: keep `levels`, `freeIndices`, `freeCount` together while price level pool carries out its responsibility.


### `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/model/StopTriggerHeap.java`

[Open source](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/model/StopTriggerHeap.java)

#### `StopTriggerHeap`

A named owner of related data and actions. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `slots` | `BookOrderPosition[]` | Numbered slots for slots. Direct positions and a bounded layout make repeated access predictable. |
| `isRising` | `boolean` | A yes/no flag for is rising. |
| `size` | `int` | A number recording size. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |

Use-case: keep `slots`, `isRising`, `size` together while stop trigger heap carries out its responsibility.

Temporary grouped values used by its functions:

- `StopTriggerHeap.errors` (line 130, `java.util.ArrayList<String>`): An ordered collection for errors. It exists for the current operation, rather than defining a new shared service.

### `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/OrderProcessingLoop.java`

[Open source](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/OrderProcessingLoop.java)

#### `OrderProcessingLoop`

A named owner of related data and actions. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `matchingCore` | `OrderMatchingService` | A named OrderMatchingService value or helper for matching core. Grouping it here keeps this owner's related work together. |
| `clock` | `SharedClockView` | A named SharedClockView value or helper for clock. Grouping it here keeps this owner's related work together. |
| `instruments` | `SharedInstrumentTable` | A named SharedInstrumentTable value or helper for instruments. Grouping it here keeps this owner's related work together. |
| `controlPipe` | `OneToOneRingBuffer` | A block of message storage for control pipe. |
| `anchorPipe` | `OneToOneRingBuffer` | A block of message storage for anchor pipe. |
| `ambientPipe` | `OneToOneRingBuffer` | A block of message storage for ambient pipe. |
| `gatewayPipe` | `OneToOneRingBuffer` | A block of message storage for gateway pipe. |
| `transmitter` | `BroadcastTransmitter` | A named BroadcastTransmitter value or helper for transmitter. Grouping it here keeps this owner's related work together. |
| `eventSink` | `EventSink` | A named EventSink value or helper for event sink. Grouping it here keeps this owner's related work together. |
| `isRunning` | `boolean` | A yes/no flag for is running. |
| `lastClock` | `long` | A number recording last clock. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `lastHeartbeat` | `long` | A number recording last heartbeat. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `controlHandler` | `org.agrona.concurrent.MessageHandler` | A named MessageHandler value or helper for control handler. Grouping it here keeps this owner's related work together. |
| `systemHandler` | `org.agrona.concurrent.MessageHandler` | A named MessageHandler value or helper for system handler. Grouping it here keeps this owner's related work together. |
| `gatewayHandler` | `org.agrona.concurrent.MessageHandler` | A named MessageHandler value or helper for gateway handler. Grouping it here keeps this owner's related work together. |

Use-case: keep `matchingCore`, `clock`, `instruments`, `controlPipe` together while order processing loop carries out its responsibility.


### `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/repository/ActiveOrderPool.java`

[Open source](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/repository/ActiveOrderPool.java)

#### `ActiveOrderPool`

A named owner of related data and actions. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `slots` | `BookOrderPosition[]` | Numbered slots for slots. Direct positions and a bounded layout make repeated access predictable. |
| `freeIndices` | `int[]` | Numbered slots for free indices. Direct positions and a bounded layout make repeated access predictable. |
| `freeCount` | `int` | A number recording free count. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |

Use-case: keep `slots`, `freeIndices`, `freeCount` together while active order pool carries out its responsibility.


### `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/repository/OrderHistoryRepository.java`

[Open source](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/repository/OrderHistoryRepository.java)

#### `OrderHistoryRepository`

A named owner of related data and actions. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `keys` | `long[]` | Numbered slots for keys. Direct positions and a bounded layout make repeated access predictable. |
| `sessions` | `int[]` | Numbered slots for sessions. Direct positions and a bounded layout make repeated access predictable. |
| `recordIndices` | `int[]` | Numbered slots for record indices. Direct positions and a bounded layout make repeated access predictable. |
| `isOccupied` | `boolean[]` | Numbered slots for is occupied. Direct positions and a bounded layout make repeated access predictable. |
| `records` | `OrderRecord[]` | Numbered slots for records. Direct positions and a bounded layout make repeated access predictable. |
| `mask` | `int` | A number recording mask. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `aliases` | `int` | A number recording aliases. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `recordCount` | `int` | A number recording record count. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |

Use-case: keep `keys`, `sessions`, `recordIndices`, `isOccupied` together while order history repository carries out its responsibility.


### `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/calculation/TradeValueAccumulator.java`

[Open source](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/calculation/TradeValueAccumulator.java)

#### `TradeValueAccumulator`

A named owner of related data and actions. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `high` | `long` | A number recording high. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `low` | `long` | A number recording low. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |

Use-case: keep `high`, `low` together while trade value accumulator carries out its responsibility.


### `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/ExchangeInspectionService.java`

[Open source](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/ExchangeInspectionService.java)

#### `ExchangeInspectionService`

A named owner of related data and actions. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `engine` | `OrderMatchingService` | A named OrderMatchingService value or helper for engine. Grouping it here keeps this owner's related work together. |
| `queries` | `ArrayBlockingQueue<Query>` | A waiting line for queries. |
| `receipts` | `LinkedHashMap<Key, Map<String, Object>>` | A lookup that keeps arrival order for receipts. |
| `lifecycles` | `LinkedHashMap<Key, List<Map<String, Object>>>` | A lookup that keeps arrival order for lifecycles. |
| `steps` | `List<Map<String, Object>>` | A key-to-value lookup for steps. |
| `before` | `Map<String, Object>` | A key-to-value lookup for before. |
| `originalBefore` | `Map<String, Object>` | A key-to-value lookup for original before. |
| `active` | `Key` | A named Key value or helper for active. Grouping it here keeps this owner's related work together. |
| `processedCommands` | `long` | A number recording processed commands. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `consumerPosition` | `long` | A number recording consumer position. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `producerPosition` | `long` | A number recording producer position. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `generation` | `long` | A number recording generation. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `observations` | `long` | A number recording observations. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |

Use-case: keep `engine`, `queries`, `receipts`, `lifecycles` together while exchange inspection service carries out its responsibility.

#### `Key`

A named bundle of data. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `session` | `int` | A number recording session. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `clientId` | `long` | A number recording client id. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |

Use-case: keep `session`, `clientId` together while key carries out its responsibility.

#### `Query`

A named bundle of data. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `session` | `int` | A number recording session. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `clientId` | `long` | A number recording client id. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `result` | `CompletableFuture<Map<String, Object>>` | A key-to-value lookup for result. |

Use-case: keep `session`, `clientId`, `result` together while query carries out its responsibility.

Temporary grouped values used by its functions:

- `ExchangeInspectionService.result` (line 46, `CompletableFuture<Map<String, Object>`): A key-to-value lookup for result. It exists for the current operation, rather than defining a new shared service.
- `ExchangeInspectionService.receipt` (line 123, `LinkedHashMap<String, Object>`): A lookup that keeps arrival order for receipt. It exists for the current operation, rather than defining a new shared service.
- `ExchangeInspectionService.result` (line 162, `LinkedHashMap<String, Object>`): A lookup that keeps arrival order for result. It exists for the current operation, rather than defining a new shared service.
- `ExchangeInspectionService.entries` (line 200, `ArrayList<>`): An ordered collection for entries. It exists for the current operation, rather than defining a new shared service.
- `ExchangeInspectionService.state` (line 231, `LinkedHashMap<String, Object>`): A lookup that keeps arrival order for state. It exists for the current operation, rather than defining a new shared service.
- `ExchangeInspectionService.queue` (line 248, `ArrayList<String>`): An ordered collection for queue. It exists for the current operation, rather than defining a new shared service.
- `ExchangeInspectionService.errors` (line 272, `ArrayList<String>`): An ordered collection for errors. It exists for the current operation, rather than defining a new shared service.
- `ExchangeInspectionService.queued` (line 273, `HashSet<Long>`): Unique entries for membership checks for queued. It exists for the current operation, rather than defining a new shared service.

### `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/OrderMatchingService.java`

[Open source](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/OrderMatchingService.java)

#### `OrderMatchingService`

A named owner of related data and actions. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `inspection` | `ExchangeInspectionService` | A named ExchangeInspectionService value or helper for inspection. Grouping it here keeps this owner's related work together. |
| `instruments` | `SharedInstrumentTable` | A named SharedInstrumentTable value or helper for instruments. Grouping it here keeps this owner's related work together. |
| `clock` | `SharedClockView` | A named SharedClockView value or helper for clock. Grouping it here keeps this owner's related work together. |
| `configuration` | `EngineConfiguration` | A named EngineConfiguration value or helper for configuration. Grouping it here keeps this owner's related work together. |
| `ledger` | `OrderHistoryRepository` | A named OrderHistoryRepository value or helper for ledger. Grouping it here keeps this owner's related work together. |
| `orderPool` | `ActiveOrderPool` | A named ActiveOrderPool value or helper for order pool. Grouping it here keeps this owner's related work together. |
| `priceLevelPool` | `PriceLevelPool` | A named PriceLevelPool value or helper for price level pool. Grouping it here keeps this owner's related work together. |
| `eventSink` | `EventSink` | A named EventSink value or helper for event sink. Grouping it here keeps this owner's related work together. |
| `pipelines` | `OrderWorkflow[]` | Numbered slots for pipelines. Direct positions and a bounded layout make repeated access predictable. |
| `fallbackValidators` | `OrderValidator[]` | Numbered slots for fallback validators. Direct positions and a bounded layout make repeated access predictable. |
| `books` | `OrderBook[]` | Numbered slots for books. Direct positions and a bounded layout make repeated access predictable. |
| `commandContext` | `OrderProcessingContext` | A named OrderProcessingContext value or helper for command context. Grouping it here keeps this owner's related work together. |
| `triggerContext` | `OrderProcessingContext` | A named OrderProcessingContext value or helper for trigger context. Grouping it here keeps this owner's related work together. |
| `lifecycleContext` | `OrderProcessingContext` | A named OrderProcessingContext value or helper for lifecycle context. Grouping it here keeps this owner's related work together. |
| `rejection` | `OrderRecord` | A named OrderRecord value or helper for rejection. Grouping it here keeps this owner's related work together. |
| `pricingPreview` | `OrderRecord` | A named OrderRecord value or helper for pricing preview. Grouping it here keeps this owner's related work together. |
| `triggerQueue` | `BookOrderPosition[]` | Numbered slots for trigger queue. Direct positions and a bounded layout make repeated access predictable. |
| `preflightQueue` | `BookOrderPosition[]` | Numbered slots for preflight queue. Direct positions and a bounded layout make repeated access predictable. |
| `preflightLeaves` | `long[]` | Numbered slots for preflight leaves. Direct positions and a bounded layout make repeated access predictable. |
| `bookChangeSlots` | `BookOrderPosition[]` | Numbered slots for book change slots. Direct positions and a bounded layout make repeated access predictable. |
| `triggerRead` | `int` | A number recording trigger read. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `triggerWrite` | `int` | A number recording trigger write. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `liveCapacity` | `int` | A number recording live capacity. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `firstLive` | `BookOrderPosition` | A named BookOrderPosition value or helper for first live. Grouping it here keeps this owner's related work together. |
| `priority` | `long` | A number recording priority. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `tradeId` | `long` | A number recording trade id. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `rejectedId` | `long` | A number recording rejected id. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `isRunning` | `boolean` | A yes/no flag for is running. |
| `isEnded` | `boolean` | A yes/no flag for is ended. |

Use-case: keep `inspection`, `instruments`, `clock`, `configuration` together while order matching service carries out its responsibility.

Temporary grouped values used by its functions:

- `OrderMatchingService.slot` (line 591, `BookOrderPosition`): A named BookOrderPosition value or helper for slot. Grouping it here keeps this owner's related work together. It exists for the current operation, rather than defining a new shared service.
- `OrderMatchingService.slot` (line 936, `BookOrderPosition`): A named BookOrderPosition value or helper for slot. Grouping it here keeps this owner's related work together. It exists for the current operation, rather than defining a new shared service.

### `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/publication/EventPublisher.java`

[Open source](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/publication/EventPublisher.java)

#### `EventPublisher`

A named owner of related data and actions. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `transmitter` | `BroadcastTransmitter` | A named BroadcastTransmitter value or helper for transmitter. Grouping it here keeps this owner's related work together. |
| `eventBuffer` | `UnsafeBuffer` | A block of message storage for event buffer. |
| `depthBuffer` | `UnsafeBuffer` | A block of message storage for depth buffer. |
| `sequence` | `long` | A number recording sequence. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `executionId` | `long` | A number recording execution id. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |

Use-case: keep `transmitter`, `eventBuffer`, `depthBuffer`, `sequence` together while event publisher carries out its responsibility.


### `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/publication/EventSink.java`

[Open source](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/publication/EventSink.java)

#### `EventSink`

A contract listing required actions. Its functions are described in the blueprint.

No stored fields are declared here. This definition supplies behavior or a contract rather than another persistent collection.

Use-case: choose or call the event sink behavior without storing a separate copy of order history here.


### `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/validation/ClientOrderIdentityValidator.java`

[Open source](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/validation/ClientOrderIdentityValidator.java)

#### `ClientOrderIdentityValidator`

A named owner of related data and actions. Its functions are described in the blueprint.

No stored fields are declared here. This definition supplies behavior or a contract rather than another persistent collection.

Use-case: choose or call the client order identity validator behavior without storing a separate copy of order history here.


### `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/validation/InstrumentStatusValidator.java`

[Open source](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/validation/InstrumentStatusValidator.java)

#### `InstrumentStatusValidator`

A named owner of related data and actions. Its functions are described in the blueprint.

No stored fields are declared here. This definition supplies behavior or a contract rather than another persistent collection.

Use-case: choose or call the instrument status validator behavior without storing a separate copy of order history here.


### `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/validation/LotAndTickValidator.java`

[Open source](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/validation/LotAndTickValidator.java)

#### `LotAndTickValidator`

A named owner of related data and actions. Its functions are described in the blueprint.

No stored fields are declared here. This definition supplies behavior or a contract rather than another persistent collection.

Use-case: choose or call the lot and tick validator behavior without storing a separate copy of order history here.


### `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/validation/OrderCombinationValidator.java`

[Open source](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/validation/OrderCombinationValidator.java)

#### `OrderCombinationValidator`

A named owner of related data and actions. Its functions are described in the blueprint.

No stored fields are declared here. This definition supplies behavior or a contract rather than another persistent collection.

Use-case: choose or call the order combination validator behavior without storing a separate copy of order history here.


### `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/validation/PriceBandValidator.java`

[Open source](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/validation/PriceBandValidator.java)

#### `PriceBandValidator`

A named owner of related data and actions. Its functions are described in the blueprint.

No stored fields are declared here. This definition supplies behavior or a contract rather than another persistent collection.

Use-case: choose or call the price band validator behavior without storing a separate copy of order history here.


### `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/AllOrNoneConstraint.java`

[Open source](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/AllOrNoneConstraint.java)

#### `AllOrNoneConstraint`

A named owner of related data and actions. Its functions are described in the blueprint.

No stored fields are declared here. This definition supplies behavior or a contract rather than another persistent collection.

Use-case: choose or call the all or none constraint behavior without storing a separate copy of order history here.


### `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/CancelHandler.java`

[Open source](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/CancelHandler.java)

#### `CancelHandler`

A named owner of related data and actions. Its functions are described in the blueprint.

No stored fields are declared here. This definition supplies behavior or a contract rather than another persistent collection.

Use-case: choose or call the cancel handler behavior without storing a separate copy of order history here.


### `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/CancelIfNotBestConstraint.java`

[Open source](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/CancelIfNotBestConstraint.java)

#### `CancelIfNotBestConstraint`

A named owner of related data and actions. Its functions are described in the blueprint.

No stored fields are declared here. This definition supplies behavior or a contract rather than another persistent collection.

Use-case: choose or call the cancel if not best constraint behavior without storing a separate copy of order history here.


### `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/CancelOnDisconnect.java`

[Open source](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/CancelOnDisconnect.java)

#### `CancelOnDisconnect`

A named owner of related data and actions. Its functions are described in the blueprint.

No stored fields are declared here. This definition supplies behavior or a contract rather than another persistent collection.

Use-case: choose or call the cancel on disconnect behavior without storing a separate copy of order history here.


### `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/CancelOnHalt.java`

[Open source](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/CancelOnHalt.java)

#### `CancelOnHalt`

A named owner of related data and actions. Its functions are described in the blueprint.

No stored fields are declared here. This definition supplies behavior or a contract rather than another persistent collection.

Use-case: choose or call the cancel on halt behavior without storing a separate copy of order history here.


### `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/DayOrderPolicy.java`

[Open source](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/DayOrderPolicy.java)

#### `DayOrderPolicy`

A named owner of related data and actions. Its functions are described in the blueprint.

No stored fields are declared here. This definition supplies behavior or a contract rather than another persistent collection.

Use-case: choose or call the day order policy behavior without storing a separate copy of order history here.


### `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/FillOrKillPolicy.java`

[Open source](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/FillOrKillPolicy.java)

#### `FillOrKillPolicy`

A named owner of related data and actions. Its functions are described in the blueprint.

No stored fields are declared here. This definition supplies behavior or a contract rather than another persistent collection.

Use-case: choose or call the fill or kill policy behavior without storing a separate copy of order history here.


### `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/GoodUntilCancelledPolicy.java`

[Open source](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/GoodUntilCancelledPolicy.java)

#### `GoodUntilCancelledPolicy`

A named owner of related data and actions. Its functions are described in the blueprint.

No stored fields are declared here. This definition supplies behavior or a contract rather than another persistent collection.

Use-case: choose or call the good until cancelled policy behavior without storing a separate copy of order history here.


### `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/GoodUntilDatePolicy.java`

[Open source](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/GoodUntilDatePolicy.java)

#### `GoodUntilDatePolicy`

A named owner of related data and actions. Its functions are described in the blueprint.

No stored fields are declared here. This definition supplies behavior or a contract rather than another persistent collection.

Use-case: choose or call the good until date policy behavior without storing a separate copy of order history here.


### `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/IcebergDisplay.java`

[Open source](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/IcebergDisplay.java)

#### `IcebergDisplay`

A named owner of related data and actions. Its functions are described in the blueprint.

No stored fields are declared here. This definition supplies behavior or a contract rather than another persistent collection.

Use-case: choose or call the iceberg display behavior without storing a separate copy of order history here.


### `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/ImmediateOrCancelPolicy.java`

[Open source](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/ImmediateOrCancelPolicy.java)

#### `ImmediateOrCancelPolicy`

A named owner of related data and actions. Its functions are described in the blueprint.

No stored fields are declared here. This definition supplies behavior or a contract rather than another persistent collection.

Use-case: choose or call the immediate or cancel policy behavior without storing a separate copy of order history here.


### `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/LimitOrBetterPricing.java`

[Open source](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/LimitOrBetterPricing.java)

#### `LimitOrBetterPricing`

A named owner of related data and actions. Its functions are described in the blueprint.

No stored fields are declared here. This definition supplies behavior or a contract rather than another persistent collection.

Use-case: choose or call the limit or better pricing behavior without storing a separate copy of order history here.


### `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/LimitPricing.java`

[Open source](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/LimitPricing.java)

#### `LimitPricing`

A named owner of related data and actions. Its functions are described in the blueprint.

No stored fields are declared here. This definition supplies behavior or a contract rather than another persistent collection.

Use-case: choose or call the limit pricing behavior without storing a separate copy of order history here.


### `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/MarketIfTouchedPricing.java`

[Open source](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/MarketIfTouchedPricing.java)

#### `MarketIfTouchedPricing`

A named owner of related data and actions. Its functions are described in the blueprint.

No stored fields are declared here. This definition supplies behavior or a contract rather than another persistent collection.

Use-case: choose or call the market if touched pricing behavior without storing a separate copy of order history here.


### `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/MarketPricing.java`

[Open source](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/MarketPricing.java)

#### `MarketPricing`

A named owner of related data and actions. Its functions are described in the blueprint.

No stored fields are declared here. This definition supplies behavior or a contract rather than another persistent collection.

Use-case: choose or call the market pricing behavior without storing a separate copy of order history here.


### `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/MarketToLimitPricing.java`

[Open source](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/MarketToLimitPricing.java)

#### `MarketToLimitPricing`

A named owner of related data and actions. Its functions are described in the blueprint.

No stored fields are declared here. This definition supplies behavior or a contract rather than another persistent collection.

Use-case: choose or call the market to limit pricing behavior without storing a separate copy of order history here.


### `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/MinimumQuantityConstraint.java`

[Open source](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/MinimumQuantityConstraint.java)

#### `MinimumQuantityConstraint`

A named owner of related data and actions. Its functions are described in the blueprint.

No stored fields are declared here. This definition supplies behavior or a contract rather than another persistent collection.

Use-case: choose or call the minimum quantity constraint behavior without storing a separate copy of order history here.


### `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/NewOrderHandler.java`

[Open source](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/NewOrderHandler.java)

#### `NewOrderHandler`

A named owner of related data and actions. Its functions are described in the blueprint.

No stored fields are declared here. This definition supplies behavior or a contract rather than another persistent collection.

Use-case: choose or call the new order handler behavior without storing a separate copy of order history here.


### `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/PeggedPricing.java`

[Open source](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/PeggedPricing.java)

#### `PeggedPricing`

A named owner of related data and actions. Its functions are described in the blueprint.

No stored fields are declared here. This definition supplies behavior or a contract rather than another persistent collection.

Use-case: choose or call the pegged pricing behavior without storing a separate copy of order history here.


### `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/PostOnlyConstraint.java`

[Open source](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/PostOnlyConstraint.java)

#### `PostOnlyConstraint`

A named owner of related data and actions. Its functions are described in the blueprint.

No stored fields are declared here. This definition supplies behavior or a contract rather than another persistent collection.

Use-case: choose or call the post only constraint behavior without storing a separate copy of order history here.


### `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/PriceTimeMatching.java`

[Open source](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/PriceTimeMatching.java)

#### `PriceTimeMatching`

A named owner of related data and actions. Its functions are described in the blueprint.

No stored fields are declared here. This definition supplies behavior or a contract rather than another persistent collection.

Use-case: choose or call the price time matching behavior without storing a separate copy of order history here.


### `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/ReplaceHandler.java`

[Open source](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/ReplaceHandler.java)

#### `ReplaceHandler`

A named owner of related data and actions. Its functions are described in the blueprint.

No stored fields are declared here. This definition supplies behavior or a contract rather than another persistent collection.

Use-case: choose or call the replace handler behavior without storing a separate copy of order history here.


### `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/StatusHandler.java`

[Open source](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/StatusHandler.java)

#### `StatusHandler`

A named owner of related data and actions. Its functions are described in the blueprint.

No stored fields are declared here. This definition supplies behavior or a contract rather than another persistent collection.

Use-case: choose or call the status handler behavior without storing a separate copy of order history here.


### `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/StopLimitPricing.java`

[Open source](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/StopLimitPricing.java)

#### `StopLimitPricing`

A named owner of related data and actions. Its functions are described in the blueprint.

No stored fields are declared here. This definition supplies behavior or a contract rather than another persistent collection.

Use-case: choose or call the stop limit pricing behavior without storing a separate copy of order history here.


### `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/StopMarketPricing.java`

[Open source](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/StopMarketPricing.java)

#### `StopMarketPricing`

A named owner of related data and actions. Its functions are described in the blueprint.

No stored fields are declared here. This definition supplies behavior or a contract rather than another persistent collection.

Use-case: choose or call the stop market pricing behavior without storing a separate copy of order history here.


### `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/TradeDisputeHandler.java`

[Open source](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/behavior/TradeDisputeHandler.java)

#### `TradeDisputeHandler`

A named owner of related data and actions. Its functions are described in the blueprint.

No stored fields are declared here. This definition supplies behavior or a contract rather than another persistent collection.

Use-case: choose or call the trade dispute handler behavior without storing a separate copy of order history here.


### `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/BehaviorCategory.java`

[Open source](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/BehaviorCategory.java)

#### `BehaviorCategory`

A fixed list of choices. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `HANDLER` | `named choice` | A named named choice value or helper for handler. Grouping it here keeps this owner's related work together. |
| `PRICING` | `named choice` | A named named choice value or helper for pricing. Grouping it here keeps this owner's related work together. |
| `TIME_IN_FORCE` | `named choice` | A named named choice value or helper for time in force. Grouping it here keeps this owner's related work together. |
| `MATCHER` | `named choice` | A named named choice value or helper for matcher. Grouping it here keeps this owner's related work together. |
| `DISPLAY` | `named choice` | A named named choice value or helper for display. Grouping it here keeps this owner's related work together. |
| `CONSTRAINT` | `named choice` | A named named choice value or helper for constraint. Grouping it here keeps this owner's related work together. |

Use-case: keep `HANDLER`, `PRICING`, `TIME_IN_FORCE`, `MATCHER` together while behavior category carries out its responsibility.


### `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/OrderLifecycleBehavior.java`

[Open source](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/OrderLifecycleBehavior.java)

#### `OrderLifecycleBehavior`

A contract listing required actions. Its functions are described in the blueprint.

No stored fields are declared here. This definition supplies behavior or a contract rather than another persistent collection.

Use-case: choose or call the order lifecycle behavior behavior without storing a separate copy of order history here.


### `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/OrderProcessingContext.java`

[Open source](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/OrderProcessingContext.java)

#### `OrderProcessingContext`

A named owner of related data and actions. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `engine` | `OrderMatchingService` | A named OrderMatchingService value or helper for engine. Grouping it here keeps this owner's related work together. |
| `book` | `OrderBook` | A named OrderBook value or helper for book. Grouping it here keeps this owner's related work together. |
| `order` | `OrderRecord` | A named OrderRecord value or helper for order. Grouping it here keeps this owner's related work together. |
| `target` | `OrderRecord` | A named OrderRecord value or helper for target. Grouping it here keeps this owner's related work together. |
| `commandType` | `int` | A number recording command type. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `sessionId` | `int` | A number recording session id. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `instrument` | `int` | A number recording instrument. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `side` | `int` | A number recording side. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `ordType` | `int` | A number recording ord type. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `tif` | `int` | A number recording tif. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `version` | `int` | A number recording version. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `rejectCode` | `int` | A number recording reject code. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `clOrdId` | `long` | A number recording cl ord id. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `origClOrdId` | `long` | A number recording orig cl ord id. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `quantity` | `long` | A number recording quantity. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `price` | `long` | A number recording price. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `stopPrice` | `long` | A number recording stop price. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `maxFloor` | `long` | A number recording max floor. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `flags` | `long` | A number recording flags. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `timestamp` | `long` | A number recording timestamp. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `minQty` | `long` | A number recording min qty. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `expiry` | `long` | A number recording expiry. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `accountId` | `long` | A number recording account id. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `pegOffset` | `long` | A number recording peg offset. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `presenceMask` | `long` | A number recording presence mask. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `isDone` | `boolean` | A yes/no flag for is done. |
| `isMarket` | `boolean` | A yes/no flag for is market. |
| `isMarketToLimit` | `boolean` | A yes/no flag for is market to limit. |
| `isDeferred` | `boolean` | A yes/no flag for is deferred. |
| `isReserved` | `boolean` | A yes/no flag for is reserved. |
| `hasKeptPriority` | `boolean` | A yes/no flag for has kept priority. |
| `shouldSkipMatching` | `boolean` | A yes/no flag for should skip matching. |

Use-case: keep `engine`, `book`, `order`, `target` together while order processing context carries out its responsibility.


### `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/OrderValidator.java`

[Open source](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/OrderValidator.java)

#### `OrderValidator`

A contract listing required actions. Its functions are described in the blueprint.

No stored fields are declared here. This definition supplies behavior or a contract rather than another persistent collection.

Use-case: choose or call the order validator behavior without storing a separate copy of order history here.


### `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/OrderWorkflow.java`

[Open source](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/OrderWorkflow.java)

#### `OrderWorkflow`

A named bundle of data. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `validators` | `OrderValidator[]` | Numbered slots for validators. Direct positions and a bounded layout make repeated access predictable. |
| `selections` | `Selection[]` | Numbered slots for selections. Direct positions and a bounded layout make repeated access predictable. |
| `STAGES` | `ProcessingStage[]` | Numbered slots for stages. Direct positions and a bounded layout make repeated access predictable. |

Use-case: keep `validators`, `selections`, `STAGES` together while order workflow carries out its responsibility.

#### `Selection`

A named bundle of data. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `behavior` | `OrderLifecycleBehavior` | A named OrderLifecycleBehavior value or helper for behavior. Grouping it here keeps this owner's related work together. |
| `flagMask` | `long` | A number recording flag mask. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `presenceMask` | `long` | A number recording presence mask. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |

Use-case: keep `behavior`, `flagMask`, `presenceMask` together while selection carries out its responsibility.


### `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/OrderWorkflowCompiler.java`

[Open source](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/OrderWorkflowCompiler.java)

#### `OrderWorkflowCompiler`

A named owner of related data and actions. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `TABLE_SIZE` | `int` | A number recording table size. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |

Use-case: keep `TABLE_SIZE` together while order workflow compiler carries out its responsibility.

Temporary grouped values used by its functions:

- `OrderWorkflowCompiler.validatorsById` (line 27, `Map<String, OrderValidator>`): A key-to-value lookup for validators by id. It exists for the current operation, rather than defining a new shared service.
- `OrderWorkflowCompiler.behaviorsById` (line 31, `Map<String, OrderLifecycleBehavior>`): A key-to-value lookup for behaviors by id. It exists for the current operation, rather than defining a new shared service.
- `OrderWorkflowCompiler.ordered` (line 35, `List<OrderValidator>`): An ordered collection for ordered. It exists for the current operation, rather than defining a new shared service.
- `OrderWorkflowCompiler.table` (line 47, `OrderWorkflow[]`): Numbered slots for table. Direct positions and a bounded layout make repeated access predictable. It exists for the current operation, rather than defining a new shared service.
- `OrderWorkflowCompiler.selections` (line 77, `List<OrderWorkflow.Selection>`): An ordered collection for selections. It exists for the current operation, rather than defining a new shared service.
- `OrderWorkflowCompiler.slots` (line 78, `Set<BehaviorCategory>`): Unique entries for slots. It exists for the current operation, rather than defining a new shared service.
- `OrderWorkflowCompiler.when` (line 89, `JsonNode`): A tree of named message fields for when. It exists for the current operation, rather than defining a new shared service.

### `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/ProcessingStage.java`

[Open source](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/ProcessingStage.java)

#### `ProcessingStage`

A fixed list of choices. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `ADMISSION` | `named choice` | A named named choice value or helper for admission. Grouping it here keeps this owner's related work together. |
| `ROUTING` | `named choice` | A named named choice value or helper for routing. Grouping it here keeps this owner's related work together. |
| `PRE_MATCH` | `named choice` | A named named choice value or helper for pre match. Grouping it here keeps this owner's related work together. |
| `MATCH` | `named choice` | A named named choice value or helper for match. Grouping it here keeps this owner's related work together. |
| `RESIDUAL` | `named choice` | A named named choice value or helper for residual. Grouping it here keeps this owner's related work together. |

Use-case: keep `ADMISSION`, `ROUTING`, `PRE_MATCH`, `MATCH` together while processing stage carries out its responsibility.


### `exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/ValidationStage.java`

[Open source](../exchange/matching-engine/src/main/java/com/replayexchange/matchingengine/service/workflow/ValidationStage.java)

#### `ValidationStage`

A fixed list of choices. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `MARKET` | `named choice` | A named named choice value or helper for market. Grouping it here keeps this owner's related work together. |
| `MICROSTRUCTURE` | `named choice` | A named named choice value or helper for microstructure. Grouping it here keeps this owner's related work together. |
| `ORDER_STATE` | `named choice` | A named named choice value or helper for order state. Grouping it here keeps this owner's related work together. |

Use-case: keep `MARKET`, `MICROSTRUCTURE`, `ORDER_STATE` together while validation stage carries out its responsibility.


### `exchange/matching-engine/src/test/java/com/replayexchange/customflow/CancelBeforeMatching.java`

[Open source](../exchange/matching-engine/src/test/java/com/replayexchange/customflow/CancelBeforeMatching.java)

#### `CancelBeforeMatching`

A named owner of related data and actions. This is a controlled test helper.

No stored fields are declared here. This definition supplies behavior or a contract rather than another persistent collection.

Use-case: choose or call the cancel before matching behavior without storing a separate copy of order history here.


### `exchange/matching-engine/src/test/java/com/replayexchange/matchingengine/AdvancedEngineTest.java`

[Open source](../exchange/matching-engine/src/test/java/com/replayexchange/matchingengine/AdvancedEngineTest.java)

#### `AdvancedEngineTest`

A named owner of related data and actions. This is a controlled test helper.

No stored fields are declared here. This definition supplies behavior or a contract rather than another persistent collection.

Use-case: choose or call the advanced engine test behavior without storing a separate copy of order history here.


### `exchange/matching-engine/src/test/java/com/replayexchange/matchingengine/BaseEngineTest.java`

[Open source](../exchange/matching-engine/src/test/java/com/replayexchange/matchingengine/BaseEngineTest.java)

#### `BaseEngineTest`

A named owner of related data and actions. This is a controlled test helper.

No stored fields are declared here. This definition supplies behavior or a contract rather than another persistent collection.

Use-case: choose or call the base engine test behavior without storing a separate copy of order history here.


### `exchange/matching-engine/src/test/java/com/replayexchange/matchingengine/CompatibilityCoverageTest.java`

[Open source](../exchange/matching-engine/src/test/java/com/replayexchange/matchingengine/CompatibilityCoverageTest.java)

#### `CompatibilityCoverageTest`

A named owner of related data and actions. This is a controlled test helper.

No stored fields are declared here. This definition supplies behavior or a contract rather than another persistent collection.

Use-case: choose or call the compatibility coverage test behavior without storing a separate copy of order history here.

Temporary grouped values used by its functions:

- `CompatibilityCoverageTest.receipt` (line 58, `collection or grouped value`): A named collection or grouped value value or helper for receipt. Grouping it here keeps this owner's related work together. It exists for the current operation, rather than defining a new shared service.
- `CompatibilityCoverageTest.state` (line 61, `collection or grouped value`): A named collection or grouped value value or helper for state. Grouping it here keeps this owner's related work together. It exists for the current operation, rather than defining a new shared service.

### `exchange/matching-engine/src/test/java/com/replayexchange/matchingengine/EngineFixture.java`

[Open source](../exchange/matching-engine/src/test/java/com/replayexchange/matchingengine/EngineFixture.java)

#### `EngineFixture`

A named owner of related data and actions. This is a controlled test helper.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `reports` | `List<Report>` | An ordered collection for reports. |
| `shouldCapture` | `boolean` | A yes/no flag for should capture. |
| `clock` | `SharedClockView` | A named SharedClockView value or helper for clock. Grouping it here keeps this owner's related work together. |
| `instruments` | `SharedInstrumentTable` | A named SharedInstrumentTable value or helper for instruments. Grouping it here keeps this owner's related work together. |
| `registry` | `AnnotationConfigApplicationContext` | A named AnnotationConfigApplicationContext value or helper for registry. Grouping it here keeps this owner's related work together. |
| `engine` | `OrderMatchingService` | A named OrderMatchingService value or helper for engine. Grouping it here keeps this owner's related work together. |
| `command` | `UnsafeBuffer` | A block of message storage for command. |

Use-case: keep `reports`, `shouldCapture`, `clock`, `instruments` together while engine fixture carries out its responsibility.

#### `Report`

A named bundle of data. This is a controlled test helper.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `orderId` | `long` | A number recording order id. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `clOrdId` | `long` | A number recording cl ord id. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `session` | `int` | A number recording session. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `family` | `int` | A number recording family. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `execution` | `int` | A number recording execution. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `status` | `int` | A number recording status. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `reason` | `int` | A number recording reason. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `lastQty` | `long` | A number recording last qty. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `lastPrice` | `long` | A number recording last price. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `cumulative` | `long` | A number recording cumulative. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `leaves` | `long` | A number recording leaves. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `average` | `long` | A number recording average. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `tradeId` | `long` | A number recording trade id. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |

Use-case: keep `orderId`, `clOrdId`, `session`, `family` together while report carries out its responsibility.


### `exchange/matching-engine/src/test/java/com/replayexchange/matchingengine/FokWorkflowTest.java`

[Open source](../exchange/matching-engine/src/test/java/com/replayexchange/matchingengine/FokWorkflowTest.java)

#### `FokWorkflowTest`

A named owner of related data and actions. This is a controlled test helper.

No stored fields are declared here. This definition supplies behavior or a contract rather than another persistent collection.

Use-case: choose or call the fok workflow test behavior without storing a separate copy of order history here.


### `exchange/matching-engine/src/test/java/com/replayexchange/matchingengine/HotPathAllocationTest.java`

[Open source](../exchange/matching-engine/src/test/java/com/replayexchange/matchingengine/HotPathAllocationTest.java)

#### `HotPathAllocationTest`

A named owner of related data and actions. This is a controlled test helper.

No stored fields are declared here. This definition supplies behavior or a contract rather than another persistent collection.

Use-case: choose or call the hot path allocation test behavior without storing a separate copy of order history here.


### `exchange/matching-engine/src/test/java/com/replayexchange/matchingengine/IocWorkflowTest.java`

[Open source](../exchange/matching-engine/src/test/java/com/replayexchange/matchingengine/IocWorkflowTest.java)

#### `IocWorkflowTest`

A named owner of related data and actions. This is a controlled test helper.

No stored fields are declared here. This definition supplies behavior or a contract rather than another persistent collection.

Use-case: choose or call the ioc workflow test behavior without storing a separate copy of order history here.


### `exchange/matching-engine/src/test/java/com/replayexchange/matchingengine/OrderValidationTest.java`

[Open source](../exchange/matching-engine/src/test/java/com/replayexchange/matchingengine/OrderValidationTest.java)

#### `OrderValidationTest`

A named owner of related data and actions. This is a controlled test helper.

No stored fields are declared here. This definition supplies behavior or a contract rather than another persistent collection.

Use-case: choose or call the order validation test behavior without storing a separate copy of order history here.

Temporary grouped values used by its functions:

- `OrderValidationTest.flags` (line 89, `long[]`): Numbered slots for flags. Direct positions and a bounded layout make repeated access predictable. It exists for the current operation, rather than defining a new shared service.

### `exchange/matching-engine/src/test/java/com/replayexchange/matchingengine/PluginExtensionTest.java`

[Open source](../exchange/matching-engine/src/test/java/com/replayexchange/matchingengine/PluginExtensionTest.java)

#### `PluginExtensionTest`

A named owner of related data and actions. This is a controlled test helper.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `directory` | `Path` | A named Path value or helper for directory. Grouping it here keeps this owner's related work together. |

Use-case: keep `directory` together while plugin extension test carries out its responsibility.

Temporary grouped values used by its functions:

- `PluginExtensionTest.mapper` (line 30, `ObjectMapper`): A key-to-value lookup for mapper. It exists for the current operation, rather than defining a new shared service.
- `PluginExtensionTest.matrix` (line 31, `JsonNode`): A tree of named message fields for matrix. It exists for the current operation, rather than defining a new shared service.
- `PluginExtensionTest.profiles` (line 35, `JsonNode`): A tree of named message fields for profiles. It exists for the current operation, rather than defining a new shared service.
- `PluginExtensionTest.mapper` (line 61, `ObjectMapper`): A key-to-value lookup for mapper. It exists for the current operation, rather than defining a new shared service.
- `PluginExtensionTest.profiles` (line 62, `JsonNode`): A tree of named message fields for profiles. It exists for the current operation, rather than defining a new shared service.

### `exchange/matching-engine/src/test/java/com/replayexchange/matchingengine/PricingAndRiskTest.java`

[Open source](../exchange/matching-engine/src/test/java/com/replayexchange/matchingengine/PricingAndRiskTest.java)

#### `PricingAndRiskTest`

A named owner of related data and actions. This is a controlled test helper.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `configurationDirectory` | `Path` | A named Path value or helper for configuration directory. Grouping it here keeps this owner's related work together. |

Use-case: keep `configurationDirectory` together while pricing and risk test carries out its responsibility.


### `exchange/order-gateway/src/main/java/com/replayexchange/ordergateway/controller/GatewayStatusController.java`

[Open source](../exchange/order-gateway/src/main/java/com/replayexchange/ordergateway/controller/GatewayStatusController.java)

#### `GatewayStatusController`

A named owner of related data and actions. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `gatewayService` | `OrderGatewayService` | A named OrderGatewayService value or helper for gateway service. Grouping it here keeps this owner's related work together. |

Use-case: keep `gatewayService` together while gateway status controller carries out its responsibility.


### `exchange/order-gateway/src/main/java/com/replayexchange/ordergateway/model/GatewaySession.java`

[Open source](../exchange/order-gateway/src/main/java/com/replayexchange/ordergateway/model/GatewaySession.java)

#### `GatewaySession`

A named bundle of data. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `id` | `int` | A number recording id. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `name` | `String` | Text or a single character naming name. |
| `sessionId` | `SessionID` | A named SessionID value or helper for session id. Grouping it here keeps this owner's related work together. |
| `defaultAccount` | `String` | Text or a single character naming default account. |
| `heartbeatSeconds` | `int` | A number recording heartbeat seconds. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |

Use-case: keep `id`, `name`, `sessionId`, `defaultAccount` together while gateway session carries out its responsibility.


### `exchange/order-gateway/src/main/java/com/replayexchange/ordergateway/OrderGatewayApplication.java`

[Open source](../exchange/order-gateway/src/main/java/com/replayexchange/ordergateway/OrderGatewayApplication.java)

#### `OrderGatewayApplication`

A named owner of related data and actions. Its functions are described in the blueprint.

No stored fields are declared here. This definition supplies behavior or a contract rather than another persistent collection.

Use-case: choose or call the order gateway application behavior without storing a separate copy of order history here.


### `exchange/order-gateway/src/main/java/com/replayexchange/ordergateway/service/FixReportService.java`

[Open source](../exchange/order-gateway/src/main/java/com/replayexchange/ordergateway/service/FixReportService.java)

#### `FixReportService`

A named owner of related data and actions. Its functions are described in the blueprint.

No stored fields are declared here. This definition supplies behavior or a contract rather than another persistent collection.

Use-case: choose or call the fix report service behavior without storing a separate copy of order history here.


### `exchange/order-gateway/src/main/java/com/replayexchange/ordergateway/service/OrderGatewayService.java`

[Open source](../exchange/order-gateway/src/main/java/com/replayexchange/ordergateway/service/OrderGatewayService.java)

#### `OrderGatewayService`

A named owner of related data and actions. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `sessions` | `Map<SessionID, GatewaySession>` | A key-to-value lookup for sessions. |
| `sessionsById` | `Map<Integer, GatewaySession>` | A key-to-value lookup for sessions by id. |
| `requests` | `Map<Identity, Request>` | A key-to-value lookup for requests. |
| `attemptsByIdentity` | `Map<Identity, ArrayDeque<Request>>` | A key-to-value lookup for attempts by identity. |
| `namesByIdentity` | `Map<Identity, String>` | A key-to-value lookup for names by identity. |
| `pending` | `ArrayBlockingQueue<Runnable>` | A waiting line for pending. |
| `messages` | `ConcurrentLinkedDeque<Map<String, Object>>` | A key-to-value lookup for messages. |
| `mapper` | `ObjectMapper` | A key-to-value lookup for mapper. |
| `connection` | `SharedMemoryConnection` | A named SharedMemoryConnection value or helper for connection. Grouping it here keeps this owner's related work together. |
| `clock` | `SharedClockView` | A named SharedClockView value or helper for clock. Grouping it here keeps this owner's related work together. |
| `instruments` | `SharedInstrumentTable` | A named SharedInstrumentTable value or helper for instruments. Grouping it here keeps this owner's related work together. |
| `pipe` | `org.agrona.concurrent.ringbuffer.OneToOneRingBuffer` | A block of message storage for pipe. |
| `eventReader` | `EventReader` | A named EventReader value or helper for event reader. Grouping it here keeps this owner's related work together. |
| `acceptor` | `SocketAcceptor` | A named SocketAcceptor value or helper for acceptor. Grouping it here keeps this owner's related work together. |
| `worker` | `Thread` | A named Thread value or helper for worker. Grouping it here keeps this owner's related work together. |
| `leaseChannel` | `FileChannel` | A named FileChannel value or helper for lease channel. Grouping it here keeps this owner's related work together. |
| `writerLease` | `FileLock` | A named FileLock value or helper for writer lease. Grouping it here keeps this owner's related work together. |
| `isRunning` | `boolean` | A yes/no flag for is running. |
| `failure` | `String` | Text or a single character naming failure. |

Use-case: keep `sessions`, `sessionsById`, `requests`, `attemptsByIdentity` together while order gateway service carries out its responsibility.

#### `Identity`

A named bundle of data. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `session` | `int` | A number recording session. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `key` | `long` | A number recording key. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |

Use-case: keep `session`, `key` together while identity carries out its responsibility.

#### `Request`

A named bundle of data. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `session` | `GatewaySession` | A named GatewaySession value or helper for session. Grouping it here keeps this owner's related work together. |
| `tags` | `Map<Integer, String>` | A key-to-value lookup for tags. |
| `raw` | `String` | Text or a single character naming raw. |

Use-case: keep `session`, `tags`, `raw` together while request carries out its responsibility.

Temporary grouped values used by its functions:

- `OrderGatewayService.settings` (line 90, `SessionSettings`): Unique entries for settings. It exists for the current operation, rather than defining a new shared service.
- `OrderGatewayService.tags` (line 159, `LinkedHashMap<Integer, String>`): A lookup that keeps arrival order for tags. It exists for the current operation, rather than defining a new shared service.
- `OrderGatewayService.request` (line 173, `Request`): A named Request value or helper for request. Grouping it here keeps this owner's related work together. It exists for the current operation, rather than defining a new shared service.
- `OrderGatewayService.buffer` (line 199, `UnsafeBuffer`): A block of message storage for buffer. It exists for the current operation, rather than defining a new shared service.
- `OrderGatewayService.buffer` (line 300, `UnsafeBuffer`): A block of message storage for buffer. It exists for the current operation, rather than defining a new shared service.
- `OrderGatewayService.metadata` (line 391, `LinkedHashMap<String, Object>`): A lookup that keeps arrival order for metadata. It exists for the current operation, rather than defining a new shared service.
- `OrderGatewayService.record` (line 440, `LinkedHashMap<String, Object>`): A lookup that keeps arrival order for record. It exists for the current operation, rather than defining a new shared service.
- `OrderGatewayService.buffer` (line 496, `UnsafeBuffer`): A block of message storage for buffer. It exists for the current operation, rather than defining a new shared service.
- `OrderGatewayService.rows` (line 542, `ArrayList<Map<String, Object>`): A key-to-value lookup for rows. It exists for the current operation, rather than defining a new shared service.

### `exchange/order-verification/src/main/java/com/replayexchange/verification/service/evaluation/ExchangeStateEvaluator.java`

[Open source](../exchange/order-verification/src/main/java/com/replayexchange/verification/service/evaluation/ExchangeStateEvaluator.java)

#### `ExchangeStateEvaluator`

A named owner of related data and actions. Its functions are described in the blueprint.

No stored fields are declared here. This definition supplies behavior or a contract rather than another persistent collection.

Use-case: choose or call the exchange state evaluator behavior without storing a separate copy of order history here.

Temporary grouped values used by its functions:

- `ExchangeStateEvaluator.errors` (line 21, `ArrayList<String>`): An ordered collection for errors. It exists for the current operation, rather than defining a new shared service.
- `ExchangeStateEvaluator.isQueued` (line 32, `boolean`): A yes/no flag for is queued. It exists for the current operation, rather than defining a new shared service.

### `exchange/order-verification/src/test/java/com/replayexchange/verification/EngineCompositionTest.java`

[Open source](../exchange/order-verification/src/test/java/com/replayexchange/verification/EngineCompositionTest.java)

#### `EngineCompositionTest`

A named owner of related data and actions. This is a controlled test helper.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `START` | `Instant` | A named Instant value or helper for start. Grouping it here keeps this owner's related work together. |

Use-case: keep `START` together while engine composition test carries out its responsibility.

Temporary grouped values used by its functions:

- `EngineCompositionTest.location` (line 86, `String`): Text or a single character naming location. It exists for the current operation, rather than defining a new shared service.
- `EngineCompositionTest.evidence` (line 92, `com.fasterxml.jackson.databind.ObjectMapper`): A key-to-value lookup for evidence. It exists for the current operation, rather than defining a new shared service.
- `EngineCompositionTest.rejected` (line 205, `NewOrder`): A named NewOrder value or helper for rejected. Grouping it here keeps this owner's related work together. It exists for the current operation, rather than defining a new shared service.

### `exchange/order-verification/src/test/java/com/replayexchange/verification/ExchangeStateEvaluatorTest.java`

[Open source](../exchange/order-verification/src/test/java/com/replayexchange/verification/ExchangeStateEvaluatorTest.java)

#### `ExchangeStateEvaluatorTest`

A named owner of related data and actions. This is a controlled test helper.

No stored fields are declared here. This definition supplies behavior or a contract rather than another persistent collection.

Use-case: choose or call the exchange state evaluator test behavior without storing a separate copy of order history here.

Temporary grouped values used by its functions:

- `ExchangeStateEvaluatorTest.expectation` (line 32, `OrderExpectation`): A named OrderExpectation value or helper for expectation. Grouping it here keeps this owner's related work together. It exists for the current operation, rather than defining a new shared service.
- `ExchangeStateEvaluatorTest.evidence` (line 36, `ObjectNode`): An editable group of named message fields for evidence. It exists for the current operation, rather than defining a new shared service.
- `ExchangeStateEvaluatorTest.evidence` (line 65, `ObjectNode`): An editable group of named message fields for evidence. It exists for the current operation, rather than defining a new shared service.
- `ExchangeStateEvaluatorTest.incorrect` (line 68, `ObjectNode`): An editable group of named message fields for incorrect. It exists for the current operation, rather than defining a new shared service.

### `exchange/integration-tests/EngineOrderProbe.java`

[Open source](../exchange/integration-tests/EngineOrderProbe.java)

#### `EngineOrderProbe`

A named owner of related data and actions. Its functions are described in the blueprint.

No stored fields are declared here. This definition supplies behavior or a contract rather than another persistent collection.

Use-case: choose or call the engine order probe behavior without storing a separate copy of order history here.

Temporary grouped values used by its functions:

- `EngineOrderProbe.buffer` (line 24, `UnsafeBuffer`): A block of message storage for buffer. It exists for the current operation, rather than defining a new shared service.
- `EngineOrderProbe.sessions` (line 25, `int[]`): Numbered slots for sessions. Direct positions and a bounded layout make repeated access predictable. It exists for the current operation, rather than defining a new shared service.
- `EngineOrderProbe.sides` (line 26, `int[]`): Numbered slots for sides. Direct positions and a bounded layout make repeated access predictable. It exists for the current operation, rather than defining a new shared service.
- `EngineOrderProbe.tifs` (line 27, `int[]`): Numbered slots for tifs. Direct positions and a bounded layout make repeated access predictable. It exists for the current operation, rather than defining a new shared service.
- `EngineOrderProbe.quantities` (line 28, `long[]`): Numbered slots for quantities. Direct positions and a bounded layout make repeated access predictable. It exists for the current operation, rather than defining a new shared service.
- `EngineOrderProbe.acceptedOrderId` (line 55, `long[]`): Numbered slots for accepted order id. Direct positions and a bounded layout make repeated access predictable. It exists for the current operation, rather than defining a new shared service.

### `exchange/integration-tests/IpcPeer.java`

[Open source](../exchange/integration-tests/IpcPeer.java)

#### `IpcPeer`

A named owner of related data and actions. Its functions are described in the blueprint.

No stored fields are declared here. This definition supplies behavior or a contract rather than another persistent collection.

Use-case: choose or call the ipc peer behavior without storing a separate copy of order history here.

Temporary grouped values used by its functions:

- `IpcPeer.buffer` (line 20, `UnsafeBuffer`): A block of message storage for buffer. It exists for the current operation, rather than defining a new shared service.
- `IpcPeer.sequence` (line 23, `long[]`): Numbered slots for sequence. Direct positions and a bounded layout make repeated access predictable. It exists for the current operation, rather than defining a new shared service.

### `exchange/system-control/src/main/java/com/replayexchange/systemcontrol/client/HistoricalDataClient.java`

[Open source](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/client/HistoricalDataClient.java)

#### `HistoricalDataClient`

A contract listing required actions. Its functions are described in the blueprint.

No stored fields are declared here. This definition supplies behavior or a contract rather than another persistent collection.

Use-case: choose or call the historical data client behavior without storing a separate copy of order history here.

#### `SourceRequest`

A named bundle of data. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `reference` | `String` | Text or a single character naming reference. |
| `day` | `LocalDate` | A named LocalDate value or helper for day. Grouping it here keeps this owner's related work together. |
| `intervalMinutes` | `int` | A number recording interval minutes. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |

Use-case: keep `reference`, `day`, `intervalMinutes` together while source request carries out its responsibility.

#### `LoadedSeries`

A named bundle of data. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `candles` | `List<HistoricalCandle>` | An ordered collection for candles. |
| `prevClose` | `Long` | A named Long value or helper for prev close. Grouping it here keeps this owner's related work together. |

Use-case: keep `candles`, `prevClose` together while loaded series carries out its responsibility.


### `exchange/system-control/src/main/java/com/replayexchange/systemcontrol/client/YahooHistoryClient.java`

[Open source](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/client/YahooHistoryClient.java)

#### `YahooHistoryClient`

A named owner of related data and actions. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `httpClient` | `HttpClient` | A named HttpClient value or helper for http client. Grouping it here keeps this owner's related work together. |
| `objectMapper` | `ObjectMapper` | A key-to-value lookup for object mapper. |
| `baseUrl` | `String` | Text or a single character naming base url. |

Use-case: keep `httpClient`, `objectMapper`, `baseUrl` together while yahoo history client carries out its responsibility.

Temporary grouped values used by its functions:

- `YahooHistoryClient.problem` (line 91, `JsonNode`): A tree of named message fields for problem. It exists for the current operation, rather than defining a new shared service.
- `YahooHistoryClient.payload` (line 98, `JsonNode`): A tree of named message fields for payload. It exists for the current operation, rather than defining a new shared service.
- `YahooHistoryClient.candles` (line 99, `List<HistoricalCandle>`): An ordered collection for candles. It exists for the current operation, rather than defining a new shared service.

### `exchange/system-control/src/main/java/com/replayexchange/systemcontrol/controller/ApiExceptionHandler.java`

[Open source](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/controller/ApiExceptionHandler.java)

#### `ApiExceptionHandler`

A named owner of related data and actions. Its functions are described in the blueprint.

No stored fields are declared here. This definition supplies behavior or a contract rather than another persistent collection.

Use-case: choose or call the api exception handler behavior without storing a separate copy of order history here.


### `exchange/system-control/src/main/java/com/replayexchange/systemcontrol/controller/ControlController.java`

[Open source](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/controller/ControlController.java)

#### `ControlController`

A named owner of related data and actions. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `simulationScheduler` | `SimulationScheduler` | A named SimulationScheduler value or helper for simulation scheduler. Grouping it here keeps this owner's related work together. |

Use-case: keep `simulationScheduler` together while control controller carries out its responsibility.

#### `EventRequest`

A named bundle of data. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `symbol` | `String` | Text or a single character naming symbol. |
| `kind` | `MarketEventKind` | A named MarketEventKind value or helper for kind. Grouping it here keeps this owner's related work together. |

Use-case: keep `symbol`, `kind` together while event request carries out its responsibility.


### `exchange/system-control/src/main/java/com/replayexchange/systemcontrol/controller/ExportController.java`

[Open source](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/controller/ExportController.java)

#### `ExportController`

A named owner of related data and actions. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `simulationScheduler` | `SimulationScheduler` | A named SimulationScheduler value or helper for simulation scheduler. Grouping it here keeps this owner's related work together. |
| `excelExportService` | `ExcelExportService` | A named ExcelExportService value or helper for excel export service. Grouping it here keeps this owner's related work together. |

Use-case: keep `simulationScheduler`, `excelExportService` together while export controller carries out its responsibility.


### `exchange/system-control/src/main/java/com/replayexchange/systemcontrol/controller/SetupController.java`

[Open source](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/controller/SetupController.java)

#### `SetupController`

A named owner of related data and actions. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `setupService` | `SimulationSetupService` | Unique entries for setup service. |
| `csvMarketDataSource` | `CsvImportService` | A named CsvImportService value or helper for csv market data source. Grouping it here keeps this owner's related work together. |
| `yahooMarketDataSource` | `YahooHistoryClient` | A named YahooHistoryClient value or helper for yahoo market data source. Grouping it here keeps this owner's related work together. |
| `simulationScheduler` | `SimulationScheduler` | A named SimulationScheduler value or helper for simulation scheduler. Grouping it here keeps this owner's related work together. |
| `holidayCalendar` | `com.replayexchange.systemcontrol.service.TradingHolidayCalendar` | A named TradingHolidayCalendar value or helper for holiday calendar. Grouping it here keeps this owner's related work together. |

Use-case: keep `setupService`, `csvMarketDataSource`, `yahooMarketDataSource`, `simulationScheduler` together while setup controller carries out its responsibility.


### `exchange/system-control/src/main/java/com/replayexchange/systemcontrol/dto/BackgroundTraderSettings.java`

[Open source](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/dto/BackgroundTraderSettings.java)

#### `BackgroundTraderSettings`

A named bundle of data. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `sigma` | `double` | A number recording sigma. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `kappa` | `double` | A number recording kappa. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `arrivalRate` | `double` | A number recording arrival rate. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `marketableProbability` | `double` | A number recording marketable probability. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `levels` | `int` | A number recording levels. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `spacingTicks` | `int` | A number recording spacing ticks. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `sizeMean` | `double` | A number recording size mean. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `sizeSigma` | `double` | A number recording size sigma. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `cancelRate` | `double` | A number recording cancel rate. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |

Use-case: keep `sigma`, `kappa`, `arrivalRate`, `marketableProbability` together while background trader settings carries out its responsibility.


### `exchange/system-control/src/main/java/com/replayexchange/systemcontrol/model/HistoricalCandle.java`

[Open source](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/model/HistoricalCandle.java)

#### `HistoricalCandle`

A named bundle of data. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `ts` | `long` | A number recording ts. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `o` | `long` | A number recording o. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `h` | `long` | A number recording h. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `l` | `long` | A number recording l. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `c` | `long` | A number recording c. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `v` | `long` | A number recording v. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |

Use-case: keep `ts`, `o`, `h`, `l` together while historical candle carries out its responsibility.


### `exchange/system-control/src/main/java/com/replayexchange/systemcontrol/model/HistoricalReplay.java`

[Open source](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/model/HistoricalReplay.java)

#### `HistoricalReplay`

A named bundle of data. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `instruments` | `List<Series>` | An ordered collection for instruments. |
| `start` | `long` | A number recording start. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `end` | `long` | A number recording end. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `intervalMs` | `long` | A number recording interval ms. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `seed` | `long` | A number recording seed. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |

Use-case: keep `instruments`, `start`, `end`, `intervalMs` together while historical replay carries out its responsibility.

#### `Series`

A named bundle of data. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `instrument` | `TradingInstrument` | A named TradingInstrument value or helper for instrument. Grouping it here keeps this owner's related work together. |
| `candles` | `List<HistoricalCandle>` | An ordered collection for candles. |
| `initialReference` | `long` | A number recording initial reference. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |

Use-case: keep `instrument`, `candles`, `initialReference` together while series carries out its responsibility.


### `exchange/system-control/src/main/java/com/replayexchange/systemcontrol/model/PriceBand.java`

[Open source](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/model/PriceBand.java)

#### `PriceBand`

A named bundle of data. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `lower` | `long` | A number recording lower. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `upper` | `long` | A number recording upper. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |

Use-case: keep `lower`, `upper` together while price band carries out its responsibility.


### `exchange/system-control/src/main/java/com/replayexchange/systemcontrol/model/TradingInstrument.java`

[Open source](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/model/TradingInstrument.java)

#### `TradingInstrument`

A named bundle of data. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `symbol` | `String` | Text or a single character naming symbol. |
| `segment` | `Segment` | A named Segment value or helper for segment. Grouping it here keeps this owner's related work together. |
| `underlying` | `String` | Text or a single character naming underlying. |
| `expiry` | `int` | A number recording expiry. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `strike` | `long` | A number recording strike. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `putCall` | `Integer` | A named Integer value or helper for put call. Grouping it here keeps this owner's related work together. |
| `lotSize` | `long` | A number recording lot size. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `tickSize` | `long` | A number recording tick size. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `bandPercent` | `double` | A number recording band percent. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `prevClose` | `Long` | A named Long value or helper for prev close. Grouping it here keeps this owner's related work together. |
| `circuitPercent` | `double` | A number recording circuit percent. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `rallyPercent` | `double` | A number recording rally percent. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |

Use-case: keep `symbol`, `segment`, `underlying`, `expiry` together while trading instrument carries out its responsibility.


### `exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/clock/SimulationClockService.java`

[Open source](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/clock/SimulationClockService.java)

#### `SimulationClockService`

A named owner of related data and actions. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `sharedClockView` | `SharedClockView` | A named SharedClockView value or helper for shared clock view. Grouping it here keeps this owner's related work together. |
| `time` | `long` | A number recording time. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `end` | `long` | A number recording end. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `isFrozen` | `boolean` | A yes/no flag for is frozen. |
| `phase` | `byte` | A number recording phase. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |

Use-case: keep `sharedClockView`, `time`, `end`, `isFrozen` together while simulation clock service carries out its responsibility.


### `exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/CsvImportService.java`

[Open source](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/CsvImportService.java)

#### `CsvImportService`

A named owner of related data and actions. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `uploadsById` | `Map<String, ParsedCsvResult>` | A key-to-value lookup for uploads by id. |
| `IST` | `ZoneId` | A named ZoneId value or helper for ist. Grouping it here keeps this owner's related work together. |

Use-case: keep `uploadsById`, `IST` together while csv import service carries out its responsibility.

#### `ParsedCsvResult`

A named bundle of data. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `uploadId` | `String` | Text or a single character naming upload id. |
| `instrument` | `TradingInstrument` | A named TradingInstrument value or helper for instrument. Grouping it here keeps this owner's related work together. |
| `candles` | `List<HistoricalCandle>` | An ordered collection for candles. |
| `errors` | `List<String>` | An ordered collection for errors. |

Use-case: keep `uploadId`, `instrument`, `candles`, `errors` together while parsed csv result carries out its responsibility.

Temporary grouped values used by its functions:

- `CsvImportService.candles` (line 105, `List<HistoricalCandle>`): An ordered collection for candles. It exists for the current operation, rather than defining a new shared service.
- `CsvImportService.errors` (line 107, `List<String>`): An ordered collection for errors. It exists for the current operation, rather than defining a new shared service.
- `CsvImportService.candle` (line 169, `HistoricalCandle`): A named HistoricalCandle value or helper for candle. Grouping it here keeps this owner's related work together. It exists for the current operation, rather than defining a new shared service.
- `CsvImportService.timestamps` (line 217, `Set<Long>`): Unique entries for timestamps. It exists for the current operation, rather than defining a new shared service.
- `CsvImportService.result` (line 243, `ParsedCsvResult`): A named ParsedCsvResult value or helper for result. Grouping it here keeps this owner's related work together. It exists for the current operation, rather than defining a new shared service.

### `exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/InstrumentCatalogue.java`

[Open source](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/InstrumentCatalogue.java)

#### `InstrumentCatalogue`

A named owner of related data and actions. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `SOURCE` | `URI` | A named URI value or helper for source. Grouping it here keeps this owner's related work together. |
| `mapper` | `ObjectMapper` | A key-to-value lookup for mapper. |
| `client` | `HttpClient` | A named HttpClient value or helper for client. Grouping it here keeps this owner's related work together. |
| `instruments` | `List<JsonNode>` | An ordered collection for instruments. |
| `refreshed` | `Instant` | A named Instant value or helper for refreshed. Grouping it here keeps this owner's related work together. |


Use-case: keep `SOURCE`, `mapper`, `client`, `instruments` together while instrument catalogue carries out its responsibility.

Temporary grouped values used by its functions:

- `InstrumentCatalogue.bySymbol` (line 77, `Map<String, JsonNode>`): A key-to-value lookup for by symbol. It exists for the current operation, rather than defining a new shared service.
- `InstrumentCatalogue.item` (line 89, `collection or grouped value`): A named collection or grouped value value or helper for item. Grouping it here keeps this owner's related work together. It exists for the current operation, rather than defining a new shared service.

### `exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/PriceConversion.java`

[Open source](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/PriceConversion.java)

#### `PriceConversion`

A named owner of related data and actions. Its functions are described in the blueprint.

No stored fields are declared here. This definition supplies behavior or a contract rather than another persistent collection.

Use-case: choose or call the price conversion behavior without storing a separate copy of order history here.


### `exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/reporting/EventLogRecorder.java`

[Open source](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/reporting/EventLogRecorder.java)

#### `EventLogRecorder`

A named owner of related data and actions. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `events` | `List<ExecutionEvent>` | An ordered collection for events. |
| `depths` | `List<DepthSnapshot>` | An ordered collection for depths. |
| `histories` | `List<JsonNode>` | An ordered collection for histories. |
| `notices` | `List<Map<String, Object>>` | A key-to-value lookup for notices. |
| `latestDepthByInstrument` | `Map<Integer, DepthSnapshot>` | A key-to-value lookup for latest depth by instrument. |
| `lastPriceByInstrument` | `Map<Integer, Long>` | A key-to-value lookup for last price by instrument. |
| `latestOrderByKey` | `Map<Long, ExecutionEvent>` | A key-to-value lookup for latest order by key. |
| `acknowledgements` | `Set<Long>` | Unique entries for acknowledgements. |
| `heartbeatNanos` | `long` | A number recording heartbeat nanos. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `failure` | `String` | Text or a single character naming failure. |
| `totalTrades` | `long` | A number recording total trades. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `totalClientOrders` | `long` | A number recording total client orders. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `anchorHits` | `long` | A number recording anchor hits. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `anchorMisses` | `long` | A number recording anchor misses. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `latestTradeId` | `long` | A number recording latest trade id. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `objectMapper` | `ObjectMapper` | A key-to-value lookup for object mapper. |

Use-case: keep `events`, `depths`, `histories`, `notices` together while event log recorder carries out its responsibility.

#### `Snapshot`

A named bundle of data. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `events` | `List<ExecutionEvent>` | An ordered collection for events. |
| `depths` | `List<DepthSnapshot>` | An ordered collection for depths. |
| `histories` | `List<JsonNode>` | An ordered collection for histories. |
| `notices` | `List<Map<String, Object>>` | A key-to-value lookup for notices. |
| `failure` | `String` | Text or a single character naming failure. |

Use-case: keep `events`, `depths`, `histories`, `notices` together while snapshot carries out its responsibility.


### `exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/reporting/ExcelExportService.java`

[Open source](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/reporting/ExcelExportService.java)

#### `ExcelExportService`

A named owner of related data and actions. Its functions are described in the blueprint.

No stored fields are declared here. This definition supplies behavior or a contract rather than another persistent collection.

Use-case: choose or call the excel export service behavior without storing a separate copy of order history here.

#### `SheetWriter`

A named owner of related data and actions. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `workbook` | `SXSSFWorkbook` | A named SXSSFWorkbook value or helper for workbook. Grouping it here keeps this owner's related work together. |
| `name` | `String` | Text or a single character naming name. |
| `headers` | `List<String>` | An ordered collection for headers. |
| `sheet` | `Sheet` | A named Sheet value or helper for sheet. Grouping it here keeps this owner's related work together. |
| `rowIndex` | `int` | A number recording row index. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `part` | `int` | A number recording part. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |

Use-case: keep `workbook`, `name`, `headers`, `sheet` together while sheet writer carries out its responsibility.

Temporary grouped values used by its functions:

- `ExcelExportService.run` (line 32, `SheetWriter`): A named SheetWriter value or helper for run. Grouping it here keeps this owner's related work together. It exists for the current operation, rather than defining a new shared service.
- `ExcelExportService.orders` (line 37, `SheetWriter`): A named SheetWriter value or helper for orders. Grouping it here keeps this owner's related work together. It exists for the current operation, rather than defining a new shared service.
- `ExcelExportService.trades` (line 54, `SheetWriter`): A named SheetWriter value or helper for trades. Grouping it here keeps this owner's related work together. It exists for the current operation, rather than defining a new shared service.
- `ExcelExportService.tradeIds` (line 68, `Set<Long>`): Unique entries for trade ids. It exists for the current operation, rather than defining a new shared service.
- `ExcelExportService.candlesByKey` (line 69, `Map<String, long[]>`): Numbered slots for candles by key. Direct positions and a bounded layout make repeated access predictable. It exists for the current operation, rather than defining a new shared service.
- `ExcelExportService.candle` (line 101, `long[]`): Numbered slots for candle. Direct positions and a bounded layout make repeated access predictable. It exists for the current operation, rather than defining a new shared service.
- `ExcelExportService.market` (line 123, `SheetWriter`): A named SheetWriter value or helper for market. Grouping it here keeps this owner's related work together. It exists for the current operation, rather than defining a new shared service.
- `ExcelExportService.depthHeaders` (line 153, `List<String>`): An ordered collection for depth headers. It exists for the current operation, rather than defining a new shared service.
- `ExcelExportService.values` (line 161, `List<Object>`): An ordered collection for values. It exists for the current operation, rather than defining a new shared service.
- `ExcelExportService.events` (line 171, `SheetWriter`): A named SheetWriter value or helper for events. Grouping it here keeps this owner's related work together. It exists for the current operation, rather than defining a new shared service.
- `ExcelExportService.history` (line 175, `SheetWriter`): A named SheetWriter value or helper for history. Grouping it here keeps this owner's related work together. It exists for the current operation, rather than defining a new shared service.

### `exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/SimulationSetupService.java`

[Open source](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/SimulationSetupService.java)

#### `SimulationSetupService`

A named owner of related data and actions. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `sourcesByName` | `Map<String, HistoricalDataClient>` | A key-to-value lookup for sources by name. |
| `presets` | `JsonNode` | A tree of named message fields for presets. |
| `catalogue` | `InstrumentCatalogue` | A named InstrumentCatalogue value or helper for catalogue. Grouping it here keeps this owner's related work together. |
| `objectMapper` | `ObjectMapper` | A key-to-value lookup for object mapper. |

Use-case: keep `sourcesByName`, `presets`, `catalogue`, `objectMapper` together while simulation setup service carries out its responsibility.

#### `Selection`

A named bundle of data. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `instrument` | `TradingInstrument` | A named TradingInstrument value or helper for instrument. Grouping it here keeps this owner's related work together. |
| `source` | `String` | Text or a single character naming source. |
| `reference` | `String` | Text or a single character naming reference. |
| `day` | `LocalDate` | A named LocalDate value or helper for day. Grouping it here keeps this owner's related work together. |

Use-case: keep `instrument`, `source`, `reference`, `day` together while selection carries out its responsibility.

#### `Request`

A named bundle of data. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `instruments` | `List<Selection>` | An ordered collection for instruments. |
| `day` | `LocalDate` | A named LocalDate value or helper for day. Grouping it here keeps this owner's related work together. |
| `intervalMinutes` | `int` | A number recording interval minutes. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `windowStart` | `Long` | A named Long value or helper for window start. Grouping it here keeps this owner's related work together. |
| `windowEnd` | `Long` | A named Long value or helper for window end. Grouping it here keeps this owner's related work together. |
| `preset` | `String` | Text or a single character naming preset. |
| `parameters` | `BackgroundTraderSettings` | Unique entries for parameters. |
| `overrides` | `Map<String, BackgroundTraderSettings>` | A key-to-value lookup for overrides. |
| `seed` | `long` | A number recording seed. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `anchor` | `AnchorSettings` | Unique entries for anchor. |

Use-case: keep `instruments`, `day`, `intervalMinutes`, `windowStart` together while request carries out its responsibility.

#### `AnchorSettings`

A named bundle of data. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `leadSeconds` | `double` | A number recording lead seconds. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `toleranceSeconds` | `double` | A number recording tolerance seconds. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `slices` | `int` | A number recording slices. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |

Use-case: keep `leadSeconds`, `toleranceSeconds`, `slices` together while anchor settings carries out its responsibility.

#### `Prepared`

A named bundle of data. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `replay` | `HistoricalReplay` | A named HistoricalReplay value or helper for replay. Grouping it here keeps this owner's related work together. |
| `parameters` | `List<BackgroundTraderSettings>` | Unique entries for parameters. |
| `errors` | `List<String>` | An ordered collection for errors. |

Use-case: keep `replay`, `parameters`, `errors` together while prepared carries out its responsibility.

Temporary grouped values used by its functions:

- `SimulationSetupService.series` (line 109, `List<HistoricalReplay.Series>`): An ordered collection for series. It exists for the current operation, rather than defining a new shared service.
- `SimulationSetupService.parameters` (line 110, `List<BackgroundTraderSettings>`): Unique entries for parameters. It exists for the current operation, rather than defining a new shared service.
- `SimulationSetupService.errors` (line 111, `List<String>`): An ordered collection for errors. It exists for the current operation, rather than defining a new shared service.
- `SimulationSetupService.symbols` (line 112, `Set<String>`): Unique entries for symbols. It exists for the current operation, rather than defining a new shared service.
- `SimulationSetupService.defaults` (line 113, `BackgroundTraderSettings`): Unique entries for defaults. It exists for the current operation, rather than defining a new shared service.
- `SimulationSetupService.selected` (line 169, `List<HistoricalCandle>`): An ordered collection for selected. It exists for the current operation, rather than defining a new shared service.
- `SimulationSetupService.values` (line 224, `JsonNode`): A tree of named message fields for values. It exists for the current operation, rather than defining a new shared service.

### `exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/trading/AnchorTrader.java`

[Open source](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/trading/AnchorTrader.java)

#### `AnchorTrader`

A named owner of related data and actions. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `pinsByInstrument` | `Map<Integer, Pin>` | A key-to-value lookup for pins by instrument. |
| `completedByInstrument` | `Map<Integer, Long>` | A key-to-value lookup for completed by instrument. |

Use-case: keep `pinsByInstrument`, `completedByInstrument` together while anchor trader carries out its responsibility.

#### `Pin`

A named owner of related data and actions. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `targetTime` | `long` | A number recording target time. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `target` | `long` | A number recording target. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `startPrice` | `long` | A number recording start price. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `lastAttempt` | `long` | A number recording last attempt. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `eventStart` | `long` | A number recording event start. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `slice` | `int` | A number recording slice. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `pendingBuy` | `long` | A number recording pending buy. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `pendingSell` | `long` | A number recording pending sell. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `hasPair` | `boolean` | A yes/no flag for has pair. |

Use-case: keep `targetTime`, `target`, `startPrice`, `lastAttempt` together while pin carries out its responsibility.


### `exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/trading/CommandPublisher.java`

[Open source](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/trading/CommandPublisher.java)

#### `CommandPublisher`

A named owner of related data and actions. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `controlPipe` | `OneToOneRingBuffer` | A block of message storage for control pipe. |
| `anchorPipe` | `OneToOneRingBuffer` | A block of message storage for anchor pipe. |
| `ambientPipe` | `OneToOneRingBuffer` | A block of message storage for ambient pipe. |
| `buffer` | `UnsafeBuffer` | A block of message storage for buffer. |
| `historyBuffer` | `UnsafeBuffer` | A block of message storage for history buffer. |
| `nextId` | `long` | A number recording next id. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |

Use-case: keep `controlPipe`, `anchorPipe`, `ambientPipe`, `buffer` together while command publisher carries out its responsibility.

Temporary grouped values used by its functions:

- `CommandPublisher.length` (line 151, `int`): A number recording length. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. It exists for the current operation, rather than defining a new shared service.

### `exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/trading/EventPath.java`

[Open source](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/trading/EventPath.java)

#### `EventPath`

A named bundle of data. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `replay` | `PathProvider` | A named PathProvider value or helper for replay. Grouping it here keeps this owner's related work together. |
| `instrument` | `int` | A number recording instrument. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `startsAt` | `long` | A number recording starts at. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `durationMs` | `long` | A number recording duration ms. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `initialPrice` | `long` | A number recording initial price. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `targetPrice` | `long` | A number recording target price. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `tickSize` | `long` | A number recording tick size. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `rampFraction` | `double` | A number recording ramp fraction. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `holdEndFraction` | `double` | A number recording hold end fraction. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `isFast` | `boolean` | A yes/no flag for is fast. |

Use-case: keep `replay`, `instrument`, `startsAt`, `durationMs` together while event path carries out its responsibility.


### `exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/trading/LiquidityProvider.java`

[Open source](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/trading/LiquidityProvider.java)

#### `LiquidityProvider`

A named owner of related data and actions. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `quotesByInstrument` | `Map<Integer, List<Long>>` | A key-to-value lookup for quotes by instrument. |
| `centersByInstrument` | `Map<Integer, Long>` | A key-to-value lookup for centers by instrument. |

Use-case: keep `quotesByInstrument`, `centersByInstrument` together while liquidity provider carries out its responsibility.

Temporary grouped values used by its functions:

- `LiquidityProvider.oldQuotes` (line 45, `collection or grouped value`): A named collection or grouped value value or helper for old quotes. Grouping it here keeps this owner's related work together. It exists for the current operation, rather than defining a new shared service.
- `LiquidityProvider.quotes` (line 51, `List<Long>`): An ordered collection for quotes. It exists for the current operation, rather than defining a new shared service.

### `exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/trading/NoiseTrader.java`

[Open source](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/trading/NoiseTrader.java)

#### `NoiseTrader`

A named owner of related data and actions. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `ordersByInstrument` | `Map<Integer, List<Long>>` | A key-to-value lookup for orders by instrument. |
| `shockByInstrument` | `Map<Integer, Double>` | A key-to-value lookup for shock by instrument. |

Use-case: keep `ordersByInstrument`, `shockByInstrument` together while noise trader carries out its responsibility.

Temporary grouped values used by its functions:

- `NoiseTrader.orders` (line 42, `ArrayList<>`): An ordered collection for orders. It exists for the current operation, rather than defining a new shared service.

### `exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/trading/PathProvider.java`

[Open source](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/trading/PathProvider.java)

#### `PathProvider`

A contract listing required actions. Its functions are described in the blueprint.

No stored fields are declared here. This definition supplies behavior or a contract rather than another persistent collection.

Use-case: choose or call the path provider behavior without storing a separate copy of order history here.


### `exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/trading/ReplayPath.java`

[Open source](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/trading/ReplayPath.java)

#### `ReplayPath`

A named owner of related data and actions. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `replay` | `HistoricalReplay` | A named HistoricalReplay value or helper for replay. Grouping it here keeps this owner's related work together. |

Use-case: keep `replay` together while replay path carries out its responsibility.


### `exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/trading/SimulationScheduler.java`

[Open source](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/trading/SimulationScheduler.java)

#### `SimulationScheduler`

A named owner of related data and actions. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `tradingRunId` | `String` | Text or a single character naming trading run id. |
| `executor` | `ScheduledExecutorService` | A managed worker and its waiting work for executor. |
| `exportExecutor` | `ExecutorService` | A managed worker and its waiting work for export executor. |
| `shmInitializer` | `SharedMemoryInitializer` | A named SharedMemoryInitializer value or helper for shm initializer. Grouping it here keeps this owner's related work together. |
| `shmChannel` | `SharedMemoryConnection` | A named SharedMemoryConnection value or helper for shm channel. Grouping it here keeps this owner's related work together. |
| `sharedClockView` | `SharedClockView` | A named SharedClockView value or helper for shared clock view. Grouping it here keeps this owner's related work together. |
| `instrumentTable` | `SharedInstrumentTable` | A named SharedInstrumentTable value or helper for instrument table. Grouping it here keeps this owner's related work together. |
| `eventReader` | `EventReader` | A named EventReader value or helper for event reader. Grouping it here keeps this owner's related work together. |
| `simulationClockService` | `SimulationClockService` | A named SimulationClockService value or helper for simulation clock service. Grouping it here keeps this owner's related work together. |
| `commandPublisher` | `CommandPublisher` | A named CommandPublisher value or helper for command publisher. Grouping it here keeps this owner's related work together. |
| `eventLogRecorder` | `EventLogRecorder` | A named EventLogRecorder value or helper for event log recorder. Grouping it here keeps this owner's related work together. |
| `excelExportService` | `ExcelExportService` | A named ExcelExportService value or helper for excel export service. Grouping it here keeps this owner's related work together. |
| `systemTraders` | `List<SystemTrader>` | An ordered collection for system traders. |
| `objectMapper` | `ObjectMapper` | A key-to-value lookup for object mapper. |
| `setupService` | `SimulationSetupService` | Unique entries for setup service. |
| `isManualClock` | `boolean` | A yes/no flag for is manual clock. |
| `exportDirectory` | `Path` | A named Path value or helper for export directory. Grouping it here keeps this owner's related work together. |
| `context` | `TraderContext` | A named TraderContext value or helper for context. Grouping it here keeps this owner's related work together. |
| `request` | `SimulationSetupService.Request` | Unique entries for request. |
| `failure` | `String` | Text or a single character naming failure. |
| `startCorrelation` | `long` | A number recording start correlation. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `endCorrelation` | `long` | A number recording end correlation. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `endRequestedNanos` | `long` | A number recording end requested nanos. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `isStarting` | `boolean` | A yes/no flag for is starting. |
| `isEnding` | `boolean` | A yes/no flag for is ending. |
| `isFinalExportScheduled` | `boolean` | A yes/no flag for is final export scheduled. |
| `isDrainingFinalOrders` | `boolean` | A yes/no flag for is draining final orders. |
| `isResetting` | `boolean` | A yes/no flag for is resetting. |
| `resetCorrelation` | `long` | A number recording reset correlation. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `eventKindsByInstrument` | `Map<Integer, MarketEventKind>` | A key-to-value lookup for event kinds by instrument. |
| `finalExport` | `String` | Text or a single character naming final export. |
| `exportFailure` | `String` | Text or a single character naming export failure. |

Use-case: keep `tradingRunId`, `executor`, `exportExecutor`, `shmInitializer` together while simulation scheduler carries out its responsibility.

#### `ExportInput`

A named bundle of data. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `replay` | `HistoricalReplay` | A named HistoricalReplay value or helper for replay. Grouping it here keeps this owner's related work together. |
| `log` | `EventLogRecorder.Snapshot` | A named Snapshot value or helper for log. Grouping it here keeps this owner's related work together. |
| `configuration` | `String` | Text or a single character naming configuration. |

Use-case: keep `replay`, `log`, `configuration` together while export input carries out its responsibility.

Temporary grouped values used by its functions:

- `SimulationScheduler.config` (line 142, `JsonNode`): A tree of named message fields for config. It exists for the current operation, rather than defining a new shared service.
- `SimulationScheduler.eventConfig` (line 251, `JsonNode`): A tree of named message fields for event config. It exists for the current operation, rather than defining a new shared service.
- `SimulationScheduler.shape` (line 261, `JsonNode`): A tree of named message fields for shape. It exists for the current operation, rather than defining a new shared service.
- `SimulationScheduler.iterator` (line 413, `collection or grouped value`): A named collection or grouped value value or helper for iterator. Grouping it here keeps this owner's related work together. It exists for the current operation, rather than defining a new shared service.
- `SimulationScheduler.status` (line 556, `Map<String, Object>`): A key-to-value lookup for status. It exists for the current operation, rather than defining a new shared service.
- `SimulationScheduler.activeEvents` (line 577, `List<Map<String, Object>>`): A key-to-value lookup for active events. It exists for the current operation, rather than defining a new shared service.

### `exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/trading/SystemTrader.java`

[Open source](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/trading/SystemTrader.java)

#### `SystemTrader`

A contract listing required actions. Its functions are described in the blueprint.

No stored fields are declared here. This definition supplies behavior or a contract rather than another persistent collection.

Use-case: choose or call the system trader behavior without storing a separate copy of order history here.


### `exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/trading/TraderContext.java`

[Open source](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/trading/TraderContext.java)

#### `TraderContext`

A named bundle of data. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `replay` | `HistoricalReplay` | A named HistoricalReplay value or helper for replay. Grouping it here keeps this owner's related work together. |
| `parameters` | `List<BackgroundTraderSettings>` | Unique entries for parameters. |
| `publisher` | `CommandPublisher` | A named CommandPublisher value or helper for publisher. Grouping it here keeps this owner's related work together. |
| `recorder` | `EventLogRecorder` | A named EventLogRecorder value or helper for recorder. Grouping it here keeps this owner's related work together. |
| `random` | `RandomGenerator` | A named RandomGenerator value or helper for random. Grouping it here keeps this owner's related work together. |
| `eventsByInstrument` | `Map<Integer, EventPath>` | A key-to-value lookup for events by instrument. |
| `replayPath` | `PathProvider` | A named PathProvider value or helper for replay path. Grouping it here keeps this owner's related work together. |
| `anchorLeadMs` | `long` | A number recording anchor lead ms. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `anchorToleranceMs` | `long` | A number recording anchor tolerance ms. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `anchorSlices` | `int` | A number recording anchor slices. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `eventPinMs` | `long` | A number recording event pin ms. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |

Use-case: keep `replay`, `parameters`, `publisher`, `recorder` together while trader context carries out its responsibility.


### `exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/TradingHolidayCalendar.java`

[Open source](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/service/TradingHolidayCalendar.java)

#### `TradingHolidayCalendar`

A named owner of related data and actions. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `cachedDates` | `List<String>` | An ordered collection for cached dates. |
| `expires` | `Instant` | A named Instant value or helper for expires. Grouping it here keeps this owner's related work together. |
| `client` | `HttpClient` | A named HttpClient value or helper for client. Grouping it here keeps this owner's related work together. |

Use-case: keep `cachedDates`, `expires`, `client` together while trading holiday calendar carries out its responsibility.

Temporary grouped values used by its functions:

- `TradingHolidayCalendar.cash` (line 29, `ObjectMapper`): A key-to-value lookup for cash. It exists for the current operation, rather than defining a new shared service.
- `TradingHolidayCalendar.dates` (line 31, `Set<String>`): Unique entries for dates. It exists for the current operation, rather than defining a new shared service.

### `exchange/system-control/src/main/java/com/replayexchange/systemcontrol/SystemControlApplication.java`

[Open source](../exchange/system-control/src/main/java/com/replayexchange/systemcontrol/SystemControlApplication.java)

#### `SystemControlApplication`

A named owner of related data and actions. Its functions are described in the blueprint.

No stored fields are declared here. This definition supplies behavior or a contract rather than another persistent collection.

Use-case: choose or call the system control application behavior without storing a separate copy of order history here.


### `exchange/system-control/src/test/java/com/replayexchange/systemcontrol/ControlContractTest.java`

[Open source](../exchange/system-control/src/test/java/com/replayexchange/systemcontrol/ControlContractTest.java)

#### `ControlContractTest`

A named owner of related data and actions. This is a controlled test helper.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `START` | `long` | A number recording start. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |

Use-case: keep `START` together while control contract test carries out its responsibility.

Temporary grouped values used by its functions:

- `ControlContractTest.view` (line 82, `SharedClockView`): A named SharedClockView value or helper for view. Grouping it here keeps this owner's related work together. It exists for the current operation, rather than defining a new shared service.
- `ControlContractTest.recorder` (line 110, `EventLogRecorder`): A named EventLogRecorder value or helper for recorder. Grouping it here keeps this owner's related work together. It exists for the current operation, rather than defining a new shared service.
- `ControlContractTest.output` (line 112, `ByteArrayOutputStream`): A named ByteArrayOutputStream value or helper for output. Grouping it here keeps this owner's related work together. It exists for the current operation, rather than defining a new shared service.

### `exchange/system-control/src/test/java/com/replayexchange/systemcontrol/IndependentSourceDatesTest.java`

[Open source](../exchange/system-control/src/test/java/com/replayexchange/systemcontrol/IndependentSourceDatesTest.java)

#### `IndependentSourceDatesTest`

A named owner of related data and actions. This is a controlled test helper.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `source` | `CsvImportService` | A named CsvImportService value or helper for source. Grouping it here keeps this owner's related work together. |

Use-case: keep `source` together while independent source dates test carries out its responsibility.

Temporary grouped values used by its functions:

- `IndependentSourceDatesTest.selections` (line 35, `SimulationSetupService.Selection`): Unique entries for selections. It exists for the current operation, rather than defining a new shared service.
- `IndependentSourceDatesTest.setup` (line 37, `SimulationSetupService`): Unique entries for setup. It exists for the current operation, rather than defining a new shared service.
- `IndependentSourceDatesTest.prepared` (line 38, `SimulationSetupService.Request`): Unique entries for prepared. It exists for the current operation, rather than defining a new shared service.
- `IndependentSourceDatesTest.sliced` (line 44, `SimulationSetupService.Request`): Unique entries for sliced. It exists for the current operation, rather than defining a new shared service.

### `exchange/system-control/src/test/java/com/replayexchange/systemcontrol/InstrumentCatalogueTest.java`

[Open source](../exchange/system-control/src/test/java/com/replayexchange/systemcontrol/InstrumentCatalogueTest.java)

#### `InstrumentCatalogueTest`

A named owner of related data and actions. This is a controlled test helper.

No stored fields are declared here. This definition supplies behavior or a contract rather than another persistent collection.

Use-case: choose or call the instrument catalogue test behavior without storing a separate copy of order history here.

Temporary grouped values used by its functions:

- `InstrumentCatalogueTest.mapper` (line 11, `ObjectMapper`): A key-to-value lookup for mapper. It exists for the current operation, rather than defining a new shared service.

### `exchange/system-control/src/test/java/com/replayexchange/systemcontrol/UiReadModelTest.java`

[Open source](../exchange/system-control/src/test/java/com/replayexchange/systemcontrol/UiReadModelTest.java)

#### `UiReadModelTest`

A named owner of related data and actions. This is a controlled test helper.

No stored fields are declared here. This definition supplies behavior or a contract rather than another persistent collection.

Use-case: choose or call the ui read model test behavior without storing a separate copy of order history here.

Temporary grouped values used by its functions:

- `UiReadModelTest.mapper` (line 18, `ObjectMapper`): A key-to-value lookup for mapper. It exists for the current operation, rather than defining a new shared service.
- `UiReadModelTest.anchor` (line 19, `collection or grouped value`): A named collection or grouped value value or helper for anchor. Grouping it here keeps this owner's related work together. It exists for the current operation, rather than defining a new shared service.
- `UiReadModelTest.recorder` (line 35, `EventLogRecorder`): A named EventLogRecorder value or helper for recorder. Grouping it here keeps this owner's related work together. It exists for the current operation, rather than defining a new shared service.

### `exchange/system-control/src/test/java/com/replayexchange/systemcontrol/YahooHistoryClientTest.java`

[Open source](../exchange/system-control/src/test/java/com/replayexchange/systemcontrol/YahooHistoryClientTest.java)

#### `YahooHistoryClientTest`

A named owner of related data and actions. This is a controlled test helper.

No stored fields are declared here. This definition supplies behavior or a contract rather than another persistent collection.

Use-case: choose or call the yahoo history client test behavior without storing a separate copy of order history here.

Temporary grouped values used by its functions:

- `YahooHistoryClientTest.bytes` (line 28, `byte[]`): Numbered slots for bytes. Direct positions and a bounded layout make repeated access predictable. It exists for the current operation, rather than defining a new shared service.
- `YahooHistoryClientTest.client` (line 36, `YahooHistoryClient`): A named YahooHistoryClient value or helper for client. Grouping it here keeps this owner's related work together. It exists for the current operation, rather than defining a new shared service.

### `trading/order-sdk/src/main/java/com/replayexchange/sdk/client/FixClient.java`

[Open source](../trading/order-sdk/src/main/java/com/replayexchange/sdk/client/FixClient.java)

#### `FixClient`

A named owner of related data and actions. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `initiator` | `SocketInitiator` | A named SocketInitiator value or helper for initiator. Grouping it here keeps this owner's related work together. |
| `sessionsByName` | `Map<String, SessionID>` | A key-to-value lookup for sessions by name. |
| `runner` | `OrderRunner` | A named OrderRunner value or helper for runner. Grouping it here keeps this owner's related work together. |
| `reportObserver` | `java.util.function.BiConsumer<String, Map<Integer, String>>` | A key-to-value lookup for report observer. |

Use-case: keep `initiator`, `sessionsByName`, `runner`, `reportObserver` together while fix client carries out its responsibility.

Temporary grouped values used by its functions:

- `FixClient.connections` (line 34, `LinkedHashMap<String, Boolean>`): A lookup that keeps arrival order for connections. It exists for the current operation, rather than defining a new shared service.
- `FixClient.configuredSessions` (line 56, `HashSet<SessionID>`): Unique entries for membership checks for configured sessions. It exists for the current operation, rather than defining a new shared service.
- `FixClient.tags` (line 120, `LinkedHashMap<Integer, String>`): A lookup that keeps arrival order for tags. It exists for the current operation, rather than defining a new shared service.

### `trading/order-sdk/src/main/java/com/replayexchange/sdk/client/OrderCommandEncoder.java`

[Open source](../trading/order-sdk/src/main/java/com/replayexchange/sdk/client/OrderCommandEncoder.java)

#### `OrderCommandEncoder`

A named owner of related data and actions. Its functions are described in the blueprint.

No stored fields are declared here. This definition supplies behavior or a contract rather than another persistent collection.

Use-case: choose or call the order command encoder behavior without storing a separate copy of order history here.

Temporary grouped values used by its functions:

- `OrderCommandEncoder.tags` (line 32, `java.util.HashMap<>`): A key-to-value lookup for tags. It exists for the current operation, rather than defining a new shared service.

### `trading/order-sdk/src/main/java/com/replayexchange/sdk/client/OrderScenarioExchange.java`

[Open source](../trading/order-sdk/src/main/java/com/replayexchange/sdk/client/OrderScenarioExchange.java)

#### `OrderScenarioExchange`

A named owner of related data and actions. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `sessionsByName` | `Map<String, Integer>` | A key-to-value lookup for sessions by name. |
| `instrumentsBySymbol` | `Map<String, Integer>` | A key-to-value lookup for instruments by symbol. |
| `namesBySession` | `Map<Integer, String>` | A key-to-value lookup for names by session. |
| `versionsBySession` | `Map<Integer, String>` | A key-to-value lookup for versions by session. |
| `idsByIdentity` | `Map<Identity, Long>` | A key-to-value lookup for ids by identity. |
| `requestsById` | `Map<Long, OrderRequest>` | A key-to-value lookup for requests by id. |
| `reports` | `List<Map<Integer, String>>` | A key-to-value lookup for reports. |
| `clock` | `SharedClockView` | A named SharedClockView value or helper for clock. Grouping it here keeps this owner's related work together. |
| `instruments` | `SharedInstrumentTable` | A named SharedInstrumentTable value or helper for instruments. Grouping it here keeps this owner's related work together. |
| `registry` | `AnnotationConfigApplicationContext` | A named AnnotationConfigApplicationContext value or helper for registry. Grouping it here keeps this owner's related work together. |
| `buffer` | `UnsafeBuffer` | A block of message storage for buffer. |
| `engine` | `OrderMatchingService` | A named OrderMatchingService value or helper for engine. Grouping it here keeps this owner's related work together. |
| `runner` | `OrderRunner` | A named OrderRunner value or helper for runner. Grouping it here keeps this owner's related work together. |
| `nextIdentity` | `long` | A number recording next identity. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `nextExecution` | `long` | A number recording next execution. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `endTime` | `long` | A number recording end time. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `isClosed` | `boolean` | A yes/no flag for is closed. |

Use-case: keep `sessionsByName`, `instrumentsBySymbol`, `namesBySession`, `versionsBySession` together while order scenario exchange carries out its responsibility.

#### `TradingInstrument`

A named bundle of data. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `symbol` | `String` | Text or a single character naming symbol. |
| `segment` | `byte` | A number recording segment. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `tick` | `long` | A number recording tick. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `lot` | `long` | A number recording lot. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `reference` | `long` | A number recording reference. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `lower` | `long` | A number recording lower. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `upper` | `long` | A number recording upper. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |

Use-case: keep `symbol`, `segment`, `tick`, `lot` together while trading instrument carries out its responsibility.

#### `Identity`

A named bundle of data. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `session` | `int` | A number recording session. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `clientId` | `String` | Text or a single character naming client id. |

Use-case: keep `session`, `clientId` together while identity carries out its responsibility.

Temporary grouped values used by its functions:

- `OrderScenarioExchange.tags` (line 258, `LinkedHashMap<Integer, String>`): A lookup that keeps arrival order for tags. It exists for the current operation, rather than defining a new shared service.
- `OrderScenarioExchange.report` (line 289, `collection or grouped value`): A named collection or grouped value value or helper for report. Grouping it here keeps this owner's related work together. It exists for the current operation, rather than defining a new shared service.

### `trading/order-sdk/src/main/java/com/replayexchange/sdk/client/OrderTransport.java`

[Open source](../trading/order-sdk/src/main/java/com/replayexchange/sdk/client/OrderTransport.java)

#### `OrderTransport`

A contract listing required actions. Its functions are described in the blueprint.

No stored fields are declared here. This definition supplies behavior or a contract rather than another persistent collection.

Use-case: choose or call the order transport behavior without storing a separate copy of order history here.


### `trading/order-sdk/src/main/java/com/replayexchange/sdk/execution/ExpectedReport.java`

[Open source](../trading/order-sdk/src/main/java/com/replayexchange/sdk/execution/ExpectedReport.java)

#### `ExpectedReport`

A named bundle of data. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `requiredTags` | `Map<Integer, String>` | A key-to-value lookup for required tags. |
| `absentTags` | `Set<Integer>` | Unique entries for absent tags. |
| `NUMERIC_TAGS` | `Set<Integer>` | Unique entries for numeric tags. |

Use-case: keep `requiredTags`, `absentTags`, `NUMERIC_TAGS` together while expected report carries out its responsibility.

Temporary grouped values used by its functions:

- `ExpectedReport.failures` (line 24, `ArrayList<String>`): An ordered collection for failures. It exists for the current operation, rather than defining a new shared service.

### `trading/order-sdk/src/main/java/com/replayexchange/sdk/execution/OrderEvaluator.java`

[Open source](../trading/order-sdk/src/main/java/com/replayexchange/sdk/execution/OrderEvaluator.java)

#### `OrderEvaluator`

A named owner of related data and actions. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `request` | `OrderRequest` | A named OrderRequest value or helper for request. Grouping it here keeps this owner's related work together. |
| `expectation` | `OrderExpectation` | A named OrderExpectation value or helper for expectation. Grouping it here keeps this owner's related work together. |
| `result` | `CompletableFuture<Map<Integer, String>>` | A key-to-value lookup for result. |
| `reportsByExecutionId` | `Map<String, Map<Integer, String>>` | A key-to-value lookup for reports by execution id. |
| `cumulative` | `long` | A number recording cumulative. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |

Use-case: keep `request`, `expectation`, `result`, `reportsByExecutionId` together while order evaluator carries out its responsibility.

Temporary grouped values used by its functions:

- `OrderEvaluator.previous` (line 68, `collection or grouped value`): A named collection or grouped value value or helper for previous. Grouping it here keeps this owner's related work together. It exists for the current operation, rather than defining a new shared service.
- `OrderEvaluator.isTrade` (line 82, `boolean`): A yes/no flag for is trade. It exists for the current operation, rather than defining a new shared service.

### `trading/order-sdk/src/main/java/com/replayexchange/sdk/execution/OrderExpectation.java`

[Open source](../trading/order-sdk/src/main/java/com/replayexchange/sdk/execution/OrderExpectation.java)

#### `OrderExpectation`

A named bundle of data. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `terminal` | `ExpectedReport` | A named ExpectedReport value or helper for terminal. Grouping it here keeps this owner's related work together. |
| `initialCumulative` | `long` | A number recording initial cumulative. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `expectedQuantity` | `long` | A number recording expected quantity. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `isFillOrKill` | `boolean` | A yes/no flag for is fill or kill. |

Use-case: keep `terminal`, `initialCumulative`, `expectedQuantity`, `isFillOrKill` together while order expectation carries out its responsibility.


### `trading/order-sdk/src/main/java/com/replayexchange/sdk/execution/OrderRequest.java`

[Open source](../trading/order-sdk/src/main/java/com/replayexchange/sdk/execution/OrderRequest.java)

#### `OrderRequest`

A named bundle of data. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `session` | `String` | Text or a single character naming session. |
| `version` | `String` | Text or a single character naming version. |
| `tags` | `Map<Integer, String>` | A key-to-value lookup for tags. |

Use-case: keep `session`, `version`, `tags` together while order request carries out its responsibility.

Temporary grouped values used by its functions:

- `OrderRequest.tags` (line 56, `LinkedHashMap<Integer, String>`): A lookup that keeps arrival order for tags. It exists for the current operation, rather than defining a new shared service.
- `OrderRequest.amended` (line 83, `LinkedHashMap<>`): A lookup that keeps arrival order for amended. It exists for the current operation, rather than defining a new shared service.

### `trading/order-sdk/src/main/java/com/replayexchange/sdk/execution/OrderRunner.java`

[Open source](../trading/order-sdk/src/main/java/com/replayexchange/sdk/execution/OrderRunner.java)

#### `OrderRunner`

A named owner of related data and actions. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `evaluators` | `ConcurrentMap<Key, OrderEvaluator>` | A key-to-value lookup for evaluators. |
| `usedIds` | `java.util.Set<Key>` | Unique entries for used ids. |
| `transport` | `OrderTransport` | A named OrderTransport value or helper for transport. Grouping it here keeps this owner's related work together. |
| `isClosed` | `boolean` | A yes/no flag for is closed. |

Use-case: keep `evaluators`, `usedIds`, `transport`, `isClosed` together while order runner carries out its responsibility.

#### `Key`

A named bundle of data. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `session` | `String` | Text or a single character naming session. |
| `clientId` | `String` | Text or a single character naming client id. |

Use-case: keep `session`, `clientId` together while key carries out its responsibility.


### `trading/order-sdk/src/main/java/com/replayexchange/sdk/order/CancelOrder.java`

[Open source](../trading/order-sdk/src/main/java/com/replayexchange/sdk/order/CancelOrder.java)

#### `CancelOrder`

A named bundle of data. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `originalClientOrderId` | `String` | Text or a single character naming original client order id. |

Use-case: keep `originalClientOrderId` together while cancel order carries out its responsibility.


### `trading/order-sdk/src/main/java/com/replayexchange/sdk/order/LifetimeAxis.java`

[Open source](../trading/order-sdk/src/main/java/com/replayexchange/sdk/order/LifetimeAxis.java)

#### `LifetimeAxis`

A named bundle of data. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `tags` | `Map<Integer, String>` | A key-to-value lookup for tags. |

Use-case: keep `tags` together while lifetime axis carries out its responsibility.


### `trading/order-sdk/src/main/java/com/replayexchange/sdk/order/MessageAxis.java`

[Open source](../trading/order-sdk/src/main/java/com/replayexchange/sdk/order/MessageAxis.java)

#### `MessageAxis`

A contract listing required actions. Its functions are described in the blueprint.

No stored fields are declared here. This definition supplies behavior or a contract rather than another persistent collection.

Use-case: choose or call the message axis behavior without storing a separate copy of order history here.


### `trading/order-sdk/src/main/java/com/replayexchange/sdk/order/NewOrder.java`

[Open source](../trading/order-sdk/src/main/java/com/replayexchange/sdk/order/NewOrder.java)

#### `NewOrder`

A named bundle of data. Its functions are described in the blueprint.

No stored fields are declared here. This definition supplies behavior or a contract rather than another persistent collection.

Use-case: choose or call the new order behavior without storing a separate copy of order history here.


### `trading/order-sdk/src/main/java/com/replayexchange/sdk/order/PriceAxis.java`

[Open source](../trading/order-sdk/src/main/java/com/replayexchange/sdk/order/PriceAxis.java)

#### `PriceAxis`

A named bundle of data. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `tags` | `Map<Integer, String>` | A key-to-value lookup for tags. |

Use-case: keep `tags` together while price axis carries out its responsibility.


### `trading/order-sdk/src/main/java/com/replayexchange/sdk/order/ReplaceOrder.java`

[Open source](../trading/order-sdk/src/main/java/com/replayexchange/sdk/order/ReplaceOrder.java)

#### `ReplaceOrder`

A named bundle of data. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `originalClientOrderId` | `String` | Text or a single character naming original client order id. |

Use-case: keep `originalClientOrderId` together while replace order carries out its responsibility.


### `trading/order-sdk/src/main/java/com/replayexchange/sdk/order/StatusRequest.java`

[Open source](../trading/order-sdk/src/main/java/com/replayexchange/sdk/order/StatusRequest.java)

#### `StatusRequest`

A named bundle of data. Its functions are described in the blueprint.

No stored fields are declared here. This definition supplies behavior or a contract rather than another persistent collection.

Use-case: choose or call the status request behavior without storing a separate copy of order history here.


### `trading/order-sdk/src/test/java/com/replayexchange/sdk/FixClientTest.java`

[Open source](../trading/order-sdk/src/test/java/com/replayexchange/sdk/FixClientTest.java)

#### `FixClientTest`

A named owner of related data and actions. This is a controlled test helper.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `temporary` | `Path` | A named Path value or helper for temporary. Grouping it here keeps this owner's related work together. |

Use-case: keep `temporary` together while fix client test carries out its responsibility.

Temporary grouped values used by its functions:

- `FixClientTest.received` (line 59, `CompletableFuture<Message>`): A placeholder for a later result for received. It exists for the current operation, rather than defining a new shared service.
- `FixClientTest.acceptor` (line 97, `SocketAcceptor`): A named SocketAcceptor value or helper for acceptor. Grouping it here keeps this owner's related work together. It exists for the current operation, rather than defining a new shared service.

### `trading/order-sdk/src/test/java/com/replayexchange/sdk/OrderBlocksTest.java`

[Open source](../trading/order-sdk/src/test/java/com/replayexchange/sdk/OrderBlocksTest.java)

#### `OrderBlocksTest`

A named owner of related data and actions. This is a controlled test helper.

No stored fields are declared here. This definition supplies behavior or a contract rather than another persistent collection.

Use-case: choose or call the order blocks test behavior without storing a separate copy of order history here.

Temporary grouped values used by its functions:

- `OrderBlocksTest.tags` (line 48, `HashMap<Integer, String>`): A key-to-value lookup for tags. It exists for the current operation, rather than defining a new shared service.
- `OrderBlocksTest.expected` (line 145, `ExpectedReport`): A named ExpectedReport value or helper for expected. Grouping it here keeps this owner's related work together. It exists for the current operation, rather than defining a new shared service.

### `trading/order-service/src/main/java/com/replayexchange/trading/controller/OrderVerificationController.java`

[Open source](../trading/order-service/src/main/java/com/replayexchange/trading/controller/OrderVerificationController.java)

#### `OrderVerificationController`

A named owner of related data and actions. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `verificationService` | `OrderVerificationService` | A named OrderVerificationService value or helper for verification service. Grouping it here keeps this owner's related work together. |

Use-case: keep `verificationService` together while order verification controller carries out its responsibility.


### `trading/order-service/src/main/java/com/replayexchange/trading/controller/TradingController.java`

[Open source](../trading/order-service/src/main/java/com/replayexchange/trading/controller/TradingController.java)

#### `TradingController`

A named owner of related data and actions. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `service` | `TradingService` | A named TradingService value or helper for service. Grouping it here keeps this owner's related work together. |

Use-case: keep `service` together while trading controller carries out its responsibility.


### `trading/order-service/src/main/java/com/replayexchange/trading/dto/TradingOrder.java`

[Open source](../trading/order-service/src/main/java/com/replayexchange/trading/dto/TradingOrder.java)

#### `TradingOrder`

A named bundle of data. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `session` | `String` | Text or a single character naming session. |
| `symbol` | `String` | Text or a single character naming symbol. |
| `side` | `String` | Text or a single character naming side. |
| `quantity` | `long` | A number recording quantity. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `action` | `String` | Text or a single character naming action. |
| `originalId` | `String` | Text or a single character naming original id. |
| `priceType` | `String` | Text or a single character naming price type. |
| `price` | `BigDecimal` | An exact decimal number for price. |
| `stopPrice` | `BigDecimal` | An exact decimal number for stop price. |
| `lifetime` | `String` | Text or a single character naming lifetime. |
| `expiry` | `Long` | A named Long value or helper for expiry. Grouping it here keeps this owner's related work together. |

Use-case: keep `session`, `symbol`, `side`, `quantity` together while trading order carries out its responsibility.


### `trading/order-service/src/main/java/com/replayexchange/trading/dto/VerificationRequest.java`

[Open source](../trading/order-service/src/main/java/com/replayexchange/trading/dto/VerificationRequest.java)

#### `VerificationRequest`

A named bundle of data. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `session` | `String` | Text or a single character naming session. |
| `tags` | `Map<Integer, String>` | A key-to-value lookup for tags. |
| `expectedTags` | `Map<Integer, String>` | A key-to-value lookup for expected tags. |
| `absentTags` | `Set<Integer>` | Unique entries for absent tags. |
| `quantity` | `long` | A number recording quantity. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `initialCumulative` | `long` | A number recording initial cumulative. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `isFillOrKill` | `boolean` | A yes/no flag for is fill or kill. |
| `expectedLocation` | `String` | Text or a single character naming expected location. |

Use-case: keep `session`, `tags`, `expectedTags`, `absentTags` together while verification request carries out its responsibility.


### `trading/order-service/src/main/java/com/replayexchange/trading/service/OrderVerificationService.java`

[Open source](../trading/order-service/src/main/java/com/replayexchange/trading/service/OrderVerificationService.java)

#### `OrderVerificationService`

A named owner of related data and actions. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `definitions` | `Map<String, SessionDefinition>` | A key-to-value lookup for definitions. |
| `records` | `LinkedHashMap<String, Map<String, Object>>` | A lookup that keeps arrival order for records. |
| `latestRecordByIdentity` | `Map<String, String>` | A key-to-value lookup for latest record by identity. |
| `client` | `FixClient` | A named FixClient value or helper for client. Grouping it here keeps this owner's related work together. |
| `inspectionUrl` | `String` | Text or a single character naming inspection url. |
| `mapper` | `ObjectMapper` | A key-to-value lookup for mapper. |
| `http` | `HttpClient` | A named HttpClient value or helper for http. Grouping it here keeps this owner's related work together. |
| `evaluations` | `ExecutorService` | A managed worker and its waiting work for evaluations. |

Use-case: keep `definitions`, `records`, `latestRecordByIdentity`, `client` together while order verification service carries out its responsibility.

#### `SessionDefinition`

A named bundle of data. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `id` | `int` | A number recording id. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `version` | `String` | Text or a single character naming version. |

Use-case: keep `id`, `version` together while session definition carries out its responsibility.

Temporary grouped values used by its functions:

- `OrderVerificationService.settings` (line 57, `SessionSettings`): Unique entries for settings. It exists for the current operation, rather than defining a new shared service.
- `OrderVerificationService.aliases` (line 67, `LinkedHashMap<String, SessionID>`): A lookup that keeps arrival order for aliases. It exists for the current operation, rather than defining a new shared service.
- `OrderVerificationService.expectation` (line 172, `OrderExpectation`): A named OrderExpectation value or helper for expectation. Grouping it here keeps this owner's related work together. It exists for the current operation, rather than defining a new shared service.
- `OrderVerificationService.baseline` (line 194, `JsonNode`): A tree of named message fields for baseline. It exists for the current operation, rather than defining a new shared service.
- `OrderVerificationService.record` (line 200, `LinkedHashMap<String, Object>`): A lookup that keeps arrival order for record. It exists for the current operation, rather than defining a new shared service.
- `OrderVerificationService.reports` (line 232, `collection or grouped value`): A named collection or grouped value value or helper for reports. Grouping it here keeps this owner's related work together. It exists for the current operation, rather than defining a new shared service.
- `OrderVerificationService.evidence` (line 248, `JsonNode`): A tree of named message fields for evidence. It exists for the current operation, rather than defining a new shared service.
- `OrderVerificationService.previous` (line 251, `collection or grouped value`): A named collection or grouped value value or helper for previous. Grouping it here keeps this owner's related work together. It exists for the current operation, rather than defining a new shared service.
- `OrderVerificationService.evidence` (line 290, `JsonNode`): A tree of named message fields for evidence. It exists for the current operation, rather than defining a new shared service.
- `OrderVerificationService.errors` (line 301, `List<String>`): An ordered collection for errors. It exists for the current operation, rather than defining a new shared service.
- `OrderVerificationService.matching` (line 305, `Map<Integer, String>`): A key-to-value lookup for matching. It exists for the current operation, rather than defining a new shared service.
- `OrderVerificationService.reports` (line 309, `collection or grouped value`): A named collection or grouped value value or helper for reports. Grouping it here keeps this owner's related work together. It exists for the current operation, rather than defining a new shared service.
- `OrderVerificationService.failedEvidence` (line 351, `JsonNode`): A tree of named message fields for failed evidence. It exists for the current operation, rather than defining a new shared service.

### `trading/order-service/src/main/java/com/replayexchange/trading/service/TradingService.java`

[Open source](../trading/order-service/src/main/java/com/replayexchange/trading/service/TradingService.java)

#### `TradingService`

A named owner of related data and actions. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `verification` | `OrderVerificationService` | A named OrderVerificationService value or helper for verification. Grouping it here keeps this owner's related work together. |
| `controlUrl` | `String` | Text or a single character naming control url. |
| `compatibility` | `JsonNode` | A tree of named message fields for compatibility. |
| `http` | `HttpClient` | A named HttpClient value or helper for http. Grouping it here keeps this owner's related work together. |
| `mapper` | `ObjectMapper` | A key-to-value lookup for mapper. |
| `scheduler` | `ScheduledExecutorService` | A managed worker and its waiting work for scheduler. |
| `jobs` | `Map<String, Job>` | A key-to-value lookup for jobs. |

Use-case: keep `verification`, `controlUrl`, `compatibility`, `http` together while trading service carries out its responsibility.

#### `Job`

A named owner of related data and actions. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `id` | `String` | Text or a single character naming id. |
| `runId` | `String` | Text or a single character naming run id. |
| `status` | `String` | Text or a single character naming status. |
| `error` | `String` | Text or a single character naming error. |
| `order` | `TradingOrder` | A named TradingOrder value or helper for order. Grouping it here keeps this owner's related work together. |
| `slices` | `List<TwapPlan.Slice>` | An ordered collection for slices. |
| `children` | `List<String>` | An ordered collection for children. |
| `next` | `int` | A number recording next. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `end` | `long` | A number recording end. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `submitted` | `long` | A number recording submitted. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |

Use-case: keep `id`, `runId`, `status`, `error` together while job carries out its responsibility.

#### `TwapRequest`

A named bundle of data. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `order` | `TradingOrder` | A named TradingOrder value or helper for order. Grouping it here keeps this owner's related work together. |
| `start` | `long` | A number recording start. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `end` | `long` | A number recording end. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |

Use-case: keep `order`, `start`, `end` together while twap request carries out its responsibility.

Temporary grouped values used by its functions:

- `TradingService.instrument` (line 183, `JsonNode`): A tree of named message fields for instrument. It exists for the current operation, rather than defining a new shared service.

### `trading/order-service/src/main/java/com/replayexchange/trading/service/TwapPlan.java`

[Open source](../trading/order-service/src/main/java/com/replayexchange/trading/service/TwapPlan.java)

#### `TwapPlan`

A named owner of related data and actions. Its functions are described in the blueprint.

No stored fields are declared here. This definition supplies behavior or a contract rather than another persistent collection.

Use-case: choose or call the twap plan behavior without storing a separate copy of order history here.

#### `Slice`

A named bundle of data. Its functions are described in the blueprint.

| Stored name | Shape in code | Meaning and reason |
| --- | --- | --- |
| `at` | `long` | A number recording at. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |
| `quantity` | `long` | A number recording quantity. Whole-number fields keep counts and positions exact; decimal fields allow fractional settings. |

Use-case: keep `at`, `quantity` together while slice carries out its responsibility.

Temporary grouped values used by its functions:

- `TwapPlan.result` (line 21, `ArrayList<Slice>`): An ordered collection for result. It exists for the current operation, rather than defining a new shared service.

### `trading/order-service/src/main/java/com/replayexchange/trading/TradingApplication.java`

[Open source](../trading/order-service/src/main/java/com/replayexchange/trading/TradingApplication.java)

#### `TradingApplication`

A named owner of related data and actions. Its functions are described in the blueprint.

No stored fields are declared here. This definition supplies behavior or a contract rather than another persistent collection.

Use-case: choose or call the trading application behavior without storing a separate copy of order history here.


### `trading/order-service/src/test/java/com/replayexchange/trading/service/TradingServiceTest.java`

[Open source](../trading/order-service/src/test/java/com/replayexchange/trading/service/TradingServiceTest.java)

#### `TradingServiceTest`

A named owner of related data and actions. This is a controlled test helper.

No stored fields are declared here. This definition supplies behavior or a contract rather than another persistent collection.

Use-case: choose or call the trading service test behavior without storing a separate copy of order history here.

Temporary grouped values used by its functions:

- `TradingServiceTest.context` (line 26, `ObjectMapper`): A key-to-value lookup for context. It exists for the current operation, rather than defining a new shared service.

### `trading/order-service/src/test/java/com/replayexchange/trading/service/TwapSubmissionTest.java`

[Open source](../trading/order-service/src/test/java/com/replayexchange/trading/service/TwapSubmissionTest.java)

#### `TwapSubmissionTest`

A named owner of related data and actions. This is a controlled test helper.

No stored fields are declared here. This definition supplies behavior or a contract rather than another persistent collection.

Use-case: choose or call the twap submission test behavior without storing a separate copy of order history here.

Temporary grouped values used by its functions:

- `TwapSubmissionTest.mapper` (line 21, `ObjectMapper`): A key-to-value lookup for mapper. It exists for the current operation, rather than defining a new shared service.
- `TwapSubmissionTest.context` (line 22, `collection or grouped value`): A named collection or grouped value value or helper for context. Grouping it here keeps this owner's related work together. It exists for the current operation, rather than defining a new shared service.
- `TwapSubmissionTest.body` (line 28, `byte[]`): Numbered slots for body. Direct positions and a bounded layout make repeated access predictable. It exists for the current operation, rather than defining a new shared service.
- `TwapSubmissionTest.sent` (line 36, `List<OrderRequest>`): An ordered collection for sent. It exists for the current operation, rather than defining a new shared service.
- `TwapSubmissionTest.clock` (line 45, `collection or grouped value`): A named collection or grouped value value or helper for clock. Grouping it here keeps this owner's related work together. It exists for the current operation, rather than defining a new shared service.

### `exchange/integration-tests/trading_checks.py`

- tuple at line 21: An ordered fixed group of related values. Source expression: `('Sa', 'Re', 'Ga', 'Ma')`.
- tuple at line 36: An ordered fixed group of related values. Source expression: `(symbol, price)`.
- list at line 36: An ordered series, used for rows, commands, process lists or expected results. Source expression: `[('NOT_SELECTED', '100'), ('TCS', '100.01')]`.
- list at line 63: An ordered series, used for rows, commands, process lists or expected results. Source expression: `[next((order for order in evidence if order['id'] == identity)) for identity in completed['children'...`.
- tuple at line 36: An ordered fixed group of related values. Source expression: `('NOT_SELECTED', '100')`.
- tuple at line 36: An ordered fixed group of related values. Source expression: `('TCS', '100.01')`.
- dictionary at line 46: Named values, used to assemble requests, replies, configuration or lookups. Source expression: `{'order': {'session': 'Ga', 'symbol': 'TCS', 'side': '1', 'quantity': 7, 'action': 'NEW', 'priceType...`.
- dictionary at line 51: Named values, used to assemble requests, replies, configuration or lookups. Source expression: `{}`.
- list at line 54: An ordered series, used for rows, commands, process lists or expected results. Source expression: `[]`.
- dictionary at line 55: Named values, used to assemble requests, replies, configuration or lookups. Source expression: `{}`.
- dictionary at line 56: Named values, used to assemble requests, replies, configuration or lookups. Source expression: `{}`.
- dictionary at line 58: Named values, used to assemble requests, replies, configuration or lookups. Source expression: `{}`.
- list at line 64: An ordered series, used for rows, commands, process lists or expected results. Source expression: `[int(child['sent']['38']) for child in children]`.
- list at line 64: An ordered series, used for rows, commands, process lists or expected results. Source expression: `[4, 3]`.
- dictionary at line 65: Named values, used to assemble requests, replies, configuration or lookups. Source expression: `{'order': {'session': 'Ma', 'symbol': 'TCS', 'side': '2', 'quantity': 2, 'action': 'NEW', 'priceType...`.
- dictionary at line 73: Named values, used to assemble requests, replies, configuration or lookups. Source expression: `{}`.
- dictionary at line 10: Named values, used to assemble requests, replies, configuration or lookups. Source expression: `{'session': session, 'symbol': 'TCS', 'side': side, 'quantity': quantity, 'action': action, 'origina...`.
- dictionary at line 47: Named values, used to assemble requests, replies, configuration or lookups. Source expression: `{'session': 'Ga', 'symbol': 'TCS', 'side': '1', 'quantity': 7, 'action': 'NEW', 'priceType': 'LIMIT'...`.
- dictionary at line 66: Named values, used to assemble requests, replies, configuration or lookups. Source expression: `{'session': 'Ma', 'symbol': 'TCS', 'side': '2', 'quantity': 2, 'action': 'NEW', 'priceType': 'LIMIT'...`.
- dictionary at line 38: Named values, used to assemble requests, replies, configuration or lookups. Source expression: `{'session': 'Sa', 'symbol': symbol, 'side': '1', 'quantity': 1, 'action': 'NEW', 'priceType': 'LIMIT...`.
- tuple at line 60: An ordered fixed group of related values. Source expression: `('SUBMITTED', 'FAILED')`.

### `exchange/integration-tests/verify_backend.py`

- list at line 17: An ordered series, used for rows, commands, process lists or expected results. Source expression: `[]`.
- list at line 18: An ordered series, used for rows, commands, process lists or expected results. Source expression: `[]`.
- tuple at line 48: An ordered fixed group of related values. Source expression: `(response.status, data)`.
- list at line 118: An ordered series, used for rows, commands, process lists or expected results. Source expression: `['java', '--add-opens', 'java.base/jdk.internal.misc=ALL-UNNAMED', '-jar']`.
- tuple at line 146: An ordered fixed group of related values. Source expression: `(status, raw)`.
- tuple at line 164: An ordered fixed group of related values. Source expression: `(status, raw)`.
- dictionary at line 175: Named values, used to assemble requests, replies, configuration or lookups. Source expression: `{'instruments': [{'instrument': upload['instrument'], 'source': 'CSV', 'reference': upload['uploadId...`.
- tuple at line 190: An ordered fixed group of related values. Source expression: `(status, raw)`.
- tuple at line 192: An ordered fixed group of related values. Source expression: `(status, raw)`.
- tuple at line 212: An ordered fixed group of related values. Source expression: `(status, raw)`.
- tuple at line 217: An ordered fixed group of related values. Source expression: `(status, raw)`.
- tuple at line 220: An ordered fixed group of related values. Source expression: `(status, raw)`.
- tuple at line 228: An ordered fixed group of related values. Source expression: `(status, raw)`.
- tuple at line 230: An ordered fixed group of related values. Source expression: `(status, raw)`.
- dictionary at line 41: Named values, used to assemble requests, replies, configuration or lookups. Source expression: `{'Content-Type': 'application/json'}`.
- tuple at line 69: An ordered fixed group of related values. Source expression: `('127.0.0.1', 18081)`.
- dictionary at line 169: Named values, used to assemble requests, replies, configuration or lookups. Source expression: `{'Content-Type': 'multipart/form-data; boundary=' + boundary}`.
- list at line 176: An ordered series, used for rows, commands, process lists or expected results. Source expression: `[{'instrument': upload['instrument'], 'source': 'CSV', 'reference': upload['uploadId']}]`.
- list at line 201: An ordered series, used for rows, commands, process lists or expected results. Source expression: `['java', '--add-opens', 'java.base/jdk.internal.misc=ALL-UNNAMED', '-cp', classpath, str(ROOT / 'scr...`.
- dictionary at line 43: Named values, used to assemble requests, replies, configuration or lookups. Source expression: `{}`.
- tuple at line 57: An ordered fixed group of related values. Source expression: `(status, raw)`.
- tuple at line 61: An ordered fixed group of related values. Source expression: `(OSError, ValueError)`.
- list at line 127: An ordered series, used for rows, commands, process lists or expected results. Source expression: `[str(ROOT / 'system-control/target/system-control-0.1.0-SNAPSHOT.jar'), '--server.port=18080', '--sp...`.
- list at line 139: An ordered series, used for rows, commands, process lists or expected results. Source expression: `[str(ROOT / 'market-data/target/market-data-0.1.0-SNAPSHOT.jar'), '--server.port=18081', '--replay-e...`.
- dictionary at line 177: Named values, used to assemble requests, replies, configuration or lookups. Source expression: `{'instrument': upload['instrument'], 'source': 'CSV', 'reference': upload['uploadId']}`.
- list at line 85: An ordered series, used for rows, commands, process lists or expected results. Source expression: `[129, 128 | len(payload)]`.
- tuple at line 87: An ordered fixed group of related values. Source expression: `(index, value)`.

### `exchange/integration-tests/verify_engine.py`

- list at line 19: An ordered series, used for rows, commands, process lists or expected results. Source expression: `[]`.
- list at line 20: An ordered series, used for rows, commands, process lists or expected results. Source expression: `[]`.
- tuple at line 69: An ordered fixed group of related values. Source expression: `(response.status, data)`.
- list at line 157: An ordered series, used for rows, commands, process lists or expected results. Source expression: `['java', '--add-opens', 'java.base/jdk.internal.misc=ALL-UNNAMED', '-jar']`.
- tuple at line 185: An ordered fixed group of related values. Source expression: `(status, raw)`.
- tuple at line 203: An ordered fixed group of related values. Source expression: `(status, raw)`.
- dictionary at line 214: Named values, used to assemble requests, replies, configuration or lookups. Source expression: `{'instruments': [{'instrument': upload['instrument'], 'source': 'CSV', 'reference': upload['uploadId...`.
- tuple at line 229: An ordered fixed group of related values. Source expression: `(status, raw)`.
- tuple at line 231: An ordered fixed group of related values. Source expression: `(status, raw)`.
- tuple at line 251: An ordered fixed group of related values. Source expression: `(status, raw)`.
- tuple at line 303: An ordered fixed group of related values. Source expression: `(status, raw)`.
- tuple at line 305: An ordered fixed group of related values. Source expression: `(status, raw)`.
- dictionary at line 62: Named values, used to assemble requests, replies, configuration or lookups. Source expression: `{'Content-Type': 'application/json'}`.
- tuple at line 105: An ordered fixed group of related values. Source expression: `('127.0.0.1', 18081)`.
- dictionary at line 208: Named values, used to assemble requests, replies, configuration or lookups. Source expression: `{'Content-Type': 'multipart/form-data; boundary=' + boundary}`.
- list at line 215: An ordered series, used for rows, commands, process lists or expected results. Source expression: `[{'instrument': upload['instrument'], 'source': 'CSV', 'reference': upload['uploadId']}]`.
- tuple at line 289: An ordered fixed group of related values. Source expression: `(status, raw)`.
- tuple at line 292: An ordered fixed group of related values. Source expression: `(status, raw)`.
- dictionary at line 64: Named values, used to assemble requests, replies, configuration or lookups. Source expression: `{}`.
- tuple at line 86: An ordered fixed group of related values. Source expression: `(status, raw)`.
- tuple at line 90: An ordered fixed group of related values. Source expression: `(OSError, ValueError)`.
- list at line 166: An ordered series, used for rows, commands, process lists or expected results. Source expression: `[str(ROOT / 'system-control/target/system-control-0.1.0-SNAPSHOT.jar'), '--server.port=18080', *([] ...`.
- list at line 178: An ordered series, used for rows, commands, process lists or expected results. Source expression: `[str(ROOT / 'market-data/target/market-data-0.1.0-SNAPSHOT.jar'), '--server.port=18081', '--replay-e...`.
- dictionary at line 216: Named values, used to assemble requests, replies, configuration or lookups. Source expression: `{'instrument': upload['instrument'], 'source': 'CSV', 'reference': upload['uploadId']}`.
- list at line 241: An ordered series, used for rows, commands, process lists or expected results. Source expression: `[str(ROOT / 'matching-engine/target/matching-engine-0.1.0-SNAPSHOT.jar'), '--shm-dir=' + shm, '--ins...`.
- list at line 257: An ordered series, used for rows, commands, process lists or expected results. Source expression: `['java', '--add-opens', 'java.base/jdk.internal.misc=ALL-UNNAMED', '-cp', classpath, str(ROOT / 'scr...`.
- list at line 124: An ordered series, used for rows, commands, process lists or expected results. Source expression: `[129, 128 | len(payload)]`.
- tuple at line 126: An ordered fixed group of related values. Source expression: `(index, value)`.
- list at line 169: An ordered series, used for rows, commands, process lists or expected results. Source expression: `[]`.
- list at line 169: An ordered series, used for rows, commands, process lists or expected results. Source expression: `['--spring.profiles.active=test-mode']`.

### `exchange/integration-tests/verify_order_workbench.py`

- list at line 19: An ordered series, used for rows, commands, process lists or expected results. Source expression: `[]`.
- list at line 20: An ordered series, used for rows, commands, process lists or expected results. Source expression: `[]`.
- list at line 55: An ordered series, used for rows, commands, process lists or expected results. Source expression: `['java', '--add-opens', 'java.base/jdk.internal.misc=ALL-UNNAMED', '-jar', str(ROOT.parent / 'tradin...`.
- dictionary at line 80: Named values, used to assemble requests, replies, configuration or lookups. Source expression: `{35: 'D', 11: name, 55: 'TCS', 54: '1', 38: str(quantity), 40: '2', 44: '100', 59: '0', 60: now}`.
- list at line 94: An ordered series, used for rows, commands, process lists or expected results. Source expression: `[tag for tag, value in fields.items() if value is None]`.
- tuple at line 119: An ordered fixed group of related values. Source expression: `(name, actual)`.
- tuple at line 205: An ordered fixed group of related values. Source expression: `('Sa', 'Re')`.
- dictionary at line 27: Named values, used to assemble requests, replies, configuration or lookups. Source expression: `{'Content-Type': 'application/json'}`.
- dictionary at line 99: Named values, used to assemble requests, replies, configuration or lookups. Source expression: `{'session': session, 'tags': fields, 'expectedTags': expected, 'absentTags': [], 'quantity': quantit...`.
- dictionary at line 181: Named values, used to assemble requests, replies, configuration or lookups. Source expression: `{'Content-Type': f'multipart/form-data; boundary={boundary}'}`.
- dictionary at line 188: Named values, used to assemble requests, replies, configuration or lookups. Source expression: `{'instruments': [{'instrument': upload['instrument'], 'source': 'CSV', 'reference': upload['uploadId...`.
- tuple at line 208: An ordered fixed group of related values. Source expression: `(name, amendment)`.
- tuple at line 208: An ordered fixed group of related values. Source expression: `(('negative', {38: '-1'}), ('zero', {38: '0'}), ('offtick', {44: '100.01'}), ('stop-ioc', {40: '3', ...`.
- tuple at line 281: An ordered fixed group of related values. Source expression: `('3', '4')`.
- dictionary at line 294: Named values, used to assemble requests, replies, configuration or lookups. Source expression: `{54: '2', 38: '10'}`.
- dictionary at line 295: Named values, used to assemble requests, replies, configuration or lookups. Source expression: `{35: '8', 39: '0', 151: '10'}`.
- dictionary at line 302: Named values, used to assemble requests, replies, configuration or lookups. Source expression: `{59: '3'}`.
- dictionary at line 303: Named values, used to assemble requests, replies, configuration or lookups. Source expression: `{35: '8', 39: '4', 14: '10', 151: '0'}`.
- dictionary at line 309: Named values, used to assemble requests, replies, configuration or lookups. Source expression: `{54: '2', 38: '25'}`.
- dictionary at line 310: Named values, used to assemble requests, replies, configuration or lookups. Source expression: `{35: '8', 39: '0', 151: '25'}`.
- dictionary at line 316: Named values, used to assemble requests, replies, configuration or lookups. Source expression: `{59: '4'}`.
- dictionary at line 317: Named values, used to assemble requests, replies, configuration or lookups. Source expression: `{35: '8', 39: '2', 14: '25', 151: '0'}`.
- tuple at line 44: An ordered fixed group of related values. Source expression: `(OSError, ValueError)`.
- tuple at line 52: An ordered fixed group of related values. Source expression: `('order-gateway', 'order-verification')`.
- tuple at line 94: An ordered fixed group of related values. Source expression: `(tag, value)`.
- list at line 103: An ordered series, used for rows, commands, process lists or expected results. Source expression: `[]`.
- list at line 189: An ordered series, used for rows, commands, process lists or expected results. Source expression: `[{'instrument': upload['instrument'], 'source': 'CSV', 'reference': upload['uploadId']}]`.
- tuple at line 209: An ordered fixed group of related values. Source expression: `('negative', {38: '-1'})`.
- tuple at line 210: An ordered fixed group of related values. Source expression: `('zero', {38: '0'})`.
- tuple at line 211: An ordered fixed group of related values. Source expression: `('offtick', {44: '100.01'})`.
- tuple at line 212: An ordered fixed group of related values. Source expression: `('stop-ioc', {40: '3', 44: None, 99: '101', 59: '3'})`.
- dictionary at line 224: Named values, used to assemble requests, replies, configuration or lookups. Source expression: `{44: '99'}`.
- dictionary at line 225: Named values, used to assemble requests, replies, configuration or lookups. Source expression: `{35: '8', 150: '0', 39: '0', 14: '0', 151: '25'}`.
- dictionary at line 231: Named values, used to assemble requests, replies, configuration or lookups. Source expression: `{44: '98', 38: '30'}`.
- dictionary at line 232: Named values, used to assemble requests, replies, configuration or lookups. Source expression: `{35: '8', 150: '8', 39: '8', 38: '30', 44: '98', 151: '0'}`.
- dictionary at line 239: Named values, used to assemble requests, replies, configuration or lookups. Source expression: `{35: 'G', 41: prefix + 'rest', 44: '99', 38: '20'}`.
- dictionary at line 240: Named values, used to assemble requests, replies, configuration or lookups. Source expression: `{35: '8', 150: '5', 39: '5' if session == 'Re' else '0', 14: '0', 151: '20'}`.
- dictionary at line 253: Named values, used to assemble requests, replies, configuration or lookups. Source expression: `{35: 'F', 41: prefix + 'rest', 40: None, 44: None, 59: None, 21: None}`.
- dictionary at line 254: Named values, used to assemble requests, replies, configuration or lookups. Source expression: `{35: '9', 434: '1', 102: '1'}`.
- dictionary at line 261: Named values, used to assemble requests, replies, configuration or lookups. Source expression: `{35: 'F', 41: prefix + 'replace', 40: None, 44: None, 59: None, 21: None}`.
- dictionary at line 262: Named values, used to assemble requests, replies, configuration or lookups. Source expression: `{35: '8', 150: '4', 39: '4', 14: '0', 151: '0'}`.
- tuple at line 282: An ordered fixed group of related values. Source expression: `('1', '2')`.
- dictionary at line 190: Named values, used to assemble requests, replies, configuration or lookups. Source expression: `{'instrument': upload['instrument'], 'source': 'CSV', 'reference': upload['uploadId']}`.
- dictionary at line 209: Named values, used to assemble requests, replies, configuration or lookups. Source expression: `{38: '-1'}`.
- dictionary at line 210: Named values, used to assemble requests, replies, configuration or lookups. Source expression: `{38: '0'}`.
- dictionary at line 211: Named values, used to assemble requests, replies, configuration or lookups. Source expression: `{44: '100.01'}`.
- dictionary at line 212: Named values, used to assemble requests, replies, configuration or lookups. Source expression: `{40: '3', 44: None, 99: '101', 59: '3'}`.
- dictionary at line 218: Named values, used to assemble requests, replies, configuration or lookups. Source expression: `{35: '8', 150: '8', 39: '8', 151: '0'}`.
- dictionary at line 270: Named values, used to assemble requests, replies, configuration or lookups. Source expression: `{35: 'H', 38: None, 40: None, 44: None, 59: None, 21: None, 60: None}`.
- dictionary at line 271: Named values, used to assemble requests, replies, configuration or lookups. Source expression: `{35: '8', 150: '0' if session == 'Re' else 'I', 39: '4', 14: '0', 151: '0'}`.
- dictionary at line 29: Named values, used to assemble requests, replies, configuration or lookups. Source expression: `{}`.
- dictionary at line 286: Named values, used to assemble requests, replies, configuration or lookups. Source expression: `{40: price_type, 44: None if price_type == '1' else '100', 59: tif}`.
- dictionary at line 287: Named values, used to assemble requests, replies, configuration or lookups. Source expression: `{35: '8', 150: '4', 39: '4', 14: '0', 151: '0'}`.
- tuple at line 331: An ordered fixed group of related values. Source expression: `(name, filled)`.
- tuple at line 331: An ordered fixed group of related values. Source expression: `(('maker-partial', 10), ('maker-fok', 25))`.
- tuple at line 331: An ordered fixed group of related values. Source expression: `('maker-partial', 10)`.
- tuple at line 331: An ordered fixed group of related values. Source expression: `('maker-fok', 25)`.
- dictionary at line 326: Named values, used to assemble requests, replies, configuration or lookups. Source expression: `{}`.
- dictionary at line 326: Named values, used to assemble requests, replies, configuration or lookups. Source expression: `{}`.

### `exchange/yahoo-client/fetcher.py`

- list at line 128: An ordered series, used for rows, commands, process lists or expected results. Source expression: `[]`.
- tuple at line 131: An ordered fixed group of related values. Source expression: `(timestamp, row)`.
- dictionary at line 153: Named values, used to assemble requests, replies, configuration or lookups. Source expression: `{'symbol': symbol.removesuffix('.NS'), 'prevClose': price_text(previous.iloc[-1]...`.
- dictionary at line 141: Named values, used to assemble requests, replies, configuration or lookups. Source expression: `{'ts': timestamp.isoformat(), 'o': price_text(row['Open']), 'h': price_text(row['High']), 'l': price...`.
- set at line 67: Unique values, used to check allowed choices or membership. Source expression: `{'^NSEI', '^NSEBANK', '^INDIAVIX', '^CNXIT', '^CNXMDCP', '^NSMIDCP'}`.

### `exchange/yahoo-client/main.py`

- dictionary at line 26: Named values, used to assemble requests, replies, configuration or lookups. Source expression: `{'status': 'ok', 'python': platform.python_version()}`.

### `exchange/yahoo-client/test_fetcher.py`

- class FetchContractTest at line 13: A named group of actions and data; tests use it to group related examples.
- list at line 37: An ordered series, used for rows, commands, process lists or expected results. Source expression: `[0, 60]`.
- tuple at line 65: An ordered fixed group of related values. Source expression: `(symbol, interval)`.
- list at line 65: An ordered series, used for rows, commands, process lists or expected results. Source expression: `[('TCS.NS', '1m'), ('TCS', '5m')]`.
- dictionary at line 45: Named values, used to assemble requests, replies, configuration or lookups. Source expression: `{'Open': [100.1], 'High': [101.0], 'Low': [99.0], 'Close': [100.5], 'Volume': [20]}`.
- list at line 55: An ordered series, used for rows, commands, process lists or expected results. Source expression: `[frame, frame]`.
- tuple at line 65: An ordered fixed group of related values. Source expression: `('TCS.NS', '1m')`.
- tuple at line 65: An ordered fixed group of related values. Source expression: `('TCS', '5m')`.
- dictionary at line 22: Named values, used to assemble requests, replies, configuration or lookups. Source expression: `{'ok': True}`.
- list at line 46: An ordered series, used for rows, commands, process lists or expected results. Source expression: `[100.1]`.
- list at line 47: An ordered series, used for rows, commands, process lists or expected results. Source expression: `[101.0]`.
- list at line 48: An ordered series, used for rows, commands, process lists or expected results. Source expression: `[99.0]`.
- list at line 49: An ordered series, used for rows, commands, process lists or expected results. Source expression: `[100.5]`.
- list at line 50: An ordered series, used for rows, commands, process lists or expected results. Source expression: `[20]`.
- dictionary at line 21: Named values, used to assemble requests, replies, configuration or lookups. Source expression: `{'ok': True}`.
- list at line 52: An ordered series, used for rows, commands, process lists or expected results. Source expression: `[day + ' 09:15:00']`.

### `scripts/test_workspace.py`

- class WorkspaceSafetyTest at line 8: A named group of actions and data; tests use it to group related examples.
- list at line 12: An ordered series, used for rows, commands, process lists or expected results. Source expression: `[call.args[0] for call in opened.call_args_list]`.
- list at line 12: An ordered series, used for rows, commands, process lists or expected results. Source expression: `['http://127.0.0.1:5173/', 'http://127.0.0.1:5173/fix', 'http://127.0.0.1:5173/algo', 'http://127.0....`.
- dictionary at line 17: Named values, used to assemble requests, replies, configuration or lookups. Source expression: `{'Name': name, 'CommandLine': command, 'ProcessId': 123456}`.

### `scripts/workspace.py`

- tuple at line 21: An ordered fixed group of related values. Source expression: `(8001, 8080, 8081, 8083, 8084, 9876, 5173)`.
- tuple at line 61: An ordered fixed group of related values. Source expression: `('system-control', 'market-data', 'matching-engine', 'order-gateway', 'order-verification')`.
- tuple at line 72: An ordered fixed group of related values. Source expression: `('exchange/yahoo-client/', 'ui/node_modules/vite/')`.
- list at line 85: An ordered series, used for rows, commands, process lists or expected results. Source expression: `[item for item in process_inventory() if is_workspace_service(item)]`.
- list at line 97: An ordered series, used for rows, commands, process lists or expected results. Source expression: `[item for item in process_inventory() if is_workspace_service(item)]`.
- list at line 140: An ordered series, used for rows, commands, process lists or expected results. Source expression: `[ROOT / '.verification', EXCHANGE / '.verification', ROOT / 'shm', EXCHANGE / 'shm']`.
- list at line 148: An ordered series, used for rows, commands, process lists or expected results. Source expression: `[ROOT / 'scripts', EXCHANGE / 'scripts', EXCHANGE / 'yahoo-client']`.
- dictionary at line 189: Named values, used to assemble requests, replies, configuration or lookups. Source expression: `{name: shutil.which(name) for name in ['java', 'mvn.cmd', 'node', 'npm.cmd']}`.
- list at line 206: An ordered series, used for rows, commands, process lists or expected results. Source expression: `[]`.
- list at line 207: An ordered series, used for rows, commands, process lists or expected results. Source expression: `[]`.
- tuple at line 259: An ordered fixed group of related values. Source expression: `('/', '/fix', '/algo', '/trace')`.
- list at line 37: An ordered series, used for rows, commands, process lists or expected results. Source expression: `['powershell.exe', '-NoProfile', '-Command', command]`.
- list at line 42: An ordered series, used for rows, commands, process lists or expected results. Source expression: `[data]`.
- set at line 57: Unique values, used to check allowed choices or membership. Source expression: `{'java.exe', 'javaw.exe', 'python.exe', 'pythonw.exe', 'node.exe'}`.
- set at line 62: Unique values, used to check allowed choices or membership. Source expression: `{'java.exe', 'javaw.exe'}`.
- tuple at line 64: An ordered fixed group of related values. Source expression: `('com.replayexchange.systemcontrol.systemcontrolapplication', 'com.replayexchange.marketdata.marketd...`.
- tuple at line 123: An ordered fixed group of related values. Source expression: `(directory, directories, _)`.
- list at line 149: An ordered series, used for rows, commands, process lists or expected results. Source expression: `['__pycache__', '.pytest_cache', '.ruff_cache']`.
- list at line 223: An ordered series, used for rows, commands, process lists or expected results. Source expression: `[required['java'], '--add-opens', 'java.base/jdk.internal.misc=ALL-UNNAMED', '-jar']`.
- list at line 224: An ordered series, used for rows, commands, process lists or expected results. Source expression: `[f"--replay-exchange.config-dir={EXCHANGE / 'config'}", f'--replay-exchange.shm-dir={shared}', f"--r...`.
- tuple at line 226: An ordered fixed group of related values. Source expression: `(service, port, endpoint)`.
- list at line 226: An ordered series, used for rows, commands, process lists or expected results. Source expression: `[('system-control', 8080, '/api/run/status'), ('market-data', 8081, '/api/fix/status')]`.
- tuple at line 232: An ordered fixed group of related values. Source expression: `(service, port, endpoint, store)`.
- list at line 232: An ordered series, used for rows, commands, process lists or expected results. Source expression: `[('order-gateway', 8084, '/api/gateway/status', 'fix-store-dir'), ('order-verification', 8083, '/api...`.
- tuple at line 284: An ordered fixed group of related values. Source expression: `(Exception, KeyboardInterrupt)`.
- list at line 94: An ordered series, used for rows, commands, process lists or expected results. Source expression: `['taskkill', '/PID', str(current['ProcessId']), '/T', '/F']`.
- list at line 145: An ordered series, used for rows, commands, process lists or expected results. Source expression: `[ROOT / 'exports', EXCHANGE / 'exports']`.
- tuple at line 173: An ordered fixed group of related values. Source expression: `(OSError, ValueError)`.
- list at line 189: An ordered series, used for rows, commands, process lists or expected results. Source expression: `['java', 'mvn.cmd', 'node', 'npm.cmd']`.
- list at line 194: An ordered series, used for rows, commands, process lists or expected results. Source expression: `[required['mvn.cmd'], '-q', 'package', '-DskipTests']`.
- list at line 195: An ordered series, used for rows, commands, process lists or expected results. Source expression: `[required['npm.cmd'], 'ci']`.
- list at line 197: An ordered series, used for rows, commands, process lists or expected results. Source expression: `[sys.executable, '-m', 'venv', str(python.parents[1])]`.
- list at line 202: An ordered series, used for rows, commands, process lists or expected results. Source expression: `[str(python), '-m', 'pip', 'install', '-r', 'requirements.txt']`.
- dictionary at line 215: Named values, used to assemble requests, replies, configuration or lookups. Source expression: `{'name': name, 'pid': process.pid, 'command': command}`.
- list at line 221: An ordered series, used for rows, commands, process lists or expected results. Source expression: `[str(python), '-m', 'uvicorn', 'main:app', '--host', '127.0.0.1', '--port', '8001']`.
- tuple at line 226: An ordered fixed group of related values. Source expression: `('system-control', 8080, '/api/run/status')`.
- tuple at line 226: An ordered fixed group of related values. Source expression: `('market-data', 8081, '/api/fix/status')`.
- tuple at line 233: An ordered fixed group of related values. Source expression: `('order-gateway', 8084, '/api/gateway/status', 'fix-store-dir')`.
- tuple at line 234: An ordered fixed group of related values. Source expression: `('order-verification', 8083, '/api/verification', 'verification-store-dir')`.
- list at line 239: An ordered series, used for rows, commands, process lists or expected results. Source expression: `[required['node'], str(ROOT / 'ui/node_modules/vite/bin/vite.js'), '--host', '127.0.0.1']`.
- list at line 266: An ordered series, used for rows, commands, process lists or expected results. Source expression: `['start', 'stop', 'cleanup', 'status']`.
- list at line 229: An ordered series, used for rows, commands, process lists or expected results. Source expression: `[str(EXCHANGE / 'matching-engine/target/matching-engine-0.1.0-SNAPSHOT.jar'), f"--config-dir={EXCHAN...`.
- tuple at line 187: An ordered fixed group of related values. Source expression: `('127.0.0.1', port)`.
- list at line 237: An ordered series, used for rows, commands, process lists or expected results. Source expression: `[f"--replay-exchange.{store}={RUNTIME / (service + '-fix')}"]`.
- list at line 227: An ordered series, used for rows, commands, process lists or expected results. Source expression: `[str(EXCHANGE / service / 'target' / f'{service}-0.1.0-SNAPSHOT.jar')]`.
- list at line 251: An ordered series, used for rows, commands, process lists or expected results. Source expression: `['taskkill', '/PID', str(process.pid), '/T', '/F']`.
- list at line 236: An ordered series, used for rows, commands, process lists or expected results. Source expression: `[str(ROOT / 'trading/order-service/target/order-service-0.1.0-SNAPSHOT-app.jar' if service == 'order...`.
