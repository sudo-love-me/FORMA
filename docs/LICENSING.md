# FORMA licensing policy

**Status: decision required before the first distributable source release.**

FORMA is intended to be an open-source project. The project-owned source licence has not yet been formally selected in this repository.

## Project-owned code

The maintainers must select and publish a recognized open-source licence before accepting contributions intended for distribution. The decision should consider:
- Whether downstream proprietary integration should be permitted.
- Whether modifications to FORMA itself should remain shareable.
- Patent grant and contributor terms.
- Compatibility with intended third-party engines.
- Contributor expectations and distribution models.

No licence is implied by the project name, repository visibility, or the presence of public source files.

## Third-party components

Each dependency must be reviewed individually. Record:
- Exact component and version.
- Upstream source and maintainer.
- SPDX licence identifier and applicable licence texts.
- Copyright and attribution obligations.
- Source-disclosure and network-use obligations, if any.
- Patent, trademark, and redistribution conditions.
- Android native binary and ABI distribution implications.
- Security advisories and update process.

A dependency's licence does not automatically determine the licence of FORMA. Legal compatibility must be assessed for the actual integration and distribution model.

## Known candidates requiring review

- LibreOffice / LibreOfficeKit: mixed licensing across components; assess each included component and integration.
- ONLYOFFICE: AGPL-based core and additional product-specific integration terms; assess exact edition and distribution.
- PDFium: review the current upstream licence, bundled third-party notices, and build configuration.
- MuPDF: AGPL or commercial licensing model; obtain specialist review before considering distribution.
- Krita and Inkscape: use as product and workflow references unless a specific code or library reuse proposal is reviewed.

## Release gate

No third-party engine may be shipped until the project has:
1. A documented licence review.
2. Required notices and licence texts.
3. A source-availability and offer process where required.
4. An SBOM entry.
5. A security and update owner.
6. Approval recorded in an architecture decision record.

This document is a project process statement, not legal advice.
