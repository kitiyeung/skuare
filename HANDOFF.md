# Handoff: work that needs a Mac and posting

This branch holds texts and a work list only. Do not open a pull request from it.

Upstream is `DinoLeung/skuare`. Branches are on this fork. In each text file, the first line is the title and the rest is the body.

## Work list

### 1. iOS release changes (build, sign, post)

Read `texts/ios-release/NOTES.md` first.

| Branch | Texts | Left to do | Status |
|---|---|---|---|
| `build/ios-arm64-capability` | `texts/ios-release/arm64/` | combined Xcode build, check signature, duplicate search, post issue and PR | done: issue 195, PR 196 |
| `build/ios-version-from-gradle` | `texts/ios-release/ios-version/` | combined Xcode build, check signature, duplicate search, post issue and PR | done: issue 197, PR 198 |
| `feat/ios-permission-translations` | `texts/ios-release/permission-translations/` | reword to `chore:` and sign, combined Xcode build, duplicate search, post issue and PR | done: issue 199, PR 200 |
| `fix/ios-apple-maps-link` | `texts/ios-release/maps-link/` | combined Xcode build, check signature, duplicate search, post issue and PR | done: issue 201, PR 202 |

### 2. Issues that need no build (post the issue only)

Before you post, search upstream issues and PRs for a duplicate, and check that upstream main did not change the code that the text names (checked at 0499c82).

| Text | Status |
|---|---|
| `texts/issues/ios-bluetooth-off.md` | done: issue 187 |
| `texts/issues/watch-name-non-latin.md` | done: issue 188 |
| `texts/issues/home-city-dst-flag.md` | done: issue 189 |
| `texts/issues/reminder-title-unsupported-characters.md` | done: issue 225 |
| `texts/issues/nearby-devices-permission-crash.md` | done: issue 226 |

### 3. Bug fixes and other changes (re-sign, post)

Each branch had a green Unit Test on its head before signing (2026-12-23). No build on a Mac is necessary.

| Branch | Head | Texts | Left to do | Status |
|---|---|---|---|---|
| `fix/home-clock-time-order` | 542644d5 | `texts/fixes/home-clock/` | re-sign, duplicate search, post issue and PR | done: issue 190, PR 192 |
| `fix/keep-unread-alarms` | 348cd6db | `texts/fixes/unread-alarms/` | re-sign, duplicate search, post issue and PR | done: issue 191, PR 193 |
| `fix/reminder-title-error` | 8b8651ac | `texts/fixes/reminder-title/` | re-sign, duplicate search, post issue and PR | done: issue 194, PR 203 |
| `fix/hand-adjustment-title` | 3f851477 | `texts/fixes/hand-adjustment-title/` | re-sign, duplicate search, post issue and PR | done: issue 209, PR 217 |
| `fix/single-line-names` | aa6054a1 | `texts/fixes/single-line-names/` | re-sign, duplicate search, post issue and PR | done: issue 210, PR 218 |
| `fix/reminder-recurrence-cut-off` | 74997197 | `texts/fixes/reminder-recurrence/` | re-sign, duplicate search, post issue and PR | done: issue 211, PR 219 |
| `fix/pinned-clock-accessibility` | d96ef13d | `texts/fixes/pinned-clock/` | re-sign, duplicate search, post issue and PR | done: issue 212, PR 224 |
| `fix/pairing-no-watch-found` | cf271183 | `texts/fixes/pairing-no-watch/` | re-sign, duplicate search, post issue and PR | done: issue 213, PR 220 |
| `fix/menu-selected-state` | 3302839c | `texts/fixes/menu-selected-state/` | re-sign, duplicate search, post issue and PR | done: issue 214, PR 221 |
| `fix/slider-field-large-text` | f7e83e5d | `texts/fixes/slider-field-large-text/` | re-sign, duplicate search, post issue and PR | done: issue 215, PR 222 |
| `fix/dialog-large-text` | 9c504499 | `texts/fixes/dialog-large-text/` | re-sign, duplicate search, post issue and PR | done: issue 216, PR 223 |
| `fix/calendar-landscape-scroll` | 36175a2b | `texts/fixes/calendar-landscape/` | re-sign, duplicate search, post issue and PR | done: issue 227, PR 230 |
| `build/pin-release-actions` | 9f703085 | `texts/fixes/pin-release-actions/` | re-sign, duplicate search, post issue and PR | done: issue 228, PR 231 |
| `fix/empty-ble-packet` | 30032747 | `texts/fixes/empty-ble-packet/` | re-sign, duplicate search, post issue and PR | done: issue 229, PR 232 |
| `fix/missing-bluetooth-permission-crash` | 7da0be69 | `texts/fixes/missing-bluetooth-permission/` | re-sign, duplicate PR search, post the PR only: issue 226 is already open and the text names it | done: issue 226, PR 235 |
| `chore/coderabbit-skip-translations-docs` | 2f9d09f2 | `texts/fixes/coderabbit-skips/` | re-sign, duplicate search, post issue and PR | done: issue 234, PR 236 |

