fix: translate the title of the hand adjustment dialog

## Summary

- The title of `HandAdjustDialog` now comes from `HandGroup.label`. Before, it showed `CLOCK` or `MODE` in all languages.
- No new strings.

Closes #ISSUE

## Checks

- `./gradlew check` and `./gradlew allTests` pass on the fork CI.

## Notes for the reviewer

- No new test, because the project has no Compose UI test library.
- Not tested on a device or a watch.
