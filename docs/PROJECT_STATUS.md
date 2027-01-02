# Live engineering status — 3 January 2027

- **Repository / PR:** sudo-love-me/FORMA, PR [#100](https://github.com/sudo-love-me/FORMA/pull/100), open and draft; branch `integration/forma-pre-device-2027-01-02`, base `main`.
- **Exact current PR head:** `fe33e39017262e7a21325e70841e28eea3aa09b2`. Base SHA: `5698ee5e7cc099a26d50c661311099b81432956f`. PR remains mergeable; no merge or main-branch change occurred.
- **Hardware-backed capability probe:** dedicated temporary Android Keystore alias is used and deleted in a `finally` block. The probe no longer creates or modifies the production app-data encryption key. A regression test asserts the probe alias is absent before and after the capability check.
- **Updater cancellation gap:** the approved design required a cancellable APK download. The screen now exposes **Cancel download** during transfer and **Cancel verification** during APK checks, routes cancellation through the coroutine, resets phase state and reports that no update was installed. The repository's cancellation-aware streaming path removes incomplete temporary APKs.
- **Latest completed exact-head CI:** Android CI [#2185](https://github.com/sudo-love-me/FORMA/actions/runs/53314274915) passed on prior application head `6ef614d527024bdcbae9105c8e4eb4f8e43bbd59`. That pass verifies the Keystore probe change, not the subsequent explicit-cancellation code or documentation commits.
- **Current candidate CI:** Not yet returned for `fe33e39017262e7a21325e70841e28eea3aa09b2`. Do not treat run #2185 as exact-head evidence for this later candidate.
- **CI artifacts from run #2185:** instrumentation reports ID `18471684199`; debug APK ID `18472604887`; launch diagnostics ID `18473161394`; dependency inventory ID `18473231196`; buildscript lockfile ID `18470974372`. Artifact contents and APK digest have not been independently inspected in this status update.
- **Physical acceptance:** ATP-041 (updater) and ATP-042 (data preservation), plus other device scenarios in `docs/PHYSICAL_DEVICE_TEST_PLAN.md`, remain Not Run on Galaxy A07 and Galaxy A33. Emulator results are not physical-device evidence.
- **Release status:** PR remains draft and unmerged. Production signing credentials, same-signer controlled update pair, production-signed APK, release tag and public release remain unavailable/not authorized. No release action was taken.
- **Next safe stage:** complete exact-head CI, review any failures, and continue source/evidence reconciliation. Stop before merge, production signing, publication or any physical-device pass claim.

**Last updated:** 2027-01-03 00:16 +08:00  
**Modification log:** 2027-01-03 00:16 +08:00 — refreshed PR head; recorded explicit updater cancellation implementation and its pending exact-head CI; retained physical/release gates.
---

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

## Current open draft PR verification

| PR | Scope | Current head / exact-head CI | State |
|---|---|---|---|
| #90 | Guided Study Path | 122e6f07f05ac261a9cebb6eff93f2a818450bf6 — run #2018 passed | Open / Draft |
| #93 | Isolated llama.cpp Android prototype | 119966cec40a48fb4abcc8e3e807d5b66df2e747 — run #2043 passed | Open / Draft |
| #96 | Selected FORMA motion system | ef2d671206ed9213ffe8449661ce966ab0502792 — run #2007 passed | Open / Draft |
| #97 | SAF default output directory and Library import | 1a330b707c81ba8dce1fa255ec3f364f313416f9 — run #2085 passed on attempt 2 | Open / Draft |
| #98 | FORMA AI Unified Home pilot shell | bffbaa015f07e607882276f2ff37f0a32fde1570 — run #2009 passed | Open / Draft |
| #99 | Live project-status documentation | 1a7995c5a37fbb967bf73cb6b5f8836ca66b4f86 — run #2046 passed | Open / Draft |
| #100 | Combined Study, Motion, SAF, Library import, local inference prototype and AI Home integration | `278ac3bd8eb52c0e7ad84a4d8b414f69f872d91a` | [#2095](https://github.com/sudo-love-me/FORMA/actions/runs/53269849597) passed | Combined debug/unsigned release build, debug/release lint, unit/instrumentation tests, emulator launch, offline prototype inference, OSV and Dependency Review passed; A07/A33 physical acceptance remains |

PR #94 Research Online is merged into main. PR #87 Study Studio is also merged; its historical device acceptance remains in ATP-021–ATP-023. All current feature/integration PRs remain draft and unmerged.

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

The active Protect main ruleset #30490710 now requires **Build, test, and emulator smoke test** and **OSV dependency vulnerability scan**, with strict up-to-date enforcement. These are enforced merge gates.

The GitHub Dependency Review action is enabled for pull requests: its actual job passed on combined PR #100 run #2095. The separate prerequisite guard was skipped by its configured condition because the prerequisites were enabled; skipped is not a pass. OSV scans `app/gradle.lockfile`, `prototype-android/gradle.lockfile`, and the source-controlled `buildscript-gradle.lockfile`. Android CI regenerates the root buildscript lockfile from current Gradle resolution and compares it byte-for-byte with the committed file, failing on drift. Full CycloneDX SBOM generation and complete licence inventory remain separate assurance work.

## Product scope and limitations

- FORMA Sheets provides a workbook home/editor baseline, multi-sheet model, bounded formula engine/function catalogue, formatting controls, XLSX import/export, encrypted recovery and export read-back verification.
- Sheets is **not** full Excel Mobile parity. Data validation, merged cells, pivot tables, slicers, charts and several advanced OOXML features remain unimplemented; unsupported content is rejected rather than silently discarded.
- CSV uses strict UTF-8 decoding, bounded processing and spreadsheet formula-injection mitigation.
- PDF preview applies input-size, page-count and bitmap-memory bounds.
- Signature Studio supports password-protected PDF signing, masked/revealable password entry with background auto-mask, and distinct locally bundled Cursive and Dancing Script typefaces. Preview and export use the same typeface mapping; passwords are not persisted in signing drafts or logs.
- Study Studio is merged in PR #87 as an offline/manual learning workspace: active recall, blank-page testing, Leitner spaced repetition, interleaved timed practice tests, Feynman explanations, concept maps/flow previews, and focus/break timers. Study content and learning progress are stored as AES-GCM ciphertext using the existing hardware-backed Android Keystore helper. The v1 study codec remains readable through a v2 migration path. Exact-head Android CI run #1395 passed on application commit `bcc978cd2842afc46608bbbf1e19ee9490d59dc1`; physical-device Keystore/UI acceptance remains outstanding. No AI generation, cloud sync, accounts, OCR or automatic document import are included.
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
## Current pre-device integration status — 2 January 2027

- **Main baseline:** `5698ee5e7cc099a26d50c661311099b81432956f`; unchanged.
- **Combined draft PR:** #100, branch `integration/forma-pre-device-2027-01-02`, application-code head `278ac3bd8eb52c0e7ad84a4d8b414f69f872d91a`.
- **Exact-head CI:** [run #2095](https://github.com/sudo-love-me/FORMA/actions/runs/53269849597) passed on that exact SHA.
- **Passed:** strict dependency verification; app debug and unsigned release variant builds; unit tests; debug/release lint; prototype-core and prototype Android build/lint; Android instrumentation; FORMA emulator install/launch; real offline llama.cpp inference; OSV scan and Dependency Review action.
- **Skipped:** the separate Dependency Review prerequisite guard; the actual Dependency Review action ran and passed. The skipped guard is not counted as a pass.
- **Provider I/O hardening:** provider metadata/open/read/share/save operations moved off the UI thread; gallery query and thumbnail cancellation propagates to Android provider CancellationSignals; bounded document input helper and boundary/interruption tests added.
- **Debug artifact:** `forma-debug-apk` ID `18454741294`; ZIP SHA-256 `953329a25c5c0d6257c69ac974d125f74c2279a2f0ecd9f63d636c0c64b12c08`; regular app APK SHA-256 `760cb9052272382b857c3ad212b2b8d9afa39e292d3ff9fbdf5e0b21be8ee061`. Artifact expires 16 January 2027; debug only, not production-signed.
- **Release variant:** regular app unsigned release build and release lint passed; no production signing key or signed release artifact exists.
- **Physical acceptance:** Galaxy A07 and A33 tests remain Not Run. ATP-021–ATP-040 remain the manual acceptance baseline.
- **Product boundaries:** local inference is an isolated prototype; production runtime/model selection remains unapproved. AI Home generation remains disabled.
- **Release blockers:** final v1 scope, distribution channel, public privacy policy/contact, store permission declarations (if Play is chosen), package registration, production signing and support/store assets.
- **Governance:** PRs #90/#93/#96/#97/#98/#99/#100 remain open/draft; PR #94 and PR #87 are merged. No merge, ready-for-review transition or main modification occurred.


## FORMA 1.0.0 release recommendation and current candidate — 2 January 2027

- **Release recommendation:** use FORMA 1.0.0 as the first public stable version only after all technical and physical-device gates pass and the founder explicitly authorizes publication. Candidate naming: 1.0.0-rc.1, then rc.2 only if a correction is needed.
- **Founder-selected first-release scope:** FORMA Files, FORMA Scan, FORMA PDF, FORMA Slides, FORMA Docs and Signature Studio. Study, Sheets, AI Home, local inference prototype, Image Studio and Vector Studio are not additional 1.0.0 feature commitments; existing work is preserved.
- **Primary distribution route:** signed APK through GitHub Releases. This does not authorize publishing, production signing, creating credentials or a release tag.
- **Release plan:** [docs/RELEASE_PLAN_1.0.0.md](RELEASE_PLAN_1.0.0.md).
- **Current PR #100 head:** `144ffec13f1517ac5f7869b9ebf48860d1c33526` on `integration/forma-pre-device-2027-01-02`; base `main` remains `5698ee5e7cc099a26d50c661311099b81432956f`.
- **Exact-head Android CI:** run [#2098](https://github.com/sudo-love-me/FORMA/actions/runs/53274584710) was in progress when this status entry was prepared. OSV and the actual dependency-vulnerability review jobs had passed; the main Android build/test/emulator job was still running. Do not claim full CI success until the run completes successfully.
- **Physical-device acceptance:** Not Run on Galaxy A07 and Galaxy A33. Emulator/CI is not physical-device evidence.
- **Release readiness:** no production signing key, signed production APK, release tag or public release exists. Known release gates include device acceptance, exact-head CI, supported workflow acceptance, dependency/licence inventory, privacy/contact publication decisions and artifact provenance.
- **Governance:** PR #100 remains open and draft. No merge, ready-for-review transition or main modification has occurred.


## PDF-to-Word release-readiness review — 2 January 2027

- **Code candidate reviewed:** `70705c5a8191b93d1180c2e676a08ad9cf4ecb12` on PR #100.
- **Correction implemented:** PDF-to-Word UI coroutine handlers rethrow cancellation rather than swallowing it as an ordinary conversion/save failure.
- **Resource-bound correction:** DOCX generation estimates uncompressed XML expansion before allocating/splitting paragraphs. Newline-heavy extracted text is rejected before potentially large intermediate allocations; output remains subject to the 10 MiB generated-file cap.
- **Regression coverage:** actual `saveAndVerifyDocx` is now exercised by the instrumentation test; JVM tests cover bounded writer limits, valid ASCII XML size accounting and newline-driven expansion rejection.
- **CI:** Android CI #2106 was pending on the code candidate when this record was prepared. Intermediate runs on superseded commits were cancelled by the workflow's same-branch concurrency policy. No full pass is claimed for the final documentation-inclusive head; its own run must complete.
- **Physical acceptance:** Galaxy A07/A33 remain Not Run. The test plan now requires the debug artifact from the latest successful exact-head run, not the historical #2095 artifact.


## First-release candidate update — 2 January 2027

The recommended first stable version remains **FORMA 1.0.0**. The current internal acceptance candidate is **1.0.0-rc.1** (Android versionCode **1000001**) on PR #100; it is debug-signed and is not a production release.

Exact-head CI run #2109 passed on code head 81d14e1232eeed0970ba8ff21472e13ec6b2a603, including dependency verification, Android debug/unsigned-release builds, JVM unit tests, lint, emulator instrumentation, app install/launch, OSV, Dependency Review and isolated offline-prototype inference. The next candidate commit adds release-candidate metadata, APK checksum generation and a lockfile-derived CycloneDX/license inventory; its own exact-head CI must pass before the artifact is used for physical acceptance.

The selected delivery route is GitHub Releases with a signed APK, but Android developer-verification expansion during 2027 may affect broad sideload installability. The free limited-distribution account is capped at 50 devices; a full distribution account has a $25 fee. No account, package registration, production signing key, fee or public release has been created/authorized. Physical acceptance on Galaxy A07 and A33 remains Not Run.


## RC.1 exact-head verification and dependency review — 2 January 2027

- **PR #100 head verified:** `7d41a32fb1d0a40868fa4379349ed485917f8383`; Android CI [#2111](https://github.com/sudo-love-me/FORMA/actions/runs/53278001890) passed on this exact head.
- **Passed:** strict Gradle dependency verification; regular app debug and unsigned release builds; JVM tests; Android lint; Python dependency-inventory tests; APK checksum generation; CycloneDX/license inventory generation; emulator boot; 45 Android instrumentation tests (0 failures/errors/skips); app install/launch; separate offline prototype inference; OSV; actual Dependency Review.
- **Skipped:** conditional Dependency Review prerequisite guard only. The actual Dependency Review job passed.
- **Artifacts:** `forma-debug-apk` ID `18457518862`, ZIP digest `12772402166ac4ff3a6f38b90b959b4ecf7b948be6a4ed3cc6250fa9d3b4ab5c`; contained APK SHA-256 `2972908d447aee30e0d274b6b39b5599115a815fcaf11f54e0e694ce52efcd6e`. `forma-dependency-inventory` ID `18458535668`, digest `ed7d83771a783740d8e896e1bc9676feb5d1345b740f8ea20a74630cc36c557f`.
- **Dependency review:** 297 components; 127 release-runtime. The 125 POM-declared and 2 manually upstream-verified runtime license dispositions are documented in `docs/DEPENDENCY_LICENSE_REVIEW.md`. The 46 artifact-only/unresolved optional/excluded entries remain outside the regular app release-runtime scope.
- **Release candidate:** `1.0.0-rc.1`, versionCode `1000001`, application ID `org.forma.app`; debug acceptance artifact only.
- **Physical acceptance:** Galaxy A07/A33 remain Not Run. Run #2111 is not evidence for any subsequent PR commit; this documentation follow-up requires its own exact-head CI.


## RC.1 exact-head verification and dependency review — 2 January 2027

- **PR #100 code/documentation head verified by run #2111:** `7d41a32fb1d0a40868fa4379349ed485917f8383`; Android CI [#2111](https://github.com/sudo-love-me/FORMA/actions/runs/53278001890) passed on that exact head.
- **Passed:** strict Gradle dependency verification; regular app debug and unsigned release builds; JVM tests; Android lint; Python dependency-inventory tests; APK checksum generation; CycloneDX/license inventory generation; emulator boot; 45 Android instrumentation tests (0 failures/errors/skips); app install/launch; separate offline prototype inference; OSV; actual Dependency Review.
- **Skipped:** conditional Dependency Review prerequisite guard only. The actual Dependency Review job passed.
- **Artifacts:** `forma-debug-apk` ID `18457518862`, ZIP digest `12772402166ac4ff3a6f38b90b959b4ecf7b948be6a4ed3cc6250fa9d3b4ab5c`; contained APK SHA-256 `2972908d447aee30e0d274b6b39b5599115a815fcaf11f54e0e694ce52efcd6e`. `forma-dependency-inventory` ID `18458535668`, digest `ed7d83771a783740d8e896e1bc9676feb5d1345b740f8ea20a74630cc36c557f`.
- **Dependency review:** 297 components; 127 release-runtime. The 125 POM-declared and 2 manually upstream-verified runtime license dispositions are documented in `docs/DEPENDENCY_LICENSE_REVIEW.md`. The 46 artifact-only/unresolved optional/excluded entries remain outside the regular app release-runtime scope.
- **Release candidate:** `1.0.0-rc.1`, versionCode `1000001`, application ID `org.forma.app`; debug acceptance artifact only.
- **Physical acceptance:** Galaxy A07/A33 remain Not Run. Run #2111 does not verify later documentation commits; the final documentation-inclusive head requires its own exact-head CI.


## Founder-approved in-app update experience — 2 January 2027

- **Design:** documented in `docs/IN_APP_UPDATE_DESIGN.md` and Notion page “FORMA — Official In-App Update Design”.
- **Implementation:** Settings → Check for Updates is placed immediately above About FORMA. It displays installed/latest stable version, publisher changelog sections, animated manual check, last-check time, opt-out automatic check setting, bounded APK download progress and verified installer handoff.
- **Security:** fixed GitHub release source, HTTPS and redirect allowlist, bounded metadata/APK, SHA-256, package identity, version-code and signing-certificate checks, app-private cache and scoped FileProvider URI. No browser is opened; Android confirmation remains mandatory.
- **Code candidate:** `f518577f6712f75aee641e0d3585daca97c3760f`; subsequent traceability documentation commit requires new exact-head CI.
- **Verification:** automated updater unit tests added; exact-head CI and physical acceptance are pending. Do not claim production updater verification yet.
- **Release blockers:** no stable published APK or protected production signing identity. Production install verification requires a controlled APK signed by the same identity as the installed app.
- **Physical acceptance:** ATP-041 added for Galaxy A07/A33; Not Run.

## Update data-preservation and animation requirements — 2 January 2027

- Repository inspection found no Room/SQLite database or Android DataStore implementation in the inspected app source tree. Current persistence uses SAF-selected document locations, SharedPreferences (including Keystore-protected encrypted payloads for sensitive metadata/drafts), and temporary app-private cache.
- Android Auto Backup is disabled by `android:allowBackup="false"`. This does not normally affect a compatible in-place APK update, but app-private data is not promised to restore after uninstall, app-data clearing or device loss.
- Existing manual Backup & Restore covers documents currently indexed by FORMA's Library and collection organization; it is not a complete device/app-data backup.
- Data-preservation policy is documented in `docs/UPDATE_DATA_PRESERVATION.md`; ATP-042 covers in-place update preservation on Galaxy A07/A33.
- Code review found legacy Text/Editor draft migration paths that may remove legacy plaintext recovery values when encryption/decryption or commit fails. This is a data-preservation risk requiring correction and regression tests before release.
- The updater now has a Download → Verify → Ready phase bar. Download fill uses actual byte counts; verification has no fabricated percentage; reduced-motion mode omits progress easing and indeterminate spinner motion.
- **Release status:** these are outstanding engineering gates. No claim of zero data-loss risk or completed device acceptance is made.

## Draft preservation and update progress hardening — 2 January 2027

- TextDraftStore, EditorDraftStore and RecentDocumentStore legacy migration now retain original recovery values when encryption, persistence or read-back verification fails. Recent/starred writes refuse to overwrite unreadable existing encrypted metadata. Legacy keys are removed only after encrypted replacement commit and successful read-back/decryption.
- Added DraftMigrationPolicyTest for failed write, failed verification and successful migration decisions. These pure policy tests do not replace Android Keystore/SharedPreferences failure-injection tests.
- FormaUpdateScreen now has Download / Verify / Ready phases. Download fill is driven by actual received bytes and eased between callbacks; Verify is a separate indeterminate phase with no fabricated percentage. The UI omits spinner animation when Android's animator setting is disabled.
- Android's system installer owns install progress and user confirmation.
- Exact-head CI for this code/documentation batch is pending. ATP-041 and ATP-042 remain Not Run on Galaxy A07/A33.

## Update assurance documentation — 2 January 2027

The canonical [UPDATE_AND_DATA_PRESERVATION_ASSURANCE_CASE.md](UPDATE_AND_DATA_PRESERVATION_ASSURANCE_CASE.md) now consolidates update UX, release trust boundary, bounded download, APK integrity and signer checks, segmented progress animation, persistence architecture, safe migrations, threat/failure analysis, automated test matrix, physical acceptance and release gates.

Latest docs commit: 7a4c0e1f1b9348c28d7666146b5cfebb47381d05 on PR #100. Exact-head CI for this commit is not yet evidenced. ATP-041/042 remain Not Run on Galaxy A07/A33. Production signing and controlled same-signer upgrade are outstanding.

## Latest update assurance status — 2 January 2027

- Canonical documentation: [UPDATE_AND_DATA_PRESERVATION_ASSURANCE_CASE.md](UPDATE_AND_DATA_PRESERVATION_ASSURANCE_CASE.md), cross-linked from update design, preservation policy, traceability, physical test plan, verification log and tasks.
- Draft-loader compile correction: commit 951915305e324c6b184776fa96ea1c7726d4a0ac fixes four missing Kotlin return statements reported by run #2144 on an earlier head.
- Exact-head CI [#2147](https://github.com/sudo-love-me/FORMA/actions/runs/53287475658) is pending for SHA 951915305e324c6b184776fa96ea1c7726d4a0ac. No success is claimed.
- ATP-041/042 remain Not Run on Galaxy A07/A33. Production signing and controlled same-signer upgrade remain outstanding.
