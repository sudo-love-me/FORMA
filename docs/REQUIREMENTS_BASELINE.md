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


## Files workspace and document management

| ID | Priority | Requirement | Acceptance criteria |
| --- | --- | --- | --- |
| FRM-047 | P1 | Users shall browse a folder tree they explicitly authorize through Android SAF. | FORMA lists only direct children of the selected tree/document folder, handles revoked grants, and never assumes raw filesystem paths. |
| FRM-048 | P1 | Users shall create folders and request rename/delete operations for provider-backed items. | Actions are shown only when provider capabilities permit; every operation reports provider failure and destructive actions require confirmation. |
| FRM-049 | P1 | Users shall copy or move supported files between accessible folders. | FORMA uses provider-supported DocumentsContract operations, verifies returned results, and reports unsupported operations without simulating success. |
| FRM-050 | P1 | Users shall search and filter recent documents and the active selected folder. | Search is case-insensitive; type filters operate on the active folder's direct children; empty and permission-error states provide recovery actions. |
| FRM-051 | P1 | Users shall choose list/grid layouts, sort files, and perform confirmed multi-select deletion. | Layout and sort choices are usable on compact screens; bulk deletion confirms intent and reports partial provider failures. |
| FRM-052 | P0 | Recent document identifiers, filenames, and Starred identifiers shall not be stored as plaintext preferences. | Metadata is encrypted with an Android Keystore-managed AES-GCM key; legacy plaintext values are migrated and removed; encryption failure never falls back to plaintext. |
| FRM-053 | P1 | Users shall choose a separate Downloads folder location if they want it surfaced in FORMA. | Downloads browsing uses a separately user-granted SAF tree and does not claim to enumerate all device downloads automatically. |
| FRM-054 | P1 | The PDF reader shall occupy the available app content area without being obscured by workspace chrome or Android system bars. | PDF/image viewing hides workspace navigation/search chrome, respects Scaffold insets, and supports bounded zoom and validated page navigation. |


## Settings information architecture

| ID | Priority | Requirement | Acceptance criteria |
| --- | --- | --- | --- |
| FRM-055 | P1 | Settings shall be presented as a searchable category hub with dedicated detail pages. | Appearance, Permissions & Privacy, Help & Feedback, and About FORMA are discoverable; search matches category titles, descriptions and relevant setting keywords; Android Back returns to the category hub. |
| FRM-056 | P1 | Appearance settings shall expose supported theme and font-size choices without implying unavailable localization. | Auto/Light/Dark theme choices work; font size has exactly Small, Medium and Large stops; language is honestly labelled as system default until translations exist. |

