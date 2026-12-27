# FORMA project status

**Current status date:** 27 December 2026  
**Project:** Public Apache-2.0 open-source Android productivity application  
**Maintainer:** One founder and repository owner (sudo-love-me)  
**Legal status:** Unincorporated project; nonprofit-oriented intention only, not a registered nonprofit or tax-exempt organization  
**Release status:** No production release; no production signing or distribution setup  
**Physical devices:** Samsung Galaxy A33 and Samsung Galaxy A07; physical tests remain Not Run

## Live repository reconciliation — 27 December 2026 (updated after run #1012)

The following state was checked against GitHub after the latest PR #60 exact-head run. It supersedes older pending/success statements below where commit SHAs differ.

- **Governance:** The founder explicitly adopted one founder, one product decision-maker and one maintainer, with no second human reviewer, on 27 December 2026. `TEAM_GOVERNANCE.md`, ADR-0002 and `docs/MASTER_DESIGN_ENGINEERING_STANDARD_SOLO_MAINTAINER_ADDENDUM.md` record that decision; PR #58 remains unmerged.
- **PR #60:** current head `a0f2baff158478039b98375e14c3034cf9efbfaf`. Exact-head run #1012 passed strict Gradle dependency verification, Android build, unit tests, lint, APK packaging, emulator boot/install/launch and OSV scan of `app/gradle.lockfile`. The workflow uses read-only permissions, immutable SHA-pinned Node 24 actions, and no longer generates dependency metadata in normal CI or pushes directly to `main`. PR remains draft/unmerged.
- **PR #58:** the latest revision is documentation-only; no exact-head run is recorded for it. Run #1005 passed on earlier head `8a1da1470d133b837d678c91e0c022a3bd76f0ee`, but that workflow generated lock/checksum metadata before verification; it is build evidence only, not authoritative committed-metadata verification. No exact-head run is recorded for the current docs-only head.
- **PR #52:** current head `78dd24e83e55b7a3cb82f40f85f7a9a04fac3f0d`. Run #985's Android build/test/lint/emulator job passed, but its OSV scan failed under the old workflow that also scanned historical verification metadata. Sync the validated PR #60 workflow and dependency baseline after PR #60 merges, then rerun exact-head CI/OSV.
- **PR #62:** current head `80af0fa3a91a86f06d39a06a8412d4c297d32f64`. Adds shared async encrypted draft-store APIs and explicit save/clear results; no exact-head CI run is recorded. It is a prerequisite for the CSV and Slides editor recovery fixes.
- **PR #48:** current head `2b01de3d774fabf70dbc55404e907a4966c01fa4`. Strict UTF-8 import validation and tests were added; the latest legacy run predates these commits. No exact-head run is recorded.
- **PR #28:** current head `c7ef08f639646eff56b09b827034e69ee429ca5a`. PDF size/page bounds, bitmap disposal, encrypted metadata limits and SAF provider metadata bounds were added. Branch remains diverged/unmergeable; no exact-head CI run.
- **PR #46:** exact-head legacy CI run #889 passed; shared encrypted draft-store synchronous writes and silent failure reporting remain review findings.
- **PR #55:** exact-head Android CI run #974 passed; GridCraft remains evaluation-only.
- **PR #56:** isolated POC run #10 and Android CI #803 passed; this is build proof only, not production adoption evidence.
- **PR #57:** closed as superseded by #52.
- **Branch protection:** live ruleset `Protect main` (ID `30490710`) still requires one approving review and latest-push approval, requires resolved review threads, blocks deletion and non-fast-forward updates, and has no required CI check. Owner must remove unavailable second-person approval requirements and require the exact CI checks. The connected GitHub controls provide ruleset reads but no ruleset-write operation.
- **Dependency coverage:** the lockfile-only OSV scan passes on PR #60. The optional GitHub Dependency Review job is skipped because the repository dependency graph prerequisite is not enabled. Plugin/buildscript dependencies outside `app/gradle.lockfile` need a separate resolved-dependency/SBOM scan; do not claim full dependency coverage from the app lockfile alone.
- **Physical devices:** all Samsung Galaxy A33 and A07 acceptance cases remain Not Run.
- No PR has been merged. No legal filing, incorporation, payment, developer verification, production signing setup or production release has been initiated.

## Current verified work

