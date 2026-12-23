CodeRabbit reviews pull requests that change only translations or general docs

CodeRabbit reviews pull requests that change only translated text or general docs. These reviews give little value.

`.coderabbit.yaml` already excludes generated files and store text. It does not exclude:
- Translated strings and city names (`values-*/` in `commonMain` and `androidMain`).
- General docs: `README.md`, `CONTRIBUTING.md`, `TRANSLATING.md`, `PRIVACY.md`, `THIRD_PARTY_NOTICES.md` and the pull request template.

Proposed change: add these files to `reviews.path_filters`.

These stay in review: the English strings, app code, database code, workflow and release files, `CLAUDE.md` and `research/`.
