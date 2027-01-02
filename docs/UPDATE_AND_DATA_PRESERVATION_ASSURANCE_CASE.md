# FORMA In-App Update and User-Data Preservation Assurance Case

**Document ID:** FORMA-SEC-UPDATE-001  
**Version:** 1.0  
**Effective date:** 2 January 2027  
**Status:** Engineering baseline; release-gated; not a certification claim  
**Application ID:** org.forma.app  
**Distribution target:** GitHub-hosted Android APK  
**Related:** IN_APP_UPDATE_DESIGN.md; UPDATE_DATA_PRESERVATION.md; BACKUP_RESTORE.md; RELEASE_PLAN_1.0.0.md; PHYSICAL_DEVICE_TEST_PLAN.md; VERIFICATION_LOG.md; TRACEABILITY.md

## 1. Assurance statement and limits

FORMA's updater is designed to install a compatible APK as an Android in-place package update while preserving the installed application identity and existing user data. It must never uninstall FORMA, clear application data, reset preferences, or modify user-selected document locations as an update strategy.

This is a conditional engineering assurance, not an absolute promise that no data can ever be lost. Android package replacement, storage hardware, provider behavior, Keystore availability, interrupted writes, pre-existing corruption and user actions are not wholly controlled by FORMA. Public claims must therefore be limited to behavior demonstrated by exact-head automated tests and same-signer physical-device acceptance.

**Data safety takes precedence over installation success.** If release integrity, package identity, version ordering, or signing continuity cannot be established, the updater must stop and leave the installed app intact.

## 2. Approved product experience

The founder-approved Settings entry is **Check for Updates**, immediately above **About FORMA**. Release discovery, changelog display, download and verification remain inside FORMA. A browser must not open for these operations. Android's system package installer is the required external system UI for final user confirmation; ordinary consumer Android does not permit FORMA to silently replace itself.

The screen displays:
- Installed version name and versionCode from the installed package.
- Latest published stable version, only after metadata validation.
- Publisher-provided What's New, What's Current and What's Fixed sections where supplied. Never invent release claims.
- States: not checked, checking, up to date, update available, downloading, verifying, ready to install, awaiting Android confirmation, and safe error.
- Manual Check for Updates, Update Now, retry and last-checked timestamp.
- Automatic update checks toggle, ON by default. OFF disables automatic network checks; manual checks remain available.

Automatic checks are opportunistic when the user opens the screen and the interval has elapsed. They are not an always-on background service. Network failure must not block offline work or local files.

## 3. Trusted update lifecycle

### 3.1 Discovery and metadata
1. Use fixed HTTPS endpoints for the canonical FORMA GitHub repository only.
2. Query the latest published stable release; exclude drafts and prereleases from the normal user channel.
3. Enforce connection/read timeouts, response-size bounds, strict JSON schema validation and approved redirect-host rules.
4. Treat remote metadata and changelog text as untrusted. Render as plain text; do not execute HTML or follow arbitrary links.
5. Validate tag/version syntax and require the expected APK asset and integrity metadata.
6. Compare Android versionCode numerically. Require candidate versionCode to be strictly greater than installed versionCode; do not rely on lexicographic versionName comparison.

### 3.2 Download
1. Download only after explicit **Update Now** user action.
2. Stream HTTPS bytes into a dedicated app-private temporary directory such as cache/updates.
3. Enforce maximum APK size, declared content length and actual received-byte bounds.
4. Use unique temporary filenames and bounded buffers; never load the whole APK into memory.
5. Expose an explicit Cancel download control during transfer and Cancel verification during integrity checks. Route both through coroutine cancellation; a partial or unverified file is never installable. Remove incomplete temporary APK data and restore a retryable UI state.
6. Flush and close the file and verify actual byte count before entering Verify.
7. Cache is disposable and must never be authoritative storage for user documents, durable drafts or settings.

### 3.3 Verification — fail closed
All checks must pass before installer handoff:
- SHA-256 equals the independently published digest or authenticated manifest value.
- APK package ID is exactly org.forma.app.
- APK versionCode is strictly greater than installed versionCode.
- APK signer matches the currently installed trusted signing identity under the supported exact-certificate policy.
- APK parsing, byte count, file readability and size bounds are valid.

A checksum detects corruption but does not independently authenticate publisher identity if both checksum and APK can be replaced. Signing-certificate continuity is a separate mandatory check. Production signing credentials must be protected and consistently used. The current exact-certificate policy does not support signing-key rotation; a future rotation requires a separately designed and tested protocol.

