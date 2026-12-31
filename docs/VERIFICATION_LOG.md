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


## Draft PR #95 — FORMA AI Unified Home and controlled research

- **Branch:** `feature/forma-ai-pilot-shell`; PR #95 remains open, draft and unmerged.
- **Exact verified application-code head:** `7ec27db4a8578b03e1410684efa3198a169c835f`.
- **Workflow:** [Android CI #1559](https://github.com/sudo-love-me/FORMA/actions/runs/52691011310) — passed on the exact head.
- **Checks:** locked dependency verification, Android build, JVM tests, lint, instrumentation tests, emulator boot/install/launch, dependency vulnerability review and OSV dependency scan passed. The optional Dependency Review prerequisite was skipped because the repository prerequisite is not enabled.
- **Debug APK artifact:** `forma-debug-apk`, artifact ID `18214619846`, from run #1559. Extracted APK SHA-256: `c2de8f0fe36011fcceb31797abb5d32cebe03d9af71bafcc91f859e988b2bfdd`. Debug build only; not production signed.
- **Research handoff:** ATP-026 is included in `docs/PHYSICAL_DEVICE_TEST_PLAN.md`; physical browser/search chooser behavior remains unverified on Galaxy A07.
- **No physical-device result is inferred from CI.**


## PR #95 — founder-reported Galaxy A07 research handoff acceptance (30 December 2026)

- **Device:** Samsung Galaxy A07. Android version/build and Chrome version: Not recorded.
- **Build:** commit `fbfebc6517b54dc4af0be4f02fadb9f6d33e7bcc`; exact-head Android CI #1564 (run ID `52695672060`) passed. Debug APK artifact ID `18217393630`; SHA-256 `33dfb0b3b1d6acf4d6d6540a2cf5f4e359eefd35efe5b9d764fd442f4a4734ff`.
- **ATP-025:** Founder reports selected paragraph text shared from Chrome to FORMA and import completed; Pass. Whole-page Chrome Share was rejected safely rather than treated as importable text; Pass.
- **ATP-026:** Earlier founder report recorded disclosure/cancel and confirmed external search handoff as passed.
- These are founder-reported physical-device results, not independently observed by CI. No screenshots/logs were supplied. They apply only to Galaxy A07 and the identified debug build. They do not establish external provider privacy or search-result correctness.
- **Still outstanding:** Galaxy A33; broader PR #95 device acceptance (Study set loading/selection, Work local-provider selection and rejection paths, theme, font scaling, accessibility, rotation/background/lifecycle and low-memory behavior). Android/Chrome versions and device build details were not recorded.


## PR #95 — latest exact-head documentation and device-evidence verification

- **Current PR head at verification:** `c8ec07af4b1ce59b629d2f55f0984a011de08eda`.
- **Workflow:** [Android CI #1566](https://github.com/sudo-love-me/FORMA/actions/runs/52699276407) — passed on this exact head.
- **Checks:** locked dependency verification, Android build, JVM tests, Android lint, instrumentation tests, emulator install/launch smoke test, dependency vulnerability review and OSV scan passed. The optional Dependency Review prerequisite was skipped and is not counted as a pass.
- **Artifact:** `forma-debug-apk`, artifact ID `18219392969`, produced from this exact head. This is a debug build, not production-signed. The prior Galaxy A07 acceptance was performed on the same application-code commit `fbfebc6517b54dc4af0be4f02fadb9f6d33e7bcc`; the intervening `c8ec...` changes were documentation-only.
- **Physical-device report:** Founder-reported Galaxy A07 ATP-025 selected-text import and whole-page rejection passed; ATP-026 disclosure/cancel and external search handoff passed. Android/Chrome versions were not recorded. Galaxy A33 and broader Study/Work/accessibility/lifecycle acceptance remain outstanding.

## PR #95 — pre-copy bounds for Android research Sharesheet text

- **Finding:** FormaResearchImportPolicy converted untrusted CharSequence extras to String before enforcing the 16,000-character bound in direct-text and duplicate-EXTRA_TEXT paths.
- **Correction:** Check CharSequence.length before conversion. Existing UTF-16, UTF-8 byte, control-character, and payload validation remains in force after the bounded conversion.
- **Regression tests:** Oversized CharSequence fixtures throw from toString(); direct and duplicate-extra paths must return OVERSIZED_TEXT without converting the input.
- **Commits:** 1972db7ec1062196c39ece63be8413ccc196eeaf, 325886e1ade861050ba5b575f201c9bd424a94bf, ae6d2f7cd8b9387ac6d78bacfd4cbefbf992fc58.
- **Verification:** No exact-head workflow run has been returned for the latest implementation/documentation head. Android CI #1576 passed on the preceding head and does not verify these changes. No new test result is claimed.
- **Physical-device status:** Study/Work selection, broader accessibility/lifecycle/theme checks and Galaxy A33 acceptance remain outstanding.

## PR #95 — compact AI header layout correction

- **Finding:** The FORMA AI header placed its title/subtitle column beside the Close action without assigning the text column a bounded weight. On narrow widths or increased font scale, the unweighted text could compete with the action for horizontal space.
- **Correction:** The title/subtitle column now uses the remaining row width, leaving the Close action a stable measured width.
- **Verification:** Source-level layout review completed. Exact-head Android CI is pending for the code and documentation commits. Physical compact-width and large-font acceptance remains outstanding.

## PR #95 — research import screen theme consistency

- **Finding:** The standalone Sharesheet import Activity used the default Material 3 theme rather than FORMA's configured palette and user theme/font-scale preferences. It could appear visually inconsistent with the main app and ignore the selected light/dark appearance.
- **Correction:** `FormaTheme` is now package-internal and reused by the import Activity. The Activity reads the same `forma_preferences` theme mode and font scale as the main workspace, with the font scale bounded to the supported setting range.
- **Verification:** Source-level theme wiring reviewed. Exact-head Android CI is pending. Physical-device visual checks remain required for both light and dark themes and larger font settings.

- Follow-up: the import Activity now rejects non-finite stored font-scale values and clamps finite values to the same 0.85–1.20 range exposed by Settings. Commit: `d0b2a553a7725d2505c0b7d36e4b6c9c6d373de5`.
- The latest head is `d0b2a553a7725d2505c0b7d36e4b6c9c6d373de5`; exact-head CI is pending and earlier green runs do not verify this follow-up.

## PR #95 — current exact-head verification and integration blocker

- **Verified head:** `4322abb9bf51c8178564d0c10d255860a9e56dbd`.
- **Android CI:** [run #1738](https://github.com/sudo-love-me/FORMA/actions/runs/52963272126) passed on this exact head. Locked dependency verification, Android build, JVM tests, lint, instrumentation, emulator install/launch, OSV scan and dependency vulnerability review passed.
- **Dependency Review limitation:** prerequisite skipped because repository dependency-graph configuration is not enabled; this is not a pass.
- **Integration blocker:** PR #95 and PR #94 both register FORMA for Android `ACTION_SEND` + `text/plain`. Merging both unchanged can expose duplicate share targets and ambiguous routing. Canonical share-target consolidation requires the founder's pending product decision; no consolidation is implied by this CI result.
- **Physical-device status:** theme, compact layout, large-font, Study/Work and full share-import acceptance remain outstanding.
- **Governance:** PR remains open/draft/unmerged.


## PR #95 — bounded CharSequence copy hardening (31 December 2026)

- **Finding:** The prior length check still called untrusted `CharSequence.toString()` / append conversion after checking the declared length. A hostile implementation could return a larger string or throw during conversion, bypassing the intended bounded-copy guarantee.
- **Correction:** Copy exactly the validated UTF-16 code-unit count into a bounded `StringBuilder`; do not invoke the untrusted object's `toString()`. Apply the same policy to direct text, ClipData items, duplicate text extras and the optional subject. Runtime failures during length/access reject the payload safely.
- **Regression tests:** Verify that a hostile `toString()` is never called for direct or ClipData text, and that a throwing character accessor is rejected without propagating an exception.
- **Implementation commit:** `232e60a7bc0f4efcd10db0d556ea9dd618cffa75`.
- **Test commit / exact application-code head:** `b912c2177c47356076564fec20dcd154e131421d`.
- **Android CI:** [run #1751](https://github.com/sudo-love-me/FORMA/actions/runs/52972458413) passed on the exact head `b912c2177c47356076564fec20dcd154e131421d`. Android build, JVM tests, lint, instrumentation/emulator smoke, OSV scan and dependency vulnerability review passed.
- **Dependency Review limitation:** prerequisite skipped because repository dependency-graph configuration is not enabled; not counted as a pass.
- **Physical-device status:** Existing Galaxy A07 selected-text import evidence predates this change. The new hostile-input cases are automated; broader Galaxy A07/A33 theme, accessibility, Study/Work and lifecycle acceptance remains outstanding.
- **Integration blocker:** PR #94 and PR #95 still declare the same Android plain-text share action. Consolidation requires the unresolved founder product decision; this correction does not alter routing.

## PR #95 — AI Unified Home exact-head verification

- **Verified head:** `625f512cd142fed91ea1a4392426efcde3c24c18` on `feature/forma-ai-pilot-shell`.
- **Android CI:** [run #1752](https://github.com/sudo-love-me/FORMA/actions/runs/52973533832) passed on this exact head.
- **Result:** Android build, JVM tests, lint, emulator instrumentation/install/launch smoke tests, dependency vulnerability review and OSV scan passed. The optional Dependency Review prerequisite was skipped because repository dependency-graph configuration is not enabled. PR #95's dedicated ACTION_SEND text/plain import activity overlaps PR #94's MainActivity share registration; canonical share-target consolidation remains pending. Production AI, cloud processing and authentication are not approved by this pilot. Physical-device acceptance remains pending beyond previously recorded founder-reported A07 cases.
- **Governance:** PR #95 remains open and draft. This evidence does not authorize merge or modify `main`.

## PR #95 — latest documentation-inclusive exact-head verification

- **Verified head:** `27f824dab8d7452a63849cacfc185d49a450fcb4` on `feature/forma-ai-pilot-shell`.
- **Android CI:** [run #1762](https://github.com/sudo-love-me/FORMA/actions/runs/52979409242) passed on this exact head, including locked dependency verification, Android build, JVM tests, lint, emulator instrumentation/install/launch, dependency vulnerability review and OSV scan. 
- **Dependency Review limitation:** prerequisite skipped because repository dependency-graph configuration is not enabled; it is not counted as a pass.
- **Outstanding:** canonical ACTION_SEND share-target consolidation with PR #94 and remaining physical-device acceptance remain pending.
- **Governance:** PR remains open and draft; no merge or change to `main`.
