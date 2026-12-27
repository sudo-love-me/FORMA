# GridCraft evaluation for FORMA Sheets

**Date:** 2026-12-27  
**Status:** Technical assessment; no production dependency approved  
**Scope:** Public GridCraft Rust engine and GridCraft for Android repository  
**Decision owner:** FORMA's sole founder and maintainer

## Executive recommendation

Evaluate GridCraft as a replaceable spreadsheet-engine candidate behind a FORMA-owned Kotlin/Compose adapter. Do not fork the full Android app as FORMA's UI, replace the current editor, or add its native dependencies to the production build yet.

The current FORMA Sheets baseline was merged in PR #69. This isolated proof of concept (POC) evaluates whether GridCraft can later replace or augment the bounded Kotlin engine behind a FORMA-owned adapter; it does not supersede or modify the merged baseline.

## Evidence reviewed

### GridCraft Android

The public Android README describes a Kotlin/Jetpack Compose application using the shared Rust GridCraft engine. It advertises XLSX open/save, import of XLSM/XLTX/XLSB/XLS/ODS/CSV, formula functions and dynamic arrays, styles, charts, shapes, pictures, sort/filter, drawing, comments, notes, freeze panes, printing and PDF sharing. It also says untouched content such as pivot caches, rich data and macros is kept as found.

Important qualification: the README lists contextual PivotTable tabs but does not document enough Android-specific create/edit/refresh workflows to establish PivotTable parity. Preservation of untouched parts is not the same as editing those parts.

The Android build instructions currently specify JDK 17+, Android SDK API 37, NDK 29.0.14206865, a pinned Rust toolchain, and cargo-ndk 4.1.2. The README says the Gradle build compiles Rust, generates Kotlin bindings and fetches pinned fonts. In the isolated CI attempt, Google’s SDK repository exposed API 37 as `platforms;android-37.0`, while the pinned upstream Gradle file requests `compileSdk = 37`. The POC now installs the published `android-37.0` package and creates a build-only `android-37` directory alias; it does not modify the pinned upstream checkout. This is a reproducible-build workaround that still needs confirmation from the complete Gradle build.

The Android repository's license files are MIT and Apache-2.0; bundled third-party material is separately attributed in NOTICE and ATTRIBUTION.md. These notices and assets must be reviewed before redistributing any copied code or assets.

### Rust engine

The upstream engine describes an engine-first Cargo workspace with separate core, formula, functions, model, calc, xlsx, chart and engine crates. Its README explicitly labels the project alpha and estimates about 50% readiness for real work. It also warns that its function counts are an inventory, not proof of Excel semantic parity.

The upstream architecture and parity documents describe substantial functionality, including dependency-graph recalculation, dynamic arrays, worksheet functions, XLSX structures, charts and PivotTable commands. Those descriptions are useful test targets, not acceptance evidence for FORMA.

### FORMA compatibility baseline

The current FORMA Android app uses Kotlin/Compose, compileSdk 36 and minSdk 26. GridCraft Android's documented API 37 build requirement and minSdk 29 (from its Android Gradle configuration reviewed during research) are not a drop-in match. A dependency decision must explicitly address both build-toolchain and minimum-Android-version consequences. Do not silently raise FORMA's minimum supported Android version.

The current FORMA Sheets baseline is merged in PR #69. It includes Workbook Home/editor navigation, a multi-sheet workbook model, a bounded formula parser/evaluator and function catalogue, XLSX import/export, package/resource limits, export read-back verification and encrypted recovery. Data validation, merged cells, pivot tables, slicers, charts, defined names and several advanced OOXML features remain outside the implemented scope. Unsupported content must continue to be rejected explicitly rather than silently discarded.

## Code-level observations from the Android wrapper

The Android wrapper was inspected beyond its README and build files:

- `apps/gridcraft-android/src/lib.rs` exposes a UniFFI API, states that methods may be called from any thread, keeps the session lock around commands/snapshots, and builds viewports after releasing the lock. It declares `#![forbid(unsafe_code)]` and denies several panic-prone Clippy patterns. This is a positive design signal, not a substitute for FFI and fuzz testing.
- The public `MobileSession.execute()` bridge accepts a command identifier and a raw JSON parameter string. FORMA must not expose that arbitrary command surface to UI code; the adapter should provide typed, allowlisted operations, bound payload sizes, validate command-specific values and map errors to safe user-facing states.
- `WorkbookFiles.copyToCache()` copies the selected workbook into an app cache directory using an unbounded `InputStream.copyTo()`. The copied workbook is plaintext. The path is app-private, but it is not encrypted and there is no per-file or total cache size limit in that helper.
- `WorkbookFiles.write()` streams a generated workbook directly to the selected provider URI with mode `wt`. This can truncate an existing destination before the complete replacement has been verified; it is not an atomic safe-save operation.
- The Android activity reads selected image content with `readBytes()` before insertion. No input-size bound is visible at that call site; image import must enforce compressed-byte and decoded-dimension limits before allocation.
- The source Android manifest sets `allowBackup=false` and declares legacy `READ_EXTERNAL_STORAGE` only through API 32. This is a positive baseline, but the merged manifest and transitive library permissions must be audited before adoption; source-manifest inspection alone does not prove the final permission set or network behavior.
- `AppViewModel.open()` uses the plaintext cache copy as the engine input. `saveTo()` also creates a plaintext temporary `book.xlsx` under cache before copying it to the provider.

