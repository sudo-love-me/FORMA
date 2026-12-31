# ADR-001: Select llama.cpp for the first local LLM prototype

**Status:** Accepted for a limited prototype; production dependency approval deferred  
**Date:** 2026-12-25  
**Decision owner:** FORMA project  
**Related:** [Local AI integration architecture](17-ai-integration-architecture.md), [runtime evaluation plan](18-local-ai-runtime-evaluation-plan.md), [benchmark corpus and scoring](20-local-ai-benchmark-corpus-and-scoring.md)

## Context

FORMA is Android-first, but its intended product path includes Windows and Linux. Local intelligence must remain optional, offline-capable, privacy-preserving, replaceable, and compatible with the project's open-source direction. Core editing must never depend on an AI runtime or downloaded model.

A single runtime should not be forced to handle every ML task. LLM inference, OCR, embeddings, and image/document processing have different model formats, resource profiles, and hardware needs.

## Decision

Select **llama.cpp as the primary LLM runtime for FORMA's first isolated prototype**.

Select **ONNX Runtime as the preferred candidate for specialist model tasks** (for example, embeddings or OCR-related models) when a suitable, licence-cleared ONNX model exists. This is a separate evaluation and does not imply that every specialist task must use ONNX.

Keep **Google LiteRT-LM as a challenger**, not the default implementation. Re-open the LLM runtime decision if controlled tests show a material advantage in quality, supported hardware, battery/thermal behaviour, packaging, maintainability, or accessibility on FORMA's target devices.

This is a prototype selection only. It does not authorise a production dependency, bundled model, automatic model download, cloud fallback, or a user-facing AI feature.

## Why this is the best overall starting point

1. **Platform breadth:** upstream publishes Android, Windows, and Linux build/release targets, which aligns with FORMA's planned platform sequence rather than optimising only for Android.
2. **Integration flexibility:** its native C/C++ core can sit behind a FORMA-owned adapter and does not require the product architecture to expose runtime-specific concepts.
3. **Model deployment ecosystem:** the GGUF/quantised model workflow gives the project a practical route to evaluate compact local models, while every individual model still requires separate provenance and licence review.
4. **Permissive runtime licence:** the upstream repository's current LICENSE is MIT. This is compatible in principle with an Apache-2.0 project, subject to preserving notices and reviewing the exact pinned source, build options, and transitive dependencies.
5. **Hardware choice without hardware promises:** CPU execution provides a baseline; accelerator backends can be evaluated per device. FORMA must not promise GPU/NPU acceleration across Android devices.
6. **Replaceability:** a stable FORMA task interface allows a future LiteRT-LM or other implementation to replace the prototype without redesigning module workflows.

The decision is not based on a claim that llama.cpp is faster on every phone. No FORMA benchmark has yet been run on physical devices.

## Alternatives considered

| Candidate | Role in decision | Reason |
| --- | --- | --- |
| llama.cpp | Selected first LLM prototype | Broad Android/Windows/Linux targets, mature native integration path, quantised local model ecosystem, MIT runtime licence |
| LiteRT-LM | Challenger / fallback | Strong Android-oriented Kotlin path and Apache-2.0 repository licence; continue to track its platform and model-format coverage and compare if it offers a material target-device benefit |
| ONNX Runtime | Specialist inference candidate | Strong mobile deployment and execution-provider model; use for appropriate specialist models rather than treating it as the default general LLM runtime |

## Required prototype boundaries

- No runtime in the base APK until packaging and size impact are measured.
- No model bundled in the application.
- No model download or inference at app launch.
- Model acquisition is user-initiated, cancellable, integrity-checked, and removable.
- No document content sent to a network service by a local task.
- No silent cloud fallback; cloud processing remains off by default and requires explicit per-request consent.
- Inference runs off the UI thread, supports cancellation, and has explicit memory limits.
- Entry-tier devices retain useful non-LLM alternatives; no promise that every supported device can run an LLM.
- Runtime and model licences are reviewed separately. MIT runtime licensing does not make any model open source or grant rights to its weights.
- All runtime-specific code stays behind a FORMA-owned adapter.

## Acceptance gates before production approval

1. Reproducible builds for required Android ABIs and a credible Windows/Linux build path.
2. Benchmark comparison using the fixed corpus and scoring rubric in ADR companion document.
3. Physical-device results across entry, mainstream, and high tiers, including memory, latency, battery, heat, and cancellation.
4. Offline verification demonstrating no network transfer of document content during local inference.
5. Model-by-model provenance, licence, redistribution, and Open Source AI Definition assessment.
6. Security review of model loading, file parsing, native boundaries, downloaded artefacts, and update process.
7. Package-size, crash, low-memory, and accessibility review.
8. Published results and an explicit go/no-go decision.

## Revisit triggers

Reconsider the choice if LiteRT-LM or another runtime demonstrates a substantial, repeatable improvement on target devices; if llama.cpp's maintenance, security, ABI, model-format, or licence situation changes; or if desktop platform requirements materially change.

## Evidence and references

- llama.cpp upstream: https://github.com/ggml-org/llama.cpp
- llama.cpp Android build guide: https://github.com/ggml-org/llama.cpp/blob/master/docs/android.md
- llama.cpp upstream release targets: https://github.com/ggml-org/llama.cpp/releases/
- LiteRT-LM upstream and Apache-2.0 licence: https://github.com/google-ai-edge/LiteRT-LM
- ONNX Runtime mobile deployment: https://onnxruntime.ai/docs/tutorials/mobile/
- Open Source AI Definition: https://opensource.org/ai/open-source-ai-definition

Upstream capabilities and licences were checked on the decision date. Pin exact revisions and re-check all notices and transitive dependencies before integrating or distributing binaries.
