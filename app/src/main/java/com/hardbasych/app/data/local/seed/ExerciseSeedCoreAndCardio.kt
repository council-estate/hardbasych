package com.hardbasych.app.data.local.seed

import com.hardbasych.app.data.local.entity.ExerciseEntity
import com.hardbasych.app.domain.model.EquipmentType
import com.hardbasych.app.domain.model.MetricType
import com.hardbasych.app.domain.model.MuscleGroup

internal object ExerciseSeedCoreAndCardio {

    fun exercises(): List<ExerciseEntity> = core() + cardioAndFunctional()

    private fun core(): List<ExerciseEntity> = listOf(
        ExerciseEntity(
            name = "Подъём ног к перекладине в висе",
            slangName = "Пресс на турнике",
            aliases = listOf("подъём ног", "hanging leg raise", "toes to bar", "нижний пресс"),
            description = "Сложное и эффективное упражнение на прямую мышцу живота и сгибатели бедра.",
            benefits = "Глубоко прорабатывает весь пресс и укрепляет силу хвата.",
            technique = "1. Погасите раскачку в висе.\n2. Подкручивайте таз вверх, поднимая ноги к перекладине, и плавно опускайте.",
            primaryMuscle = MuscleGroup.CORE,
            secondaryMuscles = listOf(MuscleGroup.FOREARMS),
            equipment = EquipmentType.PULL_UP_BAR,
            metricType = MetricType.REPS_ONLY
        ),
        ExerciseEntity(
            name = "Подъём коленей в упоре на локтях (Капитанский стул)",
            slangName = "Подъём коленей в упоре",
            aliases = listOf("captain chair knee raise", "пресс на брусьях"),
            description = "Подъёмы согнутых ног с фиксацией спины.",
            benefits = "Легко контролировать технику и подкручивать таз без усталости хвата.",
            technique = "1. Прижмите поясницу к спинке.\n2. Подтягивайте колени к груди, отрывая таз от подушки.",
            primaryMuscle = MuscleGroup.CORE,
            secondaryMuscles = emptyList(),
            equipment = EquipmentType.DIP_BARS,
            metricType = MetricType.REPS_ONLY
        ),
        ExerciseEntity(
            name = "Скручивания в верхнем блоке на коленях (Молитва)",
            slangName = "Молитва на пресс",
            aliases = listOf("cable crunch", "скручивания в блоке", "пресс с весом"),
            description = "Силовые скручивания с канатной рукоятью — легко прогрессировать рабочим весом.",
            benefits = "Строит рельефные и сильные кубики пресса за счёт реальной перегрузки.",
            technique = "1. Встаньте на колени, канат у головы.\n2. Скручивайте грудной отдел к коленям за счёт пресса, таз неподвижен.",
            primaryMuscle = MuscleGroup.CORE,
            secondaryMuscles = emptyList(),
            equipment = EquipmentType.CABLE,
            metricType = MetricType.WEIGHT_REPS
        ),
        ExerciseEntity(
            name = "Раскатка с гимнастическим роликом (Ab Wheel)",
            slangName = "Ролик на пресс",
            aliases = listOf("ab wheel rollout", "колесо на пресс"),
            description = "Мощное анти-разгибательное упражнение для всего кора.",
            benefits = "Одна из самых высоких активаций мышц живота и стабилизаторов корпуса.",
            technique = "1. Подкрутите таз, напрягите пресс.\n2. Раскатывайтесь вперёд без прогиба поясницы и вернитесь назад.",
            primaryMuscle = MuscleGroup.CORE,
            secondaryMuscles = listOf(MuscleGroup.BACK, MuscleGroup.SHOULDERS),
            equipment = EquipmentType.OTHER,
            metricType = MetricType.REPS_ONLY
        ),
        ExerciseEntity(
            name = "Скручивания лёжа на полу",
            slangName = "Скручивания",
            aliases = listOf("crunches", "пресс на полу"),
            description = "Базовые короткие скручивания корпуса лёжа на спине.",
            benefits = "Изолируют верхнюю часть прямой мышцы живота без нагрузки на поясницу.",
            technique = "1. Поясница прижата к полу, колени согнуты.\n2. На выдохе отрывайте лопатки от пола, не тяните шею руками.",
            primaryMuscle = MuscleGroup.CORE,
            secondaryMuscles = emptyList(),
            equipment = EquipmentType.NONE,
            metricType = MetricType.REPS_ONLY
        ),
        ExerciseEntity(
            name = "Скручивания на наклонной римской скамье",
            slangName = "Пресс на римской",
            aliases = listOf("decline sit ups", "римский стул пресс"),
            description = "Подъёмы корпуса под отрицательным углом (можно с блином у груди).",
            benefits = "Увеличивает амплитуду и сложность классических скручиваний.",
            technique = "1. Закрепите стопы, держите поясницу слегка округлой.\n2. Не бросайте спину полностью назад в нижней точке.",
            primaryMuscle = MuscleGroup.CORE,
            secondaryMuscles = emptyList(),
            equipment = EquipmentType.BODYWEIGHT,
            metricType = MetricType.REPS_ONLY
        ),
        ExerciseEntity(
            name = "Упражнение «Велосипед»",
            slangName = "Велосипед на пресс",
            aliases = listOf("bicycle crunch", "косые пресс"),
            description = "Перекрёстные скручивания локтя к противоположному колену.",
            benefits = "Одновременно грузит прямую и косые мышцы живота.",
            technique = "1. Поясница прижата к полу.\n2. Плавно тянитесь плечом (а не только локтем) к противоположному колену.",
            primaryMuscle = MuscleGroup.CORE,
            secondaryMuscles = emptyList(),
            equipment = EquipmentType.NONE,
            metricType = MetricType.REPS_ONLY
        ),
        ExerciseEntity(
            name = "Русский твист с весом",
            slangName = "Русский твист",
            aliases = listOf("russian twist", "скручивания с блином", "косые"),
            description = "Повороты корпуса сидя с гантелью, гирей или блином.",
            benefits = "Укрепляет косые мышцы и ротационную силу корпуса.",
            technique = "1. Отклоните корпус на 45°, спина прямая.\n2. Поворачивайте плечи и вес из стороны в сторону.",
            primaryMuscle = MuscleGroup.CORE,
            secondaryMuscles = emptyList(),
            equipment = EquipmentType.OTHER,
            metricType = MetricType.WEIGHT_REPS
        ),
        ExerciseEntity(
            name = "Дровосек в кроссовере (Woodchopper)",
            slangName = "Дровосек в блоке",
            aliases = listOf("cable woodchopper", "ротация кор"),
            description = "Диагональная тяга с вращением корпуса в кроссовере.",
            benefits = "Развивает мощную ротационную силу кора для единоборств и игровых видов.",
            technique = "1. Встаньте боком к блоку, руки почти прямые.\n2. Вращайте корпус по диагонали, удерживая таз стабильным.",
            primaryMuscle = MuscleGroup.CORE,
            secondaryMuscles = listOf(MuscleGroup.SHOULDERS),
            equipment = EquipmentType.CABLE,
            metricType = MetricType.WEIGHT_REPS
        ),
        ExerciseEntity(
            name = "Планка на предплечьях",
            slangName = "Планка",
            aliases = listOf("plank", "статика пресс", "кор"),
            description = "Изометрическое удержание ровного положения корпуса.",
            benefits = "Укрепляет глубокие мышцы кора, защищает поясницу и улучшает осанку.",
            technique = "1. Локти под плечами, таз подкручен.\n2. Дышите ровно и держите прямую линию без прогиба.",
            primaryMuscle = MuscleGroup.CORE,
            secondaryMuscles = listOf(MuscleGroup.SHOULDERS, MuscleGroup.GLUTES),
            equipment = EquipmentType.NONE,
            metricType = MetricType.TIME
        ),
        ExerciseEntity(
            name = "Боковая планка",
            slangName = "Боковая планка",
            aliases = listOf("side plank", "косые статика"),
            description = "Изометрическая планка на одном предплечье для косых мышц и квадратной мышцы поясницы.",
            benefits = "Укрепляет боковую стабильность позвоночника.",
            technique = "1. Локоть строго под плечом, тело в одной плоскости.\n2. Держите таз высоко, не проваливаясь к полу.",
            primaryMuscle = MuscleGroup.CORE,
            secondaryMuscles = listOf(MuscleGroup.SHOULDERS, MuscleGroup.GLUTES),
            equipment = EquipmentType.NONE,
            metricType = MetricType.TIME
        ),
        ExerciseEntity(
            name = "Упражнение «Мёртвый жук» (Dead Bug)",
            slangName = "Мёртвый жук",
            aliases = listOf("dead bug", "стабилизация кора"),
            description = "Контролируемое вытягивание противоположной руки и ноги лёжа на спине.",
            benefits = "Учит держать нейтральную поясницу при движении конечностей.",
            technique = "1. Плотно прижмите поясницу к полу.\n2. Медленно вытягивайте правую руку и левую ногу, не отрывая спину.",
            primaryMuscle = MuscleGroup.CORE,
            secondaryMuscles = emptyList(),
            equipment = EquipmentType.NONE,
            metricType = MetricType.REPS_ONLY
        )
    )

