package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ExamDao {
    @Query("SELECT * FROM model_usage")
    fun getAllModelUsages(): Flow<List<ModelUsageEntity>>

    @Query("SELECT * FROM model_usage WHERE juzNumber = :juzNumber")
    fun getModelUsagesForJuz(juzNumber: Int): Flow<List<ModelUsageEntity>>

    @Query("SELECT * FROM model_usage WHERE juzNumber = :juzNumber AND modelNumber = :modelNumber LIMIT 1")
    suspend fun getModelUsage(juzNumber: Int, modelNumber: Int): ModelUsageEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertModelUsage(usage: ModelUsageEntity)

    @Query("DELETE FROM model_usage")
    suspend fun clearAllModelUsages()

    @Query("SELECT * FROM student_exam_results ORDER BY timestamp DESC")
    fun getAllStudentResults(): Flow<List<StudentExamResultEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudentResult(result: StudentExamResultEntity): Long

    @Query("DELETE FROM student_exam_results WHERE id = :id")
    suspend fun deleteStudentResultById(id: Long)

    @Query("DELETE FROM student_exam_results")
    suspend fun clearAllStudentResults()
}
