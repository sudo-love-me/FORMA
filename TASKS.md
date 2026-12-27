# FORMA — Outstanding Work Register

**Status date:** 27 December 2026  
**Source of truth:** GitHub repository state on `main`, pull-request heads, and exact workflow runs.  
**Maintainer model:** One founder and sole maintainer. No second human reviewer.  
**Cost constraint:** Zero-spending project phase. No paid services or legal filings are authorized.

## Completed and verified

| Workstream | Current evidence | Status |
|---|---|---|
| Android CI security hardening | PR #60 merged as `9a5ce499d6742002302e8b68a857b8669d9549aa` | Complete |
| Encrypted asynchronous editor drafts | PR #62 merged as `d063fcfd32fe43ed0c6b1f3d0b45d58fdb2da4cc` | Complete |
| PDF preview resource hardening | PR #63 merged as `3611cd4f391925a3592e0465d1952ae8f330e45f` | Complete |
| CSV strict UTF-8 and draft recovery reconciliation | PR #66 merged as `03dc44452ec223e7726ddad365711bbbf7750ab4` | Complete |
| Combined main build, unit tests, lint and emulator smoke test | Main commit `e35c76667624e91ca19218101681ded59fd14a91`, run [#1149](https://github.com/sudo-love-me/FORMA/actions/runs/52096374232) | Passed |
| Sheets code baseline | Workbook, formula, XLSX codec, draft store and test files are present on `main` | Present; product parity is not certified |
| Presentation sample templates | Template source and unit test files are present on `main` | Present; full presentation workflow still needs verification |
| Main branch ruleset | `Protect main`, ID 30490710, active; 0 required approvals; PR required; stale approval dismissal and thread resolution retained; deletion/force-push protections retained | Verified |

## Pending — implementation or repository work

### P1 — SAF folder browser
- PR #68 contains the newer SAF folder browser implementation and passed its exact-head CI run [#1136](https://github.com/sudo-love-me/FORMA/actions/runs/52094431556).
- Its branch is based on an older main commit and currently reports merge conflicts (`dirty`). It must be reconciled onto current `main`, with the current CSV/PDF/draft-recovery changes preserved.
- PR #65 is the older, stacked SAF implementation and is not a safe merge target.
- Do not merge either SAF PR until the reconciled branch has a clean diff, exact-head CI, and a reviewed URI-permission lifecycle.

### P1 — Merge-gate configuration
- The active ruleset currently has **no required CI status checks**.
- Add the exact GitHub Actions contexts only after verifying they are present on a PR run: `Build, test, and emulator smoke test` and `OSV dependency vulnerability scan`.
- The current main push run passed the Android job, but OSV and dependency review were skipped on push. The PR #60 OSV scan passed only for `app/gradle.lockfile`; it is not a full dependency inventory.
- The GitHub integration used for this audit can read the ruleset but does not expose a ruleset-write operation.

### P1 — Physical-device validation
- Execute the physical-device plan on Samsung Galaxy A33 and Samsung Galaxy A07.
- Test launch, navigation, SAF folder selection/revocation, recent files, editor recovery, CSV import/export, Sheets workbook workflows, PDF rendering/navigation, accessibility, rotation/background/foreground, and low-storage/error handling.
- Record device model, Android version, app commit, steps, results, and defects. Emulator results must not be relabelled as physical-device tests.

### P2 — Documentation reconciliation
- Fresh documentation PR #71 (`docs/solo-maintainer-governance-reconciled`) is open from current `main`. It now includes governance, status, verification, PDF Document Studio planning, requirements baseline and ADR-0009.
- Verify the project status, task register, verification log, ruleset record, and governance documents against the current repository before opening/merging the replacement PR.

### P2 — Stale pull-request cleanup
- PR #65: closed as superseded; PR #68 remains the newer SAF proposal but is stale/conflicting.
- PR #46: closed as duplicate; presentation templates and preview/use workflow are already on `main`.
- PR #28: PDF helper files overlap the merged PDF hardening; Files workspace changes require a separate diff review.
- PR #67: closed without merging; do not reopen as a duplicate Sheets implementation.
- PR #10 and #11: old stacked workspace/editor branches; compare against current screens before any reuse.
- PR #55 and #56: GridCraft evaluation/P.O.C. only; no production adoption decision has been made.
- PR #29: closed; PDF plan, requirements baseline and ADR-0009 are incorporated in PR #71. PRs #22 and #23 remain proposed UX/design documentation and need a current-baseline review.

## Not started / not authorized

- Physical-device acceptance testing: not run.
- Production signing, release automation, official distribution and Play publishing: not started.
- Full Excel Mobile parity for Sheets (advanced formulas, data validation, pivot tables, slicers, charts, import/export compatibility): not certified; track against `docs/FORMA_SHEETS_SPEC.md`.
- Nonprofit incorporation or Philippine legal registration: not started and not authorized. Current status is an unincorporated open-source project with nonprofit-oriented intent only.
- Paid developer accounts, paid hosting, paid APIs, paid CI, or paid legal services: not authorized under the zero-spending constraint.
- iOS version: not started unless separately prioritized.

## Operating rules

1. Re-check current `main`, PR heads, changed files, dependencies, and exact-head CI before every merge.
2. Do not duplicate a feature already present on `main`; close or supersede stale PRs with a written reason.
3. Do not merge dirty/conflicting branches or treat a stale green run as current verification.
4. Do not claim physical-device, full dependency, production or legal completion without evidence.
5. Keep changes on dedicated branches and preserve branch protections.
6. Escalate only actions that require the founder's physical device, account-level settings, identity, signature, legal judgment or explicit spending approval.
