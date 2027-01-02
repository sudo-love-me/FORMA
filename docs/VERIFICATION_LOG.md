

## PR #97 — Android instrumentation contract correction (2 January 2027)

- **Failed exact-head run:** [Android CI #2025](https://github.com/sudo-love-me/FORMA/actions/runs/53246277315), run ID `53246277315`, on commit `abe0214adfbda49ce1121a31f9372566c87d90f9`.
- **Failing test:** `DefaultOutputDirectoryContractTest.fileImportUsesAndroidSafDocumentPickerWithoutFolderTreeContract`, assertion at line 24. The test expected `CATEGORY_OPENABLE` on AndroidX `OpenMultipleDocuments`; the contract does not guarantee that category. The correct assertions are `ACTION_OPEN_DOCUMENT`, `EXTRA_ALLOW_MULTIPLE=true`, and requested MIME type.
- **Fix:** commit `69a5a979ba098d2017b5cfb9198244d45c1fda83` updates only the instrumentation contract assertion. The production SAF implementation is unchanged.
- **Successful exact-head verification:** [Android CI #2026](https://github.com/sudo-love-me/FORMA/actions/runs/53247480649) passed on `69a5a979ba098d2017b5cfb9198244d45c1fda83`.
- **Passed:** strict dependency verification, Android build, JVM tests, Android lint, emulator boot, instrumentation tests, install/launch smoke, OSV scan and dependency vulnerability review.
- **Skipped:** GitHub Dependency Review prerequisite because repository dependency-graph configuration is not enabled. This is not a pass.
- **Physical-device status:** ATP-024–ATP-029 remain Not Run on Galaxy A07/A33. Emulator CI does not establish SAF provider behavior on physical devices.
- **Integration/governance:** PR #96/#97 combined-tree verification and required status-check ruleset configuration remain outstanding. PR #97 remains open and draft; `main` remains unchanged.
