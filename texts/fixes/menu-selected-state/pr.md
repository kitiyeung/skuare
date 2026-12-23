fix: tell screen readers which menu option is selected

## Summary

- Each option in a menu with one choice now has the `selected` semantics. Before, only the background color showed the current option.
- Menus with several choices do not change. Their check mark already says "Selected".
- There are no new strings and no visual changes.

Closes #ISSUE

## Checks

- `./gradlew check` and `./gradlew allTests` pass on the fork CI.
- A temporary Robolectric UI test fails before the change and passes after it. It is not in this PR, because the project has no Compose UI test library.
- Not checked with TalkBack or VoiceOver on a phone.
