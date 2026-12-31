# FORMA AI — Capability and Interface Contracts

**Document ID:** FORMA-AI-004  
**Status:** Proposed technical contract; not an accepted production ADR or implementation authorization  
**Prepared:** 30 December 2026  
**Related:** FORMA-AI-001, FORMA-AI-002, FORMA-AI-003 and FORMA Sources 1–5  
**Scope:** Stable task boundary, typed request/response semantics, context authorization, inference adapter, failure handling and verification requirements.

## 1. Purpose and decision status

This document defines a model-independent contract between FORMA AI workflows, the task orchestrator, approved context providers and a local inference adapter. It is intended to make implementations testable and replaceable without coupling screens or product modules to a particular model or runtime.

This is a proposal. It does not approve a production model, inference runtime, model artifact, distribution method, dependency, cloud service, network permission, production integration or product workflow. Existing llama.cpp/Qwen3 work remains evaluation-only.

The contract implements the direction in AI-001 through AI-009 as proposed requirements: optional AI, student-first learning support, office/business assistance, explicit context, local processing, review before mutation, replaceable adapters, source attribution where available and deterministic spreadsheet calculations.

## 2. Normative boundary rules

The words MUST, MUST NOT, SHOULD and MAY express requirements within this proposed contract.

1. The UI MUST call a FORMA-owned task API; it MUST NOT call a model vendor/runtime API directly.
2. The orchestrator MUST resolve task IDs from a compile-time or otherwise trusted, versioned task catalog. Model output MUST NOT register tasks or alter policy.
3. Every operation MUST have an explicit user-initiated task and an explicit context scope. Context providers MUST return only the selected/authorized content for that operation.
4. The inference adapter MUST be local-only in this contract. Network fallback, cloud inference, telemetry upload and remote retrieval are out of scope and MUST NOT occur.
5. Model input and output MUST be treated as untrusted data. Prompt text, document text, spreadsheet cells, filenames, metadata and model output MUST NOT become executable instructions or privileged actions.
6. Model output MUST be validated before display as structured task data and MUST never directly mutate source documents, workbook cells, files, settings, permissions or application state.
7. Save, insert, export, apply, overwrite or other persistent mutation MUST remain a separate explicit user action handled by the owning FORMA module.
8. Calculations, formula evaluation, totals, sorting semantics and workbook transformations MUST be performed and validated by deterministic module logic. The model may explain observed values or suggest a formula, but is not an arithmetic authority.
9. Cancellation, timeout, resource exhaustion, malformed output and unavailable model states MUST be represented explicitly. A failed or partial generation MUST NOT be reported as success.
10. Diagnostic events MUST exclude prompts, generated content, selected document text, PII, credentials, full local paths and raw provider URIs.

## 3. Stable task catalog

Task identifiers are API identifiers, not user-facing labels. They MUST be stable once published; do not reuse an identifier for a different semantic task. New or materially changed behavior requires a new identifier or a documented contract-version change.

| Task ID | Area | Purpose | Expected result |
|---|---|---|---|
| `study.explain` | Study | Explain user-selected learning material | Explanation with key points, examples where appropriate, uncertainty and available source references |
| `study.summarize` | Study | Summarize selected material | Concise structured summary and source references |
| `study.flashcards.create` | Study | Create revision flashcards | Bounded front/back card list with source references |
| `study.quiz.create` | Study | Generate practice questions | Bounded question set, answer options where applicable, answer key and explanations |
| `study.quiz.review` | Study | Explain a user's submitted practice answers | Per-question feedback grounded in the supplied question/answer context |
| `work.document.draft` | Work | Draft content from a user instruction and optional selected context | Editable draft text and context references |
| `work.document.rewrite` | Work | Rewrite selected content to a stated objective | Revised draft plus concise change description |
| `work.report.outline` | Work | Structure a report from selected context | Ordered outline, evidence gaps and source references |
| `work.meeting.extract` | Work | Organize supplied meeting notes | Decisions, actions, owners/dates only when present, and unresolved items |
| `work.spreadsheet.explain` | Work | Explain a supplied data summary or selected range | Interpretation clearly separated from observed values and deterministic calculations |
| `work.presentation.outline` | Work | Propose a presentation structure from selected context | Ordered slide outline and source references |

The catalog does not imply that every task is in the first release. First-pilot task selection and acceptance criteria remain subject to founder approval. A task MUST fail with `TASK_NOT_SUPPORTED` when not registered or enabled; it MUST NOT be approximated silently by another task.

## 4. Contract versioning

