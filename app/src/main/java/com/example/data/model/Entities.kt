package com.example.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "semesters")
data class SemesterEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val academicYear: String,
    val displayOrder: Int,
    val isSample: Boolean = false,
)

@Entity(
    tableName = "courses",
    indices = [Index(value = ["courseCode"])],
)
data class CourseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val courseCode: String,
    val name: String,
    val credits: Int,
    val note: String = "",
    val isSample: Boolean = false,
)

@Entity(
    tableName = "course_attempts",
    foreignKeys = [
        ForeignKey(
            entity = CourseEntity::class,
            parentColumns = ["id"],
            childColumns = ["courseId"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = SemesterEntity::class,
            parentColumns = ["id"],
            childColumns = ["semesterId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [
        Index(value = ["courseId"]),
        Index(value = ["semesterId"]),
    ],
)
data class CourseAttemptEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val courseId: Long,
    val semesterId: Long,
    val attemptNumber: Int = 1,
    val gradeEntryMode: String = GradeEntryMode.DIRECT.storageValue,
    val directScore10: Double? = null,
    val finalScore10: Double? = null,
    val specialGrade: String? = null, // "CT" (cấm thi) hoặc "DC" (đình chỉ thi)
    val isGraded: Boolean = true,
    val note: String = "",
    val isSample: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "component_scores",
    foreignKeys = [
        ForeignKey(
            entity = CourseAttemptEntity::class,
            parentColumns = ["id"],
            childColumns = ["attemptId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["attemptId"])],
)
data class ComponentScoreEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val attemptId: Long,
    val componentName: String,
    val weightPercent: Double,
    val score10: Double,
    val displayOrder: Int = 0,
)

@Entity(tableName = "simulated_courses")
data class SimulatedCourseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val courseCode: String = "",
    val credits: Int,
    val expectedScore10: Double,
    val note: String = "",
    val isSample: Boolean = false,
)

@Entity(tableName = "app_settings")
data class AppSettingsEntity(
    @PrimaryKey val id: Int = SINGLETON_ID,
    val studentName: String = "",
    val studentId: String = "",
    val className: String = "",
    val university: String = "",
    val totalProgramCredits: Int = 150,
    val defaultTargetGpa: Double = 3.2,
    val plannedNextCredits: Int = 18,
    val retakePolicy: String = RetakePolicy.HIGHEST.storageValue,
    val isDarkMode: Boolean = false,
    val gradeAPlusMin: Double = 9.0,
    val gradeAMin: Double = 8.5,
    val gradeBPlusMin: Double = 8.0,
    val gradeBMin: Double = 7.0,
    val gradeCPlusMin: Double = 6.5,
    val gradeCMin: Double = 5.5,
    val gradeDPlusMin: Double = 5.0,
    val gradeDMin: Double = 4.0,
    val hasInitializedSample: Boolean = false,
) {
    companion object {
        const val SINGLETON_ID = 1
    }
}
