# FORMA local-AI benchmark harness

**Status:** Initial deterministic harness implemented in test sources; no runtime/model benchmark has been executed  
**Scope:** Offline fixture validation, score validation, and reproducible measurement aggregation  
**Related:** [Runtime evaluation plan](18-local-ai-runtime-evaluation-plan.md), [benchmark corpus and scoring rubric](20-local-ai-benchmark-corpus-and-scoring.md), [runtime prototype ADR](19-adr-local-ai-runtime-prototype.md)

## What is implemented

The initial harness is deliberately test-only. It adds no production application code, native runtime, model weights, permissions, network access, external dependencies, or user-facing AI capability.

- 25 synthetic fixtures: five each for rewrite, summary, grounded Q&A, formula help, and structured output.
- An explicitly unanswerable grounded-Q&A fixture to test abstention.
- Bounded fixture identifiers, prompts, reference context, and expected evidence.
- Five independent 0–4 quality dimensions: factual preservation, groundedness, task completion, output validity, and safe failure.
- Two or more non-PII reviewer aliases per measured observation.
- Measurement records bound to one fixture, runtime revision, model revision, device alias, repetition, elapsed time, and peak memory.
- A summary aggregator that requires at least five unique measured repetitions and refuses to mix fixture, runtime, model, or device identities.
- Median, minimum, maximum and per-dimension mean/minimum/maximum. Quality dimensions remain separate so a severe safety or factual failure cannot disappear inside one overall average.

The starter fixtures are compact and synthetic. They validate the harness and support an initial smoke benchmark; they do not replace the planned longer-context report fixtures, OCR ground truth, retrieval corpus, independent reviewer adjudication, or physical-device workload.

## Run the harness

From the repository root:

```bash
./gradlew --no-daemon --dependency-verification strict testDebugUnitTest
```

The `LocalAiBenchmarkTest` suite validates fixture counts and IDs, score boundaries, non-negative metrics, reviewer requirements, repetition requirements, mixed-device/model rejection, median/range calculations, and large-Long arithmetic.

## Integration boundary

The harness does not execute model inference. A later prototype must adapt the selected runtime behind a FORMA-owned interface and emit `BenchmarkObservation` records only after a real inference run. Runtime/model revisions must be immutable identifiers; device aliases must identify exact recorded hardware without containing owner or account information.

Do not put prompts, generated content, private document text, file paths, user identifiers, or credentials in benchmark logs. Use only the synthetic fixture pack. Raw output retention requires a bounded, documented test-artifact policy before being enabled.

## Outstanding benchmark work

1. Expand summary fixtures to longer 2–3 page synthetic reports and add positive/negative controls for each task.
2. Add reviewed structured-output validation and task-specific correctness checks; expected-evidence strings alone are not an automatic quality oracle.
3. Add OCR ground-truth fixtures and retrieval metrics as separate specialist-model tracks.
4. Implement the isolated llama.cpp prototype and, if target-device evidence justifies it, the LiteRT-LM comparison adapter.
5. Record exact Samsung Galaxy A33/A07 SKU, SoC, RAM, Android build, ABI and free storage before device measurements.
6. Capture cold/warm load, time to first token, throughput, memory, battery, thermal state, cancellation, process death, low storage and offline/network-isolation evidence.
7. Do not select or redistribute a model until exact artifact provenance, digest, tokenizer/template and licence review are complete.

No benchmark result, model-quality claim, device compatibility claim, or production-runtime approval is implied by the existence of this harness.
