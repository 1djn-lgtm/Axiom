package com.axiom.learn

import java.net.URLDecoder
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import kotlin.math.abs

internal data class SkillMemory(
    val subject: Subject,
    val grade: Int,
    val topic: String,
    val difficulty: Int,
    val recentAnswers: String,
    val correctStreak: Int,
    val repetitions: Int,
    val misses: Int,
    val intervalMinutes: Int,
    val dueAtEpochMs: Long,
    val reviewQuestionKeys: String
)

/**
 * Local-first adaptive learning engine used by the Android lesson flow.
 * It tracks skill-level accuracy, adapts difficulty and schedules retrieval practice.
 */
internal object LearningEngine {
    private const val FORMAT_VERSION = "v1"
    private const val MINUTE_MS = 60_000L
    private const val SESSION_SIZE = 10

    fun skillKey(subject: Subject, question: Question): String =
        "${subject.name}:${question.grade}:${question.topic}"

    fun questionKey(question: Question): String =
        "${question.grade}~${question.topic}~${question.prompt.hashCode()}"

    fun pendingReviewCount(state: Map<String, SkillMemory>, subject: Subject): Int =
        state.values.filter { it.subject == subject && it.misses > 0 }.sumOf { reviewKeys(it).size }

    fun recordAnswer(
        state: Map<String, SkillMemory>,
        subject: Subject,
        question: Question,
        correct: Boolean,
        nowEpochMs: Long
    ): Map<String, SkillMemory> {
        val key = skillKey(subject, question)
        val old = state[key]
        val baseline = baselineDifficulty(question.grade)
        val history = (old?.recentAnswers.orEmpty() + if (correct) "1" else "0").takeLast(5)
        val correctInWindow = history.count { it == '1' }
        val missesInWindow = history.count { it == '0' }
        val currentDifficulty = old?.difficulty ?: baseline
        val nextDifficulty = when {
            history.length >= 4 && correctInWindow >= 4 -> (currentDifficulty + 1).coerceAtMost(5)
            history.length >= 4 && missesInWindow >= 2 -> (currentDifficulty - 1).coerceAtLeast(1)
            else -> currentDifficulty
        }

        val oldMisses = old?.misses ?: 0
        // A normal retry does not erase a lapse. Only a successful spaced-review card clears it.
        val nextMisses = when {
            !correct -> oldMisses + 1
            question.isReview -> 0
            else -> oldMisses
        }
        val nextRepetitions = if (correct) (old?.repetitions ?: 0) + 1 else 0
        val previousReviewKeys = old?.let(::reviewKeys).orEmpty()
        val nextReviewKeys = when {
            !correct -> (previousReviewKeys + questionKey(question)).distinct().takeLast(5)
            question.isReview -> previousReviewKeys.filterNot { it == questionKey(question) }
            else -> previousReviewKeys
        }
        val intervalMinutes = if (correct) {
            when (nextRepetitions) {
                1 -> 24 * 60
                2 -> 3 * 24 * 60
                3 -> 7 * 24 * 60
                4 -> 14 * 24 * 60
                else -> 30 * 24 * 60
            }
        } else {
            when (nextMisses) {
                1 -> 15
                2 -> 6 * 60
                else -> 24 * 60
            }
        }

        val memory = SkillMemory(
            subject = subject,
            grade = question.grade,
            topic = question.topic,
            difficulty = nextDifficulty,
            recentAnswers = history,
            correctStreak = if (correct) (old?.correctStreak ?: 0) + 1 else 0,
            repetitions = nextRepetitions,
            misses = nextMisses,
            intervalMinutes = intervalMinutes,
            dueAtEpochMs = nowEpochMs + intervalMinutes * MINUTE_MS,
            reviewQuestionKeys = nextReviewKeys.joinToString(",")
        )
        return state + (key to memory)
    }

