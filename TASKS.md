# FORMA current task register

**Last reconciled:** 27 December 2026  
**Maintainer:** Sole founder and repository owner (sudo-love-me).  
This is the operational register. GitHub PR status and workflow runs must be checked live before acting.

## Active pull requests

| PR | Scope | Current evidence | Remaining gate |
|---|---|---|---|
| [#52](https://github.com/sudo-love-me/FORMA/pull/52) | FORMA Sheets Excel-style workbook editor, XLSX import/export, formula engine and encrypted recovery | Strict dependency lock and checksum metadata repaired; latest Android CI run pending on current head | Exact-head CI pass, diff review, physical A33/A07 testing |
| [#55](https://github.com/sudo-love-me/FORMA/pull/55) | GridCraft evaluation and proposed ADR | Documentation CI run #802 passed | Complete fidelity/security/licence/performance/device evaluation; founder go/no-go |
| [#56](https://github.com/sudo-love-me/FORMA/pull/56) | Isolated GridCraft upstream Android build POC | POC run #10 and Android CI run #803 passed with immutable action pins | Inspect artifact and complete evaluation; no production adoption yet |
| [#58](https://github.com/sudo-love-me/FORMA/pull/58) | Solo-founder governance, legal preparation, release security and test-plan documentation | Earlier documentation CI run #825 passed; current head run pending | Review final docs and approve policy adoption |
| [#60](https://github.com/sudo-love-me/FORMA/pull/60) | Android CI least privilege and strict dependency verification | Android CI run #788 passed on the hardened branch head | Review and explicit merge authorization; main remains unchanged until merged |

## Closed as superseded

- PRs #50, #51, #53 and #54: earlier workbook/editor/style implementations superseded by consolidated PR #52.
- PR #57: toolbar/formula/search refinements integrated into PR #52.
- PRs #20 and #45: earlier CI permission and dependency metadata automation superseded by PR #60.
- PR #61: temporary read-only dependency diagnostic; closed, never merged.

## P0 — repository integrity and release safety

- [ ] Review and authorize PR #60; do not claim main is hardened until it is merged.
- [ ] In the active Protect main ruleset, remove the unavailable second-person approval requirement and add required status check Build, test, and emulator smoke test. Preserve pull-request requirements, resolved conversations, deletion protection and force-push protection.
- [ ] Confirm fork PRs cannot access production secrets; current CI workflows use read-only permissions and no production secrets.
- [ ] Review PR #58's solo-maintainer policy and MDES addendum; policy adoption remains the founder's decision.
- [ ] Keep production signing and distribution credentials outside contributor/PR workflows.
- [ ] No merge, production signing, registration, payment or release is authorized by this task register.

## P1 — FORMA Sheets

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
- [ ] Document emergency account recovery and maintainer succession.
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
