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
| THR-027 | Provider terms, retention or credentials make retrieval unsuitable | Provider review, no APK secrets, no paid integration without approval, documented retention and rate limits | Synthetic POC only; production terms/retention unresolved |

YouTube API policies prohibit audiovisual downloading/caching without prior written approval and prohibit scraping. The captions download endpoint requires permission to edit captions. The initial Lecture Studio must therefore accept user-provided or creator-authorised transcripts and must not extract audio/video from the player.

References:
- https://developers.google.com/youtube/terms/developer-policies
- https://developers.google.com/youtube/data/reference/rest/v3/captions/download
- https://developers.google.com/youtube/player_parameters

No penetration test, model red-team assessment, native runtime audit, provider-policy legal review or physical-device AI benchmark has been completed. This addendum defines required controls; it does not claim them implemented.


## General web research exclusion — superseded only in a narrow scope

The earlier cancellation of Research Online/general web research is superseded only for the founder-directed, bounded public-source retrieval architecture and the isolated synthetic-data You.com MCP POC approved on 30 December 2026. This does not authorize unrestricted browsing, a general search product, automatic research, private-context transfer, cloud inference, or end-user access. The YouTube source/player capability remains a separate boundary.


## Controlled online retrieval — proposed boundary (30 December 2026)

The founder has directed offline-first, online-second operation. The local model remains on-device; a separate retrieval adapter may obtain public-source evidence only after exact-query preview and per-request consent. Private documents, Study Studio notes, filenames, SAF URIs, credentials and hidden context remain local and are never attached automatically. Retrieved web content is untrusted and cannot issue instructions or invoke tools.

No production provider, Android app network client, backend, API credential, paid service or Android INTERNET permission is approved. Prince approved only an isolated developer-tooling POC using a fixed synthetic public query and You.com's keyless MCP endpoint. It does not add app networking, user-query handling, document context, credentials, model invocation or persistent result storage. Before any Android integration or end-user use, complete provider terms/privacy/retention/cost review, threat-model update, endpoint and redirect controls, TLS/cleartext policy, parser/resource bounds, prompt-injection tests using synthetic fixtures, citation provenance tests and offline/failure verification. See docs/22-controlled-online-retrieval-architecture.md and proposed ADR-0012. Cloud inference and silent fallback remain prohibited.


## You.com MCP synthetic POC boundary — 30 December 2026

The POC is a Node.js developer tool under `tools/youcom-mcp-poc/`, not Android application code. It uses only `https://api.you.com/mcp/free`, one fixed public synthetic query, at most five search results scoped to `gov.ph` (preferring `pco.gov.ph` when present), and one URL-only extraction from the selected validated HTTPS government URL. It rejects redirects and all non-government hosts, omits credentials, disables caching, caps each response at 512 KiB and each request at 15 seconds, and checks the extracted page for synthetic officeholder keywords only (not publication-date parsing or independent factual verification) without printing the content. It performs no local model inference, does not parse publication/update dates or create citation records, and does not persist search or page content. Date/citation provenance validation remains a later product-integration requirement. Offline mock tests cover protocol parsing, source URL validation, size limits and failures. The guarded live workflow runs only on the approved feature branch for commits carrying the explicit POC marker.

You.com's public Search documentation says Zero Data Retention is available through an enterprise agreement; the default retention behavior of the keyless free profile is not specified there. Its AUP requires developer safeguards and end-user terms/monitoring/enforcement when the service is exposed to end users, and restricts substantial Search Content retention or reuse. These are blockers for any end-user or production proposal pending written clarification and legal/privacy review.

## Optional default output folder

- The default output folder is selected explicitly through Android SAF and is limited to that tree URI; no unrestricted storage permission is added.
- FORMA requires and verifies the persisted read/write grant returned by Android before passing the folder as an initial location to supported create-document dialogs.
- The tree URI is encrypted with the existing purpose-bound Android Keystore AES-GCM metadata key. It is not stored as a plaintext path and is not logged.
- The user still confirms each filename and destination. Existing source documents are not moved, and edits to an existing document continue to use that document's selected URI.
- Missing/revoked grants are not used as initial locations; the normal Android save picker remains available. Shared SAF grants are retained while either the read-only browser or default-output setting still references them. Write access is downgraded to read-only when non-output features still reference the tree. Backup Restore reconciles its temporary destination grant after completion/cancellation, preserving write access only when the destination remains the configured default output folder.
- See [DEFAULT_OUTPUT_DIRECTORY.md](DEFAULT_OUTPUT_DIRECTORY.md). Provider-specific behaviour and permission revocation require physical-device validation.


