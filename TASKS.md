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

## P1 — PDF-to-Word, Study Studio and default FORMA output directory (active priority)

- [ ] Verify PDF selection and analysis through the actual Convert Studio entry point, including generic-MIME providers, malformed, encrypted, scanned and oversized PDFs.
- [ ] Verify generated DOCX package integrity and export/read-back behavior; preserve source files on cancellation or provider failure.
- [ ] Verify Study Studio library/detail transitions, Light Mode contrast, study-set creation, notes, flashcards and encrypted persistence.
- [ ] Verify the first default-output-folder prompt occurs only after an explicit export action, not on Files navigation; verify SAF grant restoration, revocation, cancellation and export fallback.
- [ ] Run exact-head Android CI on PR #96 and PR #97 and reconcile overlapping source files before any merge consideration.
- [ ] Complete physical-device acceptance on Galaxy A07/A33; emulator success does not replace provider/device testing.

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

**Current main:** `fe4a061397ed4226e7cb1b1559e98459ad9f676c`. The merged foundation modules and the five-source governance baseline remain intact. The current repository has six open draft PRs: #90, #93, #94, #96, #97 and #98. PR #95 was closed as superseded by independent PR #98 after its stacked base was found to violate `CONTRIBUTING.md`.

### Completed merges

| PR | Scope | Merge commit | Result |
|---|---|---|---|
| #89 | Five-source governance/product/engineering/security/quality baseline and live TASKS reconciliation | `8c92b2d2e3901354b3daccaf69758505ed6e2b3b` | Merged; documentation baseline. |
| #92 | Offline local-AI synthetic benchmark harness | `d19c4406949bb4bf0e54528e6487ad6d2f6166d5` | Merged after exact-head CI #1775 passed; test-only, no production runtime or app behaviour. |
| #91 | Local-first AI and controlled-retrieval architecture; isolated synthetic You.com MCP POC | `fe4a061397ed4226e7cb1b1559e98459ad9f676c` | Merged after exact-head CI #1789 passed; architecture and developer-only synthetic POC, no production provider or Android network client. |

### Open PRs — current heads and exact-head CI

| PR | Scope | Current head | Exact-head CI | Integration / acceptance state |
|---|---|---|---|---|
| #90 | Guided Study Path | `ad20fc603c944f5760bbc40d8321ebc186c56ab7` | [#1793 passed](https://github.com/sudo-love-me/FORMA/actions/runs/52986205932) | Shares Study Studio implementation and physical test-plan files with PR #96. Founder-reported Galaxy A07 acceptance exists for limited cases; Galaxy A33 and full case-by-case evidence remain outstanding. |
| #93 | Isolated llama.cpp Android runtime prototype | `f2bc3dc57deecba26923898f6a95c80aed740e61` | [#1841 passed](https://github.com/sudo-love-me/FORMA/actions/runs/53001881329) on the documentation-inclusive exact head. | Fixed native-operation submission/close ordering with a tested single-thread queue policy and tightened duplicate-load admission. Exact-head verification/audit docs added. Physical Galaxy A07/A33 acceptance remains outstanding. Evaluation prototype only; production AI runtime is not approved. |
| #94 | Research Online search handoff and source inbox | `736e280dfb5e4efe69ade0c3ad46b6d02634b20f` | [#1829 passed](https://github.com/sudo-love-me/FORMA/actions/runs/52999778387) | Single MainActivity Sharesheet receiver, bounded untrusted-payload validation, preview/confirmation and session inbox. Verification log and traceability reconciled. Physical browser/share acceptance on Galaxy A07/A33 remains outstanding. |
| #96 | Selected FORMA motion system | `3a7d93a0cafae3f0461405be5bd263435d3ac2e0` | [#1796 passed](https://github.com/sudo-love-me/FORMA/actions/runs/52986304848) | Shares Study Studio files with PR #90 and eleven application/verification files with PR #97. Separate green runs do not verify the combined tree. Galaxy A07/A33 visual, reduced-motion, accessibility, orientation and compact-layout acceptance remains outstanding. |
| #97 | Optional SAF default output directory | `ca7d0e88f27d8516a2366307d8ccb89bfa019dfb` | [#1849 passed](https://github.com/sudo-love-me/FORMA/actions/runs/53070952310) on this exact head. | Shares eleven files with PR #96. The retry passed locked dependency verification, Android build, JVM tests, lint, emulator instrumentation, install/launch smoke, dependency vulnerability review and OSV scan. The optional Dependency Review prerequisite remains skipped. Combined integration and Galaxy A07/A33 provider/grant lifecycle acceptance (ATP-024–ATP-029) remain outstanding. |
| #98 | FORMA AI Unified Home pilot shell, independently rebased from current main | `7e9d52e1c3fccd7554584b039b2cdb2539cb1a2b` | [#1838 passed](https://github.com/sudo-love-me/FORMA/actions/runs/53001021173) on the current documentation-inclusive exact head. | Replaces the invalid stacked PR #95. Study/Work context remains transient; generation is disabled; external search uses explicit disclosure and Android handoff. Research Sharesheet import is not included. Physical-device acceptance remains outstanding. |

