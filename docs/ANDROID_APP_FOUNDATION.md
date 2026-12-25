# Android application foundation

**Status:** Initial source scaffold committed; build and device verification pending.

## Included

- Gradle Android application project.
- Kotlin and Jetpack Compose application entry point.
- Initial FORMA workspace with Home, Files, and Settings destinations.
- Planned module overview cards.
- Android document picker integration using the Storage Access Framework.
- GitHub Actions workflow for debug APK assembly, unit-test task, and APK artifact upload.

## Not yet included

- Persistent recent-file database.
- Document metadata repository and URI permission lifecycle.
- PDF rendering or editing.
- Office document editing.
- Image or vector editing.
- Autosave, recovery, and transactional save.
- Desktop targets.

## Build configuration

The initial build baseline uses:
- Android Gradle Plugin 9.6.0.
- Gradle 9.9.3 in CI.
- JDK 17.
- Kotlin Compose compiler plugin 2.5.0.
- Compose BOM 2026.09.00.
- compileSdk 37, targetSdk 36, minSdk 26.

Version choices are pinned rather than dynamic. Revisit them when upstream stable releases or compatibility requirements change.

## Verification required

The repository source scaffold is not considered build-verified until the CI workflow succeeds. Follow-up verification must include:
- Gradle configuration and dependency resolution.
- Debug APK assembly.
- Unit tests.
- Installation and launch on a physical Android device or emulator.
- File-picker behaviour with local and cloud-backed SAF providers.
- Accessibility and adaptive-layout review.

The file picker currently records the selected URI only in transient UI state. It does not yet persist URI permissions or recent-file metadata. It is a foundation prototype, not a complete file-management implementation.
