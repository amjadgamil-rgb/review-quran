package com.example.data.repository

import com.example.data.bank.QuranQuestionBank
import com.example.data.local.ExamDao
import com.example.data.local.ModelUsageEntity
import com.example.data.local.StudentExamResultEntity
import com.example.data.model.GeneratedExamModel
import kotlinx.coroutines.flow.Flow

class ExamRepository(private val examDao: ExamDao) {

    val allModelUsages: Flow<List<ModelUsageEntity>> = examDao.getAllModelUsages()
    val allStudentResults: Flow<List<StudentExamResultEntity>> = examDao.getAllStudentResults()

    fun getModelUsagesForJuz(juzNumber: Int): Flow<List<ModelUsageEntity>> {
        return examDao.getModelUsagesForJuz(juzNumber)
    }

    suspend fun selectAndPrepareModel(juzNumber: Int, modelNumber: Int): GeneratedExamModel {
        val existingUsage = examDao.getModelUsage(juzNumber, modelNumber)
        val countBefore = existingUsage?.selectionCount ?: 0

        val generated = QuranQuestionBank.generateModelQuestions(
            juzNumber = juzNumber,
            modelNumber = modelNumber,
            selectionCountBefore = countBefore
        )

        val updatedEntity = ModelUsageEntity(
            juzNumber = juzNumber,
            modelNumber = modelNumber,
            selectionCount = countBefore + 1,
            lastSelectedTimestamp = System.currentTimeMillis()
        )
        examDao.upsertModelUsage(updatedEntity)

        return generated
    }

    suspend fun saveStudentExamResult(result: StudentExamResultEntity): StudentExamResultEntity {
        val insertedId = examDao.insertStudentResult(result)
        return result.copy(id = insertedId)
    }

    suspend fun deleteStudentResult(id: Long) {
        examDao.deleteStudentResultById(id)
    }

    suspend fun clearAllStudentResults() {
        examDao.clearAllStudentResults()
    }

    suspend fun clearAllModelUsages() {
        QuranQuestionBank.resetRotationState()
        examDao.clearAllModelUsages()
    }
}
