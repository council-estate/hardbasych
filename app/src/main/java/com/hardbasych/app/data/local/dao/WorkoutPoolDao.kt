package com.hardbasych.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.hardbasych.app.data.local.entity.WorkoutPoolEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkoutPoolDao {

    @Query("SELECT * FROM workout_pools ORDER BY sortOrder ASC, id ASC")
    fun observeAll(): Flow<List<WorkoutPoolEntity>>

    @Query("SELECT * FROM workout_pools WHERE id = :id")
    fun observeById(id: Long): Flow<WorkoutPoolEntity?>

    @Query("SELECT * FROM workout_pools WHERE id = :id")
    suspend fun getById(id: Long): WorkoutPoolEntity?

    @Query("SELECT COUNT(*) FROM workout_pools")
    suspend fun count(): Int

    @Query("SELECT COALESCE(MAX(sortOrder), -1) FROM workout_pools")
    suspend fun maxSortOrder(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(pool: WorkoutPoolEntity): Long

    @Update
    suspend fun update(pool: WorkoutPoolEntity)

    @Delete
    suspend fun delete(pool: WorkoutPoolEntity)

    @Query("DELETE FROM workout_pools WHERE id = :id")
    suspend fun deleteById(id: Long)
}