A new signature changes the head. Wait for Unit Test on the new head before you open the PR.

### 4. Changes to open pull requests

| PR | Branch | Left to do | Status |
|---|---|---|---|
| 193 | `fix/keep-unread-alarms` | add `texts/fixes/unread-alarms/readback.patch` to the single commit, sign, push, check Unit Test, update the PR text | done: head d927d623, text updated |
| 142 | `feat/i18n-yue` | re-sign the one commit, push, check Unit Test, mark the PR ready for review if it is a draft (see below) | done: head 0f7eb963, was not a draft |
| 158 | `ci/speed-up-unit-test` | replace the PR description with `texts/updates/pr-158-body.md` (new timings). No code change, nothing to sign | done |

The patch applies on 348cd6db. On that branch:

```
git fetch origin handoff
git show origin/handoff:texts/fixes/unread-alarms/readback.patch | git apply --index
git commit --amend --no-edit -S
git push --force-with-lease
```

The patch makes the text of PR 193 out of date. After Unit Test is green, replace the PR body with the body in `texts/fixes/unread-alarms/pr.md` (all lines after the title).

PR 142: the Cantonese wording is approved. The branch is one commit on upstream main at 0499c82, head 48aadcf, with a green Unit Test but no verified signature.

```
git fetch origin
git rev-parse --short origin/feat/i18n-yue
git worktree add --detach ../skuare-yue origin/feat/i18n-yue
cd ../skuare-yue
git commit --amend --no-edit -S
git push --force-with-lease=feat/i18n-yue:48aadcfe049c096059eea6e47cf7c9fd8a5c30b8 origin HEAD:refs/heads/feat/i18n-yue
```

Then check that Unit Test is green on the new head. Read the live PR body. A saved copy of it fits the current strings; if the live body says that the wording still needs a check, remove that line. Mark the PR ready for review if it is still a draft.

PR 158: the whole file is the body, it has no title line. Do not change the title. Keep any text that a bot added at the end of the live body.

### 5. Review fixes for the kasio pull requests

Follow `kasio-fixes/HANDOFF-KASIO.md`. It has the commands, the expected heads and tree hashes, and the text to add to PR 155. No new issue or PR. PRs 149 to 152 do not change. If a branch head is not the one in that file, do not continue: the steps need a new rehearsal first.

| PR | Branch | Left to do | Status |
|---|---|---|---|
| 155 | `build/kasio-module` | apply the three `module-*` patches, amend the last commit, sign, push, update the PR text | done: head d742b2cb, text updated |
| 156 | `build/kasio-ios-x64` | rebase onto the new 155, sign, push | done: head c6561597 |
| 153 | `docs/kasio-0.1.0` | rebase onto the new 155, apply the two `docs-*` patches, amend, sign, push | done: head f18eb221, base tip in the PR text updated |

After the push, check that Unit Test is green on all three branches.

More items can be added to this branch. Fetch it again before you start a new item.

## Posting rules

- For each change: one upstream issue, then one PR that says `Closes #N`. Replace `#ISSUE` in `pr.md` with that number.
- One topic and one commit per PR. Follow upstream `CLAUDE.md` and `.coderabbit.yaml`.
- Write in ASD Simplified Technical English. Post the text of the file and add nothing such as a footer. Commit messages have no trailers.
- State only checks that ran. Replace each `XCODE-BUILD-TODO` line before you post.
- Commits must be signed and show as Verified on GitHub.
- When an item is posted, set its status to `done` with the issue and PR numbers, then commit and push this branch.
