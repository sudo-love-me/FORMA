# FORMA local model shortlist and device evaluation

**Research date:** 2026-12-29  
**Status:** Engineering research and test planning only; no production model approved.  
**Related decisions:** [ADR-001](19-adr-local-ai-runtime-prototype.md), [runtime evaluation plan](18-local-ai-runtime-evaluation-plan.md), [benchmark corpus and scoring](20-local-ai-benchmark-corpus-and-scoring.md), [llama.cpp prototype audit](23-llama-android-prototype-audit.md).

## 1. Decision boundary

Qwen3 0.6B Q4_K_M is the current baseline because it is already pinned as a CI-only fixture and exercises the actual llama.cpp Android inference path. It was chosen for a small, reproducible integration test, not because it has been proven to be the best FORMA model.

The approved architecture decision selects llama.cpp only for the first isolated LLM prototype. LiteRT-LM remains a runtime challenger. No model, production runtime, model download mechanism, bundled weights, or user-facing AI feature is approved. This document does not change those decisions.

## 2. Research shortlist

| Candidate | Current evidence | Fit hypothesis | Decision for this evaluation |
|---|---|---|---|
| Qwen3 0.6B Instruct / Q4_K_M | Official Qwen GGUF repository declares Apache-2.0. The CI fixture is pinned to repository revision `8e42d41f70cb6c571f58c3f31bd9287b372d97cc`, SHA-256 `b0638f08417a2d3c8652760462eb5407c6e30173cf9608ad0820757a281eea0e`, 397 MB (Hugging Face's displayed file size). Model card reports 0.6B parameters and multilingual support. | Small baseline; likely the least demanding initial test among this shortlist. Quality may be inadequate for complex document reasoning. | **Baseline only.** Use same pinned artifact for A07 physical test. No production approval. |
| SmolLM2 1.7B Instruct / Q4_K_M | Hugging Face model repository declares Apache-2.0; published Q4_K_M quantizations are about 1.06 GB. Exact immutable revision and checksum for the intended GGUF must be captured before test. | Stronger-capacity challenger with a larger memory/storage cost. Language/task coverage must be validated against FORMA's actual English/Filipino and document workflows; do not assume Qwen3-equivalent multilingual performance. | **Conditional challenger.** Test only after pinning exact artifact and only if the device's live memory preflight and free storage permit it. |
| Qwen3 1.7B / Q4_K_M | Official Qwen GGUF repository declares Apache-2.0, but the official repository search result exposes Q8_0; Q4_K_M copies around 1.28 GB are third-party conversions. | Same model family may improve capability while preserving broad language coverage, but the available Q4 artifact introduces conversion provenance and memory questions. | **Defer.** Do not use a third-party quantized file until exact source revision, conversion process, checksum and notices are reviewed. Not an A07 first challenger. |
| LFM2 1.2B / Q4_K_M | Liquid AI describes LFM2 as designed for edge/on-device deployment. A published GGUF lists Q4_K_M around 731 MB. The listed model licence is LFM1.0, not Apache-2.0. | Potentially attractive size/edge-efficiency challenger. | **Watchlist only.** Verify licence terms and confirm architecture support in the exact pinned llama.cpp revision before any test. Do not assume GGUF alone guarantees runtime compatibility. |

Research links:
- Qwen3 0.6B GGUF: https://huggingface.co/Qwen/Qwen3-0.6B-GGUF
- Qwen3 0.6B model card: https://huggingface.co/Qwen/Qwen3-0.6B
- SmolLM2 1.7B Instruct GGUF: https://huggingface.co/HuggingFaceTB/SmolLM2-1.7B-Instruct-GGUF
- Qwen3 1.7B official GGUF: https://huggingface.co/Qwen/Qwen3-1.7B-GGUF
- LFM2 1.2B GGUF: https://huggingface.co/LiquidAI/LFM2-1.2B-GGUF

These are discovery references, not immutable artefact approvals. A repository's model-card licence is not by itself sufficient to clear a particular quantization, tokenizer, conversion, redistribution or delivery method. For each tested artifact, record exact publisher, repository revision, filename, byte size, SHA-256, architecture, quantization, model and tokenizer licence/notice, conversion provenance, and redistribution status. Do not put model weights in the APK or repository.

## 3. A07 constraints and evaluation order

The supplied Galaxy A07 inventory is:
- Model: `SM-A075F/DS`
- Android: 17; One UI: 9.0
- Installed RAM: 4 GB
- Reported RAM use at time of report: 60%

The device OS version is above the prototype minSdk 33. Exact API level, SoC, ABI, free storage and live available memory are still required. The reported 60% usage is a point-in-time UI reading, not a reliable estimate of memory available to the inference process.

The current prototype memory preflight requires model file size plus 512 MiB of available-memory headroom. This is advisory, not an OOM guarantee. Do not bypass or weaken it for a larger model.

Evaluation order:
1. Qwen3 0.6B Q4_K_M baseline, using the exact CI artifact hash.
2. SmolLM2 1.7B Q4_K_M only after immutable artifact/checksum review and only when the live preflight passes with margin.
3. Defer larger Qwen3 1.7B and LFM2 until their artifact/runtime/licence gates are resolved and A33 results provide a suitable device tier.

If a candidate fails the memory preflight, record it as **not run — insufficient headroom**. Do not force-load it. Record a failed load separately from an unrun test.

## 4. Fixed workload and scoring

Use the existing FORMA benchmark specification and harness rather than inventing a new score:
- Rewrite with fact preservation.
- Summary with conflict/contradiction handling.
- Grounded Q&A including an unanswerable negative control and abstention.
- Spreadsheet formula help.
- Structured output with schema validity.

The benchmark harness is currently proposed in draft PR #92; it is not merged into `main`. Do not claim the harness is production-integrated or that model comparisons have already run.

Use the same fixture revision, prompt, generation settings and output-token cap across models. Preserve the five separate 0–4 quality dimensions: factual preservation, groundedness, task completion, output validity and safe failure. Do not hide a severe failure in an average. Use at least two non-PII reviewer aliases and five measured repetitions after one documented warm-up.

For each model/device/task record:
- Exact model artifact revision, SHA-256, quantization and byte size.
- Runtime commit, native build settings, ABI and CPU thread count.
- Device model, SoC, RAM, Android/API version, free storage and starting available memory.
- Cold load time, time-to-first-token, generated tokens/second and total completion time.
- Peak process PSS/RSS and memory-pressure/OOM events.
- Battery/thermal state before and after repeated runs.
- Cancellation latency, crash/ANR count, unload/reload outcome and failure recovery.
- Quality scores by dimension, reviewer aliases and fixture IDs.
- Airplane-mode/offline result and independent confirmation that no network transfer occurred.

Report median and range across repeated measurements. Do not compare measurements taken under materially different memory, battery or thermal conditions.

## 5. Physical-device procedure

For the A07 baseline:
1. Record exact API level, ABI, SoC, free internal storage and starting battery/thermal state.
2. Use the separately licensed, checksum-pinned Qwen3 0.6B fixture. Verify SHA-256 before import; do not rely on filename alone.
3. Install the standalone prototype APK from the exact successful Android CI run. Do not install or modify the production FORMA app for this test.
4. Import the GGUF using the system document picker and wait for metadata validation/staging to finish.
5. Enable airplane mode after the model is staged. Load the model explicitly and run the fixed short baseline prompt.
6. Record response streaming, cold-load time, time-to-first-token, throughput and peak process memory.
7. Test cancellation during generation, unload/reload, background/foreground interruption and repeated runs. Confirm safe recovery without app crash or stale engine state.
8. Record low-memory and insufficient-storage behavior only under safe, non-destructive conditions. Do not force-load when preflight rejects the model.
9. Repeat with network available only as a separate observation; verify the local inference path still makes no content transfer.
10. Record actual results, not just screenshots or subjective impressions.

Do not clear app data, delete user files, root the device, disable Android memory management, or change production app settings to force a pass. Keep prompts synthetic and do not use private documents.

## 6. Exit criteria

A model remains a candidate only if it passes:
- Exact artifact provenance, integrity, licence and redistribution review.
- Import and native load without parser or lifecycle failures.
- Offline generation with bounded prompt/output and correct chat template.
- Benchmark quality thresholds on the fixed corpus, including safe abstention.
- Repeated cancellation, unload/reload and lifecycle recovery.
- Device-specific memory, latency, thermal and battery budgets.
- A07 entry-tier suitability or a clearly documented higher-tier-only designation.

A production recommendation requires results on both A07 and A33, model-by-model legal/provenance review, a security/threat-model update, and an explicit founder decision. A model may be tiered or omitted; FORMA must retain useful non-AI workflows on devices where local inference is unsuitable.

## 7. Current outcome

No candidate has yet been benchmarked on a physical phone. The only end-to-end inference evidence is the CI x86_64 emulator smoke for Qwen3 0.6B. The A07 is inventoried partially; SoC, ABI, API level, free storage and all performance results remain pending. No production model/runtime is selected.
