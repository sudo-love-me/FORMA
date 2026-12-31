# FORMA

**One workspace. Every idea. Your files, your control.**

FORMA is an open-source, Android-first productivity and creative workspace. Its long-term goal is to bring documents, spreadsheets, presentations, PDF work, raster image editing, and vector design into one coherent application.

FORMA is more than an office-suite launcher. It aims to own the workspace experience: file management, navigation, document lifecycle, accessibility, and connected workflows between creative tools. Specialist editing engines may be integrated behind replaceable adapters where practical.

## Project status

FORMA is in the **early Android prototype stage**. The app has a native file workspace, plain-text editing, a PDF reader, image preview, a limited CSV editor, a basic slide-outline creator, local PDF annotation, drawn transparent PDF signatures with drag-to-position and reusable PNG export/import, selectable-text PDF-to-DOCX/TXT conversion, single-image-to-PDF export, and a CameraX multi-page paper scanner that saves image-based PDFs. These are foundation prototypes, not a finished productivity suite.

No production-ready office engine, DOCX/XLSX/PPTX compatibility guarantee, advanced PDF editing, image/vector editor, AI integration, collaboration service, or Google Play/production release is currently claimed. A CI-generated debug APK is available for development-preview testing when a successful workflow artifact is present.

**Organizational status:** FORMA is an independent, unincorporated open-source project. It is not currently an SEC-registered corporation or foundation and does not claim BIR tax exemption or charitable/donee status. The founder has expressed a nonprofit-oriented intention, but no legal entity has been formed. The current project phase has a zero-spending constraint. See [Project Legal and Organizational Status](docs/PROJECT_LEGAL_STATUS.md).

See [Project status](docs/PROJECT_STATUS.md), [Product direction](docs/PRODUCT_DIRECTION.md), and [Roadmap](docs/ROADMAP.md). To try the current Android development preview, follow the [download and installation guide](docs/INSTALLATION.md).

## Planned modules

| Module | Intended purpose | Current implementation status |
| --- | --- | --- |
| FORMA Docs | Word-processing and document creation | Editing foundation; full DOCX compatibility and production acceptance remain pending |
| FORMA Sheets | Spreadsheets, formulas, and data | Workbook home/editor, bounded formulas and XLSX foundation are merged; advanced Excel Mobile parity remains in development |
| FORMA Slides | Presentation authoring | Presentation templates and recovery foundation; full presentation-engine parity remains pending |
| FORMA PDF | PDF viewing, annotation, and professional document workflows | PDF preview has resource limits; broader Document Studio work remains planned |
| FORMA Scan | Capture paper pages and create PDFs | Scan workflow exists; physical-device acceptance remains pending |
| FORMA Files | User-controlled file management and navigation | Shared-storage browsing and read-only SAF folder browsing are merged; physical provider tests remain pending |
| FORMA Signature Studio | Signature creation and document placement | Core workflow exists; end-to-end physical-device acceptance remains pending |
| FORMA Image Studio | Raster image editing | Roadmap |
| FORMA Vector Studio | SVG and vector design | Roadmap |

## Product principles

- **Local-first:** core workflows should work without an account or continuous internet connection.
- **User-controlled files:** users choose where their documents live; FORMA should not silently take ownership of them.
- **Open source:** project-owned code and governance are developed transparently.
- **Interoperability:** support common file formats through carefully evaluated engines and compatibility tests.
- **One coherent workspace:** modules share navigation, file management, accessibility, and interaction patterns.
- **Privacy by default:** networked features are opt-in and clearly disclosed.
- **Local-AI-first:** optional on-device intelligence is the preferred direction; cloud providers, if ever added, are opt-in extensions and never silent fallbacks. No document content is sent remotely without explicit user consent.
- **Honest compatibility claims:** format support is documented and tested, not assumed.

## Platform direction

1. Android — primary platform.
2. Windows — secondary platform.
3. Linux — third platform.

The initial application direction is native Android with Kotlin and Jetpack Compose. Shared code and desktop UI technologies will be evaluated rather than adopted indiscriminately.

## Download and install

The current development-preview APK is distributed as a temporary GitHub Actions artifact, not through Google Play. Follow [Downloading and installing FORMA](docs/INSTALLATION.md) for step-by-step instructions and important limitations.

## Development approach

1. Product definition, competitive research, and architecture review.
2. Android workspace and dependable file-management foundation.
3. PDF flagship reader and document workflows.
4. Office-engine feasibility and integration.
5. Connected image and vector workflows.
6. Cross-platform expansion and optional self-hosted sync.
7. FORMA Local Intelligence after core workflows are stable, beginning with offline specialist tools and on-device model evaluation.

