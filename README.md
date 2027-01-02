# x86sim trial (fork tooling only, never a PR)

Builds Skuare's iPhone app on a GitHub Mac, then runs it in Apple's iOS simulator on Linux with
[x86sim](https://github.com/x86sim/x86sim), next to a pretend Casio watch. A push to this branch starts a run.

- `pretend_watch.py`: the watch. Every byte comes from a capture already in kasio's tests and `DemoWatch`.
- `trial.sh`: installs x86sim (pinned by SHA-256), starts a device, walks through the app.
- `show.py`: reads the screenshots back out of a job log.

Apple's licence allows its simulator and SDKs only on Apple computers. Running it on Linux is outside those terms.
Nothing from Apple is uploaded or cached: each run downloads the simulator from Apple and throws it away.
