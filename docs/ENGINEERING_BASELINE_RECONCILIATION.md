# FORMA engineering baseline reconciliation

**Date:** 2026-12-25  
**Purpose:** Reconcile the uploaded *Team Governance & AI-Assisted Development Policy* and *FORMA Master Design & Engineering Standard v1.0* with the repository's existing documentation and live Android implementation.

## Authority and source hierarchy

1. The brothers' adopted product decisions govern product direction.
2. The Team Governance policy governs team decision rights and repository merge authority.
3. The Master Design & Engineering Standard governs requirements, design, architecture, verification, risk, and documentation discipline.
4. Repository ADRs govern accepted technical decisions within their stated scope.
5. `docs/PROJECT_STATUS.md`, `docs/VERIFICATION_LOG.md`, and the source code describe implementation and evidence; specifications are not proof of implementation.

If a repository note conflicts with an adopted team policy, the adopted policy wins until the team formally revises it. This PR proposes clarifications; it does not unilaterally adopt a governance amendment.

## Canonical document map

| Required subject | Canonical repository record | Reconciliation |
| --- | --- | --- |
| Team governance | `docs/TEAM_GOVERNANCE.md` | Repository-readable copy; review against source policy |
| AI assistant rules | `docs/AI_DEVELOPMENT_RULES.md` | New controlled implementation rules |
| Architecture | `docs/ARCHITECTURE.md` | Updated to distinguish current implementation from target design |
| Requirements | `docs/REQUIREMENTS_BASELINE.md` | Retain existing filename; do not create a competing `REQUIREMENTS.md` |
| Traceability | `docs/TRACEABILITY.md` | Existing canonical matrix |
| Testing | `docs/TEST_STRATEGY.md` and `docs/VERIFICATION_LOG.md` | Strategy defines evidence; log records actual outcomes |
| Security/privacy | `docs/SECURITY_PRIVACY.md` and `SECURITY.md` | Engineering baseline plus vulnerability reporting process |
| ADRs | `docs/adr/` | Canonical location; use sequential `ADR-NNNN` names |
| Roadmap | `docs/ROADMAP.md` | Strategic sequence; not a current task board |
| Tasks | `TASKS.md` | Short operational list; GitHub issues remain suitable for detailed work |
| Current state | `docs/PROJECT_STATUS.md` | Implementation status and known limitations |
| Test evidence | `docs/VERIFICATION_LOG.md` | Exact CI, emulator, device, and acceptance evidence |

## Conflicts and resolutions

### 1. Pull-request target versus dependent PRs

The source governance policy says every PR targets `main`. PR #17 currently targets the home-shell branch because its icon changes depend on PR #15. Retargeting #17 directly to `main` before #15 merges would make the home-shell changes part of its diff and duplicate the parent work.

**Proposed resolution:** keep `main` as the default PR target and permit a narrowly controlled stacked-PR exception for genuine dependencies. The child must identify its parent, remain Draft, merge after the parent, then be retargeted to `main` and reverified. This is a proposed policy clarification requiring collaborative adoption; it is not represented as already approved. PR #15 and #16 already target `main`.

### 2. Requirement and architecture document names

The standard refers generically to `docs/REQUIREMENTS.md` and `docs/decisions/`; the repository already has `docs/REQUIREMENTS_BASELINE.md` and `docs/adr/`. Keep the existing populated canonical files and link them. Do not create parallel empty documents or split decision history.

### 3. Architecture status

The former architecture page described Kotlin, Compose, SAF, and PdfRenderer as proposed even though they are already present in the Android implementation. It now labels verified current implementation separately from future target architecture and unapproved engine choices.

### 4. Rust scope

ADR-0007 remains authoritative: Kotlin/Compose is the Android host; Rust is only a candidate for isolated specialist processing after representative benchmarks. No Rust runtime, NDK, JNI, or native dependency is approved. The icon renderer and current UI work do not justify Rust.

### 5. Verification status

Latest CI runs on the current PR heads completed successfully:
- PR #15, commit `9316f6136c36e5a13eee8f695e9493b182e6c9f4`: [run 51775956666](https://github.com/sudo-love-me/FORMA/actions/runs/51775956666).
- PR #16, commit `0d69ed3651dd847b5320c5c7388d3e99cbb2152d`: [run 51778364543](https://github.com/sudo-love-me/FORMA/actions/runs/51778364543).
- PR #17, commit `64e6e7e90f040c1a231f2d101c8d24ffa4f83954`: [run 51779529445](https://github.com/sudo-love-me/FORMA/actions/runs/51779529445).

All three runs report completed/success. This does not establish physical-device verification, user acceptance, release readiness, or approval to merge. PR #15's known placeholder workflows and PR #17's icon accessibility/theme behavior still require review.

## Remaining reconciliation work

- Team review and adoption of the proposed stacked-PR exception, if accepted.
- Update the long-form project status and verification log with the three latest run results.
- Complete physical-device validation and record test reports.
- Confirm requirements/traceability coverage for new UI, icon, and PDF constraints.
- Maintain an explicit risk register and link it to requirements and PRs.
- Review the supplied master standard against future changes at least every six months and after material architecture changes.
