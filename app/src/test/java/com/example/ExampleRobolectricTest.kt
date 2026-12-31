package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.GpaDatabase
import com.example.data.local.SampleDataProvider
import com.example.data.model.LetterGrade
import com.example.data.model.RetakePolicy
import com.example.data.repository.GpaRepository
import com.example.domain.GpaCalculator
import com.example.domain.GradeScale
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    private lateinit var database: GpaDatabase
    private lateinit var repository: GpaRepository

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, GpaDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = GpaRepository(database)
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun appNameMatchesVietnameseTitle() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("GPA Sinh Viên", context.getString(R.string.app_name))
    }

    @Test
    fun sampleDataContainsAllTnutGrades() = runBlocking {
        SampleDataProvider.seedInto(database.gpaDao())
        val semesters = repository.semesters.first()
        val courses = repository.courses.first()
        val attempts = repository.attemptsWithComponents.first()

        assertEquals(4, semesters.size)
        assertEquals(26, courses.size)
        assertTrue(attempts.size >= courses.size)

        val highest = GpaCalculator.calculateAcademicSummary(
            semesters = semesters,
            courses = courses,
            attempts = attempts,
            gradeScale = GradeScale.DEFAULT,
            retakePolicy = RetakePolicy.HIGHEST,
            totalProgramCredits = 150,
        )
        val latest = GpaCalculator.calculateAcademicSummary(
            semesters = semesters,
            courses = courses,
            attempts = attempts,
            gradeScale = GradeScale.DEFAULT,
            retakePolicy = RetakePolicy.LATEST,
            totalProgramCredits = 150,
        )

        val presentAttemptGrades = highest.resolvedAttempts.mapNotNull { it.letterGrade }.toSet()
        LetterGrade.entries.forEach { grade ->
            assertTrue("Missing sample grade ${grade.label}", presentAttemptGrades.contains(grade))
        }
        val lawCourse = highest.resolvedAttempts.first { it.course.courseCode == "LAW101" }
        assertEquals(LetterGrade.C_PLUS, lawCourse.letterGrade)
        assertEquals(1, highest.failedCourseCount)
        assertTrue(highest.ungradedCourseCount >= 1)
        assertTrue(highest.cumulativeGpa4 > latest.cumulativeGpa4)

        repository.clearSampleData()
        assertEquals(0, repository.semesters.first().size)
        assertEquals(0, repository.courses.first().size)
    }
}
