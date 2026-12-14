package com.hardbasych.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.hardbasych.app.data.local.entity.ExerciseLogEntity
import com.hardbasych.app.data.local.entity.SetEntryEntity
import com.hardbasych.app.data.local.entity.WorkoutSessionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkoutSessionDao {

    @Query("SELECT * FROM workout_sessions ORDER BY startedAt DESC")
    fun observeAll(): Flow<List<WorkoutSessionEntity>>

    @Query("SELECT * FROM workout_sessions WHERE id = :id")
    suspend fun getById(id: Long): WorkoutSessionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: WorkoutSessionEntity): Long

    @Update
    suspend fun updateSession(session: WorkoutSessionEntity)

    @Delete
    suspend fun deleteSession(session: WorkoutSessionEntity)

    @Query("SELECT * FROM exercise_logs WHERE sessionId = :sessionId ORDER BY orderIndex ASC")
    fun observeLogsForSession(sessionId: Long): Flow<List<ExerciseLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExerciseLog(log: ExerciseLogEntity): Long

    @Delete
    suspend fun deleteExerciseLog(log: ExerciseLogEntity)

    @Query("SELECT * FROM set_entries WHERE exerciseLogId = :exerciseLogId ORDER BY setNumber ASC")
    fun observeSetsForLog(exerciseLogId: Long): Flow<List<SetEntryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSetEntry(setEntry: SetEntryEntity): Long

    @Update
    suspend fun updateSetEntry(setEntry: SetEntryEntity)

    @Delete
    suspend fun deleteSetEntry(setEntry: SetEntryEntity)
}
