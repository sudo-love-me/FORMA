# FORMA Source 5 of 5 — Quality, Verification, Traceability and Project Status

**Document ID:** FORMA-SOURCE-05  
**Version:** 1.0 — Consolidated assurance baseline  
**Prepared:** 29 December 2026  
**Status:** Working evidence baseline; status entries must be refreshed against current `main` and exact workflow runs

## 1. Verification and validation

- **Verification:** Did implementation satisfy its specified requirements? Evidence includes inspection, analysis, builds and tests.
- **Validation:** Does the product solve the intended user task? Evidence includes founder acceptance, task-based usability tests and field/device trials.

A successful build is not equivalent to passing unit, integration, emulator, physical-device or user-acceptance testing. A CI pass proves only the checks actually run against that exact commit.

## 2. Test levels

| Level | Purpose | Minimum evidence |
|---|---|---|
| Static checks | Find source/configuration defects without running app | Lint/static-analysis result |
| Unit | Validate isolated parsing, calculations, input validation and state transitions | Named cases and result |
| Integration | Validate connected storage/document/engine boundaries | Reproducible scenario and result |
| UI/system | Validate end-to-end user workflows | Steps, expected/actual, screenshots where useful |
| Emulator | Validate install, launch, lifecycle and representative Android behavior | Emulator/API, commit and workflow |
| Physical device | Validate OEM, hardware, provider, keyboard and performance behavior | Exact device/OS, test cases and evidence |
| User acceptance | Validate intended user task and expectations | Founder/tester, scenario and outcome |
| Security/supply chain | Validate dependencies, parsers, secrets, permissions and workflows | Exact scans, scope and coverage limitations |

Use synthetic or permission-cleared fixtures, not real private user documents.

## 3. Required workflow coverage

1. Install, launch, navigate and recover from activity recreation.
2. Select local files through SAF; test read-only and writable providers.
3. Reopen recent files after process restart and permission revocation.
4. Handle missing, moved, unsupported, malformed and oversized files without destructive side effects.
5. Save/export, cancel, simulate provider write failure, retry and confirm source preservation.
6. Test PDF rendering/navigation with ordinary, large, tall, malformed and encrypted samples where supported.
7. Test draft autosave, background flush, force-stop/restart, explicit discard and successful save.
8. Test clipboard, keyboard, accessibility, font scaling, contrast, touch targets, compact layouts and themes.
9. Verify offline operation and absence of document-content network transfer without explicit action/disclosure.
10. Test workbook import/export, formulas, resource bounds, unsupported-feature rejection and recovery.
11. Test password-protected PDF retry, permission handling, reveal/hide/remasking and encryption-preserving output.
12. Test process death, low storage, provider errors and permission recovery.

## 4. Test case and evidence record

Every test case should include:
- Stable test ID and linked requirement ID.
- Preconditions and synthetic/rights-cleared test data.
- Steps and expected result.
- Actual result and Pass/Fail/Blocked status.
- Device/emulator, OS/build, app version and exact commit.
- Workflow/test run ID and evidence location.
- Tester/date, defects and limitations.

Keep `docs/VERIFICATION_LOG.md` updated. Never convert a queued, skipped, cancelled or unrun check into a pass.

## 5. Release exit criteria

A release candidate requires:
- Release-blocking requirements implemented or explicitly deferred by recorded founder decision.
- Required CI checks passing on exact candidate commit.
- No unresolved critical/high data-loss, privacy or security defect hidden from reviewers.
- Physical-device coverage for key workflows in claimed release scope.
- Accessibility and compatibility review for claimed support range.
- Known limitations, release notes, dependency/licence inventory and recovery guidance.
- Recorded founder acceptance for critical workflows.
- Reproducible artifact provenance and protected signing/release controls.

No production release is currently claimed.

## 6. Requirement state definitions

- **Implemented:** source behavior exists on `main`; acceptance testing may still be incomplete.
- **Partial:** some behavior exists but full requirement is not satisfied.
- **Not started:** no implementation is claimed.
- **Deferred:** intentionally postponed.
- **Verified:** linked acceptance evidence exists for stated scope and exact commit. Implementation alone is not verification.

## 7. Current requirement-to-evidence traceability

The detailed product requirements are in Source 2. This table records the current evidence snapshot from repository traceability and project-status records; refresh before making a release decision.

