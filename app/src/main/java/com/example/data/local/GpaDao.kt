package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.data.model.AppSettingsEntity
import com.example.data.model.AttemptWithComponents
import com.example.data.model.ComponentScoreEntity
import com.example.data.model.CourseAttemptEntity
import com.example.data.model.CourseEntity
import com.example.data.model.SemesterEntity
import com.example.data.model.SimulatedCourseEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface GpaDao {

    // Semesters
    @Query("SELECT * FROM semesters ORDER BY displayOrder ASC, id ASC")
    fun observeSemesters(): Flow<List<SemesterEntity>>

    @Query("SELECT * FROM semesters ORDER BY displayOrder ASC, id ASC")
    suspend fun getAllSemestersOnce(): List<SemesterEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSemester(semester: SemesterEntity): Long

    @Update
    suspend fun updateSemester(semester: SemesterEntity)

    @Delete
    suspend fun deleteSemester(semester: SemesterEntity)

    @Query("SELECT COUNT(*) FROM course_attempts WHERE semesterId = :semesterId")
    suspend fun countAttemptsInSemester(semesterId: Long): Int

    @Query("DELETE FROM semesters WHERE isSample = 1")
    suspend fun deleteSampleSemesters()

    @Query("DELETE FROM semesters")
    suspend fun deleteAllSemesters()

    // Courses
    @Query("SELECT * FROM courses ORDER BY name ASC")
    fun observeCourses(): Flow<List<CourseEntity>>

    @Query("SELECT * FROM courses WHERE id = :courseId LIMIT 1")
    suspend fun getCourseById(courseId: Long): CourseEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCourse(course: CourseEntity): Long

    @Update
    suspend fun updateCourse(course: CourseEntity)

    @Delete
    suspend fun deleteCourse(course: CourseEntity)

    @Query("DELETE FROM courses WHERE isSample = 1")
    suspend fun deleteSampleCourses()

    @Query("DELETE FROM courses")
    suspend fun deleteAllCourses()

    @Query(
        """
        DELETE FROM courses
        WHERE id NOT IN (SELECT DISTINCT courseId FROM course_attempts)
        """
    )
    suspend fun deleteOrphanCourses()

    // Course Attempts
    @Transaction
    @Query("SELECT * FROM course_attempts ORDER BY semesterId ASC, attemptNumber ASC, id ASC")
    fun observeAttemptsWithComponents(): Flow<List<AttemptWithComponents>>

    @Query("SELECT * FROM course_attempts WHERE courseId = :courseId ORDER BY attemptNumber ASC, id ASC")
    suspend fun getAttemptsForCourse(courseId: Long): List<CourseAttemptEntity>

    @Query("SELECT * FROM course_attempts WHERE id = :attemptId LIMIT 1")
    suspend fun getAttemptById(attemptId: Long): CourseAttemptEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttempt(attempt: CourseAttemptEntity): Long

    @Update
    suspend fun updateAttempt(attempt: CourseAttemptEntity)

    @Delete
    suspend fun deleteAttempt(attempt: CourseAttemptEntity)

    @Query("DELETE FROM course_attempts WHERE isSample = 1")
    suspend fun deleteSampleAttempts()

    @Query("DELETE FROM course_attempts")
    suspend fun deleteAllAttempts()

    // Component Scores
    @Query("SELECT * FROM component_scores WHERE attemptId = :attemptId ORDER BY displayOrder ASC, id ASC")
    suspend fun getComponentsForAttempt(attemptId: Long): List<ComponentScoreEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComponents(components: List<ComponentScoreEntity>)

    @Query("DELETE FROM component_scores WHERE attemptId = :attemptId")
    suspend fun deleteComponentsForAttempt(attemptId: Long)

    // Simulated Courses
    @Query("SELECT * FROM simulated_courses ORDER BY id DESC")
    fun observeSimulatedCourses(): Flow<List<SimulatedCourseEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSimulatedCourse(course: SimulatedCourseEntity): Long

    @Update
    suspend fun updateSimulatedCourse(course: SimulatedCourseEntity)

    @Delete
    suspend fun deleteSimulatedCourse(course: SimulatedCourseEntity)

    @Query("DELETE FROM simulated_courses WHERE isSample = 1")
    suspend fun deleteSampleSimulatedCourses()

    @Query("DELETE FROM simulated_courses")
    suspend fun deleteAllSimulatedCourses()

    // Settings
    @Query("SELECT * FROM app_settings WHERE id = 1 LIMIT 1")
    fun observeSettings(): Flow<AppSettingsEntity?>

    @Query("SELECT * FROM app_settings WHERE id = 1 LIMIT 1")
    suspend fun getSettingsOnce(): AppSettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSettings(settings: AppSettingsEntity)

    // Counts for sample status
    @Query("SELECT COUNT(*) FROM courses WHERE isSample = 1")
    fun observeSampleCourseCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM simulated_courses WHERE isSample = 1")
    fun observeSampleSimulatedCount(): Flow<Int>
}
