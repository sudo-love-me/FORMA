# FORMA — Current Project Status

**Status date:** 2 January 2027  
**Current main commit:** `5698ee5e7cc099a26d50c661311099b81432956f`  
**Latest main CI:** #1969 — passed on this exact SHA  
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
| #56 | Isolated GridCraft Android build workflow | POC #10; Android CI #803 | Passed; evaluation only |

PR #70 merge commit is `04cd27204171b345f3191d5664eeca65855d1905`; post-merge run #1166 attempt 2 passed. PR #56 merge commit is `f99e520322168e0ddb3d37c89d64d981664b4380`; post-merge main run #1222 passed build, tests, lint, emulator and app launch. OSV and Dependency Review were skipped on that push. PR #72 merge commit is `698ef0b9e808715442c87196963cad96e55ae178`; post-merge run #1196 passed build, unit tests, lint, emulator boot, instrumentation tests and emulator launch. PR #73 exact-head run #1202 passed; PR #75 run #1211 passed; PR #76 run #1216 passed. PR #77 merge commit is `1f74ee1804e106596c65169dae230da3e737bc25`; exact-head run #1225 passed dependency verification, build, unit tests, lint, instrumentation tests, emulator boot and app launch, plus OSV. Post-merge main run #1226 passed build, unit tests, lint, emulator boot, instrumentation and app launch. OSV and Dependency Review were skipped on this push; the exact-head PR #77 OSV scan passed.

## Current draft PR verification

### PR #87 — Scan, Convert, Page Editing and Study Studio

