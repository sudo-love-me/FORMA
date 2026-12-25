# FORMA project status

**Status date:** 2026-12-25  
**Overall phase:** Initiation and architecture definition  
**Release status:** No public release  
**Build status:** No verified build

## What exists in this repository

This repository is being initialized with the project overview, product direction, architecture baseline, governance, and security reporting guidance.

## What has not been verified

- No Android project has been built in a reproducible build environment.
- No APK has been produced or tested on a physical device.
- No document editor is integrated.
- No office or PDF engine has passed the project licence and security review.
- No file-format compatibility claims have been validated.
- No Windows or Linux application has been built.

## Milestone register

| ID | Milestone | Status | Exit evidence |
| --- | --- | --- | --- |
| M0 | Repository and governance baseline | In progress | Initial files, licence decision, contribution and security processes |
| M1 | Product and architecture review | In progress | Reviewed requirements, architecture decisions, risk and dependency audits |
| M2 | Android workspace foundation | Not started | Reproducible build, navigation tests, accessibility review |
| M3 | File management and SAF integration | Not started | Provider tests, permission and recovery tests |
| M4 | PDF reader foundation | Not started | Rendering, navigation, rotation and device verification |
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

1. Confirm the project-owned source licence.
2. Review the product requirements and architecture baseline.
3. Establish a reproducible Android build and CI checks.
4. Implement the workspace and file lifecycle in small, testable increments.
5. Evaluate the PDF and office engine candidates before integration.
