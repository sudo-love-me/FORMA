# Default output directory

## Decision and user-visible behaviour

The founder-approved behaviour is an optional user-selected default output directory for generated files and exports.

- Opening the Files workspace does not request file access or show output-folder onboarding.
- On the first explicit generated-file export action, FORMA offers an optional default save-folder prompt. The prompt is not shown during ordinary navigation. Choosing a folder resumes the original export action and opens Android's create-document picker with that folder as the initial location when supported. Choosing Not now, cancelling the folder picker, or failing to persist the grant opens Android's normal save picker for the same export.
- Folder selection is optional. **Not now** closes the prompt and leaves Android's normal save picker available for the current and subsequent exports. The user can configure or change the folder later in Settings → Permissions & Privacy.
- After choosing a folder, the original pending export continues automatically to Android's create-document picker. The user confirms the filename/destination there; the folder is used as the initial location when the provider supports it. Skipping/cancelling the folder choice does not drop the export or require a second tap.
- The user selects a folder through Android's Storage Access Framework (SAF) directory picker.
- Supported Android create-document dialogs request that Android open at the selected folder. The user still confirms the filename and destination in the system picker.
- If Android revokes the persisted grant but the encrypted URI remains readable, the next generated-file action offers a one-time replacement-folder prompt for that revoked reference. Choosing Not now leaves Android's normal save picker available. If the encrypted URI cannot be identified safely, FORMA preserves it and uses Android's normal save picker rather than replacing an unknown grant.
- Existing files opened for editing continue to save through their existing selected document URI. The default folder is for new files and separate generated/exported copies. The backup restore destination picker also starts at this folder when the provider supports the initial-location hint.
- FORMA does not move existing files or write an export silently in the background.

Android providers may ignore an initial-location hint. The UI therefore describes the behaviour as applying to supported save dialogs, not as a guarantee that every provider opens the folder.

## Implementation

- DefaultOutputDirectoryStore stores the selected SAF tree URI encrypted with the existing AES-GCM Android Keystore metadata key. It requires both persisted read and write grants from Android.
- The selected folder is not stored as a plaintext path. SAF URI grants remain managed by Android.
- FormaCreateDocumentContract creates the normal ACTION_CREATE_DOCUMENT intent, supplies a bounded/sanitized title, and adds DocumentsContract.EXTRA_INITIAL_URI only on API 26+ when the persisted read/write grant is present.
- LocalFormaDefaultOutputDirectory supplies the active folder to document-producing screens without duplicating preference or permission logic.
- The default folder is applied to the main text/DOCX/CSV/XLSX/Slides save flows, scan PDF, Image-to-PDF, PDF-to-Word, Convert Studio, Page Editing Studio, PDF Signature Studio, generic document tools, PDF Reader exports, and backup export. The backup restore destination picker also starts at the selected folder when Android/provider support permits.
- Settings lets the user replace or clear the folder when its encrypted URI can be identified. If Android has revoked the grant but the URI remains decryptable, the user can choose another folder or clear the old reference. If secure storage cannot decrypt the saved URI, FORMA preserves it, continues using the normal save picker, and disables replacement/clearing rather than risking release of an unknown SAF grant. The controls can become available again if secure storage becomes readable on a later resume.
- SafTreeStore and DefaultOutputDirectoryStore share SAF tree grants safely: the read-only in-app browser must not revoke write access when the same tree is also the explicit default output folder. When the default-output reference is removed but the browser/recent-document/collection still needs the tree, cleanup downgrades the grant to read-only; when no references remain, the grant is released. Backup Restore also reconciles its temporary destination grant after the operation, preserving write access only when the destination remains the default output folder and otherwise retaining read-only access only for remaining references. If an encrypted browser/recent/collection reference is unreadable or its metadata cannot be queried, cleanup treats that reference as unknown and retains read access; it removes write access only when the default-output reference is known absent.

## Security and failure handling

- No MANAGE_EXTERNAL_STORAGE permission is added or required by this feature.
- The app only retains the folder-scoped permissions returned by Android for the directory explicitly selected by the user.
- The encrypted URI is purpose-bound using the existing Keystore-backed metadata encryption helper. If encryption/decryption fails, FORMA does not persist plaintext or guess a URI.
- Persisted grants are checked before an initial URI is supplied to Android. Revoked or missing grants fall back to the normal picker.
- Grant acquisition is verified after takePersistableUriPermission. If encryption or persistence fails, only newly acquired grant flags are rolled back; pre-existing grants are preserved.
- Clearing a folder reference requires the encrypted URI to be decryptable so the associated grant can be reconciled safely. If the Keystore cannot identify the URI, clearing fails closed and preserves the stored reference/grant rather than guessing which permission to release.
- Replacing or clearing a known grant delegates cleanup to the existing SAF reference checks, including recent documents, collections, the in-app SAF browser, and the default output folder.
- File content is still written only after the user confirms a destination through Android's picker. Existing output verification and source-preservation logic remains unchanged.
- Folder URIs, document contents and filenames are not written to diagnostic logs.

## Verification

Automated coverage:
- JVM tests verify filename sanitization, control-character removal, fallback names, maximum title length, and fail-closed handling of unreadable encrypted folder references.
- Android instrumentation tests verify create-document and directory-picker intent actions/flags, no initial URI when none is configured or a grant is not persisted, cancellation/result parsing, content/tree URI boundaries and strict MIME validation.
- Exact-head Android CI must pass build, JVM tests, lint, instrumentation and emulator install/launch checks.

Physical-device acceptance is still required on Galaxy A07 and A33:
1. Complete file-access onboarding and verify the optional default-folder prompt appears only after the first explicit export.
2. Choose a folder and verify the same export continues automatically into the save dialog without requiring a second tap. Also verify Not now, folder-picker cancellation and grant-persistence failure continue through Android's normal save picker.
3. Verify the user can still change the filename and cancel without losing editor/source state.
4. Verify all major output types: text, DOCX, CSV, XLSX, Slides export, scan PDF, image-to-PDF, PDF-to-Word, PDF Reader export, Page Editing, Signature Studio, generic document tool and backup.
5. Verify Settings can change and clear the folder.
6. Revoke the folder permission in Android settings and verify FORMA falls back to the ordinary save picker without crashing or losing work.
7. Verify the in-app SAF browser continues to browse read-only and does not revoke the output folder's write grant when both use the same tree.

This document records implementation intent and test criteria. It does not claim physical-device acceptance or provider compatibility beyond the evidence recorded in the verification log.


## Cancellation and lifecycle behavior

Coroutine cancellation is control flow, not a provider failure. File-workflow catch blocks must rethrow `CancellationException` before handling ordinary exceptions. This applies to Compose effects, SAF state restoration, image loading and asynchronous export/save operations. A cancelled operation must not continue UI updates or report a normal provider error after its owner has left the composition. The shared `rethrowIfFormaCancellation` guard is covered by JVM tests.
