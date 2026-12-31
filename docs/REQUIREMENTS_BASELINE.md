# FORMA initial requirements baseline

**Status:** Draft for review. IDs are stable; wording and priority may change through documented review.

Priority: P0 = essential foundation, P1 = core product, P2 = later capability.

## Product and platform

| ID | Priority | Requirement | Acceptance criteria |
| --- | --- | --- | --- |
| FRM-001 | P0 | FORMA shall provide a unified workspace for its supported modules. | A user can navigate between available modules through one consistent application shell. |
| FRM-002 | P0 | Android shall be the first supported platform. | A reproducible Android build and device verification record exist before an Android release. |
| FRM-003 | P1 | The UI shall adapt to compact and expanded window sizes. | Navigation and content layout remain usable on phone and tablet-sized windows. |
| FRM-004 | P1 | FORMA shall provide consistent accessibility semantics. | Core navigation and file workflows are testable with Android accessibility services. |

## Files and documents

| ID | Priority | Requirement | Acceptance criteria |
| --- | --- | --- | --- |
| FRM-010 | P0 | Users shall select files through Android's supported document access mechanisms. | Open/import works with supported SAF providers without assuming filesystem paths. |
| FRM-011 | P0 | FORMA shall preserve user control of source files. | Opening a file does not silently move, delete, or upload it. |
| FRM-012 | P0 | FORMA shall handle revoked or unavailable document permissions. | The user receives a clear recovery path to reselect the document. |
| FRM-013 | P1 | FORMA shall maintain a local recent-file list. | Recent entries survive app restart and can be removed without deleting source files. |
| FRM-014 | P1 | FORMA shall route supported documents to an appropriate module. | MIME/type routing is tested and unknown formats are not falsely identified as supported. |
| FRM-015 | P1 | FORMA shall provide explicit save and export workflows. | Save/export reports success only after provider write completion and preserves the source on failure. |

## Editing and interoperability

| ID | Priority | Requirement | Acceptance criteria |
| --- | --- | --- | --- |
| FRM-020 | P1 | FORMA shall provide PDF viewing. | A supported PDF can be opened, rendered, navigated, and closed without corrupting the source. |
| FRM-021 | P1 | FORMA shall support office document editing through a reviewed engine. | The chosen engine passes licence review, representative fidelity tests, and Android performance tests. |
| FRM-022 | P2 | FORMA shall provide raster image editing. | A documented set of editing operations can be performed and exported without altering the source until save is confirmed. |
| FRM-023 | P2 | FORMA shall provide vector editing based on interoperable formats. | SVG import, editing, and export pass a defined compatibility corpus. |

## Privacy and security

| ID | Priority | Requirement | Acceptance criteria |
| --- | --- | --- | --- |
| FRM-030 | P0 | Core local workflows shall not require an account or network connection. | Open, edit (where implemented), and save local documents work in an offline test. |
| FRM-031 | P0 | Third-party dependencies shall undergo licence and security review. | Each shipped dependency is recorded with version, licence, source, and review status. |
| FRM-032 | P0 | Untrusted documents shall be treated as potentially malicious input. | Parsing occurs behind documented validation and error-handling boundaries; security tests cover malformed inputs. |
| FRM-033 | P1 | Network features shall be opt-in and clearly disclosed. | No sync or sharing traffic occurs without the relevant user action and configuration. |

## Quality and traceability

| ID | Priority | Requirement | Acceptance criteria |
| --- | --- | --- | --- |
| FRM-040 | P0 | Product requirements shall trace to design, implementation, and verification. | Each approved requirement has linked design decisions, implementation references, and test evidence. |
| FRM-041 | P0 | Releases shall publish known limitations. | Release notes identify unsupported formats, unverified workflows, and known defects. |
| FRM-042 | P1 | The project shall maintain a representative document test corpus. | Tests include valid, malformed, large, and edge-case samples with redistribution rights documented. |

## Change control

- Requirements are drafts until reviewed.
- Do not remove or reuse IDs; mark superseded requirements and add replacement IDs.
- Every requirement change should include rationale and impact on design, tests, and roadmap.
- Acceptance criteria must be observable and verifiable.

| FRM-043 | P1 | Users shall be able to choose List or Grid presentation for Recent Files. | The selected layout is applied consistently, remains usable on compact screens and with accessibility services, and the preference is remembered. |
| FRM-044 | P1 | Users shall be able to show or hide the Recent Files section. | A clearly labelled, accessible disclosure control expands and collapses the section without deleting or changing recent-file records; the preference is remembered. |
| FRM-045 | P1 | Each user-facing module shall provide discoverable, module-specific in-app guidance. | A user can open and revisit concise instructions for the current module; guidance explains core actions and does not block normal work. Initial coverage includes FORMA Docs. |
| FRM-046 | P1 | The Presentation module shall provide finished sample presentations as templates/examples. | Users can preview and open clearly labelled sample presentations, inspect a complete multi-slide result, and start their own work without modifying the bundled original sample. |
| FRM-057 | P1 | FORMA shall open supported recent PDFs directly in its in-app reader. | Selecting a recent PDF opens the document itself without an unexplained intermediate confirmation screen; revoked access provides a reselection path. |
| FRM-058 | P1 | The PDF reader shall provide bounded page navigation and page overview. | Users can navigate valid page numbers and inspect page thumbnails; invalid input is rejected and rendering remains bounded for large documents. |
| FRM-059 | P1 | PDF operations shall preserve the original source by default. | Every edit or conversion writes to a separate user-selected output; cancellation or provider failure leaves the source unchanged. |
| FRM-060 | P1 | PDF-to-image conversion shall produce one image per selected page. | For a selected page range, output count equals selected page count; format, resolution and quality choices are validated and reported. |
| FRM-061 | P1 | PDF-to-DOCX/TXT conversion shall accurately disclose text-extraction limitations. | Selectable-text documents can be exported locally; image-only documents are not described as OCR-converted and fidelity limitations are shown before export. |
| FRM-062 | P0 | PDF parsing and rendering shall enforce resource and input boundaries. | File/page/dimension/pixel limits prevent overflow and unbounded bitmap allocation; malformed inputs fail safely off the main thread. |
| FRM-063 | P0 | Local PDF workflows shall not transmit document content. | Network-disabled tests and code review confirm local reader, annotation and conversion paths do not upload document bytes or extracted content. |
| FRM-064 | P1 | PDF export shall report success only after a complete output is committed. | Temporary output is validated, provider writes are closed successfully, partial failures are surfaced, and temporary files are cleaned up. |
| FRM-065 | P1 | Signature Studio shall provide distinct, locally available typed-signature fonts with consistent preview and export rendering. | Cursive and Dancing Script resolve to different bundled typefaces; preview and exported output use the same mapping; bundled font licence and copyright notices are included in source and packaged app assets. |
| FRM-066 | P1 | FORMA shall open supported password-protected PDFs for local signing without weakening the source document's encryption. | Correct user/owner passwords are handled according to PDF permissions; wrong passwords allow retry without losing the selected document; signed output retains encryption; passwords are not persisted in drafts or logs. |
| FRM-067 | P1 | PDF password entry shall be masked by default and offer an accessible temporary reveal control. | Reveal/hide does not alter the entered value; accessible action names update; the value is automatically remasked when FORMA leaves the foreground; password visibility is not persisted across prompts or app backgrounding. |
