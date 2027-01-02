# FORMA requirements traceability

**Status:** Evidence-based working map; requirements remain subject to founder approval.
**Last reconciled:** 29 December 2026

States distinguish implementation from verification:
- **Implemented:** source behavior exists in `main`; acceptance testing may still be incomplete.
- **Partial:** some behavior exists, but the full requirement is not satisfied.
- **Not started:** no implementation is claimed.
- **Deferred:** intentionally postponed.

| Requirement | Design reference | Implementation on main | Verification / remaining gap | State |
|---|---|---|---|---|
| FRM-001 | `docs/ARCHITECTURE.md` | Unified Android workspace and module navigation exist. | Full user-acceptance and adaptive-layout review pending. | Partial |
| FRM-002 | Architecture; test strategy | Reproducible Android build and CI exist. | Main run #1149 passed build/tests/lint/emulator; physical device testing pending. | Implemented |
| FRM-003 | Design system; architecture | Some adaptive Compose layouts exist. | Compact/expanded window and orientation acceptance not complete. | Partial |
| FRM-004 | Test strategy; design system | Compose semantics/content descriptions exist in parts of the UI. | TalkBack, text scaling, contrast, focus order and touch targets need audit. | Partial |
| FRM-010 | SAF and file lifecycle architecture | Android document picker, bounded read-only tree-folder browsing (PR #70), and strict recent-document content-URI validation/display-name sanitization (PR #72) are merged. | Physical-device, provider-variation, persisted-grant restoration/revocation and recent-file lifecycle tests remain pending. | Implemented |
| FRM-011 | Security/privacy; file lifecycle | Source-preserving open and Save As patterns exist in selected workflows; recent-document URIs now require a valid content scheme, authority and path. | Verify provider failures, cancellation, overwrite and source integrity across modules. | Partial |
| FRM-012 | Document access recovery | Recent-file permission checks, tree-scoped SAF read grants and reselection recovery exist. | Physical-device and multiple-provider recovery scenarios remain pending. | Implemented |
| FRM-013 | Workspace architecture | Recent files, starred items and collections exist. | Persistence, removal and permission lifecycle need full acceptance testing. | Partial |
| FRM-014 | Document routing | Limited routing for supported types exists. | Unknown MIME types and unsupported formats need explicit tests and truthful UX. | Partial |
| FRM-015 | File lifecycle/save architecture | Selected editors implement Save As and preserve content on cancellation/failure. | Provider-specific failure and repeat-save tests remain. | Partial |
| FRM-020 | PDF plan; ADR-0006; ADR-0009 | Native PDF reader with bounded rendering and page navigation exists. | Page overview, zoom, rotation, representative corpus and device testing remain. | Partial |
| FRM-021 | Office engine ADRs | Sheets prototype exists; no full DOCX/ODF editing engine selected. | Engine licence, fidelity, performance and security evaluation remains. | Partial |
| FRM-022 | Image module plan | Local image preview exists; full image editing/export is not established. | Editing model, export and test corpus remain. | Partial |
| FRM-023 | Vector module plan | No vector editor implementation claimed. | SVG import/edit/export engine and compatibility corpus required. | Not started |
| FRM-030 | Security/privacy | Core local workflows are designed to work offline. | Formal offline/network inspection across all supported modules remains. | Partial |
| FRM-031 | Dependency governance | Gradle lockfile and checksum verification exist; PR #60 adds lockfile OSV scanning. | Full resolved dependency/SBOM and licence inventory is incomplete; Dependency Review prerequisite is skipped. | Partial |
| FRM-032 | Security boundary; parser limits | PDF size/page/render bounds and CSV strict UTF-8 validation exist. | Hostile-file corpus and broader parser hardening remain. | Partial |
| FRM-033 | Privacy/network boundary | No production cloud document-processing path is approved. | Re-check network behavior before any future connected feature. | Partial |
| FRM-040 | This matrix | Stable requirement IDs and traceability process exist. | Link every approved requirement to test IDs and evidence. | Partial |
| FRM-041 | Release policy | No production release record exists. | First-release notes, limitations, provenance and rollback evidence required. | Not started |
| FRM-042 | Test strategy | Test strategy is documented. | Build a rights-cleared corpus of valid, malformed, large and edge-case documents. | Partial |
| FRM-043 | Workspace personalization | Recent-file List/Grid mode exists on main. | Physical-device, accessibility and user-acceptance evidence pending. | Implemented |
| FRM-044 | Workspace personalization | Recent-files show/hide control exists on main. | Physical-device and accessibility acceptance pending. | Implemented |
| FRM-045 | In-app guidance | Some tutorial/guidance work exists; module-wide coverage is not established. | Audit each module and add revisit/dismiss acceptance tests. | Partial |
| FRM-046 | Presentation module | Sample templates, preview/use flow and unit tests exist on main. | Physical-device and full workflow acceptance pending. | Implemented |
| FRM-057 | PDF Document Studio plan; ADR-0009 | Selecting a recent PDF opens the in-app reader. | Verify direct-open, permission recovery and error states on devices. | Implemented |
| FRM-058 | PDF Document Studio plan | Bounded page-number navigation and previous/next controls exist. | Page thumbnails/overview are not implemented; device and large-document tests pending. | Partial |
| FRM-059 | PDF Document Studio plan; ADR-0009 | Source-preserving Save As patterns exist elsewhere in FORMA. | PDF annotation/edit export workflow is not yet implemented. | Partial |
| FRM-060 | PDF Document Studio plan | No PDF-to-image export workflow claimed. | Page-range selection, image output count, format and quality tests required. | Not started |
| FRM-061 | PDF Document Studio plan | Selectable-text extraction prototype exists; OCR is not claimed. | Image-only PDF behavior and conversion fidelity need corpus tests. | Partial |
| FRM-062 | PDF plan; ADR-0009 | PDF file-size, page-count and render-pixel bounds are implemented in main. | Malformed/encrypted corpus and physical-device resource tests pending. | Implemented |
| FRM-063 | Security/privacy; ADR-0009 | PDF reader uses local Android rendering; no cloud path is approved. | Offline/network inspection required before release. | Partial |
| FRM-064 | PDF Document Studio plan | No complete PDF export commit/validation pipeline is claimed. | Temporary output, provider failure, cancellation and post-write validation tests required. | Not started |
| FRM-065 | Signature Studio; PRs #73 and #77 | Distinct bundled Satisfy Cursive and Dancing Script typefaces are mapped separately; preview/export share the same typeface mapping; source and packaged app licence notices include attribution. | Exact-head run #1225 passed unit and Android instrumentation checks. Physical-device visual comparison and PDF placement acceptance remain pending. | Implemented |
| FRM-066 | PDF password support; PR #75 | Supported password-protected PDFs can be unlocked locally for signing; PDF permission handling and encryption-preserving output are implemented. | Exact-head run #1211 passed. Physical tests for wrong-password retry, user/owner permissions and encrypted output reopening remain pending. | Implemented |
| FRM-067 | Password visibility; PRs #76 and #77 | Password input is masked by default, has accessible show/hide semantics, and is remasked on `ON_STOP`; password is not written to signing drafts. | PR #76 run #1216 and PR #77 run #1225 passed CI. Physical-device keyboard, screen-reader, background/resume and cancellation checks remain pending. | Implemented |

## Verification evidence

- Main commit: `e35c76667624e91ca19218101681ded59fd14a91`.
- Main Android CI run [#1149](https://github.com/sudo-love-me/FORMA/actions/runs/52096374232) passed build, unit tests, lint and emulator smoke test.
- OSV and Dependency Review jobs were skipped on the main push; PR #60's OSV scan passed for `app/gradle.lockfile` only.
- Physical-device acceptance on Samsung Galaxy A33 and A07 remains **Not Run**.

## Change discipline

- Keep requirement IDs stable; do not delete or reuse them.
- Link implementation changes and test identifiers in every PR.
- Record preconditions, data, steps, expected/actual results, environment, app commit, tester and date.
- Do not mark a requirement verified solely because code exists or CI passes when physical-device/user acceptance is required.
- Record exceptions, assumptions and deferred criteria explicitly.


## Study Studio implementation traceability

The following identifiers are implementation traceability labels, **not new FRM requirement IDs**. The current formal requirements baseline does not assign Study Studio a dedicated FRM identifier. The founder explicitly authorized the offline/manual learning scope in the project conversation; this table records its implementation and verification evidence without silently changing the formal product baseline.

| Implementation ID | Authorized behavior | Implementation evidence | Verification evidence | Status |
|---|---|---|---|---|
| STU-001 | Create study sets, personal notes and question/answer flashcards offline. | `StudyStudioScreen.kt`, `StudySetStore` | Exact-head run #1383 passed on the implementation commit; physical device persistence test pending. | Implemented; device verification pending |
| STU-002 | Active recall and blank-page testing before reference notes/answers are shown. | `StudyLearningWorkspace.kt` | UI behavior requires emulator/device acceptance. | Implemented; UI acceptance pending |
| STU-003 | Five-box Leitner spaced repetition with 1/2/4/9/14-day intervals and missed-card reset. | `StudyLearningEngine.kt` | `StudyStudioCodecTest`: interval progression, missed reset, due filtering and interleaving; exact-head run #1383 passed. | Implemented; device acceptance pending |
| STU-004 | Interleaved written-response practice tests with a 15-minute timer. | `StudyLearningWorkspace.kt`, `StudyLearningEngine.kt` | Scheduler and queue tests plus monotonic deadline, pause/resume, expiry, invalid clock and overflow tests; exact-head run #1396 passed. | Implemented; UI acceptance pending |
| STU-005 | Feynman plain-language explanations saved per study set. | `StudySet`, `StudyLearningWorkspace.kt` | Codec round-trip and field-boundary tests. | Implemented |
| STU-006 | User-authored concept relationships and local map/flow preview. | `StudyLearningEngine.validateConceptMap`, `StudyLearningWorkspace.kt` | Malformed relationship and size validation tests. | Implemented |
| STU-007 | Focus timer with 25/45-minute blocks, 5/15-minute breaks and long-break recommendation after four focus blocks; monotonic deadline arithmetic, pause/reset, and mode-exit pause behavior. | `StudyLearningWorkspace.kt`, `StudyLearningEngine.kt` | JVM tests cover deadline calculation, partial-second rounding, expiry, invalid durations and overflow; physical interaction acceptance pending. State remains in-memory only. | Implemented; UI acceptance pending |
| STU-008 | Encrypted persistence of review progress and study fields; backward-compatible v1-to-v2 codec migration. | `StudySetStore`, `RecentDocumentCrypto`, `StudySetCodec` | Codec migration/round-trip tests; physical hardware-backed Keystore verification pending. Set/card removal rewrites the active encrypted dataset but does not claim guaranteed physical erasure. | Implemented; device verification pending |
| STU-009 | FORMA-themed learning workspace with coordinated method transitions, animated answer/reference reveal, a compact two-column study-method selector, contextual method descriptions, explicit session controls, accessible tappable-card semantics, announced persistence feedback, and reduced-motion-aware transitions. Practice tests show question progress and animate reference-answer reveal; spaced-repetition box summaries reflow into a narrow-screen-safe layout with clearer due-card and prompt hierarchy. | `StudyLearningWorkspace.kt`; uses `MaterialTheme.colorScheme` semantic tokens and equal-width method controls. | Exact-head run #1396 passed build, JVM tests, lint, emulator instrumentation and launch smoke test; TalkBack, text scaling and reduced-motion acceptance remain physical-device checks. | Implemented; UI/device acceptance pending |

**Current verification boundary (29 December 2026):** Android CI run [#52491264731](https://github.com/sudo-love-me/FORMA/actions/runs/52491264731) passed on application-code commit `431f5f9b05b956610401b1746f7805a13f24d7d9`. The current branch head is documentation-only commit `54ba1a9fc01261a2855f65b0089a69feaf5fffdc`, whose exact-head workflow remains queued. Build, JVM unit tests, lint, emulator instrumentation, install/launch, dependency vulnerability review and OSV scan passed. The optional GitHub Dependency Review prerequisite was skipped because repository Dependency Graph / opt-in configuration is unavailable; OSV scans `app/gradle.lockfile` only. Samsung Galaxy A33/A07 physical-device persistence, hardware-backed Keystore, camera/provider, accessibility, motion and interaction acceptance remain outstanding. PR #87 is open/draft/unmerged.


## Local AI and YouTube source traceability

| Implementation ID | Authorized behavior | Design evidence | Verification / remaining decision | Status |
|---|---|---|---|---|
| AI-LOCAL-001 | App-wide, progressively rolled-out on-device inference using a FORMA-owned task boundary; no cloud inference or silent network fallback. | `docs/17-ai-integration-architecture.md`; `docs/adr/ADR-0010-bundled-local-ai-and-network-access.md`; `docs/21-local-ai-network-threat-model-and-implementation-plan.md`. | Runtime/model selection, model provenance, install-time packaging, quality, resource and privacy gates remain open. PR #93 is an isolated prototype, not production integration. | Architecture documented; production AI not approved. |
| YT-SOURCE-001 | Preserve the existing YouTube feature as a separate, user-initiated metadata/player capability; no scraping, audiovisual downloading or unauthorised caption extraction. | `docs/adr/ADR-0010-bundled-local-ai-and-network-access.md`; `docs/21-local-ai-network-threat-model-and-implementation-plan.md`; `docs/SECURITY_PRIVACY.md`. | Exact endpoint-policy approval and implementation security tests remain required. Unrestricted web research is not authorized; the controlled public-source POC is separately scoped. | Scope retained; implementation/verification gates remain. |


## Hybrid online retrieval traceability — synthetic POC approved; app integration not implemented

| Implementation ID | Directed behavior | Design reference | Current evidence / gap | Status |
|---|---|---|---|---|
| AI-HYBRID-001 | Offline-first assistant may use user-consented retrieval of current public sources; language-model inference remains on-device. | docs/22-controlled-online-retrieval-architecture.md; docs/adr/ADR-0012-controlled-online-retrieval-local-synthesis.md | PR #94 implements the bounded Research Online Sharesheet receiver, explicit preview/confirmation and session inbox; PR #98 independently implements the FORMA AI Home and privacy-disclosed external search handoff. Neither PR integrates retrieval into an AI model. No Android app network client, INTERNET permission, or production local inference adapter is approved. Physical-device acceptance and shared-file integration sequencing remain outstanding. | Architecture documented; app integration not implemented |
| AI-HYBRID-POC-001 | Isolated developer-tooling POC calls You.com keyless MCP with one fixed synthetic public query, selects an HTTPS `gov.ph` / `.gov.ph` source (preferring `pco.gov.ph` when present), extracts that URL in memory and checks the dated current-officeholder terms without logging content. | `tools/youcom-mcp-poc/README.md`; `tools/youcom-mcp-poc/youcom-mcp-poc.mjs`; `docs/SECURITY_PRIVACY.md`. | Eleven offline Node contract tests and full Android CI #1590 passed on SHA `5f75a292b52afdba1ce04f602893bfa2d39b7044`. Guarded live POC workflow #9 (run `52712802854`) passed on the same SHA: five results, source host `tokyope.dfa.gov.ph`, 15,402 extracted characters and officeholder terms matched. Publication-date and citation validation are not part of this POC. No Android app code, permission, user data, local inference or backend is included. | Synthetic POC verified; production/app integration not implemented |


## Default output directory traceability

These identifiers are implementation traceability labels, not new formal FRM requirement IDs. The founder approved the optional default-output-folder behaviour; the formal requirements baseline is not silently amended.

| Implementation ID | Authorized behaviour | Implementation evidence | Verification evidence | Status |
|---|---|---|---|---|
| DOD-001 | Offer an optional default save folder on the first explicit generated-file export; never prompt on ordinary Files navigation; allow skipping to Android's normal save picker and permit later Settings changes. | MainActivity.kt output onboarding state, shared create-document launcher gate, generated-file export screens and Permissions & Privacy settings. | Unit test covers first-export prompt policy and unreadable-reference fallback; Android instrumentation tests cover picker contract and DOCX export read-back; first-export flow requires A07/A33 physical acceptance. | Implemented; device acceptance pending |
| DOD-002 | Persist only the user-selected SAF tree URI with scoped read/write access, encrypted at rest, and safely share grant ownership with the read-only SAF browser. | DefaultOutputDirectory.kt; SafTreeStore.kt; RecentDocumentCrypto. | Unit tests cover safe output titles; grant lifecycle, shared read/write downgrade, restore cleanup and revocation require device/provider tests. | Implemented; device/provider verification pending |
| DOD-003 | Open supported create-document dialogs and the backup-restore destination picker at the selected folder when the persisted grant is valid; retain user confirmation and fallback to normal picker if unavailable. | FormaCreateDocumentContract and FormaOpenDocumentTreeContract integrated into MainActivity, Scan, Image-to-PDF, PDF-to-Word, Convert, Page Editing, Signature Studio, generic document tools, PDF Reader and backup/restore. | DefaultOutputDirectoryTest verifies that SAF grant cleanup retains read access for true or unknown browser/recent/collection references; DefaultOutputDirectoryContractTest verifies intent construction, missing-grant fallback, cancellation and result parsing; destination URI validation rejects non-content, oversized, control-character and pathless URIs. Exact-head CI and device testing pending. FormaSafeFileErrorTest verifies provider exception messages are replaced with safe fallback text. | Implemented; physical-device verification pending |


## Library import destination-copy implementation traceability

This is an implementation traceability label, not a new formal FRM requirement ID. The formal requirements baseline remains draft unless separately adopted.

| Implementation ID | Authorized behavior | Implementation evidence | Verification evidence | Status |
|---|---|---|---|---|
| LIB-IMPORT-001 | Let the user select source documents and explicit destinations; copy without moving/modifying the source; register only a bounded, read-back-verified destination in encrypted Library metadata. | FormaOpenMultipleDocumentsContract.kt, LibraryDocumentImporter.kt, LibraryImportStatus.kt, RecentDocumentStore.kt, MainActivity.kt, docs/LIBRARY_IMPORT.md. | LibraryDocumentImporterTest, DefaultOutputDirectoryContractTest, exact-head PR #97 run #2083; ATP-040 is pending on Galaxy A07/A33. | Implemented; physical provider/lifecycle acceptance pending |
