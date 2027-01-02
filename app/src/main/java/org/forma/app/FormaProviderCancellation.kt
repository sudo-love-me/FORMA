package org.forma.app

import kotlinx.coroutines.DisposableHandle
import kotlinx.coroutines.Job

/**
 * Connects a provider cancellation callback to coroutine completion.
 * The returned handle must be disposed in the caller's finally block.
 */
internal fun registerFormaProviderCancellation(
    job: Job,
    cancelProvider: () -> Unit
): DisposableHandle = job.invokeOnCompletion {
    cancelProvider()
}
