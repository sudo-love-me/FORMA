# Team Governance & AI-Assisted Development Policy

**Document status:** Official team policy  
**Project:** FORMA  
**Repository:** https://github.com/sudo-love-me/FORMA  
**Repository owner:** `sudo-love-me`

---

## 1. Purpose

FORMA is a collaborative project developed by three brothers who do not have programming experience.

We use ChatGPT as an AI-assisted development partner to help research, design, implement, test, document and improve FORMA.

This policy establishes how the three brothers collaborate, how their ChatGPT assistants contribute, and how changes are approved and incorporated into the project.

Our goal is to make FORMA development accessible without requiring the brothers to write code themselves.

## 2. Team Structure

### 2.1 The Three Brothers — Equal Product Decision-Makers

All three brothers have equal standing in product-related decisions.

Each brother may:
- Propose new features and improvements.
- Suggest changes to the user interface and user experience.
- Identify bugs and usability problems.
- Set and discuss development priorities.
- Request research and technical investigations.
- Review proposed features and designs.
- Test application builds and report results.
- Participate in decisions about FORMA's direction.

No brother automatically has greater product decision-making authority than another.

Major disagreements should be discussed and resolved collaboratively.

### 2.2 ChatGPT Assistants — AI Development Partners

Each brother may use their own ChatGPT account and FORMA Project.

ChatGPT assistants are expected to help with:
- Understanding the existing codebase.
- Researching technologies and development approaches.
- Planning and designing features.
- Writing and modifying source code.
- Identifying and fixing bugs.
- Reviewing code and proposed changes.
- Running available automated checks through authorized tools.
- Preparing feature branches and Pull Requests.
- Maintaining technical documentation.
- Explaining technical matters in understandable language.

ChatGPT assistants must not assume that a proposed implementation is correct merely because it has been generated.

Changes must be checked against the existing architecture, project requirements and available tests.

### 2.3 `sudo-love-me` — Repository Owner and Final Merge Authority

The GitHub repository owner retains exclusive final authority over merging changes into the `main` branch.

Responsibilities include:
- Maintaining ownership of the repository.
- Controlling repository permissions.
- Reviewing Pull Requests.
- Approving or rejecting proposed changes.
- Authorizing merges into `main`.
- Protecting the project's stability and integrity.

This authority concerns repository management and merging. It does not make the repository owner the sole product decision-maker.

## 3. Decision-Making Principles

The three brothers are equal product decision-makers.

1. Each brother may propose changes.
2. Product decisions should be discussed openly.
3. Important changes should consider everyone's feedback.
4. Technical recommendations should be explained in plain language.
5. ChatGPT may provide recommendations but does not have independent authority to decide FORMA's product direction.
6. Repository ownership and product decision-making are separate responsibilities.

## 4. Official Development Workflow

All development changes must follow this process:

1. **Propose a task.** A brother identifies a feature, improvement, bug or technical requirement. Record it in the task tracker or documentation.
2. **Investigate.** Examine the repository, existing behavior, affected modules, risks, dependencies and verification plan.
3. **Create a dedicated branch.** Development must not take place directly on `main`. Use one feature branch per logical task.
4. **Implement.** Preserve existing functionality unless a change has been explicitly approved.
5. **Verify.** Run applicable Android builds, unit tests, lint, security checks and regression tests. Report physical-device testing separately.
6. **Create a Pull Request.** Include purpose, affected files/modules, tests, results, limitations and useful screenshots or recordings.
7. **Review.** Address findings before approval.
8. **Owner approval and merge.** Only `sudo-love-me` may authorize the final merge into `main`. No ChatGPT assistant or other contributor may merge without explicit repository-owner approval.

## 5. Branch and Collaboration Rules

1. Never develop directly on `main`.
2. Use one dedicated branch per logical task.
3. Start new work from the latest approved `main`.
4. Avoid having multiple assistants modify the same files simultaneously.
5. Coordinate overlapping tasks before implementation.
6. Do not overwrite another contributor's changes.
7. Do not merge unreviewed changes.
8. Do not introduce unnecessary dependencies.
9. Do not remove existing functionality without justification and approval.
10. Keep Pull Requests focused and independently reviewable.

## 6. Rules for Every ChatGPT Assistant

### Repository safety
- Inspect existing code before making changes.
- Use feature branches.
- Submit Pull Requests rather than committing development changes to `main`.
- Never bypass repository protections.
- Never claim a PR has been created, tested or merged unless verified.

