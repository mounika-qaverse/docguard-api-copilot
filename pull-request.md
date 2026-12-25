# DocGuard: follow-up fixes and agentic SDLC evidence

## Summary

This follow-up improves the accuracy and presentation of generated Spring API documentation and hardens diagnostics for unresolved annotations. It also adds the Copilot customization files, a demo, and updated review and verification evidence for the capstone.

## Changes Made

- `src/main/java/com/docguard/cli/DocGuardCli.java`: report executable CLI errors without stack traces (EH-8).
- `src/main/java/com/docguard/resolver/SpringEndpointResolver.java`: resolve parameter aliases and types and reject unresolved annotation expressions (FR-6, EH-4).
- `src/main/java/com/docguard/docs/MarkdownGenerator.java`: put the generated heading on its own line after the marker (FR-7).
- `src/test/java/com/docguard/cli/DocGuardCliTest.java`: cover CLI diagnostics and check/sync behavior.
- `src/test/java/com/docguard/resolver/SpringEndpointResolverTest.java`: cover aliases, types, and unresolved expressions.
- `src/test/java/com/docguard/docs/MarkdownGeneratorTest.java`: cover heading placement.
- `.github/copilot-instructions.md`: repository-wide Copilot guidance.
- `.github/instructions/java-main.instructions.md` and `.github/instructions/java-tests.instructions.md`: Java source and test conventions.
- `.github/agents/docguard-reviewer.agent.md`: DocGuard review agent.
- `.github/prompts/code-review.prompt.md`, `.github/prompts/create-pr.prompt.md`, and `.github/prompts/verify.prompt.md`: reusable SDLC prompts.
- `.github/skills/docguard-usage/SKILL.md`: check/sync usage skill.
- `.github/hooks/hooks.json`: session-end test hook.
- `.gitignore`: ignore build output and IDE files.
- `demo/src/UserController.java`, `demo/docs/api.md`, and `demo/docs/api.md.template`: sample controller and documentation.
- `requirements.md`: record follow-up clarifications confirmed by the user.
- `README.md`: document parameter types and formatting migration.
- `CHANGELOG.md`: record the initial release and follow-up fixes.
- `code-review.md`: record follow-up findings and dependency assessment.
- `verification-report.md`: record test, build, and document-quality evidence.
- `pull-request.md`: provide this follow-up PR description.

## Test Evidence

On 2026-12-25, using Java 21 with the compiler targeting Java 17:

```text
mvn test:    Tests run: 45, Failures: 0, Errors: 0, Skipped: 0; BUILD SUCCESS
mvn package: Tests run: 45, Failures: 0, Errors: 0, Skipped: 0; BUILD SUCCESS
```

The executable JAR help succeeded. A demo round trip verified drift detection without writes, heading and endpoint content, manual-content preservation, synchronized checking, and idempotent sync. OSV returned no advisories for the 10 resolved project dependencies. See `verification-report.md`.

## Known Limitations

- Static Java analysis only; application startup, live APIs, and OpenAPI generation are out of scope.
- Composed or inherited mappings and arbitrary expression resolution are not supported.
- Previously generated sections may need a one-time `sync` to include parameter types and correct heading placement. Formatting-only differences do not trigger drift.
- Java 17 runtime execution was not reverified in the latest run. The dependency assessment excludes build plugins and later advisories.

## Reviewer Checklist

- [ ] Review requirements and clarified behavior.
- [ ] Review source changes, diagnostics, and manual-content preservation.
- [ ] Review test and generated-document evidence.
- [ ] Confirm CI passes and assess dependency safety.
- [ ] Review Copilot customization files and hook behavior.
- [ ] Confirm known limitations and migration guidance.
- [ ] Approve the follow-up before merging.
