# FORMA Source 4 of 5 — Security, Privacy, Data Protection and Threat Model

**Document ID:** FORMA-SOURCE-04  
**Version:** 1.0 — Consolidated working baseline  
**Prepared:** 29 December 2026  
**Status:** Mandatory baseline; not a completed threat model, penetration test or security certification

## 1. Security and privacy objectives

FORMA is intended to be privacy-focused, local-first and offline-first. Core local workflows should not require an account or network. User content remains under user control. No production cloud document-processing path is approved.

The client is untrusted. Security must not depend on the Android frontend enforcing policy alone. Any future backend must independently authenticate and authorize every request, validate all inputs, enforce resource limits, protect secrets and maintain auditability.

## 2. Assets and data classification

| Asset | Examples | Minimum handling |
|---|---|---|
| User document content | Office files, PDFs, images, extracted text | Treat as private/untrusted; local processing by default; no transfer without explicit disclosure/consent |
| Document references/metadata | SAF URI, filename, MIME, recent list | Minimize; validate; protect where sensitive; do not log |
| Credentials and tokens | Authentication secrets, access tokens, API credentials | Never embed in client/source; platform-secure storage only |
| Cryptographic material | Keystore keys, signing keys | Non-exportable/platform-managed where possible; signing keys outside source control |
| Draft/recovery data | Editor state, workbook recovery, signing drafts | App-private; encrypt sensitive content; define lifecycle and cleanup |
| Diagnostics | Errors, security events, metrics | Structured, non-PII; exclude document content, filenames, tokens and secrets |
| Future service data | Sync metadata, account identifiers, AI prompts/results | Not approved until threat model, data lifecycle and consent are defined |

## 3. Trust boundaries and untrusted inputs

Treat all of the following as untrusted:
- User-selected files, contents, filenames, extensions, MIME metadata, embedded objects and archives.
- SAF provider metadata, returned URIs, permission grants and provider errors.
- Clipboard content, external links, imported packages and document relationships.
- Future network responses, remote service data and server-side payloads.
- AI model files, prompts, extracted text, generated output and tool results.
- Dependencies, build plugins, CI actions/artifacts, PR code and contributor branches.

Trust boundaries include: Android app ↔ OS/SAF provider; app ↔ app-private storage/Keystore; document router ↔ specialist parser/engine; app ↔ clipboard/share targets; and any future app ↔ network/backend boundary. Each new boundary requires explicit data-flow and abuse-case review.

## 4. Required controls

### 4.1 Identity, secrets and client integrity
- Never place API keys, database credentials, webhook secrets, signing keys, private environment values or long-lived privileged tokens in mobile code or packaged resources.
- Do not treat the client as trusted authority. Enforce authorization and validation server-side for any future backend.
- Use Android Keystore-backed mechanisms for sensitive local key material/tokens. Prefer non-exportable keys and authenticated encryption where applicable.
- Do not store sensitive secrets in ordinary SharedPreferences, files, logs, saved-state bundles or clipboard.
- No mock authentication, hardcoded credentials or client-only authorization for protected operations.

### 4.2 Files, parsing and resource exhaustion
- Request only user-selected SAF access; do not assume persisted permission remains valid.
- Validate URI scheme, authority, path, metadata lengths and control characters.
- Verify content/type before invoking complex parsers; file extension is not authoritative.
- Enforce bounded file size, page count, dimensions, pixel allocations, ZIP entries, decompressed size, recursion, formula depth, operation count, memory and processing time.
- Parse off the UI thread where appropriate; fail closed on malformed, oversized or unsupported input.
- Reject duplicate or ambiguous package entries/relationships where relevant.
- Keep source intact until output is complete and verified.
- Use temporary app-private output and safe/atomic writes where supported; clean up on success/failure/cancel.
- Treat provider write completion and read-back verification as part of the save contract.

### 4.3 Privacy and network boundaries
- Never silently upload documents, filenames, metadata or extracted text.
- Cloud AI, OCR, translation, sync, analytics, conversion or sharing must explain what data leaves device, why, destination and retention; require explicit user action and consent for the specific transfer.
- No silent fallback from local processing to cloud processing.
- Core editing, file management, save/export and recovery must remain useful without AI, model download, account or network.
- Minimize data collection; define retention, deletion and user controls before introducing new collection.
- Use secure transport and validate service identity for any future network service.

### 4.4 Android platform and permissions
- Apply least privilege to runtime permissions, exported activities/components, intents, providers and integrations.
- Prefer SAF user-mediated access over broad storage access.
- Handle revoked permissions, missing providers, process death and lifecycle transitions.
- Do not leak sensitive data through intents, saved state, notifications, crash reports or backups.
- Avoid exposing internal paths, stack traces, tokens or sensitive parser details in user-facing errors.

### 4.5 Logging and observability
- Use structured diagnostic events with stable event identifiers and non-sensitive fields.
- Exclude document content, filenames, full URIs, passwords, tokens, keys, personal data and raw parser payloads.
- Do not log secrets even at debug level.
- Provide useful generic user errors and privacy-safe diagnostic identifiers.

