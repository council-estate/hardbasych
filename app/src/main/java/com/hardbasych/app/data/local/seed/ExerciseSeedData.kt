package com.hardbasych.app.data.local.seed

import com.hardbasych.app.data.local.entity.ExerciseEntity
import com.hardbasych.app.domain.model.EquipmentType
import com.hardbasych.app.domain.model.MetricType
import com.hardbasych.app.domain.model.MuscleGroup

/**
 * Базовый набор упражнений для предзаполнения Room БД.
 * Структура разделена по категориям и готова к расширению до 300+ упражнений.
 */
object ExerciseSeedData {

    fun defaultExercises(): List<ExerciseEntity> = buildList {
        addAll(compoundExercises())
        addAll(calisthenicsExercises())
        addAll(machineAndIsolationExercises())
        addAll(cardioExercises())
    }

    private fun compoundExercises(): List<ExerciseEntity> = listOf(
        ExerciseEntity(
            name = "Жим штанги лёжа на горизонтальной скамье",
            slangName = "Жим на грудак",
            aliases = listOf("жим лёжа", "жим лежа", "горизонтальный жим", "bench press", "грудак"),
            description = "Классическое базовое многосуставное упражнение для развития грудных мышц, передних дельт и трицепсов.",
            benefits = "Максимально растит общую силу и массу верха тела, формирует мощную грудную клетку.",
            technique = "1. Ляг на скамью, сведи лопатки и плотно упрись стопами в пол.\n2. Возьми гриф чуть шире плеч.\n3. Подконтрольно опусти штангу к нижней части груди, держа локти под углом ~45°.\n4. Мощно выжми вверх без отрыва таза от скамьи.",
            primaryMuscle = MuscleGroup.CHEST,
            secondaryMuscles = listOf(MuscleGroup.TRICEPS, MuscleGroup.SHOULDERS),
            equipment = EquipmentType.BARBELL,
            metricType = MetricType.WEIGHT_REPS
        ),
        ExerciseEntity(
            name = "Приседания со штангой на спине",
            slangName = "Присед со штангой",
            aliases = listOf("присед", "приседания", "squat", "back squat", "ноги база"),
            description = "Главное базовое упражнение для развития силы и объёма ног и всего мышечного корсета.",
            benefits = "Мощно нагружает квадрицепсы, ягодицы и кор, стимулирует общий силовой прогресс.",
            technique = "1. Положи гриф на трапеции, напряги спину и сними штангу со стоек.\n2. Поставь стопы чуть шире плеч, носки слегка разверни наружу.\n3. На вдохе садись вниз, отводя таз назад, до параллели бёдер с полом или чуть ниже.\n4. На выдохе мощно встань, сохраняя нейтральную спину и колени по линии носков.",
            primaryMuscle = MuscleGroup.QUADS,
            secondaryMuscles = listOf(MuscleGroup.GLUTES, MuscleGroup.HAMSTRINGS, MuscleGroup.CORE),
            equipment = EquipmentType.BARBELL,
            metricType = MetricType.WEIGHT_REPS
        ),
        ExerciseEntity(
            name = "Становая тяга классическая",
            slangName = "Становая",
            aliases = listOf("тяга с пола", "deadlift", "классика", "спина база"),
            description = "Фундаментальное силовое упражнение с подъёмом штанги с пола за счёт разгибания ног и спины.",
            benefits = "Развивает всю заднюю цепь: разгибатели спины, ягодицы, бицепс бедра, трапеции и силу хвата.",
            technique = "1. Подойди к штанге так, чтобы гриф был над серединой стопы.\n2. Возьмись за гриф на ширине плеч, опусти таз и выпрями грудь.\n3. Напряги кор, выбери люфт грифа и мощно отрывай штангу ногами, ведя её вплотную к голеням.\n4. В верхней точке расправь плечи без переразгибания поясницы и подконтрольно верни гриф на пол.",
            primaryMuscle = MuscleGroup.BACK,
            secondaryMuscles = listOf(MuscleGroup.HAMSTRINGS, MuscleGroup.GLUTES, MuscleGroup.FOREARMS, MuscleGroup.CORE),
            equipment = EquipmentType.BARBELL,
            metricType = MetricType.WEIGHT_REPS
        ),
        ExerciseEntity(
            name = "Армейский жим штанги стоя",
            slangName = "Армейка",
            aliases = listOf("жим стоя", "жим над головой", "overhead press", "ohp", "дельты база"),
            description = "Базовый вертикальный жим штанги с груди вверх для развития плечевого пояса.",
            benefits = "Строит сильные передние и средние дельты, укрепляет трицепсы и мышцы-стабилизаторы кора.",
            technique = "1. Поставь ноги на ширине плеч, напряги ягодицы и пресс.\n2. Возьми штангу чуть шире плеч, локти слегка выведены вперёд.\n3. Выжми штангу строго вертикально над головой, слегка уводя подбородок назад.\n4. Опусти подконтрольно обратно на верх груди.",
            primaryMuscle = MuscleGroup.SHOULDERS,
            secondaryMuscles = listOf(MuscleGroup.TRICEPS, MuscleGroup.CORE),
            equipment = EquipmentType.BARBELL,
            metricType = MetricType.WEIGHT_REPS
        ),
        ExerciseEntity(
            name = "Тяга штанги в наклоне",
            slangName = "Тяга в наклоне к пузу",
            aliases = listOf("тяга штанги", "barbell row", "тяга к поясу", "широчайшие"),
            description = "Базовое горизонтальное тяговое упражнение для толщины и мощности спины.",
            benefits = "Прорабатывает широчайшие, ромбовидные, трапеции и задние дельты.",
            technique = "1. Возьми штангу хватом чуть шире плеч, наклони корпус примерно под 45° с ровной спиной.\n2. На выдохе потяни гриф к нижней части живота, сводя лопатки.\n3. Сделай короткую паузу в верхней точке и плавно опусти штангу вниз.",
            primaryMuscle = MuscleGroup.BACK,
            secondaryMuscles = listOf(MuscleGroup.BICEPS, MuscleGroup.FOREARMS, MuscleGroup.SHOULDERS),
            equipment = EquipmentType.BARBELL,
            metricType = MetricType.WEIGHT_REPS
        ),
        ExerciseEntity(
            name = "Румынская тяга со штангой",
            slangName = "Румынка",
            aliases = listOf("рдл", "rdl", "тяга на прямых ногах", "бицепс бедра"),
            description = "Акцентированная тяга для задней поверхности бедра и ягодиц с минимальным сгибанием коленей.",
            benefits = "Глубоко растягивает и укрепляет бицепс бедра и ягодичные, снижает риск травм задней цепи.",
            technique = "1. Возьми штангу и слегка согни колени (угол фиксирован).\n2. Отводи таз максимально назад, ведя гриф строго вдоль бёдер и голеней.\n3. Опускайся до сильного растяжения задней поверхности бедра при идеально прямой спине.\n4. Мощным движением таза вперёд вернись в исходное положение.",
            primaryMuscle = MuscleGroup.HAMSTRINGS,
            secondaryMuscles = listOf(MuscleGroup.GLUTES, MuscleGroup.BACK),
            equipment = EquipmentType.BARBELL,
            metricType = MetricType.WEIGHT_REPS
        ),
        ExerciseEntity(
            name = "Жим гантелей на наклонной скамье",
            slangName = "Жим на верх груди",
            aliases = listOf("наклонный жим", "incline dumbbell press", "верх грудака"),
            description = "Жим гантелей под углом 30° с акцентом на верхнюю (ключичную) часть грудных мышц.",
            benefits = "Увеличивает амплитуду по сравнению со штангой, выравнивает асимметрию и заполняет верх груди.",
            technique = "1. Установи скамью под углом ~30°, сведи лопатки и упрись стопами в пол.\n2. Опускай гантели к верху груди, держа локти под углом ~45° к корпусу.\n3. Выжимай вверх по лёгкой дуге, не сталкивая гантели друг с другом.",
            primaryMuscle = MuscleGroup.CHEST,
            secondaryMuscles = listOf(MuscleGroup.SHOULDERS, MuscleGroup.TRICEPS),
            equipment = EquipmentType.DUMBBELL,
            metricType = MetricType.WEIGHT_REPS
        ),
        ExerciseEntity(
            name = "Болгарские сплит-приседания с гантелями",
            slangName = "Болгарские выпады",
            aliases = listOf("болгары", "сплит присед", "bulgarian split squat", "выпады"),
            description = "Одноногий присед с задней ногой на скамье для взрывной проработки ног и ягодиц.",
            benefits = "Убирает дисбаланс между ногами, мощно нагружает квадрицепсы и ягодицы без лишней нагрузки на поясницу.",
            technique = "1. Положи подъём задней стопы на скамью, переднюю ногу выстави вперёд.\n2. Опускайся вертикально вниз до глубокого сгибания переднего колена.\n3. Отталкивайся всей стопой передней ноги и возвращайся вверх.",
            primaryMuscle = MuscleGroup.QUADS,
            secondaryMuscles = listOf(MuscleGroup.GLUTES, MuscleGroup.HAMSTRINGS, MuscleGroup.CORE),
            equipment = EquipmentType.DUMBBELL,
            metricType = MetricType.WEIGHT_REPS
        ),
        ExerciseEntity(
            name = "Ягодичный мост со штангой",
            slangName = "Хип-траст",
            aliases = listOf("hip thrust", "мостик", "ягодицы штанга"),
            description = "Целевое силовое упражнение для максимальной активации больших ягодичных мышц.",
            benefits = "Позволяет работать с большими весами безопасно для спины и эффективно развивает силу таза.",
            technique = "1. Упрись лопатками в край скамьи, положи штангу с валиком на сгиб бёдер.\n2. Подними таз вверх до прямой линии от плеч до коленей, голени вертикальны.\n3. Задержись в пиковом сокращении на 1 секунду и плавно опусти таз.",
            primaryMuscle = MuscleGroup.GLUTES,
            secondaryMuscles = listOf(MuscleGroup.HAMSTRINGS, MuscleGroup.CORE),
            equipment = EquipmentType.BARBELL,
            metricType = MetricType.WEIGHT_REPS
        ),
        ExerciseEntity(
            name = "Махи гирей двумя руками",
            slangName = "Свинги с гирей",
            aliases = listOf("kettlebell swing", "мах гирей", "взрывная задняя цепь"),
            description = "Динамическое баллистическое упражнение для взрывной силы таза и выносливости.",
            benefits = "Развивает ягодицы, бицепс бедра, хват и отлично разгоняет пульс.",
            technique = "1. Поставь ноги шире плеч, слегка согни колени и отводи таз назад с прямой спиной.\n2. Резким разгибанием таза вытолкни гирю до уровня груди — руки работают лишь как канаты.\n3. Позволь гире свободно вернуться между ног и сразу повтори импульс.",
            primaryMuscle = MuscleGroup.GLUTES,
            secondaryMuscles = listOf(MuscleGroup.HAMSTRINGS, MuscleGroup.BACK, MuscleGroup.CORE),
            equipment = EquipmentType.KETTLEBELL,
            metricType = MetricType.WEIGHT_REPS
        )
    )

