fix: prevent a crash when a watch comes near without the Nearby devices permission

Closes #226

## What changed

- `WatchCompanionService` now checks `BLUETOOTH_CONNECT` before it starts `WatchSyncService`. If the permission is not granted, it writes a log and does not start the service.
- Before, `startForeground` in `WatchSyncService` threw a `SecurityException` on Android 14 and later, and Skuare crashed.
- With the permission, nothing changes.
- The user gets no message. Background sync works again after the user permits Nearby devices.

## How it was tested

- [x] `./gradlew check` and `./gradlew allTests` pass
- Android 14 emulator only, with a simulated watch (`adb shell cmd companiondevice simulate-device-appeared`):
  - Without the permission, the watch appeared two times. Skuare wrote the log each time and did not crash. `main` crashed in the same test.
  - With the permission, and after the permission was granted again, the sync service started.
- Not tested on a phone with a watch, or on Android 15 and later.
- There is no unit test, because a test of this Android service needs a new test library.

## Checklist

- [x] Commit subjects follow Conventional Commits and read as user-facing notes
