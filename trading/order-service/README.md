# Order entry, TWAP and verification

This service owns the participant connections named Sa, Re, Ga and Ma, receives screen orders and schedules TWAP.

## What it handles

It validates active-run instruments, whole batches, allowed price steps, supported combinations and current order identity. It owns TWAP progress and compares returned reports with fresh exchange evidence.

## How it connects

It reads current time and instruments from system-control, builds orders using order-sdk, sends them to order-gateway and reads inspection evidence from matching-engine. exchange/order-verification supplies evidence checks.

Used by both Algo and Verification. Sa/Ga use FIX 4.4; Re/Ma use FIX 4.2, two supported versions of the message format.

## Use and checks

The launcher starts it on port 8083. Run mvn -pl trading/order-service -am test from the root. The launcher log is still named runtime/logs/order-verification.log.

TradingService.java owns validated submissions and scheduling. TwapPlan.java calculates exact whole-batch pieces. OrderVerificationService.java owns connections and evidence. TWAP uses a total budget, pauses on freeze and stops future pieces on Stop. Already submitted orders remain independent. Jobs do not survive a service restart.

## Find a specific file

See the [complete file and function guide](../../docs/blueprint.md), [problem-to-file map](../../docs/debugging-guide.md), [order lifecycle guide](../../docs/order-lifecycles.md) and [algorithm guide](../../docs/algo-development.md).

See also [backend data structures](../../docs/data-structures.md) for storage choices and examples.
