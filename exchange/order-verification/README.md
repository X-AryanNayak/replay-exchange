# Checking the exchange evidence

This library checks whether the exchange state agrees with the order result.

## What it handles

It checks traded and remaining quantities, admitted or rejected orders, waiting locations and other order evidence. It does not own a participant connection or run a separate server.

## How it connects

trading/order-service uses it alongside received FIX reports. Its checks use a fresh view prepared by matching-engine.

Used whenever the Trace screen reports a checked result, and by automated order checks.

## Use and checks

Run mvn -pl exchange/order-verification -am test from the root. It is included automatically by the trading service.

service/evaluation/ExchangeStateEvaluator.java is the main evidence checker. Test files deliberately alter evidence to verify that disagreements fail.

## Find a specific file

See the [complete file and function guide](../../docs/blueprint.md), [problem-to-file map](../../docs/debugging-guide.md), [order lifecycle guide](../../docs/order-lifecycles.md) and [algorithm guide](../../docs/algo-development.md).

See also [backend data structures](../../docs/data-structures.md) for storage choices and examples.
