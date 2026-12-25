# ADR-0008: SAF-backed Files workspace and local metadata protection

- **Status:** Proposed for review; implementation is in PR #28 and CI verification is pending.
- **Date:** 2026-12-26
- **Decision owners:** FORMA product team; repository merge approval remains with `sudo-love-me`.
- **Related requirements:** FRM-010, FRM-011, FRM-012, FRM-013, FRM-047 through FRM-054.

## Context

FORMA needs a Files workspace that can browse user-authorized locations and perform document-management actions without assuming unrestricted filesystem access. Android Storage Access Framework (SAF) providers vary: some are read-only, some do not implement copy/move, and provider metadata may be incomplete or stale.

The current prototype previously presented recent-file filters but did not provide a true folder browser. It also stored recent URI/name metadata and Starred URI identifiers in plaintext SharedPreferences. These gaps require explicit treatment.

## Decision

1. Use Android SAF document and tree URIs as the file-access boundary.
2. Use AndroidX DocumentFile 1.0.1 for provider-neutral directory listing, folder creation, capability inspection, rename and delete operations. The dependency is from AndroidX/Google Maven and is Apache-2.0 licensed; verify its resolved checksum through the repository's dependency-verification workflow.
3. Use DocumentsContract copy/move operations only when the provider implements them. Report provider rejection and never simulate a successful operation.
4. Keep the primary selected folder and the separately selected Downloads folder as independent, user-granted SAF trees. The selected root URI is held in workspace memory; the persisted Android URI permission remains OS-managed. A user may need to select the location again after process recreation.
5. List direct children only. Do not recursively crawl the device or claim a global device index.
6. Separate app-level Recent and Starred views from provider-backed folder locations. Removing a Recent item must not be represented as deleting the underlying file.
7. Protect recent document URI/name metadata and Starred URI identifiers with AES-GCM using a key generated and retained by hardware-backed Android Keystore. Verify the key is inside secure hardware before use. Store only ciphertext in SharedPreferences. Migrate and remove legacy plaintext preferences. If hardware-backed storage or encryption is unavailable, fail closed and do not fall back to plaintext.
8. Keep PDF rendering local with Android PdfRenderer and keep the source document unchanged during viewing.

## Alternatives considered

### Raw filesystem paths and broad storage permissions

Rejected. This would overstate app access, require broader permissions, fail with cloud/document providers, and undermine user control.

### DocumentsContract-only implementation

Viable, but it requires more URI and metadata plumbing for common provider-neutral file operations. AndroidX DocumentFile provides a small, platform-maintained wrapper while DocumentsContract remains available for copy/move operations.

### Recursive indexing of all device storage

Rejected. It is incompatible with least-privilege SAF access, can be expensive, and would imply access the user has not granted.

### Plaintext recent-file preferences

Rejected because document URIs and names can reveal private information. Encryption is required; encryption failures must fail closed.

## Consequences and limitations

- Users explicitly select a root folder and, separately, a Downloads folder.
- Folder listing is limited to direct children of the selected tree/document folder.
- Provider capability flags are advisory; every operation still handles runtime failure.
- Copy is file-only in the current implementation.
- File copy and move use a folder destination picker within the active SAF tree. Folder copy remains unsupported; provider support is required for file copy/move.
- Multi-select bulk deletion is confirmed and may partially fail; failures must identify that the provider rejected some items.
- A persisted URI grant does not itself restore the app's selected root after process recreation; the location may need to be selected again.
- Recent/Starred metadata is encrypted, but this ADR does not claim that every existing editor draft store has been migrated to Keystore encryption.
- Physical testing on Samsung Galaxy A33 and A07 and across multiple document providers remains mandatory.

## Security, privacy and accessibility impact

- No broad shared-storage permission is added.
- Document contents remain local; no network upload or remote index is introduced.
- Sharing is initiated by the user for a selected item and grants read access to the receiving Android app.
- Destructive operations require explicit confirmation.
- File names are validated for blank input, path separators, control characters, dot segments and excessive length.
- File rows expose action labels through Compose controls; screen-reader and touch-target checks still require physical-device validation.
- Keystore key lifecycle, encrypted preference migration, tamper handling and device backup/restore behaviour require additional security tests.

## Verification plan

- Android CI: dependency locking/checksum verification, debug build, unit tests, lint, APK upload, emulator boot and app launch.
- Unit tests: file/folder name validation, including path separators, control characters, dot segments and length limits.
- Integration tests still required: SAF folder selection, child listing, provider read-only state, create/rename/delete, copy/move unsupported-provider responses, partial bulk delete, revoked grants and provider-side removal.
- Security tests still required: verify preferences contain ciphertext rather than URI/name plaintext; verify migration removes legacy keys; verify tampered ciphertext and unavailable/invalidated keys fail closed.
- Physical-device tests: Samsung Galaxy A33 and A07, plus multiple local/cloud document providers.
- Do not mark the related requirements verified until the test evidence is recorded in `docs/VERIFICATION_LOG.md`.

## References

- [Android Storage Access Framework](https://developer.android.com/guide/topics/providers/document-provider)
- [AndroidX DocumentFile](https://developer.android.com/reference/androidx/documentfile/provider/DocumentFile)
- [DocumentsContract](https://developer.android.com/reference/android/provider/DocumentsContract)
- [Android Keystore system](https://developer.android.com/privacy-and-security/keystore)
