# Changelog

## [0.1.0] - Unreleased

### Added
- `check` command: read-only drift detection with non-zero exit code on drift.
- `sync` command: regenerates the marked API section, preserving manual content.
- Static Spring MVC endpoint extraction (JavaParser) for `@Get/Post/Put/Patch/DeleteMapping` and `@RequestMapping`.
- Deterministic Markdown generation and atomic file writes.
- Fail-fast diagnostics for missing files, invalid Java, malformed markers, and empty sources.
- GitHub Actions CI and Copilot customization (instructions, prompts, agent, skill, hooks).

### Fixed
- Put generated Markdown headings on a separate line after the start marker (FR-7, FR-10).
- Class-level `@RequestMapping` prefix handling.
- Duplicate-endpoint ambiguity handling.
- Include Spring parameter aliases and declared types in generated documentation (FR-6).
- Reject unresolved mapping values without writing documentation and report CLI errors without stack traces (EH-4, EH-8).
- Existing generated sections with parameter names alone require a one-time `sync` to include types.
