Android 14: Skuare crashes when a paired watch comes near and the Nearby devices permission is off

1. Pair a watch.
2. In the Android settings, remove the **Nearby devices** permission from Skuare.
3. Make the watch advertise, for example with the lower-right button.

Skuare crashes in the background:

```
java.lang.RuntimeException: Unable to start service xyz.d1n0.sync.WatchSyncService
Caused by: java.lang.SecurityException: Starting FGS with type connectedDevice ... targetSDK=37
requires permissions: all of [FOREGROUND_SERVICE_CONNECTED_DEVICE]
any of [BLUETOOTH_ADVERTISE, BLUETOOTH_CONNECT, BLUETOOTH_SCAN, ...]
```

`WatchSyncService.startForegroundAs` calls `startForeground` with the type `connectedDevice`. Android 14 and later permit this type only with one permission from a list. The only permissions that Skuare declares from the list are `BLUETOOTH_CONNECT` and `BLUETOOTH_SCAN`, and Nearby devices controls both. Nothing catches the exception. The `runCatching` in `WatchCompanionService.startSync` covers only the start request.

**Possible fix:** check `BLUETOOTH_CONNECT` in `WatchCompanionService.startSync`. If it is not granted, write a log and do not start the service.

**How I tested (main at 0499c82, debug build, Android 14 emulator):** I did not use a watch. I made the association with `adb shell cmd companiondevice associate`, set it to observed in the system file, and simulated the watch with `adb shell cmd companiondevice simulate-device-appeared`. With the permission, the service started and there was no crash. Without the permission, the app crashed two times in a row. I did not test a real watch, or Android 15 and later.
