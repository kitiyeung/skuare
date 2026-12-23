The iOS app always has version 1.0 (1)

`iosApp/iosApp/Info.plist` sets `CFBundleShortVersionString` to 1.0 and `CFBundleVersion` to 1. Android takes its version from `composeApp/build.gradle.kts`. A new release does not change the iOS version.

Expected: iOS takes its version from Gradle too.

Part of #98.
