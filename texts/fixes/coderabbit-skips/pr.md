chore: skip CodeRabbit review for translations and general docs

Closes #ISSUE

## What changed

CodeRabbit no longer reviews translated text and general docs. I added exclusions to `reviews.path_filters` in `.coderabbit.yaml`.

- A pull request that changes only excluded files gets no CodeRabbit review.
- In other pull requests, CodeRabbit ignores the excluded files and reviews the rest.
- The English strings, app code, database code, workflow and release files, `CLAUDE.md` and `research/` stay in review.

Limit: `./gradlew check` checks translation keys and placeholders. It does not check the meaning of a translation. After this change, CodeRabbit does not check it either.

## How it was tested

- [x] `./gradlew check` and `./gradlew allTests` pass

The file is valid against the CodeRabbit JSON schema (v2). A local pattern match on `main` at 0499c82 newly excludes only the intended files. The effect on CodeRabbit itself is not tested.

## Checklist

- [x] Commit subjects follow Conventional Commits and read as user-facing notes
