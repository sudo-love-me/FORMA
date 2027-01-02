


### PR #97 — Android instrumentation failure diagnosis and correction (2 January 2027)

- **Failed run:** Android CI #2025 (run ID `53246277315`) on `abe0214adfbda49ce1121a31f9372566c87d90f9`.
- **Root cause:** `DefaultOutputDirectoryContractTest.fileImportUsesAndroidSafDocumentPickerWithoutFolderTreeContract` asserted `Intent.CATEGORY_OPENABLE` on AndroidX `OpenMultipleDocuments`. That assertion is not part of the contract guaranteed by this ActivityResultContract; the actual contract is `ACTION_OPEN_DOCUMENT`, `EXTRA_ALLOW_MULTIPLE=true`, and the requested MIME type.
- **Correction:** commit `69a5a979ba098d2017b5cfb9198244d45c1fda83` replaces the unsupported category assertion with the multiple-selection extra assertion. Production SAF code was not changed by this test correction.
- **Verification:** Android CI #2026 (run ID `53247480649`) passed on exact head `69a5a979ba098d2017b5cfb9198244d45c1fda83`: dependency verification, Android build, JVM tests, lint, emulator instrumentation, install/launch smoke, OSV and dependency vulnerability review passed. GitHub Dependency Review prerequisite was skipped and is not counted as a pass.
- **Remaining:** PR #96/#97 shared-file integration, governance required-check configuration, and Galaxy A07/A33 physical SAF/provider acceptance remain open. PR #97 remains draft and unmerged.
