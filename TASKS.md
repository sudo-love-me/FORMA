# FORMA — consolidated work register

**Last reconciled:** 27 December 2026  
**Governance:** one founder, decision-maker and maintainer. Open-source contributors may submit changes but do not receive production signing or distribution authority.

This register replaces older duplicate status snapshots. Live PR heads and workflow runs take precedence over historical evidence. Nothing in this register authorizes a merge, payment, registration or release.

## 1. Repository security and governance — P0

| Work item | Current status | Remaining action |
|---|---|---|
| PR [#60 — Android CI security hardening](https://github.com/sudo-love-me/FORMA/pull/60) | Open, draft, unmerged. Current head `a0f2baff158478039b98375e14c3034cf9efbfaf`. Exact-head run #1012 passed strict Gradle dependency verification, Android build, unit tests, lint, APK packaging, emulator boot/install/launch and OSV lockfile scan. Workflow is read-only, all actions are SHA-pinned and Node 24-compatible, and normal CI no longer generates metadata or pushes directly to `main`. | Keep draft/unmerged until the owner updates the `main` ruleset and authorizes the merge. Track the remaining plugin/buildscript dependency scan coverage gap; do not claim the app lockfile scan covers dependencies outside that lockfile. |
| PR [#58 — governance and release security](https://github.com/sudo-love-me/FORMA/pull/58) | Open, draft, unmerged. The latest revision is documentation-only; no exact-head run is recorded for it. Run #1005 passed on earlier head `8a1da1470d133b837d678c91e0c022a3bd76f0ee`, but it generated lock/checksum metadata before the verification step; it is build evidence only, not proof of committed-metadata strict verification. The current docs-only head has no exact-head run. | Keep repository changes in PR #58; sync the validated PR #60 workflow after PR #60 is merged, then obtain exact-head CI that verifies committed metadata without generating it first. Check release/continuity documents for consistency. |
| PR [#62 — shared encrypted editor draft I/O](https://github.com/sudo-love-me/FORMA/pull/62) | Open, draft, unmerged. Current head `80af0fa3a91a86f06d39a06a8412d4c297d32f64`. Adds async `Dispatchers.IO` wrappers for encrypted CSV/Presentation draft operations and explicit Boolean save/clear results without changing encryption format. No exact-head CI run recorded. | Obtain exact-head CI; after merge, update PR #46 and #48 screens to use async APIs and surface non-PII recovery status. |
| ADR-0002, `TEAM_GOVERNANCE.md` and `docs/MASTER_DESIGN_ENGINEERING_STANDARD_SOLO_MAINTAINER_ADDENDUM.md` | The founder explicitly adopted the solo-founder/sole-maintainer governance model on 27 December 2026. The documents record one founder, one decision-maker and no second human reviewer. | Keep the repository implementation in PR #58 until the founder authorizes merge. Contributors may propose changes but do not vote on project governance. |
| `RELEASE_SECURITY_POLICY.md` and `MAINTAINER_CONTINUITY.md` | Solo-maintainer release authorization, incident response, recovery and succession guidance drafted. | Founder must configure and test actual account recovery and production key custody when applicable. |
| Issue [#59 — release identity and CI hardening](https://github.com/sudo-love-me/FORMA/issues/59) | Open; updated with CI, ruleset and dependency-scan findings. | Keep open until the remaining release and owner-only configuration gates are actually complete. |

### Dependency vulnerability findings

The first OSV run scanned both `app/gradle.lockfile` and `gradle/verification-metadata.xml`. The latter is artifact-integrity metadata, not a dependency lockfile; scanning it duplicated records and included stale build-plugin artifacts. A lockfile-only scan identified five vulnerable packages with seven advisories:

- Guava 33.4.0-jre
- Apache Commons Lang 3.16.0
- Apache HttpClient 4.5.6
- Bouncy Castle bcpkix-jdk18on 1.80.2
- Bouncy Castle bcprov-jdk18on 1.80.2

Inspection found all five entries only in the `androidLintTool` configuration, not app runtime configurations. The Bouncy Castle findings include critical/high advisories. PR #60 now constrains these build-time dependencies to patched releases (Guava 33.8.0-jre, Commons Lang 3.22.0, HttpClient 4.5.14, and Bouncy Castle 1.87). PR #60 has refreshed the lockfile and verification metadata. Exact-head run #1012 on commit `a0f2baff158478039b98375e14c3034cf9efbfaf` passed the lockfile-only OSV scan and strict Gradle verification. The original metadata scan also reported historical/stale plugin artifacts; `verification-metadata.xml` is checksum-integrity metadata, not a dependency lockfile, and should not be treated as the active dependency graph.

The current OSV workflow runs with `contents: read` and scans `app/gradle.lockfile`. Exact-head OSV passed on PR #60 run #1012. The optional GitHub Dependency Review job is skipped because the repository dependency graph prerequisite is not enabled; a skipped job is not a pass. Plugin/buildscript transitive dependencies that are not represented in `app/gradle.lockfile` need a separate resolved-dependency/SBOM scan before claiming complete supply-chain coverage.

## 2. GitHub branch protection — P0, owner action required

Active ruleset `Protect main` (ID `30490710`) currently requires one approving review and latest-push approval, resolves review threads, blocks deletion and non-fast-forward updates, but has no required CI status check. The live `main` workflow still contains the legacy metadata-generation/direct-push job until PR #60 is merged.

Target configuration:

1. Remove the unavailable second-person approval requirement and latest-push approval requirement.
2. Require the exact Android CI check `Build, test, and emulator smoke test`.
3. Require the exact lockfile-only OSV check `OSV dependency vulnerability scan`.
4. Retain pull-request requirement, resolved conversations, deletion protection and non-fast-forward protection.
5. Re-read the ruleset after the owner changes it.

The connected GitHub controls expose ruleset reads but no ruleset-write operation. No settings change has been made or claimed. See `docs/MAIN_BRANCH_PROTECTION.md`.

## 3. FORMA Sheets — P1

PR [#52 — Sheets editor](https://github.com/sudo-love-me/FORMA/pull/52) is open, draft and unmerged at head `57a32bd8651dd1b992a257a6bc400a1eec588bbe`.

**Run #985 (historical):** the Android build, strict dependency verification, tests, lint, APK packaging and emulator launch passed, but the OSV job failed under the old workflow, which scanned verification metadata as a lockfile. Current head `57a32bd8651dd1b992a257a6bc400a1eec588bbe` adds `COUNTIF`, `SUMIF`, `AVERAGEIF`, `COUNTIFS`, `SUMIFS`, `AVERAGEIFS`, `COUNTBLANK`, criteria comparisons and bounded wildcards with tests. No exact-head CI is recorded for these formula changes. PR #60 passes exact-head strict CI and lockfile-only OSV on run #1012; sync that baseline after PR #60 merges, then rerun exact-head CI/OSV.

Additional formula coverage has been added to the bounded AST evaluator: `PRODUCT`, `MOD`, `SQRT`, `POWER`, `INT`, `TRUNC`, `UPPER`, `LOWER` and `TRIM`, with unit tests for numeric boundaries, error cases and text behavior. Do not claim Excel parity.

Remaining work:

- Complete the dependency scan and exact-head CI after syncing the corrected security baseline.
- Review XLSX parser/export behavior against a representative workbook corpus; unsupported OOXML features must continue to fail closed rather than be silently discarded.
- Implement visual freeze-pane pinning; current freeze-row/column metadata round-trips, but rows/columns are not yet pinned while scrolling.
- Implement data validation, conditional formatting, tables, structured references, charts, PivotTables, slicers, named ranges, comments/notes, advanced formatting, row/column operations, freeze panes, workbook protection, print layout and PDF export in separately tested milestones.
- Benchmark large workbooks and verify XLSX round-trip fidelity.
- Complete physical A33/A07 testing.

PR [#57](https://github.com/sudo-love-me/FORMA/pull/57) is closed as superseded by #52. Do not duplicate its toolbar, formula or search controls.

## 4. GridCraft evaluation — P1, no adoption decision

- PR [#55 — evaluation](https://github.com/sudo-love-me/FORMA/pull/55): open/draft; exact-head Android CI run #974 passed.
- PR [#56 — isolated Android POC](https://github.com/sudo-love-me/FORMA/pull/56): open/draft; POC run #10 and Android CI #803 passed on pinned upstream revision `72d5bfc0729d0966e9bd966c2eabaa0312eea3ff`.
- POC artifact: 16,169,972 bytes; SHA-256 `e65a2bc23e86428abeb3b341c2c7cdac1b4ac6f16f71e97072299d5c7d09f489`; expires 3 January 2027. The artifact has not been physically installed or manually inspected.
- No GridCraft Rust engine or Android application source has been integrated into production FORMA code.

Remaining: inspect the artifact; complete transitive SBOM/licence inventory; verify XLSX fidelity, formulas and PivotTables; audit temporary-file handling, FFI boundaries and storage; benchmark performance; test on A33/A07. Do not adopt without passing all gates and explicit founder approval.

## 5. Other open pull requests — triage, do not merge blindly

| PR | Scope and current evidence | Remaining action |
|---|---|---|
| [#48](https://github.com/sudo-love-me/FORMA/pull/48) | CSV import/export hardening; current head `2b01de3d774fabf70dbc55404e907a4966c01fa4` adds strict UTF-8 decoding, malformed-byte rejection and byte/character limit separation with unit tests. Legacy run #901 predates these changes; no exact-head run is recorded. | Obtain exact-head tests/CI; sync the hardened workflow after PR #60; depend on PR #62 for shared draft-store threading and explicit save results; after PR #62 merges, update this screen to use async APIs and surface recovery status. Keep CSV editor distinct from XLSX workbook editor. |
| [#46](https://github.com/sudo-love-me/FORMA/pull/46) | Presentation starter templates; exact-head legacy CI #889 passed. | Depend on PR #62 for shared draft-store threading and explicit save results; after PR #62 merges, use async APIs and surface recovery status. Continue PPTX authoring/export and physical-device validation. |
| [#29](https://github.com/sudo-love-me/FORMA/pull/29) | PDF Document Studio specification; open/draft. | Use as planning baseline; implement after Files/PDF branch reconciliation. |
| [#28](https://github.com/sudo-love-me/FORMA/pull/28) | Files workspace and PDF reader; current head `c7ef08f639646eff56b09b827034e69ee429ca5a`, still diverged/unmergeable. Added PDF size/page preflight bounds, bitmap disposal, encrypted metadata size caps, bounded recent/starred URI metadata and SAF provider metadata validation. No exact-head CI run. | Reconcile with current main after PR #60; run strict CI; review SAF/provider behavior; test PDFs and file operations on A33/A07. |
| [#26](https://github.com/sudo-love-me/FORMA/pull/26) | Settings layout; exact-head CI #367 passed. | Visual, theme, font-scale and accessibility checks on A33/A07. |
| [#23](https://github.com/sudo-love-me/FORMA/pull/23) | Office UX/navigation documentation; open/draft. | Founder decides the design baseline; reconcile with MDES and implementation. |
| [#22](https://github.com/sudo-love-me/FORMA/pull/22) | Static UX/visual audit; open/draft. | Record accepted findings; TalkBack and physical validation remain outstanding. |
| [#17](https://github.com/sudo-love-me/FORMA/pull/17) | SVG icon system; open/draft, stacked on #15, not based on main. Earlier run #910 used legacy CI; corrected branch-specific dependency lock was added after run #959 failed. | Rebase/retarget onto selected Home baseline, preserve strict CI and verify SVG accessibility/licensing. |
| [#15](https://github.com/sudo-love-me/FORMA/pull/15) | Competing Home/navigation proposal; open/draft, seven commits behind and diverged from main. Hardened workflow and branch-specific lockfile were synced; no exact-head strict run recorded. | Reconcile with current main and resolve UI conflicts; choose either #8 or #15, not both. |
| [#11](https://github.com/sudo-love-me/FORMA/pull/11) | Shared editor header; converted to draft, nine commits behind main; overlaps #48, #52 and #46. | Rebase on selected editor baseline; preserve draft/recovery behavior and run strict CI. |
| [#10](https://github.com/sudo-love-me/FORMA/pull/10) | Unified creation centre; stacked on #9/#8, not main. | Rebase on selected Home/Files baseline and verify navigation/back-stack. |
| [#9](https://github.com/sudo-love-me/FORMA/pull/9) | Files workspace redesign; stacked on #8 and overlaps #28. | Port only missing tested behavior after #28 is reconciled. |
| [#8](https://github.com/sudo-love-me/FORMA/pull/8) | WPS-inspired Home proposal; competing alternative to #15. | Select one Home/navigation baseline; do not merge both. |

Closed as superseded: PRs #50, #51, #53 and #54 by #52; PR #57 by #52; PR #16 by #28; PRs #20 and #45 by #60; PR #61 was a temporary diagnostic and was not merged.

## 6. Physical-device testing — requires owner participation

All new Sheets, GridCraft and current navigation changes remain **Not Run** on physical devices. Emulator success is not physical-device evidence.

**Samsung Galaxy A33 and Samsung Galaxy A07:**
- Install the latest candidate APK and record build SHA/version.
- Test launch, navigation, keyboard resize, large files and memory pressure.
- Test Signature Studio, workbook creation/open/save/recovery, XLSX import/export and formula editing.
- Test file/SAF operations, PDF rendering/annotation, scanner/OCR and accessibility.
- Record crashes, ANRs, memory use, screen-size/layout defects and TalkBack behavior.

The controlled cases are in `docs/PHYSICAL_DEVICE_TEST_PLAN.md`.

## 7. Remaining product development — P1

- Documents: expand Word-compatible authoring and editing.
- Slides: progress from starter templates to complete presentation authoring and PPTX export.
- PDF: editing, annotation, rendering reliability and export.
- Files: folder browsing, SAF operations, copy/move/rename/delete and recovery.
- Scanning: OCR, multi-page capture and cleanup.
- Conversion: expand supported formats with strict size/type validation.
- Discover: finish module navigation and feature discovery.
- Search: unified document and content search.
- Accessibility: screen readers, font scaling, contrast, keyboard and touch targets.
- Reliability: crash recovery, storage failure handling, performance and offline-first behavior.

## 8. Legal, official distribution and open-source sustainability — P2/deferred

- Intended legal direction remains nonprofit, but the exact Philippine legal structure, incorporators/trustees and registered address are unresolved. Open source does not itself determine legal form.
- Keep FORMA unincorporated while zero-spend is the requirement. No SEC/BIR filing, incorporation, paid registration, Google developer verification or legal payment has been initiated.
- Before public production distribution, confirm application ID, lawful distributor identity, applicable Google verification requirements, signing key custody, backup/recovery, release provenance and a production release rehearsal. Recheck all requirements at release time.
- Production signing and distribution credentials must remain separate from source contributions and PR CI.
- Maintain contributor onboarding, issue reporting, vulnerability reporting, maintainer continuity, emergency access and succession documentation.

## 9. Non-negotiable project controls

- No PR merges without explicit founder authorization.
- No fabricated second reviewer or human approval.
- No production secrets in contributor or pull-request workflows.
- No disabling strict dependency verification to obtain a green build.
- No legal filing, payment, registration or production release without explicit authorization.
- Mark work complete only when the exact current head has passing evidence; keep physical-device work **Not Run** until performed.
