# FORMA — Outstanding Work Register

**Status date:** 31 December 2026  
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

| PR | Scope | Latest branch head after main sync | Latest sync CI | Reconciliation |
|---|---|---|---|---|
| #90 | Guided Study Path | `5280f21e283f9765360c72566affa0534153d2c2` | #1780 running | Overlaps PR #96 Study screens and PR #97 verification docs. Galaxy A07 acceptance reported; Galaxy A33 not established. |
| #91 | Local AI and controlled retrieval architecture; isolated synthetic You.com MCP POC | `dd18ac65eac8f22dc02ba5d133e695e7b024c7d6` before this source-index correction | #1781 running before this docs-only correction; new run required | POC developer-only and synthetic-data-only. Overlaps PR #93 Android CI and PR #97 architecture/security/traceability docs. |
| #93 | Isolated llama.cpp Android prototype | `bc579454af66c474a446cc37e8ec7013178d1651` | #1782 running | Code review found and corrected a close-vs-load lifecycle state race; added regression assertions. Emulator inference passes on prior head. Galaxy A07/A33 runtime, thermal, memory, cancellation and stability acceptance remains outstanding. |
| #94 | Research Online search handoff/source inbox | `7aeea07ecc4de1603ef1b6d725194c044a17ffad` | #1881 running | Canonical bounded ACTION_SEND/text/plain receiver; URI metadata compatibility correction and ATP-030 Chrome Sharesheet physical acceptance added. Exact-head CI pending. |
| #98 | FORMA AI Unified Home pilot shell | `7e9d52e1c3fccd7554584b039b2cdb2539cb1a2b` | #1868 passed | No ACTION_SEND/text/plain receiver is registered in its current manifest; it still overlaps PR #94 in MainActivity/Home integration and requires combined-tree review. |
| #96 | Selected FORMA motion system | `ba07d5b1b1a9afa8cc044771123929b63676de98` | #1785 running | Overlaps PR #97 in 12 files and PR #90 in Study screens. Physical visual/accessibility acceptance remains outstanding. |
| #97 | Optional SAF default output directory | `e1cacde274f8e7f2363ebce9950f2d082d133a2c` | Pending lookup after branch sync | Overlaps PR #96 in 12 files; combined integration and Galaxy A07/A33 SAF acceptance remain outstanding. |

### Integration and merge gates

- PR #90/#96 require combined Study-screen review; PR #96/#97 require combined review of their 12 shared files and one exact-head CI result.
- PR #91/#93 require combined Android CI workflow review and exact-head CI. PR #91/#97 share architecture, security/privacy, traceability and verification documents.
- PR #94 is the only current branch registering the Research Online ACTION_SEND/text/plain receiver. PR #98 does not register a competing Sharesheet receiver in its current manifest, but MainActivity/Home files overlap and require combined-tree review. Browser/provider acceptance remains blocked on ATP-030 physical-device testing; the parser correction is not proof of the original Chrome payload's exact cause.
- PR #93 and the SAF/motion PRs require consolidated Galaxy A07/A33 physical-device acceptance before their applicable merge gates can close.
- PR #92 was merged as isolated test-only work. No production AI runtime or retrieval provider was approved by that merge.

### Next planned engineering batch

The next unimplemented FORMA Sheets parity item is **data validation and validation UI**. Do not start a competing branch against `FormaSheetsScreen.kt` while PR #96 changes that screen. Complete PR #90/#96/#97 integration and acceptance first, then start a fresh Sheets branch from updated `main`. Do not use stacked PRs. Keep unsupported workbook features explicitly preserved/rejected; do not claim Excel parity.

### P0 governance blockers

- The active `Protect main` ruleset #30490710 currently requires zero approving reviews and conversation resolution, but has no required CI status contexts. The GitHub connection can read the ruleset but does not expose a ruleset-write action.
- GitHub Dependency Review is skipped because the repository dependency-graph prerequisite is disabled. This is not a pass.
- Resolved-dependency/SBOM coverage for Gradle plugins and buildscript dependencies outside `app/gradle.lockfile` remains incomplete.
- Do not bypass the ruleset or mark skipped checks as successful. Required-check configuration and dependency-graph enablement need repository administration access not exposed by the current integration.
