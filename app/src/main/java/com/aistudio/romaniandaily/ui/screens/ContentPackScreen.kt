package com.aistudio.romaniandaily.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Error
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aistudio.romaniandaily.data.local.ImportedContentPackEntity
import com.aistudio.romaniandaily.data.repository.NaturalCourseParser
import com.aistudio.romaniandaily.data.repository.PackValidationResult
import com.aistudio.romaniandaily.data.repository.PackValidationStats
import com.aistudio.romaniandaily.ui.components.TopBackButton
import com.aistudio.romaniandaily.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun ContentPackScreen(
    activeMeta: PackValidationStats?,
    importedPacks: List<ImportedContentPackEntity>,
    onImportPack: suspend (String) -> PackValidationResult,
    onDeletePack: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val coroutineScope = rememberCoroutineScope()
    var jsonInput by remember { mutableStateOf("") }
    var lastResult by remember { mutableStateOf<PackValidationResult?>(null) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            TopBackButton(onBack = onBack, title = "Контент-пакеты")
        }

        item {
            Column {
                Text(
                    text = "Контент отдельно от кода",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Все уроки, мини-истории и цепочки фраз загружаются из JSON-пакетов. Импорт проверяет схему и никогда не удаляет ваш прогресс.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (activeMeta != null) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = QuizletBlueSoft,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "АКТИВНЫЙ ОФЛАЙН-КУРС",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = QuizletBlue,
                            letterSpacing = 0.8.sp
                        )
                        Text(
                            text = activeMeta.title,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Пакет: ${activeMeta.packId} (v${activeMeta.version})",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Уроков: ${activeMeta.lessonsCount} (${activeMeta.stepsCount} шагов) • Историй: ${activeMeta.storiesCount} • Цепочек фраз: ${activeMeta.chainsCount}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = QuizletBlue
                        )
                    }
                }
            }
        }

        if (importedPacks.isNotEmpty()) {
            item {
                Text(
                    text = "ДОБАВЛЕННЫЕ ПОЛЬЗОВАТЕЛЬСКИЕ ПАКЕТЫ",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = QuizletBlue,
                    letterSpacing = 0.8.sp
                )
            }

            items(importedPacks, key = { it.packId }) { pack ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = pack.title,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "ID: ${pack.packId} • v${pack.version}",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(
                            onClick = { onDeletePack(pack.packId) },
                            modifier = Modifier.testTag("btn_delete_pack_${pack.packId}")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Удалить пакет",
                                tint = QuizletCoral
                            )
                        }
                    }
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "ИМПОРТ И ПРОВЕРКА JSON-ПАКЕТА",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = QuizletBlue,
                        letterSpacing = 0.8.sp
                    )

                    OutlinedButton(
                        onClick = {
                            jsonInput = NaturalCourseParser.SAMPLE_PACK_JSON
                            lastResult = null
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("btn_fill_sample_json")
                    ) {
                        Text("Вставить готовый пример JSON-пакета", fontWeight = FontWeight.Bold)
                    }

                    OutlinedTextField(
                        value = jsonInput,
                        onValueChange = { jsonInput = it },
                        label = { Text("JSON контент-пакета") },
                        placeholder = { Text("{\"pack_id\": \"...\", \"version\": 1, \"lessons\": [...]}") },
                        minLines = 6,
                        maxLines = 12,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_pack_json")
                    )

                    Button(
                        onClick = {
                            coroutineScope.launch {
                                lastResult = onImportPack(jsonInput)
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = QuizletBlue),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("btn_validate_import_pack")
                    ) {
                        Text("Проверить схему и импортировать", fontWeight = FontWeight.Bold)
                    }

                    when (val res = lastResult) {
                        is PackValidationResult.Valid -> {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = QuizletGreenSoft,
                                border = BorderStroke(1.dp, QuizletGreen),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = QuizletGreenDark)
                                        Text(
                                            text = "Пакет «${res.stats.title}» успешно добавлен!",
                                            fontWeight = FontWeight.Bold,
                                            color = QuizletGreenDark
                                        )
                                    }
                                    res.checksPassed.forEach { check ->
                                        Text(text = "• $check", fontSize = 12.sp, color = QuizletGreenDark)
                                    }
                                    Text(
                                        text = "Идемпотентный импорт завершён: ваш текущий прогресс сохранён.",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = QuizletGreenDark
                                    )
                                }
                            }
                        }

                        is PackValidationResult.Invalid -> {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = QuizletCoralSoft,
                                border = BorderStroke(1.dp, QuizletCoral),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(Icons.Default.Error, contentDescription = null, tint = QuizletCoralDark)
                                        Text(
                                            text = "Импорт отклонён (данные не повреждены)",
                                            fontWeight = FontWeight.Bold,
                                            color = QuizletCoralDark
                                        )
                                    }
                                    res.errors.forEach { err ->
                                        Text(text = "• $err", fontSize = 12.sp, color = QuizletCoralDark)
                                    }
                                }
                            }
                        }

                        null -> {}
                    }
                }
            }
        }
    }
}
