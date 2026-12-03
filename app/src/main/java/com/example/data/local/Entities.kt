package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(
    tableName = "model_usage",
    primaryKeys = ["juzNumber", "modelNumber"]
)
data class ModelUsageEntity(
    val juzNumber: Int,
    val modelNumber: Int, // 1..13 أو 1..15
    val selectionCount: Int = 0,
    val lastSelectedTimestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "student_exam_results")
data class StudentExamResultEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val studentName: String,
    val juzNumber: Int,
    val juzName: String,
    val modelNumber: Int,
    val modelTitle: String = "",
    val memorizationErrors: Int,
    val tajweedErrors: Int,
    val isPassed: Boolean,
    val firstQuestionSummary: String,
    val secondQuestionSummary: String,
    val thirdQuestionSummary: String = "",
    val questionErrorsJson: String = "",
    val wasRegeneratedModel: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)
