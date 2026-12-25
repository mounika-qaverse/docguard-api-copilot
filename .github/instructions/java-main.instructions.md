---
applyTo: "src/main/java/**/*.java"
---
- Java 17; keep model types like `Endpoint` and `Parameter` immutable.
- Parse only via `JavaParserAdapter`; resolve Spring mappings only in `SpringEndpointResolver`. Supported: `@GetMapping`, `@PostMapping`, `@PutMapping`, `@PatchMapping`, `@DeleteMapping`, `@RequestMapping` (`value`/`path`, class-level prefix).
- Sort endpoints deterministically before generating Markdown.
- Only `GeneratedSectionManager` handles markers; only `MarkdownFileService` touches the filesystem, writing atomically.
- Throw specific, descriptive exceptions; CLI classes translate them to messages and exit codes in one place.
