package com.axiom.learn

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class EducationProfileTest {
    @Test
    fun russianSchoolOffersGradesOneThroughEleven() {
        val profile = EducationProfile(countryCode = "RU", institutionType = "SCHOOL").normalized()
        assertEquals(1, profile.availableLevels().first().first)
        assertEquals(11, profile.availableLevels().last().first)
        assertEquals("RU-FGOS-OOO-G7", EducationCurriculum.standardTag("RU", "SCHOOL", 7))
    }

    @Test
    fun romanianSchoolIncludesPreparatoryClassAndTwelveGrades() {
        val profile = EducationProfile(countryCode = "RO", institutionType = "SCHOOL").normalized()
        assertEquals(0, profile.availableLevels().first().first)
        assertEquals(12, profile.availableLevels().last().first)
        assertEquals("RO-PREPARATORY", EducationCurriculum.standardTag("RO", "SCHOOL", 0))
        assertEquals("RO-LOWER-SECONDARY-G8", EducationCurriculum.standardTag("RO", "SCHOOL", 8))
        assertEquals("RO-UPPER-SECONDARY-G12", EducationCurriculum.standardTag("RO", "SCHOOL", 12))
    }

    @Test
    fun collegeAndUniversityKeepTheirRealCourseNumbers() {
        val college = EducationProfile(
            countryCode = "RO",
            institutionType = "COLLEGE",
            classLevel = 2
        ).normalized()
        val university = EducationProfile(
            countryCode = "RU",
            institutionType = "UNIVERSITY",
            classLevel = 4
        ).normalized()

        assertEquals(12, college.learningGrade)
        assertEquals(2, college.curriculumGrade)
        assertEquals("RO-VET-COURSE-2", EducationCurriculum.standardTag("RO", "COLLEGE", college.curriculumGrade))

        assertEquals(13, university.learningGrade)
        assertEquals(4, university.curriculumGrade)
        assertEquals("RU-UNIVERSITY-YEAR-4", EducationCurriculum.standardTag("RU", "UNIVERSITY", university.curriculumGrade))
    }

    @Test
    fun examGoalsAreRestrictedToTheSelectedEducationSystem() {
        val russian = EducationProfile(countryCode = "RU", examGoal = "OGE_EGE").normalized()
        val romanian = EducationProfile(countryCode = "RO", examGoal = "OGE_EGE").normalized()
        val international = EducationProfile(countryCode = "INTL", examGoal = "IB").normalized()

        assertEquals("OGE_EGE", russian.examGoal)
        assertEquals("NONE", romanian.examGoal)
        assertEquals("IB", international.examGoal)
        assertEquals("BAC", EducationProfile(countryCode = "RO", examGoal = "BAC").normalized().examGoal)
    }

    @Test
    fun invalidRemoteProfileValuesNormalizeToSafeDefaults() {
        val profile = EducationProfile(
            countryCode = "UNKNOWN",
            institutionType = "UNKNOWN",
            institutionName = "  " + "A".repeat(150) + "  ",
            classLevel = 99,
            studyProgram = "UNKNOWN",
            studyLanguage = "UNKNOWN",
            examGoal = "UNKNOWN"
        ).normalized()

        assertEquals("RU", profile.countryCode)
        assertEquals("SCHOOL", profile.institutionType)
        assertEquals(100, profile.institutionName.length)
        assertTrue(profile.classLevel in 1..11)
        assertEquals("GENERAL", profile.studyProgram)
        assertEquals("OTHER", profile.studyLanguage)
        assertEquals("NONE", profile.examGoal)
    }
}
