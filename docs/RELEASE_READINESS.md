# FORMA first-release readiness

**Status date:** 2 January 2027  
**Status:** Internal engineering checklist; not an approved release decision, release policy, or release record.  
**Authority:** The founder retains all product-scope, distribution, merge and production-release decisions.

## Release objective

Prepare a defensible first Android release of FORMA without silently promoting incomplete modules, experimental prototypes or unverified workflows into production claims. The current work is a development candidate only. This checklist does not authorize a merge, signing operation, store submission, public release or spending.

The founder has directed that engineering and documentation work continue autonomously, then physical-device acceptance on the Samsung Galaxy A07 and Galaxy A33 be completed, and only after those tests and all other release gates are complete should production-release approval be requested. The eventual release-approval request must be explicit and presented in bold.

## Current technical baseline

- Main baseline: `5698ee5e7cc099a26d50c661311099b81432956f`.
- Combined integration candidate: draft PR #100, branch `integration/forma-pre-device-2027-01-02`. Always obtain the current head SHA and exact-head workflow result from GitHub; earlier successful runs do not validate later commits.
- PR #100 integrates the current Study, local-inference prototype, Motion, SAF/default-output, Library import and AI Home pilot work. The local inference prototype is a separate experimental Android application, not a production feature of the regular FORMA app.
- **Verified application-code head:** `278ac3bd8eb52c0e7ad84a4d8b414f69f872d91a`; exact-head Android CI [run #2095](https://github.com/sudo-love-me/FORMA/actions/runs/53269849597) passed. PR #97 docs-inclusive head `1a330b707c81ba8dce1fa255ec3f364f313416f9` passed run #2085.
- The application module currently declares application ID `org.forma.app`, minSdk 26, targetSdk 36, versionCode 1 and versionName `0.1.0`. These are current development values, not an approved production version identity.
- The regular FORMA app does not declare Android INTERNET permission. The isolated You.com synthetic retrieval POC is developer tooling only and is not an end-user or Android network integration.
- Current CI debug artifact is `forma-debug-apk` ID `18454741294`, ZIP SHA-256 `953329a25c5c0d6257c69ac974d125f74c2279a2f0ecd9f63d636c0c64b12c08`; regular app APK SHA-256 `760cb9052272382b857c3ad212b2b8d9afa39e292d3ff9fbdf5e0b21be8ee061`. It expires 16 January 2027. The regular app unsigned release variant and release lint passed CI, but no production signing key, protected signing workflow or official production release exists.

## Gate 1 — Product scope and honest claims

**Status: Founder decision pending; engineering must not decide silently.**

Before release packaging, define the exact v1 workflows and the modules that will be visible in the production build. Current implementation evidence does not establish complete office-suite parity.

| Module | Current candidate capability | Release claim boundary |
|---|---|---|
| Docs | Local text and selected DOCX workflows | Do not claim complete DOCX compatibility or full Word parity. |
| Sheets | Workbook editor, bounded formula engine, XLSX import/export foundation and encrypted recovery | Do not claim full Excel feature or fidelity parity; unsupported OOXML features may be rejected. |
| Slides | Presentation editor, templates and recovery foundation | Do not claim full PPTX fidelity or PowerPoint parity without corpus evidence. |
| PDF | Bounded reader and selected conversion, annotation and signing workflows | Do not claim a complete professional PDF editor, OCR, or every PDF permission/encryption combination. |
| Scan | CameraX multi-page scan producing image-based PDFs | Do not claim OCR or automatic edge correction. |
| Files | SAF file selection/import destination-copy, scoped folder browsing, media gallery and optional Device Storage browsing | Provider compatibility and All files access distribution policy need review. |
| Signature Studio | Visual signature creation/placement and supported password-protected PDF signing | A drawn/typed visual signature is not a cryptographic certificate-backed digital signature. |
| Study | Offline/manual learning workflows and guided path | Do not claim AI-generated study content. |
| AI Home | Pilot shell and local context routing | Generation is disabled; no production AI runtime or cloud inference is included. |
| Local AI Prototype | Separate experimental app used for runtime evaluation | Exclude from regular FORMA production feature claims unless separately approved and independently release-qualified. |
| Image Studio | Image preview workflows | Full raster editing is not established. |
| Vector Studio | Roadmap | Not implemented. |

No module should be included in v1 merely because it compiles. Scope must be based on tested user workflows, documented limitations and founder acceptance.

## Gate 2 — Integration and exact-head automated verification

**Status: Passed on current application-code head; recheck after any code change.**

- Keep PR #100 and source PRs open and draft until engineering and physical acceptance are complete.
- Review the combined diff for all overlapping Study/Motion/SAF/Library-import changes.
- Confirm current PR head SHA, workflow run head SHA and successful conclusion match exactly.
- Require successful app debug and unsigned release builds, debug/release lint, JVM tests, prototype-core tests, Android instrumentation, emulator install/launch and the bounded real offline inference smoke test for the separate prototype. Exact-head run #2095 passed all these checks on application-code head `278ac3bd8eb52c0e7ad84a4d8b414f69f872d91a`.
- Confirm OSV scan and the actual dependency-vulnerability review result. A conditionally skipped prerequisite guard is not a pass and must be described separately.
- Inspect failed/skipped test reports and the exact workflow logs. Do not use a prior commit's green run as evidence for a later head.
- Confirm the main branch is unchanged and no PR has been merged or marked ready without explicit founder authorization.

## Gate 3 — Code, privacy and security assurance

**Status: Incomplete.**

Before device testing, complete and record:

- A current source-level security review of Android components, SAF grants, FileProvider exposure, external intents, document parsers, temporary files, backups/recovery and all sensitive storage. The current pre-device review moved document-provider metadata/open/read/share/save operations off the main thread, added cancellation propagation for gallery provider operations, and added bounded text/XLSX stream reads with unit tests. This is scoped engineering review, not a complete security audit.
- A permissions inventory and justification. Current manifest permissions include CAMERA, legacy READ_EXTERNAL_STORAGE (maxSdk 32), READ_MEDIA_IMAGES, READ_MEDIA_VIDEO, READ_MEDIA_VISUAL_USER_SELECTED and MANAGE_EXTERNAL_STORAGE.
- MANAGE_EXTERNAL_STORAGE is used by the optional Device Storage browser, which scans shared storage and opens selected files through a non-exported FileProvider. It is not required for the scoped SAF picker/import path. Google Play permits All files access only for qualifying core use cases after declaration/review; file/document management is a possible category, not automatic approval. Gallery uses READ_MEDIA_IMAGES/VIDEO and READ_MEDIA_VISUAL_USER_SELECTED for its custom MediaStore browser. The app targets API 36, so the Play declaration must justify why Android Photo Picker is insufficient for the Gallery's full-browse workflow. Do not assume approval for either permission set.
- Confirm FileProvider remains non-exported and URI grants are issued only for the selected file. Review the broad external-path mapping together with actual grant call sites.
- Verify no app-owned network transfer of document content, filenames, prompts or extracted text. The regular app has no INTERNET permission at this baseline; external browser handoffs are distinct from in-app network access.
- Complete hostile-file and malformed-input review for PDF, DOCX/XLSX, CSV, images and model files. Record untested parser cases and resource ceilings.
- Complete dependency, licence and attribution review for the exact shipped dependency graph. CI now generates a CycloneDX component inventory and POM-derived license report; unresolved and artifact-only regular-app entries still require manual review. OSV and Dependency Review passes are not a substitute for that review.
- Record residual risks. No penetration test, formal security certification or complete cryptographic audit is claimed.

## Gate 4 — Physical-device acceptance

**Status: Not Run; intentionally scheduled after pre-device engineering work.**

Complete the applicable scenarios in `docs/PHYSICAL_DEVICE_TEST_PLAN.md` on both Samsung Galaxy A07 and Galaxy A33. At minimum cover:

- Installation, cold start, restart, background/foreground, process recreation and Back/navigation.
- SAF source picker, destination picker, default output folder, Library import copy/read-back, grant persistence/revocation and provider errors.
- Recent files, collections, sharing and permission recovery.
- PDF reader, conversion, signing, password retry/remasking and output reopen.
- Full Sheets/XLSX editing is outside the six-module 1.0.0 core scope and is not a release blocker unless it is exposed or marketed as a supported feature. Shared CSV/parser paths still require corruption and boundary checks.
- Study Studio / Guided Study Path (ATP-021/035), PDF-to-Word / Convert Studio / Page Editing / Image-to-PDF (ATP-023), default output directory (ATP-036), Research Online handoff (ATP-038), FORMA AI Preview (ATP-039) and Library import (ATP-040) must be accepted where exposed in the release build.
- Slides templates, editing and export workflows.
- CameraX scan, multi-page image-based PDF output and interrupted capture.
- Gallery permissions on supported Android versions, including partial media access.
- All files access optional flow and fallback to scoped SAF.
- TalkBack, font scaling, contrast, focus order, touch targets, reduced motion and compact layout.
- Low storage, large files, malformed documents, cancellation and app lifecycle interruption.
- Offline behavior and no undisclosed document-content transfer.

Record the exact APK digest, app commit, device model, Android/security patch level, provider, steps, expected result, actual result, tester and date. A test not run on a device must remain Not Run; emulator results are not physical evidence. Any critical/high defect blocks the affected workflow and requires a new exact-head CI run before repeating relevant device scenarios.

## Gate 5 — Production packaging and signing

**Status: Not established; no key or release workflow may be created without the authorized release setup.**

- Decide and record the permanent application ID, version name and monotonically increasing version code.
- Establish the release build configuration and artifact type (APK or AAB) for the approved distribution channel.
- Design production signing and upload-key custody under a protected, least-privilege process. Never commit private key material, keystore passwords or recovery codes.
- Keep production signing secrets unavailable to pull-request workflows, forks and untrusted artifacts.
- Verify signing certificate fingerprint, package identity, manifest, permissions, exported components, min/target SDK, dependency inventory and artifact SHA-256.
- Generate the final artifact from a reviewed, approved source commit and preserve provenance, toolchain, build logs and artifact digest.
- Verify installation/update behavior and data migration before describing upgrades as supported.
- Prepare release notes, known limitations, install/uninstall, backup/recovery and rollback instructions.

## Gate 6 — Legal/distribution and operational readiness

**Status: Blocked/unresolved under current baseline.**

- No Android Developer Console account or package registration has been completed. The project remains unincorporated; individual-account eligibility and the public support/privacy identity still require founder confirmation.
- The project is unincorporated and remains under a zero-spending constraint. Do not create paid accounts, register a legal entity, purchase services or make financial commitments.
- GitHub Releases with a signed APK is the founder-selected primary delivery route. Verify Android developer-verification status, package registration, signing identity and sideload installation requirements for the Philippines immediately before public distribution. This channel selection does not authorize signing or publication.
- For Google Play, review All files access and READ_MEDIA_IMAGES/VIDEO declarations. Current official policy references: [All files access](https://support.google.com/googleplay/android-developer/answer/10467955), [Photo and video permissions](https://support.google.com/googleplay/android-developer/answer/16558241). A qualifying file-management use case still requires declaration and review; no approval is assumed.
- Google Play requires a privacy policy link in the Play Console listing and an accessible privacy policy in the app, even when the app does not collect personal or sensitive data. A Data Safety form is required for apps on published testing/production tracks; internal-only testing has a stated exception. See [Google Play User Data policy](https://support.google.com/googleplay/android-developer/answer/10144311). The internal [privacy policy draft](PRIVACY_POLICY_DRAFT.md) is not approved, hosted or suitable for publication; legal developer name, privacy contact, effective date, public URL and in-app access remain unresolved.
- No public support contact or privacy/security reporting address is configured. Define these before public distribution; do not invent contact details.
- Android developer verification is expanding globally during 2027. Direct sideloads are outside the initial selected-market store rollout but are included in the planned global expansion. The free limited-distribution account has no fee/no government ID and is capped at 50 devices; the full distribution account has a $25 fee. The exact Philippines enforcement status must be rechecked before publication. No account or package registration has been completed, and no fee or identity submission is authorized.
- For GitHub distribution, prepare release notes, supported-format/limitation disclosures, install/uninstall guidance, APK checksum, source provenance and third-party notices. Google Play listing assets, content rating and Data Safety submissions are not current tasks unless the founder later selects Play.
- Confirm all third-party notices and distribution obligations for the exact shipped dependencies and bundled assets.

## Gate 7 — Founder acceptance and release authorization

**Status: Not requested yet.**

Only after Gates 1–6 are complete, and after A07/A33 physical-device testing is recorded, present the final release evidence and known residual risks. Then request the founder's explicit production-release approval in bold text, explaining exactly what is being approved, the artifact/source SHA, distribution channel and impact. Until that approval is granted, do not merge, tag, sign, publish, submit or distribute an official production release.

## Current stop conditions

Any source-document loss/corruption, unconsented private-data transfer, credential/signing-key exposure, reproducible crash in a core workflow, save-success/output-missing defect, unbounded parser/resource behavior, or mismatch between source SHA and artifact provenance blocks release. Do not waive a stop condition based only on green CI.

## Evidence maintenance

Update this checklist only with verified evidence. Keep the exact current PR head and workflow SHA in the live GitHub report, and record final candidate-specific evidence in a versioned file under `docs/releases/` only after an authorized release decision.

## Current release-policy findings — 2 January 2027

### Privacy policy and disclosures

- Google Play requires a privacy policy both in the Play Console listing and accessible from within the app, even when an app does not collect personal or sensitive data. A Data Safety form is required for apps on published testing/production tracks; internal-only testing has an exception. Official source: [Google Play User Data policy](https://support.google.com/googleplay/android-developer/answer/10144311).
- `docs/PRIVACY_POLICY_DRAFT.md` is an internal draft only. It has placeholders for developer identity, privacy contact, effective date and public URL. It has not been legally reviewed, hosted or exposed in-app. Do not submit it as a completed privacy policy.
- The exact production artifact and every bundled SDK must be re-audited before completing Data Safety declarations. The absence of INTERNET permission in the current manifest does not describe external provider or user-selected share-target behavior.

### Sensitive storage and media permissions

- The optional Device Storage browser declares `MANAGE_EXTERNAL_STORAGE`; the scoped SAF picker/import workflows do not require it. Google Play's [All files access policy](https://support.google.com/googleplay/android-developer/answer/10467955) permits only qualifying core use cases after declaration and review. FORMA's office/productivity identity and optional full-device browser do not guarantee approval.
- The custom Gallery declares `READ_MEDIA_IMAGES`, `READ_MEDIA_VIDEO` and `READ_MEDIA_VISUAL_USER_SELECTED`. The app targets API 36. Google Play's [Photo and video permissions policy](https://support.google.com/googleplay/android-developer/answer/16558241) requires justification where the system Photo Picker is insufficient. The full-browse Gallery may be a qualifying core workflow, but this must be established by declaration/review. Do not assume approval.
- The physical test plan must verify permission denial, partial access, revocation and fallback to scoped SAF on both target Samsung devices.

### Android developer verification and no-spend distribution option

- Android developer verification is expanding globally during 2027. Review the current [Android developer verification documentation](https://developer.android.com/developer-verification) for the Philippines and the selected distribution route before publishing.
- The current official documentation describes a limited-distribution account for up to 50 devices without government ID or a registration fee. This may suit a small private pilot but is not equivalent to a public release. No account has been created and no package has been registered.
- GitHub APK delivery is selected. The remaining distribution decision is whether to use the free 50-device limited-distribution path for a private pilot or authorize the $25 full distribution account if broad public installability requires it. Do not create an account, submit identity documents or incur a fee without explicit authorization.

### Pre-device engineering status

- Application-code head `81d14e1232eeed0970ba8ff21472e13ec6b2a603` passed exact-head Android CI run #2109, including dependency verification, debug and unsigned-release builds, JVM unit tests, lint, emulator instrumentation, app install/launch, OSV, Dependency Review and isolated offline-prototype inference.
- The release variant remains unsigned. The CI debug artifact is for acceptance testing only; physical-device acceptance is still Not Run.
- The next required validation is physical-device acceptance on Galaxy A07 and Galaxy A33. Founder-owned product scope, distribution, privacy contact, signing custody and release authorization remain after device acceptance.


## First-release version and distribution baseline — 2 January 2027

- **Recommended first public stable version:** `1.0.0`, conditional on all gates and explicit founder authorization. `1.0.0-rc.1` is the first internal candidate after integrated CI is green; `rc.2` is used only if fixes require another candidate.
- **Founder-selected first-release scope:** FORMA Files, FORMA Scan, FORMA PDF, FORMA Slides, FORMA Docs and Signature Studio. Existing excluded modules are preserved but are not part of the 1.0.0 feature commitment unless the founder changes scope.
- **Primary distribution:** signed APK through GitHub Releases. This is the selected distribution route for planning; it is not authorization to create signing credentials, publish, tag or distribute. Google Play-specific permission declarations and Play Console submission are not current release tasks unless the founder later selects Play distribution.
- **Detailed plan:** [FORMA 1.0.0 Release Plan](RELEASE_PLAN_1.0.0.md).
- **Current integration candidate at this update:** PR #100 is preparing RC.1 on `integration/forma-pre-device-2027-01-02`. The next commit sets versionName `1.0.0-rc.1` / versionCode `1000001`, adds APK checksum generation and a lockfile-derived SBOM/license report. Its own exact-head CI must pass before device testing. Physical acceptance on Galaxy A07/A33 remains Not Run.


## Current RC.1 engineering update — 2 January 2027

- PR #100 remains open and draft; main remains unchanged.
- Candidate metadata: versionName 1.0.0-rc.1, versionCode 1000001, application ID org.forma.app, minSdk 26 and targetSdk 36.
- Run #2109 passed on prior code head 81d14e1232eeed0970ba8ff21472e13ec6b2a603. The new RC.1/checksum/SBOM commit requires its own exact-head CI pass.
- The regular app manifest has no INTERNET permission, disables Android Auto Backup and declares a non-exported FileProvider. The optional shared-storage FileProvider mapping is broad by design; the reviewed call site requires All files access, canonicalizes the selected path under shared storage and grants read access only to the selected file.
- Physical acceptance on Galaxy A07 and A33 remains Not Run.
- Founder-controlled gates remain: production signing-key custody; Android developer-verification account/registration and any fee; public privacy/support contact; final acceptance of limitations. No release approval is requested.


## Dependency and RC.1 evidence review — 2 January 2027

- Android CI [run #2111](https://github.com/sudo-love-me/FORMA/actions/runs/53278001890) passed on PR #100 head `7d41a32fb1d0a40868fa4379349ed485917f8383`. The run passed dependency verification, regular-app debug and unsigned release builds, JVM tests, lint, Python inventory tests, APK checksum generation, SBOM/license report generation, emulator boot, Android instrumentation, app install/launch, offline prototype inference, OSV and the actual Dependency Review job. The conditional prerequisite guard was skipped; it is not the vulnerability review job.
- The 45 Android instrumentation tests in the run's uploaded XML report completed with 0 failures, 0 errors and 0 skipped tests.
- The RC.1 dependency inventory contains 297 locked components; 127 are regular-app release-runtime components. 125 runtime components declare licenses in POM metadata. The two runtime entries without POM/embedded metadata were manually verified as Apache-2.0 against upstream source licensing. See `docs/DEPENDENCY_LICENSE_REVIEW.md`.
- The run's debug APK artifact was independently downloaded and its embedded APK SHA-256 verified. It is debug-signed and valid only for acceptance testing, not production distribution.
- The PR head advances when this documentation reconciliation is committed. Run #2111 therefore verifies the preceding head only; a fresh exact-head CI pass is required for the final documentation-inclusive candidate.
- Physical-device acceptance remains Not Run on Galaxy A07/A33. No production signing key, official developer account, package registration, privacy contact or public release exists.


## Dependency and RC.1 evidence review — 2 January 2027

- Android CI [run #2111](https://github.com/sudo-love-me/FORMA/actions/runs/53278001890) passed on PR #100 head `7d41a32fb1d0a40868fa4379349ed485917f8383`. The run passed strict dependency verification, regular-app debug and unsigned release builds, JVM tests, lint, Python inventory tests, APK checksum generation, SBOM/license report generation, emulator boot, Android instrumentation, app install/launch, offline prototype inference, OSV and the actual Dependency Review job. The conditional prerequisite guard was skipped; it is not the vulnerability review job.
- The uploaded Android instrumentation XML report contains **45 tests, 0 failures, 0 errors and 0 skipped**.
- The RC.1 dependency inventory contains 297 locked components; 127 are regular-app release-runtime components. 125 runtime components declare licenses in POM metadata. The two runtime entries without POM/embedded metadata were manually verified as Apache-2.0 against upstream source licensing. See `docs/DEPENDENCY_LICENSE_REVIEW.md`.
- The run's debug APK artifact was independently downloaded and its embedded APK SHA-256 verified. It is debug-signed and valid only for acceptance testing, not production distribution.
- The documentation follow-up advanced PR #100 beyond the head verified by run #2111. A new exact-head CI pass is required for the final documentation-inclusive candidate.
- Physical-device acceptance remains Not Run on Galaxy A07/A33. No production signing key, official developer account, package registration, privacy contact or public release exists.
