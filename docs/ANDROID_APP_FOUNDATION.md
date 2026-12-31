# Android application foundation

**Status:** Initial source scaffold committed; CI build verification pending.

## Included

- Gradle Android application project.
- Kotlin and Jetpack Compose application entry point.
- Initial FORMA workspace with Home, Files, and Settings destinations.
- Planned module overview cards.
- Android document picker integration using the Storage Access Framework.
- GitHub Actions workflow for debug APK assembly, unit-test task, and APK artifact upload.

## Not yet included

- Reproducible Gradle wrapper.
- Persistent recent-file database.
- Document metadata repository and URI permission lifecycle.
- PDF rendering or editing.
- Office document editing.
- Image or vector editing.
- Autosave, recovery, and transactional save.
- AI provider or model integration.
- Desktop targets.

## Build configuration baseline

- Android Gradle Plugin: 9.5.3.
- Gradle in CI: 9.6.0.
- JDK: 17.
- Kotlin Compose compiler plugin: 2.5.0.
- Compose BOM: 2025.12.00 (selected to avoid the compileSdk 37 requirement in the previously resolved Compose 1.12.1 line).
- Activity Compose: 1.13.0.
- compileSdk: 36.
- targetSdk: 36.
- minSdk: 26.

Versions are pinned rather than dynamic. Revisit them only with a verified toolchain and dependency compatibility check.

## File-picker limitations

The current picker records the selected URI only in transient UI state. It does not yet persist URI permissions or recent-file metadata. It is a foundation prototype, not a complete file-management implementation.

## Verification required

The repository source scaffold is not considered build-verified until the CI workflow succeeds. Follow-up verification must include:
- Gradle configuration and dependency resolution.
- Debug APK assembly.
- Unit tests.
- Installation and launch on a physical Android device or emulator.
- File-picker behaviour with local and cloud-backed SAF providers.
- Accessibility and adaptive-layout review.
