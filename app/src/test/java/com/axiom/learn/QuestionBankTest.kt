package com.axiom.learn

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class QuestionBankTest {
    @Test
    fun eachSubjectHasEightHundredFortyTasks() {
        val mathCount = (1..14).sumOf { QuestionBank.build(Lang.RU, Subject.MATH, it).size }
        val physicsCount = (1..14).sumOf { QuestionBank.build(Lang.RU, Subject.PHYSICS, it).size }
        assertEquals(840, mathCount)
        assertEquals(840, physicsCount)
    }

    @Test
    fun everyLevelHasSixtyQuestionsPerSubject() {
        for (grade in 1..14) {
            assertEquals(60, QuestionBank.build(Lang.RU, Subject.MATH, grade).size)
            assertEquals(60, QuestionBank.build(Lang.RU, Subject.PHYSICS, grade).size)
        }
    }

    @Test
    fun russianSchoolStagesAndExamTracksAreMappedSeparately() {
        val gradeFour = QuestionBank.build(Lang.RU, Subject.MATH, 4).first()
        val gradeSeven = QuestionBank.build(Lang.RU, Subject.PHYSICS, 7).first()
        val gradeNineMath = QuestionBank.build(Lang.RU, Subject.MATH, 9).first()
        val gradeElevenMath = QuestionBank.build(Lang.RU, Subject.MATH, 11).first()
        val gradeElevenPhysics = QuestionBank.build(Lang.RU, Subject.PHYSICS, 11).first()

        assertTrue(gradeFour.standard.startsWith("RU-FGOS-NOO"))
        assertTrue(gradeSeven.standard.startsWith("RU-FGOS-OOO"))
        assertTrue("ОГЭ-2027" in gradeNineMath.examTracks)
        assertTrue("ЕГЭ-2027: базовая математика" in gradeElevenMath.examTracks)
        assertTrue("ЕГЭ-2027: профильная математика" in gradeElevenMath.examTracks)
        assertTrue("ЕГЭ-2027: физика" in gradeElevenPhysics.examTracks)
    }

    @Test
    fun difficultyVariantsSpanAdaptiveLevelsForEachSchoolBand() {
        val expectedBands = mapOf(
            2 to setOf(1, 2),
            5 to setOf(2, 3),
            8 to setOf(3, 4),
            11 to setOf(4, 5)
        )
        for ((grade, expected) in expectedBands) {
            for (subject in Subject.values()) {
                val observed = QuestionBank.build(Lang.RU, subject, grade).map { it.difficulty }.toSet()
                assertEquals(expected, observed)
            }
        }
    }

    @Test
    fun newAppliedTaskFamiliesAreIncludedAtEveryLevel() {
        for (grade in 1..14) {
            assertTrue(QuestionBank.build(Lang.RU, Subject.MATH, grade).any { it.topic == "word_problem" })
            assertTrue(QuestionBank.build(Lang.RU, Subject.PHYSICS, grade).any { it.topic == "experiment" })
        }
    }

    @Test
    fun educationProfileUsesRomanianAndInternationalCurriculumTags() {
        val romanian = QuestionBank.build(Lang.RU, Subject.MATH, 11, "RO", 12, "BAC").first()
        val international = QuestionBank.build(Lang.EN, Subject.PHYSICS, 8, "INTL", 8, "IB").first()
        assertTrue(romanian.standard.startsWith("RO-UPPER-SECONDARY"))
        assertTrue("RO-BACCALAUREATE-PRACTICE" in romanian.examTracks)
        assertTrue(international.standard.startsWith("INTL-GRADE"))
        assertTrue("IB-STYLE-PRACTICE" in international.examTracks)
    }

    @Test
    fun collegeAndUniversityBanksKeepInstitutionSpecificStandardTags() {
        val college = QuestionBank.build(Lang.RU, Subject.MATH, 12, "RO", 2, "BAC", "COLLEGE").first()
        val university = QuestionBank.build(Lang.EN, Subject.PHYSICS, 13, "RU", 4, "UNIVERSITY", "UNIVERSITY").first()
        assertEquals("RO-VET-COURSE-2", college.standard)
        assertEquals("RU-UNIVERSITY-YEAR-4", university.standard)
        assertTrue("RO-VET-CURRICULUM" in college.examTracks)
        assertTrue("UNIVERSITY-CURRICULUM" in university.examTracks)
    }

    @Test
    fun taskIdsAreUniqueAndStableAcrossInterfaceLanguages() {
        for (subject in Subject.values()) {
            for (grade in 1..14) {
                val russian = QuestionBank.build(Lang.RU, subject, grade)
                val english = QuestionBank.build(Lang.EN, subject, grade)
                val russianIds = russian.map { it.questionId }
                val englishIds = english.map { it.questionId }

                assertEquals(russian.size, russianIds.toSet().size)
                assertTrue(russianIds.all { it.isNotBlank() })
                assertEquals(russianIds.toSet(), englishIds.toSet())
            }
        }
    }

    @Test
    fun generatedQuestionsHaveValidChoicesAndMetadataInAllLanguages() {
        for (lang in Lang.values()) {
            for (subject in Subject.values()) {
                for (grade in 1..14) {
                    val tasks = QuestionBank.build(lang, subject, grade)
                    assertTrue(tasks.all { it.prompt.isNotBlank() })
                    assertTrue(tasks.all { it.explanation.isNotBlank() })
                    assertTrue(tasks.all { it.choices.size == 4 && it.choices.distinct().size == 4 })
                    assertTrue(tasks.all { it.correct in 0..3 })
                    assertTrue(tasks.all { it.grade == grade && it.difficulty in 1..5 })
                    assertTrue(tasks.all { it.skill.isNotBlank() && it.standard.isNotBlank() })
                }
            }
        }
    }
}
