# FORMA AI pilot interface — implementation record

**Status:** Implemented pilot UI shell; no production inference integration.
**Scope:** Founder-approved Unified Home, Study and Work pilot entry flows.
**Base:** `9961cf91cc9985afbb8c887c367714696ccc7340`

## Implemented

- Added a FORMA AI entry point to the existing FORMA Home screen and search actions.
- Added one Unified Home AI screen. Study appears first and Work second; they are sections of the same screen, not separate destinations.
- Applied the five requested AI palette values: slate blue `#315C75`, sage green `#557D78`, rust `#B5380C`, light background `#F5F7F8`, and dark background `#10171D`. Existing app-wide theme and logo assets remain unchanged.
- Study context is selected from saved Study Studio sets. The screen previews the exact selected notes and does not provide a context-free prompt.
- Work context is selected through Android's document picker for `text/plain`; only the known on-device external-storage, Downloads and Media Documents providers are accepted. Connected/cloud providers are rejected. Input is strict UTF-8 and bounded to 40 KiB and 10,000 UTF-16 code units.
- Selected content is held in Compose in-memory state only. It is not added to saved state, preferences, draft recovery, files, logs, clipboard, or network requests.
- Both task actions show a disabled, explicit not-configured state. No mock generation or fabricated output is provided.

## Security and lifecycle boundaries

- Study content is read through the existing encrypted `StudySetStore`; storage errors fail closed with a safe status.
- Work text is read off the main thread with a bounded reader and strict UTF-8 decoder. Unsupported provider authority, MIME type, malformed text, blank text, control characters and oversized content are rejected.
- No INTERNET permission, model, runtime, cloud service, telemetry, new dependency or model artifact is introduced.
- Existing documents are read-only in this flow. No insert, export, persistent AI draft or source modification is available.
- Android may not guarantee physical zeroization of transient strings; the implementation makes no secure-deletion claim.

## Automated verification evidence

- GitHub Actions workflow: Android CI run `#1526` (run ID `52669915559`).
- Verified head: `ac038229b4d40af79369dd49d072fe6719f21393`.
- Build, locked-dependency verification, JVM tests, Android lint, instrumentation tests, emulator install/launch smoke test, OSV dependency scan and dependency vulnerability review all completed successfully on that exact head.
- The optional Dependency Review prerequisite job was skipped; it is not recorded as a pass.
- CI debug APK artifact: `forma-debug-apk`, artifact ID `18207771046`, 17,999,142 bytes, produced by run #1526. Extracted APK size: 18,899,440 bytes. SHA-256: `9addfdf585706355cb5e2c732585310667e529922e65b3b651133fb05354e8d4`. Artifact is a CI debug build, not a production/release-signed APK.
- This evidence applies only to the exact verified head above. Any subsequent commit requires verification against its own head SHA.

## Physical-device verification still required

- Galaxy A07: open FORMA AI from Home; verify Back/Close navigation and that existing Home/Study Studio remain usable.
- Study: verify saved Study Studio sets load, selecting one previews only its notes, and secure-storage failure does not expose plaintext fallback.
- Work: test a local plain-text note from each supported provider; confirm unsupported/cloud provider, unsupported MIME type, malformed or oversized content is rejected safely.
- Verify light/dark appearance, font scaling, screen-reader labels/focus, rotation/backgrounding and low-memory behavior.
- No physical-device result is claimed by the emulator run.

## Not implemented / not approved

- No inference adapter, model/runtime, model download or model distribution.
- No generated explanations or report outlines; both task buttons remain disabled.
- No result editing/copying because no result exists.
- No conversation history, prompt persistence, background processing, workspace scan or recent-file enumeration.
- No production model/device compatibility claim.


## Controlled research source-import prototype — Batch B

**Status:** Implemented on this draft PR; exact-head CI and physical-device share compatibility remain pending.

