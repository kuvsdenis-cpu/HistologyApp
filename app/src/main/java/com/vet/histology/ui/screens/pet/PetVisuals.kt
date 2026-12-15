package com.vet.histology.ui.screens.pet

import androidx.compose.ui.graphics.Color
import com.vet.histology.manager.PetManager

data class PetVisual(
    val emoji: String,
    val backgroundColor: Color,
    val glowColor: Color,
    val scale: Float,
    val animation: PetAnimation,
    val description: String,
    val lottieFile: String? = null,
    val loop: Boolean = true
)

sealed class PetAnimation {
    object Breathing : PetAnimation()
    object Pulsing : PetAnimation()
    object Floating : PetAnimation()
    object Happy : PetAnimation()
    object Sleeping : PetAnimation()
}

class PetVisuals(
    private val petManager: PetManager
) {
    fun getDefaultVisual(stage: Int): PetVisual = when (stage) {
        1 -> PetVisual("🧫", Color(0xFFE3F2FD), Color(0xFF42A5F5), 1.0f,
            PetAnimation.Pulsing, "Зигота - начало пути", LottieFiles.STAGE_1)
        2 -> PetVisual("🌱", Color(0xFFE8F5E9), Color(0xFF66BB6A), 1.2f,
            PetAnimation.Breathing, "Морула - первые шаги", LottieFiles.STAGE_2)
        3 -> PetVisual("🐾", Color(0xFFFFF3E0), Color(0xFFFFA726), 1.5f,
            PetAnimation.Floating, "Атласный зверь - сила знаний", LottieFiles.STAGE_3)
        4 -> PetVisual("✨", Color(0xFFFFF8E1), Color(0xFFFFD54F), 1.8f,
            PetAnimation.Floating, "Просветленный - мудрость", LottieFiles.STAGE_4)
        else -> PetVisual("❓", Color.Gray, Color.Gray, 1.0f,
            PetAnimation.Breathing, "Неизвестно")
    }

    fun getPetVisual(stage: Int, isGolden: Boolean, energy: Int): PetVisual {
        val base = getDefaultVisual(stage)
        return when {
            isGolden -> base.copy(
                emoji = "👑",
                glowColor = Color(0xFFFFD700),
                backgroundColor = Color(0xFFFFF8E1),
                animation = PetAnimation.Floating,
                lottieFile = LottieFiles.stage(stage, true)
            )
            energy < 20 -> base.copy(
                animation = PetAnimation.Sleeping,
                emoji = "😴",
                lottieFile = LottieFiles.SLEEP
            )
            else -> base
        }
    }

    fun getStageAnimation(stage: Int): PetAnimation = when (stage) {
        1 -> PetAnimation.Pulsing
        2 -> PetAnimation.Breathing
        3 -> PetAnimation.Floating
        4 -> PetAnimation.Floating
        else -> PetAnimation.Breathing
    }
}