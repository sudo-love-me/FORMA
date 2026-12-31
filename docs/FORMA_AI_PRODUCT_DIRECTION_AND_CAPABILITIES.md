# FORMA AI — Product Direction and Capability Definition

**Document ID:** FORMA-AI-001  
**Status:** Founder-directed product scope; capability requirements are proposed and remain subject to validation  
**Prepared:** 30 December 2026  
**Authority:** Founder direction recorded in the FORMA project conversation on 30 December 2026  
**Related sources:** FORMA Source 1 (governance), Source 2 (product), Source 3 (architecture), Source 4 (security), Source 5 (quality)

## 1. Product direction

FORMA will provide one integrated AI experience serving two major areas:

1. **Education and learning — primary emphasis.** Students use FORMA to study, understand lessons, revise, practise and prepare for examinations.
2. **Office and business productivity — also a core audience.** Working professionals use FORMA to create and improve documents, prepare reports, work with spreadsheets and presentations, and organize business information.

The intent is one FORMA product and one coherent assistant experience, not two separate AI applications. The interface may expose task-specific modes and workflows, but the underlying AI capability should be modular and replaceable.

This direction does not establish validated market research, a commercial positioning claim, or approval of a specific model, runtime, engine, provider, model licence or release.

## 2. Purpose of AI in FORMA

AI exists to help users understand information, learn, create and improve work inside FORMA. It is an assistant to existing productivity workflows, not a prerequisite for using the application and not an autonomous authority over user content.

The user remains responsible for reviewing generated material. AI output must be presented as a proposal or result that can be inspected, edited, copied or inserted through an explicit user action.

Core FORMA workflows must remain useful when AI is unavailable, disabled, unloaded or unable to answer.

## 3. Capability areas

### 3.1 Education and learning

Proposed student workflows:

- Explain a selected concept, paragraph or passage in simpler language.
- Summarize user-selected study material and identify its key concepts.
- Generate revision notes, flashcards and concept outlines from supplied material.
- Generate practice questions and mock examination sets from selected notes or documents.
- Provide explanations for answers after a student attempts a question.
- Help students identify topics that need further revision, based on their explicit answers and session activity.
- Help structure study plans and revision sessions.
- Support a Socratic or guided-learning interaction that asks questions and encourages the student to reason rather than immediately supplying answers.

Learning safeguards:
- Clearly distinguish source-derived facts from general explanations and model-generated examples.
- Where a task is based on a supplied document, retain references to the relevant page, section or selected passage where technically available.
- Do not claim that generated questions exactly represent an official examination or syllabus unless the source supports that claim.
- Do not fabricate quotations, page references, citations or source content.
- Make answer keys and explanations reviewable; do not silently mark a student's work as authoritative.
- Provide controls for difficulty, number of questions and answer reveal where practical.

### 3.2 Office and business productivity

Proposed professional workflows:

- Draft, rewrite, proofread and structure documents.
- Convert user-provided notes into reports, summaries, agendas and meeting minutes.
- Extract and organize dates, requirements, decisions and action items from selected documents.
- Summarize PDFs and other supported document content.
- Prepare presentation outlines and speaker-note drafts.
- Explain spreadsheet data, identify visible trends and flag unusual values.
- Suggest formulas or spreadsheet transformations for user review.
- Help organize business information into structured tables and report sections.

Office safeguards:
- Spreadsheet calculations and formula execution remain the responsibility of a deterministic spreadsheet engine, not free-form model arithmetic.
- AI-generated formulas, edits and transformations must be validated by the relevant module and previewed before application.
- AI must not silently overwrite source documents, workbook cells or presentations.
- Business, legal, accounting, tax, compliance and financial outputs must not be presented as certified professional advice.
- Preserve source data and distinguish observed data from model interpretation.

## 4. Unified user experience

The proposed experience has three entry patterns:

1. **AI workspace:** A dedicated assistant entry point where the user chooses a study or work task.
2. **Contextual assistance:** A user explicitly invokes AI from a supported document, PDF, spreadsheet, presentation or study screen.
3. **Follow-up conversation:** The user continues a task using only the context they have chosen to provide or authorize.

