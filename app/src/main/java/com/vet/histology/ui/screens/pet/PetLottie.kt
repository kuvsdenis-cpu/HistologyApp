package com.vet.histology.ui.screens.pet

import androidx.compose.foundation.layout.Box
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition

/**
 * Пути к Lottie-файлам в assets.
 * Файлы лежат в app/src/main/assets/lottie/.
 */
object LottieFiles {
    const val STAGE_1 = "lottie/stage1_zygote.json"
    const val STAGE_2 = "lottie/stage2_morula.json"
    const val STAGE_3 = "lottie/stage3_beast.json"
    const val STAGE_4 = "lottie/stage4_enlightened.json"

    const val GOLDEN_1 = "lottie/golden_stage1.json"
    const val GOLDEN_2 = "lottie/golden_stage2.json"
    const val GOLDEN_3 = "lottie/golden_stage3.json"
    const val GOLDEN_4 = "lottie/golden_stage4.json"

    const val HAPPY = "lottie/animation_happy.json"
    const val FEED = "lottie/animation_feed.json"
    const val EVOLUTION = "lottie/animation_evolution.json"
    const val SLEEP = "lottie/animation_sleep.json"

    /** Idle-цикл по стадии и скину */
    fun stage(stage: Int, isGolden: Boolean): String = when (stage) {
        1 -> if (isGolden) GOLDEN_1 else STAGE_1
        2 -> if (isGolden) GOLDEN_2 else STAGE_2
        3 -> if (isGolden) GOLDEN_3 else STAGE_3
        else -> if (isGolden) GOLDEN_4 else STAGE_4
    }

    /** Однократная событийная анимация по PetAction */
    fun event(action: PetAction): String = when (action) {
        PetAction.Feed -> FEED
        PetAction.Play -> HAPPY
        PetAction.Evolve -> EVOLUTION
    }
}

/**
 * Lottie-вью питомца.
 *
 * action == null  → крутится idle-цикл из [PetVisual.lottieFile];
 * action != null  → однократно проигрывается событийная анимация;
 * fallback: emoji, если композиция не загрузилась.
 *
 * ИСПРАВЛЕНО: key(file) гарантирует пересоздание композиции при смене
 * файла анимации (например, с idle на feed). Без этого анимация Feed
 * могла не проигрываться из-за кэширования старой композиции.
 */
@Composable
fun PetLottieView(
    visual: PetVisual,
    action: PetAction?,
    modifier: Modifier = Modifier
) {
    val file = action?.let { LottieFiles.event(it) } ?: visual.lottieFile

    if (file == null) {
        Box(modifier = modifier, contentAlignment = Alignment.Center) {
            Text(visual.emoji)
        }
        return
    }

    // key(file) заставляет Compose пересоздать композицию при смене анимации
    key(file) {
        val composition by rememberLottieComposition(LottieCompositionSpec.Asset(file))
        val state = animateLottieCompositionAsState(
            composition = composition,
            iterations = if (action == null && visual.loop) {
                LottieConstants.IterateForever
            } else {
                1
            },
            restartOnPlay = true
        )

        Box(modifier = modifier, contentAlignment = Alignment.Center) {
            if (composition != null) {
                LottieAnimation(
                    composition = composition,
                    progress = { state.progress }
                )
            } else {
                // Файл отсутствует или ещё грузится — emoji-фолбэк
                Text(visual.emoji)
            }
        }
    }
}