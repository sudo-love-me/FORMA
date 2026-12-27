# Contributing to FORMA

Thank you for considering a contribution.

FORMA welcomes code, documentation, research, design feedback, accessibility testing, reproducible bug reports, and test cases. You do not need to be a Google-verified Android developer to contribute source code.

## Project status

FORMA is currently an unincorporated, open-source software project. It is not an SEC-registered corporation or foundation. The founder's nonprofit-oriented intention does not create a legal nonprofit entity or tax-exempt status. The project currently operates under a zero-spending constraint; free tools and CI may have quotas or expiry limits.

## Before contributing

1. Read the README and current project status.
2. Check existing issues and discussions before starting substantial work.
3. For large changes, open an issue or proposal first.
4. Do not introduce a third-party dependency without documenting its purpose, licence, maintenance status, and security implications.
5. Do not copy proprietary code, assets, branding, or documentation.
6. Read the [Code of Conduct](CODE_OF_CONDUCT.md) and [Security Policy](SECURITY.md).

## Contribution workflow

1. Fork the public repository or use an authorized feature branch.
2. Create a focused branch for one logical change.
3. Explain the problem, intended behavior and affected areas.
4. Add or update tests and documentation where practical.
5. Run the relevant build, tests, lint and security checks.
6. Submit a pull request against `main`; describe exact checks performed and any limitations.
7. Respond to review feedback. A pull request is not accepted until the sole maintainer has completed and documented the applicable self-review, required automated checks have passed, and the maintainer authorizes the merge.

Do not commit directly to `main`. Do not assume that a green build proves correctness or substitutes for the maintainer's documented diff review.

## What contributors can and cannot access

Contributors can inspect, fork, modify and build the source under the project licence and submit proposed changes. Routine contribution does not require:
- Access to an official Google Play or Android Developer Console account.
- Government-issued identity documents or proof of address.
- Production signing keys, keystores or release passwords.
- Production distribution tokens or release-environment secrets.
- Repository administrator or owner privileges.

These controls protect any future official application identity; they do not restrict the right to contribute or fork under the licence.

## Pull requests

A pull request should explain:
- The problem being solved.
- The proposed solution.
- User-visible impact.
- Tests performed and their results.
- Any dependencies or licence implications.
- Known limitations and follow-up work.
- Security, privacy, accessibility and compatibility impact where relevant.

Be clear when something is a prototype, incomplete, or unverified. Never include secrets, personal data, user documents or private signing material in a PR.

## Governance and releases

`sudo-love-me` is the sole current founder, product decision-maker and repository maintainer. AI-assisted review and automated checks support the maintainer but are not represented as independent human review.

FORMA currently produces development previews only when the available CI workflow succeeds. Such APKs are not production-signed or official store releases. No legal distributor or official Google developer-account representative has been designated.

No contributor is required to pay project fees, submit identity documents, join a developer account, or access production signing credentials to contribute. The project does not currently accept contributions as tax-deductible donations or represent itself as a registered nonprofit.

Independent forks are welcome. Fork maintainers are responsible for their own package identity, signing credentials, developer verification and distribution. Do not imply that a fork or independently signed APK is an official FORMA production release.

See [Project Legal and Organizational Status](docs/PROJECT_LEGAL_STATUS.md), [ADR-0002: Open-Source Governance and Official Release Integrity](docs/decisions/ADR-0002-open-source-governance-and-release-integrity.md), and [Official Release and Signing Security Policy](docs/RELEASE_SECURITY_POLICY.md).

## Licensing

Project-owned FORMA code is licensed under Apache-2.0. By intentionally submitting a contribution for inclusion, you agree that it is submitted under Apache-2.0 unless a separate written agreement applies. You must have the right to submit the material and must identify third-party material and dependencies. Do not submit code, assets, or documentation whose ownership or redistribution rights you cannot confirm.

## Conduct

All contributors are expected to follow the Code of Conduct.
