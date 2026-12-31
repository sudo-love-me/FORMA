# FORMA security and privacy baseline

**Status:** Initial working baseline; this is not a completed threat model or security certification.

## Product security posture

FORMA is intended to be privacy-focused and offline-first. Local document operations should not require an account or network connection unless the feature inherently requires it. No production cloud document-processing path is approved by this baseline.

## Data and trust boundaries

Treat as untrusted:
- User-selected files and their contents, filenames, extensions, MIME metadata, and embedded objects.
- SAF provider metadata, returned URIs, and provider errors.
- Clipboard content, imported archives, external links, and any future network responses.
- AI model files, prompts, extracted text, and tool outputs.

The Android app is a client boundary, not a trusted authority. Any future server-side feature must independently authenticate and authorize requests and validate all inputs.

## Required controls

- Request only user-authorized SAF access; do not assume a URI remains accessible after restart.
- Verify content and supported format before invoking complex parsers; do not trust file extension alone.
- Bound file sizes, dimensions, page counts, recursion, decompression, allocations, and processing time where applicable.
- Preserve source files until a replacement/export has been fully written and verified.
- Keep temporary document data in app-private storage and define cleanup/recovery behavior.
- Do not place credentials or sensitive tokens in ordinary preferences, logs, source control, or saved-state bundles. Use Android Keystore-backed platform mechanisms for secrets and sensitive token material where applicable.
- Use least-privilege component export and Android permissions.
- Do not silently transmit documents, filenames, metadata, or extracted text. Any cloud feature requires clear disclosure, explicit user action, and consent for the specific transfer.
- Do not silently fall back from local processing to cloud processing.
- Logs must avoid document content, filenames, tokens, and unnecessary personal data.
- Review direct and transitive dependencies, licences, known vulnerabilities, update cadence, and distribution obligations.
- Add regression tests for security-relevant defects and record residual risks.

## Threat-model work required

Before production release or any network/account/sync/AI integration, document:
1. Assets and data classification.
2. Actors, trust boundaries, entry points, and abuse cases.
3. Data-flow diagrams for local storage, temporary files, exports, and any network boundary.
4. Threats to confidentiality, integrity, availability, and user control.
5. Mitigations, residual risks, owners, and verification evidence.
6. Incident response and dependency update responsibilities.

## Scope limitations

This document does not claim a completed penetration test, formal threat model, encryption-at-rest audit, compliance certification, or production security approval. Feature-specific reviews remain mandatory.


## Current Sheets security controls — merged in PR #69

- XLSX package parsing uses bounded compressed/expanded sizes, entry counts, per-part sizes, shared-string counts, relationship counts, workbook-wide cell/dimension budgets and style limits.
- ZIP directory entries with payloads, duplicate package entries, duplicate relationship identifiers and duplicate cell references are rejected.
- Formula parsing/evaluation is bounded by parse depth, reference depth, operation budget and range size; formulas are not evaluated as generated code.
- Workbook recovery data is encrypted with Android Keystore AES-GCM and requires a hardware-backed key; no plaintext fallback is permitted.
- Export recovery is cleared only after bounded read-back SHA-256 verification. A previous unsaved draft cannot be silently overwritten by another workbook.

These controls are present on `main` through PR #69; its exact-head run #1148 passed, including Android instrumentation tests. Physical-device acceptance and a broader dependency/SBOM review remain separate work.


## PDF password handling — merged in PRs #75–#77

- Supported password-protected PDFs are unlocked locally for signing; incorrect passwords do not silently discard the selected file.
- Password entry is masked by default and has an accessible reveal/hide control.
- A revealed password is automatically remasked when the app receives the lifecycle `ON_STOP` event.
- Password values are not stored in signing drafts or diagnostic logs; they remain transient in-memory values required by the active PDF operation.
- Exported signed PDFs retain the supported encryption and permission state; real-device verification remains pending.


## Optional default output folder

- The default output folder is selected explicitly through Android SAF and is limited to that tree URI; no unrestricted storage permission is added.
- FORMA requires and verifies the persisted read/write grant returned by Android before passing the folder as an initial location to supported create-document dialogs.
- The tree URI is encrypted with the existing purpose-bound Android Keystore AES-GCM metadata key. It is not stored as a plaintext path and is not logged.
- The user still confirms each filename and destination. Existing source documents are not moved, and edits to an existing document continue to use that document's selected URI.
- Missing/revoked grants are not used as initial locations; the normal Android save picker remains available. Shared SAF grants are retained while either the read-only browser or default-output setting still references them. Write access is downgraded to read-only when non-output features still reference the tree. Backup Restore reconciles its temporary destination grant after completion/cancellation, preserving write access only when the destination remains the configured default output folder.
- See [DEFAULT_OUTPUT_DIRECTORY.md](DEFAULT_OUTPUT_DIRECTORY.md). Provider-specific behaviour and permission revocation require physical-device validation.
