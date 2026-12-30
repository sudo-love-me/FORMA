# FORMA AI — Screen and Interaction Specification

**Document ID:** FORMA-AI-003  
**Status:** Proposed implementation specification; Unified Home with Study and Work sections approved by founder on 30 December 2026; remaining screen details pending review  
**Prepared:** 30 December 2026  
**Related:** FORMA-AI-001, FORMA-AI-002, FORMA Sources 1–5  
**Design workspace:** https://uxpilot.ai/a/ui-design?page=o3GjPOpJJZLvo2cbkmpp

## 1. Purpose and authority

This document translates the ten generated UX Pilot concepts into an implementation-oriented screen and interaction contract. The designs are completed in UX Pilot, but completion is not founder approval. This specification is a proposal for review and must not be treated as authorization to integrate a production model, add a runtime dependency, distribute model files, introduce network services or change the production app.

The product direction is one integrated, optional FORMA AI experience. Study is the leading workflow for students' learning, revision and examination preparation. Work supports document tasks, office productivity, reporting and business tasks.

## 2. Visual system

The founder explicitly directed that the AI screens use FORMA's existing palette and include the rust accent in the interface, not only in the logo.

| Token | Value | Proposed semantic use |
|---|---|---|
| Primary / slate blue | #315C75 | Primary actions, navigation emphasis, selected primary controls |
| Secondary / sage | #557D78 | Secondary actions, supporting controls and secondary information |
| Brand accent / rust | #B5380C | Small brand highlights, active emphasis, selected markers and restrained callouts |
| Light background | #F5F7F8 | Light theme app background |
| Dark background | #10171D | Dark theme app background |

These values are the current FORMA palette references supplied by the existing Android theme and brand artwork plus the founder's explicit direction to use rust as a UI accent. Formal design-system governance still needs to reconcile semantic roles, surface/text/border/error/success tokens and accessible variants. Do not invent extra brand colours or use rust as the default primary action colour.

Implementation requirements:
- Centralize colours as semantic Compose theme tokens; do not scatter hex literals through screens.
- Provide light and dark semantic surfaces and text colours; background values alone are not a complete theme.
- Verify WCAG-appropriate contrast for text and controls, especially rust on light surfaces and slate/sage on dark surfaces.
- Never communicate selection, correctness, warning or error by colour alone; pair colour with text, iconography or shape.
- Keep the supplied FORMA logo asset unchanged.
- Use existing typography, spacing, shape and navigation conventions rather than creating a separate AI visual language.
- Respect system font scaling, TalkBack, keyboard/focus navigation and reduced motion; interactive targets should meet the project's 48dp baseline.

## 3. Screen inventory and disposition

Ten completed UX Pilot concepts currently exist on the design page:

| Concept | Design ID | Proposed disposition |
|---|---|---|
| FORMA AI - Home | f4c67b62-6f25-41b1-b907-400232795a0b | Reconcile with Unified Home; avoid two competing landing screens |
| FORMA AI - Study Setup | c9b65b31-1e7f-43a8-88d4-926d625c99b6 | Study task configuration |
| FORMA AI - Generating Quiz | a439f64c-6623-49aa-8b23-46c3ced9805f | Bounded generation state, cancel and failure handling |
| FORMA AI - Context Review | 998e9cd4-9952-42c8-af88-91afa624a635 | Explicit source/context confirmation |
| FORMA AI - Practice Quiz Result | 76aa50f9-1f56-423c-a85d-1410d53c9868 | Practice result, answer reveal and deterministic scoring |
| FORMA AI - Work Assistant | 7877f37c-32aa-4e9a-8f09-6f815aa51bb9 | Work task selection |
| FORMA AI - Unified Home | e8a38fbe-2778-4877-aa06-94b50dd1a41f | Preferred candidate for the single AI landing screen |
| FORMA AI - Create Report | 9b9e5254-30d6-497a-b496-b4634b1811bc | Report task configuration and source selection |
| FORMA AI - Spreadsheet Insights | f91b8f31-33ee-4538-95f4-5ba60a4296df | Read-only range analysis and review |
| FORMA AI - Report Draft Review | 9d57a88e-71fc-4c53-a8f6-40a39e0093b6 | Review/edit draft and explicit insertion |

