package com.vet.histology.utils

import android.content.Context
import android.media.MediaPlayer
import com.vet.histology.R

object SoundUtils {

    fun playClick(context: Context) {
        try {
            MediaPlayer.create(context, R.raw.click)?.start()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun playAchievementUnlock(context: Context) {
        try {
            MediaPlayer.create(context, R.raw.achievement_unlock)?.start()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun release() {
        // Ничего не делаем
    }
}