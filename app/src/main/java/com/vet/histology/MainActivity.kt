package com.vet.histology

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.vet.histology.ui.navigation.NavGraph
import com.vet.histology.ui.theme.VetTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val prefs = VetApplication.prefs
            val darkTheme by prefs.theme.getThemeFlow().collectAsState(initial = false)
            val colorScheme by prefs.theme.getColorSchemeFlow().collectAsState(initial = "classic")
            key(colorScheme) {
                VetTheme(
                    darkTheme = darkTheme,
                    colorSchemeName = colorScheme
                ) {
                    SystemUiController(isDark = darkTheme)
                    NavGraph()
                }
            }
        }
    }
}

@Suppress("DEPRECATION")
@Composable
fun SystemUiController(isDark: Boolean) {
    val view = LocalView.current
    SideEffect {
        val window = (view.context as ComponentActivity).window
        val insetsController = WindowCompat.getInsetsController(window, view)
        val color = if (isDark) Color.Black else Color.White
        window.statusBarColor = color.toArgb()
        window.navigationBarColor = color.toArgb()
        insetsController.isAppearanceLightStatusBars = !isDark
        insetsController.isAppearanceLightNavigationBars = !isDark
    }
}
