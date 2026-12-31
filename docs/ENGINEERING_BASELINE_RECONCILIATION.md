# FORMA engineering baseline reconciliation

**Date:** 2026-12-27 (live reconciliation)  
**Purpose:** Reconcile the uploaded *Team Governance & AI-Assisted Development Policy* and *FORMA Master Design & Engineering Standard v1.0* with the repository's existing documentation and live Android implementation.

## Authority and source hierarchy

1. The founder's explicit project decisions govern current product direction and governance. On 27 December 2026, the founder confirmed the solo-founder/sole-maintainer model and the absence of a second human reviewer.
2. `docs/TEAM_GOVERNANCE.md` records the adopted solo-maintainer governance policy. Its repository implementation is in PR #58 and remains unmerged from `main`.
3. The uploaded Master Design & Engineering Standard v1.0 remains the technical baseline for requirements, design, architecture, verification, risk, accessibility, testing and release discipline. The founder-adopted solo-maintainer addendum in PR #58 supersedes only conflicting team-composition, decision-authority, review and approval wording.
4. Repository ADRs govern accepted technical decisions within their stated scope.
5. `docs/PROJECT_STATUS.md`, `docs/VERIFICATION_LOG.md`, and source code describe implementation and evidence; specifications are not proof of implementation.

The uploaded three-brother governance policy is retained as a historical source record, not as the current decision model. Its team-composition and equal-decision provisions are superseded by the founder's explicit 27 December 2026 decision and the revised governance policy. The original MDES v1.0 is preserved; its technical requirements remain in force except for the governance provisions expressly amended by the accepted solo-maintainer addendum. PR #58 is still unmerged, so `main` continues to contain the previous repository documentation until the founder authorizes the merge.

## Canonical document map

| Required subject | Canonical repository record | Reconciliation |
| --- | --- | --- |
| Team governance | `docs/TEAM_GOVERNANCE.md` | Reference copy of the official policy |
| AI assistant rules | `docs/AI_DEVELOPMENT_RULES.md` | Assistant implementation rules |
| Architecture | `docs/ARCHITECTURE.md` | Current implementation distinguished from target design |
| Requirements | `docs/REQUIREMENTS_BASELINE.md` | Existing populated baseline retained; no duplicate `REQUIREMENTS.md` |
| Traceability | `docs/TRACEABILITY.md` | Existing matrix corrected to reflect current implementation and evidence |
| Testing | `docs/TEST_STRATEGY.md` and `docs/VERIFICATION_LOG.md` | Strategy defines evidence; log records actual outcomes |
| Security/privacy | `docs/SECURITY_PRIVACY.md` and `SECURITY.md` | Engineering baseline plus vulnerability reporting |
| ADRs | `docs/adr/` | Existing canonical decision directory |
| Risk register | `docs/RISK_REGISTER.md` | New controlled risk register |
| Roadmap | `docs/ROADMAP.md` | Strategic direction, not a task tracker |
| Tasks | `TASKS.md` | Operational work list |
| Current state | `docs/PROJECT_STATUS.md` | Implementation status and known limitations |
| Verification | `docs/VERIFICATION_LOG.md` and `docs/releases/` | Test evidence and future release records |

## Conflicts and resolutions

### 1. Pull-request workflow

The official governance policy and Master Standard both require each task branch to start from the latest approved `main` and every PR to target `main`. The previous draft of this reconciliation suggested a stacked-PR exception. That suggestion was not in either source document and is withdrawn.

PR #17 currently targets `feature/wps-inspired-forma-home-shell` and is therefore not compliant with the official workflow. Retargeting it to `main` before PR #15 merges would include parent feature changes in its diff. The compliant resolution is to sequence the work: complete and merge PR #15 only after the repository owner approves; then create a fresh icon branch from updated `main`, reapply only the icon-system changes, and open a new Draft PR targeting `main`. Do not merge or close another contributor's PR without coordination. PR #17 remains a known workflow exception requiring correction before it can be considered ready.

### 2. Requirement and architecture document names

The Master Standard lists `docs/REQUIREMENTS.md` and `docs/decisions/` as minimum-set examples. The repository already contains populated `docs/REQUIREMENTS_BASELINE.md` and `docs/adr/`. Keep these as canonical records and cross-reference them; avoid parallel empty documents or splitting decision history. The standard also calls for risk and release records; this reconciliation adds a risk register and release-record entry point.

### 3. Architecture status

The architecture page distinguishes verified current implementation from target architecture and unapproved engine choices. It does not treat future modules or planned capabilities as implemented.

### 4. Rust scope

ADR-0007 remains authoritative: Kotlin/Compose is the Android host; Rust is only a candidate for isolated specialist processing after representative benchmarks. No Rust runtime, NDK, JNI, or native dependency is approved. The icon renderer and current UI work do not justify Rust.

### 5. Verification status

The latest checked Android CI runs on PR #15, #16, and #17 completed successfully on the listed head commits:
- PR #15, commit `9316f6136c36e5a13eee8f695e9493b182e6c9f4`: [run 51775956666](https://github.com/sudo-love-me/FORMA/actions/runs/51775956666).
- PR #16, commit `0d69ed3651dd847b5320c5c7388d3e99cbb2152d`: [run 51778364543](https://github.com/sudo-love-me/FORMA/actions/runs/51778364543).
- PR #17, commit `64e6e7e90f040c1a231f2d101c8d24ffa4f83954`: [run 51779529445](https://github.com/sudo-love-me/FORMA/actions/runs/51779529445).

These are automated CI results only. They do not establish physical-device verification, user acceptance, release readiness, or approval to merge. PR #15's known placeholders and PR #17's icon accessibility/theme behavior still require review. PR #18's own CI must pass on its final head before this documentation change is considered verified.

## Remaining reconciliation work

- Correct the dependent icon PR workflow after its prerequisite is merged; no policy exception is assumed.
- Complete physical-device validation and record test reports.
- Correct and expand requirement-to-test traceability.
- Maintain risk owners, mitigations, residual risks, and review dates.
- Add release records when a release candidate exists; do not fabricate release evidence.
- Review the Master Standard at least every six months and after material architecture changes.
