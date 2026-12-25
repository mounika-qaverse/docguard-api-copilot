---
applyTo: "src/test/java/**/*.java"
---
- JUnit 5; mirror the main package of the class under test; use `@TempDir` for files.
- Cover happy path plus: missing source/docs file, invalid Java, malformed or duplicate markers, empty source tree, missing path/value attributes, class-level `@RequestMapping` prefix, duplicate endpoints.
- Assert `check` leaves files unmodified and returns non-zero on drift; assert `sync` preserves manual content outside markers and is idempotent.
- One behavior per test; descriptive names.
