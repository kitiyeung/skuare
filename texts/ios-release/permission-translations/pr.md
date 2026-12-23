chore: translate the iOS permission prompts

## Summary

- A new `iosApp/iosApp/InfoPlist.xcstrings` has the Bluetooth text and the two location texts in all 13 languages.
- The catalog is in the Xcode project.
- `TRANSLATING.md` has a new optional step 4 for these texts. "Declare the language" is now step 5.

Closes #ISSUE
Part of #98

## Checks

- `./gradlew check` and `./gradlew allTests` pass on the fork CI.
- A script check: the catalog has the three keys, each in all the languages of `CFBundleLocalizations`. The English texts are the same as in `Info.plist`.
- **XCODE-BUILD-TODO (replace this line with the real result before you post)**

## Notes for the reviewer

- A native speaker did not check the new texts.
- `checkTranslations` does not check the catalog. A language that has no entry shows the prompts in English.
- Not tested on a device.
