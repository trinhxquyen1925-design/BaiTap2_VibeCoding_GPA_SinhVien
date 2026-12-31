package com.example.domain

import com.example.data.model.AppSettingsEntity
import com.example.data.model.RetakePolicy

object ReportFormatter {
    fun buildTextReport(
        settings: AppSettingsEntity,
        summary: AcademicSummary,
    ): String {
        val retakePolicy = RetakePolicy.fromStorage(settings.retakePolicy)
        return buildString {
            appendLine("===== BÁO CÁO KẾT QUẢ HỌC TẬP =====")
            appendLine("Ứng dụng: GPA Sinh Viên")
            if (settings.studentName.isNotBlank()) appendLine("Họ và tên: ${settings.studentName}")
            if (settings.studentId.isNotBlank()) appendLine("Mã sinh viên: ${settings.studentId}")
            if (settings.className.isNotBlank()) appendLine("Lớp: ${settings.className}")
            if (settings.university.isNotBlank()) appendLine("Trường: ${settings.university}")
            appendLine()
            appendLine("--- TỔNG HỢP TÍCH LŨY ---")
            if (summary.hasGradedData) {
                appendLine("GPA tích lũy (hệ 4): ${Formatters.formatGpa(summary.cumulativeGpa4)}")
                appendLine("Điểm TB tích lũy (hệ 10): ${Formatters.formatScore10(summary.cumulativeAvg10)}")
                appendLine("Xếp loại học lực: ${summary.standing.label}")
            } else {
                appendLine("GPA tích lũy (hệ 4): 0,00 (Chưa có dữ liệu)")
            }
            appendLine("Tín chỉ đã học (có điểm): ${summary.totalAttemptedCredits}")
            appendLine("Tín chỉ đạt: ${summary.passedCredits} / ${summary.totalProgramCredits}")
            appendLine("Tín chỉ không đạt: ${summary.failedCredits} (${summary.failedCourseCount} môn)")
            appendLine("Quy tắc tính học lại: ${retakePolicy.displayName}")
            appendLine()
            appendLine("--- GPA TỪNG HỌC KỲ ---")
            if (summary.semesterSummaries.isEmpty()) {
                appendLine("Chưa có học kỳ nào.")
            } else {
                summary.semesterSummaries.forEach { sem ->
                    if (sem.hasGradedData) {
                        appendLine(
                            "• ${sem.semester.name}: GPA ${Formatters.formatGpa(sem.gpa4)} | " +
                                "TB10 ${Formatters.formatScore10(sem.avg10)} | " +
                                "Đạt ${sem.passedCredits}/${sem.gradedCredits} TC"
                        )
                    } else {
                        appendLine("• ${sem.semester.name}: Chưa có dữ liệu điểm")
                    }
                }
            }
            appendLine("===================================")
        }.trim()
    }
}
