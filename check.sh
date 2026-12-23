#!/usr/bin/env bash
# Run our CI on a branch of the fork. From any checkout of the fork:
#   git fetch -q origin ci/fork-checks && git show origin/ci/fork-checks:check.sh | bash -s -- <branch> [ios] [ios-intel]
set -euo pipefail
ref=${1:?usage: check.sh <branch or full SHA> [ios] [ios-intel]}
shift
sha=$(git ls-remote origin "refs/heads/$ref" | cut -f1)
if [ -z "$sha" ]; then
	[[ $ref =~ ^[0-9a-f]{40}$ ]] || { echo "No branch $ref on the fork" >&2; exit 1; }
	sha=$ref
fi

# The same commands as upstream's Unit Test workflow, always.
lines="$ref|$sha|ubuntu-latest|check allTests|-"
ios=""
for target in "$@"; do
	case $target in
		ios) ios+="$ref|$sha|macos-26|allTests|app"$'\n' ;;
		ios-intel) ios+="$ref|$sha|macos-15-intel|:kasio:iosX64Test|-"$'\n' ;;
		*) echo "Unknown target $target" >&2; exit 1 ;;
	esac
done

tmp=$(mktemp -d)
trap 'git worktree remove --force "$tmp/w" 2>/dev/null || true; rm -rf "$tmp"' EXIT
for _ in 1 2 3 4 5; do
	git fetch -q origin ci/fork-checks
	git worktree add -q --detach "$tmp/w" FETCH_HEAD
	header="# ref|commit|runner|gradle tasks|app, requested $(date -u +%FT%TZ)-$RANDOM"
	printf '%s\n%s\n' "$header" "$lines" >"$tmp/w/request.txt"
	if [ -n "$ios" ]; then
		printf '%s\n%s' "$header" "$ios" >"$tmp/w/ios-request.txt"
	fi
	git -C "$tmp/w" add -A
	git -C "$tmp/w" commit -q -m "$ref ${*:-}"
	if git -C "$tmp/w" push -q origin HEAD:ci/fork-checks; then
		run=$(git -C "$tmp/w" rev-parse HEAD)
		echo "Requested. Result:"
		echo "  gh api 'repos/kitiyeung/skuare/actions/runs?head_sha=$run' --jq '.workflow_runs[] | .status+\" \"+(.conclusion//\"\")+\" \"+.html_url'"
		exit 0
	fi
	git worktree remove --force "$tmp/w"
done
echo "Could not push the request" >&2
exit 1
