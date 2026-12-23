build: take the iOS version from the Gradle version

## Summary

- A new Xcode build phase, "Set Version From Gradle", runs `scripts/ios-version.sh`.
- The script reads `versionName` and `versionCode` from `composeApp/build.gradle.kts` and writes them into the `Info.plist` of the built app. The build stops if it cannot find them.
- iOS only accepts numbers, so the script removes a suffix: `0.2.1-rc1` becomes `0.2.1`.
- The source `Info.plist` keeps 1.0 and 1. A comment says why.

Closes #ISSUE
Part of #98

## Checks

- `./gradlew check` and `./gradlew allTests` pass on the fork CI. The fork CI does not run Xcode.
- The two `sed` commands of the script give `0.2.1` and `18` from the current `build.gradle.kts`.
- **XCODE-BUILD-TODO (replace this line with the real result before you post)**

## Notes for the reviewer

- A release candidate and its final release show the same version text. Only the build number can tell them apart.
- Not tested on a device.
