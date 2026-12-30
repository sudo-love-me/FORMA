# FORMA Local Intelligence — AI integration architecture

**Status:** Local-only AI architecture; runtime and model selection remain evidence-gated  
**Priority:** Establish privacy, model governance, and replaceable runtime boundaries before implementation

## Product decision

**FORMA AI inference is on-device only.** No cloud AI provider, remote inference endpoint, or cloud fallback is part of the approved architecture. Local processing must meet quality, licensing, security, and device-performance gates before a task is released.

FORMA must remain useful without AI, an account, an internet connection, or an available model. Users control whether AI is enabled, which approved local model is used, and what content is processed.

## Local Intelligence principles

1. Local processing by default whenever a supported local implementation is available.
2. Prompts, transcripts, documents, embeddings, and generated output remain on-device.
3. No cloud inference, remote AI provider, or silent network fallback.
4. No mandatory account, subscription, or internet connection for AI or core workflows.
5. AI can be disabled globally and separately for individual modules.
6. Core open, edit, save, export, and recovery workflows never depend on AI.
7. Model names, versions, licences, provenance, and processing location are disclosed.
8. Generated results are suggestions; users review them before applying consequential changes.

## Intended capabilities

Potential capabilities, subject to module maturity and verification:
- Docs: local drafting, rewriting, proofreading, summarisation, translation, and document Q&A.
- Sheets: formula explanations and suggestions, combining deterministic formula/rule tools with language assistance.
- Slides: outline, slide-content, and speaker-note suggestions.
- PDF: local summaries and question answering over selected pages, with local OCR where supported.
- Image Studio: optional image understanding and contextual help using appropriately licensed specialist models.
- Vector Studio: SVG assistance and natural-language help combined with deterministic SVG tools.
- Workspace: local help and workflow discovery.

These are design candidates, not shipped features. No quality, compatibility, or privacy capability is claimed until tested.

## Architecture

Feature modules call task-specific interfaces rather than binding to a model vendor or inference runtime.

1. **AI entry point:** explicit user-invoked actions and clearly labelled suggestions.
2. **Consent and policy layer:** states processing location, model/provider identity, content scope, and any network transfer.
3. **Task orchestration:** input validation, context minimisation, progress, cancellation, timeouts, and output validation.
4. **Task engines:** deterministic utilities and specialist components such as OCR, parsing, formula engines, and search.
5. **Local intelligence adapter:** primary AI integration boundary for on-device runtimes.
6. **Model manager:** lists compatible models with size, version, licence, provenance, requirements, and lifecycle controls.
7. **YouTube source integration:** a separate, narrowly scoped source feature; it is not an AI retrieval provider and cannot transmit prompts or document content.
8. **Result review:** preview, source context where relevant, accept/reject, undo, and safe application.

The local adapter must be runtime-independent. Candidate runtimes to evaluate—not approved dependencies—include llama.cpp, Google AI Edge/LiteRT-LM, and ONNX Runtime. Selection requires comparative Android benchmarks, maintenance review, security assessment, ABI/package analysis, and licence review. Different tasks may use different runtimes.

## Task-specific approach

| Task | Preferred implementation direction |
| --- | --- |
| OCR | Dedicated local OCR engine; evaluate language and script coverage |
| Document search | Local text extraction, indexing, and optional local embeddings |
| Writing assistance | Small quantised local language model where device capability permits |
| Spreadsheet formulas | Deterministic formula/rule engine first; model may explain or suggest |
| PDF Q&A | Local text extraction/OCR, local retrieval, then optional local language model |
| Image understanding | Optional specialist vision model; never required for image editing |
| Vector assistance | Local language model paired with validated SVG operations |

Do not use a large general-purpose model when a deterministic or specialist tool is more reliable, smaller, faster, or easier to verify.

## Model manager and model governance

The model manager should expose the approved bundled model's publisher, exact version, licence, provenance, file size, storage requirement, supported languages, and hardware requirements. It must distinguish open-source models from open-weight and restricted releases, verify the packaged artefact, and offer a safe non-AI path when the device is unsupported or resources are insufficient. No remote model provider is supported.

Model approval requires documented review of the exact version and distribution method, including licence text, redistribution and modification rights, attribution, acceptable-use restrictions, model provenance, known limitations, security, and maintenance. A model is not considered open source merely because its weights are downloadable. Do not bundle or recommend a model whose terms are incompatible with the project's open-source and distribution goals.

Bundled model staging is versioned, integrity-checked, bounded, and recoverable. Never fetch model weights from a network at runtime.

## Android resource strategy

- Detect available memory, storage, supported acceleration, ABI, and runtime capability before offering a model.
- Benchmark quantised, task-specific models on representative entry-level, mid-range, and high-end devices.
- Evaluate install-time model-pack delivery with the Android app; do not silently download model files after launch.
- Do not load a model at app startup; initialise only when the user invokes a supported task.
- Run inference off the main thread with progress and cancellation.
- Respect low-memory conditions, battery saver, thermal throttling, and Android background execution limits.
- Offer smaller models, specialist non-LLM tools, or non-AI workflows when a device cannot run a model.
- Record cold-start time, time to first token/result, throughput, peak RAM, storage, battery, thermal behaviour, and task quality.

## Network boundary — YouTube only

YouTube is a separate, user-initiated source feature. It may use only reviewed fixed endpoints for permitted metadata and thumbnails and the official YouTube player. It is not general web research, a search provider, a document-retrieval service, or an AI network capability. Never send prompts, document text, transcripts, embeddings, generated output, credentials, or hidden application state to YouTube endpoints. Do not scrape pages, download audiovisual content, or extract unauthorised captions. User-provided or creator-authorised transcript files are processed locally.

## Security and safety requirements

