# DocGuard – Copilot Instructions

DocGuard is a Java 17 Maven CLI (Picocli + JavaParser) that statically scans Spring REST controllers, generates a Markdown API section, and detects/fixes documentation drift (`check` / `sync`).

## Source of truth
- `requirements.md` (FR/NFR/AC ids), `architecture.md`, `design-review.md`, `impl-plan.md`. Cite requirement ids in changes and tests.
- Out of scope: running Spring apps, live API calls, OpenAPI generation. Analysis is static only.

## Pipeline and package map
discovery → parser (`JavaParserAdapter`) → resolver (`SpringEndpointResolver`) → `Endpoint` model → docs (`MarkdownGenerator`, `GeneratedSectionManager`, `DriftComparator`) → io (`MarkdownFileService`) → cli (`CheckCommand`, `SyncCommand`), orchestrated by `DocGuardService`.
Keep commands thin; shared logic belongs in `DocGuardService` (DRY).

## Rules
- Output must be deterministic (stable endpoint ordering, normalized whitespace).
- `check` never writes files; it exits non-zero on drift. `sync` only replaces text between generated-section markers and preserves manual content.
- Writes are atomic. Fail fast with clear messages for missing files, invalid Java, malformed markers, and empty sources (`No endpoints discovered.`).
- Never print secrets, stack traces, or absolute system details beyond the offending path.
- Validate all CLI input in `ConfigValidator`.
- Use self-explanatory names; avoid comments unless needed.

## Build and test
- `mvn test` and `mvn package` must pass (CI: `.github/workflows/ci.yml`).
- New behavior needs JUnit 5 tests covering the happy path and Not Found / missing-field / malformed-input edge cases.
- Do not add dependencies without checking for known vulnerabilities.

## SDLC artifacts
Keep `README.md`, `CHANGELOG.md`, and `pull-request.md` in sync with behavior changes. PRs need: Summary, Changes Made, Test Evidence, Known Limitations, Reviewer Checklist.
