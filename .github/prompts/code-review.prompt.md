---
description: Structured self-review of DocGuard changes before PR (Step 6)
---
Review the current changes against `requirements.md`. For each area give PASS/FAIL, evidence (file:line) and fixes:

1. Correctness – behaves per FR/NFR; `check` read-only, `sync` preserves manual content.
2. Security – no secrets/stack traces in output; CLI input validated; path handling safe.
3. Error handling – missing files, invalid Java, malformed markers, empty sources.
4. Test coverage – happy path and Not Found / missing-field edge cases.
5. Code clarity – self-explanatory names.
6. DRY – duplicated logic that belongs in `DocGuardService` or a shared helper.
7. Dependency safety – flag vulnerable versions in `pom.xml`.

Record findings in `code-review.md`.
