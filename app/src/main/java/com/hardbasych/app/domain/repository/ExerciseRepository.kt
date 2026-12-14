package com.hardbasych.app.domain.repository

import com.hardbasych.app.domain.model.Exercise
import kotlinx.coroutines.flow.Flow

interface ExerciseRepository {
    suspend fun ensureSeeded()
    fun observeAllExercises(): Flow<List<Exercise>>
    fun observeExerciseById(id: Long): Flow<Exercise?>
    suspend fun createCustomExercise(exercise: Exercise): Long
    suspend fun deleteCustomExercise(id: Long)
}
