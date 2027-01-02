# Official Release and Signing Security Policy

**Status:** Proposed operational policy; requires governance approval.
**Applies to:** FORMA development previews and any future official production distribution.

## 1. Purpose

Protect users from counterfeit or tampered builds while allowing broad open-source participation. Source contribution, project governance, production signing and distribution identity are separate responsibilities.

## 2. Current legal and financial status

- FORMA currently operates as an unincorporated open-source project.
- FORMA is not currently an SEC-registered corporation, foundation or legally incorporated nonprofit.
- No legal distributor, official Google developer-account representative or production signing authority has been designated.
- The current project phase has a zero-spending constraint. This policy does not authorize incorporation, paid registration, paid accounts, paid services, fundraising or financial commitments.
- Do not claim SEC registration, BIR tax exemption, charitable status, donee institution status or donor tax deductibility.
- Development previews may use available free infrastructure subject to quotas, expiry, provider terms and security review. A development-preview APK is not an official production release.

## 3. Authority

- The founder, `sudo-love-me`, is the sole current product decision-maker and maintainer under the Team Governance Policy.
- `sudo-love-me` retains final authority to merge into `main` under the current governance policy.
- No corporate membership, shareholding, trusteeship or officer role is created by these project arrangements.
- No contributor obtains production signing or developer-account access merely by contributing code.
- A future official release authority and legally responsible distributor must be explicitly designated before production distribution.

Any change to these authority boundaries must be documented and explicitly approved by the founder.

## 4. Credential and key custody

- Production private signing keys, keystores, passwords, upload keys, account recovery codes and access tokens MUST NOT be stored in Git, issue trackers, pull-request comments, public artifacts, app resources or ordinary logs.
- Production secrets MUST be stored in an approved secret manager or protected CI environment with least-privilege access and auditability before production release.
- Debug keys MUST be distinct from production keys.
- Access MUST be limited to the founder or another explicitly designated release operator and reviewed periodically.
- Key backups MUST be encrypted, access-controlled, recoverable and tested.
- The public repository may contain a verified public certificate fingerprint and package identifier; it must never contain private key material.
- Do not create or purchase production signing infrastructure under the current zero-spending constraint.

## 5. Pull-request and CI trust boundaries

- Fork pull requests and other untrusted changes MUST run without production signing secrets.
- Any future release jobs MUST run only from reviewed protected revisions and protected environments.
- Workflow changes, third-party actions, build plugins and dependencies are part of the trusted computing base and require documented solo-maintainer diff review plus automated checks. High-impact changes require additional independent assurance where feasible (for example reproducible builds, static/dynamic analysis or an external audit); this is not a mandatory second-human-approval gate and must not be represented as one.
- Pin CI actions to immutable commit SHAs and review version changes.
- Use least-privilege GitHub permissions; read-only permissions are the default for validation jobs.
- Do not execute untrusted pull-request artifacts in a privileged release job. A green validation workflow is not a substitute for explicit maintainer authorization.
- Do not publish a release merely because a CI workflow is green; release approval and artifact verification are separate gates.
- The former dependency-metadata job that wrote directly to `main` must remain removed. CI validation must use read-only permissions and must not push generated dependency metadata.
- Strict Gradle dependency verification is required for the Android build. A read-only GitHub Dependency Review job is available but is intentionally skipped until the repository owner enables Dependency Graph under Settings → Code security and analysis → Dependency graph and sets repository variable `FORMA_DEPENDENCY_GRAPH_ENABLED=true`. Do not claim vulnerability-review coverage or require that status check before the prerequisite is enabled.

## 6. Development-preview evidence

Each available development-preview build should retain, where supported by free infrastructure:
- Version or workflow run identifier.
- Source commit SHA and branch.
- Workflow reference and build environment.
- Test results and explicitly skipped checks.
- Artifact SHA-256 digest.
- Expiry/retention limitations.
- Known issues and a clear statement that the artifact is a development preview.

Logs and records MUST NOT contain private signing material, user documents, credentials or unnecessary personal data.

## 7. Future official Android identity and distribution

Before any official production distribution:
- The legally responsible distributor and authorized representative must be documented.
- The distributor must complete applicable verification and app-registration requirements for the chosen channel.
- The project must verify permanent package identity and signing-certificate ownership.
- Production signing credentials must be protected and recovery-tested.
- No contributor should be asked for identity documents as a condition of submitting code.
- Independent forks must use their own package/signing/distribution identity and must not represent themselves as official FORMA builds.
- Current Google requirements, fees, deadlines and eligibility must be checked against official documentation and the actual authorized developer console at that time.

