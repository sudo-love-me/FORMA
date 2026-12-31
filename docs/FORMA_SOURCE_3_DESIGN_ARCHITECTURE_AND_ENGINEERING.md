# FORMA Source 3 of 5 — Master Design, Architecture and Engineering Standard

**Document ID:** FORMA-SOURCE-03  
**Version:** 1.0 — Consolidated technical baseline  
**Prepared:** 29 December 2026  
**Supersedes for ChatGPT Project source use:** Separate uploaded FORMA Master Design & Engineering Standard v1.0 and repository architecture/design-system references, while preserving the original standard's technical requirements.  
**Governance precedence:** Source 1 and the accepted solo-maintainer addendum supersede conflicting historical team-governance text in the original MDES.

## 1. Purpose and status

This source consolidates the technical, product-design, interaction, architecture and implementation requirements of FORMA-MDES-001 v1.0 with the current repository architecture facts and decisions. It is an internal project standard informed by public Apple, NASA and ECSS guidance. It does not reproduce those standards and does not confer certification, accreditation or compliance.

Use MUST/SHALL for mandatory controls, SHOULD for recommended practice (material deviations need a reason), and MAY for optional practices. Current-state facts, adopted decisions, proposals and unknowns are distinguished below.

## 2. Product design and interaction principles

### 2.1 Human-centered productivity UX
- Every screen and feature serves a clear user task; avoid complexity without user value.
- Preserve user agency with clear status, predictable navigation, undo/recovery where practical and explicit destructive actions.
- Explain permissions and data use; avoid deceptive prompts and hidden uploads.
- Use recognizable native platform conventions.
- Support different screen sizes, accessibility settings, input methods and workflows.
- Use clear hierarchy, concise labels and progressive disclosure.
- Polish typography, spacing, state handling, performance, motion and errors.
- Keep productivity density readable and touchable.

FORMA may learn from publicly observable productivity patterns (unified entry point, document categories, recent files, quick creation, task-oriented tools) but must not copy WPS or other proprietary branding, code, icons, layouts, text, assets or trade dress.

### 2.2 Navigation and visual system
- Document the primary navigation model and keep it consistent.
- Users must know current location, safe return path and action destination.
- Avoid duplicate destinations and inconsistent back-stack behavior.
- Treat search, recent files and pinned/favorite content as first-class navigation paths.
- Use approved FORMA brand assets; do not silently replace the logo.
- Define semantic design tokens for background, surface, text, border, accent, success, warning and error.
- Maintain readable contrast, scalable typography, repeatable spacing and purposeful motion.
- Respect reduced-motion settings; motion must not delay task completion.

### 2.3 Accessibility
Interactive elements MUST have meaningful accessible names and roles. State must not be conveyed by color alone. Support system font scaling, readable contrast, sufficiently large touch targets, screen readers, logical focus order, keyboard navigation where applicable and reduced motion. Real-device accessibility testing is required; automated checks alone are insufficient.

## 3. Architecture principles

- **Modularity:** separate responsibilities and define clear feature/shared-service boundaries.
- **Separation of concerns:** UI, domain rules, persistence, file access and external services should not be unnecessarily entangled.
- **Single source of truth:** avoid duplicated state and competing representations.
- **Least privilege:** request only permissions required for a user-visible action.
- **Offline-first:** local operations do not depend on network unless inherently required.
- **Interoperability:** file formats and external systems use explicit adapters and tested contracts.
- **Replaceability:** isolate vendor-specific engines so alternatives do not force unrelated rewrites.
- **Data integrity:** source files remain intact until output is complete and verified.
- **Traceability:** user need → requirement → design/architecture → task/commit → test/result → release.

## 4. Current implementation architecture — facts, not target claims

The current Android application uses Kotlin, Android SDK and Jetpack Compose. Android platform integrations, including file selection through Storage Access Framework (SAF), are owned by the Kotlin application. The PDF prototype uses Android framework `PdfRenderer`. Core direction is offline-first; no production cloud document-processing path or production AI runtime is approved.

| Area | Current fact/decision | Status |
|---|---|---|
| Android host/UI | Kotlin, Android SDK, Jetpack Compose | Current implementation |
| File selection | Android SAF | Implemented prototype; provider/device validation remains |
| PDF viewing | Android `PdfRenderer` | Prototype; rendering/navigation exist; advanced editing absent |
| Local metadata/drafts | Existing app-private/local mechanisms | Selected workflows only; not a general document database |
| Background work | No general WorkManager architecture baselined | Evaluate per use case |
| Office engine | No DOCX/XLSX/PPTX/ODF editing engine integrated | Not approved |
| Local AI | llama.cpp selected for isolated prototype evaluation by ADR-001 only | No production runtime/model |
| Rust | ADR-0007 allows selective evaluation only | No NDK/JNI/Cargo runtime approved |
| Desktop | No Windows/Linux application | Not implemented |
| Shared UI/domain | Evaluate only against concrete reuse cases | No blanket KMP commitment |

### 4.1 Logical component model

1. Application shell: lifecycle, navigation, adaptive layout, theme and settings.
2. Workspace: projects, recent files, search and user-facing organization.
3. Document domain: stable identity, metadata, MIME resolution and capabilities.
4. Storage access: SAF URI permissions, provider interaction, import/export.
5. Document router: selects a module based on verified type and capability.
6. Engine adapters: isolate office, PDF, raster and vector implementations.
7. Persistence: metadata, preferences, recovery checkpoints and migrations.
8. Security boundary: file validation, untrusted-content handling and permission controls.

This is the logical architecture target; diagrams must be reconciled with actual code before being represented as implemented.

