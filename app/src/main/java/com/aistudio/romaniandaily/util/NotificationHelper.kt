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
    private const val FRIEND_CHANNEL_ID = "romanian_friend_notifications"
    private const val FRIEND_CHANNEL_NAME = "Уведомления от друзей"

    private const val PREFS_NAME = "romanian_notifications_prefs"
    private const val KEY_ENABLED = "notifications_enabled"
    private const val KEY_PET_REMINDER_ENABLED = "pet_notifications_enabled"
    private const val KEY_PET_FREQUENCY = "pet_notifications_per_day"
    private const val KEY_HOUR = "notification_hour"
    private const val KEY_MINUTE = "notification_minute"
    private const val KEY_SHOWN_FRIEND_NOTIFS = "shown_friend_notification_ids"

    const val EXTRA_REMINDER_TYPE = "reminder_type"
    const val EXTRA_PET_SLOT = "pet_slot"
    const val TYPE_DAILY = "daily"
    const val TYPE_PET = "pet"

    const val SLOT_MORNING = 0
    const val SLOT_DAY = 1
    const val SLOT_EVENING = 2

    private const val REQ_CODE_DAILY = 1002
    private const val REQ_CODE_PET_MORNING = 1011
    private const val REQ_CODE_PET_DAY = 1012
    private const val REQ_CODE_PET_EVENING = 1013
    private const val REQ_CODE_LEGACY_PET = 1003

    private data class PetSlot(val id: Int, val reqCode: Int, val notifId: Int, val hour: Int, val minute: Int)

    private val allPetSlots = listOf(
        PetSlot(SLOT_MORNING, REQ_CODE_PET_MORNING, 1011, 10, 0),
        PetSlot(SLOT_DAY, REQ_CODE_PET_DAY, 1012, 14, 30),
        PetSlot(SLOT_EVENING, REQ_CODE_PET_EVENING, 1013, 20, 30)
    )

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
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Частые напоминания от питомца, чтобы не забывать о практике"
            }
            val friendChannel = NotificationChannel(
                FRIEND_CHANNEL_ID,
                FRIEND_CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Прогресс, напоминания и поддержка от друзей по учёбе"
            }
            manager.createNotificationChannel(dailyChannel)
            manager.createNotificationChannel(petChannel)
            manager.createNotificationChannel(friendChannel)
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
        if (enabled) schedulePetCareReminders(context) else cancelPetCareReminders(context)
    }

    fun getPetRemindersPerDay(context: Context): Int {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getInt(KEY_PET_FREQUENCY, 3).coerceIn(1, 3)
    }

    fun setPetRemindersPerDay(context: Context, perDay: Int) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putInt(KEY_PET_FREQUENCY, perDay.coerceIn(1, 3)).apply()
        if (isPetReminderEnabled(context)) {
            schedulePetCareReminders(context)
        }
    }

    fun activePetScheduleLabel(perDay: Int): String = when (perDay.coerceIn(1, 3)) {
        1 -> "14:30"
        2 -> "10:00 · 20:30"
        else -> "10:00 · 14:30 · 20:30"
    }

    private fun activePetSlots(perDay: Int): List<PetSlot> = when (perDay.coerceIn(1, 3)) {
        1 -> listOf(allPetSlots[1])
        2 -> listOf(allPetSlots[0], allPetSlots[2])
        else -> allPetSlots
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
        } else {
            cancelDailyReminder(context)
        }
        if (isPetReminderEnabled(context)) {
            schedulePetCareReminders(context)
        } else {
            cancelPetCareReminders(context)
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

    fun sendPetCareNotification(context: Context, slot: Int = SLOT_DAY) {
        initNotificationChannel(context)
        val pet = PetPreferences.load(context)
        val daySeed = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        val title: String
        val body: String
        if (pet.isAdopted) {
            val icon = pet.species?.emoji ?: "🐾"
            val name = pet.name
            val stats = "Сытость ${pet.hunger}% · Радость ${pet.happiness}% · Ур. ${pet.level}"
            val pair = when (slot) {
                SLOT_MORNING -> listOf(
                    "$icon $name желает доброго утра!" to "Начни день с 5 минут румынского — $name уже готов учить слова! $stats",
                    "$icon Bună dimineața от $name!" to "Новые слова и фразы уже ждут. Зайди на пару минут! $stats",
                    "$icon $name проснулся и зовёт тебя!" to "Повторим пару слов утром, чтобы всё запомнилось надолго. $stats"
                )
                SLOT_EVENING -> listOf(
                    "$icon $name ждёт перед сном!" to "Не забудь про сегодняшнюю серию — даже один этап порадует питомца! $stats",
                    "$icon $name проголодался к вечеру!" to "Загляни покормить $name и заработай монеты 🪙 в мини-игре! $stats",
                    "$icon Пора завершить день с $name!" to "Закрепи выученные слова на слух и сохрани ударный режим. $stats"
                )
                else -> listOf(
                    when {
                        pet.hunger < 55 -> "$icon $name проголодался!"
                        pet.happiness < 55 -> "$icon $name скучает по играм!"
                        else -> "$icon $name зовёт поиграть!"
                    } to "Сделай короткий перерыв на румынский и порадуй питомца. $stats",
                    "$icon Как дела? — спрашивает $name!" to "Мини-игра со словами принесёт монеты 🪙 и XP. $stats",
                    "$icon Не забывай про $name!" to "Пара минут практики днём творит чудеса. Заходи! $stats"
                )
            }
            val chosen = pair[(daySeed + slot) % pair.size]
            title = chosen.first
            body = chosen.second
        } else {
            title = when (slot) {
                SLOT_MORNING -> "🐾 Доброе утро! Пора выучить пару слов"
                SLOT_EVENING -> "🐾 Не забудь про румынский сегодня!"
                else -> "🐾 Загляни в Romanian Daily!"
            }
            body = "Выбери своего карпатского питомца — он будет напоминать о занятиях и радовать бонусами!"
        }
        val notifId = allPetSlots.find { it.id == slot }?.notifId ?: 1012
        dispatchNotification(
            context = context,
            channelId = PET_CHANNEL_ID,
            notificationId = notifId,
            title = title,
            body = body
        )
    }

    fun sendFriendNotification(
        context: Context,
        notifDocId: String,
        senderName: String,
        message: String,
        kind: String
    ) {
        if (notifDocId.isNotBlank() && hasShownFriendNotification(context, notifDocId)) return
        initNotificationChannel(context)
        val prefix = when (kind) {
            "DAY_DONE" -> "🎉 "
            "STREAK" -> "🔥 "
            "CHEER" -> "👏 "
            "FRIEND_REQUEST" -> "👋 "
            "FRIEND_ACCEPTED" -> "🤝 "
            else -> "🔔 "
        }
        val title = "$prefix${senderName.ifBlank { "Друг" }}"
        dispatchNotification(
            context = context,
            channelId = FRIEND_CHANNEL_ID,
            notificationId = 2000 + (notifDocId.hashCode() and 0x0FFF),
            title = title,
            body = message
        )
        if (notifDocId.isNotBlank()) {
            markFriendNotificationShown(context, notifDocId)
        }
    }

    fun hasShownFriendNotification(context: Context, notifDocId: String): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val ids = prefs.getStringSet(KEY_SHOWN_FRIEND_NOTIFS, emptySet()) ?: emptySet()
        return notifDocId in ids
    }

    private fun markFriendNotificationShown(context: Context, notifDocId: String) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val current = (prefs.getStringSet(KEY_SHOWN_FRIEND_NOTIFS, emptySet()) ?: emptySet()).toMutableList()
        if (notifDocId !in current) {
            current.add(notifDocId)
            val trimmed = if (current.size > 120) current.takeLast(120) else current
            prefs.edit().putStringSet(KEY_SHOWN_FRIEND_NOTIFS, trimmed.toSet()).apply()
        }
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
            .setPriority(NotificationCompat.PRIORITY_HIGH)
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
        scheduleFixedDailyAlarm(
            context = context,
            reqCode = REQ_CODE_DAILY,
            type = TYPE_DAILY,
            slot = -1,
            hour = hour,
            minute = minute
        )
    }

    fun cancelDailyReminder(context: Context) {
        cancelAlarm(context, REQ_CODE_DAILY)
    }

    /** Schedules redundant daily pet reminders so losing one alarm never stops notifications. */
    fun schedulePetCareReminders(context: Context) {
        cancelAlarm(context, REQ_CODE_LEGACY_PET)
        val perDay = getPetRemindersPerDay(context)
        val active = activePetSlots(perDay)
        val activeIds = active.map { it.id }.toSet()

        allPetSlots.forEach { slot ->
            if (slot.id in activeIds) {
                scheduleFixedDailyAlarm(
                    context = context,
                    reqCode = slot.reqCode,
                    type = TYPE_PET,
                    slot = slot.id,
                    hour = slot.hour,
                    minute = slot.minute
                )
            } else {
                cancelAlarm(context, slot.reqCode)
            }
        }
    }

    fun cancelPetCareReminders(context: Context) {
        cancelAlarm(context, REQ_CODE_LEGACY_PET)
        allPetSlots.forEach { cancelAlarm(context, it.reqCode) }
    }

    private fun scheduleFixedDailyAlarm(
        context: Context,
        reqCode: Int,
        type: String,
        slot: Int,
        hour: Int,
        minute: Int
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra(EXTRA_REMINDER_TYPE, type)
            if (slot >= 0) putExtra(EXTRA_PET_SLOT, slot)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            reqCode,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val now = Calendar.getInstance()
        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            // Keep at least a 60s buffer so re-scheduling right inside onReceive pushes to tomorrow.
            if (timeInMillis <= now.timeInMillis + 60_000L) {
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

    private fun cancelAlarm(context: Context, reqCode: Int) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, ReminderReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            reqCode,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        alarmManager.cancel(pendingIntent)
    }
}