- Added `FormaResearchImportActivity` as a dedicated, exported Android Sharesheet target restricted to `ACTION_SEND` and `text/plain`.
- The receive boundary accepts only the expected plain-text extra and rejects streams, data URIs and ClipData payloads. It revalidates action and MIME type at runtime.
- Added `FormaResearchImportPolicy` with a 16,000 UTF-16-code-unit cap, 40 KiB byte cap, bounded title/URL metadata, blank/control-character rejection, well-formed UTF-16 validation and strict HTTPS URL metadata parsing.
- A URL-only share is displayed as a link-only item. FORMA does not open or fetch it; the user is told to share selected page text or paste an excerpt.
- Imported text is previewed and requires explicit confirmation. It remains in Activity/Compose memory only and is discarded when the screen closes. No persistence, logging, network call, cloud transfer or inference call is performed.
- Added a Research section to Unified Home explaining the browser → Share → FORMA workflow and the current absence of local AI synthesis.
- No `INTERNET` permission, HTTP client, WebView, search SDK or new dependency was added.
- Added JVM policy tests for valid text, HTTPS metadata, URL-only shares, wrong action/MIME, stream/URI/ClipData rejection, blank/control content, size boundaries, Unicode and URL credential/port validation.

### Known compatibility limitation

The prototype deliberately rejects incoming ClipData and file/stream shares. Some browser/share implementations may attach ClipData even when sharing plain text. This is a fail-closed compatibility restriction that must be checked on Galaxy A07 and A33; do not broaden it without inspecting actual intent payloads and adding regression tests.

### Not implemented

- Direct browser search UI or search-provider selection inside FORMA.
- Automatic URL fetching, HTML parsing, web crawling, public SearXNG integration or hosted retrieval.
- Persistent research library/history.
- Local-model synthesis. The llama.cpp/Qwen3 prototype remains evaluation-only; FORMA AI generation remains honestly not configured.
- Production release or general availability.

### Verification

The exact PR head and CI results are recorded in the PR description and `docs/VERIFICATION_LOG.md` after the current workflow completes. Emulator/CI results do not replace physical-device share-target testing.


## Controlled browser search handoff — Batch C1

**Status:** Implemented on PR #95; exact-head CI pending.

- Unified Home now provides a bounded 256-character research query field and an explicit **Search online** action.
- Before leaving FORMA, an in-app disclosure explains that the query is handed to an external Android search app/provider, that the provider may retain it and receive network metadata, and that internet data charges may apply.
- The user must explicitly confirm. Cancel leaves FORMA in place.
- On confirmation, FORMA uses Android `ACTION_WEB_SEARCH` through the system chooser. It does not hard-code a search provider or fetch search results itself.
- Query validation rejects blank, oversized, control-character and malformed-surrogate input.
- Only the entered query is sent to the search intent. No selected Study Studio notes, work document, clipboard content or app context is attached.
- No `INTERNET` permission, HTTP client, WebView, paid API, API key, backend, telemetry or dependency was added.
- After reviewing a page, the user can share selected text back to the existing bounded import activity. URL-only shares remain unfetched.
- This is a browser/search-app handoff, not an in-app search results feature. Device support depends on installed apps that handle Android `ACTION_WEB_SEARCH`; if none is available, FORMA reports that and suggests manual browser search.


## Physical-device acceptance update — 30 December 2026

Founder-reported Galaxy A07 results for the exact CI #1564 debug APK (commit `fbfebc6517b54dc4af0be4f02fadb9f6d33e7bcc`; artifact `18217393630`; SHA-256 `33dfb0b3b1d6acf4d6d6540a2cf5f4e359eefd35efe5b9d764fd442f4a4734ff`): selected-paragraph Chrome Share → FORMA import passed; whole-page share rejection passed. The earlier founder-reported ATP-026 disclosure/cancel and confirmed external search handoff also passed. Android/Chrome versions were not supplied. This does not complete PR #95 device acceptance: Study and Work context selection, local-provider rejection, accessibility/font scaling, theme, rotation and lifecycle checks remain outstanding; Galaxy A33 remains Not Run.

