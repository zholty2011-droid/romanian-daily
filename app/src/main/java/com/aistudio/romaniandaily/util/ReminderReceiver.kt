package com.aistudio.romaniandaily.util

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val reminderType = intent.getStringExtra(NotificationHelper.EXTRA_REMINDER_TYPE)
            ?: NotificationHelper.TYPE_DAILY

        if (reminderType == NotificationHelper.TYPE_PET) {
            if (NotificationHelper.isPetReminderEnabled(context)) {
                NotificationHelper.sendPetCareNotification(context)
                NotificationHelper.schedulePetCareReminder(context, delayHours = 8)
            }
        } else {
            if (NotificationHelper.isNotificationEnabled(context)) {
                NotificationHelper.sendTestNotification(
                    context = context,
                    wordRo = "Timpul pentru română!",
                    wordRu = "Пора пройти урок и порадовать питомца!"
                )
                NotificationHelper.scheduleDailyReminder(context)
            }
        }
    }
}
