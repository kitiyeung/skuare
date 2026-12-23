Number fields split a two-digit number at large text

Set the text size of the phone to 130 % and open Settings. The field "Minutes past the hour" shows 30 as a 3 above a 0.

The cause is in `SliderField`. The box gets one sixth of the row, and the text can go to a second line. The number of clocks and the number of reminders in "Adjust watch features" use the same field, with one digit.

Expected: the number stays on one line at all text sizes.

I found this with a UI test on a screen that is 360 dp wide. It was not tested on a device.
