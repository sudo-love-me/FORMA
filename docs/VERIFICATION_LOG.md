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
