package com.example.domain

import com.example.data.model.AcademicStanding
import com.example.data.model.AppSettingsEntity
import com.example.data.model.LetterGrade

data class GradeScale(
    val aMin: Double = 8.5,
    val bMin: Double = 7.0,
    val cMin: Double = 5.5,
    val dMin: Double = 4.0,
) {
    fun score10ToLetterGrade(score10: Double): LetterGrade {
        return when {
            score10 >= aMin -> LetterGrade.A
            score10 >= bMin -> LetterGrade.B
            score10 >= cMin -> LetterGrade.C
            score10 >= dMin -> LetterGrade.D
            else -> LetterGrade.F
        }
    }

    fun score10ToGpa4(score10: Double): Double = score10ToLetterGrade(score10).defaultGpa4

    fun validate(): String? {
        if (aMin > 10.0 || dMin <= 0.0) {
            return "Các mốc điểm phải nằm trong khoảng lớn hơn 0 và nhỏ hơn hoặc bằng 10."
        }
        if (!(aMin > bMin && bMin > cMin && cMin > dMin)) {
            return "Thứ tự mốc điểm phải giảm dần nghiêm ngặt: A > B > C > D > 0."
        }
        return null
    }

    companion object {
        val DEFAULT = GradeScale()

        fun fromSettings(settings: AppSettingsEntity): GradeScale = GradeScale(
            aMin = settings.gradeAMin,
            bMin = settings.gradeBMin,
            cMin = settings.gradeCMin,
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
