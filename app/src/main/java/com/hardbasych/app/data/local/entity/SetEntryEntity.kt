package com.hardbasych.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.hardbasych.app.domain.model.SetType

@Entity(
    tableName = "set_entries",
    foreignKeys = [
        ForeignKey(
            entity = ExerciseLogEntity::class,
            parentColumns = ["id"],
            childColumns = ["exerciseLogId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["exerciseLogId"])]
)
data class SetEntryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val exerciseLogId: Long,
    val setNumber: Int,
    val setType: SetType = SetType.NORMAL,
    val weight: Float? = null,
    val reps: Int? = null,
    val distance: Float? = null,
    val laps: Int? = null,
    val durationSec: Int? = null,
    val isCompleted: Boolean = false
)
