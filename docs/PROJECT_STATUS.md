# FORMA — Current Project Status

**Status date:** 27 December 2026  
**Main commit:** `e35c76667624e91ca19218101681ded59fd14a91`  
**Latest main verification:** [Android CI run #1149](https://github.com/sudo-love-me/FORMA/actions/runs/52096374232) — successful  
**Project model:** Public Apache-2.0 Android open-source productivity application  
**Maintainer:** One founder and repository owner  
**Legal status:** Unincorporated project; nonprofit-oriented intent only; no registered nonprofit or tax-exempt status  
**Release status:** No production release, production signing or official distribution setup  
**Cost status:** Zero-spending constraint

## Verified merged work

- PR #60 — hardened Android CI and removed direct dependency-metadata writes to `main`.
- PR #62 — encrypted asynchronous editor draft storage.
- PR #63 — PDF preview input/page limits, bounded rendering and bitmap lifecycle handling.
- PR #66 — CSV strict UTF-8 handling and editor draft recovery reconciliation.
- The current `main` Android build, unit tests, lint and emulator smoke test passed on run #1149.
- Sheets source, formula engine, XLSX codec, workbook draft store and related tests are present on `main`.
- Presentation template source and tests are present on `main`.

## Verification limits

- Run #1149's Android build/test/lint/emulator job passed.
- OSV dependency scanning and GitHub Dependency Review were skipped on the main push. The PR #60 OSV scan passed for `app/gradle.lockfile` only; this does not prove all plugin/buildscript/transitive dependencies are free of vulnerabilities.
- The active `Protect main` ruleset is verified with zero required approvals and pull-request-only changes, but it currently has no required CI status-check contexts. CI is therefore not yet a mandatory ruleset merge gate.
- Physical-device testing on Samsung Galaxy A33 and A07 is **Not Run**.
- Sheets is an implemented baseline, not certified Excel Mobile parity. Advanced feature coverage and real workbook compatibility still require testing.

## Active repository reconciliation

- PR #68: newer SAF folder browser; exact-head CI passed, but branch is behind/diverged from current `main` and reports merge conflicts. Keep unmerged until reconciled and reverified.
- PR #65: closed as superseded by the newer SAF proposal; no merge.
- PR #58: closed as stale/conflicting. Replacement PR #71 is open from current `main` and includes updated governance, status, PDF planning and verification records.
- PR #67: closed without merge; Sheets implementation files are already present on `main`.
- PR #46: closed as duplicate; template source, tests and preview/use flow are present on `main`.
- PR #28: PDF helper files overlap merged PDF hardening; remaining Files workspace changes need review.
- PR #10/#11: old stacked UI branches; no merge without a current-main diff review.
- PR #55/#56: GridCraft evaluation and isolated build P.O.C.; no production adoption decision.

- PR #29: closed after its PDF Document Studio plan, requirements baseline and ADR-0009 were incorporated into PR #71.\n\n## Product and legal boundaries

FORMA remains an independent, unincorporated open-source project. No SEC registration, BIR tax exemption, charitable/donee status, nonprofit entity, ownership allocation or corporate structure is claimed. The nonprofit-oriented legal preparation is research only. No filing, registration, payment, fundraising or paid service has been initiated or authorized.

Current development previews are not production releases. Production signing credentials and official distribution identity remain unconfigured.
