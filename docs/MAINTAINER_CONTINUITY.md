# FORMA Maintainer Continuity and Emergency Recovery Plan

**Status:** Proposed operational procedure; founder adoption required  
**Maintainer:** sudo-love-me  
**Last reviewed:** 27 December 2026  
**Financial constraint:** Zero spending; this plan uses existing account and device capabilities only.

## 1. Purpose and limits

FORMA currently has one founder and repository maintainer. This document reduces the risk of losing access to the public repository or losing control of future release credentials. It does not create a successor, transfer intellectual property, appoint a legal representative, authorize spending, or grant anyone repository or signing access.

No successor or emergency co-maintainer is currently designated. A public open-source licence allows independent forks under its terms; it does not make a fork an official FORMA release.

## 2. Account recovery preparation

The maintainer should keep the following recovery controls current in the GitHub account and its associated email account:

- Use a unique, strong account password stored in a reputable password manager already available to the maintainer.
- Enable GitHub two-factor authentication using a passkey/security key or authenticator method supported by the account. Do not rely on SMS as the only factor.
- Generate GitHub recovery codes and store them offline in a physically secure location. Do not place recovery codes, passwords, private keys, or access tokens in this repository, issues, pull requests, screenshots, or ordinary notes.
- Keep access to the primary account email secure and recoverable, with its own multi-factor authentication.
- Maintain at least one recovery method that does not depend on the primary phone being available.
- Review active sessions, authorized OAuth applications, GitHub Apps, personal access tokens, SSH keys and deploy keys periodically. Revoke anything unrecognized or no longer needed.
- Keep account recovery material separate from the device that is normally used to access GitHub. Do not store the only copy on a phone that can be lost with the phone.

Do not create duplicate credentials merely to satisfy a checklist. Prefer the smallest set of supported recovery methods that can be tested safely.

## 3. Repository emergency response

If repository access or integrity is suspected to be compromised:

1. **Freeze:** Stop merges, releases and publication of new artifacts. Do not attempt to conceal or overwrite evidence.
2. **Secure the identity:** Recover the GitHub and email accounts through their official recovery procedures. Revoke suspicious sessions, tokens, OAuth grants, SSH keys, deploy keys and app authorizations.
3. **Inspect repository access:** Review collaborators, teams, outside collaborators, repository roles, rulesets, branch protections, webhooks, deploy keys, GitHub Apps and Actions workflow changes.
4. **Inspect CI trust:** Review workflow files, action SHA pins, permissions, environments, secrets access and recent workflow runs. Disable a compromised privileged workflow where account controls permit.
5. **Preserve evidence:** Record affected commit SHAs, workflow run IDs, artifact digests, release tags and timestamps. Avoid collecting user documents or other private data.
6. **Restore repository integrity:** Identify a known-good commit. Restore changes through a reviewed pull request where possible; do not bypass branch protections as a shortcut.
7. **Rotate release credentials:** If production signing or distribution credentials exist at that future time, follow the provider's revocation/key-upgrade procedure. Do not assume a repository password reset also rotates signing keys.
8. **Communicate:** Publish a factual advisory only after confirming the affected scope. Identify affected builds and user actions without exposing recovery secrets.
9. **Verify:** Re-run dependency verification, build, tests, security checks and artifact-digest checks before resuming releases.
10. **Record:** Document the incident, remediation, residual risk and regression controls.

If account recovery is not possible, use GitHub's official account recovery/support process. Do not give recovery codes or identity documents to contributors or AI assistants.

## 4. Production signing and distribution continuity

FORMA has no designated official distributor or production signing authority at this time. No production signing key, paid developer account or official release environment is authorized by this plan.

If official production distribution is considered later:

- Create a separate, founder-approved signing and distribution inventory.
- Keep production credentials out of source control, CI validation jobs, public artifacts and contributor workflows.
- Separate development/debug signing from production signing.
- Define encrypted backup, access control, recovery, revocation and key-rotation procedures before the first production release.
- Test recovery without exposing key material or relying on an unverified backup.
- Record the authorized distributor and release operator; contributors do not receive signing authority by default.
- Revisit the legal and financial requirements before making commitments.

## 5. Maintainer incapacity and succession

There is currently no named successor and no automatic succession mechanism.

If the founder becomes temporarily unavailable:

- Do not infer authority from a contributor's seniority, prior PR activity, or access to a fork.
- Keep production releases paused.
- Contributors may continue independent forks under the project's published licence, clearly identifying them as unofficial.
- Do not transfer repository ownership, signing credentials or legal rights without the actual owner's authorization and any required legal process.

If the founder chooses to designate a successor in the future, that decision must be recorded separately and must specify the exact scope of authority: repository administration, merge authority, product governance, legal ownership, signing, and distribution are distinct powers. Any transfer must comply with GitHub's current terms and applicable law. A repository transfer alone does not transfer third-party rights or automatically establish a legal nonprofit.

## 6. Periodic recovery check

At least every six months, and after a major account or governance change, the maintainer should verify:

- [ ] Primary GitHub account and associated email remain accessible.
- [ ] Two-factor authentication works and recovery methods are current.
- [ ] Offline recovery codes remain available and have not been exposed.
- [ ] Unrecognized sessions, tokens, keys, apps and collaborators are absent.
- [ ] The main ruleset and required CI checks match the documented policy.
- [ ] Production credentials remain absent until an explicit release plan authorizes them.
- [ ] Incident and maintainer-continuity documents reflect the current project state.

Record only the date and pass/blocked result. Never record the recovery codes, passwords, tokens, private keys or personal identity documents in the verification log.

## 7. No-spend boundary

This plan does not authorize paid password managers, hardware security keys, paid backup services, incorporation, legal services, paid developer accounts, or any other expenditure. If a recommended control cannot be implemented with existing resources, record it as a residual risk rather than silently introducing a cost.
