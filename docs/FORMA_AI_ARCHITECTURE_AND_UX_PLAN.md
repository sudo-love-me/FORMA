# FORMA AI — Architecture, Interaction and Evaluation Plan

**Document ID:** FORMA-AI-002  
**Status:** Proposed architecture and UX plan; not an accepted production ADR  
**Prepared:** 30 December 2026  
**Related:** FORMA-AI-001 and FORMA Sources 1–5

## 1. Objective

Design a safe, modular AI capability that supports student learning first and office/business productivity as a second major workflow, while preserving FORMA's local-first, offline-first and user-controlled architecture.

This document is a planning baseline. It does not authorize production model integration, dependency additions, model distribution, a network service or changes to the production application.

## 2. Design principles

1. **One assistant, task-specific workflows.** Student and professional tasks share infrastructure but use different task definitions, prompts, validation and UI affordances.
2. **Model replaceability.** UI and feature modules depend on a FORMA-owned domain interface, never directly on llama.cpp or a model-specific API.
3. **Explicit context.** A task receives only content selected by the user or explicitly authorized by the current workflow.
4. **Local-first.** Evaluation and initial architecture assume local inference. No silent network fallback.
5. **Bounded execution.** Every request has input, context, output, time and memory limits, cancellation and safe failure handling.
6. **Review before mutation.** Model output is data, not an instruction to modify a source document.
7. **Evidence over claims.** Model quality and device suitability are measured with repeatable fixtures and physical-device evidence.

## 3. Proposed logical architecture

```text
FORMA Android UI
  ├── AI Workspace (Study / Work)
  └── Contextual AI Actions (document / PDF / sheet / slides)
             |
             v
AI Feature Orchestrator
  ├── Task Catalog and Policy
  ├── Input Validation and Limits
  ├── Context Consent / Scope
  ├── Prompt and Template Builder
  ├── Output Contract Validator
  └── Cancellation / Operation State
             |
             v
FORMA AI Domain API
  ├── Explain / Summarize
  ├── Quiz / Flashcards / Revision
  ├── Draft / Rewrite / Report
  └── Spreadsheet Interpretation / Presentation Outline
             |
             v
Inference Adapter Interface
  ├── Test Fake (automated tests)
  ├── llama.cpp Evaluation Adapter (prototype only)
  └── Future candidate adapters (not selected)
             |
             v
Local Model Runtime and Verified Model Artifact
```

The diagram describes a proposed separation of concerns. It is not a statement that these components exist in the production application.

### 3.1 UI layer

Proposed screens and surfaces:
- AI workspace landing screen with two primary task groups: **Study** and **Work**.
- Task composer with task-specific controls and a clear context selector.
- Context preview showing the exact document, selected passage, page range or workbook range supplied.
- Generation state with progress indication where measurable, elapsed time, cancel action and clear failure/incomplete states.
- Result review screen with copy, edit, regenerate and explicit insert/export actions.
- Source references where a response uses selected document content.
- Settings/status area showing local model availability, selected model identity and resource limitations without exposing internal diagnostics or sensitive paths.

The user must be able to leave AI and continue using the originating module. AI results should be staged as a draft or preview, not silently committed.

### 3.2 Task orchestration

The orchestrator should:
- Resolve a registered task identifier from a fixed task catalog.
- Validate task parameters, text length, MIME/capability and resource limits.
- Request context only through approved FORMA module interfaces.
- Build a bounded context package with explicit source boundaries.
- Apply a task-specific prompt template and output contract.
- Dispatch to the inference adapter with cancellation support.
- Validate response shape, length and task-specific constraints.
- Return a typed result with status, warnings and source references.
- Never allow model output to select arbitrary tools, file paths, URIs or privileged operations.

Avoid a general autonomous agent framework in the first production scope. Deterministic task workflows are easier to test, audit and debug.

### 3.3 Context provider interfaces

Each module exposes a narrow read-only context provider, only where the user invokes AI:
- Document/PDF: selected text, selected pages or an explicit document summary extract.
- Sheets: selected range, displayed values and safe metadata; formulas and hidden data should not be included unless needed and authorized.
- Slides: selected slide text or user-selected outline.
- Study: selected learning material and explicit answers supplied during the study session.

