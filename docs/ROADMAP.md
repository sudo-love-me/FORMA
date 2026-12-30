# FORMA roadmap

## Current implementation snapshot — 27 December 2026

Merged and CI-verified foundations:
- Android CI hardening and strict dependency verification (PR #60).
- PDF preview resource bounds and bitmap lifecycle hardening (PR #63).
- Encrypted asynchronous editor drafts and presentation recovery (PR #62).
- Strict UTF-8 CSV parsing, bounded processing and formula-injection mitigation (PR #66).
- FORMA Sheets workbook home/editor foundation, bounded formulas, XLSX import/export, encrypted recovery and Android instrumentation tests (PR #69).
- Licensed Signature Studio script fonts (PR #73) and distinct bundled Cursive rendering with Android font-mapping instrumentation (PR #77).
- Password-protected PDF signing and password reveal/hide with automatic remasking on app background (PRs #75–#77).
- Isolated GridCraft Android build workflow retained for evaluation only (PR #56); no production integration.

Read-only SAF folder browsing merged in PR #70 after exact-head build, unit tests, lint, emulator, OSV and Android instrumentation tests passed. Strict recent-document URI validation and display-name sanitization merged in PR #72. Signature Studio font/password changes passed exact-head CI and emulator instrumentation. Physical-device PDF, font, provider and permission acceptance remains Not Run on the Samsung Galaxy A33 and A07.

Sheets is not full Excel Mobile parity. Data validation, merged cells, pivot tables, slicers, charts and advanced OOXML support remain roadmap work; unsupported content is rejected rather than silently discarded.

The project remains unincorporated and under a zero-spending constraint. Legal preparation is non-filing research only; there is no production signing or distribution setup.

This roadmap is directional. Dates are not promised until maintainers establish capacity and release criteria. All capabilities below are planned unless explicitly marked complete in project status.

## Stage 0 — Project and product foundation
- [x] Initialize public repository and baseline governance.
- [x] Select Apache-2.0 for project-owned code.
- [x] Establish initial Android application scaffold.
- [ ] Review and approve product requirements and architecture baseline.
- [ ] Complete competitive, dependency, licence, and threat-model reviews.
- [ ] Establish contributor-friendly reproducible build instructions.

## Stage 1 — Android workspace and file lifecycle
- [x] Initial Compose workspace with Home, Files, and Settings destinations.
- [x] Add persisted System/Light/Dark appearance selection.
- [x] Initial Android Storage Access Framework picker flow.
- [x] GitHub Actions Android build workflow.
- [x] Establish Android CI build, unit-test, and debug-APK artifact workflow.
- [x] Add reproducible Gradle wrapper (Gradle 9.6.0 pinned; wrapper-based CI verified).
- [x] Persist SAF URI read permissions for selected files.
- [x] Implement local recent-file metadata, open/reopen, and remove actions (prototype; provider/device validation pending).
- [x] Implement initial text-note Save As and text-file Save As editing.
- [x] Implement limited CSV editing and Save As prototype with parser tests (automated CI verified; physical-device checks pending).
- [x] Implement basic slide-outline authoring and Markdown export (not PPTX; automated CI verified; physical-device checks pending).
- [ ] Complete reliable save, import/export, recovery, and error-state handling across all modules (partially implemented; provider/device validation and unimplemented modules remain).
- [x] Implement autosave/recovery for current text, CSV, and presentation draft workflows (automated CI verified; physical-device/process-reclaim validation pending).
- [ ] Add adaptive layouts, accessibility, and device verification.

## Stage 2 — PDF flagship
- [x] Prototype native Android PDF viewing with offline page rendering.
- [x] Implement PDF opening, page rendering, previous/next navigation, and direct page-number navigation.
- [ ] Implement zoom, rotation, and additional navigation tools.
- [ ] Run an isolated Rust PDF-processing feasibility spike against the Android/Kotlin baseline; measure correctness, APK impact, startup, throughput, peak memory, CPU, and battery on the A33 and A07 before considering production integration.
- [ ] Add robust handling for large, malformed, and encrypted files as supported.
- [ ] Add text search and selection where supported.
- [ ] Define annotation model and persistence.
- [ ] Evaluate page operations, forms, signatures, OCR, and advanced editing.
- [ ] Complete engine licence, security, and performance reviews.

## Stage 3 — Office feasibility and integration
- [ ] Prototype office engine candidates, beginning with LibreOfficeKit feasibility.
- [ ] Measure package size, startup time, memory, editing responsiveness, and fidelity.
- [ ] Evaluate alternatives and distribution conditions.
- [ ] Build a representative DOCX/XLSX/PPTX/ODF test corpus.
- [ ] Approve an engine through a documented architecture decision.
- [ ] Integrate Docs, Sheets, and Slides in vertical slices.

## Stage 4 — Connected creative modules
- [ ] Define Image Studio scope and editing model.
- [ ] Evaluate raster processing/rendering options.
- [ ] Define Vector Studio SVG model and editing scope.
- [ ] Evaluate vector rendering/editing options.
- [ ] Implement shared import/export and cross-module asset workflows.
- [ ] Verify scan-to-PDF and asset-to-document workflows.

## Stage 5 — Desktop expansion
- [ ] Validate desktop architecture and packaging.
- [ ] Implement Windows experience.
- [ ] Implement Linux experience.
- [ ] Verify keyboard, pointer, window resizing, accessibility, and file handling.

## Stage 6 — Optional connectivity
- [ ] Define opt-in synchronization architecture.
- [ ] Evaluate self-hosted deployment.
- [ ] Define encryption, identity, sharing, and conflict resolution.
- [ ] Implement only after threat model and privacy review.

## Stage 7 — FORMA Local Intelligence (local-AI-first)
- [x] Establish local-first AI architecture and explicit no-silent-cloud-fallback policy.
- [ ] Define task interfaces, data-flow threat model, and AI disable controls.
- [ ] Approve model governance checklist: provenance, exact version, licence, redistribution, and source.
- [ ] Evaluate local OCR, text extraction, indexing, and search engines.
- [ ] Define model manager UX for requirements, size, download, update, and removal.
- [ ] Benchmark candidate runtimes and appropriately licensed quantised models on low-, mid-, and high-tier Android devices.
- [ ] Pilot one user-invoked on-device task after quality, resource, privacy, security, and licence gates pass.
- [ ] Expand local task-specific assistance across modules where measurable value is demonstrated.
- [x] Keep AI inference local-only; no cloud adapter or remote fallback is approved.

Local AI is optional and capability-gated. Core editing, local file management, saving, export, and recovery work without AI, an account, or a network connection. Prompts and document content remain on-device; cloud processing and general web research are not approved.

### Local AI evaluation deliverable
- [x] Define runtime/model evaluation framework and candidate comparison.
- [x] Specify a fixed, synthetic/permission-cleared benchmark corpus and scoring rubric (fixture implementation and measured results remain open).
- [ ] Inventory physical Android test devices across entry, mainstream, and high tiers.
- [ ] Benchmark ONNX Runtime for relevant specialist tasks.
- [x] Select llama.cpp for the first isolated LLM prototype through ADR-001; production approval remains gated on benchmarks.
- [ ] Compare prototype results against LiteRT-LM if evidence warrants a challenger test.
- [ ] Complete exact model provenance and licence review before shortlisting.
- [ ] Publish physical-device results and a production architecture decision before any production dependency is added.

## Release gates

No stage is complete solely because tasks are checked off. Each release must include:
- Reproducible build evidence.
- Automated test results.
- Manual verification record.
- Known limitations.
- Dependency, licence, and SBOM review.
- Security and privacy review appropriate to the change.
- Compatibility evidence for every advertised file operation.
- Release notes and migration notes.


## Stage 1 — onboarding and workspace personalization additions
- [x] Add a collapsible Recent Files section on Home so users can show or hide the recent-items area (implementation merged; physical-device verification pending).
- [x] Add List and Grid display modes for Recent Files, with a remembered user preference and accessible controls (implementation merged; physical-device verification pending).
- [ ] Add in-app, module-specific tutorials/help entry points (starting with FORMA Docs); explain core workflows in short, contextual steps and allow users to revisit or dismiss guidance.
- [x] Add sample presentation templates with full preview and safe copy-to-new-draft behavior (implementation and unit tests are present on `main`; physical-device verification pending).

These are planned onboarding and usability capabilities. They are not implemented merely by appearing in this roadmap; each requires design, implementation, accessibility checks, and physical-device verification.

## Founder-approved scope addition — FORMA Intelligence and connected learning sources

On 29 December 2026 the founder approved bundling the selected local model with the Android app installation and making FORMA Intelligence app-wide for suitable modules, rolled out progressively.

### Updated Stage 7 — FORMA Local Intelligence

The earlier recommendation for an opt-in separate model download is superseded for the approved Android release direction. Evaluate an install-time AI pack in the Android App Bundle so the model is available by first launch. llama.cpp remains the first-prototype choice; LiteRT-LM is a required challenger. No production runtime or exact model is yet approved.

Next work:
- [ ] Benchmark Qwen3 0.6B and 1.7B quantised candidates on the fixed corpus and exact A33/A07 variants.
- [ ] Compare llama.cpp and LiteRT-LM with identical prompts, context limits, output constraints and device conditions.
- [ ] Verify model publisher, revision, licence, tokenizer, quantisation, file digest and redistribution rights.
- [ ] Prototype install-time AI-pack staging, checksum verification, low-storage failure, update and process-death recovery.
- [ ] Prove offline inference and absence of prompt/transcript/document network transfer.
- [ ] Add global and per-module AI controls; do not load at app startup.
- [ ] Pilot grounded tasks before expanding to suitable modules.
- [ ] Evaluate specialist OCR, embeddings and vision separately.

### Stage 8 — Connected learning-source metadata

- [ ] Add narrowly scoped internet access for user-initiated metadata/thumbnail retrieval.
- [ ] Validate YouTube URLs and fetch permitted metadata and thumbnails from fixed HTTPS hosts.
- [ ] Launch video playback using the official embedded player.
- [ ] Support user-provided transcripts/caption files and creator-authorised sources for local study generation.
- [ ] Do not scrape YouTube, download audiovisual content, cache video/audio for offline playback, or assume the public captions API permits downloading third-party captions.
- [ ] Test URL fuzzing, malicious responses, byte/dimension limits, offline behavior and provider-policy compliance.

The zero-spending constraint and absence of production distribution approval remain unchanged. Play for On-device AI is currently documented as beta; do not create a paid developer account or publish without a separate founder decision.


## Network scope clarification — separate YouTube and controlled retrieval boundaries

The earlier cancellation of Research Online/general web research is superseded only for the founder-directed controlled public-source retrieval architecture and the isolated synthetic-data You.com MCP POC approved on 30 December 2026. Do not add unrestricted browsing, automatic research, private-context transfer or cloud inference. Preserve the existing YouTube functionality as a separate metadata/player boundary. Android app integration still requires provider, privacy, retention, terms, cost and security gates.


## Founder direction update — offline-first, online-second (30 December 2026)

The founder has directed a hybrid assistant in which language-model inference remains local and controlled public-source retrieval may be used when current information is needed. This supersedes the prior cancellation of general web research only for the bounded, user-consented retrieval boundary. No cloud AI, silent fallback, unrestricted browsing, private-document upload, production provider, paid service or backend is approved.

Prince approved an isolated synthetic-data You.com MCP POC on 30 December 2026. The live POC and Android CI #1590 passed on commit `5f75a292b52afdba1ce04f602893bfa2d39b7044`. It is developer tooling only: fixed synthetic public query, keyless MCP endpoint, bounded search scoped to Philippine government domains and one official-source extraction with an in-memory officeholder-term check. It does not add Android app code, INTERNET permission, local model inference, real user data or persistent search-content storage. Publication-date/citation validation is not implemented. The public AUP and free-tier retention uncertainty remain blockers to end-user use.

The architecture, POC safeguards, provider feasibility findings and verification gates are recorded in docs/22-controlled-online-retrieval-architecture.md, proposed ADR-0012 and tools/youcom-mcp-poc/README.md. Existing browser handoff/source import on PR #95 remains the only implemented general research workflow in the Android app. Direct in-app retrieval is not implemented and still requires provider/cost/privacy/legal approval before app code or INTERNET permission is added.
