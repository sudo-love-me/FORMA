# FORMA 1.0.0 — First Release Execution Roadmap

**Document ID:** FORMA-REL-ROADMAP-001  
**Version:** 1.0  
**Prepared:** 2 January 2027  
**Status:** Engineering execution plan; not a release authorization  
**Created:** Unknown — original repository creation timestamp not yet verified from history  
**Last modified:** 2027-01-02T20:31:00+08:00 (Asia/Manila)  
**Modification log:** 2027-01-02T20:31:00+08:00 — Adopted mandatory timestamp/change-log metadata; linked `docs/DOCUMENT_CONTROL_STANDARD.md`. Author: FORMA engineering assistant.  
**Repository:** `sudo-love-me/FORMA`  
**Working PR:** [#100](https://github.com/sudo-love-me/FORMA/pull/100)  
**Integrated detailed checklist:** [RELEASE_CHECKLIST_1.0.0.md](RELEASE_CHECKLIST_1.0.0.md)  
**Target:** First public stable Android release, FORMA 1.0.0

> This roadmap sequences engineering, verification, physical validation and release preparation. It does not authorize merging PR #100, changing `main`, creating production signing credentials, spending money, registering a distribution account, tagging, signing or publishing a release. Those actions remain subject to governance and explicit founder approval.

## 1. Executive objective

Publish FORMA 1.0.0 as a stable, production-signed Android APK through the selected GitHub Releases route, only after:
- the integrated release scope is stable and its supported capabilities are accurately described;
- required automated checks pass on the exact final candidate SHA;
- critical/high security, privacy, data-loss and integrity risks are resolved;
- Galaxy A07 and Galaxy A33 physical-device acceptance is recorded;
- production signing, artifact provenance, release notes and distribution prerequisites are ready;
- the founder accepts the release candidate and explicitly authorizes publication.

No calendar date is promised. Progress is controlled by evidence-based exit criteria, not estimates or version labels.

## 2. Governing baselines and decision hierarchy

Apply the five consolidated FORMA sources:
1. Governance, decision rights and AI-assisted development.
2. Product vision, scope, roadmap and requirements.
3. Master design, architecture and engineering standard.
4. Security, privacy, data protection and threat model.
5. Quality, verification, traceability and project status.

The founder's latest explicit decisions and adopted documents govern. Draft requirements and open PRs are proposals until adopted. Implementation proves code exists; it does not by itself prove acceptance.

## 3. Release scope and truthful capability contract

### 3.1 Core 1.0.0 modules
The current release recommendation covers:
1. FORMA Files — supported local file access, read-only SAF browsing and verified import/copy workflows where implemented.
2. FORMA Scan — camera capture and supported PDF creation workflows.
3. FORMA PDF — supported reading, navigation and explicitly documented processing/export operations.
4. FORMA Slides — current supported presentation-outline/template workflows.
5. FORMA Docs — current supported document text extraction/editing and new DOCX-copy workflows.
6. Signature Studio — visual signature mark creation/placement and supported PDF export.

### 3.2 Mandatory capability disclosures
Current branch documentation records material limits:
- Docs does not preserve original DOCX page layout, tables, images, charts or advanced formatting.
- Slides does not currently import or export PPTX; current authoring/export is based on text slide outlines and Markdown.
- Files is not an unrestricted filesystem manager; SAF browsing is read-only and import creates a verified copy at a user-selected destination.
- Scan must not claim OCR unless separately implemented and verified.
- PDF is not a full PDF editing suite.
- Signature Studio creates a visual signature mark/image; it is not a certificate-backed cryptographic digital signature or identity verification.

These are release-blocking accuracy requirements. Whether the current Docs and Slides capability depth is acceptable under the 1.0.0 module names is a founder product-scope decision. Do not silently broaden compatibility claims or silently remove modules.

### 3.3 Supporting workflows to retain and test when exposed
Study Studio / Guided Study Path, PDF-to-Word (Convert Studio), Default FORMA Output Directory, Library import and other already-approved behavior must not be deleted or silently de-scoped. Include their acceptance scenarios when exposed in the release build. Their inclusion as supporting workflows does not automatically make them core 1.0.0 marketing commitments.

## 4. Execution phases

### Phase 0 — Baseline reconciliation and integration control
**Objective:** establish one authoritative release candidate baseline.

Tasks:
- Refresh live PR #100 metadata, branch head, base SHA, changed files, review threads and exact-head workflow runs.
- Reconcile README, project status, release plan, task register, traceability, verification log, physical-device plan, dependency/license inventory, privacy draft and ADRs.
- Inspect all relevant open PRs and ensure no overlapping or unreviewed changes are accidentally omitted from the integrated candidate.
- Confirm current application ID, versionName/versionCode, supported Android range, permissions, module entry points and feature flags against code.
- Keep PR #100 open and draft; do not merge, mark ready or modify main.
- Remove stale status statements from active summaries while retaining historical evidence in clearly labelled history sections.

**Exit criteria:**
- A single verified PR head SHA and exact CI status are recorded.
- The release scope and capability disclosures match the current code.
- Every open risk is classified as release-blocking, founder decision, physical test, or post-1.0.0 follow-up.

### Phase 1 — Code completion and release-critical defect closure
**Objective:** close defects in the selected workflows without destabilizing unrelated modules.

Priority order:
1. File access and lifecycle: SAF permission prompts at the correct user action, cancellation, persisted grant handling, revocation/reselection, provider errors and source preservation.
2. Save/export integrity: verify writes complete, preserve original files, handle cancellation/low storage/provider failure, and validate outputs before success feedback.
3. Docs and Slides: complete the supported create/edit/save/reopen path; enforce bounded parsing and truthful unsupported-format handling.
4. Scan: capture, review/reorder/remove supported pages, create PDF, select destination, save and reopen; protect temporary content.
5. PDF: reader/navigation and every claimed conversion/export path; malformed, large, encrypted and unsupported file handling.
6. Signature Studio: typed/drawn signature, placement, export, encrypted PDF handling and password privacy.
7. Supporting workflows: Study Studio, PDF-to-Word, default output directory and Library import if present in release build.
8. Cross-module navigation, drafts/recovery, process interruption and offline behavior.

Mandatory engineering review:
- cancellation propagation, lifecycle cleanup, concurrency and serialization;
- file-size, parser, ZIP/XML, page, dimension, memory and time bounds;
- Keystore-backed protection of sensitive temporary/draft content;
- no plaintext sensitive document scratch copies in production paths;
- no sensitive data in logs, intents, saved state or notifications;
- no silent network transfer or cloud fallback;
- no source deletion/overwrite before successful output verification.

**Exit criteria:**
- Every release-scope workflow has implementation evidence and regression tests.
- No known critical/high data-loss, privacy, security or corruption defect remains unresolved.
- Unsupported inputs fail safely and user-facing capability limits are explicit.

### Phase 2 — Automated verification and supply-chain assurance
**Objective:** establish repeatable evidence for the exact integrated tree.

Required checks, as applicable to repository workflows:
- Gradle dependency lock and checksum verification;
- debug and unsigned release build;
- JVM unit tests and Android instrumentation tests;
- Android lint/static checks;
- emulator boot, install and launch smoke test;
- offline behavior checks and no-document-upload review;
- OSV dependency scan;
- GitHub Dependency Review actual job (not merely its conditional prerequisite guard);
- CycloneDX/SBOM generation and dependency/license review;
- secret and workflow-permission review;
- artifact checksum and source/build provenance verification.

Actions:
- Fix failures with regression tests; do not weaken tests or gates.
- Re-run CI after the final code and documentation changes.
- Confirm the successful run's PR head SHA exactly matches the final candidate SHA.
- Record each skipped check as skipped with reason and impact.
- Review third-party runtime dependencies and bundled asset/font notices; resolve or explicitly disposition release-runtime license uncertainties.

**Exit criteria:**
- All required exact-candidate checks pass.
- No stale earlier-SHA run is represented as current evidence.
- Dependency, license and SBOM coverage limitations are disclosed and acceptable under the project governance.
- `docs/VERIFICATION_LOG.md`, `docs/TRACEABILITY.md` and project status match the exact candidate.

### Phase 3 — Internal release candidate preparation
**Objective:** produce a controlled candidate for device acceptance, not public distribution.

Actions:
- Set candidate metadata to `1.0.0-rc.1` only after Phase 2 passes.
- Build a candidate artifact from the verified integrated source.
- Keep the candidate unsigned/debug-signed for testing only unless a separate approved test-signing procedure exists.
- Publish no candidate as a stable release and do not use a runner-generated debug certificate as evidence of production update compatibility.
- Record APK SHA-256, source SHA, workflow run, artifact ID, version and expiry.
- Prepare synthetic, non-sensitive test files and acceptance records.

**Exit criteria:**
- Candidate provenance is complete.
- The selected artifact comes from the latest successful exact-head CI run.
- Physical test instructions identify the exact build and never require uninstalling or clearing app data.

### Phase 4 — Physical-device acceptance and data-preservation validation
**Objective:** validate real Android behavior on both designated devices.

Target devices:
- Samsung Galaxy A07.
- Samsung Galaxy A33.

Run applicable test cases on both devices, including:
- install, launch, navigation, background/resume, activity recreation and process restart;
- SAF first-use prompts, file/folder selection, read/write grants, cancellation, revoked grants and reselection;
- import/open/save/export with representative providers and source-hash preservation;
- Docs/Slides create/edit/save/close/reopen;
- Scan capture, page ordering/removal, PDF creation and reopen;
- PDF rendering/navigation, supported processing and malformed/large/encrypted file behavior;
- Signature Studio placement/export/reopen and password-protected flows where claimed;
- supporting Study Studio, PDF-to-Word, default output directory and Library import if exposed;
- TalkBack, font/display scaling, keyboard, orientation, contrast, touch targets, themes and reduced motion;
- offline operation and no unexpected document-content transfer;
- provider failures, low storage, cancellation and recovery.

**Update-specific acceptance (ATP-041):**
- controlled in-place update without uninstall;
- stable release discovery, download byte progress, verify phase and ready/install handoff;
- wrong package, wrong signer, invalid checksum, downgrade and interrupted download rejection;
- Android installer cancellation and correct version re-read;
- reduced-motion behavior.

**Data-preservation acceptance (ATP-042):**
- hash synthetic SAF documents before and after in-place update;
- verify source bytes, names and locations unchanged;
- verify recent files, collections, starred state, settings, output-folder reference and encrypted recoverable drafts;
- test skipped-version upgrade and failure-injection paths;
- verify no user-data directory cleanup, uninstall or clear-data operation occurs.

Never use real private documents. Never uninstall FORMA or clear app data as part of update testing. If a signer mismatch occurs, stop and preserve the installed app. Record actual outcomes; do not mark unrun tests Pass.

**Exit criteria:**
- Required test cases pass on both devices or are explicitly blocked with a release decision.
- ATP-041 and ATP-042 are recorded with device, OS, candidate SHA, APK digest, provider, tester/date and defect references.
- No unresolved critical/high physical-device defect remains.

### Phase 5 — Production release preparation
**Objective:** establish a trustworthy, legally and operationally supportable public artifact.

Actions:
- Confirm distribution eligibility and applicable Android developer verification requirements for the Philippines at publication time.
- Resolve the zero-spending constraint before any paid registration or service. Do not incur a fee or submit identity documents without founder authorization.
- Establish production signing-key custody, offline/secure backup and recovery procedure outside source control. Do not generate, expose or commit private signing material.
- Verify application ID, versionCode monotonicity, signer continuity and package update compatibility.
- Build the production-signed APK from the exact approved source tag/commit using the controlled signing process.
- Verify APK package, version, signer, SHA-256 and reproducible provenance.
- Prepare final release notes, supported-format/capability matrix, installation/update instructions, known limitations, backup/recovery limitations, dependency/license notices and security contact.
- Finalize privacy policy only after founder approval of content, public hosting location and contact details. The current internal draft is not a published policy.
- Prepare GitHub Release title, description, APK, checksum and provenance links without publishing.

**Exit criteria:**
- Production signing and artifact verification are operational.
- Distribution and Android developer-verification route is resolved within the approved budget/identity constraints.
- Privacy policy/contact and release documentation are approved and publicly accessible where required.
- Final release package is complete and independently checked against the source commit.

### Phase 6 — Founder release review and publication
**Objective:** authorize and publish the first stable release.

Before requesting approval, provide Prince:
- exact source tag/commit and PR state;
- exact-head CI run and complete required check results;
- physical-device ATP-041/042 and module acceptance results;
- unresolved risks and known limitations;
- production APK SHA-256, signer/package/version checks and provenance;
- privacy policy, licence inventory, release notes and distribution readiness;
- explicit list of actions publication approval authorizes.

**Founder approval is mandatory.** Only after explicit approval:
1. perform the authorized final merge/release workflow;
2. create or confirm the approved `v1.0.0` tag on the exact approved commit;
3. publish the production-signed APK and checksum through GitHub Releases;
4. verify the public release page and downloadable artifact;
5. record publication URL, release timestamp, artifact digest, commit, workflow and post-publication smoke results.

No merge, tag, signing or publication is authorized by this roadmap.

### Phase 7 — Post-release stabilization
**Objective:** protect early users and establish a maintenance baseline.

Actions:
- Monitor only approved, privacy-respecting issue and security-report channels.
- Triage crash, data-loss, compatibility and update defects first.
- Prepare `1.0.1` for backward-compatible security/reliability fixes.
- Review first-release feedback without silently changing data policy or adding cloud telemetry.
- Track deferred features toward later releases, with new requirements/ADRs and explicit scope approval where needed.

## 5. Release gate register

| Gate | Required evidence | Current baseline / action |
|---|---|---|
| RG-01 Scope and capability truth | Founder scope and public claims match code | Docs/Slides depth and exact supporting workflows require founder decision/reconciliation |
| RG-02 Core workflows | End-to-end module acceptance | Integration code exists; physical acceptance outstanding |
| RG-03 Data preservation | Source hashes, safe save/update, migration tests | ATP-041/042 and failure-injection evidence outstanding |
| RG-04 Security/privacy | No unresolved critical/high risk; data-flow and storage review | Recent encrypted-temp hardening needs exact-head CI and device evidence |
| RG-05 Automated verification | Required checks pass on exact final SHA | Earlier CI runs are stale; refresh exact live head |
| RG-06 Supply chain | SBOM, dependency and licence review | Maintain current 297-component inventory and runtime license dispositions; confirm latest coverage |
| RG-07 Physical validation | Galaxy A07 and A33 acceptance | Not Run in recorded baseline; refresh records |
| RG-08 Accessibility/compatibility | Accessibility and Android/device evidence | Physical checks outstanding |
| RG-09 Production signing | Protected key custody and verified signed APK | Not established |
| RG-10 Distribution eligibility | Android developer verification / GitHub APK route resolved | Philippines rollout/eligibility and zero-spend constraint need confirmation |
| RG-11 Privacy and legal-facing docs | Approved, hosted privacy policy/contact and notices | Privacy policy remains draft/placeholders |
| RG-12 Release provenance | Tag, source SHA, CI, APK digest and signer match | No production artifact/tag exists |
| RG-13 Founder acceptance | Explicit release authorization | Not requested until all technical gates close |

## 6. Product and founder decisions — do not silently resolve

1. **Docs/Slides 1.0.0 suitability:** approve the current limited plain-text DOCX and text-outline/Markdown capability under the Docs and Slides names, or change the 1.0.0 scope/positioning. This affects module claims, release notes, acceptance and whether the modules are represented as core.
2. **Supporting modules:** confirm whether Study Studio, PDF-to-Word, Default Output Directory and Library import are included as visible 1.0.0 supporting capabilities or simply preserved but not promoted. Existing approved work must not be deleted either way.
3. **Distribution eligibility and cost:** confirm an acceptable path under the current zero-spending constraint if full Android developer verification or another registration becomes necessary. No paid account, fee or identity submission is authorized.
4. **Privacy policy/contact:** approve final policy wording and a public contact route before publication.
5. **Final release:** explicit approval after all evidence is presented.

## 7. Working priority order

P0 — release blockers:
- exact-head integrated CI and defect closure;
- source/document/data preservation and secure temporary storage;
- core module workflows and honest capability boundaries;
- ATP-041/042 on both devices;
- production signing and distribution route;
- privacy policy/contact and release provenance.

P1 — required quality closure:
- accessibility, provider compatibility, recovery and test-corpus coverage;
- complete dependency/license/SBOM review;
- release notes, known limitations and support/reporting guidance.

P2 — post-1.0.0 unless founder re-scopes:
- full DOCX/PPTX/ODF office-engine parity;
- advanced PDF editing/OCR;
- Image Studio and Vector Studio full editing;
- desktop platforms, cloud sync/collaboration and production AI runtime.

## 8. Evidence and change control

For every task, record requirement/test IDs, source commit, exact workflow run, device/OS where relevant, expected/actual outcome, status, defect links and residual risks. Update `docs/PROJECT_STATUS.md`, `docs/TASKS.md`, `docs/TRACEABILITY.md`, `docs/VERIFICATION_LOG.md` and `docs/PHYSICAL_DEVICE_TEST_PLAN.md` in the same coherent change batch when scope or evidence changes.

A later commit invalidates earlier exact-head CI as release evidence. A successful build does not prove physical compatibility or user acceptance. A checksum does not replace signer verification. Installer handoff does not prove data preservation.

**Release state at preparation:** Not released. This roadmap is planning guidance, not production authorization.