### 4.6 Dependencies and build supply chain
- Review direct/transitive dependencies and build plugins for purpose, licence, maintenance, security history, source, size and update ownership.
- Pin versions; use Gradle dependency locking and checksum verification.
- Pin third-party GitHub Actions by immutable commit SHA.
- Use least-privilege workflow permissions; validation is read-only by default.
- Do not expose production secrets to fork/untrusted PRs.
- Scan dependency graphs and record coverage gaps. Current known limitation: OSV coverage has historically scanned `app/gradle.lockfile`; GitHub Dependency Review prerequisite has been skipped, and complete plugin/buildscript/SBOM coverage remains outstanding.

## 5. Current implemented security controls — scope-limited claims

Repository records identify these controls as implemented in selected workflows:
- PDF file-size/page/render bounds and bitmap lifecycle hardening.
- CSV strict UTF-8 decoding, bounded parsing and spreadsheet formula-injection mitigation.
- Encrypted asynchronous editor draft recovery.
- Sheets XLSX package bounds for compressed/expanded sizes, entries, parts, strings, relationships, cells/dimensions and styles; bounded formula parsing/evaluation; rejection of duplicate/ambiguous package elements.
- Sheets recovery encrypted with Android Keystore AES-GCM; hardware-backed key requirement and no plaintext fallback; export recovery cleared only after bounded read-back SHA-256 verification.
- Recent-document URI scheme/authority/path/control-character validation and display-name sanitization.
- Supported password-protected PDF signing with transient password handling, masked-by-default input, accessible reveal/hide, automatic remasking on app `ON_STOP`, no password in drafts/logs and encryption-preserving output.
- Bundled signature font licence notices in source and packaged assets.

These statements describe selected code paths and repository evidence; they are not a complete security audit. Physical-device behavior and broader threat coverage remain unverified.

## 6. Threat-model register — baseline scenarios

| ID | Asset/boundary | Threat scenario | Required mitigations / evidence | Status |
|---|---|---|---|---|
| THR-001 | Imported document/parser | Malformed or malicious file exploits parser or exhausts memory/CPU | Content validation, resource limits, off-main-thread processing, hostile corpus, regression tests | Partially mitigated; corpus incomplete |
| THR-002 | SAF/provider boundary | Forged, malformed, revoked or hostile provider URI/metadata | URI validation, least privilege, permission recovery, provider tests | Validation implemented; physical/provider tests pending |
| THR-003 | Save/export | Provider failure, cancellation, low storage or process death corrupts source/output | Temporary output, source preservation, completion/read-back verification, recovery tests | Selected workflows; end-to-end coverage incomplete |
| THR-004 | Sensitive local state | Draft/token/password leaks through plaintext storage, backup, logs or saved state | Keystore-backed keys, encrypted app-private data, transient passwords, log review | Selected paths protected; full storage audit pending |
| THR-005 | Network boundary | Silent upload or local-to-cloud fallback exposes document content | No approved production cloud path; explicit disclosure/consent; network inspection | No production path approved; formal app-wide inspection pending |
| THR-006 | Dependency/build chain | Vulnerable or compromised dependency/plugin/action enters build | Locking, checksum verification, immutable action pins, OSV/SBOM/licence review | Partial; dependency graph coverage gap |
| THR-007 | CI/PR boundary | Untrusted PR or workflow obtains secrets/write permissions | Read-only least privilege, no production secrets in untrusted jobs, branch protections | Controls documented; ruleset check enforcement remains incomplete |
| THR-008 | Future AI model/runtime | Malicious/unlicensed model, prompt injection or remote transfer exposes data | Model provenance/licence review, sandbox/resource bounds, task allowlists, explicit disable/consent | Production runtime not integrated or approved |
| THR-009 | Future authentication/backend | Client bypasses authz, replay, token theft or insecure server endpoints | Server-side authn/authz, validation, secure transport, rate limiting, audit and threat model | Not applicable yet; no production backend/account approved |
| THR-010 | Release signing/distribution | Signing key compromise or unauthorized release | Protected key custody, provenance, artifact digests, owner-only release process | Production signing/release not established |

## 7. Threat-model process and release blockers

Before any feature adds authentication, network interfaces, cloud processing, sync, analytics, document sharing, model downloads or new parser/engine boundaries, record:
1. Assets and data classification.
2. Actors, trust boundaries, entry points and abuse cases.
3. Data-flow diagrams for storage, temporary files, exports and network.
4. Confidentiality, integrity, availability and user-control threats.
5. Mitigations, residual risks, owner and verification evidence.
6. Incident response, retention/deletion and dependency update responsibilities.

Do not ship a high-impact feature with unresolved critical/high data-loss, privacy or security risks unless a documented founder risk decision is permitted by policy; high-impact cryptography/authentication/key-custody/payment/destructive-migration work requires adequate independent assurance before production.

## 8. Known assurance limitations

This source does not claim:
- Completed formal threat model, penetration test, external audit or security certification.
- Complete encryption-at-rest audit of every data path.
- Complete resolved dependency/SBOM/licence coverage.
- Physical-device acceptance on Samsung Galaxy A33 or A07.
- Production authentication, backend, cloud document processing, AI runtime, signing infrastructure or release approval.

Update this source when data flows, dependencies, trust boundaries, storage, parsers or integrations change.