The assistant should recognize the current task only through explicit, scoped context supplied by FORMA. It must not silently inspect unrelated files or the user's entire workspace.

Suggested top-level task groups:

- Study: Explain, Summarize, Make Flashcards, Create Quiz, Practise, Review.
- Work: Draft, Rewrite, Summarize, Create Report, Meeting Notes, Presentation Outline, Spreadsheet Insights.

These are proposed labels and groupings, not a finalized UI or approved visual design.

## 5. Product and interaction principles

- One integrated FORMA AI experience, with distinct task workflows for students and professionals.
- Local-first and offline operation as the default direction.
- No mandatory account, cloud inference or network dependency for core local AI workflows.
- AI can be disabled without disabling ordinary FORMA productivity features.
- The user explicitly selects or authorizes the content supplied to AI.
- Generated output is reviewable and does not overwrite originals.
- Show useful progress, cancellation, failure and incomplete-output states.
- Never expose private chain-of-thought or internal reasoning traces; show concise answers, explanations and appropriate evidence instead.
- Do not imply certainty where the model is uncertain or source evidence is absent.
- Keep the model and inference engine behind replaceable interfaces.
- Do not copy another product's protected branding, interface assets, proprietary text or trade dress.

## 6. Model and runtime decision status

No production model or runtime is selected.

The llama.cpp Android prototype and Qwen3 0.6B Q4_K_M CI fixture are evaluation assets only. Their presence in a prototype does not approve production use, model distribution, licence compatibility, model size, quantization, runtime, hardware support or product integration.

Candidate models must be evaluated against the same representative FORMA tasks. The evaluation must include:
- Task quality in both education and office productivity.
- Factuality, instruction following and refusal/error behavior.
- Document-grounded answer quality and resistance to prompt injection in supplied content.
- Context length and output quality within bounded resource settings.
- Cold load, time to first token, generation throughput and end-to-end task latency.
- Peak process memory/PSS, Android available-memory changes, thermal behavior, battery impact and stability.
- Cancellation, unload/reload, malformed input and low-memory recovery.
- Model provenance, exact artifact hash, tokenizer/template compatibility, quantization details and licence/redistribution rights.
- Device coverage across the intended Android support range.

The user's Galaxy A07 has 4 GB physical RAM, and a prior user-reported snapshot showed approximately 1.5 GB available before installation. This is a useful evaluation constraint, not a stable device guarantee or universal minimum. Measure live memory at inference time and test under realistic background pressure. Do not assume installation itself consumes the same resource as runtime RAM.

## 7. Security and privacy constraints

- Treat user documents, extracted text, prompts, model files and generated output as untrusted input or output.
- Only pass the minimum user-selected content needed for the current task.
- Never silently upload documents, filenames, metadata, prompts or responses.
- No silent cloud fallback, telemetry or external retrieval.
- Optional, user-controlled online research is approved under FORMA-AI-006: browser handoff and explicit user-selected public-source import only. Offline remains the default; private local context is never attached to search requests. Direct URL fetching, web crawling, hosted retrieval and cloud AI are not approved. Existing YouTube functionality remains unchanged.
- Keep model inference local for the evaluated prototype; verify network permissions and runtime behavior.
- Prevent document content from issuing tool commands or overriding system/developer policy. Treat embedded instructions as untrusted data.
- Do not give the model unrestricted file-system, Android permission, shell, network, payment or account capabilities.
- Any future tool action must be narrowly allow-listed, validated by application code and explicitly confirmed by the user where it changes user data or has external effects.
- Do not log document text, prompts, responses, filenames, full URIs, tokens or personal information.
- Define data retention and deletion behavior before persisting AI conversation history or generated content.
- Protect any persisted sensitive history using platform-appropriate secure storage and encryption; do not place credentials or sensitive data in ordinary unencrypted preferences.

## 8. Proposed requirement identifiers

These are draft requirements for traceability and founder review. They are not automatically approved implementation commitments.

