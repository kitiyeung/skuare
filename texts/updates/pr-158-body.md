Closes #157

Make the Unit Test workflow faster. The workflow keeps the same checks and the same tests.

Changes:
- Run `./gradlew check allTests` as one Gradle command.
- Cache `~/.konan` with `actions/cache`. The key uses `gradle/libs.versions.toml`.
- Cancel an old run when a new commit arrives on the same branch or pull request. Runs on `main` and runs that the release workflow starts are not cancelled.
- Set `org.gradle.parallel=true` and `org.gradle.caching=true` in `gradle.properties`.

Measured on a fork with `main` at 0499c82 (GitHub-hosted `ubuntu-latest`, median job time of 3 runs each). With this change, `~/.konan` came from the cache.

| Gradle home cache | Without this change | With this change |
| --- | --- | --- |
| Empty | 6 min 42 s | 4 min 28 s |
| Warm | 3 min 37 s | 3 min 22 s |

The time of one run can vary by more than 1 minute. The change saves much time when the Gradle cache is empty, for example on a fork. With a warm cache, the difference is small.

Not changed: the configuration cache. It needs a separate test.
