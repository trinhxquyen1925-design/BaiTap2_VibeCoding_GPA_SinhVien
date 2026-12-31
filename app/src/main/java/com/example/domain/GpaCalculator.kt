package com.example.domain

import com.example.data.model.AcademicStanding
import com.example.data.model.AttemptWithComponents
import com.example.data.model.ComponentInput
import com.example.data.model.CourseEntity
import com.example.data.model.LetterGrade
import com.example.data.model.RetakePolicy
import com.example.data.model.SemesterEntity
import com.example.data.model.SimulatedCourseEntity
import java.math.BigDecimal
import java.math.RoundingMode
import kotlin.math.abs
import kotlin.math.ceil

data class ComponentCalculationResult(
    val isValid: Boolean,
    val totalWeightPercent: Double,
    val weightDifferencePercent: Double, // positive = surplus, negative = deficit
    val finalScore10: Double?,
    val formulaText: String,
    val errorMessage: String? = null,
)

data class ResolvedCourseAttempt(
    val attemptWithComponents: AttemptWithComponents,
    val course: CourseEntity,
    val semester: SemesterEntity,
    val letterGrade: LetterGrade?,
    val gpa4: Double?,
    val effectiveScore10: Double?, // 0.0 for CT/DC, rounded 1 decimal for numeric scores, null if ungraded
    val isCountedInCumulative: Boolean,
    val totalAttemptsForCourse: Int,
)

data class SemesterSummary(
    val semester: SemesterEntity,
    val gpa4: Double,
    val avg10: Double,
    val standing: AcademicStanding,
    val gradedCredits: Int,
    val passedCredits: Int,
    val failedCredits: Int,
    val ungradedCredits: Int,
    val gradedCourseCount: Int,
    val failedCourseCount: Int,
    val hasGradedData: Boolean,
)

data class GradeDistributionItem(
    val grade: LetterGrade,
    val courseCount: Int,
    val credits: Int,
    val sharePercent: Double,
)

data class CourseImpactItem(
    val resolved: ResolvedCourseAttempt,
    val currentGpaDrop: Double,
    val gainIfImprovedToB: Double,
    val gainIfImprovedToA: Double,
    val gainIfImprovedToAPlus: Double,
    val suggestedTargetGrade: LetterGrade,
)

data class AcademicSummary(
    val hasGradedData: Boolean,
    val cumulativeGpa4: Double,
    val cumulativeAvg10: Double,
    val cumulativeQualityPoints: Double,
    val standing: AcademicStanding,
    val totalAttemptedCredits: Int,
    val passedCredits: Int,
    val failedCredits: Int,
    val ungradedCourseCount: Int,
    val failedCourseCount: Int,
    val totalUniqueCourseCount: Int,
    val totalProgramCredits: Int,
    val remainingProgramCredits: Int,
    val graduationProgressPercent: Double,
    val latestSemester: SemesterSummary?,
    val previousSemester: SemesterSummary?,
    val gpaDeltaVsPrevious: Double?,
    val semesterSummaries: List<SemesterSummary>,
    val gradeDistribution: List<GradeDistributionItem>,
    val resolvedAttempts: List<ResolvedCourseAttempt>,
    val countedCumulativeAttempts: List<ResolvedCourseAttempt>,
    val topDragCourses: List<CourseImpactItem>,
    val retakeRecommendations: List<CourseImpactItem>,
    val warnings: List<String>,
)

enum class TargetForecastStatus {
    INVALID_INPUT,
    NO_GRADED_DATA_YET,
    ACHIEVABLE,
    IMPOSSIBLE_IN_ONE_SEMESTER,
    ALREADY_ACHIEVED,
}

data class TargetForecastResult(
    val status: TargetForecastStatus,
    val requiredGpa4: Double?,
    val minimumMaintainGpa4: Double?,
    val suggestedMinCreditsFor4: Int?,
    val headline: String,
    val explanation: String,
    val formulaBreakdown: String,
)

data class SimulationResult(
    val totalSimulatedCredits: Int,
    val simulatedQualityPoints: Double,
    val simulatedSemesterGpa4: Double,
    val simulatedSemesterAvg10: Double,
    val simulatedSemesterStanding: AcademicStanding,
    val projectedCumulativeGpa4: Double,
    val projectedCumulativeStanding: AcademicStanding,
    val cumulativeGpaDelta: Double,
    val hasSimulatedCourses: Boolean,
)

