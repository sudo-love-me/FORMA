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


## PR #97 — SAF default output directory corrected task register and exact-head verification (2 January 2027)

- **Exact PR head:** `c8b674186e49e69bb0b74c8db3c1c551011534fb`.
- **Android CI:** [run #2028](https://github.com/sudo-love-me/FORMA/actions/runs/53249599315) completed successfully on this exact head.
- **Passed:** Android build, JVM tests, Android lint, emulator instrumentation, emulator install/launch smoke test, OSV dependency scan and dependency-vulnerability review.
- **Dependency Review condition:** the separate prerequisite-guard job was skipped by its configured condition; the dependency-vulnerability review job itself passed. The GitHub repository Dependency Graph is enabled.
- **Documentation correction:** restored the complete outstanding-work register after a prior documentation commit had unintentionally replaced the 198-line task register with a short diagnostic note. The restored register preserves existing task content and records the exact-head CI evidence.
- **Governance:** active ruleset #30490710 now requires `Build, test, and emulator smoke test` and `OSV dependency vulnerability scan / osv-scan`; strict/up-to-date status enforcement is enabled. The ruleset is active and protects `main`.
- **Outstanding:** PR #96/#97 combined integration review and Galaxy A07/A33 physical-device SAF acceptance. PR #97 remains open and draft; `main` is unchanged.


## PR #99 documentation correction — current PR overlap inventory (2 January 2027)

- **PR #99 exact head before this documentation correction:** `585fbc0379246b5d2ede51d9e88508e4f2a111c3`; CI #2029 passed on that exact head.
- **Current changed-file intersection:** PR #96 and PR #97 share 17 changed paths, not 13. The intersection includes `MainActivity.kt`, `FormaFilesScreen.kt`, document/export screens and SAF-related code.
- **Correction:** `FormaSheetsScreen.kt` is not in the current PR #96/#97 changed-file intersection. The task register and project status now describe the actual 17-file overlap and do not incorrectly block Sheets work on that file. Sheets work remains sequenced after the real SAF/export integration review.
- **Scope:** documentation-only correction. This does not resolve or certify combined-branch runtime behavior. PR #96/#97 remain separate open draft PRs; no merge or rebase performed.


## PR #99 — exact-head documentation and overlap-inventory verification (2 January 2027)

- **Exact PR head:** `35784ed536fed15977d4de7fe7ffe5f8d5cd914f`.
- **Android CI:** [run #2030](https://github.com/sudo-love-me/FORMA/actions/runs/53251658778) completed successfully on this exact head.
- **Passed:** Android build, JVM tests, Android lint, emulator instrumentation, emulator install/launch smoke test, OSV dependency vulnerability scan and dependency-vulnerability review.
- **Skipped:** separate dependency-review prerequisite guard, by its configured condition. Repository Dependency Graph is enabled.
- **Scope:** documentation-only correction of the 17-file PR #96/#97 changed-file intersection and removal of the inaccurate shared `FormaSheetsScreen.kt` claim.
- **PR state:** open, draft and unmerged. `main` unchanged.


## PR #97 — cancellation-safe file workflow follow-up (2 January 2027)

- **Current exact PR head:** `8018ddcc575efbd267c0d5dc9765683294d5ba97`.
- **Android CI:** [run #2036](https://github.com/sudo-love-me/FORMA/actions/runs/53256362404) is in progress on this exact head. It is not yet counted as passed.
- **Previous exact-head pass:** run #2032 passed on `17b6199d8dd8688808e1532aa8076be482ac64ba`, including SAF persistable-grant intent flags, Android build, JVM tests, lint, instrumentation, emulator launch, OSV and dependency vulnerability review.
- **Code-review correction:** 27 `MainActivity.kt` exception handlers now rethrow coroutine cancellation rather than converting it to a normal file/provider error. Added a shared guard and JVM tests for cancellation and ordinary I/O failure behavior.
- **Integration:** #90/#96/#97 combined-tree verification is still outstanding; independent PR runs do not verify their overlapping files. Physical-device acceptance remains pending on Galaxy A07/A33.
- **Governance:** PR #97 remains open and draft; no merge or main-branch change has occurred.

## PR #100 — full pre-device integration exact-head verification (2 January 2027)

- **Application-code integration head:** 102e3cdf8916e35aa9860a01c79160e8d5c3ca4b on integration/forma-pre-device-2027-01-02.
- **Android CI:** run #2044 completed successfully on this exact head.
- **Passed:** locked dependency verification; Android and prototype builds; JVM and prototype-core tests; Android lint; emulator instrumentation; FORMA install/launch; real offline llama.cpp inference; OSV scan; dependency vulnerability review.
- **Skipped:** optional GitHub Dependency Review prerequisite because repository Dependency Graph / opt-in configuration is unavailable. This is not counted as a pass.
- **Artifact:** forma-debug-apk, artifact ID 18450145919, retention 14 days. Workflow upload paths include both app/build/outputs/apk/debug/*.apk and prototype-android/build/outputs/apk/debug/*.apk. Debug build only; not production-signed.
- **Included work:** Guided Study Path (#90), local inference prototype (#93), Motion (#96), Default Output Directory / SAF (#97), FORMA AI Home pilot (#98), and Research Online (#94 already merged into main).
- **Physical-device status:** Galaxy A07/A33 model import, inference performance, cancellation/reload, memory, thermal, file-provider, accessibility, font-scaling, Sharesheet and external-search chooser acceptance remain Not Run. Emulator success does not establish physical-device acceptance.
- **Governance:** PR #100 remains open/draft; source PRs #90/#93/#96/#97/#98 and documentation PR #99 remain open/draft. No merge, close or main-branch modification was performed.

## PR #100 — documentation and combined navigation test follow-up

- **Current exact head:** 4408da6ce8aea584ac1d69d79ee2e0056a15ee29.
- Added the combined resolver sequence regression test: AI Home open → accepted Research Online share → Research Online foreground → Back → AI Home restored.
- Reconciled traceability for Motion, Default Output Directory, Guided Study Path, local inference prototype and AI Home pilot; renumbered physical test IDs to ATP-037 (local inference), ATP-038 (external search) and ATP-039 (AI Home).
- **Exact-head CI:** run #2045 is queued. Run #2044 is not claimed as verification for this follow-up commit.

## PR #93 — native model-load cancellation exact-head verification (2 January 2027)

- **Exact PR head:** 119966cec40a48fb4abcc8e3e807d5b66df2e747.
- **Android CI:** run #2043 passed on this exact head.
- **Passed:** prototype/core regression tests, Android build/lint, emulator instrumentation, install/launch and real offline llama.cpp inference, plus OSV and dependency vulnerability review.
- **Correction:** native cancellation reset now runs on the serialized worker immediately before model load; a queued cancellation cannot be erased. Cancellation is checked before publishing READY and cancelled native resources are unloaded safely.
- **Physical-device status:** Galaxy A07/A33 model import, sustained inference, cancellation/reload, memory, thermal and stability acceptance remain Not Run.

## PR #97 — SAF picker grant contract exact-head verification (2 January 2027)

- **Exact PR head:** 8018ddcc575efbd267c0d5dc9765683294d5ba97.
- **Android CI:** run #2036 passed on this exact head.
- **Correction:** custom ACTION_OPEN_DOCUMENT_TREE and ACTION_CREATE_DOCUMENT intents request persistable URI grants; tree selection also requests prefix access. Instrumentation assertions cover the contract.
- **Physical-device status:** SAF provider grant persistence, output-folder navigation, cancellation and revocation acceptance remain Not Run on Galaxy A07/A33.
## PR #97 — cancellation-safe Library import verification (2 January 2027)

- **Code head:** 680b7f0162083597dc4baf8b2ac22b52d80676c3 on feature/default-output-directory.
- **Android CI:** [run #2083](https://github.com/sudo-love-me/FORMA/actions/runs/53265735044) passed on this exact code head.
- **Passed:** locked dependency verification, Android build, JVM tests, Android lint, emulator instrumentation, FORMA install/launch, OSV and dependency-vulnerability review.
- **Regression coverage:** provider-query cancellation is rethrown unchanged; interrupted provider queries are not converted into ordinary metadata fallback; normal metadata failures remain eligible for safe fallback.
- **Debug artifact:** forma-debug-apk, artifact ID 18453230564. ZIP SHA-256 349960889e3cc8c619187453148491bf90b5cf94bc61a1a0e8890a304e5d7703; app-debug.apk SHA-256 038530d1b4bcc85b938ec87f1b7d668808c5c362d80bd4a581435e860924dc4f.
- **Documentation-inclusive head:** 1a330b707c81ba8dce1fa255ec3f364f313416f9; exact-head run #2085 is in progress at this snapshot.

## PR #100 — combined pre-device integration exact-head verification (2 January 2027)

- **Exact application-code head:** 9e2e6f8fcc753f76810d462a64944a98bf91b9c9 on integration/forma-pre-device-2027-01-02.
- **Android CI:** [run #2084](https://github.com/sudo-love-me/FORMA/actions/runs/53265750375) passed on this exact head.
- **Passed:** locked dependency verification; Android and prototype builds; JVM and prototype-core tests; Android lint; emulator instrumentation; FORMA install/launch; real offline llama.cpp inference; OSV scan; dependency-vulnerability review.
- **Dependency Review:** the actual dependency-vulnerability review job passed. The separate conditional prerequisite guard was skipped; skipped is not a pass.
- **Combined artifact:** forma-debug-apk ID 18452708797. ZIP SHA-256 f94ce3f40f9e72cc48f90e673cb01c172289e23bf52e879a6830d3be1cf48605. app-debug.apk SHA-256 3dbd06b891b4d2ce24e694408c7a6add581bf79d9d8346fb22764afc4de401dc. prototype-android-debug.apk SHA-256 472d2acde7e143ea4f70c65f036d314e996b42fbe83e1d0522b45bbb74f7541d. Artifact expires 16 January 2027; debug only, not production-signed.
- **Physical-device status:** Galaxy A07/A33 acceptance remains Not Run. ATP-021–ATP-040 cover the integrated feature set; emulator success is not physical-device acceptance.
- **Governance:** PR #100 remains open/draft; source PRs #90/#93/#96/#97/#98 and docs PR #99 remain open/draft. Main remains unchanged.