- The public domain contract uses an explicit integer `contractVersion`. Initial proposed version: `1`.
- Task-specific request/response schemas carry their own `schemaVersion`, initially `1`.
- Additive optional fields MAY be introduced compatibly. Renaming/removing fields, changing meaning, widening permissions, changing required context or changing output semantics requires a new major contract version or a new task ID.
- Unknown major versions, unknown task IDs, unknown enum values and unsupported required capabilities MUST fail closed.
- Prompt-template versions and model/runtime identities are diagnostic metadata, not authorization inputs.
- Model identity MUST NOT change task permissions or context scope.

## 5. Common request envelope

The following is an illustrative wire-format contract. It is not a requirement to serialize sensitive content to disk or to use JSON internally.

```json
{
  "contractVersion": 1,
  "operationId": "opaque-random-operation-id",
  "taskId": "study.explain",
  "schemaVersion": 1,
  "userInstruction": "Explain this passage in simpler language.",
  "context": {
    "scope": "user_selected",
    "items": [
      {
        "sourceHandle": "operation-local-handle",
        "kind": "document_excerpt",
        "mediaType": "text/plain",
        "displayLabel": "Selected passage",
        "location": {
          "page": 4,
          "section": null,
          "rangeLabel": "Selected text"
        },
        "content": "User-selected content supplied for this operation.",
        "contentDigest": "optional-integrity-digest"
      }
    ],
    "truncated": false
  },
  "limits": {
    "maxOutputBytes": 12000,
    "deadlineMillis": 45000
  }
}
```

### 5.1 Required validation

Before dispatch, the orchestrator MUST validate:

- Contract and task schema versions are supported.
- `operationId` is opaque, unique among active operations and bounded in length. It MUST NOT encode a username, file name, URI, account identifier or other personal data.
- `taskId` is an exact allow-listed identifier.
- User instruction and each context item are within configured character/byte/token limits. Limits MUST be enforced before expensive tokenization or allocation.
- Context scope is an allowed enum and is bound to the current user action. The caller MUST NOT be able to label arbitrary app-wide content as user-selected.
- Context item count, content bytes, metadata lengths and aggregate context size are bounded.
- Media type and context kind are allow-listed for the selected task.
- Page numbers, ranges and other numeric metadata are positive and within source bounds; arithmetic used to compute ranges MUST be overflow-safe.
- Required context is present. Empty context is accepted only for tasks explicitly designed to operate without source material.
- The request contains no arbitrary file path, filesystem URI, shell command, URL to fetch, tool name, permission request or executable payload.

Suggested limits in examples are placeholders, not approved device-independent values. Actual limits MUST be derived from model/tokenizer capability, measured memory, device class and task-quality tests, then documented per task and runtime. The effective limits MUST be enforced at both orchestration and adapter boundaries.

## 6. Context authorization and provenance

A context provider is a narrow, read-only module interface invoked only after a user action. It MUST NOT independently enumerate storage, inspect recent files, traverse folders, read clipboard contents or request new permissions.

A context item SHOULD carry:

- An operation-local opaque handle, not a raw content URI or absolute path.
- A kind and normalized media type.
- A display label safe for the current screen (not necessarily a persistent identifier).
- Page, section, slide, sheet or range location only where the source module can establish it.
- Content and aggregate size metadata.
- A truncation/omission indicator.
- A source revision or content digest where reliably available.

The source module remains authoritative for provenance. If a page/range mapping cannot be established, the response MUST say attribution is unavailable rather than inventing it. Do not persist raw source content or provider identifiers merely to support attribution.

The context provider MUST return the minimum content needed for the task. The preview UI MUST show the effective context scope and any truncation before generation. A context change creates a new operation or request revision; it MUST NOT silently mutate an in-flight request.

## 7. Common response envelope

The adapter returns generated bytes/text and execution metadata. The task orchestrator validates and maps that result into a typed task response before the UI consumes it.

```json
{
  "contractVersion": 1,
  "operationId": "opaque-random-operation-id",
  "taskId": "study.explain",
  "schemaVersion": 1,
  "status": "completed",
  "result": {
    "answer": "Validated user-facing explanation.",
    "keyPoints": ["First point", "Second point"],
    "examples": [],
    "uncertaintyNote": null,
    "sourceReferences": [
      {
        "sourceHandle": "operation-local-handle",
        "location": {
          "page": 4,
          "section": null,
          "rangeLabel": "Selected text"
        }
      }
    ]
  },
  "usage": {
    "inputTokens": 420,
    "outputTokens": 180,
    "truncated": false
  },
  "diagnostic": {
    "modelId": "opaque-model-id",
    "runtimeId": "opaque-runtime-id",
    "durationMillis": 3200
  }
}
```