object GpaCalculator {

    private const val WEIGHT_EPSILON = 0.001

    fun roundTo1Decimal(value: Double): Double = GradeScale.roundTo1Decimal(value)

    /**
     * Each component score is rounded to 1 decimal place (HALF_UP) before multiplying by weight%/100.
     * The resulting weighted sum is then rounded to 1 decimal place (HALF_UP) using BigDecimal.
     */
    fun calculateWeightedScore10Rounded(weightAndScorePairs: List<Pair<Double, Double>>): Double {
        var total = BigDecimal.ZERO
        val hundred = BigDecimal.valueOf(100)
        weightAndScorePairs.forEach { (weightPercent, rawScore) ->
            val roundedScore = BigDecimal.valueOf(rawScore).setScale(1, RoundingMode.HALF_UP)
            val weight = BigDecimal.valueOf(weightPercent).divide(hundred, 10, RoundingMode.HALF_UP)
            total = total.add(roundedScore.multiply(weight))
        }
        return total.setScale(1, RoundingMode.HALF_UP).toDouble()
    }

    fun calculateComponentFinalScore(components: List<ComponentInput>): ComponentCalculationResult {
        if (components.isEmpty()) {
            return ComponentCalculationResult(
                isValid = false,
                totalWeightPercent = 0.0,
                weightDifferencePercent = -100.0,
                finalScore10 = null,
                formulaText = "",
                errorMessage = "Vui lòng thêm ít nhất một đầu điểm thành phần.",
            )
        }

        val totalWeight = components.sumOf { it.weightPercent }
        val diff = totalWeight - 100.0

        components.forEach { comp ->
            if (comp.name.isBlank()) {
                return ComponentCalculationResult(
                    isValid = false,
                    totalWeightPercent = totalWeight,
                    weightDifferencePercent = diff,
                    finalScore10 = null,
                    formulaText = "",
                    errorMessage = "Tên đầu điểm thành phần không được để trống.",
                )
            }
            if (comp.weightPercent < 0.0 || comp.weightPercent > 100.0) {
                return ComponentCalculationResult(
                    isValid = false,
                    totalWeightPercent = totalWeight,
                    weightDifferencePercent = diff,
                    finalScore10 = null,
                    formulaText = "",
                    errorMessage = "Trọng số của \"${comp.name}\" phải từ 0% đến 100%.",
                )
            }
            if (comp.score10 < 0.0 || comp.score10 > 10.0) {
                return ComponentCalculationResult(
                    isValid = false,
                    totalWeightPercent = totalWeight,
                    weightDifferencePercent = diff,
                    finalScore10 = null,
                    formulaText = "",
                    errorMessage = "Điểm \"${comp.name}\" phải nằm trong khoảng từ 0 đến 10.",
                )
            }
        }

        val roundedInputs = components.map { it.copy(score10 = roundTo1Decimal(it.score10)) }
        val formulaParts = roundedInputs.joinToString(" + ") { comp ->
            "${Formatters.formatScore10(comp.score10)} × ${Formatters.formatWeightPercent(comp.weightPercent)}%"
        }

        if (abs(diff) > WEIGHT_EPSILON) {
            val detail = if (diff > 0) {
                "Tổng trọng số đang là ${Formatters.formatWeightPercent(totalWeight)}% (thừa ${Formatters.formatWeightPercent(diff)}%)."
            } else {
                "Tổng trọng số đang là ${Formatters.formatWeightPercent(totalWeight)}% (thiếu ${Formatters.formatWeightPercent(abs(diff))}%)."
            }
            return ComponentCalculationResult(
                isValid = false,
                totalWeightPercent = totalWeight,
                weightDifferencePercent = diff,
                finalScore10 = null,
                formulaText = formulaParts,
                errorMessage = "$detail Tổng phải bằng đúng 100%.",
            )
        }

        val finalScore = calculateWeightedScore10Rounded(
            roundedInputs.map { it.weightPercent to it.score10 }
        )
        return ComponentCalculationResult(
            isValid = true,
            totalWeightPercent = totalWeight,
            weightDifferencePercent = 0.0,
            finalScore10 = finalScore,
            formulaText = "$formulaParts = ${Formatters.formatScore10(finalScore)}",
            errorMessage = null,
        )
    }

