package com.vet.histology.data.model

/**
 * Элемент иерархии алхимии.
 * level: 1 = блок (органеллы/молекулы), 2 = клетка, 3 = ткань, 4 = орган.
 * glossaryTerm — термин для долгого тапа (поиск по глоссарию, без учёта регистра).
 * icon — имя drawable-ресурса (подключается в Фазе 4–5).
 */
data class GameElement(
    val id: String,
    val level: Int,
    val name: String,
    val glossaryTerm: String? = null,
    val icon: String = "elem_$id"
)

object ElementRegistry {

    val elements: List<GameElement> = listOf(
        // ===== L1 — БЛОКИ (32): добываются ТОЛЬКО за слайды =====
        GameElement("cell_membrane", 1, "Клеточная мембрана"),
        GameElement("hyaloplasm", 1, "Гиалоплазма"),
        GameElement("nucleus", 1, "Ядро"),
        GameElement("chromatin", 1, "Хроматин"),
        GameElement("chromosome", 1, "Хромосома"),
        GameElement("dna", 1, "ДНК"),
        GameElement("ribosome", 1, "Рибосома"),
        GameElement("mitochondria", 1, "Митохондрия"),
        GameElement("golgi", 1, "Аппарат Гольджи"),
        GameElement("centrosome", 1, "Центросома"),
        GameElement("vacuole", 1, "Вакуоль"),
        GameElement("microvilli", 1, "Микроворсинки"),
        GameElement("cilia", 1, "Реснички"),
        GameElement("sarcomere", 1, "Саркомер"),
        GameElement("myofibril", 1, "Миофибрилла"),
        GameElement("secretory_granule", 1, "Секреторная гранула"),
        GameElement("glycogen", 1, "Гликоген"),
        GameElement("lipid_drop", 1, "Липидная капля"),
        GameElement("pigment", 1, "Пигмент"),
        GameElement("yolk", 1, "Желток"),
        GameElement("mucin", 1, "Муцин"),
        GameElement("hemoglobin", 1, "Гемоглобин"),
        GameElement("hormone", 1, "Гормон"),
        GameElement("antibody", 1, "Антитело"),
        GameElement("surfactant", 1, "Сурфактант"),
        GameElement("collagen", 1, "Коллаген"),
        GameElement("elastin", 1, "Эластин"),
        GameElement("reticular_fiber", 1, "Ретикулярное волокно"),
        GameElement("keratin", 1, "Кератин"),
        GameElement("hydroxyapatite", 1, "Гидроксиапатит"),
        GameElement("ground_substance", 1, "Основное вещество"),
        GameElement("myelin", 1, "Миелин"),
        // ===== L2 — КЛЕТКИ (31): только крафт из L1 =====
        GameElement("basic_cell", 2, "Базовая клетка"),
        GameElement("squamous_cell", 2, "Плоский эпителиоцит"),
        GameElement("columnar_cell", 2, "Призматический эпителиоцит"),
        GameElement("goblet_cell", 2, "Бокаловидная клетка"),
        GameElement("keratinocyte", 2, "Кератиноцит"),
        GameElement("melanocyte", 2, "Меланоцит"),
        GameElement("fibroblast", 2, "Фибробласт"),
        GameElement("macrophage", 2, "Макрофаг"),
        GameElement("mast_cell", 2, "Тучная клетка"),
        GameElement("plasma_cell", 2, "Плазмоцит"),
        GameElement("adipocyte", 2, "Адипоцит"),
        GameElement("chondrocyte", 2, "Хондроцит"),
        GameElement("osteocyte", 2, "Остеоцит"),
        GameElement("osteoblast", 2, "Остеобласт"),
        GameElement("osteoclast", 2, "Остеокласт"),
        GameElement("megakaryocyte", 2, "Мегакариоцит"),
        GameElement("erythrocyte", 2, "Эритроцит"),
        GameElement("thrombocyte", 2, "Тромбоцит"),
        GameElement("neutrophil", 2, "Нейтрофил"),
        GameElement("eosinophil", 2, "Эозинофил"),
        GameElement("basophil", 2, "Базофил"),
        GameElement("lymphocyte", 2, "Лимфоцит"),
        GameElement("monocyte", 2, "Моноцит"),
        GameElement("smooth_myocyte", 2, "Гладкий миоцит"),
        GameElement("skeletal_myocyte", 2, "Скелетный миоцит"),
        GameElement("cardiomyocyte", 2, "Кардиомиоцит"),
        GameElement("neuron", 2, "Нейрон"),
        GameElement("glial_cell", 2, "Глиоцит"),
        GameElement("hepatocyte", 2, "Гепатоцит"),
        GameElement("enterocyte", 2, "Энтероцит"),
        GameElement("pneumocyte", 2, "Пневмоцит"),
        // ===== L3 — ТКАНИ (21): только крафт из L2 =====
        GameElement("squamous_epithelium", 3, "Многослойный плоский эпителий"),
        GameElement("columnar_epithelium", 3, "Однослойный призматический эпителий"),
        GameElement("ciliated_epithelium", 3, "Мерцательный эпителий"),
        GameElement("transitional_epithelium", 3, "Переходный эпителий"),
        GameElement("glandular_epithelium", 3, "Железистый эпителий"),
        GameElement("loose_connective", 3, "Рыхлая соединительная ткань"),
        GameElement("dense_connective", 3, "Плотная соединительная ткань"),
        GameElement("reticular_tissue", 3, "Ретикулярная ткань"),
        GameElement("adipose_tissue", 3, "Жировая ткань"),
        GameElement("hyaline_cartilage", 3, "Гиалиновый хрящ"),
        GameElement("elastic_cartilage", 3, "Эластический хрящ"),
        GameElement("fibrous_cartilage", 3, "Волокнистый хрящ"),
        GameElement("bone_tissue", 3, "Костная ткань"),
        GameElement("blood_tissue", 3, "Кровь"),
        GameElement("lymph_tissue", 3, "Лимфа"),
        GameElement("smooth_muscle", 3, "Гладкая мышечная ткань"),
        GameElement("skeletal_muscle", 3, "Скелетная мышечная ткань"),
        GameElement("cardiac_muscle", 3, "Сердечная мышечная ткань"),
        GameElement("nervous_tissue", 3, "Нервная ткань"),
        GameElement("dentin", 3, "Дентин"),
        GameElement("enamel", 3, "Эмаль"),
        // ===== L4 — ОРГАНЫ (16): крафт из L3 + ворота знаний =====
        GameElement("skin", 4, "Кожа"),
        GameElement("heart", 4, "Сердце"),
        GameElement("brain", 4, "Мозг"),
        GameElement("eye", 4, "Глаз"),
        GameElement("lung", 4, "Лёгкое"),
        GameElement("kidney", 4, "Почка"),
        GameElement("liver", 4, "Печень"),
        GameElement("intestine", 4, "Кишечник"),
        GameElement("lymph_node", 4, "Лимфатический узел"),
        GameElement("bone_marrow", 4, "Костный мозг"),
        GameElement("trachea", 4, "Трахея"),
        GameElement("tooth", 4, "Зуб"),
        GameElement("spinal_cord", 4, "Спинной мозг"),
        GameElement("ear", 4, "Ухо"),
        GameElement("ovary", 4, "Яичник"),
        GameElement("testis", 4, "Семенник")
    )

