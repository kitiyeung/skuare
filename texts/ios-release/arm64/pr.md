build: require arm64 instead of armv7 on iOS

## Summary

- `UIRequiredDeviceCapabilities` in `Info.plist` now lists `arm64`.

Closes #ISSUE
Part of #98

## Checks

- `./gradlew check` and `./gradlew allTests` pass on the fork CI.
- **XCODE-BUILD-TODO (replace this line with the real result before you post)**

## Notes for the reviewer

- Not tested on a device.
