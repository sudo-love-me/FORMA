# FORMA Local Intelligence — AI integration architecture

**Status:** Proposed local-first architecture; no AI runtime, model, or cloud provider is approved or integrated  
**Priority:** Establish privacy, model governance, and replaceable runtime boundaries before implementation

## Product decision

**FORMA is local-AI-first.** On-device processing is the preferred architecture for AI tasks where an appropriately licensed model and the target device can deliver acceptable quality and performance. Cloud AI is an optional extension, never the default, never silently selected, and never required for core functionality.

FORMA must remain useful without AI, an account, an internet connection, or a downloaded model. Users control whether AI is enabled, which model or provider is used, and what content is processed.

## Local Intelligence principles

1. Local processing by default whenever a supported local implementation is available.
2. No document content leaves the device without a clear, just-in-time user action and consent.
3. No silent fallback from a local model to a cloud provider.
4. No mandatory account, subscription, internet connection, or model download.
5. AI can be disabled globally and separately for individual modules.
6. Core open, edit, save, export, and recovery workflows never depend on AI.
7. Model names, versions, licences, provenance, download sources, and processing location are disclosed.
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
7. **Optional cloud adapters:** separately configured providers, disabled by default, with explicit per-request consent.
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

The model manager should allow users to:
- Browse models compatible with their device and selected task.
- See model name, publisher, exact version, licence, provenance, source URL, file size, storage requirement, supported languages, and hardware requirements.
- Distinguish open-source models from open-weight models and other restricted model releases.
- Download, pause, resume where supported, update, and remove models.
- See whether processing is local or remote before invoking a task.
- Choose a smaller model or disable AI when device resources are insufficient.

Model approval requires documented review of the exact version and distribution method, including licence text, redistribution and modification rights, attribution, acceptable-use restrictions, model provenance, known limitations, security, and maintenance. A model is not considered open source merely because its weights are downloadable. Do not bundle or recommend a model whose terms are incompatible with the project's open-source and distribution goals.

Model downloads are optional, versioned, cancellable, integrity-checked, and removable. Do not silently download large model files or consume mobile data without user choice.

## Android resource strategy

- Detect available memory, storage, supported acceleration, ABI, and runtime capability before offering a model.
- Benchmark quantised, task-specific models on representative entry-level, mid-range, and high-end devices.
- Keep models separate from the base APK and make them opt-in downloads.
- Do not load a model at app startup; initialise only when the user invokes a supported task.
- Run inference off the main thread with progress and cancellation.
- Respect low-memory conditions, battery saver, thermal throttling, and Android background execution limits.
- Offer smaller models, specialist non-LLM tools, or non-AI workflows when a device cannot run a model.
- Record cold-start time, time to first token/result, throughput, peak RAM, storage, battery, thermal behaviour, and task quality.

## Optional cloud provider policy

Cloud AI is an extension for users who explicitly choose it. It is off by default and must never be used as an automatic fallback.

Before each remote document-content request:
- Identify the provider and state that content will leave the device.
- Show the content scope and allow the user to narrow it.
- Obtain explicit consent for that transfer.
- Send only the minimum context needed for the requested task.
- Make cancellation available before and during the request where supported.

Never upload an open document automatically. Never send unrelated files, credentials, hidden application state, or full documents when selected content is sufficient. Do not silently switch providers after errors. Explain provider retention, training, regional processing, and billing terms when verified, while making clear that FORMA cannot control provider policies.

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

**AI-5 — Optional cloud adapters:** consider provider integrations only after local-first workflows exist. Cloud remains disabled until the user explicitly enables a provider and consents to each document-content transfer.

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


## Hybrid online research — founder-selected direction C

The founder selected a hybrid research experience: local AI remains the reasoning and synthesis engine, with both automatic research when useful and a visible user-controlled **Research Online** action. This is a product direction, not evidence that a search provider or network implementation is approved.

### Interaction and consent model

- Local inference remains the default. The local model decides whether a question appears to depend on current or externally verifiable information; it does not gain unrestricted tools.
- Automatic research is **off by default**. It may run only after the user explicitly enables the setting and a reviewed retrieval provider is available. The UI must visibly identify the outbound query, provider, online state, progress and cancellation.
- If automatic research is off, unavailable, or the provider cannot be verified, the assistant may suggest a search and present a user-confirmed **Search Online** action instead.
- The user-controlled Research Online action is always available when a supported provider is configured. It must disclose the exact query and source scope before dispatch.
- General conversational prompts may be reduced to a minimal search query. Document content, selected text, filenames, SAF URIs, credentials, account data, prompts containing private material, and hidden application state are excluded by default.
- A document-grounded research request must use an explicit selection flow: show the exact excerpt/query that would leave the device and obtain a separate confirmation. No whole-document upload.
- Research results return as untrusted source records. The local model synthesizes them with citations/links, retrieval time and clear uncertainty. It must distinguish retrieved facts from its own prior knowledge.
- Users can disable automatic research globally and per module. Offline workflows remain functional; network failure never triggers cloud inference.

### Provider and implementation boundary

No general web-search provider, API credential, backend, paid service, scraping mechanism or unrestricted URL fetcher is approved. A provider must be selected only after terms, privacy, retention, rate limits, availability, licensing, and zero-cost feasibility are reviewed. No provider key may be embedded in the APK.

The first zero-credential feasibility path is browser-mediated research: FORMA may construct a search query and hand it to an external browser only after a user action; the user can share selected page text or a URL back into FORMA. This path does not provide automatic in-app retrieval or claim that a browser result has been verified. Shared material is untrusted and must be labelled as user-supplied source content. A fully automatic provider adapter remains gated on a separately approved, compliant provider and data-flow review.

This architecture does not authorize adding Android INTERNET permission. Any future in-app network client requires a scoped endpoint allowlist, TLS validation, bounded responses, strict parsing, redirect controls, cancellation and network inspection tests.
