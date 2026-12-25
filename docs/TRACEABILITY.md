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

## Initial mapping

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

## Change discipline

- Keep requirement IDs stable.
- Link implementation changes to requirement IDs in pull requests.
- Add test identifiers and evidence for each acceptance criterion.
- Do not mark a requirement verified based solely on code review.
- Record exceptions and deferred criteria explicitly.
