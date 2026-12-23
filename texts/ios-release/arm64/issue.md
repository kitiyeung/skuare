The iOS app lists armv7 as a required device capability

`iosApp/iosApp/Info.plist` has `armv7` in `UIRequiredDeviceCapabilities`. This value comes from the project template. The app needs iOS 18, and all devices that run iOS 18 are arm64.

Expected: `arm64`, as `research/ios-app-plan.md` says.

Part of #98.
