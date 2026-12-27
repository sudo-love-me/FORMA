# FORMA Master Design & Engineering Standard — Governance Addendum v1.1

**Document ID:** FORMA-MDES-001-A1  
**Parent standard:** FORMA Master Design & Engineering Standard v1.0  
**Status:** Accepted by the sole founder; repository adoption pending merge of PR #58  
**Effective date:** 27 December 2026  
**Scope:** Governance, decision authority, AI-assisted development oversight and approval workflow only

## 1. Purpose and precedence

This addendum reconciles the governance provisions of FORMA Master Design & Engineering Standard (MDES) v1.0 with the founder's decision that FORMA has one founder, one product decision-maker and one maintainer.

It supersedes only the conflicting governance statements in MDES v1.0, including the three-brother decision model in sections 6.3, 12 and 17 and any equivalent language in earlier team-governance material. All other technical, design, security, privacy, verification, validation and release requirements in MDES v1.0 remain in force.

If this addendum conflicts with an earlier governance document, this addendum controls from its effective date.

## 2. Authority model

### 2.1 Sole founder and maintainer

FORMA has one founder and one final product decision-maker. The founder also owns the GitHub repository and retains final authority over changes merged into `main`.

The founder is responsible for:
- Setting product direction and priorities.
- Accepting or rejecting material product and architecture decisions.
- Controlling repository permissions and branch rules.
- Authorizing merges into `main`.
- Controlling production signing, release and distribution authority.
- Deciding whether and when to establish a legal entity or delegate maintainership.

No second founder, brother, co-owner or mandatory human reviewer is assumed by this standard.

### 2.2 Open-source contributors

Contributors may:
- Propose features, fixes, designs and technical changes.
- Submit issues, pull requests, tests and documentation.
- Participate in technical discussion and provide evidence-based recommendations.
- Review code voluntarily and report defects or security concerns.

Contribution rights do not automatically confer product decision authority, repository administration, production signing, release approval or distribution authority.

### 2.3 AI development assistants

AI assistants may research, design, implement, test, review and document work within the permissions granted by the founder and connected tools.

AI-generated code remains untrusted until it has been checked against the repository architecture, security requirements and automated tests. Assistants must report exact changes, verification evidence, limitations and residual risks.

An AI assistant must not bypass repository protections, expose secrets, claim unverified success or merge into `main` without the founder's explicit authorization.

## 3. Solo-maintainer review and merge workflow

All material code changes continue to use dedicated branches and pull requests. Direct development on `main` is prohibited.

The solo-maintainer review procedure is:

1. Inspect the current repository state and identify existing work before editing.
2. Implement one coherent change on a dedicated branch.
3. Run applicable automated checks, including build, tests, lint, dependency verification and security scans.
4. Inspect the complete diff for regressions, secrets, unsafe data handling, dependency changes and scope creep.
5. Record the test result and any checks that could not be performed.
6. Open or update a pull request with purpose, affected files, evidence, limitations and recovery notes.
7. Require successful CI and resolved review conversations before merge.
8. Obtain the founder's explicit merge authorization.

A second-person approval is not required. Automated checks and a documented technical self-review replace that unavailable approval gate; they do not replace the founder's merge authorization.

Branch protection must continue to prevent force pushes and branch deletion, require pull requests and resolved conversations, and require the designated Android CI and dependency-security status checks. The exact ruleset configuration is maintained separately in `docs/MAIN_BRANCH_PROTECTION.md`.

## 4. Security and release authority

Production signing keys, release credentials and distribution authority remain under the founder's control unless the founder explicitly delegates them through a documented, least-privilege process.

Open-source contributors and AI assistants must not receive production secrets by default. Fork pull requests must run with read-only permissions and must not receive production credentials.

Emergency recovery, account continuity, key backup and succession planning remain required. A documented succession plan does not itself grant a successor access or authority; transfer requires the founder's explicit decision or a separately documented legal/operational process.

## 5. Human validation and physical-device testing

The founder remains responsible for product acceptance decisions and physical-device testing where actual hardware is required.

Automated emulator results must not be represented as physical-device validation. Current representative devices remain Samsung Galaxy A33 and Samsung Galaxy A07 until the supported-device baseline is revised.

## 6. Change control

This addendum is revision 1.1 of the governance provisions associated with MDES v1.0. It does not claim certification or compliance with Apple, NASA, ECSS, ISO or any other external standard.

Future changes to founder authority, repository ownership, production signing or release delegation must be recorded in a versioned governance document and corresponding ADR.

## 7. Approval and revision record

| Version | Date | Change | Authority |
|---|---|---|---|
| 1.1 | 27 December 2026 | Replaced the three-brother governance model with a sole-founder/sole-maintainer model; removed the second-human-review requirement; retained PR-based changes, automated verification and explicit founder merge authorization. | Sole founder |

