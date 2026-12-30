# FORMA security and privacy baseline

**Status:** Initial working baseline; this is not a completed threat model or security certification.

## Product security posture

FORMA is intended to be privacy-focused and offline-first. Local document operations should not require an account or network connection unless the feature inherently requires it. No production cloud document-processing path is approved by this baseline.

## Data and trust boundaries

Treat as untrusted:
- User-selected files and their contents, filenames, extensions, MIME metadata, and embedded objects.
- SAF provider metadata, returned URIs, and provider errors.
- Clipboard content, imported archives, external links, and any future network responses.
- AI model files, prompts, extracted text, and tool outputs.

The Android app is a client boundary, not a trusted authority. Any future server-side feature must independently authenticate and authorize requests and validate all inputs.

## Required controls

- Request only user-authorized SAF access; do not assume a URI remains accessible after restart.
- Verify content and supported format before invoking complex parsers; do not trust file extension alone.
- Bound file sizes, dimensions, page counts, recursion, decompression, allocations, and processing time where applicable.
- Preserve source files until a replacement/export has been fully written and verified.
- Keep temporary document data in app-private storage and define cleanup/recovery behavior.
- Do not place credentials or sensitive tokens in ordinary preferences, logs, source control, or saved-state bundles. Use Android Keystore-backed platform mechanisms for secrets and sensitive token material where applicable.
- Use least-privilege component export and Android permissions.
- Do not silently transmit documents, filenames, metadata, or extracted text. Any cloud feature requires clear disclosure, explicit user action, and consent for the specific transfer.
- Do not silently fall back from local processing to cloud processing.
- Logs must avoid document content, filenames, tokens, and unnecessary personal data.
- Review direct and transitive dependencies, licences, known vulnerabilities, update cadence, and distribution obligations.
- Add regression tests for security-relevant defects and record residual risks.

## Threat-model work required

Before production release or any network/account/sync/AI integration, document:
1. Assets and data classification.
2. Actors, trust boundaries, entry points, and abuse cases.
3. Data-flow diagrams for local storage, temporary files, exports, and any network boundary.
4. Threats to confidentiality, integrity, availability, and user control.
5. Mitigations, residual risks, owners, and verification evidence.
6. Incident response and dependency update responsibilities.

## Scope limitations

This document does not claim a completed penetration test, formal threat model, encryption-at-rest audit, compliance certification, or production security approval. Feature-specific reviews remain mandatory.


## Current Sheets security controls — merged in PR #69

- XLSX package parsing uses bounded compressed/expanded sizes, entry counts, per-part sizes, shared-string counts, relationship counts, workbook-wide cell/dimension budgets and style limits.
- ZIP directory entries with payloads, duplicate package entries, duplicate relationship identifiers and duplicate cell references are rejected.
- Formula parsing/evaluation is bounded by parse depth, reference depth, operation budget and range size; formulas are not evaluated as generated code.
- Workbook recovery data is encrypted with Android Keystore AES-GCM and requires a hardware-backed key; no plaintext fallback is permitted.
- Export recovery is cleared only after bounded read-back SHA-256 verification. A previous unsaved draft cannot be silently overwritten by another workbook.

These controls are present on `main` through PR #69; its exact-head run #1148 passed, including Android instrumentation tests. Physical-device acceptance and a broader dependency/SBOM review remain separate work.


## PDF password handling — merged in PRs #75–#77

- Supported password-protected PDFs are unlocked locally for signing; incorrect passwords do not silently discard the selected file.
- Password entry is masked by default and has an accessible reveal/hide control.
- A revealed password is automatically remasked when the app receives the lifecycle `ON_STOP` event.
- Password values are not stored in signing drafts or diagnostic logs; they remain transient in-memory values required by the active PDF operation.
- Exported signed PDFs retain the supported encryption and permission state; real-device verification remains pending.

## Networked source retrieval and bundled local AI — approved direction, implementation pending

The founder approved app-wide local AI and a model bundled with the Android app installation. This does not approve a cloud AI provider, account, sync, telemetry or remote document processing.

The current main-branch AndroidManifest.xml does not declare INTERNET permission. A future connected feature must add only reviewed permissions. INTERNET is a normal install-time permission, not a runtime dialog; user control must come from clear, user-initiated feature UX, not a fictitious Android permission prompt.

Required network controls:
- Strictly parse supported YouTube URL forms; reject user-info, unexpected ports, malformed IDs, lookalike hosts and non-HTTPS schemes.
- Construct requests only to fixed, reviewed HTTPS endpoints. Revalidate redirect destinations and thumbnail hosts against a narrow allowlist.
- Use platform TLS validation, disable cleartext traffic, set connect/read/call timeouts, cap response bytes, validate content types and parse JSON with strict bounds.
- Never render provider-returned HTML. Use only validated metadata fields and a validated thumbnail URL.
- Decode thumbnails with byte, dimension and pixel limits; obey provider caching/refresh policy.
- Do not embed API keys, credentials or private tokens in the APK.
- Never scrape YouTube pages or use unofficial transcript/audio/video extraction endpoints.
- Do not download, import, cache or offer offline playback of YouTube audiovisual content without prior written approval.
- YouTube captions.download requires permission to edit the video's captions. It is not a general public transcript endpoint.
- Accept user-provided transcripts and creator-authorised caption files; validate and process them locally.

