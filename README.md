# FORMA

**One workspace. Every idea. Your files, your control.**

FORMA is an open-source, Android-first productivity and creative workspace. Its long-term goal is to bring documents, spreadsheets, presentations, PDF work, raster image editing, and vector design into one coherent application.

FORMA is more than an office-suite launcher. It aims to own the workspace experience: file management, navigation, document lifecycle, accessibility, and connected workflows between creative tools. Specialist editing engines may be integrated behind replaceable adapters where practical.

## Project status

FORMA is in **active pre-release engineering**. The current combined integration candidate is an Android Kotlin + Jetpack Compose workspace with Docs, Sheets, Slides, PDF, Scan, Files, Signature Studio and offline/manual Study workflows. It also contains a limited AI Home pilot shell. These modules have different levels of implementation and verification; the integration candidate is not yet a production release and still requires exact-head CI, security review and physical-device acceptance.

The separate FORMA Local AI Prototype is an experimental Android application used to evaluate on-device inference. It is not the regular FORMA app, is not a production AI feature, and does not make model generation available in the regular workspace. Full office-format compatibility, complete PDF editing/OCR, image editing, vector design and other roadmap capabilities are not claimed. No Google Play or production release has been created.

**Organizational status:** FORMA is an independent, unincorporated open-source project. It is not currently an SEC-registered corporation or foundation and does not claim BIR tax exemption or charitable/donee status. The founder has expressed a nonprofit-oriented intention, but no legal entity has been formed. The current project phase has a zero-spending constraint. See [Project Legal and Organizational Status](docs/PROJECT_LEGAL_STATUS.md).

See [Project status](docs/PROJECT_STATUS.md), [Product direction](docs/PRODUCT_DIRECTION.md), and [Roadmap](docs/ROADMAP.md). To try the current Android development preview, follow the [download and installation guide](docs/INSTALLATION.md).

## Planned modules

| Module | Intended purpose | Current implementation status |
| --- | --- | --- |
| FORMA Docs | Document creation and editing | Local text and selected DOCX workflows; full DOCX fidelity and acceptance are not established |
| FORMA Sheets | Spreadsheets, formulas and data | Workbook editor, bounded formula engine and XLSX import/export foundation; not full Excel parity |
| FORMA Slides | Presentation authoring | Presentation editor, templates and recovery foundation; full PPTX fidelity is not guaranteed |
| FORMA PDF | PDF viewing and document workflows | Bounded reader, selected conversion/annotation/signature workflows; not a complete PDF editor or OCR suite |
| FORMA Scan | Capture paper pages and create PDFs | CameraX multi-page image-based PDF workflow; OCR is not claimed |
| FORMA Files | User-controlled file management | SAF import/copy, scoped folder browsing, media gallery and optional broad shared-storage browsing; provider/device acceptance pending |
| FORMA Signature Studio | Signature creation and document placement | Visual signature workflows and password-protected PDF signing; not certificate-backed digital signatures |
| FORMA Study | Offline/manual learning | Study workspace and guided learning path; AI generation is not enabled |
| FORMA AI Home | AI workspace entry point | Pilot shell only; production generation/runtime is disabled |
| FORMA Image Studio | Raster image editing | Image preview exists; full editing is not established |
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

Core editing and file management must remain useful without AI, an account, an internet connection, or a model download. The isolated local-inference prototype is not integrated into the regular FORMA application; production model/runtime selection and AI generation remain unapproved.

See [FORMA Local Intelligence architecture](docs/17-ai-integration-architecture.md).

## Licence

Project-owned FORMA code is licensed under the [Apache License, Version 2.0](LICENSE). The SPDX identifier is **Apache-2.0**.

Third-party components retain their own licences and notices. Apache-2.0 does not relicense dependencies or automatically make every proposed engine compatible. Each dependency requires an individual licence and security review; see [Licensing policy](docs/LICENSING.md).

## Contributing

Contributions, research, documentation improvements, testing, accessibility feedback, and engineering proposals are welcome. Please read [CONTRIBUTING.md](CONTRIBUTING.md) before submitting work.

## Current limitations

- The current integration candidate is still a development candidate. A CI debug APK is not a production release, and workflow artifacts expire after 14 days.
- DOCX, XLSX and PPTX workflows have bounded/selected support; full Microsoft Office compatibility, fidelity and feature parity are not claimed.
- Sheets rejects unsupported workbook content rather than silently discarding it; advanced Excel features remain incomplete.
- PDF-to-Word extraction requires selectable text. OCR for image-only PDFs is not claimed. PDF editing and export workflows are not a complete professional PDF engine.
- Scanned PDFs are image-based; automatic OCR and edge correction are not claimed.
- Signature Studio's drawn/typed signature is a visual signature image, not a cryptographic or certificate-backed digital signature.
- Image Studio currently provides preview-related workflows, not a complete raster editor. Vector Studio is not implemented.
- FORMA AI Home is a pilot shell with generation disabled. The local inference prototype is a separate experimental application, not an integrated production feature.
- The optional Device Storage browser uses Android's special All files access; selected-file and selected-folder SAF workflows remain available without it. Gallery access uses Android's scoped media permissions. Distribution-channel policy eligibility must be reviewed before any store release.
- Physical-device, compatibility, accessibility, performance and security acceptance remain incomplete. No production signing key, official distributor or production release has been established.

## Project governance

See [Code of Conduct](CODE_OF_CONDUCT.md), [Security Policy](SECURITY.md), and [Contributing Guide](CONTRIBUTING.md).

## Governance and official releases

FORMA separates open-source contribution from project governance, production signing and official distribution identity. Contributors do not need Google developer verification or access to production signing credentials to submit code. Current CI artifacts are development previews only. A future official production release requires a separately approved legal distributor and protected release controls. Independent forks use their own identity and signing arrangements.

- [Project legal and organizational status](docs/PROJECT_LEGAL_STATUS.md)
- [Open-source governance and release integrity (ADR-0002)](docs/decisions/ADR-0002-open-source-governance-and-release-integrity.md)
- [Official release and signing security policy](docs/RELEASE_SECURITY_POLICY.md)
- [First-release readiness checklist](docs/RELEASE_READINESS.md)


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


## First-release planning

The recommended first stable release version is **FORMA 1.0.0**. Its selected core scope is FORMA Files, FORMA Scan, FORMA PDF, FORMA Slides, FORMA Docs and Signature Studio. The current internal acceptance candidate is **1.0.0-rc.1**; it is not a public release. Other existing modules and previews remain preserved but are not automatically part of the six-module 1.0.0 feature commitment.

See [the 1.0.0 release plan](docs/RELEASE_PLAN_1.0.0.md), [release readiness gates](docs/RELEASE_READINESS.md), and [physical-device acceptance plan](docs/PHYSICAL_DEVICE_TEST_PLAN.md). The release plan is not a declaration of production readiness or release approval.
