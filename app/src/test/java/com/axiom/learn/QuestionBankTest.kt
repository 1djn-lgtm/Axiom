package com.axiom.learn

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class QuestionBankTest {
    @Test
    fun eachSubjectHasAtLeastFiveHundredTasks() {
        val mathCount = (1..14).sumOf { QuestionBank.build(Lang.RU, Subject.MATH, it).size }
        val physicsCount = (1..14).sumOf { QuestionBank.build(Lang.RU, Subject.PHYSICS, it).size }
        assertEquals(700, mathCount)
        assertEquals(700, physicsCount)
    }

    @Test
    fun everyLevelHasFiftyQuestionsPerSubject() {
        for (grade in 1..14) {
            assertEquals(50, QuestionBank.build(Lang.RU, Subject.MATH, grade).size)
            assertEquals(50, QuestionBank.build(Lang.RU, Subject.PHYSICS, grade).size)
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
