package com.vet.histology.data.model

/**
 * Рецепт алхимии.
 * Поддерживает 2–4 ингредиента (tier = ingredients.size).
 * ingredient1/ingredient2 оставлены для совместимости со старым кодом.
 */
data class CraftRecipe(
    val id: String,
    val ingredient1: String,
    val ingredient2: String,
    val result: String,
    val requiredAchievement: String? = null,
    val isMultiIngredient: Boolean = false,
    val ingredients: List<String> = listOf(ingredient1, ingredient2).filter { it.isNotBlank() },
    val partType: String? = null,
    val rarity: Int = 0,
    val requiredSlide: String? = null,
    val isDeadEnd: Boolean = false
) {
    /** Тир сложности = число ингредиентов (2–4) */
    val tier: Int get() = ingredients.size

    fun isAvailable(availableItems: Set<String>): Boolean =
        availableItems.containsAll(ingredients)
}

object CraftConstants {
    // ===== КОМПОНЕНТЫ (48) =====
    const val COMPONENT_EPITHELIUM = "epithelium"
    const val COMPONENT_CONNECTIVE = "connective_tissue"
    const val COMPONENT_MUSCLE = "muscle"
    const val COMPONENT_BONE = "bone"
    const val COMPONENT_NEURAL = "neural_tissue"
    const val COMPONENT_BLOOD = "blood"
    const val COMPONENT_BLOOD_VESSEL = "blood_vessel"
    const val COMPONENT_LIGHT_SENSOR = "light_sensor"
    const val COMPONENT_MITOCHONDRIA = "mitochondria"
    const val COMPONENT_GOLGI = "golgi_apparatus"
    const val COMPONENT_CENTROSOME = "centrosome"
    const val COMPONENT_GLYCOGEN = "glycogen"
    const val COMPONENT_CHROMOSOME = "chromosome"
    const val COMPONENT_RIBOSOME = "ribosome"
    const val COMPONENT_LYSOSOME = "lysosome"
    const val COMPONENT_NUCLEUS = "nucleus"
    const val COMPONENT_OVUM = "ovum"
    const val COMPONENT_SPERM = "sperm_cell"
    const val COMPONENT_BLASTOMERE = "blastomere"
    const val COMPONENT_ECTODERM = "ectoderm"
    const val COMPONENT_MESODERM = "mesoderm"
    const val COMPONENT_ENDODERM = "endoderm"
    const val COMPONENT_NOTOCHORD = "notochord"
    const val COMPONENT_SOMITE = "somite"
    const val COMPONENT_NEURAL_TUBE = "neural_tube"
    const val COMPONENT_AMNION = "amnion"
    const val COMPONENT_CHORION = "chorion"
    const val COMPONENT_ALLANTOIS = "allantois"
    const val COMPONENT_RETICULAR = "reticular_fiber"
    const val COMPONENT_COLLAGEN = "collagen_fiber"
    const val COMPONENT_ELASTIC = "elastic_fiber"
    const val COMPONENT_ADIPOCYTE = "adipocyte"
    const val COMPONENT_CHONDROCYTE = "chondrocyte"
    const val COMPONENT_OSTEOCYTE = "osteocyte"
    const val COMPONENT_OSTEON = "osteon"
    const val COMPONENT_CARDIOMYOCYTE = "cardiomyocyte"
    const val COMPONENT_SARCOMERE = "sarcomere"
    const val COMPONENT_NEURON = "neuron"
    const val COMPONENT_MYELIN = "myelin"
    const val COMPONENT_GLIAL = "glial_cell"
    const val COMPONENT_ERYTHROCYTE = "erythrocyte"
    const val COMPONENT_LEUKOCYTE = "leukocyte"
    const val COMPONENT_LYMPHOCYTE = "lymphocyte"
    const val COMPONENT_MEGAKARYOCYTE = "megakaryocyte"
    const val COMPONENT_CAPILLARY = "capillary"
    const val COMPONENT_FOLLICLE = "follicle"
    const val COMPONENT_ALVEOLUS = "alveolus"
    const val COMPONENT_VILLUS = "villus"

