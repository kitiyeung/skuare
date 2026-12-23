fix: send the new home clock's time after saving the clocks

## Summary

- `writeClocksTimezones` now reads the clocks back first, and then writes the time. Before, the watch got the time of the previous home clock.
- This is the order that the function comment gives.

Closes #ISSUE

## Checks

- One new test in `DemoWatchTest`. It saves a different home clock and checks the time in the packet.
- `./gradlew check` and `./gradlew allTests` pass on the fork CI.

## Notes for the reviewer

- If the read back fails, the time is not written. The save reports a failure, as before.
- #175 changes the lines immediately above this change and keeps the old order. If you merge #175 first, keep `readClocks()` before `writeTime()` when you resolve the conflict.
- Not tested on a watch.
