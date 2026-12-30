# FORMA Local Intelligence and Internet Source Threat Model / Implementation Plan

**Status:** Design and threat register; implementation not started
**Date:** 29 December 2026
**Authority:** Founder-approved bundled-model delivery and app-wide AI scope
**Related:** ADR-0010; ADR-001; docs/17–20; FORMA Source 2 and Source 4

## 1. Scope and security objectives

This document defines the new trust boundaries introduced by bundled on-device language-model delivery, native inference runtime integration, app-wide AI task orchestration, user-initiated Internet retrieval of permitted source metadata and thumbnails, YouTube playback through the official embedded player, and user-provided or creator-authorised transcript import for local study generation.

It does not approve cloud inference, accounts, synchronization, arbitrary web crawling, video/audio downloading, unauthorised caption extraction, or production distribution.

Security objectives:
1. Confidentiality: prompts, transcripts, document text, embeddings and generated results remain on-device.
2. Integrity: only the exact reviewed model artefact is loaded; generated suggestions never silently replace user data.
3. Availability: model loading/inference and network retrieval have bounded resource consumption and safe cancellation.
4. User control: network access is explicit and narrow; AI can be disabled globally and per module.
5. Compliance: YouTube content is accessed only through permitted metadata/player pathways and authorised transcript inputs.

## 2. Assets and classification

| Asset | Classification | Protection |
|---|---|---|
| Local documents, transcripts and study materials | User content / confidential | App-private storage, existing encrypted stores where applicable, no network transfer |
| Prompts, extracted text, embeddings and model outputs | Derived user content / confidential | Same local-only handling; never log |
| Model weights, tokenizer and metadata | Third-party software artefact | Immutable provenance, licence inventory, digest verification, app-pack integrity |
| Video URL and video ID | User-selected source metadata | Send only to fixed provider endpoint following user action |
| Video title, channel and thumbnail | Third-party provider data | Validate, display with required attribution, obey caching/refresh policy |
| Network responses | Untrusted input | TLS, endpoint allowlist, size/time/content validation |
| Runtime native libraries | Executable code | Pinned source/revision, ABI review, dependency scan, least privilege |

## 3. Actors and trust boundaries

Actors include the user; a malicious source owner supplying crafted URLs, metadata, images, transcripts or document text; a network attacker; a model publisher/quantizer; a compromised upstream/build dependency; and the native inference process parsing model files.

Trust boundaries:
1. Android app ↔ YouTube metadata endpoint.
2. Android app ↔ validated thumbnail host.
3. Android app ↔ official embedded YouTube player.
4. Android app ↔ bundled AI pack / AssetManager.
5. AI-pack stream ↔ app-private staged model file.
6. Kotlin task orchestration ↔ native inference runtime.
7. Imported transcript/document ↔ prompt/context builder.
8. Model output ↔ deterministic validator and user-reviewed application.

## 4. Data-flow rules

### YouTube metadata and thumbnail flow

1. User pastes a URL and explicitly chooses Preview/Add source.
2. A strict parser accepts only known YouTube URL forms and extracts a canonical video ID. It rejects non-HTTPS schemes, user-info, non-default ports, invalid IDs, deceptive suffixes and lookalike hosts.
3. FORMA constructs a request to a fixed HTTPS oEmbed endpoint. The application does not fetch the arbitrary user URL.
4. Response size, time, status, content type and JSON schema are bounded and validated.
5. Only title, author, provider and thumbnail URL fields are considered. Provider-returned HTML is never rendered or executed.
6. The thumbnail URL must match an exact approved YouTube image host policy; redirects are revalidated. Image bytes, dimensions, pixel count and decode memory are bounded.
7. Video playback opens the official embedded player after a user action. FORMA does not intercept or extract the audiovisual stream.

Only the URL/video ID and normal protocol metadata leave the device in this flow. No study notes, prompts, transcripts or document text are sent.

### Transcript-to-study flow

1. The learner imports a transcript/caption file they own or are authorised to use.
2. The parser validates extension and actual content, allowed encoding, byte size, segment count, timestamps, duration, text length and malformed markup.
3. The transcript is stored locally under the relevant study set using the existing encrypted local persistence pattern where applicable.
4. The user invokes a task such as Summary, Flashcards, Quiz or Explain.
5. The task orchestrator selects only the requested transcript sections, applies bounded context and sends them to the local runtime.
6. Model output is parsed into a strict schema, validated for bounds and source references, then shown for review.
7. The learner explicitly saves/accepts generated material. No automatic upload or source overwrite occurs.