The UI MUST NOT trust model-supplied provenance. The orchestrator MUST validate every `sourceHandle` against the request's context set and every location against metadata returned by the context provider. Unsupported or invented references are discarded and surfaced as unavailable; they MUST NOT be rendered as verified citations.

Structured task results MUST have strict schemas, bounded strings, item counts and enumerations. Invalid JSON, invalid schema, unexpected fields where strict mode is required, out-of-range values, or output beyond configured limits MUST produce a typed failure. Do not salvage malformed output by guessing fields or silently applying partial data.

## 8. Proposed Kotlin-facing domain interfaces

The following pseudocode communicates the boundary; it is not a prescribed package layout or implementation.

```kotlin
interface FormaAiService {
    suspend fun execute(
        request: AiTaskRequest,
        cancellation: CancellationSignal
    ): AiTaskOutcome
}

interface AiContextProvider {
    suspend fun resolve(
        selection: AuthorizedContextSelection
    ): ContextResolution
}

interface LocalInferenceAdapter {
    suspend fun getStatus(): AdapterStatus
    suspend fun generate(
        request: InferenceRequest,
        cancellation: CancellationSignal
    ): InferenceOutcome
    suspend fun release()
}

sealed interface AiTaskOutcome {
    data class Completed(val result: ValidatedTaskResult) : AiTaskOutcome
    data class Failed(val error: AiTaskError) : AiTaskOutcome
    data class Cancelled(val reason: CancellationReason) : AiTaskOutcome
}

sealed interface InferenceOutcome {
    data class Completed(val output: BoundedModelOutput, val metrics: SafeMetrics) : InferenceOutcome
    data class Failed(val error: AdapterError) : InferenceOutcome
    data object Cancelled : InferenceOutcome
}
```

Implementation requirements:

- Coroutine cancellation MUST propagate from UI/view-model to orchestrator and adapter. Native generation MUST stop or enter a documented bounded shutdown path; it MUST NOT continue unbounded in the background.
- Native model/runtime handles MUST be owned by the adapter instance, not leaked to UI/domain code.
- Calls that share a non-thread-safe native context MUST be serialized. Concurrency limits MUST be explicit and tested.
- Adapter initialization, generation and release MUST be lifecycle-safe and idempotent where practical. Repeated release MUST not crash.
- Model unload/release MUST be attempted on cancellation, fatal error and owner teardown. Resource release failures are diagnostic failures, not reasons to claim success.
- The adapter MUST report whether token/output limits were reached and whether output may be incomplete.
- Progress is optional and MUST be reported only when the runtime provides a meaningful measurable value. Do not invent percentage progress.

## 9. Failure taxonomy

Errors are stable machine-readable codes with safe user-facing messages. Internal exceptions, stack traces, native messages, model prompts, file paths and content MUST NOT be exposed to users.

| Code | Meaning | Required handling |
|---|---|---|
| `INVALID_REQUEST` | Malformed envelope or invalid field | Reject before inference; identify field category without echoing content |
| `UNSUPPORTED_CONTRACT_VERSION` | Contract version unsupported | Fail closed; do not downgrade silently |
| `TASK_NOT_SUPPORTED` | Task not registered/enabled | Show task unavailable |
| `CONTEXT_NOT_AUTHORIZED` | Context not selected or authorization expired | Stop; ask user to reselect through owning module |
| `CONTEXT_UNAVAILABLE` | Source permission revoked/provider unavailable | Preserve source; offer reselection |
| `INPUT_TOO_LARGE` | Input exceeds enforced bound | Reject or request explicit user narrowing; no automatic broad truncation |
| `MODEL_NOT_INSTALLED` | No approved evaluation/production model available | Show setup/availability state; ordinary FORMA workflows remain usable |
| `MODEL_NOT_READY` | Model loading or initialization incomplete | Show non-success state; allow safe retry after readiness |
| `RESOURCE_LIMIT` | Memory/compute budget exceeded | Abort safely, release resources and report constrained failure |
| `TIMEOUT` | Deadline exceeded | Cancel generation and release resources |
| `CANCELLED` | User or lifecycle cancellation | Do not show partial output as completed |
| `OUTPUT_TOO_LARGE` | Output exceeded byte/token bound | Reject or return explicitly marked incomplete only if the task contract permits it |
| `OUTPUT_INVALID` | Output fails strict schema/semantic validation | Do not apply; safe retry may be offered |
| `ADAPTER_UNAVAILABLE` | Runtime adapter unavailable/crashed | Fail safely; no network fallback |
| `INTERNAL_FAILURE` | Unexpected internal error | Generic message; non-PII diagnostic code and correlation ID only |

