# FORMA verification log

## Current exact-head and post-merge evidence — 27 December 2026

| Change | Commit | Workflow run | Result |
|---|---|---:|---|
| PR #60 Android CI hardening | `a0f2baff158478039b98375e14c3034cf9efbfaf` | #1012 | Passed |
| PR #63 PDF preview resource hardening | `b217ebdcc54d0650703ede0885757cb0cf51f5d4` | #1062 | Passed |
| PR #62 encrypted asynchronous editor drafts | `7854a8ef846eedb14fb8d82b03e8a87831eaf96a` | #1135 | Passed |
| PR #66 CSV hardening | `1926749c1aa12c3206d55524f4ee34c09b37ff58` | #1143 | Passed |
| PR #69 FORMA Sheets foundation | `a1eb9b96ab1cab163ece809bb32a66db7f0ee0e8` | #1148 | Passed, including Android instrumentation tests |
| Post-merge main after PR #69 | `e35c76667624e91ca19218101681ded59fd14a91` | #1149 | Passed |
| PR #70 read-only SAF folder browser | `e012085dc82549747dff2503b70965ba674669b0` | #1154 | Queued/in progress at this update; **not a pass** |

### Current verification interpretation

- PR #60 run #1012 verified strict Gradle dependency locking/checksums, Android build, unit tests, lint, APK packaging, emulator launch and OSV scanning of `app/gradle.lockfile`.
- PR #63 run #1062 passed the exact PDF hardening head.
- PR #62 run #1135 passed the exact encrypted draft-store head.
- PR #66 run #1143 passed the exact CSV hardening head.
- PR #69 run #1148 passed the exact Sheets head, including `connectedDebugAndroidTest`; the workflow now executes Android instrumentation tests after emulator boot.
- Main run #1149 passed after PR #69 was merged.
- The optional GitHub Dependency Review job is skipped because the repository dependency-graph prerequisite is not enabled. The OSV lockfile scan passes, but it does not establish full coverage of all Gradle plugin/buildscript dependencies.
- PR #70 run #1154 must complete successfully before the SAF implementation is considered CI-verified.
- Samsung Galaxy A33 and A07 physical-device tests remain **Not Run**. Emulator success is not device acceptance.

This log records actual build, test, and device evidence. A workflow being queued or running is not a passing result.

## Historical snapshot — 27 December 2026 (superseded by the latest exact-head evidence below)

- **PR #52 / run #985:** head `78dd24e83e55b7a3cb82f40f85f7a9a04fac3f0d`. The `Build, test, and emulator smoke test` job completed successfully, including strict Gradle dependency verification, build, unit tests, lint, debug APK upload, emulator boot, install and launch. The separate OSV dependency scan failed. The report identified 17 vulnerability records across 13 affected package instances (2 Critical, 8 High). Several vulnerable artifacts are in the `androidLintTool` configuration. This is a build-tool supply-chain issue requiring remediation; it is not proof that all findings are present in the installed app runtime or exploitable through FORMA. Do not mark the scan passed.
- **PR #60 / run #996:** run #996 was pending on older commit `ca39b8a2de612876905f194186bc8a688d78617e`, not the current PR #60 head. It is not exact-head verification.
- **PR #60 / dependency metadata preview run #8:** started on commit `f439cec5be5303353a1f387e820ce7462d36e0bf`; it is a read-only diagnostic preview and does not commit generated metadata. Its result must be inspected before accepting dependency updates. The current PR #60 head has advanced to `31c946c100021cd9967306f8b60f84d8f000a073`.
- **PR #58 / run #994:** workflow startup failure before any job ran on head `f8f9200376de7b895293aa4fe4d8c20ea199e578`. This is neither a passing result nor a code-test failure.
- **PR #55:** exact-head Android CI run #974 passed; evaluation documentation only.
- **PR #56:** isolated GridCraft POC run #10 and Android CI run #803 passed; no physical-device or production adoption evidence.
- **Physical-device testing:** Samsung Galaxy A33 and A07 remain Not Run.

## Latest exact-head evidence — 27 December 2026