- PR #60's hardened Android CI branch passed exact-head run #1012, including strict Gradle dependency verification, build, tests, lint, APK packaging, emulator launch and lockfile-only OSV scan. PR #60 remains open/unmerged, so `main` is not yet hardened.
- PR #58 contains the founder-adopted solo-maintainer governance and release-security documentation, a Philippine legal structure preparation note, and a physical-device test plan. Run #1005 was green on an earlier head but generated dependency metadata before verification, so it is not authoritative strict-verification evidence.
- PR #52 is the consolidated FORMA Sheets implementation. It includes bounded XLSX import/export, formula evaluation, workbook-wide resource limits, hardware-backed encrypted recovery, export read-back verification, explicit recovery restore/discard, and Excel-style UI controls. Its last Android job passed but its old OSV scan failed; it still needs the PR #60 dependency/workflow baseline and exact-head rerun.
- PR #55 records GridCraft as an evaluation candidate only. PR #56's isolated upstream build POC run #10 and associated Android CI run #803 passed with immutable action pins. This proves build reproducibility only; production adoption is not approved.
- PRs #50, #51, #53, #54 and #57 were closed as superseded by PR #52. PRs #20 and #45 were closed as superseded by PR #60.
- No pull request has been merged by this work. Repository-owner authorization remains required.

## Physical-device validation

The test plan is PHYSICAL_DEVICE_TEST_PLAN.md. It covers install/launch, Sheets, PDF Signature Studio, recovery, storage failures, privacy, accessibility and hardware-backed storage. Every test case remains Not Run until executed on the A33 or A07. CI/emulator success is not physical-device evidence.

## Legal and distribution status

FORMA remains unincorporated. No SEC/BIR filing, legal registration, payment, Google developer verification, production signing setup or production release has been initiated. SEC-published requirements mean a non-stock corporation needs at least five trustees; the sole founder cannot establish that structure alone. Non-stock registration does not automatically establish BIR tax exemption. See PHILIPPINE_LEGAL_STRUCTURE_PREPARATION.md.

## Historical implementation notes

The sections below preserve earlier implementation records and CI evidence from 25–26 December 2026. Their statements are historical snapshots, not proof that those features remain current or that a current PR is merged. Consult the live repository, current PR head and newest verification entry before relying on a status claim.

## Lifecycle and navigation restoration

- Workspace destination, active document URI, PDF page, note editor fields, and presentation-editor visibility use saveable Compose state so Android can restore the visible workspace after activity recreation.
- CSV and presentation content continue to use app-private draft storage rather than placing document contents in the activity saved-state Bundle.
- Plain-text note drafts now flush immediately on the activity's `ON_STOP` lifecycle event in addition to the existing 500 ms autosave debounce. This reduces the chance that the final edits are lost when Android backgrounds the app and reclaims its process.
- Restored document URIs still pass through the existing persisted-permission and recovery handling; saved navigation state does not grant file access by itself.

## Repository work completed

