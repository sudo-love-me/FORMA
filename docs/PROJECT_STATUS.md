# FORMA — Current Project Status

**Status date:** 27 December 2026  
**Main commit:** `e35c76667624e91ca19218101681ded59fd14a91`  
**Latest main verification:** [Android CI run #1149](https://github.com/sudo-love-me/FORMA/actions/runs/52096374232) — successful  
**Project model:** Public Apache-2.0 Android open-source productivity application  
**Maintainer:** One founder and repository owner; no second human reviewer  
**Legal status:** Unincorporated project; nonprofit-oriented intent only; no registered nonprofit or tax-exempt status  
**Release status:** No production release, production signing or official distribution setup  
**Cost status:** Zero-spending constraint

## Verified merged work

- PR #60 — hardened Android CI, strict dependency verification, read-only workflow permissions, immutable action pins and removal of direct dependency-metadata writes to `main`.
- PR #62 — encrypted asynchronous editor-draft storage and presentation recovery.
- PR #63 — PDF preview input/page limits, bounded rendering and bitmap lifecycle handling.
- PR #66 — CSV strict UTF-8 parsing, bounded processing, formula-injection mitigation and editor recovery reconciliation.
- PR #69 — FORMA Sheets workbook home/editor foundation, bounded formula engine, XLSX import/export, encrypted workbook recovery and Android instrumentation tests.
- Main commit `e35c76667624e91ca19218101681ded59fd14a91` passed build, unit tests, lint and emulator smoke testing on run #1149.

## Active repository reconciliation

- PR #70 — current-main read-only SAF folder browser. Exact head `e012085dc82549747dff2503b70965ba674669b0`; run #1154 was in progress at the last check. It adds exact tree-URI validation, read-only persisted grants, bounded browsing and encrypted recent-file references. Do not claim it is verified until run #1154 completes successfully.
- PR #71 — current-main documentation reconciliation, including governance, requirements, PDF Document Studio planning, verification and risk records. Exact head `a780152014c07620bef3c7d360f4836154f861cc`; run #1161 was queued at the last check.
- PR #68 — older SAF implementation based on an earlier main; exact-head run #1136 passed, but the branch is stale/conflicting. Keep unmerged; PR #70 is the clean read-only replacement.
- PR #65 and PR #58 — closed as superseded.
- PR #67 — closed without merge; Sheets implementation is represented by merged PR #69.
- PR #52 — closed as superseded by PR #69.
- PR #48 — closed as superseded by PR #66.
- PR #46 — closed as duplicate; presentation template source/tests and preview/use flow are already on main.
- PR #29 — closed after its PDF Document Studio plan, requirements baseline and ADR-0009 were incorporated into PR #71.
- PR #55/#56 — GridCraft evaluation and isolated build P.O.C. only; no production adoption decision.
- PR #28 — PDF helper overlap with merged PDF hardening; remaining Files workspace changes require a separate current-main diff review.
- PR #10/#11 — old stacked workspace/editor branches; no merge without a current-main diff review.

## Verification limits

- PR #60 exact-head run #1012 passed strict dependency verification, Android build, unit tests, lint, APK packaging, emulator launch and OSV scanning of `app/gradle.lockfile`.
- PR #63 exact-head run #1062 passed.
- PR #62 exact-head run #1135 passed.
- PR #66 exact-head run #1143 passed.
- PR #69 exact-head run #1148 passed, including `connectedDebugAndroidTest`.
- Post-merge main run #1149 passed after PR #69.
- PR #70 run #1154 and PR #71 run #1161 were not yet complete at the last check.
- The active `Protect main` ruleset has zero required approvals and requires pull requests, but has **no required CI status-check contexts**. CI is therefore not yet an enforced merge gate.
- GitHub Dependency Review is skipped because the repository dependency-graph prerequisite is not enabled. The OSV scan covers `app/gradle.lockfile` only; it does not prove complete plugin/buildscript dependency coverage.
- Physical-device testing on Samsung Galaxy A33 and A07 is **Not Run**.

## Product scope and limitations

FORMA Sheets is an implemented Excel-style baseline, not certified Excel Mobile parity. Data validation, merged cells, pivot tables, slicers, charts and several advanced OOXML features remain unimplemented; unsupported content is rejected rather than silently discarded. Real-workbook compatibility testing is pending.

PR #70's SAF browser is read-only. It does not add create, rename, delete, copy or move operations. Actual provider compatibility, persisted-grant restoration and revoked-permission behavior require physical-device testing.

## Physical-device validation

Samsung Galaxy A33 and Samsung Galaxy A07 acceptance cases remain **Not Run**. CI and emulator results are not physical-device evidence. The physical-device test plan is `docs/PHYSICAL_DEVICE_TEST_PLAN.md`.

## Product and legal boundaries

FORMA remains an independent, unincorporated open-source project. No SEC registration, BIR tax exemption, charitable/donee status, nonprofit entity, ownership allocation or corporate structure is claimed. The nonprofit-oriented legal preparation is research only. No filing, registration, payment, fundraising, paid service, production signing setup or production release has been initiated or authorized.
