# FORMA — Current Project Status

**Status date:** 27 December 2026  
**Current main commit:** `97d8d93a8fe300239483baaa5c20663851da35d3`  
**Latest post-merge main run:** #1204 — in progress after PR #73  
**Project model:** Public Apache-2.0 Android productivity application  
**Maintainer:** One founder and repository owner; no second human reviewer  
**Legal status:** Unincorporated project; nonprofit-oriented intention only  
**Release status:** No production signing, store distribution or production release  
**Cost status:** Zero-spending constraint

## Merged and exact-head verified

| PR | Work | Exact-head run | Result |
|---|---|---:|---|
| #60 | Android CI security hardening | #1012 | Passed |
| #63 | PDF preview resource hardening | #1062 | Passed |
| #62 | Encrypted asynchronous editor drafts and presentation recovery | #1135 | Passed |
| #66 | Strict UTF-8 CSV parsing, bounded processing and formula-injection mitigation | #1143 | Passed |
| #69 | FORMA Sheets foundation and XLSX import/export | #1148 | Passed, including Android instrumentation tests |
| #70 | Read-only SAF folder browsing | #1154 | Passed, including Android instrumentation tests |
| #72 | Strict recent-document URI validation and display-name sanitization | #1190 | Passed, including unit tests, lint, emulator instrumentation and OSV |

PR #70 merge commit is `04cd27204171b345f3191d5664eeca65855d1905`; post-merge run #1166 attempt 2 passed. PR #72 merge commit is `698ef0b9e808715442c87196963cad96e55ae178`; post-merge run #1196 passed build, unit tests, lint, emulator boot, instrumentation tests and emulator launch. PR #73 merge commit is `97d8d93a8fe300239483baaa5c20663851da35d3`; exact-head run #1202 passed build, unit tests, lint, emulator instrumentation, launch and OSV. Post-merge main run #1204 is in progress.

## Active work and repository reconciliation

- PR #71 — merged documentation reconciliation (squash). Exact-head run #1201 passed build, unit tests, lint, emulator boot, instrumentation tests, launch and OSV. The merged docs include governance, requirements, PDF planning, UX/design system, GridCraft evaluation, verification, physical-device acceptance and risk records.
- PR #55 — closed; its GridCraft evaluation and ADR are consolidated here in PR #71.
- PR #56 — isolated GridCraft Android build P.O.C. remains open/draft; its build artifact is not physical-device validation or production integration. No production adoption decision.
- PR #28 — closed as stale. Its Files workspace/write-operation proposal is deferred; PR #70 supplies the current read-only SAF baseline. Any future write capability needs a separate explicit write-grant design and current-main review.
- PR #11 — closed as stale. Its reusable editor-header component may be reconsidered on a fresh current-main branch, but its older CSV/presentation screen changes were not merged.
- PR #10 — closed; its creation-centre proposal is superseded by the current Discover destination and its supported Create workflows.
- PR #22/#23 — closed; the UX audit and design system are consolidated into PR #71.
- PR #65 and #68 — closed; stale SAF branches superseded by merged PR #70.
- PR #58 — closed and superseded by PR #71.
- PR #67 — closed without merge; Sheets implementation is represented by merged PR #69.
- PR #52 — closed as superseded by PR #69.
- PR #48 — closed as superseded by PR #66.
- PR #46 — closed as duplicate; presentation templates are already represented on main.
- PR #29 — closed after its PDF Document Studio plan, requirements baseline and ADR-0009 were incorporated into PR #71.

## Branch protection and supply-chain status

The active `Protect main` ruleset (ID `30490710`) has zero required approvals, latest-push approval disabled, conversation resolution enabled, pull requests required, and branch lifecycle protections enabled. This matches the single-founder/no-second-reviewer governance model.

**Required CI status checks are still not configured in the ruleset.** The owner must add **Build, test, and emulator smoke test** and **OSV dependency vulnerability scan**. Until then, CI is manually checked on the exact PR head and is not an enforced merge gate.

The optional GitHub Dependency Review job is skipped because the repository dependency-graph prerequisite is not enabled. OSV currently scans `app/gradle.lockfile`; plugin/buildscript dependencies outside that lockfile need separate resolved-dependency/SBOM coverage.

## Product scope and limitations

- FORMA Sheets provides a workbook home/editor baseline, multi-sheet model, bounded formula engine/function catalogue, formatting controls, XLSX import/export, encrypted recovery and export read-back verification.
- Sheets is **not** full Excel Mobile parity. Data validation, merged cells, pivot tables, slicers, charts and several advanced OOXML features remain unimplemented; unsupported content is rejected rather than silently discarded.
- CSV uses strict UTF-8 decoding, bounded processing and spreadsheet formula-injection mitigation.
- PDF preview applies input-size, page-count and bitmap-memory bounds.
- SAF folder browsing is read-only, uses persisted read grants and exact tree/document URI validation, and is merged. Real provider and permission-revocation behavior still requires physical-device testing.

## Physical-device validation

Samsung Galaxy A33 and Samsung Galaxy A07 acceptance tests remain **Not Run**. CI and emulator results are not physical-device evidence. The physical-device test plan is `docs/PHYSICAL_DEVICE_TEST_PLAN.md`.

## Legal and distribution boundaries

FORMA remains an independent, unincorporated open-source project. No SEC registration, BIR tax exemption, charitable/donee status, nonprofit entity, ownership allocation or corporate structure is claimed. Nonprofit-oriented legal preparation is research only. No filing, registration, payment, fundraising, paid service, production signing setup or production release has been initiated or authorized.