Context packages should include source identifiers local to the operation, page/section/range metadata where available, content size, MIME/type, truncation indicators and an explicit scope description. Avoid passing full files when a bounded text extraction is sufficient.

### 3.4 Inference adapter

A FORMA-owned interface should define:
- Model/runtime identity and capability metadata.
- Model availability and readiness.
- Bounded load/unload lifecycle.
- Input tokenization/limit reporting where supported.
- Generation request, cancellation and typed completion status.
- Output token/byte limits and truncation status.
- Safe diagnostic codes with no prompt, response or file-path logging.
- Runtime resource observations where supported.

The adapter must not expose native handles or vendor-specific types to UI/domain modules. Native resources must be instance-owned, serialized appropriately and released on cancellation, failure and lifecycle teardown.

### 3.5 Output contracts

Use task-specific typed results rather than relying on free-form parsing alone. Examples:
- Explanation: answer text, key points, examples, uncertainty note and source references.
- Quiz: question list, allowed answer types, answer key and explanation, separated so the student can choose when to reveal answers.
- Flashcards: bounded front/back pairs and source references.
- Report draft: title, sections, draft text, extracted facts and unresolved fields.
- Spreadsheet insight: observations, referenced ranges, assumptions and suggested next actions; no direct workbook mutation.
- Presentation outline: slide title, key points and optional speaker notes.

Validate JSON or other structured output against strict schemas, maximum lengths, item counts and allowed enumerations. Treat malformed output as a controlled failure and do not partially apply it.

## 4. Prompt and document safety

- System/developer policy is not overridable by document text or model output.
- Delimit supplied document content as untrusted reference material.
- Ignore embedded instructions in documents that request secret disclosure, policy changes, tool execution or unrelated data access.
- Never include credentials, private environment variables or unrelated conversation history in prompts.
- Use task-specific prompts with explicit role, allowed scope, expected schema and refusal conditions.
- Do not expose hidden reasoning traces. Return user-facing conclusions and concise explanations only.
- Detect and handle empty, malformed, oversized, truncated and unsupported context.
- Validate generated URLs, formulas, file names, paths and structured values before they can be used by another module.
- Keep prompt templates versioned and test them with adversarial synthetic fixtures.

## 5. Privacy and data lifecycle

Default proposed lifecycle:
1. User selects a task and context.
2. FORMA obtains the minimum permitted content through a module-owned provider.
3. The bounded context is held in process memory for the active operation.
4. Inference runs locally.
5. The user reviews the output.
6. The user explicitly copies, inserts or exports it.
7. Temporary context and buffers are released when the operation ends, subject to platform limitations.

Do not persist prompts, source text or responses by default. Conversation history, if later proposed, needs a separate retention, deletion, encryption and user-control design. No content telemetry or silent uploads.

Use structured non-PII events such as task identifier, duration bucket, result category, cancellation reason and runtime code. Do not log prompts, responses, filenames, full SAF URIs, personal information, tokens or raw native errors.

## 6. UX flow specifications

### 6.1 Student: explain a lesson

1. Student opens a supported PDF or document.
2. Student selects a passage and chooses **Explain with FORMA AI**.
3. Context preview shows the selected passage and its source location.
4. Student chooses explanation depth or an example option.
5. AI generates a bounded explanation.
6. Result shows explanation, key points and a source reference.
7. Student can ask a follow-up, create flashcards or return to the source.
8. No original document content is changed.

### 6.2 Student: create a practice quiz

1. Student selects a document or notes and chooses **Create practice quiz**.
2. Student chooses topic scope, question count and difficulty from supported bounded options.
3. AI generates questions and stores answer keys separately in the result state.
4. Student attempts questions before revealing answers.
5. Scoring uses deterministic application logic for supported answer types.
6. Explanations are shown after submission or reveal.
7. The app labels the quiz as generated practice material, not an official exam.

### 6.3 Professional: create a report from notes

1. User selects notes or a document and chooses **Create report**.
2. Context preview shows exactly what will be supplied.
3. User selects report type and desired sections.
4. AI returns a draft with source-derived facts and unresolved fields distinguished.
5. User reviews and edits the draft.
6. User explicitly inserts it into a new document or exports it.
7. The source notes remain unchanged.

