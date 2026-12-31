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

**Snapshot date:** 31 December 2026. **Main head at inspection:** `9961cf91cc9985afbb8c887c367714696ccc7340`.

Nine PRs (#89–#97) were open and draft at the inspection point. Each branch was zero commits behind this main head; all reported mergeable without a Git conflict. These facts do not establish combined integration, product acceptance or physical-device acceptance.

| PR | Scope | Exact head | Latest exact-head Android CI | Outstanding |
|---|---|---|---|---|
| #89 | Five-source governance and AI documentation baseline | `736b04c3bf69961815a22e26ee483264246bb0f3` | #1562 passed before the current reconciliation documentation changes; new exact-head run required | Source-index and live-status reconciliation; no application changes. |
| #90 | Guided Study Path | `098b0853c828cc7335f8fdc11e49c1bc3408efab` | #1430 passed | Overlaps PR #96 Study screens and PR #97 verification documents. Founder-reported A07 checks do not establish A33 acceptance. |
| #91 | Local AI and controlled retrieval architecture; isolated synthetic You.com MCP POC | `35116f472de8f57e5532a9f4e73156b2797ac663` | #1598 passed | POC is developer-only and synthetic-data-only. Overlaps PR #93 Android CI and PR #97 architecture/security/traceability docs. No production retrieval provider approved. |
| #92 | Offline local-AI benchmark harness | `9111090f3fb200d29120702c396c584411912b09` | #1434 passed | Test-only synthetic fixtures/aggregation; no runtime inference or physical benchmark claim. No changed-file overlap with the other open PRs. |
| #93 | Isolated llama.cpp Android prototype | `9e4a44c5aec456503bd1d21ec149a889936199fb` | #1766 passed | Emulator inference passed. Galaxy A07/A33 runtime, thermal, memory, cancellation and stability acceptance remains outstanding. Overlaps PR #91 Android CI. |
| #94 | Research Online search handoff/source inbox | `cae51f978085512272c5a5679a93fe46a3fe0c15` | #1767 passed | Product-scope approval is unresolved against earlier cancellation wording and PR #91's narrower POC approval. Sharesheet receiver overlaps PR #95. |
| #95 | FORMA AI Unified Home pilot shell | `ccccead016d73ae3821318d67757b94865f7d2c9` | #1768 passed | Contains a second ACTION_SEND/text/plain receiver; overlaps PR #94 in manifest, MainActivity and Home UI. Canonical receiver and product scope remain unresolved. |
| #96 | Selected FORMA motion system | `25d25bdedd8fd789aa7d03d3c07e81c412ba68ba` | #1769 passed | Overlaps PR #97 in 12 files and PR #90 in Study screens. Physical visual/accessibility acceptance remains outstanding. |
| #97 | Optional SAF default output directory | `92e125b355df954e7d9b0856f69f6e3064a5b4c9` | #1770 passed | Overlaps PR #96 in 12 files; combined integration and Galaxy A07/A33 SAF acceptance remain outstanding. |

All listed successful runs passed the Android build, JVM tests, lint and emulator instrumentation/install/launch checks; dependency vulnerability review and OSV scan passed where included. The optional Dependency Review prerequisite was skipped because repository dependency-graph configuration is not enabled. Skipped is not a pass. See the live workflow run for the exact job list and any workflow-specific exceptions.

### Cross-PR reconciliation

- PR #90/#96 share `StudyLearningWorkspace.kt` and `StudyStudioScreen.kt`, plus physical-device and verification documentation.
- PR #91/#93 both change `.github/workflows/android-ci.yml`; PR #91/#97 share architecture, security/privacy, traceability and verification documents.
- PR #94/#95 share `AndroidManifest.xml`, `FormaHomeScreen.kt` and `MainActivity.kt`. Both register Android `ACTION_SEND` / `text/plain` handling through different entry points; one canonical Sharesheet receiver is required.
- PR #96/#97 share 12 files, including 10 application source files and two verification documents. Separate green CI runs do not verify the combined tree.
- PR #92 has no changed-file overlap with the other eight open PRs and does not change production app code.

### Product-decision conflict

The source index and earlier Source 5 status text recorded a cancellation of the in-app Research Online feature. Later PR #94/#95 descriptions assert founder approval for a browser-search handoff and explicit selected plain-text import. PR #91 records approval only for an isolated synthetic-data You.com MCP POC and states that production retrieval is not approved. The current evidence does not resolve whether the later PR #94/#95 workflow received a distinct founder approval. Treat the product scope as unresolved until an authoritative founder decision is recorded; do not merge or silently consolidate the two receiver implementations.

### Delivery sequencing

The next unimplemented Sheets parity item in `TASKS.md` is data validation and validation UI. Do not start a competing branch against `FormaSheetsScreen.kt` while PR #96 changes that screen. Follow `CONTRIBUTING.md`: finish the relevant integration/acceptance sequence, then create a fresh branch from updated `main`. Do not use stacked PRs.

### Repository governance gaps

The active `Protect main` ruleset #30490710 requires zero approvals and review-thread resolution but currently has no required CI status contexts. The connected GitHub integration can read the ruleset but does not expose a ruleset-write operation. GitHub Dependency Review is skipped because the dependency-graph prerequisite is disabled. Broader resolved dependency/SBOM coverage for Gradle plugins and buildscript dependencies remains incomplete.
## 12. Traceability maintenance rules

- Keep requirement IDs stable; do not delete or reuse IDs.
- Link implementation changes and test identifiers in PRs.
- Record preconditions, test data, steps, expected/actual results, environment, app commit, tester and date.
- Do not mark a requirement verified solely because code exists or CI passes where physical-device/user acceptance is required.
- Record assumptions, exceptions, skipped checks and deferred criteria explicitly.
- Update relevant source documents in the same PR as material behavior changes.