### Bundled model flow

1. The app bundle includes a dedicated install-time AI pack for the approved model variant.
2. On launch, the app checks pack availability but does not initialise inference.
3. When AI is first invoked, the model pack is opened as a stream and copied into an app-private temporary file if the chosen runtime requires a file path.
4. The copy enforces exact expected byte count and SHA-256 from a manifest pinned to the app release.
5. The app closes and syncs the temporary file, atomically promotes it to the versioned model path, then opens it read-only.
6. Any missing bytes, digest mismatch, storage failure, process interruption or version mismatch fails closed. The partial file is removed on recovery; core app workflows remain available.
7. Native inference is invoked off the main thread with bounded context, output, concurrency and deadline. Native resources are closed on cancellation and lifecycle termination.

A checksum detects corruption relative to the trusted manifest; it does not replace signed application provenance or a trusted release pipeline.

## 5. Threat register

| ID | Threat scenario | Impact | Required controls | Verification |
|---|---|---|---|---|
| THR-011 | Crafted YouTube URL causes host confusion or unintended request | SSRF-like unintended access, privacy leakage | Strict parser, canonical ID, fixed endpoint, no arbitrary fetch, redirect revalidation | URL fuzz/property tests |
| THR-012 | Malformed/oversized metadata or thumbnail exhausts resources or injects markup | Crash, ANR, content injection | Byte/time limits, strict JSON, no HTML rendering, host allowlist, image decode bounds | Malformed/oversized response tests |
| THR-013 | Video/caption scraping or downloading violates provider policy/rights | Legal and service-access risk | Official player only; no audiovisual download/offline caching; transcript input restricted to user/creator-authorised material | Policy review and negative tests |
| THR-014 | Model artefact is substituted, corrupted, malicious or unlicensed | Native code compromise, privacy/integrity failure, legal exposure | Exact revision, provenance, licence review, digest verification, signed release provenance | Digest mismatch, provenance and licence checks |
| THR-015 | Prompt injection in transcript/document manipulates model | Data exfiltration, unsafe suggestions or destructive output | No general tools/network/file access; explicit task schemas; output validation; user confirmation; adversarial fixtures | Prompt-injection corpus |
| THR-016 | Large context/concurrency causes memory, thermal or battery exhaustion | OOM, ANR, degraded device | Context/output/concurrency limits, off-main-thread work, cancellation, resource checks, thermal tests | Device stress benchmark |
| THR-017 | Native inference parser/runtime has memory-safety defect | Process compromise or crash | Pinned reviewed runtime, minimal native surface, supported ABI matrix, hostile model tests, regression tests | Static/dependency review, fuzz where feasible |
| THR-018 | Interrupted model staging or low storage leaves partial model | Corrupt load, data loss, app crash | App-private temp file, exact size/digest, atomic promotion, cleanup/recovery, free-space preflight | Process-death and low-storage tests |
| THR-019 | A module accidentally transmits prompts or document content | Privacy breach | No cloud adapter in initial scope, fixed network allowlist, offline tests, network capture per task | Offline and online packet capture |
| THR-020 | Model output is treated as trusted application instruction | Arbitrary file access or silent destructive edits | Output is inert data; no shell/URL/file execution; deterministic validation; user acceptance before edits | Adversarial structured-output tests |
| THR-021 | Model variant is incompatible with device RAM/ABI/backend | OOM or unsupported runtime | Device compatibility manifest; preflight memory and ABI checks; non-AI fallback | A33/A07 and tiered device tests |
| THR-022 | Model licence or tokenizer terms differ from upstream model card | Redistribution infringement | Review exact model, quantized file, tokenizer, template, notices and transitive licences | Licence inventory and owner approval |

## 6. Runtime and model evaluation plan

### Runtime candidates
- llama.cpp: remains the first isolated prototype choice under ADR-001; supports GGUF and Android native integration.
- LiteRT-LM: challenger with Kotlin API and Android AI-pack documentation; compare on the same tasks and devices.
- ONNX Runtime: evaluate separately for specialist OCR/embedding/vision models, not as an assumed general LLM substitute.

### Model shortlist — not approved for release

| Candidate | Published candidate size | Declared licence | Why evaluate |
|---|---:|---|---|
| Qwen3-0.6B Q4_K_M GGUF | About 0.484 GB | Qwen model card indicates Apache-2.0; verify quantizer artefact separately | Small-model baseline for lower-memory devices |
| Qwen3-1.7B Q4_K_M GGUF | About 1.28 GB | Qwen model card indicates Apache-2.0; verify quantizer artefact separately | Higher-quality candidate for mainstream devices; close to AI-pack cap |

