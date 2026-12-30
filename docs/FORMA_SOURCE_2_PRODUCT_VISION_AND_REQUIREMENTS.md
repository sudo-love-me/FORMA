# FORMA Source 2 of 5 — Product Vision, Scope, Roadmap and Requirements

**Document ID:** FORMA-SOURCE-02  
**Version:** 1.0 — Consolidated product baseline  
**Prepared:** 29 December 2026  
**Status:** Product direction is current; requirements remain draft for founder review unless individually adopted  
**Priority:** P0 foundation; P1 core; P2 later capability

## 1. Vision and product promise

FORMA is a unified productivity and creative workspace that makes professional document work and visual creation feel like parts of one application. It aims to combine office-software reliability and file interoperability with thoughtful mobile creative workflows.

A user should be able to open a file, understand what can be done with it, move between relevant tools, and save or export the result without needing to understand which specialist engine powers the feature.

## 2. Target users — hypotheses, not validated research

Initial audience hypotheses:
- People who create and edit documents on Android.
- Students and professionals working with office files and PDFs.
- Creators needing lightweight raster and vector workflows alongside documents.
- Privacy-conscious users preferring local files and offline operation.
- Open-source users who value transparent development and user-controlled data.

These are not validated market research, confirmed personas, or approved market positioning.

## 3. Product boundaries and principles

FORMA owns the application shell, navigation, workspace, recent files, project organization, file access and lifecycle, cross-module interaction patterns, accessibility, privacy/security controls, and engine selection/adapter boundaries.

Specialist engines may provide office layout/editing, PDF rendering/manipulation, raster processing, and vector rendering/editing. Engine selection is not final until technical, licence, security, performance and maintenance review passes.

Experience principles:
1. Content first; controls should not overwhelm the document.
2. Progressive disclosure; advanced tools remain discoverable without crowding basic tasks.
3. Adaptive layouts for phones, tablets and desktop windows.
4. Consistent interactions across modules.
5. Offline-first core local workflows.
6. Explicit consent for cloud access, sharing and synchronization.
7. Clear format limitations and graceful unsupported-file handling.
8. User agency, undo/recovery where practical, predictable navigation and clear operation status.
9. Native platform conventions rather than copying another product's brand, assets, proprietary layouts or trade dress.
10. Accessibility: meaningful names/roles, non-color-only state, font scaling, contrast, touch targets, screen readers, logical focus, keyboard navigation where applicable and reduced motion.

Visual direction: use approved FORMA brand assets; semantic design tokens for backgrounds, surfaces, text, borders, accents and status; legible typography; consistent spacing; purposeful motion; readable/touchable productivity density.

## 4. Platform sequence

1. Android first.
2. Windows second.
3. Linux third.

Android is the current implementation target. Shared code or UI must be selected by measured benefit, not imposed as a blanket rule. Desktop targets are roadmap direction, not current compatibility promises.

## 5. Product modules and truthful current status

| Module | Intended purpose | Current known baseline |
|---|---|---|
| FORMA Docs | Document creation and editing | Editing foundation/prototype; no production DOCX compatibility guarantee |
| FORMA Sheets | Spreadsheets and data | Workbook home/editor, bounded formulas, XLSX import/export foundation and encrypted recovery; not full Excel Mobile parity |
| FORMA Slides | Presentation authoring | Sample templates, preview/use flow and recovery foundation; basic slide-outline authoring is not PPTX engine parity |
| FORMA PDF | PDF viewing and document workflows | Native PDF preview/reader, bounded rendering and page navigation; advanced editing remains incomplete |
| FORMA Scan | Capture paper pages and create PDFs | CameraX multi-page scanner exists; physical-device acceptance pending |
| FORMA Files | User-controlled file navigation | Android SAF picker and read-only folder browsing; provider/device validation remains |
| Signature Studio | Signature creation and placement | Core typed/drawn signature and protected-PDF workflows exist; full physical-device acceptance pending |
| Image Studio | Raster editing | Image preview foundation; full editing/export is not established |
| Vector Studio | SVG/vector design | Not implemented |

The README describes additional prototypes, including limited CSV editing, PDF annotation, selectable-text PDF extraction, image-to-PDF and scanning. These are not claims of a finished suite. No production office engine, full DOCX/XLSX/PPTX/ODF compatibility guarantee, advanced PDF editor, image/vector editor, cloud collaboration service, production AI runtime or production release is claimed.

## 6. Product requirements baseline

**Requirement status:** The requirement set below is a draft for founder review. IDs are stable; do not delete or reuse IDs. Existing code does not automatically approve a requirement. P0/P1/P2 indicate proposed priority, not release commitments.

### Product and platform

