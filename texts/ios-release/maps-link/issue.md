The map link of a recorded location uses maps:// on iOS, which does not open

`AppleMapsLinks` makes a `maps://` link. `research/ios-app-plan.md` records that the Compose `UriHandler` on iOS fails silently with this link.

Expected: an `https://maps.apple.com/` link that opens Maps.

Part of #96.
