An empty Bluetooth packet stops the handling of watch replies

If the watch sends a notification with no bytes, the app cannot handle the replies that come after it.

The cause is in `handlePacket`. It reads the opcode with `packet.first()`, and `first()` throws an exception on an empty array. This ends the job that reads the replies. Each later request then stops at its timeout, until the watch connects again.

Expected: the app logs the empty packet and continues to read the replies.

I found this in the code. It was not seen on a watch or a device.
