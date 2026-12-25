---
description: Run verification suite and content-quality check (Step 7)
---
1. Run `mvn test` then `mvn package`; report counts and failures.
2. Run `java -jar target/docguard-0.1.0-SNAPSHOT.jar check` and `sync` against a temp sample controller and docs file; confirm exit codes (0 in sync, non-zero on drift), that `check` leaves the file unchanged, and that manual content survives `sync`.
3. Verify the generated Markdown: deterministic ordering, all endpoints with method, path, parameters, request body, response type; empty source prints `No endpoints discovered.`
4. Check each acceptance criterion (AC-01..AC-11) in `requirements.md`.
5. Update `verification-report.md` with results.
