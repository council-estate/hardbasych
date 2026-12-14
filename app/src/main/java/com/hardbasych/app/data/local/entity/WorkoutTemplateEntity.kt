package com.hardbasych.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "workout_templates",
    foreignKeys = [
        ForeignKey(
            entity = WorkoutPoolEntity::class,
            parentColumns = ["id"],
            childColumns = ["poolId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["poolId"])]
)
data class WorkoutTemplateEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val poolId: Long,
    val name: String,
    val notes: String = "",
    val lastPerformedAt: Long? = null
)
