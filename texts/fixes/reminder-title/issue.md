Save stays enabled when a reminder title is too long

Type a title with 18 characters, then type one more. The field does not show the last character. It shows an error, but Save stays enabled and writes the 18 characters.

The cause is `hasErrors` in `RemindersScreenViewModel`. It uses `all`, so it is true only when all 5 titles or all 5 configs have an error. `AlarmsScreenViewModel` does the same with its 4 alarm errors. I found no visible effect there.

Expected: the field keeps the text that I typed, and the error disables Save until I make the title shorter. The watch name field does this.
