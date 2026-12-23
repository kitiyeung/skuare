# Fold the review fixes into the open kasio PRs

Four fixes, two branches changed, one more rebased. No new issue or PR. Every commit keeps its message.

| Branch (PR) | What happens |
|---|---|
| build/kasio-module (#155) | amend the last commit with the three `module-*.patch` files |
| build/kasio-ios-x64 (#156) | rebase only |
| docs/kasio-0.1.0 (#153) | rebase, then amend with the two `docs-*.patch` files |

The earlier branches (#149 to #152) do not change.

## Steps

Commits must be signed. Work in a separate worktree. Start in the clone of the fork. The expected old heads are
04cfcb8 (module), 615e407 (ios-x64) and 8821811 (docs). If one has moved, stop and look first.
The patches are expected in `kasio-fixes/` on the `handoff` branch.

```sh
git fetch origin
git rev-parse --short origin/build/kasio-module origin/build/kasio-ios-x64 origin/docs/kasio-0.1.0
P=$(mktemp -d); git archive origin/handoff kasio-fixes | tar x -C "$P"; P="$P/kasio-fixes"
W=$(mktemp -d)/kasio; git worktree add --detach "$W" origin/build/kasio-module; cd "$W"

# 1. #155
git apply --index "$P"/module-kotlinx-io-api.patch "$P"/module-app-log.patch "$P"/module-byte-helpers.patch
git commit --amend --no-edit -S
MODULE=$(git rev-parse HEAD)

# 2. #156
git checkout --detach origin/build/kasio-ios-x64
git rebase --gpg-sign --onto "$MODULE" origin/build/kasio-module
X64=$(git rev-parse HEAD)

# 3. #153
git checkout --detach origin/docs/kasio-0.1.0
git rebase --gpg-sign --onto "$MODULE" origin/build/kasio-module
git apply --index "$P"/docs-readme-example.patch "$P"/docs-abi-dump.patch
git commit --amend --no-edit -S
DOCS=$(git rev-parse HEAD)

# 4. The trees must match the ones that were tested
git rev-parse "$MODULE^{tree}" "$X64^{tree}" "$DOCS^{tree}"
```

Expected trees, in that order:

```
31d5a971129a950482077b6458586e76ddb0531e
34f9ac2658eb1e1a7543db6412e2997968a2d977
e4b771f5f107ad5a37b39266b8104491d939eaba
```

If they match and all three heads are signed (`git log --show-signature -1 <sha>`), push:

```sh
git push origin \
  --force-with-lease=build/kasio-module:04cfcb8f7c05add46d94f1f309f3eb66ec8254e5 \
  --force-with-lease=build/kasio-ios-x64:615e407b744c9e39a979f9f1bc408914bcb43bce \
  --force-with-lease=docs/kasio-0.1.0:88218117c65f3e89f6be2314169ec6bde330c795 \
  "$MODULE":refs/heads/build/kasio-module "$X64":refs/heads/build/kasio-ios-x64 "$DOCS":refs/heads/docs/kasio-0.1.0
```

Then check that the Unit Test run is green on all three branches. No local Gradle or Xcode build is needed.

## PR text for #155

Edit the live body: add these to the list under commit 3. #156 and #153 need no text change.

- `kasio` has `api` for kotlinx-io, because `WatchNotConnectedException` is an `IOException`. Without it, common code in another project cannot catch this exception.
- The byte helpers in `BytesConverter.kt` and `Preconditions.kt` are `internal`. The app does not use them.
- `WatchConnectionManager` uses the app's `Log` again, not `KasioLog`.

## Rehearsal

The same steps, unsigned. On the docs tree 221 kasio tests, 290 app tests and `checkKotlinAbi` pass.
On the ios-x64 tree the 221 kasio tests and the `iosX64` compile pass. Not tested on a watch, a
phone or a Mac.