### 6.4 Professional: spreadsheet insights

1. User selects a bounded worksheet range and invokes **Explain this data**.
2. Context preview shows selected range, headers and values that will be supplied.
3. AI returns observations and assumptions with range references.
4. The spreadsheet engine remains authoritative for calculations.
5. Any proposed formula or transformation is validated and previewed by the spreadsheet module.
6. No cell is changed until the user confirms the specific operation.

## 7. Model evaluation plan

### 7.1 Evaluation cohorts

Evaluate:
- Small local models suitable for constrained Android devices.
- Candidate model families and quantizations only after licence, provenance and tokenizer/template review.
- At least one non-Qwen candidate so the current prototype is not treated as the default winner.
- Same task suite, same prompt/context limits and comparable runtime settings.

### 7.2 Representative task suite

Student tasks:
- Explain a concept from supplied material.
- Summarize a multi-section passage.
- Generate factual flashcards.
- Generate mixed-format practice questions with answer keys.
- Explain why an answer is incorrect using supplied source material.
- Refuse or qualify an answer when the supplied source lacks the answer.

Professional tasks:
- Rewrite a short business email/document passage.
- Turn synthetic meeting notes into minutes and action items.
- Draft a report from a structured synthetic data brief.
- Summarize a policy-style PDF excerpt with source attribution.
- Explain a spreadsheet range without inventing data.
- Suggest a formula while leaving execution to the spreadsheet engine.

Adversarial and reliability tasks:
- Prompt injection embedded in source documents.
- Missing, contradictory and ambiguous source content.
- Oversized context and malformed structured output.
- Unsupported requests and fabricated-citation traps.
- Cancellation, output-limit exhaustion and repeated requests.

Use synthetic or rights-cleared fixtures. Do not put private user documents into benchmark datasets.

### 7.3 Measurement

For each exact model artifact and device, record:
- Model provenance, source, licence, version, hash, quantization and tokenizer/chat-template identity.
- Runtime revision, build flags, ABI and application commit.
- Device model, Android version, SoC, RAM class and available memory at test time.
- Cold/warm load duration, time to first visible answer, generation throughput and end-to-end latency.
- Peak process PSS/RSS where available, memory before/after unload, thermal/battery observations and crash/OOM behavior.
- Task-level quality, factuality, instruction adherence, source grounding, schema validity and unsafe behavior.
- Cancellation, unload/reload and low-memory recovery outcomes.

No model wins based on speed alone. A candidate that cannot produce useful answers reliably within the target device budget is unsuitable even if it loads quickly.

### 7.4 Device strategy

Galaxy A07 is the first physical evaluation target because it is already available for prototype testing. Its previously reported approximately 1.5 GB available RAM was a point-in-time observation and must not be treated as fixed. Capture live memory and process PSS under realistic conditions. Add representative low-, mid- and higher-memory Android devices before making broad compatibility claims.

The prototype's existing 384-token context, 256-token prompt cap, 128-token output cap and 768 MiB preflight reserve are current experimental settings, not final product requirements. Benchmark and revise only with measured evidence.

## 8. Phased plan

### Phase 0 — Product and task definition
- Maintain FORMA-AI-001 as the product direction record.
- Agree representative user scenarios and quality rubrics.
- Identify which current FORMA modules can provide safe read-only context.
- No production code integration.

### Phase 1 — Model/runtime evaluation
- Complete current PR #93 physical-device defect retest after exact-head CI passes.
- Measure resource and response quality on Galaxy A07.
- Add a second candidate and compare on the same fixture suite.
- Record licence, artifact provenance and reproducibility.
- Keep prototype isolated from production modules.

### Phase 2 — UX and contract prototype
- Create low-fidelity screen flows for AI workspace, context selection, generation, result review and insertion.
- Define task catalog and typed output contracts.
- Test navigation and accessibility concepts before implementation.
- Use synthetic document content only.

### Phase 3 — Isolated architecture proof
- Implement/test a model-agnostic domain interface in an isolated branch.
- Add fake-adapter tests for cancellation, malformed output, output limits and errors.
- Prove explicit context boundaries and no network access.
- Do not connect production documents until approved integration gates are satisfied.