    // ===== РЕЗУЛЬТАТЫ (49) =====
    const val RESULT_SKIN = "skin"
    const val RESULT_LIMB = "limb"
    const val RESULT_CLAWED_PAW = "clawed_paw"
    const val RESULT_EYE = "eye"
    const val RESULT_HEART = "heart"
    const val RESULT_BRAIN = "brain"
    const val RESULT_HEAD = "head"
    const val RESULT_BODY = "body"
    const val RESULT_FULL_ORGANISM = "full_organism"
    const val RESULT_CELL_NUCLEUS = "cell_nucleus"
    const val RESULT_ENERGY_FACTORY = "energy_factory"
    const val RESULT_PROTEIN_FACTORY = "protein_factory"
    const val RESULT_CLEAN_STATION = "clean_station"
    const val RESULT_BASIC_CELL = "basic_cell"
    const val RESULT_GERM_CELL = "germ_cell"
    const val RESULT_EMBRYO = "embryo"
    const val RESULT_GERM_LAYERS = "germ_layers"
    const val RESULT_MESODERM_BLOCK = "mesoderm_block"
    const val RESULT_AXIAL_COMPLEX = "axial_complex"
    const val RESULT_SOMITE_BLOCK = "somite_block"
    const val RESULT_FETAL_SHELL = "fetal_shell"
    const val RESULT_NUTRIENT_SAC = "nutrient_sac"
    const val RESULT_FIBER_BUNDLE = "fiber_bundle"
    const val RESULT_RETICULAR_NET = "reticular_net"
    const val RESULT_FAT_DEPOSIT = "fat_deposit"
    const val RESULT_CARTILAGE_BLOCK = "cartilage_block"
    const val RESULT_BONE_BLOCK = "bone_block"
    const val RESULT_CONTRACTILE_FIBER = "contractile_fiber"
    const val RESULT_HEART_MUSCLE = "heart_muscle"
    const val RESULT_NERVE_STRAND = "nerve_strand"
    const val RESULT_NEURAL_CIRCUIT = "neural_circuit"
    const val RESULT_RED_BLOOD = "red_blood"
    const val RESULT_WHITE_BLOOD = "white_blood"
    const val RESULT_PLATELET_POOL = "platelet_pool"
    const val RESULT_CAPILLARY_BED = "capillary_bed"
    const val RESULT_GLAND_ORGAN = "gland_organ"
    const val RESULT_LUNG_UNIT = "lung_unit"
    const val RESULT_GUT_UNIT = "gut_unit"
    const val RESULT_SKIN_COVER = "skin_cover"
    const val RESULT_SKELETON_FRAME = "skeleton_frame"
    const val RESULT_MUSCLE_ENGINE = "muscle_engine"
    const val RESULT_BRAIN_CORE = "brain_core"
    const val RESULT_HEART_PUMP = "heart_pump"
    const val RESULT_BLOOD_STREAM = "blood_stream"
    const val RESULT_IMMUNE_SHIELD = "immune_shield"
    const val RESULT_BREATH_SYSTEM = "breath_system"
    const val RESULT_DIGEST_SYSTEM = "digest_system"
    const val RESULT_NERVOUS_NET = "nervous_net"
    const val RESULT_SUPPORT_FRAME = "support_frame"

    // ===== НАЗВАНИЯ КОМПОНЕНТОВ =====
    val COMPONENT_NAMES = mapOf(
        COMPONENT_EPITHELIUM to "Эпителий", COMPONENT_CONNECTIVE to "Соединительная ткань",
        COMPONENT_MUSCLE to "Мышечная ткань", COMPONENT_BONE to "Костная ткань",
        COMPONENT_NEURAL to "Нервная ткань", COMPONENT_BLOOD to "Кровь",
        COMPONENT_BLOOD_VESSEL to "Сосуд", COMPONENT_LIGHT_SENSOR to "Светочувствительный орган",
        COMPONENT_MITOCHONDRIA to "Митохондрия", COMPONENT_GOLGI to "Аппарат Гольджи",
        COMPONENT_CENTROSOME to "Центросома", COMPONENT_GLYCOGEN to "Гликоген",
        COMPONENT_CHROMOSOME to "Хромосома", COMPONENT_RIBOSOME to "Рибосома",
        COMPONENT_LYSOSOME to "Лизосома", COMPONENT_NUCLEUS to "Ядро",
        COMPONENT_OVUM to "Яйцеклетка", COMPONENT_SPERM to "Сперматозоид",
        COMPONENT_BLASTOMERE to "Бластомер", COMPONENT_ECTODERM to "Эктодерма",
        COMPONENT_MESODERM to "Мезодерма", COMPONENT_ENDODERM to "Энтодерма",
        COMPONENT_NOTOCHORD to "Хорда", COMPONENT_SOMITE to "Сомит",
        COMPONENT_NEURAL_TUBE to "Нервная трубка", COMPONENT_AMNION to "Амнион",
        COMPONENT_CHORION to "Хорион", COMPONENT_ALLANTOIS to "Аллантоис",
        COMPONENT_RETICULAR to "Ретикулярное волокно", COMPONENT_COLLAGEN to "Коллагеновое волокно",
        COMPONENT_ELASTIC to "Эластическое волокно", COMPONENT_ADIPOCYTE to "Адипоцит",
        COMPONENT_CHONDROCYTE to "Хондроцит", COMPONENT_OSTEOCYTE to "Остеоцит",
        COMPONENT_OSTEON to "Остеон", COMPONENT_CARDIOMYOCYTE to "Кардиомиоцит",
        COMPONENT_SARCOMERE to "Саркомер", COMPONENT_NEURON to "Нейрон",
        COMPONENT_MYELIN to "Миелин", COMPONENT_GLIAL to "Глиоцит",
        COMPONENT_ERYTHROCYTE to "Эритроцит", COMPONENT_LEUKOCYTE to "Лейкоцит",
        COMPONENT_LYMPHOCYTE to "Лимфоцит", COMPONENT_MEGAKARYOCYTE to "Мегакариоцит",
        COMPONENT_CAPILLARY to "Капилляр", COMPONENT_FOLLICLE to "Фолликул",
        COMPONENT_ALVEOLUS to "Альвеола", COMPONENT_VILLUS to "Ворсинка"
    )

