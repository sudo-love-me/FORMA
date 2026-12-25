package org.forma.app

/**
 * A starter example for the Markdown slide-outline editor.
 *
 * Templates contain text only. They do not represent PowerPoint files or
 * introduce external assets, network access, or document imports.
 */
internal data class PresentationTemplateSlide(
    val title: String,
    val body: String
)

internal data class PresentationTemplate(
    val id: String,
    val title: String,
    val description: String,
    val slides: List<PresentationTemplateSlide>
)

internal object PresentationTemplates {
    val all: List<PresentationTemplate> = listOf(
        PresentationTemplate(
            id = "project-proposal",
            title = "Project proposal",
            description = "A concise structure for explaining a problem and a proposed solution.",
            slides = listOf(
                PresentationTemplateSlide("Project proposal", "Project name\nPresenter\nDate"),
                PresentationTemplateSlide("The opportunity", "What problem or opportunity are we addressing?\nWho is affected?"),
                PresentationTemplateSlide("Proposed approach", "What do we propose to do?\nWhat are the main workstreams?"),
                PresentationTemplateSlide("Next steps", "Immediate actions\nOwners\nTarget dates")
            )
        ),
        PresentationTemplate(
            id = "business-update",
            title = "Business update",
            description = "A simple outline for sharing progress, risks, and priorities.",
            slides = listOf(
                PresentationTemplateSlide("Business update", "Team or organisation\nReporting period"),
                PresentationTemplateSlide("Progress", "Key outcomes\nCompleted work\nImportant metrics"),
                PresentationTemplateSlide("Risks and decisions", "Current risks\nDecisions required\nMitigations"),
                PresentationTemplateSlide("Priorities", "Next priorities\nOwners\nExpected outcomes")
            )
        ),
        PresentationTemplate(
            id = "lesson-outline",
            title = "Lesson outline",
            description = "A teaching structure for objectives, explanation, and practice.",
            slides = listOf(
                PresentationTemplateSlide("Lesson title", "Subject\nAudience\nDuration"),
                PresentationTemplateSlide("Learning objectives", "By the end, learners should be able to…"),
                PresentationTemplateSlide("Key ideas", "Concept one\nConcept two\nConcept three"),
                PresentationTemplateSlide("Practice and recap", "Practice activity\nCheck for understanding\nKey takeaways")
            )
        )
    )
}