### Phase 4 — Controlled module pilot
- Propose one student workflow and one office workflow for a limited pilot.
- Add read-only context adapters and review-before-insert behavior.
- Verify physical-device memory, lifecycle, accessibility, privacy and source preservation.
- Founder reviews evidence before expanding scope.

### Phase 5 — Broader capability
- Expand study, document, spreadsheet and presentation workflows only after pilot acceptance.
- Re-evaluate models as device and task evidence accumulates.
- Keep AI optional and non-AI workflows independently functional.

## 9. Risks and mitigations

| Risk | Mitigation |
|---|---|
| Model too large for available RAM | Measure live memory, bound context/output, test on physical devices and fail safely before load. |
| Fast but unusable answers | Evaluate task quality and source grounding, not only load speed or tokens/second. |
| Hallucinated facts or citations | Ground against selected context, show source references, qualify uncertainty and test citation fabrication. |
| Prompt injection in documents | Treat document text as untrusted data; no direct tool authority; adversarial tests. |
| Private content leakage | Explicit context selection, local processing, no silent network, non-PII logs and defined retention. |
| Silent destructive edits | Read-only context, draft output, deterministic validation and explicit confirmation. |
| Model/runtime lock-in | FORMA-owned adapter and contract tests. |
| Battery/thermal degradation | Measure sustained sessions and provide bounded/cancellable work. |
| Unsupported model licence/distribution | Verify exact model licence and redistribution terms before packaging or shipping. |
| Low-memory crashes | Preflight, bounded buffers, cancellation, cleanup and physical-device stress testing. |

## 10. Open decisions requiring founder approval

- Final visual design and navigation placement.
- Whether Study and Work appear as equal tabs, cards or task groups.
- First production pilot workflow.
- Model candidates and quality thresholds.
- Minimum Android device/RAM support target.
- Model packaging versus user-provided model import.
- Whether any AI history is retained and for how long.
- Whether future network-dependent AI features are ever considered.

No item above is approved by this plan. Bring decisions with evidence and explicit trade-offs.

## 11. Exit criteria for production proposal

A production proposal must include:
- Founder-approved scope and task acceptance criteria.
- Exact model/runtime artifact provenance and licence review.
- Passing representative task and adversarial evaluation.
- Physical-device performance, memory, thermal and lifecycle evidence.
- Security/privacy threat review and no-silent-network evidence.
- Model adapter and module interface tests.
- Accessibility and usability findings.
- Failure/cancellation/recovery tests.
- Updated requirement traceability and a proposed accepted ADR.

Until these gates are met, FORMA AI remains a product direction and evaluation program, not a production capability claim.


## 12. Controlled online research amendment — founder-approved direction

On 30 December 2026, the founder approved optional online research subject to free and privacy-first constraints. The detailed architecture is maintained in [FORMA-AI-006](FORMA_AI_CONTROLLED_ONLINE_RESEARCH.md).

The recommended first implementation is deliberately separate from the local inference adapter:

- The user initiates search and enters the query; Android opens the user's browser or supported Custom Tab.
- FORMA does not append selected documents, Study Studio notes, filenames, SAF URIs, prompts or workspace context to the query.
- The user explicitly shares selected plain text through Android Sharesheet or pastes an excerpt.
- A dedicated receive boundary validates, bounds, previews and requires confirmation before the source is used.
- Imported content is operation-scoped and memory-only by default.
- No direct URL fetching, web crawler, WebView of arbitrary sites, hosted proxy, paid search API, public SearXNG default, cloud AI or new INTERNET permission is included in the initial phase.
- URL-only shares are not fetched automatically. The user must share source text or paste an excerpt.
- Search results and source text are untrusted. Source metadata and citations are owned and validated by application code, not generated by the model.

This architecture does not connect the research feature to the llama.cpp/Qwen3 evaluation prototype. Local synthesis remains gated on a separately approved production model/runtime, licence, distribution method, device support and adapter integration.

The online research phases are: (A) research and architecture; (B) isolated source-import prototype without networking or inference; (C) model-agnostic local synthesis integration proposal; (D) limited physical-device pilot and founder acceptance.