    // ===== ЭМОДЗИ КОМПОНЕНТОВ =====
    val COMPONENT_EMOJIS = mapOf(
        COMPONENT_EPITHELIUM to "🧬", COMPONENT_CONNECTIVE to "🔗",
        COMPONENT_MUSCLE to "💪", COMPONENT_BONE to "🦴",
        COMPONENT_NEURAL to "⚡", COMPONENT_BLOOD to "🩸",
        COMPONENT_BLOOD_VESSEL to "🫀", COMPONENT_LIGHT_SENSOR to "👁️",
        COMPONENT_MITOCHONDRIA to "🔋", COMPONENT_GOLGI to "📦",
        COMPONENT_CENTROSOME to "🎯", COMPONENT_GLYCOGEN to "🍬",
        COMPONENT_CHROMOSOME to "🧬", COMPONENT_RIBOSOME to "🔴",
        COMPONENT_LYSOSOME to "♻️", COMPONENT_NUCLEUS to "🟣",
        COMPONENT_OVUM to "🥚", COMPONENT_SPERM to "💧",
        COMPONENT_BLASTOMERE to "🔵", COMPONENT_ECTODERM to "🟦",
        COMPONENT_MESODERM to "🟥", COMPONENT_ENDODERM to "🟨",
        COMPONENT_NOTOCHORD to "🪱", COMPONENT_SOMITE to "🧱",
        COMPONENT_NEURAL_TUBE to "🕳️", COMPONENT_AMNION to "💧",
        COMPONENT_CHORION to "🌐", COMPONENT_ALLANTOIS to "🎈",
        COMPONENT_RETICULAR to "🕸️", COMPONENT_COLLAGEN to "🪢",
        COMPONENT_ELASTIC to "🪀", COMPONENT_ADIPOCYTE to "🟡",
        COMPONENT_CHONDROCYTE to "🟢", COMPONENT_OSTEOCYTE to "⚪",
        COMPONENT_OSTEON to "🟤", COMPONENT_CARDIOMYOCYTE to "❤️",
        COMPONENT_SARCOMERE to "📏", COMPONENT_NEURON to "🧠",
        COMPONENT_MYELIN to "🧈", COMPONENT_GLIAL to "⭐",
        COMPONENT_ERYTHROCYTE to "🔴", COMPONENT_LEUKOCYTE to "⚪",
        COMPONENT_LYMPHOCYTE to "🟣", COMPONENT_MEGAKARYOCYTE to "🟠",
        COMPONENT_CAPILLARY to "🩸", COMPONENT_FOLLICLE to "🫧",
        COMPONENT_ALVEOLUS to "💨", COMPONENT_VILLUS to "🌾"
    )

