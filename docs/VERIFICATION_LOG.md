# FORMA — Verification Log

This log distinguishes exact commit verification from historical runs. A queued, skipped or unrun job is never recorded as a pass.

## Current main — passed after PR #87

- **Workflow:** [Android CI run #1415](https://github.com/sudo-love-me/FORMA/actions/runs/52500407297)
- **Commit:** `9961cf91cc9985afbb8c887c367714696ccc7340` (PR #87 merge)
- **Result:** Android build, JVM unit tests, lint, emulator boot, instrumentation and app launch passed. OSV and Dependency Review were skipped on this main push; exact-head PR #87 run #1414 passed both OSV and dependency vulnerability review.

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

- Samsung Galaxy A33: Founder-reported pass for PR #87; detailed ATP record pending. PR #90 not yet tested.
- Samsung Galaxy A07: Founder-reported pass for PR #87; detailed ATP record pending. PR #90 not yet tested.

Record Android version, app commit, test case, exact result, logs with PII removed and any defect. Emulator testing is not physical-device acceptance testing.

## Merged PR #87 — exact-head and post-merge verification

- **Merge commit:** `9961cf91cc9985afbb8c887c367714696ccc7340`.
- **Exact-head workflow:** [Android CI run #1414](https://github.com/sudo-love-me/FORMA/actions/runs/52496592354), on `45e33dd810b0698dd699f6a47678aedf3342470c).
- **Result:** locked dependency verification, Android build, JVM tests, Android lint, emulator boot/instrumentation, emulator install/launch, dependency vulnerability review and OSV scan passed. The optional GitHub Dependency Review prerequisite was skipped because repository Dependency Graph / opt-in configuration is unavailable.
- **Post-merge main workflow:** [Android CI run #1415](https://github.com/sudo-love-me/FORMA/actions/runs/52500407297) passed build, JVM tests, lint, emulator instrumentation and app launch. OSV and Dependency Review were skipped on that push; the exact-head PR run #1414 passed both vulnerability jobs.
- **Physical devices:** founder reports acceptance passed on Samsung Galaxy A33 and Galaxy A07. Detailed per-case ATP records are not yet transcribed here.

## Draft PR #90 — Guided Study Path

- **Latest application-code commit:** `1ac932fcebac32299b1c59bb3d19364b214e87b8`.
- **Prior code-only head:** `4bb86fbf35d3688634c831eca9633b7a9df28bc8`; Android CI run [#1419](https://github.com/sudo-love-me/FORMA/actions/runs/52502372269) passed on that earlier code, before the landing-screen and selected-set visibility correction.
- **Latest verification:** Android CI run [#1422](https://github.com/sudo-love-me/FORMA/actions/runs/52505147539) is queued/pending for the updated code. No pass is claimed for the visibility correction until that run completes against the latest PR head.
- **Changes requiring verification:** landing screen displays all six stage summaries before the study-set library; selected-set interactive path appears immediately below the set title and before editing controls; unit test checks every stage has non-empty title, summary, instruction and action label.
- **Physical devices:** PR #90 not tested. Use only the exact latest-head artifact after CI passes; do not reuse the PR #87 APK or the earlier PR #90 artifact.
- **Dependency limitation:** GitHub Dependency Review remains unavailable because repository Dependency Graph / opt-in configuration is not enabled. Record OSV and dependency-review results separately for the exact head.
