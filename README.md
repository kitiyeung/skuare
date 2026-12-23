# Fork checks

Our own CI for kitiyeung/skuare. It runs on GitHub Actions and is separate from the workflows that upstream uses.
This branch holds only tooling. Never open a pull request from it, and never merge it.

From any checkout of the fork, after the branch is pushed:

    git fetch -q origin ci/fork-checks && git show origin/ci/fork-checks:check.sh | bash -s -- <branch> [ios] [ios-intel]

- No target: `check allTests` on Linux, the same commands as upstream's Unit Test.
- `ios`: also iOS simulator tests and an unsigned app build on an Apple silicon Mac.
- `ios-intel`: also `:kasio:iosX64Test` on an Intel Mac (only for branches that have that target).

Linux and iOS are separate runs. The Linux run is the result that counts; a Mac can take a long time to start.
Rerun a Mac job that fails or is dropped.

The branch is first merged into upstream main, as upstream's pull request CI does.
