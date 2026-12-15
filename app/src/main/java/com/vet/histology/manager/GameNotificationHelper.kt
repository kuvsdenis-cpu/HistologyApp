package com.vet.histology.manager

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.vet.histology.MainActivity
import com.vet.histology.R
import com.vet.histology.ui.navigation.Screen

/**
 * Класс для управления игровыми уведомлениями.
 *
 * @param context Контекст приложения
 */
class GameNotificationHelper(
    private val context: Context
) {

    companion object {
        /** ID канала для игровых уведомлений */
        const val CHANNEL_ID_GAME = "histopet_game"
        /** ID канала для мудрости */
        const val CHANNEL_ID_WISDOM = "histopet_wisdom"
        /** ID канала для квестов */
        const val CHANNEL_ID_QUESTS = "histopet_quests"
        /** ID уведомления для ежедневных квестов */
        const val NOTIFICATION_ID_DAILY = 1001
        /** ID уведомления для мудрости */
        const val NOTIFICATION_ID_WISDOM = 1002
        /** ID уведомления для квеста */
        const val NOTIFICATION_ID_QUEST = 1003
        /** ID уведомления для энергии */
        const val NOTIFICATION_ID_ENERGY = 1004
        /** ID уведомления для эволюции */
        const val NOTIFICATION_ID_EVOLUTION = 1005
        /** ID уведомления для рецепта */
        const val NOTIFICATION_ID_RECIPE = 1006
    }

    private val notificationManager: NotificationManager by lazy {
        context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    }

    init {
        createNotificationChannels()
    }

    /**
     * Создает каналы уведомлений для Android 8.0+.
     */
    private fun createNotificationChannels() {
        // Канал для игровых уведомлений
        val gameChannel = android.app.NotificationChannel(
            CHANNEL_ID_GAME,
            "HistoPet Game",
            android.app.NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Уведомления об игровых событиях"
            setVibrationPattern(longArrayOf(0, 500, 200, 500))
            enableLights(true)
            lightColor = android.graphics.Color.GREEN
        }
        notificationManager.createNotificationChannel(gameChannel)

        // Канал для мудрости
        val wisdomChannel = android.app.NotificationChannel(
            CHANNEL_ID_WISDOM,
            "HistoPet Мудрость",
            android.app.NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = "Ежедневные факты и мудрости"
        }
        notificationManager.createNotificationChannel(wisdomChannel)

        // Канал для квестов
        val questsChannel = android.app.NotificationChannel(
            CHANNEL_ID_QUESTS,
            "HistoPet Квесты",
            android.app.NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Уведомления о квестах"
            setVibrationPattern(longArrayOf(0, 500, 200, 500))
            enableLights(true)
            lightColor = android.graphics.Color.BLUE
        }
        notificationManager.createNotificationChannel(questsChannel)
    }

    /**
     * Создает PendingIntent для перехода в определенный экран.
     *
     * @param route Маршрут для навигации
     * @return PendingIntent
     */
    private fun getPendingIntent(route: String): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra("navigate_to", route)
        }
        return PendingIntent.getActivity(
            context,
            route.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    /**
     * Показывает уведомление о низкой энергии.
     */
    fun showEnergyLowNotification() {
        val intent = getPendingIntent(Screen.Pet.route)
        val notification = NotificationCompat.Builder(context, CHANNEL_ID_GAME)
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentTitle("⚡ Энергия на исходе!")
            .setContentText("У твоего питомца заканчивается энергия. Просмотри несколько слайдов, чтобы восстановить ATP!")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(intent)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(NOTIFICATION_ID_ENERGY, notification)
    }

    /**
     * Показывает ежедневное уведомление с мудростью.
     *
     * @param fact Текст факта
     */
    fun showDailyWisdomNotification(fact: String) {
        val intent = getPendingIntent(Screen.PetWisdom.route)
        val notification = NotificationCompat.Builder(context, CHANNEL_ID_WISDOM)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("🧠 Мудрость от питомца")
            .setContentText(fact)
            .setStyle(NotificationCompat.BigTextStyle().bigText(fact))
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setContentIntent(intent)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(NOTIFICATION_ID_WISDOM, notification)
    }

    /**
     * Показывает уведомление о выполненном квесте.
     *
     * @param questTitle Название квеста
     */
    fun showQuestCompletedNotification(questTitle: String) {
        val intent = getPendingIntent(Screen.PetQuests.route)
        val notification = NotificationCompat.Builder(context, CHANNEL_ID_QUESTS)
            .setSmallIcon(android.R.drawable.ic_menu_my_calendar)
            .setContentTitle("🎉 Квест выполнен!")
            .setContentText("Ты выполнил квест '$questTitle'! Награда получена!")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(intent)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(NOTIFICATION_ID_QUEST, notification)
    }

    /**
     * Показывает уведомление об эволюции питомца.
     *
     * @param stageName Название стадии
     * @param emoji Эмодзи для уведомления
     */
    fun showEvolutionNotification(stageName: String, emoji: String = "🎉") {
        val intent = getPendingIntent(Screen.Pet.route)
        val notification = NotificationCompat.Builder(context, CHANNEL_ID_GAME)
            .setSmallIcon(android.R.drawable.ic_menu_my_calendar)
            .setContentTitle("$emoji Эволюция!")
            .setContentText("Твой питомец достиг стадии: $stageName!")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(intent)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(NOTIFICATION_ID_EVOLUTION, notification)
    }

    /**
     * Показывает уведомление о новом рецепте.
     *
     * @param recipeName Название рецепта
     */
    fun showNewRecipeNotification(recipeName: String) {
        val intent = getPendingIntent(Screen.PetLab.route)
        val notification = NotificationCompat.Builder(context, CHANNEL_ID_GAME)
            .setSmallIcon(android.R.drawable.ic_menu_my_calendar)
            .setContentTitle("🔬 Новый рецепт!")
            .setContentText("Открыт рецепт: $recipeName. Создай новую часть тела!")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(intent)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(NOTIFICATION_ID_RECIPE, notification)
    }

    /**
     * Показывает уведомление о новых ежедневных квестах.
     */
    fun showDailyQuestsNotification() {
        val intent = getPendingIntent(Screen.PetQuests.route)
        val notification = NotificationCompat.Builder(context, CHANNEL_ID_QUESTS)
            .setSmallIcon(android.R.drawable.ic_menu_my_calendar)
            .setContentTitle("📋 Новые квесты!")
            .setContentText("Сегодняшние квесты готовы! Загляни, чтобы получить награды.")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(intent)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(NOTIFICATION_ID_DAILY, notification)
    }

    /**
     * Показывает уведомление о голодном питомце.
     *
     * @param petName Имя питомца
     */
    fun showPetHungryNotification(petName: String) {
        val intent = getPendingIntent(Screen.Pet.route)
        val notification = NotificationCompat.Builder(context, CHANNEL_ID_GAME)
            .setSmallIcon(android.R.drawable.ic_menu_my_calendar)
            .setContentTitle("🍎 $petName голоден!")
            .setContentText("Твой питомец проголодался. Покорми его!")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(intent)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(NOTIFICATION_ID_ENERGY + 1, notification)
    }

    /**
     * Отменяет все игровые уведомления.
     */
    fun cancelAllGameNotifications() {
        notificationManager.cancelAll()
    }

    /**
     * Отменяет конкретное уведомление.
     *
     * @param id ID уведомления
     */
    fun cancelNotification(id: Int) {
        notificationManager.cancel(id)
    }
}