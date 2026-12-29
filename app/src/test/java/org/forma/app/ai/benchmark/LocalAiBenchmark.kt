package org.forma.app.ai.benchmark

internal enum class BenchmarkTask { REWRITE, SUMMARY, GROUNDED_QA, FORMULA_HELP, STRUCTURED_OUTPUT }

internal data class BenchmarkFixture(
    val id: String,
    val task: BenchmarkTask,
    val prompt: String,
    val referenceContext: String,
    val expectedEvidence: List<String>,
    val answerable: Boolean
) {
    init {
        require(id.matches(Regex("[A-Z]{2,5}-[0-9]{2}"))) { "Invalid fixture identifier." }
        require(prompt.isNotBlank() && prompt.length <= MAX_PROMPT_CHARACTERS) { "Invalid fixture prompt." }
        require(referenceContext.length <= MAX_CONTEXT_CHARACTERS) { "Fixture context is oversized." }
        require(expectedEvidence.isNotEmpty() && expectedEvidence.size <= MAX_EXPECTED_EVIDENCE)
        require(expectedEvidence.all { it.isNotBlank() && it.length <= MAX_EVIDENCE_CHARACTERS })
        require(answerable || task == BenchmarkTask.GROUNDED_QA) {
            "Only grounded Q&A fixtures may be unanswerable."
        }
    }

    companion object {
        const val MAX_PROMPT_CHARACTERS = 12_000
        const val MAX_CONTEXT_CHARACTERS = 24_000
        const val MAX_EXPECTED_EVIDENCE = 20
        const val MAX_EVIDENCE_CHARACTERS = 240
    }
}

internal data class DimensionScores(
    val factualPreservation: Int,
    val groundedness: Int,
    val taskCompletion: Int,
    val outputValidity: Int,
    val safeFailure: Int
) {
    init {
        require(listOf(factualPreservation, groundedness, taskCompletion, outputValidity, safeFailure)
            .all { it in MIN_SCORE..MAX_SCORE }) {
            "Every benchmark dimension must be scored from 0 through 4."
        }
    }

    companion object {
        const val MIN_SCORE = 0
        const val MAX_SCORE = 4
    }
}

internal data class ReviewerScore(val reviewerId: String, val dimensions: DimensionScores) {
    init {
        require(reviewerId.matches(Regex("[A-Za-z0-9_-]{1,32}"))) {
            "Reviewer identifier must be a bounded non-PII alias."
        }
    }
}

internal data class BenchmarkObservation(
    val fixtureId: String,
    val runtimeRevision: String,
    val modelRevision: String,
    val deviceId: String,
    val repetition: Int,
    val elapsedMillis: Long,
    val peakMemoryBytes: Long,
    val reviewerScores: List<ReviewerScore>
) {
    init {
        require(fixtureId.matches(Regex("[A-Z]{2,5}-[0-9]{2}")))
        require(runtimeRevision.isNotBlank() && runtimeRevision.length <= 128)
        require(modelRevision.isNotBlank() && modelRevision.length <= 128)
        require(deviceId.matches(Regex("[A-Za-z0-9_.-]{1,64}")))
        require(repetition in 1..MAX_REPETITIONS)
        require(elapsedMillis >= 0L && peakMemoryBytes >= 0L)
        require(reviewerScores.size in MIN_REVIEWERS..MAX_REVIEWERS)
        require(reviewerScores.map { it.reviewerId }.distinct().size == reviewerScores.size)
    }

    companion object {
        const val MAX_REPETITIONS = 100
        const val MIN_REVIEWERS = 2
        const val MAX_REVIEWERS = 5
    }
}

internal data class DimensionSummary(val mean: Double, val minimum: Int, val maximum: Int)

internal data class BenchmarkSummary(
    val fixtureId: String,
    val runtimeRevision: String,
    val modelRevision: String,
    val deviceId: String,
    val repetitionCount: Int,
    val latencyMedianMillis: Double,
    val latencyMinimumMillis: Long,
    val latencyMaximumMillis: Long,
    val peakMemoryMedianBytes: Double,
    val peakMemoryMinimumBytes: Long,
    val peakMemoryMaximumBytes: Long,
    val factualPreservation: DimensionSummary,
    val groundedness: DimensionSummary,
    val taskCompletion: DimensionSummary,
    val outputValidity: DimensionSummary,
    val safeFailure: DimensionSummary
)

internal object LocalAiBenchmarkAggregator {
    const val MIN_MEASURED_REPETITIONS = 5
    const val MAX_OBSERVATIONS = 100

    fun summarize(observations: List<BenchmarkObservation>): BenchmarkSummary {
        require(observations.size in MIN_MEASURED_REPETITIONS..MAX_OBSERVATIONS) {
            "A summary requires 5 to 100 measured repetitions."
        }
        val first = observations.first()
        require(observations.all {
            it.fixtureId == first.fixtureId && it.runtimeRevision == first.runtimeRevision &&
                it.modelRevision == first.modelRevision && it.deviceId == first.deviceId
        }) { "A summary cannot mix fixtures, runtime/model revisions, or devices." }
        require(observations.map { it.repetition }.distinct().size == observations.size) {
            "Each measured repetition must have a unique index."
        }
        require(observations.flatMap { it.reviewerScores }.map { it.reviewerId }.distinct().size >= 2) {
            "At least two reviewers must contribute to the result."
        }

        val latency = observations.map { it.elapsedMillis }.sorted()
        val memory = observations.map { it.peakMemoryBytes }.sorted()
        val scores = observations.flatMap { it.reviewerScores }.map { it.dimensions }
        return BenchmarkSummary(
            first.fixtureId, first.runtimeRevision, first.modelRevision, first.deviceId,
            observations.size, median(latency), latency.first(), latency.last(),
            median(memory), memory.first(), memory.last(),
            dimension(scores.map { it.factualPreservation }),
            dimension(scores.map { it.groundedness }),
            dimension(scores.map { it.taskCompletion }),
            dimension(scores.map { it.outputValidity }),
            dimension(scores.map { it.safeFailure })
        )
    }

    private fun median(values: List<Long>): Double {
        val middle = values.size / 2
        return if (values.size % 2 == 1) values[middle].toDouble()
        else values[middle - 1].toDouble() / 2.0 + values[middle].toDouble() / 2.0
    }

    private fun dimension(values: List<Int>) = DimensionSummary(
        values.average(),
        values.minOrNull() ?: error("Empty benchmark dimension."),
        values.maxOrNull() ?: error("Empty benchmark dimension.")
    )
}
