# FORMA requirements traceability

**Status:** Initial evidence-based mapping; requirements remain Draft unless explicitly approved by the brothers.  
**Last reconciled:** 2026-12-25

## Purpose and state definitions

Every approved requirement must trace to design, implementation, and verification. The table distinguishes code already on `main` from changes proposed in open PRs.

- **Draft:** requirement wording or acceptance criteria are not yet approved.
- **Partial:** some behavior exists, but acceptance criteria or scope are incomplete.
- **Implemented:** the defined behavior exists in the repository; this alone does not mean it is verified.
- **Verified:** recorded evidence demonstrates the stated acceptance criteria in the required environment.
- **Deferred:** postponed by an explicit product decision.
- **Not started:** no implementation is claimed.

## Current mapping

| Requirement | Design reference | Implementation evidence / state | Verification evidence / gap |
| --- | --- | --- | --- |
| FRM-001 | `docs/ARCHITECTURE.md` | Unified Android application shell exists on `main`; enhanced workspace is proposed in PR #15. Partial. | Android CI and emulator smoke evidence exists for earlier baseline; PR #15 CI passed. User acceptance pending. |
| FRM-002 | `docs/ARCHITECTURE.md`, `docs/TEST_STRATEGY.md` | Reproducible Android build pipeline exists. Implemented baseline. | Run [51737741822](https://github.com/sudo-love-me/FORMA/actions/runs/51737741822) includes build, tests, lint, APK and emulator launch. Physical-device evidence pending before release. |
| FRM-003 | Architecture and adaptive UX requirements | Adaptive layout support is incomplete; PR #15 improves the home shell. Partial. | No complete compact/expanded-window acceptance report recorded. |
| FRM-004 | `docs/TEST_STRATEGY.md` | Compose semantics and content descriptions exist in parts of the UI; full accessibility audit not complete. Partial. | Screen-reader, scaling, contrast, focus and touch-target tests pending. |
| FRM-010 | Architecture file lifecycle | SAF-based file selection and URI handling exist. Implemented baseline. | Multiple-provider, read-only, revoked-permission and restart scenarios still need physical-device validation. |
| FRM-011 | `docs/SECURITY_PRIVACY.md` | Source-preserving open and Save As patterns exist in selected workflows. Partial. | Provider failure, cancellation, overwrite and integrity scenarios require expanded tests. |
| FRM-012 | Architecture recovery flow | Recent-file permission checks and reselection recovery implemented. | CI [51724463184](https://github.com/sudo-love-me/FORMA/actions/runs/51724463184) passed for the recovery change; physical-device/provider coverage pending. |
| FRM-013 | Workspace architecture | Local recent-file list and management exist. Partial. | Persistence, removal semantics and provider recovery need complete acceptance evidence. |
| FRM-014 | Document router architecture | Limited routing for implemented document types exists; broad format support is not claimed. Partial. | Unknown MIME types and malformed content require expanded routing tests. |
| FRM-015 | File lifecycle and save/export safety | Explicit Save As and preservation after cancellation/write failure implemented in selected editors. Partial. | CI [51724842477](https://github.com/sudo-love-me/FORMA/actions/runs/51724842477) passed; provider-specific failure and repeat-save tests pending. |
| FRM-020 | PDF module spec; ADR-0006 | Native `PdfRenderer` preview and page navigation exist. PR #16 adds render bounds and strict page validation. Partial. | PR #16 CI run [51778364543](https://github.com/sudo-love-me/FORMA/actions/runs/51778364543) passed; representative PDF corpus and physical-device tests pending. |
| FRM-021 | Engine evaluation and architecture gates | No reviewed office editing engine integrated. Not started; no engine selection approved. | Licence, fidelity, performance and security evaluation required before implementation. |
| FRM-022 | Image module architecture | Native image preview exists; full image editing/export workflow is not established. Partial. | Editing acceptance criteria and image corpus tests remain open. |
| FRM-023 | Vector module architecture | No vector editing implementation claimed. Not started. | SVG import/edit/export corpus and engine review required. |
| FRM-030 | `docs/SECURITY_PRIVACY.md` | Application foundation is offline-first; no production cloud document path is approved. Partial. | Formal offline/network inspection and representative workflow evidence pending. |
| FRM-031 | Dependency governance | Gradle dependency locking and SHA-256 verification metadata are generated/checked in CI. Partial. | Complete shipped dependency inventory, licence notices and vulnerability review still required. |
| FRM-032 | Security boundary and parser limits | Selected file-size, PDF-render and parser boundaries exist. Broad untrusted-document hardening is incomplete. Partial. | Malformed/hostile document corpus and parser security review pending. |
| FRM-033 | Privacy and network boundary | No production sync/cloud processing path is approved. Partial; future network features must implement explicit disclosure and consent. | Verify no unintended document-content network transfer before release. |
| FRM-040 | This matrix and requirements process | Requirement IDs and a traceability process exist. Partial. | Complete requirement-to-test mapping and review audit pending. |
| FRM-041 | Release management | No production release record exists. Not started. | Create release notes, limitations, verification and recovery record for the first release. |
| FRM-042 | Test strategy | Representative corpus plan is defined; a controlled, rights-cleared corpus inventory is not yet recorded. Partial. | Add valid, malformed, large and edge-case fixtures with provenance/licence records. |
| FRM-043 | Workspace personalization; roadmap Stage 1 | List/Grid recent-file presentation is recorded as implemented on `main` in the roadmap. | Physical-device, accessibility and user-acceptance evidence remains pending; link a dedicated test report when run. |
| FRM-044 | Workspace personalization; roadmap Stage 1 | Recent-files show/hide behavior is recorded as implemented on `main` in the roadmap. | Physical-device, accessibility and user-acceptance evidence remains pending; link a dedicated test report when run. |
| FRM-045 | In-app guidance requirements | Do not infer completion from roadmap intent; implementation coverage requires a dedicated review. Not verified. | Confirm guidance exists per module and add UI acceptance tests. |
| FRM-046 | Presentation module requirements | Sample/template coverage requires a dedicated implementation review. Not verified. | Confirm bundled samples are complete, immutable, previewable and covered by tests. |

## Open PR evidence

- [PR #15 — Home workspace](https://github.com/sudo-love-me/FORMA/pull/15): Draft, targets `main`; latest checked CI passed. Its changes are not merged.
- [PR #16 — PDF memory/navigation](https://github.com/sudo-love-me/FORMA/pull/16): Draft, targets `main`; latest checked CI passed. Its changes are not merged.
- [PR #17 — SVG icons](https://github.com/sudo-love-me/FORMA/pull/17): Draft; currently targets the PR #15 feature branch, which conflicts with the official policy that every PR targets `main`. Do not treat it as an approved exception. After PR #15 is merged by the repository owner, recreate the icon change on a fresh branch from updated `main`, then open a new PR targeting `main`. Coordinate before closing or altering the existing PR.

## Change discipline

- Keep requirement IDs stable; do not delete or reuse them.
- Link implementation changes and test identifiers in every PR.
- Add test reports with preconditions, data, steps, expected/actual results, status, environment, build/commit, tester and date.
- Do not mark a requirement Verified based only on code review or CI if acceptance requires physical-device/user evidence.
- Record exceptions, assumptions, and deferred criteria explicitly.