    val byId: Map<String, GameElement> = elements.associateBy { it.id }

    fun name(id: String): String = byId[id]?.name ?: id
    fun level(id: String): Int = byId[id]?.level ?: 0
    fun term(id: String): String? = byId[id]?.glossaryTerm ?: byId[id]?.name?.lowercase()
    fun levelName(level: Int): String = when (level) {
        1 -> "Блок"; 2 -> "Клетка"; 3 -> "Ткань"; 4 -> "Орган"; else -> "Элемент"
    }

    /**
     * ВАРИАНТ X: слайды дают ТОЛЬКО L1-блоки.
     * Служебные слайды (microscope_*, histotechnique_*, glossary_*) компонентов не дают.
     */
    val slideToL1: Map<String, String> = mapOf(
        "slide_1" to "nucleus", "slide_2" to "sarcomere", "slide_3" to "collagen",
        "slide_4" to "mitochondria", "slide_5" to "golgi", "slide_6" to "centrosome",
        "slide_7" to "glycogen", "slide_8" to "chromosome", "slide_9" to "dna",
        "slide_10" to "chromatin", "slide_11" to "yolk", "slide_12" to "mitochondria",
        "slide_13" to "chromosome", "slide_14" to "yolk", "slide_15" to "ground_substance",
        "slide_16" to "vacuole", "slide_17" to "cell_membrane", "slide_18" to "hyaloplasm",
        "slide_19" to "ground_substance", "slide_20" to "collagen", "slide_21" to "hydroxyapatite",
        "slide_22" to "keratin", "slide_23" to "cell_membrane", "slide_24" to "cilia",
        "slide_25" to "mucin", "slide_26" to "ground_substance", "slide_27" to "reticular_fiber",
        "slide_28" to "hemoglobin", "slide_29" to "hemoglobin", "slide_30" to "collagen",
        "slide_31" to "lipid_drop", "slide_32" to "collagen", "slide_33" to "ground_substance",
        "slide_34" to "elastin", "slide_35" to "collagen", "slide_36" to "hydroxyapatite",
        "slide_37" to "hydroxyapatite", "slide_38" to "myofibril", "slide_39" to "sarcomere",
        "slide_40" to "mitochondria", "slide_41" to "ribosome", "slide_42" to "ribosome",
        "slide_43" to "myelin", "slide_44" to "cell_membrane", "slide_45" to "cell_membrane",
        "slide_46" to "elastin", "slide_47" to "collagen", "slide_48" to "glycogen",
        "slide_49" to "antibody", "slide_50" to "hemoglobin", "slide_51" to "hormone",
        "slide_52" to "hemoglobin", "slide_53" to "hormone", "slide_54" to "hormone",
        "slide_55" to "hormone", "slide_56" to "hydroxyapatite", "slide_57" to "hydroxyapatite",
        "slide_58" to "keratin", "slide_59" to "antibody", "slide_60" to "mucin",
        "slide_61" to "mucin", "slide_62" to "secretory_granule", "slide_63" to "microvilli",
        "slide_64" to "microvilli", "slide_65" to "mucin", "slide_66" to "mucin",
        "slide_67" to "hormone", "slide_68" to "glycogen", "slide_69" to "surfactant",
        "slide_70" to "elastin", "slide_71" to "cell_membrane", "slide_72" to "cell_membrane",
        "slide_73" to "cell_membrane", "slide_74" to "hormone", "slide_75" to "cilia",
        "slide_76" to "hormone", "slide_77" to "hormone", "slide_78" to "keratin",
        "slide_79" to "lipid_drop", "slide_80" to "ribosome", "slide_81" to "ribosome",
        "slide_82" to "myelin", "slide_83" to "myelin", "slide_84" to "pigment",
        "slide_85" to "cilia", "slide_86" to "mucin"
    )
}