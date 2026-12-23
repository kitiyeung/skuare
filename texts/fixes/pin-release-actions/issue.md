Pin the outside actions in the release workflow to commit SHAs

`release.yml` uses two actions from outside GitHub by tag: `softprops/action-gh-release@v3` and `r0adkll/upload-google-play@v1`. The owner of an action can move such a tag to a different commit. GitHub recommends a full-length commit SHA, because it always gives the same code.

Expected: the two actions are pinned to a commit SHA, with the version in a comment. Dependabot continues to update them.
