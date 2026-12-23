fix: use an https Apple Maps link for recorded locations on iOS

## Summary

- `AppleMapsLinks` now makes `https://maps.apple.com/?ll=…&q=…` instead of `maps://?ll=…&q=…`. The query does not change.

Closes #ISSUE
Part of #96

## Checks

- The two tests of this link in `MapLinkBuilderTest` now expect the `https` link.
- `./gradlew check` and `./gradlew allTests` pass on the fork CI.
- **XCODE-BUILD-TODO (replace this line with the real result before you post)**

## Notes for the reviewer

- Not tested on a device. It is not checked that the link opens Maps.
