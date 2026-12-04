package com.aistudio.romaniandaily.util

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.aistudio.romaniandaily.MainActivity
import java.util.Calendar

object NotificationHelper {
    private const val CHANNEL_ID = "romanian_daily_reminder"
    private const val CHANNEL_NAME = "Ежедневные напоминания"
    private const val PET_CHANNEL_ID = "romanian_pet_reminder"
    private const val PET_CHANNEL_NAME = "Напоминания о питомце"

    private const val PREFS_NAME = "romanian_notifications_prefs"
    private const val KEY_ENABLED = "notifications_enabled"
    private const val KEY_PET_REMINDER_ENABLED = "pet_notifications_enabled"
    private const val KEY_HOUR = "notification_hour"
    private const val KEY_MINUTE = "notification_minute"

    const val EXTRA_REMINDER_TYPE = "reminder_type"
    const val TYPE_DAILY = "daily"
    const val TYPE_PET = "pet"

    private const val REQ_CODE_DAILY = 1002
    private const val REQ_CODE_PET = 1003

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun initNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
            val dailyChannel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Напоминания о ежедневном уроке румынского языка"
            }
            val petChannel = NotificationChannel(
                PET_CHANNEL_ID,
                PET_CHANNEL_NAME,
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Напоминания покормить питомца и сохранить серию"
            }
            manager.createNotificationChannel(dailyChannel)
            manager.createNotificationChannel(petChannel)
        }
    }

    fun isNotificationEnabled(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getBoolean(KEY_ENABLED, true)
    }

    fun setNotificationEnabled(context: Context, enabled: Boolean) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putBoolean(KEY_ENABLED, enabled).apply()
        if (enabled) scheduleDailyReminder(context) else cancelDailyReminder(context)
    }

    fun isPetReminderEnabled(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getBoolean(KEY_PET_REMINDER_ENABLED, true)
    }

    fun setPetReminderEnabled(context: Context, enabled: Boolean) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putBoolean(KEY_PET_REMINDER_ENABLED, enabled).apply()
        if (enabled) schedulePetCareReminder(context) else cancelPetCareReminder(context)
    }

    fun getNotificationTime(context: Context): Pair<Int, Int> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val hour = prefs.getInt(KEY_HOUR, 19)
        val minute = prefs.getInt(KEY_MINUTE, 0)
        return Pair(hour, minute)
    }

    fun setNotificationTime(context: Context, hour: Int, minute: Int) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putInt(KEY_HOUR, hour.coerceIn(0, 23)).putInt(KEY_MINUTE, minute.coerceIn(0, 59)).apply()
        if (isNotificationEnabled(context)) {
            scheduleDailyReminder(context)
        }
    }

    fun syncSchedulesIfEnabled(context: Context) {
        initNotificationChannel(context)
        if (!hasNotificationPermission(context)) return
        if (isNotificationEnabled(context)) {
            scheduleDailyReminder(context)
        }
        if (isPetReminderEnabled(context)) {
            schedulePetCareReminder(context)
        }
    }

    fun sendTestNotification(
        context: Context,
        wordRo: String = "Bună ziua",
        wordRu: String = "Добрый день"
    ) {
        initNotificationChannel(context)
        val pet = PetPreferences.load(context)
        val title: String
        val body: String
        if (pet.isAdopted) {
            val icon = pet.species?.emoji ?: "🐾"
            title = "$icon ${pet.name} ждёт тебя в Romanian Daily!"
            body = "Слово дня: $wordRo — $wordRu. Пройди задание и получи бонус для питомца (Ур. ${pet.level})!"
        } else {
            title = "🇷🇴 Romanian Daily: Время для румынского!"
            body = "Слово дня: $wordRo — $wordRu. Пройдите короткий урок и выберите своего питомца!"
        }
        dispatchNotification(
            context = context,
            channelId = CHANNEL_ID,
            notificationId = 1001,
            title = title,
            body = body
        )
    }

    fun sendPetCareNotification(context: Context) {
        initNotificationChannel(context)
        val pet = PetPreferences.load(context)
        val title: String
        val body: String
        if (pet.isAdopted) {
            val icon = pet.species?.emoji ?: "🐾"
            title = when {
                pet.hunger < 50 -> "$icon ${pet.name} проголодался!"
                pet.happiness < 50 -> "$icon ${pet.name} скучает по играм!"
                else -> "$icon ${pet.name} (Ур. ${pet.level}) готов к уроку!"
            }
            body = "Сытость ${pet.hunger}% · Радость ${pet.happiness}%. Пройди задания румынского, получи монеты 🪙 и порадуй питомца!"
        } else {
            title = "🐾 Пора заглянуть в Romanian Daily!"
            body = "Выберите карпатского питомца и получайте бонусы за каждый пройденный день!"
        }
        dispatchNotification(
            context = context,
            channelId = PET_CHANNEL_ID,
            notificationId = 1004,
            title = title,
            body = body
        )
    }

    private fun dispatchNotification(
        context: Context,
        channelId: String,
        notificationId: Int,
        title: String,
        body: String
    ) {
        if (!hasNotificationPermission(context)) return

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        try {
            manager?.notify(notificationId, builder.build())
        } catch (_: SecurityException) {
            // Permission not granted
        }
    }

    fun scheduleDailyReminder(context: Context) {
        val (hour, minute) = getNotificationTime(context)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra(EXTRA_REMINDER_TYPE, TYPE_DAILY)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            REQ_CODE_DAILY,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val now = Calendar.getInstance()
        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (!after(now)) {
                add(Calendar.DATE, 1)
            }
        }

        try {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                calendar.timeInMillis,
                pendingIntent
            )
        } catch (_: SecurityException) {
            // Ignored
        }
    }

    fun cancelDailyReminder(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, ReminderReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            REQ_CODE_DAILY,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        alarmManager.cancel(pendingIntent)
    }

    fun schedulePetCareReminder(context: Context, delayHours: Int = 6) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra(EXTRA_REMINDER_TYPE, TYPE_PET)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            REQ_CODE_PET,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val triggerAtMillis = System.currentTimeMillis() + delayHours * 3_600_000L
        try {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                pendingIntent
            )
        } catch (_: SecurityException) {
            // Ignored
        }
    }

    fun cancelPetCareReminder(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, ReminderReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            REQ_CODE_PET,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        alarmManager.cancel(pendingIntent)
    }
}