Never offer uninstall as a workaround for package/signer mismatch. Never weaken verification to make an update install.

### 3.4 Android installer handoff
- Use a narrowly scoped FileProvider content URI and minimum URI grant.
- Never expose filesystem paths or broad file URIs.
- If per-source install permission is disabled, explain and open Android's system permission settings, not a browser.
- Start the installer only after successful verification and explicit user action.
- Android owns final confirmation and installation progress. FORMA must not simulate installation percentage or claim success before Android confirms it.
- On return/relaunch, re-read the installed package version.
- If the user cancels, preserve the installed version and safely retain or clean only the updater's temporary APK.

## 4. Truthful animated progress

Use a restrained segmented phase bar: **Download → Verify → Ready to install**.

| Phase | Source of truth | Required behavior |
|---|---|---|
| Download | Actual received bytes / validated total bytes | Determinate animated fill, status text, cancellation |
| Verify | Real digest, package, version and signer checks | Separate verification state; no invented percentage |
| Ready | All verification checks passed | Completed state and explicit Install update action |
| Android install | Android Package Installer | Hand off; no simulated progress |

Interpolate only between actual byte-progress callbacks. Smoothing may reduce visual jitter but must not advance underlying progress. Do not move the bar while stalled or mark partial files ready. On failure, identify the failed phase and offer safe Retry. Keep status text visible and TalkBack-accessible; never communicate state by color/motion alone. Respect Android's system animator/reduced-motion setting by removing shimmer, spring, morph and indeterminate motion when disabled. Avoid 3D, parallax and liquid-wave effects in this critical path.

## 5. Data-preservation invariants

### 5.1 Package identity
A supported in-place update requires application ID org.forma.app, the same trusted production signing identity, and monotonically increasing versionCode. Android must replace the installed package; FORMA must not uninstall first. On rejection, preserve the installed app. Never ask users to uninstall, clear storage or install a differently signed package.

### 5.2 SAF and user-selected files
User document bytes are stored at SAF/provider-selected locations. The updater must not enumerate, move, rename, rewrite, truncate or clean those locations. For each provider test, record source name, size and SHA-256; confirm URI reopen; compare post-update size/hash; and verify edit/save to the intended destination. If a persisted URI grant is revoked or a provider becomes unavailable, detect loss of access and request user reselection. Do not confuse inaccessible URI with deleted file.

### 5.3 App-private state
Preserve recent-file references, collections, starred state, default output-folder reference where still authorized, non-sensitive settings, update preference, encrypted drafts and recovery metadata. Never clear preferences, files, databases or directories as update preparation.

### 5.4 Persistence baseline and backup limitations
The inspected source baseline uses SAF for document bytes, SharedPreferences for selected metadata/settings, and Android Keystore-backed AES-GCM protection for sensitive metadata and draft payloads. It does not currently document Room/SQLite or Android DataStore as the persistence basis. Reconfirm this inventory when architecture changes.

Updater downloads in cache/updates are disposable and are not authoritative user data. The manifest currently sets android:allowBackup="false". This does not normally prevent compatible in-place updates, but app-private data is not promised to restore after uninstall, app-data clearing, device loss or replacement. Do not enable Auto Backup without a restore design for Keystore-protected ciphertext and SAF grants.

Manual Backup & Restore covers documents indexed by FORMA's Library and collection organization. It is not a full-device backup and does not necessarily include every app preference, draft, SAF grant or private app datum. User-facing claims must retain this limitation.

## 6. Transactional migration protocol

1. Identify and validate the existing source without modifying it.
2. Read within explicit size and format bounds.
3. Produce replacement data under a separate key/destination.
4. Commit and check the commit result.
5. Read replacement back.
6. Decrypt/authenticate and parse with expected purpose/AAD and schema.
7. Validate semantic invariants and required fields.
8. Remove the old source only after successful read-back verification.
9. On any failure, retain the old source and report a safe recoverable state.

Never overwrite unreadable ciphertext with stale plaintext/default data. Never treat transient Keystore failure as proof that stored data is empty or corrupt. Never silently return an empty draft while a legacy source may remain. Preserve preference-file names, keys, aliases, purpose/AAD strings and format versions unless tested migration exists. Serialize concurrent save/migration/clear operations or prove races cannot discard newer drafts. Explicit user discard must be distinct from autosave, background flush and post-save cleanup. A failed document save must not clear its recovery draft.

