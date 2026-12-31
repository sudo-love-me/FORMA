# FORMA cross-module workflow specification

**Status:** Proposed experience specification  
**Purpose:** Ensure the six modules behave as one workspace rather than separate applications.

## Shared workspace contract

Every module should integrate with the same:
- Document identity and metadata service.
- User-controlled file access and storage locations.
- Recent files, favourites, search, and project organisation.
- Open, import, save, Save As, export, and share flows.
- Recovery and unsaved-change handling.
- Permission and privacy model.
- Accessibility, navigation, and notification patterns.

Modules may provide specialist editing interfaces, but they must not create competing file-management systems.

## Workflow WF-01 — Open, work, and save a file (P0)

1. User chooses a file from the workspace or Android document provider.
2. FORMA inspects available metadata and verifies the content type as safely as practical.
3. The document router selects a module only when the module declares the relevant capability.
4. The module opens the file and reports read-only or unsupported limitations.
5. User edits or views the content.
6. Save or export reports a confirmed result; the original is not silently replaced on failure.

**Acceptance:** Supported files open in the correct module; unsupported files receive a useful explanation; save failures do not masquerade as success.

## Workflow WF-02 — Scan to searchable PDF (P1)

1. User imports or captures pages using an approved scanning flow.
2. User can crop, rotate, reorder, and remove pages.
3. Optional image cleanup is applied as a reversible or previewable operation.
4. Optional OCR creates a searchable text layer.
5. User reviews page order and OCR limitations.
6. User exports a PDF to a chosen destination.

**Acceptance:** Original captures remain recoverable until export succeeds; OCR status and language limitations are visible; all processing can be cancelled safely.

## Workflow WF-03 — PDF to document or presentation (P1)

1. User opens a PDF in FORMA PDF.
2. User selects text, a page, or an image where extraction is supported.
3. User chooses a target module and insertion location.
4. The target module imports the selected content with a preview.
5. User reviews layout and saves a new output.

**Acceptance:** The source PDF remains unchanged; unsupported extraction is clearly explained; the target file is saved as a new or explicitly chosen destination.

## Workflow WF-04 — Spreadsheet to presentation (P2)

1. User selects a data range or chart in FORMA Sheets.
2. User previews a chart/table export.
3. User sends it to FORMA Slides as an editable or clearly labelled image/vector asset, depending on supported capability.
4. User adjusts placement and presentation styling.
5. User saves the presentation.

**Acceptance:** The transfer preserves the selected data representation and identifies whether the inserted object remains editable.

## Workflow WF-05 — Image or vector asset into office document (P1)

1. User opens or creates an asset in Image Studio or Vector Studio.
2. User chooses export format, resolution, transparency, and colour options supported by that module.
3. User inserts or shares the asset into Docs or Slides.
4. The receiving module previews the result and reports any conversion.

**Acceptance:** Export dimensions and format are explicit; transparency and vector fidelity are tested; the original asset remains available.

## Workflow WF-06 — AI-assisted task with explicit consent (P2)

1. User invokes an AI action in the current module.
2. FORMA identifies the selected provider and whether processing is on-device or remote.
3. Before remote transfer, FORMA previews the content scope and asks for consent when required by the privacy design.
4. User may cancel, redact, or narrow the selection.
5. The AI response is shown as a suggestion or preview, not silently applied.
6. User reviews and explicitly inserts, applies, or rejects the result.

**Acceptance:** No document content is sent without a user-initiated action and appropriate disclosure; cancelling prevents the request where technically possible; AI failure leaves the document unchanged.

## Shared failure behaviour

- Preserve source files on failed imports, exports, and conversions.
- Show actionable error messages without leaking sensitive document contents.
- Keep progress and cancellation consistent.
- Record recovery state before destructive transformations where possible.
- Handle unavailable target modules and providers gracefully.

## Implementation order

Implement the shared file lifecycle before connecting complex workflows. Each workflow must be delivered as an end-to-end vertical slice with tests across source module, target module, and storage provider.