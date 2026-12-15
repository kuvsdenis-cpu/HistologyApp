package com.vet.histology.ui.utils

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.ui.unit.IntSize

object Animations {
    const val defaultDuration = 300
    val defaultEasing = FastOutSlowInEasing

    val fadeIn = fadeIn(animationSpec = tween(defaultDuration))
    val fadeOut = fadeOut(animationSpec = tween(defaultDuration))
    val slideIn = slideInVertically(
        initialOffsetY = { it / 4 },
        animationSpec = tween(defaultDuration, easing = defaultEasing)
    )
    val slideOut = slideOutVertically(
        targetOffsetY = { it / 4 },
        animationSpec = tween(defaultDuration, easing = defaultEasing)
    )
    val scaleIn = scaleIn(
        initialScale = 0.9f,
        animationSpec = spring()
    )
    val defaultTween = tween<IntSize>(defaultDuration)
}