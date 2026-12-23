Reminder titles lose letters that the watch cannot show, with no warning

Save a reminder title as `Café`. It reads back as `Caf■`. The text that you typed is lost, and nothing tells you this before you press Save.

| You type | Reads back |
| --- | --- |
| `Café` | `Caf■` |
| `Mum’s` (curly apostrophe) | `Mum■s` |
| `Чай` | `■■■` |
| `カイギ` (full-width katakana) | `■■■` |

`Char.toCasioByte` gives the fallback byte `FF` for each character that is not in the watch character set. The set has ASCII, a few symbols and half-width katakana. `ReminderTitle` checks only the length. The app is translated into languages such as Russian, Japanese, Chinese, Korean and Thai, so many users can have this problem.

**A unit test shows (main at 0499c82):** `ReminderTitle.fromBytes(ReminderTitle(title).bytes).value` does not return `title` for the four titles above.

The ■ itself is correct. The missing warning is the problem. **Which fix do you want?**

1. Show a text below the field that names the characters the watch cannot show. Save stays permitted.
2. Show an error and do not permit Save until the user removes these characters.
3. Replace a character that has a close match (`é` to `e`, `’` to `'`, full-width to half-width katakana), and use 1 or 2 for the others.

All three need one new string in each language. Option 1 is the smallest and does not stop a user who can accept ■.

#188 is a similar problem in the watch name. The difference is that the character set for reminder titles is known, so a warning here does not need a check on a watch.

I did not test this on a watch.