No candidate is approved until exact file revision, SHA-256, tokenizer, chat template, licence, attribution, redistribution rights and model limitations are recorded. The 1.7B candidate's displayed file size is not the final compressed AI-pack size.

### Device matrix

At minimum, record exact SKU, RAM, SoC, Android build, ABI and free storage for the Samsung Galaxy A33 and A07. Add entry 4 GB, mainstream 6–8 GB and high 12 GB+ reference devices where available. Do not infer device RAM or SoC from product family name alone. Emulator results are supplementary only.

### Benchmark tasks

Use synthetic, rights-cleared fixtures for transcript summary, concise flashcards, quizzes with source references, grounded Q&A with abstention, concept explanation, fact-preserving rewrite, strict JSON, and spreadsheet formula explanation. Measure quality, groundedness, abstention, output validity, cold/warm load, time to first token, latency, throughput, peak RSS, context/KV-cache growth, battery, temperature, crashes, cancellation, low-memory and offline behavior.

## 7. Implementation sequence

### Batch A — Architecture and governance (this PR)
- Add ADR-0010 for bundled delivery and app-wide task boundary.
- Reconcile AI architecture, runtime evaluation, architecture, roadmap and security documentation.
- No application code, permission or dependency changes.

### Batch B — Benchmark harness and runtime proof of concept
- Build isolated llama.cpp prototype behind a FORMA-owned interface.
- Add LiteRT-LM challenger harness without replacing ADR-001.
- Add synthetic benchmark fixtures and deterministic scoring.
- Benchmark on exact A33/A07 variants and available tier devices.
- Do not bundle production model weights yet.

### Batch C — Bundled model packaging prototype
- After exact model and runtime go/no-go, add AI pack module and bundletool local-testing path.
- Pin model source revision, exact artifact digest and licence evidence.
- Implement bounded private staging, digest verification and atomic promotion.
- Test install-time model availability, low storage, interruption, update, app data clearing and device targeting.
- No production Play publication or account creation under current zero-spend instruction.

### Batch D — Narrow Internet source adapter
- Add INTERNET permission only with a reviewed feature implementation.
- Implement strict YouTube URL parser and fixed HTTPS oEmbed/thumbnail client.
- Add bounded image loader and official-player launch.
- Add user-provided transcript import and local parsing.
- Do not implement YouTube scraping, third-party caption download or audiovisual download.

### Batch E — App-wide task integration
- Implement global/per-module AI settings and typed task contracts.
- Pilot Study Studio/Lecture Studio summary, flashcards, quiz and grounded Q&A.
- Add Docs/Slides and other suitable module tasks after quality/security review.
- Keep deterministic specialist engines authoritative and vision/OCR separate.

### Batch F — Release readiness
- Exact-head CI, native dependency/SBOM/licence review, model provenance, security review, network capture, physical-device performance, accessibility, offline, cancellation and recovery tests.
- Founder product acceptance and a separate distribution approval.
- Do not merge or release without explicit founder approval.

## 8. Explicit non-goals and unresolved matters

- Training a foundation model from scratch is not part of this plan; “FORMA's own AI” means a FORMA-owned local AI experience/runtime integration using a separately licensed model unless the founder approves a training programme.
- No model is approved for production distribution yet.
- No OCR, image-understanding or embedding model is approved by selecting a text LLM.
- No generic web crawler, YouTube scraper, downloader or cloud transcription service.
- No Play account, spending or production publication.
- No claim that every Android device can run the model.
- No claim that the current app has Internet access or AI functionality.

## 9. External references
- Play for On-device AI: https://developer.android.com/google/play/on-device-ai
- LiteRT-LM Kotlin API: https://github.com/google-ai-edge/LiteRT-LM/blob/main/docs/api/kotlin/getting_started.md
- llama.cpp Android: https://github.com/ggml-org/llama.cpp/blob/master/docs/android.md
- Qwen3-0.6B: https://huggingface.co/Qwen/Qwen3-0.6B
- Qwen3-1.7B: https://huggingface.co/Qwen/Qwen3-1.7B
- YouTube Developer Policies: https://developers.google.com/youtube/terms/developer-policies
- YouTube captions.download: https://developers.google.com/youtube/data/reference/rest/v3/captions/download
- YouTube embedded player: https://developers.google.com/youtube/player_parameters


## YouTube endpoint and player implementation gate

