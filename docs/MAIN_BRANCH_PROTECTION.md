# Protect main — Repository Ruleset Configuration Record

**Status:** Observed configuration and required owner action  
**Repository:** sudo-love-me/FORMA  
**Branch target:** refs/heads/main  
**Last inspected:** 27 December 2026  
**Active ruleset ID:** 30490710 (Protect main)

## 1. Observed configuration

The active repository ruleset was read through the GitHub API. The relevant observed rules are:

| Control | Observed state |
|---|---|
| Ruleset enforcement | Active |
| Target | refs/heads/main |
| Pull request required | Yes |
| Required approving reviews | 1 |
| Dismiss stale approvals after pushes | Yes |
| Require approval of latest push | Yes |
| Require review-thread resolution | Yes |
| Block branch deletion | Yes |
| Block non-fast-forward updates | Yes |
| Update rule | Present |
| Required CI status checks | None configured |
| Bypass actor | Repository role ID 5, pull-request-only bypass mode |

The one-approval and latest-push-approval requirements cannot be satisfied by the current solo-maintainer model. The ruleset also lacks a required CI status check, so a green workflow is not currently a merge gate on main.

## 2. Required target configuration

The repository owner should edit the existing ruleset rather than create a second overlapping ruleset.

| Control | Required target |
|---|---|
| Pull request required | Keep enabled |
| Required approving reviews | Set to 0 |
| Dismiss stale approvals | Not required when approvals are 0; may remain enabled |
| Require approval of latest push | Disable |
| Require review-thread resolution | Keep enabled |
| Block branch deletion | Keep enabled |
| Block non-fast-forward updates | Keep enabled |
| Update rule | Keep enabled so direct branch updates remain restricted |
| Required status checks | Add **Build, test, and emulator smoke test** and **OSV dependency vulnerability scan** |
| Status-check source | GitHub Actions |
| Require branch to be up to date | Enable, if available in the ruleset UI |
| Bypass actor | Prefer no bypass actors. Remove repository role ID 5 if the ruleset UI permits; if an emergency bypass is retained, restrict it to pull requests and document it as a residual risk. Never use it to bypass failed CI. |

The exact status-check contexts were read from successful PR #60 run #1012 check-runs: **Build, test, and emulator smoke test** and **OSV dependency vulnerability scan**, both from GitHub Actions. Do not substitute the workflow display name **Android CI** or the skipped **Dependency vulnerability review** job.

## 3. Owner-only manual action

The connected repository integration can read the ruleset but does not expose a ruleset-write operation. No settings change has been made.

The owner must:

1. Open the FORMA repository on GitHub.
2. Open **Settings → Rules → Rulesets**.
3. Open the active **Protect main** ruleset (ID 30490710).
4. In the pull-request rule, set required approving reviews to **0** and disable **Require approval of the most recent reviewable push**.
5. Keep **Require conversation resolution before merging** enabled.
6. Add the required status check **Build, test, and emulator smoke test** from **GitHub Actions**.
7. Add the required status check **OSV dependency vulnerability scan** from **GitHub Actions**.
8. Enable the option requiring the branch to be up to date before merging, if offered.
9. Keep deletion and non-fast-forward protections enabled, and keep the update restriction that requires changes to go through a pull request.
10. Remove the existing repository-role bypass actor if the UI permits. If GitHub requires an emergency bypass actor, keep it pull-request-only and record that it can weaken enforcement; never use it to merge a failing check.
11. Save the ruleset.
12. Re-read the ruleset and verify the saved JSON shows zero required approvals, latest-push approval disabled, the exact CI status check configured, the retained protections, and the intended bypass configuration.

Do not use a bypass to merge a failing or unverified change. Do not weaken protections merely to clear a blocked PR.

## 4. Verification evidence and limitations

- Android CI run #1012 completed successfully on PR #60 head `a0f2baff158478039b98375e14c3034cf9efbfaf`.
- The check-run names were verified as **Build, test, and emulator smoke test** and **OSV dependency vulnerability scan**; both concluded success.
- PR #60's workflow uses contents: read, immutable action SHA pins, persist-credentials: false, and contains no direct push or dependency-metadata generation step.
- A required check configured in the ruleset only protects commits after the ruleset is saved. It does not retroactively make PR #60's current checks a merge gate.
- This document is evidence and an instruction for the owner; it is not evidence that the ruleset has already been changed.
