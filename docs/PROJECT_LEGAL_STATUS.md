# FORMA Project Status: Legal and Organizational Position

**Status date:** 27 December 2026  
**Status:** Current project operating position — unincorporated, open source, zero-spending phase  
**Authority:** Subject to approval under the Team Governance Policy

## 1. Current position

FORMA is a public open-source software project. It is not currently incorporated as a Philippine stock corporation, non-stock corporation, foundation or other legal entity.

The founder has expressed a nonprofit-oriented intention. That intention does not itself create a legal nonprofit organization or confer corporate, tax, charitable or donee status.

No legal entity, shareholding, corporate membership, trustee appointment or officer appointment has been established. This project status document does not assign ownership of existing intellectual property or other assets.

## 2. Zero-spending constraint

The current instruction is to avoid spending money. Therefore, the project will not presently:
- Submit an SEC incorporation or registration application.
- Pay incorporation, name reservation, notarization or professional-service fees.
- Create a paid developer account or purchase a paid service for this purpose.
- Engage in fundraising or make financial commitments in the name of a nonexistent corporation.
- Claim that donations are tax-deductible or issue charitable receipts.

Use existing public repository infrastructure and free development tools where available. Free services may have quotas, expiration limits, provider terms or availability changes; do not promise that all future operations will remain free.

## 3. Governance that remains in force

The current Team Governance Policy establishes:
- `sudo-love-me` as the sole current founder, product decision-maker and repository maintainer.
- AI assistants as development partners without independent product, legal, merge or release authority.
- Open contribution through the project's licence and contribution rules.
- Separate control areas for repository permissions, production signing and official distribution identity.

These project roles are not corporate offices and do not establish legal ownership.

## 4. Intellectual property and project assets

This document does not assign or transfer any source code, brand, logo, design, domain, repository, package identifier, signing key, account or other asset to a future corporation.

Existing rights remain with their actual rights holders, subject to the project's existing licences and third-party terms. Any future transfer or licence to a legal entity requires a separate written instrument, informed approval by the relevant rights holders and appropriate legal review.

## 5. What FORMA may accurately say

Suggested public description:

> FORMA is an independent, unincorporated open-source software project. It is developed collaboratively under the project's published licence and governance policies. It is not currently a registered corporation or foundation.

Do not describe FORMA as:
- An SEC-registered nonprofit or foundation.
- A BIR tax-exempt organization.
- A PCNC-accredited donee institution.
- A company with any specified founder equity allocation.
- An entity authorized to issue tax-deductible donation receipts.

## 6. Future review triggers

Revisit legal incorporation only when one or more of the following is true and the founder separately approves the expenditure:
- A grant, donation, contract or institutional partnership requires a legal entity.
- A distribution channel requires a verified legal publisher and the founder decides to pursue it.
- The project needs to employ people, lease premises, hold substantial assets or assume contractual obligations.
- A material legal, tax, liability or governance need makes incorporation proportionate.
- The founder has defined the actual public-benefit purpose, suitable governance model, asset ownership and sustainable compliance budget.

At that point, compare the available Philippine legal structures with qualified local counsel and a CPA. Do not assume a foundation is necessary or that nonprofit incorporation automatically confers tax exemption.

## 7. Related documents

- [Team Governance Policy](TEAM_GOVERNANCE.md)
- [Contributing Guide](../CONTRIBUTING.md)
- [ADR-0002: Open-Source Governance and Official Release Integrity](decisions/ADR-0002-open-source-governance-and-release-integrity.md)
- [Official Release and Signing Security Policy](RELEASE_SECURITY_POLICY.md)


## Solo-founder and nonprofit-structure constraint

The SEC's published FAQ states that a non-stock corporation must have at least five trustees. SEC eSPARC describes regular registration for domestic corporations with two or more incorporators and lists One Person Corporations under stock corporations. Therefore, the current sole founder cannot form a non-stock corporation alone. This does not prevent the project from remaining unincorporated and open source while it has no budget.

The founder's nonprofit-oriented intention is not a legal status. SEC registration as a non-stock corporation does not automatically establish BIR income-tax exemption; applicable organizational and operational tests must be satisfied. See `docs/PHILIPPINE_LEGAL_STRUCTURE_PREPARATION.md` for the comparison and official references.


## 8. Android developer verification — current guidance checked 27 December 2026

Google's published timeline states that developer-verification protections began on 30 September 2026 for users installing apps from participating stores on certified Android devices in Brazil, Indonesia, Singapore and Thailand, with global expansion to certified Android devices in 2027. This is not a universal block on every Android device or every sideloading path: Google documents ADB and an Advanced Flow for power users installing unregistered apps.

Distribution implications:
- Google Play automatically registers approximately 99% of apps; the official publisher should verify FORMA's app-registration status in Play Console rather than assume it is complete.
- Developers distributing outside Google Play use Android Developer Console to register apps. The account holder/publisher is responsible; open-source contributors do not need individual developer verification merely to submit source-code contributions or build local debug APKs.
- A full Android Developer Console account has a published US$25 fee. A limited-distribution account is free and permits distribution to up to 50 devices without government ID; it is intended for closed groups and is not a public mass-distribution substitute.
- A personal account requires identity verification. For the Philippines, Google lists a Filipino government-issued photo ID and proof of address; address evidence must match the payments profile and be recent.
- An organization account requires an organization registration document, a government-issued photo ID for an authorized representative, and a D-U-N-S number. Google states that D-U-N-S registration through Dun & Bradstreet is free. Google lists nonprofit as an organization type, but that does not create nonprofit legal status; the organization must already exist and supply acceptable documents.
- Contact email and phone details must also be verified.

No Android Developer Console account, verification, app registration, D-U-N-S request, payment or legal incorporation has been initiated for FORMA. Under the zero-spending constraint, the project will not create a full developer account now. Recheck official requirements and fees immediately before any distribution decision.

Official references:
- Android developer verification timeline: https://developer.android.com/developer-verification
- Developer account types: https://support.google.com/android-developer-console/answer/16641046
- Required account information and D-U-N-S: https://support.google.com/android-developer-console/answer/16640818
- Philippines identity/address documents: https://support.google.com/android-developer-console/answer/16501669?co=GENIE.CountryCode%3DPH
- Verification, limited distribution and fee guidance: https://support.google.com/android-developer-console/answer/16561738
