# Shared exchange language

This folder defines the values and message layouts that the exchange services agree to use.

## What it handles

It handles instrument and order names, quantity/price fields, rule-file loading and access to the run files shared by local services. It makes no trading decisions.

## How it connects

system-control writes setup and commands; matching-engine reads commands and writes results; order-gateway and market-data read or write the agreed formats. All use this library.

Used by Java exchange modules and the order tools whenever they exchange internal values.

## Use and checks

It runs as part of other services. Run mvn -pl exchange/common -am test from the root to check it.

The codec folder writes and reads message fields. repository/sharedmemory handles common run files. enums defines allowed named values. config locates settings.

## Find a specific file

See the [complete file and function guide](../../docs/blueprint.md), [problem-to-file map](../../docs/debugging-guide.md), [order lifecycle guide](../../docs/order-lifecycles.md) and [algorithm guide](../../docs/algo-development.md).

See also [backend data structures](../../docs/data-structures.md) for storage choices and examples.
