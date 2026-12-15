package com.vet.histology.utils

import android.view.View
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.platform.LocalView
import com.vet.histology.VetApplication
import com.vet.histology.utils.HapticUtils
import com.vet.histology.utils.SoundUtils // <--- ВОТ ЗДЕСЬ ПРАВИЛЬНЫЙ ПУТЬ

/**
 * Универсальный модификатор для кнопок и кликабельных элементов.
 * Автоматически воспроизводит звук и вибрацию, учитывая настройки пользователя.
 */
@Composable
fun Modifier.clickWithFeedback(
    enabled: Boolean = true,
    onClick: () -> Unit
): Modifier = composed {
    val view = LocalView.current
    val prefs = VetApplication.prefs

    val isSoundEnabled by prefs.theme.getSoundEnabledFlow().collectAsState(initial = true)
    val isVibrationEnabled by prefs.theme.getVibrationEnabledFlow().collectAsState(initial = true)

    val interactionSource = remember { MutableInteractionSource() }

    clickable(
        interactionSource = interactionSource,
        indication = null,
        enabled = enabled,
        onClick = {
            if (isSoundEnabled) SoundUtils.playClick(view.context)
            if (isVibrationEnabled) HapticUtils.performClick(view)
            onClick()
        }
    )
}