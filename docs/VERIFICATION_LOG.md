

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


## PR #97 — cancellation-safe file workflow exact-head verification (2 January 2027)

- **Exact PR head:** `8018ddcc575efbd267c0d5dc9765683294d5ba97`.
- **Android CI:** [run #2036](https://github.com/sudo-love-me/FORMA/actions/runs/53256362404) completed successfully on this exact SHA.
- **Passed jobs:** Android build, JVM tests, lint, emulator instrumentation, emulator install/launch smoke, OSV dependency scan, and dependency vulnerability review. Locked dependency verification also passed within the Android build job.
- **Skipped:** the separate Dependency Review prerequisite guard, due to its configured condition. The actual dependency vulnerability review job passed.
- **Code scope:** cancellation propagation across file workflows, shared cancellation guard and regression tests, plus persistable SAF grant flags and their instrumentation assertions.
- **Debug APK:** artifact ID `18447938952`, SHA-256 `bd85b2c2a7827206292d1cbe3bb0fc45645f90504886d7573354fe06b460949c`, expires 16 January 2027.
- **Not established by CI:** physical SAF provider behavior, grant persistence/revocation, accessibility and end-to-end acceptance on Galaxy A07/A33; combined PR #90/#96/#97 integration remains unverified.
- **Governance:** PR remains open/draft; no merge or change to main occurred.


## PR #97 — Library import cancellation-safe metadata query verification (2 January 2027)

- **Exact head:** 680b7f0162083597dc4baf8b2ac22b52d80676c3 on feature/default-output-directory.
- **Android CI:** [run #2083](https://github.com/sudo-love-me/FORMA/actions/runs/53265735044) passed on this exact head.
- **Passed:** locked dependency verification, Android build, JVM tests, Android lint, emulator instrumentation, FORMA install/launch, OSV dependency scan and dependency vulnerability review.
- **Regression coverage:** provider-query cancellation is rethrown unchanged; interrupted provider queries are not converted into ordinary metadata fallback; normal metadata failures remain eligible for safe fallback. Import status recovery tests remain passing.
- **Debug artifact:** forma-debug-apk, artifact ID 18453230564, expires 16 January 2027. ZIP SHA-256: 349960889e3cc8c619187453148491bf90b5cf94bc61a1a0e8890a304e5d7703; contained app-debug.apk SHA-256: 038530d1b4bcc85b938ec87f1b7d668808c5c362d80bd4a581435e860924dc4f.
- **Skipped:** the separate conditional Dependency Review prerequisite guard. The actual Dependency vulnerability review job passed, and OSV passed.
- **Outstanding:** ATP-040 and the other scoped physical-device tests on Galaxy A07/A33. This emulator run is not physical-device acceptance.