| Requirement | Current implementation evidence | Remaining verification/gap | State |
|---|---|---|---|
| FRM-001 | Unified Android workspace/module navigation | Full acceptance and adaptive layout | Partial |
| FRM-002 | Reproducible Android build and CI | Physical-device release evidence | Implemented; release gate open |
| FRM-003 | Some adaptive Compose layouts | Compact/expanded window and orientation acceptance | Partial |
| FRM-004 | Compose semantics/content descriptions in parts | TalkBack, scaling, contrast, focus, touch targets | Partial |
| FRM-010 | SAF picker, bounded read-only tree browsing, strict recent URI validation | Provider/device/grant lifecycle tests | Implemented; device validation pending |
| FRM-011 | Source-preserving open/Save As in selected workflows | Provider failure, cancellation, overwrite and source integrity across modules | Partial |
| FRM-012 | Permission checks, tree-scoped read grants, reselection recovery | Physical/multiple-provider recovery | Implemented; device validation pending |
| FRM-013 | Recent files, starred items and collections | Persistence/removal/permission acceptance | Partial |
| FRM-014 | Limited supported-type routing | Unknown MIME and unsupported-format tests | Partial |
| FRM-015 | Save As in selected editors | Provider-specific failure/repeat-save tests | Partial |
| FRM-020 | Native PDF reader with bounded rendering/page navigation | Page overview, zoom, rotation, corpus and device tests | Partial |
| FRM-021 | Sheets prototype and XLSX foundation | No full DOCX/ODF engine; engine licence/fidelity/performance evaluation | Partial |
| FRM-022 | Local image preview | Editing model/export/corpus absent | Partial |
| FRM-023 | No vector editor claimed | SVG import/edit/export engine and corpus | Not started |
| FRM-030 | Core local workflows designed offline | App-wide offline/network inspection | Partial |
| FRM-031 | Gradle lock/checksum verification and OSV scan of app lockfile | Full resolved dependency/SBOM/licence coverage; Dependency Review prerequisite skipped | Partial |
| FRM-032 | PDF bounds and strict CSV UTF-8 validation | Hostile-file corpus and broader parser hardening | Partial |
| FRM-033 | No production cloud document path approved | Recheck network behavior before connected feature | Partial |
| FRM-040 | Stable requirement IDs and traceability process | Link all approved requirements to tests/evidence | Partial |
| FRM-041 | No production release record | Release notes, limitations, provenance and rollback | Not started |
| FRM-042 | Test strategy documented | Rights-cleared valid/malformed/large/edge corpus | Partial |
| FRM-043 | Recent-file List/Grid preference | Physical-device, accessibility and acceptance | Implemented; acceptance pending |
| FRM-044 | Recent-files show/hide preference | Physical-device/accessibility acceptance | Implemented; acceptance pending |
| FRM-045 | Some tutorial/guidance work | Module-wide audit and revisit/dismiss tests | Partial |
| FRM-046 | Sample presentation templates, preview/use flow and unit tests | Physical-device/full workflow acceptance | Implemented; acceptance pending |
| FRM-057 | Recent PDF opens in in-app reader | Direct-open, permission recovery and device tests | Implemented; acceptance pending |
| FRM-058 | Bounded page-number navigation and previous/next | Page thumbnails/overview absent; large-document/device tests | Partial |
| FRM-059 | Source-preserving Save As patterns elsewhere | PDF annotation/edit export not implemented | Partial |
| FRM-060 | No PDF-to-image range export claimed | Page range, count, format, quality tests | Not started |
| FRM-061 | Selectable-text extraction prototype | Image-only behavior and conversion fidelity | Partial |
| FRM-062 | PDF file-size/page/render-pixel bounds on main | Malformed/encrypted corpus and physical resource tests | Implemented; acceptance pending |
| FRM-063 | PDF reader local; no cloud path approved | Offline/network inspection before release | Partial |
| FRM-064 | No complete PDF export commit/validation pipeline claimed | Temp output, provider failure, cancellation and post-write validation | Not started |
| FRM-065 | Distinct bundled signature fonts; preview/export mapping and licence notices | Physical visual comparison and PDF placement acceptance | Implemented; acceptance pending |
| FRM-066 | Password-protected PDF signing and encryption-preserving output | Physical wrong-password, permission and reopen tests | Implemented; acceptance pending |
| FRM-067 | Masked password, accessible reveal/hide and ON_STOP remasking | Physical keyboard, screen-reader, background/resume/cancel | Implemented; acceptance pending |

## 8. Verification history — evidence scope and caveats

Repository verification records available at consolidation time identify:
- PR #60 Android CI security hardening — exact-head run #1012 passed strict dependency verification, Android build/tests/lint/APK/emulator and OSV scan of `app/gradle.lockfile`.
- PR #62 encrypted asynchronous editor drafts — run #1135 passed.
- PR #63 PDF preview resource hardening — run #1062 passed.
- PR #66 CSV hardening and draft recovery — run #1143 passed.
- PR #69 FORMA Sheets foundation — run #1148 passed, including Android instrumentation tests.
- PR #70 read-only SAF folder browser — run #1154 passed, including instrumentation tests.
- PR #72 strict recent-document URI validation — run #1190 passed, including unit tests, lint, emulator instrumentation and OSV.
- PR #71 solo-maintainer governance/project documentation — run #1201 passed.
- PR #73 licensed Signature Studio fonts — run #1202 passed.
- PR #75 password-protected PDF signing — run #1211 passed.
- PR #76 PDF password visibility toggle — run #1216 passed.
- PR #77 distinct bundled Cursive font and password auto-hide hardening — run #1225 passed, including instrumentation and OSV.
- Main after PR #77: commit `1f74ee1804e106596c65169dae230da3e737bc25`, run #1226 passed dependency verification, Android build, unit tests, lint, emulator boot, instrumentation and app launch. OSV and Dependency Review were skipped on this push; PR #77 exact-head OSV passed separately.

