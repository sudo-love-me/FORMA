# FORMA — Project Status

**Snapshot:** 2 January 2027  
**Repository:** `sudo-love-me/FORMA`  
**Main baseline at snapshot:** `5698ee5e7cc099a26d50c661311099b81432956f`  
**Governance:** One founder/maintainer; founder retains final product and merge authority.

## 1. Executive status

FORMA remains an Android-first, Kotlin + Jetpack Compose, local-first productivity application. Main contains the merged Docs/Sheets/Slides/PDF/Files/Scan/Signature foundations and the Research Online source-intake handoff. Open draft PRs #90/#93/#96/#97/#98 cover Study, local inference prototype evaluation, Motion, SAF/default output and AI Home; #99 reconciles project documentation and #100 contains the combined pre-device integration candidate.

Main Android CI [run #1969](https://github.com/sudo-love-me/FORMA/actions/runs/53125399535) passed build, unit tests, lint and emulator smoke on the exact main baseline above. OSV, dependency-vulnerability review and GitHub Dependency Review were skipped on that push. These skipped checks are not passes.

No production release, signing setup, store distribution, production office engine, production AI runtime/model, cloud collaboration or production document-processing service is established.

## 2. Governance, legal and spending

- Repository owner `sudo-love-me` is the sole current product decision-maker and maintainer.
- AI review is supplementary and is not independent human review.
- FORMA remains an unincorporated open-source project. Nonprofit-oriented intent is not legal status; no SEC registration, BIR tax exemption, charitable/donee status, corporate membership or trustee structure is claimed.
- Current project constraint remains zero spending. No paid service, registration, developer account, fundraising, filing or financial commitment is authorized.
- Project-owned code is Apache-2.0; third-party components retain their own licences and notices.
- No production signing, release or distribution identity is established.

## 3. Merged implementation and historical verification

The following exact-head CI records are historical evidence for the listed PRs, not proof of current main or physical-device acceptance.

| PR | Scope | Exact-head CI evidence | Status |
|---|---|---|---|
| #60 | Android CI dependency/security hardening | run #1012 | Historical pass recorded in verification baseline |
| #62 | Encrypted asynchronous editor drafts | #1135 | Historical pass |
| #63 | PDF preview resource bounds | #1062 | Historical pass |
| #66 | CSV hardening and draft recovery | #1143 | Historical pass |
| #69 | FORMA Sheets foundation | #1148 | Historical pass |
| #70 | Read-only SAF folder browser | #1154 | Historical pass |
| #72 | Strict recent-document URI validation | #1190 | Historical pass |
| #71 | Solo-maintainer governance documentation | #1201 | Historical pass |
| #73 | Licensed Signature Studio fonts | #1202 | Historical pass |
| #75 | Password-protected PDF signing | #1211 | Historical pass |
| #76 | PDF password visibility controls | #1216 | Historical pass |
| #77 | Signature font and password auto-hide hardening | #1225 | Historical pass |
| #87 | Scan, Convert and Page Editing Studios | run #1414 | Merged; physical acceptance remains incomplete |
| #89 | Consolidated governance/source baseline | run #1773 | Merged |
| #91 | Local AI and controlled online retrieval architecture | run #1789 | Merged; production AI remains unapproved |
| #92 | Offline local-AI benchmark harness | run #1775 | Merged |
| #94 | Research Online search handoff and source inbox | run #1885; main [#1969](https://github.com/sudo-love-me/FORMA/actions/runs/53125399535) | Squash-merged; canonical `ACTION_SEND`/`text/plain` intake is on main |

Older run IDs #1012–#1225 are retained from the consolidated assurance record. Links for those historical runs should be resolved from the repository Actions history before being used as external evidence; they are not current-head verification.

## 4. Current open feature PRs

| PR | Scope | Current head | Exact-head CI | Outstanding |
|---|---|---|---|---|
| #90 | Guided Study Path and compact Study UX | `122e6f07f05ac261a9cebb6eff93f2a818450bf6` | [#2018](https://github.com/sudo-love-me/FORMA/actions/runs/53143253721) passed on this exact docs-inclusive head | A07/A33 physical acceptance; combined Study review with #96 |
| #93 | Isolated llama.cpp Android prototype | `e296640999f0585ea3f0259bc30f593694cd8aa7` | [#2006](https://github.com/sudo-love-me/FORMA/actions/runs/53140599959) passed | A07/A33 model import, inference, cancellation/reload, memory, thermal and stability acceptance |
| #96 | App-wide motion system | `ef2d671206ed9213ffe8449661ce966ab0502792` | [#2007](https://github.com/sudo-love-me/FORMA/actions/runs/53140686915) passed | A07 compact-layout retest, A33 acceptance; integration with #90/#97 |
| #97 | SAF default output directory and Library import destination-copy | `1a330b707c81ba8dce1fa255ec3f364f313416f9` | [#2085](https://github.com/sudo-love-me/FORMA/actions/runs/53266502873) running on docs-inclusive head; code head `680b7f0162083597dc4baf8b2ac22b52d80676c3` passed #2083 | A07/A33 SAF provider, permission revocation, output and import-copy acceptance |
| #98 | FORMA AI Unified Home pilot shell | `bffbaa015f07e607882276f2ff37f0a32fde1570` | [#2009](https://github.com/sudo-love-me/FORMA/actions/runs/53140884683) passed | A07/A33 accessibility, font-scale, lifecycle and external chooser acceptance |

All feature branches and the combined integration candidate are reconciled with the main baseline. PR #100 run #2084 passed on exact head `9e2e6f8fcc753f76810d462a64944a98bf91b9c9`. PR #97 code head passed run #2083; its documentation-inclusive head is running #2085. GitHub Dependency Graph is enabled and the actual dependency-vulnerability review jobs passed; only the separate conditional prerequisite guards were skipped.

## 5. Integration and code-review findings

- PR #90 now consumes the shared motion policy/provider used by #96; the Study-local duplicate `ContentObserver` was removed.
- PR #90 uses full-width Study mode and Guided Study Path stage rows for compact screens.
- PR #90 bug review found unsaved flashcard question/answer drafts could cross between study sets. Drafts now carry an owning set ID, clear on set change/exit and have regression tests.
- PR #96 preserves PR #94 Research Online behavior in its current-main merge. Research Online ATP-030 remains unique; motion compact-layout test is ATP-033 and reduced-motion test is ATP-034.
- PR #97's first CI attempt failed only because ADB reported the emulator offline during final install/launch. Retry attempt 2 passed; docs-inclusive run #2012 also passed.
- PR #93's native cancellation-start race was fixed with a bounded cancellation gate and regression tests. It remains an isolated evaluation prototype.
- PR #98 generation remains disabled. Context is transient, bounded and local; external search receives only a user-approved query.
- PR #90/#96 and PR #96/#97 integration is present in draft PR #100 and passed combined exact-head run #2084. Physical motion, accessibility, SAF-provider and grant-lifecycle acceptance remains.

## 6. Product/module status and limitations

| Module/area | Current truthful status |
|---|---|
| FORMA Docs | Editing foundation/prototype; no production DOCX compatibility guarantee |
| FORMA Sheets | Workbook home/editor, bounded formulas, XLSX import/export foundation and encrypted recovery; not Excel Mobile parity |
| FORMA Slides | Sample templates, preview/use flow and recovery foundation; not a production PPTX engine |
| FORMA PDF | Native PDF preview/reader, bounded rendering and page navigation; advanced editing incomplete |
| FORMA Scan | CameraX multi-page scanner exists; physical-device acceptance remains |
| FORMA Files | SAF picker and read-only folder browsing; provider/device validation remains |
| Signature Studio | Typed/drawn signatures and protected-PDF workflows exist; full physical-device acceptance remains |
| Image Studio | Image preview foundation; full editing/export not established |
| Vector Studio | Not implemented |
| Research Online | Local bounded source intake and explicit external search handoff merged in PR #94 |
| Local AI | llama.cpp isolated prototype under PR #93; no production runtime/model |
| AI Home | Pilot shell under PR #98; generation disabled |
| Default output directory | Optional SAF directory feature under PR #97; not merged |
| Library import | Two-stage SAF source/destination copy, bounded and read-back verified, under PR #97/#100; physical provider acceptance pending |

No full DOCX/XLSX/PPTX/ODF compatibility guarantee, production office engine, advanced PDF editor, full raster/vector editor, cloud collaboration, production AI runtime or production release is claimed.

## 7. Security, supply chain and repository controls

- Current active ruleset: **#30490710**. It requires `Build, test, and emulator smoke test` and `OSV dependency vulnerability scan / osv-scan`, with strict/up-to-date enforcement. It requires PRs and resolved review threads and retains deletion/non-fast-forward/update protections. The available GitHub integration can read the ruleset but cannot modify repository ruleset settings.
- GitHub Dependency Graph is enabled. PR #97 exact-head CI #2028 passed the dependency-vulnerability review job; the separate prerequisite guard was skipped by its expected condition.
- OSV scans the app, prototype and source-controlled Gradle buildscript/plugin classpath lockfiles; dependency-vulnerability review passes with the repository Dependency Graph enabled. Full CycloneDX SBOM generation and complete licence inventory remain incomplete.
- Root Gradle buildscript dependency locking and verification are included in PR #93; keep lockfiles and drift checks.
- No API keys, model secrets, signing keys or production credentials are added to the client.
- No new INTERNET permission or production network path is approved by these PRs.
- Do not merge by bypassing status checks or branch protection. Repository-administration settings require owner action.

## 8. Physical-device acceptance

The assurance baseline records no complete physical-device acceptance on Galaxy A07 or Galaxy A33.

- PR #96 has historical partial A07 results (35/48 checks) and subsequent compact-layout corrections; those corrections have not been retested. A33 remains Not Run.
- PR #90 ATP-035 covers Guided Study Path, local study workflows, timer lifecycle, compact layout, font scaling, TalkBack and flashcard draft isolation.
- PR #93 ATP-024 covers model staging/import, offline inference, cancellation/reload, memory, thermal behavior and stability.
- PR #96 ATP-033/034 cover Files/Study compact layout, shared motion, reduced-motion settings, lifecycle observer cleanup and TalkBack carousel navigation.
- PR #97 ATP-036 covers SAF default folder persistence, export routing, revoked grants, fallback, source preservation and TalkBack.
- PR #98 ATP-026/031 cover Research Online/AI Home navigation, local context selection, external chooser, accessibility and lifecycle.

Emulator CI does not replace physical-device, provider, OEM, accessibility or user-acceptance evidence.

## 9. Next engineering priority

After the open Study/motion/SAF branches are reconciled and physical acceptance is recorded, the next proposed high-value batch is **FORMA Sheets data validation and validation UI**. Do not start until PR #96/#97 SAF and export integration is reviewed; `FormaSheetsScreen.kt` is not currently changed by both PRs. Unsupported workbook features must continue to fail explicitly; do not claim Excel Mobile parity.

## 10. Release and legal status

- No production signing configuration, protected release key custody, store distribution or production release is established.
- No legal entity or nonprofit/tax-exempt status is established.
- Zero-spending constraint remains active.
- Release readiness requires exact-candidate CI, security/dependency review, physical-device coverage, accessibility and compatibility evidence, known limitations, artifact provenance and founder acceptance.

## Current pre-device integration status — 2 January 2027

- **Main baseline:** 5698ee5e7cc099a26d50c661311099b81432956f; no integration commit has been made to main.
- **Combined PR:** #100, branch integration/forma-pre-device-2027-01-02, exact application-code head 9e2e6f8fcc753f76810d462a64944a98bf91b9c9.
- **Exact-head CI:** [run #2084](https://github.com/sudo-love-me/FORMA/actions/runs/53265750375) passed Android/prototype build, JVM/prototype tests, lint, emulator instrumentation, app install/launch, real offline llama.cpp inference, OSV and dependency-vulnerability review.
- **PR #97:** code head 680b7f0162083597dc4baf8b2ac22b52d80676c3 passed run #2083. Documentation-inclusive head 1a330b707c81ba8dce1fa255ec3f364f313416f9 is being verified by run #2085.
- **Artifact:** forma-debug-apk ID 18452708797 from run #2084; contains app-debug.apk and prototype-android-debug.apk. ZIP SHA-256 f94ce3f40f9e72cc48f90e673cb01c172289e23bf52e879a6830d3be1cf48605; debug only; expires 16 January 2027.
- **Physical acceptance:** Galaxy A07 and A33 tests remain Not Run. ATP-021–ATP-040 cover Study, Scan, Convert, SAF, Motion, local inference, Research Online, AI Home and Library import.
- **Product boundaries:** local inference is an isolated prototype; production runtime/model selection remains unapproved. AI Home generation remains disabled. No production network path, signing or release is approved.
- **Governance:** PRs #90/#93/#96/#97/#98/#99/#100 remain open/draft; PR #94 is merged. No merge, close, ready-for-review transition or main modification was performed.