**Founder-approved navigation decision (30 December 2026):** Unified Home is the single FORMA AI landing screen. Study and Work appear as two clearly differentiated sections on that same screen, with Study first in visual hierarchy and Work available as the second major section. The separate Home concept is retained as a design reference only; it is not a second destination. This approval settles the landing-screen and section-versus-tabs decision, but does not approve every screen detail or production implementation.

## 4. Screen-level interaction contracts

### 4.1 Unified AI Home
- Show Study first in visual hierarchy, with Work clearly available as the second major group.
- Study entry points: Explain a lesson, Summarize material, Create practice quiz, Make flashcards and Revision help.
- Work entry points: Draft/rewrite, Create report, Meeting notes, Spreadsheet insights and Presentation outline.
- Show local AI readiness and model availability only when the information is reliable. Distinguish unavailable, not configured, loading, ready and failed states.
- Provide a clear path back to the originating FORMA module. AI remains optional.

### 4.2 Study Setup
- Require a supported task and explicit learning-material selection or a clearly labelled no-document mode.
- Use bounded controls for topic/scope, question count and difficulty; reject invalid or out-of-range values.
- Show selected source name and type without exposing raw SAF URIs or private paths.
- Make clear that generated questions are practice material, not official examination content.
- Do not silently include other open or recent documents.

### 4.3 Context Review
- Display the exact selected source, selected pages/passages or selected range that will be supplied.
- Show extraction limitations, truncation and unsupported content before generation.
- Allow the user to remove a source or cancel.
- Context is read-only. Document text is untrusted input and cannot alter system policy or authorize tool use.

### 4.4 Generating Quiz
- Represent states explicitly: validating, preparing context, loading model, generating, validating output, completed, cancelled, failed and incomplete.
- Show elapsed time. Show a determinate progress bar only when the runtime provides meaningful progress; otherwise use an indeterminate indicator and honest status text.
- Provide cancellation. Cancellation must release operation-owned resources and must not leave a partial quiz marked complete.
- Bound input, context, output, time and memory. Surface safe actionable errors without raw native exceptions or private paths.
- Never expose hidden reasoning traces.

### 4.5 Practice Quiz Result
- Keep answer keys separate from the student's unanswered quiz state.
- Do not reveal correct answers before submission or explicit reveal.
- Score supported answer types with deterministic application logic, not model-generated arithmetic.
- Explain answers with source references where the supplied material supports them; identify uncertainty or missing evidence.
- Label the result as generated practice material.

### 4.6 Work Assistant
- Present task types as explicit, bounded workflows: Draft/Rewrite, Create Report, Meeting Notes, Spreadsheet Insights and Presentation Outline.
- Do not expose a general-purpose autonomous agent or unrestricted tool execution.
- Explain which content is used and require user selection before reading module content.

### 4.7 Create Report
- Require explicit source selection and show a context preview.
- Offer a bounded report type/section configuration.
- Return a draft that separates source-derived facts from assumptions, missing information and unresolved fields.
- Never invent figures, names, dates, citations or business commitments.
- Preserve the original source.

### 4.8 Spreadsheet Insights
- Accept only a user-selected bounded range and permitted displayed values/headers.
- Show the selected range and included context before generation.
- The spreadsheet calculation engine remains authoritative for calculations and formula evaluation.
- AI may describe patterns or suggest formulas, but must not directly mutate cells.
- Any future write operation requires a separate deterministic preview, validation and explicit user confirmation.

### 4.9 Report Draft Review
- Present generated content as an editable draft.
- Clearly distinguish extracted facts, assumptions and unresolved placeholders.
- Actions may include edit, regenerate, copy and explicit insert/export.
- Insert/export must target a user-confirmed destination and preserve the source document.
- No automatic overwrite, save or destructive operation.

## 5. Shared state, errors and lifecycle

