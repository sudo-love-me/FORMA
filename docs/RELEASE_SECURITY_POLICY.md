# Official Release and Signing Security Policy

**Status:** Proposed operational policy; requires governance approval and completion of the release-readiness checklist.
**Applies to:** Official FORMA Android builds and future official distribution channels.

## 1. Purpose

Protect users from counterfeit or tampered official builds while allowing broad open-source participation. Source contribution, repository governance, production signing and distribution identity are separate responsibilities.

## 2. Authority

- The three brothers retain equal product decision-making authority under the Team Governance Policy.
- `sudo-love-me` retains final authority to merge into `main` under the current governance policy.
- A designated release authority operates official release credentials only after the team has documented who is legally authorized to distribute FORMA.
- No contributor obtains production signing or Google developer-account access merely by contributing code.

Any change to these authority boundaries must be documented and approved under the team's governance process.

## 3. Credential and key custody

- Production private signing keys, keystores, passwords, upload keys, Google account recovery codes and access tokens MUST NOT be stored in Git, issue trackers, pull-request comments, public artifacts, app resources or ordinary logs.
- Production secrets MUST be stored in an approved secret manager or protected CI environment with least-privilege access and auditability.
- Debug keys MUST be distinct from production keys.
- Access MUST be limited to named, authorized release operators and reviewed periodically.
- Key backups MUST be encrypted, access-controlled, recoverable and tested. A backup that cannot be restored is not a recovery plan.
- The public repository may contain the public certificate fingerprint and package identifier after verification; it must never contain private key material.
- Rotate credentials after suspected exposure, personnel changes affecting access, or provider-required events. Assess whether signing-key rotation is supported and its effect on app-update continuity before acting.

## 4. Pull-request and CI trust boundaries

- Fork pull requests and other untrusted changes MUST run without production signing secrets.
- Release jobs MUST run only from reviewed protected revisions and protected environments.
- Workflow changes, third-party actions, build plugins and dependencies are part of the trusted computing base and require review.
- Pin CI actions to immutable commit SHAs and review version changes.
- Use least-privilege GitHub permissions; read-only permissions are the default for validation jobs.
- Do not execute untrusted pull-request artifacts in a privileged release job.
- Do not publish a release merely because a CI workflow is green; release approval and artifact verification are separate gates.

## 5. Release evidence

Each official release record MUST include:
- Version and release date.
- Source commit SHA and protected branch/tag.
- Workflow run reference and build environment.
- Dependency/SBOM or dependency inventory where available.
- Test results and explicitly skipped checks.
- Artifact SHA-256 digest.
- Android application ID and signing certificate fingerprint.
- Distribution channel and official download location.
- Known issues, rollback/withdrawal guidance and release approver.

Logs and release records MUST NOT contain private signing material, user documents, credentials or unnecessary personal data.

## 6. Android identity and distribution

- The official distributor must use its real legal identity and complete the then-current Google verification and app-registration process.
- The project must verify package name and signing-certificate ownership before registering an application.
- No contributor should be asked for identity documents as a condition of submitting code.
- Independent forks must use their own package/signing/distribution identity and must not represent themselves as official FORMA builds.
- Google requirements must be checked against current official documentation and the actual developer console; this policy does not promise any particular fee, deadline, eligibility or exemption.

## 7. Incident response

If a signing credential, developer account or release workflow is suspected compromised:

1. Pause official releases and disable affected privileged workflows.
2. Revoke exposed tokens and sessions; preserve non-sensitive audit evidence.
3. Determine affected repositories, commits, artifacts, versions and distribution channels.
4. Contact the distribution provider and follow its recovery or key-upgrade process.
5. Publish a clear security advisory and user action only after confirming impact.
6. Restore release operations only after credential rotation/recovery, workflow review and a verified clean release.
7. Add regression controls and record the incident and residual risk.

Never delete evidence or silently replace a compromised release.

## 8. Pre-release gate

An official production release is blocked until all are true:
- Legal distributor and authorized representative are documented.
- Google/app registration status is verified for the intended distribution path.
- Package ID and signing certificate match the release inventory.
- Production signing credentials are protected and recovery is tested.
- Untrusted PR jobs cannot access production secrets.
- Required tests, security review and artifact digest checks pass.
- Release notes and rollback/incident contacts are prepared.

## 9. Review

Review at least every six months and after changes to project ownership, developer account, package identity, signing keys, CI provider or distribution channels.
