# FORMA 1.0.0 — Complete Pre-Release Checklist

**Document ID:** FORMA-REL-CHK-001  
**Version:** 1.0  
**Prepared:** 2 January 2027  
**Status:** Engineering control document; checklist items are not presumed complete  
**Created:** Unknown — original repository creation timestamp not yet verified from history  
**Last modified:** 2027-01-02T20:31:00+08:00 (Asia/Manila)  
**Modification log:** 2027-01-02T20:31:00+08:00 — Adopted mandatory timestamp/change-log metadata; linked `docs/DOCUMENT_CONTROL_STANDARD.md`. Author: FORMA engineering assistant.  
**Canonical roadmap:** [ROADMAP_TO_FIRST_RELEASE_1.0.0.md](ROADMAP_TO_FIRST_RELEASE_1.0.0.md)  
**Working PR:** [#100](https://github.com/sudo-love-me/FORMA/pull/100)

> This GitHub document mirrors the founder-approved integrated checklist maintained in the FORMA Notion roadmap. It is an execution and evidence control, not release authorization. Recommendations are not product requirements unless separately approved.

## FORMA 1.0.0 — Complete Pre-Release Checklist (Integrated UX, Motion and Assurance Baseline)

**Document ID:** FORMA-REL-CHK-001
**Version:** 1.0 — integrated release-readiness checklist
**Prepared:** 2 January 2027
**Status:** Engineering control document; open items are not implied complete
**Authority:** Derived from the five official FORMA project sources, the founder-approved In-App Update Design, and the existing 1.0.0 execution roadmap. Recommendations are labelled as recommendations. Product decisions remain with the founder.

### How to use this checklist

This is the detailed execution and evidence checklist for the 1.0.0 release. It consolidates the approved update-screen motion design, purposeful micro-interactions, whole-app UI/UX verification, core workflows, security, data preservation, automated verification, physical-device validation, release packaging and founder acceptance.

For every item, record:

- **Status:** Not Started / In Progress / Implemented / Automated Verified / Physical Verified / Blocked / Deferred / Not Applicable. Use “Verified” only when the specified evidence exists.
- **Requirement/test link:** stable requirement ID, test ID, PR/commit and relevant ADR.
- **Evidence:** exact commit SHA, workflow/run URL, test output, device/OS, APK digest, expected and actual result.
- **Defect and residual risk:** what failed, user impact, mitigation, owner and retest result.
- **Decision authority:** engineering may resolve implementation details within approved requirements; founder approval is required for product scope, irreversible data policy, distribution, privacy publication and release authorization.

A checklist tick is not evidence by itself. A successful build is not a successful workflow. A CI result from an earlier SHA does not verify a later SHA. A UI animation is not correct merely because it moves: it must communicate truthful state and remain usable with reduced motion.

### A. Governance, baseline and configuration control

- [ ] **A-01 — Confirm authoritative baseline.** Reconcile the five official FORMA sources, current README, project status, roadmap, task register, traceability, ADRs, verification log, device test plan, privacy draft, dependency/licence review and release notes.
**How:** compare each controlled document against the current repository and open PR; record conflicts and the resolution source. Keep historical records where they explain prior decisions.
**Reminder / watch-outs:** Source 1 governs decision rights; Sources 2–5 govern product, engineering, security and assurance. Do not turn proposals or roadmap directions into accepted product requirements. Do not silently overwrite conflicting founder decisions.
**Evidence:** baseline reconciliation record, document versions, PR diff and exact head SHA.
- [ ] **A-02 — Confirm branch and PR discipline.** Work on the correct existing feature branch and PR; keep PR #100 open and draft while work remains.
**How:** inspect live base/head, changed files, reviews, comments and current workflow runs before edits; confirm every commit landed on the intended branch.
**Reminder / watch-outs:** Never modify `main`, merge, close the PR or mark it ready without explicit founder authorization. Never report a historical PR SHA as current without rechecking.
**Evidence:** PR URL, base/head SHA, commit list and current PR state.
- [ ] **A-03 — Freeze release candidate identity only after engineering closure.** Confirm application ID `org.forma.app`, versionName, monotonically increasing versionCode, package metadata and claimed module scope.
**How:** compare Gradle configuration, manifest, release workflow, updater validation and release documentation.
**Reminder / watch-outs:** Changing application ID or signing identity can break in-place updates and user data continuity. Do not improvise version policy or signing rotation.
**Evidence:** configuration review, package inspection and candidate commit.
- [ ] **A-04 — Maintain decision and change control.** Record material architecture, persistence, security, UI or release changes in the appropriate ADR/change record.
**How:** identify affected requirements, screens, data flows, modules, tests, privacy/accessibility and migration behavior before implementation.
**Reminder / watch-outs:** Do not create an ADR for trivial edits; do create one for material storage, signing, parser, network, engine or trust-boundary changes.
**Evidence:** accepted/proposed ADR status and linked implementation/tests.

### B. Product scope, capability truth and workflow acceptance

- [ ] **B-01 — Verify the approved 1.0.0 module scope.** Validate Files, Scan, PDF, Slides, Docs and Signature Studio as the recommended core release modules.
**How:** enumerate user-visible entry points and complete each documented workflow from launch to persisted output.
**Reminder / watch-outs:** Do not claim capabilities that are not implemented. Docs' current plain-text DOCX extraction/editing and new-copy output do not preserve original layout, tables, images, charts or advanced formatting. Slides currently supports text slide outlines and Markdown export; PPTX import/export is not available. Files uses scoped SAF access, not unrestricted filesystem access. Scan must not claim OCR without a verified OCR workflow. PDF is not a full PDF editor. Signature Studio creates a visual signature mark/image, not a certificate-backed digital signature or identity verification.
**Evidence:** workflow records, capability matrix, screenshots where useful, known-limitations text and founder scope decision.
- [ ] **B-02 — Verify Files and Library lifecycle.** Test import, browse, organize, recent files, stars, collections, supported-type routing, open/reopen, source selection and destination selection.
**How:** use synthetic files across supported SAF providers; verify copied bytes and destination; revoke/regrant access and restart the process.
**Reminder / watch-outs:** SAF URIs are not filesystem paths. A missing provider or revoked grant is not proof that a file was deleted. Browsing must not imply write access. Unsupported MIME types must fail clearly.
**Evidence:** provider/device matrix, URI-grant results, source/output hashes and recovery test IDs.
- [ ] **B-03 — Verify Docs.** Test create, edit, draft recovery, Save As, reopen, export and unsupported DOCX content handling.
**How:** use rights-cleared DOCX fixtures containing plain text plus tables, images, charts and formatting; compare input/output and verify disclosed fidelity limitations.
**Reminder / watch-outs:** Never overwrite the source by default. Do not claim full Word compatibility. Failed save must not clear the only recoverable draft.
**Evidence:** round-trip results, output validation, draft tests and documented limitations.
- [ ] **B-04 — Verify Slides.** Test new presentation, sample/template preview and use, text outline editing, Markdown export, save/reopen and cancellation.
**How:** confirm a sample is opened/copied without mutating the bundled original; test long text, empty slides and interrupted export.
**Reminder / watch-outs:** Do not claim PPTX import/export. Preserve the distinction between a sample template and an editable PowerPoint file.
**Evidence:** workflow records, source/sample integrity checks and output inspection.
- [ ] **B-05 — Verify Scan.** Test capture/import, page ordering, preview, remove/reorder, PDF generation, destination selection and recovery from cancellation.
**How:** test camera permission granted/denied/revoked, multi-page capture, rotation, low storage and provider failure.
**Reminder / watch-outs:** Never claim OCR unless independently implemented and verified. Preserve original image inputs; do not leave sensitive page images in shared or unmanaged temporary locations.
**Evidence:** camera/provider test results, PDF openability, page-count checks and temp-file review.
- [ ] **B-06 — Verify PDF.** Test supported open, page navigation, rendering bounds, selectable-text extraction where supported, encrypted PDF handling, signing where supported, export and failure recovery.
**How:** use valid, malformed, large, tall, encrypted, image-only and selectable-text synthetic fixtures; exercise wrong-password retry and encryption-preserving output.
**Reminder / watch-outs:** Do not call text extraction OCR. Do not claim a full PDF editing suite. Keep parsing off the main thread and within file/page/dimension/pixel bounds. Never report export success before output is committed and validated.
**Evidence:** corpus manifest, bounds tests, output reopen checks and device results.
- [ ] **B-07 — Verify Signature Studio.** Test typed/drawn signature creation, distinct font preview/export mapping, placement, resize/move, export and reopen.
**How:** compare on-screen preview to exported PDF and verify font licences/notices in source and packaged assets.
**Reminder / watch-outs:** Describe the result as a visual signature mark/image. Do not imply identity verification or cryptographic certificate signing.
**Evidence:** visual comparison, PDF placement test, licence inventory and user-facing wording.
- [ ] **B-08 — Verify supporting workflows without silently changing scope.** Review Study Studio, PDF-to-Word, Default FORMA Output Directory and Library import whenever they are exposed in the release build.
**How:** test entry point, permissions, output destination, successful completion, cancellation, restart and data preservation.
**Reminder / watch-outs:** Preserve existing work and approved behavior. Their presence does not automatically make them 1.0.0 marketing commitments. Do not remove or rename features to simplify release claims without founder approval.
**Evidence:** per-workflow acceptance records and a clear public-scope disposition.
- [ ] **B-09 — Verify cross-module handoffs.** Test opening a file from Library into the correct module, returning safely, saving to a user-selected destination and reopening the result.
**How:** test supported/unsupported MIME, missing association, duplicate names and provider permission loss.
**Reminder / watch-outs:** Keep one source of truth for document identity and state; do not create hidden duplicate or stale metadata.
**Evidence:** cross-module journey tests and source/output hashes.

### C. Whole-app UI, UX and purposeful micro-interactions

**Interaction principle:** each micro-interaction must answer a user question, confirm an action, expose a state transition, prevent an error or support recovery. Motion is functional feedback, not decoration. Use native Android/Compose conventions and the approved FORMA visual system. Do not copy another product's proprietary layouts or assets.

- [ ] **C-01 — Establish visual consistency.** Review typography, semantic colors, spacing, iconography, elevation, surfaces, component shapes, content density and hierarchy across every in-scope screen.
**How:** inventory screens and shared components; compare them against approved design tokens and Compose components; fix inconsistent one-off values at their source.
**Reminder / watch-outs:** Keep status distinguishable without color alone; preserve readable contrast and scalable text. Do not silently replace approved FORMA branding.
**Recommendation:** prefer a small reusable set of semantic tokens and components over screen-specific styling.
**Evidence:** screen inventory, visual review record and regression screenshots where useful.
- [ ] **C-02 — Verify navigation and spatial orientation.** Confirm primary destinations, selected navigation state, back-stack behavior, deep links/intents where supported, search, recents and safe return paths.
**How:** walk each screen from cold launch, nested navigation, activity recreation and process restart.
**Reminder / watch-outs:** Back must not unexpectedly discard edits. Avoid duplicate destinations and dead ends.
**Recommendation:** show clear titles and context on secondary screens; keep destructive navigation decisions explicit.
**Evidence:** navigation journey matrix and lifecycle test results.
- [ ] **C-03 — Button and press feedback.** Every actionable control must visibly acknowledge press, disabled, loading, success or failure state.
**How:** use consistent pressed/disabled treatment and bounded touch targets; disable duplicate submissions while an operation is active; restore controls on completion/failure.
**Reminder / watch-outs:** Do not make a button appear active when no action is possible. Do not use animation as a substitute for a result message. Avoid double-triggered imports, exports or transactions.
**Recommendation:** keep feedback brief and consistent; use haptics only where they materially improve confirmation and are not the only signal.
**Evidence:** interaction tests for enabled/disabled/loading/retry and duplicate-tap scenarios.
- [ ] **C-04 — Selection and navigation micro-interactions.** Selected tabs, files, cards, filters and list/grid modes must update clearly and predictably.
**How:** use restrained state transitions and persistent selection indicators; preserve scroll/selection when returning if the workflow expects it.
**Reminder / watch-outs:** Selection must not imply a destructive action or change file contents. State must remain perceivable with TalkBack and reduced motion.
**Evidence:** state restoration tests and accessibility review.
- [ ] **C-05 — Save, autosave and recovery feedback.** Show meaningful states such as saving, saved, unsaved changes, save failed and recovery available.
**How:** connect UI state to actual persistence completion, not merely a button press; expose retry or recovery path when safe.
**Reminder / watch-outs:** Never show “Saved” before the provider write/commit completes. Do not clear recovery data until verified persistence succeeds. Distinguish explicit discard from autosave/background flush.
**Recommendation:** show unobtrusive saved status near the document context, with an actionable error when save fails.
**Evidence:** persistence-state tests, provider failure injection and draft recovery tests.
- [ ] **C-06 — File import/export and permission interactions.** Explain why permission is needed at the point of action, invoke the system picker, show selected source/destination and report completion.
**How:** test denied, cancelled, partial, revoked and unavailable provider cases. Confirm that the user can retry or reselect without losing the original.
**Reminder / watch-outs:** Never claim permission before the system grants it. Do not request broad storage permission when SAF picker access is sufficient. Do not show a success toast for a cancelled picker.
**Evidence:** permission flow tests, provider matrix and source-preservation checks.
- [ ] **C-07 — Search, filters and empty states.** Provide clear focus, query, loading, no-results, invalid-query and recoverable-error states.
**How:** test empty, long, unicode, malformed and rapidly changed queries; debounce only where appropriate and cancel stale work.
**Reminder / watch-outs:** Do not make an empty result look like data loss. Do not block the main thread. Preserve user-entered query when a recoverable error occurs.
**Recommendation:** explain what the user can do next in empty states rather than showing a decorative blank panel.
**Evidence:** query boundary tests and UI-state coverage.
- [ ] **C-08 — Dialogs, confirmations and undo.** Confirm genuinely destructive or irreversible actions with clear consequence text; provide undo/recovery where practical.
**How:** enumerate delete, discard, overwrite, replace, reset and remove operations; define exact affected object and recovery behavior.
**Reminder / watch-outs:** Do not over-confirm harmless actions. Never use vague labels such as “Proceed” when the effect is destructive. No silent overwrite or deletion.
**Recommendation:** prefer reversible actions and safe-save/Save As over destructive in-place replacement.
**Evidence:** action inventory, confirmation tests and recovery evidence.
- [ ] **C-09 — Loading, progress and completion states.** Each long-running task must expose real progress when measurable, otherwise a truthful indeterminate state, plus cancellation and failure handling where supported.
**How:** tie determinate progress to actual bytes/items/pages completed; distinguish queued, active, verifying, complete and failed states.
**Reminder / watch-outs:** No fabricated percentage, no progress beyond 100%, no frozen spinner without timeout/error path, and no “complete” before durable output verification.
**Evidence:** progress-source review, cancellation tests and failure-state tests.
- [ ] **C-10 — Motion budget and reduced motion.** Review all transitions, shimmer, spring, morph, parallax, pulsing and animated illustrations.
**How:** use motion only to communicate hierarchy, continuity, progress or causality; respect Android system animator/reduced-motion setting. Test enabled and disabled states.
**Reminder / watch-outs:** Motion must not delay task completion, obscure content, trigger discomfort or be the only way to perceive state. Avoid unnecessary 3D/liquid-wave effects.
**Recommendation:** prefer short, restrained transitions; remove decorative motion first when reduced motion is active.
**Evidence:** motion inventory, reduced-motion tests and physical-device review.
- [ ] **C-11 — Accessibility and input parity.** Verify meaningful labels/roles, state announcements, logical focus, keyboard navigation, touch target size, contrast, font scaling and screen-reader operation.
**How:** test TalkBack, system font sizes, display scaling, hardware/software keyboard, switch/focus traversal where available and landscape/compact windows.
**Reminder / watch-outs:** State must not be conveyed by color alone. Decorative animation should not flood accessibility announcements.
**Evidence:** manual accessibility checklist, automated semantics checks and device observations.
- [ ] **C-12 — Responsiveness and performance.** Verify compact/expanded layouts, orientation, window resizing where supported, long content, low-memory behavior, startup and interaction responsiveness.
**How:** profile representative screens and heavy document operations; ensure parsing/rendering does not block UI; bound images, lists and caches.
**Reminder / watch-outs:** Do not define unsupported device guarantees. Avoid expensive recomposition, unbounded bitmap retention and unnecessary background work.
**Evidence:** performance traces, device/API matrix and stress test results.

### D. Approved App Update Screen — animation and interaction acceptance

**This section preserves the founder-approved update-screen design.** The standalone [Official In-App Update Design](https://app.notion.com/p/449a0f2f86c281ec9a6cfe7fa3c64614) remains the detailed updater/security specification; this checklist makes its motion and micro-interaction acceptance part of the overall 1.0.0 release gate.

- [ ] **D-01 — Approved placement and information hierarchy.** “Check for Updates” appears immediately above “About FORMA” in Settings.
**How:** verify ordering, discoverability, current installed version/versionCode, latest stable version, last-checked time and current state.
**Reminder / watch-outs:** Do not open a browser for release lookup, notes or download. Android's system installer is the only external UI needed for final confirmation.
**Evidence:** UI test and device observation.
- [ ] **D-02 — Stable release discovery and changelog truth.** Show only the latest published stable release; exclude drafts and prereleases for ordinary users. Display publisher-supplied What's New, What's Current and What's Fixed sections when supplied.
**How:** validate JSON/schema/size/redirects and numeric versionCode ordering; render release notes as untrusted plain text.
**Reminder / watch-outs:** Never invent release-note content, parse untrusted changelog markup as active UI or compare versionName lexicographically.
**Evidence:** parser tests for malformed/oversized metadata, draft/prerelease exclusion, version rollback and changelog rendering.
- [ ] **D-03 — Manual and automatic check micro-interactions.** Manual check is always available; automatic checks are ON by default and can be disabled.
**How:** animate the manual action into a checking state, prevent duplicate requests, display up-to-date/update-available/error outcome and persist the non-sensitive preference. Automatic checks are opportunistic on screen entry after the defined interval, not an always-on background service.
**Reminder / watch-outs:** OFF must stop automatic network checks but must not disable manual checks. Network errors must not block local files or offline work.
**Evidence:** settings persistence tests, request-count tests and offline tests.
- [ ] **D-04 — Download phase: truthful determinate progress.**
**How:** stream the APK to bounded app-private temporary cache and calculate progress from actual received bytes divided by validated total bytes. Smooth visual interpolation only between real callbacks; keep underlying progress tied to bytes. Display received/total size when useful.
**Reminder / watch-outs:** Never invent progress, advance while stalled, exceed 100%, or treat a partial file as installable. Provide cancellation and a recoverable retry. Bound total size, buffers, timeouts and redirects.
**Recommendation:** keep the bar visually calm and legible; avoid distracting shimmer and excessive bounce.
**Evidence:** byte-count tests, stalled/interrupted download tests, cancellation, low-storage and partial-file tests.
- [ ] **D-05 — Verify phase: explicit, honest verification state.**
**How:** transition to a visually distinct Verify segment only after download completion. Run SHA-256, APK parse, exact package ID `org.forma.app`, strictly increasing versionCode and signing-certificate continuity checks.
**Reminder / watch-outs:** Do not display a fabricated verification percentage. Do not mark the phase complete until every required check passes. A checksum is not a substitute for signer continuity. Fail closed on missing metadata, mismatch, malformed APK, rollback or invalid package.
**Evidence:** positive and negative digest/package/version/signer tests and phase-state tests.
- [ ] **D-06 — Ready phase and Android installer handoff.**
**How:** show Ready to install only after all checks pass; expose an explicit Install/Update Now action and hand the verified APK to Android using a scoped FileProvider content URI.
**Reminder / watch-outs:** Android owns real installation progress and final confirmation. FORMA must not simulate installer progress or claim success before re-reading installed package/version after return. If permission is disabled, explain and open Android's per-source installation permission screen, not a browser.
**Evidence:** FileProvider URI tests, permission denied/recovery, installer cancel/return and installed-version refresh.
- [ ] **D-07 — Phase transitions and visual continuity.**
**How:** represent Download → Verify → Ready as three discrete phases with clear active/completed/failed styling and status text. Animate only the transition between real states.
**Reminder / watch-outs:** Do not imply verification is download progress. Do not jump to Ready after a network callback or merely because the file exists. Do not retain stale “complete” state after retry.
**Recommendation:** use restrained segment fill/state change and subtle transition timing; prioritize clear status over ornamental effects.
**Evidence:** deterministic state-machine tests and visual review across slow/fast/failing paths.
- [ ] **D-08 — Reduced motion and assistive technology.**
**How:** when Android animator/reduced-motion setting is disabled, remove easing/interpolated movement, shimmer, spring, morph and indeterminate spinner motion; use static phase/status changes. Provide accessible labels and meaningful status announcements.
**Reminder / watch-outs:** Do not remove essential state information with the animation. Avoid announcing every byte update to TalkBack; announce meaningful phase/state changes.
**Evidence:** automated setting/state tests plus manual TalkBack and physical-device checks.
- [ ] **D-09 — Error, retry and interruption behavior.**
**How:** identify the failed phase, show a concise safe reason and a retry path; make partial APKs non-installable; clean only updater-owned temporary files after confirming they are not needed for safe resume.
**Reminder / watch-outs:** Do not clear user documents, preferences, drafts or app data. Installer cancellation leaves the old app installed. A signer mismatch means stop; never advise uninstall.
**Evidence:** network interruption, process death, storage failure, checksum mismatch, permission denial and installer-cancel tests.
- [ ] **D-10 — Update data-preservation acceptance.**
**How:** perform controlled in-place same-signer upgrade and skipped-version upgrade; compare synthetic SAF file size/SHA-256 before and after; verify recent files, collections, stars, settings, output-folder reference and encrypted drafts.
**Reminder / watch-outs:** Never uninstall FORMA or clear app data during update testing. App ID and signing identity must remain compatible; versionCode must increase. Do not claim that cache cleanup is user-data cleanup.
**Evidence:** ATP-041 and ATP-042 complete on Samsung Galaxy A07 and A33, with exact app build, OS, APK digest, provider, commit SHA and test result.

### E. Data integrity, storage, migration and recovery

- [ ] **E-01 — Source preservation.** Every open/edit/convert/export workflow preserves the original until a separate output is fully written and verified, unless an explicitly approved workflow says otherwise.
**How:** record source hash/size; write to a temporary or new destination; close provider stream; read back and validate; only then report success.
**Reminder / watch-outs:** Cancellation, provider failure, process death and low storage must not truncate the source.
**Evidence:** before/after hashes and failure-injection tests.
- [ ] **E-02 — Migration safety.** Validate old data, write a separate replacement, commit, read back, decrypt/authenticate/parse and verify before removing the old source.
**How:** test encryption failure, preference commit failure, read-back failure, corrupted ciphertext, skipped versions and concurrent save/migration/clear.
**Reminder / watch-outs:** Never overwrite unreadable encrypted state with defaults or stale plaintext. A transient Keystore failure is not proof that data is empty. Do not claim secure deletion.
**Evidence:** migration tests, failure injection and retained-source assertions.
- [ ] **E-03 — Sensitive storage and key custody.** Review all credentials, tokens, sensitive metadata, drafts and temporary data.
**How:** inventory data classification, storage location, encryption, key alias/purpose/AAD, backup behavior, access boundary and retention. Verify Keystore-backed protection for sensitive data and no plaintext fallback.
**Reminder / watch-outs:** Do not put secrets in source, logs, ordinary preferences or public build config. Keep non-sensitive preferences distinct from sensitive payloads.
**Evidence:** storage audit, code references, tests and threat-model update.
- [ ] **E-04 — Temporary files and cache.** Inventory every cache/temp file and its lifecycle.
**How:** define owner, sensitivity, maximum size, retention, cancellation/process-death behavior and cleanup trigger; ensure durable user work is not stored only in cache.
**Reminder / watch-outs:** Cache cleanup may delete only updater/operation-owned temporary artifacts. Do not make unverifiable secure-deletion claims.
**Evidence:** temp-file inventory and lifecycle/failure tests.
- [ ] **E-05 — Backup and restore disclosure.** Document current `allowBackup=false` implications and actual scope of Manual Backup & Restore.
**How:** explain that in-place compatible updates normally preserve app data, but uninstall, clear-data, device loss or replacement do not promise restoration of all app-private state; explain Library backup scope.
**Reminder / watch-outs:** Do not tell users to uninstall to fix an update. Do not enable Android Auto Backup without a designed restore path for Keystore ciphertext and SAF grants.
**Evidence:** user-facing help/release notes and policy review.
- [ ] **E-06 — Recovery behavior.** Test process death, force-stop, app backgrounding, device restart, provider outage, permission revocation, low storage and interrupted writes.
**How:** inject failures at each durable-write boundary and verify recoverable state.
**Reminder / watch-outs:** Preserve the newest valid draft; avoid races between autosave, manual save, discard and migration.
**Evidence:** failure matrix and recovery test logs.

### F. Security, privacy and threat-model closure

- [ ] **F-01 — Untrusted input and parser boundaries.** Treat imported files, provider metadata, URIs, MIME types, filenames, release metadata and document content as untrusted.
**How:** validate scheme/authority/path/length/encoding/type; enforce file/page/entry/expanded-size/CPU/memory bounds; parse off the main thread; reject ambiguous/malformed structures.
**Reminder / watch-outs:** Extension alone is not proof of file type. Avoid path traversal, decompression bombs, integer overflow, formula injection and uncontrolled rendering.
**Evidence:** hostile corpus, boundary tests, static review and threat register updates.
- [ ] **F-02 — Privacy and network behavior.** Confirm local workflows do not silently upload documents, extracted text, metadata or personal data.
**How:** inspect network call graph, permissions and dependencies; test representative workflows with network monitoring/disabled network.
**Reminder / watch-outs:** No production cloud processing, sync, analytics or AI runtime is approved by the current baseline. Do not silently fall back to cloud.
**Evidence:** network review, test logs and data-flow diagram.
- [ ] **F-03 — Secrets, logs and diagnostics.** Review source, Gradle, CI, crash paths and logs for secrets/PII/document content.
**How:** use structured non-PII event categories; redact provider paths and identifiers where they may be personal; scan repository and workflow artifacts.
**Reminder / watch-outs:** Never log credentials, tokens, keys, passwords, document content, extracted text or financial/personal data.
**Evidence:** secret scan, log review and negative tests.
- [ ] **F-04 — Permissions and least privilege.** Confirm each Android permission is necessary, explained and requested at the relevant point of action.
**How:** map permissions to user-visible features and test denied/revoked flows.
**Reminder / watch-outs:** Prefer SAF-scoped grants. Do not imply permission has been granted before the platform confirms it.
**Evidence:** manifest review and permission tests.
- [ ] **F-05 — Dependency and build supply chain.** Review direct/transitive dependencies, Gradle plugins, GitHub Actions, licences, vulnerabilities and SBOM coverage.
**How:** lock and checksum dependencies; pin actions immutably; run OSV and actual Dependency Review where prerequisites permit; generate SBOM; document unresolved metadata and excluded scopes.
**Reminder / watch-outs:** A lockfile-only scan is not a complete resolved dependency graph. Skipped checks are not passes. Licence inventory is not a legal opinion.
**Evidence:** exact-head scan results, SBOM, licence notices and documented coverage gaps.
- [ ] **F-06 — CI/PR trust boundary.** Inspect workflow permissions, secrets exposure, fork/PR behavior, artifact upload and branch rules.
**How:** enforce least privilege/read-only defaults, avoid production secrets in untrusted jobs and check required status contexts.
**Reminder / watch-outs:** Do not expose signing credentials to PR workflows. Recheck repository rulesets live.
**Evidence:** workflow review and ruleset/status-check evidence.
- [ ] **F-07 — Threat-model and residual-risk review.** Revisit assets, actors, trust boundaries, entry points, abuse cases, mitigations and residual risks.
**How:** cover imported files, SAF providers, save/export, local state, network, dependencies, CI and release signing.
**Reminder / watch-outs:** Do not claim penetration testing, external audit, certification or complete encryption-at-rest assurance unless independently evidenced. Critical/high data-loss, privacy or security defects block release.
**Evidence:** updated threat register and explicit residual-risk disposition.

### G. Automated verification, build and evidence

- [ ] **G-01 — Static analysis and formatting.** Run all required lint/static checks on the exact candidate.
**How:** use repository-defined tasks; review warnings and suppressions rather than hiding defects.
**Reminder / watch-outs:** A green lint job does not prove runtime correctness or accessibility.
**Evidence:** workflow URL, SHA and logs.
- [ ] **G-02 — Unit tests.** Cover parsing, version comparison, calculations, state transitions, validation, encryption wrappers, migration policy and error paths.
**How:** include normal, malformed, boundary, overflow, cancellation and failure cases.
**Reminder / watch-outs:** Tests must assert fail-closed behavior and preservation of old data. Do not weaken tests to pass CI.
**Evidence:** test report tied to exact SHA.
- [ ] **G-03 — Integration and instrumentation tests.** Cover SAF/provider boundaries, file operations, drafts, update handoff, Compose UI and module routing.
**How:** use synthetic fixtures and controlled provider doubles; add failure injection for Keystore/SharedPreferences where required.
**Reminder / watch-outs:** Emulator success does not replace OEM/physical-device tests.
**Evidence:** named test results, emulator/API and SHA.
- [ ] **G-04 — Build verification.** Verify debug and unsigned release builds; inspect package identity and generated APK metadata.
**How:** run clean reproducible repository build tasks and install/launch candidate artifact in emulator.
**Reminder / watch-outs:** Unsigned/debug artifacts are not production release artifacts and cannot establish production signer continuity.
**Evidence:** artifact ID, SHA-256, build environment and workflow.
- [ ] **G-05 — Exact-head CI.** Ensure every required check passed on the exact final candidate commit.
**How:** record candidate SHA, workflow run SHA and artifact provenance; rerun after any subsequent commit that changes candidate content.
**Reminder / watch-outs:** Earlier/superseded CI, cancelled jobs, skipped jobs and partial workflow success do not count as exact-head pass.
**Evidence:** latest successful run URL and matching SHA.
- [ ] **G-06 — Test data governance.** Maintain a representative corpus of valid, malformed, large and edge-case documents with redistribution rights.
**How:** record fixture provenance, licence, expected behavior and hashes.
**Reminder / watch-outs:** Do not use private user documents or credentials in tests, logs or CI artifacts.
**Evidence:** corpus manifest and fixture review.
- [ ] **G-07 — Verification log and traceability.** Update `docs/VERIFICATION_LOG.md`, `docs/TRACEABILITY.md`, physical test plan and project status.
**How:** link each approved requirement to implementation, tests, commit and acceptance result.
**Reminder / watch-outs:** Keep requirement IDs stable. “Implemented” is not “Verified”; “Not Run” is not “Pass”.
**Evidence:** updated controlled docs and exact PR diff.

### H. Physical-device, accessibility and compatibility validation

- [ ] **H-01 — Samsung Galaxy A07.** Run the approved physical-device test suite on the named device and exact Android version.
**How:** install the exact internal RC artifact, record app version/commit/APK digest, and execute relevant workflows.
**Reminder / watch-outs:** Do not substitute emulator results. Preserve test data and do not uninstall/clear app data during update acceptance.
**Evidence:** completed device record and defects.
- [ ] **H-02 — Samsung Galaxy A33.** Repeat the same suite independently on the named device and exact Android version.
**How:** do not infer equivalence from A07; capture device-specific provider, keyboard, animation and performance behavior.
**Reminder / watch-outs:** Record any OEM-specific differences and do not generalize beyond tested devices/API range.
**Evidence:** completed device record and defects.
- [ ] **H-03 — Required physical workflow coverage.** Validate launch/navigation, lifecycle, SAF permission/reselection, import/open/save/export, Docs/Slides, Scan, PDF, Signature Studio and supporting exposed workflows.
**How:** follow test plan with synthetic fixtures and exact expected results.
**Reminder / watch-outs:** Capture evidence only where useful; no need for screenshots for invisible failures where logs/test records provide better proof.
**Evidence:** test IDs, steps, actual results and exact build.
- [ ] **H-04 — Physical accessibility and motion.** Test TalkBack, font/display scaling, contrast, touch targets, keyboard, focus order, orientation and reduced motion.
**How:** inspect both normal and reduced-motion update animation and common micro-interactions.
**Reminder / watch-outs:** Automated accessibility checks are insufficient.
**Evidence:** manual checklist and issue log.
- [ ] **H-05 — Physical failure/recovery.** Test provider loss, permission revocation, network interruption, low storage, process death and installer cancellation.
**How:** perform controlled, reversible scenarios and verify original data remains intact.
**Reminder / watch-outs:** Never simulate destructive storage failure on irreplaceable user data.
**Evidence:** recovery results and hashes.

### I. Release engineering, signing, distribution and legal readiness

- [ ] **I-01 — Production signing custody.** Establish a protected production signing identity and recovery/custody process outside source control.
**How:** define authorized custodian, secure storage, backup/recovery and incident procedure before generating or using the key.
**Reminder / watch-outs:** Do not create or expose production signing credentials during ordinary PR CI. Do not commit keystores/passwords.
**Evidence:** documented custody control without disclosing secret material.
- [ ] **I-02 — Production-signed artifact.** Build the APK from the exact approved source tag/commit and verify package, version, signer, digest and provenance.
**How:** compare artifact metadata against release manifest and updater acceptance requirements.
**Reminder / watch-outs:** Debug-signed artifacts are test-only. Signing-key rotation is unsupported by current updater policy and needs separate design and approval.
**Evidence:** production APK digest, signer fingerprint, source SHA and build record.
- [ ] **I-03 — Distribution eligibility and zero-spend check.** Reconfirm Android developer verification and GitHub APK distribution eligibility for the Philippines at publication time.
**How:** use current official policy sources and record date, region, requirements and costs.
**Reminder / watch-outs:** No fees, identity submissions, registration or paid services without founder approval. Do not assume the distribution route remains exempt or unchanged.
**Evidence:** dated policy review and selected route.
- [ ] **I-04 — Release notes and install/update instructions.** Prepare accurate changes, supported capabilities, limitations, known issues, installation/update steps and recovery guidance.
**How:** derive notes from merged commits and verified behavior only.
**Reminder / watch-outs:** Do not claim unverified functionality, OCR, full office-format fidelity, cryptographic signatures or complete backup.
**Evidence:** final release-note draft and capability review.
- [ ] **I-05 — Privacy policy and public contact.** Finalize and publish the approved privacy policy and monitored contact route.
**How:** reconcile actual data collection, permissions, network behavior, retention, third-party dependencies and user rights with implementation.
**Reminder / watch-outs:** Current internal draft/placeholders are not a published policy. Founder approval is required for final wording and public contact.
**Evidence:** approved public URL, publication date and content-to-code review.
- [ ] **I-06 — Licensing and notices.** Ensure required open-source, font, icon and asset notices are present in source and release package.
**How:** reconcile SBOM/dependency inventory with bundled assets and redistribution terms.
**Reminder / watch-outs:** Do not treat missing metadata as permission to redistribute. Record manual licence verification.
**Evidence:** final notices and licence review.
- [ ] **I-07 — Provenance and rollback/recovery.** Record tag, commit SHA, CI run, build environment, artifact ID, APK SHA-256, signer and release notes.
**How:** produce a release manifest and confirm published artifact matches the verified candidate. Document response to a bad release and safe maintenance update path.
**Reminder / watch-outs:** Do not promise downgrade if versionCode/signer policy prevents it. Never tell users to uninstall as an updater recovery path.
**Evidence:** provenance manifest and recovery runbook.

### J. Final release review and post-release controls

- [ ] **J-01 — Close all release-blocking defects.** Review all open P0/P1 and critical/high defects affecting data integrity, security, privacy, crashes or core workflows.
**How:** classify severity and user impact; require fix plus regression evidence or a formally documented founder disposition where governance permits.
**Reminder / watch-outs:** Do not hide, relabel or defer a critical/high issue merely to meet a target date.
**Evidence:** defect register and closure links.
- [ ] **J-02 — Reconcile release gates.** Confirm RG-01 through RG-15 have evidence or an explicitly approved disposition.
**How:** review scope, core workflows, data, security, CI, supply chain, devices, signing, distribution, privacy, provenance, founder acceptance, UX quality and motion acceptance.
**Reminder / watch-outs:** A roadmap checkbox is not acceptance evidence. Do not mark a gate passed while its required physical test is Not Run.
**Evidence:** gate register with linked evidence and status.
- [ ] **J-03 — Founder review package.** Present exact candidate commit/tag, CI, device results, unresolved risks, APK digest/signer, provenance, release notes, privacy and distribution readiness.
**How:** provide concise decision brief with evidence links and explicit known limitations.
**Reminder / watch-outs:** Founder approval is not implied by technical readiness. No merge, tag, signing, publication or distribution action is authorized by this checklist.
**Evidence:** founder review record and explicit decision.
- [ ] **J-04 — Post-release monitoring and maintenance.** Prepare a lightweight process for issue intake, triage, privacy-safe diagnostics, security response and maintenance releases.
**How:** prioritize data-loss, security, crash and compatibility reports; link fixes to regressions and exact release artifacts.
**Reminder / watch-outs:** Do not collect unnecessary analytics or document contents.
**Recommendation:** use 1.0.1 for backward-compatible maintenance fixes; keep new feature expansion separate unless founder approves scope change.
**Evidence:** support/contact route, triage procedure and release record.

### K. Release gate register — detailed acceptance definition

| Gate | Required evidence to pass | Common false positive / watch-out |
| --- | --- | --- |
| RG-01 Scope and capability truth | Founder-approved scope; public claims match verified behavior and limitations | Prototype or roadmap item described as complete |
| RG-02 Core workflows | End-to-end workflow evidence for every in-scope module | Unit tests only; no user-task validation |
| RG-03 Data preservation | ATP-041/042, hashes, migration/failure-injection evidence | Installer handoff or successful build mistaken for preservation |
| RG-04 Security and privacy | Current threat review; no unresolved critical/high issue; storage/network/log review | Selected encrypted paths generalized to whole-app assurance |
| RG-05 Exact-head CI | All required checks pass on exact candidate SHA | Earlier SHA, skipped or cancelled jobs counted as pass |
| RG-06 Supply chain | SBOM, dependency/licence/vulnerability review with scope caveats | Lockfile scan described as complete dependency coverage |
| RG-07 Physical devices | Required Galaxy A07 and A33 test evidence | Emulator or one-device result generalized to both |
| RG-08 Signing | Protected production identity and verified production-signed APK | Debug signing or unprotected key |
| RG-09 Distribution | Dated Philippines eligibility/cost review and approved route | Outdated policy assumptions or unapproved spend |
| RG-10 Privacy | Approved published policy and monitored public contact | Internal draft/placeholders |
| RG-11 Provenance | Tag, SHA, workflow, artifact digest and signer reconcile | Artifact cannot be tied to source commit |
| RG-12 Founder acceptance | Explicit founder authorization after evidence review | Silence or technical readiness treated as approval |
| RG-13 Recovery and known limitations | Accurate release notes, backup/uninstall/update limitations and recovery guidance | Unsupported compatibility or backup promises |
| RG-14 UI/UX quality and consistency | Screen inventory; visual, navigation, interaction, accessibility, responsiveness, performance and error-state review | Attractive screenshots but dead controls or inaccessible state |
| RG-15 Animation and motion verification | Approved updater phases and purposeful micro-interactions tested with reduced motion and interruption paths | Decorative motion, fake progress or animation-only status |

### L. Evidence record template

For every test/check, retain:

| Field | Required value |
| --- | --- |
| Test / requirement ID | Stable ID (for example UPDATE-003, DATA-002, ATP-041) |
| Preconditions and fixture | Synthetic fixture identifier, size/hash, provider and permissions |
| Steps | Reproducible ordered steps |
| Expected result | Observable, measurable result |
| Actual result | What happened, including error category |
| Status | Pass / Fail / Blocked / Not Run |
| Build identity | App version, versionCode, exact commit SHA and APK digest |
| Environment | Device/emulator, Android/API, provider, settings and network state |
| Evidence | Workflow URL, log/report location, screenshot/video only when useful |
| Tester/date | Actual tester and date |
| Defect/residual risk | Issue ID, severity, mitigation and retest evidence |

### M. Engineering recommendations and reminders

1. **Treat the checklist as a release-control instrument, not a progress scoreboard.** Evidence quality matters more than the number of checked boxes.
2. **Make data integrity the dominant failure priority.** A blocked update is acceptable; a corrupted or silently lost user document is not.
3. **Prefer state-driven UI over animation-driven UI.** Derive visual state from real operation state; animation must never be the source of truth.
4. **Keep micro-interactions consistent and purposeful.** Reuse a small interaction vocabulary for pressed, selected, loading, success, warning, error and recovery states.
5. **Test negative paths deliberately.** Permission denial, cancellation, process death, low storage, provider errors, malformed files, corrupted ciphertext and network interruption are first-class scenarios.
6. **Keep user agency explicit.** Ask before destructive actions, explain permission purpose, preserve source files and keep manual update checks available.
7. **Do not overstate assurance.** “NASA-grade documentation” here means rigorous traceability, explicit assumptions, measurable acceptance and auditable evidence; it does not mean NASA certification or compliance.
8. **Do not silently expand product scope.** Recommendations in this document are engineering recommendations unless separately approved as product requirements.
9. **Revalidate every current status against live GitHub.** The historical status snapshot and workflow IDs in earlier documents are not substitutes for current exact-head evidence.
10. **No release is authorized by this checklist.** Publication remains gated on all evidence and explicit founder approval.

### N. Source and decision traceability

- FORMA Source 1 — Governance, Decision Rights and AI-Assisted Development: authority, founder/engineering decision boundary, GitHub workflow and reporting.
- FORMA Source 2 — Product Vision, Scope, Roadmap and Requirements: product promise, scope, module requirements, capability limits and open founder approvals.
- FORMA Source 3 — Master Design, Architecture and Engineering Standard: UX, navigation, visual system, accessibility, architecture, reliability, change control and release engineering.
- FORMA Source 4 — Security, Privacy, Data Protection and Threat Model: assets, trust boundaries, untrusted inputs, storage, network, logging, supply chain and threat scenarios.
- FORMA Source 5 — Quality, Verification, Traceability and Project Status: test levels, workflow coverage, evidence semantics, release exit criteria and current assurance gaps.
- Founder-approved standalone design: [FORMA — Official In-App Update Design](https://app.notion.com/p/449a0f2f86c281ec9a6cfe7fa3c64614).
- Working engineering PR: [FORMA PR #100](https://github.com/sudo-love-me/FORMA/pull/100).

**Status discipline:** this integrated checklist records what must be done and how it will be verified. It does not assert that any newly listed item has been implemented or passed. Update status only from current repository and test evidence.

## Change control and evidence

Keep this checklist aligned with the Notion roadmap and the five official FORMA project sources. Every status change must identify the exact source commit, test/workflow evidence, device/OS where applicable, and residual risk. Do not convert an implementation claim into a verification claim.

No checklist item authorizes merging PR #100, changing `main`, creating production signing credentials, spending money, registering a distribution account, tagging, signing or publishing a release.
