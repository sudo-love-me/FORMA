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

- [x] Add required GitHub Actions status checks to active ruleset #30490710:
  - `Build, test, and emulator smoke test`
  - `OSV dependency vulnerability scan`
- [x] Enable GitHub Dependency Graph at no cost and verify the actual Dependency vulnerability review job. The separate conditional prerequisite guard remains skipped and is not counted as a pass.
- [x] Add resolved-dependency OSV coverage for `app/gradle.lockfile`, `prototype-android/gradle.lockfile` and the source-controlled `buildscript-gradle.lockfile`, including Android Gradle Plugin and Kotlin plugin classpath entries. Full CycloneDX SBOM generation and complete licence inventory remain separate assurance work.
- [x] Strict recent-document URI authority/path/control-character validation and display-name sanitization merged in PR #72.
- [x] Keep strict dependency verification, read-only workflow permissions, immutable action pins and no direct automated writes to `main` (PR #60 and subsequent CI).
- [x] Include Satisfy Apache-2.0 licence and copyright attribution in source and packaged app licence notices (PR #77).

- [ ] Do not bypass branch protections or merge a failing/unverified exact head.

The active Protect main ruleset #30490710 requires the Android build/test/emulator smoke check and OSV dependency vulnerability scan, with strict up-to-date enforcement. It also requires conversation resolution and retains the approved solo-maintainer governance settings. The repository Dependency Graph is enabled; actual dependency-vulnerability review passes. The separate prerequisite guard is conditionally skipped and is not the review scan.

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

| PR | Scope | Current head | Latest exact-head CI | Reconciliation |
|---|---|---|---|---|
| #90 | Guided Study Path | 122e6f07f05ac261a9cebb6eff93f2a818450bf6 | [#2018](https://github.com/sudo-love-me/FORMA/actions/runs/53254106228) passed | Combined with Motion in #100; physical progression, accessibility and lifecycle acceptance remains. |
| #93 | Isolated llama.cpp Android prototype | 119966cec40a48fb4abcc8e3e807d5b66df2e747 | [#2043](https://github.com/sudo-love-me/FORMA/actions/runs/53260595174) passed | Offline prototype inference and native cancellation regression verified; Galaxy A07/A33 runtime, thermal, memory and stability acceptance remains. |
| #96 | Selected FORMA motion system | ef2d671206ed9213ffe8449661ce966ab0502792 | [#2007](https://github.com/sudo-love-me/FORMA/actions/runs/53140686915) passed | Combined with Study and SAF in #100; physical accessibility and lifecycle acceptance remains. |
| #97 | SAF default output directory and Library import | 1a330b707c81ba8dce1fa255ec3f364f313416f9 | [#2085](https://github.com/sudo-love-me/FORMA/actions/runs/53266502873) passed on attempt 2 | Two-stage SAF source/destination copy, bounded stream, SHA-256 read-back, encrypted destination index and interruption status; physical provider acceptance remains. |
| #98 | FORMA AI Unified Home pilot shell | bffbaa015f07e607882276f2ff37f0a32fde1570 | [#2009](https://github.com/sudo-love-me/FORMA/actions/runs/53140884683) passed | Integrated in #100. Generation remains disabled; no production AI runtime/network path. |
| #99 | Live project-status documentation | 1a7995c5a37fbb967bf73cb6b5f8836ca66b4f86 | [#2046](https://github.com/sudo-love-me/FORMA/actions/runs/53260422529) passed | Documentation-only branch; keep status aligned with #97/#100. |
| #100 | Combined Study, Motion, SAF, Library import, local inference prototype and AI Home integration | `278ac3bd8eb52c0e7ad84a4d8b414f69f872d91a` | [#2095](https://github.com/sudo-love-me/FORMA/actions/runs/53269849597) passed on this exact head | Combined debug and unsigned release builds, debug/release lint, unit/instrumentation tests, emulator install/launch, real offline prototype inference, OSV and dependency vulnerability review passed. Physical Galaxy A07/A33 acceptance remains. |

### Integration and merge gates

- PR #90/#96 Study and Motion integration is complete in draft PR #100. Combined exact-head CI #2084 passed. Galaxy A07/A33 reduced-motion, TalkBack, font-scale and observer-lifecycle acceptance remains outstanding.
- PR #96/#97 Motion/SAF integration is complete in draft PR #100; exact-head CI #2084 passed. Physical SAF provider and export lifecycle acceptance remains outstanding.
- PR #94 Research Online is merged into main; PR #98 FORMA AI Home is integrated in draft PR #100. MainActivity destination arbitration and Back behavior passed combined run #2084. Chrome Sharesheet and external-search chooser acceptance remains unverified on Galaxy A07/A33; see ATP-030 and ATP-038–ATP-039.
- PR #93 exact-head CI #2043 passed on 119966cec40a48fb4abcc8e3e807d5b66df2e747, including real offline inference and native model-load cancellation regression tests. Galaxy A07/A33 model import, sustained inference, cancellation/reload, memory, thermal and stability acceptance remains outstanding (ATP-037).
- GitHub Dependency Graph is enabled. The actual dependency-vulnerability review job passed on PR #97 run #2085 and PR #100 run #2086; their separate prerequisite guards were skipped by condition.
- PR #91 and PR #92 are merged historical work; PR #95 was closed unmerged and replaced by independent PR #98. No PR may be merged based solely on an individual green workflow while physical-device acceptance remains open.

### Next planned engineering batch

No new feature branch is planned before first-release acceptance. The next step is physical acceptance of the current combined candidate on Galaxy A07 and A33. After device results, reconcile any defects and then obtain founder decisions on v1 scope, distribution and production signing. Do not start a new Sheets parity branch until this release-readiness gate is closed. Keep unsupported workbook features explicitly rejected/preserved; do not claim Excel parity.

## P0 governance and supply-chain status

- The active Protect main ruleset #30490710 now requires the Android build/test/emulator smoke check and OSV dependency vulnerability scan, with strict up-to-date enforcement.
- The repository Dependency Graph is enabled. The actual Dependency vulnerability review job passed on exact-head PR #97 run #2085 and PR #100 run #2086. The separate conditional prerequisite guard is skipped and is not counted as a pass.
- Source-controlled dependency locks and OSV coverage include the app lockfile, prototype lockfile and root buildscript/plugin classpath lockfile. This completes the resolved-dependency scan requirement. Full CycloneDX SBOM generation and complete licence inventory remain separate assurance work.
- Do not bypass branch protections, merge a failing/unverified exact head, or report skipped checks as successful.

## Current pre-device integration reconciliation — 2 January 2027

- **Main baseline:** `5698ee5e7cc099a26d50c661311099b81432956f`. Main remains unchanged.
- **Combined draft PR:** #100, branch `integration/forma-pre-device-2027-01-02`.
- **Verified application-code head:** `278ac3bd8eb52c0e7ad84a4d8b414f69f872d91a`; exact-head Android CI [#2095](https://github.com/sudo-love-me/FORMA/actions/runs/53269849597) passed.
- **Passed:** strict dependency verification; app debug and unsigned release builds; unit tests; debug/release lint; prototype-core verification; prototype Android build/lint; emulator instrumentation; FORMA install/launch; real offline llama.cpp inference; OSV scan and Dependency Review action.
- **Dependency Review:** actual action passed. The separate prerequisite guard was skipped by its configured condition and is not counted as a pass.
- **Provider reliability:** gallery/media provider cancellation propagates through CancellationSignal and coroutine cancellation; document metadata/open/read/share/save operations run off the UI thread. Bounded text/XLSX reads have explicit limits and regression tests.
- **Debug artifact:** `forma-debug-apk`, artifact ID `18454741294`, from run #2095. ZIP SHA-256 `953329a25c5c0d6257c69ac974d125f74c2279a2f0ecd9f63d636c0c64b12c08`. `app-debug.apk` SHA-256 `760cb9052272382b857c3ad212b2b8d9afa39e292d3ff9fbdf5e0b21be8ee061`; `prototype-android-debug.apk` SHA-256 `59fde3ceacae281c805287d7924d4892e2b4bcafded9d852c710d8b6b8ce4d4f`. Debug only; not production-signed; expires 16 January 2027.
- **Unsigned release build:** `:app:assembleRelease` and `:app:lintRelease` passed in CI. Production signing remains unconfigured.
- **Physical acceptance:** Galaxy A07/A33 tests remain Not Run. ATP-021–ATP-040 cover the integrated feature set.
- **Product boundary:** local inference remains an isolated prototype; production runtime/model selection and production AI integration are not approved. AI Home generation remains disabled.
- **Release blockers:** v1 scope, distribution channel, public privacy policy/contact, store permission declarations (if Play is chosen), package registration, production signing and support/store materials remain unresolved.
- **Governance:** PRs #90/#93/#96/#97/#98/#99/#100 remain open/draft; PR #94 is merged. No merge, close, ready-for-review transition or main modification was performed.


## First-release recommendation and live candidate — 2 January 2027

- **Recommended public version:** FORMA 1.0.0, conditional on all release gates and explicit founder authorization. Prepare 1.0.0-rc.1 only after integrated automated checks are green and the candidate is ready for physical acceptance; create rc.2 only if fixes require another candidate.
- **Approved v1 feature scope:** FORMA Files, FORMA Scan, FORMA PDF, FORMA Slides, FORMA Docs and Signature Studio. Other existing modules remain preserved but are not 1.0.0 feature commitments unless the founder changes scope.
- **Primary distribution route:** signed APK through GitHub Releases. No signing credential creation, tag, publication or distribution is authorized by the recommendation.
- **Release plan:** `docs/RELEASE_PLAN_1.0.0.md`; detailed gate status remains in `docs/RELEASE_READINESS.md`.
- **PR #100 current head:** `144ffec13f1517ac5f7869b9ebf48860d1c33526` on `integration/forma-pre-device-2027-01-02`; `main` baseline remains `5698ee5e7cc099a26d50c661311099b81432956f`.
- **Exact-head CI #2098:** in progress when recorded. OSV and actual dependency-vulnerability review jobs passed; Android build/test/emulator job was still running. No full-run pass is claimed.
- **Next engineering priority:** finish exact-head CI, reconcile release scope against actual module navigation/build outputs, close supported-workflow and security/reliability defects, refresh traceability/release gates and prepare the candidate artifact for physical acceptance.
- **Physical acceptance:** Galaxy A07/A33 remains Not Run; only the founder can perform the physical-device checks. Do not request release approval before this phase is complete.
- **Governance:** keep PR #100 open/draft and do not merge or change `main` without explicit authorization.


## PDF-to-Word hardening and physical-candidate preparation — 2 January 2027

- [x] Correct PDF-to-Word coroutine cancellation handling in analysis, DOCX save verification and DOCX generation handlers.
- [x] Add pre-allocation DOCX XML size estimation to reject newline/markup amplification before paragraph splitting and XML StringBuilder allocation.
- [x] Add JVM regression tests for writer boundaries, XML size estimation and newline-driven output expansion.
- [x] Change the PDF-to-Word instrumentation test to call the production `saveAndVerifyDocx` implementation.
- [ ] Verify full Android CI on the final documentation-inclusive PR #100 head; earlier intermediate runs were cancelled when later commits superseded them.
- [ ] Complete physical acceptance on Galaxy A07 and A33 using the artifact from the latest successful exact-head CI run.


## 1.0.0-rc.1 release engineering update — 2 January 2027

- [x] Select six-module core scope: Files, Scan, PDF, Slides, Docs and Signature Studio; preserve excluded roadmap modules.
- [x] Add GitHub/Notion release plan and physical acceptance gates.
- [x] Fix PDF-to-Word coroutine cancellation propagation and bounded DOCX XML expansion.
- [x] Ensure PDF-to-Word password input is masked and cleared on app background.
- [x] Verify exact code head 81d14e1232eeed0970ba8ff21472e13ec6b2a603 with Android CI run #2109.
- [x] Set internal candidate metadata to 1.0.0-rc.1 / versionCode 1000001.
- [x] Add regular-app APK SHA-256 artifact generation and separate it from the prototype APK.
- [x] Add a standard-library Gradle lockfile/POM-based CycloneDX component inventory and license report generator with unit tests.
- [ ] Inspect the exact-head CI SBOM/license artifact and manually disposition all unresolved app-runtime license entries.
- [ ] Pass final exact-head CI for the documentation/build-metadata/SBOM batch.
- [ ] Complete physical acceptance on Samsung Galaxy A07 and A33.
- [ ] Resolve production signing-key custody, Android developer-verification registration/fee, public privacy contact and final release notes before public publication.


## RC.1 supply-chain review — 2 January 2027

- [x] Generate CycloneDX 1.6 component inventory and license report in Android CI.
- [x] Inspect exact-head run #2111 artifacts and independently verify the APK checksum and GitHub artifact ZIP digests.
- [x] Inspect the Android instrumentation report: 45 tests, 0 failures, 0 errors, 0 skipped.
- [x] Manually verify the two regular-app runtime dependencies whose license metadata was unresolved by the generator; evidence is recorded in `docs/DEPENDENCY_LICENSE_REVIEW.md`.
- [x] Refresh official Android developer-verification guidance, including the limited 50-device/no-fee path and Philippines identity-document requirements.
- [ ] Pass CI on the final documentation-inclusive PR #100 head after this documentation batch.
- [ ] Inspect the new exact-head SBOM/APK artifacts and confirm their run metadata matches the live PR head.
- [ ] Complete physical acceptance on Samsung Galaxy A07 and A33.
- [ ] Resolve founder-owned production signing custody, developer registration/distribution path, public privacy contact and final release notes before public publication.


## Founder-approved in-app update experience — 2 January 2027

- [x] Adopt and document the Settings → Check for Updates design, immediately above About FORMA.
- [x] Add installed/latest stable version display, release-note sections, animated manual check and last-checked timestamp.
- [x] Add opt-out automatic checks (default ON; checks when this screen is opened after the 24-hour interval).
- [x] Add bounded private APK download, SHA-256 validation, package/version/signing-certificate checks and Android installer handoff without opening a browser.
- [x] Add unit tests for semantic version comparison, malformed/oversized versions, release-note parsing and SHA-256 comparison.
- [x] Add `docs/IN_APP_UPDATE_DESIGN.md`, UPDATE-001 traceability and ATP-041 physical acceptance.
- [ ] Pass Android CI on the final documentation-inclusive PR #100 head and inspect the exact run's test/build/security results.
- [ ] Test the updater's stable-release metadata contract with a controlled signed test release.
- [ ] Complete ATP-041 on Galaxy A07 and A33 using APKs signed by the same controlled signing identity.
- [ ] Establish protected production signing-key custody and the stable GitHub Release APK/digest publishing workflow before public update installation can be enabled.

## Update data preservation and animation — 2 January 2027

- [x] Inspect actual persistence architecture; correct the unsupported Room/SQLite assumption.
- [x] Document in-place update preservation requirements, signing/package/version invariants and backup limitations.
- [x] Add ATP-042 for byte-for-byte document, draft, settings, collection and SAF preservation on Galaxy A07/A33.
- [x] Specify truthful segmented Download → Verify → Ready-to-install animation and reduced-motion behavior.
- [x] Harden TextDraftStore, EditorDraftStore and RecentDocumentStore so legacy sources are retained until verified encrypted replacement.
- [x] Prevent recent/starred writes from overwriting unreadable encrypted metadata.
- [x] Implement the segmented phase animation and reduced-motion behavior in FormaUpdateScreen.
- [x] Add Android instrumentation tests through production draft-store entry points for unreadable ciphertext, injected crypto/Keystore read failures, empty-autosave retention and failed SharedPreferences commits.
- [ ] Add skipped-version migration regression tests and run ATP-041/042 on physical devices.
- [ ] Pass exact-head CI after the implementation/documentation batch.
- [ ] Complete ATP-041 and ATP-042 on Galaxy A07 and A33 with same-signer controlled update APKs.

## Update data preservation and animation — implementation follow-up — 2 January 2027

- [x] Retain legacy Text draft data when encryption, decryption or preference commit fails.
- [x] Retain legacy CSV, Slides, recent-file and starred metadata until encrypted replacements are committed and read-back verified.
- [x] Prevent new recent/starred writes from overwriting unreadable encrypted metadata or un-migrated legacy sources.
- [x] Add regression tests for the migration-source deletion policy.
- [x] Implement segmented Download / Verify / Ready progress phases using real download bytes only.
- [x] Respect Android's animator setting by removing animated progress transitions and indeterminate spinner motion when animations are disabled.
- [x] Add Android instrumentation tests through production draft-store entry points for unreadable ciphertext, injected crypto/Keystore read failures, empty-autosave retention and failed SharedPreferences commits.
- [ ] Pass exact-head CI and inspect the exact run.
- [ ] Complete ATP-041 and ATP-042 on Galaxy A07 and A33 using controlled same-signer APKs.

## Update assurance documentation

- [x] Consolidate in-app update, security, data-preservation, migration, threat, test and release requirements into docs/UPDATE_AND_DATA_PRESERVATION_ASSURANCE_CASE.md.
- [x] Cross-link the approved update design and preservation policy to the canonical assurance case.
- [x] Add update-specific acceptance supplement and evidence semantics to traceability and physical-device documentation.
- [ ] Run and inspect exact-head CI for the final docs-inclusive PR #100 SHA.
- [x] Add Android instrumentation failure injection for draft-store crypto reads and SharedPreferences commits.
- [ ] Complete ATP-041 and ATP-042 on Galaxy A07/A33 using controlled same-signer APKs.
- [ ] Complete production signing custody, release workflow and founder release approval gates.

- [x] Correct four missing Kotlin return statements in TextDraftStore and EditorDraftStore after compiler evidence from run #2144.
- [ ] Confirm exact-head CI #2147 passes on 951915305e324c6b184776fa96ea1c7726d4a0ac; do not rely on earlier runs.


## Draft overwrite guard and failure-injection follow-up — 2 January 2027

- [x] Refuse to replace existing encrypted Text, CSV and Slides/presentation drafts when authentication, decoding or validation of the existing ciphertext fails.
- [x] Prevent empty text autosave from clearing an unreadable encrypted recovery record.
- [x] Add deterministic instrumentation coverage for unreadable ciphertext, injected crypto-read failure and failed SharedPreferences commit; assert the old encrypted/legacy recovery source remains.
- [x] Add pure policy tests for absent, valid, corrupt, blank and throwing encrypted-value validation.
- [ ] Pass Android CI on the final exact PR #100 head and inspect JVM/instrumentation reports.
- [ ] Add skipped-version and concurrent save/migration/clear regression coverage.
- [ ] Complete ATP-041/042 on Galaxy A07 and A33 with controlled same-signer update APKs.