These are concrete integration blockers for FORMA's privacy and data-integrity baseline. A FORMA adapter must not inherit unbounded plaintext workbook staging or direct destructive writes. The POC must demonstrate bounded streaming, encrypted app-private staging (or a design that avoids plaintext staging), cleanup on every terminal path, and verified safe-save semantics. Where SAF providers do not support atomic replacement, write to a new document and only then let the user replace the old one, or clearly preserve the original and report the limitation.

## Licensing and attribution review

The pinned upstream revision used by PR #56 is `72d5bfc0729d0966e9bd966c2eabaa0312eea3ff` in `bearcraft-studios/gridcraft-android`.

Verified from that exact revision:

- The workspace declares `MIT OR Apache-2.0`; both `LICENSE-MIT` and `LICENSE-APACHE` are present.
- `NOTICE` identifies Lucide icons under ISC and bundled typefaces under SIL Open Font License 1.1. It states that Rust crates from crates.io retain their own licences.
- `ATTRIBUTION.md` identifies ArtCraft brand assets as proprietary trademarks, not open source. FORMA must not copy those brand files, names, or artwork. The upstream README also states that GridCraft is not affiliated with Microsoft.
- The app build includes more than the core engine. A complete dependency and asset licence inventory has not yet been produced for the pinned Cargo.lock and Android dependencies.

**Assessment:** The upstream project-level dual licence is compatible in principle with an open-source FORMA integration, subject to preserving the applicable licence texts and notices. This is not a completed third-party licence audit. Before adoption, generate and review an SBOM and a complete licence report for all direct/transitive Rust and Android dependencies, confirm each asset's redistribution terms, and exclude all ArtCraft proprietary brand assets.

## Decision matrix

| Area | Current evidence | POC gate |
| --- | --- | --- |
| License | MIT OR Apache-2.0; third-party notices separate | Verify exact commit, all dependency licenses, assets, notices and redistribution terms |
| Android build | Kotlin/Compose shell; Rust compiled with cargo-ndk; API 37 / NDK 29 / JDK 17+ documented | Reproducible clean build in CI and on supported host; measure build time and APK/AAB size |
| Minimum Android | GridCraft Android configuration reviewed at minSdk 29; FORMA is minSdk 26 | Decide compatibility without unapproved minSdk increase |
| Engine boundary | Core/model/calc/xlsx/engine layers separated from desktop egui UI | Bind only required Rust crates; no egui/desktop UI dependency in FORMA |
| Kotlin integration | Android app generates Kotlin bindings and uses JNA/UniFFI integration | Verify stable typed API, lifecycle safety, threading, error mapping and ABI packaging |
| Formulas | Large function inventory and dynamic-array engine advertised | Golden tests against Excel-compatible expected results; error coercion, locale, dates, references, recalculation and circular cases |
| XLSX | Broad read/write feature set advertised | Round-trip corpus from real Excel Mobile workbooks; verify unsupported parts are preserved or rejected explicitly |
| PivotTables | Upstream engine has create/edit command implementation; Android README does not establish full workflow parity | Create, configure, filter, group, refresh, save, reopen and verify in the Android app |
| Charts | Many chart types advertised | Create/edit/resize/format and XLSX round-trip on Android |
| Performance | Engine claims virtualized grid and copy-on-write model | Measure A33 and A07 load, scroll, edit, recalc, import/export, peak memory and ANR behaviour |
| Security | Public architecture and source available | Threat model and adversarial file corpus before opening untrusted documents |

## Proposed integration architecture

FORMA remains the owner of:
- Workbook Home, Discover navigation and editor navigation.
- Android lifecycle, accessibility, touch interaction and adaptive layout.
- Storage Access Framework permissions and import/export orchestration.
- Encrypted recovery, save state, safe-save and user-facing error handling.
- A stable FORMA workbook domain boundary and feature capability reporting.

