Screen readers cannot tell which menu option is selected

Open a menu with one choice, for example the date format, the weekday language or the recurrence. The current option has a different background color only. A screen reader reads all the options in the same way.

The cause is in `BaseEnumDropdown` in `EnumDropdown.kt`. For a menu with one choice, `isSelected` changes only the colors. A menu with several choices is not affected, because its check mark has the text "Selected".

Expected: the screen reader says which option is selected.

I found this in the code and with a temporary UI test. It was not checked with TalkBack or VoiceOver on a phone.