### Technical quality
- Follow the established architecture.
- Prefer maintainable and understandable implementations.
- Consider Android compatibility, accessibility, performance and lower-powered devices.
- Avoid unnecessary complexity.
- Document important architectural decisions.

### Communication
- Explain technical matters in plain language.
- Do not require the brothers to write code.
- Provide clear instructions for physical-device testing.
- Report incomplete work honestly.
- Identify risks and limitations before implementation where practical.

### Privacy and security
FORMA must remain privacy-focused and offline-first.
- Never silently upload user documents.
- Never expose secrets, passwords, access tokens or private keys.
- Never introduce unnecessary data collection.
- Request explicit consent for cloud AI or cloud document processing.
- Keep user-controlled file access and permissions.
- Treat security-sensitive changes with additional care.

## 7. Testing Responsibilities

The brothers are responsible for helping validate the actual application.

Current physical test devices:
- Samsung Galaxy A33.
- Samsung Galaxy A07.

| Verification type | Meaning |
|---|---|
| Build verification | The application compiles successfully. |
| Unit testing | Individual components pass automated tests. |
| Integration testing | Related components work together. |
| Emulator testing | The application works in a simulated device environment. |
| Physical-device testing | The application has been tested on an actual phone. |
| User acceptance testing | The brothers confirm that the feature behaves as intended. |

Passing one category does not automatically mean all other categories have passed.

## 8. Handling Disagreements

1. Each person may explain their preferred approach.
2. ChatGPT may research the alternatives and explain their advantages and disadvantages.
3. The brothers discuss the evidence and reach a product decision collaboratively.
4. Technical implementation should follow the agreed direction.

The repository owner retains final merge authority regardless of the product decision.

## 9. Official Project Documentation

The repository should maintain these central documents:

| Document | Purpose |
|---|---|
| `CONTRIBUTING.md` | Contribution and development workflow. |
| `ROADMAP.md` | Long-term development direction. |
| `TASKS.md` | Current and upcoming development tasks. |
| `docs/ARCHITECTURE.md` | Technical architecture. |
| `docs/AI_DEVELOPMENT_RULES.md` | Rules for ChatGPT assistants. |
| `docs/TEAM_GOVERNANCE.md` | This governance policy. |
| `docs/PROJECT_LEGAL_STATUS.md` | Current unincorporated and zero-spending status. |

These documents provide a shared reference for all three brothers and their ChatGPT assistants.

## 10. Legal and Financial Status

FORMA currently operates as an unincorporated, open-source project.

- The founders have expressed a nonprofit-oriented intention, but no Philippine corporation, foundation or other legal entity has been registered.
- Founder ownership allocation is undecided. This policy creates no shares, equity percentages, legal membership, trusteeship or corporate officer appointments.
- FORMA must not represent itself as an SEC-registered nonprofit, BIR tax-exempt organization or accredited donee institution.
- The current project phase has a zero-spending constraint. This policy does not authorize incorporation, paid registration, paid accounts, paid services, fundraising or other financial commitments.
- Existing project assets and intellectual property remain with their actual rights holders unless a separate written licence or assignment is knowingly approved.
- Any future legal incorporation, fundraising, paid service or official distribution arrangement requires a separate decision by the three brothers and must not be presumed by an AI assistant or contributor.

See [Project Legal and Organizational Status](PROJECT_LEGAL_STATUS.md) and [ADR-0002](decisions/ADR-0002-open-source-governance-and-release-integrity.md).

## 11. Final Principles

FORMA is a collaborative project.

Our development philosophy is:
- Three equal product decision-makers.
- AI-assisted implementation.
- One shared technical direction.
- Transparent development.
- Feature branches and Pull Requests.
- Testing before merging.
- Repository owner approval for every merge into `main`.
- Privacy, security and user control by design.
- No legal or financial commitments without explicit founder approval.

**The brothers decide what FORMA should become.**

**ChatGPT helps build it.**

**`sudo-love-me` protects the integrity of the main repository.**

---

**Policy effective date:** 25 December 2026  
**Legal-status clarification added:** 27 December 2026

**Applies to:** All three brothers, their ChatGPT assistants and anyone contributing to FORMA.

**Review:** This policy may be revised through collaborative agreement among the three brothers, with repository governance changes documented accordingly.
