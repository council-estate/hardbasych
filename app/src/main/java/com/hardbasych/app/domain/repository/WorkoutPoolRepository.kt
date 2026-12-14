package com.hardbasych.app.domain.repository

import com.hardbasych.app.domain.model.TemplateExerciseItem
import com.hardbasych.app.domain.model.WorkoutPool
import com.hardbasych.app.domain.model.WorkoutPoolSummary
import com.hardbasych.app.domain.model.WorkoutTemplateDetails
import kotlinx.coroutines.flow.Flow

interface WorkoutPoolRepository {
    suspend fun ensureStarterPoolsSeeded()

    fun observePoolSummaries(): Flow<List<WorkoutPoolSummary>>
    fun observePool(poolId: Long): Flow<WorkoutPool?>
    suspend fun createPool(name: String, colorHex: String): Long
    suspend fun updatePool(pool: WorkoutPool)
    suspend fun deletePool(poolId: Long)

    fun observeTemplatesInPool(poolId: Long): Flow<List<WorkoutTemplateDetails>>
    fun observeTemplateDetails(templateId: Long): Flow<WorkoutTemplateDetails?>
    suspend fun saveTemplate(
        poolId: Long,
        templateId: Long?,
        name: String,
        notes: String,
        exercises: List<TemplateExerciseItem>
    ): Long

    /**
     * Клонирование в 1 тап: дублирует шаблон и все его упражнения внутри того же пула,
     * возвращает ID созданной копии для мгновенного перехода в редактирование.
     */
    suspend fun cloneTemplate(sourceTemplateId: Long): Long?

    suspend fun deleteTemplate(templateId: Long)
}
