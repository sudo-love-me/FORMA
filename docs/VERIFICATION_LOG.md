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


## Historical PR #91 — hybrid online research architecture (superseded)

- **Workflow:** [Android CI run #1489](https://github.com/sudo-love-me/FORMA/actions/runs/52646571271)
- **Exact PR head tested:** `8e29310c4f21453a6625afd2fd86dd3364b85da8` — documentation-only commit on `docs/bundled-local-ai-network-architecture`.
- **Result:** passed — strict dependency-lock verification, Android build, JVM unit tests, Android lint, emulator boot, instrumentation tests, and emulator install/launch smoke test. OSV dependency vulnerability scan and dependency vulnerability review passed.
- **Skipped:** optional GitHub Dependency Review prerequisite; repository Dependency Graph / workflow opt-in is unavailable. This is not counted as a pass. OSV coverage remains limited to `app/gradle.lockfile`.
- **Scope:** ADR-0011, hybrid research interaction and provider boundaries, threat scenarios THR-023–THR-027, and architecture/security/roadmap reconciliation. No application code, INTERNET permission, provider, credential, network client or runtime dependency was added.
- **Physical-device status:** no physical-device test was required for this documentation-only PR. Existing AI/runtime physical-device evaluation remains outstanding.
- **PR state:** open, draft and unmerged; `main` unchanged.


## Draft PR #91 — latest exact-head verification

- **Workflow:** [Android CI run #1490](https://github.com/sudo-love-me/FORMA/actions/runs/52648766749)
- **Exact PR head tested:** `7544a66d655fd14091dfcb99ee2b5f348343c011` on `docs/bundled-local-ai-network-architecture`.
- **Result:** passed — locked dependency verification, Android build, JVM unit tests, Android lint, emulator boot, instrumentation tests, emulator install/launch smoke test, OSV scan and dependency vulnerability review.
- **Skipped:** optional GitHub Dependency Review prerequisite because repository Dependency Graph / opt-in configuration is unavailable. OSV coverage remains limited to `app/gradle.lockfile`.
- **Scope:** security threat register, research source traceability and exact-head verification reconciliation. Documentation only; no runtime or network behavior changed.
- **PR state:** open, draft and unmerged; `main` unchanged.

## Draft PR #91 — provider feasibility assessment exact-head verification

- **Workflow:** [Android CI run #1506](https://github.com/sudo-love-me/FORMA/actions/runs/52653638542)
- **Exact PR head tested:** `c92ff346a7c309b60cff639f45f1af15fe052938` on `docs/bundled-local-ai-network-architecture`.
- **Result:** passed — Android build, unit tests, lint, emulator boot, instrumentation tests, emulator install/launch smoke test, dependency vulnerability review and OSV dependency vulnerability scan.
- **Skipped:** optional GitHub Dependency Review prerequisite because repository Dependency Graph / opt-in configuration is unavailable. OSV coverage remains limited to `app/gradle.lockfile`.
- **Scope:** provider feasibility assessment; documentation only. No application code, permission, runtime dependency or network behavior changed.
- **PR state at verification:** open, draft and unmerged; `main` unchanged.
- **Follow-up:** this Google Programmable Search Element terms/coverage addendum is a subsequent documentation commit and requires its own exact-head CI run; run #1506 does not verify that later commit.


## Historical provider assessment — keyless search options (superseded; no integration)

- **Scope:** desk review of You.com keyless MCP, Firecrawl keyless MCP and LangSearch free plan against zero-spend, mobile secret handling, end-user terms, retention, source attribution and availability.
- **Recommendation:** You.com keyless MCP is the leading candidate for a founder-approved limited POC, not a production provider. Its AUP/end-user terms and free-tier retention posture require explicit review.
- **No implementation:** no provider requests, API keys, accounts, Android INTERNET permission, MCP client or network dependency added.
- **Verification:** this documentation change requires exact-head Android CI; prior runs do not verify it.


## PR #91 — founder scope reconciliation

The founder cancelled Research Online and general web-search integration while directing that the existing YouTube functionality be retained. The PR is being re-scoped to preserve the local-AI architecture, bundled-model decision, runtime evaluation, and the separate YouTube security boundary. The hybrid-research ADR and provider-feasibility document are removed; architecture, roadmap, security and traceability references are reconciled. Historical CI runs above apply only to their recorded earlier commits. The revised head requires a new exact-head Android CI run; no prior run is carried forward as verification of this change.


## PR #91 — isolated You.com MCP synthetic-data POC (2026-12-30)

- **Exact tested commit:** `5f75a292b52afdba1ce04f602893bfa2d39b7044` on `docs/bundled-local-ai-network-architecture`.
- **Live provider verification:** guarded You.com MCP workflow #9, run `52712802854`, passed on the exact code commit. Three tools were discovered; five search results were returned; an HTTPS `tokyope.dfa.gov.ph` source was extracted; 15,402 characters were processed in memory; the dated officeholder terms matched. Search/page content was not written to logs or files.
- **Offline contract verification:** 11 Node.js built-in tests passed in Android CI #1590 on the exact commit. Coverage includes MCP JSON/SSE parsing, request-ID matching, endpoint allowlisting, request safety flags, provider metadata handling, government-domain validation, extracted-text filtering, oversized responses and safe network failures.
- **Android CI:** run #1590, ID `52712809994`, passed on the exact commit. Locked dependency verification, Android build, unit tests, lint, emulator setup/boot, instrumentation tests, install/launch smoke test and diagnostic artifact upload all succeeded.
- **Security checks:** OSV dependency scan and dependency vulnerability review passed. The optional GitHub Dependency Review prerequisite was skipped because the repository configuration does not provide it; this is not counted as a pass.
- **Scope:** developer tooling and documentation only. No Android app source, INTERNET permission, runtime dependency, backend, cloud inference or local-model change.
- **Known POC limitation:** publication/update-date parsing, source-date freshness evaluation, user-facing citation records, per-request consent UI and local-model synthesis are not implemented by this POC.
- **PR state at verification:** open, draft and unmerged; `main` unchanged.


## Draft PR #91 — source-authority hardening and exact-head verification (30 December 2026)

- **Current PR head:** `81bc859f41aee13520d3fce789a7cd82a58ae0d5` on `docs/bundled-local-ai-network-architecture`.
- **Source-selection correction:** retrieval discovery remains scoped to the fixed synthetic Philippine-government query; extraction now accepts only HTTPS URLs whose hostname is exactly `pco.gov.ph`. Other government subdomains, including the previously selected Philippine Embassy in Tokyo, are rejected.
- **POC documentation:** root README now links and describes the isolated synthetic-only developer POC. The POC README clarifies the exact source host and that keyword presence is not date parsing or factual verification.
- **Live provider verification:** guarded You.com MCP workflow #21, run `52726501621`, passed on code commit `13ec431610ab88be2d37d258c2cc4dd35867a5db`: three tools discovered, five results, exact PCO source host, 15,982 extracted characters and synthetic keyword match. Content was not logged or persisted. Two earlier attempts returned no usable results; the query was broadened without relaxing the extraction allowlist.
- **Exact-head Android CI:** run #1597, ID `52726509310`, is in progress at the time of this entry. Offline MCP contract tests and dependency review/OSV jobs passed; Android build, unit tests, lint and emulator jobs have not yet completed. This is not recorded as a full CI pass.
- **Scope:** developer tooling and documentation only. No Android app source, INTERNET permission, runtime dependency, backend, cloud inference or model change.
- **POC limitations:** no publication-date parsing, source freshness scoring, user-facing citation validation, per-request consent UX, local-model synthesis or factuality evaluation.
- **Provider limitation:** default free-profile retention and end-user contractual obligations remain unresolved; synthetic-only internal evaluation only.
- **PR state:** open, draft and unmerged; `main` unchanged.


## PR #94 — Research Online bounded Sharesheet receiver exact-head verification (1 January 2027)

- **Exact PR head tested:** `3c2c38185ba18a8a220a34326be4a6a16dc55eeb`.
- **Android CI:** [run #1821](https://github.com/sudo-love-me/FORMA/actions/runs/52997130844) passed on this exact head.
- **Passed:** locked dependency verification, Android build, JVM tests, Android lint, emulator instrumentation tests, emulator install/launch smoke test, dependency vulnerability review and OSV dependency scan.
- **Skipped:** optional GitHub Dependency Review prerequisite because the repository dependency-graph prerequisite is not enabled. Skipped is not a pass.
- **Scope:** single MainActivity `ACTION_SEND` / `text/plain` receiver; bounded EXTRA_TEXT/text-only ClipData validation; URI, stream, nested-intent, malformed Unicode, unsupported control-character, oversized and conflicting-payload rejection; explicit preview/confirmation and session-only inbox.
- **Not established:** physical browser Sharesheet behavior and provider compatibility on Galaxy A07/A33. Emulator instrumentation confirms target registration, not real browser/provider acceptance.
- **PR state:** open, draft and unmerged. `main` unchanged.

## PR #94 — browser Sharesheet URI-metadata compatibility exact-head verification (1 January 2027)

- **Exact PR head tested:** `7e3c116f454fd74b976d5d8ea905fc06727c96eb`.
- **Android CI:** [run ID 53079904889](https://github.com/sudo-love-me/FORMA/actions/runs/53079904889) completed successfully on this exact head.
- **Passed:** locked dependency verification, Android build, JVM tests, Android lint, emulator instrumentation, emulator install/launch smoke test, dependency vulnerability review, and OSV dependency scan.
- **Skipped:** optional GitHub Dependency Review prerequisite because repository dependency-graph configuration is not enabled. Skipped is not a pass.
- **Security scope:** bounded text may be accepted alongside URI metadata in ClipData; URI-only ClipData entries are ignored and bounded EXTRA_TEXT is used only when present. No URI is opened, read, or resolved. Streams, nested intents, top-level data URIs, conflicting text, malformed/oversized text and unsupported controls remain rejected.
- **Regression coverage:** URI metadata with EXTRA_TEXT; URI-only ClipData with bounded EXTRA_TEXT fallback; URI-only payload without text rejection; existing hostile CharSequence, size, Unicode, and conflicting-payload cases.
- **Not established:** actual Chrome Sharesheet behavior on Galaxy A07/A33. The original failing Intent was not captured, so the fix is a bounded compatibility correction, not a confirmed root-cause attribution.
- **PR state:** open, draft and unmerged. `main` unchanged.

## PR #94 — Research Online task-register and physical-test-plan reconciliation exact-head verification (1 January 2027)

- **Exact PR head:** `64e6fbd96186057e4e10bdaf70f92c59b43b3a29` on `feature/research-source-contracts`.
- **Android CI:** [run #1871](https://github.com/sudo-love-me/FORMA/actions/runs/53080936046) completed successfully on this exact head.
- **Passed:** locked dependency verification, Android build, JVM tests, Android lint, emulator instrumentation, FORMA install/launch smoke test, dependency vulnerability review and OSV scan.
- **Skipped:** optional GitHub Dependency Review prerequisite because repository dependency-graph configuration is not enabled; skipped is not a pass.
- **Physical-device status:** ATP-030 Chrome page-share, selected-text share, URL-only share, preview/confirm/cancel and lifecycle checks remain Not Run on Galaxy A07/A33. The original failing Chrome Intent payload was not captured, so the compatibility correction is plausible but not proof of the original failure's exact cause.
- **Governance:** PR #94 remains open and draft. Shared Home/MainActivity integration with PR #98 and physical-device acceptance remain outstanding; `main` is unchanged.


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


## PR #97 — unreadable encrypted default-output reference recovery and exact-head verification (1 January 2027)

- **PR:** [#97 — Add optional default output directory using Android SAF](https://github.com/sudo-love-me/FORMA/pull/97).
- **Exact current head:** `ca7d0e88f27d8516a2366307d8ccb89bfa019dfb` on `feature/default-output-directory` (documentation-only clarification of fail-closed recovery when the encrypted folder URI cannot be decrypted).
- **Android CI:** [run #1849](https://github.com/sudo-love-me/FORMA/actions/runs/53070952310), ID `53070952310`, passed on this exact head. Android build, JVM tests, lint, emulator instrumentation, install/launch smoke test, dependency vulnerability review and OSV scan passed.
- **Skipped prerequisite:** GitHub Dependency Review remained skipped because the repository dependency-graph prerequisite is not enabled. This is not counted as a pass; OSV coverage remains limited to `app/gradle.lockfile`.
- **Scope:** documentation-only. The change clarifies that an unreadable encrypted URI must not be replaced or cleared because FORMA cannot safely identify and reconcile its SAF grant. Normal save pickers remain available.
- **Outstanding:** combined PR #96/#97 integration verification and Galaxy A07/A33 provider/grant-lifecycle acceptance (ATP-024–ATP-029) remain pending. This CI run does not close those gates.
- **Governance:** PR #97 remains open and draft. No merge or change to `main` is authorized by this verification.

## PR #94 — Research Online bounded Sharesheet receiver exact-head verification (1 January 2027)

- **Exact PR head tested:** `3c2c38185ba18a8a220a34326be4a6a16dc55eeb`.
- **Android CI:** [run #1821](https://github.com/sudo-love-me/FORMA/actions/runs/52997130844) passed on this exact head.
- **Passed:** locked dependency verification, Android build, JVM tests, Android lint, emulator instrumentation tests, emulator install/launch smoke test, dependency vulnerability review and OSV dependency scan.
- **Skipped:** optional GitHub Dependency Review prerequisite because the repository dependency-graph prerequisite is not enabled. Skipped is not a pass.
- **Scope:** single MainActivity `ACTION_SEND` / `text/plain` receiver; bounded EXTRA_TEXT/text-only ClipData validation; URI, stream, nested-intent, malformed Unicode, unsupported control-character, oversized and conflicting-payload rejection; explicit preview/confirmation and session-only inbox.
- **Not established:** physical browser Sharesheet behavior and provider compatibility on Galaxy A07/A33. Emulator instrumentation confirms target registration, not real browser/provider acceptance.
- **PR state:** open, draft and unmerged. `main` unchanged.

## PR #94 — browser Sharesheet URI-metadata compatibility exact-head verification (1 January 2027)

- **Exact PR head tested:** `7e3c116f454fd74b976d5d8ea905fc06727c96eb`.
- **Android CI:** [run ID 53079904889](https://github.com/sudo-love-me/FORMA/actions/runs/53079904889) completed successfully on this exact head.
- **Passed:** locked dependency verification, Android build, JVM tests, Android lint, emulator instrumentation, emulator install/launch smoke test, dependency vulnerability review, and OSV dependency scan.
- **Skipped:** optional GitHub Dependency Review prerequisite because repository dependency-graph configuration is not enabled. Skipped is not a pass.
- **Security scope:** bounded text may be accepted alongside URI metadata in ClipData; URI-only ClipData entries are ignored and bounded EXTRA_TEXT is used only when present. No URI is opened, read, or resolved. Streams, nested intents, top-level data URIs, conflicting text, malformed/oversized text and unsupported controls remain rejected.
- **Regression coverage:** URI metadata with EXTRA_TEXT; URI-only ClipData with bounded EXTRA_TEXT fallback; URI-only payload without text rejection; existing hostile CharSequence, size, Unicode, and conflicting-payload cases.
- **Not established:** actual Chrome Sharesheet behavior on Galaxy A07/A33. The original failing Intent was not captured, so the fix is a bounded compatibility correction, not a confirmed root-cause attribution.
- **PR state:** open, draft and unmerged. `main` unchanged.

## PR #94 — Research Online task-register and physical-test-plan reconciliation exact-head verification (1 January 2027)

- **Exact PR head:** `64e6fbd96186057e4e10bdaf70f92c59b43b3a29` on `feature/research-source-contracts`.
- **Android CI:** [run #1871](https://github.com/sudo-love-me/FORMA/actions/runs/53080936046) completed successfully on this exact head.
- **Passed:** locked dependency verification, Android build, JVM tests, Android lint, emulator instrumentation, FORMA install/launch smoke test, dependency vulnerability review and OSV scan.
- **Skipped:** optional GitHub Dependency Review prerequisite because repository dependency-graph configuration is not enabled; skipped is not a pass.
- **Physical-device status:** ATP-030 Chrome page-share, selected-text share, URL-only share, preview/confirm/cancel and lifecycle checks remain Not Run on Galaxy A07/A33. The original failing Chrome Intent payload was not captured, so the compatibility correction is plausible but not proof of the original failure's exact cause.
- **Governance:** PR #94 remains open and draft. Shared Home/MainActivity integration with PR #98 and physical-device acceptance remain outstanding; `main` is unchanged.


## PR #97 — conservative SAF grant cleanup for unreadable references (1 January 2027)

- **Implementation commits:** `49dfe56ce02ce005c26d1e0a0b6c87e602660514` and follow-up `ee5f5dca79dc5f95f027138cc0e32fbe0b35db04`.
- **Correction:** `SafTreeStore.releaseTreeGrantIfUnused` previously treated an unreadable encrypted browser URI as if no browser reference existed. Cleanup now models the browser reference as tri-state (present, absent, unknown). Unknown browser, recent-document or collection reference state conservatively retains read access. Write access is downgraded only when the default-output reference is known absent; if the default-output encrypted reference itself is unreadable, its existing fail-closed check preserves the grant.
- **Regression coverage:** `DefaultOutputDirectoryTest.safTreeGrantCleanupRetainsReadGrantForUnknownReferences` covers known absence, known references and unknown browser/recent/collection states.
- **Exact-head Android CI:** pending for the current PR #97 head. Earlier run #1968 passed on `6cbe528c90a725c8819e79036f2080acc1701b58`, not on these newer commits.
- **Outstanding:** PR #96/#97 combined-tree integration and Galaxy A07/A33 provider/grant-lifecycle acceptance (ATP-024–ATP-029).
- **Governance:** PR #97 remains open and draft; `main` is unchanged.


## PR #97 — safe file-operation errors and non-PII diagnostics (1 January 2027)

- **Implementation commit:** `90b52ebfee0f9b5cb48ae41488192b3303b18f9d`.
- **Correction:** MainActivity file import/export/open flows and Backup Restore no longer display raw exception messages. A provider exception may contain a private URI, filename, filesystem path or account/provider metadata. UI now uses authored fallback messages, with generic permission and I/O explanations.
- **Diagnostics:** Backup operation logging records only fixed operation labels and exception class names; existing external-file diagnostics retain the same non-PII pattern.
- **Regression tests:** `FormaSafeFileErrorTest` covers SecurityException, IOException and generic failure fallback behavior, asserting provider URI/path details are not exposed.
- **Exact-head Android CI:** pending; the prior PR #97 run #1968 does not include this commit.
- **Outstanding:** PR #97/main integration, exact-head CI and Galaxy A07/A33 SAF/provider acceptance remain pending.


## PR #97 — resume first export after optional folder selection (1 January 2027)

- **Implementation commit:** `a8ad2e151e1dbc7d91f8d657c9978976c5d075e6` plus the deferred-save continuation implementation immediately preceding it.
- **Defect:** the previous helper returned after showing the first-export default-folder prompt but did not retain the initiating save request. The save dialog therefore never opened after the user chose a folder; the user had to retry the export. A still-loading preference also returned a defer signal without showing a prompt, dropping the action.
- **Correction:** the create-document helper now passes a typed continuation to the prompt owner. MainActivity retains the pending continuation until folder selection, Not now, picker cancellation or grant failure, then resumes the same export with the selected folder or normal picker. A still-loading preference falls back to the normal picker immediately.
- **Lifecycle:** the prompt is transient and not restored independently from its in-memory continuation. A configuration recreation dismisses the transient prompt rather than showing a stale prompt with no pending save.
- **Regression tests:** DefaultOutputDirectoryTest verifies the deferred continuation receives the selected folder, and that a configured folder or declined prompt does not defer the save.
- **Exact-head CI:** pending after this implementation and documentation batch. Physical acceptance ATP-024 must verify selection, skip and cancellation paths on Galaxy A07/A33.


## PR #97 — default output folder picker launch failure recovery (1 January 2027)

- **Code-review finding:** The Settings entry point launched the SAF tree picker without exception handling. The first-export prompt had local handling, but a failed launch could leave the pending export continuation unresolved.
- **Correction:** Both entry points now use one guarded picker-launch helper. Failures are logged without URI/document content, shown through a safe user-facing error, and the pending export resumes through Android's normal save picker when applicable.
- **Verification:** A fresh exact-head Android CI run is required. Prior run #1996 applies only to the preceding branch head.
- **Security scope:** No new permission, dependency, network path or storage mode. SAF grants remain user-selected and persisted only through the existing encrypted store.


## PR #97 — default output directory exact-head verification (1 January 2027)

- **Exact application-code head:** `2733f063c7e6227ce7481d7378e3194ad6f294a4`.
- **Android CI:** [run #2005, attempt 2](https://github.com/sudo-love-me/FORMA/actions/runs/53140113383/attempts/2) passed on this exact head after the initial attempt failed because ADB reported the emulator offline during the final install/launch smoke step. The retry passed; no application crash/assertion failure was found in the first attempt's log.
- **Passed on retry:** dependency verification, Android build, unit tests, lint, instrumentation, emulator install/launch smoke, OSV and dependency-vulnerability review.
- **Skipped:** GitHub Dependency Review prerequisite because repository dependency-graph configuration is not enabled; not a pass.
- **Debug APK artifact:** `forma-debug-apk`, ID `18402640063`, expires 15 January 2027. Debug build only; not production-signed.
- **Code-review correction:** both Settings and first-export entry points use a guarded SAF folder-picker launcher; failure resumes a pending export through Android's normal save picker.
- **Physical acceptance:** ATP-036 remains Not Run on Galaxy A07/A33.


## PR #97 — direct SAF import picker correction (2 January 2027)

- **Implementation commit:** `4e23fbb3ae50935f65460848a958b8a8f4fc1acb` updates the Files import callback so Android's multi-document SAF picker is launched without requiring a separate persisted folder-tree grant. Access remains limited to the documents explicitly selected in the picker.
- **Regression-test commit:** `37e7939b58854397e244508b1b67a2955c9a9c3c` adds instrumentation coverage for the `OpenMultipleDocuments` intent contract: `ACTION_OPEN_DOCUMENT`, `CATEGORY_OPENABLE`, and MIME type.
- **Exact-head CI:** not yet available for head `37e7939b58854397e244508b1b67a2955c9a9c3c`; prior passing runs are not counted for these changes.
- **Physical acceptance:** not performed. Galaxy A07/A33 import, cancellation, permission revocation and provider behaviour remain pending.


- **Follow-up:** corrected the actual Library Files `onImportDocuments` callback as well as the Settings import entry point; both now invoke the same SAF multi-document picker without requiring a folder-tree grant. A folder-tree grant remains relevant only to scoped folder browsing. The change is included in commit `082ebd27c04732cda6b8d47f89ec1527e1105ca9`.
