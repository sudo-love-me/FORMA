# FORMA — Verification Log

This log distinguishes exact commit verification from historical runs. A queued, skipped or unrun job is never recorded as a pass.

## Current main — passed

- **Workflow:** [Android CI run #1226](https://github.com/sudo-love-me/FORMA/actions/runs/52111051794)
- **Commit:** `1f74ee1804e106596c65169dae230da3e737bc25` (PR #77 merge)
- **Result:** dependency verification, Android build, unit tests, lint, emulator boot, instrumentation tests and app launch passed. OSV and Dependency Review were skipped on this push; exact-head PR #77 run #1225 passed OSV.

## Previous main after PR #56 — passed

- **Workflow:** [Android CI run #1222](https://github.com/sudo-love-me/FORMA/actions/runs/52109643482)
- **Commit:** `f99e520322168e0ddb3d37c89d64d981664b4380` (PR #56 merge)
- **Result:** build, unit tests, lint, emulator boot, instrumentation and app launch passed. OSV and Dependency Review were skipped on this push; PR #56's POC build run #10 and exact-head Android CI run #803 passed.

## Previous main — passed

- **Workflow:** [Android CI run #1196](https://github.com/sudo-love-me/FORMA/actions/runs/52100500305)
- **Commit:** `698ef0b9e808715442c87196963cad96e55ae178` (PR #72 merge)
- **Result:** dependency verification, Android build, unit tests, lint, emulator boot, instrumentation tests and emulator launch passed. OSV and Dependency Review were skipped on this push; PR #72's exact-head OSV scan passed.

## Previous main — passed

- **Workflow:** [Android CI run #1166](https://github.com/sudo-love-me/FORMA/actions/runs/52098256826), attempt 2.
- **Commit:** `04cd27204171b345f3191d5664eeca65855d1905` (PR #70 merge).
- **Result:** dependency verification, Android build, unit tests, lint, emulator boot, instrumentation tests and emulator launch passed. OSV and Dependency Review were skipped on this push; PR #70's exact-head OSV scan passed separately.

## Merged PR verification

| PR | Merge commit | Exact-head evidence |
|---|---|---|
| #60 Android CI security hardening | `9a5ce499d6742002302e8b68a857b8669d9549aa` | Run #1012: strict dependency verification, Android build/tests/lint/APK/emulator and OSV scan of `app/gradle.lockfile` passed |
| #62 encrypted async drafts | `d063fcfd32fe43ed0c6b1f3d0b45d58fdb2da4cc` | Run #1135: Android build/tests/lint/emulator passed |
| #63 PDF resource hardening | `3611cd4f391925a3592e0465d1952ae8f330e45f` | Run #1062: exact-head Android CI passed |
| #66 CSV hardening and draft recovery | `03dc44452ec223e7726ddad365711bbbf7750ab4` | Run #1143: Android build/tests/lint/emulator and OSV checks passed |
| #69 FORMA Sheets foundation | `e35c76667624e91ca19218101681ded59fd14a91` | Run #1148: exact-head CI passed, including `connectedDebugAndroidTest` |
| #70 read-only SAF folder browser | `04cd27204171b345f3191d5664eeca65855d1905` | Run #1154: Android build, unit tests, lint, emulator smoke test, OSV and Android instrumentation tests passed |
| #72 strict recent-document URI validation | `698ef0b9e808715442c87196963cad96e55ae178` | Run #1190: Android build, unit tests, lint, emulator boot, instrumentation tests, launch and OSV passed |
| #73 licensed Signature Studio script fonts | `97d8d93a8fe300239483baaa5c20663851da35d3` | Run #1202: Android build, unit tests, lint, emulator instrumentation, launch and OSV passed |
| #75 password-protected PDF signing | merged PR #75 | Run #1211: exact-head Android CI passed |
| #76 PDF password visibility toggle | merged PR #76 | Run #1216: exact-head Android CI passed |
| #77 distinct bundled Cursive, packaged licence notice, font instrumentation and background auto-mask | merged commit `1f74ee1804e106596c65169dae230da3e737bc25` | Run #1225: dependency verification, build, unit tests, lint, instrumentation, emulator boot and app launch passed; OSV passed |
| #56 isolated GridCraft Android build workflow | merged PR #56 | POC run #10 and Android CI run #803 passed; evaluation workflow only |

## Documentation PRs

- **PR #71 — governance and current project documentation:** exact-head run #1201 passed build, unit tests, lint, emulator boot, instrumentation, app launch and OSV; merged.
- **PR #74 — Signature Studio documentation:** closed as superseded by current-main documentation PR #78; its stale snapshot was not merged.

## Dependency coverage limitation

The OSV job scans `app/gradle.lockfile` only. The optional GitHub Dependency Review job is skipped because the repository dependency-graph prerequisite is not enabled. Plugin, buildscript and other resolved dependency graphs require additional coverage before making a comprehensive supply-chain assurance claim.

## Physical-device verification

- Samsung Galaxy A33: **Not Run**.
- Samsung Galaxy A07: **Not Run**.

Record Android version, app commit, test case, exact result, logs with PII removed and any defect. Emulator testing is not physical-device acceptance testing.

## Draft PR #87 — exact current-head verification

- **Workflow:** [Android CI run #52491264731](https://github.com/sudo-love-me/FORMA/actions/runs/52491264731)
- **Verified application-code commit:** `431f5f9b05b956610401b1746f7805a13f24d7d9` on `feature/scan-studio-workspace`; PR #87 remains open, draft and unmerged.
- **Current branch head:** documentation-only commit `54ba1a9fc01261a2855f65b0089a69feaf5fffdc`; its exact-head CI run is queued and is not yet claimed as passing.
- **Result:** passed on the verified application-code commit — locked-dependency verification, Android build, JVM unit tests, Android lint, emulator boot, instrumentation tests, emulator install/launch smoke test, dependency vulnerability review and OSV scan.
- **Artifact:** `forma-debug-apk`, artifact ID `18131528995`, produced by this exact-head run. Extracted APK SHA-256: `0bb1d4bbab0e424f967485baa8393dd8828d5258c2810dae5c1c5d687c2e9c4e`. Debug build only; not production signed.
- **Dependency limitation:** the optional GitHub Dependency Review prerequisite was skipped because repository Dependency Graph / opt-in workflow configuration is not enabled. OSV covers `app/gradle.lockfile`, not every plugin/buildscript dependency graph.
- **Physical-device status:** Galaxy A33 — Not Run; Galaxy A07 — Not Run. ATP-021, ATP-022 and ATP-023 are defined in `docs/PHYSICAL_DEVICE_TEST_PLAN.md`.
- **No physical-device result is inferred from CI.**

## Draft PR #96 — FORMA motion system, exact current-head verification

- **Workflow:** [Android CI run #1673](https://github.com/sudo-love-me/FORMA/actions/runs/52899384167)
- **Verified commit:** `ed0b71917369aa988b36b42247f82130f95636d7` on `feature/forma-motion-system`.
- **Result:** passed — dependency vulnerability review, OSV scan of `app/gradle.lockfile`, locked dependency verification, Android build, JVM unit tests, Android lint, emulator instrumentation tests and emulator install/launch smoke test.
- **Dependency limitation:** the optional Dependency Review prerequisite was skipped because repository dependency-graph configuration is not enabled. The separate dependency vulnerability review and OSV scan passed.
- **Current physical-device status:** Galaxy A07 — Not Run; Galaxy A33 — Not Run. Emulator testing is not physical-device acceptance.
- **Scope note:** the next shared-motion-provider and navigation-consistency batch is not included in this run and requires its own exact-head CI verification.


- **Workflow:** [Android CI run #1664](https://github.com/sudo-love-me/FORMA/actions/runs/52891097395)
- **Verified commit:** `1a64ce3a1a49af392d800ad1db582997e5533971` on `feature/forma-motion-system`.
- **Result:** passed — locked dependency verification, Android build, unit tests, Android lint, emulator instrumentation tests, emulator install/launch smoke test, dependency vulnerability review and OSV scan. The optional Dependency Review prerequisite was skipped because the repository dependency-graph prerequisite is not enabled.
- **Scope:** this run verifies the M14 implementation and documentation-only follow-up at the stated SHA. It does not verify later commits.
- **Physical-device status:** Galaxy A07 and Galaxy A33 — Not Run. Emulator results are not physical-device acceptance.


## Draft PR #96 — exact-head verification and reduced-motion consistency follow-up

- **Workflow:** [Android CI run #1674](https://github.com/sudo-love-me/FORMA/actions/runs/52902246442)
- **Verified commit:** `bfd03d84e1a503a4d3a39858abdf1926872f5802` on `feature/forma-motion-system`.
- **Result:** passed — dependency vulnerability review, OSV scan of `app/gradle.lockfile`, locked dependency verification, Android build, JVM unit tests, Android lint, emulator instrumentation tests and emulator install/launch smoke test.
- **Dependency limitation:** the optional Dependency Review prerequisite was skipped because the repository dependency-graph prerequisite is not enabled. The separate dependency vulnerability review and OSV scan passed.
- **Physical-device status:** Galaxy A07 — Not Run; Galaxy A33 — Not Run.
- **Follow-up batch:** search placeholder shimmer and search-clear fade are now gated by the shared motion policy in the next commit. That new head requires its own CI run; no result is claimed here.


## Draft PR #96 — exact-head verification and motion consistency follow-up

- **Verified prior commit:** `bfd03d84e1a503a4d3a39858abdf1926872f5802`.
- **Workflow:** [Android CI run #1674](https://github.com/sudo-love-me/FORMA/actions/runs/52902246442) passed dependency vulnerability review, OSV scan of `app/gradle.lockfile`, locked dependency verification, Android build, JVM unit tests, Android lint, emulator instrumentation tests and emulator install/launch.
- **Dependency limitation:** the optional Dependency Review prerequisite was skipped because the repository dependency-graph prerequisite is not enabled. The separate dependency vulnerability review and OSV scan passed.
- **Follow-up batch:** search placeholder shimmer and search-clear fade; Scan Studio navigation feedback; Image-to-PDF and PDF-to-Word settings-dialog transitions now follow the shared motion policy. This new commit requires its own exact-head CI run.
- **Physical-device status:** Galaxy A07 — Not Run; Galaxy A33 — Not Run.


## Draft PR #96 — global workspace navigation motion consistency

- **Baseline verified:** Android CI #1676 passed against `112cb89b8a74c59187a9e9f6d8e1da72678e154d`.
- **Next batch:** the primary workspace bottom bar visibility, search-clear icon and primary-to-Scan Studio bottom-bar content transitions are gated by the shared motion policy. This commit requires exact-head CI before verification can be claimed.
- **Physical-device status:** Galaxy A07 — Not Run; Galaxy A33 — Not Run.


## Draft PR #96 — corrected duplicate declaration and exact-head verification

- **Workflow:** [Android CI run #1678](https://github.com/sudo-love-me/FORMA/actions/runs/52905761797)
- **Verified commit:** `91f822c524b43e7ffec97539a49f33abab94edda` on `feature/forma-motion-system`.
- **Result:** passed. This run verifies the correction removing the duplicate local motion-policy declaration that caused CI #1677 to fail compilation.
- **Coverage:** dependency vulnerability review, OSV scan, locked dependency verification, Android build, JVM unit tests, Android lint, emulator instrumentation tests and emulator install/launch smoke test passed. The optional Dependency Review prerequisite remains skipped because repository dependency-graph configuration is not enabled.
- **Next batch:** expanded policy scale boundary tests are committed separately and require their own exact-head CI run.
- **Physical-device status:** Galaxy A07 — Not Run; Galaxy A33 — Not Run.


## Draft PR #96 — carousel accessibility semantics batch

- **Baseline:** CI #1679 passed against exact head `c6fb9dfc385bb8a87429ed4fad4f921f43717fd3` before this batch.
- **Batch:** M01/M02 finite 3D carousel now exposes collection/item position semantics, a selected-item position description and bounded Previous item / Next item accessibility actions. No autoplay, infinite wraparound, template activation or navigation behaviour was added.
- **Automated tests added:** finite accessibility navigation targets at first/last/single-item boundaries, invalid indices and empty collections.
- **Verification:** this batch requires exact-head CI. No build or test result is claimed until that run completes.
- **Physical-device status:** Galaxy A07 — Not Run; Galaxy A33 — Not Run. TalkBack, keyboard/focus, nested-scroll and visual validation remain in the consolidated device batch.
- **Dependency limitation:** the optional Dependency Review prerequisite remains skipped because repository dependency-graph configuration is not enabled.


## Draft PR #96 — presentation preview reduced-motion consistency batch

- **Baseline:** Android CI run #1680 passed against exact head `06f7aa45f17214bef9fe7350fbc2aa41694c34ae`.
- **Batch:** M14 Slides selected-slide preview content and size transitions now use the shared motion policy and shared timing tokens. The static PDF export preview's entrance and size transitions are also gated by the shared policy.
- **Reduced-motion behaviour:** preview content and layout updates become immediate when platform motion is disabled; editing, selection and export operations are unchanged.
- **Verification:** this new commit requires exact-head CI. No build, unit-test, lint or emulator result is claimed until the workflow completes.
- **Physical-device status:** Galaxy A07 — Not Run; Galaxy A33 — Not Run. Visual transition, TalkBack/focus and large-font validation remain pending.
- **Dependency limitation:** the optional Dependency Review prerequisite remains skipped because repository dependency-graph configuration is not enabled.


## Draft PR #96 — exact-head verification, presentation preview consistency

- **Workflow:** [Android CI run #1681](https://github.com/sudo-love-me/FORMA/actions/runs/52947205835)
- **Verified commit:** `6a04a99fef6a63f1b623371c696201b911c88128` on `feature/forma-motion-system`.
- **Result:** passed — Android build, JVM unit tests, Android lint, emulator instrumentation/install/launch smoke tests, dependency vulnerability review and OSV dependency vulnerability scan.
- **Dependency limitation:** the optional Dependency Review prerequisite was skipped because repository dependency-graph configuration is not enabled. OSV scans `app/gradle.lockfile`; broader plugin/buildscript dependency coverage remains outstanding.
- **Physical-device status:** Galaxy A07 — Not Run; Galaxy A33 — Not Run. Emulator verification does not establish physical-device acceptance.


## Draft PR #96 — Galaxy A07 partial physical-device findings and layout corrections

- **Device:** Samsung Galaxy A07.
- **User-reported completion:** 35/48 checklist checks.
- **Passed:** launch/navigation/motion, M01/M02 carousel gestures and finite boundaries, Files collection browsing and list/grid switching, Scan Studio and camera capture/processing, M13–M19 document/editor interactions, TalkBack, large-font and disabled-animation-scale checks, portrait, background/resume and rapid navigation.
- **Pending:** Study Studio set/method/flashcard interactions; M20/M22–M27 tool coverage; landscape.
- **Observed defects:** Files Grid Mode filenames wrapped into a narrow vertical-looking column; Study Studio overview/selector content was cramped, overlapping-looking and clipped on the A07.
- **Corrective changes:** grid-specific file cards now allocate horizontal space to filenames and place secondary actions in a menu; Study Studio overview cards and learning-method controls now use full-width rows, with a flexible header text column and explicit title overflow handling.
- **Commits:** Files layout ba813f18259e424f33b26b875cc63523cbf8ae3d; Study Studio responsive overview ef7f47a543324ae9735cbc3f003b859752bb690b; learning selector 4826a32d955de146007c12051a4b33b1ce2272fa; explicit overflow import 5cd34b35b3642196156a1e023d48fc598f2731eb.
- **Verification:** these application-code changes require a fresh exact-head Android CI run. No build or test result is claimed yet.
- **Retest:** A07 must recheck Files Grid Mode and Study Studio; remaining A07 checklist items and the Galaxy A33 batch remain outstanding.
- **Product decision pending:** whether FORMA should prompt for a default SAF directory during first-run onboarding, and which operations should use it. No directory permission or storage behaviour was changed in this PR.


## Draft PR #96 — compact-screen follow-up after Galaxy A07 report

- **Commit:** 41fa82612ce863098685c7e759024b09653e2af2 — Study focus-duration options changed from one four-chip horizontal row to two rows of two equally weighted chips.
- **Combined layout fixes:** Files grid cards now use a grid-specific horizontal filename region with secondary actions in an overflow menu; Study Studio uses a flexible header, full-width learning-method overview cards, full-width method selector chips and a two-by-two focus-duration selector.
- **Verification:** no CI result is claimed for commit 41fa82612ce863098685c7e759024b09653e2af2. Exact-head CI is required.
- **Physical-device status:** A07 initial partial pass is 35/48; Files and Study Studio corrective changes remain to be retested. A07 remaining checks and A33 testing are outstanding.

## PR #96 — narrow-width Files Grid layout correction

- **Finding:** In two-column grid mode, the filename shared a single horizontal row with a fixed 38 dp file icon and a 48 dp overflow button. On compact phone widths, the remaining text width could collapse to only a few characters, causing filenames to wrap vertically or become visually clipped.
- **Correction:** The grid card now places the icon and overflow action on a dedicated top row and gives the filename the full card width below it, retaining a two-line ellipsis limit.
- **Verification:** Source-level layout review completed. Automated exact-head CI is pending for the new code and documentation commits. Physical acceptance remains required on Galaxy A07 and A33, including long filenames, 320 dp compact width, larger font scale, and both grid/list modes.
- **Implementation commit:** 81f7162b295d7d59f43fb5abbd551ba80877f6ee.

## PR #96 — current exact-head verification and combined-branch limitation

- **Verified head:** `187666277753dcb1d5b90ed42f67c2db3d392962`.
- **Android CI:** [run #1742](https://github.com/sudo-love-me/FORMA/actions/runs/52967794702) passed on this exact head. Build, JVM tests, lint, emulator instrumentation/install/launch, OSV scan and dependency vulnerability review passed.
- **Dependency Review limitation:** prerequisite skipped because repository dependency-graph configuration is not enabled; this is not a pass.
- **Integration limitation:** PR #96 and PR #97 both modify 10 application source files and 2 verification documents, including save/export call sites and `MainActivity.kt`. Their separate green CI runs do not verify the combined result. A combined integration build and test is still required before merge.
- **Physical-device status:** previously observed A07 Files Grid and Study Studio layout issues require retest; remaining A07 and A33 motion, accessibility, orientation and interaction cases remain outstanding.
- **Governance:** PR remains open/draft/unmerged.

## PR #96 — selected FORMA motion system exact-head verification

- **Verified head:** `05752e1dc84cbf7716b6cc354c7d8b8b1911426d` on `feature/forma-motion-system`.
- **Android CI:** [run #1746](https://github.com/sudo-love-me/FORMA/actions/runs/52969162257) passed on this exact head.
- **Result:** Android build, JVM tests, lint, emulator instrumentation/install/launch smoke tests, dependency vulnerability review and OSV scan passed. The optional Dependency Review prerequisite was skipped because repository dependency-graph configuration is not enabled. PR #96 overlaps PR #97 in save/export call sites, MainActivity and verification documents; a combined integration build/test remains required. Previously observed A07 Files Grid and Study Studio layout issues still require retest; remaining A07/A33 motion, accessibility, orientation and interaction acceptance remains pending.
- **Governance:** PR #96 remains open and draft. This evidence does not authorize merge or modify `main`.

## PR #96 — latest documentation-inclusive exact-head verification

- **Verified head:** `a3bfc4eac045c6d4f6366cd2b261536d583650fc` on `feature/forma-motion-system`.
- **Android CI:** [run #1763](https://github.com/sudo-love-me/FORMA/actions/runs/52979421398) passed on this exact head, including locked dependency verification, Android build, JVM tests, lint, emulator instrumentation/install/launch, dependency vulnerability review and OSV scan.
- **Dependency Review limitation:** prerequisite skipped because repository dependency-graph configuration is not enabled; it is not counted as a pass.
- **Outstanding:** combined integration with PR #97 and consolidated Galaxy A07/A33 motion, visual, accessibility and layout acceptance remain pending.
- **Governance:** PR remains open and draft; no merge or change to `main`.
