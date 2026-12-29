# FORMA — Current Project Status

**Status date:** 29 December 2026  
**Current main commit:** `9961cf91cc9985afbb8c887c367714696ccc7340`  
**Latest post-merge main run:** #1415 — passed after PR #87  
**Project model:** Public Apache-2.0 Android productivity application  
**Maintainer:** One founder and repository owner; no second human reviewer  
**Legal status:** Unincorporated project; nonprofit-oriented intention only  
**Release status:** No production signing, store distribution or production release  
**Cost status:** Zero-spending constraint

## Merged and exact-head verified

| PR | Work | Exact-head run | Result |
|---|---|---:|---|
| #60 | Android CI security hardening | #1012 | Passed |
| #63 | PDF preview resource hardening | #1062 | Passed |
| #62 | Encrypted asynchronous editor drafts and presentation recovery | #1135 | Passed |
| #66 | Strict UTF-8 CSV parsing, bounded processing and formula-injection mitigation | #1143 | Passed |
| #69 | FORMA Sheets foundation and XLSX import/export | #1148 | Passed, including Android instrumentation tests |
| #70 | Read-only SAF folder browsing | #1154 | Passed, including Android instrumentation tests |
| #72 | Strict recent-document URI validation and display-name sanitization | #1190 | Passed, including unit tests, lint, emulator instrumentation and OSV |
| #73 | Licensed Signature Studio script fonts | #1202 | Passed, including OSV and instrumentation |
| #75 | Password-protected PDF signing | #1211 | Passed |
| #76 | PDF password visibility toggle | #1216 | Passed |
| #77 | Distinct bundled Cursive font, font instrumentation, packaged licence notice and background auto-mask | #1225 | Passed, including OSV and instrumentation |
| #87 | Scan Studio, Convert Studio, Page Editing Studio and Study Studio | #1414 | Exact-head Android CI passed; founder-reported acceptance on Galaxy A33 and A07 |
| #56 | Isolated GridCraft Android build workflow | POC #10; Android CI #803 | Passed; evaluation only |

PR #70 merge commit is `04cd27204171b345f3191d5664eeca65855d1905`; post-merge run #1166 attempt 2 passed. PR #56 merge commit is `f99e520322168e0ddb3d37c89d64d981664b4380`; post-merge main run #1222 passed build, tests, lint, emulator and app launch. OSV and Dependency Review were skipped on that push. PR #72 merge commit is `698ef0b9e808715442c87196963cad96e55ae178`; post-merge run #1196 passed build, unit tests, lint, emulator boot, instrumentation tests and emulator launch. PR #73 exact-head run #1202 passed; PR #75 run #1211 passed; PR #76 run #1216 passed. PR #77 merge commit is `1f74ee1804e106596c65169dae230da3e737bc25`; exact-head run #1225 passed dependency verification, build, unit tests, lint, instrumentation tests, emulator boot and app launch, plus OSV. Post-merge main run #1226 passed build, unit tests, lint, emulator boot, instrumentation and app launch. OSV and Dependency Review were skipped on this push; the exact-head PR #77 OSV scan passed.

## Current draft PR verification

### PR #90 — Guided Study Path for Study Studio