    fun buildSession(
        lang: Lang,
        subject: Subject,
        grade: Int,
        state: Map<String, SkillMemory>,
        count: Int = SESSION_SIZE,
        nowEpochMs: Long = System.currentTimeMillis()
    ): List<Question> {
        if (count <= 0) return emptyList()

        val dueReviews = state.values
            .asSequence()
            .filter { it.subject == subject && it.reviewQuestionKeys.isNotBlank() && it.dueAtEpochMs <= nowEpochMs }
            .sortedBy { it.dueAtEpochMs }
            .flatMap { memory -> reviewKeys(memory).mapNotNull { findQuestion(lang, memory, it)?.copy(isReview = true) } }
            .distinctBy(::questionKey)
            .take(count)
            .toList()

        if (dueReviews.size == count) return dueReviews

        val dueKeys = dueReviews.mapTo(mutableSetOf(), ::questionKey)
        val topicGroups = QuestionBank.build(lang, subject, grade)
            .filterNot { questionKey(it) in dueKeys }
            .groupBy { it.topic }
            .values
            .map { group ->
                group.sortedWith(
                    compareBy<Question>(
                        { abs(it.difficulty - (state[skillKey(subject, it)]?.difficulty ?: baselineDifficulty(grade))) },
                        { it.estimatedSeconds },
                        { it.prompt }
                    )
                )
            }
            .shuffled()

        val fresh = mutableListOf<Question>()
        var depth = 0
        while (fresh.size < count - dueReviews.size && topicGroups.any { depth < it.size }) {
            topicGroups.forEach { group ->
                if (fresh.size < count - dueReviews.size && depth < group.size) fresh += group[depth]
            }
            depth += 1
        }
        return dueReviews + fresh
    }

    fun buildReviewSession(
        lang: Lang,
        subject: Subject,
        state: Map<String, SkillMemory>,
        count: Int = SESSION_SIZE
    ): List<Question> {
        if (count <= 0) return emptyList()
        return state.values
            .asSequence()
            .filter { it.subject == subject && it.misses > 0 && it.reviewQuestionKeys.isNotBlank() }
            .sortedWith(compareByDescending<SkillMemory> { it.misses }.thenBy { it.dueAtEpochMs })
            .mapNotNull { findQuestion(lang, it)?.copy(isReview = true) }
            .distinctBy(::questionKey)
            .take(count)
            .toList()
    }

    fun serialize(state: Map<String, SkillMemory>): String {
        val rows = state.toSortedMap().values.map { memory ->
            listOf(
                memory.subject.name,
                memory.grade.toString(),
                encode(memory.topic),
                memory.difficulty.toString(),
                memory.recentAnswers,
                memory.correctStreak.toString(),
                memory.repetitions.toString(),
                memory.misses.toString(),
                memory.intervalMinutes.toString(),
                memory.dueAtEpochMs.toString(),
                encode(memory.reviewQuestionKeys)
            ).joinToString("|")
        }
        return (listOf(FORMAT_VERSION) + rows).joinToString("\n")
    }

    fun deserialize(raw: String?): Map<String, SkillMemory> {
        if (raw.isNullOrBlank()) return emptyMap()
        val lines = raw.lineSequence().toList()
        if (lines.firstOrNull() != FORMAT_VERSION) return emptyMap()

        return lines.drop(1).mapNotNull { line ->
            val parts = line.split('|')
            if (parts.size != 11) return@mapNotNull null
            runCatching {
                val subject = Subject.valueOf(parts[0])
                val grade = parts[1].toInt().coerceIn(1, 14)
                val topic = decode(parts[2])
                val memory = SkillMemory(
                    subject = subject,
                    grade = grade,
                    topic = topic,
                    difficulty = parts[3].toInt().coerceIn(1, 5),
                    recentAnswers = parts[4].filter { it == '0' || it == '1' }.takeLast(5),
                    correctStreak = parts[5].toInt().coerceAtLeast(0),
                    repetitions = parts[6].toInt().coerceAtLeast(0),
                    misses = parts[7].toInt().coerceAtLeast(0),
                    intervalMinutes = parts[8].toInt().coerceAtLeast(0),
                    dueAtEpochMs = parts[9].toLong().coerceAtLeast(0L),
                    reviewQuestionKeys = decode(parts[10])
                )
                keyFor(subject, grade, topic) to memory
            }.getOrNull()
        }.toMap()
    }

    private fun keyFor(subject: Subject, grade: Int, topic: String): String =
        "${subject.name}:$grade:$topic"

    private fun findQuestion(lang: Lang, memory: SkillMemory, taskKey: String): Question? {
        val bank = QuestionBank.build(lang, memory.subject, memory.grade)
        return bank.firstOrNull { questionKey(it) == taskKey }
            ?: bank.firstOrNull { it.topic == memory.topic }
    }

    private fun reviewKeys(memory: SkillMemory): List<String> =
        memory.reviewQuestionKeys.split(',').filter { it.isNotBlank() }

    private fun baselineDifficulty(grade: Int): Int = when (grade) {
        in 1..3 -> 1
        in 4..6 -> 2
        in 7..9 -> 3
        in 10..11 -> 4
        else -> 5
    }

    private fun encode(value: String): String = URLEncoder.encode(value, StandardCharsets.UTF_8.name())
    private fun decode(value: String): String = URLDecoder.decode(value, StandardCharsets.UTF_8.name())
}