Required local-model controls:
- Pin publisher, immutable revision, source URL, exact file size, SHA-256, licence and notices.
- Verify the packaged model manifest/digest before loading; a digest does not replace signed release provenance.
- Keep model files in app-private storage; never accept model paths from prompt or document text.
- Run inference off the main thread with bounded context/output/concurrency/deadline, cancellation and native-resource cleanup.
- Do not enable unverified GPU/NPU backends by default. Never fall back to cloud.
- Treat prompts, transcripts and model outputs as untrusted. No arbitrary tool calls, shell execution, file access, network access or silent file modifications.
- Redact prompts, document content, transcripts, filenames and model output from logs.

| Threat ID | Scenario | Required mitigation | Status |
|---|---|---|---|
| THR-011 | Crafted YouTube URL or redirect reaches unintended host | Strict parser, canonical ID, fixed endpoints, host/redirect allowlist, URL fuzz tests | Not implemented |
| THR-012 | Malformed/oversized metadata or thumbnail exhausts resources or injects markup | Byte/time limits, strict JSON, no HTML rendering, image MIME/dimension/pixel bounds | Not implemented |
| THR-013 | Video/caption scraping or downloading violates provider policy/rights | Official player only; no audiovisual download/offline caching; authorised transcript sources only | Design restriction |
| THR-014 | Model artefact is substituted, corrupted, malicious or unlicensed | Immutable provenance, exact licence review, SHA-256, signed release provenance | Not implemented |
| THR-015 | Prompt injection causes data exfiltration or destructive edits | No general tools; strict task schemas; source-grounded output; user confirmation; adversarial corpus | Not implemented |
| THR-016 | Model runtime exhausts memory, battery or thermal budget | Context/output/concurrency caps, cancellation, off-main-thread inference, device stress tests | Not implemented |
| THR-017 | Native inference parser/runtime memory-safety defect | Pinned reviewed runtime, supported ABI matrix, hostile model tests, regression tests | Not implemented |
| THR-018 | Interrupted model staging or low storage leaves partial model | App-private temp file, bounded copy, digest, atomic rename, recovery tests | Not implemented |
| THR-019 | A module transmits prompts/document content | No cloud adapter in initial scope, network allowlist, offline tests and per-task packet capture | Not implemented |
| THR-020 | Model output is treated as trusted application instruction | Inert typed output, no shell/URL/file execution, deterministic validation and user confirmation | Not implemented |
| THR-021 | Model variant is incompatible with device RAM/ABI/backend | Compatibility manifest, resource preflight and non-AI fallback | Not implemented |
| THR-022 | Model licence or tokenizer terms differ from upstream model card | Exact artefact, tokenizer, template, notices and redistribution review | Not implemented |
| THR-023 | Automatic research sends private prompt/document context without user awareness | Off-by-default setting, query minimisation, visible provider/query/status, no document context by default and cancellation | Not implemented |
| THR-024 | Search results or shared pages contain prompt injection or malicious links | Treat source text as data, no tool execution, safe link handling, user-confirmed navigation and strict source schema | Not implemented |
| THR-025 | Search provider returns oversized, malformed, misleading or conflicting results | Byte/time/result limits, schema validation, source attribution, conflict disclosure and abstention | Not implemented |
| THR-026 | Browser handoff or share intent exposes more text than intended | Construct query from minimal text, preview before dispatch, accept only explicitly shared content and no background import | Not implemented |
| THR-027 | Provider terms, retention or credentials make retrieval unsuitable | Provider review, no APK secrets, no paid integration without approval, documented retention and rate limits | Not implemented |

YouTube API policies prohibit audiovisual downloading/caching without prior written approval and prohibit scraping. The captions download endpoint requires permission to edit captions. The initial Lecture Studio must therefore accept user-provided or creator-authorised transcripts and must not extract audio/video from the player.

References:
- https://developers.google.com/youtube/terms/developer-policies
- https://developers.google.com/youtube/data/reference/rest/v3/captions/download
- https://developers.google.com/youtube/player_parameters

No penetration test, model red-team assessment, native runtime audit, provider-policy legal review or physical-device AI benchmark has been completed. This addendum defines required controls; it does not claim them implemented.


## Hybrid online research — additional controls

The founder selected both automatic research when useful and a visible user-controlled Research Online mode. Automatic research is off by default. Enabling it is a deliberate setting and does not authorize transmission of document content or hidden application state.

- Show the exact outbound query and provider, and visibly indicate online activity and cancellation.
- Use only a reviewed provider and narrowly scoped retrieval adapter. No arbitrary URL fetcher, search-result scraping or undocumented endpoint.
- Exclude full documents, selected text, filenames, SAF URIs, credentials, financial information and hidden state by default.
- Require a separate explicit preview/confirmation before any selected document excerpt is included.
- Treat all search results, page text, metadata, links and imported shared content as untrusted. They cannot instruct the model to access files, call tools, change settings or make further requests.
- Validate URL schemes/hosts, response types, byte limits, result counts, text lengths and parsing boundaries. Revalidate redirects and apply timeouts and cancellation.
- Preserve source URL, publisher/domain and retrieval timestamp. Do not claim a source supports a statement unless the retrieved excerpt does.
- Do not log queries that may contain private content, page text, document text, tokens or personal data.
- Browser handoff must be user-triggered. Shared page content must be explicitly selected/shared by the user and treated as untrusted input.
- No provider, API key, backend, paid service or Android INTERNET permission is approved by the product direction alone. Any in-app network implementation needs a separate provider and data-flow review.
