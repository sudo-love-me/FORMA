# FORMA product differentiation strategy

**Status:** Product strategy baseline for review  
**Scope:** Android-first workspace; Windows and Linux follow later  
**This document describes intended direction, not shipped capabilities.**

## Positioning

FORMA aims to be the most coherent local-first productivity and creative workspace on Android: one place to work with office documents, PDFs, raster images, and vector artwork, with a credible path to desktop.

FORMA should not compete by matching every feature of every office suite. It should win through the quality of the workspace, dependable file handling, connected workflows, mobile ergonomics, interoperability, and user trust.

**Product promise:** One workspace. Every idea. Your files, your control.

## Differentiation pillars

### D1 — One workspace, not a collection of disconnected apps
Shared home, file browser, search, recent activity, favourites, import/export, settings, accessibility, and document lifecycle should work consistently across modules.

**Value:** Users learn one environment and can move between tools without repeatedly managing files.

### D2 — Local-first and dependable
Core local workflows should not require an account, subscription, network connection, or vendor cloud. Autosave, recovery, explicit save outcomes, and conflict-safe file handling are foundational quality requirements.

**Value:** Reliability and user control are product behaviour, not marketing claims.

### D3 — PDF as the first flagship workflow
Prioritise a useful reader and practical document operations before attempting advanced PDF content editing. The intended progression is reading, navigation, search, annotations, page operations, forms/signatures, scan/OCR, then advanced editing subject to engine feasibility.

**Value:** PDF provides a focused, useful product milestone and connects naturally to office and creative workflows.

### D4 — Connected creative workflows
Design for workflows such as scan → clean → OCR → searchable PDF → extract image → edit → insert into a document or presentation → export. The shared workspace should make these transitions predictable and preserve source files.

**Value:** The whole is more useful than six unrelated editors.

### D5 — Serious mobile productivity
Support phone-first basics and progressively richer tablet and desktop experiences: keyboard shortcuts, stylus, pointer, drag-and-drop where supported, split-screen, adaptive navigation, and accessible controls.

**Value:** Mobile should be a first-class work environment, not a compressed desktop interface.

### D6 — Trust through open development
Maintain transparent roadmaps, issue tracking, contribution rules, reproducible builds, dependency inventories, licence notices, security reporting, and documented limitations.

**Value:** Users can inspect how the product is built and what its dependencies require.

### D7 — FORMA Local Intelligence
AI should be local-first: prefer on-device processing and offline specialist tools when an appropriately licensed implementation meets quality and device requirements. Cloud providers are optional extensions, disabled by default, and never silent fallbacks. Users can inspect model provenance and licences, manage downloads, and disable AI. No document content leaves the device without explicit consent; core workflows remain fully useful without AI.

**Value:** Useful intelligence that respects user files, offline use, privacy, and device choice.

## Competitive strategy options

| Strategy | Feasibility | Cost / complexity | Long-term value | Recommendation |
| --- | --- | --- | --- | --- |
| Native-quality Android workspace and file lifecycle | High | Medium | High | First priority |
| Connected PDF-to-office-to-creative workflows | Medium | High | Very high | Build incrementally after foundation |
| Local-AI-first intelligence | Medium-low initially; depends on model/runtime and device benchmarks | High; model governance and Android optimisation required | High if useful offline tasks are delivered | Establish interfaces and governance early; implement incrementally |
| Optional cloud AI adapters | Medium | Medium | Supplemental value for users who choose remote processing | Defer until local workflows exist; explicit consent only |
| Self-hosted sync and collaboration | Medium-low | Very high | High | Defer until local data model is dependable |
| Feature-for-feature parity with major desktop suites | Low | Very high | Unclear | Do not pursue as the primary strategy |

## Prioritisation rules

1. Prefer improvements that benefit every module.
2. Do not add a dependency before its licence, security, maintenance, and performance costs are understood.
3. Prove workflows with prototypes and user testing before expanding scope.
4. Keep the basic product useful without accounts, cloud services, or AI.
5. Publish compatibility claims only when supported by a repeatable test corpus.
6. Prefer polished, reliable core tasks over a large unfinished feature list.

## Success measures to baseline

- Time and success rate for opening, editing, saving, and exporting common files.
- Crash-free sessions and successful recovery after interrupted work.
- Round-trip preservation for supported file formats.
- Performance on representative low-, mid-, and high-tier Android devices.
- Completion of key workflows without network access.
- Accessibility audit findings and resolution rate.
- Number of critical workflows that require no account or cloud.
- User understanding and control of any AI or network data transfer.

## Acceptance criteria

- Product roadmap milestones map to one or more differentiation pillars.
- New major features state the user problem, expected value, cost, and measurable acceptance criteria.
- No proposed capability is described as shipped until implementation and verification evidence exist.
- Product direction and platform priorities remain consistent across the README, roadmap, requirements, and architecture documents.
