fix: keep the number in slider fields on one line at large text

## Summary

- The number box in `SliderField` now has a width that follows the text size (two times the font size, plus the 32 dp padding). Before, it got one sixth of the row.
- The label gets the remaining width.
- The field is now single line.

Closes #ISSUE

## Checks

- `./gradlew check` and `./gradlew allTests` pass on the fork CI.
- I looked at screenshots from a temporary Robolectric test at 100 %, 130 % and 200 % text on a 360 dp wide screen. The number stays on one line. The test is not in this PR, because the project has no UI test library.

## Notes for the reviewer

- At the normal text size on a 360 dp phone, the box is a little wider than before (64 dp, before about 51 dp). On a wide screen, it is narrower than before.
- Not tested on a device.