    private fun calisthenicsExercises(): List<ExerciseEntity> = listOf(
        ExerciseEntity(
            name = "Подтягивания классическим хватом",
            slangName = "Турник широкий",
            aliases = listOf("подтягивания", "pull ups", "турник", "широчайшие вес тела"),
            description = "Базовое вертикальное тяговое упражнение с весом собственного тела.",
            benefits = "Формирует V-образную ширину спины, укрепляет бицепсы, предплечья и плечевой пояс.",
            technique = "1. Возьмись за перекладину прямым хватом чуть шире плеч.\n2. Сделай активный вис: опусти плечи вниз и сведи лопатки.\n3. Подтянись грудью к перекладине без рывков ногами и плавно опустись в полную амплитуду.",
            primaryMuscle = MuscleGroup.BACK,
            secondaryMuscles = listOf(MuscleGroup.BICEPS, MuscleGroup.FOREARMS, MuscleGroup.CORE),
            equipment = EquipmentType.PULL_UP_BAR,
            metricType = MetricType.REPS_ONLY
        ),
        ExerciseEntity(
            name = "Отжимания на брусьях",
            slangName = "Брусья",
            aliases = listOf("dips", "отжимания брусья", "трицепс грудь"),
            description = "Мощное базовое жимовое упражнение на брусьях для груди, трицепсов и передних дельт.",
            benefits = "Отлично растит силу жима и массу рук; легко прогрессировать с дополнительным весом.",
            technique = "1. Займи упор на прямых руках, корпус слегка наклонён вперёд.\n2. Плавно опускайся вниз, сгибая локти примерно до 90° без провала плеч.\n3. Мощно выжми себя обратно вверх.",
            primaryMuscle = MuscleGroup.TRICEPS,
            secondaryMuscles = listOf(MuscleGroup.CHEST, MuscleGroup.SHOULDERS),
            equipment = EquipmentType.DIP_BARS,
            metricType = MetricType.REPS_ONLY
        ),
        ExerciseEntity(
            name = "Отжимания от пола",
            slangName = "Отжимания",
            aliases = listOf("push ups", "отжимания классика", "упор лёжа"),
            description = "Универсальное упражнение для груди, трицепсов и кора, доступное в любых условиях.",
            benefits = "Укрепляет плечевые стабилизаторы, пресс и выносливость верха тела.",
            technique = "1. Прими упор лёжа, тело вытянуто в одну прямую линию.\n2. Опустись почти до касания пола грудью, локти под 45° к корпусу.\n3. Вытолкни себя вверх до полного выпрямления рук.",
            primaryMuscle = MuscleGroup.CHEST,
            secondaryMuscles = listOf(MuscleGroup.TRICEPS, MuscleGroup.SHOULDERS, MuscleGroup.CORE),
            equipment = EquipmentType.BODYWEIGHT,
            metricType = MetricType.REPS_ONLY
        ),
        ExerciseEntity(
            name = "Подъём ног к перекладине в висе",
            slangName = "Пресс на турнике",
            aliases = listOf("подъём ног", "hanging leg raise", "toes to bar", "нижний пресс"),
            description = "Сложное и эффективное упражнение на прямую мышцу живота и сгибатели бедра.",
            benefits = "Глубоко прорабатывает весь пресс и дополнительно укрепляет силу хвата.",
            technique = "1. Повисни на перекладине, погаси раскачку.\n2. На выдохе подкручивай таз вверх и поднимай прямые или слегка согнутые ноги к турнику.\n3. Медленно и без рывков опускай ноги обратно.",
            primaryMuscle = MuscleGroup.CORE,
            secondaryMuscles = listOf(MuscleGroup.FOREARMS),
            equipment = EquipmentType.PULL_UP_BAR,
            metricType = MetricType.REPS_ONLY
        ),
        ExerciseEntity(
            name = "Планка на предплечьях",
            slangName = "Планка",
            aliases = listOf("plank", "статика пресс", "кор"),
            description = "Изометрическое упражнение на удержание ровного положения корпуса.",
            benefits = "Укрепляет глубокие мышцы кора, защищает поясницу и улучшает осанку.",
            technique = "1. Упрись локтями строго под плечами, носки на полу.\n2. Подкрути таз, напряги пресс и ягодицы.\n3. Дыши ровно и удерживай прямую линию тела без прогиба в пояснице.",
            primaryMuscle = MuscleGroup.CORE,
            secondaryMuscles = listOf(MuscleGroup.SHOULDERS, MuscleGroup.GLUTES),
            equipment = EquipmentType.NONE,
            metricType = MetricType.TIME
        ),
        ExerciseEntity(
            name = "Берпи",
            slangName = "Бёрпи",
            aliases = listOf("burpees", "выпрыгивания", "функционалка"),
            description = "Высокоинтенсивное взрывное упражнение на всё тело и общую выносливость.",
            benefits = "Сжигает максимум калорий, развивает взрывную силу и дыхательную выносливость.",
            technique = "1. Из стойки присядь, поставь ладони на пол и прыжком выйди в упор лёжа.\n2. Сделай отжимание (или коснись грудью пола).\n3. Прыжком подтяни ноги к рукам и выпрыгни вверх с хлопком над головой.",
            primaryMuscle = MuscleGroup.FULL_BODY,
            secondaryMuscles = listOf(MuscleGroup.CARDIO, MuscleGroup.QUADS, MuscleGroup.CHEST),
            equipment = EquipmentType.BODYWEIGHT,
            metricType = MetricType.REPS_ONLY
        )
    )