    private fun resolveAttemptScoreAndGrade(
        awc: AttemptWithComponents,
        gradeScale: GradeScale,
    ): Pair<Double?, LetterGrade?> {
        val attempt = awc.attempt
        if (!attempt.isGraded) return null to null

        val special = LetterGrade.fromSpecialCode(attempt.specialGrade)
        if (special != null) {
            return 0.0 to special
        }

        val rawScore = attempt.finalScore10 ?: return null to null
        val roundedScore = roundTo1Decimal(rawScore)
        val letter = gradeScale.score10ToLetterGrade(roundedScore)
        return roundedScore to letter
    }

    fun calculateAcademicSummary(
        semesters: List<SemesterEntity>,
        courses: List<CourseEntity>,
        attempts: List<AttemptWithComponents>,
        gradeScale: GradeScale,
        retakePolicy: RetakePolicy,
        totalProgramCredits: Int,
    ): AcademicSummary {
        val courseMap = courses.associateBy { it.id }
        val sortedSemesters = semesters.sortedWith(compareBy({ it.displayOrder }, { it.id }))
        val semesterOrderMap = sortedSemesters.mapIndexed { index, sem -> sem.id to index }.toMap()
        val semesterMap = sortedSemesters.associateBy { it.id }

        val validAttempts = attempts.filter {
            courseMap.containsKey(it.attempt.courseId) && semesterMap.containsKey(it.attempt.semesterId)
        }
        val attemptsByCourse = validAttempts.groupBy { it.attempt.courseId }

        val countedAttemptIds = mutableSetOf<Long>()
        attemptsByCourse.values.forEach { courseAttempts ->
            val graded = courseAttempts.mapNotNull { awc ->
                val (score, letter) = resolveAttemptScoreAndGrade(awc, gradeScale)
                if (score != null && letter != null) Triple(awc, score, letter) else null
            }
            if (graded.isNotEmpty()) {
                val chosen = when (retakePolicy) {
                    RetakePolicy.HIGHEST -> graded.maxWith(
                        compareBy<Triple<AttemptWithComponents, Double, LetterGrade>> { it.third.defaultGpa4 }
                            .thenBy { it.second }
                            .thenBy { !it.third.isSpecial }
                            .thenBy { semesterOrderMap[it.first.attempt.semesterId] ?: -1 }
                            .thenBy { it.first.attempt.attemptNumber }
                            .thenBy { it.first.attempt.id }
                    )
                    RetakePolicy.LATEST -> graded.maxWith(
                        compareBy<Triple<AttemptWithComponents, Double, LetterGrade>> { semesterOrderMap[it.first.attempt.semesterId] ?: -1 }
                            .thenBy { it.first.attempt.attemptNumber }
                            .thenBy { it.first.attempt.createdAt }
                            .thenBy { it.first.attempt.id }
                    )
                }
                countedAttemptIds.add(chosen.first.attempt.id)
            }
        }

        val resolvedAttempts = validAttempts.mapNotNull { awc ->
            val course = courseMap[awc.attempt.courseId] ?: return@mapNotNull null
            val semester = semesterMap[awc.attempt.semesterId] ?: return@mapNotNull null
            val (effectiveScore, letter) = resolveAttemptScoreAndGrade(awc, gradeScale)
            val gpa4 = letter?.defaultGpa4
            ResolvedCourseAttempt(
                attemptWithComponents = awc,
                course = course,
                semester = semester,
                letterGrade = letter,
                gpa4 = gpa4,
                effectiveScore10 = effectiveScore,
                isCountedInCumulative = countedAttemptIds.contains(awc.attempt.id),
                totalAttemptsForCourse = attemptsByCourse[course.id]?.size ?: 1,
            )
        }

        // Semester summaries (each semester counts all graded attempts including CT/DC = 0.0)
        val semesterSummaries = sortedSemesters.map { semester ->
            val semItems = resolvedAttempts.filter { it.semester.id == semester.id }
            val graded = semItems.filter { it.letterGrade != null && it.gpa4 != null && it.effectiveScore10 != null }
            val ungradedCredits = semItems.filter { it.letterGrade == null }.sumOf { it.course.credits }
            val gradedCredits = graded.sumOf { it.course.credits }
            val passedCredits = graded.filter { it.letterGrade!!.isPassed }.sumOf { it.course.credits }
            val failed = graded.filter { !it.letterGrade!!.isPassed }
            val failedCredits = failed.sumOf { it.course.credits }
            val qualityPoints4 = graded.sumOf { it.gpa4!! * it.course.credits }
            val weightedScore10 = graded.sumOf { it.effectiveScore10!! * it.course.credits }

            val hasData = gradedCredits > 0
            val gpa4 = if (hasData) qualityPoints4 / gradedCredits else 0.0
            val avg10 = if (hasData) weightedScore10 / gradedCredits else 0.0
            SemesterSummary(
                semester = semester,
                gpa4 = gpa4,
                avg10 = avg10,
                standing = GradeScale.classifyStanding(gpa4, hasData),
                gradedCredits = gradedCredits,
                passedCredits = passedCredits,
                failedCredits = failedCredits,
                ungradedCredits = ungradedCredits,
                gradedCourseCount = graded.size,
                failedCourseCount = failed.size,
                hasGradedData = hasData,
            )
        }

        val gradedSemesters = semesterSummaries.filter { it.hasGradedData }
        val latestSemester = gradedSemesters.lastOrNull()
        val previousSemester = if (gradedSemesters.size >= 2) gradedSemesters[gradedSemesters.size - 2] else null
        val gpaDeltaVsPrevious = if (latestSemester != null && previousSemester != null) {
            latestSemester.gpa4 - previousSemester.gpa4
        } else null

        // Cumulative metrics (each course counted ONCE, credits counted ONCE)
        val countedCumulative = resolvedAttempts.filter {
            it.isCountedInCumulative && it.letterGrade != null && it.gpa4 != null && it.effectiveScore10 != null
        }
        val totalAttemptedCredits = countedCumulative.sumOf { it.course.credits }
        val hasGradedData = totalAttemptedCredits > 0
        val cumulativeQualityPoints = countedCumulative.sumOf { it.gpa4!! * it.course.credits }
        val cumulativeWeightedScore10 = countedCumulative.sumOf { it.effectiveScore10!! * it.course.credits }
        val cumulativeGpa4 = if (hasGradedData) cumulativeQualityPoints / totalAttemptedCredits else 0.0
        val cumulativeAvg10 = if (hasGradedData) cumulativeWeightedScore10 / totalAttemptedCredits else 0.0
        val passedCredits = countedCumulative.filter { it.letterGrade!!.isPassed }.sumOf { it.course.credits }
        val failedCourses = countedCumulative.filter { !it.letterGrade!!.isPassed }
        val failedCredits = failedCourses.sumOf { it.course.credits }
        val ungradedCourseCount = attemptsByCourse.values.count { list ->
            list.none { resolveAttemptScoreAndGrade(it, gradeScale).second != null }
        }

        val safeProgramCredits = totalProgramCredits.coerceAtLeast(1)
        val remainingCredits = (totalProgramCredits - passedCredits).coerceAtLeast(0)
        val graduationPercent = if (totalProgramCredits > 0) {
            ((passedCredits.toDouble() / safeProgramCredits) * 100.0).coerceIn(0.0, 100.0)
        } else 0.0

        // Grade distribution (A+ .. F, plus CT, DC)
        val gradeDistribution = LetterGrade.entries.map { grade ->
            val matched = countedCumulative.filter { it.letterGrade == grade }
            val count = matched.size
            val credits = matched.sumOf { it.course.credits }
            val share = if (totalAttemptedCredits > 0) (credits.toDouble() / totalAttemptedCredits) * 100.0 else 0.0
            GradeDistributionItem(grade, count, credits, share)
        }

        val impactItems = if (hasGradedData) {
            countedCumulative.map { item ->
                val itemGpa = item.gpa4!!
                val credits = item.course.credits
                val otherCredits = totalAttemptedCredits - credits
                val otherPoints = cumulativeQualityPoints - (itemGpa * credits)
                val gpaWithoutCourse = if (otherCredits > 0) otherPoints / otherCredits else cumulativeGpa4
                val drop = (gpaWithoutCourse - cumulativeGpa4).coerceAtLeast(0.0)

                val gainToB = if (itemGpa < 3.0) {
                    ((otherPoints + 3.0 * credits) / totalAttemptedCredits) - cumulativeGpa4
                } else 0.0
                val gainToA = if (itemGpa < 3.7) {
                    ((otherPoints + 3.7 * credits) / totalAttemptedCredits) - cumulativeGpa4
                } else 0.0
                val gainToAPlus = if (itemGpa < 4.0) {
                    ((otherPoints + 4.0 * credits) / totalAttemptedCredits) - cumulativeGpa4
                } else 0.0
                val target = if (itemGpa <= 1.5) LetterGrade.B else LetterGrade.A_PLUS
                CourseImpactItem(
                    resolved = item,
                    currentGpaDrop = drop,
                    gainIfImprovedToB = gainToB,
                    gainIfImprovedToA = gainToA,
                    gainIfImprovedToAPlus = gainToAPlus,
                    suggestedTargetGrade = target,
                )
            }
        } else emptyList()

        val topDragCourses = impactItems
            .filter { it.currentGpaDrop > 0.001 }
            .sortedByDescending { it.currentGpaDrop }
            .take(8)

        val retakeRecommendations = impactItems
            .filter { item ->
                val g = item.resolved.letterGrade
                g == LetterGrade.F || g == LetterGrade.CT || g == LetterGrade.DC ||
                    g == LetterGrade.D || g == LetterGrade.D_PLUS || g == LetterGrade.C
            }
            .sortedWith(
                compareByDescending<CourseImpactItem> { it.resolved.letterGrade?.isPassed == false }
                    .thenByDescending { it.gainIfImprovedToAPlus }
            )

        val warnings = mutableListOf<String>()
        if (failedCourses.isNotEmpty()) {
            val specialCount = failedCourses.count { it.letterGrade?.isSpecial == true }
            val extra = if (specialCount > 0) " (trong đó có $specialCount môn CT/DC)" else ""
            warnings.add("Bạn đang có ${failedCourses.size} môn không đạt$extra ($failedCredits tín chỉ không đạt) cần ưu tiên học lại.")
        }
        if (hasGradedData && cumulativeGpa4 < 2.0) {
            warnings.add("Cảnh báo học vụ: GPA tích lũy đang dưới 2,00 (${Formatters.formatGpa(cumulativeGpa4)}). Hãy lập kế hoạch cải thiện sớm.")
        } else if (hasGradedData && cumulativeGpa4 < 2.5) {
            warnings.add("GPA tích lũy đang ở mức Trung bình (${Formatters.formatGpa(cumulativeGpa4)}). Nên tập trung cải thiện các môn điểm C/D+/D.")
        }
        if (failedCredits >= 6) {
            warnings.add("Tổng số tín chỉ không đạt đang cao ($failedCredits tín chỉ), có thể ảnh hưởng tiến độ tốt nghiệp.")
        }

        return AcademicSummary(
            hasGradedData = hasGradedData,
            cumulativeGpa4 = cumulativeGpa4,
            cumulativeAvg10 = cumulativeAvg10,
            cumulativeQualityPoints = cumulativeQualityPoints,
            standing = GradeScale.classifyStanding(cumulativeGpa4, hasGradedData),
            totalAttemptedCredits = totalAttemptedCredits,
            passedCredits = passedCredits,
            failedCredits = failedCredits,
            ungradedCourseCount = ungradedCourseCount,
            failedCourseCount = failedCourses.size,
            totalUniqueCourseCount = attemptsByCourse.size,
            totalProgramCredits = totalProgramCredits,
            remainingProgramCredits = remainingCredits,
            graduationProgressPercent = graduationPercent,
            latestSemester = latestSemester,
            previousSemester = previousSemester,
            gpaDeltaVsPrevious = gpaDeltaVsPrevious,
            semesterSummaries = semesterSummaries,
            gradeDistribution = gradeDistribution,
            resolvedAttempts = resolvedAttempts,
            countedCumulativeAttempts = countedCumulative,
            topDragCourses = topDragCourses,
            retakeRecommendations = retakeRecommendations,
            warnings = warnings,
        )
    }

