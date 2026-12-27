# FORMA Document Studio — Foundation Plan

**Status:** Proposed implementation baseline; review required  
**Repository baseline:** `main` (27 December 2026)  
**Related work:** Files workspace PR #28; Settings hub PR #27  
**Related requirements:** FRM-020, FRM-015, FRM-032, FRM-057 through FRM-064

## 1. User problem

A recent PDF currently leads into a minimal reading workflow. Users need a clear document workspace where they can read a PDF, move between pages, and discover operations that can actually be completed. A visible action must never imply an unsupported capability.

## 2. Product direction

Use **FORMA Document Studio** as the contextual workspace for an opened document. Keep the Files destination responsible for finding and organizing files; keep Scan responsible for capturing paper; open a document-specific Studio when the user opens a PDF.

The PDF experience should open directly into the document. Do not insert an unexplained intermediate “Go” screen. Keep page navigation controls distinct from document actions.

## 3. Delivery sequence

### Milestone A — Reader foundation

- Open a selected or recent PDF directly in the reader.
- Display the document name, current page and page count.
- Provide previous/next and validated page-number navigation.
- Add a page overview/thumbnail strip with bounded rendering and eviction.
- Preserve the source URI and never require a filesystem path.
- Show actionable errors for revoked SAF permission, unsupported/encrypted files and malformed documents.
- Keep rendering off the main thread and release renderer/descriptor/bitmap resources when no longer needed.

### Milestone B — Document actions

Expose only actions with implemented and tested behavior:
- Annotate: add supported text/drawing annotations and export a separate copy.
- Organize pages: rotate, extract, reorder, delete, split and merge only after each operation has explicit acceptance tests.
- Convert: PDF to page images and selectable-text DOCX/TXT where supported.
- Share/export: use Android's document creation and share flows with explicit destination selection.

Do not represent editing of original PDF text as available unless a real content-editing engine is implemented. Annotations are not equivalent to editing the underlying text.

### Milestone C — Conversion profiles

For PDF to images:
- Let the user choose all pages or a page range.
- Support PNG and JPEG with explicit quality/resolution choices.
- Produce one output image per selected page.
- For multiple outputs, save into a user-selected folder when supported by the selected SAF provider; otherwise offer individually named outputs or a ZIP only after a reviewed local ZIP workflow is implemented.
- Show output count and completion/failure state.

For PDF to Word:
- Reuse the existing local selectable-text extraction only where the document contains extractable text.
- Clearly disclose that layout, tables, columns, fonts and images may not be preserved.
- Do not label image-only/scanned PDFs as OCR-converted until an OCR engine has been selected, licensed, integrated and tested.

## 4. Interaction model

Reader header: Back, document title, overflow actions.  
Reader canvas: document page, zoom/fit controls when implemented.  
Page navigation: current page / total pages and page overview.  
Document actions: Edit/Annotate, Convert, Organize, Share/Export, Details.

Use progressive disclosure: show common actions first and group advanced operations in task-specific sheets or screens. Keep controls reachable above Android system navigation and support large font settings, screen readers and compact displays.

## 5. Security, privacy and data integrity

- Local processing is the default. No document content, filename, extracted text or page image may be uploaded.
- No cloud conversion, OCR or AI fallback. Any future remote processing requires separate disclosure and explicit consent.
- Treat PDF bytes and metadata as untrusted. Validate content type using both provider metadata and file signature where feasible; do not trust extension alone.
- Enforce bounded file size, page count, page dimensions, pixel allocation and concurrent render work. Reject values that overflow integer/bitmap calculations.
- Perform parsing/rendering on background dispatchers. Do not block Compose or the main thread.
- Do not execute embedded scripts, auto-open attachments or fetch remote resources.
- Preserve the original. Write exports to a new user-selected destination; never silently overwrite.
- Write to a temporary app-private output, validate completion, then copy/commit to the user-selected SAF destination. Clean temporary artifacts on cancellation/failure.
- Treat provider write failures and partial output as failures; never show success before close/flush and post-write validation complete.
- Do not log document content, file paths, titles or extracted metadata. Use event identifiers and non-PII status codes only.
- Review parser/library licence, maintenance and security advisories before adding dependencies.

## 6. Architecture constraints

Keep UI, PDF domain operations, SAF I/O and rendering lifecycle separate. Introduce a FORMA-owned PDF service/interface before adding more operations. Each operation must declare supported input/output MIME types, source-preservation behavior, memory limits, threading, cancellation, errors and tests.

Do not introduce Rust for orchestration or Compose UI. Consider Rust only for a measured CPU-intensive processing component with a stable boundary and a justified performance/security benefit; it is not a prerequisite for this milestone.

## 7. Acceptance and verification

- A recent PDF opens directly in FORMA without an intermediate confirmation screen.
- Page navigation rejects blank, malformed, zero, negative and out-of-range values without crashing.
- Page rendering is bounded; large documents do not allocate a full-resolution bitmap for every page.
- Closing or switching documents releases descriptors and cached bitmaps.
- A revoked SAF permission offers reselection and does not delete the source.
- Export cancellation, provider failure and malformed input never produce a success message or destroy the source.
- PDF-to-image conversion produces exactly one correctly named image per selected page.
- DOCX/TXT conversion reports whether selectable text was found and does not claim OCR.
- Offline tests confirm all local PDF operations work without network access.
- Automated build, unit, integration, lint and emulator tests pass; physical-device checks on Galaxy A33 and A07 remain separate release evidence.

## 8. Explicit non-goals for this foundation

- Guaranteed Microsoft Word layout fidelity.
- Editing the original PDF text stream.
- OCR until a reviewed on-device engine is selected.
- Cloud document processing or silent synchronization.
- Cryptographic digital signatures or security-grade redaction.
- Claims of support for every PDF feature or every malformed/encrypted document.

## 9. Current implementation boundary

- The bounded native PDF preview, page-count/file-size limits, render-size limits, page-number validation and bitmap lifecycle hardening are present on `main` through merged PR #63.
- The combined Android build, unit tests, lint and emulator smoke test passed on main commit `e35c76667624e91ca19218101681ded59fd14a91` (run #1149).
- The SAF folder browser remains a separate pending implementation; PR #68 is stale/conflicting and must be reconciled before integration.
- Page overview/thumbnails, zoom, rotation, full annotation workflow, page organization, PDF-to-image export and PDF-to-DOCX/TXT export are not claimed complete by the current reader.
- Physical-device acceptance on Samsung Galaxy A33 and A07 remains Not Run.

This plan is a product/engineering proposal. It does not imply that planned operations are already implemented.

