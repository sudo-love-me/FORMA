# FORMA project status

**Status date:** 2026-12-25  
**Overall phase:** Initiation, product definition, and architecture evaluation  
**Repository:** Public GitHub repository  
**Project code licence:** Apache-2.0  
**Release status:** No public release  
**Build status:** No verified build

## Repository work completed

The public repository now contains the initial project foundation:
- README and product direction.
- Apache-2.0 licence for project-owned code.
- Project status, staged roadmap, and requirements baseline.
- Architecture baseline and PDF module specification.
- Architecture decision record for PDF viewer evaluation.
- Requirements traceability framework.
- Third-party licensing review policy.
- Contribution guide, Code of Conduct, and security policy.
- Bug report, feature request, and pull request templates.
- Android/IDE ignore rules.

These are project documents and governance files. They are not a compiled application.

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
| M0 | Repository and governance baseline | Licence selected; baseline in progress | Apache-2.0 published; repository policies and templates present |
| M1 | Product and architecture review | In progress | Reviewed requirements, architecture decisions, risk and dependency audits |
| M2 | Android workspace foundation | Not started | Reproducible build, navigation tests, accessibility review |
| M3 | File management and SAF integration | Not started | Provider tests, permission and recovery tests |
| M4 | PDF reader foundation | Design baseline drafted | Prototype, supported-device matrix, PDF corpus and device verification |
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

1. Review the product requirements and architecture baseline.
2. Establish a reproducible Android build and CI checks.
3. Prototype the PDF viewer candidate and confirm device compatibility.
4. Implement the workspace and file lifecycle in small, testable increments.
5. Evaluate office engine candidates before integration.
