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
    val institutionType: String = "SCHOOL",
    val reviewCards: String = ""
)

internal data class ReviewCardMemory(
    val questionKey: String,
    val dueAtEpochMs: Long,
    val intervalMinutes: Int,
    val repetitions: Int,
    val misses: Int,
    val isMistake: Boolean
)

/**
 * Local-first adaptive learning engine used by the Android lesson flow.
 * It tracks skill-level accuracy, adapts difficulty and schedules retrieval practice.
 */
internal object LearningEngine {
    private const val FORMAT_VERSION = "v4"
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
        state.values.filter { it.subject == subject }.sumOf { memory ->
            taskCards(memory).count { it.isMistake }
        }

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
        val cards = old?.let(::taskCards).orEmpty().toMutableList()
        val cardIndex = cards.indexOfFirst { it.questionKey == taskKey }
        val previousCard = cards.getOrNull(cardIndex)
        val updatedCard = when {
            !correct -> {
                val misses = (previousCard?.misses ?: 0) + 1
                val interval = when (misses) {
                    1 -> 15
                    2 -> 6 * 60
                    else -> 24 * 60
                }
                ReviewCardMemory(
                    questionKey = taskKey,
                    dueAtEpochMs = nowEpochMs + interval * MINUTE_MS,
                    intervalMinutes = interval,
                    repetitions = 0,
                    misses = misses,
                    isMistake = true
                )
            }
            question.isReview -> {
                val repetitions = (previousCard?.repetitions ?: 0) + 1
                val interval = intervalForRepetitions(repetitions)
                ReviewCardMemory(
                    questionKey = taskKey,
                    dueAtEpochMs = nowEpochMs + interval * MINUTE_MS,
                    intervalMinutes = interval,
                    repetitions = repetitions,
                    misses = 0,
                    isMistake = false
                )
            }
            previousCard != null && previousCard.isMistake -> {
                // A correct immediate retry does not erase the scheduled mistake review.
                previousCard
            }
            else -> {
                val repetitions = (previousCard?.repetitions ?: 0) + 1
                val interval = intervalForRepetitions(repetitions)
                ReviewCardMemory(
                    questionKey = taskKey,
                    dueAtEpochMs = nowEpochMs + interval * MINUTE_MS,
                    intervalMinutes = interval,
                    repetitions = repetitions,
                    misses = 0,
                    isMistake = false
                )
            }
        }
        if (cardIndex >= 0) cards[cardIndex] = updatedCard else cards += updatedCard
        while (cards.size > 60) cards.removeAt(0)

