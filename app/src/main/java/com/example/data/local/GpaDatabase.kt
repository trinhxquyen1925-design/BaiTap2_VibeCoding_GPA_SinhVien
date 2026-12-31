package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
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
    version = 2,
    exportSchema = false,
)
abstract class GpaDatabase : RoomDatabase() {
    abstract fun gpaDao(): GpaDao

    companion object {
        @Volatile
        private var INSTANCE: GpaDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE course_attempts ADD COLUMN specialGrade TEXT")
                db.execSQL("ALTER TABLE app_settings ADD COLUMN gradeAPlusMin REAL NOT NULL DEFAULT 9.0")
                db.execSQL("ALTER TABLE app_settings ADD COLUMN gradeBPlusMin REAL NOT NULL DEFAULT 8.0")
                db.execSQL("ALTER TABLE app_settings ADD COLUMN gradeCPlusMin REAL NOT NULL DEFAULT 6.5")
                db.execSQL("ALTER TABLE app_settings ADD COLUMN gradeDPlusMin REAL NOT NULL DEFAULT 5.0")
                db.execSQL(
                    """
                    UPDATE app_settings
                    SET gradeAPlusMin = 9.0,
                        gradeAMin = 8.5,
                        gradeBPlusMin = 8.0,
                        gradeBMin = 7.0,
                        gradeCPlusMin = 6.5,
                        gradeCMin = 5.5,
                        gradeDPlusMin = 5.0,
                        gradeDMin = 4.0
                    """.trimIndent()
                )
            }
        }

        fun getInstance(context: Context): GpaDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    GpaDatabase::class.java,
                    "gpa_sinh_vien.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
