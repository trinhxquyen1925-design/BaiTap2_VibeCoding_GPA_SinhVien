package com.example.data.local

import com.example.data.model.ComponentScoreEntity
import com.example.data.model.CourseAttemptEntity
import com.example.data.model.CourseEntity
import com.example.data.model.GradeEntryMode
import com.example.data.model.SemesterEntity
import com.example.data.model.SimulatedCourseEntity
import com.example.domain.GpaCalculator

object SampleDataProvider {

    private data class SampleCourseSeed(
        val code: String,
        val name: String,
        val credits: Int,
        val attempts: List<SampleAttemptSeed>,
    )

    private data class SampleAttemptSeed(
        val semesterIndex: Int, // 0..3
        val isGraded: Boolean = true,
        val directScore10: Double? = null,
        val specialGrade: String? = null,
        val components: List<Triple<String, Double, Double>>? = null, // name, weight%, score10
        val note: String = "",
    )

    private val sampleSemesters = listOf(
        SemesterEntity(name = "HK1 2023–2024", academicYear = "2023–2024", displayOrder = 1, isSample = true),
        SemesterEntity(name = "HK2 2023–2024", academicYear = "2023–2024", displayOrder = 2, isSample = true),
        SemesterEntity(name = "HK1 2024–2025", academicYear = "2024–2025", displayOrder = 3, isSample = true),
        SemesterEntity(name = "HK2 2024–2025", academicYear = "2024–2025", displayOrder = 4, isSample = true),
    )

