package com.axiom.learn

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LearningEngineTest {
    @Test
    fun repeatedCorrectAnswersRaiseDifficultyAndWrongAnswersLowerIt() {
        val question = QuestionBank.build(Lang.RU, Subject.MATH, 8).first()
        var state = emptyMap<String, SkillMemory>()
        repeat(5) { index ->
            state = LearningEngine.recordAnswer(state, Subject.MATH, question, true, 1_000L + index)
        }
        val key = LearningEngine.skillKey(Subject.MATH, question)
        assertTrue(state.getValue(key).difficulty > 3)

        repeat(4) { index ->
            state = LearningEngine.recordAnswer(state, Subject.MATH, question, false, 2_000L + index)
        }
        assertTrue(state.getValue(key).difficulty < 4)
    }

    @Test
    fun versionThreeProgressMigratesIntoPerTaskReviewCards() {
        val question = QuestionBank.build(Lang.RU, Subject.MATH, 5).first().copy(questionId = "")
        val state = LearningEngine.recordAnswer(emptyMap(), Subject.MATH, question, false, 1_000L)
        val serializedV4 = LearningEngine.serialize(state)
        val legacyRows = serializedV4.lineSequence().drop(1).map { it.substringBeforeLast('|') }
        val serializedV3 = (listOf("v3") + legacyRows.toList()).joinToString("\\n")

        val restored = LearningEngine.deserialize(serializedV3)
        assertEquals(1, LearningEngine.pendingReviewCount(restored, Subject.MATH))
        val review = LearningEngine.buildReviewSession(Lang.EN, Subject.MATH, restored)

        assertEquals(1, review.size)
        assertEquals(question.prompt.replace("Сколько", "What"), review.single().prompt.replace("What", "Сколько"))
    }

    @Test
    fun aMistakeIsScheduledAndCanBeRepeated() {
        val question = QuestionBank.build(Lang.RU, Subject.PHYSICS, 9).first()
        val now = 10_000L
        val state = LearningEngine.recordAnswer(emptyMap(), Subject.PHYSICS, question, false, now)

        assertEquals(1, LearningEngine.pendingReviewCount(state, Subject.PHYSICS))
        val memory = state.getValue(LearningEngine.skillKey(Subject.PHYSICS, question))
        assertEquals(now + 15 * 60_000L, memory.dueAtEpochMs)

        val review = LearningEngine.buildReviewSession(Lang.RU, Subject.PHYSICS, state)
        assertEquals(1, review.size)
        assertTrue(review.single().isReview)
        assertEquals(question.prompt, review.single().prompt)
    }

    @Test
    fun multipleMistakesInOneTopicAreTrackedIndependently() {
        val questions = QuestionBank.build(Lang.RU, Subject.MATH, 7).take(2)
        var state = emptyMap<String, SkillMemory>()
        state = LearningEngine.recordAnswer(state, Subject.MATH, questions[0], false, 1_000L)
        state = LearningEngine.recordAnswer(state, Subject.MATH, questions[1], false, 2_000L)

        assertEquals(2, LearningEngine.pendingReviewCount(state, Subject.MATH))
        assertEquals(2, LearningEngine.buildReviewSession(Lang.RU, Subject.MATH, state).size)

        val firstReview = LearningEngine.recordAnswer(
            state, Subject.MATH, questions[0].copy(isReview = true), true, 3_000L
        )
        assertEquals(1, LearningEngine.pendingReviewCount(firstReview, Subject.MATH))
        assertEquals(questions[1].prompt, LearningEngine.buildReviewSession(Lang.RU, Subject.MATH, firstReview).single().prompt)
    }

    @Test
    fun successfulRecallSchedulesLongerIntervalAndClearsOneLapse() {
        val question = QuestionBank.build(Lang.RU, Subject.MATH, 6).first()
        val missed = LearningEngine.recordAnswer(emptyMap(), Subject.MATH, question, false, 1_000L)
        val recalled = LearningEngine.recordAnswer(missed, Subject.MATH, question.copy(isReview = true), true, 2_000L)
        val memory = recalled.getValue(LearningEngine.skillKey(Subject.MATH, question))

        assertEquals(0, memory.misses)
        assertEquals(24 * 60, memory.intervalMinutes)
        assertTrue(memory.dueAtEpochMs > 2_000L)

        // A successful review clears the mistake badge but stays scheduled for later recall.
        val dueAgainAt = memory.dueAtEpochMs + 1L
        val nextRecall = LearningEngine.buildSession(
            Lang.RU, Subject.MATH, question.grade, recalled,
            count = 10, nowEpochMs = dueAgainAt
        )
        assertTrue(nextRecall.first().isReview)
        assertEquals(question.prompt, nextRecall.first().prompt)
    }

    @Test
    fun immediateRetryDoesNotEraseMistakeFromReviewQueue() {
        val question = QuestionBank.build(Lang.RU, Subject.PHYSICS, 9).first()
        val missed = LearningEngine.recordAnswer(emptyMap(), Subject.PHYSICS, question, false, 1_000L)
        val correctedImmediately = LearningEngine.recordAnswer(missed, Subject.PHYSICS, question, true, 2_000L)

        assertEquals(1, LearningEngine.pendingReviewCount(correctedImmediately, Subject.PHYSICS))
        assertEquals(1, LearningEngine.buildReviewSession(Lang.RU, Subject.PHYSICS, correctedImmediately).size)

        val reviewCard = question.copy(isReview = true)
        val mastered = LearningEngine.recordAnswer(correctedImmediately, Subject.PHYSICS, reviewCard, true, 3_000L)
        assertEquals(0, LearningEngine.pendingReviewCount(mastered, Subject.PHYSICS))
    }

    @Test
    fun stateRoundTripsThroughCompactStorageFormat() {
        val question = QuestionBank.build(Lang.ZH, Subject.MATH, 11).first()
        val original = LearningEngine.recordAnswer(emptyMap(), Subject.MATH, question, false, 123_456L)
        val restored = LearningEngine.deserialize(LearningEngine.serialize(original))
        assertEquals(original, restored)
    }

    @Test
    fun adaptiveSessionUsesDueReviewBeforeNewQuestions() {
        val question = QuestionBank.build(Lang.RU, Subject.MATH, 5).first()
        val state = LearningEngine.recordAnswer(emptyMap(), Subject.MATH, question, false, 1_000L)
        val now = 1_000L + 15 * 60_000L + 1L
        val session = LearningEngine.buildSession(
            Lang.RU, Subject.MATH, 5, state,
            count = 10, nowEpochMs = now
        )
        assertTrue(session.first().isReview)
        assertEquals(question.prompt, session.first().prompt)
        assertEquals(10, session.size)
        assertFalse(session.drop(1).any { it.prompt == question.prompt })
    }

    @Test
    fun aLaterMistakeDoesNotDelayAnEarlierCard() {
        val questions = QuestionBank.build(Lang.RU, Subject.MATH, 7).take(2)
        val firstAnsweredAt = 1_000L
        val secondAnsweredAt = firstAnsweredAt + 2 * 60_000L

        var state = LearningEngine.recordAnswer(
            emptyMap(), Subject.MATH, questions[0], false, firstAnsweredAt
        )
        state = LearningEngine.recordAnswer(
            state, Subject.MATH, questions[1], false, secondAnsweredAt
        )

        val firstDueAt = firstAnsweredAt + 15 * 60_000L
        val session = LearningEngine.buildSession(
            Lang.RU, Subject.MATH, 7, state,
            count = 2, nowEpochMs = firstDueAt + 1L
        )

        assertEquals(questions[0].prompt, session.first().prompt)
        assertFalse(session.any { it.prompt == questions[1].prompt })
    }

    @Test
    fun differentCurriculaKeepSeparateSkillHistory() {
        val russian = QuestionBank.build(Lang.RU, Subject.MATH, 5).first()
        val romanian = QuestionBank.build(
            Lang.RU, Subject.MATH, 5,
            curriculumCode = "RO",
            curriculumGrade = 5,
            examGoal = "BAC",
            institutionType = "SCHOOL"
        ).first()

        assertEquals(russian.topic, romanian.topic)
        val russianKey = LearningEngine.skillKey(Subject.MATH, russian)
        val romanianKey = LearningEngine.skillKey(Subject.MATH, romanian)
        assertTrue(russianKey != romanianKey)

        var state = emptyMap<String, SkillMemory>()
        state = LearningEngine.recordAnswer(state, Subject.MATH, russian, false, 1_000L)
        state = LearningEngine.recordAnswer(state, Subject.MATH, romanian, false, 2_000L)

        assertEquals(2, LearningEngine.pendingReviewCount(state, Subject.MATH))
        val restored = LearningEngine.deserialize(LearningEngine.serialize(state))
        assertEquals(2, LearningEngine.pendingReviewCount(restored, Subject.MATH))
        val reviews = LearningEngine.buildReviewSession(Lang.EN, Subject.MATH, restored, count = 10)
        assertEquals(2, reviews.size)
        assertEquals(setOf("RU", "RO"), reviews.map { it.curriculumCode }.toSet())
    }

    @Test
    fun reviewRestoresTheSameTaskAcrossLanguagesAndCurricula() {
        val russian = QuestionBank.build(
            Lang.RU, Subject.MATH, 5,
            curriculumCode = "RO",
            curriculumGrade = 5,
            examGoal = "BAC",
            institutionType = "SCHOOL"
        ).first()
        val english = QuestionBank.build(
            Lang.EN, Subject.MATH, 5,
            curriculumCode = "RO",
            curriculumGrade = 5,
            examGoal = "BAC",
            institutionType = "SCHOOL"
        ).first()

        assertEquals(LearningEngine.questionKey(russian), LearningEngine.questionKey(english))

        val recorded = LearningEngine.recordAnswer(emptyMap(), Subject.MATH, russian, false, 1_000L)
        val restored = LearningEngine.deserialize(LearningEngine.serialize(recorded))
        val memory = restored.getValue(LearningEngine.skillKey(Subject.MATH, russian))

        assertEquals("RO", memory.curriculumCode)
        assertEquals(5, memory.curriculumGrade)
        assertEquals("BAC", memory.examGoal)
        assertEquals("SCHOOL", memory.institutionType)

        val review = LearningEngine.buildReviewSession(Lang.EN, Subject.MATH, restored)
        assertEquals(1, review.size)
        assertEquals(english.prompt, review.single().prompt)
        assertEquals(english.standard, review.single().standard)
        assertEquals(english.examTracks, review.single().examTracks)
    }
}
