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


## Controlled browser search handoff — Batch C1

**Status:** Implemented; Android CI #1830 passed on application head `42b0b639b8fe21842d5027485ef60234e8c88766`. A documentation-only follow-up requires its own exact-head run.

- Unified Home now provides a bounded 256-character research query field and an explicit **Search online** action.
- Before leaving FORMA, an in-app disclosure explains that the query is handed to an external Android search app/provider, that the provider may retain it and receive network metadata, and that internet data charges may apply.
- The user must explicitly confirm. Cancel leaves FORMA in place.
- On confirmation, FORMA uses Android `ACTION_WEB_SEARCH` through the system chooser. It does not hard-code a search provider or fetch search results itself.
- Query validation rejects blank, oversized, control-character and malformed-surrogate input.
- Only the entered query is sent to the search intent. No selected Study Studio notes, work document, clipboard content or app context is attached.
- No `INTERNET` permission, HTTP client, WebView, paid API, API key, backend, telemetry or dependency was added.
- Source import and session-inbox handling are outside this PR's scope and are tracked independently in the Research Online workstream. This PR does not register an Android Sharesheet receiver.
- This is a browser/search-app handoff, not an in-app search results feature. Device support depends on installed apps that handle Android `ACTION_WEB_SEARCH`; if none is available, FORMA reports that and suggests manual browser search.


## Historical device report — not current acceptance

The founder previously reported Galaxy A07 success for a browser-share import and external-search handoff on a PR #95 debug build from 30 December 2026. The browser-share import implementation is not part of this independent PR #98 and is tracked separately in PR #94. The earlier search handoff report is useful historical context but was not run against this rebased exact-head build. It is therefore **not counted as current acceptance evidence**. Galaxy A33 acceptance has not been reported.

## Current acceptance boundary

- Physical-device acceptance for the current AI Home branch remains outstanding on Galaxy A07 and Galaxy A33.
- Run ATP-026 for external search disclosure/cancel/confirmation and ATP-031 for Study/Work context, theme, font scaling, accessibility and lifecycle behavior.
- Do not reuse old PR #95 artifacts to claim acceptance for PR #98.
- Generation remains disabled; no production model/runtime or networked AI behavior is present.

## Mainline integration with Research Online

The AI Home pilot is integrated with the Research Online destination contract introduced by PR #94:

- `resolveFormaPrimaryDestination(isResearchOnlineOpen, isFormaAiOpen)` receives both live destination states.
- Research Online takes foreground precedence when both states are active.
- Back closes Research Online first; the preserved AI Home state is then shown. A subsequent Back closes AI Home.
- Home exposes both destinations without conflating their data flows.
- Research Online sources are not attached to AI Home context. AI Home Study/Work context is not attached to external search queries.
- No inference runtime, model, direct network client, cloud fallback or INTERNET permission is introduced by this integration.
