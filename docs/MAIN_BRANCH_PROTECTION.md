# Protect main — Repository Ruleset Configuration Record

**Status:** Active ruleset verified; CI merge-gate configuration remains incomplete  
**Repository:** sudo-love-me/FORMA  
**Branch target:** refs/heads/main  
**Last inspected:** 27 December 2026  
**Active ruleset ID:** 30490710 (Protect main)

## 1. Current observed configuration

The active ruleset was re-read after the founder updated the solo-maintainer review settings.

| Control | Current state |
|---|---|
| Ruleset enforcement | Active |
| Target | refs/heads/main |
| Pull request required | Yes |
| Required approving reviews | 0 |
| Dismiss stale approvals after pushes | Enabled |
| Require approval of latest reviewable push | Disabled |
| Require conversation resolution | Enabled |
| Restrict updates | Enabled |
| Restrict deletions | Enabled |
| Block force pushes | Enabled |
| Allowed merge methods | Merge, Squash, Rebase |
| Required CI status checks | None configured |
| Bypass actor | Repository role ID 5, pull-request-only bypass mode |

The zero-approval configuration matches the current governance model: one founder, one decision-maker and no second human reviewer. Conversation resolution and branch lifecycle protections remain enabled.

## 2. Remaining required configuration

**The ruleset still does not require CI checks.** Until status checks are added, successful CI is manually verified evidence, not an enforced merge gate.

Add these exact GitHub Actions status-check contexts:

1. **Build, test, and emulator smoke test**
2. **OSV dependency vulnerability scan**

Do not select the skipped **Dependency vulnerability review** job or the workflow display name **Android CI**. The two named jobs above are the checks that have completed successfully on the validated PR heads.

If the ruleset UI offers it, require the branch to be up to date before merging. Keep the existing pull-request, conversation-resolution, update, deletion and force-push protections.

The bypass actor remains repository role ID 5 with pull-request-only mode. Prefer removing bypass actors if the UI permits. If an emergency bypass is retained, document it as residual risk and never use it to bypass failed or missing CI.

## 3. Owner-only action

The connected GitHub integration can read this ruleset but does not expose a ruleset-write operation. The owner must add the two required status checks in **Settings → Rules → Rulesets → Protect main**, save, then re-read the ruleset to verify that both exact contexts are required.

No further approval-count change is needed. Do not re-enable a second-person approval requirement while the project has no second human reviewer.

## 4. Verification evidence and limitations

- PR #60 exact-head run #1012 passed strict Gradle dependency verification, Android build, unit tests, lint, APK packaging, emulator launch and OSV scanning of `app/gradle.lockfile`.
- PR #63 exact-head run #1062 passed.
- PR #62 exact-head run #1135 passed.
- PR #66 exact-head run #1143 passed.
- PR #69 exact-head run #1148 passed, including Android instrumentation tests.
- Post-merge main run #1149 passed after PR #69.
- PR #70 SAF folder-browser run #1154 was queued/in progress at the time of this update; no pass is claimed for it.
- The optional GitHub Dependency Review job is skipped because the repository dependency-graph prerequisite is not enabled. The OSV workflow scans the Gradle app lockfile; it does not prove complete coverage of all plugin/buildscript dependencies.

A required status check only protects commits after the ruleset is saved. Until then, each merge must be gated by manual verification of the exact PR head and its successful check runs.
