# FORMA project status

**Status date:** 2026-12-25  
**Overall phase:** Android application foundation and early product validation  
**Repository:** Public GitHub repository  
**Project code licence:** Apache-2.0  
**Release status:** No production release; temporary CI debug APK available for development preview  
**Latest verified passing CI:** Android debug build, unit tests, and APK artifact upload (run [51718542226](https://github.com/sudo-love-me/FORMA/actions/runs/51718542226), covering recent-file removal wiring). Newer note/editor changes are awaiting CI verification.

## Repository work completed

The public repository contains:
- [Download and installation guide](INSTALLATION.md) for the temporary CI-generated Android debug APK.
- Product direction, staged roadmap, requirements, architecture, and product-quality documentation.
- Apache-2.0 licence for project-owned code and a third-party licensing review policy.
- Contribution guide, Code of Conduct, security policy, and issue/PR templates.
- Initial Kotlin/Jetpack Compose Android workspace with Home, Files, and Settings destinations.
- Android Storage Access Framework (SAF) file picker.
- Persistable read access for user-selected files and a local recent-files list (up to 15 entries), including open/reopen and remove actions.
- Plain-text note creation with a user-selected local save destination.
- Initial in-app plain-text editing for selected text files up to 1 MB; saving an edited existing file creates a new file rather than overwriting the source.
- GitHub Actions Android build and unit-test workflow.
- Product differentiation, cross-module workflow, device-experience, and compatibility-test specifications.
- Local-AI-first architecture, model governance, and runtime evaluation documentation.

Specifications describe intended behaviour; they are not evidence that the corresponding features are implemented.

## Latest CI evidence

Android CI run [51716720222](https://github.com/sudo-love-me/FORMA/actions/runs/51716720222) passed the debug build, unit tests, and APK artifact upload before the recent-file implementation commits. CI runs [51717057862](https://github.com/sudo-love-me/FORMA/actions/runs/51717057862), [51717062522](https://github.com/sudo-love-me/FORMA/actions/runs/51717062522), and [51717067145](https://github.com/sudo-love-me/FORMA/actions/runs/51717067145) are validating the new changes and were still in progress at the time of this update. CI success is not physical-device verification or release certification. The workflow artifact is temporary and expires after 14 days.

## What remains unverified or unimplemented

- The SAF/recent-files workflow has passing CI evidence for the removal wiring, but has not yet been exercised on a physical Android device or across different document providers. The plain-text note/editor commits are awaiting CI verification; no physical-device testing has been performed.
- No PDF renderer or editor is integrated.
- No office, raster-image, or vector-editing engine is integrated.
- No file-format compatibility claims have been validated.
- llama.cpp is selected only for an isolated local LLM prototype by ADR-001. No runtime is integrated, no model is selected or approved, and no AI feature is implemented. ONNX Runtime remains a candidate for specialist models.
- No Windows or Linux application has been built.
- The CI debug APK has not been certified for production distribution.

## Milestone register

| ID | Milestone | Status | Exit evidence |
| --- | --- | --- | --- |
| M0 | Repository and governance baseline | Established | Licence and governance files committed |
| M1 | Product and architecture baseline | Specifications committed; review ongoing | Approved requirements, ADRs, risk and dependency audits |
| M2 | Android workspace foundation | Initial scaffold and CI workflow established | Reproducible build, tests, and physical-device verification |
| M3 | File management and SAF | Persistable access and recent-file prototype implemented; provider validation pending | Persisted URI permissions, recent-file recovery, provider and revocation tests |
| M4 | PDF reader foundation | Design direction established | Working reader prototype and device/corpus verification |
| M5 | Office engine feasibility | Not started | Prototype, licence review, performance and fidelity evidence |
| M6 | Creative modules | Not started | Reviewed module plans and working prototypes |
| M7 | Desktop expansion | Not started | Platform-specific architecture and release verification |
| M8 | FORMA Local Intelligence | Local-AI-first architecture committed; llama.cpp isolated prototype selected | Model governance, runtime/device benchmarks, offline pilot, privacy and licence tests |

## Working rules

1. Drafted source is not implemented source.
2. Implemented source is not a passing build.
3. A passing build is not device verification.
4. A dependency is not approved until licence, security, maintenance, and distribution conditions are reviewed.
5. A milestone cannot be complete without recorded acceptance evidence.
6. Core workflows must remain useful without accounts, cloud services, or AI.
7. Local AI is preferred; cloud AI must be opt-in, require explicit per-request consent, and never silently receive documents.
8. Material architecture, cost, licence, and security decisions require documented review.

## Immediate priorities

1. Verify the note/editor commits in CI and resolve any build or test failures.
2. Test persistent SAF permissions, text-file reading, and recent-file recovery on physical Android devices and multiple providers.
3. Add a basic in-app PDF reader prototype.
4. Add a reproducible Gradle wrapper and improve build reproducibility.
5. Implement a synthetic benchmark harness for local AI and specialist inference.
6. Evaluate office-engine candidates before integration.

## Local AI evaluation status

The runtime and model evaluation framework is documented in [the evaluation plan](18-local-ai-runtime-evaluation-plan.md). llama.cpp is selected for an isolated prototype by [ADR-001](19-adr-local-ai-runtime-prototype.md); production approval and model selection remain deferred pending evidence for suitable on-device language-model workloads. ONNX Runtime remains under consideration for specialist models. Physical-device benchmarks, model licence/provenance review, offline verification, and a recorded go/no-go decision are required before a production dependency is introduced.