A `SpreadsheetEngine` adapter should isolate GridCraft behind a narrow interface. It must not leak GridCraft-specific Rust types into the rest of the app. The adapter should expose explicit capabilities (formula evaluation, XLSX read/write, charts, PivotTables, validation, filters, etc.) so unsupported functions are disabled or explained rather than presented as working.

Keep the current Kotlin implementation available as a fallback until the POC proves parity for the supported FORMA workflow. Avoid a wholesale fork of the GridCraft Android UI; its Compose UI is a reference implementation, not a requirement to replace FORMA's product design.

## Security and data-integrity requirements

Before any production integration:
1. Treat every imported workbook and every embedded package part as hostile input.
2. Bound compressed and decompressed ZIP sizes, entry counts, per-part sizes, compression ratios, XML depth, attributes, text lengths, relationships, cell counts and formula complexity.
3. Reject or safely preserve external relationships, macros, embedded OLE/ActiveX, external data connections, DDE and unsupported active content. Never execute macros or external formulas.
4. Disable DTDs and external entities; canonicalize package paths and reject traversal, duplicate entries and ambiguous relationships.
5. Bound formula parsing, recursion, dependency graph size, dynamic-array spill size, recalculation time and memory.
6. Never log workbook contents, filenames, formulas, cell values or personal data. Use non-PII diagnostic event identifiers only.
7. Preserve the original source until a complete safe save/export has been written and verified. Use atomic replacement where the provider supports it.
8. Keep local recovery data encrypted with Android Keystore-backed keys; do not persist workbook plaintext in ordinary preferences or cache directories.
9. Run fuzzing and malformed-file tests against the Rust FFI boundary and all parser entry points. Convert panics and native errors into safe typed failures; do not let malformed input crash the app.
10. Pin upstream revisions and dependencies. Establish a patch/update owner and a process for tracking upstream security fixes.

## POC plan and acceptance criteria

### POC-1: Source, license and dependency audit
- Pin a specific GridCraft Android commit and matching Rust engine commit.
- Review AGENTS.md, licenses, NOTICE, ATTRIBUTION.md, Cargo.lock, Gradle version catalog, native dependencies and build scripts.
- Identify unsafe Rust, FFI ownership, panic paths, file parser limits, filesystem/network access and build-time downloads.
- Produce an SBOM/dependency inventory and record unresolved license/security issues.

**Pass:** reproducible source provenance, acceptable redistribution terms, no unreviewed asset copying, no unbounded parser or FFI risk left unmitigated.

### POC-2: Isolated Android build
- Build the upstream Android app unchanged in a dedicated CI job or isolated worktree.
- Build for the ABIs needed by FORMA devices.
- Record JDK, SDK, NDK, Rust and cargo-ndk versions, build time, APK/AAB size and native library sizes.
- Determine whether engine crates can be built without the upstream app UI.

**Pass:** reproducible build, no modifications to FORMA production dependencies, clear minSdk/compileSdk decision, native artifacts load on supported devices.

### POC-3: Engine adapter spike
- Add only the engine crates required for workbook model, formulas and XLSX.
- Generate/maintain typed Kotlin bindings.
- Exercise open, read, write, recalculate, undo/redo, save and close/reopen from Kotlin.
- Verify thread confinement, cancellation, memory ownership, error conversion and native crash containment.

**Pass:** stable typed API with deterministic cleanup and no native crashes across repeated open/edit/save cycles.

### POC-4: Compatibility corpus
Build a controlled corpus of XLSX files generated by Excel Mobile and Excel desktop, covering:
- Values, formulas, formula errors, dates, currencies and locale-sensitive formats.
- Multiple sheets, hidden sheets, names, structured references and cross-sheet formulas.
- Styles, themes, borders, conditional formatting and data validation.
- Tables, filters, slicers, charts, images, comments and hyperlinks.
- PivotTables with cache definitions, filters, grouping, calculated fields and refresh.
- Large sparse sheets and edge-case cell/range references.
- Unsupported active content and malformed/hostile packages.

For each case compare values, formulas, styles, objects, workbook metadata and package-part preservation before and after round-trip. Any dropped or changed content must be surfaced to the user before saving.

**Pass:** all declared-supported cases pass; unsupported content is preserved exactly where safe or rejected with a clear reason. No silent loss.

### POC-5: Device performance and resilience
- Test on Galaxy A33 and Galaxy A07.
- Measure cold/warm open, scrolling, editing, formula recalc, chart rendering, import/export, memory, ANRs and crash-free repeated operations.
- Test low storage, interrupted save, process death, revoked SAF permission and corrupted files.

**Pass:** agreed measurable performance budgets, no data loss, no ANRs/crashes in the test matrix, and safe recovery after interrupted operations.

### POC-6: Product integration decision
Compare POC results against the existing FORMA editor and user requirements. Record a final ADR with go/no-go, scope, migration plan, fallback plan and remaining gaps. Do not remove the current engine until the sole founder approves the trade-off.

