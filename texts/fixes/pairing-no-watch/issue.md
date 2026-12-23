Android: pairing ends without a message when no watch is found

Tap + while the watch does not advertise. The system search dialog closes by itself after some time, and Skuare shows nothing.

The cause is in `WatchPicker.android.kt`. The launcher callback returns when the result is not `RESULT_OK`, and `onFailure` only writes to the log.

Android gives `RESULT_DISCOVERY_TIMEOUT` when the search stops with no device. It gives a different result when the user closes the dialog.

Expected: Skuare says that it found no watch, and tells the user to try again.

I found this in our code and in the source of the Android pairing dialog. It was not tested on a device.
