# FORMA — Outstanding Work Register

**Status date:** 2 January 2027  
**Source of truth:** Current `main`, live PR heads and exact workflow runs.  
**Maintainer model:** One founder and sole maintainer. No second human reviewer.  
**Cost constraint:** Zero-spending project phase. No paid services or legal filings are authorized.

## Completed and verified

| Workstream | Evidence | Status |
|---|---|---|
| Android CI security hardening | PR #60; exact-head run #1012 passed | Merged |
| PDF preview resource hardening | PR #63; exact-head run #1062 passed | Merged |
| Encrypted asynchronous editor drafts | PR #62; exact-head run #1135 passed | Merged |
| CSV strict UTF-8, bounded parsing and formula-injection mitigation | PR #66; exact-head run #1143 passed | Merged |
| FORMA Sheets workbook/XLSX foundation | PR #69; exact-head run #1148 passed, including instrumentation tests | Merged |
| Read-only SAF folder browsing | PR #70; exact-head run #1154 passed, including instrumentation tests | Merged |
| Strict recent-document URI validation | PR #72; exact-head run #1190 passed, including unit tests, lint, emulator instrumentation and OSV | Merged |
| Solo-maintainer governance and project baseline | PR #71; exact-head run #1201 passed | Merged |
| Licensed Signature Studio script fonts | PR #73; exact-head run #1202 passed, including OSV and instrumentation | Merged |
| Password-protected PDF signing | PR #75; exact-head run #1211 passed | Merged |
| PDF password show/hide control | PR #76; exact-head run #1216 passed | Merged |
| Distinct bundled Cursive font and password auto-hide hardening | PR #77; exact-head run #1225 passed, including font instrumentation and OSV | Merged |
| Isolated GridCraft Android build workflow | PR #56; POC run #10 and Android CI run #803 passed | Merged — evaluation only |
| Post-PR56 main verification | Merge commit `f99e520322168e0ddb3d37c89d64d981664b4380`; run #1222 passed build, tests, lint, emulator and launch; OSV/Dependency Review skipped on push | Verified |
| Current-main verification after PR #77 | Merge commit `1f74ee1804e106596c65169dae230da3e737bc25`; run #1226 passed build, tests, lint, emulator instrumentation and launch. OSV/Dependency Review skipped on push; exact-head PR #77 OSV passed | Verified |

## P0 — repository security and governance

- [x] Configure required GitHub Actions status checks in active ruleset #30490710:
  - `Build, test, and emulator smoke test`
  - `OSV dependency vulnerability scan / osv-scan`
