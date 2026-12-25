# FORMA architecture baseline

**Decision status:** Proposed; requires review before production implementation.

## Architectural approach

FORMA should be a modular host application with replaceable specialist-engine adapters.

The host owns application navigation, file access, document lifecycle, user settings, accessibility, and shared workflows. Engine adapters isolate third-party implementation details from the rest of the application.

## Initial Android stack

| Area | Direction | Status |
| --- | --- | --- |
| Language | Kotlin | Proposed |
| Android UI | Jetpack Compose and Material 3 | Proposed |
| Android file access | Storage Access Framework | Proposed |
| Local metadata | Room/SQLite after schema review | Proposed |
| Background work | WorkManager where appropriate | To evaluate |
| PDF baseline | Android PdfRenderer for initial viewing prototype | Proposed |
| Office engine | LibreOfficeKit feasibility study | Not approved |
| PDF advanced engine | PDFium and alternatives review | Not approved |
| Raster editor | Mobile-native workflow; engine study required | Not selected |
| Vector editor | SVG-centred model and renderer study | Not selected |

## Logical components

1. **Application shell:** lifecycle, navigation, adaptive layout, theme, settings.
2. **Workspace:** projects, recent files, search, user-facing organization.
3. **Document domain:** stable document identity, metadata, MIME resolution, capabilities.
4. **Storage access:** SAF URI permissions, provider interaction, import/export.
5. **Document router:** selects a module based on verified type and capability.
6. **Engine adapters:** isolate office, PDF, raster, and vector implementations.
7. **Persistence:** metadata, preferences, recovery checkpoints, and migration.
8. **Security boundary:** file validation, untrusted content handling, permission controls.

## File lifecycle

- Use provider URIs rather than assuming filesystem paths.
- Treat provider metadata as untrusted and potentially incomplete.
- Verify file type and content before passing data to complex parsers.
- Keep temporary working data in app-private storage with explicit cleanup.
- Preserve source files until a successful save or export is confirmed.
- Handle revoked permissions, moved files, unavailable providers, and read-only sources.
- Never claim a save succeeded before the provider operation completes.

## Engine adapter requirements

Every engine adapter must declare:
- Supported MIME types and extensions.
- View, edit, search, export, print, and annotation capabilities.
- Read-only and write behaviour.
- Save and recovery semantics.
- Threading and memory requirements.
- Native ABI and platform requirements.
- Licence, attribution, notice, and redistribution obligations.
- Security update and maintenance ownership.

## Android platform strategy

Android is the first-class target. Use native platform facilities for file selection, lifecycle, permissions, accessibility, sharing, and rendering where appropriate.

Shared domain code may be considered for Kotlin Multiplatform after a concrete reuse case is demonstrated. Do not force shared UI or engine code where platform-specific integration is more reliable.

## Desktop strategy

Windows and Linux are later targets. Desktop architecture must be reviewed independently, including window management, file access, packaging, keyboard interaction, and engine availability.

## Architecture gates

Production integration of a third-party engine requires:
1. Licence and distribution review.
2. Security and vulnerability review.
3. Maintainer and update assessment.
4. Android compatibility prototype.
5. Performance and memory measurements.
6. Document fidelity and regression tests.
7. Written architecture decision record.