### Closed / superseded PR

- **PR #95** was closed unmerged after its base was found to target PR #94's feature branch, contrary to the no-stacked-PR rule in `CONTRIBUTING.md`. Its AI pilot changes were replayed onto a new branch based directly on current main and opened as draft PR #98. PR #94 remains an independent PR. No application work was intentionally discarded.

### Integration and merge gates

- **PR #90 / #96:** both change Study Studio screens and the physical test plan. Review the combined result and run exact-head CI after sequencing; do not treat their independent CI runs as combined verification.
- **PR #96 / #97:** eleven shared files include save/export call sites, `MainActivity.kt` and the physical-device test plan. Review the combined tree and run exact-head CI after sequencing.
- **PR #94 / #98:** both independently modify `MainActivity.kt` and `FormaHomeScreen.kt`. Keep both PRs based on main; after one is merged, update the other from current main, resolve the shared-file integration, and rerun exact-head CI. Do not stack PRs.
- **PR #93:** physical runtime acceptance on both target devices remains required.
- **PR #94:** browser Sharesheet acceptance on both target devices remains required.
- **PR #96 / #97:** physical visual, accessibility, SAF/provider and grant-lifecycle acceptance remains required on both target devices.
- **PR #98:** AI Home Study/Work context, accessibility, theme, font-scale and lifecycle acceptance remains required on both target devices.
- Latest exact-head Android CI: PR #90 #1793, PR #93 #1841, PR #94 #1829, PR #96 #1796, PR #97 #1849 and PR #98 #1838 passed on their listed exact heads. PR #97's latest documentation-inclusive head `ca7d0e88f27d8516a2366307d8ccb89bfa019dfb` passed run #1849. For each completed run, build/test/emulator, dependency vulnerability review and OSV scan passed. The optional GitHub Dependency Review prerequisite remains skipped because the repository dependency-graph prerequisite is disabled; skipped is not passed.
- The `Protect main` ruleset #30490710 still has no required CI status contexts configured. The current GitHub integration does not expose ruleset-write capability. Do not bypass this limitation or treat manually inspected checks as enforced branch protection.
- No PR has unresolved GitHub review threads or submitted reviews at this check. This does not replace founder acceptance or physical-device evidence.

### Next planned engineering batch

The next unimplemented FORMA Sheets parity item is **data validation and validation UI**. Do not start a competing branch against `FormaSheetsScreen.kt` while PR #96 changes that screen. Complete PR #90/#96 and PR #96/#97 integration and physical acceptance gates first, then create a fresh Sheets feature branch from updated main. PR #94/#98 also need their shared MainActivity/Home integration sequenced without stacking. Do not claim Excel Mobile parity; unsupported workbook features must continue to be preserved/rejected explicitly.

### P0 governance and supply-chain blockers

- Configure required CI status checks in ruleset #30490710 for `Build, test, and emulator smoke test` and `OSV dependency vulnerability scan`; current integration cannot write the ruleset.
- Enable GitHub dependency graph if available at no cost, then verify GitHub Dependency Review. Until enabled, the skipped job is not a pass.
- Add resolved-dependency/SBOM coverage for Gradle plugins and buildscript dependencies outside `app/gradle.lockfile`.
- Do not bypass branch protection, merge an unverified combined tree, or treat skipped checks as successful.

## Latest live reconciliation — 1 January 2027 (PR #97 continuation)

**Main:** `fe4a061397ed4226e7cb1b1559e98459ad9f676c`. No changes to main have been made.

### Live open draft PR heads and exact-head CI

| PR | Scope | Live head SHA | Exact-head Android CI |
|---|---|---|---|
| #90 | Guided Study Path | `ad20fc603c944f5760bbc40d8321ebc186c56ab7` | #1793 passed (run `52986205932`) |
| #93 | llama.cpp Android prototype | `2dd5bdc4ec3d92b879a3c0f3b65c2dc038fa61e5` | #1872 passed (run `53082092387`) |
| #94 | Research source contracts | `c248df661431bb8457ef2e8f7082b787bce35b60` | #1885 passed (run `53088152182`) |
| #96 | Motion system | `5c94212d933b7de5f9cc83388ed0fa9ffddff5d7` | #1930 passed (run `53097567919`) |
| #97 | SAF output directory / PDF-to-Word | `7de6fbe89ff30c2624e09d66e6dd2ec510f71738` | #1952 in progress (run `53117377153`) |
| #98 | AI pilot shell | `a2ddd80f18e5dc5739c553caff5a885cc0bb78f6` | #1883 passed (run `53086847431`) |

All six PRs are open and draft at the time of this reconciliation. The table records exact-head workflow state only; it does not establish combined-tree integration or physical-device acceptance. The Dependency Review prerequisite is skipped because repository dependency-graph configuration is not enabled; this is not a pass.

