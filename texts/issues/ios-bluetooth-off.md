iOS: the app can close when you tap + while Bluetooth is off

On iOS, allow Bluetooth for Skuare, then turn Bluetooth off in Settings. Open Skuare and tap +. From the code, I expect that the app closes.

Expected: the app stays open, stops the search and shows an error.

**From the code (main at 0499c82, Kable 0.46.0, moko-permissions 0.20.1):**

- The + button stays visible, because moko reports Granted from the iOS authorization only. It does not look at the Bluetooth power state.
- `startSearching` in `PairingScreenViewModel` collects `Watch.scanner.advertisements`.
- When Bluetooth is off, Kable throws `UnmetRequirementException` there (`awaitPoweredOn` in `CentralManagerCoreBluetoothScanner`).
- Nothing catches it in that `viewModelScope.launch`, and the app has no coroutine exception handler. An uncaught exception stops a Kotlin/Native app.
- Android is not affected, because it uses the system watch picker.

A possible fix: catch the error around the search, end the search and show it through `connectError`. A clear "Bluetooth is off" message needs a new string.

**Not tested:** no test proves this, and I did not run it on iOS.

**To check on an iPhone:** do the steps above and see if the app closes. The simulator cannot confirm this case, because it has no Bluetooth and Kable throws a different error there.
