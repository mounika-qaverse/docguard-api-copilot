---
name: docguard-usage
description: Run DocGuard check/sync against a Spring project's API docs. Use when asked to detect or fix API documentation drift.
---
1. Build: `mvn package`.
2. Ensure the docs file contains the generated-section markers (see `GeneratedSectionManager`).
3. Detect drift (read-only): `java -jar target/docguard-0.1.0-SNAPSHOT.jar check --source <src/main/java> --docs <docs/api.md>`. Exit 0 = in sync, non-zero = drift or error.
4. Fix drift: same command with `sync`; review the diff, manual content outside markers must be unchanged.
5. Re-run `check` to confirm exit 0.
