# FORMA team governance

**Status:** Proposed repository copy for review against the official Team Governance & AI-Assisted Development Policy.  
**Effective source policy date:** 2026-12-25

## Decision rights

- The three brothers have equal standing in product decisions.
- ChatGPT assistants may research, recommend, implement, test, review, and document; they do not independently decide product direction.
- The GitHub repository owner, `sudo-love-me`, retains exclusive final authority to approve and merge changes into `main`.
- Product decision authority and repository merge authority are separate.

## Standard change workflow

1. Propose and record the task, user problem, acceptance criteria, and requirement links.
2. Inspect the current implementation, architecture, open PRs, risks, and dependencies.
3. Create a dedicated task branch; never develop directly on `main`.
4. Implement the smallest coherent change while preserving unrelated behaviour.
5. Run relevant automated checks and review the diff.
6. Open a Draft PR with scope, requirement IDs, tests, results, limitations, security/privacy/accessibility impact, and device-test status.
7. Obtain collaborative product review as appropriate and repository-owner merge approval.
8. Update controlled documentation and verification evidence with the implementation.

## Branch policy and proposed clarification

The source policy says every PR targets `main` and every task starts from the latest approved `main`. This is the default and should remain the norm.

A narrow **stacked-PR exception is proposed**, not treated as adopted policy: a child PR may target a parent feature branch only when its implementation genuinely depends on the parent and a separate PR against `main` would duplicate or obscure the diff. Such a PR must name its parent, remain Draft, merge only after the parent, then be retargeted to `main` and reverified. This clarification requires the brothers' collaborative adoption and repository-owner approval. Until adopted, the source policy remains authoritative.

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
