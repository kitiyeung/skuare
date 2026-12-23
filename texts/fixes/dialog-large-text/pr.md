fix: scroll the watch error and location dialogs when their text does not fit

## Summary

- The text of `WatchErrorDialog` now scrolls. With large text or in landscape, you can now reach all of the text and the Adjust features button.
- The text of the background location dialog now scrolls too. Google Play requires this text, so the user must be able to read all of it.

Closes #ISSUE

## Checks

- `./gradlew check` and `./gradlew allTests` pass on the fork CI.
- I checked both dialogs with temporary layout tests (Robolectric) at 200 % text and in landscape. The tests failed before the change and passed after it. They are not in this PR, because they need new test libraries.

## Notes for the reviewer

- When the text does not fit, the Adjust features button is at the end of the text. The user must scroll to it.
- Not tested on a device.
