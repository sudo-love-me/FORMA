# FORMA roadmap

This roadmap is directional. Dates are not promised until maintainers establish capacity and release criteria. All capabilities below are planned unless explicitly marked complete in project status.

## Stage 0 — Project and product foundation
- [x] Initialize public repository and baseline governance.
- [x] Select Apache-2.0 for project-owned code.
- [x] Establish initial Android application scaffold.
- [ ] Review and approve product requirements and architecture baseline.
- [ ] Complete competitive, dependency, licence, and threat-model reviews.
- [ ] Establish contributor-friendly reproducible build instructions.

## Stage 1 — Android workspace and file lifecycle
- [x] Initial Compose workspace with Home, Files, and Settings destinations.
- [x] Initial Android Storage Access Framework picker flow.
- [x] GitHub Actions Android build workflow.
- [ ] Obtain successful CI build and unit-test evidence.
- [ ] Add reproducible Gradle wrapper.
- [ ] Persist SAF URI permissions safely.
- [ ] Implement recent-file metadata and migrations.
- [ ] Implement reliable save, Save As, import/export, and error states.
- [ ] Add autosave/recovery design and tests.
- [ ] Add adaptive layouts, accessibility, and device verification.

## Stage 2 — PDF flagship
- [ ] Prototype native Android PDF viewing.
- [ ] Implement opening, page rendering, navigation, zoom, and rotation.
- [ ] Add robust handling for large, malformed, and encrypted files as supported.
- [ ] Add text search and selection where supported.
- [ ] Define annotation model and persistence.
- [ ] Evaluate page operations, forms, signatures, OCR, and advanced editing.
- [ ] Complete engine licence, security, and performance reviews.

## Stage 3 — Office feasibility and integration
- [ ] Prototype office engine candidates, beginning with LibreOfficeKit feasibility.
- [ ] Measure package size, startup time, memory, editing responsiveness, and fidelity.
- [ ] Evaluate alternatives and distribution conditions.
- [ ] Build a representative DOCX/XLSX/PPTX/ODF test corpus.
- [ ] Approve an engine through a documented architecture decision.
- [ ] Integrate Docs, Sheets, and Slides in vertical slices.

## Stage 4 — Connected creative modules
- [ ] Define Image Studio scope and editing model.
- [ ] Evaluate raster processing/rendering options.
- [ ] Define Vector Studio SVG model and editing scope.
- [ ] Evaluate vector rendering/editing options.
- [ ] Implement shared import/export and cross-module asset workflows.
- [ ] Verify scan-to-PDF and asset-to-document workflows.

## Stage 5 — Desktop expansion
- [ ] Validate desktop architecture and packaging.
- [ ] Implement Windows experience.
- [ ] Implement Linux experience.
- [ ] Verify keyboard, pointer, window resizing, accessibility, and file handling.

## Stage 6 — Optional connectivity
- [ ] Define opt-in synchronization architecture.
- [ ] Evaluate self-hosted deployment.
- [ ] Define encryption, identity, sharing, and conflict resolution.
- [ ] Implement only after threat model and privacy review.

## Stage 7 — Optional AI assistance
- [x] Record provider-independent, privacy-first AI architecture.
- [ ] Evaluate provider terms, privacy, cost, API stability, and regional processing.
- [ ] Define user consent and data-scope experience.
- [ ] Pilot one user-invoked AI task in a mature module.
- [ ] Add provider choice and secure credential storage.
- [ ] Prototype on-device inference on representative Android hardware.
- [ ] Add cross-module AI tasks only when quality and safety are demonstrated.

AI is not required for core editing, local file management, saving, export, or recovery. It remains disabled unless the user chooses to invoke or enable it.

## Release gates

No stage is complete solely because tasks are checked off. Each release must include:
- Reproducible build evidence.
- Automated test results.
- Manual verification record.
- Known limitations.
- Dependency, licence, and SBOM review.
- Security and privacy review appropriate to the change.
- Compatibility evidence for every advertised file operation.
- Release notes and migration notes.
