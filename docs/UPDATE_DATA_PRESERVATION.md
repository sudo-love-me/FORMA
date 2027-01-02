# Update Data Preservation and Recovery Policy

**Status:** Engineering safety requirement proposed for FORMA 1.0.0 release gating  
**Applies to:** Android APK in-place updates, local persistence, document providers, draft migrations and release acceptance  
**Related:** [In-app update design](IN_APP_UPDATE_DESIGN.md), [physical-device test plan](PHYSICAL_DEVICE_TEST_PLAN.md), [backup and restore](BACKUP_RESTORE.md)

## 1. Non-negotiable update behavior

An ordinary in-place APK update must not intentionally delete, move, rename, truncate, overwrite or reset user-created documents or application data.

The update flow must preserve, where supported by Android and the active storage provider:

- Files in user-selected SAF locations, including documents, PDFs, scans, presentations, spreadsheets, images and exports.
- Existing document bytes and file names.
- FORMA's encrypted recent-file references, collections, starred state and selected output-folder reference.
- Recoverable editor drafts and locally stored work.
- Non-sensitive user settings and update preferences.
- Android's persisted SAF URI grants, subject to package-update and provider behavior.

An update must not run a cleanup operation against user-selected document locations. The updater may create and remove only its own temporary files inside its dedicated app-private cache directory.

## 2. Android package replacement conditions

Android normally retains an application's private data when the Package Manager replaces an installed package with a compatible update. This is not equivalent to uninstalling and reinstalling.

For FORMA's current sideloaded APK update path:

- Keep the application ID exactly `org.forma.app`.
- Sign every update with the same trusted signing identity as the installed application. The current updater requires exact signing-certificate continuity; signing-key rotation is not supported by this implementation.
- Increase `versionCode` monotonically for every published update.
- Do not instruct users to uninstall FORMA to resolve an update failure.
- If Android rejects an APK because of package or signer mismatch, stop. Do not offer an uninstall workaround.
- Do not clear application data, reset preferences, delete drafts or recreate app-private storage as part of an update.

A package-name or signing-key mismatch should result in a rejected update, not an attempt to replace the user's installation with a different app identity.

## 3. FORMA's current persistence architecture

The inspected application source does not contain a Room/SQLite database or Android DataStore implementation.

Current persistence includes:

- User documents are opened, imported and saved through Android's Storage Access Framework (SAF). Their actual bytes are stored at the user/provider-selected locations, not in the updater's cache.
- Recent-file references, collection metadata, default output-folder references and sensitive editor-recovery values use app preferences with encrypted payloads protected by Android Keystore-backed AES-GCM code.
- Some non-sensitive settings use ordinary SharedPreferences values.
- Temporary updater downloads are stored only in `cache/updates/`. Android may evict cache data; it must never be the authoritative location for user documents or durable drafts.
- `android:allowBackup="false"` disables Android Auto Backup for the app. This does not normally affect an in-place APK update, but it means users must not be promised that app-private settings and drafts are restored after uninstall, app-data clearing or device loss.

The existing manual Backup & Restore feature backs up actual contents of documents currently indexed by FORMA's library and their collection organization. It does not enumerate every file on the device, and it is not a full backup of every app preference, draft, SAF grant or private app datum. Do not describe it as a complete device backup.

## 4. Draft migration and encrypted persistence rules

- Never delete the only recoverable copy of a draft before the replacement has been successfully encrypted and committed.
- A failed encryption, Keystore access error, interrupted write or failed preference commit must not clear the legacy source.
- Do not silently return an empty draft when a recoverable legacy draft remains available.
- Do not fall back from authenticated ciphertext to stale plaintext when ciphertext authentication fails. Preserve both records for recovery/diagnosis and report a safe recovery state; never overwrite the encrypted record.
- Migrate legacy data transactionally: validate source, encrypt to a new key, commit new ciphertext, read it back/decrypt and validate, then remove the legacy value only after successful verification.
- Preserve existing preference-file names, keys, encryption aliases, purpose/AAD strings and data-format versions unless a tested migration is provided.
- Any future Room/SQLite database must use explicit, non-destructive migrations. Destructive fallback migration is prohibited. Commit exported schemas and test upgrades from every supported prior version, including skipped-version upgrades.
- Any future DataStore key or file migration must retain the previous source until the new representation is verified.

## 5. Update animation and progress truthfulness

Use a restrained **segmented phase bar** with a subtle animated progress fill:

1. **Download** — determinate progress based on bytes actually received versus the validated APK size.
2. **Verify** — show a distinct verification phase while SHA-256, package, version and signing identity are checked. Do not invent a percentage for cryptographic verification.
3. **Ready to install** — show a completed verification state and an explicit Install update action.

The system package installer owns installation progress and final confirmation. FORMA must not pretend to know the install percentage after handing off to Android.

Animation requirements:

- Smoothly animate real download progress between reported byte milestones; never fabricate progress or advance while stalled.
- Use a restrained shimmer only as a status affordance, not as a substitute for real progress.
- Show the failed phase and a clear Retry action. Do not expose a partial APK as installable.
- Keep a successfully verified APK available for installer-handoff retry where safe.
- Respect Android's system animator/reduced-motion setting: remove shimmer, spring and morph effects and use immediate/static phase changes when motion is disabled.
- Keep status text visible and accessible to TalkBack; do not communicate phase only through color or animation.
- Do not use decorative 3D, parallax, wave or bento transitions in the critical update path. They add complexity without improving integrity or progress feedback.

## 6. Release acceptance: data preservation

Before a public release, install a prior candidate, create representative synthetic data, and install the newer candidate over it without uninstalling.

Verify on both Samsung Galaxy A07 and A33:

- Existing SAF documents remain byte-for-byte identical (compare SHA-256 before and after).
- Documents can still be opened, edited and saved to the original or explicitly selected destination.
- Recent-file entries, collections, starred state and output-folder selection remain usable.
- Text, Slides, CSV/workbook and Signature Studio recovery data remains present and readable.
- User settings and the automatic-update preference remain unchanged.
- A failed, cancelled, interrupted or rejected update does not alter existing files or app data.
- A user who skips one or more releases can still update successfully from the supported prior version.
- The app does not request or perform uninstall, clear-data, reset or broad storage cleanup.
- Update cache cleanup affects only FORMA's own temporary APK files.

Record exact installed and target version names/codes, APK SHA-256, signing-certificate fingerprint, device/OS, candidate commit SHA, test result and evidence. Test synthetic files only; do not upload personal documents or filenames into CI logs.

## 7. Known limits and explicit non-guarantees

- No software can guarantee survival after a user uninstalls the app, clears its storage, factory-resets the device, loses the device, or a storage provider independently deletes/corrupts data.
- SAF providers may revoke grants or become unavailable. The original provider-held file may still exist even when FORMA must ask the user to reselect it.
- The updater's private cache is temporary and may be cleared by Android.
- Current automatic update checks run when the user opens Check for Updates after the configured interval; they are not a background service.
- Android requires user confirmation for sideloaded APK installation. FORMA cannot silently install an update.
- A production update cannot be validated using a debug-signed installation.

These limitations must be disclosed accurately. Do not promise that all app-private drafts can be recovered after uninstall or device loss.

## 8. Required follow-up work

- [x] Harden TextDraftStore, EditorDraftStore and RecentDocumentStore migration so failed secure migration does not delete the only recoverable source.
- [x] Prevent new recent/starred writes from overwriting unreadable encrypted metadata or un-migrated legacy sources.
- [x] Add pure regression tests for failed write, failed read-back verification and successful migration decisions.
- [x] Add Android instrumentation tests through production draft-store entry points for unreadable encrypted values, injected Keystore decrypt failures, empty-autosave retention and failed SharedPreferences commits. Exact-head CI must pass before these tests count as verified.
- [x] Add ATP-042 update-over-install data preservation acceptance on both target devices.
- [x] Upgrade the download UI to Download → Verify → Ready phases, animate only real byte progress, and omit indeterminate spinner motion when Android animations are disabled.
- Establish protected signing-key custody and a controlled same-signer test-release process before end-to-end installation acceptance.


## Canonical assurance case

The authoritative consolidated engineering baseline is [UPDATE_AND_DATA_PRESERVATION_ASSURANCE_CASE.md](UPDATE_AND_DATA_PRESERVATION_ASSURANCE_CASE.md). It defines the update trust boundary, package and signer continuity, bounded download, segmented progress truthfulness, transactional migration, threat/failure matrix, automated test matrix, Galaxy A07/A33 physical acceptance and release evidence semantics.

An in-place update is designed not to delete user data, but FORMA does not claim an absolute guarantee against all Android/provider/device/Keystore/storage failures. The updater must fail closed and never recommend uninstalling FORMA to work around an update error.