    fun forecastTargetGpa(
        currentQualityPoints: Double,
        currentCredits: Int,
        targetGpa: Double,
        plannedCredits: Int,
    ): TargetForecastResult {
        if (targetGpa < 0.0 || targetGpa > 4.0) {
            return TargetForecastResult(
                status = TargetForecastStatus.INVALID_INPUT,
                requiredGpa4 = null,
                minimumMaintainGpa4 = null,
                suggestedMinCreditsFor4 = null,
                headline = "GPA mục tiêu không hợp lệ",
                explanation = "Vui lòng nhập GPA mục tiêu trong khoảng từ 0,00 đến 4,00.",
                formulaBreakdown = "",
            )
        }
        if (plannedCredits <= 0) {
            return TargetForecastResult(
                status = TargetForecastStatus.INVALID_INPUT,
                requiredGpa4 = null,
                minimumMaintainGpa4 = null,
                suggestedMinCreditsFor4 = null,
                headline = "Số tín chỉ dự kiến chưa hợp lệ",
                explanation = "Vui lòng nhập số tín chỉ dự kiến học kỳ tới lớn hơn 0.",
                formulaBreakdown = "",
            )
        }

        val totalFutureCredits = currentCredits + plannedCredits
        val neededTotalPoints = targetGpa * totalFutureCredits
        val neededNextPoints = neededTotalPoints - currentQualityPoints
        val requiredGpa = neededNextPoints / plannedCredits

        val formula = buildString {
            append("GPA cần đạt = [Mục tiêu × (TC hiện tại + TC kỳ tới) − Tổng điểm quy đổi hiện tại] / TC kỳ tới\n")
            append("= [${Formatters.formatGpa(targetGpa)} × ($currentCredits + $plannedCredits) − ${Formatters.formatGpa(currentQualityPoints)}] / $plannedCredits\n")
            append("= (${Formatters.formatGpa(neededTotalPoints)} − ${Formatters.formatGpa(currentQualityPoints)}) / $plannedCredits\n")
            append("= ${Formatters.formatGpa(neededNextPoints)} / $plannedCredits = ${Formatters.formatGpa(requiredGpa)}")
        }

        if (currentCredits == 0) {
            return TargetForecastResult(
                status = TargetForecastStatus.NO_GRADED_DATA_YET,
                requiredGpa4 = targetGpa,
                minimumMaintainGpa4 = targetGpa,
                suggestedMinCreditsFor4 = null,
                headline = "Cần đạt trung bình ${Formatters.formatGpa(targetGpa)} / 4,00",
                explanation = "Chưa có dữ liệu điểm tích lũy nên GPA học kỳ tới chính là GPA tích lũy đầu tiên.",
                formulaBreakdown = formula,
            )
        }

        val currentGpa = currentQualityPoints / currentCredits

        if (requiredGpa > 4.0 + 0.0001) {
            val suggestedCredits = if (targetGpa < 4.0) {
                ceil((targetGpa * currentCredits - currentQualityPoints) / (4.0 - targetGpa)).toInt()
                    .coerceAtLeast(plannedCredits + 1)
            } else null

            val suggestionText = when {
                suggestedCredits != null ->
                    "Ngay cả khi đạt tối đa 4,00 (A+) trong $plannedCredits TC kỳ tới, GPA tích lũy vẫn chưa đủ. " +
                        "Cần tối thiểu khoảng $suggestedCredits TC đạt toàn điểm A+ (4,0) hoặc chia mục tiêu qua nhiều học kỳ."
                else -> "Không thể đạt tuyệt đối 4,00 nếu đã có môn dưới A+."
            }

            return TargetForecastResult(
                status = TargetForecastStatus.IMPOSSIBLE_IN_ONE_SEMESTER,
                requiredGpa4 = requiredGpa,
                minimumMaintainGpa4 = null,
                suggestedMinCreditsFor4 = suggestedCredits,
                headline = "Không thể đạt trong 1 học kỳ",
                explanation = "Với $plannedCredits TC dự kiến, bạn cần GPA học kỳ ${Formatters.formatGpa(requiredGpa)} (vượt tối đa 4,00). $suggestionText",
                formulaBreakdown = formula,
            )
        }

        if (currentGpa >= targetGpa) {
            val minMaintain = requiredGpa.coerceAtLeast(0.0)
            val explanation = if (requiredGpa <= 0.0) {
                "Đã đạt mục tiêu (${Formatters.formatGpa(currentGpa)} ≥ ${Formatters.formatGpa(targetGpa)}). " +
                    "Ngay cả khi điểm kỳ tới rất thấp, GPA tích lũy vẫn trên mục tiêu."
            } else {
                "Đã đạt mục tiêu (${Formatters.formatGpa(currentGpa)} ≥ ${Formatters.formatGpa(targetGpa)}). " +
                    "Cần đạt tối thiểu ${Formatters.formatGpa(minMaintain)} / 4,00 trong $plannedCredits TC tới để không tụt xuống dưới mục tiêu."
            }
            return TargetForecastResult(
                status = TargetForecastStatus.ALREADY_ACHIEVED,
                requiredGpa4 = requiredGpa,
                minimumMaintainGpa4 = minMaintain,
                suggestedMinCreditsFor4 = null,
                headline = "Đã đạt mục tiêu GPA",
                explanation = explanation,
                formulaBreakdown = formula,
            )
        }

        val safeRequired = requiredGpa.coerceIn(0.0, 4.0)
        val levelHint = when {
            safeRequired >= 3.7 -> "Cần hầu hết các môn đạt A hoặc A+."
            safeRequired >= 3.2 -> "Cần kết hợp tốt các môn B+ đến A+."
            safeRequired >= 2.5 -> "Khả thi với kết quả C+ đến B+."
            else -> "Mức dễ đạt."
        }
        return TargetForecastResult(
            status = TargetForecastStatus.ACHIEVABLE,
            requiredGpa4 = safeRequired,
            minimumMaintainGpa4 = null,
            suggestedMinCreditsFor4 = null,
            headline = "Cần tối thiểu ${Formatters.formatGpa(safeRequired)} / 4,00",
            explanation = "Để nâng GPA tích lũy từ ${Formatters.formatGpa(currentGpa)} lên ${Formatters.formatGpa(targetGpa)} với $plannedCredits TC tới. $levelHint",
            formulaBreakdown = formula,
        )
    }