| ID | Priority | Requirement | Acceptance criteria |
|---|---|---|---|
| FRM-001 | P0 | Provide one unified workspace for supported modules. | Available modules are reachable through a consistent application shell. |
| FRM-002 | P0 | Android is the first supported platform. | Reproducible Android build and device verification record exist before Android release. |
| FRM-003 | P1 | Adapt UI to compact and expanded windows. | Navigation/content remain usable on phone and tablet-sized windows. |
| FRM-004 | P1 | Provide consistent accessibility semantics. | Core navigation/file workflows are testable with Android accessibility services. |

### Files and documents

| ID | Priority | Requirement | Acceptance criteria |
|---|---|---|---|
| FRM-010 | P0 | Select files through Android-supported document access. | Open/import works with supported SAF providers without assuming filesystem paths. |
| FRM-011 | P0 | Preserve user control of source files. | Opening a file does not silently move, delete or upload it. |
| FRM-012 | P0 | Handle revoked/unavailable document permissions. | Clear recovery path allows reselection. |
| FRM-013 | P1 | Maintain a local recent-file list. | Entries survive restart and can be removed without deleting source files. |
| FRM-014 | P1 | Route supported documents to an appropriate module. | MIME/type routing is tested; unknown formats are not falsely identified as supported. |
| FRM-015 | P1 | Provide explicit save/export workflows. | Success follows provider write completion; source remains intact on failure. |

### Editing and interoperability

| ID | Priority | Requirement | Acceptance criteria |
|---|---|---|---|
| FRM-020 | P1 | Provide PDF viewing. | Supported PDF opens, renders, navigates and closes without source corruption. |
| FRM-021 | P1 | Support office editing through a reviewed engine. | Engine passes licence review, representative fidelity and Android performance tests. |
| FRM-022 | P2 | Provide raster image editing. | Defined operations export without altering source until save is confirmed. |
| FRM-023 | P2 | Provide vector editing based on interoperable formats. | SVG import/edit/export passes a defined compatibility corpus. |

### Privacy and security

| ID | Priority | Requirement | Acceptance criteria |
|---|---|---|---|
| FRM-030 | P0 | Core local workflows do not require account/network. | Open, implemented edits and save work in offline test. |
| FRM-031 | P0 | Third-party dependencies undergo licence/security review. | Shipped dependencies have version, licence, source and review status recorded. |
| FRM-032 | P0 | Treat untrusted documents as potentially malicious. | Parsing has validation/error boundaries; malformed-input security tests exist. |
| FRM-033 | P1 | Network features are opt-in and disclosed. | No sync/sharing traffic without relevant user action and configuration. |

### Quality and traceability

| ID | Priority | Requirement | Acceptance criteria |
|---|---|---|---|
| FRM-040 | P0 | Trace requirements to design, implementation and verification. | Approved requirements link to design decisions, implementation references and test evidence. |
| FRM-041 | P0 | Publish known limitations for releases. | Notes identify unsupported formats, unverified workflows and known defects. |
| FRM-042 | P1 | Maintain representative document test corpus. | Valid, malformed, large and edge-case samples have documented redistribution rights. |

### Workspace, presentation and PDF additions

| ID | Priority | Requirement | Acceptance criteria |
|---|---|---|---|
| FRM-043 | P1 | Allow List/Grid presentation for Recent Files. | Layout is consistent, accessible and remembered. |
| FRM-044 | P1 | Allow Recent Files section to be shown/hidden. | Accessible disclosure control changes visibility only, not records; preference is remembered. |
| FRM-045 | P1 | Provide discoverable module-specific in-app guidance. | User can open/revisit concise current-module instructions without blocking normal work; initial coverage includes Docs. |
| FRM-046 | P1 | Provide finished sample presentations as templates/examples. | User can preview/open a complete sample and start work without modifying bundled original. |
| FRM-057 | P1 | Open supported recent PDFs directly in in-app reader. | Selection opens PDF; revoked access provides reselection. |
| FRM-058 | P1 | Provide bounded page navigation and page overview. | Valid page navigation and thumbnails; invalid input rejected and large-document rendering bounded. |
| FRM-059 | P1 | Preserve original PDF by default. | Edits/conversions write separate user-selected output; cancellation/provider failure leaves source unchanged. |
| FRM-060 | P1 | Convert selected PDF pages to one image per page. | Output count equals selected page count; format/resolution/quality are validated and reported. |
| FRM-061 | P1 | Disclose PDF-to-DOCX/TXT text-extraction limitations. | Selectable text exported locally; image-only PDFs are not described as OCR-converted. |
| FRM-062 | P0 | Enforce PDF parsing/render resource bounds. | File/page/dimension/pixel limits prevent overflow/unbounded allocation; malformed inputs fail safely off main thread. |
| FRM-063 | P0 | Do not transmit content for local PDF workflows. | Network-disabled tests/code review show no document/extracted-content upload. |
| FRM-064 | P1 | Report PDF export success only after complete output commit. | Temporary output validated; provider writes close successfully; partial failures surfaced; temporary files cleaned. |
| FRM-065 | P1 | Provide distinct local typed-signature fonts with consistent preview/export. | Cursive and Dancing Script map to distinct bundled fonts; preview/export agree; licence notices included in source/package. |
| FRM-066 | P1 | Support local signing of supported password-protected PDFs without weakening encryption. | Correct passwords handled per permissions; wrong-password retry; signed output retains encryption; password absent from drafts/logs. |
| FRM-067 | P1 | Mask PDF password by default with accessible temporary reveal. | Reveal/hide preserves value; accessible names update; remask on app leaving foreground; visibility not persisted. |

