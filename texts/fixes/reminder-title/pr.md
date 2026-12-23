fix: block Save while a reminder title is too long

## Summary

- `hasErrors` on the reminders screen now uses `any`, not `all`. One title that is too long disables Save.
- A title field now keeps the text that is too long, as the watch name field does. You can see what to delete.
- The alarms screen had the same `all` for its 4 alarms. It now uses `any` too.

Closes #ISSUE

## Checks

- One new test in `RemindersScreenViewModelTest` and one in `AlarmsScreenViewModelTest`.
- `./gradlew check` and `./gradlew allTests` pass on the fork CI.

## Notes for the reviewer

- The typed text is in `ReminderUiState`, not in the composable. Thus it stays when the card scrolls off the screen.
- Not tested on a device.
