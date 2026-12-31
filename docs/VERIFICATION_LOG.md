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

## PR #94 — malformed Unicode rejection for research inputs

- **Finding:** Research query and source contracts bounded text length and rejected control characters but did not reject unpaired UTF-16 surrogate code units. Such malformed strings can be silently replaced during UTF-8 conversion or external handoff.
- **Correction:** Added a bounded linear-time UTF-16 well-formedness check for queries, shared text, source titles, publishers and excerpts. Valid supplementary Unicode pairs remain accepted.
- **Regression tests:** Added cases for unpaired high/low surrogates across query, draft and source fields, plus a valid supplementary Unicode case.
- **Implementation commit:** `5db9eaa05802be4ee06fe045d05b0a0e78e8b43c`.
- **Verification:** Exact-head Android CI is pending for the documentation follow-up commit; no test result is claimed yet.

## PR #94 — pre-copy bounds for Android Sharesheet text

- **Finding:** MainActivity converted untrusted cross-app CharSequence extras to String before checking the research text/title limits. The later domain validation rejected oversized values, but only after the additional allocation.
- **Correction:** ResearchShareDraft.fromUntrustedCharSequences checks text and title lengths before conversion. The existing constructor then performs the complete malformed-UTF-16 and control-character validation. MainActivity now uses this bounded parser for incoming Sharesheet extras.
- **Regression tests:** Added custom oversized CharSequence fixtures whose toString() throws, proving that over-limit text and titles are rejected before conversion; valid supplementary Unicode remains accepted.
- **Commits:** 574a89c2bf16ea3d862a2cf6fcbcf7bdd37c475c, 4a98e742e421389661dea0f4e3be352350f34206, 27a66b1152dced80b91ff9291ab320b4560d01dc, and 79ad19237eea5e516bae05af9763ddf61de34234.
- **Verification:** Exact-head CI has not yet been returned for the latest implementation/documentation head. Earlier run #1603 passed on the preceding head and does not verify these changes. No new test result is claimed.
- **Scope:** No network permission, provider, URL fetch, persistent inbox, or local-model integration was added. Physical-device acceptance remains outstanding.

## PR #94 — current exact-head verification and integration blocker

- **Verified head:** `0a7768b5b44e01e2144c37c88a420b521e97518f`.
- **Android CI:** [run #1727](https://github.com/sudo-love-me/FORMA/actions/runs/52959429632) passed on this exact head. Locked dependency verification, Android build, JVM tests, lint, instrumentation, emulator install/launch, OSV scan and dependency vulnerability review passed.
- **Dependency Review limitation:** prerequisite skipped because repository dependency-graph configuration is not enabled; this is not a pass.
- **Integration blocker:** PR #94 and PR #95 both register FORMA for Android `ACTION_SEND` + `text/plain`. Merging both unchanged can expose duplicate share targets and ambiguous routing. Canonical share-target consolidation requires the founder's pending product decision; no consolidation is implied by this CI result.
- **Physical-device status:** Research Online and browser-share acceptance remains outstanding.
- **Governance:** PR remains open/draft/unmerged.

## PR #94 — Research Online exact-head verification

- **Verified head:** `c7db614ad5e9cbffb69979e6191b91a97494234b` on `feature/research-source-contracts`.
- **Android CI:** [run #1744](https://github.com/sudo-love-me/FORMA/actions/runs/52969148299) passed on this exact head.
- **Result:** Android build, JVM tests, lint, emulator instrumentation/install/launch smoke tests, dependency vulnerability review and OSV scan passed. The optional Dependency Review prerequisite was skipped because repository dependency-graph configuration is not enabled. The ACTION_SEND text/plain registration overlaps PR #95's dedicated import activity; duplicate chooser/routing remains a product/integration blocker pending canonical target selection. Physical-device acceptance remains pending.
- **Governance:** PR #94 remains open and draft. This evidence does not authorize merge or modify `main`.

## PR #94 — bounded copy of untrusted Android Sharesheet CharSequence values

- **Code-review finding:** `ResearchShareDraft.fromUntrustedCharSequences` checked the reported CharSequence lengths but then called untrusted `toString()` methods. A custom or hostile CharSequence could report a small length and return an oversized String or throw during conversion, bypassing the intended pre-allocation bound.
- **Correction:** capture and validate text/title lengths once, then copy exactly those bounded UTF-16 code units by indexed access. Runtime failures during copying are converted to a safe validation failure. No untrusted `toString()` or `subSequence()` call is made.
- **Regression coverage:** added a synthetic CharSequence whose reported length is four but whose `toString()` would return a value beyond the supported text/title limits. The test verifies only the four bounded characters are copied.
- **Verification:** pending exact-head Android CI for this implementation, test and documentation batch. Earlier successful runs verify parent commits only.

## PR #94 — latest documentation-inclusive exact-head verification

- **Verified head:** `08ec6134e8ce1b4ffd4f85db4d0f4624a400dcaf` on `feature/research-source-contracts`.
- **Android CI:** [run #1764](https://github.com/sudo-love-me/FORMA/actions/runs/52979643996) passed on this exact head, including locked dependency verification, Android build, JVM tests, lint, emulator instrumentation/install/launch, dependency vulnerability review and OSV scan. 
- **Dependency Review limitation:** prerequisite skipped because repository dependency-graph configuration is not enabled; it is not counted as a pass.
- **Outstanding:** canonical ACTION_SEND share-target consolidation with PR #95 and physical-device share acceptance remain pending.
- **Governance:** PR remains open and draft; no merge or change to `main`.
