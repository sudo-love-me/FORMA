# FORMA — Philippine Legal Structure Preparation

**Status:** Research and preparation only — not legal advice and not filing-ready  
**Prepared:** 27 December 2026  
**Current constraint:** No spending, registration, incorporation, legal filing or paid service is authorized.

## 1. Current legal status

FORMA is currently an unincorporated open-source software project. It is not a registered corporation, non-stock corporation, foundation, association or tax-exempt organization.

The founder has expressed a nonprofit-oriented direction, but that intention does not itself create a legal entity or tax exemption. No incorporation documents have been submitted and no legal ownership transfer is made by this preparation note.

## 2. Important solo-founder constraint

The SEC's current FAQ states that a non-stock corporation must have at least five (5) trustees; it also notes that a non-stock corporation may have more than fifteen (15) trustees. Under Revised Corporation Code Section 91, trustees are generally elected from the corporation's members. Section 22 places the corporation's powers, business and property under its board of directors or trustees.

SEC Memorandum Circular No. 16, Series of 2019 and the current eSPARC Regular Processing page state that an ordinary domestic corporation is formed by two (2) or more and not more than fifteen (15) incorporators; only a One Person Corporation (OPC) may have a single stockholder and sole director. **There is an inconsistency on the SEC website:** the general SEC FAQ comparison table still contains a line saying a corporation requires at least five incorporators, while MC No. 16 and the current eSPARC registration page say two or more. For this preparation note, the specific MC No. 16 and current eSPARC instructions are used for incorporator count, but this discrepancy must be confirmed directly with SEC/eSPARC before any filing. Separately, the SEC FAQ's trustee answer states at least five trustees for a non-stock corporation. An OPC is a stock corporation, not a non-stock nonprofit. A corporation sole is a separate religious-organization form and is not a general-purpose shortcut for FORMA.

**Practical consequence for FORMA:**
- One person acting alone cannot form the proposed non-stock corporation under the SEC's published trustee requirement. The project would need at least five genuine, qualified and willing trustees; under the general Section 91 rule, trustees must be members. This ordinarily means at least four additional people beyond the founder.
- The ordinary domestic corporation incorporation process also requires at least two incorporators under SEC guidance. The exact roles and eligibility of incorporators, members and trustees must be confirmed against the SEC's current forms and rules before filing.
- These are legal governance roles, not software code-review roles. Having trustees does not require inventing a second code reviewer.
- The founder may remain FORMA's sole technical maintainer and product lead under the project's internal governance policy, but the founder cannot accurately be described as the sole legal decision-maker of a non-stock corporation: the board of trustees exercises statutory corporate powers, and member voting/election rights must be addressed in the Articles and By-laws.
- If absolute one-person legal control is non-negotiable, the OPC route is structurally closer but is a stock-corporation/for-profit form, not the intended nonprofit model. Do not present it as a nonprofit substitute.

This is a material governance trade-off, not a reason to add nominal trustees. Do not recruit people or file anything merely to satisfy a form. The project remains unincorporated while this decision is unresolved.

Official references:
- SEC FAQ — non-stock corporations require at least five trustees; note its comparison table has a conflicting incorporator-count statement: https://www.sec.gov.ph/faqs/
- SEC Memorandum Circular No. 16, Series of 2019 — ordinary domestic corporations require 2–15 incorporators; single-stockholder route is the OPC: https://www.sec.gov.ph/wp-content/uploads/2020/09/2019MCNo16.pdf
- Current SEC eSPARC Regular Processing — 2 or more incorporators for ordinary domestic corporations: https://dev-esparc.sec.gov.ph/application/select-regular
- SEC Opinion No. 24-37 (19 November 2024), reproducing SEC MC No. 16, Series of 2019 on two or more incorporators for ordinary domestic corporations and OPC sole-stockholder treatment: https://www.sec.gov.ph/wp-content/uploads/2024/12/2024Opinion-SEC-OGC-Opinion-No-24-37.pdf
- Revised Corporation Code, R.A. 11232, Sections 22, 88, 91 and 116–121: https://elibrary.judiciary.gov.ph/thebookshelf/showdocs/2/86463
- SEC non-stock corporation registration: https://www.sec.gov.ph/primary-registration-2/primary-registration-of-non-stock-corporations/

## 3. Structure comparison