### PR #97 follow-up code review

Current head `7de6fbe89ff30c2624e09d66e6dd2ec510f71738` includes:
- Fail-closed gating while SAF permission state is restoring.
- Recovery file-picker launch gated by the same access policy.
- Existing text-note writes gated before opening the output stream.
- XLSX and DOCX export checks occur before expensive serialization/generation.
- Settings' Select Files action and SAF-browser file opening are gated.
- Legacy Device Storage opening explicitly checks optional Android All files access and explains that scoped SAF and Android picker workflows remain available without it.

Android CI #1951 ran on prior head `0fa3d51fc6eb0ec1a7ea1613f1da9a22351e1026`: build/JVM tests/lint and dependency vulnerability review/OSV passed, but instrumentation was cancelled when the branch advanced and emulator launch was skipped. It is not accepted as complete verification. Current exact-head Android CI #1952 is running; dependency vulnerability review and OSV scan passed, build/tests/lint and emulator checks remain pending/in progress.

### Integration gates and next work

- PR #90 and #96 share Study Studio implementation and test-plan files.
- PR #96 and #97 share 12 files, including MainActivity, Convert Studio, document tools and physical-device plan. Independent green runs do not verify the combined tree.
- PR #94 and #98 share MainActivity/Home integration points; sequence integration without stacking feature branches.
- Do not merge any of these PRs until shared-file integration, exact-head CI, security review and applicable physical-device acceptance are complete, and Prince explicitly authorizes the merge.
- PDF-to-Word's reported analysis-return-to-card symptom remains unresolved; diagnostic logging is non-PII and stage-based, but a successful physical-device DOCX workflow has not been accepted.
- Default SAF first-use flow, folder persistence/revocation and all file-action gates still require Galaxy A07/A33 provider testing.
- App-wide Light Theme contrast and Study Studio layout/functional acceptance remain incomplete; the semantic-color change currently covers only Sheets home.
- The optional Dependency Review job remains skipped; enable dependency graph if available at no cost and add required CI status contexts to the protected main ruleset when integration capability permits.

**No physical-device test has been marked passed by this reconciliation. No PR was merged, closed, or marked ready for review.**


## Latest live reconciliation — 1 January 2027 (PR #97 password-state correction)

**Main:** `fe4a061397ed4226e7cb1b1559e98459ad9f676c`. PR #97 compares as 198 commits ahead and 0 behind; main remains unchanged.

### PR #97 exact-head verification

- **Current PR head:** `e334c7b8325976d7e35f60c1008ee067cdd8d7dd`.
- **Android CI #1954:** run `53119022994` passed on this exact SHA.
- Passed: locked dependency verification, Android build, JVM tests, Android lint, emulator instrumentation tests, emulator boot, FORMA install/launch smoke test, dependency vulnerability review and OSV scan.
- The optional Dependency Review prerequisite remains skipped because repository dependency-graph configuration is not enabled; this is not a pass.
- Code-review correction clears the PDF password input and hides it in the analysis `finally` block after success, failure or cancellation. JVM immutable strings passed to PDFBox cannot be reliably zeroized; no secure-memory-erasure claim is made.
- PR remains open and draft; no merge or main-branch modification has occurred.

### Current integration evidence and blockers

- PR #96 head remains `5c94212d933b7de5f9cc83388ed0fa9ffddff5d7`; Android CI #1930 (run `53097567919`) passed on that exact head.
- PR #96 and #97 currently share 11 changed files: `BackupRestorePanel.kt`, `ConvertStudioScreen.kt`, `DocumentStudioPdfReader.kt`, `FormaDocumentTools.kt`, `FormaScanScreen.kt`, `ImageToPdfScreen.kt`, `MainActivity.kt`, `PageEditingStudioScreen.kt`, `PdfSignatureStudio.kt`, `PdfToWordScreen.kt`, and `docs/PHYSICAL_DEVICE_TEST_PLAN.md`.
- PR #90 and #96 also overlap Study Studio implementation; their combined tree remains unverified.
- Independent green CI runs do not verify the combined source tree. Do not merge any overlapping PR until the integrated tree has been reviewed and passed exact-head CI.
- PDF-to-Word physical acceptance remains outstanding: the reported analysis-return-to-card symptom has not been reproduced or conclusively diagnosed from repository evidence. Device acceptance must cover ordinary, encrypted, malformed and oversized PDFs, successful DOCX creation and verified export.
- Default SAF first-use onboarding, folder persistence, cancellation, revocation, provider compatibility and export destination behavior remain pending Galaxy A07/A33 device acceptance.
- App-wide Light Theme contrast and Study Studio visual/functional acceptance remain incomplete; the existing semantic-color correction covers only Sheets home.
- No physical-device test has been marked passed by this reconciliation. PRs remain draft; no merge or main-branch modification has occurred.