The public repository contains:
- [Download and installation guide](INSTALLATION.md) for the temporary CI-generated Android debug APK.
- Product direction, staged roadmap, requirements, architecture, and product-quality documentation.
- Apache-2.0 licence for project-owned code and a third-party licensing review policy.
- Contribution guide, Code of Conduct, security policy, and issue/PR templates.
- Initial Kotlin/Jetpack Compose Android workspace with Home, Files, and Settings destinations, including persisted System/Light/Dark appearance selection.
- Android Storage Access Framework (SAF) file picker.
- Persistable read access for user-selected files and a local recent-files list (up to 15 entries), including open/reopen and remove actions.
- Plain-text note creation with a user-selected local save destination.
- Native, offline PDF page rendering with previous/next navigation and direct page-number navigation (prototype; page-jump CI pending, physical-device testing pending).
- Native local image preview for supported Android-decoded image formats, with downsampling for large images (prototype; CI passed).
- Native CSV table editing prototype with quoted-field parsing, editable cells, add-row/add-column actions, Save As, and bounded file/row/column sizes (CI pending).
- Unit tests for CSV quoting, escaped quotes, embedded newlines, round-trip serialization, malformed fields, and parser limits (CI pending).
- Basic multi-slide presentation outline editor with slide navigation, add/delete, and Markdown export (not PowerPoint; CI pending).
- Initial in-app plain-text editing for selected text files up to 1 MB; saving an edited existing file creates a new file rather than overwriting the source.
- On-device text-draft autosave and recovery for the plain-text editor; drafts remain in app-private preferences and are cleared after successful save or explicit discard.
- Recent-file recovery: checks persisted read access before reopening; revoked permissions are removed from Recents and the file picker is offered again. PDF, image, and CSV viewers offer a reselection action when the provider reports a missing file or access denial. Recovery classification deliberately excludes file-size and format errors.
- Save As resilience: CSV and presentation export content remains in the active editor after picker cancellation or a write failure, and pending save data is cleared only after a successful write. Text-note cancellation and write failures explicitly confirm that the on-device draft remains available. This change passed Android CI in run [51724842477](https://github.com/sudo-love-me/FORMA/actions/runs/51724842477).
- On-device CSV and presentation draft recovery: CSV edits autosave locally and are associated with the source document URI; presentation slide titles and bodies autosave locally. Both restore after app relaunch: the latest unsaved CSV editor reopens automatically, and an unsaved presentation reopens automatically. CSV drafts clear only after a successful Save As or explicit discard; presentation drafts clear after successful export or explicit discard. The editors identify recovered drafts. Codec tests cover multiple slides, empty fields, punctuation, newlines, Unicode, and malformed recovery data. Latest Android CI is pending.
- GitHub Actions Android build and unit-test workflow.
- Product differentiation, cross-module workflow, device-experience, and compatibility-test specifications.
- Local-AI-first architecture, model governance, and runtime evaluation documentation.

Specifications describe intended behaviour; they are not evidence that the corresponding features are implemented.

## Latest CI evidence

The plain-text editor passed Android CI in run [51719454865](https://github.com/sudo-love-me/FORMA/actions/runs/51719454865). The native PDF reader and recent-PDF reopening passed in runs [51719795354](https://github.com/sudo-love-me/FORMA/actions/runs/51719795354) and [51719816528](https://github.com/sudo-love-me/FORMA/actions/runs/51719816528). The native image viewer passed in run [51720084830](https://github.com/sudo-love-me/FORMA/actions/runs/51720084830). The CSV editor, parser tests, presentation editor, and PDF page-number navigation passed in [run 51721490325](https://github.com/sudo-love-me/FORMA/actions/runs/51721490325). The recent-text routing update also passed in [run 51721584313](https://github.com/sudo-love-me/FORMA/actions/runs/51721584313). CI success is not physical-device verification or release certification. The workflow artifact is temporary and expires after 14 days.

## What remains unverified or unimplemented

- Automated verification is green, including recovery classification and editor unit tests, debug build, lint, and Android 15 emulator installation/launch. Still requires physical-device checks across real storage providers: persisted SAF permission after process/device restart, permission revocation, provider-side file removal, and provider-specific Save As failures/cancellation.
- PDF reading is implemented as an early prototype; annotation, form filling, and editing are not implemented. Physical-device rendering and a representative document-corpus review remain outstanding.
- No DOCX/XLSX/PPTX/ODF editing engine, raster-image editor, or vector-editing engine is integrated. CSV editing is a limited prototype, not an Excel-compatible workbook editor. The presentation tool exports Markdown outlines, not PPTX slides.
- No file-format compatibility claims have been validated.
- llama.cpp is selected only for an isolated local LLM prototype by ADR-001. No runtime is integrated, no model is selected or approved, and no AI feature is implemented. ONNX Runtime remains a candidate for specialist models.
- No Windows or Linux application has been built.
- The CI debug APK has not been certified for production distribution.

## Milestone register

| ID | Milestone | Status | Exit evidence |
| --- | --- | --- | --- |
| M0 | Repository and governance baseline | Established | Licence and governance files committed |
| M1 | Product and architecture baseline | Specifications committed; review ongoing | Approved requirements, ADRs, risk and dependency audits |
| M2 | Android workspace foundation | Initial scaffold and CI workflow established | Reproducible build, tests, and physical-device verification |
| M3 | File management and SAF | Persistable access and recent-file prototype implemented; provider validation pending | Persisted URI permissions, recent-file recovery, provider and revocation tests |
| M4 | PDF reader foundation | Design direction established | Working reader prototype and device/corpus verification |
| M5 | Office engine feasibility | Not started | Prototype, licence review, performance and fidelity evidence |
| M6 | Creative modules | Not started | Reviewed module plans and working prototypes |
| M7 | Desktop expansion | Not started | Platform-specific architecture and release verification |
| M8 | FORMA Local Intelligence | Local-AI-first architecture committed; llama.cpp isolated prototype selected | Model governance, runtime/device benchmarks, offline pilot, privacy and licence tests |

## Working rules

1. Drafted source is not implemented source.
2. Implemented source is not a passing build.
3. A passing build is not device verification.
4. A dependency is not approved until licence, security, maintenance, and distribution conditions are reviewed.
5. A milestone cannot be complete without recorded acceptance evidence.
6. Core workflows must remain useful without accounts, cloud services, or AI.
7. Local AI is preferred; cloud AI must be opt-in, require explicit per-request consent, and never silently receive documents.
8. Material architecture, cost, licence, and security decisions require documented review.

## Immediate priorities

1. Validate SAF permission persistence/revocation, missing-file recovery, and Save As behaviour on physical Android devices and multiple storage providers.
2. Verify background/force-stop recovery, PDF and image rendering, clipboard/keyboard behaviour, accessibility, and compact layouts on physical devices.
3. Implement a synthetic benchmark harness for local AI and specialist inference.
4. Evaluate office-engine candidates before integration.

## Local AI evaluation status

The runtime and model evaluation framework is documented in [the evaluation plan](18-local-ai-runtime-evaluation-plan.md). llama.cpp is selected for an isolated prototype by [ADR-001](19-adr-local-ai-runtime-prototype.md); production approval and model selection remain deferred pending evidence for suitable on-device language-model workloads. ONNX Runtime remains under consideration for specialist models. Physical-device benchmarks, model licence/provenance review, offline verification, and a recorded go/no-go decision are required before a production dependency is introduced.


## CSV editor progress — 2026-12-25

The CSV editing prototype now includes selected-cell/row/column highlighting, row and column insertion and deletion, spreadsheet-safe CSV export, and bounded undo/redo history. The undo/redo integration and its unit tests passed Android CI in [run 51729005837](https://github.com/sudo-love-me/FORMA/actions/runs/51729005837). The verification log records the exact scope and evidence.

These improvements do not make FORMA a full spreadsheet application: formulas, formatting, multi-sheet workbooks, XLSX compatibility, and advanced spreadsheet workflows are not implemented. Physical-device layout and input checks remain outstanding.


## CSV clipboard workflow — 2026-12-25

The editor now supports pasting tab-separated clipboard tables from the selected cell. Quoted cells (including tabs inside quoted values) are parsed, the table expands when necessary, and existing cells outside the pasted area are retained. Paste is included in undo/redo history and respects the existing row and column limits. Android CI passed in [run 51729960367](https://github.com/sudo-love-me/FORMA/actions/runs/51729960367).

Clipboard-provider integration, physical-device keyboard behaviour, and narrow-screen layout still require device testing.


## Background recovery reliability — 2026-12-25

CSV and presentation editors now flush their latest app-private drafts when the Android activity enters `ON_STOP`, in addition to their existing debounced autosave. Explicit discard suppresses the flush so a discarded draft is not recreated. The implementation passed Android CI in [run 51730392161](https://github.com/sudo-love-me/FORMA/actions/runs/51730392161). Physical-device process-reclaim and background/restore checks remain outstanding.


## CSV clipboard copy — 2026-12-25

The CSV editor can now copy the selected cell's plain text to the Android clipboard, complementing tab-separated table paste. The copy action passed Android CI in [run 51730768404](https://github.com/sudo-love-me/FORMA/actions/runs/51730768404). Physical-device clipboard checks remain outstanding.


## Reproducible Gradle builds — implementation added, CI pending

The repository now includes the upstream Gradle 9.6.0 wrapper scripts and JAR, with the official wrapper JAR SHA-256 recorded in Gradle's release checksum catalogue. The wrapper distribution URL is pinned to the official Gradle host and its binary ZIP SHA-256 is configured. Android CI now builds and tests through the checked-in wrapper rather than a separately installed Gradle executable. The setup-gradle action's built-in wrapper validation is enabled. Source and documentation are committed; the wrapper-based CI result is pending. Physical developer-machine builds have not yet been exercised.


## Reproducible Gradle wrapper — 2026-12-25

The repository now includes the official Gradle 9.6.0 wrapper for Linux/macOS and Windows. The distribution URL is pinned with its published SHA-256 checksum, and Android CI uses the checked-in wrapper for both APK assembly and unit tests. The wrapper-based workflow passed in [run 51733057582](https://github.com/sudo-love-me/FORMA/actions/runs/51733057582). This verifies the CI build path; it does not yet lock every dependency or certify a release build.


## Phase 1 execution update — 2026-12-25

- Gradle dependency locking is enabled for all subprojects.
- Android CI now generates dependency lock state and SHA-256 verification metadata from the resolved build/test graph, then reruns the build, unit tests, and Android lint with strict dependency verification.
- On successful pushes to main, CI records generated lock/checksum metadata in a dedicated bot commit. Pull-request runs validate the generated metadata without pushing.
- Android CI now provisions an Android 15 emulator, installs the debug APK, launches FORMA, and checks for a fatal startup crash.
- The expanded workflow is pending its first result. Until it passes, dependency locking, strict verification, lint, and emulator smoke testing are implementation-in-progress, not verified milestones.
- A CI emulator smoke test does not replace physical-device/provider testing. Real-device installation, permission revocation, file-provider edge cases, lifecycle recovery, PDF/image rendering, and accessibility/layout review remain open.


## Expanded automated verification — passed 2026-12-25

The expanded Android CI pipeline passed in [run 51737741822](https://github.com/sudo-love-me/FORMA/actions/runs/51737741822) on commit `acc28e96691bc173ce4d3cc434e84c62cea07cc3`.

Verified automatically:
- Checked-in Gradle wrapper validation and pinned Gradle distribution.
- Dependency lock generation and SHA-256 verification metadata generation.
- Strict dependency verification.
- Android debug APK assembly.
- Android unit tests.
- Android lint.
- Generated dependency metadata commit.
- Debug APK artifact upload.
- Android 15 emulator provisioning and boot.
- APK installation and FORMA launch, with a fatal-startup-exception check.

The CI workflow also now serializes main-branch runs and rebases generated metadata before pushing, avoiding races between overlapping CI runs. Emulator provisioning uses an explicit AVD home and enables the runner's KVM device where available.

### Remaining Phase 1 physical-device validation

Only hardware/provider-dependent checks remain:
1. SAF permissions and file operations across real document providers, including persisted access, revocation, provider-side deletion, and write failures.
2. Backgrounding, process reclamation, force-stop/restart, and recovery on physical Android devices.
3. PDF and image rendering on representative physical devices and varied real files.
4. Physical keyboard, clipboard, accessibility, and compact-screen behaviour across device manufacturers and Android versions.

The emulator launch smoke test is automated and is not part of this remaining manual list. A passing emulator smoke test does not constitute release certification.


## Governance and engineering reconciliation — 2026-12-25

The repository documentation is being reconciled with the team's uploaded governance policy and Master Design & Engineering Standard. The proposed documentation set is in [ENGINEERING_BASELINE_RECONCILIATION.md](ENGINEERING_BASELINE_RECONCILIATION.md). The solo-founder governance decision and proposed MDES addendum supersede the uploaded policy's former three-person provisions once adopted.

### Current open implementation PRs and CI

| PR | Head commit | Latest Android CI | Status |
| --- | --- | --- | --- |
| [#15 Home workspace](https://github.com/sudo-love-me/FORMA/pull/15) | `9316f6136c36e5a13eee8f695e9493b182e6c9f4` | [51775956666 — success](https://github.com/sudo-love-me/FORMA/actions/runs/51775956666) | Draft; physical-device review and known placeholders remain |
| [#16 PDF memory/navigation](https://github.com/sudo-love-me/FORMA/pull/16) | `0d69ed3651dd847b5320c5c7388d3e99cbb2152d` | [51778364543 — success](https://github.com/sudo-love-me/FORMA/actions/runs/51778364543) | Draft; physical-device and PDF-corpus review remain |
| [#17 SVG icon system](https://github.com/sudo-love-me/FORMA/pull/17) | `64e6e7e90f040c1a231f2d101c8d24ffa4f83954` | [51779529445 — success](https://github.com/sudo-love-me/FORMA/actions/runs/51779529445) | Draft; depends on #15 and needs post-parent integration review |

All three listed workflow runs completed successfully on the stated heads. This is automated CI evidence only. It does not establish physical-device testing, user acceptance, release readiness, or approval to merge.

Older entries in this status document and verification log are historical snapshots. Where an older paragraph says a check is pending, consult the newest dated verification entry for the same feature before treating that status as current.