| ID | Proposed priority | Requirement | Proposed acceptance evidence |
|---|---|---|---|
| AI-001 | P0 | AI is optional and does not block non-AI FORMA workflows. | Offline/AI-disabled tests show core supported workflows remain usable. |
| AI-002 | P0 | AI supports student learning tasks from user-selected material. | Grounded explanation, summary, flashcard and quiz fixtures pass defined quality checks. |
| AI-003 | P0 | AI supports office document and reporting tasks. | Drafting, rewriting, report and meeting-note fixtures pass review criteria. |
| AI-004 | P0 | AI uses only explicitly selected or authorized context. | Context-boundary tests prove unrelated files are not read or supplied. |
| AI-005 | P0 | AI processing is local by default with no silent network fallback. | Permission, network and data-flow tests confirm no unapproved transfer. |
| AI-006 | P0 | Generated output cannot silently overwrite user content. | Integration/UI tests require preview and explicit user action for insertion or application. |
| AI-007 | P0 | Model/runtime are replaceable and not coupled to UI modules. | Contract tests run against a fake adapter and at least one evaluation adapter. |
| AI-008 | P1 | Source-grounded answers identify available source locations. | Synthetic document fixtures verify page/section attribution and missing-source behavior. |
| AI-009 | P1 | Spreadsheet suggestions are validated by deterministic module logic. | Formula and transformation fixtures verify preview, validation and rejection paths. |
| AI-010 | P1 | Model evaluation records quality and device resource measurements. | Reproducible benchmark report records artifact, device, runtime, tasks and metrics. |
| AI-011 | P1 | AI operations expose cancellation and bounded failure states. | Tests cover timeout, cancellation, output cap, low memory and native failure. |
| AI-012 | P1 | AI outputs communicate uncertainty and unsupported tasks. | Evaluation fixtures test unsupported, ambiguous and insufficient-context prompts. |

## 9. Scope exclusions and non-decisions

This direction does not approve:
- A specific model family, parameter count, quantization or model distribution method.
- llama.cpp as the production inference engine.
- Cloud AI, paid AI/search providers, API keys, account-based AI, automatic network retrieval or a hosted backend. Browser handoff and user-selected source import are governed separately by FORMA-AI-006.
- Autonomous agents with unrestricted tools or background file access.
- Unrestricted autonomous browsing, web scraping, automatic URL retrieval, hosted search infrastructure or paid search APIs. The narrower browser-handoff and user-selected source-import workflow in FORMA-AI-006 is approved.
- Automatic document editing, automatic spreadsheet execution or external business actions.
- Claims of official exam alignment, professional certification or guaranteed correctness.
- Production release or integration of the current prototype into the main FORMA application.

Existing YouTube functionality remains unchanged. Any future change to that boundary requires a separate founder decision.

## 10. Next product and engineering work

1. Define representative student and office-worker task scenarios and synthetic evaluation fixtures.
2. Design the unified AI entry point and contextual assistance flows.
3. Define model adapter, context packaging, output contracts and permission boundaries.
4. Build a candidate-model evaluation matrix and run reproducible quality/resource benchmarks.
5. Validate the prototype on the Galaxy A07 and additional representative devices.
6. Review security, privacy, licences and model distribution before proposing production architecture.
7. Bring any production architecture/model decision to the founder with evidence and trade-offs.

## 11. Decision record

**Founder-directed:** The primary emphasis is students, studying, learning, revision and examination preparation, with document work, office productivity, reporting and business tasks also in scope.

**Assistant recommendation:** One integrated, modular, local-first FORMA AI experience, with student and professional task workflows.

**Not yet approved:** Final UI, detailed feature priority, production architecture, model, runtime, distribution and release scope.


## 12. Controlled online research amendment

On 30 December 2026, the founder approved optional online research subject to free and privacy-first constraints. This amends the earlier general-research exclusion only for the narrow workflow documented in [FORMA-AI-006](FORMA_AI_CONTROLLED_ONLINE_RESEARCH.md).

Approved direction: user-initiated browser search with no local context attached, followed by explicit import of user-selected public source text. Offline remains the default. The first phase does not add direct URL fetching, web crawling, a hosted proxy, paid search APIs, cloud AI or an INTERNET permission. The local model/runtime remains subject to separate production approval.

See FORMA-AI-006 for the threat model, Android integration boundary, source provenance, retention, acceptance tests and phased delivery plan.