| Structure | Basic character | Fit with nonprofit direction | Solo-founder feasibility | Current assessment |
|---|---|---|---|---|
| Unincorporated open-source project | No separate juridical person; project activity is conducted by individuals under the applicable open-source licence. | Can operate with a public-benefit mission, but is not a registered nonprofit and cannot claim corporate tax exemption. | Yes, as the current project arrangement. | **Best current option while spending is prohibited.** |
| SEC non-stock corporation | No authorized capital stock; income is not distributable as dividends to members, trustees or officers; incidental profits are applied to the organization's purposes. | Potentially suitable if the actual purposes and operations qualify. | Not alone under the SEC-published minimum of five trustees. | Defer until at least five genuine, willing trustees/members, at least two eligible incorporators, a lawful member/trustee governance model and a sustainable compliance plan exist. |
| Stock corporation / One Person Corporation | Capital stock and shares; a stock corporation may earn income and declare dividends. SEC eSPARC lists OPC under stock corporation. | Not a nonprofit structure merely because profits are reinvested or the company publishes open-source code. | An OPC is the corporate form intended for a single stockholder, subject to the applicable statutory requirements. | Not aligned with the current nonprofit intention; consider only if the founder deliberately chooses a for-profit company. |
| Hybrid: non-stock project steward plus separate commercial entity | A non-stock entity stewards public-benefit assets while a separate company provides paid services under documented agreements. | Can separate public-benefit stewardship from commercial services, but requires careful governance, related-party controls, IP licensing and accounting. | Not a simple solo-founder shortcut; the non-stock entity still needs its own trustees. | Defer; higher governance and compliance burden. |

The SEC describes a non-stock corporation as one organized for purposes such as charitable, religious, educational, professional, cultural, literary, scientific, social or civic-service purposes. The SEC also states that a non-stock corporation has no authorized capital stock and does not distribute dividends to members, trustees or officers.

Official reference: https://www.sec.gov.ph/faqs/

## 4. Nonprofit status is not automatic tax exemption

SEC registration as a non-stock corporation does not, by itself, establish exemption from income tax. The BIR's published guidance applies organizational and operational tests. The organization's constitutive documents must state a qualifying purpose and restrictions on private benefit; actual operations and use of income/assets must also satisfy the applicable tax rules.

A non-stock entity may still have taxable income from property or profit-making activities. Do not describe FORMA as tax-exempt, a charity, a foundation or a qualified donee unless the relevant authority has formally confirmed the applicable status.

Official references:
- BIR Revenue Memorandum Order No. 38-2019: https://bir-cdn.bir.gov.ph/BIR/pdf/RMO_NO.38-2019_digest.pdf
- BIR guidance on organizational and operational tests: https://bir-cdn.bir.gov.ph/BIR/pdf/73171RMO%2020-2013.pdf

## 5. Recommended no-spend path

1. Keep FORMA as an unincorporated open-source project for now.
2. Continue using the Apache-2.0 licence and the documented solo-maintainer governance policy.
3. Keep project governance, repository administration, production signing and official distribution identity separate.
4. Do not represent the project as an SEC-registered nonprofit, corporation, foundation or tax-exempt organization.
5. Do not transfer existing code, trademarks, domains or other assets to a future entity without an explicit, documented rights review.
6. Revisit non-stock incorporation only if at least five real trustees/members and at least two eligible incorporators are willing to assume their distinct legal duties, a governance model is accepted, and the project has a sustainable no-surprise compliance budget.
7. If the founder instead chooses a for-profit structure, separately evaluate an OPC and its tax, accounting, liability, IP and distribution consequences. That would be a change in direction, not a nonprofit shortcut.

## 6. Preparation checklist for a future non-stock application

Nothing below is authorized for submission now. This list records information that would need to be decided and verified before any application:

- [ ] Public-benefit purpose and permitted activities.
- [ ] Proposed corporate name and availability.
- [ ] Principal office address in the Philippines.
- [ ] At least five genuine trustees/members and their willingness to assume legal governance duties.
- [ ] At least two eligible incorporators, plus members/trustees and their actual voting/election rights under current SEC requirements.
- [ ] Membership admission, voting, removal and succession rules.
- [ ] Trustee appointment, term, vacancy and conflict-of-interest rules.
- [ ] Non-distribution and asset-dedication provisions.
- [ ] Ownership/licensing of existing FORMA source code, brand assets and domains.
- [ ] Authorized representative and signing authority.
- [ ] Articles of Incorporation and By-laws drafted to match actual operations.
- [ ] SEC documentary requirements and fees verified at the time of filing.
- [ ] BIR registration and any separate application for tax exemption evaluated.
- [ ] Accounting, annual reportorial, audit and records-retention obligations understood.
- [ ] Sustainable funds for required filings and ongoing compliance confirmed.

## 7. No action taken

- No SEC name reservation or incorporation application.
- No Articles of Incorporation or By-laws submitted.
- No BIR registration or tax-exemption application.
- No DTI registration.
- No payment, paid legal service, paid developer account or fundraising.
- No assignment of FORMA intellectual property.
- No representation that FORMA is a registered nonprofit or tax-exempt entity.

**Decision status:** Deferred. The current no-spend, unincorporated project arrangement remains in effect unless the founder makes a separate explicit decision.
