---
description: Generate the PR description and changelog entry (Step 8)
---
Using `git log`, `git diff main...HEAD`, and `verification-report.md`, update `pull-request.md` and `CHANGELOG.md`.
Required PR sections: Summary (2-3 sentences), Changes Made (every file added/modified with reason), Test Evidence (real `mvn test` output), Known Limitations (Not Found / out of scope), Reviewer Checklist (tick-list). Do not invent results; run the tests first.
