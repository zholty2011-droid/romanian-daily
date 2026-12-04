package com.aistudio.romaniandaily.ui.components

import android.Manifest
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aistudio.romaniandaily.ui.theme.AppPalette
import com.aistudio.romaniandaily.util.NotificationHelper

@Composable
fun ReminderSettingsCard(
    petName: String = "",
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var hasPermission by remember { mutableStateOf(NotificationHelper.hasNotificationPermission(context)) }
    var dailyEnabled by remember { mutableStateOf(NotificationHelper.isNotificationEnabled(context)) }
    var petEnabled by remember { mutableStateOf(NotificationHelper.isPetReminderEnabled(context)) }
    var timePair by remember { mutableStateOf(NotificationHelper.getNotificationTime(context)) }
    var showTimeDialog by remember { mutableStateOf(false) }
    var pendingAction by remember { mutableStateOf<(() -> Unit)?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasPermission = granted
        if (granted) {
            NotificationHelper.syncSchedulesIfEnabled(context)
            pendingAction?.invoke()
            pendingAction = null
        } else {
            dailyEnabled = false
            petEnabled = false
            NotificationHelper.setNotificationEnabled(context, false)
            NotificationHelper.setPetReminderEnabled(context, false)
            Toast.makeText(
                context,
                "Разрешите уведомления в настройках телефона для напоминаний.",
                Toast.LENGTH_SHORT
            ).show()
            pendingAction = null
        }
    }

    fun ensurePermissionThen(action: () -> Unit) {
        if (NotificationHelper.hasNotificationPermission(context)) {
            hasPermission = true
            action()
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pendingAction = action
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            action()
        }
    }

    val formattedTime = String.format("%02d:%02d", timePair.first, timePair.second)
    val scheme = MaterialTheme.colorScheme

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = scheme.surface,
        modifier = modifier
            .fillMaxWidth()
            .testTag("reminder_settings_card"),
        border = BorderStroke(1.dp, scheme.outline.copy(alpha = 0.7f))
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                IconBadge(
                    icon = Icons.Rounded.NotificationsActive,
                    tint = scheme.primary,
                    background = scheme.primaryContainer,
                    size = 38.dp
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "УВЕДОМЛЕНИЯ И НАПОМИНАНИЯ",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = scheme.primary,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = if (hasPermission) "Уведомления разрешены" else "Требуется разрешение на уведомления",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (hasPermission) AppPalette.success else scheme.secondary
                    )
                }
            }

            // Daily study reminder
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Ежедневный урок",
                        style = MaterialTheme.typography.titleSmall,
                        color = scheme.onSurface
                    )
                    Text(
                        text = "Напомнить в $formattedTime о практике и серии",
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = dailyEnabled && hasPermission,
                    onCheckedChange = { checked ->
                        if (checked) {
                            ensurePermissionThen {
                                dailyEnabled = true
                                NotificationHelper.setNotificationEnabled(context, true)
                                Toast.makeText(
                                    context,
                                    "Напоминание включено на $formattedTime",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        } else {
                            dailyEnabled = false
                            NotificationHelper.setNotificationEnabled(context, false)
                        }
                    },
                    modifier = Modifier.testTag("daily_reminder_switch")
                )
            }

            // Time selector row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(scheme.surfaceVariant.copy(alpha = 0.6f))
                    .clickable { showTimeDialog = true }
                    .padding(horizontal = 14.dp, vertical = 10.dp)
                    .testTag("reminder_time_button"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Schedule,
                        contentDescription = null,
                        tint = scheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Время напоминания",
                        style = MaterialTheme.typography.bodyMedium,
                        color = scheme.onSurface
                    )
                }
                Text(
                    text = formattedTime,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = scheme.primary
                )
            }

            // Tamagotchi pet care reminder
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Pets,
                        contentDescription = null,
                        tint = scheme.secondary,
                        modifier = Modifier.size(18.dp)
                    )
                    Column {
                        Text(
                            text = "Забота о питомце",
                            style = MaterialTheme.typography.titleSmall,
                            color = scheme.onSurface
                        )
                        val petLabel = if (petName.isNotBlank()) petName else "питомец"
                        Text(
                            text = "Напомнит, когда $petLabel проголодается",
                            style = MaterialTheme.typography.bodySmall,
                            color = scheme.onSurfaceVariant
                        )
                    }
                }
                Switch(
                    checked = petEnabled && hasPermission,
                    onCheckedChange = { checked ->
                        if (checked) {
                            ensurePermissionThen {
                                petEnabled = true
                                NotificationHelper.setPetReminderEnabled(context, true)
                                Toast.makeText(
                                    context,
                                    "Напоминания о питомце включены!",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        } else {
                            petEnabled = false
                            NotificationHelper.setPetReminderEnabled(context, false)
                        }
                    },
                    modifier = Modifier.testTag("pet_reminder_switch")
                )
            }

            Button(
                onClick = {
                    ensurePermissionThen {
                        NotificationHelper.sendTestNotification(context)
                        Toast.makeText(context, "Уведомление отправлено!", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("test_notification_button"),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = scheme.primaryContainer,
                    contentColor = scheme.primary
                )
            ) {
                Text("Проверить уведомление сейчас", fontWeight = FontWeight.Bold)
            }
        }
    }

    if (showTimeDialog) {
        var editHour by remember { mutableIntStateOf(timePair.first) }
        var editMinute by remember { mutableIntStateOf(timePair.second) }

        AlertDialog(
            onDismissRequest = { showTimeDialog = false },
            title = { Text("Время напоминания") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Выберите удобный час или быстрый пресет:",
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(9 to 0, 13 to 0, 19 to 0, 21 to 0).forEach { (h, m) ->
                            val label = String.format("%02d:%02d", h, m)
                            val isSel = editHour == h && editMinute == m
                            FilterChip(
                                selected = isSel,
                                onClick = {
                                    editHour = h
                                    editMinute = m
                                },
                                label = { Text(label, fontSize = 12.sp) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Час", style = MaterialTheme.typography.labelSmall)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                TextButton(onClick = { editHour = (editHour + 23) % 24 }) { Text("−", fontSize = 20.sp) }
                                Text(
                                    text = String.format("%02d", editHour),
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                TextButton(onClick = { editHour = (editHour + 1) % 24 }) { Text("+", fontSize = 20.sp) }
                            }
                        }
                        Text(":", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Минуты", style = MaterialTheme.typography.labelSmall)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                TextButton(onClick = { editMinute = (editMinute + 45) % 60 }) { Text("−", fontSize = 20.sp) }
                                Text(
                                    text = String.format("%02d", editMinute),
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                TextButton(onClick = { editMinute = (editMinute + 15) % 60 }) { Text("+", fontSize = 20.sp) }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        timePair = editHour to editMinute
                        NotificationHelper.setNotificationTime(context, editHour, editMinute)
                        if (dailyEnabled) {
                            ensurePermissionThen {
                                NotificationHelper.scheduleDailyReminder(context)
                            }
                        }
                        showTimeDialog = false
                    }
                ) {
                    Text("Сохранить")
                }
            },
            dismissButton = {
                TextButton(onClick = { showTimeDialog = false }) {
                    Text("Отмена")
                }
            }
        )
    }
}
