package com.example

import com.example.data.model.AcademicStanding
import com.example.data.model.AttemptWithComponents
import com.example.data.model.ComponentInput
import com.example.data.model.CourseAttemptEntity
import com.example.data.model.CourseEntity
import com.example.data.model.GradeEntryMode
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
    fun score10ToLetterGrade_tnutExactBoundaries() {
        // A+ (9.0 - 10.0) & A (8.5 - 8.9)
        assertEquals(LetterGrade.A_PLUS, defaultScale.score10ToLetterGrade(10.0))
        assertEquals(LetterGrade.A_PLUS, defaultScale.score10ToLetterGrade(9.0))
        assertEquals(LetterGrade.A, defaultScale.score10ToLetterGrade(8.9))
        assertEquals(LetterGrade.A, defaultScale.score10ToLetterGrade(8.5))
        // B+ (8.0 - 8.4) & B (7.0 - 7.9)
        assertEquals(LetterGrade.B_PLUS, defaultScale.score10ToLetterGrade(8.4))
        assertEquals(LetterGrade.B_PLUS, defaultScale.score10ToLetterGrade(8.0))
        assertEquals(LetterGrade.B, defaultScale.score10ToLetterGrade(7.9))
        assertEquals(LetterGrade.B, defaultScale.score10ToLetterGrade(7.0))
        // C+ (6.5 - 6.9) & C (5.5 - 6.4)
        assertEquals(LetterGrade.C_PLUS, defaultScale.score10ToLetterGrade(6.9))
        assertEquals(LetterGrade.C_PLUS, defaultScale.score10ToLetterGrade(6.5))
        assertEquals(LetterGrade.C, defaultScale.score10ToLetterGrade(6.4))
        assertEquals(LetterGrade.C, defaultScale.score10ToLetterGrade(5.5))
        // D+ (5.0 - 5.4) & D (4.0 - 4.9)
        assertEquals(LetterGrade.D_PLUS, defaultScale.score10ToLetterGrade(5.4))
        assertEquals(LetterGrade.D_PLUS, defaultScale.score10ToLetterGrade(5.0))
        assertEquals(LetterGrade.D, defaultScale.score10ToLetterGrade(4.9))
        assertEquals(LetterGrade.D, defaultScale.score10ToLetterGrade(4.0))
        // F (< 4.0)
        assertEquals(LetterGrade.F, defaultScale.score10ToLetterGrade(3.9))
        assertEquals(LetterGrade.F, defaultScale.score10ToLetterGrade(0.0))

        // Verify GPA 4.0 mapping for all 9 TNUT levels
        assertEquals(4.0, LetterGrade.A_PLUS.defaultGpa4, 0.0001)
        assertEquals(3.7, LetterGrade.A.defaultGpa4, 0.0001)
        assertEquals(3.5, LetterGrade.B_PLUS.defaultGpa4, 0.0001)
        assertEquals(3.0, LetterGrade.B.defaultGpa4, 0.0001)
        assertEquals(2.5, LetterGrade.C_PLUS.defaultGpa4, 0.0001)
        assertEquals(2.0, LetterGrade.C.defaultGpa4, 0.0001)
        assertEquals(1.5, LetterGrade.D_PLUS.defaultGpa4, 0.0001)
        assertEquals(1.0, LetterGrade.D.defaultGpa4, 0.0001)
        assertEquals(0.0, LetterGrade.F.defaultGpa4, 0.0001)
    }

    @Test
    fun score10Rounding_halfUpToOneDecimalBeforeConversion() {
        assertEquals(LetterGrade.A, defaultScale.score10ToLetterGrade(8.94))
        assertEquals(LetterGrade.A_PLUS, defaultScale.score10ToLetterGrade(8.95))
        assertEquals(LetterGrade.B_PLUS, defaultScale.score10ToLetterGrade(8.44))
        assertEquals(LetterGrade.A, defaultScale.score10ToLetterGrade(8.45))
        assertEquals(LetterGrade.C, defaultScale.score10ToLetterGrade(6.44))
        assertEquals(LetterGrade.C_PLUS, defaultScale.score10ToLetterGrade(6.45))
        assertEquals(LetterGrade.D, defaultScale.score10ToLetterGrade(4.94))
        assertEquals(LetterGrade.D_PLUS, defaultScale.score10ToLetterGrade(4.95))
        assertEquals(LetterGrade.F, defaultScale.score10ToLetterGrade(3.94))
        assertEquals(LetterGrade.D, defaultScale.score10ToLetterGrade(3.95))
    }

    @Test
    fun score10ToLetterGrade_customScale() {
        val custom = GradeScale(
            aPlusMin = 9.2, aMin = 8.6, bPlusMin = 8.0, bMin = 7.2,
            cPlusMin = 6.5, cMin = 5.5, dPlusMin = 5.0, dMin = 4.2,
        )
        assertNull(custom.validate())
        assertEquals(LetterGrade.A, custom.score10ToLetterGrade(9.0))
        assertEquals(LetterGrade.A_PLUS, custom.score10ToLetterGrade(9.2))
        assertEquals(LetterGrade.F, custom.score10ToLetterGrade(4.1))
    }

    @Test
    fun customScale_invalidOrderFailsValidation() {
        val invalid = GradeScale(
            aPlusMin = 8.5, aMin = 9.0, bPlusMin = 8.0, bMin = 7.0,
            cPlusMin = 6.5, cMin = 5.5, dPlusMin = 5.0, dMin = 4.0,
        )
        assertNotNull(invalid.validate())
    }

    @Test
    fun componentScore_roundsComponentsAndFinalScoreToOneDecimal() {
        // 10%*9.0 + 30%*8.5 + 60%*9.0 = 0.9 + 2.55 + 5.4 = 8.85 -> 8.9 (A, 3.7)
        val res1 = GpaCalculator.calculateComponentFinalScore(
            listOf(
                ComponentInput("Chuyên cần", 10.0, 9.0),
                ComponentInput("Giữa kỳ", 30.0, 8.5),
                ComponentInput("Cuối kỳ", 60.0, 9.0),
            )
        )
        assertTrue(res1.isValid)
        val score1 = requireNotNull(res1.finalScore10)
        assertEquals(8.9, score1, 0.0001)
        assertEquals(LetterGrade.A, defaultScale.score10ToLetterGrade(score1))

        // 10%*10.0 + 30%*8.5 + 60%*9.0 = 1.0 + 2.55 + 5.4 = 8.95 -> 9.0 (A+, 4.0)
        val res2 = GpaCalculator.calculateComponentFinalScore(
            listOf(
                ComponentInput("Chuyên cần", 10.0, 10.0),
                ComponentInput("Giữa kỳ", 30.0, 8.5),
                ComponentInput("Cuối kỳ", 60.0, 9.0),
            )
        )
        assertTrue(res2.isValid)
        val score2 = requireNotNull(res2.finalScore10)
        assertEquals(9.0, score2, 0.0001)
        assertEquals(LetterGrade.A_PLUS, defaultScale.score10ToLetterGrade(score2))
    }

    @Test
    fun componentScore_deficitAndSurplusWeightRejected() {
        val deficit = GpaCalculator.calculateComponentFinalScore(
            listOf(
                ComponentInput("Chuyên cần", 10.0, 8.0),
                ComponentInput("Giữa kỳ", 20.0, 7.0),
                ComponentInput("Cuối kỳ", 60.0, 9.0),
            )
        )
        assertFalse(deficit.isValid)
        assertEquals(-10.0, deficit.weightDifferencePercent, 0.0001)
        assertTrue(deficit.errorMessage!!.contains("thiếu 10"))

        val surplus = GpaCalculator.calculateComponentFinalScore(
            listOf(
                ComponentInput("Chuyên cần", 20.0, 8.0),
                ComponentInput("Giữa kỳ", 30.0, 7.0),
                ComponentInput("Cuối kỳ", 60.0, 9.0),
            )
        )
        assertFalse(surplus.isValid)
        assertEquals(10.0, surplus.weightDifferencePercent, 0.0001)
        assertTrue(surplus.errorMessage!!.contains("thừa 10"))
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
    fun specialGrades_ctAndDcCountAsZeroAndNotPassed() {
        val sem1 = SemesterEntity(id = 1, name = "HK1", academicYear = "2024", displayOrder = 1)
        val c1 = CourseEntity(id = 1, courseCode = "IT1", name = "Lập trình", credits = 3)
        val c2 = CourseEntity(id = 2, courseCode = "LAW1", name = "Pháp luật", credits = 2)
        val c3 = CourseEntity(id = 3, courseCode = "PHY1", name = "Vật lý", credits = 3)

        val attempts = listOf(
            AttemptWithComponents(CourseAttemptEntity(id = 1, courseId = 1, semesterId = 1, finalScore10 = 9.0, isGraded = true)), // A+ = 4.0
            AttemptWithComponents(CourseAttemptEntity(id = 2, courseId = 2, semesterId = 1, gradeEntryMode = GradeEntryMode.SPECIAL.storageValue, specialGrade = "CT", finalScore10 = 0.0, isGraded = true)), // CT = 0.0
            AttemptWithComponents(CourseAttemptEntity(id = 3, courseId = 3, semesterId = 1, gradeEntryMode = GradeEntryMode.SPECIAL.storageValue, specialGrade = "DC", finalScore10 = 0.0, isGraded = true)), // DC = 0.0
        )

        val summary = GpaCalculator.calculateAcademicSummary(
            semesters = listOf(sem1),
            courses = listOf(c1, c2, c3),
            attempts = attempts,
            gradeScale = defaultScale,
            retakePolicy = RetakePolicy.HIGHEST,
            totalProgramCredits = 120,
        )

        // GPA4 = (3*4.0 + 2*0.0 + 3*0.0) / 8 = 12 / 8 = 1.50
        assertEquals(8, summary.totalAttemptedCredits)
        assertEquals(3, summary.passedCredits)
        assertEquals(5, summary.failedCredits)
        assertEquals(2, summary.failedCourseCount)
        assertEquals(1.5, summary.cumulativeGpa4, 0.0001)
        assertEquals((3 * 9.0) / 8.0, summary.cumulativeAvg10, 0.0001)
        assertEquals(1.5, summary.semesterSummaries.first().gpa4, 0.0001)
        assertEquals(1, summary.gradeDistribution.first { it.grade == LetterGrade.CT }.courseCount)
        assertEquals(1, summary.gradeDistribution.first { it.grade == LetterGrade.DC }.courseCount)
        assertTrue(summary.warnings.any { it.contains("CT/DC") })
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
            AttemptWithComponents(CourseAttemptEntity(id = 1, courseId = 1, semesterId = 1, finalScore10 = 8.5, isGraded = true)), // A = 3.7
            AttemptWithComponents(CourseAttemptEntity(id = 2, courseId = 2, semesterId = 1, finalScore10 = 3.9, isGraded = true)), // F = 0.0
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
        // Only c1 (3TC * 3.7) + c2 (3TC * 0.0) = 11.1 / 6 = 1.85
        assertEquals(1.85, summary.cumulativeGpa4, 0.0001)
        assertEquals(6.2, summary.cumulativeAvg10, 0.0001)
        assertEquals(6, summary.totalAttemptedCredits)
        assertEquals(3, summary.passedCredits)
        assertEquals(3, summary.failedCredits)
        assertEquals(1, summary.failedCourseCount)
        assertEquals(1, summary.ungradedCourseCount)
        assertEquals(4, summary.semesterSummaries.first().ungradedCredits)
        assertEquals(AcademicStanding.YEU, summary.standing)
        assertTrue(summary.warnings.isNotEmpty())
    }

    @Test
    fun retakePolicy_highestVsLatest() {
        val sem1 = SemesterEntity(id = 1, name = "HK1", academicYear = "2024", displayOrder = 1)
        val sem2 = SemesterEntity(id = 2, name = "HK2", academicYear = "2024", displayOrder = 2)
        val c1 = CourseEntity(id = 1, courseCode = "MAT101", name = "Toán rời rạc", credits = 3)
        val attempts = listOf(
            AttemptWithComponents(CourseAttemptEntity(id = 1, courseId = 1, semesterId = 1, attemptNumber = 1, finalScore10 = 6.5, isGraded = true)), // C+ = 2.5
            AttemptWithComponents(CourseAttemptEntity(id = 2, courseId = 1, semesterId = 2, attemptNumber = 2, finalScore10 = 5.0, isGraded = true)), // D+ = 1.5
        )

        val highestSummary = GpaCalculator.calculateAcademicSummary(
            semesters = listOf(sem1, sem2),
            courses = listOf(c1),
            attempts = attempts,
            gradeScale = defaultScale,
            retakePolicy = RetakePolicy.HIGHEST,
            totalProgramCredits = 100,
        )
        assertEquals(3, highestSummary.totalAttemptedCredits)
        assertEquals(2.5, highestSummary.cumulativeGpa4, 0.0001)
        assertEquals(2.5, highestSummary.semesterSummaries[0].gpa4, 0.0001)
        assertEquals(1.5, highestSummary.semesterSummaries[1].gpa4, 0.0001)

        val latestSummary = GpaCalculator.calculateAcademicSummary(
            semesters = listOf(sem1, sem2),
            courses = listOf(c1),
            attempts = attempts,
            gradeScale = defaultScale,
            retakePolicy = RetakePolicy.LATEST,
            totalProgramCredits = 100,
        )
        assertEquals(3, latestSummary.totalAttemptedCredits)
        assertEquals(1.5, latestSummary.cumulativeGpa4, 0.0001)
    }

    @Test
    fun retakeFailedCoursePassed_removesFailedCountInCumulative() {
        val sem1 = SemesterEntity(id = 1, name = "HK1", academicYear = "2024", displayOrder = 1)
        val sem2 = SemesterEntity(id = 2, name = "HK2", academicYear = "2024", displayOrder = 2)
        val c1 = CourseEntity(id = 1, courseCode = "MAT103", name = "Giải tích 2", credits = 3)
        val attempts = listOf(
            AttemptWithComponents(CourseAttemptEntity(id = 1, courseId = 1, semesterId = 1, attemptNumber = 1, finalScore10 = 3.0, isGraded = true)), // F = 0.0
            AttemptWithComponents(CourseAttemptEntity(id = 2, courseId = 1, semesterId = 2, attemptNumber = 2, finalScore10 = 8.0, isGraded = true)), // B+ = 3.5
        )

        val summary = GpaCalculator.calculateAcademicSummary(
            semesters = listOf(sem1, sem2),
            courses = listOf(c1),
            attempts = attempts,
            gradeScale = defaultScale,
            retakePolicy = RetakePolicy.HIGHEST,
            totalProgramCredits = 100,
        )
        assertEquals(3.5, summary.cumulativeGpa4, 0.0001)
        assertEquals(0, summary.failedCourseCount)
        assertEquals(0, summary.failedCredits)
        assertEquals(3, summary.passedCredits)
        assertEquals(1, summary.semesterSummaries[0].failedCourseCount)
        assertEquals(0, summary.semesterSummaries[1].failedCourseCount)
    }

    @Test
    fun forecastTargetGpa_achievableImpossibleAndAlreadyAchieved() {
        val achievable = GpaCalculator.forecastTargetGpa(180.0, 60, 3.2, 20)
        assertEquals(TargetForecastStatus.ACHIEVABLE, achievable.status)
        assertEquals(3.8, achievable.requiredGpa4!!, 0.0001)
        assertTrue(achievable.formulaBreakdown.contains("60 + 20"))

        val impossible = GpaCalculator.forecastTargetGpa(150.0, 60, 3.2, 15)
        assertEquals(TargetForecastStatus.IMPOSSIBLE_IN_ONE_SEMESTER, impossible.status)
        assertTrue(impossible.requiredGpa4!! > 4.0)
        assertNotNull(impossible.suggestedMinCreditsFor4)

        val achieved = GpaCalculator.forecastTargetGpa(210.0, 60, 3.2, 15)
        assertEquals(TargetForecastStatus.ALREADY_ACHIEVED, achieved.status)
        assertEquals(2.0, achieved.minimumMaintainGpa4!!, 0.0001)

        val empty = GpaCalculator.forecastTargetGpa(0.0, 0, 3.2, 18)
        assertEquals(TargetForecastStatus.NO_GRADED_DATA_YET, empty.status)
        assertEquals(3.2, empty.requiredGpa4!!, 0.0001)

        val invalidCredits = GpaCalculator.forecastTargetGpa(100.0, 40, 3.2, 0)
        assertEquals(TargetForecastStatus.INVALID_INPUT, invalidCredits.status)
    }

    @Test
    fun simulateNextSemester_usesTnutScaleAndRounding() {
        val sims = listOf(
            SimulatedCourseEntity(id = 1, name = "AI", credits = 3, expectedScore10 = 8.95), // rounds to 9.0 -> A+ (4.0) -> 12.0
            SimulatedCourseEntity(id = 2, name = "Kiểm thử", credits = 3, expectedScore10 = 8.5), // A (3.7) -> 11.1
        )
        // Current: 40 TC, 120 pts (GPA 3.0). Sim: 6 TC, 23.1 pts (GPA 3.85). Combined: 143.1 / 46
        val result = GpaCalculator.simulateNextSemester(
            currentQualityPoints = 120.0,
            currentCredits = 40,
            simulatedCourses = sims,
            gradeScale = defaultScale,
        )
        assertTrue(result.hasSimulatedCourses)
        assertEquals(6, result.totalSimulatedCredits)
        assertEquals(23.1 / 6.0, result.simulatedSemesterGpa4, 0.0001)
        assertEquals(143.1 / 46.0, result.projectedCumulativeGpa4, 0.0001)
        assertEquals((143.1 / 46.0) - 3.0, result.cumulativeGpaDelta, 0.0001)
    }
}
