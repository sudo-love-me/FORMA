# FORMA current task register

**Last reconciled:** 2026-12-25  
This is a short operational register, not a replacement for the roadmap or GitHub issues. PR status must be checked live before acting.

## Open pull requests

| PR | Scope | Current state | Dependency / next gate |
| --- | --- | --- | --- |
| [#15](https://github.com/sudo-love-me/FORMA/pull/15) | Home workspace, navigation, brand shell | Draft; latest Android CI passed | Review implementation and known placeholders; physical Galaxy A33/A07 testing |
| [#16](https://github.com/sudo-love-me/FORMA/pull/16) | PDF preview memory bound and page-number validation | Draft; latest Android CI passed | Code review; physical-device and representative PDF corpus tests |
| [#17](https://github.com/sudo-love-me/FORMA/pull/17) | Bundled Material Symbols SVG icon system | Draft; latest Android CI passed | Currently targets #15 branch and violates official PR-target policy; after #15 merges, recreate icon-only change from updated main in a fresh branch and PR to main; verify accessibility/theme rendering |

## P0 — before release or broader feature work

- [ ] Review and resolve PR #15, #16, and #17 in dependency order; do not merge without repository-owner approval.
- [ ] Run physical-device acceptance scenarios on Samsung Galaxy A33 and A07.
- [ ] Verify SAF persistence, revocation, provider deletion, and Save As failure/cancellation with multiple providers.
- [ ] Verify draft recovery, force-stop/restart, PDF rendering, clipboard/keyboard, accessibility, and compact layouts.
- [ ] Reconcile requirements-to-test links and record actual results.
- [ ] Complete a scoped threat model and dependency/licence review for release scope.

## P1 — product and engineering baseline

- [ ] Team review of this repository documentation against the two official source documents; any future policy amendment must follow the formal collaborative revision process.
- [ ] Approve the architecture and requirements baseline; resolve proposed versus implemented status labels.
- [ ] Maintain the canonical requirement file `docs/REQUIREMENTS_BASELINE.md` and traceability matrix.
- [ ] Expand test identifiers and acceptance criteria for critical workflows.
- [ ] Maintain a risk register with owner, mitigation, and residual risk.
- [ ] Review the current home-shell placeholders and define implementation priorities.

## P2 — planned capabilities

- [ ] Evaluate PDF zoom, rotation, search, selection, annotations, and forms.
- [ ] Evaluate office-engine candidates before claiming DOCX/XLSX/PPTX/ODF editing.
- [ ] Run a benchmark-backed Rust feasibility spike only if a specialist processing workload justifies it under ADR-0007.
- [ ] Continue local-AI runtime/model evaluation without adding a production runtime or cloud fallback prematurely.
- [ ] Define image/vector editing scope and evaluate engines.
- [ ] Review desktop architecture before Windows/Linux implementation.

## Task hygiene

Every new task should state the user problem, measurable acceptance criteria, affected requirement IDs, owner/participants, dependencies, security/privacy/accessibility impact, test plan, and completion evidence. Mark work complete only when evidence is recorded.
