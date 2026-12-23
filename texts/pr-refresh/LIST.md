# PR description refresh

Open pull requests by kitiyeung on DinoLeung/skuare, exported on 2026-12-23. `old/<number>.md` is the exact live body. Put the new body in `new/<number>.md`: the whole body, with no title line.

46 pull requests: 8 already follow the template, 38 do not. The other 38 were refreshed on 2026-12-23 with the bodies in `new/`.

- Hidden header "yes": the body starts with a `claude-projects-attribution` comment. Keep it as the first line until Kit decides about it. Do not add it to other bodies.
- CodeRabbit block "yes": the body ends with an auto-generated block. Copy it to the end of the new body without changes.
- A new body is posted only if the live body is still the same as the file in `old/`.

| PR | Title | Branch | Already follows the template | Edited by Dino | Hidden header | CodeRabbit block |
|---|---|---|---|---|---|---|
| 113 | feat: add Malay | `feat/i18n-ms` | no | no | no | no |
| 115 | feat: add Norwegian Bokmål | `feat/i18n-nb` | no | no | no | yes |
| 116 | feat: add Czech | `feat/i18n-cs` | no | no | no | no |
| 120 | feat: add Indonesian | `feat/i18n-id` | no | no | no | no |
| 121 | feat: add Vietnamese | `feat/i18n-vi` | no | no | no | no |
| 125 | feat: add Kriol | `feat/i18n-rop` | no | no | no | no |
| 126 | feat: add Greek | `feat/i18n-el` | no | no | no | yes |
| 130 | feat: add Swedish | `feat/i18n-sv` | no | no | no | no |
| 131 | feat: add Ukrainian | `feat/i18n-uk` | no | no | no | no |
| 133 | feat: add Danish | `feat/i18n-da` | no | no | no | no |
| 134 | feat: add Dutch | `feat/i18n-nl` | no | no | no | no |
| 137 | feat: add Romanian | `feat/i18n-ro` | no | no | no | no |
| 138 | feat: add Finnish | `feat/i18n-fi` | no | no | no | no |
| 140 | feat: add Hungarian | `feat/i18n-hu` | no | no | no | no |
| 142 | feat: add Cantonese | `feat/i18n-yue` | no | no | no | yes |
| 144 | feat: add Turkish | `feat/i18n-tr` | no | no | no | no |
| 145 | chore: add the iOS find phone ringer, notification, sound store and picker, compile-only | `chore/ios-find-phone-compile-only` | no | no | no | no |
| 149 | refactor(kasio): give the protocol library its own logger and drop Koin from Watch | `refactor/kasio-logger` | no | no | no | yes |
| 150 | refactor(kasio): move the connection manager out of the protocol library | `refactor/move-watch-connection-manager` | yes | no | no | no |
| 151 | refactor(kasio): make the library API the app needs public | `refactor/kasio-public-api` | no | no | no | no |
| 152 | refactor(kasio): keep Kable types out of the protocol library's API | `refactor/kasio-wrap-kable` | yes | no | no | no |
| 153 | docs(kasio): first kasio release, 0.1.0 | `docs/kasio-0.1.0` | yes | no | no | no |
| 155 | build: move the protocol library into its own kasio module | `build/kasio-module` | yes | no | no | no |
| 156 | build(kasio): add the iosX64 target, so the tests run on an Intel Mac | `build/kasio-ios-x64` | yes | no | no | no |
| 158 | build: speed up the unit test workflow | `ci/speed-up-unit-test` | no | no | no | yes |
| 182 | fix: keep a watch forgotten while it is connecting from coming back | `fix/forget-while-connecting` | yes | no | yes | no |
| 184 | fix: keep the typed digits in duration fields when seconds or minutes pass 59 | `fix/duration-field-typing` | no | no | yes | no |
| 186 | build: compile against Android 37.1 | `build/compile-sdk-37-1` | no | no | yes | no |
| 192 | fix: send the new home clock's time after saving the clocks | `fix/home-clock-time-order` | no | no | yes | no |
| 193 | fix: keep unread alarms on the watch when you save | `fix/keep-unread-alarms` | no | no | yes | no |
| 196 | build: require arm64 instead of armv7 on iOS | `build/ios-arm64-capability` | no | no | yes | no |
| 198 | build: take the iOS version from the Gradle version | `build/ios-version-from-gradle` | no | no | yes | no |
| 200 | chore: translate the iOS permission prompts | `feat/ios-permission-translations` | no | no | yes | no |
| 202 | fix: use an https Apple Maps link for recorded locations on iOS | `fix/ios-apple-maps-link` | no | no | yes | no |
| 203 | fix: block Save while a reminder title is too long | `fix/reminder-title-error` | no | no | yes | no |
| 217 | fix: translate the title of the hand adjustment dialog | `fix/hand-adjustment-title` | no | no | yes | no |
| 218 | fix: keep reminder titles and watch names on one line | `fix/single-line-names` | yes | no | yes | no |
| 219 | fix: show the full recurrence of a reminder on its card | `fix/reminder-recurrence-cut-off` | yes | no | yes | no |
| 220 | fix: say when pairing finds no watch on Android | `fix/pairing-no-watch-found` | no | no | yes | no |
| 221 | fix: tell screen readers which menu option is selected | `fix/menu-selected-state` | no | no | yes | no |
| 222 | fix: keep the number in slider fields on one line at large text | `fix/slider-field-large-text` | no | no | yes | no |
| 223 | fix: scroll the watch error and location dialogs when their text does not fit | `fix/dialog-large-text` | no | no | yes | no |
| 224 | fix: say which clock is pinned to screen readers | `fix/pinned-clock-accessibility` | no | no | yes | no |
| 230 | fix: show all calendar days in landscape | `fix/calendar-landscape-scroll` | no | no | yes | yes |
| 231 | build: pin third-party release actions to commit SHAs | `build/pin-release-actions` | no | no | yes | no |
| 232 | fix: keep reading watch replies after an empty Bluetooth packet | `fix/empty-ble-packet` | no | no | yes | no |
