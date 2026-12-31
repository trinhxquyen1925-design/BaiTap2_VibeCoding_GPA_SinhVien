package com.example

import com.example.data.model.AcademicStanding
import com.example.data.model.AttemptWithComponents
import com.example.data.model.ComponentInput
import com.example.data.model.CourseAttemptEntity
import com.example.data.model.CourseEntity
import com.example.data.model.LetterGrade
import com.example.data.model.RetakePolicy
import com.example.data.model.SemesterEntity
import com.example.data.model.SimulatedCourseEntity
import com.example.domain.GpaCalculator
import com.example.domain.GradeScale
import com.example.domain.TargetForecastStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GpaCalculatorTest {

    private val defaultScale = GradeScale.DEFAULT

    @Test
    fun score10ToLetterGrade_defaultScaleBoundaries() {
        assertEquals(LetterGrade.A, defaultScale.score10ToLetterGrade(10.0))
        assertEquals(LetterGrade.A, defaultScale.score10ToLetterGrade(8.5))
        assertEquals(LetterGrade.B, defaultScale.score10ToLetterGrade(8.49))
        assertEquals(LetterGrade.B, defaultScale.score10ToLetterGrade(7.0))
        assertEquals(LetterGrade.C, defaultScale.score10ToLetterGrade(6.99))
        assertEquals(LetterGrade.C, defaultScale.score10ToLetterGrade(5.5))
        assertEquals(LetterGrade.D, defaultScale.score10ToLetterGrade(5.49))
        assertEquals(LetterGrade.D, defaultScale.score10ToLetterGrade(4.0))
        assertEquals(LetterGrade.F, defaultScale.score10ToLetterGrade(3.99))
        assertEquals(LetterGrade.F, defaultScale.score10ToLetterGrade(0.0))
    }

    @Test
    fun score10ToLetterGrade_customScale() {
        val custom = GradeScale(aMin = 9.0, bMin = 7.5, cMin = 6.0, dMin = 4.5)
        assertNull(custom.validate())
        assertEquals(LetterGrade.B, custom.score10ToLetterGrade(8.6))
        assertEquals(LetterGrade.A, custom.score10ToLetterGrade(9.0))
        assertEquals(LetterGrade.F, custom.score10ToLetterGrade(4.2))
    }

    @Test
    fun customScale_invalidOrderFailsValidation() {
        val invalid = GradeScale(aMin = 7.0, bMin = 8.0, cMin = 5.5, dMin = 4.0)
        assertNotNull(invalid.validate())
    }

    @Test
    fun componentScore_validWeights100Percent() {
        val result = GpaCalculator.calculateComponentFinalScore(
            listOf(
                ComponentInput("Chuyên cần", 10.0, 9.0),
                ComponentInput("Giữa kỳ", 30.0, 8.0),
                ComponentInput("Cuối kỳ", 60.0, 8.5),
            )
        )
        assertTrue(result.isValid)
        assertEquals(8.4, result.finalScore10!!, 0.0001)
        assertNull(result.errorMessage)
        assertTrue(result.formulaText.contains("="))
    }

    @Test
    fun componentScore_deficitWeightRejected() {
        val result = GpaCalculator.calculateComponentFinalScore(
            listOf(
                ComponentInput("Chuyên cần", 10.0, 8.0),
                ComponentInput("Giữa kỳ", 20.0, 7.0),
                ComponentInput("Cuối kỳ", 60.0, 9.0),
            )
        )
        assertFalse(result.isValid)
        assertNull(result.finalScore10)
        assertEquals(-10.0, result.weightDifferencePercent, 0.0001)
        assertTrue(result.errorMessage!!.contains("thiếu 10"))
    }

    @Test
    fun componentScore_surplusWeightRejected() {
        val result = GpaCalculator.calculateComponentFinalScore(
            listOf(
                ComponentInput("Chuyên cần", 20.0, 8.0),
                ComponentInput("Giữa kỳ", 30.0, 7.0),
                ComponentInput("Cuối kỳ", 60.0, 9.0),
            )
        )
        assertFalse(result.isValid)
        assertNull(result.finalScore10)
        assertEquals(10.0, result.weightDifferencePercent, 0.0001)
        assertTrue(result.errorMessage!!.contains("thừa 10"))
    }

    @Test
    fun componentScore_outOfRangeScoreRejected() {
        val result = GpaCalculator.calculateComponentFinalScore(
            listOf(
                ComponentInput("Chuyên cần", 10.0, 11.0),
                ComponentInput("Giữa kỳ", 30.0, 7.0),
                ComponentInput("Cuối kỳ", 60.0, 8.0),
            )
        )
        assertFalse(result.isValid)
        assertNull(result.finalScore10)
    }

    @Test
    fun emptyDataset_returnsZeroWithoutDivideByZero() {
        val summary = GpaCalculator.calculateAcademicSummary(
            semesters = emptyList(),
            courses = emptyList(),
            attempts = emptyList(),
            gradeScale = defaultScale,
            retakePolicy = RetakePolicy.HIGHEST,
            totalProgramCredits = 150,
        )
        assertFalse(summary.hasGradedData)
        assertEquals(0.0, summary.cumulativeGpa4, 0.0001)
        assertEquals(0.0, summary.cumulativeAvg10, 0.0001)
        assertEquals(AcademicStanding.CHUA_CO_DU_LIEU, summary.standing)
        assertEquals(0, summary.passedCredits)
        assertEquals(0, summary.failedCredits)
        assertEquals(150, summary.remainingProgramCredits)
    }

    @Test
    fun semesterAndCumulativeGpa_ungradedAndFailedHandledCorrectly() {
        val sem1 = SemesterEntity(id = 1, name = "HK1", academicYear = "2024", displayOrder = 1)
        val c1 = CourseEntity(id = 1, courseCode = "C1", name = "Giải tích", credits = 3)
        val c2 = CourseEntity(id = 2, courseCode = "C2", name = "Vật lý", credits = 3)
        val c3 = CourseEntity(id = 3, courseCode = "C3", name = "Đang học", credits = 4)

        val attempts = listOf(
            AttemptWithComponents(CourseAttemptEntity(id = 1, courseId = 1, semesterId = 1, finalScore10 = 9.0, isGraded = true)), // A=4.0
            AttemptWithComponents(CourseAttemptEntity(id = 2, courseId = 2, semesterId = 1, finalScore10 = 3.0, isGraded = true)), // F=0.0
            AttemptWithComponents(CourseAttemptEntity(id = 3, courseId = 3, semesterId = 1, finalScore10 = null, isGraded = false)), // ungraded
        )

        val summary = GpaCalculator.calculateAcademicSummary(
            semesters = listOf(sem1),
            courses = listOf(c1, c2, c3),
            attempts = attempts,
            gradeScale = defaultScale,
            retakePolicy = RetakePolicy.HIGHEST,
            totalProgramCredits = 120,
        )

        assertTrue(summary.hasGradedData)
        // Only c1 (3TC * 4.0) + c2 (3TC * 0.0) = 12 / 6 = 2.0
        assertEquals(2.0, summary.cumulativeGpa4, 0.0001)
        assertEquals(6.0, summary.cumulativeAvg10, 0.0001)
        assertEquals(6, summary.totalAttemptedCredits)
        assertEquals(3, summary.passedCredits)
        assertEquals(3, summary.failedCredits)
        assertEquals(1, summary.failedCourseCount)
        assertEquals(1, summary.ungradedCourseCount)
        assertEquals(4, summary.semesterSummaries.first().ungradedCredits)
        assertEquals(AcademicStanding.TRUNG_BINH, summary.standing)
        assertTrue(summary.warnings.isNotEmpty())
    }

    @Test
    fun retakePolicy_highestVsLatest() {
        val sem1 = SemesterEntity(id = 1, name = "HK1", academicYear = "2024", displayOrder = 1)
        val sem2 = SemesterEntity(id = 2, name = "HK2", academicYear = "2024", displayOrder = 2)
        val c1 = CourseEntity(id = 1, courseCode = "MAT101", name = "Toán rời rạc", credits = 3)
        val attempts = listOf(
            AttemptWithComponents(CourseAttemptEntity(id = 1, courseId = 1, semesterId = 1, attemptNumber = 1, finalScore10 = 6.5, isGraded = true)), // C=2.0
            AttemptWithComponents(CourseAttemptEntity(id = 2, courseId = 1, semesterId = 2, attemptNumber = 2, finalScore10 = 5.0, isGraded = true)), // D=1.0
        )

        val highestSummary = GpaCalculator.calculateAcademicSummary(
            semesters = listOf(sem1, sem2),
            courses = listOf(c1),
            attempts = attempts,
            gradeScale = defaultScale,
            retakePolicy = RetakePolicy.HIGHEST,
            totalProgramCredits = 100,
        )
        assertEquals(3, highestSummary.totalAttemptedCredits) // credits counted ONCE
        assertEquals(2.0, highestSummary.cumulativeGpa4, 0.0001) // HK1 C
        assertEquals(2.0, highestSummary.semesterSummaries[0].gpa4, 0.0001) // HK1 still 2.0
        assertEquals(1.0, highestSummary.semesterSummaries[1].gpa4, 0.0001) // HK2 still 1.0

        val latestSummary = GpaCalculator.calculateAcademicSummary(
            semesters = listOf(sem1, sem2),
            courses = listOf(c1),
            attempts = attempts,
            gradeScale = defaultScale,
            retakePolicy = RetakePolicy.LATEST,
            totalProgramCredits = 100,
        )
        assertEquals(3, latestSummary.totalAttemptedCredits) // credits counted ONCE
        assertEquals(1.0, latestSummary.cumulativeGpa4, 0.0001) // HK2 D
    }

    @Test
    fun retakeFailedCoursePassed_removesFailedCountInCumulative() {
        val sem1 = SemesterEntity(id = 1, name = "HK1", academicYear = "2024", displayOrder = 1)
        val sem2 = SemesterEntity(id = 2, name = "HK2", academicYear = "2024", displayOrder = 2)
        val c1 = CourseEntity(id = 1, courseCode = "MAT103", name = "Giải tích 2", credits = 3)
        val attempts = listOf(
            AttemptWithComponents(CourseAttemptEntity(id = 1, courseId = 1, semesterId = 1, attemptNumber = 1, finalScore10 = 3.0, isGraded = true)), // F=0.0
            AttemptWithComponents(CourseAttemptEntity(id = 2, courseId = 1, semesterId = 2, attemptNumber = 2, finalScore10 = 7.5, isGraded = true)), // B=3.0
        )

        val summary = GpaCalculator.calculateAcademicSummary(
            semesters = listOf(sem1, sem2),
            courses = listOf(c1),
            attempts = attempts,
            gradeScale = defaultScale,
            retakePolicy = RetakePolicy.HIGHEST,
            totalProgramCredits = 100,
        )
        assertEquals(3.0, summary.cumulativeGpa4, 0.0001)
        assertEquals(0, summary.failedCourseCount)
        assertEquals(0, summary.failedCredits)
        assertEquals(3, summary.passedCredits)
        assertEquals(1, summary.semesterSummaries[0].failedCourseCount) // HK1 still shows historical F
        assertEquals(0, summary.semesterSummaries[1].failedCourseCount)
    }

    @Test
    fun forecastTargetGpa_achievableImpossibleAndAlreadyAchieved() {
        // Achievable: current 60 TC, 180 points (GPA 3.0), target 3.2, next 20 TC -> (3.2*80 - 180)/20 = 76/20 = 3.8
        val achievable = GpaCalculator.forecastTargetGpa(
            currentQualityPoints = 180.0,
            currentCredits = 60,
            targetGpa = 3.2,
            plannedCredits = 20,
        )
        assertEquals(TargetForecastStatus.ACHIEVABLE, achievable.status)
        assertEquals(3.8, achievable.requiredGpa4!!, 0.0001)
        assertTrue(achievable.formulaBreakdown.contains("60 + 20"))

        // Impossible: current 60 TC, 150 points (GPA 2.5), target 3.2, next 15 TC -> (3.2*75 - 150)/15 = 90/15 = 6.0 > 4.0
        val impossible = GpaCalculator.forecastTargetGpa(
            currentQualityPoints = 150.0,
            currentCredits = 60,
            targetGpa = 3.2,
            plannedCredits = 15,
        )
        assertEquals(TargetForecastStatus.IMPOSSIBLE_IN_ONE_SEMESTER, impossible.status)
        assertTrue(impossible.requiredGpa4!! > 4.0)
        assertNotNull(impossible.suggestedMinCreditsFor4)

        // Already achieved: current 60 TC, 210 points (GPA 3.5), target 3.2, next 15 TC -> (3.2*75 - 210)/15 = 30/15 = 2.0
        val achieved = GpaCalculator.forecastTargetGpa(
            currentQualityPoints = 210.0,
            currentCredits = 60,
            targetGpa = 3.2,
            plannedCredits = 15,
        )
        assertEquals(TargetForecastStatus.ALREADY_ACHIEVED, achieved.status)
        assertEquals(2.0, achieved.minimumMaintainGpa4!!, 0.0001)

        // No graded data yet
        val empty = GpaCalculator.forecastTargetGpa(0.0, 0, 3.2, 18)
        assertEquals(TargetForecastStatus.NO_GRADED_DATA_YET, empty.status)
        assertEquals(3.2, empty.requiredGpa4!!, 0.0001)

        // Invalid credits
        val invalidCredits = GpaCalculator.forecastTargetGpa(100.0, 40, 3.2, 0)
        assertEquals(TargetForecastStatus.INVALID_INPUT, invalidCredits.status)
    }

    @Test
    fun simulateNextSemester_calculatesProjectedGpaAccurately() {
        val sims = listOf(
            SimulatedCourseEntity(id = 1, name = "AI", credits = 3, expectedScore10 = 8.8), // A = 4.0 -> 12
            SimulatedCourseEntity(id = 2, name = "Kiểm thử", credits = 3, expectedScore10 = 7.5), // B = 3.0 -> 9
        )
        // Current: 40 TC, 120 pts (GPA 3.0). Sim: 6 TC, 21 pts (GPA 3.5). Combined: 141 / 46 = 3.065217...
        val result = GpaCalculator.simulateNextSemester(
            currentQualityPoints = 120.0,
            currentCredits = 40,
            simulatedCourses = sims,
            gradeScale = defaultScale,
        )
        assertTrue(result.hasSimulatedCourses)
        assertEquals(6, result.totalSimulatedCredits)
        assertEquals(3.5, result.simulatedSemesterGpa4, 0.0001)
        assertEquals(141.0 / 46.0, result.projectedCumulativeGpa4, 0.0001)
        assertEquals((141.0 / 46.0) - 3.0, result.cumulativeGpaDelta, 0.0001)
    }
}
