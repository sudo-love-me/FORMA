# ADR-0006: PDF viewer technology baseline

- **Status:** Proposed for prototype evaluation
- **Date:** 2026-12-25
- **Decision owners:** FORMA maintainers
- **Related requirements:** FRM-020, FRM-015, FRM-030, FRM-032

## Context

FORMA needs a capable Android PDF reader as its first complete document module. A hand-built reader based only on low-level rendering APIs would require substantial work for pagination, zoom, search, selection, annotations, accessibility, and lifecycle handling.

Android's current PDF stack includes:
- The Jetpack PDF library, which provides viewer UI and APIs for viewing, search, selection, zoom, annotations, and form workflows.
- Framework PdfRenderer, available from API 21, with additional PDF capabilities introduced at API 35.
- PdfRendererPreV compatibility APIs for certain newer capabilities on Android R through U, subject to platform extension requirements.

## Decision

Evaluate the Jetpack PDF library first as the default reader candidate. Retain PdfRenderer as the framework-level fallback and for cases where direct rendering control is required.

The latest documented Jetpack PDF release at the time of this decision is 1.0.0-beta01 (26 August 2026), not a stable release. The library's read/render support was documented as backported to devices down to minSdk 28 in the 1.0.0-alpha18 release notes. Feature-specific requirements and extension levels still need to be verified.

Do not approve PDFium or MuPDF for the initial reader until the Jetpack option has been prototyped and measured against requirements.

This is a prototype direction, not a final dependency approval.

## Rationale

- Reduces the amount of custom pagination and reader UI that FORMA must own.
- Aligns with Android platform rendering and lifecycle conventions.
- Provides a path to search, selection, zoom, annotations, and form workflows.
- Avoids prematurely adding a native PDF engine with separate binary, security, and licence maintenance costs.

## Constraints and unknowns

- The library is currently beta; assess API stability and release cadence before production use.
- Confirm supported Android versions, SDK extension requirements, and current dependency coordinates before implementation.
- Verify whether required features are available on the project's minimum supported device range.
- Validate compatibility with SAF URIs and non-local document providers.
- Measure performance on representative low-memory devices and large documents.
- Review annotation persistence, export behaviour, and source-file safety.
- Assess accessibility and localization.
- Confirm all transitive dependencies and licences.

## Alternatives considered

### Direct framework PdfRenderer implementation
Advantages: no separate PDF rendering engine dependency; Android-native API; fine-grained control.

Disadvantages: FORMA would need to build more of the viewer experience itself; feature availability differs by Android version; resource and rendering lifecycle complexity remains.

### PDFium
Advantages: mature cross-platform rendering engine and broad PDF functionality.

Disadvantages: native integration, binary size, ABI/build maintenance, dependency inventory, security update ownership, and licensing/notice review.

### MuPDF
Advantages: capable PDF engine and tooling.

Disadvantages: AGPL/commercial licensing model requires careful legal review; native integration and distribution obligations must be understood.

## Consequences

- Build a small reader prototype before committing to a production dependency.
- Document platform/version support and feature fallback behaviour.
- Keep the PDF module behind FORMA-owned interfaces.
- Revisit this ADR after prototype measurements and dependency review.

## Verification required

The prototype report must include:
- Build and install evidence.
- Supported API/device matrix.
- SAF open test results.
- Search, selection, zoom, navigation, and annotation results.
- Performance and memory measurements.
- Accessibility findings.
- Licence and security inventory.

## References

- [Android Jetpack PDF release notes](https://developer.android.com/jetpack/androidx/releases/pdf)
- [Android PDF viewer guide](https://developer.android.com/develop/ui/views/layout/pdf/pdf-viewer)
- [PdfRenderer API reference](https://developer.android.com/reference/android/graphics/pdf/PdfRenderer)
