# FORMA — ChatGPT Project Source Index and Authority

**Document ID:** FORMA-KB-001  
**Status:** Proposed controlled navigation and precedence reference  
**Prepared:** 30 December 2026  
**Repository:** https://github.com/sudo-love-me/FORMA  
**Purpose:** Identify the five maintained FORMA project sources, establish authority when sources conflict, and prevent drafts or stale status snapshots from being treated as approved requirements.

## 1. Authority and decision rights

FORMA has one founder and sole current product decision-maker and repository maintainer: `sudo-love-me`.

- The founder controls product direction, priorities, acceptance of product proposals, spending, production releases and authorization to merge into `main`.
- AI assistants may inspect, research, recommend, design, implement, test, review and document within granted permissions. They do not independently approve product direction, authorize spending, create legal commitments, issue releases or merge.
- Public contributors may submit work under the published licence and contribution rules. Contribution does not grant repository administration or product authority.
- A draft, branch, pull request, generated document or AI recommendation is not an adopted decision merely because it exists.

The accepted solo-maintainer governance policy supersedes historical wording describing three brothers as equal decision-makers. No second founder, co-founder or designated second human reviewer is established.

## 2. Source precedence

When sources disagree, apply this order:

1. The founder's latest explicit decision.
2. Adopted governance and controlled decisions on `main`, including accepted amendments and accepted ADRs.
3. Approved product, architecture, security and quality baselines on `main`.
4. Current implementation and exact verification evidence on `main`. Code establishes implementation facts, not product intent.
5. Draft requirements and directional roadmap proposals.
6. Open pull requests and feature branches.
7. Uploaded project files, prior conversation summaries, external research and AI-generated drafts.

A newer timestamp alone does not confer authority. If a material conflict remains unresolved, identify it and recommend a resolution rather than silently inventing policy.

## 3. The five canonical project sources

The following five files are the consolidated project knowledge baseline. Each source retains its own status and scope; the set does not imply that every requirement or proposal has been approved.

| Source | Canonical file | Authority and use |
|---|---|---|
| 1 — Governance | [Governance, Decision Rights and AI-Assisted Development](FORMA_SOURCE_1_GOVERNANCE_AND_AI_WORKFLOW.md) | Founder authority, AI/contributor boundaries, development workflow, PR discipline, zero-spend and legal constraints. |
| 2 — Product | [Product Vision, Scope, Roadmap and Requirements](FORMA_SOURCE_2_PRODUCT_VISION_AND_REQUIREMENTS.md) | Product vision, modules, draft requirements, acceptance criteria, roadmap and open product approvals. |
| 3 — Engineering | [Master Design, Architecture and Engineering Standard](FORMA_SOURCE_3_DESIGN_ARCHITECTURE_AND_ENGINEERING.md) | UX/accessibility, architecture, file lifecycle, engine boundaries, reliability, ADR and technical review gates. |
| 4 — Security | [Security, Privacy, Data Protection and Threat Model](FORMA_SOURCE_4_SECURITY_PRIVACY_AND_THREAT_MODEL.md) | Assets, trust boundaries, mandatory controls, threat scenarios, mitigations and assurance limitations. |
| 5 — Quality | [Quality, Verification, Traceability and Project Status](FORMA_SOURCE_5_QUALITY_TRACEABILITY_AND_PROJECT_STATUS.md) | Test levels, evidence rules, requirement states, traceability, verification history and known gaps. |

Supporting repository documents remain useful for implementation detail:
- [Team Governance](TEAM_GOVERNANCE.md) — adopted policy, including batch-based delivery and pull-request discipline.
- [AI Development Rules](AI_DEVELOPMENT_RULES.md) — operational agent safeguards.
- [Contributing Guide](../CONTRIBUTING.md) — public contribution process.
- [FORMA AI Product Direction and Capabilities](FORMA_AI_PRODUCT_DIRECTION_AND_CAPABILITIES.md) — founder-directed audience and AI purpose, proposed capability requirements and explicit non-decisions.
- [FORMA AI Architecture, Interaction and Evaluation Plan](FORMA_AI_ARCHITECTURE_AND_UX_PLAN.md) — proposed logical architecture, UX flows, model evaluation, security boundaries and phased plan; not a production ADR.
- [Architecture Decision Records](adr/) — check each ADR's status; proposed ADRs are not accepted decisions.
- [README](../README.md) — user-facing project overview; check current branch and revision.

## 4. Required use by AI assistants and contributors

Before planning or changing FORMA:

1. Read the relevant parts of all five canonical sources and supporting controlled documents.
2. Inspect current repository files, branch/PR state and exact workflow evidence. Do not rely on a previous chat summary when live repository evidence is available.
3. Classify statements as current fact, adopted decision, draft requirement, proposal, historical information or unknown.
4. Preserve stable requirement, test, threat and ADR identifiers. Do not delete, renumber or reuse IDs without an authorized decision.
5. Link requirements to design, implementation and verification evidence where applicable.
6. Distinguish implemented behavior from verified behavior and physical-device/user acceptance.
7. Report conflicts, assumptions, limitations, skipped checks and residual risks explicitly.
8. Use a dedicated branch and a focused draft PR for each coherent scope. Batch related changes and verify the latest PR head.
9. Never merge, close a PR, mark a draft ready, authorize spending or make a legal/production commitment without the founder's explicit authorization.

## 5. Product and technical boundaries

The current product direction is an Android-first, local-first productivity and creative workspace. Requirements remain draft unless individually adopted. Roadmap items are directional and are not delivery promises.

The application should preserve user control of files, support offline core workflows, avoid silent uploads, use reviewed specialist-engine boundaries and make compatibility claims only where evidence supports them. No production office engine, full office-format compatibility guarantee, production cloud document-processing path or production AI runtime/model is established by these sources.

The founder-directed direction is offline-first, online-second: bounded, user-consented public-source research for current facts, with any synthesis performed locally. This supersedes the earlier cancellation only for bounded, user-consented public-source retrieval. The initial Android workflow is user-driven external browser/search handoff and explicit selected plain-text import; FORMA does not automatically fetch pages, crawl the web, transmit private workspace context, or use cloud inference. Direct in-app provider retrieval, an Android network client, production provider selection, and production AI runtime integration remain unapproved. The isolated You.com MCP proof of concept is developer-only and synthetic-data-only. PR #94 and PR #95 implement overlapping Sharesheet entry points and must be reconciled to one canonical receiver before merge; the intended accepted-source experience is a bounded, temporary Research Online session with preview and confirmation. Existing YouTube functionality remains unchanged. FORMA AI's student-first learning emphasis, alongside document work, office productivity, reporting and business tasks, remains the current product direction.

## 6. Documentation maintenance and limitations

- Update the relevant canonical source in the same PR as a material policy, product, architecture, security or quality change.
- Keep this index synchronized when canonical source paths or authority change.
- Prefer one canonical source per subject; link supporting details instead of creating competing copies.
- Refresh project-status and verification claims against live repository state and exact commit/run evidence.
- This index does not claim all requirements are approved, all architecture decisions are final, all security controls are independently audited, or all device tests have passed.
