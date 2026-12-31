# Local AI Runtime and Model Evaluation Plan

**Status:** llama.cpp selected for the first isolated LLM prototype; no production runtime or model approved  
**Owner:** FORMA project  
**Scope:** Android-first, with replaceable interfaces for future desktop targets

## 1. Purpose
Select suitable on-device inference components using repeatable evidence rather than brand preference. Compare language-model runtimes separately from specialist-model runtimes: they solve different problems and may both be used behind FORMA-owned interfaces.

**Current decision:** ADR-001 selects llama.cpp for the first isolated LLM prototype. ONNX Runtime remains the preferred candidate for suitable specialist models. LiteRT-LM remains a challenger. This is not production dependency approval and does not select or approve any model.

## 2. Candidate landscape

| Candidate | Evaluation role | Strengths to test | Risks and questions |
| --- | --- | --- | --- |
| llama.cpp | Selected first LLM prototype | Android, Windows and Linux target builds; quantised GGUF ecosystem; CPU and selected accelerator backends | Native integration and ABI maintenance; GPU/NPU availability varies; memory and thermal costs; model-specific compatibility |
| Google AI Edge / LiteRT-LM | Challenger | Android/Kotlin-oriented integration; Apache-2.0 upstream; edge deployment and accelerator options | Model and accelerator compatibility; runtime packaging; device/vendor variation; platform coverage and format trade-offs |
| ONNX Runtime Mobile | Specialist models and compatible exported models | Android package; CPU, XNNPACK and Android acceleration-provider options | Model conversion/operator support; provider partitioning can reduce performance; not a like-for-like LLM runtime comparison in every workflow |

Do not force all tasks into one runtime. A challenger may replace the prototype choice only on repeatable evidence from FORMA's workload and device matrix.

## 3. Evidence sources

- llama.cpp: https://github.com/ggml-org/llama.cpp
- llama.cpp Android build and backend documentation: https://github.com/ggml-org/llama.cpp/blob/master/docs/android.md and https://github.com/ggml-org/llama.cpp/blob/master/docs/backend/OPENCL.md
- LiteRT overview and Android integration: https://developers.google.com/edge/litert/overview
- LiteRT-LM overview: https://developers.google.com/edge/litert-lm/overview
- ONNX Runtime mobile deployment: https://onnxruntime.ai/docs/tutorials/mobile/
- ONNX Runtime Android NNAPI provider: https://onnxruntime.ai/docs/execution-providers/NNAPI-ExecutionProvider.html
- Open Source AI Definition: https://opensource.org/ai/open-source-ai-definition

Documentation establishes candidate capabilities, not FORMA performance. All performance claims must come from FORMA's own reproducible tests.

## 4. Device test matrix

Use physical devices, not emulator results alone. Record exact model, SoC, RAM, Android version, storage, GPU/NPU, runtime version, and thermal/battery state.

| Tier | Representative target | Minimum evaluation purpose |
| --- | --- | --- |
| Entry | 4 GB RAM device, lower/mid-range SoC | App remains responsive; small model or non-LLM fallback; no out-of-memory failure |
| Mainstream | 6–8 GB RAM device, mid-range SoC | Practical small-model use; acceptable latency and thermal behaviour |
| High | 12 GB+ RAM device, flagship SoC | Larger model feasibility and acceleration comparison |

These are test categories, not promises that a particular model will fit or run acceptably. Include at least two chipset families where possible and document gaps in coverage.

## 5. Benchmark workload

Use the versioned synthetic/permission-cleared corpus and scoring rubric in [docs/20-local-ai-benchmark-corpus-and-scoring.md](20-local-ai-benchmark-corpus-and-scoring.md). Do not use private user documents as benchmark data.

LLM tasks: rewrite with fact preservation; summarise with contradiction handling; grounded Q&A with abstention; spreadsheet formula suggestion; structured output validation.

Specialist tasks: OCR on clean/degraded scans and multiple scripts; text embeddings and semantic retrieval; image/document-layout inference only where a real FORMA feature requires it.

Score factual preservation, groundedness, task completion, output validity, safe failure, OCR error rates, and retrieval quality—not just speed.

## 6. Measurements

For every runtime, model, device, and task, capture:
- App and native library size contribution.
- Model download size and installed storage footprint.
- Cold and warm initialisation time.
- Time to first useful result/token and total completion time.
- Throughput where meaningful.
- Peak resident memory and memory pressure.
- Battery impact and device temperature before/during/after.
- Accelerator used, fallback behaviour, and CPU/GPU/NPU partitioning.
- Cancellation responsiveness, crash rate, and repeatability.
- Output quality against the fixed task rubric.
- Offline behaviour and proof that document content is not transmitted.

Run repeated cases under documented conditions. Publish raw results, device details, runtime/model versions, test scripts, and known limitations. Avoid presenting a single best run as representative.

## 7. Decision gates

