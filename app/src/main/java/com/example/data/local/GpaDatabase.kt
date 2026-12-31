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
    version = 3,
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

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `course_attempts_new` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `courseId` INTEGER NOT NULL,
                        `semesterId` INTEGER NOT NULL,
                        `attemptNumber` INTEGER NOT NULL,
                        `gradeEntryMode` TEXT NOT NULL,
                        `directScore10` REAL,
                        `finalScore10` REAL,
                        `isGraded` INTEGER NOT NULL,
                        `note` TEXT NOT NULL,
                        `isSample` INTEGER NOT NULL,
                        `createdAt` INTEGER NOT NULL,
                        FOREIGN KEY(`courseId`) REFERENCES `courses`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE,
                        FOREIGN KEY(`semesterId`) REFERENCES `semesters`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    INSERT INTO `course_attempts_new` (
                        `id`, `courseId`, `semesterId`, `attemptNumber`, `gradeEntryMode`,
                        `directScore10`, `finalScore10`, `isGraded`, `note`, `isSample`, `createdAt`
                    )
                    SELECT
                        `id`, `courseId`, `semesterId`, `attemptNumber`,
                        CASE WHEN `gradeEntryMode` = 'SPECIAL' THEN 'DIRECT' ELSE `gradeEntryMode` END,
                        CASE WHEN `gradeEntryMode` = 'SPECIAL' THEN 0.0 ELSE `directScore10` END,
                        CASE WHEN `gradeEntryMode` = 'SPECIAL' THEN 0.0 ELSE `finalScore10` END,
                        `isGraded`, `note`, `isSample`, `createdAt`
                    FROM `course_attempts`
                    """.trimIndent()
                )
                db.execSQL("DROP TABLE `course_attempts`")
                db.execSQL("ALTER TABLE `course_attempts_new` RENAME TO `course_attempts`")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_course_attempts_courseId` ON `course_attempts` (`courseId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_course_attempts_semesterId` ON `course_attempts` (`semesterId`)")
            }
        }

        fun getInstance(context: Context): GpaDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    GpaDatabase::class.java,
                    "gpa_sinh_vien.db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
