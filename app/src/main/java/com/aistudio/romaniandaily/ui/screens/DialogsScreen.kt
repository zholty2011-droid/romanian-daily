package com.aistudio.romaniandaily.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aistudio.romaniandaily.data.repository.LiveDialog
import com.aistudio.romaniandaily.data.repository.LiveDialogData
import com.aistudio.romaniandaily.data.repository.LiveDialogProgress
import com.aistudio.romaniandaily.ui.components.TopBackButton

@Composable
fun DialogsScreen(
    onSpeak: (String) -> Unit,
    onBack: () -> Unit,
    initialScenarioId: String? = null,
    onFinish: (() -> Unit)? = null,
    onSkipStep: (() -> Unit)? = null,
    finishButtonText: String = "Далее: Предложения",
    onStopSpeaking: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var selectedId by rememberSaveable(initialScenarioId) { mutableStateOf(initialScenarioId) }
    val dialog = selectedId?.let { LiveDialogData.find(it) }
    val inList = initialScenarioId == null
    val listState = rememberLazyListState()

    // Системная «Назад» из диалога возвращает к списку, а не закрывает раздел
    BackHandler(enabled = inList && dialog != null) { selectedId = null }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(18.dp)
    ) {
        TopBackButton(
            onBack = { if (inList && dialog != null) selectedId = null else onBack() },
            onSkip = onSkipStep
        )
        Spacer(modifier = Modifier.height(6.dp))

        if (dialog != null) {
            LiveDialogView(
                dialog = dialog,
                onSpeak = onSpeak,
                onStopSpeaking = onStopSpeaking,
                onDone = { if (onFinish != null) onFinish() else selectedId = null },
                doneButtonText = if (onFinish != null) finishButtonText else "К списку диалогов",
                modifier = Modifier.weight(1f)
            )
        } else {
            val context = LocalContext.current
            val done = remember(selectedId) { LiveDialogProgress.done(context) }

            Text(
                text = "Живые диалоги",
                style = MaterialTheme.typography.headlineMedium.copy(fontSize = 24.sp),
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "Выучите реплики, потом отвечайте сами — голосом или письменно",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(12.dp))

            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                LiveDialogData.topics.forEach { topic ->
                    val list = LiveDialogData.byTopic(topic.id)
                    item(key = "topic_${topic.id}") {
                        TopicHeader(
                            title = "${topic.icon} ${topic.titleRu}",
                            subtitle = topic.descriptionRu,
                            progress = "${list.count { it.id in done }} из ${list.size}"
                        )
                    }
                    items(list, key = { it.id }) { d -> DialogRow(d, d.id in done) { selectedId = d.id } }
                }
                item(key = "topic_other") {
                    TopicHeader(
                        title = "💬 Другие ситуации",
                        subtitle = "Кафе, врач, соседи, транспорт, работа, гражданство.",
                        progress = "${LiveDialogData.otherDialogs.count { it.id in done }} из ${LiveDialogData.otherDialogs.size}"
                    )
                }
                items(LiveDialogData.otherDialogs, key = { it.id }) { d -> DialogRow(d, d.id in done) { selectedId = d.id } }
            }
        }
    }
}

@Composable
private fun TopicHeader(title: String, subtitle: String, progress: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onBackground)
            Text(subtitle, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Text(progress, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
    }
}

@Composable
private fun DialogRow(dialog: LiveDialog, isDone: Boolean, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("dialog_${dialog.id}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = dialog.icon, fontSize = 28.sp)
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(dialog.titleRu, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                Text(dialog.titleRo, fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                Text(dialog.descriptionRu, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text(
                text = if (isDone) "✓" else "→",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = if (isDone) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
