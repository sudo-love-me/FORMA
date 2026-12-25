# FORMA

**One workspace. Every idea. Your files, your control.**

FORMA is an open-source, Android-first productivity and creative workspace. Its long-term goal is to bring documents, spreadsheets, presentations, PDF work, raster image editing, and vector design into one coherent application.

FORMA is more than an office-suite launcher. It aims to own the workspace experience: file management, navigation, document lifecycle, accessibility, and connected workflows between creative tools. Specialist editing engines may be integrated behind replaceable adapters where practical.

## Project status

FORMA is in the **early design and Android foundation stage**. Strategy and architecture specifications are being established alongside an initial application scaffold.

No production-ready editor, file compatibility guarantee, AI integration, collaboration service, or release build is currently claimed.

See [Project status](docs/PROJECT_STATUS.md), [Product direction](docs/PRODUCT_DIRECTION.md), and [Roadmap](docs/ROADMAP.md).

## Planned modules

| Module | Intended purpose |
| --- | --- |
| FORMA Docs | Word-processing and document creation |
| FORMA Sheets | Spreadsheets, formulas, and data |
| FORMA Slides | Presentation authoring |
| FORMA PDF | PDF viewing, annotation, and professional document workflows |
| FORMA Image Studio | Raster image editing |
| FORMA Vector Studio | SVG and vector design |

## Product principles

- **Local-first:** core workflows should work without an account or continuous internet connection.
- **User-controlled files:** users choose where their documents live; FORMA should not silently take ownership of them.
- **Open source:** project-owned code and governance are developed transparently.
- **Interoperability:** support common file formats through carefully evaluated engines and compatibility tests.
- **One coherent workspace:** modules share navigation, file management, accessibility, and interaction patterns.
- **Privacy by default:** networked features are opt-in and clearly disclosed.
- **Optional AI:** provider-independent assistance may be added, but core editing and file management will not depend on AI.
- **Honest compatibility claims:** format support is documented and tested, not assumed.

## Platform direction

1. Android — primary platform.
2. Windows — secondary platform.
3. Linux — third platform.

The initial application direction is native Android with Kotlin and Jetpack Compose. Shared code and desktop UI technologies will be evaluated rather than adopted indiscriminately.

## Development approach

1. Product definition, competitive research, and architecture review.
2. Android workspace and dependable file-management foundation.
3. PDF flagship reader and document workflows.
4. Office-engine feasibility and integration.
5. Connected image and vector workflows.
6. Cross-platform expansion and optional self-hosted sync.
7. Optional AI assistance after core workflows are stable.

A milestone is not complete until its acceptance criteria and verification evidence are recorded.

## AI direction

AI is planned as an optional assistant across modules—not a required runtime dependency. Users should choose when to invoke it, which provider to use, and what content to share. On-device models may be evaluated for selected offline tasks, but will only be adopted if performance, licensing, privacy, and device requirements are acceptable.

See [AI integration architecture](docs/17-ai-integration-architecture.md).

## Licence

Project-owned FORMA code is licensed under the [Apache License, Version 2.0](LICENSE). The SPDX identifier is **Apache-2.0**.

Third-party components retain their own licences and notices. Apache-2.0 does not relicense dependencies or automatically make every proposed engine compatible. Each dependency requires an individual licence and security review; see [Licensing policy](docs/LICENSING.md).

## Contributing

Contributions, research, documentation improvements, testing, accessibility feedback, and engineering proposals are welcome. Please read [CONTRIBUTING.md](CONTRIBUTING.md) before submitting work.

## Current limitations

- The project is at an early foundation stage.
- The latest known CI build failed during Compose dependency/compileSdk validation; a corrective dependency pin has been committed and awaits verification.
- No production editor engine is integrated.
- No AI provider or model is integrated.
- Compatibility, performance, accessibility, and security claims require testing.

## Project governance

See [Code of Conduct](CODE_OF_CONDUCT.md), [Security Policy](SECURITY.md), and [Contributing Guide](CONTRIBUTING.md).
