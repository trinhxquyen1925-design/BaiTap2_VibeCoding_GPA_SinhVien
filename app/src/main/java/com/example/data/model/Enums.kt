package com.example.data.model

enum class LetterGrade(
    val label: String,
    val defaultGpa4: Double,
    val isPassed: Boolean,
) {
    A("A", 4.0, true),
    B("B", 3.0, true),
    C("C", 2.0, true),
    D("D", 1.0, true),
    F("F", 0.0, false);

    companion object {
        fun fromLabel(label: String): LetterGrade? = entries.find { it.label == label }
    }
}

enum class RetakePolicy(val storageValue: String, val displayName: String, val description: String) {
    HIGHEST(
        storageValue = "HIGHEST",
        displayName = "Điểm cao nhất",
        description = "GPA tích lũy lấy lần học có điểm hệ 10 cao nhất trong các lần đã có điểm."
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
    COMPONENT("COMPONENT", "Điểm thành phần");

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
    FAILED("Chưa đạt"),
    NOT_GRADED("Chưa có điểm"),
}
