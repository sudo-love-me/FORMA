# FORMA — Verification Log

This log distinguishes exact commit verification from historical runs. A queued, skipped or unrun job is never recorded as a pass.

## Current main — passed

- **Workflow:** [Android CI run #1149](https://github.com/sudo-love-me/FORMA/actions/runs/52096374232)
- **Commit:** `e35c76667624e91ca19218101681ded59fd14a91`
- **Result:** successful.
- **Build, unit tests, Android lint and emulator smoke test:** passed.
- **OSV dependency scan and GitHub Dependency Review:** skipped on this main push.
- **Physical devices:** not tested.

## Merged PR verification

| PR | Merge commit | Exact-head evidence |
|---|---|---|
| #60 Android CI security hardening | `9a5ce499d6742002302e8b68a857b8669d9549aa` | Run #1012: strict dependency verification, Android build/tests/lint/APK/emulator and OSV scan of `app/gradle.lockfile` passed |
| #62 encrypted async drafts | `d063fcfd32fe43ed0c6b1f3d0b45d58fdb2da4cc` | Run #1135: Android build/tests/lint/emulator passed |
| #63 PDF resource hardening | `3611cd4f391925a3592e0465d1952ae8f330e45f` | Run #1062: exact-head Android CI passed |
| #66 CSV hardening and draft recovery | `03dc44452ec223e7726ddad365711bbbf7750ab4` | Run #1143: Android build/tests/lint/emulator and OSV checks passed |
| #69 FORMA Sheets foundation | `e35c76667624e91ca19218101681ded59fd14a91` | Run #1148: exact-head CI passed, including `connectedDebugAndroidTest` |

## Open PR verification

- **PR #70 — read-only SAF folder browser:** head `e012085dc82549747dff2503b70965ba674669b0`; [run #1154](https://github.com/sudo-love-me/FORMA/actions/runs/52097089540) was in progress at the last check. Do not claim a pass until it completes.
- **PR #71 — documentation reconciliation:** head `a780152014c07620bef3c7d360f4836154f861cc`; [run #1161](https://github.com/sudo-love-me/FORMA/actions/runs/52097939296) was queued at the last check. Later documentation commits require a new exact-head run.
- **PR #68 SAF browser:** exact-head run #1136 passed, but the branch is stale/conflicting against current main. Do not merge without reconciliation and a new exact-head run.
- **PR #55/#56:** GridCraft evaluation/P.O.C. only; no production adoption evidence.

## Dependency coverage limitation

The OSV job scans `app/gradle.lockfile` only. The optional GitHub Dependency Review job is skipped when the repository dependency-graph prerequisite is unavailable. Plugin, buildscript and other resolved dependency graphs require additional coverage before making a comprehensive supply-chain assurance claim.

## Physical-device verification

- Samsung Galaxy A33: **Not Run**.
- Samsung Galaxy A07: **Not Run**.

Record Android version, app commit, test case, exact result, logs with PII removed and any defect. Emulator testing is not physical-device acceptance testing.
