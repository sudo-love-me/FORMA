# ADR-0010: Bundle FORMA Local Intelligence and retain a narrow YouTube source boundary

- **Status:** Accepted founder product/delivery direction; production runtime and model remain unapproved
- **Date:** 29 December 2026
- **Decision owner:** Sole founder / product owner
- **Related:** ADR-001 (llama.cpp prototype), docs/17–21, Source 2 product baseline, Source 4 security baseline

## Context

The existing local-AI architecture establishes a local-first design, replaceable runtime adapters, user-invoked tasks, global/per-module disable controls, no silent cloud fallback, and benchmark/licence/security gates. The existing delivery recommendation was an optional model download. The founder has explicitly approved bundling the selected local model with the Android app installation and making FORMA Intelligence available across suitable modules.

The repository currently has no INTERNET permission, no production AI runtime, no production model, no AI-pack module, no production Play distribution account and no production signing setup. The project remains subject to its zero-spending constraint.

## Decision

### App-wide FORMA Intelligence

Provide FORMA-owned task interfaces that suitable modules can call without depending directly on a model vendor or inference runtime. Roll out capabilities progressively. A single text model does not replace deterministic spreadsheet logic, OCR, image understanding, embeddings or vector-specific tools; specialist models and engines require separate evaluation.

All inference is local. The initial scope does not add a cloud AI provider, remote inference endpoint, account, sync, analytics or document-content upload. AI is user-invoked, can be disabled globally and per module, and never loads at app startup. Core non-AI workflows remain fully useful.

### Bundled model delivery

The selected model is to be distributed with the Android app installation. The preferred packaging candidate is a dedicated install-time AI pack inside the Android App Bundle, not a very large model embedded in the base APK.

The install-time pack is intended to make the model available at first launch. The AI pack contains model data; runtime code and native libraries remain in the app or feature module. Candidate inference engines accept a model file path while install-time assets are exposed as streams, so the prototype must evaluate copying the model once into app-private internal storage using bounded streaming, exact-size validation, SHA-256 verification, a temporary file and atomic promotion. Low-storage, interruption, process-death, app-update and stale-pack cases must fail safely.

The AI pack must fit the currently documented 1.5 GB compressed per-pack limit and the generated app's cumulative size limit. Verify current limits and Play terms again before release. An install-time model pack is not independently user-removable; AI can be disabled, and uninstalling FORMA removes the package.

This decision supersedes the earlier separate-download recommendation in docs/17–20. It does not approve a specific model, exact quantisation, runtime production dependency, store account, publication, paid service or production distribution channel.

### Runtime and model selection remain evidence-gated

ADR-001 continues to select llama.cpp for the first isolated prototype only. LiteRT-LM is a required challenger because it now offers a Kotlin API and documented AI-pack delivery integration. Play AI-pack delivery is a packaging mechanism, not a runtime decision. ONNX Runtime remains a specialist-model candidate.

Initial model candidates for controlled evaluation are Qwen3-0.6B Q4_K_M GGUF and Qwen3-1.7B Q4_K_M GGUF. Published model cards indicate Apache-2.0 licensing; exact quantized artefact provenance, revision, tokenizer, licence notices, checksum and redistribution rights must be independently verified. Neither candidate is approved for distribution.

### Narrow YouTube source boundary

The only approved network-facing product direction in this ADR is the existing, narrowly scoped YouTube source feature: user-initiated metadata/thumbnail retrieval through fixed, reviewed HTTPS endpoints and playback through the official YouTube player. This does not authorize general web research, a search provider, arbitrary URL fetching, prompt retrieval, or document-content transfer.

The app must not scrape YouTube, use unofficial transcript extractors, or download/cache YouTube audiovisual content for offline playback without prior written approval. User-provided and creator-authorised transcripts are processed locally. YouTube's captions.download method requires permission to edit the video's captions. Lecture Studio must accept user-provided transcripts/caption files and creator-authorised material, then process that material locally.

### Privacy and failure boundary

Prompts, transcripts, selected document text, embeddings and generated output remain on-device. No local inference network calls, telemetry of content, or silent cloud fallback are allowed. Network failure must not disable offline modules. Model failure must preserve the original source and provide a non-AI route.

## Options considered

| Option | Assessment |
|---|---|
| Put a multi-hundred-MB model in the base APK | Rejected as the default packaging design because it inflates every base download and reduces delivery flexibility. |
| Bundle model in an install-time AI pack | Preferred evaluation path; part of the app bundle and available at first launch, with documented size/storage constraints. |
| Download model separately after first launch | Superseded by the founder's bundle decision. |
| Keep model optional and never bundle | Superseded by the founder's bundle decision. |
| Cloud AI as a fallback | Rejected; no cloud AI in this decision. |
| Scrape/download YouTube video or arbitrary captions | Rejected due provider-policy and rights constraints. |

## Security, privacy and operational consequences

