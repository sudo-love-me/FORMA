# FORMA requirements traceability

**Status:** Initial traceability framework

## Purpose

Every approved requirement must be traceable through design, implementation, and verification. This page records the process; detailed links are added as implementation work lands.

## Traceability states

- **Draft:** requirement wording or acceptance criteria are under review.
- **Approved:** accepted for the current product baseline.
- **Designed:** architecture, UX, and data implications are documented.
- **Implemented:** source change exists in the repository.
- **Verified:** test or review evidence demonstrates acceptance criteria.
- **Deferred:** intentionally postponed with rationale.
- **Superseded:** replaced by another requirement ID.

## Initial mapping and current Files implementation

| Requirement | Design reference | Implementation | Verification | State |
| --- | --- | --- | --- | --- |
| FRM-001 | Product direction; architecture | Not yet implemented | Not yet defined | Draft |
| FRM-002 | Architecture; roadmap | Not yet implemented | Build/device evidence pending | Draft |
| FRM-003 | Architecture; UX baseline pending | Not yet implemented | Adaptive layout tests pending | Draft |
| FRM-010 | Architecture file lifecycle | Not yet implemented in repository | SAF provider tests pending | Draft |
| FRM-011 | Architecture file lifecycle | Not yet implemented in repository | Source preservation tests pending | Draft |
| FRM-020 | PDF module specification; ADR-0006 | Not yet implemented | PDF corpus and device tests pending | Draft |
| FRM-030 | Product direction; security policy | Not yet implemented | Offline workflow tests pending | Draft |
| FRM-031 | Licensing policy | Dependency inventory pending | Licence review evidence pending | Draft |
| FRM-032 | Architecture security boundary; PDF spec | Not yet implemented | Malformed-file tests pending | Draft |
| FRM-040 | This document | Process established | Review audit pending | Draft |

| FRM-047 | ADR-0008; Files workspace | `FormaFilesScreen.kt`, `FormaSafFiles.kt`, `MainActivity.kt` | Provider tree/list/revocation tests and physical-device checks pending | Implemented; CI pending |
| FRM-048 | ADR-0008; provider capability rules | `FormaSafFiles.kt`, `FormaFilesScreen.kt` | Provider mutation tests, partial-failure checks, and device validation pending | Implemented; CI pending |
| FRM-049 | ADR-0008; DocumentsContract boundary | `FormaSafFiles.kt` | Provider-specific copy/move tests pending | Implemented; provider-dependent verification pending |
| FRM-050 | Files workspace UX | `FormaFilesScreen.kt` | Search/type-filter tests and provider-folder UI validation pending | Implemented; CI pending |
| FRM-051 | Files workspace UX | `FormaFilesScreen.kt` | List/grid/sort/bulk-delete UI and partial-failure verification pending | Implemented; CI pending |
| FRM-052 | ADR-0008; privacy/security baseline | `FormaSecureStorage.kt`, `RecentDocumentStore.kt` | Android Keystore lifecycle, migration, tamper and device tests pending | Implemented; security verification pending |
| FRM-053 | ADR-0008; SAF location model | `MainActivity.kt`, `FormaFilesScreen.kt` | Separate tree grant and Downloads provider checks pending | Implemented; CI/device verification pending |
| FRM-054 | ADR-0006; PDF viewer baseline | `MainActivity.kt` | PDF page, insets, navigation and physical-device checks pending | Implemented prototype; CI/device verification pending |

## Change discipline

- Keep requirement IDs stable.
- Link implementation changes to requirement IDs in pull requests.
- Add test identifiers and evidence for each acceptance criterion.
- Do not mark a requirement verified based solely on code review.
- Record exceptions and deferred criteria explicitly.

| FRM-055 | Settings PR #27; searchable category-hub UX | `MainActivity.kt` on `feat/settings-hub-redesign` | Android CI #372 build/lint/emulator launch passed; interactive search/back-stack physical-device checks pending | Implemented in PR #27; CI pass |
| FRM-056 | Settings PR #27; Appearance detail UX | `MainActivity.kt` on `feat/settings-hub-redesign` | Theme/font-size state compiled and smoke-launched in CI #372; visual scaling and persistence checks on physical devices pending | Implemented in PR #27; CI pass |