    // ===== НАЗВАНИЯ РЕЗУЛЬТАТОВ =====
    val RESULT_NAMES = mapOf(
        RESULT_SKIN to "Кожа", RESULT_LIMB to "Конечность",
        RESULT_CLAWED_PAW to "Лапа с когтями", RESULT_EYE to "Глаз",
        RESULT_HEART to "Сердце", RESULT_BRAIN to "Мозг",
        RESULT_HEAD to "Голова", RESULT_BODY to "Тело",
        RESULT_FULL_ORGANISM to "Полноценный организм", RESULT_CELL_NUCLEUS to "Клеточное ядро",
        RESULT_ENERGY_FACTORY to "Энергостанция", RESULT_PROTEIN_FACTORY to "Белковая фабрика",
        RESULT_CLEAN_STATION to "Чистящая станция", RESULT_BASIC_CELL to "Базовая клетка",
        RESULT_GERM_CELL to "Половая клетка", RESULT_EMBRYO to "Эмбрион",
        RESULT_GERM_LAYERS to "Зародышевые листки", RESULT_MESODERM_BLOCK to "Мезодермальный блок",
        RESULT_AXIAL_COMPLEX to "Осевой комплекс", RESULT_SOMITE_BLOCK to "Сомитный блок",
        RESULT_FETAL_SHELL to "Плодная оболочка", RESULT_NUTRIENT_SAC to "Питательный мешок",
        RESULT_FIBER_BUNDLE to "Волокнистый пучок", RESULT_RETICULAR_NET to "Ретикулярная сеть",
        RESULT_FAT_DEPOSIT to "Жировое депо", RESULT_CARTILAGE_BLOCK to "Хрящевой блок",
        RESULT_BONE_BLOCK to "Костный блок", RESULT_CONTRACTILE_FIBER to "Сократительное волокно",
        RESULT_HEART_MUSCLE to "Сердечная мышца", RESULT_NERVE_STRAND to "Нервный тяж",
        RESULT_NEURAL_CIRCUIT to "Нейронная цепь", RESULT_RED_BLOOD to "Красная кровь",
        RESULT_WHITE_BLOOD to "Белая кровь", RESULT_PLATELET_POOL to "Пул тромбоцитов",
        RESULT_CAPILLARY_BED to "Капиллярная сеть", RESULT_GLAND_ORGAN to "Железистый орган",
        RESULT_LUNG_UNIT to "Лёгочная единица", RESULT_GUT_UNIT to "Кишечная единица",
        RESULT_SKIN_COVER to "Кожный покров", RESULT_SKELETON_FRAME to "Скелетная рама",
        RESULT_MUSCLE_ENGINE to "Мышечный двигатель", RESULT_BRAIN_CORE to "Мозговой центр",
        RESULT_HEART_PUMP to "Сердечный насос", RESULT_BLOOD_STREAM to "Кровяной поток",
        RESULT_IMMUNE_SHIELD to "Иммунный щит", RESULT_BREATH_SYSTEM to "Дыхательная система",
        RESULT_DIGEST_SYSTEM to "Пищеварительная система", RESULT_NERVOUS_NET to "Нервная сеть",
        RESULT_SUPPORT_FRAME to "Опорная рама"
    )

    // ===== ЭМОДЗИ РЕЗУЛЬТАТОВ =====
    val RESULT_EMOJIS = mapOf(
        RESULT_SKIN to "🧴", RESULT_LIMB to "🦵",
        RESULT_CLAWED_PAW to "🐾", RESULT_EYE to "👁️",
        RESULT_HEART to "❤️", RESULT_BRAIN to "🧠",
        RESULT_HEAD to "👤", RESULT_BODY to "🧍",
        RESULT_FULL_ORGANISM to "✨", RESULT_CELL_NUCLEUS to "🟣",
        RESULT_ENERGY_FACTORY to "🔋", RESULT_PROTEIN_FACTORY to "🏭",
        RESULT_CLEAN_STATION to "♻️", RESULT_BASIC_CELL to "🔵",
        RESULT_GERM_CELL to "🥚", RESULT_EMBRYO to "👶",
        RESULT_GERM_LAYERS to "🟦", RESULT_MESODERM_BLOCK to "🟥",
        RESULT_AXIAL_COMPLEX to "🪱", RESULT_SOMITE_BLOCK to "🧱",
        RESULT_FETAL_SHELL to "💧", RESULT_NUTRIENT_SAC to "🎈",
        RESULT_FIBER_BUNDLE to "🪢", RESULT_RETICULAR_NET to "🕸️",
        RESULT_FAT_DEPOSIT to "🟡", RESULT_CARTILAGE_BLOCK to "🟢",
        RESULT_BONE_BLOCK to "⚪", RESULT_CONTRACTILE_FIBER to "📏",
        RESULT_HEART_MUSCLE to "❤️", RESULT_NERVE_STRAND to "🧠",
        RESULT_NEURAL_CIRCUIT to "⚡", RESULT_RED_BLOOD to "🔴",
        RESULT_WHITE_BLOOD to "⚪", RESULT_PLATELET_POOL to "🟠",
        RESULT_CAPILLARY_BED to "🩸", RESULT_GLAND_ORGAN to "🫧",
        RESULT_LUNG_UNIT to "💨", RESULT_GUT_UNIT to "🌾",
        RESULT_SKIN_COVER to "🧴", RESULT_SKELETON_FRAME to "🦴",
        RESULT_MUSCLE_ENGINE to "💪", RESULT_BRAIN_CORE to "🧠",
        RESULT_HEART_PUMP to "❤️", RESULT_BLOOD_STREAM to "🩸",
        RESULT_IMMUNE_SHIELD to "🛡️", RESULT_BREATH_SYSTEM to "💨",
        RESULT_DIGEST_SYSTEM to "🌾", RESULT_NERVOUS_NET to "⚡",
        RESULT_SUPPORT_FRAME to "🦴"
    )
}