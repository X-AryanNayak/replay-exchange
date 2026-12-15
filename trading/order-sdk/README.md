# Reusable order building blocks

This library lets a participant describe an order once and reuse the same sending and checking code.

## What it handles

It provides the three choices of action, price rule and lifetime; combines them into a request; manages the FIX connection; and compares received reports with expectations. It does not run an algorithm schedule.

## How it connects

order-service uses the library for manual orders and TWAP children. Controlled checks also use it to describe expected outcomes. The participant connection talks to exchange/order-gateway.

Used by all screen-driven submissions and reusable order scenarios.

## Use and checks

Run mvn -pl trading/order-sdk -am test from the root. The library runs inside its caller rather than as its own service.

order contains the three choices. execution contains request construction and result checks. client contains connection and message handling. Prices accepted by price blocks are decimal rupees.

## Find a specific file

See the [complete file and function guide](../../docs/blueprint.md), [problem-to-file map](../../docs/debugging-guide.md), [order lifecycle guide](../../docs/order-lifecycles.md) and [algorithm guide](../../docs/algo-development.md).

See also [backend data structures](../../docs/data-structures.md) for storage choices and examples.
