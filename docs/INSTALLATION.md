# Downloading and installing FORMA

**Current release status:** FORMA is in pre-release engineering. There is no Google Play release, production-signed APK/AAB or official production distribution. The downloadable package described here is a temporary CI development artifact, not a production release.

## Before you begin

- An Android phone or tablet running **Android 8.0 (Oreo) or newer** (Android API 26+).
- An internet connection to download the APK.
- Enough free storage for the APK and Android's installation process.
- Access to the public FORMA GitHub repository.

The current integration candidate contains a unified Kotlin/Jetpack Compose workspace with selected text/DOCX, Sheets/XLSX, Slides, PDF, Scan, Files, Signature Studio and offline/manual Study workflows. It is not a finished office suite: complete DOCX/XLSX/PPTX compatibility, full PDF editing/OCR, full raster/vector editing and production AI generation are not claimed. FORMA AI Home is a pilot shell with generation disabled. The separate FORMA Local AI Prototype is experimental and is not integrated into the regular app. Check [Project status](PROJECT_STATUS.md) and [first-release readiness](RELEASE_READINESS.md) for current limitations and verification.

## Download the latest available development APK

1. Open the [FORMA Android CI workflow](https://github.com/sudo-love-me/FORMA/actions/workflows/android-ci.yml).
2. Select the most recent run with a **green check mark** and a successful conclusion. Do not choose a run that is queued, running, cancelled, or failed.
3. On that run's page, scroll to **Artifacts**.
4. Download **forma-debug-apk**. GitHub downloads it as a ZIP archive.
5. Open the ZIP archive on your device or computer. It contains `app-debug.apk` for the regular FORMA application and `prototype-android-debug.apk` for the separate experimental local-inference prototype. Extract only the APK you intend to test.

If no successful run or artifact is available, wait for the latest workflow run to finish or use the latest earlier successful run. GitHub Actions artifacts are temporary and the current workflow retains them for **14 days**; they are not permanent releases.

## Install on Android

1. Transfer the selected APK to your Android device if you downloaded it on a computer. For normal FORMA use, install `app-debug.apk`; do not install the prototype APK as a substitute.
2. Open the APK using your Downloads app or file manager.
3. If Android blocks the installation, open the prompt to change the setting for the app you are using (for example, your browser or file manager) and allow **Install unknown apps** for that app.
4. Return to the APK and tap **Install**.
5. When installation finishes, tap **Open**.
6. For better security, turn off **Allow from this source** again in the same Android settings page if you do not regularly install APKs from that source.

Android menu names vary by manufacturer and Android version. The setting is usually under **Settings → Apps → Special app access → Install unknown apps**. Only install APKs you intentionally downloaded from the official FORMA repository's successful workflow run.

## Update FORMA

When a newer successful build is available, download its `forma-debug-apk` artifact and verify its SHA-256 against the run's published artifact digest before installing. CI debug signing credentials are not a production identity and successive hosted-runner artifacts are not guaranteed to share a signing certificate. Android may reject an attempted update because of a signature mismatch. Do not uninstall an existing installation to work around that conflict until any data you need has been exported or backed up; a supported production data-migration guarantee has not been established.

## Uninstall

Use Android **Settings → Apps → FORMA → Uninstall** (the exact menu may vary).

## Troubleshooting

- **No Artifacts section:** the workflow may still be running, or the build/test/upload step failed. Choose a completed successful run.
- **APK not found in ZIP:** extract the archive first; install the .apk file, not the ZIP.
- **App not installed:** check that the device runs Android 8.0 or newer, that the APK was fully downloaded, and that there is no conflicting FORMA package/signature already installed.
- **Installation blocked:** enable installation permission only for the browser/file manager you used, install the APK, then disable that permission again.
- **Play Protect warning:** this is a development APK distributed outside Google Play. Do not bypass a warning unless you understand and trust the source. Confirm that the file came from the official FORMA repository workflow.

## Install a model in FORMA Local AI Prototype

**Important:** The Local AI Prototype is a separate experimental Android application. It is not part of the regular FORMA app, and its model weights are not included in either APK. This procedure applies only to the isolated prototype build, not to the production FORMA application.

### Device requirements and limitations

- The prototype requires **Android 13 (API 33) or newer**. This is stricter than the regular FORMA app's Android 8.0/API 26 minimum.
- The prototype currently supports CPU inference on `arm64-v8a` and `x86_64` devices.
- It accepts a single GGUF file up to 1.5 GB. Split/multi-file GGUF models are not supported.
- The current import screen offers explicit model selection and loading. It does not download models, include a model catalogue, or silently fall back to a cloud service.
- Model loading can consume substantial RAM. The preflight check is advisory, not a guarantee against Android terminating the app or an out-of-memory failure. Do not bypass a failed preflight.

### Download the pinned baseline model on your Android phone

For the first prototype evaluation, use only the pinned Qwen3 0.6B Q4_K_M test artifact:

- **File:** `Qwen3-0.6B-Q4_K_M.gguf`
- **Repository:** [Qwen/Qwen3-0.6B-GGUF](https://huggingface.co/Qwen/Qwen3-0.6B-GGUF)
- **Pinned repository revision:** `8e42d41f70cb6c571f58c3f31bd9287b372d97cc`
- **Expected SHA-256:** `b0638f08417a2d3c8652760462eb5407c6e30173cf9608ad0820757a281eea0e`
- **Download size shown by the pinned Hugging Face artifact:** 397 MB (allow additional free storage for the staged app-private copy).

1. On the Android device, open Chrome or another trusted browser.
2. Open the [direct download for the pinned GGUF file](https://huggingface.co/Qwen/Qwen3-0.6B-GGUF/resolve/8e42d41f70cb6c571f58c3f31bd9287b372d97cc/Qwen3-0.6B-Q4_K_M.gguf).
3. Confirm the browser is downloading the exact `.gguf` file. Wait until the download completes; do not rename it or extract it.
4. Open **My Files → Downloads** and confirm that `Qwen3-0.6B-Q4_K_M.gguf` is present.
5. Keep enough free storage for both the downloaded file and the prototype's private staged copy. Do not delete the download until import has completed successfully.

The pinned URL identifies the intended repository revision and filename; it does not by itself prove that the downloaded bytes match the expected SHA-256. For a verified test, calculate the file's SHA-256 with a trusted checksum utility on a computer before transferring it to the phone, and compare every character with the value above. Do not describe the prototype's internal content-addressing/import integrity check as verification against this published expected digest: those are different checks.

### Import and load the model in the prototype

1. Open **FORMA Local AI Prototype** (not the regular FORMA app).
2. Tap **CHOOSE LOCAL GGUF MODEL**.
3. In Android's system file picker, open **Downloads**. If Downloads is not shown, open the navigation menu and choose the device's Downloads location.
4. Tap `Qwen3-0.6B-Q4_K_M.gguf` and confirm the selection if Android asks.
5. Wait for the prototype to finish copying the file into its app-private model storage and inspecting its GGUF metadata. Keep the app open while this runs.
6. Review the model metadata/status shown by the app. If import reports an error, stop and check the filename, file size, available storage and whether the download completed; do not try to load a different or malformed file.
7. Read the memory preflight result. If it says there is insufficient headroom or disables loading, **do not force the load**. Close other ordinary apps if appropriate and retry only when the device has adequate available memory; otherwise record the test as not run due to insufficient headroom.
8. If preflight permits it, tap **LOAD MODEL INTO MEMORY** and wait for the app to report that the model is loaded.
9. Enter a short, non-sensitive test prompt and tap **GENERATE OFFLINE RESPONSE**.
10. After the test, use the prototype's unload/exit lifecycle as provided. Prompts and generated responses are not saved or logged by the prototype.

The prototype requests Android's local-only document-picker hint, but a document provider may ignore that hint and perform network access. The prototype itself has no INTERNET permission; inference after the model has been staged is local. For an offline inference check, download and import the model first, then enable airplane mode before loading and generating.

### Model safety and support boundary

Only use model artifacts whose publisher, immutable revision, exact filename, checksum, architecture, quantization and licence have been reviewed. A `.gguf` extension or a familiar model name does not establish that a file is authentic or safe. Treat model files as untrusted input.

Qwen3 0.6B Q4_K_M is currently a **prototype/CI baseline fixture only**. It is not a production model recommendation or a bundled FORMA component. Do not download larger shortlist candidates for the Galaxy A07 test unless their exact artifact has been reviewed and the device's live memory preflight permits evaluation. No model is automatically downloaded by FORMA.

## Building from source

The repository includes the checked-in Gradle Wrapper. After installing JDK 17, Android SDK 36, the required NDK and CMake versions declared by the CI workflow, clone the repository and run the platform-appropriate wrapper commands from the project root:

- Linux/macOS: `./gradlew --dependency-verification strict assembleDebug :app:assembleRelease testDebugUnitTest lintDebug :app:lintRelease :prototype-core:verifyPrototypeCore :prototype-core:verifyGgufMetadata :prototype-core:verifyDeviceClockContext :prototype-android:assembleDebug :prototype-android:lintDebug`.
- Windows: `gradlew.bat --dependency-verification strict assembleDebug :app:assembleRelease testDebugUnitTest lintDebug :app:lintRelease :prototype-core:verifyPrototypeCore :prototype-core:verifyGgufMetadata :prototype-core:verifyDeviceClockContext :prototype-android:assembleDebug :prototype-android:lintDebug`.

The regular app's release variant is compiled and linted unsigned by CI; this is a build check only, not a signed release. The Android instrumentation suite additionally requires a configured Android emulator or connected device and is run by CI with `connectedDebugAndroidTest`.

The wrapper downloads the pinned Gradle binary distribution and verifies it against the official SHA-256 checksum. CI also validates the checked-in wrapper JAR, strict dependency verification, the app/prototype builds, tests, lint, emulator instrumentation, launch behavior and offline prototype inference. See [Android app foundation](ANDROID_APP_FOUNDATION.md) and [release readiness](RELEASE_READINESS.md).

## Official project links

- [FORMA repository](https://github.com/sudo-love-me/FORMA)
- [Android CI workflow](https://github.com/sudo-love-me/FORMA/actions/workflows/android-ci.yml)
- [Project status](PROJECT_STATUS.md)
- [Roadmap](ROADMAP.md)
- [Licence](../LICENSE)
