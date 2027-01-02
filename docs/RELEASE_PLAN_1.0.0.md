# FORMA 1.0.0 — First Release Recommendation and Release Gate

**Document status:** Engineering recommendation and release-planning baseline; not a release authorization  
**Prepared:** 2 January 2027  
**Repository:** [sudo-love-me/FORMA](https://github.com/sudo-love-me/FORMA)  
**Current integration PR:** [#100 — Integrate Study, Motion, SAF, Local Inference, and FORMA AI](https://github.com/sudo-love-me/FORMA/pull/100)  
**PR #100 head at the previous verification snapshot:** `7d41a32fb1d0a40868fa4379349ed485917f8383` (run #2111 passed on this head; any later commit requires fresh exact-head CI)  
**Base:** `main` at `5698ee5e7cc099a26d50c661311099b81432956f`

> This document recommends a release-versioning and readiness approach. It does not declare FORMA production-ready, approve a release, authorize a merge, or change the approved product scope. The current integration PR remains open and draft.

## 1. Recommendation

Use **FORMA 1.0.0** as the first public stable release version, but publish it only after all release gates in this document are satisfied and the founder explicitly authorizes publication.

Use the following sequence:

| Version | Purpose | Release condition |
|---|---|---|
| `1.0.0-rc.1` | First internal release candidate | Created only after the integrated candidate passes applicable automated checks and is ready for physical-device acceptance |
| `1.0.0-rc.2` | Corrected candidate, if required | Used only when RC.1 testing finds defects requiring a new candidate |
| `1.0.0` | First public stable release | Only after physical-device acceptance, release-gate closure and explicit founder release approval |
| `1.0.1` | First patch release | Backward-compatible defect/security fixes after 1.0.0 |
| `1.1.0` | Minor feature release | Compatible feature additions after the first stable release |

A version label is not evidence of readiness. Do not tag or describe a build as stable merely because its version is `1.0.0`.

## 2. First-release product scope

The founder-selected first-release scope is limited to these six modules:

1. **FORMA Files** — local file access, browsing and organization within supported Android storage-provider permissions.
2. **FORMA Scan** — document capture and supported scan-to-file/PDF workflows.
3. **FORMA PDF** — supported PDF opening, reading and documented processing/export workflows.
4. **FORMA Slides** — presentation creation/opening, templates and preservation of user work.
5. **FORMA Docs** — supported document creation/editing and save/reopen workflows.
6. **Signature Studio** — signature creation/selection, placement and supported signed-PDF export.

Other modules and roadmap capabilities are not part of the 1.0.0 feature commitment unless the founder explicitly changes scope. Existing implementation must be preserved; exclusion from the first release is not a decision to delete or abandon that work.

The first release must describe only the formats, operations and workflows actually implemented and verified. Do not imply full Microsoft Office compatibility, complete PDF editing/OCR, or parity with specialist office applications unless evidence supports those claims.

## 3. Distribution recommendation

**Primary distribution: signed Android APK published through GitHub Releases.**

Before publication:
- Use a production release signing key protected outside the repository and outside application source code.
- Keep signing credentials out of Git, CI logs, build artifacts and public documentation.
- Define a controlled signing procedure and recovery/backup custody for the signing key.
- Build the release artifact from the exact approved tag/commit.
- Publish SHA-256 checksums and identify the source commit and build workflow.
- Preserve build provenance and the corresponding CI evidence.
- Do not publish debug or unsigned APKs as production releases.

GitHub APK distribution is the selected primary route; it does not by itself establish device compatibility, universal safety, or successful installation on every Android device. Google Play is not the primary distribution route in this recommendation.

## 4. Required end-to-end workflows

A module is not release-ready merely because its screen or controls exist. The user must be able to complete its documented tasks reliably, preserve work, and recover safely from expected failures.

| Workflow | Minimum release evidence |
|---|---|
| Docs | Create/open supported document, edit, save, close, reopen and verify content preservation |
| Slides | Create/open presentation, use supported templates, edit, save, close/reopen and verify content preservation |
| Files | Request Android system file/folder access at the relevant user action; browse/select supported items; import/copy or open as documented; preserve the original source; handle cancellation and revoked grants |
| Scan | Capture pages, review/reorder/remove as supported, create output, save to the chosen destination and reopen it |
| PDF | Open supported PDFs, navigate/read, perform each claimed processing/export action, save output and reopen it; fail safely on malformed, oversized or unsupported files |
| Signature Studio | Create/select signature, place it on a supported PDF, export, reopen and verify the output; test password-protected workflows where claimed |
| Cross-module | Move between Files, Docs, Slides, Scan, PDF and Signature Studio without losing user work or misrouting files |

Every workflow must cover cancellation, permission denial/revocation, provider errors, low-storage or write failures, process interruption/restart, and safe retry where applicable. Source files must not be silently overwritten or modified by an operation that is intended to create an output copy.

## 5. Automated verification and code-review gate

Before physical-device acceptance:
- Complete cross-PR integration review; independent green runs on separate feature branches do not prove the combined tree works.
- Inspect the latest repository state and all release-relevant PRs.
- Run required CI against the exact documentation-inclusive candidate SHA.
- Require successful Android build, unit tests, lint, instrumentation tests, emulator install/launch smoke tests, dependency verification, OSV scanning and applicable dependency-review checks.
- Record skipped checks as skipped, not passed. Resolve any missing supply-chain coverage or document an explicit, justified limitation.
- Review permissions, SAF grants, URI validation, file size/resource bounds, parser failure behavior, sensitive-data storage, logs, export integrity, cancellation, lifecycle cleanup and dependency licences.
- Ensure no unresolved critical/high security, privacy, corruption or data-loss defect is hidden by a green build.
- Update requirement-to-test traceability and the verification log with exact commit SHA and run links.

A CI pass verifies only the checks actually executed on that exact commit. It does not replace physical-device validation or founder acceptance.

## 6. Physical-device acceptance gate

Physical-device acceptance is required on the target devices already identified in the project test plan: Samsung Galaxy A07 and Samsung Galaxy A33.

Test at minimum:
- Clean install, upgrade/install behavior as applicable, launch and core navigation.
- First-use file/folder picker permissions, read/write grant behavior, cancellation, persistence, revocation and reselection.
- Import/open/save/export using representative Android storage providers.
- Docs and Slides create/edit/save/reopen and interruption recovery.
- Scan capture, page handling, destination selection and PDF reopen.
- PDF rendering/navigation and supported processing on representative ordinary, large, malformed and password-protected files.
- Signature placement/export and reopening of signed outputs.
- Accessibility semantics, TalkBack, text/display scaling, keyboard behavior, orientation, compact layouts, Light/Dark themes and reduced-motion behavior where applicable.
- Background/resume, process recreation and low-storage/provider failure recovery.

Record device model, Android version, app version, candidate SHA, test ID, steps, expected and actual result, date/tester and defect references. A test that has not been run must remain Not Run. Emulator success is not a substitute.

## 7. Release package and user-facing documentation

The release package must include:
- Signed APK and SHA-256 checksum.
- Exact source tag/commit and build/CI provenance.
- Release notes with supported capabilities, installation guidance and known limitations.
- Minimum supported Android version and tested-device/OS information, based on verified compatibility.
- Third-party dependency and licence inventory, including bundled font notices.
- Privacy policy and contact details only after the founder has approved the content, publication location and contact route. An internal draft is not a published policy.
- Clear guidance for file permissions, user-selected storage locations, backups/recovery limitations and reporting defects.
- A clear distinction between included 1.0.0 modules and excluded roadmap modules.

Do not claim a privacy policy is approved, hosted or accessible in-app until verified.

## 8. Current status at document creation

At the latest verification snapshot, PR #100 remained open, draft and unmerged on `integration/forma-pre-device-2027-01-02`, targeting `main`, with head `7d41a32fb1d0a40868fa4379349ed485917f8383`. Android CI [run #2111](https://github.com/sudo-love-me/FORMA/actions/runs/53278001890) passed on that exact PR head. It completed strict dependency verification, debug and unsigned release builds, unit tests, lint, dependency inventory generation, APK checksum generation, emulator boot, Android instrumentation, app install/launch, offline prototype inference, OSV and the actual Dependency Review job. The separate conditional Dependency Review prerequisite guard was skipped and is not the vulnerability review job.

The internal candidate metadata is `1.0.0-rc.1` (versionCode `1000001`, application ID `org.forma.app`). The candidate is debug-signed for acceptance only, not production-signed. The generated SBOM and license report were manually inspected; the regular-app runtime license disposition is recorded in [DEPENDENCY_LICENSE_REVIEW.md](DEPENDENCY_LICENSE_REVIEW.md). Physical-device acceptance on Galaxy A07 and A33 remains Not Run. Production signing, developer verification/package registration, public privacy contact and publication remain release gates.

This status is a point-in-time record. The follow-up documentation commit itself advances the PR head, so run #2111 must not be treated as verification of that later head. Refresh the current PR head and require a new exact-head CI pass before device acceptance.

## 9. Release decision and authority

The engineering team may prepare, test and document a release candidate autonomously. The following remain founder-controlled decisions:
- Any change to the six-module first-release scope.
- Approval of privacy-policy wording and public contact details.
- Production signing-key custody and release credential arrangements.
- Final acceptance of physical-device results and known limitations.
- Authorization to publish/tag the public `1.0.0` release.

**No release approval is requested by this document.** When all technical and physical-device gates are closed, the founder must be shown the exact artifact, commit, test evidence, known limitations and distribution effects before being asked for explicit approval.

## 10. Exit checklist

- [ ] Six-module scope confirmed against actual implementation and documented limitations.
- [ ] Cross-PR integration complete and reviewed.
- [ ] All critical workflows pass automated tests and exact-head CI.
- [ ] No unresolved critical/high security, privacy, data-loss or corruption defect.
- [ ] Dependency, vulnerability and licence review complete or gaps explicitly dispositioned.
- [ ] Physical acceptance completed on Galaxy A07 and A33.
- [ ] Requirement traceability and verification log updated.
- [ ] Release notes, installation guidance and known limitations prepared.
- [ ] Privacy policy and public contact approved and published where required.
- [ ] Production signing and artifact provenance verified.
- [ ] Signed APK checksum independently verified.
- [ ] Founder explicitly authorizes public release.

**Release status:** Not approved. This document is a recommendation and readiness plan, not a declaration that FORMA 1.0.0 is ready to ship.


## Additional integrated workflows requiring acceptance

The six named modules above define the first-release core module set. They do not authorize deleting or silently changing other previously requested workflows already present in the integration candidate.

Before release, if these workflows remain exposed in the final release build, execute the corresponding scenarios in `docs/PHYSICAL_DEVICE_TEST_PLAN.md`:
- **Study Studio and Guided Study Path:** ATP-021 and ATP-035. Treat Study Studio as a separately tracked offline/manual learning workflow, not as an additional seventh core module. Describe it in release notes only to the extent its behavior is implemented and accepted.
- **PDF-to-Word / Convert Studio:** ATP-023. Disclose selectable-text extraction limitations; scanned/image-only PDFs are not OCR-converted and original layout is not reconstructed.
- **Default FORMA Output Directory:** ATP-036. Verify first-use prompt, folder grant persistence/revocation, fallback to the normal Save picker and source preservation.
- **FORMA Files library import:** ATP-040. Verify the source remains unchanged, destination selection is explicit, read-back verification completes and cancellation/provider failures are visible.

If a supporting workflow is not part of the release build, record that limitation and ensure its entry points do not falsely imply an available or complete feature. These supporting workflows do not expand the six-module core list by themselves.


## Android package identity and candidate versioning

The regular Android application package is **org.forma.app**. The current internal acceptance candidate is **1.0.0-rc.1** with Android versionCode **1000001**. The current Gradle compatibility declarations are minSdk **26** and targetSdk **36**; these are build constraints, not proof that every device/OS combination is supported.

Use a monotonically increasing versionCode: 1.0.0-rc.1 = 1000001; 1.0.0-rc.2 = 1000002; 1.0.0 = 1000100; 1.0.1 = 1000200; 1.1.0 = 1010000. This reserves values for release candidates before the corresponding stable version. Do not reuse or decrease a published versionCode. RC.1 is a debug-signed acceptance candidate only; it is not production-signed, tagged or published. The CI debug keystore is runner-generated, so different CI runs may not share a signing certificate. Clean-install testing is valid for RC.1; production upgrade/migration testing remains open until a founder-controlled production signing key is configured.

## Android developer verification and GitHub APK distribution

GitHub Releases remains the selected primary delivery route, but it does not guarantee frictionless installation on certified Android devices. Android's official developer-verification guidance describes an initial selected-market rollout and a global expansion during 2027. Direct sideloading is outside the initial participating-store phase, but is included in the planned global expansion. The exact enforcement status for the Philippines must be checked immediately before publication; the current public guidance does not establish a precise Philippines enforcement date.

The official Android Developer Console guidance lists a no-fee limited-distribution account without government ID, capped at 50 devices, and a full distribution account with a $25 fee. The limited route may fit a small private pilot but is not broad public distribution. No account has been created, no package registration completed, and no fee or identity submission is authorized. If broad public installability requires the full account, that cost and identity-registration step requires founder authorization before release. See [Android developer verification](https://developer.android.com/developer-verification) and [Android Developer Console account guidance](https://support.google.com/android-developer-console/answer/16561738).

## Supporting and preview workflows

The six core modules remain the release scope. Other user-visible workflows must not be silently presented as fully supported if their implementation or acceptance evidence does not support that claim. If exposed in the release build, include Study Studio/Guided Study Path (ATP-021/035); PDF-to-Word, Convert Studio, Page Editing Studio and Image-to-PDF (ATP-023); default output directory (ATP-036); Research Online external handoff (ATP-038); FORMA AI Preview (ATP-039); and Library import (ATP-040) in acceptance. FORMA AI must remain clearly identified as a preview with generation not configured; Research Online must disclose that the user-selected query is handed to an external search/browser app. Sheets, Image Studio and Vector Studio remain outside the six-module 1.0.0 core commitment.

Signature Studio provides visual signature placement and supported signed-PDF export. It is not a certificate-backed cryptographic digital-signature service or an identity-verification service.

## Build artifact provenance

The Android CI workflow creates a SHA-256 checksum beside the regular app's app-debug.apk and uploads only that APK and its checksum as forma-debug-apk. The separate FORMA Local AI Prototype APK is not included in the regular app artifact. CI also emits a CycloneDX component inventory and a POM-derived license report from committed Gradle lockfiles and the local Gradle cache. The SBOM does not represent dependency relationships or bundled assets; unknown and artifact-only license entries require manual review. Bundled notices are listed in docs/THIRD_PARTY_NOTICES.md.

## Local data recovery limitation

The regular app manifest disables Android Auto Backup. FORMA does not promise restoration of app-private drafts, recent-file metadata or preferences after uninstall, device loss or app-data clearing. Important user documents should be saved to a user-selected storage location and backed up separately. FORMA does not claim secure deletion of storage-provider data.
