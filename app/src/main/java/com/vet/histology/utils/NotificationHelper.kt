package com.vet.histology.utils

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.vet.histology.MainActivity
import com.vet.histology.R

object NotificationHelper {

    private const val CHANNEL_ID_REMINDER = "reminder_channel"
    private const val CHANNEL_ID_ACHIEVEMENT = "achievement_channel"
    private const val CHANNEL_ID_UPDATE = "update_channel"

    private const val NOTIFICATION_ID_REMINDER = 1001
    private const val NOTIFICATION_ID_ACHIEVEMENT = 1002
    private const val NOTIFICATION_ID_UPDATE = 1003

    fun createNotificationChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channels = listOf(
                NotificationChannel(
                    CHANNEL_ID_REMINDER,
                    "Напоминания об обучении",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = "Ежедневные напоминания о необходимости заниматься"
                },
                NotificationChannel(
                    CHANNEL_ID_ACHIEVEMENT,
                    "Достижения",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "Уведомления о разблокировке новых достижений"
                },
                NotificationChannel(
                    CHANNEL_ID_UPDATE,
                    "Обновления",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = "Уведомления о новых разделах и функциях"
                }
            )

            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            channels.forEach { manager.createNotificationChannel(it) }
        }
    }

    fun showReminderNotification(context: Context) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID_REMINDER)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("🧠 Время учиться!")
            .setContentText("Сегодня уже изучили новые препараты? Продолжайте обучение!")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(NOTIFICATION_ID_REMINDER, notification)
    }

    fun showAchievementNotification(context: Context, achievementName: String) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID_ACHIEVEMENT)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("🏆 Новое достижение!")
            .setContentText("Вы разблокировали: $achievementName")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(NOTIFICATION_ID_ACHIEVEMENT, notification)
    }

    fun showUpdateNotification(context: Context, title: String, message: String) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID_UPDATE)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("📢 $title")
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(NOTIFICATION_ID_UPDATE, notification)
    }
}