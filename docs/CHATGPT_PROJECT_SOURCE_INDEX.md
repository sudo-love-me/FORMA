# FORMA — ChatGPT Project Source Index and Authority

**Document ID:** FORMA-KB-001  
**Status:** Proposed controlled project reference  
**Prepared:** 29 December 2026  
**Repository baseline:** `main` at `c725fe577946f35e159e0ebab518278821bef85b`  
**Purpose:** Identify the authoritative project sources for ChatGPT and other AI-assisted contributors, establish precedence when sources conflict, and prevent outdated drafts or assumptions from becoming requirements.

## 1. Authority and decision rights

FORMA has one founder and sole current product decision-maker: the repository owner `sudo-love-me`.

- The founder controls product direction, priorities, acceptance of product proposals, and authorization of changes to project policy.
- The founder retains exclusive final authority to approve and merge changes into `main`.
- AI assistants may inspect, research, recommend, design, implement, test, review, and document within the permissions granted. They do not independently approve product direction, authorize spending, create legal commitments, issue production releases, or merge changes.
- Public contributors may submit work under the published licence and contribution rules; contribution does not confer governance or repository administration authority.
- A draft, branch, pull request, generated document, or AI recommendation is not an adopted project decision merely because it exists.

This reflects the current solo-founder model. Do not reintroduce references to three brothers, shared founder authority, co-founders, or a second human reviewer as current project facts.

## 2. Source precedence

When sources disagree, apply this order, subject to the founder's explicit newer direction:

1. **The founder's latest explicit decision** in the current project conversation or a recorded decision accepted by the founder.
2. **Adopted governance and controlled decisions on `main`**, especially `docs/TEAM_GOVERNANCE.md`, accepted amendments, and accepted ADRs.
3. **Current approved product and engineering baselines on `main`**, including requirements, architecture, security/privacy, test strategy, and traceability.
4. **Current implementation and verification evidence on `main`**, including source code, tests, CI results, and `docs/PROJECT_STATUS.md`. Code proves implementation details; it does not by itself establish product intent.
5. **Directional or draft planning documents**, including the roadmap and draft requirements. Treat these as proposals until approved.
6. **Open pull requests and feature branches.** These describe proposed work only and must not be represented as merged, approved, or released.
7. **Uploaded ChatGPT project files, prior chat summaries, external research, and AI-generated drafts.** These are context, not automatic authority. Check them against current repository sources and the founder's latest direction.

A later source does not automatically outrank an earlier one merely because its timestamp is newer. Its adoption/status and decision authority matter. If two controlled sources conflict and no explicit precedence resolves the conflict, report the conflict and recommend a resolution; do not silently choose or invent policy.

## 3. Governance reconciliation and legacy uploads

The uploaded Team Governance text and the uploaded FORMA Master Design & Engineering Standard v1.0 contain legacy wording describing three brothers as product decision-makers. That wording is not the current governance model.

The repository's adopted solo-maintainer policy is `docs/TEAM_GOVERNANCE.md`. The Master Design & Engineering Standard's governance assumptions are amended by `docs/MASTER_DESIGN_ENGINEERING_STANDARD_SOLO_MAINTAINER_ADDENDUM.md`, which expressly takes precedence over conflicting governance wording in the historical v1.0 standard. The original standard's technical, design, privacy, security, accessibility, traceability, testing, and release-quality requirements remain applicable unless expressly amended.

Therefore:
- Do not use the legacy "three brothers" language as current authority.
- When consulting the original DOCX standard, consult the solo-maintainer addendum with it.
- Preserve the original standard as a historical technical baseline; do not silently rewrite or discard its technical requirements.
- Prefer the repository-controlled versions and links below over older uploaded copies.
- The uploaded AI-assisted workflow standard is useful operational guidance, but current repository governance and the founder's latest explicit directions take precedence.

## 4. Canonical project sources

The links below point to the repository's `main` branch. The source index itself is a navigation and precedence document; the linked controlled documents remain authoritative for their respective subjects.

### Governance and AI collaboration

| Source | Authority and intended use |
|---|---|
| [Team Governance & AI-Assisted Development Policy](TEAM_GOVERNANCE.md) | Primary governance source: sole founder, decision rights, solo-maintainer safeguards, contribution boundaries, PR workflow, privacy, legal and spending constraints. |
| [Master Design & Engineering Standard — Solo-Maintainer Governance Addendum](MASTER_DESIGN_ENGINEERING_STANDARD_SOLO_MAINTAINER_ADDENDUM.md) | Mandatory governance amendment to the historical MDES v1.0. Read with the original standard. |
| [AI-Assisted Development Rules](AI_DEVELOPMENT_RULES.md) | Operational rules for AI agents: repository safety, implementation quality, security, dependencies, verification, and truthful reporting. |
| [Contributing Guide](../CONTRIBUTING.md) | Public contribution process and contributor expectations. |

### Product definition

