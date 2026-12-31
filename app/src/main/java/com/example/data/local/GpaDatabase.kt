package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.AppSettingsEntity
import com.example.data.model.ComponentScoreEntity
import com.example.data.model.CourseAttemptEntity
import com.example.data.model.CourseEntity
import com.example.data.model.SemesterEntity
import com.example.data.model.SimulatedCourseEntity

@Database(
    entities = [
        SemesterEntity::class,
        CourseEntity::class,
        CourseAttemptEntity::class,
        ComponentScoreEntity::class,
        SimulatedCourseEntity::class,
        AppSettingsEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class GpaDatabase : RoomDatabase() {
    abstract fun gpaDao(): GpaDao

    companion object {
        @Volatile
        private var INSTANCE: GpaDatabase? = null

        fun getInstance(context: Context): GpaDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    GpaDatabase::class.java,
                    "gpa_sinh_vien.db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
