fix: keep reminder titles and watch names on one line

Closes #ISSUE

## What changed

- The reminder title field and the watch name field are now `singleLine`. Enter does not add a line break.
- `singleLine` does not remove line breaks from pasted text. A new function, `toSingleLine`, changes them to spaces in the two fields.
- The reminder title error fix changes the same field in `ReminderCard.kt`. The two branches merge without a conflict now.
- A line break that is already saved on a watch stays until you edit the field.

## How it was tested

- [x] `./gradlew check` and `./gradlew allTests` pass
- [ ] Tried on a phone with a watch: not tested on a device or a watch

Two new tests in `SingleLineTest`. A temporary UI test of the reminder card (Enter key and typed line break) passes with the change. It is not part of this PR.

## Checklist

- [x] Commit subjects follow Conventional Commits and read as user-facing notes