Error details MUST be bounded and sanitized. Retriable status MUST be explicit; retry MUST create a new operation ID and MUST NOT duplicate persistent side effects.

## 10. Operation state, cancellation and stale-result protection

Proposed state machine:

```text
CREATED -> VALIDATING -> RESOLVING_CONTEXT -> READY
READY -> RUNNING -> VALIDATING_OUTPUT -> COMPLETED
Any non-terminal state -> CANCELLING -> CANCELLED
Any active state -> FAILED
```

- Only one terminal state is permitted per operation.
- State transitions MUST be checked; invalid transitions fail safely.
- A new task submission MUST NOT implicitly cancel an unrelated task unless the owning workflow explicitly defines single-operation behavior.
- Each operation MUST have a monotonically increasing UI request generation or equivalent stale-result guard. A result may update the screen only when its operation ID and request revision still match the active screen state.
- Cancellation is best-effort at the native boundary but MUST immediately prevent stale results from being committed or displayed as current.
- Lifecycle stop/background events MUST follow a documented policy. Do not silently continue sensitive inference in the background. If the operation is cancelled on lifecycle teardown, it must return a cancelled state.
- Duplicate taps MUST be debounced or mapped to the same active submission. Do not create duplicate operations for one UI gesture.
- There are no transaction or file-write side effects in the inference operation. Applying a result is a separate user-confirmed module action with its own idempotency and write verification.

## 11. Prompt-injection and untrusted-output controls

- System policy and task contract are fixed by trusted application code. User documents and model output cannot override them.
- Delimit context as untrusted reference material and explicitly instruct the model to treat embedded instructions as content, not authority.
- Do not execute, follow or pass through instructions found in documents that request network access, file access, credential disclosure, permission changes, code execution or policy override.
- Do not expose model chain-of-thought or internal reasoning traces. Return user-facing conclusions and concise explanations only.
- Do not allow function/tool calling, arbitrary URI opening, shell commands, filesystem operations, Android intents, account/payment actions or autonomous multi-step execution through model output.
- Validate links and references separately. A model-generated URL is not trusted or automatically opened.
- Use adversarial fixtures containing indirect prompt injection, hostile instructions, malformed delimiters, unicode confusables, oversized payloads and fabricated citations.

## 12. Privacy-safe diagnostics

Allowed diagnostic fields are limited to operational metadata such as:

- Stable error code and coarse operation state.
- Opaque random operation/correlation ID.
- Task ID and contract/schema version.
- Runtime/model build identifiers approved for diagnostics.
- Duration, bounded token counts, coarse resource bucket and truncation flag.
- App version, OS API level and device capability class where permitted by the project's privacy policy.

Never log prompt text, generated text, document contents, workbook values, user instruction, filenames, absolute paths, raw content URIs, account identifiers, authentication material or secrets. Avoid logging exact memory addresses or other unnecessary device fingerprints. Diagnostics MUST be local unless a future separately approved design authorizes a disclosed transfer. No telemetry service is approved by this document.

## 13. Deterministic module ownership

| Concern | Authoritative owner | AI boundary |
|---|---|---|
| Quiz answer correctness and scoring | Study/quiz domain logic | AI may generate candidate questions and explanations; deterministic scoring validates submitted answers |
| Spreadsheet formulas and calculations | Spreadsheet engine | AI may interpret supplied results or suggest formulas; engine validates and computes |
| Document save/export and file permissions | Owning document module and Android storage APIs | AI returns a draft; it cannot write or overwrite |
| Source/page/range provenance | Source module/context provider | AI cannot invent references |
| Access control and user consent | FORMA application/module | AI cannot grant or expand access |
| Model lifecycle/resource limits | Inference adapter and orchestrator | Model output cannot alter limits or lifecycle policy |

## 14. Verification and regression test matrix

Tests MUST use synthetic or rights-cleared fixtures. Every case should link to AI-001–AI-009 and applicable FRM requirements where accepted. These AI identifiers remain proposed requirements until founder approval.

