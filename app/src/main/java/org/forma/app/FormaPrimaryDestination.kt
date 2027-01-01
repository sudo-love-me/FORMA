package org.forma.app

/**
 * Resolves the foreground destination when multiple independently owned workspace
 * destinations are active during an external navigation event.
 *
 * Research Online intentionally takes precedence over FORMA AI Home so an incoming
 * browser share is reviewed first. The lower-priority destination state is preserved
 * and becomes visible again when the foreground destination closes.
 */
internal enum class FormaPrimaryDestination {
    RESEARCH_ONLINE,
    AI_HOME
}

internal fun resolveFormaPrimaryDestination(
    isResearchOnlineOpen: Boolean,
    isFormaAiOpen: Boolean
): FormaPrimaryDestination? = when {
    isResearchOnlineOpen -> FormaPrimaryDestination.RESEARCH_ONLINE
    isFormaAiOpen -> FormaPrimaryDestination.AI_HOME
    else -> null
}
