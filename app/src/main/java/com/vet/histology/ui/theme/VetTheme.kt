package com.vet.histology.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.vet.histology.VetApplication

private val DefaultFont = FontFamily.Default

private fun lightColorScheme(colors: ThemeColors) = lightColorScheme(
    primary = colors.primary,
    onPrimary = colors.onPrimary,
    primaryContainer = colors.primaryContainer,
    onPrimaryContainer = colors.onPrimaryContainer,
    secondary = colors.secondary,
    onSecondary = colors.onSecondary,
    tertiary = colors.tertiary,
    onTertiary = colors.onTertiary,
    background = colors.background,
    surface = colors.surface,
    surfaceVariant = colors.surfaceVariant,
    onSurface = colors.onSurface,
    onSurfaceVariant = colors.onSurfaceVariant,
    error = colors.error,
    onError = colors.onError
)

private fun darkColorScheme(colors: ThemeColors) = darkColorScheme(
    primary = colors.primary,
    onPrimary = colors.onPrimary,
    primaryContainer = colors.primaryContainer,
    onPrimaryContainer = colors.onPrimaryContainer,
    secondary = colors.secondary,
    onSecondary = colors.onSecondary,
    tertiary = colors.tertiary,
    onTertiary = colors.onTertiary,
    background = colors.darkBackground,          // <--- ИСПОЛЬЗУЕМ ТЁМНЫЕ ЦВЕТА
    surface = colors.darkSurface,
    surfaceVariant = colors.darkSurfaceVariant,
    onSurface = colors.darkOnSurface,
    onSurfaceVariant = colors.darkOnSurfaceVariant,
    error = colors.error,
    onError = colors.onError
)

@Composable
fun VetTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    colorSchemeName: String = "classic",
    dynamicColor: Boolean = false,      // <--- ОТКЛЮЧАЕМ ДИНАМИЧЕСКИЕ ТЕМЫ (Material You)
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val prefs = VetApplication.prefs

    val isDark by prefs.theme.getThemeFlow().collectAsState(initial = false)
    val fontScale by prefs.theme.getFontScaleFlow().collectAsState(initial = 1.0f)

    val themeColors = getThemeColors(colorSchemeName)

    val typography = Typography(
        displayLarge = TextStyle(
            fontFamily = DefaultFont,
            fontWeight = FontWeight.Bold,
            fontSize = (36.sp * fontScale),
            lineHeight = (44.sp * fontScale),
            letterSpacing = 0.sp
        ),
        displayMedium = TextStyle(
            fontFamily = DefaultFont,
            fontWeight = FontWeight.Bold,
            fontSize = (30.sp * fontScale),
            lineHeight = (38.sp * fontScale)
        ),
        displaySmall = TextStyle(
            fontFamily = DefaultFont,
            fontWeight = FontWeight.Bold,
            fontSize = (24.sp * fontScale),
            lineHeight = (32.sp * fontScale)
        ),
        headlineLarge = TextStyle(
            fontFamily = DefaultFont,
            fontWeight = FontWeight.SemiBold,
            fontSize = (22.sp * fontScale),
            lineHeight = (28.sp * fontScale)
        ),
        headlineMedium = TextStyle(
            fontFamily = DefaultFont,
            fontWeight = FontWeight.SemiBold,
            fontSize = (20.sp * fontScale),
            lineHeight = (26.sp * fontScale)
        ),
        headlineSmall = TextStyle(
            fontFamily = DefaultFont,
            fontWeight = FontWeight.Medium,
            fontSize = (18.sp * fontScale),
            lineHeight = (24.sp * fontScale)
        ),
        bodyLarge = TextStyle(
            fontFamily = DefaultFont,
            fontWeight = FontWeight.Normal,
            fontSize = (16.sp * fontScale),
            lineHeight = (24.sp * fontScale)
        ),
        bodyMedium = TextStyle(
            fontFamily = DefaultFont,
            fontWeight = FontWeight.Normal,
            fontSize = (14.sp * fontScale),
            lineHeight = (20.sp * fontScale)
        ),
        bodySmall = TextStyle(
            fontFamily = DefaultFont,
            fontWeight = FontWeight.Normal,
            fontSize = (12.sp * fontScale),
            lineHeight = (16.sp * fontScale)
        ),
        labelLarge = TextStyle(
            fontFamily = DefaultFont,
            fontWeight = FontWeight.Medium,
            fontSize = (14.sp * fontScale),
            lineHeight = (20.sp * fontScale)
        ),
        labelMedium = TextStyle(
            fontFamily = DefaultFont,
            fontWeight = FontWeight.Medium,
            fontSize = (12.sp * fontScale),
            lineHeight = (16.sp * fontScale)
        ),
        labelSmall = TextStyle(
            fontFamily = DefaultFont,
            fontWeight = FontWeight.Medium,
            fontSize = (10.sp * fontScale),
            lineHeight = (14.sp * fontScale)
        ),
        titleLarge = TextStyle(
            fontFamily = DefaultFont,
            fontWeight = FontWeight.SemiBold,
            fontSize = (18.sp * fontScale),
            lineHeight = (24.sp * fontScale)
        ),
        titleMedium = TextStyle(
            fontFamily = DefaultFont,
            fontWeight = FontWeight.SemiBold,
            fontSize = (16.sp * fontScale),
            lineHeight = (22.sp * fontScale)
        ),
        titleSmall = TextStyle(
            fontFamily = DefaultFont,
            fontWeight = FontWeight.Medium,
            fontSize = (14.sp * fontScale),
            lineHeight = (20.sp * fontScale)
        )
    )

    val colorScheme = when {
        // ОТКЛЮЧАЕМ ДИНАМИЧЕСКИЕ ТЕМЫ, ЧТОБЫ РАБОТАЛИ ВАШИ
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (isDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        isDark -> darkColorScheme(themeColors)
        else -> lightColorScheme(themeColors)
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = typography,
        content = content
    )
}