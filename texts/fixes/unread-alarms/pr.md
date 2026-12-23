fix: keep unread alarms on the watch when you save

## Summary

- `writeAlarms` now writes an alarm packet only if the app read that packet from the watch.
- Before, a save also wrote the unread packet with default values. This erased those alarms.
- When both packets are read, the app writes both, as before. The packet bytes do not change.
- `readAlarms` now asks for the second packet also if the first fails. Thus a saved snooze alarm does not stay shown as not saved.

Closes #191

## Checks

- Three new tests in `AlarmsScreenViewModelTest`. They use the demo watch. Two are for the packet that cannot be read. One is for the snooze alarm save.
- `./gradlew check` and `./gradlew allTests` pass on the fork CI.

## Notes for the reviewer

- If the watch answers neither request, the read takes 10 s, not 5 s.
- Not tested on a watch.
