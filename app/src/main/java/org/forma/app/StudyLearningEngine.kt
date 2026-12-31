package org.forma.app

import java.time.LocalDate
import kotlin.random.Random

internal data class StudyReviewEntry(val setId: String, val setTitle: String, val card: StudyFlashcard)

internal object StudyLearningEngine {
    private val intervals = intArrayOf(1, 2, 4, 9, 14)

    fun dueCards(sets: List<StudySet>, today: Long): List<StudyReviewEntry> {
        require(today >= 0L) { "Review date is invalid." }
        val groups = sets.map { set -> set.flashcards.filter { it.dueEpochDay <= today }
            .sortedWith(compareBy<StudyFlashcard> { it.dueEpochDay }.thenBy { it.prompt })
            .map { StudyReviewEntry(set.id, set.title, it) } }
        val result = ArrayList<StudyReviewEntry>()
        var index = 0
        while (groups.any { index < it.size }) {
            groups.forEach { if (index < it.size) result += it[index] }
            index++
        }
        return result
    }

    fun allCardsInterleaved(sets: List<StudySet>, seed: Long): List<StudyReviewEntry> {
        val groups = sets.map { set -> set.flashcards.shuffled(Random(seed xor set.id.hashCode().toLong()))
            .map { StudyReviewEntry(set.id, set.title, it) } }
        val result = ArrayList<StudyReviewEntry>()
        var index = 0
        while (groups.any { index < it.size }) {
            groups.forEach { if (index < it.size) result += it[index] }
            index++
        }
        return result
    }

    fun grade(card: StudyFlashcard, remembered: Boolean, today: Long): StudyFlashcard {
        require(today >= 0L && card.leitnerBox in 1..5) { "Review state is invalid." }
        require(card.reviewCount >= 0 && card.correctCount in 0..card.reviewCount) { "Review counters are invalid." }
        require(
            if (card.lastReviewedEpochDay == null) card.reviewCount == 0 && card.correctCount == 0
            else card.reviewCount > 0 && card.dueEpochDay > card.lastReviewedEpochDay
        ) { "Review history is inconsistent." }
        require(card.reviewCount < Int.MAX_VALUE) { "Review count limit reached." }
        val reviews = Math.addExact(card.reviewCount, 1)
        val correct = if (remembered) Math.addExact(card.correctCount, 1) else card.correctCount
        val box = if (remembered) (card.leitnerBox + 1).coerceAtMost(5) else 1
        val due = Math.addExact(today, intervals[box - 1].toLong())
        return card.copy(leitnerBox = box, dueEpochDay = due, lastReviewedEpochDay = today,
            reviewCount = reviews, correctCount = correct)
    }

    fun boxCounts(sets: List<StudySet>): List<Int> = (1..5).map { box ->
        sets.sumOf { set -> set.flashcards.count { it.leitnerBox == box } }
    }

    fun deadlineAfterSeconds(nowElapsedRealtime: Long, seconds: Int): Long {
        require(nowElapsedRealtime >= 0L) { "Timer clock value is invalid." }
        require(seconds in 1..(45 * 60)) { "Timer duration is outside the supported range." }
        return Math.addExact(nowElapsedRealtime, Math.multiplyExact(seconds.toLong(), 1_000L))
    }

    fun remainingSeconds(deadlineElapsedRealtime: Long, nowElapsedRealtime: Long): Int {
        require(deadlineElapsedRealtime >= 0L && nowElapsedRealtime >= 0L) {
            "Timer clock value is invalid."
        }
        if (deadlineElapsedRealtime <= nowElapsedRealtime) return 0
        val remainingMillis = deadlineElapsedRealtime - nowElapsedRealtime
        val wholeSeconds = remainingMillis / 1_000L
        val roundedUpSeconds = wholeSeconds + if (remainingMillis % 1_000L == 0L) 0L else 1L
        return roundedUpSeconds.coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
    }

    fun conceptMapEdges(value: String): List<Pair<String, String>> {
        require(value.length <= StudySetValidator.MAX_CONCEPT_MAP_CHARS) { "Concept map is too long." }
        require(value.none { it.isISOControl() && it != '\n' && it != '\r' && it != '\t' }) {
            "Concept map contains control characters."
        }
        val lines = value.lineSequence().filter { it.isNotBlank() }.toList()
        require(lines.size <= 100) { "Concept map supports at most 100 relationships." }
        return lines.map { line ->
            val parts = line.split("->")
            require(parts.size == 2 && parts.all { it.trim().isNotEmpty() }) {
                "Each relationship must contain exactly two concepts separated by an arrow."
            }
            parts[0].trim() to parts[1].trim()
        }
    }

    fun validateConceptMap(value: String) {
        conceptMapEdges(value)
    }

    fun todayEpochDay(): Long = LocalDate.now().toEpochDay()
}
