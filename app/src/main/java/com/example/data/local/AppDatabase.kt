package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [ModelUsageEntity::class, StudentExamResultEntity::class],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun examDao(): ExamDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `student_exam_results_new` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `studentName` TEXT NOT NULL,
                        `juzNumber` INTEGER NOT NULL,
                        `juzName` TEXT NOT NULL,
                        `modelNumber` INTEGER NOT NULL,
                        `modelTitle` TEXT NOT NULL DEFAULT '',
                        `memorizationErrors` INTEGER NOT NULL,
                        `tajweedErrors` INTEGER NOT NULL,
                        `isPassed` INTEGER NOT NULL,
                        `firstQuestionSummary` TEXT NOT NULL,
                        `secondQuestionSummary` TEXT NOT NULL,
                        `thirdQuestionSummary` TEXT NOT NULL DEFAULT '',
                        `questionErrorsJson` TEXT NOT NULL DEFAULT '',
                        `wasRegeneratedModel` INTEGER NOT NULL DEFAULT 0,
                        `timestamp` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    INSERT INTO `student_exam_results_new` (
                        id, studentName, juzNumber, juzName, modelNumber, modelTitle,
                        memorizationErrors, tajweedErrors, isPassed,
                        firstQuestionSummary, secondQuestionSummary, thirdQuestionSummary,
                        questionErrorsJson, wasRegeneratedModel, timestamp
                    )
                    SELECT
                        id, studentName, juzNumber, juzName, modelNumber, '',
                        memorizationErrors, tajweedErrors, isPassed,
                        firstQuestionSummary, secondQuestionSummary, thirdQuestionSummary,
                        '', wasRegeneratedModel, timestamp
                    FROM `student_exam_results`
                    """.trimIndent()
                )
                db.execSQL("DROP TABLE `student_exam_results`")
                db.execSQL("ALTER TABLE `student_exam_results_new` RENAME TO `student_exam_results`")
            }
        }

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "amr_bin_alaas_quran_exam.db"
                )
                    .addMigrations(MIGRATION_2_3)
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
