# FORMA product quality standards

**Status:** Proposed quality baseline  
**Applies to:** All modules, shared services, and supported platforms

## Quality goals

FORMA must be trustworthy with user files, usable on ordinary devices, accessible, interoperable within declared limits, and maintainable as an open-source project.

## QL-01 — Data integrity and recovery (P0)

- Never report a save as successful before the underlying write completes.
- Preserve the original source until a replacement or export is safely committed.
- Use atomic or recoverable save strategies where the provider and format permit.
- Handle process death, low storage, permission revocation, provider disconnects, and interrupted writes.
- Provide clear recovery choices when a valid recovery checkpoint exists.
- Never silently discard unsaved user changes.

**Acceptance:** Automated fault-injection and manual interruption tests demonstrate that supported save workflows either preserve the last valid file or explain the failure without silently losing the only copy.

## QL-02 — Offline operation and user control (P0)

- Core local file browsing, viewing, editing, and saving must work without network access when the relevant module supports those operations.
- No account is required for local-only workflows.
- Network access, sync, sharing, and AI are optional and disclosed.
- Users can disable optional connected services.

**Acceptance:** A documented offline test suite passes for every feature advertised as offline-capable.

## QL-03 — Performance and resource use (P0)

- Avoid loading entire large documents or images into memory when streaming or paging is practical.
- Move expensive work off the main thread.
- Support cancellation and visible progress for long operations.
- Test cold start, open, scroll/render, save/export, memory, battery, and thermal behaviour on representative devices.
- Degrade gracefully when memory, storage, or compute capacity is insufficient.

**Acceptance:** Each module defines measurable budgets before beta; test reports include low-, mid-, and high-tier Android devices.

## QL-04 — Compatibility and document integrity (P0)

- Publish a declared support matrix for formats and operations.
- Distinguish viewing, editing, importing, and exporting support.
- Preserve unsupported features where possible and warn before lossy transformations.
- Test round trips and visual/layout regressions using versioned fixtures.

**Acceptance:** Every claimed supported format/operation has repeatable automated or documented manual evidence.

## QL-05 — Accessibility and adaptive UX (P1)

- Support screen readers, meaningful labels, logical focus order, scalable text, contrast, and non-colour status cues.
- Respect system font scale and relevant platform accessibility settings.
- Support touch targets and input modes appropriate to phone, tablet, keyboard, stylus, and pointer.
- Avoid essential workflows that depend only on gestures.

**Acceptance:** Accessibility checks are part of feature review and release verification; critical issues block release.

## QL-06 — Security and privacy (P0)

- Treat documents, metadata, imported assets, and provider responses as untrusted input.
- Request only necessary permissions.
- Keep temporary files in app-private storage and clean them up safely.
- Do not log document contents, credentials, or sensitive identifiers.
- Encrypt sensitive local data when a documented threat model requires it.
- Review dependencies, native libraries, parser attack surface, and update paths.
- Obtain explicit consent before sending document content to a remote service.

**Acceptance:** Threat-model review and dependency/licence/security inventory are updated for relevant releases.

## QL-07 — Maintainability and open-source health (P1)

- Keep modules behind documented interfaces.
- Prefer small, reviewable changes and automated tests.
- Pin dependency versions and record upgrade rationale.
- Keep build instructions reproducible.
- Document known limitations and supported configurations.
- Maintain contribution, security disclosure, and release processes.

**Acceptance:** A new contributor can follow the documented setup and run the supported verification tasks without undocumented manual changes.

## QL-08 — Local-AI-first safety, privacy, and graceful fallback (P0 for any AI feature)

- On-device processing is the preferred default where a suitable, approved local implementation exists.
- AI remains optional; users can disable it globally and per module.
- Core file access, editing, saving, export, and recovery work without AI, a model download, an account, or a network connection.
- Local inference must not transmit document content. Cloud processing is off by default and requires clear, explicit, just-in-time consent for each document-content transfer.
- Never silently fall back from a local model to a cloud provider.
- Disclose model/provider identity, processing location, content scope, and relevant licence or provider terms.
- Model versions, provenance, download sources, and licences must be reviewable; distinguish open weights from open-source models.
- Keep credentials in platform-appropriate secure storage; never embed provider secrets in the app.
- Provide cancellation, progress, retry, and clear failure states. Respect memory, battery, and thermal limits on Android.
- Treat model output as untrusted content; require confirmation before destructive edits, external sharing, or overwriting source files.
- Do not represent generated text or analysis as verified fact.

**Acceptance:** Local/offline tests, remote-consent tests, no-silent-fallback tests, model licence review, low-resource device tests, failure tests, and confirmation tests pass before an AI feature ships.

## Release quality gate

A release candidate must include:
1. Reproducible build and dependency inventory.
2. Unit, integration, and applicable instrumented test results.
3. Manual verification on the supported device/platform matrix.
4. File integrity and compatibility evidence.
5. Accessibility review.
6. Security and privacy review appropriate to the changes.
7. Known issues and limitations.
8. Upgrade, migration, and recovery notes where applicable.

A failed gate must be recorded and resolved or explicitly accepted by maintainers with a documented reason.