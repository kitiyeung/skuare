The recurrence of a reminder is cut off on its card

Open the Reminders tab in German. The closed recurrence menu shows `Einm` instead of `Einmalig`. In English, `Monthly` does not fit on a phone that is 360 dp wide. With larger text, only two or three letters stay.

The cause is in `ReminderCard`. The recurrence menu gets one third of the row, and the text stays on one line.

Expected: you can read the recurrence without opening the menu.

I found this with a UI test. It was not tested on a device.
