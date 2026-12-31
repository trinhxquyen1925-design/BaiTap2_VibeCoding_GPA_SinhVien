package com.example.data.model

enum class LetterGrade(
    val label: String,
    val defaultGpa4: Double,
    val isPassed: Boolean,
    val isSpecial: Boolean = false,
    val fullName: String = label,
) {
    A_PLUS("A+", 4.0, true),
    A("A", 3.7, true),
    B_PLUS("B+", 3.5, true),
    B("B", 3.0, true),
    C_PLUS("C+", 2.5, true),
    C("C", 2.0, true),
    D_PLUS("D+", 1.5, true),
    D("D", 1.0, true),
    F("F", 0.0, false),
    CT("CT", 0.0, false, isSpecial = true, fullName = "Cấm thi"),
    DC("DC", 0.0, false, isSpecial = true, fullName = "Đình chỉ thi");

    companion object {
        val regularEntries: List<LetterGrade> = entries.filter { !it.isSpecial }
        val specialEntries: List<LetterGrade> = entries.filter { it.isSpecial }

        fun fromLabel(label: String?): LetterGrade? =
            if (label == null) null else entries.find { it.label == label }

        fun fromSpecialCode(code: String?): LetterGrade? =
            if (code == null) null else specialEntries.find { it.label == code }
    }
}

enum class RetakePolicy(val storageValue: String, val displayName: String, val description: String) {
    HIGHEST(
        storageValue = "HIGHEST",
        displayName = "Điểm cao nhất",
        description = "GPA tích lũy lấy lần học có điểm học phần cao nhất trong các lần đã có điểm."
    ),
    LATEST(
        storageValue = "LATEST",
        displayName = "Lần học gần nhất",
        description = "GPA tích lũy lấy lần học mới nhất đã có điểm (theo thứ tự học kỳ và lần học)."
    );

    companion object {
        fun fromStorage(value: String?): RetakePolicy =
            entries.find { it.storageValue == value } ?: HIGHEST
    }
}

enum class GradeEntryMode(val storageValue: String, val displayName: String) {
    DIRECT("DIRECT", "Nhập trực tiếp"),
    COMPONENT("COMPONENT", "Thành phần"),
    SPECIAL("SPECIAL", "CT / DC");

    companion object {
        fun fromStorage(value: String?): GradeEntryMode =
            entries.find { it.storageValue == value } ?: DIRECT
    }
}

enum class AcademicStanding(val label: String, val shortLabel: String) {
    XUAT_SAC("Xuất sắc", "Xuất sắc"),
    GIOI("Giỏi", "Giỏi"),
    KHA("Khá", "Khá"),
    TRUNG_BINH("Trung bình", "Trung bình"),
    YEU("Yếu", "Yếu"),
    CHUA_CO_DU_LIEU("Chưa có dữ liệu", "Chưa có"),
}

enum class CourseSortOption(val label: String) {
    SEMESTER("Học kỳ"),
    NAME("Tên môn (A–Z)"),
    CREDITS("Số tín chỉ"),
    SCORE_DESC("Điểm cao nhất"),
    SCORE_ASC("Điểm thấp nhất"),
}

enum class PassStatusFilter(val label: String) {
    ALL("Tất cả"),
    PASSED("Đạt"),
    FAILED("Không đạt"),
    NOT_GRADED("Chưa có điểm"),
}
