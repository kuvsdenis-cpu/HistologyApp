package com.vet.histology.quest.model

enum class QuestBranch { SCHOLAR, SHADOW, HEART, ALCHEMIST, UNKNOWN }
enum class QuestCharacter { MIRA, MARK, ASYA }

data class QuestEffect(
    val science: Int = 0, val shadow: Int = 0, val heart: Int = 0, val alchemy: Int = 0,
    val knowledge: Int = 0, val time: Int = 0, val petStamina: Int = 0, val petBond: Int = 0,
    val friendshipLena: Int = 0, val friendshipVlasov: Int = 0, val trustStepanych: Int = 0,
    val integrity: Int = 0, val risk: Int = 0,
    val elements: List<String> = emptyList(), val flags: List<String> = emptyList(),
    val petExp: Int = 0, val petFood: Int = 0, val petEnergy: Int = 0,
    val unlockComponents: List<String> = emptyList()
)

data class QuestRequirement(
    val knowledge: Int? = null, val petStamina: Int? = null,
    val flags: List<String> = emptyList(), val flagsAny: List<String> = emptyList(),
    val viewedSlide: String? = null, val viewedSection: String? = null
)

data class QuestChoice(
    val text: String, val next: String,
    val requirements: QuestRequirement = QuestRequirement(),
    val effects: QuestEffect = QuestEffect(),
    val mirror: String? = null,
    val atlasSlide: String? = null, val atlasSection: String? = null
)

data class QuestNode(
    val id: String, val title: String = "", val image: String = "", val portrait: String = "",
    val text: String, val mirror: String? = null, val branchLock: Boolean = false,
    val ending: String? = null, val choices: List<QuestChoice> = emptyList()
)

data class QuestChapter(val id: String, val title: String, val start: String, val nodes: Map<String, QuestNode>, val themeSection: String = "")

data class QuestState(
    val character: QuestCharacter = QuestCharacter.MIRA,
    val currentNode: String = "p01",
    val chapterId: String = "prologue",
    val science: Int = 0, val shadow: Int = 0, val heart: Int = 0, val alchemy: Int = 0,
    val knowledge: Int = 20, val time: Int = 100, val petStamina: Int = 80, val petBond: Int = 0,
    val friendshipLena: Int = 0, val friendshipVlasov: Int = 0, val trustStepanych: Int = 0,
    val integrity: Int = 0, val risk: Int = 0,
    val elements: Set<String> = emptySet(), val flags: Set<String> = emptySet(),
    val branch: QuestBranch = QuestBranch.UNKNOWN,
    val endings: Set<String> = emptySet(),
    val saveVersion: Int = 1
) {
    fun apply(e: QuestEffect): QuestState = copy(
        science = science + e.science, shadow = shadow + e.shadow, heart = heart + e.heart,
        alchemy = alchemy + e.alchemy, knowledge = (knowledge + e.knowledge).coerceAtLeast(0),
        time = (time + e.time).coerceIn(0, 200), petStamina = (petStamina + e.petStamina).coerceIn(0, 100),
        petBond = (petBond + e.petBond).coerceAtLeast(0),
        friendshipLena = (friendshipLena + e.friendshipLena).coerceAtLeast(0),
        friendshipVlasov = (friendshipVlasov + e.friendshipVlasov).coerceAtLeast(0),
        trustStepanych = (trustStepanych + e.trustStepanych).coerceAtLeast(0),
        integrity = integrity + e.integrity, risk = risk + e.risk,
        elements = elements + e.elements.toSet(), flags = flags + e.flags.toSet()
    )

    fun detectBranch(): QuestBranch {
        val scores = listOf(
            QuestBranch.ALCHEMIST to alchemy,
            QuestBranch.SHADOW to shadow,
            QuestBranch.HEART to heart,
            QuestBranch.SCHOLAR to science
        ).sortedByDescending { it.second }
        return if (scores[0].second <= 0) QuestBranch.UNKNOWN else scores[0].first
    }

    fun secondaryBranch(): QuestBranch {
        val primary = detectBranch()
        return listOf(
            QuestBranch.SCHOLAR to science,
            QuestBranch.SHADOW to shadow,
            QuestBranch.HEART to heart,
            QuestBranch.ALCHEMIST to alchemy
        ).sortedByDescending { it.second }
            .firstOrNull { it.first != primary && it.second > 0 }?.first ?: QuestBranch.UNKNOWN
    }

    fun meets(req: QuestRequirement): Boolean {
        if (req.knowledge != null && knowledge < req.knowledge) return false
        if (req.petStamina != null && petStamina < req.petStamina) return false
        if (req.flags.any { it !in flags }) return false
        if (req.flagsAny.isNotEmpty() && req.flagsAny.none { it in flags }) return false
        return true
    }
}
