fix: say which clock is pinned to screen readers

## Summary

- The pinned clock now has the state "Pinned" in its semantics.
- The long press on the other clocks now has the name "Pin".
- There is one new string, `clock_pinned`, in English and in the 12 translations.

Closes #ISSUE

## Checks

- A temporary Robolectric test read the semantics of the card: the pinned clock had the state in English and German, and the other clock had no state and a long press named "Pin". The test is not in this PR, because the project does not have these test libraries.
- `./gradlew check` and `./gradlew allTests` pass on the fork CI.

## Notes for the reviewer

- Not tested on a device. I did not listen to it with TalkBack or VoiceOver.
- No native speaker checked the new translations.
