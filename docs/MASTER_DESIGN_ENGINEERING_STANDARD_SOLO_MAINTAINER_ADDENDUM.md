# Master Design & Engineering Standard — Solo-Maintainer Governance Addendum

**Applies to:** FORMA Master Design & Engineering Standard v1.0 (FORMA-MDES-001)  
**Status:** Accepted controlled amendment by founder decision on 27 December 2026; repository implementation merged in PR #71 (exact-head run #1201 passed)  
**Effective date:** 27 December 2026  
**Supersedes:** Conflicting team-composition, product-decision, review and approval wording in MDES v1.0, effective by founder decision on 27 December 2026. The original MDES v1.0 remains preserved as the historical technical baseline.

## 1. Purpose and precedence

This addendum updates the governance assumptions in MDES v1.0 to reflect FORMA's current operating model: one founder and sole maintainer. All technical, design, privacy, security, accessibility, traceability, testing and release-quality requirements in MDES v1.0 remain in force unless expressly amended below.

If governance wording in the original MDES v1.0 conflicts with this addendum, this addendum governs from the founder's adoption date. The repository copy is present on `main` through merged PR #71.

## 2. Project roles and decision authority

- **Founder and sole maintainer:** `sudo-love-me` is the sole current product decision-maker, repository owner and final merge authority for `main`.
- **AI development assistants:** May investigate, design, implement, test, review and document within authorized tool permissions. They have no independent legal, product, repository, merge, signing or release authority.
- **External contributors:** May submit work under the published licence and contribution rules. Contribution does not grant repository administration or production signing access.

This project arrangement does not create a legal entity, corporate office, shareholding, membership, trusteeship or transfer of intellectual property.

## 3. Review and verification without a second human reviewer

The original standard's requirement for review and owner approval is tailored as follows:

1. Every change remains on a dedicated branch and is submitted through a pull request.
2. The sole maintainer performs and records a diff review covering scope, correctness, security, privacy, accessibility, compatibility, error handling, dependencies, secrets and regression risk.
3. Required automated CI checks must pass before merge. Checks should include build, unit tests, instrumentation/integration tests where applicable, lint, dependency verification and available static/security analysis.
4. Changes to workflows, build plugins, dependencies, signing, storage, cryptography, authentication, parsers and destructive data operations receive elevated scrutiny and targeted tests.
5. A green CI result is evidence only for the checks actually run. It is not proof of correctness, security, physical-device compatibility or user acceptance.
6. AI-generated reviews are supplementary analysis, not independent human review. The project must never label an AI review as a human approval.
7. If adequate assurance is unavailable for a high-impact change, the change must remain unmerged or the affected production capability must remain disabled/deferred until the risk is addressed.

## 4. Branch protection and automation

The protected `main` branch should require:
- Pull requests rather than direct development pushes.
- The exact required Android CI check(s) confirmed from GitHub's check-run names.
- Successful required checks before merge.
- Resolved review conversations where the platform supports them.
- Protection against deletion and force pushes.

A mandatory second-person approval rule is not appropriate while there is only one maintainer. The repository owner must configure ruleset administration. AI assistants must not bypass protections or claim a settings change was made without verification.

Validation workflows must use least-privilege permissions, read-only repository access by default, immutable action SHA pins, strict dependency verification and no production secrets for fork/untrusted pull requests. Automated workflows must not push generated dependency metadata directly to `main`.

## 5. Physical-device and acceptance testing

Automated emulator testing does not replace physical-device or user-acceptance testing. Record physical testing separately for the Samsung Galaxy A33 and A07, including device/OS, app commit, steps, actual results and defects. Where the founder cannot perform a physical test, mark it **Blocked — physical device required** rather than passing it by inference.

## 6. Change control

The founder adopted this addendum by explicit project direction on 27 December 2026. PR #71 merged the solo-maintainer governance record and this addendum; earlier PR #58 was superseded and closed. Keep the original MDES v1.0 as a historical technical baseline and do not silently rewrite the source document.

## 7. Current limitations

This addendum does not:
- Establish a registered nonprofit or other legal entity.
- Authorize spending, incorporation, fundraising or paid services.
- Designate an official Android distributor or developer-account representative.
- Create production signing infrastructure or authorize a production release.
- Claim that physical-device tests have passed.
