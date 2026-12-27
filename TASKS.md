# FORMA current task register

**Last reconciled:** 27 December 2026  
**Maintainer:** Sole founder and repository owner (sudo-love-me).  
This is the operational register. GitHub PR status and workflow runs must be checked live before acting.

## Live reconciliation — 27 December 2026

This snapshot was checked against the live GitHub PR heads, workflow runs and active `Protect main` ruleset. It supersedes older run/head references below where they conflict. All PRs remain unmerged.

| PR | Current head / latest evidence | Current disposition |
|---|---|---|
| [#52](https://github.com/sudo-love-me/FORMA/pull/52) | Head `be20a30751f8ef208925c653b05bf67ab32998a4`; run #985 main Android job passed strict dependency verification, build, unit tests, lint, APK packaging and emulator launch. OSV scan failed with 17 vulnerability records across 13 affected package instances (2 Critical, 8 High). | Keep open. Findings include build-time lint-tool dependencies; no blanket claim of app-runtime exploitability. PR #60 is attempting remediation. Re-run exact-head CI and OSV after verified dependency updates. |
| [#55](https://github.com/sudo-love-me/FORMA/pull/55) | Exact-head Android CI run #974 passed. | Evaluation documentation only; no GridCraft adoption approval. |
| [#56](https://github.com/sudo-love-me/FORMA/pull/56) | Isolated POC run #10 and Android CI run #803 passed. | Build proof only; inspect artifact and complete security, licence, fidelity, performance and device gates. |
| [#58](https://github.com/sudo-love-me/FORMA/pull/58) | Head `cdb1537ed6868f808cb1be92c4db591568a0a0b2`; run #994 ended `startup_failure` before any job ran. | Documentation work remains open. Founder has adopted the solo-maintainer governance decision; repository changes remain unmerged. Retry exact-head CI. |
| [#60](https://github.com/sudo-love-me/FORMA/pull/60) | Current head `31c946c100021cd9967306f8b60f84d8f000a073`. Run #996 was pending on older head `ca39b8a2de612876905f194186bc8a688d78617e`; dependency-metadata preview run #8 is running on earlier head `f439cec5be5303353a1f387e820ce7462d36e0bf`. | Dependency remediation and CI hardening remain unverified on the current head. Lockfile still showed vulnerable `androidLintTool` versions when inspected; do not mark remediation complete until refreshed lock/checksum metadata and exact-head CI/OSV pass. |
| [#57](https://github.com/sudo-love-me/FORMA/pull/57) | Closed as superseded by #52. | Do not reopen or duplicate. |

### Repository ruleset — live observation

Active ruleset `Protect main` (ID `30490710`) targets `refs/heads/main`. It currently requires one approving review and latest-push approval, requires review-thread resolution, blocks deletion and non-fast-forward updates, and has no required CI status check. The solo-maintainer target remains: remove the unavailable second-person approval requirements and require the exact GitHub Actions check `Build, test, and emulator smoke test`, retaining the other protections. The connected GitHub controls provide ruleset reads but no ruleset-write operation; owner action remains outstanding.

### Other unchanged hard gates

- Samsung Galaxy A33 and A07 physical-device test cases remain **Not Run**. Emulator success is not physical-device evidence.
- GridCraft remains evaluation-only; no production adoption.
- No PR has been merged. No legal filing, incorporation, payment, developer verification, production signing setup or production release has been initiated.
- The OSV scan is fail-closed. Do not disable it or describe a skipped scan as a pass.

## Active pull requests

| PR | Scope | Current evidence | Remaining gate |
|---|---|---|---|
| [#52](https://github.com/sudo-love-me/FORMA/pull/52) | FORMA Sheets Excel-style workbook editor, XLSX import/export, formula engine and encrypted recovery | Head `be20a30751f8ef208925c653b05bf67ab32998a4`; run #985 main build/test/lint/emulator job passed. OSV scan failed with 17 vulnerability records (2 Critical, 8 High); findings are being reconciled with build-tool dependency remediation in PR #60. | Resolve/assess findings, update lock/checksum metadata through reviewed procedure, pass exact-head strict CI + OSV, complete workbook corpus review and physical A33/A07 testing |
| [#55](https://github.com/sudo-love-me/FORMA/pull/55) | GridCraft evaluation and proposed ADR | Documentation CI #900 passed on legacy workflow. POC run #10 and Android CI #803 passed on pinned upstream revision `72d5bfc0729d0966e9bd966c2eabaa0312eea3ff`; APK artifact 16,169,972 bytes, SHA-256 `e65a2bc23e86428abeb3b341c2c7cdac1b4ac6f16f71e97072299d5c7d09f489`, expires 3 Jan 2027. Artifact is not physically inspected. MIT OR Apache-2.0 project licence; Lucide ISC and fonts OFL; proprietary ArtCraft brand assets excluded. Full transitive SBOM/licence inventory and binary/device inspection remain outstanding. | Complete fidelity/security/FFI/storage/performance/device evaluation; founder go/no-go |
| [#56](https://github.com/sudo-love-me/FORMA/pull/56) | Isolated GridCraft upstream Android build POC | POC run #10 and Android CI run #803 passed with immutable action pins; artifact digest and expiry recorded in GRIDCRAFT_EVALUATION.md. No production integration or device test claimed. | Inspect artifact and complete evaluation; no production adoption yet |
| [#58](https://github.com/sudo-love-me/FORMA/pull/58) | Solo-founder governance, legal preparation, release security and test-plan documentation | Current head `cdb1537ed6868f808cb1be92c4db591568a0a0b2`; run #994 ended `startup_failure` before any job ran. | Review documentation consistency; founder governance decision is adopted; retry exact-head CI; owner-only ruleset changes remain unapplied |
| [#60](https://github.com/sudo-love-me/FORMA/pull/60) | Android CI least privilege, strict dependency verification and transitive build-tool dependency remediation | Current head `31c946c100021cd9967306f8b60f84d8f000a073`; prior run #996 was pending on an older SHA; dependency-metadata preview run #8 is on an earlier SHA. Current lockfile still requires verified refresh. | Consolidate duplicate overrides, inspect dependency insight, update lock/checksum metadata, pass exact-head Android CI and OSV; owner ruleset action and explicit merge authorization remain outstanding |

| [#48](https://github.com/sudo-love-me/FORMA/pull/48) | Harden legacy CSV table import/export and spreadsheet-safe export | Added 1 MiB input/output and 32,767-character cell limits plus regression tests; exact-head run #901 passed on the legacy workflow (not strict-verification evidence) | Verify new exact-head CI and CSV workflow behavior; keep distinct from the XLSX workbook editor in #52 |
| [#46](https://github.com/sudo-love-me/FORMA/pull/46) | Presentation starter templates | Android CI run #889 passed on exact head; presentation recovery now caps slides and text fields with regression tests | Feature review, physical-device testing, PPTX authoring/export milestone |
| [#29](https://github.com/sudo-love-me/FORMA/pull/29) | PDF Document Studio foundation | Open, draft; specification-only. PR #27 Settings is closed unmerged; PR #28 is six commits behind `main` and not mergeable | Keep as planning baseline; implement only after Files/PDF branch is reconciled and exact-head CI passes |
| [#28](https://github.com/sudo-love-me/FORMA/pull/28) | Files workspace and immersive PDF reader | Added bounded PDF rendering/navigation, 1,000-entry SAF listing cap, folder-cycle prevention and encrypted metadata commit checks. Branch is 6 commits behind `main`, mergeable=false; exact-head CI not observed. PR #27 Settings companion is closed unmerged and is not a dependency. | Owner/maintainer must update branch against current `main`, resolve MainActivity/workflow conflicts, remove temporary diagnostic job after reviewed metadata, run exact-head strict CI, complete SAF/storage/PDF review and device tests |
| [#26](https://github.com/sudo-love-me/FORMA/pull/26) | Settings screen layout | Open; exact-head Android CI #367 passed; physical visual/accessibility checks pending | Verify theme/font-size and accessibility behavior on A33/A07 |
| [#23](https://github.com/sudo-love-me/FORMA/pull/23) | Office UX and navigation design documentation | Open, draft; corrected design authority to sole founder; candidate palette remains proposed | Founder reviews/decides the baseline; reconcile with MDES and current navigation |
| [#22](https://github.com/sudo-love-me/FORMA/pull/22) | User-facing UX and visual design audit | Open, draft; static audit complete; no physical/TalkBack validation claimed; founder review pending | Consolidate docs and record accepted findings; physical-device acceptance remains required |
| [#17](https://github.com/sudo-love-me/FORMA/pull/17) | SVG icon system | Open, draft; exact-head CI #910 passed after strict SVG asset allowlist and regression tests (legacy workflow, not PR #60 hardening). Stacked on #15 (base is its feature branch, not `main`); includes generic-picker actions and competing Home UI. | Review accessibility/tinting/licences and reconcile Home UI before promotion |
| [#16](https://github.com/sudo-love-me/FORMA/pull/16) | PDF preview memory bounds | Closed as superseded after verifying its renderer/navigation source and tests are byte-identical in PR #28 | Continue with PR #28 after it is rebased and exact-head CI passes |
| [#15](https://github.com/sudo-love-me/FORMA/pull/15) | Home screen and navigation | Open, draft; competing alternative to #8; branch 7 commits behind `main`. Replaced unsafe legacy CI with PR #60 hardened workflow and restored branch-specific lockfile (218 locked components have verification metadata records); no exact-head strict run observed yet. | Reconcile branch with current `main`, resolve UI conflicts, exact-head strict CI, physical A33/A07 tests; do not merge both #8 and #15 |
| [#11](https://github.com/sudo-love-me/FORMA/pull/11) | Shared editor header | Converted to draft; branch is 9 commits behind `main` and overlaps CSV #48, Sheets #52 and Slides #46; old run #248 passed on legacy workflow | Rebase onto selected editor baseline, resolve overlaps, preserve draft/recovery behavior and run strict exact-head CI |
| [#10](https://github.com/sudo-love-me/FORMA/pull/10) | Unified creation centre | Converted to draft; stacked on #9, which is stacked on #8 and does not target `main` | Rebase onto selected current Home/Files baseline; verify back-stack/navigation and CI |
| [#9](https://github.com/sudo-love-me/FORMA/pull/9) | Files workspace redesign | Converted to draft; stacked on #8 and overlaps broader SAF Files work in #28 | Port only missing tested behavior after #28 is updated to current `main` |
| [#8](https://github.com/sudo-love-me/FORMA/pull/8) | WPS-inspired workspace home | Converted to draft; competing alternative to #15 | Choose one home/navigation design; do not merge both |

## Closed as superseded

- PRs #50, #51, #53 and #54: earlier workbook/editor/style implementations superseded by consolidated PR #52.
- PR #57: toolbar/formula/search refinements integrated into PR #52.
- PR #16: bounded PDF renderer/navigation helpers and tests verified identical in PR #28; closed to avoid duplicate integration.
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

- [x] Fix the `WorkbookLimits.MAX_SHEETS` compile defect in commit `bd97f97af11d1a5ae02e3d2c9f4035e67fd5cd07`; exact-head run #876 compiled the app and reached unit tests.
- [x] Diagnose run #892: two OOXML rejection tests failed because they expected `cannot preserve` while the parser correctly reported `unsupported feature that cannot be preserved`; rejection behavior itself remained fail-closed.
- [x] Correct the two stale expected-message assertions in commit `360e5dd8f6f6d05a96ef78a08dea66c71ab809d4` without weakening parser validation.
- [ ] Obtain a passing Android CI result on the exact current PR #52 head (run #914 covers the freeze-pane test correction; new exact-head run #926 is pending after the formula concatenation output-bound fix).
- [x] Add an explicit 32,767-character output bound to the formula `&` operator, matching existing `CONCAT`/`CONCATENATE` limits; regression test added in commit `08bd3038403717449bfd48a9e95ccf9b0a6a9a41`.
- [x] Harden XLSX export verification against zero-progress SAF `InputStream` reads; fallback single-byte read prevents busy loops and a regression test covers it (commit `f950c483e374fc67d79dfa4fffb36ae6eab3aab6`).
- [x] Bound encrypted recovery identifiers to ASCII and 128 characters; reject oversized encrypted ID metadata before decrypting and add validation tests (commit `f235d65f89aceff814efe5187d77041d6f8fc135`).
- [x] Preflight XLSX worksheet XML size before string construction, enforce per-part/aggregate expanded limits and cap compressed ZIP output with a bounded stream; regression test covers oversized worksheet rejection (commit `0a2caba2f78868d2c960dcee041e3479b1ca34d9`).
- [x] Validate XML 1.0 character ranges and surrogate pairing for cell text, formulas, worksheet names and style strings before OOXML export; add regression coverage (commit `62b99858b2b6b8ed0b94c9af9c00524425bd2b4c`).
- [x] Preserve active worksheet selection through `workbookView.activeTab`, validate the referenced visible sheet and default to the first visible sheet only when no workbook view is present; add round-trip test (commit `7c6197fe386aae6d9ebcc3cd8d9f6b5cc27b9e22`).
- [ ] Complete XLSX parser review, including default OOXML metadata compatibility, formula recursion/output bounds, export read-back verification, encrypted recovery restore/discard and no-overwrite behavior. Current parser rejects known unsupported workbook/worksheet features and unknown package parts rather than silently discarding them.
- [ ] Verify supported formulas and XLSX round-trip behavior with a representative workbook corpus.
- [ ] Implement visual freeze-pane viewport behavior; current freeze-row/column controls preserve XLSX metadata but do not pin rows/columns while scrolling.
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
- [ ] Revisit non-stock incorporation only if at least five genuine trustees/members, a lawful member/trustee governance model and compliance funding exist. SEC MC No. 16 (2019) and current eSPARC state 2–15 incorporators for ordinary domestic corporations, but the general SEC FAQ table conflicts by stating five; confirm directly with SEC before filing. This legal board would exercise corporate powers; it is not the same as software code review.
- [x] Rechecked Google Android developer verification guidance on 27 December 2026: regional enforcement began 30 September 2026; global expansion is in 2027 on certified devices. Full Android Developer Console account fee is US$25; limited distribution is free for up to 50 devices without ID but is not a public mass-distribution path. Philippine personal verification requires government ID and matching proof of address; organization verification requires registration documents, authorized-representative ID and a free D-U-N-S number. Recheck before release.
- [ ] Establish hardware-backed production signing key custody, backup, recovery and release provenance.
- [ ] No SEC/BIR registration, legal filing, developer verification, payment or production release has been initiated.

## Physical-device testing

The controlled test cases are in docs/PHYSICAL_DEVICE_TEST_PLAN.md. All A33/A07 tests remain **Not Run** until executed on actual hardware. Emulator and CI results are not physical-device evidence.


## Latest repository reconciliation — 27 December 2026

- PR #58 remains open/draft. Synced PR #60's hardened Android workflow, Gradle lockfile and verification metadata onto the governance branch. Exact-head strict CI run #970 is pending on `2e258bb97a00e405ee4cb30a0b1c353362dc1d21`; no pass is claimed yet.
- PR #60 remains open/draft/unmerged at `8b0ca35e0a5674b3b8c96d366af6a3db3fdc4336`; exact-head run #788 succeeded. Its hardened workflow is read-only, has immutable SHA-pinned actions, disables persisted checkout credentials, and has no metadata generation or direct push.
- PR #52 remains open/draft at `7c6197fe386aae6d9ebcc3cd8d9f6b5cc27b9e22`; strict exact-head run #949 succeeded. Freeze-pane metadata round-trips, but visual pinning while scrolling is unfinished.
- PR #57 is closed/superseded; do not duplicate its controls.
- PR #15 is 7 commits behind and diverged from `main`; its branch-specific lockfile was restored after CI sync. No exact-head strict run is recorded.
- PR #17 is stacked on PR #15 and is also 7 commits behind `main`. Run #959 failed on the inherited unrelated lock entries; branch-specific lock state and AndroidSVG 1.4 dependency pin were repaired, but strict CI on the corrected head is unverified.
- PR #55 documentation CI #900 passed; PR #56 POC run #10 and Android CI #803 passed. Neither constitutes production-adoption approval.
- `main` ruleset ID 30490710 remains active with one required approval and latest-push approval, but no required CI check. No settings were changed because the connected GitHub controls do not expose ruleset writes.
- No PR merged; no legal filing, payment, production signing, developer verification or release initiated.


- GridCraft evaluation reconciled with POC artifact metadata and current PR #52 state. POC APK digest recorded, but binary inspection and physical-device tests remain outstanding. No production integration decision has been made.
