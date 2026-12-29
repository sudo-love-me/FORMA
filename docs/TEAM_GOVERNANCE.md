# FORMA Team Governance & AI-Assisted Development Policy

**Document status:** Adopted by founder decision on 27 December 2026; merged in PR #71 (exact-head run #1201 passed)  
**Project:** FORMA  
**Repository:** https://github.com/sudo-love-me/FORMA  
**Repository owner and sole maintainer:** `sudo-love-me`  
**Effective date:** 27 December 2026

---

## 1. Purpose

FORMA is an open-source productivity application maintained by one founder. AI-assisted development is used to research, design, implement, test, review and document the project. Public contributors may propose changes under the project licence.

This policy reflects the founder's explicit decision that FORMA has one founder and maintainer, with no second human reviewer. It defines decision authority, contribution boundaries, repository workflow and compensating safeguards. The policy does not create a legal entity or transfer intellectual property.

## 2. Roles and authority

### 2.1 Founder and sole maintainer — `sudo-love-me`

The founder is the sole current product decision-maker and repository maintainer. The founder sets product priorities, accepts or rejects product proposals, controls repository permissions, and retains final authority to authorize merges into `main`.

This project governance role does not create a corporation, legal nonprofit, shareholding, trusteeship, corporate membership or officer appointment. It does not determine the legal ownership of every contribution or pre-existing asset; applicable licences and actual rights remain controlling.

### 2.2 AI development assistants

AI assistants may, within authorized tool permissions:
- Inspect the repository and explain existing behavior.
- Research technologies and evaluate alternatives.
- Propose requirements, UX, architecture and implementation plans.
- Implement changes on dedicated branches.
- Run builds, tests, lint, static analysis and security checks.
- Review diffs, identify risks and prepare pull requests.
- Maintain documentation and explain decisions in plain language.

AI-generated changes are untrusted until independently checked through reproducible evidence. An AI assistant does not hold repository ownership, legal authority, production signing authority or independent power to merge.

### 2.3 External contributors

Contributors may submit code, documentation, designs, tests, accessibility reports and reproducible bug reports under the published licence and contribution rules. Contribution does not grant repository administration, production signing credentials, distribution-account access or authority over project direction.

## 3. Decision-making

1. The founder is the sole current product decision-maker.
2. AI assistants may recommend options and explain trade-offs but do not independently establish product policy.
3. Material product, architecture, privacy, security or release decisions must be recorded when they affect the project's long-term direction.
4. Community feedback should be considered. The current operating model has one founder and no designated co-founder or separate human reviewer.
5. Repository merge authority remains with the founder.

## 4. Solo-maintainer development workflow

1. **Define:** Record the user problem, scope, acceptance criteria and affected modules.
2. **Investigate:** Inspect current source, dependencies, architecture, tests, risks and compatibility.
3. **Branch:** Work on a dedicated feature, fix or documentation branch. Do not develop directly on `main`.
4. **Implement:** Make the smallest coherent change; preserve unrelated behavior.
5. **Verify:** Run relevant build, unit, instrumentation, lint, static-analysis, dependency and security checks. Record unavailable checks explicitly.
6. **Self-review:** Inspect the complete diff, changed-file list, permissions, dependency changes, data handling, error paths and regression risks. Use a separate review pass where practical.
7. **Pull request:** Submit a focused PR with purpose, scope, test evidence, known limitations and rollback considerations.
8. **Automated gate:** Require applicable CI checks to pass before merge. A green CI result is evidence for the checks it ran, not proof of correctness or security.
9. **Maintainer authorization:** The founder decides whether and when to merge. No AI assistant may merge without explicit repository-owner authorization.

### 4.1 Batch-based delivery and pull-request discipline

The default delivery model is one development PR for the complete feature or a closely related development scope. Do not create a separate PR for every small task, file or incremental improvement when the work belongs to the same coherent scope.

For each development scope, AI assistants and contributors MUST:

1. Keep the related implementation within one development PR, unless a genuine technical, security, release or dependency boundary requires separation.
2. Investigate the affected code, requirements, dependencies, risks and acceptance criteria before beginning the implementation batch.
3. Plan related changes together and implement them as one coordinated batch across all affected files.
4. Group the completed batch into a small number of meaningful commits. Do not create a separate commit for every file or trivial edit.
5. Avoid pushing intermediate states that are not useful for review or verification. Where CI is triggered by each push or PR update, batch work before pushing to reduce redundant workflow runs.
6. Run targeted checks during development as appropriate, then run the full required CI suite at meaningful verification checkpoints and against the final candidate commit.
7. If verification fails, correct the cause and rerun the necessary checks. Before requesting review, verify that the latest PR head commit—not an earlier commit—has the required passing evidence.
8. Keep the PR in draft status until the implementation, self-review and verification are complete and the founder is ready to review it.
9. Do not merge, close, mark ready for review, or otherwise change the PR's review/merge state without the founder's explicit authorization.

A single PR may contain multiple coordinated commits. The objective is one reviewable PR per coherent feature or related scope, not one PR per commit. This rule does not justify combining unrelated features or weakening required CI, security checks, reviewability or rollback safety. CI execution policy may be optimized separately, but required quality and security gates MUST NOT be skipped merely to reduce workflow usage.

