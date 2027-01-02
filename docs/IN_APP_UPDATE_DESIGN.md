# FORMA App Update Experience

**Status:** Founder-approved product and interaction design; implementation in progress  
**Approved:** 2 January 2027  
**Distribution target:** GitHub-hosted Android APK  
**Application ID:** `org.forma.app`

## Product decision

The official Settings entry is **Check for Updates**, placed immediately above **About FORMA**. The full experience remains inside FORMA. A browser must not open for release checks, changelog display, or APK download. Android's system package installer is the only required external UI for final installation confirmation.

## Screen requirements

- Installed FORMA version and version code; latest stable version when available.
- Clear states: not checked, checking, up to date, update available, downloading, verifying, awaiting Android confirmation, or safe error.
- Publisher-provided release notes, including **What's New**, **What's Current**, and **What's Fixed** where supplied. Do not invent release claims.
- Animated **Check for Updates** button, **Update Now** action, truthful download progress, explicit **Cancel download** / **Cancel verification** controls, retry path and last-checked timestamp.
- **Automatic update checks** toggle, ON by default. Manual checks remain available when disabled.

## Workflow

1. Open Settings → Check for Updates.
2. If automatic checks are enabled and the 24-hour interval elapsed, check GitHub Releases. Manual checks are always available.
3. Query only the fixed FORMA repository's latest published stable release. Drafts and prereleases are excluded.
4. Validate the release tag, APK asset and SHA-256 digest.
5. Display installed/latest versions and publisher release notes in-app.
6. On **Update Now**, download over HTTPS to bounded app-private cache storage with progress.
7. Verify APK SHA-256, package identifier `org.forma.app`, strictly increasing version code and signing-certificate continuity with the installed application.
8. Fail closed on missing or invalid metadata, checksum mismatch, package mismatch, version rollback or signing mismatch.
9. Invoke Android's package installer through a scoped FileProvider URI. If per-source installation permission is disabled, explain and open Android's permission screen, never a browser.
10. The user confirms installation in Android. FORMA refreshes its version when relaunched/returned.

## Security and reliability

- Fixed HTTPS endpoints; no user-controlled update URLs.
- Strict timeouts, bounded metadata/APK size, approved redirect hosts and cancellation-aware streaming.
- App-private cache only; partial file cleanup and no shared-storage APK copies.
- Never log release bodies, APK contents, credentials, PII or document data.
- Network failure must not block offline use or local documents.
- No silent or mandatory installation.
- Debug signing is not production evidence. Production updates require protected signing credentials.

## Release publishing contract

Every stable GitHub Release must have a matching tag/version name and monotonically increasing version code, one production-signed APK, a SHA-256 asset digest (or independently authenticated manifest), and accurate release notes. Missing integrity metadata blocks installation.

## Acceptance criteria

- Entry immediately above About FORMA and searchable.
- Actual installed version/version code shown.
- Manual check animates and reports no-release/update/error without opening a browser.
- Auto-check preference persists and disables automatic checks when OFF.
- Stable-only release comparison and accurate changelog display.
- Bounded private APK download with actual-byte progress, explicit cancellation during download/verification, safe partial-file cleanup and retry.
- Digest, package, version and signer checks enforced before installer launch.
- Direct Android installer handoff and permission recovery.
- Offline failures do not block local work.
- Automated tests cover version comparison, malformed release data, digest, package/signature mismatch, rollback, size bounds, cancellation and recovery.
- Physical tests cover installer handoff, permission, install/return, network interruption and local-document preservation.

## Release gates

The in-app UI and release check can be exercised before production signing is configured. Production APK installation remains gated on protected production signing identity and a release workflow publishing the APK and integrity metadata. Exact-head CI and physical-device acceptance are required.

## Progress animation and phase behavior

The update path uses a restrained segmented phase indicator:

- **Download:** determinate fill from actual bytes received and validated APK size.
- **Verify:** separate phase for digest, package, version and signing-certificate checks; no invented percentage.
- **Ready to install:** verification complete, waiting for the user's explicit Install update action.

Use a subtle animated fill and optional restrained shimmer during real download activity. Never simulate progress while the network is stalled. On failure, identify the failed phase and offer Retry. A partial APK is never installable. Android's system installer owns the actual installation progress and confirmation after handoff.

Respect the Android system animator/reduced-motion setting. When motion is disabled, remove shimmer, spring and morph effects and use immediate/static phase changes. Status text must remain visible and TalkBack-accessible. Avoid decorative 3D, parallax and wave effects in this critical workflow.

The current implementation includes the segmented Download → Verify → Ready indicator, byte-based determinate download progress, and the shared `rememberFormaMotionEnabled()` reduced-motion policy. Before a new download, the updater removes only its own `.part` and `.apk` artifacts from the dedicated private update cache and fails safely if cleanup cannot complete. Release metadata must bind the exact HTTPS GitHub repository, release tag and asset name. A verified APK cannot be overwritten by starting another download; if the cached APK is no longer present, the download action becomes available again. These are implementation statements; exact-head CI and physical acceptance remain required.

## Segmented progress implementation update — 2 January 2027

- The download bar now smooths transitions between actual byte-progress callbacks and exposes Download / Verify / Ready phases.
- Verify begins only after the declared download length is received; digest, package, version and signing checks then run. No percentage is invented for verification.
- The updater consumes the app-level `FormaMotionProvider` policy. That provider observes Android animator-duration, transition-animation and window-animation scales for the lifetime of the UI tree; if any scale is disabled, invalid, or cannot be read/observed, updater motion fails closed to static progress and status changes. The policy updates while the screen remains visible rather than sampling only on entry.
- Android's system installer owns actual installation progress and confirmation after handoff.
- Draft migration sources are retained until encrypted replacements are committed and read back/decrypted. Exact-head CI and physical acceptance remain pending.


## Canonical assurance case

See [UPDATE_AND_DATA_PRESERVATION_ASSURANCE_CASE.md](UPDATE_AND_DATA_PRESERVATION_ASSURANCE_CASE.md) for the consolidated security architecture, threat model, package/signer requirements, bounded download, progress-state truthfulness, safe migration protocol, automated test matrix, physical acceptance and release gates.

The segmented Download → Verify → Ready indicator reports real byte progress only during download. Android's installer owns installation progress after handoff. Production readiness remains conditional on exact-head CI, protected production signing, same-signer upgrade tests and physical data-preservation acceptance.


## Reduced-motion integration correction — 2 January 2027

The update screen now uses the shared `rememberFormaMotionEnabled()` policy rather than reading only `ValueAnimator.areAnimatorsEnabled()` once on composition. This keeps Download progress interpolation and verification indicators consistent with the app-wide policy and responds to live changes in all three observed Android animation scales. The existing `FormaMotionSpecTest` covers disabled, zero, negative, non-finite and positive scale values; the updater screen still requires physical reduced-motion acceptance on Galaxy A07 and A33.


## Explicit cancellation control — 3 January 2027

The update screen now exposes **Cancel download** during APK transfer and **Cancel verification** while integrity/package/version/signer checks are running. Cancellation is routed through the download coroutine; the repository's cancellation-aware stream path removes the incomplete temporary APK and does not start Android's installer. Cancellation feedback explicitly states that no update was installed and existing app/files remain unchanged. This is an implementation change; exact-head CI and physical interruption/cancellation acceptance remain required.

**Last modified:** 2027-01-03 00:16 +08:00
**Modification log:** 2027-01-03 00:16 +08:00 — documented explicit updater cancellation controls and acceptance behavior.
