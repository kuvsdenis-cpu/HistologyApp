package com.example.game.review

import android.app.Activity

/**
 * Заглушка: Google Play In-App Review удалён.
 * Окно "Оцените приложение" больше не показывается.
 * Сигнатура сохранена, чтобы вызов из LastForestViewModel компилировался.
 */
object PlayReviewHelper {
    fun maybeRequestInAppReview(
        activity: Activity?,
        totalTimePlayedMs: Long = 0L,
        alreadyRequested: Boolean = false,
        onReviewFlowAttempted: (() -> Any?)? = null
    ) {
        // no-op
    }
}
