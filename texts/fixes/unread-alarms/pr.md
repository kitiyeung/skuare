fix: keep unread alarms on the watch when you save

## Summary

- `writeAlarms` now writes an alarm packet only if the app read that packet from the watch.
- Before, a save also wrote the unread packet with default values. This erased those alarms.
- When both packets are read, the app writes both, as before. The packet bytes do not change.

Closes #ISSUE

## Checks

- Two new tests in `AlarmsScreenViewModelTest`, one for each packet that can be unread. They use the demo watch.
- `./gradlew check` and `./gradlew allTests` pass on the fork CI.

## Notes for the reviewer

- If the first packet stays unreadable, the read-back after a save also fails. The snooze alarm is written, but the screen still shows it as not saved.
- Not tested on a watch.