## Cross-app source allocation hardening — 31 December 2026

- The research import policy now checks the incoming `CharSequence.length` before converting `EXTRA_TEXT` to a `String`, both for direct text shares and for duplicate text accompanying ClipData.
- Existing UTF-16, UTF-8 byte, control-character, and payload-origin validation remains in force after the bounded conversion.
- Regression tests use oversized `CharSequence` fixtures whose `toString()` throws, proving the over-limit paths reject before copying.
- No source is fetched, persisted, or passed to an inference runtime by this change.


## Canonical Android Sharesheet integration — founder-approved, 1 January 2027

- The standalone `FormaResearchImportActivity` and its duplicate `ACTION_SEND` / `text/plain` filter have been removed from this PR.
- The single canonical Sharesheet target is `MainActivity` from PR #94. It routes accepted source material into Research Online's existing preview, explicit confirmation and bounded session inbox.
- PR #94's receiver now applies the stricter import boundary previously implemented in this PR: maximum four text-only ClipData items, exact matching when both ClipData and `EXTRA_TEXT` are supplied, rejection of URI/stream/nested-intent payloads, 16,000 UTF-16 code units, 40 KiB UTF-8, malformed Unicode/control-character rejection, and bounded title metadata.
- URL metadata is accepted only for valid HTTPS URLs without embedded credentials or non-standard ports. URL-only shares remain metadata-only; FORMA does not fetch or open them.
- This PR depends on PR #94 for the canonical receiver and must be reviewed against the combined PR #94 + PR #95 tree before merge. No branch retargeting or merge has been performed. The source remains session-only in Research Online and is discarded when the workspace session ends.
- No production AI inference, network client, cloud processing, or persistent research history is introduced.


## Combined PR integration evidence — 1 January 2027

- PR #95 is now based on PR #94's `feature/research-source-contracts` branch. The integration commit `7c0f016eef1c9838036d23a21b7fb8200739844b` has both PR #95's prior head and PR #94's exact head `85a25de8b32ce80b80761800c26a4144feb3d9c0` as parents.
- The combined tree contains one `MainActivity` Sharesheet receiver, the Research Online preview/session inbox, and the FORMA AI Unified Home. The AI pilot's separate import Activity and policy remain removed.
- The combined PR #95 tree is a descendant of PR #94's head. GitHub reports the PR #95 merge base as clean after integration; the PR remains draft and unmerged.
- Android CI has not yet run on the combined integration commit. A documentation-inclusive follow-up commit is being used to trigger exact-head verification; no earlier run is counted as evidence for the combined tree.
- No change to `main` has been made.


## Final Sharesheet test and acceptance-plan reconciliation — 1 January 2027

- Integrated PR #94's latest regression-test commit `08e4ff999d7ebc3fdaf891983b9f5f0d38e7dc75` into the combined branch through merge commit `687e59bb483a336bd9e5e5562396664e5ac293cf`.
- Added explicit tests for empty ClipData, more than four items, null text items and invalid ClipData metadata.
- Updated ATP-025 to exercise the canonical MainActivity → Research Online preview → discard/add-to-inbox flow, including session-only discard after closing the workspace.
- Updated ATP-031 to cover the Research Online preview dialog's theme, font scaling, long title/URL and compact-layout behavior; it no longer describes the removed standalone import Activity.
- The exact combined head after this documentation reconciliation requires its own Android CI run. Previous runs are not evidence for this head.


- Follow-up compile-safety review made the invalid ClipData regression fixture's nested list type explicit as `List<List<CharSequence?>>`; this avoids relying on inferred common supertypes in the test.
- Latest PR #94 test commit `3c2c38185ba18a8a220a34326be4a6a16dc55eeb` is included as the second parent of combined integration commit `7a6dbfd3e3761d4b32a09f19f6fd83b9aee30eee`.
