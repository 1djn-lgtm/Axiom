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
    val reviewQuestionKeys: String,
    val mistakeQuestionKeys: String,
    val curriculumCode: String = "RU",
    val curriculumGrade: Int = grade,
    val examGoal: String = "NONE",
    val institutionType: String = "SCHOOL"
)

/**
 * Local-first adaptive learning engine used by the Android lesson flow.
 * It tracks skill-level accuracy, adapts difficulty and schedules retrieval practice.
 */
internal object LearningEngine {
    private const val FORMAT_VERSION = "v3"
    private const val MINUTE_MS = 60_000L
    private const val SESSION_SIZE = 10

    fun skillKey(subject: Subject, question: Question): String =
        keyFor(
            subject,
            question.grade,
            question.topic,
            question.curriculumCode,
            question.curriculumGrade,
            question.examGoal,
            question.institutionType
        )

    fun questionKey(question: Question): String =
        question.questionId.takeIf { it.isNotBlank() }
            ?: legacyQuestionKey(question)

    private fun legacyQuestionKey(question: Question): String =
        "${question.grade}~${question.topic}~${question.prompt.hashCode()}"

    fun pendingReviewCount(state: Map<String, SkillMemory>, subject: Subject): Int =
        state.values.filter { it.subject == subject }.sumOf { mistakeKeys(it).size }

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

        val taskKey = questionKey(question)
        val previousReviewKeys = old?.let(::reviewKeys).orEmpty()
        val previousMistakeKeys = old?.let(::mistakeKeys).orEmpty()
        // Every answered task enters spaced retrieval. A lapse remains in the error queue
        // until that specific card is answered correctly as a scheduled review.
        val nextReviewKeys = (previousReviewKeys + taskKey).distinct().takeLast(20)
        val nextMistakeKeys = when {
            !correct -> (previousMistakeKeys + taskKey).distinct().takeLast(5)
            question.isReview -> previousMistakeKeys.filterNot { it == taskKey }
            else -> previousMistakeKeys
        }
        val nextMisses = nextMistakeKeys.size
        val nextRepetitions = if (correct) (old?.repetitions ?: 0) + 1 else 0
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
            reviewQuestionKeys = nextReviewKeys.joinToString(","),
            mistakeQuestionKeys = nextMistakeKeys.joinToString(","),
            curriculumCode = question.curriculumCode,
            curriculumGrade = question.curriculumGrade,
            examGoal = question.examGoal,
            institutionType = question.institutionType
        )
        return state + (key to memory)
    }

    fun buildSession(
        lang: Lang,
        subject: Subject,
        grade: Int,
        state: Map<String, SkillMemory>,
        count: Int = SESSION_SIZE,
        nowEpochMs: Long = System.currentTimeMillis(),
        curriculumCode: String = "RU",
        curriculumGrade: Int = grade,
        examGoal: String = "NONE",
        institutionType: String = "SCHOOL"
    ): List<Question> {
        if (count <= 0) return emptyList()

        val dueReviews = state.values
            .asSequence()
            .filter { it.subject == subject && it.reviewQuestionKeys.isNotBlank() && it.dueAtEpochMs <= nowEpochMs }
            .sortedBy { it.dueAtEpochMs }
            .flatMap { memory -> reviewKeys(memory).asSequence().mapNotNull { findQuestion(lang, memory, it)?.copy(isReview = true) } }
            .distinctBy(::questionKey)
            .take(count)
            .toList()

        if (dueReviews.size == count) return dueReviews

        val dueKeys = dueReviews.mapTo(mutableSetOf(), ::questionKey)
        val topicGroups = QuestionBank.build(lang, subject, grade, curriculumCode, curriculumGrade, examGoal, institutionType)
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
            .filter { it.subject == subject && it.mistakeQuestionKeys.isNotBlank() }
            .sortedWith(compareByDescending<SkillMemory> { it.misses }.thenBy { it.dueAtEpochMs })
            .flatMap { memory -> mistakeKeys(memory).asSequence().mapNotNull { findQuestion(lang, memory, it)?.copy(isReview = true) } }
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
                encode(memory.reviewQuestionKeys),
                encode(memory.mistakeQuestionKeys),
                encode(memory.curriculumCode),
                memory.curriculumGrade.toString(),
                encode(memory.examGoal),
                encode(memory.institutionType)
            ).joinToString("|")
        }
        return (listOf(FORMAT_VERSION) + rows).joinToString("\n")
    }

    fun deserialize(raw: String?): Map<String, SkillMemory> {
        if (raw.isNullOrBlank()) return emptyMap()
        val lines = raw.lineSequence().toList()
        val version = lines.firstOrNull()
        if (version !in setOf(FORMAT_VERSION, "v2", "v1")) return emptyMap()

        return lines.drop(1).mapNotNull { line ->
            val parts = line.split('|')
            if (parts.size != 11 && parts.size != 12 && parts.size != 16) return@mapNotNull null
            runCatching {
                val subject = Subject.valueOf(parts[0])
                val grade = parts[1].toInt().coerceIn(1, 14)
                val topic = decode(parts[2])
                val reviewKeys = decode(parts[10])
                val mistakeKeys = if (parts.size >= 12) decode(parts[11]) else reviewKeys
                val curriculumCode = if (parts.size == 16) decode(parts[12]) else "RU"
                val curriculumGrade = if (parts.size == 16) parts[13].toInt().coerceIn(0, 14) else grade
                val examGoal = if (parts.size == 16) decode(parts[14]) else "NONE"
                val institutionType = if (parts.size == 16) decode(parts[15]) else "SCHOOL"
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
                    reviewQuestionKeys = reviewKeys,
                    mistakeQuestionKeys = mistakeKeys,
                    curriculumCode = curriculumCode,
                    curriculumGrade = curriculumGrade,
                    examGoal = examGoal,
                    institutionType = institutionType
                )
                keyFor(
                    subject,
                    grade,
                    topic,
                    curriculumCode,
                    curriculumGrade,
                    examGoal,
                    institutionType
                ) to memory
            }.getOrNull()
        }.toMap()
    }

    private fun keyFor(
        subject: Subject,
        grade: Int,
        topic: String,
        curriculumCode: String,
        curriculumGrade: Int,
        examGoal: String,
        institutionType: String
    ): String = "${subject.name}:$grade:$topic:$curriculumCode:$curriculumGrade:$examGoal:$institutionType"

    private fun findQuestion(lang: Lang, memory: SkillMemory, taskKey: String): Question? {
        val bank = QuestionBank.build(
            lang,
            memory.subject,
            memory.grade,
            curriculumCode = memory.curriculumCode,
            curriculumGrade = memory.curriculumGrade,
            examGoal = memory.examGoal,
            institutionType = memory.institutionType
        )
        return bank.firstOrNull { questionKey(it) == taskKey }
            ?: bank.firstOrNull { legacyQuestionKey(it) == taskKey }
            ?: bank.firstOrNull { it.topic == memory.topic }
    }

    private fun reviewKeys(memory: SkillMemory): List<String> =
        memory.reviewQuestionKeys.split(',').filter { it.isNotBlank() }

    private fun mistakeKeys(memory: SkillMemory): List<String> =
        memory.mistakeQuestionKeys.split(',').filter { it.isNotBlank() }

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
