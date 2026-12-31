package com.example.data.repository

import androidx.room.withTransaction
import com.example.data.local.GpaDatabase
import com.example.data.local.SampleDataProvider
import com.example.data.model.AppSettingsEntity
import com.example.data.model.AttemptWithComponents
import com.example.data.model.ComponentInput
import com.example.data.model.ComponentScoreEntity
import com.example.data.model.CourseAttemptEntity
import com.example.data.model.CourseEntity
import com.example.data.model.GradeEntryMode
import com.example.data.model.SemesterEntity
import com.example.data.model.SimulatedCourseEntity
import com.example.domain.GpaCalculator
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class GpaRepository(private val database: GpaDatabase) {

    private val dao = database.gpaDao()

    val semesters: Flow<List<SemesterEntity>> = dao.observeSemesters()
    val courses: Flow<List<CourseEntity>> = dao.observeCourses()
    val attemptsWithComponents: Flow<List<AttemptWithComponents>> = dao.observeAttemptsWithComponents()
    val simulatedCourses: Flow<List<SimulatedCourseEntity>> = dao.observeSimulatedCourses()
    val settings: Flow<AppSettingsEntity> = dao.observeSettings().map { it ?: AppSettingsEntity() }
    val sampleCourseCount: Flow<Int> = dao.observeSampleCourseCount()
    val sampleSimulatedCount: Flow<Int> = dao.observeSampleSimulatedCount()

    suspend fun ensureInitialized() {
        val existing = dao.getSettingsOnce()
        if (existing == null) {
            database.withTransaction {
                dao.upsertSettings(AppSettingsEntity(hasInitializedSample = true))
                SampleDataProvider.seedInto(dao)
            }
        }
    }

    suspend fun updateSettings(settings: AppSettingsEntity) {
        dao.upsertSettings(settings.copy(id = AppSettingsEntity.SINGLETON_ID))
    }

    suspend fun saveSemester(
        id: Long = 0L,
        name: String,
        academicYear: String,
        displayOrder: Int,
    ): Long {
        return if (id == 0L) {
            dao.insertSemester(
                SemesterEntity(
                    name = name.trim(),
                    academicYear = academicYear.trim(),
                    displayOrder = displayOrder,
                    isSample = false,
                )
            )
        } else {
            val existing = dao.getAllSemestersOnce().find { it.id == id }
            dao.updateSemester(
                SemesterEntity(
                    id = id,
                    name = name.trim(),
                    academicYear = academicYear.trim(),
                    displayOrder = displayOrder,
                    isSample = existing?.isSample ?: false,
                )
            )
            id
        }
    }

    suspend fun deleteSemester(semester: SemesterEntity) {
        database.withTransaction {
            dao.deleteSemester(semester)
            dao.deleteOrphanCourses()
        }
    }

    suspend fun countAttemptsInSemester(semesterId: Long): Int = dao.countAttemptsInSemester(semesterId)

    suspend fun saveCourseAndAttempt(
        existingCourseId: Long?,
        existingAttemptId: Long?,
        courseCode: String,
        courseName: String,
        credits: Int,
        semesterId: Long,
        isGraded: Boolean,
        gradeEntryMode: GradeEntryMode,
        directScore10: Double?,
        specialGrade: String?,
        components: List<ComponentInput>,
        note: String,
        isRetake: Boolean,
    ): Long {
        return database.withTransaction {
            val roundedComponents = components.map {
                it.copy(score10 = GpaCalculator.roundTo1Decimal(it.score10))
            }
            val effectiveSpecial = if (isGraded && gradeEntryMode == GradeEntryMode.SPECIAL) specialGrade else null
            val computedFinalScore = when {
                !isGraded -> null
                gradeEntryMode == GradeEntryMode.SPECIAL -> 0.0
                gradeEntryMode == GradeEntryMode.COMPONENT ->
                    GpaCalculator.calculateWeightedScore10Rounded(
                        roundedComponents.map { it.weightPercent to it.score10 }
                    )
                else -> directScore10?.let { GpaCalculator.roundTo1Decimal(it) }
            }

            val courseId = if (existingCourseId != null && existingCourseId > 0L) {
                val old = dao.getCourseById(existingCourseId)
                if (old != null) {
                    dao.updateCourse(
                        old.copy(
                            courseCode = courseCode.trim().uppercase(),
                            name = courseName.trim(),
                            credits = credits,
                            note = note.trim(),
                        )
                    )
                    old.id
                } else {
                    dao.insertCourse(
                        CourseEntity(
                            courseCode = courseCode.trim().uppercase(),
                            name = courseName.trim(),
                            credits = credits,
                            note = note.trim(),
                            isSample = false,
                        )
                    )
                }
            } else {
                dao.insertCourse(
                    CourseEntity(
                        courseCode = courseCode.trim().uppercase(),
                        name = courseName.trim(),
                        credits = credits,
                        note = note.trim(),
                        isSample = false,
                    )
                )
            }

            val attemptId = if (existingAttemptId != null && existingAttemptId > 0L && !isRetake) {
                val oldAttempt = dao.getAttemptById(existingAttemptId)
                val updated = CourseAttemptEntity(
                    id = existingAttemptId,
                    courseId = courseId,
                    semesterId = semesterId,
                    attemptNumber = oldAttempt?.attemptNumber ?: 1,
                    gradeEntryMode = gradeEntryMode.storageValue,
                    directScore10 = if (gradeEntryMode == GradeEntryMode.DIRECT && isGraded) computedFinalScore else null,
                    finalScore10 = computedFinalScore,
                    specialGrade = effectiveSpecial,
                    isGraded = isGraded,
                    note = note.trim(),
                    isSample = oldAttempt?.isSample ?: false,
                    createdAt = oldAttempt?.createdAt ?: System.currentTimeMillis(),
                )
                dao.updateAttempt(updated)
                dao.deleteComponentsForAttempt(existingAttemptId)
                existingAttemptId
            } else {
                val previousAttempts = dao.getAttemptsForCourse(courseId)
                val nextAttemptNum = (previousAttempts.maxOfOrNull { it.attemptNumber } ?: 0) + 1
                dao.insertAttempt(
                    CourseAttemptEntity(
                        courseId = courseId,
                        semesterId = semesterId,
                        attemptNumber = nextAttemptNum,
                        gradeEntryMode = gradeEntryMode.storageValue,
                        directScore10 = if (gradeEntryMode == GradeEntryMode.DIRECT && isGraded) computedFinalScore else null,
                        finalScore10 = computedFinalScore,
                        specialGrade = effectiveSpecial,
                        isGraded = isGraded,
                        note = note.trim(),
                        isSample = false,
                        createdAt = System.currentTimeMillis(),
                    )
                )
            }

            if (isGraded && gradeEntryMode == GradeEntryMode.COMPONENT && roundedComponents.isNotEmpty()) {
                dao.insertComponents(
                    roundedComponents.mapIndexed { idx, input ->
                        ComponentScoreEntity(
                            attemptId = attemptId,
                            componentName = input.name.trim(),
                            weightPercent = input.weightPercent,
                            score10 = input.score10,
                            displayOrder = idx,
                        )
                    }
                )
            }

            attemptId
        }
    }

    suspend fun deleteAttempt(attempt: CourseAttemptEntity) {
        database.withTransaction {
            dao.deleteAttempt(attempt)
            dao.deleteOrphanCourses()
        }
    }

    suspend fun deleteCourse(course: CourseEntity) {
        dao.deleteCourse(course)
    }

    suspend fun saveSimulatedCourse(course: SimulatedCourseEntity): Long {
        return dao.insertSimulatedCourse(
            course.copy(
                name = course.name.trim(),
                courseCode = course.courseCode.trim().uppercase(),
                expectedScore10 = GpaCalculator.roundTo1Decimal(course.expectedScore10),
            )
        )
    }

    suspend fun updateSimulatedCourse(course: SimulatedCourseEntity) {
        dao.updateSimulatedCourse(
            course.copy(
                name = course.name.trim(),
                courseCode = course.courseCode.trim().uppercase(),
                expectedScore10 = GpaCalculator.roundTo1Decimal(course.expectedScore10),
            )
        )
    }

    suspend fun deleteSimulatedCourse(course: SimulatedCourseEntity) {
        dao.deleteSimulatedCourse(course)
    }

    suspend fun convertSimulatedToRealCourse(
        simulated: SimulatedCourseEntity,
        semesterId: Long,
        saveAsGraded: Boolean,
    ): Long {
        val rounded = GpaCalculator.roundTo1Decimal(simulated.expectedScore10)
        return database.withTransaction {
            val courseId = dao.insertCourse(
                CourseEntity(
                    courseCode = simulated.courseCode.ifBlank { "SIM${simulated.id}" }.uppercase(),
                    name = simulated.name,
                    credits = simulated.credits,
                    note = simulated.note,
                    isSample = false,
                )
            )
            dao.insertAttempt(
                CourseAttemptEntity(
                    courseId = courseId,
                    semesterId = semesterId,
                    attemptNumber = 1,
                    gradeEntryMode = GradeEntryMode.DIRECT.storageValue,
                    directScore10 = if (saveAsGraded) rounded else null,
                    finalScore10 = if (saveAsGraded) rounded else null,
                    specialGrade = null,
                    isGraded = saveAsGraded,
                    note = "Chuyển từ mô phỏng học kỳ tới",
                    isSample = false,
                    createdAt = System.currentTimeMillis(),
                )
            )
            dao.deleteSimulatedCourse(simulated)
            courseId
        }
    }

    suspend fun createSampleData() {
        database.withTransaction {
            clearSampleDataInternal()
            SampleDataProvider.seedInto(dao)
            val current = dao.getSettingsOnce() ?: AppSettingsEntity()
            dao.upsertSettings(current.copy(hasInitializedSample = true))
        }
    }

    suspend fun clearSampleData() {
        database.withTransaction {
            clearSampleDataInternal()
        }
    }

    private suspend fun clearSampleDataInternal() {
        dao.deleteSampleAttempts()
        dao.deleteSampleCourses()
        dao.deleteSampleSemesters()
        dao.deleteSampleSimulatedCourses()
        dao.deleteOrphanCourses()
    }

    suspend fun clearAllData() {
        database.withTransaction {
            dao.deleteAllAttempts()
            dao.deleteAllCourses()
            dao.deleteAllSemesters()
            dao.deleteAllSimulatedCourses()
        }
    }
}