    fun simulateNextSemester(
        currentQualityPoints: Double,
        currentCredits: Int,
        simulatedCourses: List<SimulatedCourseEntity>,
        gradeScale: GradeScale,
    ): SimulationResult {
        val currentGpa = if (currentCredits > 0) currentQualityPoints / currentCredits else 0.0
        val validCourses = simulatedCourses.filter { it.credits > 0 }
        if (validCourses.isEmpty()) {
            return SimulationResult(
                totalSimulatedCredits = 0,
                simulatedQualityPoints = 0.0,
                simulatedSemesterGpa4 = 0.0,
                simulatedSemesterAvg10 = 0.0,
                simulatedSemesterStanding = AcademicStanding.CHUA_CO_DU_LIEU,
                projectedCumulativeGpa4 = currentGpa,
                projectedCumulativeStanding = GradeScale.classifyStanding(currentGpa, currentCredits > 0),
                cumulativeGpaDelta = 0.0,
                hasSimulatedCourses = false,
            )
        }

        val simCredits = validCourses.sumOf { it.credits }
        val simQualityPoints = validCourses.sumOf {
            gradeScale.score10ToGpa4(roundTo1Decimal(it.expectedScore10)) * it.credits
        }
        val simWeighted10 = validCourses.sumOf { roundTo1Decimal(it.expectedScore10) * it.credits }

        val simGpa4 = simQualityPoints / simCredits
        val simAvg10 = simWeighted10 / simCredits

        val totalCredits = currentCredits + simCredits
        val projectedGpa = if (totalCredits > 0) (currentQualityPoints + simQualityPoints) / totalCredits else 0.0
        val delta = projectedGpa - currentGpa

        return SimulationResult(
            totalSimulatedCredits = simCredits,
            simulatedQualityPoints = simQualityPoints,
            simulatedSemesterGpa4 = simGpa4,
            simulatedSemesterAvg10 = simAvg10,
            simulatedSemesterStanding = GradeScale.classifyStanding(simGpa4, true),
            projectedCumulativeGpa4 = projectedGpa,
            projectedCumulativeStanding = GradeScale.classifyStanding(projectedGpa, totalCredits > 0),
            cumulativeGpaDelta = delta,
            hasSimulatedCourses = true,
        )
    }
}
