package com.vet.histology.data.model

enum class AchievementCategory(val title: String, val emoji: String) {
    MICRO_QUIZ("Микро-тест", "🎯"),
    PAIRS("Пары", "🃏"),
    SEQUENCE("Гисто-пазл", "🧩"),
    COLORING("Раскраска", "🎨"),
    RUNNER("Раннер", "🏃"),
    GENERAL("Общие", "🎮")
}

enum class GameType(val title: String, val emoji: String) {
    MICRO_QUIZ("Микро-тест", "🎯"),
    PAIRS("Пары", "🃏"),
    SEQUENCE("Гисто-пазл", "🧩"),
    COLORING("Раскраска", "🎨"),
    RUNNER("Раннер", "🏃")
}

data class Achievement(
    val id: String,
    val title: String,
    val description: String,
    val category: AchievementCategory,
    val target: Int = 1,
    val emoji: String = "🏆"
) {
    fun progressText(current: Int): String =
        if (target == 1) (if (current >= 1) "✅" else "⏳") else "$current / $target"

    fun progress(current: Int): Float = (current.toFloat() / target).coerceIn(0f, 1f)
    fun isUnlocked(current: Int): Boolean = current >= target
}

object AchievementRegistry {
    val ALL: List<Achievement> = listOf(
        // 🎯 Микро-тест
        Achievement("mq_perfect", "Перфекционист", "10/10 правильных за раунд", AchievementCategory.MICRO_QUIZ, emoji = "⭐"),
        Achievement("mq_master", "Знаток", "50 правильных ответов суммарно", AchievementCategory.MICRO_QUIZ, 50, emoji = "🧠"),
        Achievement("mq_marathon", "Марафонец", "5 раундов подряд", AchievementCategory.MICRO_QUIZ, 5, emoji = "🏃"),

        // 🃏 Пары
        Achievement("pr_lightning", "Молния", "Собрать все пары менее чем за 30 секунд", AchievementCategory.PAIRS, emoji = "⚡"),
        Achievement("pr_flawless", "Без ошибок", "Собрать все пары без единой ошибки", AchievementCategory.PAIRS, emoji = "💎"),
        Achievement("pr_gm", "Гроссмейстер", "10 партий в Пары", AchievementCategory.PAIRS, 10, emoji = "👑"),

        // 🧩 Гисто-пазл
        Achievement("sq_speed", "Скоростной сборщик", "Собрать последовательность менее чем за 20 сек", AchievementCategory.SEQUENCE, emoji = "⚡"),
        Achievement("sq_master", "Мастер пазла", "Собрать 5/5 за раунд", AchievementCategory.SEQUENCE, emoji = "🎯"),
        Achievement("sq_fan", "Гистолог", "20 успешных сборок", AchievementCategory.SEQUENCE, 20, emoji = "🔬"),

        // 🎨 Раскраска
        Achievement("cl_perfect", "Идеальный красильщик", "Уровень без единой ошибки", AchievementCategory.COLORING, emoji = "✨"),
        Achievement("cl_palette", "Палитра", "Пройти все 6 уровней", AchievementCategory.COLORING, 6, emoji = "🎨"),
        Achievement("cl_artist", "Художник", "50 структур окрашено верно", AchievementCategory.COLORING, 50, emoji = "🖌"),

        // 🏃 Раннер
        Achievement("rn_survivor", "Выживший", "Продержаться 60 секунд", AchievementCategory.RUNNER, emoji = "🛡"),
        Achievement("rn_collector", "Собиратель АТФ", "50 АТФ за одну игру", AchievementCategory.RUNNER, 50, emoji = "⚡"),
        Achievement("rn_marathon", "Марафонец", "Продержаться 3 минуты", AchievementCategory.RUNNER, emoji = "🏆"),

        // 🎮 Общие
        Achievement("gn_gamer", "Игроман", "50 партий во всех играх", AchievementCategory.GENERAL, 50, emoji = "🎮"),
        Achievement("gn_collector", "Коллекционер", "Разблокировать 10 достижений", AchievementCategory.GENERAL, 10, emoji = "📚"),
        Achievement("gn_expert", "Эксперт", "Разблокировать 20 достижений", AchievementCategory.GENERAL, 20, emoji = "🎓"),
        Achievement("gn_master", "Мастер гистологии", "Разблокировать все достижения", AchievementCategory.GENERAL, -1, emoji = "👑")
    )

    fun getById(id: String): Achievement? = ALL.find { it.id == id }
    fun byCategory(cat: AchievementCategory): List<Achievement> = ALL.filter { it.category == cat }
}
