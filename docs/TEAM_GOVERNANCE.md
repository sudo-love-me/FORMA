# FORMA team governance

**Status:** Repository reference copy of the official Team Governance & AI-Assisted Development Policy.  
**Source policy effective date:** 2026-12-25

## Decision rights

- The three brothers have equal standing in product decisions.
- ChatGPT assistants may research, recommend, implement, test, review, and document; they do not independently decide product direction.
- The GitHub repository owner, `sudo-love-me`, retains exclusive final authority to approve and merge changes into `main`.
- Product decision authority and repository merge authority are separate.

## Official branch and pull-request workflow

The source policy is explicit: every task starts from the latest approved `main`, every logical task uses its own dedicated branch, and every pull request targets `main`. Development must never occur directly on `main`.

There is no stacked-PR exception in the current official policy. If a change depends on an unmerged feature, contributors must coordinate sequencing, wait for the prerequisite to be merged, then create a fresh branch from the updated `main` and reapply only the dependent change. Any future exception requires a formal collaborative policy revision and repository documentation update; assistants must not invent or assume one.

## Standard change workflow

1. Propose and record the task, user problem, acceptance criteria, and requirement links.
2. Inspect the current implementation, architecture, open pull requests, risks, and dependencies.
3. Create a dedicated task branch from the latest approved `main`.
4. Implement the smallest coherent change while preserving unrelated behaviour.
5. Run relevant automated checks and review the diff.
6. Open a Draft PR targeting `main`, with scope, requirement IDs, tests, results, limitations, security/privacy/accessibility impact, and device-test status.
7. Obtain collaborative product review as appropriate and repository-owner merge approval.
8. Update controlled documentation and verification evidence with the implementation.

## Coordination

- One logical task per branch and PR.
- Contributors must coordinate overlapping file changes.
- Do not overwrite another contributor's work.
- Do not bypass repository protections.
- Do not claim an action, test, or review succeeded without verifiable evidence.
- Physical-device testing and user acceptance are recorded separately from CI.

## Disagreements and escalation

Product disagreements are discussed by the brothers. AI may explain evidence and trade-offs but does not cast a deciding vote. Data-loss, privacy, security, or release-integrity risks must be raised before the affected change proceeds.

## Controlled records

The repository's canonical records are listed in [ENGINEERING_BASELINE_RECONCILIATION.md](ENGINEERING_BASELINE_RECONCILIATION.md). Changes to governance require review and versioned documentation.
