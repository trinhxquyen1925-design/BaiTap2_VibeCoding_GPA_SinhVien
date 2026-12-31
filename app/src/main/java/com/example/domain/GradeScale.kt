package com.example.domain

import com.example.data.model.AcademicStanding
import com.example.data.model.AppSettingsEntity
import com.example.data.model.LetterGrade
import java.math.BigDecimal
import java.math.RoundingMode

data class GradeScale(
    val aPlusMin: Double = 9.0,
    val aMin: Double = 8.5,
    val bPlusMin: Double = 8.0,
    val bMin: Double = 7.0,
    val cPlusMin: Double = 6.5,
    val cMin: Double = 5.5,
    val dPlusMin: Double = 5.0,
    val dMin: Double = 4.0,
) {
    fun score10ToLetterGrade(rawScore10: Double): LetterGrade {
        val score10 = roundTo1Decimal(rawScore10)
        return when {
            score10 >= aPlusMin -> LetterGrade.A_PLUS
            score10 >= aMin -> LetterGrade.A
            score10 >= bPlusMin -> LetterGrade.B_PLUS
            score10 >= bMin -> LetterGrade.B
            score10 >= cPlusMin -> LetterGrade.C_PLUS
            score10 >= cMin -> LetterGrade.C
            score10 >= dPlusMin -> LetterGrade.D_PLUS
            score10 >= dMin -> LetterGrade.D
            else -> LetterGrade.F
        }
    }

    fun score10ToGpa4(rawScore10: Double): Double = score10ToLetterGrade(rawScore10).defaultGpa4

    fun validate(): String? {
        val thresholds = listOf(aPlusMin, aMin, bPlusMin, bMin, cPlusMin, cMin, dPlusMin, dMin)
        if (thresholds.any { it.isNaN() || it <= 0.0 || it > 10.0 }) {
            return "Các mốc điểm phải lớn hơn 0 và nhỏ hơn hoặc bằng 10."
        }
        for (i in 0 until thresholds.lastIndex) {
            if (thresholds[i] <= thresholds[i + 1]) {
                return "Thứ tự mốc điểm phải giảm dần nghiêm ngặt: A+ > A > B+ > B > C+ > C > D+ > D > 0."
            }
        }
        return null
    }

    companion object {
        val DEFAULT = GradeScale()

        fun roundTo1Decimal(value: Double): Double =
            BigDecimal.valueOf(value).setScale(1, RoundingMode.HALF_UP).toDouble()

        fun fromSettings(settings: AppSettingsEntity): GradeScale = GradeScale(
            aPlusMin = settings.gradeAPlusMin,
            aMin = settings.gradeAMin,
            bPlusMin = settings.gradeBPlusMin,
            bMin = settings.gradeBMin,
            cPlusMin = settings.gradeCPlusMin,
            cMin = settings.gradeCMin,
            dPlusMin = settings.gradeDPlusMin,
            dMin = settings.gradeDMin,
        )

        fun classifyStanding(gpa4: Double, hasGradedCourses: Boolean): AcademicStanding {
            if (!hasGradedCourses) return AcademicStanding.CHUA_CO_DU_LIEU
            return when {
                gpa4 >= 3.6 -> AcademicStanding.XUAT_SAC
                gpa4 >= 3.2 -> AcademicStanding.GIOI
                gpa4 >= 2.5 -> AcademicStanding.KHA
                gpa4 >= 2.0 -> AcademicStanding.TRUNG_BINH
                else -> AcademicStanding.YEU
            }
        }
    }
}
