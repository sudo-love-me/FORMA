# FORMA current task register

**Last reconciled:** 27 December 2026  
**Maintainer:** Sole founder and repository owner (sudo-love-me).  
This is the operational register. GitHub PR status and workflow runs must be checked live before acting.

## Active pull requests

| PR | Scope | Current evidence | Remaining gate |
|---|---|---|---|
| [#52](https://github.com/sudo-love-me/FORMA/pull/52) | FORMA Sheets Excel-style workbook editor, XLSX import/export, formula engine and encrypted recovery | Run #849 failed Kotlin compilation because `XlsxCodec.kt` referenced `MAX_SHEETS` without `WorkbookLimits.`; corrected in commit `bd97f97af11d1a5ae02e3d2c9f4035e67fd5cd07` | Fresh exact-head CI, full security/diff review, physical A33/A07 testing |
| [#55](https://github.com/sudo-love-me/FORMA/pull/55) | GridCraft evaluation and proposed ADR | Earlier documentation CI run #802 passed; latest doc update run #869 is in progress, but this branch inherits legacy CI from main and is not evidence of strict dependency verification | Complete fidelity/security/licence/performance/device evaluation; founder go/no-go |
| [#56](https://github.com/sudo-love-me/FORMA/pull/56) | Isolated GridCraft upstream Android build POC | POC run #10 and Android CI run #803 passed with immutable action pins | Inspect artifact and complete evaluation; no production adoption yet |
| [#58](https://github.com/sudo-love-me/FORMA/pull/58) | Solo-founder governance, legal preparation, release security and test-plan documentation | Run #853 is in progress on the current PR head; run #840 was cancelled | Review final docs, confirm exact-head CI result, and founder policy adoption |
| [#60](https://github.com/sudo-love-me/FORMA/pull/60) | Android CI least privilege and strict dependency verification | Android CI run #788 passed on the hardened branch head | Review and explicit merge authorization; main remains unchanged until merged |

| [#48](https://github.com/sudo-love-me/FORMA/pull/48) | Add FORMA Sheets to Discover | Open, non-draft; inspect overlap with #52 and current Discover navigation | Consolidate without duplicating the Sheets entry point |
| [#46](https://github.com/sudo-love-me/FORMA/pull/46) | Presentation starter templates | Open, non-draft; inspect current Slides implementation and test coverage | Feature review, CI, and integration decision |
| [#29](https://github.com/sudo-love-me/FORMA/pull/29) | PDF Document Studio foundation | Open, draft; inspect whether superseded by #28 or later PDF work | Triage scope and dependencies |
| [#28](https://github.com/sudo-love-me/FORMA/pull/28) | Files workspace and immersive PDF reader | Open, non-draft; inspect current code and CI | Regression/security review and integration decision |
| [#26](https://github.com/sudo-love-me/FORMA/pull/26) | Settings screen layout | Open, non-draft; inspect against current settings implementation | UX/accessibility review and integration decision |
| [#23](https://github.com/sudo-love-me/FORMA/pull/23) | Office UX and navigation design documentation | Open, draft; reconcile with MDES and current navigation | Consolidate docs and remove contradictory guidance |
| [#22](https://github.com/sudo-love-me/FORMA/pull/22) | User-facing UX and visual design audit | Open, draft; reconcile with MDES and current implementation | Consolidate docs and record accepted findings |
| [#17](https://github.com/sudo-love-me/FORMA/pull/17) | SVG icon system | Open, draft; inspect current icon implementation | Review security, accessibility and design consistency |
| [#16](https://github.com/sudo-love-me/FORMA/pull/16) | PDF preview memory bounds | Open, draft; verify current PDF renderer and memory limits | Security/performance review and tests |
| [#15](https://github.com/sudo-love-me/FORMA/pull/15) | Home screen and navigation | Open, draft; inspect against merged navigation/branding work | Triage for supersession and conflicts |
| [#11](https://github.com/sudo-love-me/FORMA/pull/11) | Shared editor header | Open, non-draft; inspect integration with current editor shell | Triage and compatibility review |
| [#10](https://github.com/sudo-love-me/FORMA/pull/10) | Unified creation centre | Open, non-draft; inspect current creation flows | Triage and compatibility review |
| [#9](https://github.com/sudo-love-me/FORMA/pull/9) | Files workspace redesign | Open, non-draft; compare with #28 and current Files implementation | Triage duplicate work and choose one baseline |
| [#8](https://github.com/sudo-love-me/FORMA/pull/8) | WPS-inspired workspace home | Open, non-draft; compare with #15 and merged home work | Triage duplicate work and choose one baseline |

## Closed as superseded

- PRs #50, #51, #53 and #54: earlier workbook/editor/style implementations superseded by consolidated PR #52.
- PR #57: toolbar/formula/search refinements integrated into PR #52.
- PRs #20 and #45: earlier CI permission and dependency metadata automation superseded by PR #60.
- PR #61: temporary read-only dependency diagnostic; closed, never merged.

## P0 — repository integrity and release safety

- [ ] Review and authorize PR #60; do not claim main is hardened until it is merged.
- [ ] Owner-only: apply the exact settings in `docs/MAIN_BRANCH_PROTECTION.md` to active ruleset Protect main (ID 30490710): set approvals to 0, disable latest-push approval, add GitHub Actions check `Build, test, and emulator smoke test`, retain PR/thread/deletion/non-fast-forward/update protections, then re-read and verify.
- [ ] Confirm fork PRs cannot access production secrets; PR #60's hardened workflow is read-only, but main still uses the legacy workflow until PR #60 is merged.
- [ ] Treat CI on documentation branches that inherit main's legacy workflow as non-authoritative for strict dependency verification; only the hardened PR #60 / updated PR #52 workflow uses strict committed metadata without generation.
- [ ] Review PR #58's solo-maintainer policy and MDES addendum; policy adoption remains the founder's decision.
- [ ] Keep production signing and distribution credentials outside contributor/PR workflows.
- [ ] No merge, production signing, registration, payment or release is authorized by this task register.

## P1 — FORMA Sheets

- [ ] Fix and verify current-head compilation defect: `XlsxCodec.kt` now qualifies `WorkbookLimits.MAX_SHEETS` in commit `bd97f97af11d1a5ae02e3d2c9f4035e67fd5cd07`; exact-head CI must confirm the fix. Run #849 failed before this correction.

- [ ] Obtain a passing Android CI result on the exact current PR #52 head.
- [ ] Review XLSX parser limits, formula recursion bounds, export read-back verification, encrypted recovery restore/discard and no-overwrite behavior.
- [ ] Verify supported formulas and XLSX round-trip behavior with a representative workbook corpus.
- [ ] Implement data validation, conditional formatting, tables, charts, PivotTables, slicers, named ranges and advanced Excel compatibility in separately scoped milestones.
- [ ] Clearly label unsupported Excel features; do not claim full Excel parity.
- [ ] Run physical tests on Samsung Galaxy A33 and A07.

## P1 — remaining product modules

- [ ] Triage existing open PRs for Home, Files, PDF, Slides, Settings, branding and design-system work; consolidate duplicates before merging.
- [ ] Complete document editing, PDF editing/annotation, file management, scanning/OCR and conversion according to explicit requirements.
- [ ] Complete accessibility, large-font, keyboard, screen-reader and low-memory validation.
- [ ] Maintain offline-first behavior and explicit consent for any remote processing.

## P1 — GridCraft

- [ ] Inspect the POC artifact and exact upstream revision.
- [ ] Complete licence, security, FFI, storage, XLSX fidelity, formula accuracy, PivotTable and performance evaluation.
- [ ] Test on A33 and A07.
- [ ] Do not adopt GridCraft into production until all gates pass and the founder explicitly approves.

## P2 — governance, documentation and sustainability

- [ ] Maintain architecture, requirements, risk register, traceability, test strategy and verification log.
- [ ] Keep contributor onboarding and security-reporting instructions current.
- [x] Draft `docs/MAINTAINER_CONTINUITY.md` covering account recovery, incident response and succession boundaries; actual account recovery controls still require the founder to configure and test them.
- [ ] Continue open-source contribution without granting contributors production signing or distribution authority.

## P2 — official distribution and legal status

- [ ] Confirm permanent package ID and official distributor identity when a release is planned.
- [ ] Keep FORMA unincorporated while no-spend remains the requirement.
- [ ] Revisit non-stock incorporation only if at least five genuine trustees are willing to serve and compliance funding exists; the sole founder cannot meet the SEC-published minimum alone.
- [ ] Verify then-current Google developer verification requirements before distribution.
- [ ] Establish hardware-backed production signing key custody, backup, recovery and release provenance.
- [ ] No SEC/BIR registration, legal filing, developer verification, payment or production release has been initiated.

## Physical-device testing

The controlled test cases are in docs/PHYSICAL_DEVICE_TEST_PLAN.md. All A33/A07 tests remain **Not Run** until executed on actual hardware. Emulator and CI results are not physical-device evidence.
