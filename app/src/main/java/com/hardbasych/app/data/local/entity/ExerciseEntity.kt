package com.hardbasych.app.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.hardbasych.app.domain.model.EquipmentType
import com.hardbasych.app.domain.model.MetricType
import com.hardbasych.app.domain.model.MuscleGroup

@Entity(
    tableName = "exercises",
    indices = [
        Index(value = ["primaryMuscle"]),
        Index(value = ["equipment"]),
        Index(value = ["name"])
    ]
)
data class ExerciseEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val name: String,
    val slangName: String,
    val aliases: List<String> = emptyList(),
    val description: String = "",
    val benefits: String = "",
    val technique: String = "",
    val primaryMuscle: MuscleGroup,
    val secondaryMuscles: List<MuscleGroup> = emptyList(),
    val equipment: EquipmentType,
    val metricType: MetricType = MetricType.WEIGHT_REPS,
    val customUnitName: String? = null,
    val illustrationRes: String? = null,
    val isCustom: Boolean = false
)