These are deferred release gates, not current spending instructions.

## 8. Incident response

If a signing credential, developer account or release workflow is suspected compromised:
1. Pause affected releases and disable affected privileged workflows.
2. Revoke exposed tokens and sessions; preserve non-sensitive audit evidence.
3. Determine affected repositories, commits, artifacts, versions and distribution channels.
4. Contact the distribution provider and follow its recovery or key-upgrade process.
5. Publish a clear security advisory and user action only after confirming impact.
6. Restore release operations only after credential recovery, workflow review and a verified clean release.
7. Add regression controls and record the incident and residual risk.

Never delete evidence or silently replace a compromised release.

## 9. Release gate

An official production release is blocked until all are true:
- A legally responsible distributor and authorized representative are documented.
- Applicable developer verification and app registration are verified.
- Permanent package ID and signing certificate match the release inventory.
- Production signing credentials are protected and recovery is tested.
- Untrusted PR jobs cannot access production secrets.
- Required tests, security review and artifact digest checks pass.
- Release notes, rollback guidance and incident contacts are prepared.

Until these conditions are met, only clearly labelled development previews may be produced using available project infrastructure.

## 10. Review

Review at least every six months and after changes to project governance, legal status, package identity, signing keys, CI provider or distribution channels.


### Android developer verification — current distribution planning note

As of 27 December 2026, Google states that verification protections began on 30 September 2026 for participating stores in Brazil, Indonesia, Singapore and Thailand on certified Android devices, with global expansion in 2027. Google documents ADB and an Advanced Flow for power users; do not describe the change as a universal ban on sideloading.

For official distribution, the publisher is responsible for registration and verification. Google Play automatically registers most apps; verify FORMA's status in Play Console. Outside Google Play, the publisher uses Android Developer Console. A full account has a published US$25 fee. Limited distribution is free for up to 50 devices without government ID, but is not a public mass-distribution path. Philippine personal verification requires a Filipino government-issued photo ID and matching proof of address. Organization verification requires legal registration documents, an authorized representative's government ID and a D-U-N-S number; Google says D-U-N-S registration is free. Contributors do not need to complete publisher verification merely to contribute code or build local debug APKs.

Official references:
- https://developer.android.com/developer-verification
- https://support.google.com/android-developer-console/answer/16641046
- https://support.google.com/android-developer-console/answer/16640818
- https://support.google.com/android-developer-console/answer/16501669?co=GENIE.CountryCode%3DPH
- https://support.google.com/android-developer-console/answer/16561738


### Android developer verification — refreshed official guidance (2 January 2027)

Google's current Android Developer Console guidance distinguishes limited distribution from full distribution:

- A **limited distribution** account is personal-account-only, has no registration fee and allows up to 50 authorized devices. It is intended for a closed group, not unrestricted public distribution. It does not require a government ID, but setup still uses a Google account with 2-Step Verification, a Google payments profile and verified contact details. The payments profile carries the account holder's legal name/address.
- A **full distribution** account has a one-time US$25 registration fee and no install-count limit. Identity verification requirements vary by account type and country. For an individual in the Philippines, Google's country-specific guidance lists a Filipino government-issued photo ID and matching proof of address. An organization account requires organization registration documents and an authorized representative's government-issued photo ID, and uses a D-U-N-S number.
- Google's published rollout says protections began on 30 September 2026 in Brazil, Indonesia, Singapore and Thailand for participating stores, with global expansion during 2027. The Philippines is not listed among the initial rollout countries; Google has not specified a Philippines-specific enforcement date in the cited rollout page. Do not infer that GitHub APK installation in the Philippines is either currently blocked or permanently exempt.
- The publisher must check the actual Android Developer Console status and current country rollout immediately before distribution. The chosen GitHub APK route does not remove these platform requirements.

Official references:
- [Android Developer Console account plans and fees](https://support.google.com/android-developer-console/answer/16604405)
- [Android developer verification rollout and limited distribution](https://support.google.com/android-developer-console/answer/16561738)
- [Required account information](https://support.google.com/android-developer-console/answer/16640818)
- [Philippines identity documents](https://support.google.com/android-developer-console/answer/16501669?co=GENIE.CountryCode%3DPH)
- [Developer identity verification process](https://support.google.com/android-developer-console/answer/16641416)

No account has been created, no package has been registered, no fee has been paid and no identity documents have been submitted for FORMA. The zero-spending constraint remains in force. This note is a release-planning record, not authorization to register, pay or submit identity information.
