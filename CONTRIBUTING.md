# Contributing to FORMA

Thank you for considering a contribution.

FORMA welcomes code, documentation, research, design feedback, accessibility testing, reproducible bug reports, and test cases.

## Before contributing

1. Read the README and current project status.
2. Check existing issues and discussions before starting substantial work.
3. For large changes, open an issue or proposal first.
4. Do not introduce a third-party dependency without documenting its purpose, licence, maintenance status, and security implications.
5. Do not copy proprietary code, assets, branding, or documentation.

## Changes

- Keep changes focused and reviewable.
- Include tests for behaviour changes where practical.
- Update documentation when product behaviour or architecture changes.
- Record significant technical choices as architecture decision records.
- Do not claim support for a file format without tests.
- Avoid adding analytics, network services, or telemetry without an explicit privacy review.

## Pull requests

A pull request should explain:
- The problem being solved.
- The proposed solution.
- User-visible impact.
- Tests performed and their results.
- Any dependencies or licence implications.
- Known limitations and follow-up work.

Be clear when something is a prototype, incomplete, or unverified.

## Licensing

Project-owned FORMA code is licensed under Apache-2.0. By intentionally submitting a contribution for inclusion, you agree that it is submitted under Apache-2.0 unless a separate written agreement applies. You must have the right to submit the material and must identify third-party material and dependencies. Do not submit code, assets, or documentation whose ownership or redistribution rights you cannot confirm.

## Conduct

All contributors are expected to follow the Code of Conduct.

## Dependency changes

When adding or updating Gradle dependencies, follow the reviewed lockfile and checksum procedure in [Dependency Maintenance](docs/DEPENDENCY_MAINTENANCE.md). CI verifies committed dependency metadata; it does not generate or push dependency updates automatically.
