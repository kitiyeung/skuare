fix: show the full recurrence of a reminder on its card

Closes #ISSUE

## What changed

- The recurrence menu is now on its own line, above the date fields. Both use the full width of the card.
- Each reminder card is now one field taller. If you prefer a different layout, tell me.

## How it was tested

- [x] `./gradlew check` and `./gradlew allTests` pass
- [ ] Tried on a phone with a watch: not tested on a device

A temporary UI test shows that `Monthly` (English, 360 dp) and `Wöchentlich` (German, 411 dp) do not fit before the change and fit after it. It is not part of this PR.

## Checklist

- [x] Commit subjects follow Conventional Commits and read as user-facing notes