- The YouTube feature adds a narrow network trust boundary requiring strict URL parsing, fixed endpoints, HTTPS, redirect/host allowlists, response byte/time limits, JSON validation and bounded image decoding. No general research client is permitted.
- Adds a third-party model supply-chain boundary requiring immutable provenance, licence review, digest verification and release provenance.
- Adds native inference attack surface and resource exhaustion risk; enforce bounded context/output, single-session concurrency initially, cancellation, lifecycle cleanup, memory and thermal safeguards.
- Install-time AI-pack staging may require additional temporary storage. The exact overhead must be measured on target devices.
- The app must remain usable when AI is disabled, model loading fails, a device is unsupported, or the network is unavailable.
- Play for On-device AI is currently documented as beta. The project has no approved Play distribution account and remains zero-spend. No account creation, fee, publication or production release is authorised by this ADR.
- YouTube metadata and thumbnail use must comply with current API terms and policies; cache/refresh behavior must be checked against provider rules.

## Required implementation and verification gates

1. Update threat model and data-flow documentation for model-pack, native-runtime and network-source boundaries.
2. Compare llama.cpp and LiteRT-LM using the same fixed synthetic corpus, prompt templates, context/output limits and physical devices.
3. Benchmark the exact Galaxy A33 and A07 variants, recording SoC, RAM, ABI, Android version and free storage; add entry/mid/high reference devices where available.
4. Record quality, factual preservation, groundedness, abstention, structured-output validity, latency, memory, battery, thermal, crash, cancellation and offline network evidence.
5. Review exact model artefact licence, tokenizer, quantisation, provenance, source revision, checksum and redistribution notices.
6. Prototype install-time AI-pack staging, hash verification, low-storage handling, process-death recovery, update behavior and local bundletool testing.
7. For the YouTube feature only, add URL fuzzing, redirect/host allowlist tests, oversized/malformed metadata tests, image decode bounds and offline failure tests.
8. Prove no prompt, transcript, document text, embedding or generated output is transmitted.
9. Keep app-wide AI disabled by default until the model is loaded and the user explicitly invokes a supported task.
10. Update the release and distribution decision separately before any Play publication or spending.

## Revisit triggers

Revisit this ADR if the model exceeds the AI-pack size limit, target devices cannot meet acceptable quality/resource budgets, Play AI-pack terms or availability change, a model's licence/provenance is unsuitable, or an alternative delivery/runtime provides materially better evidence.

## References

- Play for On-device AI: https://developer.android.com/google/play/on-device-ai
- LiteRT-LM Kotlin API: https://github.com/google-ai-edge/LiteRT-LM/blob/main/docs/api/kotlin/getting_started.md
- llama.cpp Android: https://github.com/ggml-org/llama.cpp/blob/master/docs/android.md
- Qwen3-0.6B: https://huggingface.co/Qwen/Qwen3-0.6B
- Qwen3-1.7B: https://huggingface.co/Qwen/Qwen3-1.7B
- YouTube Developer Policies: https://developers.google.com/youtube/terms/developer-policies
- YouTube captions.download: https://developers.google.com/youtube/data/reference/rest/v3/captions/download
- YouTube embedded player: https://developers.google.com/youtube/player_parameters


## Additional YouTube and build-tool constraints

The YouTube oEmbed endpoint is a candidate, not an approved official YouTube Data API integration. It is not listed in the official YouTube API catalogue. Confirm the endpoint and thumbnail retrieval method are permitted for FORMA's API client before implementation. If policy approval cannot be established, defer automatic metadata/thumbnail retrieval. Do not substitute page scraping or unofficial extractors. The official YouTube Data API is documented but requires registered API credentials; no API key may be embedded in the Android application and no backend credential service is approved here.

If embedding the player in Android WebView, implement YouTube's required client identity/referrer behavior and preserve player controls and YouTube branding. If this cannot be verified, open the official YouTube app or system browser.

The inspected repository uses Android Gradle Plugin 9.5.3 and Gradle 9.6.0. Google documents an AGP minimum of 8.8 for AI packs; this does not prove compatibility with the repository's exact plugin/Gradle versions. A reproducible prototype must verify plugin compatibility and bundletool local testing before any dependency or workflow change.


## Explicitly excluded network capabilities

This ADR does not authorize general web search, Research Online, browser-mediated source ingestion, generic web retrieval, cloud AI, remote inference, or transmission of prompts/document content. The existing YouTube feature remains a separate user-initiated source/player capability under the restrictions above. Any change to this boundary requires a new founder decision and a separate security/data-flow review.


## Subsequent founder direction — controlled online retrieval (30 December 2026)

The founder has subsequently directed an offline-first, online-second assistant. This changes the earlier blanket exclusion of general research only for controlled, user-consented retrieval of public information. It does not authorize cloud inference, remote LLM providers, unrestricted browsing, silent fallback or private-document uploads.

The proposed architecture and threat controls are recorded in [ADR-0012 — Controlled online retrieval with local synthesis](ADR-0012-controlled-online-retrieval-local-synthesis.md) and [docs/22-controlled-online-retrieval-architecture.md](../22-controlled-online-retrieval-architecture.md). ADR-0010 continues to govern bundled local model delivery, local inference and the separate YouTube provider boundary. All other privacy, no-cloud-inference and YouTube restrictions remain.