## 7. Roadmap — directional, not a delivery promise

### Stage 0 — foundation
- Review/approve product requirements and architecture.
- Complete competitive, dependency, licence and threat-model reviews.
- Establish reproducible contributor build instructions.

### Stage 1 — Android workspace and file lifecycle
- Improve save/import/export/recovery/error handling across modules.
- Complete adaptive layouts, accessibility and device verification.
- Add module-specific tutorials/help entry points.
- Validate SAF providers and permission recovery on physical devices.

### Stage 2 — PDF flagship
- Add zoom, rotation and further navigation.
- Expand large/malformed/encrypted-file handling and corpus testing.
- Define annotation persistence, text search and selection.
- Evaluate specialist processing only after licence/security/performance review.

### Stage 3 — office feasibility
- Evaluate LibreOfficeKit and alternatives.
- Measure package size, startup, memory, responsiveness and fidelity.
- Build representative DOCX/XLSX/PPTX/ODF corpus.
- Approve any production engine through ADR before integration.

### Stage 4 — creative modules
- Define Image Studio editing model and evaluate raster options.
- Define Vector Studio SVG model and editing scope.
- Build shared import/export and asset workflows.

### Stage 5 — desktop
- Validate packaging, window management, keyboard/pointer, accessibility and file handling for Windows, then Linux.

### Stage 6 — optional connectivity
- Only after approved threat model: opt-in sync, identity, encryption, sharing and conflict resolution. No cloud feature is approved by this roadmap alone.

### Stage 7 — FORMA Local Intelligence
- Local-AI-first direction; core workflows remain useful without AI/model/network.
- llama.cpp selected for isolated LLM prototype evaluation only; no production runtime/model is integrated or approved.
- Complete task interface, data-flow threat model, model provenance/licence review, device benchmarks and disable controls before any production decision.
- Cloud adapters, if ever approved, are optional, disabled by default, require explicit per-request consent, and never silently fall back.

## 8. Success measures and open product approvals

Measures must be defined and baselined before release. Candidate measures include successful supported-format open/edit/save, round-trip integrity, cold-start/open performance on representative hardware, crash-free sessions, recovery success, accessibility outcomes, offline task completion and dependency/security review coverage.

**Founder approval required before treating as binding:**
- Final target-user prioritization and validated research.
- Product-level MVP/release scope and release-blocking requirement selection.
- Measurable performance, reliability, accessibility and compatibility thresholds.
- Office/PDF/image/vector engines for production.
- Cross-platform timing and delivery commitments.
- Account, cloud sync, collaboration, analytics or cloud-AI capabilities.
- Commercial, nonprofit/legal, funding and distribution decisions beyond current governance/zero-spend constraints.

No dates are promised until capacity and release criteria are established.


## 10. FORMA AI product direction

The founder-directed AI product emphasis is students, studying, learning, revision and examination preparation, alongside document work, office productivity, reporting and business tasks. The intended experience is one integrated FORMA AI assistant with task-specific Study and Work workflows, not two separate AI applications.

AI should help users understand information, learn, create and improve work inside FORMA. It remains optional: core supported workflows must continue to work when AI is disabled or unavailable. User-selected content is supplied to AI only within an explicit task scope; generated content is reviewable and must not silently overwrite originals.

The detailed direction, proposed capabilities and scope exclusions are maintained in [FORMA AI Product Direction and Capabilities](FORMA_AI_PRODUCT_DIRECTION_AND_CAPABILITIES.md). The proposed architecture, UX flows, security boundaries and evaluation plan are maintained in [FORMA AI Architecture, Interaction and Evaluation Plan](FORMA_AI_ARCHITECTURE_AND_UX_PLAN.md).

**Model status:** No production model or runtime is approved. The isolated llama.cpp/Qwen3 work is an evaluation prototype only. Model choice requires comparative task-quality, licence/provenance, privacy/security and physical-device resource evidence. This section does not approve production integration, cloud AI, network research or changes to the existing YouTube boundary.

