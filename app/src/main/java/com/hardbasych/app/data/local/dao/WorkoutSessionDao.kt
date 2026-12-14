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

    @Query("SELECT * FROM workout_sessions WHERE finishedAt IS NOT NULL ORDER BY finishedAt DESC")
    fun observeCompletedSessions(): Flow<List<WorkoutSessionEntity>>

    @Query("SELECT * FROM exercise_logs ORDER BY sessionId ASC, orderIndex ASC, id ASC")
    fun observeAllLogs(): Flow<List<ExerciseLogEntity>>

    @Query("SELECT * FROM set_entries ORDER BY exerciseLogId ASC, setNumber ASC, id ASC")
    fun observeAllSets(): Flow<List<SetEntryEntity>>

    @Query("SELECT * FROM workout_sessions WHERE finishedAt IS NULL ORDER BY startedAt DESC LIMIT 1")
    fun observeActiveSession(): Flow<WorkoutSessionEntity?>

    @Query("SELECT * FROM workout_sessions WHERE id = :id")
    fun observeSessionById(id: Long): Flow<WorkoutSessionEntity?>

    @Query("SELECT * FROM workout_sessions WHERE id = :id")
    suspend fun getById(id: Long): WorkoutSessionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: WorkoutSessionEntity): Long

    @Update
    suspend fun updateSession(session: WorkoutSessionEntity)

    @Delete
    suspend fun deleteSession(session: WorkoutSessionEntity)

    @Query("DELETE FROM workout_sessions WHERE id = :id")
    suspend fun deleteSessionById(id: Long)

    @Query("DELETE FROM workout_sessions WHERE finishedAt IS NULL AND id != :excludeSessionId")
    suspend fun deleteOtherUnfinishedSessions(excludeSessionId: Long)

    @Query(
        """
        UPDATE workout_sessions
        SET startedAt = :startedAt, finishedAt = :finishedAt, notes = :notes
        WHERE id = :sessionId
        """
    )
    suspend fun markSessionFinished(
        sessionId: Long,
        startedAt: Long,
        finishedAt: Long,
        notes: String
    )

    @Query("SELECT * FROM exercise_logs WHERE sessionId = :sessionId ORDER BY orderIndex ASC, id ASC")
    fun observeLogsForSession(sessionId: Long): Flow<List<ExerciseLogEntity>>

    @Query("SELECT * FROM exercise_logs WHERE sessionId = :sessionId ORDER BY orderIndex ASC, id ASC")
    suspend fun getLogsForSession(sessionId: Long): List<ExerciseLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExerciseLog(log: ExerciseLogEntity): Long

    @Update
    suspend fun updateExerciseLog(log: ExerciseLogEntity)

    @Delete
    suspend fun deleteExerciseLog(log: ExerciseLogEntity)

    @Query("DELETE FROM exercise_logs WHERE id = :id")
    suspend fun deleteExerciseLogById(id: Long)

    @Query(
        """
        SELECT se.* FROM set_entries se
        INNER JOIN exercise_logs el ON se.exerciseLogId = el.id
        WHERE el.sessionId = :sessionId
        ORDER BY se.exerciseLogId ASC, se.setNumber ASC, se.id ASC
        """
    )
    fun observeSetsForSession(sessionId: Long): Flow<List<SetEntryEntity>>

    @Query("SELECT * FROM set_entries WHERE exerciseLogId = :exerciseLogId ORDER BY setNumber ASC, id ASC")
    fun observeSetsForLog(exerciseLogId: Long): Flow<List<SetEntryEntity>>

    @Query("SELECT * FROM set_entries WHERE exerciseLogId = :exerciseLogId ORDER BY setNumber ASC, id ASC")
    suspend fun getSetsForLog(exerciseLogId: Long): List<SetEntryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSetEntry(setEntry: SetEntryEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSetEntries(entries: List<SetEntryEntity>)

    @Update
    suspend fun updateSetEntry(setEntry: SetEntryEntity)

    @Delete
    suspend fun deleteSetEntry(setEntry: SetEntryEntity)

    @Query("DELETE FROM set_entries WHERE id = :id")
    suspend fun deleteSetEntryById(id: Long)

    /**
     * Ghost Mode: находит последний завершённый лог по конкретному упражнению из прошлых тренировок.
     */
    @Query(
        """
        SELECT el.* FROM exercise_logs el
        INNER JOIN workout_sessions ws ON el.sessionId = ws.id
        WHERE el.exerciseId = :exerciseId
          AND ws.finishedAt IS NOT NULL
          AND ws.id != :excludeSessionId
        ORDER BY el.recordedAt DESC, el.id DESC
        LIMIT 1
        """
    )
    suspend fun getPreviousCompletedLogForExercise(
        exerciseId: Long,
        excludeSessionId: Long
    ): ExerciseLogEntity?

    /**
     * Все завершённые подходы по упражнению из прошлых тренировок (для детектора NEW PR).
     */
    @Query(
        """
        SELECT se.* FROM set_entries se
        INNER JOIN exercise_logs el ON se.exerciseLogId = el.id
        INNER JOIN workout_sessions ws ON el.sessionId = ws.id
        WHERE el.exerciseId = :exerciseId
          AND ws.finishedAt IS NOT NULL
          AND ws.id != :excludeSessionId
          AND se.isCompleted = 1
        """
    )
    suspend fun getAllCompletedSetsForExerciseHistory(
        exerciseId: Long,
        excludeSessionId: Long
    ): List<SetEntryEntity>
}
