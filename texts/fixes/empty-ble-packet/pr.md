fix: keep reading watch replies after an empty Bluetooth packet

## Summary

- `handlePacket` now reads the opcode with `firstOrNull()`. An empty packet goes to the "Unsupported packet" log, and the app reads the next replies.

Closes #ISSUE

## Checks

- One new test in `HandlePacketTest`. It fails without the fix.
- `./gradlew check` and `./gradlew allTests` pass on the fork CI.

## Notes for the reviewer

- #149 to #158 move `WatchExtensions.kt` to the `kasio` module. Git applies the source change to the new path. The test does not move correctly: it must go to `kasio/src/commonTest` with the package `xyz.d1n0.kasio.model`, and the Koin setup is then not necessary.
- Not tested on a watch.
