# Current verification boundary — 2 January 2027

- **PR #100 exact head:** f6399055f1aed8b20b89ec7579c7bfeaa40050c1 on integration/forma-pre-device-2027-01-02; base main remains 5698ee5e7cc099a26d50c661311099b81432956f.
- **JVM regression coverage authored:** DraftMigrationPolicyTest covers absent, valid, corrupt, blank and throwing ciphertext validation.
- **Android instrumentation coverage authored:** DraftStoreFailureInstrumentedTest exercises production TextDraftStore and EditorDraftStore load/save paths. It covers unreadable encrypted values, injected crypto/Keystore encrypt/decrypt failures, empty-autosave retention, failed SharedPreferences commits, direct legacy-to-current text/CSV/presentation migration, failed read-back verification and no plaintext fallback when encrypted data is unreadable.
- **Exact-head Android CI:** [run #2178](https://github.com/sudo-love-me/FORMA/actions/runs/53294215498) is pending on this SHA. Run #2177 targeted the preceding commit and does not verify this documentation-inclusive head. No full CI pass is claimed.
- **Physical acceptance:** ATP-041/042 remain Not Run on Galaxy A07/A33. Same-signer controlled update APKs and production signing custody remain outstanding.

---



## PR #97 — Android instrumentation contract correction (2 January 2027)

- **Failed exact-head run:** [Android CI #2025](https://github.com/sudo-love-me/FORMA/actions/runs/53246277315), run ID `53246277315`, on commit `abe0214adfbda49ce1121a31f9372566c87d90f9`.
- **Failing test:** `DefaultOutputDirectoryContractTest.fileImportUsesAndroidSafDocumentPickerWithoutFolderTreeContract`, assertion at line 24. The test expected `CATEGORY_OPENABLE` on AndroidX `OpenMultipleDocuments`; the contract does not guarantee that category. The correct assertions are `ACTION_OPEN_DOCUMENT`, `EXTRA_ALLOW_MULTIPLE=true`, and requested MIME type.
- **Fix:** commit `69a5a979ba098d2017b5cfb9198244d45c1fda83` updates only the instrumentation contract assertion. The production SAF implementation is unchanged.
- **Successful exact-head verification:** [Android CI #2026](https://github.com/sudo-love-me/FORMA/actions/runs/53247480649) passed on `69a5a979ba098d2017b5cfb9198244d45c1fda83`.
- **Passed:** strict dependency verification, Android build, JVM tests, Android lint, emulator boot, instrumentation tests, install/launch smoke, OSV scan and dependency vulnerability review.
- **Skipped:** GitHub Dependency Review prerequisite because repository dependency-graph configuration is not enabled. This is not a pass.
- **Physical-device status:** ATP-024–ATP-029 remain Not Run on Galaxy A07/A33. Emulator CI does not establish SAF provider behavior on physical devices.
- **Integration/governance:** PR #96/#97 combined-tree verification and required status-check ruleset configuration remain outstanding. PR #97 remains open and draft; `main` remains unchanged.


## PR #97 — SAF grant flags and cancellation propagation follow-up (2 January 2027)

- **Previous exact-head CI:** Android CI [run #2032](https://github.com/sudo-love-me/FORMA/actions/runs/53255444598) passed on `17b6199d8dd8688808e1532aa8076be482ac64ba`. Android build, JVM tests, lint, instrumentation, emulator install/launch smoke, OSV and dependency vulnerability review passed. The separate Dependency Review prerequisite guard was skipped by condition.
- **SAF correction:** custom `ACTION_OPEN_DOCUMENT_TREE` and `ACTION_CREATE_DOCUMENT` intents request persistable URI grant flags; the directory picker also requests prefix access. Instrumentation assertions cover those contracts.
- **Follow-up code review:** found that broad `catch (Exception)` handlers could swallow coroutine cancellation during file workflows. Added cancellation rethrow to the 27 handlers in `MainActivity.kt`, plus a shared helper and JVM regression tests.
- **Current head:** `1201aaaec6c0a2ff1f9023ddfd9feaae6e8a6ed3`. A new exact-head Android CI run is required; run #2032 verifies the prior SAF-only commit, not this cancellation correction.
- **Outstanding:** combined-tree verification across PR #90/#96/#97 and physical-device acceptance on Galaxy A07/A33. PR remains open and draft; `main` is unchanged.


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

## PR #90 — Guided Study Path and motion-scale correction exact-head verification (1 January 2027)

- **Exact application-code head:** `bea932b4cc6dd8107f13c2c8123c1b793b2d5156`.
- **Android CI:** [run #2004](https://github.com/sudo-love-me/FORMA/actions/runs/53139889612) passed on this exact head.
- **Passed:** Android build, unit tests, instrumentation/emulator smoke, lint, OSV and dependency-vulnerability review.
- **Skipped:** GitHub Dependency Review prerequisite because repository dependency-graph configuration is not enabled; not a pass.
- **Debug APK artifact:** `forma-debug-apk`, ID `18400644668`, expires 15 January 2027. Debug build only; not production-signed.
- **Physical acceptance:** Guided path, Study Studio compact layout, TalkBack, motion settings and A07/A33 provider/device behavior remain Not Run on hardware.
- **Integration:** PR #96 provides the shared motion provider; PR #90 still has a separate local motion observer/policy. Consolidate these when the combined Study tree is integrated.

## PR #90 — integrated Study UX exact-head verification (1 January 2027)

- **Exact application-code head:** `8ed0c2e2103401b3055b9821b59f9515a3c30828`.
- **Android CI:** [run #2014](https://github.com/sudo-love-me/FORMA/actions/runs/53142288303) passed on this exact head.
- **Passed:** dependency verification, Android build, unit tests (including shared motion policy and flashcard draft ownership), lint, instrumentation/emulator smoke and security scans.
- **Skipped:** GitHub Dependency Review prerequisite because repository dependency-graph configuration is not enabled; not a pass.
- **Debug APK artifact:** `forma-debug-apk`, ID `18403295604`, expires 15 January 2027. Debug build only; not production-signed.
- **Code-review corrections:** Study mode selector and Guided Study Path stages use full-width layouts; Study uses the shared app motion provider (no local observer); unsaved flashcard drafts are bound to a study-set ID and cleared on set change/exit.
- **Physical acceptance:** ATP-035 A07/A33 UI, font-scale, TalkBack, timer and draft-isolation tests remain Not Run.

## PR #96 — mainline-integrated motion system exact-head verification (1 January 2027)

- **Exact PR head:** `cdd9e49febfe79aa10594bbc9cd9ee20026a3c31`; current main `5698ee5e7cc099a26d50c661311099b81432956f` is the first parent and prior PR #96 head is the second parent.
- **Android CI:** [run #2003](https://github.com/sudo-love-me/FORMA/actions/runs/53139607000) passed on this exact head.
- **Passed:** Android build, unit tests, instrumentation/emulator smoke, lint, OSV and dependency-vulnerability review.
- **Skipped:** GitHub Dependency Review prerequisite because repository dependency-graph configuration is not enabled; not a pass.
- **Debug APK artifact:** `forma-debug-apk`, ID `18402231315`, expires 8 January 2027. Debug build only; not production-signed.
- **Physical acceptance:** A07 compact-layout corrections and A33 coverage remain Not Run. Historical A07 results in the motion implementation document are partial only and do not verify this exact head.
- **Integration:** PR #90 guided-study changes and PR #97 default-output changes remain separate and require a combined-tree review before merge.
## PR #98 — FORMA AI Unified Home pilot shell pre-rebase verification (1 January 2027)
- **Earlier isolated pilot baseline:** commit `42b0b639b8fe21842d5027485ef60234e8c88766`; Android CI run #1830 passed on that exact commit.
- **Latest pre-rebase PR head:** `a2ddd80f18e5dc5739c553caff5a885cc0bb78f6`; Android CI run #1883 passed on that exact PR head.
- **Passed scope:** offline contract tests, locked dependency verification, Android build, JVM tests, lint, emulator boot/instrumentation, emulator install/launch smoke test, dependency vulnerability review and OSV dependency scan.
- **Skipped:** optional GitHub Dependency Review prerequisite because repository Dependency Graph / opt-in configuration was unavailable. Skipped is not a pass.
- **Feature boundary:** local Study/Work context selection, strict bounded plain-text validation, transient in-memory context, disabled generation actions and explicit external-search disclosure. No production inference, model, API key, cloud fallback, network client, telemetry or INTERNET permission.
- **Not established:** physical-device accessibility, theme/font scaling, transient-context lifecycle and external-search chooser acceptance (ATP-026 and ATP-031). These are historical pre-rebase results; the integrated PR #98 branch requires new exact-head verification.
## PR #98 — integrated AI Home pilot exact-head verification (1 January 2027)
- **Exact application-code head:** `09d69294abe89ccd851e0b34388cef6e2e13bc30` on current main base `5698ee5e7cc099a26d50c661311099b81432956f`.
- **Android CI:** [run #1993](https://github.com/sudo-love-me/FORMA/actions/runs/53137696967) passed on this exact head.
- **Passed:** locked dependency verification, Android build, unit tests, lint, emulator instrumentation/boot/install/launch, OSV and dependency-vulnerability review.
- **Debug APK artifact:** `forma-debug-apk`, ID `18401675055`, expires 15 January 2027. Debug build only; not production-signed.
- **Feature boundary:** bounded local Study/Work context selection, transient in-memory context, disabled generation, and explicit external search chooser. No production inference, model, API key, cloud fallback, network client, telemetry or new INTERNET permission.
- **Physical acceptance:** ATP-031 and ATP-026 remain Not Run on Galaxy A07/A33. Emulator results do not establish TalkBack, OEM lifecycle, font scaling or chooser acceptance.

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

## PR #93 — local llama.cpp native lifecycle correction exact-head verification (1 January 2027)

- **Exact PR head tested:** `621af5ab28f96ba8d99d4df86bc6e05463e1514a`.
- **Android CI:** [run #1836](https://github.com/sudo-love-me/FORMA/actions/runs/53000537469) passed on this exact head.
- **Passed:** strict dependency verification, Android and prototype module builds, JVM tests (including the executor submission/close ordering regression), lint, emulator instrumentation, prototype install/launch smoke, diagnostic artifact upload and isolated real offline llama.cpp inference smoke.
- **Security checks:** dependency vulnerability review and OSV scan passed. The optional GitHub Dependency Review prerequisite remained skipped because the repository dependency-graph prerequisite is not enabled.
- **Code review corrections:** native-operation submission and cancellation reset are atomic with respect to `close()` under the shared lifecycle lock; a single-thread executor serializes native destruction after submitted work. Model load admission rejects duplicate load attempts while READY/GENERATING.
- **Not established:** Galaxy A07/A33 physical-device model import, memory/thermal, sustained inference, cancellation/reload and stability acceptance. Emulator inference is not device acceptance.
- **PR state:** open, draft and unmerged; `main` unchanged.

## PR #93 — Gradle verification-metadata scan assessment (1 January 2027)

- **Initial hypothesis:** Adding `gradle/verification-metadata.xml` to OSV scanning might extend coverage to Gradle plugin/build-tool artifacts not present in the app lockfile.
- **Observed result:** OSV-Scanner v2.8.1 parsed 430 components from the verification metadata and reported 10 advisories, including versions older than the currently declared AGP/Kotlin plugin versions and versions already constrained to patched levels in the active build. The verification metadata is cumulative and can retain artifacts from earlier resolution states; it is therefore not a reliable current resolved-dependency inventory by itself.
- **Correction:** The experimental metadata input was removed from the OSV job. The job continues to scan the two actual Gradle lockfiles: `app/gradle.lockfile` and `prototype-android/gradle.lockfile`. Do not suppress the reported advisories or treat the historical metadata findings as confirmed active vulnerabilities without proving the versions are selected in a current configuration.
- **Experimental workflow commit:** `4f58e557567e1b7bb28b968eb80581f49897c2de` (superseded; failed OSV because the metadata input reported historical vulnerable versions).
- **Corrective workflow commit:** `32e41870e6606f78ca03e8e25bb923ed7a46d040` on `ai/llama-android-prototype`.
- **Remaining P0 gap:** Current resolved Gradle plugin/buildscript dependency coverage still needs a generated lockfile or SBOM tied to the actual build resolution. `gradle/verification-metadata.xml` must not be used as a substitute unless stale entries can be excluded based on verified current resolution.
- **Verification:** A fresh exact-head Android CI/OSV run is required for the corrective workflow commit. The experimental scan failure is retained as evidence; earlier green runs do not verify the correction.
- **Scope:** CI/security-only. No application code, dependency versions, model artifacts, runtime selection, permissions, or production AI behavior changed.

## PR #93 — corrected OSV lockfile scope exact-head verification (1 January 2027)

- **Exact PR head:** `9d21c723b797b3a485ccbaa003577c8a133b0f52` on `ai/llama-android-prototype`.
- **Android CI:** [run #1854](https://github.com/sudo-love-me/FORMA/actions/runs/53074380931) completed successfully on this exact head.
- **Passed:** locked dependency verification, Android/prototype builds, JVM tests, lint, emulator instrumentation, FORMA install/launch, isolated offline llama.cpp inference, dependency vulnerability review, and OSV scanning of both `app/gradle.lockfile` and `prototype-android/gradle.lockfile`.
- **Dependency Review limitation:** the optional GitHub Dependency Review prerequisite remained skipped because the repository dependency-graph prerequisite is not enabled; it is not counted as a pass.
- **Remaining P0 gap:** Current resolved Gradle plugin/buildscript dependencies are not yet represented by a generated, source-controlled `buildscript-gradle.lockfile`. The previous experiment using cumulative `gradle/verification-metadata.xml` was reverted because it surfaced historical versions that were not proven to be currently resolved. Do not claim comprehensive dependency coverage.
- **Physical-device status:** Galaxy A07/A33 model import, sustained inference, cancellation/reload, memory, thermal and stability acceptance remain not run.
- **Governance:** PR #93 remains open and draft; no merge or change to `main`. Production runtime/model selection and integration remain unapproved.

## PR #93 — generated Gradle buildscript dependency scan exact-head verification (1 January 2027)

- **Exact PR head:** `a8c3fb86c14480b98be5e8f755d8df416a7041ef` on `ai/llama-android-prototype`.
- **Android CI:** [run #1861](https://github.com/sudo-love-me/FORMA/actions/runs/53078280944) completed successfully on this exact head.
- **Passed:** strict dependency verification, Android and prototype builds, JVM tests, Android lint, emulator instrumentation, FORMA install/launch, isolated real offline llama.cpp inference, dependency vulnerability review, and OSV scanning of `app/gradle.lockfile`, `prototype-android/gradle.lockfile`, and the Gradle-generated `buildscript-gradle.lockfile`.
- **Generated lockfile artifact:** `forma-buildscript-gradle-lockfile`, artifact ID `18376662227`, SHA-256 `75ff2e2b948d50d5d9b5b0c034bd159eb065948f9fe7ec53136c53a9e994b2fc`. The artifact is tied to this run and expires after seven days. It is generated during CI; it is not currently committed to source control. This provides current-resolution scan coverage for this workflow run but does not yet provide a checked-in buildscript lockfile for reproducible local verification.
- **Dependency Review limitation:** the optional GitHub Dependency Review prerequisite remains skipped because repository dependency-graph configuration is not enabled; it is not counted as a pass.
- **Physical-device status:** Galaxy A07/A33 model import, sustained inference, cancellation/reload, memory, thermal and stability acceptance remain not run. Emulator inference is not physical-device acceptance.
- **Governance:** PR #93 remains open and draft. No production runtime/model selection, production integration, merge, or change to `main` is authorized by this verification.

## PR #93 — committed Gradle buildscript lockfile exact-head verification (1 January 2027)

- **Exact PR head:** `16f3efde65806b384cf4f890a3a893b53df498b6` on `ai/llama-android-prototype`.
- **Android CI:** [run #1868](https://github.com/sudo-love-me/FORMA/actions/runs/53080735720) completed successfully on this exact head.
- **Passed:** source-controlled `buildscript-gradle.lockfile` was non-empty and matched the lockfile regenerated by `./gradlew --no-daemon --write-locks buildEnvironment`; CI failed on mismatch and printed a diff. Android and prototype builds, locked dependency verification, JVM tests, Android lint, emulator instrumentation, FORMA install/launch, isolated real offline llama.cpp inference, dependency vulnerability review, and OSV scanning of all three lockfiles passed.
- **Lockfile evidence:** 119 resolved dependency entries; file SHA-256 `62836686b8ea62ff4e80a506539da244eddfe21263b5a02083b1568392dbe79d`. This supersedes the prior generated-artifact-only state documented above.
- **Dependency Review limitation:** optional GitHub Dependency Review prerequisite remained skipped because repository dependency-graph configuration is not enabled; it is not counted as a pass.
- **Physical-device status:** Galaxy A07/A33 model import, sustained inference, cancellation/reload, memory, thermal and stability acceptance remain outstanding. Emulator inference is not physical-device acceptance.
- **Governance:** PR #93 remains open and draft; no production runtime/model selection, production integration, merge, or change to `main` is authorized by this verification.

## PR #93 — current-main reconciliation and native cancellation gate exact-head verification (1 January 2027)

- **Exact PR head:** `06182162d97a342bf4c7af2b3ffb9c290ac846af` on `ai/llama-android-prototype`; merge parents are current main `5698ee5e7cc099a26d50c661311099b81432956f` and prior PR head `253922aed8c43733addfe9d4a351fdb02c9d5210`.
- **Android CI:** [run #2000](https://github.com/sudo-love-me/FORMA/actions/runs/53139075979) completed successfully on this exact head.
- **Passed:** strict dependency verification, Android and prototype builds, JVM/self-tests (including the new NativeCancellationGate race regression cases), Android lint, emulator instrumentation, FORMA install/launch, isolated offline llama.cpp inference, dependency-vulnerability review and OSV scanning of the source-controlled lockfiles.
- **Skipped:** GitHub Dependency Review prerequisite because the repository dependency-graph prerequisite is not enabled; skipped is not a pass.
- **Debug APK artifact:** `forma-debug-apk`, artifact ID `18401482452`, available until 15 January 2027. Use `prototype-android-debug.apk` for ATP-024, not the separate FORMA app APK. Debug build only; not production-signed.
- **Physical-device status:** Galaxy A07/A33 model import, sustained inference, cancellation/reload, memory, thermal and stability acceptance remain Not Run. Emulator inference is not physical-device acceptance.
- **Governance:** PR #93 remains open/draft; no production runtime/model selection or production integration is approved.
## PR #100 — full pre-device integration exact-head verification (2 January 2027)

- **Exact integration head:** 102e3cdf8916e35aa9860a01c79160e8d5c3ca4b on integration/forma-pre-device-2027-01-02.
- **Android CI:** run #2044 completed successfully on this exact head.
- **Passed:** locked dependency verification; Android and prototype builds; JVM and prototype-core tests; Android lint; emulator instrumentation; FORMA install/launch; real offline llama.cpp inference; OSV scan; dependency vulnerability review.
- **Skipped:** optional GitHub Dependency Review prerequisite because repository Dependency Graph / opt-in configuration is unavailable. This is not counted as a pass.
- **Artifact:** forma-debug-apk, artifact ID 18450145919, retention 14 days. Workflow upload paths include both app/build/outputs/apk/debug/*.apk and prototype-android/build/outputs/apk/debug/*.apk. Debug build only; not production-signed.
- **Included work:** Guided Study Path (#90), local inference prototype (#93), Motion (#96), Default Output Directory / SAF (#97), FORMA AI Home pilot (#98), and Research Online (#94 already merged into main).
- **Physical-device status:** Galaxy A07/A33 model import, inference performance, cancellation/reload, memory, thermal, file-provider, accessibility, font-scaling, Sharesheet and external-search chooser acceptance remain Not Run. Emulator success does not establish physical-device acceptance.
- **Governance:** PR #100 remains open/draft; source PRs #90/#93/#96/#97/#98 and documentation PR #99 remain open/draft. No merge, close or main-branch modification was performed.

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

- **Documentation-inclusive exact head:** 1a330b707c81ba8dce1fa255ec3f364f313416f9 on feature/default-output-directory.
- **Android CI:** [run #2085](https://github.com/sudo-love-me/FORMA/actions/runs/53266502873) passed on this exact head, rerun attempt 2. Attempt 1 encountered an emulator ADB-offline infrastructure failure during app launch; the rerun passed.
- **Passed:** locked dependency verification, Android build, JVM tests, Android lint, emulator instrumentation, FORMA install/launch, OSV and dependency-vulnerability review.
- **Regression coverage:** provider-query cancellation is rethrown unchanged; interrupted provider queries are not converted into ordinary metadata fallback; normal metadata failures remain eligible for safe fallback.
- **Debug artifact:** forma-debug-apk, artifact ID 18453425833, expires 16 January 2027.

## PR #100 — combined pre-device integration verification (2 January 2027)

- **Application-code head:** 9e2e6f8fcc753f76810d462a64944a98bf91b9c9 on integration/forma-pre-device-2027-01-02.
- **Android CI:** [run #2084](https://github.com/sudo-love-me/FORMA/actions/runs/53265750375) passed on this exact head.
- **Documentation-inclusive head before restoration of the full test/traceability documents:** 6a01008486ed9999a638b31cbdb146820b0a92e4; [run #2086](https://github.com/sudo-love-me/FORMA/actions/runs/53266811486) passed. The follow-up commit restores the complete test plan, traceability and historical verification records while retaining the import documentation.
- **Passed:** locked dependency verification; Android and prototype builds; JVM and prototype-core tests; Android lint; emulator instrumentation; FORMA install/launch; real offline llama.cpp inference; OSV scan and dependency-vulnerability review.
- **Dependency Review:** actual dependency-vulnerability review passed. The separate conditional prerequisite guard was skipped; skipped is not a pass.
- **Combined artifact:** forma-debug-apk ID 18452708797. ZIP SHA-256 f94ce3f40f9e72cc48f90e673cb01c172289e23bf52e879a6830d3be1cf48605. app-debug.apk SHA-256 3dbd06b891b4d2ce24e694408c7a6add581bf79d9d8346fb22764afc4de401dc. prototype-android-debug.apk SHA-256 472d2acde7e143ea4f70c65f036d314e996b42fbe83e1d0522b45bbb74f7541d. Artifact expires 16 January 2027; debug only, not production-signed.
- **Physical-device status:** Galaxy A07/A33 acceptance remains Not Run. ATP-021–ATP-040 cover the integrated feature set; emulator success is not physical-device acceptance.
- **Governance:** PR #100 remains open/draft; source PRs #90/#93/#96/#97/#98 and docs PR #99 remain open/draft. Main remains unchanged.


## PR #100 — provider I/O, cancellation and release-variant verification (2 January 2027)

- **Corrected application-code head:** `278ac3bd8eb52c0e7ad84a4d8b414f69f872d91a` on `integration/forma-pre-device-2027-01-02`.
- **Prior failed run:** [Android CI #2094](https://github.com/sudo-love-me/FORMA/actions/runs/53269447446) failed compilation because `MainActivity.kt` used the coroutine `job` extension without importing `kotlinx.coroutines.job`. The missing import was added before the successful run; the failure is not hidden or counted as a pass.
- **Successful exact-head CI:** [Android CI #2095](https://github.com/sudo-love-me/FORMA/actions/runs/53269849597) passed on the exact corrected SHA.
- **Passed:** strict dependency verification; app debug build; app unsigned release variant build; unit tests; debug and release lint; prototype-core verification; prototype Android build/lint; emulator boot; Android instrumentation; FORMA install/launch; real offline llama.cpp inference; OSV dependency scan; GitHub Dependency Review action.
- **Skipped:** the separate conditional Dependency Review prerequisite guard. The actual Dependency Review action passed; the skipped guard is not a pass.
- **Reliability changes:** gallery queries and thumbnail streams register provider CancellationSignals and propagate coroutine cancellation; document metadata/open/recent/share/save operations run on IO dispatchers; text/XLSX reads use a bounded input helper that rejects over-limit input, handles zero-length provider reads and detects thread interruption.
- **Regression coverage:** `FormaProviderCancellationTest` covers provider cancellation registration/disposal; `BoundedDocumentInputTest` covers exact limit, over-limit, empty stream, zero-length read, invalid bounds and interruption.
- **Debug artifact:** `forma-debug-apk`, artifact ID `18454741294`, expires 16 January 2027. ZIP SHA-256 `953329a25c5c0d6257c69ac974d125f74c2279a2f0ecd9f63d636c0c64b12c08`. `app-debug.apk` SHA-256 `760cb9052272382b857c3ad212b2b8d9afa39e292d3ff9fbdf5e0b21be8ee061`. `prototype-android-debug.apk` SHA-256 `59fde3ceacae281c805287d7924d4892e2b4bcafded9d852c710d8b6b8ce4d4f`.
- **Release distinction:** the release variant was compiled and linted unsigned. No production signing key, production signature or release artifact was created.
- **Physical-device status:** Galaxy A07/A33 acceptance remains Not Run; emulator results do not substitute for OEM/provider acceptance.


## PR #100 — FORMA 1.0.0 release plan documentation exact-head verification (2 January 2027)

- **Exact head:** `144ffec13f1517ac5f7869b9ebf48860d1c33526` on `integration/forma-pre-device-2027-01-02`.
- **Change:** added `docs/RELEASE_PLAN_1.0.0.md`, defining the recommended version sequence, six-module first-release scope, GitHub APK distribution requirements, end-to-end workflow acceptance, security/CI gates, physical-device acceptance and founder-controlled release authority.
- **Android CI:** [run #2098](https://github.com/sudo-love-me/FORMA/actions/runs/53274584710) was in progress at the time of this entry. The main Android build/test/emulator job had not completed. OSV dependency vulnerability scan and the actual dependency-vulnerability review job had passed. The separate Dependency Review prerequisite job was skipped by its configured condition and is not counted as a pass.
- **Verification status:** no full exact-head CI pass is claimed until run #2098 completes successfully. This commit is documentation-only; the prior application-code head `278ac3bd8eb52c0e7ad84a4d8b414f69f872d91a` and run #2095 do not verify this later commit.
- **Physical-device status:** Not Run on Galaxy A07/A33. This documentation change does not constitute physical acceptance.
- **Governance:** PR #100 remains open/draft; `main` remains unchanged; no release tag, signing or publication was performed.


## PR #100 — PDF-to-Word cancellation and resource-bound regression batch (2 January 2027)

- **Code candidate SHA:** `70705c5a8191b93d1180c2e676a08ad9cf4ecb12`.
- **Code changes:** PDF-to-Word UI exception handlers now rethrow coroutine cancellation. DOCX generation pre-estimates uncompressed XML size and rejects paragraph/markup amplification before line splitting and XML allocation. The final 10 MiB output check remains.
- **JVM tests added:** valid U+007F single-byte XML-size accounting; newline-heavy output expansion rejection; exact and over-limit `PdfToWordBoundedWriter` behavior.
- **Instrumentation correction:** DOCX save/read-back test now invokes production `saveAndVerifyDocx`, not the unrelated Convert Studio helper.
- **CI at record time:** [run #2106](https://github.com/sudo-love-me/FORMA/actions/runs/53275406159) was pending on the code candidate. Earlier intermediate runs #2098–#2105 were cancelled/superseded as new commits arrived. Those cancellations are not failures of the current code candidate and are not counted as passes.
- **Final-head verification:** the documentation reconciliation itself creates a new PR head; only its exact-head Android CI run can verify the final combined candidate. Record the result after completion; do not infer it from run #2106.
- **Physical-device status:** Not Run on Galaxy A07/A33.


## PDF-to-Word hardening and release-candidate preparation — 2 January 2027

**Code head:** 81d14e1232eeed0970ba8ff21472e13ec6b2a603  
**Exact-head Android CI:** [run #2109](https://github.com/sudo-love-me/FORMA/actions/runs/53275878023) — **Passed**.

Verified checks on that exact code head:
- Gradle dependency-lock verification.
- Regular app debug and unsigned release builds.
- JVM unit tests, including DOCX writer boundaries, XML byte accounting and newline-amplification rejection.
- Android lint.
- Android instrumentation tests, including the production saveAndVerifyDocx path.
- Emulator app install/launch smoke test.
- OSV dependency scan and Dependency Review.
- Isolated offline prototype inference smoke test.

Code-review corrections in this batch:
- PDF-to-Word coroutine cancellation is rethrown rather than converted into a normal conversion error.
- DOCX XML output size is estimated before splitting text into paragraphs or allocating the XML builder, rejecting newline-driven expansion before large allocations.
- PDF-to-Word password input is masked by default and hidden/cleared on lifecycle ON_STOP; generic analysis failures also clear the field.
- Physical test ATP-023 now covers wrong-password retry and background/resume remasking.

The subsequent RC.1 metadata, checksum and SBOM/license-report commit is a new candidate SHA. Run #2109 does not verify that later commit; its exact-head CI must pass separately. No physical-device result is implied by emulator tests.


## PR #100 — founder-approved in-app update experience (2 January 2027)

- **Implementation:** added the Check for Updates Settings category immediately above About FORMA; in-app stable GitHub release lookup; installed/latest version display; publisher release-note sections; automatic checks enabled by default with a 24-hour check interval when the screen is opened; manual check animation; bounded private APK download; SHA-256 verification; package/version/signer validation; and Android installer handoff.
- **Security controls:** fixed repository/API endpoint; strict HTTPS URL and redirect-host validation; bounded metadata/APK size; APK digest verification; package identifier and strictly increasing version-code checks; signing-certificate continuity; scoped FileProvider cache path; no browser or silent installation.
- **Regression tests:** numeric semantic version comparison, stable release over installed prerelease, malformed and oversized version rejection, release-note section parsing and SHA-256 comparison.
- **Code candidate:** `f518577f6712f75aee641e0d3585daca97c3760f`. The documentation/traceability update creates a later PR head; only CI for that final exact head can verify the combined candidate.
- **CI:** exact-head Android CI is pending for the current code candidate. Superseded/cancelled runs are not passes. Record the final docs-inclusive run and SHA after it completes.
- **Runtime limitation:** no stable GitHub Release/APK or protected production signing identity currently exists. The updater fails closed if release digest metadata is absent or the downloaded APK signing identity differs from the installed app. A debug-signed install cannot upgrade to a production-signed APK.
- **Physical acceptance:** ATP-041 is pending on Galaxy A07 and A33. The full APK installer/update path cannot be accepted until a test APK signed with the same protected identity as the installed candidate is available.

## Assurance case documentation record — 2 January 2027

- Canonical update/security/data-preservation baseline: [UPDATE_AND_DATA_PRESERVATION_ASSURANCE_CASE.md](UPDATE_AND_DATA_PRESERVATION_ASSURANCE_CASE.md).
- Supporting documents: [IN_APP_UPDATE_DESIGN.md](IN_APP_UPDATE_DESIGN.md) and [UPDATE_DATA_PRESERVATION.md](UPDATE_DATA_PRESERVATION.md).
- Latest documentation commit at time of this entry: 7a4c0e1f1b9348c28d7666146b5cfebb47381d05 on integration/forma-pre-device-2027-01-02.
- A new exact-head Android CI result has not yet been returned for this documentation commit. Prior runs on older SHAs do not verify it.
- ATP-041/042 remain Not Run on Galaxy A07/A33; same-signer production update evidence is not yet available.

## Latest update assurance verification — 2 January 2027

- Corrected four missing Kotlin return statements in TextDraftStore and EditorDraftStore in commit 951915305e324c6b184776fa96ea1c7726d4a0ac after run #2144 exposed compilation failures on an earlier head.
- Exact-head Android CI run [#2147](https://github.com/sudo-love-me/FORMA/actions/runs/53287475658) is pending for that correction commit. No pass is claimed.
- The full update assurance case is [UPDATE_AND_DATA_PRESERVATION_ASSURANCE_CASE.md](UPDATE_AND_DATA_PRESERVATION_ASSURANCE_CASE.md).
- ATP-041 and ATP-042 remain Not Run on Galaxy A07/A33. Production same-signer upgrade evidence remains unavailable.


## Hardware-backed capability probe isolation — 3 January 2027 00:16 +08:00

- **Application-code commits:** `97d0b076d68bc4b338cd10a5c466976c8cfaefcc` (dedicated temporary probe alias) and `6ef614d527024bdcbae9105c8e4eb4f8e43bbd59` (instrumentation regression test).
- **Changed files:** `app/src/main/java/org/forma/app/RecentDocumentStore.kt`; `app/src/androidTest/java/org/forma/app/ScanTempFileCryptoInstrumentedTest.kt`.
- **Correction:** `isHardwareBackedKeyAvailable()` now uses `forma_hardware_capability_probe_v1`, checks hardware backing, and deletes the temporary alias in `finally`. It no longer calls `getOrCreateKey()` and therefore does not create or modify the production app-data key as a side effect of capability probing.
- **Regression test:** `hardwareCapabilityProbeDoesNotLeaveKeystoreAliasBehind` asserts the probe alias is absent before and after the probe.
- **Exact-head CI:** [Android CI #2185](https://github.com/sudo-love-me/FORMA/actions/runs/53314274915) — **Passed** on exact PR head `6ef614d527024bdcbae9105c8e4eb4f8e43bbd59`.
- **Passed jobs:** Dependency vulnerability review; OSV dependency vulnerability scan; build, test and emulator smoke test. The build/test job reports successful dependency lock verification, debug and unsigned release builds, JVM tests, lint, Android instrumentation tests, emulator boot/install/launch and offline llama.cpp inference.
- **Skipped:** the conditional Dependency Review prerequisite guard was skipped by its configured condition. The actual Dependency Review job ran and passed. Skipped is not counted as a pass.
- **Artifacts:** instrumentation reports ID `18471684199`; debug APK ID `18472604887`; launch diagnostics ID `18473161394`; dependency inventory ID `18473231196`; buildscript lockfile ID `18470974372`. The artifacts were listed but not downloaded or independently inspected in this entry.
- **Physical-device status:** Not Run on Galaxy A07 and Galaxy A33. CI/emulator execution is not physical-device acceptance. ATP-041/042 remain Not Run; same-signer controlled update APKs and protected production signing credentials remain outstanding.
- **Governance:** PR #100 remains open/draft. No merge, main-branch modification, production signing, release tag or publication was performed.

**Last modified:** 2027-01-03 00:16 +08:00


## Explicit updater cancellation controls — 3 January 2027 00:16 +08:00

- **Code commits:** `d261c318eb5dac0ccff8b4bd43cda444c23b4f9b` adds explicit APK cancellation controls; `a7cbeb15f4fab3872342ea086099699becf7907d` distinguishes Cancel download from Cancel verification in the UI.
- **Code file:** `app/src/main/java/org/forma/app/FormaUpdateScreen.kt`.
- **Behavior:** the screen retains the download coroutine Job, exposes cancellation while downloading and verifying, ignores queued progress callbacks after cancellation, resets download/verification state in `finally`, and reports that the existing app/files were not changed. Cancellation propagates to the repository; its temporary-file failure path removes incomplete APK data and installer handoff is not reached.
- **Approved design trace:** `docs/IN_APP_UPDATE_DESIGN.md` now explicitly records cancellation controls; ATP-041 in `docs/PHYSICAL_DEVICE_TEST_PLAN.md` now requires cancellation during both transfer and verification, plus network interruption.
- **Current PR head:** `fe33e39017262e7a21325e70841e28eea3aa09b2`.
- **Exact-head CI:** **Not yet returned** for this candidate. Prior Android CI #2185 passed on `6ef614d527024bdcbae9105c8e4eb4f8e43bbd59` and does not verify these later code/documentation changes.
- **Physical-device status:** Not Run on Galaxy A07 and Galaxy A33. Record cancellation latency and retry behavior separately on both devices.
- **Governance:** PR #100 remains open/draft; no merge, main-branch change, production signing or publication occurred.

**Last modified:** 2027-01-03 00:16 +08:00
