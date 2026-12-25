# FORMA roadmap

This roadmap is directional. Dates are not promised until maintainers establish capacity and release criteria.

## Stage 0 — Project foundation
- [x] Initialize public repository.
- [x] Add project overview and initial governance documents.
- [x] Add issue and pull request templates.
- [ ] Select and publish the project source licence.
- [ ] Review and approve the product requirements baseline.
- [ ] Review architecture decisions and dependency policy.

## Stage 1 — Android workspace
- [ ] Establish reproducible Android build and CI.
- [ ] Implement adaptive application shell and navigation.
- [ ] Implement theme, accessibility foundations, and settings.
- [ ] Implement workspace and recent-file experience.
- [ ] Implement SAF-based import and export.
- [ ] Add document metadata persistence and migrations.
- [ ] Add automated unit and instrumented tests.

## Stage 2 — PDF foundation
- [ ] Implement PDF document opening and page rendering.
- [ ] Add page navigation, zoom, fit modes, and rotation.
- [ ] Add robust handling for large and malformed files.
- [ ] Add search architecture and text selection where supported.
- [ ] Define annotation data model and persistence.
- [ ] Evaluate PDF editing/export engines and licences.
- [ ] Verify on representative Android devices.

## Stage 3 — Office feasibility and integration
- [ ] Prototype LibreOfficeKit integration.
- [ ] Measure package size, startup time, memory, and rendering performance.
- [ ] Evaluate document fidelity with a representative test corpus.
- [ ] Complete licence, security, and maintenance reviews.
- [ ] Decide whether to proceed, adapt, or select an alternative.
- [ ] Integrate Docs, Sheets, and Slides only after approval.

## Stage 4 — Creative tools
- [ ] Define Image Studio editing scope and document model.
- [ ] Evaluate raster processing and rendering options.
- [ ] Define Vector Studio SVG model and editing scope.
- [ ] Evaluate vector rendering and editing options.
- [ ] Integrate creative workflows with shared workspace/file lifecycle.

## Stage 5 — Desktop expansion
- [ ] Validate desktop architecture and packaging strategy.
- [ ] Implement Windows experience.
- [ ] Implement Linux experience.
- [ ] Test keyboard, pointer, window resizing, and accessibility.

## Stage 6 — Optional connectivity
- [ ] Define opt-in synchronization architecture.
- [ ] Evaluate self-hosted deployment model.
- [ ] Define encryption, identity, sharing, and conflict resolution.
- [ ] Implement only after threat model and privacy review.

## Release gates

No stage is complete solely because tasks are checked off. Each release must include:
- Reproducible build evidence.
- Automated test results.
- Manual verification record.
- Known limitations.
- Dependency and licence inventory.
- Security review appropriate to the change.
- Release notes and upgrade/migration notes.
