# Protect main — Verified Ruleset Record

**Repository:** `sudo-love-me/FORMA`  
**Ruleset:** Protect main (ID `30490710`)  
**Last verified:** 27 December 2026  
**Target:** `refs/heads/main`

## Current API-verified configuration

| Control | Current state |
|---|---|
| Enforcement | Active |
| Pull request required | Yes |
| Required approving reviews | 0 |
| Dismiss stale approvals on push | Yes |
| Require approval of latest reviewable push | No |
| Require conversation resolution | Yes |
| Block deletion | Yes |
| Block non-fast-forward updates | Yes |
| Restrict direct updates | Yes |
| Allowed merge methods | Merge, Squash, Rebase |
| Required CI status checks | None configured |
| Bypass actor | Repository role ID 5; pull-request-only bypass mode |

The ruleset was read back from GitHub after the founder changed the approval settings. This is the saved state, not merely the requested state.

## Remaining merge-gate gap

The ruleset does not yet require CI status checks. Main post-PR77 Android CI run #1226 passed for commit `1f74ee1804e106596c65169dae230da3e737bc25`, but this run is not currently enforced as a merge prerequisite by the ruleset. OSV and Dependency Review were skipped on this push; exact-head PR #77 OSV passed.

Exact successful job names observed in the current Android CI workflow:
- `Build, test, and emulator smoke test`
- `OSV dependency vulnerability scan`

The OSV scan is currently configured for pull-request validation and scans `app/gradle.lockfile`; it does not cover every build/plugin dependency. GitHub Dependency Review is skipped because its repository dependency-graph prerequisite is not enabled. Do not claim comprehensive dependency scanning.

The GitHub integration available during this audit supports reading the ruleset but does not expose a ruleset-write action. The repository owner must add these two contexts in Settings → Rules → Rulesets → Protect main and then read back the saved configuration. No CI status-check rule has been added.

## Safeguards retained

Keep pull requests mandatory, direct updates restricted, deletion and force pushes blocked, and review-thread resolution enabled. Do not create a second overlapping ruleset or use bypass to merge failing or unverified code.
