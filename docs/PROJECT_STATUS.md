# FORMA project status

**Status date:** 2026-12-25  
**Overall phase:** Initiation and Android application foundation  
**Repository:** Public GitHub repository  
**Project code licence:** Apache-2.0  
**Release status:** No production release; temporary CI debug APK available for development preview  
**Latest known CI:** Passing — Android debug build, unit tests, and APK artifact upload completed successfully (run 51716173835)

## Repository work completed

The public repository contains:
- [Download and installation guide](INSTALLATION.md) for the temporary CI-generated Android debug APK.
- Project overview, product direction, staged roadmap, and initial requirements/architecture documentation.
- Apache-2.0 licence for project-owned code.
- Licensing review policy.
- Contribution guide, Code of Conduct, security policy, and issue/PR templates.
- Initial Android Gradle project scaffold.
- Initial Kotlin/Compose workspace with Home, Files, and Settings destinations.
- Android document picker integration using SAF.
- GitHub Actions Android build and test workflow.
- Product differentiation strategy.
- Product quality standards.
- Cross-module workflow specification.
- Phone, tablet, foldable, and desktop experience specification.
- Document compatibility test programme.
- Local-AI-first intelligence architecture proposal, including model governance, Android resource strategy, and optional cloud-provider policy.

The strategy/specification documents describe intended behaviour. They do not mean those features are implemented.

## Latest CI evidence

The Compose dependency baseline was corrected and the subsequent CI workflow run [51716173835](https://github.com/sudo-love-me/FORMA/actions/runs/51716173835) passed the Android debug build, unit tests, and APK artifact upload. The workflow retains the APK artifact for 14 days. This is CI evidence, not physical-device installation or release certification.

## What has not been verified or implemented

- Latest CI run passed the debug build, unit tests, and APK artifact upload; physical-device installation and verification remain outstanding.
- The CI debug APK has not yet been verified through manual installation and use on a physical Android device.
- The selected document URI is currently transient UI state; persistent permissions and recent-file storage are not implemented.
- No PDF renderer or editor is integrated.
- No office, raster, or vector editing engine is integrated.
- No file-format compatibility claims have been validated.
- llama.cpp is selected only for an isolated local LLM prototype by ADR-001; no runtime is yet integrated into the app, no model is selected or approved, and no AI feature is implemented. ONNX Runtime remains a specialist-model candidate. Cloud processing is optional, off by default, and requires explicit consent.
- No Windows or Linux application has been built.

## Milestone register

| ID | Milestone | Status | Exit evidence |
| --- | --- | --- | --- |
| M0 | Repository and governance baseline | Established | Licence and governance files committed |
| M1 | Product and architecture baseline | Strategy/specifications committed; review ongoing | Approved requirements, ADRs, risk and dependency audits |
| M2 | Android workspace foundation | Initial scaffold committed; CI correction awaiting verification | Passing reproducible build, tests, and device verification |
| M3 | File management and SAF | Picker prototype only | Persisted URI permissions, recent-file store, provider and recovery tests |
| M4 | PDF reader foundation | Design direction established | Working reader prototype and device/corpus verification |
| M5 | Office engine feasibility | Not started | Prototype, licence review, performance and fidelity evidence |
| M6 | Creative modules | Not started | Reviewed module plans and working prototypes |
| M7 | Desktop expansion | Not started | Platform-specific architecture and release verification |
| M8 | FORMA Local Intelligence | Local-AI-first architecture committed; llama.cpp prototype candidate selected; no app integration | Model governance, local runtime/device benchmarks, offline pilot, privacy and licence tests |

## Working rules

1. Drafted source is not implemented source.
2. Implemented source is not a passing build.
3. A passing build is not device verification.
4. A dependency is not approved until licence, security, maintenance, and distribution conditions are reviewed.
5. A milestone cannot be marked complete without evidence.
6. Core workflows must remain useful without accounts, cloud services, or AI.
7. Local AI is the preferred architecture; cloud AI must remain opt-in with explicit per-request consent and no silent fallback.
7. Material architecture, cost, licence, and security decisions require documented review.

## Immediate priorities

1. Add a reproducible Gradle wrapper.
2. Implement persistent SAF permissions and recent-file metadata.
3. Build and verify the first PDF reader prototype.
4. Implement the benchmark harness and record physical Android device inventory.
5. Review requirements and architecture against working prototypes.
6. Evaluate office engine candidates before integration.
7. Define the model approval checklist and benchmark local OCR/runtime candidates before selecting any AI dependency.


## Local AI evaluation status

The local runtime and model evaluation framework is documented in [the evaluation plan](18-local-ai-runtime-evaluation-plan.md). llama.cpp is selected for an isolated prototype by [ADR-001](19-adr-local-ai-runtime-prototype.md); production approval and model selection remain deferred pending evidence.for suitable on-device language-model workloads, while ONNX Runtime is evaluated for specialist models. No candidate has been selected, approved, or integrated. Physical-device benchmarks, model licence/provenance review, and a recorded architecture decision are required before a production dependency is introduced.
