# FORMA project status

**Status date:** 2026-12-25  
**Overall phase:** Initiation and Android application foundation  
**Repository:** Public GitHub repository  
**Project code licence:** Apache-2.0  
**Release status:** No public release  
**Build status:** CI build queued/in progress; no successful build verified yet

## Repository work completed

The public repository now contains:
- Project overview, product direction, staged roadmap, and requirements baseline.
- Apache-2.0 licence for project-owned code.
- Architecture baseline, PDF module specification, and PDF viewer evaluation ADR.
- Requirements traceability framework.
- Licensing review policy.
- Contribution guide, Code of Conduct, security policy, and issue/PR templates.
- Initial Android Gradle project scaffold.
- Initial Kotlin/Compose workspace with Home, Files, and Settings destinations.
- Android document picker integration using SAF.
- GitHub Actions Android build and test workflow.

The Android source is an initial application scaffold. It is not yet a verified, installable product.

## What has not been verified

- CI has not yet reported a successful APK build and unit-test run.
- No APK has been confirmed installable or tested on a physical device.
- The selected document URI is currently transient UI state; persistent permissions and recent-file storage are not implemented.
- No PDF renderer or editor is integrated.
- No office, raster, or vector editing engine is integrated.
- No file-format compatibility claims have been validated.
- No Windows or Linux application has been built.

## Milestone register

| ID | Milestone | Status | Exit evidence |
| --- | --- | --- | --- |
| M0 | Repository and governance baseline | Licence selected; baseline established | Apache-2.0 and repository governance files committed |
| M1 | Product and architecture review | In progress | Reviewed requirements, architecture decisions, risk and dependency audits |
| M2 | Android workspace foundation | Initial source scaffold committed; CI pending | Successful reproducible build, navigation tests, accessibility review |
| M3 | File management and SAF integration | Picker prototype only | Persisted URI permissions, recent-file store, provider and recovery tests |
| M4 | PDF reader foundation | Design baseline drafted | Working reader prototype, supported-device matrix, PDF corpus and device verification |
| M5 | Office engine feasibility | Not started | Prototype results, licence review, performance measurements |
| M6 | Creative modules | Not started | Separate reviewed module plans and working prototypes |
| M7 | Desktop expansion | Not started | Platform-specific architecture and release verification |

## Working rules

1. Drafted source is not the same as implemented source.
2. Implemented source is not the same as a passing build.
3. A passing build is not the same as device verification.
4. A dependency is not approved until its licence, security, maintenance, and distribution conditions are reviewed.
5. A milestone cannot be marked complete without evidence.
6. Product and architecture decisions with material cost, licence, or security consequences require review before they become binding.

## Immediate priorities

1. Obtain a successful Android CI build and resolve any failures.
2. Add a reproducible Gradle wrapper for local Android Studio builds.
3. Implement persistent SAF permissions and recent-file metadata.
4. Build and verify the first PDF reader prototype.
5. Review product requirements and architecture with evidence from the working application.
6. Evaluate office engine candidates before integration.