Every workflow must define:
- Idle, input validation, context preparation, model readiness, running, output validation, success, cancelled, failed and incomplete states.
- A single operation owner and bounded concurrency policy; prevent accidental duplicate generation.
- Coroutine cancellation and lifecycle-aware cleanup; no native model handle or context buffer may outlive its owning operation/runtime.
- Idempotent UI state transitions and protection against stale results after navigation or cancellation.
- Safe retry semantics; retry must not duplicate document insertion or other side effects.
- User-facing error categories with privacy-safe diagnostic IDs. Never log prompt text, generated text, filenames, full URIs, document contents, tokens or personal data.
- No claim of secure deletion for memory buffers where the platform cannot guarantee it.

## 6. Security and privacy contracts

- The Android client is untrusted. The model output is untrusted data, never executable authority.
- No API keys, service credentials, private environment values or privileged tokens in app resources or source.
- No network inference, cloud fallback, silent upload, telemetry of content or external research path in this scope.
- Context access is read-only and scoped to the current user action.
- Document content must be delimited and treated as untrusted reference material; prompt-injection text cannot authorize access or policy changes.
- Validate task IDs, enum values, numeric ranges, text lengths, structured output, list counts and all downstream values.
- Reject malformed structured output as a controlled failure; do not partially apply it.
- Keep source files unchanged until a separate explicit user-confirmed save/export flow completes and verifies.
- Use synthetic or rights-cleared fixtures for tests and evaluation.

## 7. Accessibility and responsive acceptance criteria

- All controls have meaningful accessible names, roles and state announcements.
- Focus order follows visual/task order; TalkBack announces loading, completion, cancellation and errors without repeatedly announcing noisy progress.
- State and selected status are not colour-only.
- Layout remains usable with large font scale, landscape/compact widths and keyboard navigation.
- Touch targets meet the 48dp project baseline.
- Contrast is checked for every semantic token pairing in light and dark themes, including rust accent usage.
- Motion respects reduced-motion settings and never blocks task completion.

## 8. Implementation sequence and gates

1. Founder reviews the ten UX Pilot concepts and accepts or requests revisions; the single Unified Home landing screen with Study and Work sections is already approved.
2. Finalize semantic theme tokens and contrast evidence, including rust usage.
3. Define stable task IDs, request/result types, limits and error taxonomy independent of a model runtime.
4. Implement UI state machines against a fake inference adapter with unit and Compose UI tests.
5. Add context-provider contracts with synthetic fixtures and explicit-scope tests.
6. Run security tests for prompt injection, malformed/oversized context, malformed output, cancellation, duplicate actions, stale results and privacy-safe logging.
7. Only after separate approval, connect an evaluated local inference adapter and perform physical-device memory/lifecycle tests.
8. Pilot one Study and one Work workflow only after founder approval and evidence review.

No production model, inference runtime, model distribution strategy, minimum RAM threshold or first production pilot is selected by this document.

## 9. Traceability

| Source / requirement theme | Screen or contract | Required verification |
|---|---|---|
| FORMA-AI-001: student-first, work-second unified assistant | Unified Home, Study Setup, Work Assistant | Navigation and task coverage review |
| FORMA-AI-002: explicit context and read-only providers | Context Review, Create Report, Spreadsheet Insights | Scope isolation, source preview and no unintended reads |
| FORMA-AI-002: bounded generation and cancellation | Generating Quiz, shared state | Unit tests for limits, cancellation, stale/duplicate results and cleanup |
| FORMA-AI-002: typed output contracts | Quiz Result, Report Draft Review | Schema, bounds, malformed-output and partial-application tests |
| Source 3: accessibility, adaptive UI and source integrity | All screens | Compose semantics, contrast, font scale, compact layout and source-preservation tests |
| Source 4: privacy, untrusted content and least privilege | Context and all AI operations | Prompt-injection, no-network, no-secret/logging and scoped-access tests |
| Source 5: exact evidence and acceptance | All implementation batches | Exact-head CI, test IDs, physical-device evidence and founder acceptance |

## 10. Open founder decisions

1. Accept Unified Home as the sole landing screen, or choose the separate Home concept.
2. Accept the screen-level UX and navigation after reviewing the UX Pilot page.
3. Confirm whether Study and Work appear as sections on one screen or as tabs/segmented destinations.
4. Select the first Study and first Work workflow for any future pilot.
5. Separately approve production model/runtime, model distribution and minimum supported device requirements after evaluation.

Until these decisions are made, this document remains a proposed implementation specification.
