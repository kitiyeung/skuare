Watch error and location dialogs cut off their text when it does not fit

Use large text, or turn the phone to landscape. The watch error dialog then cuts off its text, and the dialog does not scroll. On a 360 dp wide phone with 200 % text, the Adjust features button does not show at all.

The dialog that explains background location has the same problem. In German with 200 % text, you cannot read the end of the text.

The cause is that the `text` of `WatchErrorDialog` and `LocationDisclosureDialog` does not scroll. `CustomWatchModelDialog` already uses `verticalScroll`.

Expected: you can scroll to all of the text and to the Adjust features button.

I found this with layout tests on a simulated screen. It was not tested on a device.