The public YouTube oEmbed endpoint is a technical candidate for metadata retrieval, but it is not listed in the official YouTube Data API reference catalogue. Do not treat its availability as proof of policy approval. Before implementation, confirm that the exact endpoint and thumbnail retrieval method are permitted for this API client. If that cannot be established, defer automatic metadata/thumbnail retrieval rather than scraping YouTube pages or using unofficial extraction services. The YouTube Data API is the documented alternative, but it requires registered API credentials; no API key may be embedded in the Android application, and no backend credential service is approved by this plan.

If FORMA embeds the YouTube player in an Android WebView, follow YouTube's required client identity/referrer behavior, preserve the standard player controls and branding, and meet the minimum player viewport requirements. Prefer opening the official YouTube app or system browser if a compliant embedded-player implementation cannot be verified.

References:
- Official YouTube API catalogue: https://developers.google.com/youtube/apis
- Required minimum functionality / embedded player identity: https://developers.google.com/youtube/terms/required-minimum-functionality
- Branding and prohibited actions: https://developers.google.com/youtube/terms/developer-policies


## 8. Hybrid general web research — additional boundary

The founder selected both automatic research when useful and a visible user-controlled Research Online mode. This does not approve a search vendor, API, backend, API key, generic crawler or cloud inference.

### Research interaction flow

1. Local inference receives the user task and determines whether freshness or external verification is material.
2. With automatic research disabled (the default), the model may return a concise research suggestion and a proposed query. No network request occurs.
3. With automatic research explicitly enabled, a future approved provider may receive only a minimised general query. The app visibly identifies the provider/query and active online operation and allows cancellation. This mode must not silently include document or personal data.
4. Research Online always previews the exact outbound query and scope before dispatch.
5. Selected document excerpts are excluded unless the user separately selects the excerpt and confirms its exact outbound text. Full documents, filenames, SAF URIs, credentials, financial details and hidden state are never included by default.
6. The retrieval adapter returns bounded source records (canonical URL, title, publisher/domain, retrieval timestamp, excerpt and provider attribution).
7. The local model treats source records as untrusted data, synthesises only supported claims, preserves source links, identifies conflicting evidence and abstains when evidence is insufficient.
8. The user can open sources and review the answer. Retrieved content cannot invoke tools, alter files, change settings or authorize further network requests.

### Initial provider-neutral feasibility path

Because no compliant general search provider or backend is approved and the project remains zero-spend, the initial no-credential path is browser-mediated:
- Build a search query locally and launch an external browser only after an explicit user action.
- Do not scrape search result pages or arbitrary websites.
- Allow the user to share selected page text or a URL back to FORMA through Android's share mechanism.
- Treat shared text/URLs as user-supplied untrusted input, validate size/encoding/scheme/host, and require a user action before adding them to a research context.
- Do not claim automatic retrieval, source verification, or citation completeness for this path.
- Do not add INTERNET permission solely for browser handoff.

A future in-app provider adapter requires a separately documented provider decision, lawful/terms-compliant access, a reviewed data-flow, fixed HTTPS endpoints, no embedded secrets, response and time bounds, TLS, redirect validation, rate limiting/abuse controls, cancellation and automated network-boundary tests. If the provider requires a backend credential, the backend must be separately approved, funded within the project constraints, and independently secured; never move the secret into the Android client.

### Additional threat scenarios

| ID | Threat scenario | Required controls | Verification |
|---|---|---|---|
| THR-023 | Automatic research sends private prompt/document context without user awareness | Off-by-default setting, query minimisation, visible provider/query/status, no document context by default, cancellation | Outbound-query tests and network capture |
| THR-024 | Search results or shared pages contain prompt injection or malicious links | Treat source text as data, no tool execution, safe link handling, user-confirmed navigation, strict source schema | Adversarial source corpus |
| THR-025 | Search provider returns oversized, malformed, misleading or conflicting results | Byte/time/result limits, schema validation, source attribution, conflict disclosure and abstention | Malformed response and contradiction tests |
| THR-026 | Browser handoff or share intent exposes more text than intended | Construct query from minimal text, preview before dispatch, accept only explicitly shared content, no background import | Intent and privacy regression tests |
| THR-027 | Provider terms, retention or credentials make retrieval unsuitable | Provider review, no APK secrets, no paid integration without approval, documented retention and rate limits | Licence/terms/security review |

Automatic retrieval remains unavailable until a compliant provider is approved. Browser-mediated handoff is a constrained first step, not a substitute for a fully integrated search provider.