## Current status and known gaps

- No GridCraft source has been added to FORMA.
- No native Rust dependency has been added to the production app.
- The isolated upstream Android application build completed successfully in POC run #10 against the pinned upstream revision. The run uploaded a 16,169,972-byte APK artifact for manual evaluation; this is CI build evidence only, not physical-device validation or a production integration pass.
- PR #56 remains open/draft and contains only the isolated POC workflow. Its associated FORMA Android CI run #803 passed. The POC does not modify the production app.
- PR #55's evaluation documentation and ADR are consolidated into this current-main documentation PR #71. The decision remains **evaluation only; production adoption is not approved**.
- PR #60's strict dependency-verification workflow is merged and active on main; exact-head run #1012 passed. The current workflow's OSV job scans `app/gradle.lockfile`; the optional GitHub Dependency Review job remains skipped until the repository dependency-graph prerequisite is enabled.
- PR #69 Sheets baseline is merged. Its exact-head run #1148 passed, including Android instrumentation tests; post-merge main run #1149 also passed. The current Sheets baseline includes a bounded Kotlin/Compose editor, formula evaluator, XLSX import/export, encrypted recovery and explicit rejection of unsupported content. Advanced Excel Mobile parity remains unverified.
- PR #70 read-only SAF folder browsing is merged. Its exact-head run #1154 passed, including Android instrumentation tests and OSV scanning.
- PR #72 strict recent-document URI validation and display-name sanitization is merged as `698ef0b9e808715442c87196963cad96e55ae178`. Exact-head run #1190 passed build, unit tests, lint, emulator instrumentation, launch and OSV scanning.
- Current main is `698ef0b9e808715442c87196963cad96e55ae178`; post-PR72 main CI run #1196 was queued at the time of this documentation revision. See the repository's current verification log for its final result.
- Freeze-row and freeze-column settings preserve XLSX pane metadata and round-trip for row-only, column-only and combined orientations, with malformed-dimension rejection. Visual pinning of frozen rows/columns in the scrolling viewport is still not implemented. Row-height and column-width drag resizing are persisted in the workbook model and XLSX codec, but full Excel dimension compatibility and physical-device behavior remain unverified.
- PR #57 is closed as superseded; its applicable toolbar, formula and search refinements are represented in the merged Sheets work. Do not duplicate that work.
- The transitive Rust/Gradle dependency SBOM and complete licence inventory remain outstanding. Do not add GridCraft's native dependencies or upstream Android UI to production without passing all POC gates and recording a founder-approved go/no-go decision.

## References

- GridCraft Android: https://github.com/bearcraft-studios/gridcraft-android
- GridCraft Rust engine: https://github.com/storytold/gridcraft
- GridCraft Android README and build instructions: https://github.com/artcraft-android/gridcraft-android
- GridCraft engine architecture: https://github.com/storytold/gridcraft/blob/main/docs/architecture.md
- GridCraft target-app parity assessment: https://github.com/storytold/gridcraft/blob/main/docs/target-app-parity.md
- FORMA Sheets implementation: https://github.com/sudo-love-me/FORMA/pull/69


## Updated POC artifact and branch evidence — 27 December 2026

- Isolated upstream Android build POC run #10 (workflow run ID `52062809823`) completed successfully on FORMA commit `bc2f7d18f35964398c65f42cbe10aa5044191cba`, using pinned upstream GridCraft Android revision `72d5bfc0729d0966e9bd966c2eabaa0312eea3ff`.
- GitHub recorded artifact `gridcraft-android-poc-848a6ced17efdfab1ddf2ce25c79b5a50d1a2b31`, 16,169,972 bytes, SHA-256 digest `e65a2bc23e86428abeb3b341c2c7cdac1b4ac6f16f71e97072299d5c7d09f489`, expiring 3 January 2027. This is a build artifact and digest record; the APK has not yet been installed or manually inspected on physical devices.
- PR #56 remains isolated, open/draft and contains only the POC workflow; no GridCraft Rust engine or Android application source is added to FORMA's production code. The associated FORMA Android CI run #803 also passed.
- The POC is not a production integration pass. The app wrapper findings above remain blockers: unbounded plaintext cache staging, non-atomic `wt` destination writes and unbounded image reads must be redesigned behind a FORMA-owned adapter before adoption. The upstream app's advertised PivotTable and Excel compatibility remains unverified by Android workflow tests.
- The transitive Rust/Gradle dependency SBOM and complete licence inventory remain outstanding. The project-level MIT OR Apache-2.0 declaration and Lucide ISC/font OFL notices do not by themselves establish that every transitive dependency and bundled asset is cleared for redistribution.
