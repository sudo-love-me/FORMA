# FORMA — consolidated work register

**Last reconciled:** 27 December 2026  
**Governance:** one founder, decision-maker and maintainer. No second human reviewer. Public contributors may submit changes but do not receive production signing or distribution authority.

This is the current execution register. Live PR heads and exact workflow runs take precedence over older historical snapshots. A task is complete only when the implementation, required verification and relevant device acceptance are complete. Nothing here authorizes payment, legal registration or production release.

## 1. Completed implementation and CI — verified

| Work item | Current result |
|---|---|
| PR #60 — Android CI security hardening | Merged; exact-head run #1012 passed. |
| PR #63 — PDF preview resource hardening | Merged; exact-head run #1062 passed. |
| PR #62 — asynchronous encrypted editor drafts and presentation recovery | Merged; exact-head run #1135 passed. |
| PR #66 — CSV strict UTF-8, bounded parsing and formula-injection mitigation | Merged; exact-head run #1143 passed. |
| PR #69 — FORMA Sheets foundation and XLSX import/export | Merged; exact-head run #1148 passed, including instrumentation tests. |
| Post-merge main verification | Run #1149 passed after PR #69. |

Superseded PRs: #52 (older Sheets implementation), #48 (older CSV implementation), and #67 (stale Sheets branch) are closed. Do not recreate their completed code.

## 2. Repository security and governance — P0

| Work item | Current status | Remaining action |
|---|---|---|
| Main ruleset: required CI checks | **Owner action required** | Add exact GitHub Actions checks **Build, test, and emulator smoke test** and **OSV dependency vulnerability scan** to active ruleset #30490710. Zero approvals and latest-push approval disabled are already in place. |
| Dependency Review coverage | **Owner action / engineering follow-up** | Enable GitHub dependency graph if available at no cost, then verify Dependency Review runs. Until then, do not treat its skipped job as a pass. |
| Plugin/buildscript dependency coverage | **Not complete** | Add a resolved-dependency/SBOM scan covering Gradle plugins and buildscript dependencies outside `app/gradle.lockfile`. |
| CI workflow | **Merged and verified** | Preserve read-only permissions, immutable action SHA pins, strict dependency verification, no metadata writes to main, and no secrets in untrusted workflows. |
| Solo-maintainer governance | **Adopted** | Keep all product decisions with the founder. AI review is not a human review. High-impact cryptography, authentication, payment, key custody and destructive migrations remain deferred from production until adequate assurance exists. |

## 3. SAF folder browsing — P1, current PR #70

- [ ] Obtain exact-head CI success for PR #70, including Android build, unit tests, lint, emulator launch and OSV scan.
- [ ] Review the final diff and confirm read-only tree permissions, exact tree/document URI matching, bounded child enumeration, and safe grant release after recent/collection references are removed.
- [ ] Close stale SAF branches PR #65 and PR #68 after PR #70 is verified.
- [ ] Physically test folder selection, restart restoration, nested browsing, opening supported files, permission revocation, switching folders, removing recent entries and grant cleanup on both test devices.
- [ ] Do not add create/rename/delete/move operations until a separately reviewed write-permission workflow exists.

## 4. FORMA Sheets — P1, foundation merged; Excel parity pending

- [x] Workbook Home entry and workbook model.
- [x] Bounded formula parser/evaluator and function catalogue.
- [x] XLSX import/export foundation, package limits and export read-back verification.
- [x] Encrypted hardware-backed workbook recovery.
- [x] Unit and Android instrumentation coverage for core workbook/XLSX paths.
- [ ] Implement data validation and validation UI.
- [ ] Implement merged-cell behavior and safe import/export round-trip.
- [ ] Implement pivot tables and pivot-table UI.
- [ ] Implement slicers and filter connections.
- [ ] Implement charts and chart editing.
- [ ] Expand formula coverage, named ranges, conditional formatting and workbook calculation compatibility.
- [ ] Test real workbooks produced by Excel Mobile and Google Sheets, including malformed, large and feature-rich files.
- [ ] Complete accessibility, performance and physical-device acceptance.

Unsupported workbook features must continue to be rejected explicitly rather than silently discarded. The current implementation is not full Excel Mobile parity.

## 5. CSV — implementation merged; device acceptance pending

- [x] Strict UTF-8 decoding and malformed-byte rejection.
- [x] Bounded row, column, cell and byte processing.
- [x] Spreadsheet formula-injection mitigation on export.
- [x] Selection, structural editing, clipboard and undo/redo improvements in prior verified work.
- [ ] Physically verify import/export, Save As cancellation, malformed files, large files and recovery after process termination.

## 6. PDF and Signature Studio — implementation and device acceptance

- [x] PDF preview input-size, page-count and bitmap-memory bounds.
- [ ] Physically test PDF opening, large files, page navigation, rotation, memory pressure and process recreation.
- [ ] Complete Signature Studio acceptance tests: draw, erase, font selection, preview, place, undo/redo, save, reopen and permission recovery.
- [ ] Verify signature placement and exported PDF integrity with real documents and supported devices.
- [ ] Keep private signing material and user documents out of logs and unencrypted storage.

## 7. GridCraft evaluation — no adoption decision

- [x] PR #55 evaluation documentation and PR #56 isolated build proof exist.
- [ ] Review maintenance, licence, performance, binary size, Android compatibility, security and migration cost.
- [ ] Do not add GridCraft as a production dependency until a written decision and compatibility evidence exist.

## 8. Physical-device testing — owner participation required

Target devices: Samsung Galaxy A33 and Samsung Galaxy A07.

- [ ] Install and upgrade from the current debug APK.
- [ ] Test launch, navigation, theme, accessibility and process recreation.
- [ ] Test SAF picker, selected-folder restoration, nested browsing, revoked permission and recent-file reopening.
- [ ] Test Sheets workbook creation, formulas, XLSX import/export, recovery and unsupported-feature rejection.
- [ ] Test CSV import/export, formula-injection-safe export, clipboard, undo/redo and recovery.
- [ ] Test PDF preview and Signature Studio end to end.
- [ ] Record device model, Android version/build, app commit, test steps, actual result and logs with no document contents or PII.

CI and emulator results are not physical-device evidence.

## 9. Legal, distribution and zero-spend constraints — P2/deferred

- [x] Philippine legal-structure comparison and incorporation preparation material drafted as non-filing research.
- [ ] Decide whether/when to pursue a Philippine non-stock nonprofit structure. The sole founder cannot alone satisfy the usual minimum trustee count; no registration or filing is authorized.
- [ ] Monitor official Google Play/Android developer-verification requirements and assess open-source contributor implications before distribution.
- [ ] Design release signing, key custody, provenance, SBOM, privacy disclosures and update strategy.
- [ ] Do not pay for services, registrations, developer accounts or legal filings without explicit approval.
- [ ] No incorporation, tax-exemption claim, production signing setup or production release is currently complete.

## 10. Non-negotiable project controls

1. Never commit API keys, tokens, signing keys, database credentials or private environment values.
2. Use Android Keystore-backed encryption for sensitive local data; never put sensitive values in ordinary preferences or logs.
3. Treat the client, files, providers, PRs, dependencies and CI artifacts as untrusted.
4. Validate all inputs, file sizes, parser boundaries, numeric ranges and state transitions.
5. Preserve user data on failed saves, cancelled exports and unavailable secure storage.
6. Run tests and review the complete diff before merge; record skipped checks explicitly.
7. Do not merge failing or unverified changes or bypass branch protections.
8. Keep work on dedicated branches and reconcile against current main before merging.
