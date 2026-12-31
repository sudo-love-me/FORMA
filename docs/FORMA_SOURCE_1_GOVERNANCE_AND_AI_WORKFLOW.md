# FORMA Source 1 of 5 — Governance, Decision Rights and AI-Assisted Development

**Document ID:** FORMA-SOURCE-01  
**Version:** 1.0 — Consolidated source baseline  
**Prepared:** 29 December 2026  
**Status:** Consolidates adopted repository policy and operating standards  
**Repository:** https://github.com/sudo-love-me/FORMA

## 1. Purpose and authority

This is the primary governance and AI-collaboration source for FORMA. It consolidates the Team Governance & AI-Assisted Development Policy, the AI-Assisted Development Workflow Standard uploaded to the ChatGPT Project, the repository's AI development rules, contribution workflow, and the accepted solo-maintainer amendment to the Master Design & Engineering Standard.

FORMA is an open-source productivity application maintained by one founder. The founder and sole current product decision-maker and maintainer is repository owner `sudo-love-me`. The founder sets product direction and priorities, controls repository permissions, and retains exclusive final authority to authorize merges into `main`.

The original uploaded Team Governance policy and MDES v1.0 contain historical statements about three brothers as equal product decision-makers. Those statements are superseded by the founder's explicit later decision and the accepted repository governance policy effective 27 December 2026. They are retained as historical source material, not current authority. There is no second founder, co-founder, or designated second human reviewer.

This policy does not create a legal entity, transfer intellectual property, establish corporate membership or trusteeship, or determine ownership of pre-existing assets. Applicable licences and actual rights remain controlling.

## 2. Decision rights

### Founder
- Sole current product decision-maker and repository maintainer.
- Approves product direction, priorities, scope and material policy changes.
- Retains final authority over merges to `main`, production releases, spending, legal commitments, and distribution identity.
- May accept, reject, or defer AI recommendations.

### AI assistants
Within authorized tool permissions, may inspect, research, plan, design, implement, test, review and document.
- Have no independent product, legal, repository ownership, signing, release, spending or merge authority.
- Must not treat a proposal, draft, open PR or AI-generated artifact as an adopted decision.
- Must never claim an action, branch, file, test, build, artifact or deployment succeeded unless verified.
- Must report limitations, failed/skipped checks and residual risks accurately.
- AI review is supplementary analysis, not independent human review.

### External contributors
May submit code, documentation, design feedback, tests, accessibility reports and reproducible defects under the published licence and contribution rules. Contribution does not grant repository administration, production signing, distribution-account access or product authority.

## 3. Source authority and conflict resolution

Apply this precedence:
1. The founder's latest explicit decision.
2. Adopted governance and controlled decisions on `main`, including accepted ADRs and amendments.
3. Approved product, architecture, security and quality baselines on `main`.
4. Current implementation and exact verification evidence on `main` (code proves implementation, not product intent).
5. Draft requirements, proposals and roadmap.
6. Open PRs and feature branches (proposed work only).
7. Uploaded ChatGPT files, old conversations, external research and AI drafts (context, not automatic authority).

A later timestamp alone does not make a draft authoritative. When a material conflict remains unresolved, state it and recommend a resolution; do not silently invent a policy.

## 4. GitHub-first development workflow

AI assistants should use authorized GitHub integrations directly. Do not require the founder to copy/paste code or terminal scripts when the repository integration can perform the task. Do not claim access to the founder's local computer, Android Studio, emulator or physical device unless actually available and used.

For each coherent development scope:
1. Define the user problem, intended value, scope, acceptance criteria and affected requirement IDs.
2. Inspect the current base branch, implementation, tests, dependencies, ADRs and open PRs.
3. Investigate architecture, security, privacy, accessibility, compatibility, performance and failure modes before coding.
4. Use a dedicated branch based on the latest approved `main`; never develop directly on `main`.
5. Keep one PR for a complete feature or closely related scope. Split only for genuine technical, security, dependency, release or review boundaries. Do not bundle unrelated work merely to reduce PR count.
6. Implement related files as a coordinated batch; preserve unrelated behavior.
7. Group work into a small number of meaningful commits, not one commit per file or trivial edit.
8. Avoid pushing unusable intermediate states. Batch work before pushing where possible to avoid redundant CI runs.
9. Run targeted checks during development and required full CI at meaningful checkpoints, including the final candidate commit.
10. Self-review the complete diff, changed files, secrets, permissions, data handling, dependencies, error paths and regression risks.
11. Open a focused draft PR describing purpose, scope, requirement IDs, exact tests/results, security/privacy/accessibility/compatibility impact, limitations and rollback.
12. Verify checks against the latest PR head SHA. A pass on an earlier SHA does not validate a later commit.
13. Keep the PR draft until implementation, self-review and verification are complete and the founder is ready to review.
14. Do not merge, mark ready, close, retarget, or otherwise change PR review/merge state without explicit founder authorization.

