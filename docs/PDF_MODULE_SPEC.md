# FORMA PDF module specification

**Status:** Proposed product and technical baseline  
**Milestone:** PDF foundation  
**Requirement links:** FRM-020, FRM-015, FRM-030, FRM-032, FRM-041

## 1. Purpose

FORMA PDF is the first full document module. It should provide a dependable reading experience first, then grow into professional PDF workflows without pretending that basic rendering equals full PDF editing.

## 2. Initial release scope

### Reader essentials
- Open PDFs selected through Android's document picker.
- Display page count and current page.
- Navigate between pages.
- Scroll continuously and move to a selected page.
- Zoom, fit width, and fit page.
- Rotate view without modifying the source.
- Handle large documents without rendering every page at full resolution at once. The current reader caps each rendered page to 6 million pixels, rejects page dimensions above 20,000 units and rejects documents above 20,000 pages.
- Close documents cleanly and release rendering resources.
- Show understandable errors for unsupported, encrypted, damaged, or inaccessible files.

### Reader usability
- Preserve reading position for recently opened documents.
- Provide a lazy page-thumbnail strip for page selection. Render thumbnails only as list items enter composition, with small bounded bitmaps and disposal when items leave the composition.
- Support system accessibility services and sensible content descriptions.
- Adapt to phone, tablet, and resizable desktop windows.
- Keep controls contextual and unobtrusive.

### Search and selection
- Evaluate text search, selectable text, copy, and link interaction.
- Clearly indicate when text extraction or selection is unavailable.
- Do not claim OCR unless an OCR capability is separately implemented and tested.

## 3. Later professional capabilities

These are not part of the initial reader completion gate:
- Text and freehand annotations.
- Highlight, underline, and strike-through.
- Comments and annotation management.
- Form filling and form appearance.
- Page insertion, deletion, reordering, and extraction.
- Merge and split.
- Redaction.
- Digital signatures and certificate validation.
- OCR and searchable scans.
- Compression and optimization.
- Password and permissions workflows.
- Batch processing and export profiles.

Each feature requires its own requirements, fidelity tests, security review, and licence assessment. Redaction and digital signatures are especially sensitive and must not be represented as secure until independently validated.

## 4. Technical approach

Evaluate the Jetpack PDF viewer library (androidx.pdf) as the preferred ready-made Android reader UI, with Android framework PdfRenderer as the lower-level fallback or extension point.

The platform PDF APIs have evolved beyond basic page rasterization. API 35 added capabilities including form information, text and content access, and document writing. Compatibility varies by Android version and extension level, so the application must feature-detect capabilities rather than assume they exist on every device.

A custom reader should only be built where the Jetpack component does not meet a documented requirement. Avoid duplicating complex rendering, pagination, and annotation UI without a measurable reason.

## 5. Security and privacy

- Treat every PDF as untrusted input.
- Perform parsing and rendering away from the main UI thread.
- Investigate isolated-process rendering for untrusted documents.
- Enforce resource limits for page count, dimensions, file size, and bitmap allocation.
- Do not load remote resources automatically.
- Do not execute embedded scripts or launch external actions without user consent.
- Do not send documents to network services for rendering, OCR, or conversion without explicit consent.
- Preserve the source file until a successful export is confirmed.
- Avoid logging document contents, paths, or sensitive metadata.

## 6. Performance expectations

Numerical thresholds will be set after testing representative low-, mid-, and high-tier Android devices. The implementation must measure:
- Cold open time.
- Time to first visible page.
- Page navigation latency.
- Peak memory during scrolling and zoom.
- Large-document stability.
- Battery and thermal impact during extended use.
- Resource cleanup after closing documents.

Use bounded page rendering and caching. Cache entries must be evictable under memory pressure.

## 7. Current implementation status\n\nThe Document Studio reader foundation now opens a PDF directly, shows its provider display name, renders the current page, provides previous/next and validated page-number navigation, and offers lazy page-thumbnail navigation. Rendered bitmaps are bounded and released when their Compose owner leaves composition. These are implementation claims for the feature branch only; automated CI and physical-device verification remain pending until the branch build is evaluated.\n\nThe current reader does not yet provide zoom gestures, text search/selection, annotations from within the reader, editing of underlying PDF text, page reordering, OCR, or PDF-to-image conversion. Existing Discover tools are separate workflows and should not be mistaken for reader-integrated actions.\n\n## 8. Acceptance criteria

The PDF reader milestone is complete only when:
1. A valid test corpus opens without corrupting source files.
2. Page navigation, zoom, fit modes, and rotation work on supported devices.
3. Large-document tests do not cause uncontrolled memory growth.
4. Malformed and inaccessible files fail gracefully.
5. Lifecycle changes and document closing release resources.
6. Accessibility checks cover the primary reader workflow.
7. Offline reading works for locally available files.
8. Supported Android versions and API limitations are documented.
9. Licence and dependency inventory is complete.
10. Build, automated test, and physical-device verification evidence is attached to the milestone.

## 9. Test corpus

Create a redistributable corpus covering:
- Single- and multi-page PDFs.
- Mixed page sizes and orientations.
- Embedded fonts and images.
- Vector-heavy pages.
- Scanned/image-only pages.
- Links and bookmarks.
- Forms and annotations.
- Password-protected documents.
- Damaged and truncated files.
- Very large page counts and high-resolution images.
- Unicode and right-to-left text.

Only use samples with documented redistribution rights. Do not commit confidential or personal documents.
