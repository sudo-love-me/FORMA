# FORMA — Outstanding Work Register

**Status date:** 1 January 2027  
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

**Current main:** `5698ee5e7cc099a26d50c661311099b81432956f` (merge of PR #94, Research Online search handoff and source inbox). Android CI run [#1969](https://github.com/sudo-love-me/FORMA/actions/runs/53125399535) passed its build/test/emulator-smoke job on this exact main SHA. The OSV scan, dependency-vulnerability review and GitHub Dependency Review prerequisite were all skipped on this push; none is counted as a pass.

### Completed merges since the previous snapshot

| PR | Scope | Main commit | Result |
|---|---|---|---|
| #94 | Research Online search handoff and source inbox | `5698ee5e7cc099a26d50c661311099b81432956f` | Squash-merged; exact main CI #1969 passed. Research source intake remains local, bounded and user-reviewed. |

PR #89 and PR #92 remain previously merged as recorded above. PR #94 is no longer an open PR and must not be counted as outstanding work.

### Current open PRs

| PR | Scope | Current head | Base | Latest exact-head CI evidence | Current gate |
|---|---|---|---|---|---|
| #90 | Guided Study Path | `ca55545595de2a0d9516d1fa156b2ce2a853d5e4` | Older main `fe4a061397ed4226e7cb1b1559e98459ad9f676c` | [#1998](https://github.com/sudo-love-me/FORMA/actions/runs/53138125938) running | Branch includes current main merge and motion-scale code-review correction; combined observer consolidation with #96 and physical acceptance remain open. |
| #93 | Isolated llama.cpp Android prototype | `2dd5bdc4ec3d92b879a3c0f3b65c2dc038fa61e5` | Older main `fe4a061397ed4226e7cb1b1559e98459ad9f676c` | [#1872](https://github.com/sudo-love-me/FORMA/actions/runs/53082092387) passed on this head | GitHub currently reports merge conflict against main. A07/A33 model import, inference, cancellation/reload, memory, thermal and stability acceptance remain open. Prototype only; no production runtime approval. |
| #96 | Selected FORMA motion system | `57d36ca677175776010dae9578372b637cd30018` | Older main `fe4a061397ed4226e7cb1b1559e98459ad9f676c` | [#1957](https://github.com/sudo-love-me/FORMA/actions/runs/53122593603) passed on this exact head | GitHub currently reports merge conflict. Overlaps #90 and #97; combined lifecycle, reduced-motion, visual/accessibility and SAF integration review required. |
| #97 | Optional SAF default output directory | `b2b73b900295dec176e1a926c9f375a7d4bd3f5c` | Older main `fe4a061397ed4226e7cb1b1559e98459ad9f676c` | [#1996](https://github.com/sudo-love-me/FORMA/actions/runs/53137816135) running | Branch includes current main merge; overlaps #96 in eleven files; combined-tree verification and A07/A33 SAF provider/grant acceptance remain open. |
| #98 | FORMA AI Unified Home pilot shell | `09d69294abe89ccd851e0b34388cef6e2e13bc30` | Current main `5698ee5e7cc099a26d50c661311099b81432956f` | [#1993](https://github.com/sudo-love-me/FORMA/actions/runs/53137696967) is running on this exact head; #1973 passed only on the preceding head | Research Online/AI destination arbitration is wired on the integrated branch; physical accessibility, theme/font-scale and lifecycle acceptance remains open. Generation remains disabled; no production AI runtime or network path. |

Prior exact-head runs #1872 (PR #93), #1957 (PR #96), #1975 (PR #90), #1973 (PR #98) and #1990 (PR #97) are historical evidence for the heads listed at the time. Following later #90/#97 branch sync and #98 chooser-status correction, current runs #1998, #1996 and #1993 are required; they are still running. The GitHub Dependency Review prerequisite was skipped and remains an assurance gap. Emulator/CI results are not physical-device acceptance.

### Integration and merge gates

- #90/#96: reconcile the overlapping Study Studio files. The guided workspace must consume the shared motion preference/provider rather than retain duplicate content observers. Verify observer cleanup, reduced-motion behavior, Back/navigation state, process recreation and accessibility in the combined tree.
- #96/#97: reconcile the eleven shared motion/SAF files, including `MainActivity.kt`, export launchers, SAF grant ownership and cancellation/failure paths. Run one CI workflow against the combined candidate and complete A07/A33 provider acceptance.
- #93: resolve the reported merge conflict against current main, then rerun exact-head CI. Keep llama.cpp isolated as an evaluation prototype; no production runtime/model approval is implied.
- #98: current exact-head CI #1993 is running after the chooser-status correction. Review the complete AI Home diff and ensure Study/Work context remains transient, bounded, local-only and excluded from external search. Complete ATP-026/ATP-031 physical-device checks before claiming user acceptance.
- #94 is merged. Its canonical ACTION_SEND/text/plain Research Online intake is now part of main; do not recreate a competing receiver in another PR.
- GitHub Dependency Review remains skipped until the repository dependency-graph prerequisite is enabled. The integration can read but cannot change the repository ruleset/dependency-graph settings. Do not bypass required controls or misreport skipped checks.

### Next engineering batch

The next product engineering priority remains **FORMA Sheets data validation and validation UI**, but do not start it while PR #96 still changes `FormaSheetsScreen.kt`. First complete the #90/#96/#97 integration sequence and its exact-head CI/device gates, and finish the independent #98 review. After those overlapping branches are resolved, create a fresh Sheets branch from then-current main. Preserve explicit rejection of unsupported workbook features; do not claim Excel Mobile parity.

### Governance and supply-chain blockers

- Active ruleset #30490710 has no required CI status contexts configured. The current GitHub integration exposes read access but no ruleset-write operation.
- GitHub Dependency Review is skipped because the repository dependency-graph prerequisite is not enabled.
- Root Gradle buildscript dependency locking and OSV coverage were added in the #93 workstream; retain all lockfiles and drift checks. This does not establish complete SBOM/plugin coverage.
- These repository-administration settings require owner action through GitHub's repository settings. No branch-protection bypass, ruleset weakening or paid service is authorized.
