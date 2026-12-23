build: pin third-party release actions to commit SHAs

Closes #ISSUE

## What changed

- `release.yml` now uses `softprops/action-gh-release` at the commit of v3.1.0, and `r0adkll/upload-google-play` at the commit of v1.1.5. These are the commits that the `v3` and `v1` tags point to now, so the workflow runs the same code.
- The version is in a comment. Dependabot reads this comment, and updates the SHA and the comment together.

## How it was tested

- [x] `./gradlew check` and `./gradlew allTests` pass on the fork CI
- [ ] The release workflow was not run. It runs only for a version tag, and it needs the release secrets.
- [ ] Tried on a phone with a watch: not watch related

## Notes for the reviewer

- You can check a SHA with `git ls-remote --tags https://github.com/softprops/action-gh-release` (the same for the other action).
- One limit: GitHub does not make Dependabot security alerts for an action that is pinned to a SHA. The weekly version updates continue.
