package com.vet.histology.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.vet.histology.VetApplication
import com.vet.histology.utils.NotificationHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class ReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        // Проверяем, включены ли напоминания
        CoroutineScope(Dispatchers.IO).launch {
            val isEnabled = VetApplication.prefs.notifications.getReminderEnabledFlow().first()
            if (isEnabled) {
                NotificationHelper.showReminderNotification(context)
            }
        }
    }
}