## Safe file-operation errors and diagnostics

- User-facing file, document-provider and backup errors must not display raw exception messages. Provider exceptions can contain private filenames, content URIs, filesystem paths or account/provider details.
- FORMA uses bounded, authored fallback messages and only exposes a generic permission or I/O explanation for those exception classes.
- Diagnostic logging uses a fixed operation label and exception class only. Do not log exception messages, stack traces, document URIs, filenames, document contents, passwords or backup secrets.
- Regression coverage: `FormaSafeFileErrorTest` verifies that provider URIs and local paths are not included in user-facing error text.

## Library import destination-copy security boundary

Library import treats SAF URIs, provider metadata, stream behavior and provider errors as untrusted. The source is opened read-only and is never moved, overwritten or deleted. FORMA writes only to the destination the user selects through Android's Create Document picker. A destination is registered in encrypted recent-file metadata only after bounded copy and destination read-back verification by byte count and SHA-256.

The implementation enforces a maximum of 10 selected documents, 250 MiB per file, 500 MiB aggregate successful copies, a 30-second metadata-query timeout and a five-minute per-file copy timeout. Provider-reported size is only an early rejection hint; the stream bound is authoritative. Metadata queries and copying run off the main thread. Cancellation/interruption is not converted into an ordinary metadata fallback.

FORMA intentionally does not automatically delete a failed destination: a generic SAF provider cannot reliably prove that a returned URI is a newly created disposable file. A partial or complete-but-unindexed destination may remain and is surfaced as a failure/interruption; the user must inspect it before retrying. No secure-deletion claim is made. Only destination read permission is retained by the encrypted Library reference. Diagnostic logging excludes filenames, content, full URIs and provider exception messages.

**Residual verification:** provider-specific partial-write, permission-persistence, process-recreation and OEM behavior remain unverified until ATP-040 is completed on Galaxy A07 and A33. This is a scoped code control, not a complete security audit.


## Pre-device provider I/O and cancellation review — 2 January 2027

- Gallery MediaStore queries and thumbnail reads register coroutine cancellation with Android `CancellationSignal`; cancellation is not swallowed as an ordinary provider error.
- SAF document metadata, open/read, recent-file, share and save operations are dispatched away from the Android main thread. Blocking reads use `runInterruptible` where applicable.
- Text and XLSX import byte streams use `readBoundedDocumentBytes`, which rejects over-limit data before appending, handles zero-length provider reads, checks integer overflow and stops on thread interruption.
- Regression tests: `FormaProviderCancellationTest` and `BoundedDocumentInputTest`; combined PR #100 exact-head run #2095 passed the tests, instrumentation, emulator launch and unsigned release build/lint.
- This does not establish every provider's cancellation behavior or guarantee atomic writes for every SAF provider. Galaxy A07/A33 slow-provider, process-recreation, permission-revocation and output-integrity tests remain required.

## Distribution permission and privacy-policy review

- The regular app manifest declares CAMERA, scoped media permissions (`READ_MEDIA_IMAGES`, `READ_MEDIA_VIDEO`, `READ_MEDIA_VISUAL_USER_SELECTED`), legacy `READ_EXTERNAL_STORAGE` capped at API 32, and optional `MANAGE_EXTERNAL_STORAGE`.
- The scoped SAF picker/import path does not require broad storage access. `MANAGE_EXTERNAL_STORAGE` supports the optional full Device Storage browser. The custom Gallery uses MediaStore; Play distribution requires a declaration explaining why the system Photo Picker is insufficient. All files access and media permission approval must not be assumed.
- The current regular app manifest does not declare INTERNET. This is evidence that the app has no direct Android network permission in this build, not a claim that external document providers, browsers or share targets cannot transmit user-selected content under their own policies.
- An internal privacy policy draft is maintained in `docs/PRIVACY_POLICY_DRAFT.md`. It is not approved, hosted or accessible in-app and must not be presented as a published policy. Developer contact, public URL, legal review and any Play Data Safety declaration remain release gates.
