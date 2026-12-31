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


## Draft PR — optional default output directory

- **PR:** [#97 — Add optional default output directory using Android SAF](https://github.com/sudo-love-me/FORMA/pull/97), isolated feature/default-output-directory branch, based on main commit 9961cf91cc9985afbb8c887c367714696ccc7340.
- **Implementation:** optional post-file-access onboarding prompt (skipped when a default folder is already configured); encrypted SAF tree URI store with verified folder-scoped read/write grants; Settings change/clear controls; custom create-document and tree-picker contracts that supply Android's EXTRA_INITIAL_URI only when the persisted grant is present.
- **Integrated output workflows:** text/DOCX/CSV/XLSX/Slides, scan PDF, Image-to-PDF, PDF-to-Word, Convert Studio, Page Editing, Signature Studio, generic document tools, PDF Reader exports and backup export; backup restore's destination picker also starts at the configured folder when supported.
- **Security boundary:** no broad storage permission; existing-file edits continue using their selected document URI; user confirms each file name/save; stale grants fall back to the normal Android picker; shared SAF grants are not released while referenced, write access is downgraded when only read references remain, and Backup Restore reconciles its temporary destination grant in a cancellation-safe finally block.
- **Automated tests added:** JVM filename sanitization tests and Android instrumentation tests for create-document/tree-picker intents, missing-grant fallback, URI boundaries, cancellation/result parsing and MIME validation.
- **Verification:** CI run #1700 initially failed compilation due to a duplicate declaration introduced while constructing the MIME validator; the source was replaced and reviewed. Subsequent runs were superseded by the final grant-lifecycle and URI-validation refinements. **Android CI #1716 passed against exact application-code SHA `0b65e1f66cca23329576e12f110af4d90429d9ba`** (run ID `52956919519`): locked dependency verification, Android debug build, JVM tests, Android lint, emulator instrumentation tests, emulator boot and app install/launch all passed. OSV dependency scan and dependency vulnerability review passed. The repository dependency-review prerequisite was skipped because the GitHub dependency graph prerequisite is not enabled. The later documentation-only update does not change application code. Physical-device acceptance on Galaxy A07 and A33 remains pending.
- **Physical-device acceptance:** Galaxy A07 and A33 tests ATP-024–ATP-029 are pending.

## Draft PR #97 — bounded create-document result URI validation

- **PR:** [#97 — Add optional default output directory using Android SAF](https://github.com/sudo-love-me/FORMA/pull/97).
- **Implementation commit:** `0d0d290e40756b24fb6c0adb89c9464ddb73eeb0` adds a shared validator for Android create-document result URIs. It requires a nonblank `content` URI with a nonblank authority, rejects values longer than 8,192 characters, and rejects ISO control characters.
- **Regression-test commit:** `a3b45aa87e8d14d3711c4abb514df8df0b404bbb` adds Android instrumentation coverage for oversized and control-character-containing provider result URIs.
- **Exact-head Android CI:** [run #1739](https://github.com/sudo-love-me/FORMA/actions/runs/52966567222) passed against `a3b45aa87e8d14d3711c4abb514df8df0b404bbb`. Android build, JVM tests, lint, emulator instrumentation, emulator install/launch, OSV scan and dependency vulnerability review passed.
- **Dependency Review limitation:** the optional Dependency Review prerequisite was skipped because the repository dependency-graph prerequisite is not enabled. It is not counted as a pass.
- **Physical-device acceptance:** Galaxy A07/A33 SAF provider and grant-lifecycle tests ATP-024–ATP-029 remain pending. CI does not establish provider-specific physical-device behaviour.
- **Governance:** PR #97 remains open and draft. This evidence does not authorize merge or alter `main`.

## PR #97 — current exact-head verification and combined-branch limitation

- **Verified head:** `cbac18f14922058035d5728648c12f03b943a3d6`.
- **Android CI:** [run #1740](https://github.com/sudo-love-me/FORMA/actions/runs/52967658165) passed on this exact head. Build, JVM tests, lint, emulator instrumentation/install/launch, OSV scan and dependency vulnerability review passed.
- **Dependency Review limitation:** prerequisite skipped because repository dependency-graph configuration is not enabled; this is not a pass.
- **Integration limitation:** PR #97 and PR #96 both modify 10 application source files and 2 verification documents, including save/export call sites and `MainActivity.kt`. Their separate green CI runs do not verify the combined result. A combined integration build and test is still required before merge.
- **Physical-device status:** SAF provider behaviour, first-run prompt, folder persistence, all export types, grant revocation, shared tree grant lifecycle and restore cleanup require Galaxy A07/A33 acceptance (ATP-024–ATP-029).
- **Governance:** PR remains open/draft/unmerged.

## PR #97 — bounded Unicode-safe create-document filename handling and exact-head verification

- **Current application-code head:** `91a417022c1691caa6d6816a370855d66bbf565f` on `feature/default-output-directory`.
- **Android CI:** [run #1756](https://github.com/sudo-love-me/FORMA/actions/runs/52973776244) passed on this exact head. Android build, JVM tests, lint, emulator instrumentation/install/launch smoke tests, dependency vulnerability review and OSV dependency scan passed.
- **Filename boundary correction:** create-document title sanitization now preserves valid UTF-16 surrogate pairs, removes unpaired high/low surrogates, avoids splitting supplementary characters at the 255 UTF-16 code-unit limit, and bounds scanning to 1,024 code units.
- **Regression coverage:** tests cover supplementary characters at the filename length boundary, trailing characters after a supplementary pair, unpaired surrogate removal and bounded processing of oversized malformed input.
- **Dependency Review limitation:** the optional Dependency Review prerequisite was skipped because repository dependency-graph configuration is not enabled; this is not counted as a pass. OSV coverage remains limited to `app/gradle.lockfile`.
- **Integration limitation:** PR #97 overlaps PR #96 in application source and verification documentation, including save/export call sites and `MainActivity.kt`. Separate exact-head CI runs do not verify the combined branch result; a combined integration build/test remains required.
- **Physical-device acceptance:** Galaxy A07/A33 SAF provider behaviour, persisted-grant lifecycle, default-folder onboarding, export workflows and restore cleanup remain pending (ATP-024–ATP-029). CI does not establish physical-device acceptance.
- **Governance:** PR #97 remains open and draft. This verification does not authorize merge or alter `main`.

## PR #97 — strict 1,024-code-unit Unicode scan boundary correction

- **Code-review finding:** the filename sanitizer bounded its loop to the first 1,024 UTF-16 code units but allowed a high surrogate at index 1,023 to consume a low surrogate at index 1,024. This exceeded the documented scan boundary by one code unit.
- **Correction:** a surrogate pair is now accepted only when both code units fall inside the scan limit. A pair crossing the limit is not partially emitted or read beyond the bounded region.
- **Regression test:** added a boundary case with a high surrogate at the final permitted code unit and its low surrogate immediately beyond the limit.
- **Verification:** pending exact-head Android CI for this implementation, test and documentation batch. The previous successful run #1756 verifies the parent commit only, not this correction.

## PR #97 — correction to Unicode scan-boundary regression fixture after CI #1759

- **CI failure:** [Android CI run #1759](https://github.com/sudo-love-me/FORMA/actions/runs/52979207292) failed one JVM test, `createDocumentTitleDoesNotReadSurrogatePairBeyondScanLimit`. Compilation and dependency vulnerability checks passed; the test expected 1,023 output characters despite the independent 255 UTF-16 code-unit output cap. Because the test input filled that output cap before reaching the scan boundary, it did not exercise the intended condition.
- **Correction:** replaced the fixture prefix with 1,023 unpaired high surrogates, followed by a valid surrogate pair crossing the scan boundary. The expected result is the documented `FORMA-document` fallback. This reaches the scan boundary without filling the output buffer and fails against the old out-of-bound pair handling.
- **Verification:** the corrected regression test is committed; exact-head Android CI is required before claiming the correction passes.

## PR #97 — latest documentation-inclusive exact-head verification

- **Verified head:** `a7604bcd5c307aa2130df8ced23a0445cf24f8b1` on `feature/default-output-directory`.
- **Android CI:** [run #1765](https://github.com/sudo-love-me/FORMA/actions/runs/52979988684) passed on this exact head, including locked dependency verification, Android build, JVM tests, lint, emulator instrumentation/install/launch, dependency vulnerability review and OSV scan.
- **Dependency Review limitation:** prerequisite skipped because repository dependency-graph configuration is not enabled; it is not counted as a pass.
- **Outstanding:** combined integration with PR #96 and Galaxy A07/A33 SAF provider, persisted-grant, onboarding, export and restore acceptance remain pending. The corrected Unicode scan-boundary regression fixture passed on this exact head.
- **Governance:** PR remains open and draft; no merge or change to `main`.