### 4.2 File lifecycle
- Use provider URIs; do not assume filesystem paths.
- Treat provider metadata as untrusted and potentially incomplete.
- Verify content/type before complex parsing; extension alone is insufficient.
- Keep temporary working data in app-private storage with explicit cleanup/recovery.
- Preserve source until save/export is fully written and verified.
- Handle revoked permissions, moved files, unavailable providers and read-only sources.
- Never report save success before provider operation completion.

### 4.3 Engine adapter contract
Every specialist engine must declare supported MIME/extensions; view/edit/search/export/print/annotation capabilities; read/write behavior; save/recovery semantics; threading/memory needs; native ABI/platform requirements; licence/attribution/redistribution obligations; security update and maintenance ownership.

Production integration gate:
1. Licence and distribution review.
2. Security/vulnerability review.
3. Maintenance/update assessment.
4. Android compatibility prototype.
5. Performance and memory measurements.
6. Representative document fidelity/regression tests.
7. Written accepted ADR.

## 5. Interfaces, dependencies and persistence

Document module APIs, file-format boundaries, schemas and network interfaces. Pin and review dependency versions, licences, maintenance, security history and transitive dependencies. Do not add trivial-function dependencies without evaluating native/existing capabilities. Define compatibility and migration behavior before persisted-data changes.

Kotlin/Jetpack Compose remains the Android host. Rust is not a blanket requirement. Follow ADR-0007: bounded specialist evaluation after representative benchmarks; no NDK/JNI/Cargo runtime without a separate approval decision.

## 6. Reliability and failure handling

FORMA must preserve user work, fail visibly and recover safely:
- No silent data loss; save/export/import/conversion failures must be communicated.
- Optional network/service failure must not disable unrelated offline functions.
- Interrupted/failed operations leave original data intact whenever feasible.
- Identical supported inputs should produce predictable results.
- Diagnostics must help locate faults without exposing private content.
- Use atomic writes or safe-save strategies where supported.
- Define backup/restore/undo/recovery for destructive operations.
- Test interrupted operations, low storage, revoked permissions and process termination.

For high-impact workflows, record a lightweight FMEA: failure mode, user/system effect, cause, detection, severity, likelihood, mitigation, owner and residual risk. Incident handling prioritizes stopping harm, preserving privacy-safe evidence, assessing scope, recording a defect, fixing on a branch with regression tests, verifying and communicating impact.

## 7. Architecture Decision Records and change control

Material architecture choices belong in `docs/adr/` using sequential `ADR-NNNN` identifiers. Each ADR records status (proposed/accepted/superseded), context, decision, alternatives, consequences, security/privacy/accessibility impact, date and verification. Superseded decisions remain in history.

A change request identifies user problem/value, affected requirements/screens/modules/data/integrations, security/privacy/accessibility/compatibility/performance/regression impact, options/trade-offs/recommendation and decision owner. Update controlled documentation and tests in the implementation PR.

## 8. Technical review gates

- **Concept:** Is the user need real and scope clear? Were alternatives considered?
- **Requirements/design:** Are requirements testable? Are UX, privacy and accessibility covered?
- **Architecture:** Are boundaries, dependencies, migrations and failure modes understood?
- **Implementation:** Does the diff match scope? Is it maintainable? Are tests/docs updated?
- **Release readiness:** Do verification, validation, security and compatibility evidence support release?
- **Post-release:** What failed or needs improvement? Are follow-ups tracked?

Reviews are proportionate. A small text correction does not need formal architecture review; a parser, cloud-AI path, authentication boundary or storage migration does.

## 9. Configuration and release engineering

Controlled items include source code, build scripts, dependency manifests, CI workflows, requirements, architecture diagrams, ADRs, design tokens, tests, test data, reports, release artifacts and signing/deployment configuration. Signing secrets stay outside source control.

Each release record identifies version, source commit, build environment, included changes, test evidence, known issues and recovery guidance. PRs include requirement/task IDs, user value, scope, UI evidence where useful, exact tests, security/privacy/accessibility/compatibility impact, limitations, migration and rollback notes.

## 10. Tailoring and standards references

Apply lightweight records to low-risk changes and deeper analysis to migrations, security boundaries, parsers, cloud processing, authentication and destructive operations. Do not claim NASA, ECSS, AS9100, ISO or aerospace compliance without formal assessment. Public reference material informs this standard; verify current revision and applicability before claiming alignment:
- Apple Human Interface Guidelines: https://developer.apple.com/design/human-interface-guidelines/
- NASA Systems Engineering Handbook: https://www.nasa.gov/reference/systems-engineering-handbook/
- NASA NPR 7123.1B: https://nodis3.gsfc.nasa.gov/displayAll.cfm?Internal_ID=N_PR_7123_001B_&page_name=ALL
- ECSS-E-ST-10C Rev.1: https://ecss.nl/standard/ecss-e-st-10c-rev-1-system-engineering-general-requirements-15-february-2017/
- ECSS-E-ST-40C Rev.1: https://ecss.nl/standard/ecss-e-st-40c-rev-1-software-30-april-2025/
- ECSS-Q-ST-80C Rev.2: https://ecss.nl/standard/ecss-q-st-80c-rev-2-software-product-assurance-30-april-2025/

## 11. Source lineage

Consolidates the uploaded `FORMA_Master_Design_and_Engineering_Standard_v1.0.docx`, current `docs/ARCHITECTURE.md`, design-system and UX references, and relevant architecture decisions. The original DOCX remains historical reference material; this source preserves its technical/design intent while Source 1 governs current solo-founder authority. No standard certification or complete architecture implementation is implied.
