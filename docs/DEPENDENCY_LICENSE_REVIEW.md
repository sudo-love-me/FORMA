# FORMA 1.0.0 — Dependency and License Review

**Review status:** Engineering review completed for the regular-app release runtime dependency scope; not legal certification.  
**Reviewed:** 2 January 2027  
**Application candidate:** `1.0.0-rc.1` (`versionCode 1000001`, `org.forma.app`)  
**PR:** #100, `integration/forma-pre-device-2027-01-02`  
**CI evidence:** [Android CI run #2111](https://github.com/sudo-love-me/FORMA/actions/runs/53278001890), PR head `7d41a32fb1d0a40868fa4379349ed485917f8383`  
**Checked-out merge commit:** `6a8bb0ac7e3f455ed733cce09e2495d60a4202f9` (GitHub pull-request merge ref for that run)

## 1. Evidence and artifact provenance

The workflow generated a CycloneDX 1.6 component inventory and a Markdown license report from the committed app, prototype and buildscript Gradle lockfiles plus POM/archive metadata already in the Gradle cache.

| Artifact | Run artifact ID | SHA-256 | Retention |
|---|---:|---|---|
| `forma-dependency-inventory` ZIP | `18458535668` | `ed7d83771a783740d8e896e1bc9676feb5d1345b740f8ea20a74630cc36c557f` | 30 days |
| `forma-debug-apk` ZIP | `18457518862` | `12772402166ac4ff3a6f38b90b959b4ecf7b948be6a4ed3cc6250fa9d3b4ab5c` | 14 days |
| APK inside ZIP | — | `2972908d447aee30e0d274b6b39b5599115a815fcaf11f54e0e694ce52efcd6e` | Same as APK artifact |

The APK ZIP contains only `app-debug.apk` and `app-debug.apk.sha256`; it excludes the separate local-inference prototype APK. The APK's internal checksum was recomputed and matched the checksum file. The ZIP digest was recomputed and matched GitHub's artifact digest.

For pull-request events, GitHub checks out a synthetic merge commit. The SBOM report's `Source commit` value is that tested merge commit (`6a8bb0a...`); the GitHub artifact metadata associates the run with PR head `7d41a32...`. Both identifiers are retained above to avoid confusing the tested tree with the feature-branch head.

## 2. Inventory results

The generated report contains **297 locked components**:

| Gradle scope | Components | Meaning |
|---|---:|---|
| Required | 127 | Present on regular app `releaseRuntimeClasspath` |
| Optional | 115 | Other app lockfile configurations, not regular release runtime |
| Excluded | 55 | Prototype or buildscript/tooling lockfiles, not regular FORMA APK runtime |
| **Total** | **297** | |

Across all scopes:
- 249 components had POM-declared license metadata.
- 26 components had embedded JAR/AAR license filenames but no POM license declaration.
- 22 components had no POM or embedded archive license metadata found.

The 48 artifact-only/unresolved entries are not in the regular app release runtime scope: 26 optional artifact-only entries, 17 optional unresolved entries and 3 excluded unresolved entries. They remain visible in the generated report and must be reviewed if their scope changes or if they are included in another shipped application.

## 3. Required release-runtime license disposition

Of the 127 required release-runtime components:
- 125 have license declarations in Maven POM metadata.
- Two lack POM/embedded license metadata in the CI cache and were manually verified against upstream project licensing sources.

| Coordinate | Version | Disposition | Evidence |
|---|---|---|---|
| `com.google.auto.value:auto-value-annotations` | `1.6.3` | Apache-2.0 | [Google Auto upstream license at the matching tag](https://github.com/google/auto/blob/auto-value-1.6.3/LICENSE.txt) |
| `com.google.guava:listenablefuture` | `1.0` | Apache-2.0 | [Guava v26.0 COPYING](https://github.com/google/guava/blob/v26.0/COPYING) and [Maven Central artifact metadata](https://central.sonatype.com/artifact/com.google.guava/listenablefuture/1.0) |

The POM-declared required runtime entries resolve to Apache-2.0 or the declared BSD/Apache dual-license entry. No copyleft license identifier was found in the 127 required runtime entries in this inventory. This is a bounded engineering review of the generated lockfile scope, not a legal opinion or a complete audit of every bundled/system component.

## 4. Bundled assets and scope limitations

The generated inventory lists these regular-app bundled notices:
- Material Symbols Rounded Apache-2.0 notice.
- Signature Studio font licence inventory and per-font licence files.

The separate prototype's llama.cpp MIT notice is listed in the repository but is not part of the regular FORMA APK.

The CycloneDX file is a component inventory, not a complete dependency graph. It does not encode dependency relationships, Android SDK/NDK contents, external model downloads or bundled assets as SBOM components. The repository's [third-party notices](THIRD_PARTY_NOTICES.md) remain part of release documentation.

## 5. Verification result and follow-up

Android CI run #2111 passed on PR head `7d41a32fb1d0a40868fa4379349ed485917f8383`:
- Strict Gradle dependency verification.
- Regular app debug and unsigned release builds.
- JVM unit tests and Python dependency-inventory generator tests.
- Android lint.
- APK checksum generation and artifact upload.
- SBOM/license report generation and artifact upload.
- Emulator boot, **45 Android instrumentation tests with 0 failures/errors/skips**, and app install/launch.
- Actual offline inference smoke test for the separate prototype.
- OSV dependency vulnerability scan.
- Actual GitHub Dependency Review job.

The separate conditional Dependency Review prerequisite guard was skipped; it is not the vulnerability review job. The actual Dependency Review and OSV jobs both passed.

**Important:** run #2111 verifies the listed PR head only. Any subsequent commit, including a documentation-only commit, requires a new exact-head CI run before its artifact is used for physical-device acceptance. This review must be refreshed if the release dependency graph changes.