- [x] Enable GitHub Dependency Graph; PR #97 CI #2028 confirms the dependency-vulnerability review job passes.
- [ ] Add a resolved-dependency/SBOM scan covering Gradle plugins and buildscript dependencies outside `app/gradle.lockfile`.
- [x] Strict recent-document URI authority/path/control-character validation and display-name sanitization merged in PR #72.
- [x] Keep strict dependency verification, read-only workflow permissions, immutable action pins and no direct automated writes to `main` (PR #60 and subsequent CI).
- [x] Include Satisfy Apache-2.0 licence and copyright attribution in source and packaged app licence notices (PR #77).
- [ ] Do not bypass branch protections or merge a failing/unverified exact head.

The active ruleset requires both named GitHub Actions status contexts, enforces strict/up-to-date status checks, requires PRs and resolved review threads, and protects against branch deletion, non-fast-forward updates and unauthorized updates. It retains zero required approvals and a repository-admin bypass actor limited to pull-request bypass mode. The founder configured the required checks through GitHub settings; the integration can verify but not edit rulesets.

## P1 — SAF folder browser

- [x] Merge read-only SAF folder browsing in PR #70.
- [x] Exact-head Android build, unit tests, lint, emulator smoke test, OSV scan and Android instrumentation tests passed in run #1154.
- [ ] Physically test folder selection, restart restoration, nested browsing, file opening, revoked permissions, folder switching, recent-entry removal and grant cleanup on Samsung Galaxy A33 and A07.
- [ ] Keep the browser read-only. Do not add create/rename/delete/copy/move until a separate write-grant workflow is designed and reviewed.

## P1 — FORMA Sheets parity

Completed baseline:
- [x] Workbook Home and editor entry.
- [x] Multi-sheet workbook model.
- [x] Bounded formula parser/evaluator and function catalogue.
- [x] XLSX import/export, package limits and export read-back verification.
- [x] Encrypted hardware-backed workbook recovery.
- [x] Unit and Android instrumentation coverage for core workbook/XLSX paths.

Remaining:
- [ ] Data validation and validation UI.
- [ ] Merged-cell behavior and safe import/export round-trip.
- [ ] Pivot tables and pivot-table UI.
- [ ] Slicers and filter connections.
- [ ] Charts and chart editing.
- [ ] Named ranges, conditional formatting and expanded formula coverage.
- [ ] Compatibility testing with real Excel Mobile and Google Sheets workbooks, including large, malformed and feature-rich files.
- [ ] Accessibility, performance and physical-device acceptance.

Unsupported workbook features must continue to be rejected explicitly rather than silently discarded. The current implementation is not full Excel Mobile parity.

## P1 — CSV and editor reliability

- [x] Strict UTF-8 decoding and malformed-byte rejection.
- [x] Bounded row, column, cell and byte processing.
- [x] Spreadsheet formula-injection mitigation on export.
- [x] Encrypted asynchronous CSV/presentation draft recovery.
- [ ] Physically test import/export, Save As cancellation, malformed/large files, process termination and recovery.

## P1 — PDF and Signature Studio

- [x] PDF preview input-size, page-count and bitmap-memory bounds.
- [x] Password-protected PDF opening/signing support with local password handling and encryption-preserving export (PR #75).
- [x] Password input masked by default with accessible reveal/hide control (PR #76); revealed value is automatically remasked when FORMA leaves the foreground (PR #77).
- [x] Add licensed, distinct bundled Cursive typeface; preview/export share the same font mapping (PRs #73 and #77).
- [ ] Physically test protected PDF selection, wrong-password retry, user/owner password permissions, reveal/hide, background auto-mask and encrypted signed-output reopening.
- [ ] Physically test PDF opening, large files, page navigation, rotation, memory pressure and process recreation.
- [ ] Complete Signature Studio end-to-end acceptance: draw, erase, distinguish Cursive from Dancing Script, preview, place, undo/redo, save, reopen and permission recovery.
- [ ] Verify exported PDF integrity using real documents.
- [ ] Keep private signing material and user documents out of logs and unencrypted storage.

## Legacy PR reconciliation decisions

- **PR #28 — Files workspace/PDF reader:** closed as stale. The read-only SAF baseline is merged in PR #70. The proposed write operations remain deferred until a separate user-consented write-grant model, explicit write-permission persistence, failure recovery and provider tests are designed.
- **PR #11 — shared editor header:** closed as stale. The reusable header component may be reconsidered on a fresh current-main branch; do not merge its older CSV/presentation screen files over PRs #62 and #66.
- **PR #10 — creation centre:** closed as superseded by the current Discover destination and supported Create workflows.
- **PR #22/#23 — UX audit/design system:** closed after their documents were consolidated and reconciled in PR #71.
- Do not reopen old branches as merge candidates without a fresh current-main comparison and exact-head CI.

## P2 — GridCraft evaluation

- [x] PR #55 evaluation documentation and ADR consolidated in PR #71.
- [x] PR #56 isolated upstream Android build workflow merged; POC run #10 and Android CI run #803 passed. This remains a reproducible evaluation harness, not app integration or production adoption.
- [ ] Inspect the P.O.C. artifact on physical devices and complete the licence/SBOM, maintenance, performance, binary-size, Android-compatibility, security and migration assessment.
- [ ] Do not add GridCraft as a production dependency until a written decision and compatibility evidence exist.

## P1 — physical-device validation (owner participation required)

Target devices: Samsung Galaxy A33 and Samsung Galaxy A07.

- [ ] Install and upgrade from the current debug APK.
- [ ] Test launch, navigation, theme, accessibility and process recreation.
- [ ] Test SAF folder selection/restoration, nested browsing, revoked permission and recent-file reopening.
- [ ] Test Sheets workbook creation, formulas, XLSX import/export, recovery and unsupported-feature rejection.
- [ ] Test CSV import/export, formula-injection-safe export, clipboard, undo/redo and recovery.
- [ ] Test PDF preview and Signature Studio end to end, including protected PDFs, password reveal/auto-mask, distinct fonts and encryption-preserving export.
- [ ] Record device model, Android version/build, app commit, exact steps/results and defects. Remove PII from logs.

Emulator results are not physical-device evidence.

## P2 — legal, distribution and zero-spend constraints

- [x] Philippine legal-structure comparison and incorporation preparation drafted as non-filing research.
- [ ] Decide whether/when to pursue a Philippine non-stock nonprofit structure. The sole founder cannot alone satisfy the usual minimum trustee count; no registration or filing is authorized.
- [ ] Monitor official Google Play/Android developer-verification requirements before official distribution.
- [ ] Design release signing, key custody, provenance, SBOM, privacy disclosures and update strategy.
- [ ] Do not pay for services, registrations, developer accounts or legal filings without explicit approval.
- [ ] No incorporation, tax-exemption claim, production signing setup or production release is currently complete.

## Non-negotiable controls

1. Never commit API keys, tokens, signing keys, database credentials or private environment values.
2. Use Android Keystore-backed encryption for sensitive local data; never store sensitive values in ordinary preferences or logs.
3. Treat the client, files, providers, PRs, dependencies and CI artifacts as untrusted.
4. Validate all inputs, file sizes, parser boundaries, numerical ranges and state transitions.
5. Preserve user data on failed saves, cancelled exports and unavailable secure storage.
6. Run tests and review the complete diff before merge; record skipped checks explicitly.
7. Do not merge failing/unverified changes or bypass branch protections.
8. Keep work on dedicated branches and reconcile against current main before merging.

## Live PR reconciliation — 1 January 2027 (refreshed snapshot)

**Current main baseline:** `5698ee5e7cc099a26d50c661311099b81432956f`, including merged PR #94 (Research Online search handoff and source inbox). Main Android CI [#1969](https://github.com/sudo-love-me/FORMA/actions/runs/53125399535) passed its build/test/emulator-smoke job on this exact SHA. OSV, dependency-vulnerability review and GitHub Dependency Review were skipped on that push; none is counted as a pass.

### Current open feature PRs

| PR | Scope | Current head | Exact-head CI | Status and remaining gate |
|---|---|---|---|---|
| #90 | Guided Study Path and compact Study UX | `122e6f07f05ac261a9cebb6eff93f2a818450bf6` | [#2018](https://github.com/sudo-love-me/FORMA/actions/runs/53143253721) passed on this exact docs-inclusive head | Shared motion policy/provider integrated; duplicate Study observer removed; full-width mode/stage rows; flashcard draft ownership regression fixed. Physical A07/A33 acceptance and combined-tree review with #96 remain. |
| #93 | Isolated llama.cpp Android prototype | `e296640999f0585ea3f0259bc30f593694cd8aa7` | [#2006](https://github.com/sudo-love-me/FORMA/actions/runs/53140599959) passed | Current-main merge and native cancellation-start race fix verified. ATP-024 A07/A33 model import, inference, cancellation/reload, memory, thermal and stability tests remain. Prototype only; no production runtime/model approval. |
| #96 | App-wide FORMA motion system | `ef2d671206ed9213ffe8449661ce966ab0502792` | [#2007](https://github.com/sudo-love-me/FORMA/actions/runs/53140686915) passed | Current-main merge preserves PR #94. ATP-033/034 cover compact layout, reduced motion, lifecycle and TalkBack; A07 retest and A33 acceptance remain. Integration with #90/#97 remains. |
| #97 | Optional SAF default output directory | `8018ddcc575efbd267c0d5dc9765683294d5ba97` | [#2036](https://github.com/sudo-love-me/FORMA/actions/runs/53256362404) in progress on this exact head; prior #2032 passed the SAF picker-flag fix | SAF picker intent flags corrected and cancellation propagation added to file workflows with JVM regression coverage. Run #2036 is pending; the prior #2032 pass applies to the SAF flag commit only. A07/A33 SAF provider/grant acceptance and combined integration review with #96 remain. |
| #98 | FORMA AI Unified Home pilot shell | `bffbaa015f07e607882276f2ff37f0a32fde1570` | [#2009](https://github.com/sudo-love-me/FORMA/actions/runs/53140884683) passed | Research Online/AI destination arbitration and exact artifact traceability verified. ATP-031/026 physical accessibility, font-scale, lifecycle and chooser acceptance remain. Generation stays disabled; no production AI runtime/network path. |

All five feature branches are reconciled with current main. CI passes apply only to the exact heads shown. The repository Dependency Graph is enabled; PR #97's dependency-vulnerability review job passed in run #2028. Its separate prerequisite guard was skipped by condition and is not the vulnerability scan. Emulator results do not substitute for physical-device acceptance.

### Integration and merge gates

- **#90/#96:** Both now use the same `FormaMotion.kt`, `FormaMotionSpecTest`, app-level provider and flashcard draft ownership model. The Study screens still require combined-tree review so Guided Study Path, animated transitions, draft isolation, Back/navigation state and compact layout work together. Verify one settings observer and disposal.
- **#96/#97:** These branches overlap in 17 files, including `MainActivity.kt`, `FormaFilesScreen.kt`, document/export flows and SAF-related code. `FormaSheetsScreen.kt` is not in the current changed-file intersection. Reconcile default-output routing with motion transitions, then run one CI workflow on the combined candidate.
- **#93:** Isolated prototype; no production runtime/model decision is implied. Physical model import/inference and resource tests remain.
- **#98:** Pilot shell only. Study/Work context remains bounded, transient and local; external search receives only a user-approved query.
- **#94:** Already merged. Preserve its canonical `ACTION_SEND`/`text/plain` Research Online intake and destination resolver; do not recreate a competing receiver.
- **#99:** Live-status and integration-inventory documentation correction. Exact head `35784ed536fed15977d4de7fe7ffe5f8d5cd914f`; Android CI #2030 passed on this exact head (build, JVM tests, lint, emulator instrumentation, install/launch smoke, OSV and dependency-vulnerability review). The separate prerequisite guard was skipped by condition. PR remains open and draft.

### Next engineering batch

The next product engineering priority remains **FORMA Sheets data validation and validation UI**, but do not start until #96/#97 SAF and export integration is reviewed; `FormaSheetsScreen.kt` is not currently changed by both PRs. First complete the #90/#96 Study integration, #96/#97 SAF integration, exact-head CI and device acceptance. Then create a fresh Sheets branch from the then-current main. Preserve explicit rejection of unsupported workbook features; do not claim Excel Mobile parity.

### Governance and supply-chain blockers

- Active repository ruleset **#30490710** requires `Build, test, and emulator smoke test` and `OSV dependency vulnerability scan / osv-scan`; strict/up-to-date status enforcement is enabled. The available GitHub integration can inspect rulesets but cannot modify them.
- GitHub Dependency Graph is enabled. The dependency-vulnerability review passed on PR #97 exact-head CI #2028; the separate prerequisite guard is conditionally skipped.
- Root Gradle buildscript dependency locking and OSV coverage were added in the #93 workstream; full plugin/buildscript/SBOM coverage remains incomplete.
- Do not bypass branch protections or merge while required enforcement is absent. Repository-administration changes require owner action through GitHub settings.

## Current full pre-device integration reconciliation — 2 January 2027

**This section supersedes earlier statements that combined integration had not yet been performed.**

- Draft PR #100 combines PR #90 Guided Study Path, PR #93 local inference prototype, PR #96 Motion, PR #97 Default Output Directory/SAF and PR #98 FORMA AI Home. PR #94 Research Online is already merged into the main baseline.
- **Application-code integration head:** 102e3cdf8916e35aa9860a01c79160e8d5c3ca4b; Android CI run #2044 passed. Build, JVM/prototype tests, lint, emulator instrumentation, install/launch, real offline inference, OSV and dependency vulnerability review passed. Dependency Review prerequisite is skipped, not passed.
- **Current integration PR head:** 4408da6ce8aea584ac1d69d79ee2e0056a15ee29. It adds the combined Research Online → AI Home Back-sequence regression test, unique physical acceptance IDs, and reconciled traceability/verification documents. Exact-head run #2045 is queued; run #2044 is not verification for this follow-up commit.
- **PR #93 exact head:** 119966cec40a48fb4abcc8e3e807d5b66df2e747; run #2043 passed, including native model-load cancellation regression tests and real offline inference.
- **PR #97 exact head:** 8018ddcc575efbd267c0d5dc9765683294d5ba97; run #2036 passed, including SAF persistable grant contract tests.
- **Combined debug artifact:** forma-debug-apk, artifact ID 18450145919, from run #2044. It contains the FORMA app debug APK and prototype debug APK. Debug only; not production-signed.
- **Remaining:** physical acceptance on Galaxy A07 and Galaxy A33, including SAF provider/grant lifecycle (ATP-024–ATP-029, ATP-036), Study/motion/accessibility (ATP-021, ATP-034–ATP-035), local inference (ATP-037), Research Online (ATP-030), and FORMA AI Home/external search (ATP-038–ATP-039).
- **Governance:** PRs #90/#93/#96/#97/#98/#99/#100 remain open/draft; PR #94 is merged in main. Main remains unchanged by this integration work. Production local-AI runtime/model selection remains unapproved.