fix: say when pairing finds no watch on Android

## Summary

- When the system pairing dialog closes with `RESULT_DISCOVERY_TIMEOUT`, the watch list now shows a snackbar. It says that no watch was found and how to try again.
- When the user closes the dialog, Skuare shows nothing, as before.
- `rememberWatchPicker` has a new `onNoWatchFound` callback. iOS has no picker and does not use it.
- There is one new string, `pairing_no_watch_found`, in English and in the 12 translations.

Closes #ISSUE

## Checks

- A temporary Robolectric test sent each result code to the picker. Only `RESULT_DISCOVERY_TIMEOUT` called `onNoWatchFound`. The test is not in this PR, because the project does not have these test libraries.
- The source of the Android pairing dialog (Android 13, Android 14 and `main`) returns `RESULT_DISCOVERY_TIMEOUT` when the search stops with no device.
- `./gradlew check` and `./gradlew allTests` pass on the fork CI.

## Notes for the reviewer

- Not tested on a device or an emulator. The system dialog and the snackbar were not seen.
- `RESULT_INTERNAL_ERROR` still only goes to the log, because "No watch found" is not correct for it.
- No native speaker checked the new translations.
