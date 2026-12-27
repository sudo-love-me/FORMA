# ADR-0002: Open-Source Governance and Official Release Integrity

- **Status:** Proposed — requires approval by the three product decision-makers; no legal entity or Google developer account is designated by this ADR.
- **Date:** 27 December 2026
- **Scope:** Source contributions, project governance, official application identity, signing, build and distribution.

## Context

FORMA is an open-source Android-first project licensed under Apache-2.0. The project expects contributions from developers outside the founding team. Android developer verification and app-registration requirements make it important to distinguish the identity of an official distributor from the identities of people who contribute source code.

The existing Team Governance Policy establishes three equal product decision-makers and reserves final merge authority to the repository owner, `sudo-love-me`. The Master Design & Engineering Standard requires signing and deployment configuration to be controlled outside public source control.

A contributor should not need to provide government identification to FORMA, join the official developer account, obtain production signing credentials, or become an administrator merely to submit code.

## Decision

Adopt four separate control planes:

1. **Source-code contribution:** Open to the public under the project's published licence and contribution rules. Contributors use forks or authorized feature branches and submit pull requests. Contributions are reviewed and tested before inclusion.
2. **Project governance:** Product direction remains with the three brothers as equal product decision-makers. Repository merge authority remains with `sudo-love-me` under the current policy. Community maintainers may be delegated scoped review or maintenance tasks only through a documented governance change; delegation does not silently transfer final merge or product authority.
3. **Official application signing:** Production signing credentials are controlled by a designated release authority and are never distributed to contributors, committed to source control, embedded in the application, or placed in ordinary CI logs/artifacts. Debug signing is separate from production signing.
4. **Official distribution identity:** The legal person or organization that actually owns or is authorized to publish official FORMA releases is responsible for the applicable Google developer verification, app registration, store account, and distribution obligations. This ADR does not presume that such an entity currently exists or select an individual as its legal representative.

Independent forks remain independent projects. Fork maintainers are responsible for their own branding, package identity, signing credentials, verification and distribution obligations. They must not imply that an independently signed build is an official FORMA release.

## Release trust model

```text
Public contributors
       |
       v
Fork / pull request
       |
       v
Automated checks + human review
       |
       v
Approved main branch (repository governance)
       |
       v
Controlled release workflow
       |
       +--> provenance: source commit, workflow, dependencies, artifact digest
       |
       v
Authorized production signing (restricted custody)
       |
       v
Official distribution account / channel
```

The public repository and CI system are not trusted to hold production private keys. The official release workflow must use narrowly scoped credentials, protected environments, explicit approvals where supported, and auditable access. Build jobs for untrusted pull requests must not receive signing secrets.

## Mandatory controls

### Contribution and review
- Keep contribution instructions, licence terms, code of conduct and security reporting instructions public and consistent.
- Require focused pull requests, review, tests and dependency/licence review.
- Do not grant write, maintain or admin access merely to enable contributions.
- Use least privilege and periodically review collaborators and GitHub App permissions.
- Treat all pull-request code, workflow changes, actions, dependencies and artifacts as untrusted until reviewed.

### Package and signing identity
- Record the production Android application ID and signing-certificate SHA-256 fingerprint in a restricted release inventory, not private key material.
- Establish a documented signing-key custody, backup, recovery, rotation and incident process before the first public production release.
- Prefer a managed signing arrangement where it meets the project's distribution and recovery requirements. Keep upload credentials separate from app-signing private keys when the distribution platform provides that separation.
- Never reuse debug keys for production.
- Do not change application ID or production signing identity casually; evaluate migration and update continuity first.
- Verify the signing certificate and artifact digest for every release.

### Release pipeline
- Build official releases only from reviewed, protected source revisions.
- Pin third-party CI actions to immutable commit SHAs; review updates.
- Separate untrusted PR validation from privileged release jobs.
- Do not expose signing credentials to fork-originated workflows or untrusted code.
- Produce release notes, source commit, build workflow reference, dependency inventory, artifact digest and test evidence.
- Preserve release artifacts and records according to a documented retention policy.
- Provide a withdrawal/incident procedure for compromised credentials or a malicious release.

