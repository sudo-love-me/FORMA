# FORMA — Verification Log

This log distinguishes exact commit verification from older historical runs. A queued, skipped or unrun job is never recorded as a pass.

## Current main — passed

- **Workflow:** [Android CI run #1149](https://github.com/sudo-love-me/FORMA/actions/runs/52096374232)
- **Commit:** `e35c76667624e91ca19218101681ded59fd14a91`
- **Result:** successful.
- **Build, unit tests, Android lint and emulator smoke test:** passed.
- **OSV dependency scan:** skipped on this push.
- **GitHub Dependency Review:** skipped because its dependency-graph prerequisite is not enabled.
- **Physical devices:** not tested.

## Merged PR verification

| PR | Merge commit | Exact-head evidence |
|---|---|---|
| #60 Android CI security hardening | `9a5ce499d6742002302e8b68a857b8669d9549aa` | Android build/tests/lint/APK/emulator and OSV scan of `app/gradle.lockfile` passed on PR head |
| #62 encrypted async drafts | `d063fcfd32fe43ed0c6b1f3d0b45d58fdb2da4cc` | Android build/tests/lint/emulator passed on PR head |
| #63 PDF resource hardening | `3611cd4f391925a3592e0465d1952ae8f330e45f` | PR Android CI passed; combined main verification later passed |
| #66 CSV hardening and draft recovery | `03dc44452ec223e7726ddad365711bbbf7750ab4` | Android build/tests/lint/emulator and OSV checks passed on PR head |

## Open or superseded work

- PR #71 documentation reconciliation: revision `b3f6d20e83ddaadddda379fc42397a64868df8bb` was tested by exact-head run [#1160](https://github.com/sudo-love-me/FORMA/actions/runs/52097836317); the Android build/test/lint/emulator and OSV jobs were in progress at the time of this log entry. Later documentation-only commits must receive their own exact-head CI run. The branch is based on current main and contains documentation only.

- PR #68 SAF browser: exact-head run [#1136](https://github.com/sudo-love-me/FORMA/actions/runs/52094431556) passed, but branch is stale/conflicting against current main. Reconciliation and a new exact-head run are required.
- PR #29 PDF planning: closed after its plan, requirements baseline and ADR-0009 were incorporated into PR #71.
- PR #65 SAF browser: closed as superseded; not merged.
- PR #58 governance docs: closed as superseded by PR #71.
- PR #46 presentation templates: closed as duplicate; current main already contains template source/tests and the preview/use flow.
- PR #67 Sheets: closed without merge; do not count its old run as main evidence.

## Dependency coverage limitation

The OSV job scans `app/gradle.lockfile` only. The optional GitHub Dependency Review job is skipped when the repository dependency graph is unavailable. Plugin, buildscript and other resolved dependency graphs require additional coverage before making a comprehensive supply-chain assurance claim.

## Physical-device verification

- Samsung Galaxy A33: **Not Run**.
- Samsung Galaxy A07: **Not Run**.

Record Android version, app commit, test case, exact result, logs with PII removed, and any defect. Emulator testing is not physical-device acceptance testing.