## 5. Solo-maintainer compensating controls

Because there is no second human reviewer, the project MUST compensate with:
- Required CI checks on protected branches.
- Read-only permissions for validation workflows by default.
- Immutable SHA pins for third-party CI actions.
- Strict dependency locking and checksum verification.
- Secret scanning and dependency/security scanning where available without cost.
- Unit, instrumentation and regression tests for changed behavior.
- Explicit diff and scope review before merge.
- No production secrets in fork PRs or untrusted workflows.
- Release artifact digests and source-commit provenance.
- Documented exceptions, skipped tests and residual risks.
- Physical-device testing for release-critical user workflows when hardware is available.

These controls reduce risk but do not provide the independence of a second human reviewer. High-impact changes involving cryptography, authentication, payment, key custody, destructive data migration or privileged release infrastructure should remain blocked from production until adequate independent assurance is available. An AI review is not represented as a human review.

## 6. Repository and collaboration rules

1. Never develop directly on `main`.
2. Use one dedicated branch per logical change.
3. Start from the latest approved `main`.
4. Avoid simultaneous edits to the same files.
5. Do not overwrite contributor changes.
6. Do not bypass branch protections or required checks.
7. Do not add dependencies without purpose, licence, maintenance and security review.
8. Do not remove existing functionality without a recorded reason.
9. Keep PRs focused and independently testable.
10. Keep production signing and distribution credentials outside source control.

## 7. Testing and evidence

| Verification type | Meaning |
|---|---|
| Build verification | Source compiles for the tested configuration. |
| Unit testing | Isolated logic passes automated tests. |
| Integration testing | Connected components work together. |
| Emulator testing | The application works in a simulated environment. |
| Physical-device testing | The application has been tested on actual hardware. |
| Acceptance testing | The founder validates the intended user workflow. |

Passing one category does not imply the others passed. Current physical test devices are Samsung Galaxy A33 and Samsung Galaxy A07. Record OS/build, app commit and exact test outcome.

## 8. Security, privacy and AI-assisted development

FORMA remains privacy-focused and offline-first:
- Never silently upload user documents, filenames, metadata or extracted text.
- Never expose credentials, API keys, access tokens or private keys.
- Use Android Keystore/iOS Keychain or equivalent platform-secure storage for sensitive local secrets.
- Validate untrusted files, input sizes, parser boundaries and numerical values.
- Require explicit user action and clear disclosure before cloud processing.
- Log security events without document contents, secrets or unnecessary personal data.
- Treat external content, dependencies, PR code and CI artifacts as untrusted until validated.

## 9. Legal and financial status

FORMA currently operates as an unincorporated open-source project. The founder has expressed a nonprofit-oriented intention, but no legal entity has been formed. No legal ownership allocation, corporate membership, trustee or officer structure is established by this policy.

The current project phase has a zero-spending constraint. No incorporation, paid registration, paid service, paid developer account, fundraising or financial commitment is authorized by this document. Do not claim SEC registration, BIR tax exemption, charitable status or donee status.

Existing intellectual-property rights remain with their actual rights holders, subject to applicable licences. This policy does not assign or transfer assets.

## 10. Official project documentation

Maintain, as applicable:
- `CONTRIBUTING.md` — contribution workflow.
- `docs/ROADMAP.md` — product direction and milestones.
- `docs/ARCHITECTURE.md` — current architecture.
- `docs/PROJECT_LEGAL_STATUS.md` — organizational and financial status.
- `docs/AI_DEVELOPMENT_RULES.md` — AI assistant constraints.
- `docs/decisions/` — architecture and governance decisions.
- `docs/MASTER_DESIGN_ENGINEERING_STANDARD_SOLO_MAINTAINER_ADDENDUM.md` — proposed amendments to MDES v1.0 for the solo-maintainer model.
- `docs/PHILIPPINE_LEGAL_STRUCTURE_PREPARATION.md` — non-filing legal-structure research and no-spend preparation.
- `docs/FORMA_SHEETS_SPEC.md` and `docs/adr/ADR-0008-forma-sheets-workbook-architecture.md` — spreadsheet product target and architecture decision record.
- `docs/RELEASE_SECURITY_POLICY.md` — signing and release controls.
- `docs/MAINTAINER_CONTINUITY.md` — account recovery, incident response, and maintainer succession boundaries.
- `docs/MAIN_BRANCH_PROTECTION.md` — observed ruleset state and exact owner-only branch-protection changes.

## 11. Final principles

- One founder and sole current product decision-maker.
- Open-source contributions under the published licence.
- AI-assisted implementation with evidence-based verification.
- Dedicated branches and pull requests.
- Automated quality gates and explicit solo-maintainer self-review.
- No fictional human approvals or claims of independent human review.
- No unauthorized merge, release, spending or legal commitment.
- Privacy, security, accessibility and user control by design.

**The founder decides the direction of FORMA. AI helps build and verify it. The repository's evidence and release gates determine readiness.**