These are historical records, not proof that the current main head or any open PR has passed. Consult live GitHub runs and exact commit before relying on them.

## 9. Known quality and acceptance gaps

- Physical-device verification on Samsung Galaxy A33: Not Run in recorded baseline.
- Physical-device verification on Samsung Galaxy A07: Not Run in recorded baseline.
- Physical tests include SAF provider variations, permission revocation/reselection, large/malformed/encrypted PDFs, Sheets import/export/recovery, CSV save/recovery, signature workflow, password keyboard/remasking and accessibility.
- Dependency Review has been skipped because repository dependency-graph prerequisite is not enabled; full plugin/buildscript/resolved dependency SBOM coverage is incomplete.
- Ruleset required CI status contexts were recorded as not configured in the 27 December outstanding-work register; re-check live settings before release.
- CI debug-APK update compatibility remains unresolved. The PR #90 APK installed successfully after the previous installation was uninstalled. GitHub-hosted runners may generate different default debug certificates; old/new APK certificate fingerprints have not been compared, so a signing mismatch is plausible but not conclusively confirmed. Do not treat PR debug APKs as update-compatible or production-signed. Any stable signing identity must remain outside source control and must never be exposed to untrusted pull-request code.
- Accessibility, compatibility, performance and security claims require evidence; no certification is claimed.

## 10. Current project snapshot and delivery constraints

The last consolidated project-status snapshot in repository documentation is dated 27 December 2026 and records:
- Public Apache-2.0 Android productivity application; one founder/maintainer, no second human reviewer.
- Unincorporated project, nonprofit-oriented intention only, zero-spending constraint.
- No production signing, store distribution or production release.
- Android prototypes for Docs, Sheets, Slides, PDF, Scan, Files and Signature Studio; Image Studio full editing and Vector Studio are not implemented.
- No production office engine, AI runtime/model, cloud collaboration or full office-format compatibility guarantee.

The roadmap is directional and contains no promised dates. A task checked off in a roadmap is not release acceptance by itself. Re-read `README.md`, `docs/PROJECT_STATUS.md`, `docs/ROADMAP.md`, `TASKS.md`, live PRs and exact CI runs before making a current status statement.

## 11. Documentation baseline and live PR status

This source is a maintained evidence snapshot, not a live dashboard. The following repository facts were checked on 30 December 2026 and must be refreshed before a later release decision:

- `main` remains at `9961cf91cc9985afbb8c887c367714696ccc7340`; no changes from this development batch were made to `main`.
- PRs #89–#94 are open, draft and unmerged. Their contents are proposals and do not establish implementation on `main`.
- PR #89 — five-source governance baseline: head `0daf5b6774791f2a58d11e9c067c800908ac0135`; Android CI run `52656873576` passed on that exact head.
- PR #90 — guided Study Studio path: head `098b0853c828cc7335f8fdc11e49c1bc3408efab`; Android CI run `52511321207` passed on that exact head. Founder-reported Galaxy A07 installation and requested physical-device checks passed after a clean install.
- PR #91 — local AI architecture and YouTube boundary reconciliation: head `be4d9c5ef6bcd4ca323cbd7924b1d3db4904b27c`; Android CI run `52657601773` passed on that exact head.
- PR #92 — offline benchmark harness: head `9111090f3fb200d29120702c396c584411912b09`; Android CI run `52516129677` passed on that exact head. No physical model benchmark is claimed.
- PR #93 — isolated llama.cpp Android prototype: head `dcb6b779d7e81f46422a37542a4cc1daf710817e`; Android CI run `52644449937` passed on that exact head. The founder reported successful A07 model import, load and response generation; complete device-performance and lifecycle measurements remain outstanding.
- PR #94 — Research Online handoff/source inbox: head `f60651f75f8d8c44e7759d4ee8b7321a3b24d174`; Android CI run `52650965998` passed on that exact head. The founder subsequently cancelled Research Online and directed that existing YouTube functionality be preserved. This PR is therefore superseded by product direction but remains open pending an explicit close/retarget decision.
- For these recorded runs, Android build/test/emulator checks, OSV scan and dependency vulnerability review passed. The optional GitHub Dependency Review prerequisite was skipped because repository prerequisites were not enabled; skipped is not a pass.

This PR inventory and workflow evidence are time-sensitive. Consult GitHub directly for current state; do not treat this section as a substitute for live PR and exact-head CI inspection.

## 12. Traceability maintenance rules

- Keep requirement IDs stable; do not delete or reuse IDs.
- Link implementation changes and test identifiers in PRs.
- Record preconditions, test data, steps, expected/actual results, environment, app commit, tester and date.
- Do not mark a requirement verified solely because code exists or CI passes where physical-device/user acceptance is required.
- Record assumptions, exceptions, skipped checks and deferred criteria explicitly.
- Update relevant source documents in the same PR as material behavior changes.
