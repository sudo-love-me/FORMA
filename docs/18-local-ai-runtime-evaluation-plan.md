# Local AI Runtime and Model Evaluation Plan

**Status:** Evaluation framework; no runtime or model selected  
**Owner:** FORMA project  
**Scope:** Android-first, with replaceable interfaces for future desktop targets

## 1. Purpose

Select suitable on-device inference components using repeatable evidence rather than brand preference. Compare language-model runtimes separately from specialist-model runtimes: they solve different problems and may both be used behind FORMA-owned interfaces.

No candidate becomes an approved dependency until its technical, security, maintenance, packaging, and licence reviews are complete.

## 2. Candidate landscape

| Candidate | Primary evaluation role | Strengths to test | Risks and questions |
| --- | --- | --- | --- |
| llama.cpp | Local language-model inference | Android native build path; quantised GGUF model ecosystem; CPU and selected accelerator backends | Native integration and ABI maintenance; GPU/NPU availability varies; memory and thermal costs; model-specific compatibility |
| Google AI Edge / LiteRT-LM | Android on-device ML and LLM orchestration | Android/Kotlin-oriented integration; accelerator options; broader edge deployment direction | Model and accelerator compatibility; runtime packaging; device/vendor variation; dependency and distribution terms |
| ONNX Runtime Mobile | Specialist models and compatible exported models | Android package; CPU, XNNPACK and Android acceleration-provider options | Model conversion/operator support; provider partitioning can reduce performance; not a like-for-like LLM runtime comparison in every workflow |

These are candidates, not approved dependencies. The initial comparison should benchmark llama.cpp and LiteRT-LM for language-model tasks, and ONNX Runtime for suitable specialist models. Do not force all tasks into one runtime.

## 3. Evidence sources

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

Use a fixed, versioned, locally stored test corpus containing synthetic or permission-cleared material. Do not use private user documents as benchmark data.

### Language-model tasks
- Rewrite a short paragraph while preserving meaning and key facts.
- Summarise a multi-page sample and identify unsupported claims.
- Answer questions using supplied context and abstain when the answer is absent.
- Suggest a spreadsheet formula from a plain-language request.
- Follow structured output constraints without inventing fields.

### Specialist tasks
- OCR on clean and degraded scans, multiple scripts, and varied page layouts.
- Text embedding and semantic retrieval over a fixed document set.
- Image classification or document-layout task only where a real FORMA feature requires it.

Score task quality with a documented rubric and human review. Measure factual preservation, groundedness, language coverage, format validity, and failure behaviour—not just speed.

## 6. Measurements

For every runtime, model, device, and task, capture:
- App and native library size contribution.
- Model download size and installed storage footprint.
- Cold initialisation time and warm start time.
- Time to first useful result/token and total completion time.
- Throughput where meaningful.
- Peak resident memory and memory pressure.
- Battery impact and device temperature before/during/after.
- Accelerator used, fallback behaviour, and any CPU/GPU/NPU partitioning.
- Cancellation responsiveness, crash rate, and repeatability.
- Output quality against the fixed task rubric.
- Offline behaviour and proof that document content is not transmitted.

Run each case multiple times under documented conditions. Publish raw results, device details, runtime/model versions, test scripts, and known limitations. Avoid presenting a single best run as representative.

## 7. Decision gates

A candidate may proceed only if it:
1. Supports the target Android versions and required ABIs.
2. Has a maintained, reproducible build and a credible security-update path.
3. Meets the feature's quality threshold on the fixed corpus.
4. Meets memory, latency, battery, thermal, and package-size budgets on target devices.
5. Fails safely under low memory, cancellation, malformed input, and unsupported hardware.
6. Can operate fully offline for local tasks.
7. Has a compatible licence and acceptable redistribution, attribution, and notice obligations.
8. Can be isolated behind a FORMA-owned adapter so it can be replaced.

Suggested initial product guardrails (to validate and adjust after baseline measurements):
- No mandatory model in the base APK.
- No model initialisation at app launch.
- No unbounded inference on the UI thread.
- Entry-tier devices must retain useful non-LLM alternatives.
- A local task must not trigger network access for inference.
- Any model download is opt-in, integrity-checked, cancellable, and removable.

## 8. Model selection and open-source policy

For each model candidate, record exact name, publisher, immutable version/revision, source URL, checksum, architecture, parameter count where published, quantisation, file size, context limit, supported languages, intended task, training-data information availability, licence text, and redistribution conditions.

Do not label a model open source solely because weights can be downloaded. Assess it against the Open Source AI Definition and record whether it is open source, open weights under a separate licence, or restricted. Review the model, tokenizer, adapters, quantisation artefacts, datasets, and runtime dependencies independently.

Do not redistribute model weights until legal review approves the exact artefact and delivery method. Prefer an in-app catalogue of metadata and user-initiated downloads from authoritative sources over bundling weights.

## 9. Proposed evaluation sequence

**E0 — Harness and baseline:** define corpus, rubric, device inventory, measurement method, and offline network verification.

**E1 — Specialist inference:** test ONNX Runtime on one or more actual specialist tasks, comparing CPU/XNNPACK and available Android acceleration paths.

**E2 — LLM runtime comparison:** run the same suitable model or comparable model variants through llama.cpp and LiteRT-LM where formats and supported operations allow. Document when a perfectly matched comparison is not possible.

**E3 — Model shortlist:** shortlist models only after licence and provenance review; compare quality/resource trade-offs rather than parameter count alone.

**E4 — Architecture decision:** publish results and an ADR selecting runtime(s) per task, or record that evidence is insufficient and continue evaluation.

**E5 — Prototype:** only after approval, create an isolated proof of concept that is not yet a production dependency. Test removal, offline operation, cancellation, and resource handling.

## 10. Required outputs

- Device inventory and coverage gaps.
- Versioned benchmark corpus and scoring rubric.
- Runtime comparison results with raw measurements.
- Model candidate register with licence/provenance records.
- Threat-model update and data-flow diagram.
- Architecture Decision Record with alternatives, evidence, trade-offs, and revisit triggers.
- Explicit go/no-go recommendation for a limited prototype.

## 11. Non-goals

This plan does not select a model, promise that every Android phone can run an LLM, approve cloud processing, add runtime dependencies to the app, or claim any AI feature is implemented.
