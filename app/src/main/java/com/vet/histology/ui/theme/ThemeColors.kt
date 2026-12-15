package com.vet.histology.ui.theme

import androidx.compose.ui.graphics.Color

sealed class ThemeColors(
    val primary: Color,
    val onPrimary: Color,
    val primaryContainer: Color,
    val onPrimaryContainer: Color,
    val secondary: Color,
    val onSecondary: Color,
    val tertiary: Color,
    val onTertiary: Color,
    val background: Color,
    val surface: Color,
    val surfaceVariant: Color,
    val onSurface: Color,
    val onSurfaceVariant: Color,
    val error: Color = Color(0xFFBA1A1A),
    val onError: Color = Color.White,

    // ===== ТЁМНЫЕ ВАРИАНТЫ =====
    val darkBackground: Color,
    val darkSurface: Color,
    val darkSurfaceVariant: Color,
    val darkOnSurface: Color,
    val darkOnSurfaceVariant: Color
) {

    // ===== 1. КЛАССИЧЕСКАЯ (Изумрудно-зелёная) =====
    object Classic : ThemeColors(
        primary = Color(0xFF00855E),        // Усиленный изумруд (было 006B4D)
        onPrimary = Color.White,
        primaryContainer = Color(0xFF6CDDB8), // Усиленный (было 86E8C8)
        onPrimaryContainer = Color(0xFF001E14),
        secondary = Color(0xFF3D7059),      // Усиленный (было 4D6559)
        onSecondary = Color.White,
        tertiary = Color(0xFF2A8A6E),       // Усиленный (было 3A6E61)
        onTertiary = Color.White,
        background = Color(0xFFF0F5F2),     // Чуть темнее для контраста
        surface = Color(0xFFFFFFFF),
        surfaceVariant = Color(0xFFD4E6DE), // Усиленный (было DCE6DF)
        onSurface = Color(0xFF0D1410),      // Темнее (было 151B1A)
        onSurfaceVariant = Color(0xFF33453E), // Темнее (было 3F4A44)

        // Тёмные цвета Классической
        darkBackground = Color(0xFF0A1610),   // Темнее (было 0F1A16)
        darkSurface = Color(0xFF12221C),      // Темнее (было 1A2621)
        darkSurfaceVariant = Color(0xFF2E453B), // Темнее (было 3C4C45)
        darkOnSurface = Color(0xFFD4E8DD),    // Светлее для контраста (было C2D2CA)
        darkOnSurfaceVariant = Color(0xFFC2D8CE) // Светлее (было B0C2BA)
    )

    // ===== 2. ОКЕАН (Насыщенный синий) =====
    object Ocean : ThemeColors(
        primary = Color(0xFF006D9A),        // Усиленный океанский (было 005A7A)
        onPrimary = Color.White,
        primaryContainer = Color(0xFF6CCEFF), // Усиленный (было 8CD7FF)
        onPrimaryContainer = Color(0xFF001E2C),
        secondary = Color(0xFF3A7087),      // Усиленный (было 4B6471)
        onSecondary = Color.White,
        tertiary = Color(0xFF2A7A9A),       // Усиленный (было 3B6C7E)
        onTertiary = Color.White,
        background = Color(0xFFECF4FA),     // Чуть темнее для контраста
        surface = Color(0xFFFFFFFF),
        surfaceVariant = Color(0xFFCFE2ED), // Усиленный (было DBE8EF)
        onSurface = Color(0xFF0D171F),      // Темнее (было 171C20)
        onSurfaceVariant = Color(0xFF324753), // Темнее (было 3F4B53)

        // Тёмные цвета Океана
        darkBackground = Color(0xFF06121D),   // Темнее (было 0A1C27)
        darkSurface = Color(0xFF0E222F),      // Темнее (было 132A36)
        darkSurfaceVariant = Color(0xFF2A4654), // Темнее (было 394D57)
        darkOnSurface = Color(0xFFD0E6F2),    // Светлее для контраста (было C4DBE6)
        darkOnSurfaceVariant = Color(0xFFBED8E6) // Светлее (было B4CEDB)
    )

    // ===== 3. ЛЕС (Сочный изумрудно-зелёный) =====
    object Forest : ThemeColors(
        primary = Color(0xFF1B8A4A),        // Усиленный лесной (было 146B3E)
        onPrimary = Color.White,
        primaryContainer = Color(0xFF8CE8A0), // Усиленный (было A6F0B8)
        onPrimaryContainer = Color(0xFF00210C),
        secondary = Color(0xFF3A7A52),      // Усиленный (было 4B6553)
        onSecondary = Color.White,
        tertiary = Color(0xFF2A8A4A),       // Усиленный (было 3A6C4F)
        onTertiary = Color.White,
        background = Color(0xFFEDF7EE),     // Чуть темнее для контраста
        surface = Color(0xFFFFFFFF),
        surfaceVariant = Color(0xFFD1E8D4), // Усиленный (было DCE9DE)
        onSurface = Color(0xFF0D1810),      // Темнее (было 161D18)
        onSurfaceVariant = Color(0xFF31453A), // Темнее (было 3E4B42)

        // Тёмные цвета Леса
        darkBackground = Color(0xFF07150A),   // Темнее (было 0B1B0E)
        darkSurface = Color(0xFF0F2414),      // Темнее (было 142A19)
        darkSurfaceVariant = Color(0xFF2D4835), // Темнее (было 3A4F3D)
        darkOnSurface = Color(0xFFCDE4D2),    // Светлее для контраста (было C0D5C6)
        darkOnSurfaceVariant = Color(0xFFBBD4C2) // Светлее (было AFC2B5)
    )

    // ===== 4. ЗАКАТ (Яркий терракотово-оранжевый) =====
    object Sunset : ThemeColors(
        primary = Color(0xFFD96A22),        // Усиленный терракотовый (было B85A1E)
        onPrimary = Color.White,
        primaryContainer = Color(0xFFFFC49A), // Усиленный (было FFD7BA)
        onPrimaryContainer = Color(0xFF3A1700),
        secondary = Color(0xFF8A634A),      // Усиленный (было 6F5D4E)
        onSecondary = Color.White,
        tertiary = Color(0xFFA87A56),       // Усиленный (было 8E6E4E)
        onTertiary = Color.White,
        background = Color(0xFFFFF3EC),     // Чуть темнее для контраста
        surface = Color(0xFFFFFFFF),
        surfaceVariant = Color(0xFFE8DCD3), // Усиленный (было EDE4DD)
        onSurface = Color(0xFF1F1510),      // Темнее (было 1F1A17)
        onSurfaceVariant = Color(0xFF5A4539), // Темнее (было 514840)

        // Тёмные цвета Заката
        darkBackground = Color(0xFF1A120C),   // Темнее (было 1F1712)
        darkSurface = Color(0xFF281D16),      // Темнее (было 2E231C)
        darkSurfaceVariant = Color(0xFF543F32), // Темнее (было 5A4A3F)
        darkOnSurface = Color(0xFFEFDED0),    // Светлее для контраста (было E6D6CA)
        darkOnSurfaceVariant = Color(0xFFDDCABC) // Светлее (было D4C2B5)
    )

    // ===== 5. НОЧЬ (Глубокий фиолетовый) =====
    object Night : ThemeColors(
        primary = Color(0xFF935AB8),        // Усиленный аметистовый (было 7A4B9C)
        onPrimary = Color.White,
        primaryContainer = Color(0xFFE0C8F5), // Усиленный (было E8D5F7)
        onPrimaryContainer = Color(0xFF250A3A),
        secondary = Color(0xFF735A88),      // Усиленный (было 624F70)
        onSecondary = Color.White,
        tertiary = Color(0xFF9368A8),       // Усиленный (было 7E5E8E)
        onTertiary = Color.White,
        background = Color(0xFFF5EFF8),     // Чуть темнее для контраста
        surface = Color(0xFFFFFFFF),
        surfaceVariant = Color(0xFFE2D6EA), // Усиленный (было E6DDE9)
        onSurface = Color(0xFF1A161E),      // Темнее (было 1C1A1E)
        onSurfaceVariant = Color(0xFF50455E), // Темнее (было 4A4350)

        // Тёмные цвета Ночи
        darkBackground = Color(0xFF120F17),   // Темнее (было 18151C)
        darkSurface = Color(0xFF1D1924),      // Темнее (было 232027)
        darkSurfaceVariant = Color(0xFF463D51), // Темнее (было 4D4654)
        darkOnSurface = Color(0xFFDCD4E8),    // Светлее для контраста (было D0CDD6)
        darkOnSurfaceVariant = Color(0xFFCEC4DA) // Светлее (было C1BCC9)
    )
}

fun getThemeColors(scheme: String): ThemeColors {
    return when (scheme) {
        "ocean" -> ThemeColors.Ocean
        "forest" -> ThemeColors.Forest
        "sunset" -> ThemeColors.Sunset
        "night" -> ThemeColors.Night
        else -> ThemeColors.Classic
    }
}

fun getThemeDisplayName(scheme: String): String {
    return when (scheme) {
        "classic" -> "Классическая"
        "ocean" -> "Океан"
        "forest" -> "Лес"
        "sunset" -> "Закат"
        "night" -> "Ночь"
        else -> "Классическая"
    }
}

fun getThemeIcon(scheme: String): String {
    return when (scheme) {
        "classic" -> "🎨"
        "ocean" -> "🌊"
        "forest" -> "🌿"
        "sunset" -> "🌅"
        "night" -> "🌙"
        else -> "🎨"
    }
}