Any future Room/SQLite migration must be explicit and non-destructive; destructive fallback migration is prohibited. Export schemas and test all supported upgrade paths, including skipped versions. Future DataStore key/file changes must retain the old source until the replacement is verified.

## 7. Threat and failure matrix

| Threat/failure | Required mitigation | Fail-safe outcome |
|---|---|---|
| Malformed/compromised release metadata | Fixed HTTPS endpoint, schema/size/redirect validation, safe text rendering | Reject release |
| APK tampering/truncation | SHA-256, byte count, package parse, signer continuity | No installer handoff |
| Rollback/wrong package | Strictly greater versionCode and exact package ID | Reject |
| Signing mismatch | Compare signer with installed trusted identity | Reject; never advise uninstall |
| Network loss/timeout | Bounded streaming, cancellation and retry | Existing app remains usable |
| Low storage/write failure | Bounded temporary writes and exception handling | No user-data mutation |
| Process death during download | Partial file remains invalid; safe cleanup/restart | No partial install |
| Installer cancelled | Re-read installed version on return | Existing version remains |
| SAF grant revoked | Re-check grant and request reselection | Do not claim file deletion |
| Keystore unavailable | Retain records; do not overwrite/clear | Recoverable state |
| Corrupt ciphertext | Preserve original bytes for recovery/diagnosis | No silent reset |
| Concurrent autosave/migration | Serialize or version/compare-and-set guard | Newer draft not overwritten |
| Schema incompatibility | Explicit tested migration | Retain source; safe failure |
| Huge/malicious changelog | Bound size and render plain text | Reject or safely truncate |

Logs must not contain document contents, PII, tokens, keys, raw release bodies or personal data. Use structured event names, phase codes and non-PII error categories.

## 8. Automated verification matrix

### Release metadata/version
Test stable, draft, prerelease, no-release, missing/duplicate/malformed/oversized fields, numeric ordering, equal/downgrade/overflow, unsupported redirect, timeout, HTTP error, cancellation, changelog parsing and safe rendering.

### APK integrity/package
Test correct and incorrect digest, missing digest, truncated APK, declared/actual length mismatch, correct/wrong package, lower/equal/higher versionCode, matching/mismatching certificate, malformed APK, parser failure and maximum-size boundaries.

### Download/installer
Test partial transfer, cancellation, retry, low disk, write failure, process recreation, scoped FileProvider URI and flags, install permission disabled/denied, installer cancellation and return. Confirm no browser launch for discovery/changelog/download and no unrelated cache/user file cleanup.

### Persistence/migration
Test successful and skipped-version migration; Keystore/encryption/decryption/commit/read-back/parse failures; corrupted ciphertext retention; encrypted/legacy conflicts; concurrent save/migration/clear; autosave versus explicit discard; failed document save; newer draft protection; and preservation of settings, collections, recent files, starred state and output-folder references.

Draft-store failure injection must exercise the production save entry points through an injected storage/crypto boundary. Cover unreadable existing ciphertext, injected Keystore decrypt failure, empty autosave against unreadable ciphertext, and a SharedPreferences commit failure. Assert that the original ciphertext and any legacy recovery source remain unchanged and that encryption is not attempted when an existing encrypted value cannot be authenticated. These tests are regression evidence for the guarded overwrite boundary, not proof of every Android Keystore/provider failure mode.

Use deterministic synthetic fixtures only. Never put private documents or credentials in test fixtures.

## 9. Physical-device acceptance

Required devices: Samsung Galaxy A07 and Galaxy A33.

Test prior → newer in-place upgrade without uninstall, skipped-version upgrade, controlled same-signer APK pair, local and supported SAF provider files, interrupted network, installer cancellation, safely reproducible low storage, and animator enabled/disabled.

Before/after, record SHA-256 for representative synthetic user documents. Verify names, bytes, collections, recent items, settings, output folder and recoverable drafts; reopen and edit/save selected documents. Record test ID, device/Android version, app version, commit SHA, APK digest, provider and outcome.

Never uninstall or clear app storage during preservation testing. Never use irreplaceable files. On signer conflict, stop and preserve the installation. Emulator success is not physical acceptance. A CI debug APK with a runner-generated key is not evidence of production signer continuity.

## 10. Release gates

