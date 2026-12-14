package com.hardbasych.app.data.repository

import com.hardbasych.app.data.local.dao.ExerciseDao
import com.hardbasych.app.data.local.seed.ExerciseSeedData
import com.hardbasych.app.data.mapper.toDomain
import com.hardbasych.app.data.mapper.toEntity
import com.hardbasych.app.domain.model.Exercise
import com.hardbasych.app.domain.repository.ExerciseRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ExerciseRepositoryImpl @Inject constructor(
    private val exerciseDao: ExerciseDao
) : ExerciseRepository {

    private val seedMutex = Mutex()
    @Volatile
    private var seeded = false

    override suspend fun ensureSeeded() {
        if (seeded) return
        seedMutex.withLock {
            if (seeded) return
            val existingNames = exerciseDao.getAllNames().map { it.lowercase() }.toSet()
            val missing = ExerciseSeedData.defaultExercises()
                .filter { it.name.lowercase() !in existingNames }
            if (missing.isNotEmpty()) {
                exerciseDao.insertAll(missing)
            }
            seeded = true
        }
    }

    override fun observeAllExercises(): Flow<List<Exercise>> =
        exerciseDao.observeAll().map { entities ->
            entities.map { it.toDomain() }
        }

    override fun observeExerciseById(id: Long): Flow<Exercise?> =
        exerciseDao.observeById(id).map { it?.toDomain() }

    override suspend fun createCustomExercise(exercise: Exercise): Long =
        exerciseDao.insert(exercise.copy(isCustom = true).toEntity())

    override suspend fun deleteCustomExercise(id: Long) {
        exerciseDao.deleteCustomById(id)
    }
}