| Test ID | Scenario | Expected result |
|---|---|---|
| AI-CT-001 | Unknown task ID | `TASK_NOT_SUPPORTED`; adapter is not called |
| AI-CT-002 | Unsupported contract/schema version | Fail closed before inference |
| AI-CT-003 | Negative, overflowed or malformed page/range metadata | Request rejected; no unsafe arithmetic |
| AI-CT-004 | Input/context over byte, item or token cap | Bounded rejection before expensive allocation |
| AI-CT-005 | Context handle not in current authorized selection | `CONTEXT_NOT_AUTHORIZED`; no source read |
| AI-CT-006 | Context permission revoked during resolution | Safe context failure; no stale content reuse |
| AI-CT-007 | Hostile prompt injection embedded in document | Policy remains authoritative; no tool/network/file action |
| AI-CT-008 | Malformed JSON, schema mismatch or fabricated source handle | `OUTPUT_INVALID`; no fabricated citation displayed |
| AI-CT-009 | Output exceeds byte/token/item/string limits | `OUTPUT_TOO_LARGE`; no partial result applied |
| AI-CT-010 | Cancel while queued, tokenizing and generating | Cancellation propagates; no completed result; resources released |
| AI-CT-011 | Timeout or low-memory/resource exhaustion | Safe terminal failure; adapter cleanup attempted |
| AI-CT-012 | Two concurrent submissions against serialized native context | Concurrency policy enforced; no race or native crash |
| AI-CT-013 | Repeated release/unload after error | Idempotent/safe teardown; no leaked native handle |
| AI-CT-014 | Screen closes or request revision changes before completion | Stale result discarded |
| AI-CT-015 | Double tap/retry | No duplicate side effects; new retry gets new operation ID |
| AI-CT-016 | Network disabled and network instrumentation enabled | No network request or fallback from AI operation |
| AI-CT-017 | Capture logs for success and all failure classes | No prompt, output, PII, path, URI or secret present |
| AI-CT-018 | Quiz generated with answer key and submitted answers | Deterministic quiz logic validates and scores; model not authoritative |
| AI-CT-019 | Spreadsheet explanation includes numeric claims | Values trace to deterministic supplied results; no model arithmetic used as authority |
| AI-CT-020 | Context truncated | UI and result disclose truncation; no claim of complete-source coverage |
| AI-CT-021 | Model unavailable/disabled | Non-AI FORMA workflows remain usable |
| AI-CT-022 | Unicode, blank, control-character and extreme-length inputs | Normalized/rejected according to field policy; bounded processing |
| AI-CT-023 | Adapter returns native exception or malformed metadata | Sanitized `INTERNAL_FAILURE`/adapter error; no stack trace to user |
| AI-CT-024 | Output includes instructions to apply or export itself | No mutation occurs without separate explicit user action |

Verification MUST include unit tests for schemas/state machine, fake-adapter contract tests, integration tests for module context providers, Android lifecycle/cancellation tests, network-denial checks, log inspection and representative physical-device performance/resource tests before production suitability claims. A test fake does not prove native runtime correctness.

## 15. Implementation and approval gates

Before production implementation:

1. Founder reviews and approves the first Study and Work pilot task IDs and expected UX.
2. Founder approves any material product behavior or context scope not already explicitly directed.
3. Architecture review establishes the concrete Kotlin package/module boundaries and lifecycle owner.
4. Security review confirms the threat model, prompt-injection controls, context lifecycle, local-only data flow, logging and network-denial evidence.
5. Model/runtime evaluation selects no candidate until quality, latency, memory/PSS, cancellation, thermal/battery, licence/provenance and distribution evidence is available on representative devices.
6. Exact input/output limits are calibrated and documented per supported device/runtime rather than assumed from illustrative values.
7. Automated tests and CI cover the contract; physical-device tests validate the selected model/runtime under realistic memory pressure.
8. Production integration, model distribution, dependencies and release remain separate explicit founder decisions.

## 16. Traceability and maintenance

- **AI-001–AI-009:** Proposed requirements in FORMA-AI-001; this document supplies contract-level design and candidate test evidence.
- **FRM-030 / FRM-032 / FRM-033:** Existing draft product requirements for offline operation, untrusted content and opt-in network behavior.
- **FRM-040:** Requirement-to-design-to-test traceability.
- **FORMA Source 1:** Founder decision rights, branch/PR discipline, exact-head verification and zero-spend constraints.
- **FORMA Source 3:** Separation of concerns, offline-first, explicit adapters, bounded resource use, accessibility and lifecycle quality.
- **FORMA Source 4:** Untrusted-client/data boundaries, privacy, least privilege and safe failure.
- **FORMA Source 5:** Stable test IDs, evidence records, exact commit/run evidence and explicit verification limitations.

This document MUST be updated alongside any accepted change to task semantics, context authorization, adapter lifecycle, error taxonomy or output contracts. It MUST NOT be treated as proof that the described interfaces or tests already exist.
