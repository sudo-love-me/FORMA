# ADR-0002: Open-Source Governance and Official Release Integrity

- **Status:** Accepted by the sole founder's explicit direction on 27 December 2026; repository implementation is pending PR #58 merge.
- **Date:** 27 December 2026
- **Decision owner:** `sudo-love-me` — sole founder and maintainer.
- **Scope:** Source contributions, project governance, official application identity, signing, build and distribution.
- **Organizational status:** FORMA is currently an unincorporated open-source project. No corporation, foundation, nonprofit legal entity, or official Google developer-account holder has been designated.

## Context

FORMA is an open-source Android-first project licensed under Apache-2.0. The project welcomes contributions from developers outside the founder-led maintainer role. Android developer verification and app-registration requirements make it important to distinguish the identity of an official distributor from the identities of people who contribute source code.

The current governance model has one founder and sole product decision-maker, `sudo-love-me`, who also retains final repository merge authority. The Master Design & Engineering Standard requires signing and deployment configuration to be controlled outside public source control.

The founder has stated that FORMA is intended to be nonprofit-oriented. No legal entity or legal ownership structure has been established. The founder requires a zero-spending approach at this stage. Accordingly, FORMA will remain an unincorporated open-source project for now. No incorporation, paid registration, paid professional service, or paid developer account is authorized by this ADR.

A contributor should not need to provide government identification to FORMA, join an official developer account, obtain production signing credentials, or become an administrator merely to submit code.

## Decision

Adopt four separate control planes:

1. **Source-code contribution:** Open to the public under the project's published licence and contribution rules. Contributors use forks or authorized feature branches and submit pull requests. Contributions are reviewed and tested before inclusion.
2. **Project governance:** Product direction and repository merge authority remain with the sole founder and maintainer, `sudo-love-me`. External contributors may submit proposals and pull requests. Any future delegation of maintainership must be explicit, scoped, documented and revocable; it does not occur merely through contribution.
3. **Official application signing:** Production signing credentials are controlled by a designated release authority only when an official release process is established. They are never distributed to contributors, committed to source control, embedded in the application, or placed in ordinary CI logs/artifacts. Debug signing is separate from production signing.
4. **Official distribution identity:** No legal distributor or official Google developer-account representative is designated at present. Before a future official store/production release, the project must identify the legally responsible publisher and verify the then-current distribution requirements. This is deferred; it is not a current incorporation task and does not prevent source development or community contributions.

Independent forks remain independent projects. Fork maintainers are responsible for their own branding, package identity, signing credentials, verification and distribution obligations. They must not imply that an independently signed build is an official FORMA release.

## Current operating model — unincorporated and zero-budget

- FORMA remains a public, unincorporated open-source project.
- No founder shareholding, equity percentages, legal membership, trusteeship or corporate officer roles are created by this project policy.
- The founder, `sudo-love-me`, is the sole current product decision-maker and maintainer.
- `sudo-love-me` retains exclusive final authority to merge changes into `main`.
- No project funds, paid services, paid registrations, incorporation expenses, or paid account subscriptions are authorized by this ADR.
- Development previews may be built and shared through available free project infrastructure, subject to its terms, quotas, expiry limits and security review. Such artifacts are not represented as official store releases or production-signed builds.
- Do not solicit funds as a registered nonprofit, issue tax-deductible donation representations, claim SEC registration, or claim BIR tax exemption.
- Any future donation, grant, sponsorship, paid service, or incorporation proposal requires a separate explicit decision by the founder before any commitment or representation is made.
- Project assets and intellectual property remain with their actual existing rights holders unless a separate written licence or assignment is knowingly approved. This ADR does not transfer ownership.

## Release trust model

```text
Public contributors
       |
       v
Fork / pull request
       |
       v
Automated checks + documented solo-maintainer self-review
       |
       v
Approved main branch (repository governance)
       |
       v
Development-preview build (current)
       |
       +--> source commit, workflow, artifact digest and test evidence
       
Future official production release (deferred)
       |
       v
Legally authorized distributor + protected signing + verified channel
```

The public repository and CI system are not trusted to hold production private keys. Any future official release workflow must use narrowly scoped credentials, protected environments, explicit approvals where supported, and auditable access. Build jobs for untrusted pull requests must not receive signing secrets.

## Mandatory controls

### Contribution and review
- Keep contribution instructions, licence terms, code of conduct and security reporting instructions public and consistent.
- Require focused pull requests, documented solo-maintainer diff review, tests and dependency/licence review. Do not fabricate a second human approval.
- Do not grant write, maintain or admin access merely to enable contributions.
- Use least privilege and periodically review collaborators and GitHub App permissions.
- Treat all pull-request code, workflow changes, actions, dependencies and artifacts as untrusted until reviewed.

### Package and signing identity
- Treat `org.forma.app` as the currently observed development application ID, not a confirmed permanent production identity.
- Do not create or pay for production signing infrastructure at this stage.
- Never reuse debug keys for production.
- Before any future production release, establish documented signing-key custody, encrypted backup, recovery, rotation and incident procedures.
- Do not change application ID or production signing identity casually; evaluate migration and update continuity first.

### Release pipeline
- Keep development-preview workflows separate from any future privileged release workflow.
- Pin third-party CI actions to immutable commit SHAs and review updates.
- Separate untrusted PR validation from privileged release jobs.
- Do not expose signing credentials to fork-originated workflows or untrusted code.
- Preserve source commit, build workflow reference, dependency inventory, artifact digest and test evidence for preview builds where practical.
- Do not describe a CI debug APK as a production release.

