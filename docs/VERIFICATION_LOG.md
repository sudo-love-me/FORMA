# FORMA verification log

This log records actual build, test, and device evidence. A workflow being queued or running is not a passing result.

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
