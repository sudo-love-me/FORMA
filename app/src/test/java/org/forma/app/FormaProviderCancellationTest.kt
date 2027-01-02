package org.forma.app

import kotlinx.coroutines.Job
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FormaProviderCancellationTest {
    @Test
    fun providerCancellationCallbackRunsWhenJobIsCancelled() {
        val job = Job()
        var cancellationCount = 0
        val handle = registerFormaProviderCancellation(job) {
            cancellationCount += 1
        }

        job.cancel()

        assertEquals(1, cancellationCount)
        handle.dispose()
    }

    @Test
    fun disposedProviderCancellationCallbackDoesNotRun() {
        val job = Job()
        var cancelled = false
        val handle = registerFormaProviderCancellation(job) {
            cancelled = true
        }

        handle.dispose()
        job.cancel()

        assertFalse(cancelled)
    }

    @Test
    fun alreadyCompletedJobImmediatelyCancelsProvider() {
        val job = Job()
        job.complete()
        var cancelled = false

        val handle = registerFormaProviderCancellation(job) {
            cancelled = true
        }

        assertTrue(cancelled)
        handle.dispose()
    }
}
