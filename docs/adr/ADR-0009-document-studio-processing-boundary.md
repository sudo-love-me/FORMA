# ADR-0009: FORMA Document Studio processing boundary

- **Status:** Proposed
- **Date:** 2026-12-26
- **Decision owners:** FORMA maintainers
- **Related requirements:** FRM-015, FRM-020, FRM-032, FRM-057–FRM-064

## Context

FORMA already has a basic Android PDF reader and local PDF utilities. The reader currently uses framework `PdfRenderer` and renders a requested page to a bitmap. The project also has local PDF annotation and selectable-text extraction prototypes. These capabilities do not yet constitute a complete document workspace, and selectable-text extraction is not OCR.

The next increment needs a coherent user-facing workflow while protecting SAF file access, source documents, low-memory Android devices and offline-first behavior.

## Decision

Adopt a FORMA-owned **Document Studio** boundary for opened documents. The host application remains responsible for navigation, user-authorized SAF access, recent-file identity and destination selection. A PDF module/service is responsible for PDF-specific capabilities and declares each capability explicitly.

The initial milestone prioritizes direct PDF opening, bounded page navigation and page overview. Existing local annotation and text-extraction utilities may be surfaced only where their current behavior is accurately described and tested. PDF-to-image and PDF-to-DOCX/TXT exports must write separate outputs and disclose format/fidelity limits.

Before expanding the engine, separate these responsibilities:
1. UI and reader state.
2. PDF rendering and document operations.
3. SAF input/output and permission handling.
4. Temporary working-file lifecycle.
5. Operation validation, cancellation and error reporting.

## Alternatives considered

### Continue adding actions directly to MainActivity

Rejected as the long-term structure. It increases coupling between navigation, SAF access, rendering, conversion and UI state, making resource ownership and failure handling harder to test.

### Add a new PDF engine immediately

Deferred. The current PDF ADR-0006 already requires evaluating Jetpack PDF and alternatives. Adding PDFium/MuPDF or another parser before a measured prototype, licence review and security review would add maintenance and attack surface without established need.

### Send PDFs to a cloud conversion service

Rejected as the default. It conflicts with local-first privacy expectations and introduces document disclosure, network, provider and retention risks. Any future cloud capability must be a separately consented opt-in.

## Security and privacy impact

- Treat documents as untrusted input.
- Enforce file, page, dimension, pixel and memory limits before bitmap allocation.
- Perform parsing and rendering away from the main thread.
- Do not fetch remote resources or execute embedded scripts/attachments automatically.
- Do not log document content, title, path or extracted text.
- Preserve source files; export to a new user-selected destination.
- Validate completed output and handle provider failures without reporting false success.
- No network transfer in the initial implementation.

## Consequences

- The first milestone is intentionally narrower than a full PDF editor.
- PDF annotations must not be described as editing underlying PDF text.
- OCR, secure redaction, certificate-backed signatures and layout-faithful Word conversion remain out of scope until separately engineered and verified.
- The PDF engine choice remains governed by ADR-0006 and must be revisited with prototype evidence.

## Verification

- Unit tests for page index validation, size arithmetic, filename generation and output naming.
- Instrumentation tests for SAF permission loss, output cancellation and provider write failures.
- Corpus tests for valid, malformed, encrypted, large, image-only and mixed-orientation PDFs.
- Memory/resource tests for page rendering and reader closure.
- Offline/network inspection for local-only processing.
- Physical-device verification on Samsung Galaxy A33 and A07.
