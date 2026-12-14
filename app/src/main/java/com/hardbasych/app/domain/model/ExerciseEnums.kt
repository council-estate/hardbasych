package com.hardbasych.app.domain.model

enum class MetricType(val labelRu: String, val shortLabelRu: String) {
    WEIGHT_REPS("Вес × Повторы", "Вес/повт."),
    REPS_ONLY("Только повторы", "Повторы"),
    TIME("Время (статика)", "Время"),
    DISTANCE_TIME("Дистанция + Время", "Дист./время"),
    LAPS_TIME("Круги + Время", "Круги/время"),
    CUSTOM("Своя метрика", "Своя")
}

enum class SetType(val labelRu: String) {
    WARMUP("Разминочный"),
    NORMAL("Рабочий"),
    DROP("Дроп-сет"),
    FAILURE("В отказ")
}

enum class MuscleGroup(val labelRu: String) {
    CHEST("Грудь"),
    BACK("Спина"),
    SHOULDERS("Плечи"),
    BICEPS("Бицепс"),
    TRICEPS("Трицепс"),
    FOREARMS("Предплечья"),
    QUADS("Квадрицепсы"),
    HAMSTRINGS("Бицепс бедра"),
    GLUTES("Ягодицы"),
    CALVES("Икры"),
    CORE("Пресс и кор"),
    CARDIO("Кардио / ССС"),
    FULL_BODY("Всё тело")
}

enum class EquipmentType(val labelRu: String) {
    BARBELL("Штанга"),
    DUMBBELL("Гантели"),
    CABLE("Блок / Кроссовер"),
    MACHINE("Тренажёр"),
    BODYWEIGHT("Свой вес"),
    KETTLEBELL("Гиря"),
    PULL_UP_BAR("Турник"),
    DIP_BARS("Брусья"),
    BAND("Резинка"),
    CARDIO_MACHINE("Кардиотренажёр"),
    NONE("Без инвентаря"),
    OTHER("Другое")
}
