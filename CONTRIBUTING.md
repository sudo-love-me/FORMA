# Contributing to FORMA

FORMA welcomes code, documentation, research, design feedback, accessibility testing, reproducible bug reports, and test cases. The three brothers are equal product decision-makers; the repository owner retains final authority over merges to `main`.

## Before contributing

1. Read the README, [current project status](docs/PROJECT_STATUS.md), [team governance](docs/TEAM_GOVERNANCE.md), and [AI development rules](docs/AI_DEVELOPMENT_RULES.md).
2. Check existing issues, open pull requests, and [TASKS.md](TASKS.md) before starting work.
3. For substantial changes, record the user problem, scope, acceptance criteria, and affected requirement IDs before implementation.
4. Do not introduce a third-party dependency without documenting its purpose, licence, maintenance status, transitive dependencies, and security implications.
5. Do not copy proprietary code, assets, branding, or documentation.
6. Do not edit the same files concurrently with another contributor; coordinate ownership first.

## Changes

- Inspect the current implementation before proposing a change.
- Keep each branch focused on one logical task.
- Start independent work from the latest approved `main`.
- Include tests for behaviour changes where practical.
- Update requirements, architecture, traceability, test strategy, security/privacy notes, and project status when affected.
- Record material technical choices in `docs/adr/` using sequential ADR identifiers.
- Do not claim support for a file format without representative tests.
- Avoid analytics, network services, or telemetry without an explicit privacy review.
- Preserve existing behaviour unless the change explicitly authorizes a change and records its impact.

## Branch and pull-request workflow

- Never develop directly on `main`.
- Use a dedicated branch per logical task (for example, `feature/pdf-search`, `fix/save-recovery`, or `docs/test-strategy`).
- The normal target for every pull request is `main`.
- **Dependent stacked pull requests are a controlled exception**, used only when a change cannot be reviewed or tested independently of an unmerged parent change. The PR must name the parent PR, explain the dependency, target the parent branch, and remain Draft until the parent is merged. After the parent is merged, retarget the child PR to `main`, rebase/update it, and rerun all required checks. Do not use stacked PRs merely to group unrelated work.
- Do not merge, close, retarget, or otherwise alter another contributor's PR without coordination.
- All PRs must use the repository template and state requirements addressed, user-visible impact, scope, tests and exact results, security/privacy/accessibility/compatibility impact, dependencies/licences, limitations, and physical-device status.
- A passing CI run does not establish physical-device verification or user acceptance.
- Only the repository owner may authorize and perform the final merge to `main`.

## Verification

Report each verification level separately: static checks, unit tests, integration/UI tests, emulator tests, physical-device tests, and user acceptance. Record commit SHA, workflow/test run, environment, result, and limitations in [the verification log](docs/VERIFICATION_LOG.md). Never describe queued, skipped, or unrun tests as passing.

## Licensing

Project-owned FORMA code is licensed under Apache-2.0. Identify third-party material and dependencies, retain required notices, and confirm redistribution rights before submitting them. Do not submit material whose ownership or redistribution rights cannot be confirmed.

## Conduct

All contributors are expected to follow the Code of Conduct.
