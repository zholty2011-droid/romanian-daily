package com.aistudio.romaniandaily.ui.screens

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Upload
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
import com.aistudio.romaniandaily.ui.components.IconBadge
import com.aistudio.romaniandaily.ui.components.ReminderSettingsCard
import com.aistudio.romaniandaily.ui.components.TopBackButton
import com.aistudio.romaniandaily.ui.theme.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SettingsScreen(
    currentSpeechRate: Float,
    isDarkTheme: Boolean,
    onSpeechRateChange: (Float) -> Unit,
    onTestSound: () -> Unit,
    onToggleTheme: () -> Unit,
    onResetProgress: () -> Unit,
    onBack: () -> Unit,
    petName: String = "",
    lastBackupLabel: String? = null,
    onExportJson: (suspend () -> String)? = null,
    onImportJson: (suspend (String) -> Result<String>)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var rate by remember { mutableFloatStateOf(currentSpeechRate) }
    var showResetDialog by remember { mutableStateOf(false) }
    var savedBackupLabel by remember(lastBackupLabel) { mutableStateOf(lastBackupLabel) }
    var backupStatus by remember { mutableStateOf<Pair<Boolean, String>?>(null) }
    var isBackupBusy by remember { mutableStateOf(false) }
    val scrollState = rememberScrollState()

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri == null || onExportJson == null) return@rememberLauncherForActivityResult
        isBackupBusy = true
        scope.launch {
            try {
                val json = onExportJson()
                withContext(Dispatchers.IO) {
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(json.toByteArray(Charsets.UTF_8))
                    } ?: error("Не удалось открыть файл для записи")
                }
                val nowLabel = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(Date())
                savedBackupLabel = nowLabel
                backupStatus = true to "Копия сохранена ($nowLabel). Теперь приложение можно безопасно обновлять."
                Toast.makeText(context, "Резервная копия сохранена!", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                backupStatus = false to "Ошибка сохранения: ${e.message ?: "попробуйте другую папку"}"
                Toast.makeText(context, "Не удалось сохранить копию", Toast.LENGTH_SHORT).show()
            } finally {
                isBackupBusy = false
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null || onImportJson == null) return@rememberLauncherForActivityResult
        isBackupBusy = true
        scope.launch {
            try {
                val json = withContext(Dispatchers.IO) {
                    context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
                        ?: error("Не удалось прочитать файл")
                }
                val res = onImportJson(json)
                res.fold(
                    onSuccess = { summary ->
                        backupStatus = true to summary
                        Toast.makeText(context, "Прогресс восстановлен!", Toast.LENGTH_LONG).show()
                    },
                    onFailure = { err ->
                        backupStatus = false to (err.message ?: "Неверный файл копии")
                        Toast.makeText(context, "Ошибка восстановления", Toast.LENGTH_SHORT).show()
                    }
                )
            } catch (e: Exception) {
                backupStatus = false to "Ошибка чтения файла: ${e.message ?: "попробуйте другой файл"}"
            } finally {
                isBackupBusy = false
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        TopBackButton(onBack = onBack)

        Text(
            text = "Настройки",
            style = MaterialTheme.typography.displayMedium,
            color = MaterialTheme.colorScheme.onBackground
        )

        // Backup & Restore Card (prevents losing progress when reinstalling/updating APK)
        if (onExportJson != null && onImportJson != null) {
            val scheme = MaterialTheme.colorScheme
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = scheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("backup_settings_card"),
                border = BorderStroke(1.dp, scheme.primary.copy(alpha = 0.45f))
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
                            icon = Icons.Rounded.Backup,
                            tint = scheme.primary,
                            background = scheme.primaryContainer,
                            size = 38.dp
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "РЕЗЕРВНАЯ КОПИЯ ПРОГРЕССА",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = scheme.primary,
                                letterSpacing = 1.sp
                            )
                            Text(
                                text = savedBackupLabel?.let { "Последняя копия: $it" }
                                    ?: "Копия ещё не сохранялась",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (savedBackupLabel != null) AppPalette.success else scheme.onSurfaceVariant
                            )
                        }
                    }

                    Text(
                        text = "Сохраните прогресс (дни, слова, серию, статистику и питомца) в файл перед удалением или ручным обновлением приложения — после установки восстановите всё в одно нажатие.",
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant
                    )

                    backupStatus?.let { (ok, msg) ->
                        val bg = if (ok) AppPalette.success.copy(alpha = 0.14f) else scheme.error.copy(alpha = 0.14f)
                        val fg = if (ok) AppPalette.success else scheme.error
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(bg)
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = msg,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium,
                                color = fg
                            )
                        }
                    }

                    Button(
                        onClick = {
                            val date = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
                            exportLauncher.launch("romanian_daily_backup_$date.json")
                        },
                        enabled = !isBackupBusy,
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("backup_export_button"),
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = scheme.primary,
                            contentColor = scheme.onPrimary
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Upload,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Сохранить копию в файл", fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = {
                            importLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                        },
                        enabled = !isBackupBusy,
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("backup_import_button"),
                        shape = CircleShape,
                        border = BorderStroke(1.dp, scheme.primary.copy(alpha = 0.6f))
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Download,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Восстановить из файла", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // TTS Speech Rate Card
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth(),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f))
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "ОЗВУЧКА",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Скорость речи",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${String.format("%.2f", rate)}x",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Slider(
                    value = rate,
                    onValueChange = {
                        rate = it
                        onSpeechRateChange(it)
                    },
                    valueRange = 0.5f..1.3f,
                    steps = 8,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("speech_rate_slider")
                )

                Spacer(modifier = Modifier.height(6.dp))
                Button(
                    onClick = onTestSound,
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("test_sound_button"),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Text("Проверить звук", fontWeight = FontWeight.Bold)
                }
            }
        }

        // Appearance Card
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth(),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Тема оформления",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (isDarkTheme) "Тёмная тема" else "Светлая тёплая бумага",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = isDarkTheme,
                    onCheckedChange = { onToggleTheme() },
                    modifier = Modifier.testTag("theme_switch")
                )
            }
        }

        ReminderSettingsCard(petName = petName)

        // Reset progress Card
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth(),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f))
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "Сброс прогресса",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.error
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Сбросить историю, выученные слова и ударный режим.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(14.dp))
                OutlinedButton(
                    onClick = { showResetDialog = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("reset_progress_button"),
                    shape = CircleShape,
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("Сбросить весь прогресс", fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("Сбросить весь прогресс?") },
            text = { Text("Все данные об изученных словах, ошибках и днях будут обнулены.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showResetDialog = false
                        onResetProgress()
                    }
                ) {
                    Text("Сбросить", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("Отмена")
                }
            }
        )
    }
}
