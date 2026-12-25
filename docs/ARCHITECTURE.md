# FORMA architecture baseline

**Decision status:** Mixed baseline — current Android implementation is recorded below; future engine choices remain proposed and require review.

## Architectural approach

FORMA should be a modular host application with replaceable specialist-engine adapters.

The host owns application navigation, file access, document lifecycle, user settings, accessibility, and shared workflows. Engine adapters isolate third-party implementation details from the rest of the application.

## Initial Android stack

| Area | Direction | Status |
| --- | --- | --- |
| Language | Kotlin | Implemented |
| Android UI | Jetpack Compose and Material 3 | Implemented |
| Android file access | Storage Access Framework + AndroidX DocumentFile | Implemented for user-selected documents and folder trees |
| Recent/starred metadata | JSON serialized and AES-GCM encrypted with Android Keystore; ciphertext stored in SharedPreferences | Implemented in current feature branch; CI pending |
| Other draft persistence | Existing app-private draft stores | Implemented in selected editors; separate review required |
| Background work | WorkManager where appropriate | To evaluate |
| PDF baseline | Android PdfRenderer | Implemented prototype; feature and device verification pending |
| Office engine | LibreOfficeKit feasibility study | Not approved |
| PDF advanced engine | PDFium and alternatives review | Not approved |
| Raster editor | Mobile-native workflow; engine study required | Not selected |
| Vector editor | SVG-centred model and renderer study | Not selected |

## Logical components

1. **Application shell:** lifecycle, navigation, adaptive layout, theme, settings.
2. **Workspace:** projects, recent files, search, user-facing organization.
3. **Document domain:** stable document identity, metadata, MIME resolution, capabilities.
4. **Storage access:** SAF URI permissions, provider interaction, import/export.
5. **Document router:** selects a module based on verified type and capability.
6. **Engine adapters:** isolate office, PDF, raster, and vector implementations.
7. **Persistence:** metadata, preferences, recovery checkpoints, and migration.
8. **Security boundary:** file validation, untrusted content handling, permission controls.

## File lifecycle

- Use provider URIs rather than assuming filesystem paths.
- Treat provider metadata as untrusted and potentially incomplete.
- Verify file type and content before passing data to complex parsers.
- Keep temporary working data in app-private storage with explicit cleanup.
- Preserve source files until a successful save or export is confirmed.
- Handle revoked permissions, moved files, unavailable providers, and read-only sources.
- Never claim a save succeeded before the provider operation completes.

## Current Android Files implementation

The current Files feature branch adds a Compose workspace backed by Android's Storage Access Framework (SAF).

- Open individual documents through ACTION_OPEN_DOCUMENT / ActivityResultContracts.OpenDocument.
- Browse a user-selected folder tree through ACTION_OPEN_DOCUMENT_TREE / ActivityResultContracts.OpenDocumentTree.
- Retain only the read/write grants actually accepted by the provider; the app does not request broad shared-storage access.
- Use AndroidX DocumentFile for provider-neutral child listing, folder creation, rename, delete, and capability inspection.
- Use DocumentsContract copy/move operations where the provider supports them; failures remain visible and are not simulated.
- Keep the selected Files and Downloads tree URI in workspace memory. Android's persisted URI grant survives independently, but the user may need to select the location again after process recreation.
- List direct children of the selected folder. No unrestricted recursive index of device storage is created.
- Encrypt recent document URI/name metadata and Starred URI identifiers with AES-GCM using an Android Keystore key. Legacy plaintext preferences are migrated and removed; encryption failures do not fall back to plaintext.
- Recent history and Starred are app-level views, not file-system locations. Removing a recent item is not a delete operation.

Provider capability flags are advisory. Every mutation must still handle provider rejection, permission revocation, missing documents, and partial bulk-operation failure.

## File-operation boundaries

| Operation | Current behaviour | Important constraint |
| --- | --- | --- |
| List | Lists direct children of a user-selected tree/document folder | No recursive scan |
| Create folder | Uses DocumentFile.createDirectory | Requires provider write access |
| Rename | Uses DocumentFile.renameTo | Provider may reject it |
| Delete | Uses DocumentFile.delete after explicit confirmation | Provider may reject it; directory semantics are provider-defined |
| Copy file | Uses DocumentsContract.copyDocument into a user-selected folder within the active SAF tree | File-only; provider support required |
| Move | Uses DocumentsContract.moveDocument to a user-selected folder within the active SAF tree | Provider support required; UI prevents moving a folder into itself or a descendant |
| Share | Uses ACTION_SEND with URI read grant | Recipient app receives only the selected URI grant |
| Downloads | User separately selects a Downloads folder tree | No automatic enumeration of all downloads |

## Engine adapter requirements

Every engine adapter must declare:
- Supported MIME types and extensions.
- View, edit, search, export, print, and annotation capabilities.
- Read-only and write behaviour.
- Save and recovery semantics.
- Threading and memory requirements.
- Native ABI and platform requirements.
- Licence, attribution, notice, and redistribution obligations.
- Security update and maintenance ownership.

## Android platform strategy

Android is the first-class target. Use native platform facilities for file selection, lifecycle, permissions, accessibility, sharing, and rendering where appropriate.

Shared domain code may be considered for Kotlin Multiplatform after a concrete reuse case is demonstrated. Do not force shared UI or engine code where platform-specific integration is more reliable.

## Desktop strategy

Windows and Linux are later targets. Desktop architecture must be reviewed independently, including window management, file access, packaging, keyboard interaction, and engine availability.

## Architecture gates

Production integration of a third-party engine requires:
1. Licence and distribution review.
2. Security and vulnerability review.
3. Maintainer and update assessment.
4. Android compatibility prototype.
5. Performance and memory measurements.
6. Document fidelity and regression tests.
7. Written architecture decision record.
