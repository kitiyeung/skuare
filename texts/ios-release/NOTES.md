# iOS release changes: build notes

Checked 2026-12-23 against upstream main 0499c820. All four branches are one commit on top of it, do what `research/ios-app-plan.md` asks, and have a green Unit Test (`check` and `allTests`) on their head. No code fix is needed.

| Folder | Branch | Head | Issue |
|---|---|---|---|
| `arm64/` | `build/ios-arm64-capability` | 8b2a9a33 | part of #98 |
| `ios-version/` | `build/ios-version-from-gradle` | b7b9b865 | part of #98 |
| `permission-translations/` | `feat/ios-permission-translations` | d25c9fee | part of #98 |
| `maps-link/` | `fix/ios-apple-maps-link` | 9571eed3 | part of #96 |

## Reword one commit before you post it

On `feat/ios-permission-translations`, change the subject to `chore: translate the iOS permission prompts`. `permission-translations/pr.md` already uses this title.

Reason: `scripts/store-changelog.sh` puts each `feat` subject in the Android F-Droid and Play changelog, and this change is for iOS only.

`git commit --amend -S -m "chore: translate the iOS permission prompts"`, then `git push --force-with-lease`. Wait for Unit Test on the new head.

## One Xcode build for all four

The four branches merge cleanly on 0499c820 (tried in the order of the table). Merge them into a local branch, do not push it, and run one Xcode build. Then check in the built app:

- `Info.plist`: `CFBundleShortVersionString` 0.2.1, `CFBundleVersion` 18, `UIRequiredDeviceCapabilities` arm64.
- `InfoPlist.strings` is in the `.lproj` folder of each of the 13 languages.
- Build a second time without a clean, and check the two version values again.

The maps link change is Kotlin only, and the combined build covers it.

In each `pr.md`, replace the `XCODE-BUILD-TODO` line with what you ran, for example: "- An Xcode build of this change together with the other three iOS release changes succeeds." Write what you saw in the built app only if you looked.
