package org.forma.app

/**
 * Offline starter content for Discover templates.
 *
 * Templates are plain-text drafts. They contain placeholders only and never
 * prefill personal, financial, or account data.
 */
internal data class FormaDocumentTemplate(
    val title: String,
    val heading: String,
    val body: String,
    val opensPresentation: Boolean = false
)

internal object FormaDocumentTemplates {
    private val templates = listOf(
        FormaDocumentTemplate(
            title = "Resume",
            heading = "Resume template",
            body = """[YOUR NAME]
[City, Country] · [Phone] · [Email] · [Professional profile]

PROFESSIONAL SUMMARY
Write a concise summary of your experience, strengths, and career goals.

WORK EXPERIENCE
[Job Title] — [Company]
[Month Year] – [Month Year]
• Describe a responsibility or measurable achievement.
• Describe another relevant contribution.

EDUCATION
[Qualification] — [Institution]
[Year]

SKILLS
[List relevant skills, tools, and languages]

PROJECTS & CERTIFICATIONS
[Project or certification] — [Brief description and date]

REFERENCES
Available upon request."""
        ),
        FormaDocumentTemplate(
            title = "Business Proposal",
            heading = "Business proposal template",
            body = """BUSINESS PROPOSAL
Prepared for: [Client / Organization]
Prepared by: [Name / Organization]
Date: [Date]
Proposal validity: [Expiry date]

1. EXECUTIVE SUMMARY
Summarize the opportunity, proposed solution, and expected outcome.

2. CLIENT NEED
Describe the problem, goals, and constraints this proposal addresses.

3. PROPOSED SOLUTION
Explain the scope, deliverables, and approach.

4. IMPLEMENTATION PLAN
Phase 1 — [Activities and target date]
Phase 2 — [Activities and target date]
Phase 3 — [Activities and target date]

5. INVESTMENT
[List fees, assumptions, taxes, and payment milestones.]

6. ASSUMPTIONS & EXCLUSIONS
[List dependencies, responsibilities, and items outside scope.]

7. ACCEPTANCE
Client representative: [Name / Title]
Signature: ____________________    Date: __________
Provider representative: [Name / Title]
Signature: ____________________    Date: __________"""
        ),
        FormaDocumentTemplate(
            title = "Meeting Notes",
            heading = "Meeting notes template",
            body = """MEETING NOTES

Meeting: [Meeting title]
Date and time: [Date / Time]
Location or link: [Location]
Facilitator: [Name]
Attendees: [Names]

AGENDA
1. [Agenda item]
2. [Agenda item]
3. [Agenda item]

DISCUSSION
[Topic]
• Key points:
• Questions:
• Decisions:

ACTION ITEMS
[Action] — Owner: [Name] — Due: [Date]
[Action] — Owner: [Name] — Due: [Date]

DECISIONS
[List decisions and the rationale.]

NEXT MEETING
Date: [Date]
Topics to prepare: [Items]"""
        ),
        FormaDocumentTemplate(
            title = "Invoice",
            heading = "Invoice template",
            body = """INVOICE

Invoice number: [Unique reference]
Issue date: [Date]
Due date: [Date]

FROM
[Business / Name]
[Address]
[Email / Phone]
[Tax or registration number, if applicable]

BILL TO
[Client / Organization]
[Billing address]
[Client reference, if applicable]

DESCRIPTION                         QTY       UNIT PRICE       AMOUNT
[Item or service]                   [0]       [Currency 0.00]  [0.00]
[Item or service]                   [0]       [Currency 0.00]  [0.00]

Subtotal: [Currency 0.00]
Tax: [Rate and amount, if applicable]
TOTAL DUE: [Currency 0.00]

Payment method: [Details]
Payment reference: [Invoice number]
Notes: [Terms, late-fee policy, or thank-you message]

Verify all amounts, tax rules, and payment details before issuing."""
        ),
        FormaDocumentTemplate(
            title = "Project Plan",
            heading = "Project plan template",
            body = """PROJECT PLAN

Project: [Project name]
Sponsor: [Name]
Project lead: [Name]
Start date: [Date]
Target completion: [Date]
Status: [Planning / Active / On hold / Complete]

1. OBJECTIVE
Describe the intended outcome and how success will be measured.

2. SCOPE
In scope:
• [Deliverable]
Out of scope:
• [Exclusion]

3. MILESTONES
[Milestone] — Owner: [Name] — Target: [Date]
[Milestone] — Owner: [Name] — Target: [Date]
[Milestone] — Owner: [Name] — Target: [Date]

4. RESOURCES
[List people, tools, budget, and dependencies.]

5. RISKS & MITIGATIONS
[Risk] — Impact: [Impact] — Mitigation: [Action]

6. COMMUNICATION
Audience: [Who]
Frequency: [When]
Channel: [Where]

7. APPROVAL
Approver: [Name / Title]
Date: [Date]"""
        ),
        FormaDocumentTemplate(
            title = "Presentation",
            heading = "Presentation outline",
            body = "",
            opensPresentation = true
        )
    )

    fun find(title: String): FormaDocumentTemplate? =
        templates.firstOrNull { it.title == title }
}