    private fun cardioAndFunctional(): List<ExerciseEntity> = listOf(
        ExerciseEntity(
            name = "Бег на беговой дорожке",
            slangName = "Дорожка",
            aliases = listOf("treadmill", "бег", "кардио бег", "пробежка"),
            description = "Классическая аэробная тренировка с точным контролем темпа и дистанции.",
            benefits = "Укрепляет сердце, повышает выносливость и ускоряет жиросжигание.",
            technique = "1. Корпус ровный, плечи расслаблены.\n2. Приземляйтесь мягко на среднюю часть стопы.",
            primaryMuscle = MuscleGroup.CARDIO,
            secondaryMuscles = listOf(MuscleGroup.QUADS, MuscleGroup.CALVES, MuscleGroup.GLUTES),
            equipment = EquipmentType.CARDIO_MACHINE,
            metricType = MetricType.DISTANCE_TIME
        ),
        ExerciseEntity(
            name = "Бег на улице",
            slangName = "Пробежка на улице",
            aliases = listOf("outdoor run", "кросс", "улица бег"),
            description = "Классический бег на открытом воздухе по маршруту.",
            benefits = "Естественная биомеханика, свежий воздух и максимальная выносливость.",
            technique = "1. Разминайте голеностопы перед стартом.\n2. Поддерживайте ровный каденс и спокойное дыхание.",
            primaryMuscle = MuscleGroup.CARDIO,
            secondaryMuscles = listOf(MuscleGroup.QUADS, MuscleGroup.HAMSTRINGS, MuscleGroup.CALVES),
            equipment = EquipmentType.NONE,
            metricType = MetricType.DISTANCE_TIME
        ),
        ExerciseEntity(
            name = "Бег по стадиону / кругам",
            slangName = "Круги на стадионе",
            aliases = listOf("круги", "стадион", "track run", "интервалы"),
            description = "Беговая тренировка с учётом количества пройденных кругов и общего времени.",
            benefits = "Удобно для интервальных забегов и контроля темпа по кругам.",
            technique = "1. Распределяйте темп равномерно.\n2. Контролируйте мягкую постановку стопы.",
            primaryMuscle = MuscleGroup.CARDIO,
            secondaryMuscles = listOf(MuscleGroup.QUADS, MuscleGroup.HAMSTRINGS, MuscleGroup.CALVES),
            equipment = EquipmentType.NONE,
            metricType = MetricType.LAPS_TIME
        ),
        ExerciseEntity(
            name = "Ходьба в горку на дорожке",
            slangName = "Ходьба в горку",
            aliases = listOf("incline walk", "дорожка наклон", "жиросжигание"),
            description = "Энергичная ходьба с наклоном полотна 8–15%.",
            benefits = "Сжигает калории почти как бег, но с нулевой ударной нагрузкой на колени и мощным включением ягодиц.",
            technique = "1. Не держитесь руками за поручни.\n2. Держите ровную осанку и стабильный шаг.",
            primaryMuscle = MuscleGroup.CARDIO,
            secondaryMuscles = listOf(MuscleGroup.GLUTES, MuscleGroup.CALVES),
            equipment = EquipmentType.CARDIO_MACHINE,
            metricType = MetricType.DISTANCE_TIME
        ),
        ExerciseEntity(
            name = "Эллиптический тренажёр (Орбитрек)",
            slangName = "Эллипс",
            aliases = listOf("elliptical", "орбитрек", "кардио без удара"),
            description = "Плавное безударное кардио с одновременной работой рук и ног.",
            benefits = "Идеально для суставов и длительных жиросжигающих сессий.",
            technique = "1. Плотно держите пятки на педалях.\n2. Активно подключайте верх тела через рукояти.",
            primaryMuscle = MuscleGroup.CARDIO,
            secondaryMuscles = listOf(MuscleGroup.QUADS, MuscleGroup.GLUTES),
            equipment = EquipmentType.CARDIO_MACHINE,
            metricType = MetricType.DISTANCE_TIME
        ),
        ExerciseEntity(
            name = "Велотренажёр",
            slangName = "Велик",
            aliases = listOf("stationary bike", "велосипед", "спиннинг"),
            description = "Кардио-тренировка на велотренажёре с регулировкой сопротивления.",
            benefits = "Бережёт суставы, укрепляет квадрицепсы и сердечно-сосудистую систему.",
            technique = "1. Отрегулируйте высоту сиденья так, чтобы нога внизу была слегка согнута.\n2. Поддерживайте ровный каденс 75–95 об/мин.",
            primaryMuscle = MuscleGroup.CARDIO,
            secondaryMuscles = listOf(MuscleGroup.QUADS, MuscleGroup.CALVES),
            equipment = EquipmentType.CARDIO_MACHINE,
            metricType = MetricType.DISTANCE_TIME
        ),
        ExerciseEntity(
            name = "Гребля на тренажёре (Concept2)",
            slangName = "Гребля",
            aliases = listOf("rowing", "гребной тренажёр", "концепт", "кардио спина"),
            description = "Комплексное кардио, задействующее более 80% мышц тела.",
            benefits = "Развивает выносливость, спину и ноги без ударной нагрузки.",
            technique = "1. Мощный толчок ногами → лёгкий наклон корпуса → тяга руками.\n2. Возврат в обратном порядке.",
            primaryMuscle = MuscleGroup.CARDIO,
            secondaryMuscles = listOf(MuscleGroup.BACK, MuscleGroup.QUADS, MuscleGroup.CORE),
            equipment = EquipmentType.CARDIO_MACHINE,
            metricType = MetricType.DISTANCE_TIME
        ),
        ExerciseEntity(
            name = "Лестница-степпер (StairMaster)",
            slangName = "Лестница",
            aliases = listOf("stairmaster", "степпер", "подъём по лестнице"),
            description = "Непрерывный подъём по движущейся лестнице.",
            benefits = "Мощнейшая кардио-нагрузка и проработка ягодиц и ног.",
            technique = "1. Ставьте всю стопу на ступеньку, не облокачиваясь на поручни.\n2. Держите ровный ритм.",
            primaryMuscle = MuscleGroup.CARDIO,
            secondaryMuscles = listOf(MuscleGroup.GLUTES, MuscleGroup.QUADS, MuscleGroup.CALVES),
            equipment = EquipmentType.CARDIO_MACHINE,
            metricType = MetricType.TIME
        ),
        ExerciseEntity(
            name = "Прыжки со скакалкой",
            slangName = "Скакалка",
            aliases = listOf("jump rope", "кардио скакалка", "прыжки"),
            description = "Высокоинтенсивное кардио на координацию и выносливость.",
            benefits = "Развивает икры, чувство ритма и быстро разгоняет пульс.",
            technique = "1. Вращайте скакалку кистями, локти у корпуса.\n2. Прыгайте невысоко на носках.",
            primaryMuscle = MuscleGroup.CARDIO,
            secondaryMuscles = listOf(MuscleGroup.CALVES, MuscleGroup.SHOULDERS),
            equipment = EquipmentType.OTHER,
            metricType = MetricType.TIME
        ),
        ExerciseEntity(
            name = "Плавание в бассейне",
            slangName = "Бассейн",
            aliases = listOf("swimming", "плавание", "дорожки бассейн"),
            description = "Аэробная тренировка в воде с учётом дистанции или бассейнов.",
            benefits = "Разгружает позвоночник, включает спину, плечи и дыхательную систему.",
            technique = "1. Следите за длинным скользящим гребком.\n2. Выдыхайте плавно в воду.",
            primaryMuscle = MuscleGroup.CARDIO,
            secondaryMuscles = listOf(MuscleGroup.BACK, MuscleGroup.SHOULDERS, MuscleGroup.CORE),
            equipment = EquipmentType.NONE,
            metricType = MetricType.LAPS_TIME
        ),
        ExerciseEntity(
            name = "Берпи",
            slangName = "Бёрпи",
            aliases = listOf("burpees", "выпрыгивания", "функционалка"),
            description = "Высокоинтенсивное взрывное упражнение на всё тело.",
            benefits = "Сжигает максимум калорий и развивает дыхательную выносливость.",
            technique = "1. Упор лёжа + отжимание → прыжком ноги к рукам → выпрыгивание вверх с хлопком.",
            primaryMuscle = MuscleGroup.FULL_BODY,
            secondaryMuscles = listOf(MuscleGroup.CARDIO, MuscleGroup.QUADS, MuscleGroup.CHEST),
            equipment = EquipmentType.BODYWEIGHT,
            metricType = MetricType.REPS_ONLY
        ),
        ExerciseEntity(
            name = "Трастеры со штангой или гантелями",
            slangName = "Трастеры",
            aliases = listOf("thrusters", "выбросы", "кроссфит база"),
            description = "Комбинация фронтального приседа и взрывного жима над головой.",
            benefits = "Одно из самых энергоёмких упражнений на взрывную силу всего тела.",
            technique = "1. Выполните глубокий фронтальный присед.\n2. Импульсом вставания вытолкните вес над головой.",
            primaryMuscle = MuscleGroup.FULL_BODY,
            secondaryMuscles = listOf(MuscleGroup.QUADS, MuscleGroup.SHOULDERS, MuscleGroup.GLUTES, MuscleGroup.CORE),
            equipment = EquipmentType.BARBELL,
            metricType = MetricType.WEIGHT_REPS
        ),
        ExerciseEntity(
            name = "Прыжки на тумбу (Box Jump)",
            slangName = "Запрыгивания на тумбу",
            aliases = listOf("box jump", "плиометрика", "взрывные ноги"),
            description = "Плиометрические запрыгивания двумя ногами на платформу.",
            benefits = "Развивает взрывную мощность ног и координацию.",
            technique = "1. Мягко приземляйтесь на всю стопу в полуприсед.\n2. Полностью выпрямитесь наверху и спокойно спуститесь шагом.",
            primaryMuscle = MuscleGroup.FULL_BODY,
            secondaryMuscles = listOf(MuscleGroup.QUADS, MuscleGroup.GLUTES, MuscleGroup.CALVES),
            equipment = EquipmentType.OTHER,
            metricType = MetricType.REPS_ONLY
        ),
        ExerciseEntity(
            name = "Удары канатами (Battle Ropes)",
            slangName = "Канаты",
            aliases = listOf("battle ropes", "волны канатами", "функционал верх"),
            description = "Высокоинтенсивные попеременные или синхронные волны тяжёлыми канатами.",
            benefits = "Взрывает выносливость плеч, рук, кора и пульс.",
            technique = "1. Слегка присядьте в атлетическую стойку, пресс напряжён.\n2. Создавайте мощные непрерывные волны до самой точки крепления.",
            primaryMuscle = MuscleGroup.CARDIO,
            secondaryMuscles = listOf(MuscleGroup.SHOULDERS, MuscleGroup.FOREARMS, MuscleGroup.CORE),
            equipment = EquipmentType.OTHER,
            metricType = MetricType.TIME
        ),
        ExerciseEntity(
            name = "Толчок гири длинным циклом",
            slangName = "Толчок гири",
            aliases = listOf("kettlebell clean and jerk", "гиря функционал"),
            description = "Классическое гиревое упражнение: заброс на грудь + толчок над головой.",
            benefits = "Развивает взрывную мощь, хват, плечи и выносливость всего тела.",
            technique = "1. Подрыв гири на грудь за счёт таза.\n2. Короткий подсед и мощный выталкивающий толчок вверх.",
            primaryMuscle = MuscleGroup.FULL_BODY,
            secondaryMuscles = listOf(MuscleGroup.SHOULDERS, MuscleGroup.QUADS, MuscleGroup.CORE, MuscleGroup.FOREARMS),
            equipment = EquipmentType.KETTLEBELL,
            metricType = MetricType.WEIGHT_REPS
        ),
        ExerciseEntity(
            name = "Турецкий подъём с гирей",
            slangName = "Турецкий подъём",
            aliases = listOf("turkish get up", "tgu", "стабилизация всего тела"),
            description = "Поэтапный подъём из положения лёжа в стойку с гирей на вытянутой руке.",
            benefits = "Укрепляет плечевые стабилизаторы, кор и мобильность всех суставов.",
            technique = "1. Постоянно держите взгляд на гире и прямую опорную руку.\n2. Поднимайтесь последовательно: локоть → ладонь → мост → колено → стойка.",
            primaryMuscle = MuscleGroup.FULL_BODY,
            secondaryMuscles = listOf(MuscleGroup.SHOULDERS, MuscleGroup.CORE, MuscleGroup.GLUTES),
            equipment = EquipmentType.KETTLEBELL,
            metricType = MetricType.WEIGHT_REPS
        )
    )
}