        val nextReviewKeys = cards.map { it.questionKey }
        val nextMistakeKeys = cards.filter { it.isMistake }.map { it.questionKey }
        val memory = SkillMemory(
            subject = subject,
            grade = question.grade,
            topic = question.topic,
            difficulty = nextDifficulty,
            recentAnswers = history,
            correctStreak = if (correct) (old?.correctStreak ?: 0) + 1 else 0,
            repetitions = updatedCard.repetitions,
            misses = nextMistakeKeys.size,
            intervalMinutes = updatedCard.intervalMinutes,
            dueAtEpochMs = updatedCard.dueAtEpochMs,
            reviewQuestionKeys = nextReviewKeys.joinToString(","),
            mistakeQuestionKeys = nextMistakeKeys.joinToString(","),
            curriculumCode = question.curriculumCode,
            curriculumGrade = question.curriculumGrade,
            examGoal = question.examGoal,
            institutionType = question.institutionType,
            reviewCards = serializeTaskCards(cards)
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
            .filter { it.subject == subject }
            .flatMap { memory ->
                taskCards(memory).asSequence()
                    .filter { it.dueAtEpochMs <= nowEpochMs }
                    .map { card -> memory to card }
            }
            .sortedBy { it.second.dueAtEpochMs }
            .mapNotNull { (memory, card) ->
                findQuestion(lang, memory, card.questionKey)?.copy(isReview = true)
            }
            .distinctBy(::questionKey)
            .take(count)
            .toList()

        if (dueReviews.size == count) return dueReviews

        val scheduledKeys = state.values
            .asSequence()
            .filter { it.subject == subject }
            .flatMap { memory -> taskCards(memory).asSequence().map { it.questionKey } }
            .toMutableSet()
        val topicGroups = QuestionBank.build(lang, subject, grade, curriculumCode, curriculumGrade, examGoal, institutionType)
            .filterNot { questionKey(it) in scheduledKeys }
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
            .filter { it.subject == subject }
            .flatMap { memory ->
                taskCards(memory).asSequence()
                    .filter { it.isMistake }
                    .map { card -> memory to card }
            }
            .sortedWith(
                compareByDescending<Pair<SkillMemory, ReviewCardMemory>> { it.second.misses }
                    .thenBy { it.second.dueAtEpochMs }
            )
            .mapNotNull { (memory, card) ->
                findQuestion(lang, memory, card.questionKey)?.copy(isReview = true)
            }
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
                encode(memory.institutionType),
                encode(memory.reviewCards)
            ).joinToString("|")
        }
        return (listOf(FORMAT_VERSION) + rows).joinToString("\n")
    }

    fun deserialize(raw: String?): Map<String, SkillMemory> {
        if (raw.isNullOrBlank()) return emptyMap()
        val lines = raw.lineSequence().toList()
        val version = lines.firstOrNull()
        if (version !in setOf(FORMAT_VERSION, "v3", "v2", "v1")) return emptyMap()

        return lines.drop(1).mapNotNull { line ->
            val parts = line.split('|')
            if (parts.size !in setOf(11, 12, 16, 17)) return@mapNotNull null
            runCatching {
                val subject = Subject.valueOf(parts[0])
                val grade = parts[1].toInt().coerceIn(1, 14)
                val topic = decode(parts[2])
                val reviewKeys = decode(parts[10])
                val mistakeKeys = if (parts.size >= 12) decode(parts[11]) else reviewKeys
                val curriculumCode = if (parts.size >= 16) decode(parts[12]) else "RU"
                val curriculumGrade = if (parts.size >= 16) parts[13].toInt().coerceIn(0, 14) else grade
                val examGoal = if (parts.size >= 16) decode(parts[14]) else "NONE"
                val institutionType = if (parts.size >= 16) decode(parts[15]) else "SCHOOL"
                val reviewCards = if (parts.size == 17) decode(parts[16]) else ""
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
                    institutionType = institutionType,
                    reviewCards = reviewCards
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
            ?: if ('~' in taskKey) {
                bank.firstOrNull { legacyQuestionKey(it) == taskKey }
                    ?: bank.firstOrNull { it.topic == memory.topic }
            } else null
    }

    private fun taskCards(memory: SkillMemory): List<ReviewCardMemory> {
        if (memory.reviewCards.isNotBlank()) {
            return memory.reviewCards.lineSequence().mapNotNull { line ->
                val parts = line.split('|')
                if (parts.size != 6) return@mapNotNull null
                runCatching {
                    ReviewCardMemory(
                        questionKey = decode(parts[0]),
                        dueAtEpochMs = parts[1].toLong().coerceAtLeast(0L),
                        intervalMinutes = parts[2].toInt().coerceAtLeast(0),
                        repetitions = parts[3].toInt().coerceAtLeast(0),
                        misses = parts[4].toInt().coerceAtLeast(0),
                        isMistake = parts[5].toBooleanStrict()
                    )
                }.getOrNull()
            }.toList()
        }

        // Migrate v1-v3 skill-wide schedules to independent per-question cards.
        val mistakes = memory.mistakeQuestionKeys.split(',').filter { it.isNotBlank() }.toSet()
        return memory.reviewQuestionKeys.split(',')
            .filter { it.isNotBlank() }
            .map { taskKey ->
                val isMistake = taskKey in mistakes
                ReviewCardMemory(
                    questionKey = taskKey,
                    dueAtEpochMs = memory.dueAtEpochMs,
                    intervalMinutes = memory.intervalMinutes,
                    repetitions = memory.repetitions,
                    misses = if (isMistake) memory.misses.coerceAtLeast(1) else 0,
                    isMistake = isMistake
                )
            }
    }

    private fun serializeTaskCards(cards: List<ReviewCardMemory>): String =
        cards.joinToString("\n") { card ->
            listOf(
                encode(card.questionKey),
                card.dueAtEpochMs.toString(),
                card.intervalMinutes.toString(),
                card.repetitions.toString(),
                card.misses.toString(),
                card.isMistake.toString()
            ).joinToString("|")
        }

    private fun intervalForRepetitions(repetitions: Int): Int = when (repetitions) {
        1 -> 24 * 60
        2 -> 3 * 24 * 60
        3 -> 7 * 24 * 60
        4 -> 14 * 24 * 60
        else -> 30 * 24 * 60
    }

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
