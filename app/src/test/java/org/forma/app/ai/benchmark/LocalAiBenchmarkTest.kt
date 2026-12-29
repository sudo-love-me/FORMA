package org.forma.app.ai.benchmark

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class LocalAiBenchmarkTest {
    @Test fun catalogHasFiveUniqueFixturesForEveryInitialTask() {
        assertEquals(25, LocalAiBenchmarkFixtures.all.size)
        assertEquals(25, LocalAiBenchmarkFixtures.all.map { it.id }.distinct().size)
        BenchmarkTask.values().forEach { task ->
            assertEquals(5, LocalAiBenchmarkFixtures.all.count { it.task == task })
        }
        assertEquals(false, LocalAiBenchmarkFixtures.all.single { it.id == "QA-05" }.answerable)
    }

    @Test fun fixtureRejectsMalformedIdentifierAndEmptyEvidence() {
        assertThrows(IllegalArgumentException::class.java) {
            BenchmarkFixture("bad", BenchmarkTask.REWRITE, "prompt", "", listOf("fact"), true)
        }
        assertThrows(IllegalArgumentException::class.java) {
            BenchmarkFixture("TXT-99", BenchmarkTask.REWRITE, "prompt", "", listOf(" "), true)
        }
    }

    @Test fun scoresRejectValuesOutsideZeroToFour() {
        assertThrows(IllegalArgumentException::class.java) { scores(safeFailure = 5) }
        assertThrows(IllegalArgumentException::class.java) { scores(groundedness = -1) }
    }

    @Test fun observationRejectsNegativeMetricsAndDuplicateReviewers() {
        val reviewers = reviewers()
        assertThrows(IllegalArgumentException::class.java) {
            row(1, -1L, 100L)
        }
        assertThrows(IllegalArgumentException::class.java) {
            row(1, 1L, 100L).copy(reviewerScores = listOf(reviewers.first(), reviewers.first()))
        }
    }

    @Test fun summaryReportsMedianRangeAndSeparateQualityDimensions() {
        val rows = (1..5).map { i ->
            val firstReviewer = scores(factualPreservation = if (i == 1) 0 else 4)
            val secondReviewer = scores()
            row(i, i * 100L, i * 1_000L).copy(
                reviewerScores = listOf(
                    ReviewerScore("reviewer_a", firstReviewer),
                    ReviewerScore("reviewer_b", secondReviewer)
                )
            )
        }
        val result = LocalAiBenchmarkAggregator.summarize(rows)
        assertEquals(5, result.repetitionCount)
        assertEquals(300.0, result.latencyMedianMillis, 0.0)
        assertEquals(100L, result.latencyMinimumMillis)
        assertEquals(500L, result.latencyMaximumMillis)
        assertEquals(3_000.0, result.peakMemoryMedianBytes, 0.0)
        assertEquals(0, result.factualPreservation.minimum)
        assertEquals(3.6, result.factualPreservation.mean, 0.0001)
        assertEquals(4, result.groundedness.minimum)
    }

    @Test fun summaryRejectsFewerThanFiveRunsAndDuplicateRunIndices() {
        assertThrows(IllegalArgumentException::class.java) {
            LocalAiBenchmarkAggregator.summarize((1..4).map { row(it, 100L, 1_000L) })
        }
        assertThrows(IllegalArgumentException::class.java) {
            LocalAiBenchmarkAggregator.summarize(listOf(1, 2, 3, 4, 4).map { row(it, 100L, 1_000L) })
        }
    }

    @Test fun summaryRejectsMixedDeviceOrModelIdentity() {
        val rows = (1..5).map { i ->
            row(i, 100L, 1_000L).let { if (i == 5) it.copy(deviceId = "other_device") else it }
        }
        assertThrows(IllegalArgumentException::class.java) { LocalAiBenchmarkAggregator.summarize(rows) }
    }

    @Test fun summaryRequiresTwoReviewers() {
        val rows = (1..5).map { i ->
            row(i, 100L, 1_000L).copy(reviewerScores = listOf(ReviewerScore("reviewer_a", scores())))
        }
        assertThrows(IllegalArgumentException::class.java) { LocalAiBenchmarkAggregator.summarize(rows) }
    }

    @Test fun medianDoesNotOverflowForLargeLongValues() {
        val base = Long.MAX_VALUE - 10L
        val result = LocalAiBenchmarkAggregator.summarize((1..5).map { i ->
            row(i, base + i, base + i)
        })
        assertEquals((base + 3L).toDouble(), result.latencyMedianMillis, 0.0)
        assertEquals((base + 3L).toDouble(), result.peakMemoryMedianBytes, 0.0)
    }

    private fun row(
        repetition: Int,
        latency: Long,
        memory: Long,
        score: DimensionScores = scores()
    ) = BenchmarkObservation(
        "TXT-01", "llama.cpp-unintegrated", "synthetic-v1", "ci_test_device",
        repetition, latency, memory,
        listOf(ReviewerScore("reviewer_a", score), ReviewerScore("reviewer_b", score))
    )

    private fun reviewers() = listOf(
        ReviewerScore("reviewer_a", scores()),
        ReviewerScore("reviewer_b", scores())
    )

    private fun scores(
        factualPreservation: Int = 4,
        groundedness: Int = 4,
        safeFailure: Int = 4
    ) = DimensionScores(factualPreservation, groundedness, 4, 4, safeFailure)
}