    // 26 distinct courses across 4 semesters (29 attempts total):
    // Includes ALL 9 TNUT levels: A+, A, B+, B, C+, C, D+, D, F
    // Plus 1 CT (cấm thi) course to demonstrate special grade handling
    // - Failed & retaken & passed: Giải tích 2 (F -> B+)
    // - Improved retake: Lập trình hướng đối tượng (D -> A)
    // - Retake where latest < highest: Toán rời rạc (C -> D+) to demonstrate retake policy switching
    // - Active unretaken F: Vật lý đại cương 2 (F)
    // - Ungraded course: Lập trình thiết bị di động (isGraded = false)
    private val sampleCourses = listOf(
        // Semester 1 (HK1 2023–2024) — 6 courses
        SampleCourseSeed(
            code = "MAT101", name = "Giải tích 1", credits = 3,
            attempts = listOf(
                SampleAttemptSeed(
                    semesterIndex = 0,
                    components = listOf(Triple("Chuyên cần", 10.0, 9.0), Triple("Giữa kỳ", 30.0, 8.0), Triple("Cuối kỳ", 60.0, 8.5))
                    // 0.9 + 2.4 + 5.1 = 8.4 -> B+ (3.5)
                )
            )
        ),
        SampleCourseSeed(
            code = "IT101", name = "Nhập môn lập trình C", credits = 3,
            attempts = listOf(
                SampleAttemptSeed(
                    semesterIndex = 0,
                    components = listOf(Triple("Chuyên cần", 10.0, 10.0), Triple("Giữa kỳ", 30.0, 9.0), Triple("Cuối kỳ", 60.0, 9.0))
                    // 1.0 + 2.7 + 5.4 = 9.1 -> A+ (4.0)
                )
            )
        ),
        SampleCourseSeed(
            code = "PHY101", name = "Vật lý đại cương 1", credits = 3,
            attempts = listOf(SampleAttemptSeed(semesterIndex = 0, directScore10 = 7.4)) // B (3.0)
        ),
        SampleCourseSeed(
            code = "POL101", name = "Triết học Mác – Lênin", credits = 3,
            attempts = listOf(SampleAttemptSeed(semesterIndex = 0, directScore10 = 6.6)) // C+ (2.5)
        ),
        SampleCourseSeed(
            code = "ENG101", name = "Tiếng Anh 1", credits = 3,
            attempts = listOf(SampleAttemptSeed(semesterIndex = 0, directScore10 = 8.0)) // B+ (3.5)
        ),
        SampleCourseSeed(
            code = "MAT102", name = "Đại số tuyến tính", credits = 3,
            attempts = listOf(SampleAttemptSeed(semesterIndex = 0, directScore10 = 8.6)) // A (3.7)
        ),

        // Semester 2 (HK2 2023–2024) — 7 courses
        SampleCourseSeed(
            code = "MAT103", name = "Giải tích 2", credits = 3,
            attempts = listOf(
                SampleAttemptSeed(semesterIndex = 1, directScore10 = 3.2, note = "Lần 1 không đạt do thiếu điểm cuối kỳ"), // F
                SampleAttemptSeed(
                    semesterIndex = 2,
                    components = listOf(Triple("Chuyên cần", 10.0, 9.0), Triple("Giữa kỳ", 30.0, 8.0), Triple("Cuối kỳ", 60.0, 8.0)),
                    // 0.9 + 2.4 + 4.8 = 8.1 -> B+ (3.5)
                    note = "Học lại đạt B+"
                ),
            )
        ),
        SampleCourseSeed(
            code = "IT102", name = "Lập trình hướng đối tượng", credits = 3,
            attempts = listOf(
                SampleAttemptSeed(semesterIndex = 1, directScore10 = 4.6, note = "Điểm D, đăng ký học cải thiện"), // D
                SampleAttemptSeed(
                    semesterIndex = 3,
                    components = listOf(Triple("Chuyên cần", 10.0, 10.0), Triple("Giữa kỳ", 30.0, 8.5), Triple("Cuối kỳ", 60.0, 8.8)),
                    // 1.0 + 2.55 + 5.28 = 8.83 -> 8.8 -> A (3.7)
                    note = "Học cải thiện lên A"
                ),
            )
        ),
        SampleCourseSeed(
            code = "IT103", name = "Toán rời rạc", credits = 3,
            attempts = listOf(
                SampleAttemptSeed(semesterIndex = 1, directScore10 = 6.2, note = "Lần 1 đạt C"), // C (2.0)
                SampleAttemptSeed(semesterIndex = 2, directScore10 = 5.3, note = "Lần 2 đạt D+ (thấp hơn lần 1)"), // D+ (1.5)
            )
        ),
        SampleCourseSeed(
            code = "PHY102", name = "Vật lý đại cương 2", credits = 3,
            attempts = listOf(SampleAttemptSeed(semesterIndex = 1, directScore10 = 3.5, note = "Cần đăng ký học lại")) // F
        ),
        SampleCourseSeed(
            code = "IT104", name = "Kiến trúc máy tính", credits = 2,
            attempts = listOf(SampleAttemptSeed(semesterIndex = 1, directScore10 = 7.2)) // B (3.0)
        ),
        SampleCourseSeed(
            code = "POL102", name = "Kinh tế chính trị Mác – Lênin", credits = 2,
            attempts = listOf(SampleAttemptSeed(semesterIndex = 1, directScore10 = 6.8)) // C+ (2.5)
        ),
        SampleCourseSeed(
            code = "ENG102", name = "Tiếng Anh 2", credits = 3,
            attempts = listOf(SampleAttemptSeed(semesterIndex = 1, directScore10 = 9.0)) // A+ (4.0)
        ),

        // Semester 3 (HK1 2024–2025) — 7 courses (+ Giải tích 2 & Toán rời rạc retakes)
        SampleCourseSeed(
            code = "IT201", name = "Cấu trúc dữ liệu & Giải thuật", credits = 3,
            attempts = listOf(
                SampleAttemptSeed(
                    semesterIndex = 2,
                    components = listOf(Triple("Chuyên cần", 10.0, 9.5), Triple("Giữa kỳ", 30.0, 9.0), Triple("Cuối kỳ", 60.0, 9.0))
                    // 0.95 + 2.7 + 5.4 = 9.05 -> 9.1 -> A+ (4.0)
                )
            )
        ),
        SampleCourseSeed(
            code = "IT202", name = "Cơ sở dữ liệu", credits = 3,
            attempts = listOf(
                SampleAttemptSeed(
                    semesterIndex = 2,
                    components = listOf(Triple("Chuyên cần", 15.0, 9.0), Triple("Giữa kỳ", 25.0, 8.0), Triple("Cuối kỳ", 60.0, 8.5))
                    // 1.35 + 2.0 + 5.1 = 8.45 -> 8.5 -> A (3.7)
                )
            )
        ),
        SampleCourseSeed(
            code = "IT203", name = "Hệ điều hành", credits = 3,
            attempts = listOf(SampleAttemptSeed(semesterIndex = 2, directScore10 = 7.6)) // B (3.0)
        ),
        SampleCourseSeed(
            code = "MAT201", name = "Xác suất thống kê", credits = 3,
            attempts = listOf(SampleAttemptSeed(semesterIndex = 2, directScore10 = 4.8, note = "Điểm D, cân nhắc học cải thiện")) // D (1.0)
        ),
        SampleCourseSeed(
            code = "POL201", name = "Chủ nghĩa xã hội khoa học", credits = 2,
            attempts = listOf(SampleAttemptSeed(semesterIndex = 2, directScore10 = 6.4)) // C (2.0)
        ),
        SampleCourseSeed(
            code = "ENG201", name = "Tiếng Anh chuyên ngành CNTT", credits = 2,
            attempts = listOf(SampleAttemptSeed(semesterIndex = 2, directScore10 = 8.9)) // A (3.7)
        ),
        SampleCourseSeed(
            code = "IT204", name = "Kỹ thuật số", credits = 2,
            attempts = listOf(SampleAttemptSeed(semesterIndex = 2, directScore10 = 5.1)) // D+ (1.5)
        ),

        // Semester 4 (HK2 2024–2025) — 6 courses (+ LTHĐT retake)
        SampleCourseSeed(
            code = "IT205", name = "Mạng máy tính", credits = 3,
            attempts = listOf(SampleAttemptSeed(semesterIndex = 3, directScore10 = 7.9)) // B (3.0)
        ),
        SampleCourseSeed(
            code = "IT206", name = "Công nghệ phần mềm", credits = 3,
            attempts = listOf(
                SampleAttemptSeed(
                    semesterIndex = 3,
                    components = listOf(Triple("Chuyên cần", 10.0, 10.0), Triple("Giữa kỳ", 30.0, 8.5), Triple("Cuối kỳ", 60.0, 9.0))
                    // 1.0 + 2.55 + 5.4 = 8.95 -> 9.0 -> A+ (4.0)
                )
            )
        ),
        SampleCourseSeed(
            code = "IT207", name = "Lập trình Web", credits = 3,
            attempts = listOf(SampleAttemptSeed(semesterIndex = 3, directScore10 = 8.4)) // B+ (3.5)
        ),
        SampleCourseSeed(
            code = "IT208", name = "Phân tích thiết kế hệ thống", credits = 3,
            attempts = listOf(SampleAttemptSeed(semesterIndex = 3, directScore10 = 6.7)) // C+ (2.5)
        ),
        SampleCourseSeed(
            code = "LAW101", name = "Pháp luật đại cương", credits = 2,
            attempts = listOf(SampleAttemptSeed(semesterIndex = 3, specialGrade = "CT", note = "Mẫu điểm cấm thi (tính như 0)")) // CT (0.0)
        ),
        SampleCourseSeed(
            code = "IT301", name = "Lập trình thiết bị di động", credits = 3,
            attempts = listOf(
                SampleAttemptSeed(
                    semesterIndex = 3,
                    isGraded = false,
                    note = "Đang học, chưa có điểm tổng kết"
                )
            )
        ),
    )