Before public release:
- All required checks pass on the exact candidate SHA.
- No unresolved critical/high data-loss, privacy, integrity or security defect.
- Founder-controlled production signing identity is protected; keystore and passwords are never committed to GitHub.
- Release workflow publishes production-signed APK, consistent tag/version/versionCode, accurate notes and SHA-256 integrity metadata.
- Controlled same-signer upgrade is proven.
- ATP-041 update flow and ATP-042 data-preservation flow pass on both A07 and A33.
- Actual Keystore and preference failure-injection coverage is demonstrated.
- Backup/uninstall/data-clear and signing-key recovery limitations are documented.
- Founder explicitly approves publication. This document does not authorize merge, release tag, signing or publication.

## 11. Evidence semantics

- **Implemented:** source behavior exists at referenced commit.
- **Automated verified:** named test/check passed on exact commit SHA.
- **Physical verified:** recorded acceptance case passed on named device/build.
- **Partial:** behavior exists but acceptance incomplete.
- **Not Run:** no qualifying evidence.
- **Blocked:** prerequisite prevents testing.
- **Deferred:** founder-approved postponement, never a pass.

A prior-SHA CI pass does not verify later commits. Emulator testing does not establish physical behavior. Checksum success does not establish signer continuity. Installer handoff does not establish data preservation.

## 12. Known limitations and open risks

At authoring time, production signing credentials and a production-signed APK are not available; production same-signer upgrade testing and Galaxy A07/A33 acceptance remain outstanding. Manual Backup & Restore is not a complete backup of all app-private state. allowBackup=false means app-private data is not promised to restore after uninstall, app-data clearing or device loss. Signing-key rotation is unsupported. Deterministic Android instrumentation tests now inject crypto-read and SharedPreferences commit failures through the production draft-store entry points, and cover unreadable ciphertext/empty-autosave retention. These tests still require a successful exact-head CI run; they do not replace physical update acceptance or prove every hardware Keystore failure mode. Exact-head CI must be refreshed against the live PR head; historical CI snapshots are not current evidence.

Update this section when evidence changes. Never convert planned tests into passes.

## 13. Traceability

| ID | Assurance topic | Required evidence |
|---|---|---|
| UPDATE-001 | Settings screen and user-controlled checks | UI/settings tests, ATP-041 |
| UPDATE-002 | Stable release discovery and changelog | Parser/version tests, safe-render tests |
| UPDATE-003 | Bounded download and truthful animation | Downloader/progress/reduced-motion tests |
| UPDATE-004 | APK integrity, package, version and signer | Digest/parser/signer negative tests |
| UPDATE-005 | Installer handoff | FileProvider/permission/cancel tests, ATP-041 |
| DATA-001 | In-place identity and data retention | Same-signer upgrade, ATP-042 |
| DATA-002 | SAF document preservation | Hash/reopen/save evidence, ATP-042 |
| DATA-003 | Encrypted draft migration | Failure-injection and migration tests |
| DATA-004 | Settings/collections/URI grant preservation | Migration tests, ATP-042 |
| DATA-005 | Backup and restore limitations | Scope review and user docs |
| SEC-UPDATE-001 | Fail-closed update boundary | Threat tests, exact-head CI and security review |

## 14. Change control

Changes to application ID, signer, versionCode policy, persistence keys, encryption aliases, purpose/AAD strings, document paths, backup policy, update endpoints, release manifest or migration behavior require impact assessment, migration/rollback strategy, regression tests, traceability updates and physical acceptance coverage. Founder approval is required for product, release identity, distribution or irreversible data-policy decisions.

No content here authorizes merging PR #100, modifying main, publishing a release, creating a production signing key or changing product scope.


## Explicit updater cancellation implementation record — 3 January 2027

The approved in-app updater screen exposes **Cancel download** during transfer and **Cancel verification** during APK integrity/package/version/signer checks. Cancellation propagates through the coroutine to the cancellation-aware repository stream. Incomplete temporary APK files are removed by the repository failure path; the UI does not mark an APK Ready or start Android's installer. ATP-041 now includes explicit cancellation in both phases. This implementation is awaiting exact-head CI and physical acceptance on Galaxy A07 and Galaxy A33.

**Last modified:** 2027-01-03 00:16 +08:00
**Modification log:** 2027-01-03 00:16 +08:00 — clarified visible cancellation controls, safe temporary-file cleanup and acceptance evidence.
