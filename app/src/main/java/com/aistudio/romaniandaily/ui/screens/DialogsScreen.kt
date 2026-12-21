package com.aistudio.romaniandaily.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aistudio.romaniandaily.data.model.DialogLine
import com.aistudio.romaniandaily.data.repository.CitizenshipData
import com.aistudio.romaniandaily.ui.components.TopBackButton
import com.aistudio.romaniandaily.ui.theme.*
import kotlinx.coroutines.launch

private val RomanianDiacritics = listOf("ă", "â", "î", "ș", "ț")

@Composable
fun DialogsScreen(
    onSpeak: (String) -> Unit,
    onBack: () -> Unit,
    initialScenarioId: String? = null,
    onFinish: (() -> Unit)? = null,
    onSkipStep: (() -> Unit)? = null,
    finishButtonText: String = "Далее: Предложения",
    modifier: Modifier = Modifier
) {
    var selectedScenarioId by remember { mutableStateOf<String?>(initialScenarioId) }
    val scenario = CitizenshipData.dialogs.find { it.id == selectedScenarioId }
    val customRepliesByScenario = remember { mutableStateMapOf<String, List<DialogLine>>() }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(18.dp)
    ) {
        TopBackButton(
            onBack = {
                if (scenario != null && initialScenarioId == null) selectedScenarioId = null else onBack()
            },
            onSkip = onSkipStep
        )

        Spacer(modifier = Modifier.height(6.dp))

        if (scenario != null) {
            val customReplies = customRepliesByScenario[scenario.id].orEmpty()
            var draftReply by remember(scenario.id) { mutableStateOf("") }
            var replyFeedback by remember(scenario.id) { mutableStateOf<String?>(null) }

            fun submitReply() {
                val cleaned = draftReply.trim()
                if (cleaned.isEmpty()) return
                val updated = customReplies + DialogLine(
                    speaker = "Вы (свой ответ)",
                    ro = cleaned,
                    ru = "Ваш собственный вариант — нажмите 🔊, чтобы прослушать",
                    transcription = "",
                    isUser = true
                )
                customRepliesByScenario[scenario.id] = updated
                draftReply = ""

                val closestCue = findClosestUserLine(cleaned, scenario.lines)
                replyFeedback = if (closestCue != null) {
                    "Отлично! Похоже на реплику из диалога: «${closestCue.ro}»"
                } else {
                    "Ответ добавлен! Нажмите 🔊 на сообщении, чтобы услышать произношение."
                }
                onSpeak(cleaned)
                scope.launch {
                    val targetIdx = (scenario.lines.size + updated.size - 1).coerceAtLeast(0)
                    listState.animateScrollToItem(targetIdx)
                }
            }

            // Detailed Active Dialog View
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${scenario.icon} ${scenario.titleRu}",
                        style = MaterialTheme.typography.headlineMedium.copy(fontSize = 22.sp),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = scenario.titleRo,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                if (customReplies.isNotEmpty()) {
                    TextButton(
                        onClick = {
                            customRepliesByScenario[scenario.id] = emptyList()
                            replyFeedback = null
                        },
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("dialog_clear_replies_button")
                    ) {
                        Text("Очистить", fontSize = 12.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(scenario.lines) { line ->
                    DialogBubble(line = line, onSpeak = onSpeak, isCustom = false)
                }
                items(customReplies) { line ->
                    DialogBubble(line = line, onSpeak = onSpeak, isCustom = true)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Custom Reply Composer
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    replyFeedback?.let { msg ->
                        Text(
                            text = msg,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = AppPalette.success
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Свой ответ:",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        RomanianDiacritics.forEach { ch ->
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { draftReply += ch }
                                    .testTag("dialog_diacritic_$ch")
                            ) {
                                Text(
                                    text = ch,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = draftReply,
                            onValueChange = { draftReply = it },
                            placeholder = {
                                Text(
                                    "Напишите свой ответ по-румынски…",
                                    fontSize = 13.sp
                                )
                            },
                            maxLines = 3,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                            keyboardActions = KeyboardActions(onSend = { submitReply() }),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("dialog_custom_reply_input")
                        )
                        FilledIconButton(
                            onClick = { submitReply() },
                            enabled = draftReply.isNotBlank(),
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("dialog_send_reply_button"),
                            colors = IconButtonDefaults.filledIconButtonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            )
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Send,
                                contentDescription = "Отправить свой ответ"
                            )
                        }
                    }
                }
            }

            if (onFinish != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = onFinish,
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 52.dp)
                        .testTag("btn_dialog_finish"),
                    shape = CircleShape
                ) {
                    Text(finishButtonText, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }
        } else {
            // List of Scenarios
            Text(
                text = "Живые диалоги",
                style = MaterialTheme.typography.headlineMedium.copy(fontSize = 24.sp),
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "Практические сценарии для жизни в Румынии с озвучкой и своими ответами",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(CitizenshipData.dialogs) { item ->
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedScenarioId = item.id },
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = item.icon, fontSize = 32.sp)
                            Spacer(modifier = Modifier.width(16.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.titleRu,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = item.titleRo,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = item.description,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = "→",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun findClosestUserLine(input: String, lines: List<DialogLine>): DialogLine? {
    val tokens = input.lowercase()
        .replace(Regex("[^\\p{L}\\s]"), " ")
        .split(Regex("\\s+"))
        .filter { it.length >= 3 }
        .toSet()
    if (tokens.isEmpty()) return null
    return lines
        .filter { it.isUser }
        .map { line ->
            val lineTokens = line.ro.lowercase()
                .replace(Regex("[^\\p{L}\\s]"), " ")
                .split(Regex("\\s+"))
                .filter { it.length >= 3 }
                .toSet()
            line to tokens.intersect(lineTokens).size
        }
        .filter { it.second >= 2 }
        .maxByOrNull { it.second }
        ?.first
}

@Composable
private fun DialogBubble(
    line: DialogLine,
    onSpeak: (String) -> Unit,
    isCustom: Boolean = false
) {
    val isUser = line.isUser

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
    ) {
        Text(
            text = line.speaker,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = if (isUser) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
        )

        Surface(
            shape = RoundedCornerShape(
                topStart = 18.dp,
                topEnd = 18.dp,
                bottomStart = if (isUser) 18.dp else 4.dp,
                bottomEnd = if (isUser) 4.dp else 18.dp
            ),
            color = when {
                isCustom -> MaterialTheme.colorScheme.primaryContainer
                isUser -> MaterialTheme.colorScheme.primaryContainer
                else -> MaterialTheme.colorScheme.surface
            },
            modifier = Modifier.fillMaxWidth(0.92f),
            border = BorderStroke(
                width = if (isCustom) 1.5.dp else 1.dp,
                color = if (isCustom) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = line.ro,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isUser) MaterialTheme.colorScheme.onPrimaryContainer
                        else MaterialTheme.colorScheme.onSurface
                    )
                    if (line.transcription.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "[${line.transcription}]",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = line.ru,
                        fontSize = 13.sp,
                        color = if (isUser) MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                IconButton(
                    onClick = { onSpeak(line.ro) },
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(
                                if (isUser) MaterialTheme.colorScheme.surface.copy(alpha = 0.8f)
                                else MaterialTheme.colorScheme.surfaceVariant
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.VolumeUp,
                            contentDescription = "Озвучить реплику",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}