    private fun machineAndIsolationExercises(): List<ExerciseEntity> = listOf(
        ExerciseEntity(
            name = "Тяга верхнего блока к груди",
            slangName = "Верхний блок на спину",
            aliases = listOf("lat pulldown", "вертикальная тяга", "широчайшие блок"),
            description = "Тренажёрный аналог подтягиваний с точной дозировкой рабочего веса.",
            benefits = "Изолированно развивает широчайшие мышцы спины и подходит для любого уровня подготовки.",
            technique = "1. Зафиксируй колени под валиками, возьми рукоять широким хватом.\n2. Слегка отклони корпус назад и потяни рукоять к верху груди, ведя локти вниз.\n3. Плавно верни рукоять вверх с растяжением спины.",
            primaryMuscle = MuscleGroup.BACK,
            secondaryMuscles = listOf(MuscleGroup.BICEPS, MuscleGroup.FOREARMS),
            equipment = EquipmentType.CABLE,
            metricType = MetricType.WEIGHT_REPS
        ),
        ExerciseEntity(
            name = "Тяга горизонтального блока к поясу",
            slangName = "Гребля в блоке",
            aliases = listOf("seated cable row", "нижний блок", "тяга сидя"),
            description = "Горизонтальная тяга сидя для проработки середины спины и широчайших.",
            benefits = "Снимает осевую нагрузку с поясницы и позволяет чётко чувствовать сведение лопаток.",
            technique = "1. Упрись стопами в платформу, колени слегка согнуты, спина ровная.\n2. Потяни рукоять к нижней части живота, сводя лопатки назад.\n3. Без раскачки корпуса плавно отпусти вес вперёд.",
            primaryMuscle = MuscleGroup.BACK,
            secondaryMuscles = listOf(MuscleGroup.BICEPS, MuscleGroup.SHOULDERS),
            equipment = EquipmentType.CABLE,
            metricType = MetricType.WEIGHT_REPS
        ),
        ExerciseEntity(
            name = "Жим ногами в тренажёре",
            slangName = "Жим ногами",
            aliases = listOf("leg press", "платформа ноги", "квадры тренажёр"),
            description = "Тяжёлое базовое упражнение для ног в наклонной платформе.",
            benefits = "Позволяет безопасно работать с большими весами без нагрузки на позвоночник.",
            technique = "1. Плотно прижми поясницу и таз к спинке, поставь стопы на ширине плеч.\n2. Опускай платформу до угла ~90° в коленях, не отрывая таз от сиденья.\n3. Выжми платформу вверх, оставляя колени слегка мягкими в верхней точке.",
            primaryMuscle = MuscleGroup.QUADS,
            secondaryMuscles = listOf(MuscleGroup.GLUTES, MuscleGroup.HAMSTRINGS),
            equipment = EquipmentType.MACHINE,
            metricType = MetricType.WEIGHT_REPS
        ),
        ExerciseEntity(
            name = "Разгибания ног сидя в тренажёре",
            slangName = "Разгибания на квадры",
            aliases = listOf("leg extension", "квадрицепс изоляция"),
            description = "Изолированное упражнение для прицельной проработки передней поверхности бедра.",
            benefits = "Детализирует рельеф квадрицепсов и отлично подходит как для разминки, так и для добивки.",
            technique = "1. Настрой спинку и валик на нижнюю часть голени.\n2. Плавно разогни ноги до пикового сокращения квадрицепсов.\n3. Задержись на секунду и медленно опусти вес вниз.",
            primaryMuscle = MuscleGroup.QUADS,
            secondaryMuscles = emptyList(),
            equipment = EquipmentType.MACHINE,
            metricType = MetricType.WEIGHT_REPS
        ),
        ExerciseEntity(
            name = "Сгибания ног лёжа в тренажёре",
            slangName = "Сгибания на бицепс бедра",
            aliases = listOf("leg curl", "задняя поверхность бедра"),
            description = "Изолированная проработка бицепса бедра в тренажёре лёжа.",
            benefits = "Укрепляет коленный сустав и сбалансированно развивает заднюю поверхность бедра.",
            technique = "1. Ляг на скамью, плотно прижми таз, валик расположи над пятками.\n2. Сгибай ноги к ягодицам без отрыва таза от скамьи.\n3. Подконтрольно опусти ноги почти до полного выпрямления.",
            primaryMuscle = MuscleGroup.HAMSTRINGS,
            secondaryMuscles = listOf(MuscleGroup.CALVES),
            equipment = EquipmentType.MACHINE,
            metricType = MetricType.WEIGHT_REPS
        ),
        ExerciseEntity(
            name = "Подъём штанги на бицепс стоя",
            slangName = "Бицуха со штангой",
            aliases = listOf("barbell curl", "пшнб", "бицепс стоя"),
            description = "Классическое упражнение для массы и силы двуглавых мышц плеча.",
            benefits = "Позволяет прогрессировать рабочий вес на бицепс максимально эффективно.",
            technique = "1. Возьми прямой или EZ-гриф нижним хватом на ширине плеч.\n2. Прижми локти к корпусу и на выдохе подними штангу без раскачки спиной.\n3. Медленно опусти гриф вниз почти до полного разгибания.",
            primaryMuscle = MuscleGroup.BICEPS,
            secondaryMuscles = listOf(MuscleGroup.FOREARMS),
            equipment = EquipmentType.BARBELL,
            metricType = MetricType.WEIGHT_REPS
        ),
        ExerciseEntity(
            name = "Сгибания рук на скамье Скотта",
            slangName = "Бицуха на Скотте",
            aliases = listOf("preacher curl", "скамья скотта", "бицепс изоляция"),
            description = "Строгая изоляция бицепса с фиксацией плеч на наклонной подушке.",
            benefits = "Полностью исключает читинг корпусом и акцентированно нагружает нижнюю часть бицепса.",
            technique = "1. Плотно прижми заднюю поверхность плеч к подушке скамьи Скотта.\n2. Подними EZ-гриф или гантели до пикового сокращения бицепса.\n3. Плавно опускай вниз, не «бросая» вес в нижней точке.",
            primaryMuscle = MuscleGroup.BICEPS,
            secondaryMuscles = listOf(MuscleGroup.FOREARMS),
            equipment = EquipmentType.BARBELL,
            metricType = MetricType.WEIGHT_REPS
        ),
        ExerciseEntity(
            name = "Сгибания рук «Молот» с гантелями",
            slangName = "Молотки",
            aliases = listOf("hammer curl", "брахиалис", "предплечья бицепс"),
            description = "Сгибания с нейтральным хватом для бицепса, брахиалиса и плечелучевой мышцы.",
            benefits = "Добавляет визуальную толщину рукам и мощно укрепляет предплечья.",
            technique = "1. Держи гантели по бокам ладонями друг к другу.\n2. Сгибай руки поочерёдно или одновременно, фиксируя локти у корпуса.\n3. Плавно опускай гантели вниз.",
            primaryMuscle = MuscleGroup.BICEPS,
            secondaryMuscles = listOf(MuscleGroup.FOREARMS),
            equipment = EquipmentType.DUMBBELL,
            metricType = MetricType.WEIGHT_REPS
        ),
        ExerciseEntity(
            name = "Разгибания рук на трицепс в верхнем блоке",
            slangName = "Триц с канатом",
            aliases = listOf("tricep pushdown", "канат трицепс", "блок трицепс"),
            description = "Изолированное упражнение на трицепс с канатной или прямой рукоятью.",
            benefits = "Безопасно для локтей, даёт мощный пампинг и чёткое чувство работы трицепса.",
            technique = "1. Прижми локти к бокам и слегка наклони корпус вперёд.\n2. Разогни руки вниз, разводя концы каната в нижней точке.\n3. Медленно верни рукоять вверх до угла ~90° в локтях.",
            primaryMuscle = MuscleGroup.TRICEPS,
            secondaryMuscles = emptyList(),
            equipment = EquipmentType.CABLE,
            metricType = MetricType.WEIGHT_REPS
        ),
        ExerciseEntity(
            name = "Махи гантелями в стороны стоя",
            slangName = "Махи на среднюю дельту",
            aliases = listOf("lateral raise", "разводка на плечи", "дельты в стороны"),
            description = "Главное упражнение для визуальной ширины плеч и проработки среднего пучка дельт.",
            benefits = "Формирует округлые широкие плечи без перегрузки суставов.",
            technique = "1. Возьми гантели, слегка согни локти и немного наклони корпус вперёд.\n2. Поднимай руки через стороны до уровня плеч, ведя движение локтями.\n3. Плавно опускай гантели вниз, сохраняя напряжение.",
            primaryMuscle = MuscleGroup.SHOULDERS,
            secondaryMuscles = emptyList(),
            equipment = EquipmentType.DUMBBELL,
            metricType = MetricType.WEIGHT_REPS
        ),
        ExerciseEntity(
            name = "Тяга каната к лицу в верхнем блоке",
            slangName = "Фейспул",
            aliases = listOf("face pull", "задние дельты", "здоровье плеч"),
            description = "Упражнение для задних дельт, трапеций и наружных вращателей плеча.",
            benefits = "Исправляет сутулость, защищает плечевые суставы в жимах и строит заднюю дельту.",
            technique = "1. Установи блок на уровне лица, возьми канат нейтральным хватом.\n2. Тяни рукоять ко лбу, разводя кисти в стороны и сводя лопатки.\n3. Задержись на секунду и плавно верни вес обратно.",
            primaryMuscle = MuscleGroup.SHOULDERS,
            secondaryMuscles = listOf(MuscleGroup.BACK),
            equipment = EquipmentType.CABLE,
            metricType = MetricType.WEIGHT_REPS
        ),
        ExerciseEntity(
            name = "Сведение рук в кроссовере",
            slangName = "Кроссовер на грудак",
            aliases = listOf("cable fly", "сведения", "бабочка", "грудь изоляция"),
            description = "Изолированное сведение рук в блоках с постоянным натяжением грудных мышц.",
            benefits = "Максимально растягивает и прожимает грудь в финальной точке движения.",
            technique = "1. Сделай шаг вперёд из рамы кроссовера, корпус чуть наклонён, локти мягкие.\n2. По широкой дуге сведи кисти перед грудью и прожми грудные.\n3. Подконтрольно разведи руки до приятного растяжения.",
            primaryMuscle = MuscleGroup.CHEST,
            secondaryMuscles = listOf(MuscleGroup.SHOULDERS),
            equipment = EquipmentType.CABLE,
            metricType = MetricType.WEIGHT_REPS
        ),
        ExerciseEntity(
            name = "Подъёмы на носки стоя",
            slangName = "Икры стоя",
            aliases = listOf("standing calf raise", "голень", "икроножные"),
            description = "Базовое упражнение для развития икроножных мышц.",
            benefits = "Укрепляет голеностоп и придаёт рельеф нижней части ног.",
            technique = "1. Встань передней частью стоп на платформу, пятки свободно опущены вниз.\n2. Поднимись максимально высоко на носки и задержись на секунду.\n3. Плавно опусти пятки ниже уровня платформы для полного растяжения.",
            primaryMuscle = MuscleGroup.CALVES,
            secondaryMuscles = emptyList(),
            equipment = EquipmentType.MACHINE,
            metricType = MetricType.WEIGHT_REPS
        )
    )