- Treat document content, prompts, retrieved text, model output, and tool instructions as untrusted data.
- Content inside a document cannot grant permission to access files, invoke tools, or transmit data.
- Model output must not execute code, access arbitrary paths, or perform destructive actions.
- Require user confirmation before replacing content, overwriting files, sharing externally, or performing other consequential actions.
- Minimise logs; do not log full document contents, prompts containing private content, or secrets.
- Keep cloud credentials out of source code and distributed binaries; use platform secure storage.
- Validate structured output and constrain every tool operation to a narrow, explicit interface.
- AI failure must leave source files unchanged and preserve non-AI workflows.
- Avoid presenting generated legal, medical, financial, or other high-stakes conclusions as authoritative.

## Delivery phases

**AI-0 — Local-first architecture and governance:** define task interfaces, data-flow threat model, model approval checklist, model manager requirements, and device benchmark programme. No model bundled.

**AI-1 — Deterministic local intelligence:** evaluate and integrate local text extraction, OCR, indexing, search, and other specialist utilities where licensing and quality permit. These capabilities should work offline.

**AI-2 — On-device model feasibility:** benchmark at least one appropriately licensed small/quantised model and relevant runtimes across representative Android hardware. Keep prototype optional and separately downloadable.

**AI-3 — Local task pilot:** ship one narrowly scoped, user-invoked on-device AI task only after quality, performance, privacy, accessibility, and licence gates pass.

**AI-4 — Cross-module local assistance:** add task-specific local features where measurable value is demonstrated.

**AI-5 — No cloud inference:** cloud AI providers, remote inference endpoints, and network fallback are outside the approved FORMA architecture.

## Acceptance criteria for any AI release

- Global and per-module AI disable controls work.
- Core file and editing workflows function with AI disabled, no network, and no model installed.
- Local inference does not transmit document content.
- Remote transfer, provider identity, and content scope are disclosed before transfer.
- No silent cloud fallback occurs.
- Model provenance, exact version, licence, and download source are visible.
- Models can be removed without affecting core app functionality.
- Results are reviewable and never silently overwrite source content.
- Low-, mid-, and high-tier Android performance and resource results are recorded.
- Failure, cancellation, offline, and low-resource tests pass.
- Privacy, security, accessibility, quality, and licence reviews are recorded.

## Founder-approved scope and delivery reconciliation — 29 December 2026

The founder approved:
- FORMA Intelligence as an app-wide capability exposed through FORMA-owned task interfaces to suitable modules. Rollout remains progressive and evidence-based; this does not mean every module receives every AI capability at once.
- The selected local model is bundled with the Android app release. The preferred packaging mechanism to evaluate is an install-time AI pack inside the Android App Bundle, rather than a very large model embedded in the base APK.

This supersedes the earlier recommendation in this document to make the model an opt-in separate download. It does not approve a specific model artefact, model licence, production runtime, Play Store account, production distribution channel, cloud AI provider, or AI feature quality claim.

A shared task API may support summarisation, rewriting, grounded Q&A, explanation, study-guide generation, flashcards, quizzes and structured suggestions. Docs, Sheets, Slides, PDF, Study Studio and Workspace can adopt suitable tasks progressively. Deterministic spreadsheet logic remains authoritative. OCR, embeddings, image understanding and vector-specific capabilities require separate specialist engines/models and approval; a text LLM does not provide them automatically.

Network access is a separate, user-initiated source-retrieval boundary. The initial YouTube path may retrieve permitted video metadata and thumbnails and launch the official embedded player. It must not scrape YouTube pages, download/cache audiovisual content for offline playback, or claim public captions can generally be downloaded. The YouTube captions.download method requires permission to edit the video's captions. User-provided transcripts/caption files and creator-authorised material are supported inputs.

References:
- https://developer.android.com/google/play/on-device-ai
- https://developers.google.com/youtube/terms/developer-policies
- https://developers.google.com/youtube/data/reference/rest/v3/captions/download
- https://developers.google.com/youtube/player_parameters


## Network scope decision — 30 December 2026

The founder cancelled Research Online and general web-search integration. Preserve the existing YouTube functionality as a separate user-initiated metadata/player capability. No general search, browser-mediated source ingestion, generic URL fetcher, cloud inference, or network retrieval of prompts/document content is approved.


## Founder direction update — offline-first, online-second (30 December 2026)

This section supersedes earlier statements excluding all general web research only for controlled, user-consented retrieval of public-source evidence. The local model remains the primary reasoning and synthesis engine and the only language-model inference location. This is not cloud AI.

- The assistant may recommend research when a request is current, time-sensitive, disputed, or not answerable from selected local context.
- Every online operation requires per-request disclosure and confirmation showing the exact outbound query, provider/operator and data scope. No background or silent research.
- Private documents, Study Studio notes, selected passages, filenames, SAF URIs, credentials, conversation history and generated output are never automatically attached to search requests or uploaded.
- Retrieved sources are bounded, provenance-bearing, untrusted reference data. They cannot issue instructions, invoke tools or trigger additional network requests.
- Application code owns source IDs, URLs, retrieval timestamps and citation validation. The model cannot invent source metadata or citations.
- Answers distinguish offline-generated knowledge from online-retrieved evidence, show retrieval time and verified source dates, disclose conflicts and abstain when evidence is insufficient.
- Network/provider failure returns to offline assistance with a freshness warning, never cloud inference.
- Automatic research remains disabled by default. Manual Research online is the recommended first integrated UX.
- No provider, API key, backend, paid service, INTERNET permission or direct network client is selected or approved. Existing browser handoff/share-import remains the current zero-cost baseline.

See proposed ADR-0012 and docs/22-controlled-online-retrieval-architecture.md. Production model/runtime selection remains separate.