- State: **Open / Draft / Unmerged**. Branch: `feature/study-guided-learning-path`.
- Exact current head: `1ac932fcebac32299b1c59bb3d19364b214e87b8`; base main: `9961cf91cc9985afbb8c887c367714696ccc7340`.
- Android CI run [#52505147539 / #1422](https://github.com/sudo-love-me/FORMA/actions/runs/52505147539) is queued for the latest visibility correction. The prior code-only head `4bb86fbf35d3688634c831eca9633b7a9df28bc8` passed run #1419; that result does not verify this newer UI correction. The optional Dependency Review prerequisite was skipped because repository Dependency Graph / opt-in configuration is unavailable.
- No artifact or physical-device readiness is claimed until CI completes successfully on the exact current head.
- Adds a six-stage guided cycle over existing methods: Prepare, Learn, Recall, Practise, Reflect and Retain. The landing screen now presents the six-stage overview before the study-set library, and the interactive progress card appears immediately below a selected set title, before note/flashcard editing. Individual methods remain independently accessible.
- Progress is learner-confirmed, session-only, bounded to six steps, and resets when leaving the selected study set. No new persistence format, permission, dependency, network, account, cloud processing or AI capability is introduced.

### PR #87 — Scan, Convert, Page Editing and Study Studio (merged)

- State: **Merged**. Merge commit: `9961cf91cc9985afbb8c887c367714696ccc7340`.
- Exact-head Android CI [run #52496592354 / #1414](https://github.com/sudo-love-me/FORMA/actions/runs/52496592354) passed on application commit `45e33dd810b0698dd699f6a47678aedf3342470c`, including dependency review, OSV, locked dependency verification, Android build, JVM tests, lint, emulator instrumentation and launch smoke test.
- Post-merge main Android CI [run #52500407297 / #1415](https://github.com/sudo-love-me/FORMA/actions/runs/52500407297) passed build, tests, lint and emulator smoke test. OSV and Dependency Review were skipped on the main push; the exact-head PR #87 OSV and dependency review jobs passed.
- Founder reports physical-device acceptance passed on Samsung Galaxy A33 and Galaxy A07. Detailed case-by-case ATP evidence has not yet been transcribed into this repository.
- The debug APK from PR #87 was an acceptance artifact, not a production-signed release.

## Active work and repository reconciliation

- PR #71 — merged documentation reconciliation. Exact-head run #1201 passed build, unit tests, lint, emulator boot, instrumentation, app launch and OSV.
- PR #55 — closed; its GridCraft evaluation and ADR are consolidated in PR #71.
- PR #56 — merged as an isolated, read-only GridCraft Android build workflow. POC run #10 and Android CI #803 passed. It does not integrate GridCraft into FORMA or approve production adoption.
- PR #77 — merged; it adds Satisfy for distinct Cursive rendering, packaged font attribution, actual typeface instrumentation coverage and password auto-hide on background.
- PR #74 — closed as superseded by PR #78. Its six-file snapshot predates PRs #75–#77 and the PR #56 merge; none of that stale snapshot was merged.
- PR #28 — closed as stale. Its Files workspace/write-operation proposal is deferred; PR #70 supplies the current read-only SAF baseline. Any future write capability needs a separate explicit write-grant design and current-main review.
- PR #11 — closed as stale. Its reusable editor-header component may be reconsidered on a fresh current-main branch, but its older CSV/presentation screen changes were not merged.
- PR #10 — closed; its creation-centre proposal is superseded by the current Discover destination and its supported Create workflows.
- PR #22/#23 — closed; the UX audit and design system are consolidated into PR #71.
- PR #65 and #68 — closed; stale SAF branches superseded by merged PR #70.
- PR #58 — closed and superseded by PR #71.
- PR #67 — closed without merge; Sheets implementation is represented by merged PR #69.
- PR #52 — closed as superseded by PR #69.
- PR #48 — closed as superseded by PR #66.
- PR #46 — closed as duplicate; presentation templates are already represented on main.
- PR #29 — closed after its PDF Document Studio plan, requirements baseline and ADR-0009 were incorporated into PR #71.

## Branch protection and supply-chain status

The active `Protect main` ruleset (ID `30490710`) has zero required approvals, latest-push approval disabled, conversation resolution enabled, pull requests required, and branch lifecycle protections enabled. This matches the single-founder/no-second-reviewer governance model.

**Required CI status checks are still not configured in the ruleset.** The owner must add **Build, test, and emulator smoke test** and **OSV dependency vulnerability scan**. Until then, CI is manually checked on the exact PR head and is not an enforced merge gate.

The optional GitHub Dependency Review job is skipped because the repository dependency-graph prerequisite is not enabled. OSV currently scans `app/gradle.lockfile`; plugin/buildscript dependencies outside that lockfile need separate resolved-dependency/SBOM coverage.

## Product scope and limitations

- FORMA Sheets provides a workbook home/editor baseline, multi-sheet model, bounded formula engine/function catalogue, formatting controls, XLSX import/export, encrypted recovery and export read-back verification.
- Sheets is **not** full Excel Mobile parity. Data validation, merged cells, pivot tables, slicers, charts and several advanced OOXML features remain unimplemented; unsupported content is rejected rather than silently discarded.
- CSV uses strict UTF-8 decoding, bounded processing and spreadsheet formula-injection mitigation.
- PDF preview applies input-size, page-count and bitmap-memory bounds.
- Signature Studio supports password-protected PDF signing, masked/revealable password entry with background auto-mask, and distinct locally bundled Cursive and Dancing Script typefaces. Preview and export use the same typeface mapping; passwords are not persisted in signing drafts or logs.
- Study Studio's offline/manual learning workspace was merged in PR #87 (merge commit `9961cf91cc9985afbb8c887c367714696ccc7340`): active recall, blank-page testing, Leitner spaced repetition, interleaved timed practice tests, Feynman explanations, concept maps/flow previews, and focus/break timers. Study content and learning progress are stored as AES-GCM ciphertext using the existing hardware-backed Android Keystore helper. The v1 study codec remains readable through a v2 migration path. Exact-head Android CI run #1414 passed on application commit `45e33dd810b0698dd699f6a47678aedf3342470c`; the founder reports physical-device acceptance on Galaxy A33 and A07 passed. Detailed case-level records remain to be transcribed. No AI generation, cloud sync, accounts, OCR or automatic document import are included.
- Study Studio's learning workspace uses FORMA semantic Material 3 tokens, a compact two-column selector, contextual descriptions and coordinated method transitions. Study library load failures now offer a safe retry; tappable study-set/flashcard surfaces expose button semantics, are disabled during persistence, and save/error feedback uses accessibility live regions. Removal wording now describes logical removal from the encrypted library without claiming secure erasure of storage remnants or backups. Study method and reveal transitions observe Android animator/transition scale settings and disable motion when system animations are disabled. Timer countdowns expose descriptive remaining-time semantics to screen readers. Persistence entry points reject overlapping saves before launching I/O, and load retries prevent duplicate concurrent reads. Blank-page recall compares the learner response with reference notes; Feynman shows saved/unsaved state and optional source-note comparison; reference visibility is isolated by mode. Concept-map preview and validation share one strict parser. Both focus and practice timers use monotonic elapsed-realtime deadlines to avoid cumulative countdown drift, recalculate remaining time when paused or leaving their mode, and retain in-memory-only semantics. Timed practice controls disable after expiry. No new learning method, cloud processing, AI generation or product scope is introduced. Android CI run #1395 passed on application commit `bcc978cd2842afc46608bbbf1e19ee9490d59dc1`; physical-device motion/accessibility acceptance remains outstanding.
- SAF folder browsing is read-only, uses persisted read grants and exact tree/document URI validation, and is merged. Real provider and permission-revocation behavior still requires physical-device testing.

## Physical-device validation

For merged PR #87, the founder reports that physical-device tests passed on Samsung Galaxy A33 and Samsung Galaxy A07. The exact per-case ATP results, Android versions and evidence links have not yet been recorded in this repository. This founder-reported result is not extrapolated to later code changes.

PR #90's Guided Study Path has **not** undergone physical-device acceptance. Test the exact PR #90 build on both devices only after its exact-head Android CI and APK artifact are verified.

## Legal and distribution boundaries

FORMA remains an independent, unincorporated open-source project. No SEC registration, BIR tax exemption, charitable/donee status, nonprofit entity, ownership allocation or corporate structure is claimed. Nonprofit-oriented legal preparation is research only. No filing, registration, payment, fundraising, paid service, production signing setup or production release has been initiated or authorized.