A candidate may proceed only if it:
1. Supports target Android versions and required ABIs.
2. Has a maintained, reproducible build and credible security-update path.
3. Meets feature quality thresholds on the fixed corpus.
4. Meets memory, latency, battery, thermal, and package-size budgets.
5. Fails safely under low memory, cancellation, malformed input, and unsupported hardware.
6. Operates fully offline for local tasks.
7. Has compatible licensing and acceptable redistribution, attribution, and notice obligations.
8. Is isolated behind a FORMA-owned adapter.

No mandatory model in the base APK; no model initialisation at app launch; no inference on the UI thread; entry-tier devices retain useful non-LLM alternatives; model downloads are opt-in, integrity-checked, cancellable, and removable.

## 8. Model selection and open-source policy

For each model candidate, record exact name, publisher, immutable version/revision, source URL, checksum, architecture, parameter count where published, quantisation, file size, context limit, supported languages, intended task, training-data information availability, licence text, and redistribution conditions.

Do not label a model open source solely because weights can be downloaded. Assess it against the Open Source AI Definition and record whether it is open source, open weights under a separate licence, or restricted. Review the model, tokenizer, adapters, quantisation artefacts, datasets, and runtime dependencies independently.

Do not redistribute model weights until legal review approves the exact artefact and delivery method. Prefer an in-app catalogue of metadata and user-initiated downloads from authoritative sources over bundling weights.

## 9. Evaluation sequence

**E0 — Harness and baseline:** implement the fixed corpus, scoring rubric, device inventory, measurement method, and offline network verification.

**E1 — Specialist inference:** evaluate ONNX Runtime on a real specialist task, comparing CPU/XNNPACK and available Android acceleration paths.

**E2 — LLM prototype:** build an isolated llama.cpp proof of concept behind a FORMA-owned interface; compare LiteRT-LM only if the target-device evaluation warrants it.

**E3 — Model shortlist:** shortlist models only after exact licence and provenance review; compare quality/resource trade-offs rather than parameter count alone.

**E4 — Production architecture decision:** publish results and a final ADR, or record that evidence is insufficient and continue evaluation.

**E5 — Prototype hardening:** test removal, offline operation, cancellation, low-memory handling, and packaging before any production dependency proposal.

## 10. Required outputs

- Device inventory and coverage gaps.
- Versioned benchmark corpus and scoring rubric.
- Runtime comparison results with raw measurements.
- Model candidate register with licence/provenance records.
- Threat-model update and data-flow diagram.
- Final architecture decision with alternatives, evidence, trade-offs, and revisit triggers.
- Explicit go/no-go recommendation for production integration.

## 11. Non-goals

This plan does not approve a production runtime or model, promise that every Android phone can run an LLM, approve cloud processing, add runtime dependencies to the app, or claim any AI feature is implemented.

## Founder-approved bundled delivery and app-wide scope — 29 December 2026

The founder approved a bundled local model delivered with the Android app installation and app-wide FORMA Intelligence for suitable modules. This supersedes the earlier opt-in separate model-download recommendation. It does not approve a specific production model or runtime.

Evaluate Google Play for On-device AI AI packs first:
- Package the model in a dedicated install-time AI pack within the Android App Bundle; keep runtime code and native libraries in the app/feature module.
- Install-time delivery is the target so the model is available at first launch.
- Current documentation states a 1.5 GB compressed per-AI-pack limit and a 4 GB cumulative generated-app limit; re-check before release.
- Install-time pack assets are streams, while candidate inference runtimes expect a file path. Evaluate one bounded copy to app-private internal storage, exact-size and SHA-256 verification, temporary-file cleanup and atomic promotion. Measure temporary/steady-state storage overhead.
- Install-time model packs are not independently user-removable. AI can be disabled without affecting core workflows.
- Play for On-device AI is currently beta. The project remains zero-spend and has no approved production Play distribution account. Do not create an account, incur a fee or publish. Use bundletool local testing or a controlled harness for engineering evaluation.

Model candidates for controlled evaluation only:
| Candidate | Quantisation | Approx. published size | Licence indication |
|---|---|---:|---|
| Qwen3-0.6B GGUF | Q4_K_M | 0.484 GB | Qwen model card indicates Apache-2.0; verify quantized artefact |
| Qwen3-1.7B GGUF | Q4_K_M | 1.28 GB | Qwen model card indicates Apache-2.0; verify quantized artefact |

Neither candidate is approved for redistribution. Pin exact publisher/revision, tokenizer, chat template, licence files, notices and checksum. The 1.7B candidate is close to the 1.5 GB compressed AI-pack limit; measure the actual package.

Keep llama.cpp as the first prototype choice under ADR-001. Compare LiteRT-LM Kotlin API on the same task corpus and devices; AI-pack delivery does not select the inference runtime. ONNX Runtime remains a separate candidate for specialist models.

Benchmark exact Samsung Galaxy A33 and A07 variants, recording SoC, RAM, free storage, Android version and ABI. Add entry (4 GB), mainstream (6–8 GB) and high (12 GB+) reference devices where available. Measure cold/warm load, time-to-first-token, throughput, peak memory, context/KV-cache growth, battery, temperature, cancellation, process death and low-storage behavior. Use synthetic fixtures for summaries, grounded Q&A, rewriting, flashcards, quizzes and structured output. No language-quality claim is permitted without a reviewed corpus.