- State: **Open / Draft / Unmerged**. Branch: `feature/scan-studio-workspace`.
- Latest application-code head with passing CI: `431f5f9b05b956610401b1746f7805a13f24d7d9`.
- Current branch head is documentation-only commit `54ba1a9fc01261a2855f65b0089a69feaf5fffdc`; its exact-head workflow is queued and is not yet claimed as passing.
- Android CI run [#52491264731](https://github.com/sudo-love-me/FORMA/actions/runs/52491264731) passed on this SHA.
- Passed jobs: dependency vulnerability review; OSV scan of `app/gradle.lockfile`; locked-dependency verification; Android build; JVM unit tests; Android lint; emulator boot and instrumentation; emulator installation and app-launch smoke test.
- The optional GitHub Dependency Review prerequisite was skipped because the repository Dependency Graph prerequisite / workflow opt-in is not enabled. This is not recorded as a completed Dependency Review scan.
- The exact-head `forma-debug-apk` artifact (Actions artifact ID `18131528995`) is available from run #52491264731. It is a debug APK for controlled physical-device acceptance, not a production-signed release. The APK SHA-256 is `0bb1d4bbab0e424f967485baa8393dd8828d5258c2810dae5c1c5d687c2e9c4e`.
- Convert Studio presents four consistent editorial cards: source selection, source analysis, output format, and review/save. All use semantic FORMA Material tokens, 18dp rounded corners, restrained outline borders, and numbered section labels. No conversion behavior was intentionally changed in the card refinement.
- Convert Studio extracts selectable text only; it does not claim OCR or reconstruction of layout, images, tables, charts or typography. Page Editing adds a bounded text note to a selected page and exports a separate PDF; it is not a movable annotation editor.
- Scan Studio, Study Studio, Convert Studio and Page Editing code remains in this draft implementation scope. The formal product boundary is unchanged: Study Studio has implementation traceability IDs STU-001 through STU-009; camera-based scanning and Page Editing's text-note operation do not have dedicated formal FRM IDs in the current requirements baseline. ID & Receipts remains deferred pending a founder-approved workflow definition.
- Physical-device acceptance on Samsung Galaxy A33 and Galaxy A07 remains **Not Run**. Required cases are ATP-021 (Study Studio), ATP-022 (Scan Studio), and ATP-023 (Convert Studio and Page Editing) in `docs/PHYSICAL_DEVICE_TEST_PLAN.md`.
- The PR remains open, draft and unmerged. No merge, main-branch modification or ready-for-review transition is authorized.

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

The optional GitHub Dependency Review job is skipped because the repository dependency-graph prerequisite is not enabled. OSV scans `app/gradle.lockfile`, `prototype-android/gradle.lockfile`, and the source-controlled `buildscript-gradle.lockfile`. Android CI regenerates the root buildscript lockfile from current Gradle resolution and compares it byte-for-byte with the committed file, failing on drift. Exact-head run #1868 passed this verification and all Android/prototype build, test, lint, emulator and offline inference checks. This covers the resolved root buildscript classpath represented by that lockfile; it does not make the skipped GitHub Dependency Review job a pass or establish physical-device acceptance.

## Product scope and limitations

- FORMA Sheets provides a workbook home/editor baseline, multi-sheet model, bounded formula engine/function catalogue, formatting controls, XLSX import/export, encrypted recovery and export read-back verification.
- Sheets is **not** full Excel Mobile parity. Data validation, merged cells, pivot tables, slicers, charts and several advanced OOXML features remain unimplemented; unsupported content is rejected rather than silently discarded.
- CSV uses strict UTF-8 decoding, bounded processing and spreadsheet formula-injection mitigation.
- PDF preview applies input-size, page-count and bitmap-memory bounds.
- Signature Studio supports password-protected PDF signing, masked/revealable password entry with background auto-mask, and distinct locally bundled Cursive and Dancing Script typefaces. Preview and export use the same typeface mapping; passwords are not persisted in signing drafts or logs.
- Study Studio is implemented on draft PR #87 as an offline/manual learning workspace: active recall, blank-page testing, Leitner spaced repetition, interleaved timed practice tests, Feynman explanations, concept maps/flow previews, and focus/break timers. Study content and learning progress are stored as AES-GCM ciphertext using the existing hardware-backed Android Keystore helper. The v1 study codec remains readable through a v2 migration path. Exact-head Android CI run #1395 passed on application commit `bcc978cd2842afc46608bbbf1e19ee9490d59dc1`; physical-device Keystore/UI acceptance remains outstanding. No AI generation, cloud sync, accounts, OCR or automatic document import are included.
- Study Studio's learning workspace uses FORMA semantic Material 3 tokens, a compact two-column selector, contextual descriptions and coordinated method transitions. Study library load failures now offer a safe retry; tappable study-set/flashcard surfaces expose button semantics, are disabled during persistence, and save/error feedback uses accessibility live regions. Removal wording now describes logical removal from the encrypted library without claiming secure erasure of storage remnants or backups. Study method and reveal transitions observe Android animator/transition scale settings and disable motion when system animations are disabled. Timer countdowns expose descriptive remaining-time semantics to screen readers. Persistence entry points reject overlapping saves before launching I/O, and load retries prevent duplicate concurrent reads. Blank-page recall compares the learner response with reference notes; Feynman shows saved/unsaved state and optional source-note comparison; reference visibility is isolated by mode. Concept-map preview and validation share one strict parser. Both focus and practice timers use monotonic elapsed-realtime deadlines to avoid cumulative countdown drift, recalculate remaining time when paused or leaving their mode, and retain in-memory-only semantics. Timed practice controls disable after expiry. No new learning method, cloud processing, AI generation or product scope is introduced. Android CI run #1395 passed on application commit `bcc978cd2842afc46608bbbf1e19ee9490d59dc1`; physical-device motion/accessibility acceptance remains outstanding.
- SAF folder browsing is read-only, uses persisted read grants and exact tree/document URI validation, and is merged. Real provider and permission-revocation behavior still requires physical-device testing.

## Physical-device validation

Samsung Galaxy A33 and Samsung Galaxy A07 acceptance tests remain **Not Run**. CI and emulator results are not physical-device evidence. The physical-device test plan is `docs/PHYSICAL_DEVICE_TEST_PLAN.md`.

## Legal and distribution boundaries

FORMA remains an independent, unincorporated open-source project. No SEC registration, BIR tax exemption, charitable/donee status, nonprofit entity, ownership allocation or corporate structure is claimed. Nonprofit-oriented legal preparation is research only. No filing, registration, payment, fundraising, paid service, production signing setup or production release has been initiated or authorized.


## Draft default output directory feature

Draft PR #97 on the isolated feature/default-output-directory branch implements the founder-approved optional SAF default output folder. Supported create-document dialogs and the backup-restore destination picker use Android's initial-location hint while retaining the user's filename/destination confirmation. The selected tree URI is encrypted with the existing Keystore-backed metadata helper and uses a scoped read/write grant. Settings can replace or clear it; missing grants fall back to the normal Android picker. This feature is separate from motion PR #96. Android CI #1716 passed against application-code SHA 0b65e1f66cca23329576e12f110af4d90429d9ba. Galaxy A07/A33 physical-device validation remains pending; no provider-wide compatibility claim is made.


## PR #97 first-export continuation correction — 1 January 2027

- The initiating generated-file save is now retained while the optional default-folder prompt is shown. Selecting a folder resumes that same save in Android's create-document picker with the selected folder as the initial location when supported.
- Not now, folder-picker cancellation, or folder-grant persistence failure resumes the same export using Android's normal save picker. The user does not need to tap Export a second time.
- If folder preferences are still loading, the normal save picker opens instead of silently dropping the action.
- The prompt and pending continuation share transient composition lifecycle. A configuration recreation dismisses the transient prompt rather than restoring a dialog without a resumable callback.
- Exact-head CI after this correction and the documentation update is required; physical ATP-024–ATP-029 remain Not Run.


## PR #90 — Guided Study Path exact-head verification and mainline reconciliation (1 January 2027)

- **Feature branch:** `feature/study-guided-learning-path`.
- **Pre-sync exact head:** `a5748f540b9c778fa860f12425be025f82402257`.
- **Android CI:** [run #1974](https://github.com/sudo-love-me/FORMA/actions/runs/53128274883) passed on the exact pre-sync head. Android build/test/emulator smoke, dependency vulnerability review and OSV scan passed. The optional GitHub Dependency Review prerequisite was skipped because repository Dependency Graph configuration is not enabled; skipped is not passed.
- **Debug artifact:** `forma-debug-apk`, artifact ID `18398275170`; verify APK SHA-256 before device installation.
- **Implementation:** six-stage guided learning path over existing Study Studio methods; learner-confirmed progression; session-only progress reset by study-set key; no new persistence, permissions, network, AI generation or dependencies. The Study motion settings observer now fails closed and guards registration/disposal failures.
- **Tests:** stage order, action metadata, one-step progression, idempotent completion and invalid progress boundaries are covered in `StudyStudioCodecTest`.
- **Integration:** the branch has been synchronized with current main `5698ee5e7cc099a26d50c661311099b81432956f` using a two-parent merge commit, preserving its original history. The only shared file with the mainline Research Online merge was the physical-device test plan; the mainline ATP-030 Research Online procedure was retained, and the Guided Study build header was updated. The PR remains open and draft.
- **Not established:** the synchronized merge commit has not yet completed exact-head CI. Physical-device acceptance on Galaxy A33 and A07 remains Not Run. PR #90 also shares Study Studio screens with PR #96; the combined motion-provider integration must be reviewed and tested before merge.
## Full pre-device integration status — 2 January 2027

- **Main baseline:** 5698ee5e7cc099a26d50c661311099b81432956f; main was not modified during this integration work.
- **Draft integration PR:** #100, branch integration/forma-pre-device-2027-01-02, application-code head 102e3cdf8916e35aa9860a01c79160e8d5c3ca4b.
- **Exact-head combined CI:** run #2044 passed Android build, JVM tests, lint, prototype/core verification, emulator instrumentation, app install/launch and real offline llama.cpp inference. OSV scan and dependency vulnerability review passed. The optional GitHub Dependency Review prerequisite was skipped by repository configuration; it is not counted as a pass.
- **Integrated feature work:** PR #90 Guided Study Path, PR #93 isolated local inference prototype, PR #96 Motion, PR #97 Default Output Directory/SAF, and PR #98 FORMA AI Home. PR #94 Research Online Sharesheet is already merged into the main baseline and is included in this combined tree.
- **Current source PR states:** #90, #93, #96, #97, #98 and documentation PR #99 remain open/draft; PR #100 remains open/draft. PR #94 is merged into the main baseline.
- **Combined debug artifact:** forma-debug-apk, artifact ID 18450145919, from run #2044. It contains the app debug APK and the prototype debug APK. Debug only; not production-signed.
- **Physical-device status:** Galaxy A07 and Galaxy A33 acceptance remains Not Run. Remaining acceptance cases are listed in docs/PHYSICAL_DEVICE_TEST_PLAN.md; emulator success is not device evidence.
- **Product boundary:** local inference remains an isolated prototype; production runtime/model selection and production AI integration are not approved. FORMA AI Home remains a pilot shell with local context and explicit external-search handoff, not a cloud or production generation feature.