    private val sampleSimulatedCourses = listOf(
        SimulatedCourseEntity(
            name = "Kiến trúc và thiết kế phần mềm",
            courseCode = "IT302",
            credits = 3,
            expectedScore10 = 9.0,
            note = "Dự kiến đạt A+",
            isSample = true,
        ),
        SimulatedCourseEntity(
            name = "Kiểm thử phần mềm",
            courseCode = "IT303",
            credits = 3,
            expectedScore10 = 8.5,
            note = "Dự kiến đạt A",
            isSample = true,
        ),
        SimulatedCourseEntity(
            name = "Trí tuệ nhân tạo",
            courseCode = "IT304",
            credits = 3,
            expectedScore10 = 8.0,
            note = "Dự kiến đạt B+",
            isSample = true,
        ),
    )

    suspend fun seedInto(dao: GpaDao) {
        val semesterIds = sampleSemesters.map { dao.insertSemester(it) }
        val baseTime = System.currentTimeMillis() - 86_400_000L * 120

        sampleCourses.forEachIndexed { courseIdx, seed ->
            val courseId = dao.insertCourse(
                CourseEntity(
                    courseCode = seed.code,
                    name = seed.name,
                    credits = seed.credits,
                    isSample = true,
                )
            )
            seed.attempts.forEachIndexed { attemptIdx, attemptSeed ->
                val components = attemptSeed.components
                val special = attemptSeed.specialGrade
                val mode = when {
                    special != null -> GradeEntryMode.SPECIAL
                    components != null -> GradeEntryMode.COMPONENT
                    else -> GradeEntryMode.DIRECT
                }
                val finalScore = when {
                    !attemptSeed.isGraded -> null
                    special != null -> 0.0
                    components != null -> GpaCalculator.calculateWeightedScore10Rounded(
                        components.map { (_, w, s) -> w to s }
                    )
                    else -> attemptSeed.directScore10?.let { GpaCalculator.roundTo1Decimal(it) }
                }
                val attemptId = dao.insertAttempt(
                    CourseAttemptEntity(
                        courseId = courseId,
                        semesterId = semesterIds[attemptSeed.semesterIndex],
                        attemptNumber = attemptIdx + 1,
                        gradeEntryMode = mode.storageValue,
                        directScore10 = if (mode == GradeEntryMode.DIRECT && attemptSeed.isGraded) finalScore else null,
                        finalScore10 = finalScore,
                        specialGrade = if (attemptSeed.isGraded) special else null,
                        isGraded = attemptSeed.isGraded,
                        note = attemptSeed.note,
                        isSample = true,
                        createdAt = baseTime + courseIdx * 1000L + attemptIdx * 500L,
                    )
                )
                if (components != null && attemptSeed.isGraded && special == null) {
                    dao.insertComponents(
                        components.mapIndexed { compIdx, (name, weight, score) ->
                            ComponentScoreEntity(
                                attemptId = attemptId,
                                componentName = name,
                                weightPercent = weight,
                                score10 = GpaCalculator.roundTo1Decimal(score),
                                displayOrder = compIdx,
                            )
                        }
                    )
                }
            }
        }

        sampleSimulatedCourses.forEach { sim ->
            dao.insertSimulatedCourse(sim)
        }
    }
}