A single PR may contain multiple coordinated commits. This is one PR per coherent scope, not one PR per commit. Required CI/security gates must not be weakened to reduce workflow usage.

## 5. Secure implementation rules

- Treat the Android client, imported files, SAF providers, clipboard, external content, PR code, dependencies, CI artifacts and future network responses as untrusted.
- Never commit or expose API keys, database credentials, webhook secrets, signing keys, access tokens or private environment values.
- Store sensitive credentials and tokens using platform-secure mechanisms such as Android Keystore-backed encryption; do not put secrets in ordinary preferences, logs or saved-state bundles.
- Validate inputs, file metadata, sizes, MIME/content, numeric ranges, parser boundaries and state transitions at the point of use.
- Reject malformed, negative, out-of-range or overflow-prone values where relevant.
- Handle errors explicitly; do not swallow exceptions or report success before an operation has completed and been checked.
- Use structured diagnostic events without document contents, filenames, secrets or unnecessary personal data.
- Preserve source documents until output writes complete and are verified.
- Cloud processing must be disclosed, user-invoked and explicitly consented to for the specific transfer. No silent cloud fallback.
- Request only permissions required for the user-visible action.
- Review dependencies for purpose, licence, maintenance, transitive dependencies, security history, size and update ownership.
- Pause affected work and report material data-loss, privacy, security or release-integrity risks.

## 6. Solo-maintainer compensating controls

Because there is no second human reviewer, use:
- Required CI checks on protected branches.
- Least-privilege, read-only validation workflows by default.
- Immutable SHA pins for third-party CI actions.
- Strict dependency locking and checksum verification.
- Secret scanning and dependency/security scanning where available without cost.
- Unit, instrumentation and regression tests for changed behavior.
- Explicit diff/scope review before merge.
- No production secrets in fork PRs or untrusted workflows.
- Release artifact digests and source-commit provenance.
- Explicit records of skipped tests, exceptions and residual risks.
- Physical-device testing for release-critical workflows when hardware is available.

These safeguards reduce risk but do not provide independent human review. High-impact cryptography, authentication, payment, key custody, destructive migration or privileged release-infrastructure changes must not reach production without adequate independent assurance. AI review is not a substitute.

## 7. Verification vocabulary and reporting

Report separately: static checks, unit tests, integration/UI tests, emulator tests, physical-device tests and founder acceptance. A green CI result proves only the checks that actually ran on the exact commit. It does not prove security, physical compatibility or user acceptance.

Never describe queued, skipped, cancelled or unrun checks as passing. Record exact commit SHA, workflow/run, environment, scope, result and limitations.

## 8. Legal, financial and distribution boundaries

FORMA is an unincorporated open-source project. The founder has expressed a nonprofit-oriented intention, but no legal entity has been formed. No SEC registration, BIR tax exemption, charitable/donee status, corporate membership or trustee structure may be claimed.

The current project phase has a zero-spending constraint. This document does not authorize incorporation, filings, paid services, paid developer accounts, fundraising or financial commitments. No production signing/distribution setup or production release is currently established.

Project-owned FORMA code is Apache-2.0. Third-party components retain their own licences and notices. This document does not transfer intellectual property.

## 9. Document lineage and retained source files

This consolidated source replaces the need to attach these separately to the ChatGPT Project:
- `##-Team-Governance-&-AI-Assisted-Development-Policy.txt` — historical version; its three-brother governance statements are superseded.
- `FORMA_AI_Assisted_Development_Workflow_Standard.md` — operating workflow incorporated above.
- `docs/TEAM_GOVERNANCE.md`, `docs/AI_DEVELOPMENT_RULES.md`, `CONTRIBUTING.md`, and `docs/MASTER_DESIGN_ENGINEERING_STANDARD_SOLO_MAINTAINER_ADDENDUM.md` — repository-controlled details consolidated here.

The original MDES v1.0 technical/design requirements are consolidated in Source 3; its conflicting governance section is superseded by this source and the accepted addendum.