### Distribution and developer verification
- Confirm current Google requirements directly in the Android Developer Console and official documentation before registration or release; requirements, fees, deadlines and eligibility may change.
- Register only the actual official package and signing identity through the legally authorized developer account.
- Do not collect contributors' government IDs, addresses or personal verification documents for routine contribution.
- Do not claim Google verification or registration is complete until the authorized account holder has completed it and the status is independently checked.
- Reassess requirements for every official distribution channel and jurisdiction.

## Options considered

| Option | Advantages | Disadvantages | Decision |
| --- | --- | --- | --- |
| Every contributor shares one developer account or signing key | Superficially simple | Unacceptable identity, privacy, insider and key-compromise risk; impossible to revoke one contributor cleanly | Rejected |
| Individual founder's personal account and key are the permanent project identity | Fast initial setup | Creates personal dependency, succession and ownership ambiguity | Not selected as long-term model |
| Separate contribution, governance, signing and distributor identity | Scales to a broad community; least privilege; clear accountability; protects release continuity | Requires documented release operations and an accountable legal distributor | Adopted as architecture |

## Consequences

### Positive
- Anyone can contribute without becoming a verified Android publisher.
- Production signing authority is limited and auditable.
- Contributors cannot accidentally or intentionally publish under FORMA's official signing identity.
- The project can add maintainers without granting them access to legal identity documents or production secrets.
- The official distributor can change without changing the source contribution model.

### Costs and limitations
- A legal entity or accountable legal publisher must be identified before official distribution registration.
- Signing-key custody, release automation, protected environments and recovery procedures require operational work.
- Open-source forks can legitimately distribute different builds; users need clear provenance and official download links.
- This architecture does not itself satisfy Google verification. The designated distributor must complete the applicable process.

## Required follow-up

- [ ] The three brothers review and approve this ADR.
- [ ] Determine who legally owns the FORMA name, project assets and official distribution rights; obtain qualified legal advice if ownership is unclear.
- [ ] Decide whether an existing registered organization is appropriate or whether one must be established. Do not fabricate organization details.
- [ ] Name the authorized developer-account representative and backup operational contact.
- [ ] Confirm official package ID and production signing certificate fingerprint from the actual release configuration.
- [ ] Inventory current GitHub collaborators, branch protections, environments, secrets and workflow permissions.
- [ ] Configure protected release environments and ensure PR workflows cannot access production secrets.
- [ ] Create a release-signing and key-recovery runbook.
- [ ] Verify Google developer registration and app registration in the actual console before public release.
- [ ] Add official release provenance and verification instructions to the website/README.
- [ ] Revisit this ADR at least every six months and whenever ownership, signing or distribution changes.

## Verification

This ADR is considered operational only when the follow-up controls have evidence: approved governance record, identified legal distributor, restricted signing custody, tested protected release workflow, verified app registration, and a successful release rehearsal. Until then, this is the approved target architecture proposal, not a claim that release registration or signing controls are complete.


## Repository baseline inspected on 27 December 2026

The following observations were verified against the current `main` branch during preparation:

- Android application ID currently declared in `app/build.gradle.kts`: `org.forma.app`. This is a development configuration value, not proof that the final production package identity has been approved or registered.
- The checked-in Android workflow builds and uploads a debug APK. The inspected `app/build.gradle.kts` contains no production signing configuration. No official production signing/release pipeline was identified in the inspected workflow.
- The Android CI workflow currently grants repository-wide `contents: read` to its build job, which is appropriate for ordinary validation. Its separate dependency-metadata job runs on pushes to `main` with `contents: write` and pushes generated metadata directly to `main`. This is an existing automation exception to the documented pull-request workflow and must be reviewed before enabling any privileged release automation.
- The inspected workflow references GitHub Actions by version tags (for example, `actions/checkout@v5`) rather than immutable commit SHAs. This does not yet meet the pinning target in the new release security policy.
- The GitHub integration used for this review could not read the branch-protection endpoint (HTTP 403). Therefore, required status checks, force-push restrictions, administrator bypass settings and protection enforcement have not been independently verified.

These findings are not release approval. Before official production distribution, the team must review the dependency-metadata automation, pin CI actions, verify repository rules through an account with appropriate administrative visibility, and establish the production signing and release workflow.
