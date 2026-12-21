package com.aistudio.romaniandaily.util

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_MY_PACKAGE_REPLACED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED -> {
                NotificationHelper.syncSchedulesIfEnabled(context)
                return
            }
        }

        val reminderType = intent.getStringExtra(NotificationHelper.EXTRA_REMINDER_TYPE)
            ?: NotificationHelper.TYPE_DAILY

        if (reminderType == NotificationHelper.TYPE_PET) {
            if (NotificationHelper.isPetReminderEnabled(context)) {
                val slot = intent.getIntExtra(
                    NotificationHelper.EXTRA_PET_SLOT,
                    NotificationHelper.SLOT_DAY
                )
                NotificationHelper.sendPetCareNotification(context, slot)
            }
        } else {
            if (NotificationHelper.isNotificationEnabled(context)) {
                NotificationHelper.sendTestNotification(
                    context = context,
                    wordRo = "Timpul pentru română!",
                    wordRu = "Пора пройти урок и порадовать питомца!"
                )
            }
        }

        // Re-arm all enabled daily & pet alarms whenever any alarm fires so one skipped alarm never breaks the chain.
        NotificationHelper.syncSchedulesIfEnabled(context)
    }
}
