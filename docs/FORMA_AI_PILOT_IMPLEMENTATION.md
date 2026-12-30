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

## Verification

- JVM regression tests cover UTF-8, exact and exceeded character/byte boundaries, malformed encoding, blank content, control characters and the local provider allowlist.
- Android build, lint, instrumentation and dependency scans must be verified against the exact final PR head.
- Physical-device checks remain necessary for the Android document picker/provider authority behavior, navigation, accessibility, font scaling, light/dark appearance and low-memory lifecycle behavior.

## Not implemented / not approved

- No inference adapter, model/runtime, model download or model distribution.
- No generated explanations or report outlines; both task buttons remain disabled.
- No result editing/copying because no result exists.
- No conversation history, prompt persistence, background processing, workspace scan or recent-file enumeration.
- No production model/device compatibility claim.
