# FORMA architecture baseline

**Decision status:** Current Android implementation baseline; target architecture remains subject to the ADR and review gates below.  
**Last reconciled:** 2026-12-25

## Current implementation facts

The repository's current Android application is Kotlin with Jetpack Compose. Android platform integrations, including file selection through the Storage Access Framework (SAF), are owned by the Kotlin application. The current PDF prototype uses Android framework `PdfRenderer`. The application is offline-first; no production cloud document-processing path or production AI runtime is approved.

These statements describe the inspected Android implementation. They do not imply that all planned modules, file formats, or release requirements are complete.

| Area | Current implementation / decision | Status |
| --- | --- | --- |
| Android host and UI | Kotlin, Android SDK, Jetpack Compose | Implemented baseline |
| File selection | Android Storage Access Framework | Implemented prototype; provider/device validation remains |
| PDF viewing | Android framework `PdfRenderer` | Prototype; page rendering and navigation implemented; advanced editing absent |
| Local metadata and drafts | Existing app-private/local mechanisms | Implemented in selected workflows; not a general document database |
| Background work | No general WorkManager architecture baselined | Evaluate per use case |
| Office engine | No DOCX/XLSX/PPTX/ODF editing engine integrated | Not approved |
| Local AI | llama.cpp selected only for isolated prototype evaluation by ADR-001; no production runtime/model | Evaluation only |
| Rust | ADR-0007 permits selective evaluation only; no Rust runtime/NDK/JNI dependency approved | Not integrated |
| SVG icons | PR #17 proposes locally bundled Material Symbols SVG source assets and AndroidSVG rasterization | Draft PR; not merged |
| Desktop | No Windows/Linux application | Not implemented |

## Architectural approach

FORMA is a modular host application with replaceable specialist-engine adapters.

The host owns application navigation, file access, document lifecycle, user settings, accessibility, and shared workflows. Engine adapters isolate third-party implementation details from the rest of the application.

## Logical components

1. **Application shell:** lifecycle, navigation, adaptive layout, theme, settings.
2. **Workspace:** projects, recent files, search, user-facing organization.
3. **Document domain:** stable document identity, metadata, MIME resolution, capabilities.
4. **Storage access:** SAF URI permissions, provider interaction, import/export.
5. **Document router:** selects a module based on verified type and capability.
6. **Engine adapters:** isolate office, PDF, raster, and vector implementations.
7. **Persistence:** metadata, preferences, recovery checkpoints, and migration.
8. **Security boundary:** file validation, untrusted content handling, permission controls.

## File lifecycle

- Use provider URIs rather than assuming filesystem paths.
- Treat provider metadata as untrusted and potentially incomplete.
- Verify file type and content before passing data to complex parsers.
- Keep temporary working data in app-private storage with explicit cleanup.
- Preserve source files until a successful save or export is confirmed.
- Handle revoked permissions, moved files, unavailable providers, and read-only sources.
- Never claim a save succeeded before the provider operation completes.

## Engine adapter requirements

Every engine adapter must declare:
- Supported MIME types and extensions.
- View, edit, search, export, print, and annotation capabilities.
- Read-only and write behaviour.
- Save and recovery semantics.
- Threading and memory requirements.
- Native ABI and platform requirements.
- Licence, attribution, notice, and redistribution obligations.
- Security update and maintenance ownership.

## Android platform strategy

Android is the first-class target. Use native platform facilities for file selection, lifecycle, permissions, accessibility, sharing, and rendering where appropriate.

Shared domain code may be considered for Kotlin Multiplatform after a concrete reuse case is demonstrated. Do not force shared UI or engine code where platform-specific integration is more reliable.

## Desktop strategy

Windows and Linux are later targets. Desktop architecture must be reviewed independently, including window management, file access, packaging, keyboard interaction, and engine availability.

## Architecture gates

Production integration of a third-party engine requires:
1. Licence and distribution review.
2. Security and vulnerability review.
3. Maintainer and update assessment.
4. Android compatibility prototype.
5. Performance and memory measurements.
6. Document fidelity and regression tests.
7. Written architecture decision record.

## Related controlled records

- Requirements: `docs/REQUIREMENTS_BASELINE.md` (canonical current filename).
- Traceability: `docs/TRACEABILITY.md`.
- Test strategy: `docs/TEST_STRATEGY.md`.
- Security and privacy: `docs/SECURITY_PRIVACY.md`.
- ADRs: `docs/adr/` (canonical directory; use sequential `ADR-NNNN` identifiers).
- Verification evidence: `docs/VERIFICATION_LOG.md`.
- Current implementation and limitations: `docs/PROJECT_STATUS.md`.


## FORMA Sheets status (27 December 2026)

PR #52 proposes a Kotlin/Compose workbook UI, bounded XLSX import/export, a formula evaluator, workbook-wide resource budgets, and Keystore-backed recovery. This is not yet part of the approved main-branch architecture. Rust/GridCraft remains an isolated evaluation candidate in PRs #55 and #56; no production dependency is approved.

## Local Intelligence and YouTube source boundary — approved direction

The founder approved app-wide FORMA Intelligence and bundled local-model delivery with the Android app installation. This is a product/delivery decision, not production approval of a runtime or model. Cloud inference and general web research are outside the approved architecture.

Add these logical components behind FORMA-owned interfaces:
1. AI task API: typed requests/results; no runtime-specific types exposed to feature modules.
2. Policy/orchestration: global and per-module enablement, explicit user invocation, input-size limits, context minimisation, cancellation, deadlines and output validation.
3. Local inference adapter: llama.cpp prototype first under ADR-001, with LiteRT-LM challenger evaluation; no module calls native APIs directly.
4. Model pack/staging service: resolve installed AI pack, stream to app-private temporary file if required, enforce exact size and SHA-256, atomically promote verified file, and handle low storage/update/process death.
5. YouTube source adapter: strict URL parser, reviewed fixed HTTPS metadata/thumbnail endpoint, validated thumbnail host and official-player launch. No general web research, generic URL fetcher, audiovisual downloading, scraping or unauthorised captions retrieval.
7. Result review/application: source references where available; generated output remains a suggestion until user accepts it.

The model is not loaded at application startup. Core editing, file access, save/export and recovery remain functional when AI is disabled, the model is unavailable, or the device cannot run it. Specialist OCR/vision/embedding models require separate task, licence, packaging and benchmark decisions.

## Optional default output directory

The document output path uses Android SAF rather than raw filesystem paths. A user may select one directory with a persisted, folder-scoped read/write grant; FORMA encrypts the selected tree URI with the existing Android Keystore metadata key. Supported create-document and backup-restore destination pickers pass that URI to Android as an initial location hint, while the user still confirms the filename or destination in the system picker. Existing-document edits continue to use their original document URI. See [DEFAULT_OUTPUT_DIRECTORY.md](DEFAULT_OUTPUT_DIRECTORY.md) for implementation and verification boundaries.