A milestone is not complete until its acceptance criteria and verification evidence are recorded.

## Isolated online-retrieval engineering POC

An isolated, synthetic-data-only You.com MCP proof of concept is being evaluated in developer tooling. It tests bounded public-source retrieval and extraction for a fixed synthetic query; it is **not an Android feature**, does not accept user prompts or documents, and does not add app networking or the Android `INTERNET` permission. It does not call the local model or establish factual correctness or source freshness. Provider retention and end-user terms remain unresolved, so production or end-user use is not approved.

See the [You.com MCP synthetic-data POC README](tools/youcom-mcp-poc/README.md) for its exact safeguards, limitations and test instructions.

## FORMA Local Intelligence

FORMA's AI direction is **local-AI-first**. The project will prioritise offline specialist tools and on-device models where licensing, quality, and Android device resources permit. Cloud AI is a possible opt-in extension, disabled by default, never a silent fallback, and never required. No document content should leave the device without clear, explicit user consent. Users should be able to inspect model versions, licences, provenance, and download sources, and remove models or disable AI entirely.

Core editing and file management must remain useful without AI, an account, an internet connection, or a model download. No AI runtime or model is currently integrated or approved.

See [FORMA Local Intelligence architecture](docs/17-ai-integration-architecture.md).

## Licence

Project-owned FORMA code is licensed under the [Apache License, Version 2.0](LICENSE). The SPDX identifier is **Apache-2.0**.

Third-party components retain their own licences and notices. Apache-2.0 does not relicense dependencies or automatically make every proposed engine compatible. Each dependency requires an individual licence and security review; see [Licensing policy](docs/LICENSING.md).

## Contributing

Contributions, research, documentation improvements, testing, accessibility feedback, and engineering proposals are welcome. Please read [CONTRIBUTING.md](CONTRIBUTING.md) before submitting work.

## Current limitations

- The project is at an early foundation stage.
- A CI-generated debug APK is available from successful workflow artifacts; artifacts expire after 14 days and are not permanent releases.
- The app is an early prototype: native plain-text editor, PDF reader, local page-one PDF annotation, drawn signature placement (a visual signature image, not a cryptographic or certificate-backed digital signature), selectable-text PDF extraction to basic DOCX/TXT, single-image-to-PDF export, CameraX multi-page scanning, image preview, CSV cell editor, and Markdown slide-outline creator.
- CSV is not XLSX; Markdown slide outlines are not PPTX; PDF annotation is limited and is not a full editor; PDF-to-Word requires selectable text; scanned PDFs are image-based and have no OCR or automatic edge cropping yet; image support is preview and PDF export only.
- No production editor engine is integrated.
- No AI provider or model is integrated.
- Compatibility, performance, accessibility, and security claims require testing.

## Project governance

See [Code of Conduct](CODE_OF_CONDUCT.md), [Security Policy](SECURITY.md), and [Contributing Guide](CONTRIBUTING.md).

## Governance and official releases

FORMA separates open-source contribution from project governance, production signing and official distribution identity. Contributors do not need Google developer verification or access to production signing credentials to submit code. Current CI artifacts are development previews only. A future official production release requires a separately approved legal distributor and protected release controls. Independent forks use their own identity and signing arrangements.

- [Project legal and organizational status](docs/PROJECT_LEGAL_STATUS.md)
- [Open-source governance and release integrity (ADR-0002)](docs/decisions/ADR-0002-open-source-governance-and-release-integrity.md)
- [Official release and signing security policy](docs/RELEASE_SECURITY_POLICY.md)


## Governance and engineering standards

- [Solo-maintainer governance policy](docs/TEAM_GOVERNANCE.md)
- [Proposed MDES solo-maintainer addendum](docs/MASTER_DESIGN_ENGINEERING_STANDARD_SOLO_MAINTAINER_ADDENDUM.md)
- [Release security policy](docs/RELEASE_SECURITY_POLICY.md)
- [Philippine legal structure preparation](docs/PHILIPPINE_LEGAL_STRUCTURE_PREPARATION.md)
- [Physical-device test plan](docs/PHYSICAL_DEVICE_TEST_PLAN.md)
- [FORMA Sheets product specification](docs/FORMA_SHEETS_SPEC.md)
- [FORMA Sheets architecture ADR](docs/adr/ADR-0008-forma-sheets-workbook-architecture.md)
- [FORMA design system](docs/DESIGN_SYSTEM.md)
- [User-facing UX design audit](docs/UX_DESIGN_AUDIT.md)