### PR #60 hardened Android CI — passed
- Workflow run: [#1012](https://github.com/sudo-love-me/FORMA/actions/runs/52078317197)
- Commit: `a0f2baff158478039b98375e14c3034cf9efbfaf`
- Result: **success**.
- Strict Gradle dependency verification: passed using committed lock/checksum metadata.
- Android build, unit tests, lint, debug APK packaging/upload, emulator boot, install and launch: passed.
- OSV scan of `app/gradle.lockfile`: passed.
- The optional GitHub Dependency Review job was skipped because the repository dependency graph prerequisite is not enabled.
- Workflow permissions are read-only; third-party actions are pinned to immutable SHAs and use Node 24; normal CI does not generate dependency metadata or push to `main`.
- This verifies PR #60's branch only. It does not update `main` until the PR is merged.

### PR #58 legacy workflow — green but not strict evidence
- Workflow run: [#1005](https://github.com/sudo-love-me/FORMA/actions/runs/52077201208)
- Tested commit: `8a1da1470d133b837d678c91e0c022a3bd76f0ee`; PR #58 has since received documentation-only revisions, with no exact-head run recorded for the latest revision.
- The run executed `--write-locks --write-verification-metadata sha256` before the verification/build step. It proves the build passed using metadata generated in that run, not that committed metadata passed strict verification. Treat as build evidence only, not an authoritative strict pass.

### PR #52 formula coverage increment
- Current head: `78dd24e83e55b7a3cb82f40f85f7a9a04fac3f0d`.
- Added conditional aggregate functions, wildcard criteria and range-shape validation with unit tests.
- No exact-head CI run is recorded for this revision; run #985 predates it and its old OSV job failed.

### PR #62 shared encrypted editor draft store
- Current head: `80af0fa3a91a86f06d39a06a8412d4c297d32f64`.
- Adds async I/O wrappers and explicit save/clear results; encryption format is unchanged.
- No exact-head CI run is recorded. PR #46 and PR #48 still need to adopt the async APIs after this shared change is validated and merged.

### PR #48 CSV strict UTF-8 import change
- Current head: `2b01de3d774fabf70dbc55404e907a4966c01fa4`.
- Added strict UTF-8 decoding, malformed-sequence rejection and tests for Unicode, malformed bytes and byte limits.
- Existing run #1015 predates the final fixture correction and used the legacy metadata-generating workflow. No exact-current-head CI result is recorded.

### PR #28 Files/PDF hardening
- Current head: `c7ef08f639646eff56b09b827034e69ee429ca5a`.
- Added PDF input-size/page-count preflight bounds, bitmap disposal, encrypted metadata payload bounds, recent/starred metadata limits and SAF provider metadata validation.
- No exact-head CI result is recorded; the branch is still divergent from `main`.

### Physical-device testing
- Samsung Galaxy A33 and A07: **Not Run**. Emulator results are not physical-device evidence.

## Android CI baseline

- Workflow: [Android CI](../.github/workflows/android-ci.yml)
- Run 3: [Install pinned Android SDK in CI before building](https://github.com/sudo-love-me/FORMA/actions/runs/51713878227)
- Commit: `522ff23b2dda6ff47b9968baa5fa1576a77f09b9`
- Observed status at log creation: queued/in progress
- Result: pending; no success is claimed.

## Required evidence before M2 can pass

- [ ] Android Gradle configuration succeeds.
- [ ] Debug APK assembles.
- [ ] Unit-test task succeeds.
- [ ] APK artifact is available.
- [ ] APK installs and launches on an emulator or physical device.
- [ ] File picker opens and returns a SAF URI.
- [ ] Basic accessibility and adaptive-layout review is recorded.

## Evidence policy

Record workflow URL, commit SHA, result, date, test scope, and any failure details. Never convert an unverified assumption into a passing result.


## First CI attempt — failed during SDK setup

- Workflow run: [Run 3](https://github.com/sudo-love-me/FORMA/actions/runs/51713878227)
- Commit: `522ff23b2dda6ff47b9968baa5fa1576a77f09b9`
- Result: failed before Gradle configuration or compilation.
- Cause: the Android setup action attempted to install the obsolete SDK package `tools`, which is no longer available in the current command-line tools repository.
- Corrective change: restrict the setup action to `platform-tools`, install the pinned platform and build-tools explicitly, and update the checkout and Java setup actions to current major versions.
- Follow-up run: pending.


## Recent-file permission and recovery implementation — CI pending

- Source commits: `0aed3e1164ef6d2045637ea5dd0c831a37c949cb`, `0aa46bc6a632428b842a8eb2d2ca39db52bb0b64`, `db8c58a7e21bcdd8d46c8ca680f2677c5d0f6319`, `a1c481214e4c996905cbad09f015d630646398a0`, `60eeee37a747ac647536bf3860ea6cda38920b3b`, `98bede5629858eb1c82b0bd2416b6ce50a2875cb`, and `4e2bce0e9cd85c34077f24dcee86ec44bcc663d8`.
- Added a shared classifier for revoked permissions and missing provider documents, including nested causes.
- Added unit tests confirming access failures prompt recovery while size and generic I/O errors do not automatically remove a recent file.
- Recent-file opening now checks persisted read permission; inaccessible entries are removed, the user receives an explanation, and the file picker opens for reselection.
- PDF, image, and CSV editing views expose a reselection action for classified access failures.
- Android CI run [51724358048](https://github.com/sudo-love-me/FORMA/actions/runs/51724358048) was in progress at the time of this entry. No passing result is claimed yet.
- Physical-device and multiple-provider validation remain outstanding.


## Document access recovery — verified

- Workflow run: [51724463184](https://github.com/sudo-love-me/FORMA/actions/runs/51724463184)
- Commit: `f9eb7af5ef270cb06d93e2c024d3f9ee50ca07a4`
- Result: success — Android debug build, unit tests, and debug APK artifact upload completed successfully.
- Scope: persisted permission checks, recovery classification, reselection UI for PDF/image/CSV, and missing-provider-file classification.
- Physical-device and multiple-provider validation remain outstanding.

## Save As cancellation and failure preservation — pending CI

- Commit: `e0c23cf02b0770d3181f8dd1fae8accba9e7f0ff`
- Workflow run: [51724783030](https://github.com/sudo-love-me/FORMA/actions/runs/51724783030)
- Result at entry: queued; no passing result is claimed.
- CSV and presentation exports now retain pending content when the save picker is cancelled or a write fails. Text-note cancellation and write failures report that the local draft remains available. Pending export content is cleared only after the write succeeds.
- Device-level verification of cancellation, provider write failures, and repeated Save As attempts remains outstanding.


## Save As cancellation and failure preservation — verified

- Source commit: `e0c23cf02b0770d3181f8dd1fae8accba9e7f0ff`.
- Workflow run: [51724842477](https://github.com/sudo-love-me/FORMA/actions/runs/51724842477).
- Result: success — Android debug build, unit tests, and debug APK upload completed successfully.
- Scope: CSV and presentation exports retain pending content after picker cancellation or write failure; text-note failures retain the on-device draft; pending export data is cleared only after a successful write.
- Physical-device and document-provider testing remains outstanding.

## CSV and presentation draft recovery — CI pending

- Source commits: `07755308d4ba4df43715862b9fd1063a6b6174ae`, `d37594aa1d294da2bfd4093538ff5971072c90d1`, `7239a22ccdc22eefaaf0d13b1346eee7389c3a84`, `fd30dd00aea78f5d2f92ef33118ccf83af857823`, `060adea6bcaf96e3661c621d7ba66d3f06bca044`, and `31b1d9a95d51c365ff8405a6146db929a16f6e57`.
- CSV editor drafts autosave to app-private storage under a key derived from the source document URI and are restored before falling back to reading the source file.
- Presentation slide titles and bodies autosave in app-private storage using a delimiter-safe, Base64 URL-safe representation; a discard action is available.
- CSV recovery data is cleared only after a successful Save As. Presentation recovery data is cleared after a successful Markdown export or explicit discard.
- Added codec tests for multi-slide round trips, blank fields, punctuation, newlines, Unicode, empty drafts, and malformed data.
- Latest Android CI workflow: pending; no passing result is claimed.
- Device/process-kill and multiple-provider validation remains outstanding.


## Activity background draft flush — CI pending

- Change: the plain-text editor now writes its latest draft on the activity `ON_STOP` lifecycle event, alongside the existing debounced autosave.
- Purpose: reduce the window in which edits made shortly before app backgrounding could be lost if Android reclaims the process before the debounce completes.
- Workspace tab, active PDF/image/CSV URI, note fields, and presentation visibility already use saveable Compose state; document bodies remain in app-private draft storage rather than the saved-state Bundle.
- Android CI verification is pending. Background/restore behaviour, force-stop behaviour, and permission-revocation handling still require physical-device validation.


## Activity background draft flush — verified by CI

- Source commit: `64199e27f6b40479e2134885120eb6b994c3f2e7`.
- Workflow run: [51725888442](https://github.com/sudo-love-me/FORMA/actions/runs/51725888442).
- Result: success — Android debug APK build, unit tests, and APK artifact upload completed successfully.
- Scope: flushes the current plain-text note draft when the activity receives `ON_STOP`, in addition to the existing debounce.
- Physical-device checks for background/restore, force-stop, activity recreation, and permission revocation remain outstanding.

## CSV malformed-quote rejection — CI pending

- Parser change commit: `a95dc1b89659b20d8e5a806b862972ebfdf23d5f`.
- Test commit: `8a1aebb909511a07509b58f5022852ebac4fc96d`.
- The parser now rejects quotation marks inside unquoted fields and quotation marks after a quoted field has closed. Whitespace after a closing quote remains accepted.
- Added unit tests for both malformed cases and the permitted whitespace case.
- Android CI verification is pending; no passing result is claimed.


## CSV malformed-quote rejection — verified by CI

- Source commits: `a95dc1b89659b20d8e5a806b862972ebfdf23d5f` and `8a1aebb909511a07509b58f5022852ebac4fc96d`.
- Workflow run: [51726416506](https://github.com/sudo-love-me/FORMA/actions/runs/51726416506).
- Result: success — Android debug build, unit tests, and debug APK upload completed successfully.
- Scope: malformed quotes in unquoted fields and unexpected trailing text after a quoted field are rejected; permitted whitespace after a closing quote remains accepted.

## Spreadsheet-safe CSV export — CI pending

- Implementation commits: `e8ad02f2b44699b13347189154768762d3787f54`, `6fb159f9cd66f716d41dc0cece251b9cddbb3d6f`, and `cc81a24132c6fdf09164b0768f96fbde2096d8d4`.
- Test commit: `42c10f591206b64ab2634c00f30bf62b915d1db5`.
- CSV Save As now uses a spreadsheet-oriented serializer that prefixes formula-like text values with an apostrophe. Ordinary signed numeric values remain numeric. The normal serializer remains unchanged for draft recovery and exact data round trips.
- Added tests for formula-like values, leading whitespace, ordinary text, signed numbers, and preservation by the non-spreadsheet serializer.
- CI verification is pending; no passing result is claimed.

## CSV cell selection and structural editing — CI pending

- Implementation commits: `678d9000a7a47c3fae73a3f3a63eebec16aabc55`, `a455f92e74be4628debf430453827f80628623fc`, and `1b1ad902afb27bd1192fcc62725bc90e78a01b8b`.
- Test commit: `24a1f312c65173c3978743688e6316ddd7bc3471`.
- Focusing a cell selects its row and column; the editor exposes separate delete-selected-row and delete-selected-column actions. Structural actions are separated from the main toolbar to fit narrow screens.
- Row/column removal is immutable, handles ragged CSV rows, and rejects invalid selections. Unit tests cover each case.
- Android CI verification is pending; physical-device layout and keyboard checks remain outstanding.

## CSV insert-at-selection controls — CI pending

- Implementation commits: `53695956b4e52413047c2ec96898a6507222a7b4` and `a02b316cf123bd91594ba237311e257738f1fc2d`; tests: `5eacc2746247398aa7e929ec182b2d7fee3a2252`.
- The editor can insert a blank row above the selected row or a blank column to the left of the selected column.
- Operations preserve existing values, handle uneven row lengths, and enforce the existing 5,000-row and 100-column limits.
- Unit tests cover insertion positions, ragged rows, and invalid/over-limit operations.
- Android CI verification and physical-device layout checks are pending.

- Follow-up UI correctness fix: `b32e6681db5dced07bf08d5016cc3dd36a34b447` keeps focus on the inserted row using that row's actual width, including uneven-width tables.


## CSV undo and redo history — verified by CI

- Implementation commits: `4eaf5a0f7357778acb4447c623dd09fecd94356f` and `8063d8ffb49dfec0728be399b5c1b98bbf612f10`; test commit: `a23fc966d2414d5dfe5764166cc47d4b625f46a1`.
- Added bounded in-memory edit history (50 snapshots by default) for CSV cell edits and structural operations: add, insert, and delete rows or columns.
- Undo restores the previous table; redo reapplies the next state; a new edit after undo clears redo history. No-op changes are ignored.
- Tests cover cell and structural undo/redo, redo invalidation, empty/no-op history, and the history limit.
- Workflow run: [51729005837](https://github.com/sudo-love-me/FORMA/actions/runs/51729005837).
- Result: success — Android debug build, unit tests, and debug APK artifact upload completed successfully.
- An earlier UI-only commit run [51729002001](https://github.com/sudo-love-me/FORMA/actions/runs/51729002001) failed because the history class had not yet landed on that commit; the later integrated commit and test run passed.
- Physical-device layout, keyboard, and long-edit-session checks remain outstanding.


## CSV typing undo grouping — verified by CI

- Implementation commits: `e876044b0c067c51c9e424c2573ec85778913250`, `120618792240b9a1e1ccaaf3da8b094ed13c2aed`, and `83b874bc9c0600726459d1a7065dcb83f996bb48`; tests: `0fa5b4ad41656a5555aaea31712ec463a6ae372a`.
- Consecutive keystrokes in one cell are now grouped into a single undo step. Moving to another cell ends the group; structural edits, undo, and redo also end it.
- Tests cover multi-character typing, separate cells, and a no-op at the start of a typing group.
- Latest workflow run: [51729442224](https://github.com/sudo-love-me/FORMA/actions/runs/51729442224).
- Result: success — Android debug build, unit tests, and debug APK artifact upload completed successfully.
- Physical-device keyboard/focus behaviour remains to be checked.


## CSV clipboard table paste — verified by CI

- Implementation commits: `a4b39fe95f74869dd28cf997e855fce06c15bd37`, `8000bdd0352fbacbddbb497af22d4b77f262e188`, `d7d09d5dadebd5d4e59baf2dc17f9a701be940cf`, `f571653fb75d60638f2472eb9f073866e8dcde12`, and delimiter correction `9fb44c7d23ca301fd8790d75f042807e9b139e37`; tests: `4e5a00b16431459ef8260db4654e4c54e4fdf92a` and `1e29252b28659f0bc9993d64c12a8d84a3c81471`.
- Added tab-separated clipboard parsing with quoted-cell support and a Paste table action that starts at the selected cell.
- Paste expands the table as needed, preserves cells outside the pasted range, and enforces the existing 5,000-row and 100-column limits. The operation participates in undo/redo history.
- Tests cover quoted tabs, multiline clipboard tables, insertion at a selected cell, table expansion, and limit rejection.
- Workflow run: [51729960367](https://github.com/sudo-love-me/FORMA/actions/runs/51729960367).
- Result: success — Android debug build, unit tests, and debug APK artifact upload completed successfully.
- Earlier intermediate commits failed compilation due to an invalid escaped tab character literal; the final correction is included in the passing run above.
- Physical-device clipboard integration, keyboard, and narrow-screen layout checks remain outstanding.


## CSV and presentation background draft flush — verified by CI

- CSV implementation commits: `54ac0e4e66d23afccf10ad4f36699288650e5efc` and `65edad5809fa1f0817a07e09ac28df5aad8f8962`.
- Presentation implementation commit: `0ce345c901bca96f4c043e0f5ab4d0e6a11b5b73`.
- CSV and presentation editors now flush their latest local drafts on the activity `ON_STOP` lifecycle event, alongside the existing 400 ms debounced autosave.
- CSV draft flushing is suppressed after explicit discard; presentation draft flushing is likewise suppressed after explicit discard.
- Latest workflow run: [51730392161](https://github.com/sudo-love-me/FORMA/actions/runs/51730392161).
- Result: success — Android debug build, unit tests, and debug APK artifact upload completed successfully.
- An earlier intermediate CSV lifecycle commit failed because the new Compose state import was missing; the import correction is included in the passing run.
- Physical-device process-reclaim, background/restore, and file-picker lifecycle checks remain outstanding.


## CSV copy selected cell — verified by CI

- Implementation commit: `55a59ef509a57f26c54b3ce749607e97cf3ddc01`.
- Added a Copy cell action for the currently selected cell. It places the cell's plain text on the Android clipboard and reports completion in the editor.
- Workflow run: [51730768404](https://github.com/sudo-love-me/FORMA/actions/runs/51730768404).
- Result: success — Android debug build, unit tests, and debug APK artifact upload completed successfully.
- Physical-device clipboard integration and layout checks remain outstanding.


## Reproducible Gradle Wrapper — CI pending

- Added the upstream Gradle 9.6.0 POSIX and Windows wrapper launchers and wrapper JAR from the Gradle v9.6.0 source tag.
- Configured the official Gradle 9.6.0 binary distribution URL and its published SHA-256 checksum in `gradle-wrapper.properties`; the wrapper JAR checksum is published in the Gradle release checksum catalogue.
- Updated Android CI to use `./gradlew` for both debug APK assembly and unit tests. The Gradle setup action performs built-in wrapper JAR validation.
- Added source-build instructions for Linux/macOS and Windows.
- Official references: [Gradle release checksums](https://gradle.org/release-checksums/) and [Gradle wrapper security guidance](https://docs.gradle.org/current/userguide/securing_builds.html).
- CI result: pending; no wrapper-based build success is claimed yet.


## Reproducible Gradle Wrapper — verified by CI

- Implementation commits: `e39bbbebf2dd629576208303dd9462b4530fdc84` and URL correction `39183a229ec7c85033e04d9cb99c2b35bc470599`.
- Added upstream Gradle 9.6.0 wrapper launchers and wrapper JAR, with the official distribution SHA-256 checksum pinned in `gradle-wrapper.properties`.
- Android CI now invokes the checked-in wrapper for debug APK assembly and unit tests; the setup action validates the wrapper JAR.
- Workflow run: [51733057582](https://github.com/sudo-love-me/FORMA/actions/runs/51733057582).
- Result: success — Gradle setup, Android debug APK build, unit tests, and APK artifact upload all completed successfully.
- This verifies the wrapper-based CI path. Dependency locking/checksum verification and physical-device installation testing remain outstanding.


## Expanded Phase 1 automation — verified

- Implementation commits: dependency locking configuration `9456de438ce1cceac11b3d7d44825913391df9f0`; initial CI expansion `b8c106138788e633da720391f9df0bcdcab44333`; metadata push race handling `98b5fd433ae14e002e956260a959c2a5a32fc609`; explicit emulator home `06f8f2a42269435a0e6de397f98460deecade15d`; KVM permission handling `acc28e96691bc173ce4d3cc434e84c62cea07cc3`.
- Workflow run: [51737741822](https://github.com/sudo-love-me/FORMA/actions/runs/51737741822).
- Result: success — all workflow steps completed successfully.
- Verified scope:
  - Gradle wrapper validation and pinned distribution.
  - Dependency lock generation and SHA-256 verification metadata generation.
  - Strict dependency verification.
  - Android debug APK assembly.
  - Android unit tests.
  - Android lint.
  - Generated dependency metadata commit.
  - Debug APK artifact upload.
  - Android 15 emulator provisioning and boot.
  - APK installation and FORMA launch, followed by a fatal-startup-exception check.
- Workflow reliability improvements serialize main-branch runs and rebase generated metadata before pushing. Emulator provisioning uses an explicit AVD home and enables runner KVM access where available.
- Automated build, tests, lint, dependency verification, APK production/upload, and emulator smoke test are verified. No remaining Phase 1 automated check is intentionally deferred.

### Remaining physical-device validation

These checks require real Android hardware, OEM behaviour, or actual document-provider integrations and remain outstanding:
1. SAF persisted permissions, permission revocation, provider-side file removal, and Save As write/cancellation behaviour across multiple real document providers.
2. Backgrounding, process reclamation, force-stop/restart, and draft restoration on physical devices.
3. PDF and image rendering on representative physical devices and varied real documents.
4. Physical keyboard/clipboard integration, accessibility, and compact-screen behaviour across Android versions and device manufacturers.

The emulator launch smoke test is automated and must not be listed as a physical-device-only task.


## Latest feature pull-request verification — 2026-12-25

The following Android CI workflow runs completed successfully on the exact current PR head commits checked during this reconciliation:

| PR / scope | Commit | Workflow run | Result |
| --- | --- | --- | --- |
| [PR #15 — Home workspace and navigation](https://github.com/sudo-love-me/FORMA/pull/15) | `9316f6136c36e5a13eee8f695e9493b182e6c9f4` | [51775956666](https://github.com/sudo-love-me/FORMA/actions/runs/51775956666) | Success |
| [PR #16 — PDF preview memory bounds and page navigation](https://github.com/sudo-love-me/FORMA/pull/16) | `0d69ed3651dd847b5320c5c7388d3e99cbb2152d` | [51778364543](https://github.com/sudo-love-me/FORMA/actions/runs/51778364543) | Success |
| [PR #17 — Material Symbols SVG icon system](https://github.com/sudo-love-me/FORMA/pull/17) | `64e6e7e90f040c1a231f2d101c8d24ffa4f83954` | [51779529445](https://github.com/sudo-love-me/FORMA/actions/runs/51779529445) | Success |

These results verify the Android CI workflow for those commits. They do not certify physical Samsung Galaxy A33/A07 behavior, user acceptance, all file-provider integrations, release signing, or production readiness. PR #17 remains dependent on PR #15. Record physical-device tests separately when performed.
