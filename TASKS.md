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

- [ ] Add required GitHub Actions status checks to active ruleset #30490710:
  - `Build, test, and emulator smoke test`
  - `OSV dependency vulnerability scan`
- [ ] Enable GitHub dependency graph if available at no cost, then verify GitHub Dependency Review runs. Until enabled, the skipped job is not a pass.
- [ ] Add a resolved-dependency/SBOM scan covering Gradle plugins and buildscript dependencies outside `app/gradle.lockfile`.
- [x] Strict recent-document URI authority/path/control-character validation and display-name sanitization merged in PR #72.
- [x] Keep strict dependency verification, read-only workflow permissions, immutable action pins and no direct automated writes to `main` (PR #60 and subsequent CI).
- [x] Include Satisfy Apache-2.0 licence and copyright attribution in source and packaged app licence notices (PR #77).
- [ ] Configure required CI status checks in the ruleset; no required status contexts are currently enforced.
- [ ] Do not bypass branch protections or merge a failing/unverified exact head.

The ruleset already has zero required approvals, latest-push approval disabled, conversation resolution enabled, and branch lifecycle protections enabled. Only the required CI contexts remain unconfigured. The connected GitHub integration can read rulesets but does not expose a ruleset-write operation.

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

## Live PR reconciliation — 31 December 2026

**Current main:** `d19c4406949bb4bf0e54528e6487ad6d2f6166d5`. The nine-PR baseline has been reconciled: PR #89 and PR #92 are safely merged; all seven remaining open PR branches have been merged with current main as a second parent and verified zero commits behind at the time of sync. New exact-head CI runs are required after these branch-sync commits.

### Completed merges

| PR | Scope | Squash merge commit | Result |
|---|---|---|---|
| #89 | Five-source governance/product/engineering/security/quality baseline and live TASKS reconciliation | `8c92b2d2e3901354b3daccaf69758505ed6e2b3b` | Merged; documentation-only, no application changes. |
| #92 | Offline local-AI synthetic benchmark harness | `d19c4406949bb4bf0e54528e6487ad6d2f6166d5` | Merged after exact-head CI #1775 passed. Test-only; no production runtime or app behavior. |

### Remaining open PRs

| PR | Scope | Last verified feature head | Latest exact-head CI | Reconciliation |
|---|---|---|---|---|
| #90 | Guided Study Path | `ad20fc603c944f5760bbc40d8321ebc186c56ab7` | Run ID `52986205932` passed | Overlaps PR #96 in three Study Studio files. Combined progression, accessibility and physical-device acceptance remain outstanding. |
| #93 | Isolated llama.cpp Android prototype | `2dd5bdc4ec3d92b879a3c0f3b65c2dc038fa61e5` | Run #1872 (`53082092387`) passed | Source-controlled Gradle buildscript lockfile matched current resolution; all three lockfiles scanned. Android/prototype build, tests, lint, emulator and offline inference passed. GitHub Dependency Review prerequisite skipped. Galaxy A07/A33 runtime, thermal, memory, cancellation and stability acceptance remains outstanding. |
| #94 | Research Online search handoff/source inbox | `03659a094a3d81dfc58453b8a62e8193c13e18b1` | Run #1876 (`53084658283`) passed | Canonical bounded ACTION_SEND/text/plain receiver; URI-metadata compatibility correction, regression tests and ATP-030 Chrome Sharesheet physical acceptance added. This exact head also includes the latest six-PR reconciliation. Chrome Sharesheet physical acceptance remains outstanding. |
| #96 | Selected FORMA motion system | `3a7d93a0cafae3f0461405be5bd263435d3ac2e0` | Run ID `52986304848` passed | Overlaps PR #90 in Study screens and PR #97 in 11 motion/SAF files. Combined lifecycle, visual and accessibility acceptance remains outstanding. |
| #97 | Optional SAF default output directory | `ef84d66a9dc8aabfbbaf8ea7c4ea0998232e9447` | Run ID `53073478159` passed | Overlaps PR #96 in 11 files; combined SAF grant lifecycle and physical-provider acceptance remain outstanding. |
| #98 | FORMA AI Unified Home pilot shell | `7e9d52e1c3fccd7554584b039b2cdb2539cb1a2b` | Run ID `53001021173` passed | Does not register a competing ACTION_SEND/text/plain receiver in its current manifest. Still overlaps PR #94 in MainActivity/Home integration and requires combined-tree review. |

### Integration and merge gates

- PR #90/#96 Study and Motion integration is complete in draft PR #100. The combined tree uses the shared FormaMotionProvider/rememberFormaMotionEnabled policy; exact-head CI #2044 passed. Galaxy A07/A33 reduced-motion, TalkBack, font-scale and observer-lifecycle acceptance remains outstanding.
- PR #96/#97 Motion/SAF integration is complete in draft PR #100; exact-head CI #2044 passed. Physical SAF provider and export lifecycle acceptance remains outstanding.
- PR #94 Research Online is merged into main; PR #98 FORMA AI Home is integrated in draft PR #100. MainActivity passes both live flags to resolveFormaPrimaryDestination, gives Research Online priority and restores AI Home on Back. FormaPrimaryDestinationTest now covers the combined share-arrival/Back sequence; combined CI #2044 passed. Chrome Sharesheet and external-search chooser acceptance remains unverified on Galaxy A07/A33; see ATP-030 and ATP-038–ATP-039.
- PR #93 exact-head CI #2043 passed on 119966cec40a48fb4abcc8e3e807d5b66df2e747, including real offline inference and native model-load cancellation regression tests. Galaxy A07/A33 model import, sustained inference, cancellation/reload, memory, thermal and stability acceptance remains outstanding (ATP-037).
- GitHub Dependency Review remains skipped until the repository dependency-graph prerequisite is enabled. A skipped prerequisite is not a pass.
- PR #91 and PR #92 are merged historical work; PR #95 was closed unmerged and replaced by the independent PR #98. No PR may be merged based solely on an individual green workflow while combined integration/device gates remain open.

### Next planned engineering batch

The next unimplemented FORMA Sheets parity item is **data validation and validation UI**. PR #100 now contains the pre-device Study/Motion/SAF/AI integration candidate and exact-head CI #2044 passed. Complete Galaxy A07/A33 physical acceptance before starting a fresh Sheets branch from updated main. Do not use stacked PRs. Keep unsupported workbook features explicitly preserved/rejected; do not claim Excel parity.

#### Exact-head CI reconciliation — 1 January 2027

The following open draft PR heads were refreshed and their latest returned Android CI workflow runs completed successfully. Each run includes successful Android build/test/emulator smoke test, OSV scan and dependency vulnerability review; the optional GitHub Dependency Review prerequisite was skipped for all six because repository dependency-graph configuration is unavailable. The skipped prerequisite is not counted as a pass.

| PR | Exact head | Android CI run |
|---|---|---|
| #90 | `ad20fc603c944f5760bbc40d8321ebc186c56ab7` | [#1793](https://github.com/sudo-love-me/FORMA/actions/runs/52986205932) |
| #93 | `2dd5bdc4ec3d92b879a3c0f3b65c2dc038fa61e5` | [#1872](https://github.com/sudo-love-me/FORMA/actions/runs/53082092387) |
| #94 | `03659a094a3d81dfc58453b8a62e8193c13e18b1` | [#1876](https://github.com/sudo-love-me/FORMA/actions/runs/53084658283) |
| #96 | `3a7d93a0cafae3f0461405be5bd263435d3ac2e0` | [#1796](https://github.com/sudo-love-me/FORMA/actions/runs/52986304848) |
| #97 | `ef84d66a9dc8aabfbbaf8ea7c4ea0998232e9447` | [#1850](https://github.com/sudo-love-me/FORMA/actions/runs/53073478159) |
| #98 | `7e9d52e1c3fccd7554584b039b2cdb2539cb1a2b` | [#1838](https://github.com/sudo-love-me/FORMA/actions/runs/53001021173) |

This is independent-branch CI evidence only. It does not constitute combined-tree integration, physical-device acceptance, or merge authorization. All six PRs remain open and draft.

PR #94 has a newer documentation-only task-register follow-up after its last verified feature head; the current exact commit and workflow state are recorded in the PR description. The prior passing run is not carried forward as verification for that newer commit.

## P0 governance blockers

- The active `Protect main` ruleset #30490710 currently requires zero approving reviews and conversation resolution, but has no required CI status contexts. The GitHub connection can read the ruleset but does not expose a ruleset-write action.
- GitHub Dependency Review is skipped because the repository dependency-graph prerequisite is disabled. This is not a pass.
- The root Gradle buildscript classpath is now represented by source-controlled `buildscript-gradle.lockfile`; CI regenerates it from current resolution, fails on drift, and OSV scans it alongside `app/gradle.lockfile` and `prototype-android/gradle.lockfile`. This coverage passed on PR #93 run #1872 (exact head `2dd5bdc4ec3d92b879a3c0f3b65c2dc038fa61e5`). It does not imply every build input is covered, and GitHub Dependency Review remains skipped until its repository dependency-graph prerequisite is enabled.
- Do not bypass the ruleset or mark skipped checks as successful. Required-check configuration and dependency-graph enablement need repository administration access not exposed by the current integration.

## Full pre-device integration reconciliation — 2 January 2027

- Draft PR #100 combines PR #90 Guided Study Path, PR #93 local inference prototype, PR #96 Motion, PR #97 Default Output Directory/SAF and PR #98 FORMA AI Home. PR #94 Research Online is already merged into the main baseline.
- **Exact integration head:** 102e3cdf8916e35aa9860a01c79160e8d5c3ca4b; **Android CI run #2044 passed**. Build, JVM/prototype tests, lint, emulator instrumentation, install/launch, real offline inference, OSV and dependency vulnerability review passed. Dependency Review prerequisite is skipped, not passed.
- **PR #93 exact head:** 119966cec40a48fb4abcc8e3e807d5b66df2e747; run #2043 passed, including the native model-load cancellation regression and real offline inference.
- **PR #97 exact head:** 8018ddcc575efbd267c0d5dc9765683294d5ba97; run #2036 passed, including SAF persistable grant contract tests.
- **Combined debug artifact:** forma-debug-apk, artifact ID 18450145919, from run #2044. It contains the FORMA app debug APK and prototype debug APK. Debug only; not production-signed.
- **Remaining:** physical acceptance on Galaxy A07 and A33, including SAF provider/grant lifecycle (ATP-024–ATP-029, ATP-036), Study/motion/accessibility (ATP-021, ATP-034–ATP-035), local inference (ATP-037), Research Online (ATP-030), and FORMA AI Home/external search (ATP-038–ATP-039).
- **Governance:** PRs #90/#93/#96/#97/#98/#99/#100 remain open/draft; PR #94 is merged in main. Main remains unchanged by this integration work. Production local-AI runtime/model selection remains unapproved.