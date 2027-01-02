"""Add an SSH signature to Kit's unsigned commits on one fork branch.

request.txt holds "<branch> <tip sha>". Only the signature and the parent ids
change. Tree, author, committer, dates and message stay byte for byte.
"""

import os
import re
import subprocess
import sys
import tempfile
import time

KIT = b"<32428568+kitiyeung@users.noreply.github.com>"
UPSTREAM = "https://github.com/DinoLeung/skuare"


def git(*args, data=None):
    return subprocess.run(("git",) + args, input=data, check=True, stdout=subprocess.PIPE).stdout


def stop(message):
    sys.exit("::error::" + message)


def split(raw):
    head, sep, body = raw.partition(b"\n\n")
    return head.split(b"\n"), sep + body


def sign(raw, key, folder):
    """Return the commit object with a gpgsig header added."""
    payload = os.path.join(folder, "commit")
    with open(payload, "wb") as f:
        f.write(raw)
    if os.path.exists(payload + ".sig"):
        os.remove(payload + ".sig")
    subprocess.run(["ssh-keygen", "-Y", "sign", "-n", "git", "-f", key, payload], check=True)
    with open(payload + ".sig", "rb") as f:
        signature = f.read().rstrip(b"\n")
    lines, rest = split(raw)
    after = next(i for i, line in enumerate(lines) if line.startswith(b"committer ")) + 1
    lines.insert(after, b"gpgsig " + signature.replace(b"\n", b"\n "))
    return b"\n".join(lines) + rest


def rewrite(commits, key, folder):
    """Sign the commits, oldest first. Return {old sha: new sha}."""
    new = {}
    for sha in commits:
        lines, rest = split(git("cat-file", "commit", sha))
        parents = [line[7:].decode() for line in lines if line.startswith(b"parent ")]
        signed = any(line.startswith(b"gpgsig") for line in lines)
        moved = any(p in new for p in parents)
        if signed and not moved:
            continue
        committer = next(line for line in lines if line.startswith(b"committer "))
        if signed or KIT not in committer:
            stop(f"{sha[:7]} is not an unsigned commit by Kit. Nothing was changed.")
        lines = [
            b"parent " + new.get(line[7:].decode(), line[7:].decode()).encode()
            if line.startswith(b"parent ") else line
            for line in lines
        ]
        raw = sign(b"\n".join(lines) + rest, key, folder)
        new[sha] = git("hash-object", "-t", "commit", "-w", "--stdin", data=raw).decode().strip()
    return new


def main():
    with open(sys.argv[1]) as f:
        request = [line.split() for line in f if line.strip() and not line.startswith("#")]
    if len(request) != 1 or len(request[0]) != 2:
        stop("request.txt needs one line: <branch> <sha>")
    branch, tip = request[0]
    if not re.fullmatch(r"[A-Za-z0-9._/-]+", branch) or not re.fullmatch(r"[0-9a-f]{40}", tip):
        stop("Bad branch name or sha")
    if branch == "main" or branch.startswith("ci/"):
        stop(f"{branch} is never signed")

    git("fetch", "--quiet", "origin", "refs/heads/" + branch)
    if git("rev-parse", "FETCH_HEAD").decode().strip() != tip:
        stop(f"{branch} moved since the request. Ask again.")
    git("fetch", "--quiet", UPSTREAM, "refs/heads/main")
    commits = git("rev-list", "--reverse", "--topo-order", tip, "^FETCH_HEAD", "^origin/main").decode().split()
    if not commits:
        stop("No commits of our own on this branch")

    secret = os.environ.get("SIGNING_KEY", "").replace("\r", "").strip()
    with tempfile.TemporaryDirectory() as folder:
        key = os.path.join(folder, "key")
        if secret:
            with open(key, "w", opener=lambda p, flags: os.open(p, flags, 0o600)) as f:
                f.write(secret + "\n")
        elif branch.startswith("tmp/"):
            print("::warning::No CLOUD_SIGNING_KEY secret. Dry run with a throwaway key.")
            subprocess.run(["ssh-keygen", "-q", "-t", "ed25519", "-N", "", "-f", key], check=True)
        else:
            stop("The CLOUD_SIGNING_KEY secret is not set")
        new = rewrite(commits, key, folder)

    if not new:
        print("Everything is signed already")
        return
    head = new.get(tip, tip)
    git("push", "--quiet", f"--force-with-lease=refs/heads/{branch}:{tip}", "origin", f"{head}:refs/heads/{branch}")
    print(f"Signed {len(new)} commit(s). {branch}: {tip[:7]} -> {head[:7]}")

    repo = os.environ.get("GITHUB_REPOSITORY")
    if repo and secret:
        for sha in new.values():
            for _ in range(5):
                state = subprocess.run(
                    ["gh", "api", f"repos/{repo}/commits/{sha}", "--jq", ".commit.verification.reason"],
                    check=True, stdout=subprocess.PIPE, text=True,
                ).stdout.strip()
                if state == "valid":
                    break
                time.sleep(3)
            print(f"{sha[:7]}: GitHub says {state}")
            if state != "valid":
                stop("Signed, but GitHub does not show it as Verified. Is the public key added as a Signing Key?")


if __name__ == "__main__":
    main()
