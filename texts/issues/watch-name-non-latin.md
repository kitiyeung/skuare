A watch name with accents or non-Latin letters changes to wrong characters

Set the watch name to `Zoë` in Settings and save it. The name reads back as `Zo�`. The name `腕時計` reads back as `UB` and a control character.

The cause is in `WatchName.packet`. It writes only the low byte of each character, but `WatchName.fromPacket` reads UTF-8.

**A unit test shows (main at 0499c82):** `WatchName.fromPacket(WatchName(name).packet).value` does not return `name` for these two names.

**From the code only:**

- The settings screen shows the wrong name after the save, because it reads the name back.
- The watch list takes the wrong name at the next connection.
- The demo watch keeps the bytes that the app writes, so it should show this without a real watch.

**Two possible fixes. Which one do you want?**

1. Write UTF-8, with a limit of 19 bytes. More names work, but a name in Japanese can have only 6 characters. This is correct only if the watch reads UTF-8.
2. Accept only ASCII characters and show an error for all others. This does not depend on the character set of the watch, but it needs a new string.

**To check on a watch:**

- Which bytes does the watch show correctly? Reminder titles use the Casio character set (`toCasioByte`). I do not know which set the watch name uses.
- What bytes does the app read after you set a name with such characters with the official app, if it permits them?

I did not test this on a watch.
