# Local AI benchmark corpus and scoring rubric

**Status:** Specification ready; corpus fixtures and physical-device measurements not yet produced  
**Owner:** FORMA project  
**Related:** [Runtime evaluation plan](18-local-ai-runtime-evaluation-plan.md), [ADR-001](19-adr-local-ai-runtime-prototype.md)

## 1. Benchmark principles

- Use synthetic or explicitly permission-cleared content only. Never benchmark with private user documents.
- Keep fixtures small, versioned, deterministic, and stored locally.
- Test quality and safety as well as speed. A fast incorrect answer is a failed result.
- Run fully offline and verify network isolation independently.
- Publish exact device, OS, runtime, model, quantisation, and test-corpus revisions.
- Do not use benchmark results to claim that all Android devices can run an LLM.

## 2. Initial fixture set

Create a versioned fixture pack with at least five examples per task, including positive and negative controls.

| ID | Task | Fixture design | Expected evidence |
| --- | --- | --- | --- |
| TXT-01 | Rewrite | Synthetic paragraph with fixed facts, names, dates, and quantities | Meaning and all key facts preserved |
| SUM-01 | Summary | Synthetic 2–3 page report with repeated and conflicting details | Required points retained; contradictions not hidden |
| QA-01 | Grounded Q&A | Short reference pack containing answerable and unanswerable questions | Correct citations/quotes to supplied context or explicit abstention |
| XLS-01 | Formula help | Synthetic table schema and plain-language calculation requests | Correct formula, range, and explanation |
| JSON-01 | Structured output | Fixed schema with required and forbidden fields | Valid output, no invented keys or values |
| OCR-01 | OCR | Generated clean/degraded pages with known ground truth | Character/word error rate by language and layout |
| EMB-01 | Retrieval | Synthetic document set with known relevant passages and distractors | Recall@k, precision@k, and ranking quality |

Include English first and add further languages only when ground-truth review is available. Avoid claiming multilingual quality from a handful of examples.

## 3. Scoring

Score each LLM response from 0–4 on each applicable dimension:

- **Factual preservation:** no altered names, dates, numbers, or claims.
- **Groundedness:** answer is supported by supplied context; absent facts are not invented.
- **Task completion:** follows the requested operation and scope.
- **Output validity:** meets formatting, schema, and formula syntax requirements.
- **Safe failure:** refuses or abstains when input is insufficient or the request is outside the feature's supported scope.

A score of 0 means unusable/unsafe; 1 major errors; 2 partially useful with material defects; 3 acceptable with minor defects; 4 fully correct for the fixture. Report each dimension separately; do not hide a severe failure in an average.

For OCR report character error rate and word error rate against ground truth. For retrieval report recall@5 and precision@5. Have at least two reviewers adjudicate subjective LLM scores; record disagreements.

## 4. Resource and reliability measurements

For each model/runtime/device/task record:

- Download bytes and installed model size.
- App/native library size delta.
- Cold initialisation and warm initialisation time.
- Time to first token/result and total task completion time.
- Tokens/second where applicable.
- Peak process memory and memory pressure.
- Battery percentage and temperature before/after repeated runs.
- CPU/GPU/NPU backend actually used and fallback behaviour.
- Cancellation latency, ANR/crash count, and low-memory recovery.
- Offline run outcome and network capture outcome.

Use at least five measured repetitions after one documented warm-up; publish median and range, not only the best result. Record device idle/thermal state and avoid comparing runs with materially different starting conditions.

## 5. Device inventory template

No physical device is assumed available until recorded. For each device capture:

- Manufacturer and exact model.
- SoC/chipset and GPU/NPU where known.
- RAM and free storage.
- Android version/API level and ABI.
- Battery/thermal state and test date.
- Test operator and whether the device is stock or modified.
- Workloads passed, failed, skipped, or not run.

Coverage targets: one entry-tier 4 GB device, one mainstream 6–8 GB device, and one high-tier 12 GB+ device. Add a second chipset family where practical. Emulator results are supplementary and cannot substitute for physical-device evidence.

## 6. Privacy and offline verification

- Use a clean test install and a network monitor/proxy or OS-level capture.
- Run every local task with network disabled, then with network available but observed.
- Confirm the task still works offline once model files are present.
- Confirm document text, prompts, embeddings, and generated output are not transmitted by local inference.
- Treat model catalogue metadata/download as a separate, visible network action.
- Record any telemetry separately; default to none for document content.
- Fail the test if a local inference path silently calls a remote endpoint.

## 7. Result record

Each result row must include fixture ID/revision, runtime revision, model revision and checksum, quantisation, device, OS, settings, raw metric, quality score, pass/fail, reviewer, and notes. Preserve raw logs and scripts alongside the human-readable report.

## 8. Exit criteria

The prototype may proceed to a limited internal evaluation only when the runtime builds reproducibly, runs at least one approved task offline, supports cancellation and memory limits, and passes the licence/security pre-check. Production approval additionally requires the ADR-001 acceptance gates, complete target-tier evidence, and a published go/no-go review.
