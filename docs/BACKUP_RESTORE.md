# FORMA Backup and Restore

## User workflow

- Open Settings → Backup & Restore.
- Create an encrypted backup from the documents currently indexed in the FORMA library.
- Choose a destination through Android's Storage Access Framework and set a password of at least 12 characters.
- Restore by selecting a FORMA `.forma` archive, entering its password, and choosing a destination folder through Android's folder picker.

## Archive format and security

- The archive uses a versioned binary header, a random 128-bit salt, a random 96-bit GCM nonce, and PBKDF2-HMAC-SHA-256 with 310,000 iterations to derive a 256-bit AES key.
- AES-256-GCM authenticates the encrypted ZIP payload and the format header as additional authenticated data.
- The password is not stored or transmitted. Password character arrays and derived key-spec password copies are cleared after use.
- Decrypted ZIP content is staged in the app's private cache. Restore does not create destination files until GCM authentication, manifest structure, entry names, file counts, expanded sizes, and SHA-256 content digests have all been checked.
- Archive entries use generated internal names rather than user filenames. Restore strips path components from display names and uses Android's document provider to create files in the user-selected folder. It does not intentionally overwrite existing files.
- FORMA does not transmit document contents to FORMA servers. The archive is encrypted before it is handed to the user-selected SAF destination; that storage provider may sync or store the encrypted archive according to its own service and privacy policies.

## Bounds

- Up to 500 indexed library documents.
- 100 MiB maximum per file.
- 500 MiB maximum combined document content.
- 550 MiB maximum encrypted/decrypted archive payload.
- Password length: 12–128 characters.

## Scope and operational cautions

- The backup includes the actual contents of the documents currently indexed by FORMA, not every file on the device. FORMA does not enumerate provider folders or scan device storage.
- A source document must still be readable through its persisted Android document URI grant when the backup is created.
- Restore writes copies into the destination folder selected by the user. It does not delete source files or replace existing files. If the destination provider fails during a multi-file restore, completed files remain and the UI reports the failures.
- Restored files are not automatically indexed as recent documents. The user can select the restored files through the system document picker to add them to FORMA's library.
- The archive password is not recoverable. Store it separately from the backup archive.
- Keep more than one backup copy in independent storage locations. Verify restore periodically, including on a second device.
- Physical-device validation is required for cloud document providers, removable storage, large files, low-storage conditions, and Android document-provider behavior before production release.
