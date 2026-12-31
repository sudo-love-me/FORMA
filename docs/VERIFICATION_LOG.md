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

## Draft PR #93 — isolated local llama.cpp runtime evaluation

- **Latest verified PR head:** `d6ce59cfaa915d554695c1baaf3f252dc99ab75e` on `ai/llama-android-prototype`; PR #93 remains open, draft and unmerged.
- **Exact-head workflow:** [Android CI run #1543](https://github.com/sudo-love-me/FORMA/actions/runs/52683263969), completed successfully for the exact latest head.
- **Automated evidence:** locked dependency verification, Android build, JVM self-tests (including `:prototype-core:verifyDeviceClockContext`), Android lint, emulator boot, instrumentation tests, emulator install/launch, and actual offline llama.cpp inference passed. OSV dependency scan and dependency vulnerability review passed. The optional Dependency Review prerequisite was skipped because the repository prerequisite is not enabled; it is not counted as a pass.
- **Debug APK artifact:** `forma-debug-apk`, artifact ID `18212824767`, produced by run #1543. Artifact ZIP SHA-256: `62bccccde04153c0a4ad21e9219fdd0dbb8789b3b29bf4acd72a735e9e6b63da`. Extracted prototype APK: `prototype-android/build/outputs/apk/debug/prototype-android-debug.apk`; SHA-256: `8a2d6d64d8c3bfb3d0e0db72fc5a7b20369d835848abb3de02b8d6e9dcfe1d8d`. The artifact also contains the separate FORMA app debug APK; use the prototype APK for ATP-024. Debug builds are not production-signed.
- **Pinned model fixture:** Qwen3 0.6B Q4_K_M from Hugging Face revision `8e42d41f70cb6c571f58c3f31bd9287b372d97cc`; expected SHA-256 `b0638f08417a2d3c8652760462eb5407c6e30173cf9608ad0820757a281eea0e`. CI downloads and verifies the fixture; it is not committed or packaged in the APK.
- **Physical-device status:** Galaxy A07 — Not Run; Galaxy A33 — Not Run. ATP-024 requires physical-device evaluation; emulator success is not physical-device acceptance.
- **Scope:** isolated local runtime evaluation only. No production runtime/model selection, distribution approval, production integration, or change to `main`.

## PR #93 — include isolated prototype dependencies in OSV coverage

- **Finding:** The OSV job previously scanned only `app/gradle.lockfile`, while PR #93 also introduces the isolated `prototype-android/gradle.lockfile`. The prototype's locked Android dependencies were therefore outside the reported OSV scan.
- **Correction:** The workflow now passes both lockfiles explicitly to OSV-Scanner. Its documented CLI supports repeated `--lockfile` arguments.
- **Verification:** This correction is committed on the existing PR #93 branch. Exact-head Android CI and OSV scan are pending for the new commit; prior green runs do not verify this correction.
- **Scope:** No dependency versions, production application dependencies, model/runtime integration, or Android permissions were changed.

## PR #93 — broaden OSV scanning to both Gradle lockfiles

- **Finding:** The prior OSV job scanned only `app/gradle.lockfile`; the isolated Android prototype also has `prototype-android/gradle.lockfile`.
- **Correction:** The OSV job now passes both lockfiles explicitly using repeated `--lockfile` arguments, supported by the OSV-Scanner v2 source-scanning CLI.
- **Implementation commit:** `26464bed9ae3194dfd46bb88f83ee0e39caa84e5`.
- **Verification:** Exact-head Android CI and OSV results are pending for this documentation follow-up commit. Earlier green runs do not verify this expanded scan scope.
- **Remaining limitation:** Gradle plugin/buildscript dependency graphs and non-lockfile build inputs are not thereby proven covered.

## PR #93 — current exact-head verification

- **Verified head:** `fe3c44f86bdd83b424d877c1bf6a824b8434d130`.
- **Android CI:** [run #1603](https://github.com/sudo-love-me/FORMA/actions/runs/52870743044) passed on this exact head. Build, JVM tests, lint, emulator instrumentation/install/launch, offline inference smoke, OSV scan and dependency vulnerability review passed.
- **Dependency Review limitation:** prerequisite skipped because repository dependency-graph configuration is not enabled; this is not a pass.
- **Physical-device status:** Galaxy A07/A33 local model import, inference, cancellation, memory, thermal and stability evaluation remain not run. Emulator inference is not target-device acceptance.
- **Governance:** PR remains open/draft/unmerged; production runtime/model selection and integration remain unapproved.

## PR #93 — isolated local AI prototype exact-head verification

- **Verified head:** `f56c1b79d75c8e06065b56ef20485143b81a3e25` on `ai/llama-android-prototype`.
- **Android CI:** [run #1749](https://github.com/sudo-love-me/FORMA/actions/runs/52970445031) passed on this exact head.
- **Result:** Offline llama.cpp prototype build, JVM tests, Android lint, emulator instrumentation/inference smoke test, dependency vulnerability review and OSV scan passed. The optional Dependency Review prerequisite was skipped because repository dependency-graph configuration is not enabled. Physical Galaxy A07/A33 model import, inference, cancellation, memory, thermal and stability acceptance remains pending; production AI is not approved.
- **Governance:** PR #93 remains open and draft. This evidence does not authorize merge or modify `main`.

## PR #93 — latest documentation-inclusive exact-head verification

- **Verified head:** `70a092250a31189d0aab0d6edd708d0af1e7e18d` on `ai/llama-android-prototype`.
- **Android CI:** [run #1760](https://github.com/sudo-love-me/FORMA/actions/runs/52979335294) passed on this exact head, including locked dependency verification, Android build, JVM tests, lint, emulator instrumentation/install/launch, dependency vulnerability review and OSV scan. The run also completed the pinned, checksum-verified offline llama.cpp inference smoke test.
- **Dependency Review limitation:** prerequisite skipped because repository dependency-graph configuration is not enabled; it is not counted as a pass.
- **Outstanding:** physical Galaxy A07/A33 runtime acceptance remains pending.
- **Governance:** PR remains open and draft; no merge or change to `main`.
