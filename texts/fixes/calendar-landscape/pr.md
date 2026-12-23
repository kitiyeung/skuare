fix: show all calendar days in landscape

## Summary

- The calendar in the date dialog now scrolls up and down when the screen is too low for it. The Material 3 date picker sample uses the same modifier.
- The layout in portrait does not change.

Closes #ISSUE

## Checks

- `./gradlew check` and `./gradlew allTests` pass on the fork CI.
- A local Robolectric test on screens of 640 x 320, 800 x 360 and 915 x 411 dp: each day of June 2025 can be scrolled into view, a swipe to the side changes the month, a drag up or down scrolls, and the year list reaches 2099. The test is not in this PR, because it needs new test libraries.

## Notes for the reviewer

- On the year list, a drag moves the years first. At the end of the list, the drag scrolls the calendar.
- Not tested on a device or on iOS.