    private fun cardioExercises(): List<ExerciseEntity> = listOf(
        ExerciseEntity(
            name = "Бег на беговой дорожке",
            slangName = "Дорожка",
            aliases = listOf("treadmill", "бег", "кардио бег", "пробежка"),
            description = "Классическая аэробная тренировка с точным контролем темпа и дистанции.",
            benefits = "Укрепляет сердечно-сосудистую систему, повышает выносливость и ускоряет жиросжигание.",
            technique = "1. Держи корпус ровно, плечи расслаблены, взгляд направлен вперёд.\n2. Приземляйся мягко на среднюю часть стопы под центром тяжести.\n3. Поддерживай ровное ритмичное дыхание.",
            primaryMuscle = MuscleGroup.CARDIO,
            secondaryMuscles = listOf(MuscleGroup.QUADS, MuscleGroup.CALVES, MuscleGroup.GLUTES),
            equipment = EquipmentType.CARDIO_MACHINE,
            metricType = MetricType.DISTANCE_TIME
        ),
        ExerciseEntity(
            name = "Гребля на тренажёре (Concept2)",
            slangName = "Гребля",
            aliases = listOf("rowing", "гребной тренажёр", "концепт", "кардио спина"),
            description = "Комплексное кардио, задействующее более 80% мышц тела.",
            benefits = "Развивает выносливость, спину и ноги практически без ударной нагрузки на суставы.",
            technique = "1. Сначала мощно оттолкнись ногами, затем слегка отклони корпус и дотяни рукоять к низу груди.\n2. Возврат выполняй в обратном порядке: руки → корпус → сгибание коленей.\n3. Поддерживай ровный темп гребков.",
            primaryMuscle = MuscleGroup.CARDIO,
            secondaryMuscles = listOf(MuscleGroup.BACK, MuscleGroup.QUADS, MuscleGroup.CORE),
            equipment = EquipmentType.CARDIO_MACHINE,
            metricType = MetricType.DISTANCE_TIME
        ),
        ExerciseEntity(
            name = "Бег по стадиону / кругам",
            slangName = "Круги на стадионе",
            aliases = listOf("круги", "стадион", "track run", "интервалы"),
            description = "Беговая тренировка с учётом количества пройденных кругов и общего времени.",
            benefits = "Удобно для интервальных забегов, темповых тренировок и контроля прогресса по кругам.",
            technique = "1. Разомни голеностопы и колени перед стартом.\n2. Распределяй темп равномерно на все круги.\n3. Следи за мягкой постановкой стопы и свободным движением рук.",
            primaryMuscle = MuscleGroup.CARDIO,
            secondaryMuscles = listOf(MuscleGroup.QUADS, MuscleGroup.HAMSTRINGS, MuscleGroup.CALVES),
            equipment = EquipmentType.NONE,
            metricType = MetricType.LAPS_TIME
        ),
        ExerciseEntity(
            name = "Прыжки со скакалкой",
            slangName = "Скакалка",
            aliases = listOf("jump rope", "кардио скакалка", "прыжки"),
            description = "Компактное высокоинтенсивное кардио на координацию и выносливость.",
            benefits = "Развивает икры, чувство ритма, быстро разгоняет пульс и отлично работает в разминке.",
            technique = "1. Вращай скакалку кистями, держа локти близко к корпусу.\n2. Прыгай невысоко (2–3 см от пола) и мягко приземляйся на носки.\n3. Держи спину ровно и не задерживай дыхание.",
            primaryMuscle = MuscleGroup.CARDIO,
            secondaryMuscles = listOf(MuscleGroup.CALVES, MuscleGroup.SHOULDERS),
            equipment = EquipmentType.OTHER,
            metricType = MetricType.TIME
        )
    )
}
