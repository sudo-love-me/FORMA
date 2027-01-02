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

## Live PR reconciliation — 1 January 2027

**Current main:** 5698ee5e7cc099a26d50c661311099b81432956f. Main Android CI [run #1969](https://github.com/sudo-love-me/FORMA/actions/runs/53125399535) passed on this exact SHA. GitHub Dependency Review prerequisite is skipped because repository Dependency Graph configuration is unavailable; skipped is not a pass.

### Completed merges

| PR | Scope | Result |
|---|---|---|
| #89 | Five-source governance/product/engineering/security/quality baseline | Merged; documentation-only. |
| #92 | Offline local-AI synthetic benchmark harness | Merged after exact-head CI. Test-only; no production runtime or app behavior. |
| #94 | Research Online search handoff and bounded source inbox | Merged on 1 January 2027. Physical Chrome Sharesheet acceptance remains outstanding. |

### Remaining open draft PRs

| PR | Scope | Current head | Exact-head CI | Integration status |
|---|---|---|---|---|
| #90 | Guided Study Path | 4872b359dcd1cb9afa19ce2d7049335b39f83c87 | #1975 passed on exact head | Zero commits behind main after two-parent synchronization. Shares Study Studio files with #96. Physical acceptance pending. |
| #93 | Isolated llama.cpp Android prototype | 2dd5bdc4ec3d92b879a3c0f3b65c2dc038fa61e5 | #1872 passed on exact head | Native runtime, third-party licence/provenance, SBOM, memory/thermal/cancellation and device review remain. Prototype only; production AI not approved. |
| #96 | Selected FORMA motion system | 57d36ca677175776010dae9578372b637cd30018 | #1957 passed on exact head | Behind current main and not mergeable. Overlaps #90 Study Studio and #97 shared screens; combined tree required. |
| #97 | Optional SAF default output directory | Synchronized with current main; see live PR head | Exact-head CI required after latest SAF, safe-error and deferred-save continuation changes | Mainline Research Online behavior preserved. Grant cleanup fails closed for unknown references; raw provider errors are sanitized; first-export prompt resumes the initiating save. Physical acceptance ATP-024–ATP-029 pending. |
| #98 | FORMA AI Unified Home pilot shell | 099666a6a2d87952780f090e428456ae555bcbd0 | #1973 passed on exact head | Zero commits behind main and technically mergeable; still draft. Shared Home/MainActivity review with #97 and physical acceptance pending. |

### Integration and merge gates

- PR #90/#96 require one combined Study Studio/motion review. Replace PR #90's duplicate Study motion observer with PR #96's shared FormaMotionProvider when those branches are integrated, then verify reduced-motion behavior, observer lifecycle, study state and exact-head CI.
- PR #96/#97 share save/export and navigation surfaces, including MainActivity, Convert Studio, PDF Reader, Scan, Page Editing, Signature Studio and Backup Restore. Their separate green CI runs do not verify the combined tree.
- PR #97's latest SAF changes preserve read grants when encrypted browser/recent/collection references are unknown, avoid releasing grants while the default-output reference is unreadable, and sanitize provider exception messages. Exact-head CI is pending after the latest commit and mainline synchronization.
- PR #98 requires combined Home/MainActivity tests with Research Online and default-output routing; physical acceptance must cover Back order, lifecycle, theme/font scaling, external-search disclosure and no generation/network side effects.
- PR #93 remains an isolated evaluation branch. Licence/provenance, transitive dependency and SBOM review plus real-device memory, thermal, cancellation and stability evidence remain required before any production proposal.
- GitHub Dependency Review remains skipped until the repository dependency-graph prerequisite is enabled. A skipped prerequisite is not a pass.
- The active Protect main ruleset still lacks required CI status contexts. Do not bypass it. The available GitHub integration cannot write rulesets.
- Physical-device acceptance for applicable PRs remains Not Run on Samsung Galaxy A33/A07. Emulator success is not device evidence.

### Next engineering sequence

1. Complete PR #97 mainline synchronization and verify exact-head CI.
2. Reconcile PR #96 with PR #90 and #97 shared code without stacking branches or reverting Research Online.
3. Reconcile PR #98 with the resulting Home/MainActivity tree.
4. Keep PRs open and draft until exact-head CI, security review and applicable physical-device acceptance pass.
5. After these shared UI/file flows are integrated, proceed to the next independent Sheets parity task: data validation and validation UI. Do not claim Excel parity.

## P0 governance blockers

- The active `Protect main` ruleset #30490710 currently requires zero approving reviews and conversation resolution, but has no required CI status contexts. The GitHub connection can read the ruleset but does not expose a ruleset-write action.
- GitHub Dependency Review is skipped because the repository dependency-graph prerequisite is disabled. This is not a pass.
- The root Gradle buildscript classpath is now represented by source-controlled `buildscript-gradle.lockfile`; CI regenerates it from current resolution, fails on drift, and OSV scans it alongside `app/gradle.lockfile` and `prototype-android/gradle.lockfile`. This coverage passed on PR #93 run #1872 (exact head `2dd5bdc4ec3d92b879a3c0f3b65c2dc038fa61e5`). It does not imply every build input is covered, and GitHub Dependency Review remains skipped until its repository dependency-graph prerequisite is enabled.
- Do not bypass the ruleset or mark skipped checks as successful. Required-check configuration and dependency-graph enablement need repository administration access not exposed by the current integration.


### PR #97 — direct SAF import picker correction (2 January 2027)

- **Implementation head:** `37e7939b58854397e244508b1b67a2955c9a9c3c`.
- **Correction:** the explicit Files import action no longer requires a previously selected SAF folder-tree grant. It launches Android's `OpenMultipleDocuments` picker once SAF state restoration is complete; the system picker grants access to the documents the user selects. This avoids blocking file import behind an unrelated folder-browsing grant.
- **Regression coverage:** added an Android instrumentation contract test asserting the multi-document picker uses `ACTION_OPEN_DOCUMENT`, `CATEGORY_OPENABLE`, and the requested MIME type.
- **Verification:** a fresh exact-head Android CI run has not yet been returned for this head. Earlier green PR #97 runs do not verify this correction.
- **Outstanding:** PR #96/#97 combined-tree review and Galaxy A07/A33 SAF/provider acceptance remain open. PR remains draft; `main` is unchanged.


- **Follow-up:** corrected the actual Library Files `onImportDocuments` callback as well as the Settings import entry point; both now invoke the same SAF multi-document picker without requiring a folder-tree grant. A folder-tree grant remains relevant only to scoped folder browsing. The change is included in commit `082ebd27c04732cda6b8d47f89ec1527e1105ca9`.
