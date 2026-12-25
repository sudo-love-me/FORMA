# FORMA licensing policy

**Project-owned code licence: Apache-2.0**  
**SPDX identifier:** Apache-2.0  
**Canonical licence text:** [../LICENSE](../LICENSE)

## Project-owned code

The FORMA project-owned code in this repository is licensed under the Apache License, Version 2.0.

This permissive licence allows use, modification, distribution, and sublicensing subject to its conditions. It includes an express patent licence and patent-litigation termination provision. Redistributors must provide a copy of the licence, mark modified files appropriately, retain applicable notices, and preserve required NOTICE attributions where a NOTICE file applies.

The licence does not grant rights to FORMA trademarks, names, or logos.

## Contributions

Contributions submitted for inclusion are accepted under Apache-2.0 unless a separate written agreement applies. Contributors must have the right to submit the material and must identify third-party material and dependencies. The project does not currently require a separate Contributor Licence Agreement.

## Third-party components

Third-party dependencies retain their own licences. Apache-2.0 does not override, replace, or relicense any dependency, nor does it by itself establish that a proposed engine is compatible with FORMA's distribution model.

For every dependency, record:
- Exact component and version.
- Upstream source and maintainer.
- SPDX licence identifier and applicable licence texts.
- Copyright and attribution obligations.
- Source-disclosure and network-use obligations, if any.
- Patent, trademark, and redistribution conditions.
- Android native binary and ABI distribution implications.
- Security advisories and update process.

A dependency's licence does not automatically determine the licence of FORMA. Compatibility must be assessed for the actual integration and distribution model.

## Known candidates requiring review

- LibreOffice / LibreOfficeKit: mixed licensing across components; assess each included component and integration.
- ONLYOFFICE: AGPL-based core and additional product-specific integration terms; assess exact edition and distribution.
- PDFium: review the current upstream licence, bundled third-party notices, and build configuration.
- MuPDF: AGPL or commercial licensing model; obtain specialist review before considering distribution.
- Krita and Inkscape: use as product and workflow references unless a specific code or library reuse proposal is reviewed.

## Android dependencies introduced for document workflows

The current feature branch introduces these direct Android dependencies:

| Component | Version | Purpose | Licence | Upstream |
|---|---:|---|---|---|
| AndroidX CameraX (camera-camera2, camera-lifecycle, camera-view) | 1.4.2 | In-app camera preview and page capture for Scan | Apache-2.0 | https://developer.android.com/jetpack/androidx/releases/camera |
| AndroidSVG AAR | 1.4 | Render bundled local SVG interface icons | Apache-2.0 | https://github.com/BigBadaboom/androidsvg |
| PDFBox Android | 2.0.27.0 | Local PDF text extraction and page annotation | Apache-2.0 | https://github.com/TomRoush/PdfBox-Android |
| AndroidX DocumentFile | 1.0.1 | SAF document and folder abstraction for provider-backed Files operations | Apache-2.0 | https://developer.android.com/jetpack/androidx/releases/documentfile |

These direct-dependency entries are an initial inventory, not a completed transitive SBOM or security approval. The Android build's Gradle dependency locks and SHA-256 verification metadata must be reviewed alongside the full resolved dependency graph, notices, and advisories before release. No dependency should be described as certified or security-approved solely because its licence is permissive.
## Release gate

No third-party engine may be shipped until the project has:
1. A documented licence review.
2. Required notices and licence texts.
3. A source-availability and offer process where required.
4. An SBOM entry.
5. A security and update owner.
6. Approval recorded in an architecture decision record.

This document is a project process statement, not legal advice.


## AI model and dataset licensing

AI models are separate artefacts and are not automatically covered by FORMA's Apache-2.0 licence. Before bundling, recommending, or enabling a model download, record the exact model name and version, publisher, source, checksum, licence text, provenance, attribution obligations, redistribution and modification rights, acceptable-use restrictions, and any commercial-use or field-of-use limits.

Distinguish genuinely open-source AI models from open-weight releases and from models available only under custom or restricted terms. A downloadable weight file is not, by itself, evidence of an open-source licence. Prefer models whose terms align with FORMA's open-source goals; do not imply that FORMA's code licence applies to third-party weights.

Apply the same review discipline to OCR, embedding, speech, vision, and other specialist model assets, as well as datasets where FORMA distributes or modifies them. Publish model metadata and the authoritative licence/source links in the model manager. Do not bundle a model until its redistribution and Android packaging conditions have been approved and recorded.