| Source | Authority and intended use |
|---|---|
| [Product Direction](PRODUCT_DIRECTION.md) | Vision, target-user hypotheses, product promise, product boundaries, experience principles, platform sequence, and candidate success measures. Directional; audience hypotheses are not validated market research. |
| [Requirements Baseline](REQUIREMENTS_BASELINE.md) | Stable requirement identifiers, priorities, and acceptance criteria. Its status is draft for review; do not describe draft requirements as founder-approved unless separately recorded. |
| [Roadmap](ROADMAP.md) | Sequencing and milestone plan. Directional, not a delivery promise; check current project status before claiming a milestone is complete. |
| [Current Project Status](PROJECT_STATUS.md) | Snapshot of merged work, CI evidence, open work, known limitations, and release status. Check its status date and commit before relying on it. |

### Architecture, security, and quality

| Source | Authority and intended use |
|---|---|
| [Architecture Baseline](ARCHITECTURE.md) | Current architecture facts, logical boundaries, file lifecycle, engine adapter requirements, platform strategy, and architecture gates. |
| [Security and Privacy](SECURITY_PRIVACY.md) | Security/privacy principles, controls, threat-model expectations, and explicit limitations of assurance. |
| [Test Strategy](TEST_STRATEGY.md) | Test levels, required workflow coverage, physical-device expectations, exit criteria, and evidence format. |
| [Requirements Traceability](TRACEABILITY.md) | Maps requirements to implementation and verification status; distinguish implemented from verified and partial. |
| [Verification Log](VERIFICATION_LOG.md) | Recorded verification evidence. Confirm exact commit, run, scope, and skipped checks. |
| [Architecture Decision Records](decisions/) | Accepted, proposed, and superseded technical decisions. Check each ADR's status; a proposed ADR is not an approval. |

## 5. How an AI assistant must use these sources

Before planning or changing FORMA:

1. Read this index and the applicable governance, product, architecture, security, and testing sources.
2. Inspect the latest relevant repository files and history on the intended base branch; do not rely on a previous chat summary when current evidence is available.
3. Establish whether each input is adopted, draft, proposed, superseded, historical, or merely an open-PR change.
4. Separate statements into:
   - **Current fact:** verified in current source or repository evidence.
   - **Adopted requirement/decision:** explicitly accepted by the founder or recorded as accepted.
   - **Proposal:** recommendation not yet accepted.
   - **Unknown/open decision:** information not established by available sources.
5. Preserve requirement and ADR identifiers. Do not silently delete, renumber, or reuse them.
6. Link implementation and tests to requirements where practical. Do not mark a requirement verified solely because code exists or CI passed if device or user acceptance is still required.
7. When sources conflict, state the exact conflict, identify the controlling source, and propose a safe resolution.
8. Do not invent product commitments, target-user research, compatibility guarantees, release dates, legal status, test results, or approvals.
9. Make repository changes on a dedicated branch and focused draft PR. Batch related edits, use meaningful commits, and verify the latest PR head.
10. Never merge, change a PR from draft to ready, authorize spending, or make a legal/production commitment without the founder's explicit authorization.

## 6. Product-definition status and open decisions

The current product direction describes FORMA as an open-source, Android-first productivity and creative workspace with a longer-term goal of bringing documents, spreadsheets, presentations, PDF work, raster image editing, and vector design into one coherent application. The current README and project-status documents identify the application as an early Android prototype, not a finished productivity suite.

Current product principles include:
- A unified workspace with consistent navigation and document lifecycle.
- User-controlled files and local-first core workflows.
- Privacy by default and explicit consent for networked processing.
- Interoperable formats and evidence-based compatibility claims.
- Accessibility and platform-appropriate interaction.
- Optional local-AI-first direction; no production AI runtime or model is currently integrated or approved.

The following must remain open unless the founder records a decision:
- Final target-user prioritization and validated user research.
- Product-level release scope and minimum viable release definition.
- Measurable performance, reliability, accessibility, and compatibility targets.
- Which office/PDF/image/vector engines, if any, are approved for production.
- Cross-platform architecture and delivery commitments beyond the current Android-first sequence.
- Any account, cloud sync, collaboration, analytics, or cloud-AI capability.
- Commercial, nonprofit/legal, funding, and distribution decisions beyond the current governance and zero-spending constraints.

Do not convert roadmap ideas or candidate success measures into binding commitments without founder approval.

## 7. Documentation maintenance

- Update the relevant controlled source in the same focused PR as a material behavior or policy change.
- Keep status dates and commit/run references accurate.
- Use stable IDs for requirements, tests, risks, and decisions.
- Mark documents as draft, proposed, accepted, superseded, or historical.
- Keep this index synchronized when canonical source paths or authority change.
- Prefer one canonical document per subject; link related sources instead of copying entire sections into competing documents.

## 8. Current source set limitations

This index does not claim that all requirements are approved, all architecture decisions are final, all security controls have been independently audited, or all physical-device tests have passed. The repository's current status and verification log govern implementation claims. Open PRs are proposals until merged, and a passing CI run applies only to the exact commit and checks recorded by that run.
