# FORMA document compatibility test programme

**Status:** Proposed test programme  
**Applies to:** Docs, Sheets, Slides, PDF, Image Studio, and Vector Studio

## Purpose

Compatibility must be measured and described honestly. File extensions alone do not establish that a document can be viewed, edited, or round-tripped without loss.

## Test corpus governance

Maintain a versioned corpus with:
- Small, typical, large, and stress documents.
- Realistic formatting, tables, charts, images, fonts, page sizes, and metadata.
- Valid, malformed, and edge-case files for defensive parser testing.
- Public-domain, synthetic, or explicitly licensed fixtures.
- Provenance and licence metadata for every fixture.
- Expected renderings, structural assertions, and known limitations.

Do not commit confidential user documents or fixtures without redistribution rights.

## Format and operation matrix

For each format, record support separately for:
- Detect/open.
- View/render.
- Search and text extraction.
- Edit.
- Save in original format.
- Export to another format.
- Print/share.
- Metadata and embedded object preservation.

Candidate formats include DOCX, XLSX, PPTX, ODT, ODS, ODP, PDF, common raster formats, and SVG. Inclusion in this list is not a claim of support.

## Test dimensions

### Structural fidelity
- Text, paragraph styles, tables, formulas, charts, slide objects, vector paths, and page structure.
- Embedded objects, links, metadata, and relationships.

### Visual fidelity
- Pagination, line wrapping, fonts, image placement, transparency, colour, charts, and rendering consistency.
- Compare at defined viewport, scale, and font availability.

### Round-trip integrity
- Open → save without edits.
- Open → edit supported content → save.
- Export to another format.
- Reopen saved output in FORMA and at least one independent reference application where available.

### Robustness
- Large files, malformed inputs, unsupported features, missing fonts, interrupted writes, read-only providers, and low-memory conditions.

### Performance
- Open time, first-page/first-frame time, scroll/render latency, save/export time, memory, and battery/thermal impact.

## Severity levels

- **Blocker:** data loss, corruption, security issue, or inability to open a file claimed as fully supported.
- **Critical:** major structural or visual loss in a supported workflow.
- **Major:** important feature degradation with no safe workaround.
- **Minor:** limited visual or metadata discrepancy with documented impact.
- **Informational:** known unsupported feature or harmless difference.

## Reporting template

Every compatibility result should record:
- Test ID and corpus version.
- FORMA version and engine version.
- Device, OS, and configuration.
- Input fixture and licence/provenance.
- Operation sequence.
- Expected and observed outcome.
- Structural and visual comparison evidence.
- Severity and reproducibility.
- Whether the issue is upstream, adapter, or FORMA-owned.
- Resolution status.

## Release acceptance

- No unresolved blocker defect.
- Critical defects are fixed or release-blocking unless a maintainer-approved exception documents user impact and mitigation.
- The published support matrix matches verified test results.
- Lossy conversion is disclosed before the user commits to it.
- Regression fixtures are added for fixed defects where redistribution rights permit.

## Public reporting

Publish the supported-format matrix and known limitations. Do not use broad labels such as “full Office compatibility” without a defined corpus, operations matrix, and repeatable evidence.