### Distribution and developer verification
- Do not initiate paid registration or legal incorporation without an explicit future decision.
- Do not collect contributors' government IDs, addresses or personal verification documents for routine contribution.
- Do not claim Google verification or registration is complete.
- Before a future official production distribution, confirm current requirements directly in official documentation and the actual authorized developer console.
- Reassess requirements for every official distribution channel and jurisdiction.

## Options considered

| Option | Advantages | Disadvantages | Decision |
| --- | --- | --- | --- |
| Incorporate and establish a paid official developer account immediately | Could establish a legal publisher earlier | Conflicts with the zero-spending instruction; creates legal, accounting and continuing compliance obligations before they are needed | Deferred |
| Have every contributor share one developer account or signing key | Superficially simple | Unacceptable identity, privacy, insider and key-compromise risk; impossible to revoke one contributor cleanly | Rejected |
| Use a founder's personal account and key as permanent project identity | Fast initial setup | Creates personal dependency, succession and ownership ambiguity; may incur costs | Not selected |
| Remain unincorporated while separating contribution, governance, signing and distribution | No incorporation expense now; broad community participation; preserves least privilege and clear authority | Cannot claim corporate nonprofit status or complete an official store release until a lawful distributor and required controls are established | Adopted for current phase |

## Consequences

### Positive
- Anyone can contribute without becoming a verified Android publisher.
- No incorporation or paid developer-account commitment is made now.
- Product governance and repository authority are consolidated in the solo-maintainer policy.
- Production signing authority remains separate from community contribution.
- The founder can revisit legal structure only when there is an approved and funded need.

### Costs and limitations
- FORMA is not a registered corporation, foundation or legally incorporated nonprofit.
- The project cannot represent itself as a registered nonprofit, claim corporate tax exemption, issue official charitable receipts, or promise donor tax deductibility.
- Official production distribution through a channel requiring a verified legal publisher remains deferred.
- Free development-preview infrastructure may have usage quotas, artifact expiry and changing terms.
- Open-source forks can legitimately distribute different builds; users need clear provenance and official project links.

## Required follow-up

### Current phase — no-spend project controls
- [ ] The sole founder reviews and adopts this ADR; it remains Proposed until explicit adoption.
- [x] Keep the project unincorporated and do not incur registration or professional-service costs.
- [x] Inspect the dependency-metadata automation and remove its direct-write behavior in PR #60. The `main` branch remains on the legacy workflow until the owner authorizes the PR #60 merge.
- [x] Pin third-party CI actions to immutable commit SHAs in PR #60. The `main` branch remains unchanged until the owner authorizes the PR #60 merge.
- [x] Read and document the active repository ruleset in `docs/MAIN_BRANCH_PROTECTION.md`. Owner-only ruleset edits remain pending.
- [x] Keep untrusted pull-request validation read-only and separate from future production signing credentials; no production secrets are introduced by the current validation workflow.
- [x] Document development-preview artifact limitations and provenance in `docs/RELEASE_SECURITY_POLICY.md`.

### Deferred — only after a separately approved and funded decision
- [ ] Decide whether incorporation is actually necessary and which legal structure fits the real operating model.
- [ ] Obtain qualified Philippine legal and tax advice before selecting a legal form or making tax-exemption claims.
- [ ] Identify the legally responsible official distributor and authorized representative.
- [ ] Confirm permanent production package ID and signing certificate.
- [ ] Establish protected production signing, recovery and release automation.
- [ ] Verify current Google developer registration and app registration before official production distribution.

## Verification

The governance decision in this ADR was adopted by the founder on 27 December 2026. Individual operational controls remain subject to their stated verification evidence; adoption does not certify legal nonprofit status, tax exemption, production signing, Google registration or production-release readiness. It does not certify legal nonprofit status, tax exemption, production signing, Google registration or production-release readiness.

## Repository baseline inspected on 27 December 2026

The following observations were verified against the repository during preparation:

- Android application ID currently declared in `app/build.gradle.kts`: `org.forma.app`. This is a development configuration value, not proof that the final production package identity has been approved or registered.
- The checked-in Android workflow builds and uploads a debug APK. The inspected `app/build.gradle.kts` contains no production signing configuration. No official production signing/release pipeline was identified in the inspected workflow.
- The Android CI workflow's separate dependency-metadata job runs on pushes to `main` with `contents: write` and pushes generated metadata directly to `main`. This is an existing automation exception to the documented pull-request workflow and must be reviewed.
- The inspected workflow references GitHub Actions by version tags (for example, `actions/checkout@v5`) rather than immutable commit SHAs.
- The repository has an active branch ruleset named `Protect main` targeting `refs/heads/main`. It requires one approving review, dismisses stale approvals after new pushes, requires approval of the latest push, requires review-thread resolution, and blocks branch deletion and non-fast-forward updates. Its bypass actor is the repository role with pull-request-only bypass. The ruleset does not currently require any CI status check. The exact GitHub Actions check context verified from run #788 is `Build, test, and emulator smoke test`. The legacy branch-protection endpoint reports protection disabled; the active ruleset is the relevant control observed in the API. PR #60's current head `8b0ca35e0a5674b3b8c96d366af6a3db3fdc4336` has successful Android CI run #788 and its workflow removes CI write access, direct pushes to `main`, and automatic dependency metadata generation. PR #60 remains open and unmerged; main is unchanged until the repository owner authorizes the merge. The required ruleset change is documented separately in `docs/MAIN_BRANCH_PROTECTION.md` and has not been applied.

These findings are not release approval. No production release or legal registration is being undertaken in this phase.
