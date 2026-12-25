# Downloading and installing FORMA

**Current release status:** FORMA is an early Android development preview, not a finished productivity suite. There is no Google Play release or production-ready public release yet. The downloadable APK described here is the automated debug build produced by the project's CI workflow.

## Before you begin

- An Android phone or tablet running **Android 8.0 (Oreo) or newer** (Android API 26+).
- An internet connection to download the APK.
- Enough free storage for the APK and Android's installation process.
- Access to the public FORMA GitHub repository.

The current build is an early Android prototype. It includes plain-text editing, a read-only PDF reader with page navigation, image preview, limited CSV cell editing with Save As, and a simple slide-outline creator that exports Markdown. It is not a DOCX/XLSX/PPTX editor, a PDF annotation/editor tool, an image editor, a vector editor, or an AI assistant. See [Project status](PROJECT_STATUS.md) for current verification and limitations.

## Download the latest available development APK

1. Open the [FORMA Android CI workflow](https://github.com/sudo-love-me/FORMA/actions/workflows/android-ci.yml).
2. Select the most recent run with a **green check mark** and a successful conclusion. Do not choose a run that is queued, running, cancelled, or failed.
3. On that run's page, scroll to **Artifacts**.
4. Download **forma-debug-apk**. GitHub downloads it as a ZIP archive.
5. Open the ZIP archive on your device or computer and extract the APK file. The file is normally named app-debug.apk.

If no successful run or artifact is available, wait for the latest workflow run to finish or use the latest earlier successful run. GitHub Actions artifacts are temporary and the current workflow retains them for **14 days**; they are not permanent releases.

For convenience, a verified successful build containing the CSV editor, CSV unit tests, presentation outline editor, and PDF page-number navigation is [workflow run 51721584313](https://github.com/sudo-love-me/FORMA/actions/runs/51721584313). Its `forma-debug-apk` artifact is available until **8 January 2027**. Use the workflow page above to find a newer successful build.

## Install on Android

1. Transfer app-debug.apk to your Android device if you downloaded it on a computer.
2. Open the APK using your Downloads app or file manager.
3. If Android blocks the installation, open the prompt to change the setting for the app you are using (for example, your browser or file manager) and allow **Install unknown apps** for that app.
4. Return to the APK and tap **Install**.
5. When installation finishes, tap **Open**.
6. For better security, turn off **Allow from this source** again in the same Android settings page if you do not regularly install APKs from that source.

Android menu names vary by manufacturer and Android version. The setting is usually under **Settings → Apps → Special app access → Install unknown apps**. Only install APKs you intentionally downloaded from the official FORMA repository's successful workflow run.

## Update FORMA

When a newer successful build is available, download its forma-debug-apk artifact and install it. Android normally recognises it as an update when the existing app has the same application ID and signing key. If Android reports a signature or package conflict, do not uninstall blindly if you have data you need; this early scaffold does not yet promise persistent user-data migration. Back up anything important first.

## Uninstall

Use Android **Settings → Apps → FORMA → Uninstall** (the exact menu may vary).

## Troubleshooting

- **No Artifacts section:** the workflow may still be running, or the build/test/upload step failed. Choose a completed successful run.
- **APK not found in ZIP:** extract the archive first; install the .apk file, not the ZIP.
- **App not installed:** check that the device runs Android 8.0 or newer, that the APK was fully downloaded, and that there is no conflicting FORMA package/signature already installed.
- **Installation blocked:** enable installation permission only for the browser/file manager you used, install the APK, then disable that permission again.
- **Play Protect warning:** this is a development APK distributed outside Google Play. Do not bypass a warning unless you understand and trust the source. Confirm that the file came from the official FORMA repository workflow.

## Building from source

The repository includes the official Gradle 9.6.0 Wrapper. After installing a compatible JDK (17) and Android SDK 36, clone the repository and run the platform-appropriate wrapper command from the project root:

- Linux/macOS: `./gradlew assembleDebug` and `./gradlew testDebugUnitTest`.
- Windows: `gradlew.bat assembleDebug` and `gradlew.bat testDebugUnitTest`.

The wrapper downloads the pinned Gradle binary distribution and verifies it against the official SHA-256 checksum. The CI workflow uses the same wrapper commands and Gradle's setup action validates the checked-in wrapper JAR. See [Android app foundation](ANDROID_APP_FOUNDATION.md) for the Android SDK requirements.

## Official project links

- [FORMA repository](https://github.com/sudo-love-me/FORMA)
- [Android CI workflow](https://github.com/sudo-love-me/FORMA/actions/workflows/android-ci.yml)
- [Project status](PROJECT_STATUS.md)
- [Roadmap](ROADMAP.md)
- [Licence](../LICENSE)
