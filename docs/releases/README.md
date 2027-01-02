# FORMA release records

No production release has been created as of 2 January 2027. The current project remains in pre-release engineering; see [First-release readiness](../RELEASE_READINESS.md) for the working gate checklist.

For each release candidate or published release, create a versioned record containing:

- Version, release date, source commit SHA and tag.
- Build environment, toolchain and reproducibility information.
- Included PRs and user-visible changes.
- Requirement IDs addressed and deferred.
- CI workflow URLs and exact results.
- Physical-device, compatibility, accessibility and user-acceptance evidence.
- Dependency and licence inventory for the shipped artifact.
- Known defects, unsupported formats and limitations.
- Security/privacy review status.
- Installation, backup, recovery and rollback guidance.
- Release approver and decision record.

Do not create a release record that implies a release exists before an authorized release decision. Keep signing keys and private deployment credentials outside source control.
