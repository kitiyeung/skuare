#!/usr/bin/env bash
# Sign your commits on a fork branch. From any checkout of the fork:
#   git fetch -q origin ci/sign-commits && git show origin/ci/sign-commits:sign.sh | bash -s -- <branch>
# When the run is green: git fetch origin <branch> && git reset --hard origin/<branch>
set -euo pipefail
branch=${1:?usage: sign.sh <branch>}
sha=$(git ls-remote origin "refs/heads/$branch" | cut -f1)
[ -n "$sha" ] || { echo "No branch $branch on the fork" >&2; exit 1; }

tmp=$(mktemp -d)
trap 'git worktree remove --force "$tmp/w" 2>/dev/null || true; rm -rf "$tmp"' EXIT
git fetch -q origin ci/sign-commits
git worktree add -q --detach "$tmp/w" FETCH_HEAD
printf '# requested %s-%s\n%s %s\n' "$(date -u +%FT%TZ)" "$RANDOM" "$branch" "$sha" >"$tmp/w/request.txt"
git -C "$tmp/w" add request.txt
git -C "$tmp/w" commit -q -m "$branch"
git -C "$tmp/w" push -q origin HEAD:ci/sign-commits
run=$(git -C "$tmp/w" rev-parse HEAD)
echo "Requested. Result:"
echo "  gh api 'repos/kitiyeung/skuare/actions/runs?head_sha=$run' --jq '.workflow_runs[] | .status+\" \"+(.conclusion//\"\")+\" \"+.html_url'"
