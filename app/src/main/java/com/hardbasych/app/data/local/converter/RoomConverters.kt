package com.hardbasych.app.data.local.converter

import androidx.room.TypeConverter
import com.hardbasych.app.domain.model.EquipmentType
import com.hardbasych.app.domain.model.MetricType
import com.hardbasych.app.domain.model.MuscleGroup
import com.hardbasych.app.domain.model.SetType

class RoomConverters {

    @TypeConverter
    fun fromMetricType(value: MetricType): String = value.name

    @TypeConverter
    fun toMetricType(value: String): MetricType =
        runCatching { MetricType.valueOf(value) }.getOrDefault(MetricType.WEIGHT_REPS)

    @TypeConverter
    fun fromSetType(value: SetType): String = value.name

    @TypeConverter
    fun toSetType(value: String): SetType =
        runCatching { SetType.valueOf(value) }.getOrDefault(SetType.NORMAL)

    @TypeConverter
    fun fromMuscleGroup(value: MuscleGroup): String = value.name

    @TypeConverter
    fun toMuscleGroup(value: String): MuscleGroup =
        runCatching { MuscleGroup.valueOf(value) }.getOrDefault(MuscleGroup.FULL_BODY)

    @TypeConverter
    fun fromEquipmentType(value: EquipmentType): String = value.name

    @TypeConverter
    fun toEquipmentType(value: String): EquipmentType =
        runCatching { EquipmentType.valueOf(value) }.getOrDefault(EquipmentType.OTHER)

    @TypeConverter
    fun fromMuscleGroupList(list: List<MuscleGroup>): String =
        list.joinToString(separator = "|") { it.name }

    @TypeConverter
    fun toMuscleGroupList(value: String): List<MuscleGroup> {
        if (value.isBlank()) return emptyList()
        return value.split("|").mapNotNull { token ->
            runCatching { MuscleGroup.valueOf(token.trim()) }.getOrNull()
        }
    }

    @TypeConverter
    fun fromStringList(list: List<String>): String =
        list.joinToString(separator = "|")

    @TypeConverter
    fun toStringList(value: String): List<String> {
        if (value.isBlank()) return emptyList()
        return value.split("|").map { it.trim() }.filter { it.isNotEmpty() }
    }
}
