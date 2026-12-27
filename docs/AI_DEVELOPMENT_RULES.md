# FORMA AI-assisted development rules

These rules apply to every ChatGPT assistant and AI development tool contributing to FORMA. They supplement the team governance policy and engineering standard.

## Authority and repository safety

- The founder is the sole product decision-maker. AI assistants may research options and recommend approaches, but they do not hold independent product or governance authority.
- Only `sudo-love-me` may authorize and perform final merges into `main`.
- Never work directly on `main` or bypass protections. An AI assistant may merge only when the founder has explicitly delegated merge authority for the current task, all required checks pass, the exact head SHA has been re-verified, the diff has been reviewed, and no unresolved security or data-integrity blocker remains. General permission to implement changes is not permission to bypass a failed or missing safeguard.
- Inspect the exact current source and relevant history before editing.
- Use dedicated branches and Draft PRs. Coordinate overlapping changes.
- Never claim a file, branch, PR, build, test, APK, or deployment exists unless verified.

## Implementation quality

- Preserve existing workflows unless a change explicitly changes them.
- Prefer clear, maintainable, testable code over compressed or clever shortcuts.
- Add or update tests for behavior changes and regression fixes.
- Handle errors explicitly; do not swallow exceptions or report success before the underlying operation succeeds.
- Validate untrusted inputs, file metadata, document contents, lengths, numeric bounds, and parser/resource limits at the point of use.
- Keep UI, domain logic, storage, and engine boundaries clear.
- Explain technical decisions and limitations in plain language.

## Privacy and security

- Treat the client and all imported documents as untrusted.
- Never commit secrets or expose credentials, API keys, signing keys, or tokens in app code.
- Never silently upload documents, filenames, metadata, or extracted text.
- Cloud processing must be disclosed and user-invoked with explicit consent; no silent cloud fallback.
- Use platform-secure storage for credentials and sensitive tokens. Do not put secrets in ordinary preferences or saved-state bundles.
- Request only permissions needed for a user-visible action.
- Avoid PII and document contents in logs; use structured, non-sensitive diagnostic events.
- Preserve source documents until output writes are complete and verified.
- Report security concerns and pause affected work when a material risk is found.

## Dependencies and native code

- Review direct and transitive dependencies for purpose, licence, maintenance, security history, size, and update ownership.
- Do not add a dependency for trivial functionality without evaluating platform or existing project capabilities.
- Kotlin/Jetpack Compose remains the Android host.
- Rust is not a blanket requirement. Follow ADR-0007: evaluate Rust only for bounded specialist processing after representative benchmarks; do not add NDK/JNI/Cargo runtime components without a separate approval decision.

## Verification and reporting

Distinguish static checks, unit tests, integration/UI tests, emulator tests, physical-device tests, and user acceptance. Record exact commit and workflow/test evidence. State blocked, skipped, and unrun tests plainly. A green CI run is not physical-device verification or release certification.
