# FORMA roadmap

This roadmap is directional. Dates are not promised until maintainers establish capacity and release criteria.

## Stage 0 — Project foundation
- [x] Initialize public repository.
- [x] Add project overview and initial governance documents.
- [x] Add issue and pull request templates.
- [x] Select and publish Apache-2.0 for project-owned code.
- [ ] Review and approve the product requirements baseline.
- [ ] Review architecture decisions and dependency policy.

## Stage 1 — Android workspace
- [x] Commit initial Android Gradle application scaffold.
- [x] Add initial Compose workspace with Home, Files, and Settings destinations.
- [x] Add initial SAF document picker flow.
- [x] Add GitHub Actions Android build workflow.
- [ ] Obtain successful CI build and unit-test results.
- [ ] Add reproducible Gradle wrapper for Android Studio and local builds.
- [ ] Implement persistent SAF URI permissions.
- [ ] Implement recent-file metadata persistence and migrations.
- [ ] Implement adaptive layouts, accessibility, and settings.
- [ ] Add automated unit and instrumented tests.

## Stage 2 — PDF foundation
- [ ] Prototype Jetpack PDF reader candidate.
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
