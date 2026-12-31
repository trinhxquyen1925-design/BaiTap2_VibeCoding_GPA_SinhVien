package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.GpaDatabase
import com.example.data.local.SampleDataProvider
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
    fun sampleDataSeedsAndComputesValidSummary() = runBlocking {
        SampleDataProvider.seedInto(database.gpaDao())
        val semesters = repository.semesters.first()
        val courses = repository.courses.first()
        val attempts = repository.attemptsWithComponents.first()

        assertEquals(4, semesters.size)
        assertTrue(courses.size in 24..30)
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
        assertTrue(highest.hasGradedData)
        assertTrue(highest.failedCourseCount >= 1)
        assertTrue(highest.ungradedCourseCount >= 1)
        assertTrue(highest.cumulativeGpa4 > latest.cumulativeGpa4)

        // Clearing sample data removes all sample rows
        repository.clearSampleData()
        assertEquals(0, repository.semesters.first().size)
        assertEquals(0, repository.courses.first().size)
    }
}
