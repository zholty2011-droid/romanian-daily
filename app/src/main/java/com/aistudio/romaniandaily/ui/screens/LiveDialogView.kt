package com.aistudio.romaniandaily.ui.screens

import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aistudio.romaniandaily.data.repository.LiveAnswerChecker
import com.aistudio.romaniandaily.data.repository.LiveCheck
import com.aistudio.romaniandaily.data.repository.LiveDialog
import com.aistudio.romaniandaily.data.repository.LiveReply
import com.aistudio.romaniandaily.data.repository.LiveVerdict
import com.aistudio.romaniandaily.data.repository.RomanianTranscriber
import com.aistudio.romaniandaily.ui.components.ProgressBar
import com.aistudio.romaniandaily.ui.components.rememberVoiceInput

/** Какие диалоги ученик уже прошёл, отвечая сам. */
object LiveDialogProgress {
    private fun prefs(context: Context) = context.getSharedPreferences("live_dialogs", Context.MODE_PRIVATE)

    fun done(context: Context): Set<String> = prefs(context).getStringSet("done", emptySet()).orEmpty().toSet()

    fun markDone(context: Context, id: String) {
        prefs(context).edit().putStringSet("done", done(context) + id).apply()
    }
}

/** Диалог в двух режимах: «Учить» (все реплики и варианты) и «Отвечать самому» (голосом или с клавиатуры). */
@Composable
fun LiveDialogView(
    dialog: LiveDialog,
    onSpeak: (String) -> Unit,
    onDone: () -> Unit,
    doneButtonText: String,
    onStopSpeaking: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var practice by rememberSaveable(dialog.id) { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxSize().imePadding()) {
        Text(
            text = "${dialog.icon} ${dialog.titleRu}",
            style = MaterialTheme.typography.headlineMedium.copy(fontSize = 22.sp),
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = dialog.titleRo,
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = !practice,
                onClick = { practice = false },
                label = { Text("📖 Учить") },
                modifier = Modifier.testTag("live_mode_learn")
            )
            FilterChip(
                selected = practice,
                onClick = { practice = true },
                label = { Text("✍️ Отвечать самому") },
                modifier = Modifier.testTag("live_mode_practice")
            )
        }
        Spacer(modifier = Modifier.height(8.dp))

        if (practice) {
            PracticeMode(dialog, onSpeak, onStopSpeaking, onDone, doneButtonText, Modifier.weight(1f))
        } else {
            LearnMode(dialog, onSpeak, onPractice = { practice = true }, onDone, doneButtonText, Modifier.weight(1f))
        }
    }
}

@Composable
private fun LearnMode(
    dialog: LiveDialog,
    onSpeak: (String) -> Unit,
    onPractice: () -> Unit,
    onDone: () -> Unit,
    doneButtonText: String,
    modifier: Modifier
) {
    Column(modifier = modifier) {
        Column(
            modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Прочитайте и послушайте. На каждую реплику можно ответить по-разному — выучите хотя бы один вариант.",
                fontSize = 13.sp,
                lineHeight = 18.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            dialog.turns.forEach { turn ->
                if (turn.partnerRo.isNotBlank()) {
                    PartnerBubble(dialog.partnerName, turn.partnerRo, turn.partnerRu, turn.partnerTranscription, true, onSpeak)
                }
                ReplyList(if (turn.replies.size > 1) "Можно ответить:" else "Ваш ответ:", turn.replies, onSpeak)
            }
            if (dialog.closingRo.isNotBlank()) {
                PartnerBubble(dialog.partnerName, dialog.closingRo, dialog.closingRu, RomanianTranscriber.transcribe(dialog.closingRo), true, onSpeak)
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        MainButton("✍️ Теперь отвечать самому", "btn_live_practice", onClick = onPractice)
        TextButton(
            onClick = onDone,
            modifier = Modifier.fillMaxWidth().testTag("btn_dialog_finish")
        ) { Text(doneButtonText) }
    }
}

@Composable
private fun PracticeMode(
    dialog: LiveDialog,
    onSpeak: (String) -> Unit,
    onStopSpeaking: () -> Unit,
    onDone: () -> Unit,
    doneButtonText: String,
    modifier: Modifier
) {
    val context = LocalContext.current
    var turnIndex by rememberSaveable(dialog.id) { mutableIntStateOf(0) }
    var given by rememberSaveable(dialog.id) { mutableStateOf(arrayListOf<String>()) }
    var ownCount by rememberSaveable(dialog.id) { mutableIntStateOf(0) }

    val finished = turnIndex >= dialog.turns.size
    var input by rememberSaveable(dialog.id, turnIndex, stateSaver = TextFieldValue.Saver) { mutableStateOf(TextFieldValue("")) }
    var check by remember(dialog.id, turnIndex) { mutableStateOf<LiveCheck?>(null) }
    var revealed by rememberSaveable(dialog.id, turnIndex) { mutableStateOf(false) }
    var showPartnerRu by rememberSaveable(dialog.id, turnIndex) { mutableStateOf(false) }
    var showHint by rememberSaveable(dialog.id, turnIndex) { mutableStateOf(false) }
    val scroll = rememberScrollState()

    val accepted = check?.verdict == LiveVerdict.GOOD
    val answered = accepted || revealed

    LaunchedEffect(dialog.id, turnIndex) {
        val line = dialog.turns.getOrNull(turnIndex)?.partnerRo ?: dialog.closingRo
        if (line.isNotBlank()) onSpeak(line)
        if (finished) LiveDialogProgress.markDone(context, dialog.id)
    }
    // Чат всегда прокручен к текущей реплике
    LaunchedEffect(turnIndex, answered, check, showHint, scroll.maxValue) { scroll.animateScrollTo(scroll.maxValue) }

    fun submit() {
        val turn = dialog.turns.getOrNull(turnIndex) ?: return
        if (!answered) check = LiveAnswerChecker.check(turn, input.text)
    }

    // Сказанное попадает в поле ввода и сразу проверяется; неточность можно поправить руками
    val voice = rememberVoiceInput(
        languageTag = "ro-RO",
        onPartial = { input = TextFieldValue(it, TextRange(it.length)) },
        onResult = { variants ->
            dialog.turns.getOrNull(turnIndex)?.let { turn ->
                val text = LiveAnswerChecker.pickSpoken(turn, variants)
                input = TextFieldValue(text, TextRange(text.length))
                submit()
            }
        }
    )

    fun next() {
        val own = input.text.trim()
        val sample = dialog.turns[turnIndex].replies.first().ro
        given = ArrayList(given).apply { add(if (accepted) own else sample) }
        if (accepted) ownCount++
        turnIndex++
    }

    Column(modifier = modifier) {
        ProgressBar(progress = turnIndex.toFloat() / dialog.turns.size.coerceAtLeast(1))
        Spacer(modifier = Modifier.height(8.dp))
        Column(
            modifier = Modifier.weight(1f).verticalScroll(scroll),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Уже пройденная часть разговора
            dialog.turns.take(turnIndex).forEachIndexed { i, t ->
                if (t.partnerRo.isNotBlank()) PartnerBubble(dialog.partnerName, t.partnerRo, t.partnerRu, "", false, onSpeak)
                OwnBubble(given.getOrElse(i) { t.replies.first().ro }, onSpeak)
            }

            if (finished) {
                if (dialog.closingRo.isNotBlank()) {
                    PartnerBubble(dialog.partnerName, dialog.closingRo, dialog.closingRu, "", true, onSpeak)
                }
                Text(
                    text = "🎉 Диалог пройден! Своими словами: $ownCount из ${dialog.turns.size}.",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            } else {
                val turn = dialog.turns[turnIndex]
                if (turn.partnerRo.isNotBlank()) {
                    PartnerBubble(
                        dialog.partnerName, turn.partnerRo, turn.partnerRu, turn.partnerTranscription,
                        showPartnerRu || answered, onSpeak
                    )
                    if (!showPartnerRu && !answered) {
                        TextButton(onClick = { showPartnerRu = true }) { Text("Показать перевод реплики") }
                    }
                }
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.fillMaxWidth().testTag("live_goal")
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Ваша очередь", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                        Text(turn.goalRu, fontSize = 15.sp, lineHeight = 20.sp, fontWeight = FontWeight.Bold)
                        if (showHint && !answered) {
                            // Подсказка: первые буквы слов образца
                            val hint = turn.replies.first().ro.split(' ').joinToString(" ") { w -> w.take(2) + "…" }
                            Text("Начала слов: $hint", fontSize = 13.sp)
                        }
                    }
                }
                if (accepted) OwnBubble(input.text.trim(), onSpeak)
                check?.let { c ->
                    val good = c.verdict == LiveVerdict.GOOD
                    Text(
                        text = (if (good) "✅ " else "💬 ") + c.messageRu + (c.spelling?.let { "\nПравильно пишется: $it" } ?: ""),
                        fontSize = 14.sp,
                        lineHeight = 19.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.testTag("live_feedback")
                    )
                }
                if (answered) {
                    ReplyList(if (accepted) "Можно сказать и так:" else "Варианты ответа:", turn.replies, onSpeak)
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        when {
            finished -> {
                MainButton(doneButtonText, "btn_dialog_finish", onClick = onDone)
                TextButton(
                    onClick = {
                        given = arrayListOf()
                        ownCount = 0
                        turnIndex = 0
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Пройти ещё раз") }
            }
            answered -> MainButton("Дальше", "btn_live_next", onClick = { next() })
            else -> {
                voice.errorRu?.let {
                    Text(it, fontSize = 13.sp, color = MaterialTheme.colorScheme.error, modifier = Modifier.testTag("live_voice_error"))
                    Spacer(modifier = Modifier.height(4.dp))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("ă", "â", "î", "ș", "ț").forEach { letter ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.clickable(enabled = !voice.isListening) {
                                val start = input.selection.min
                                val text = input.text.replaceRange(start, input.selection.max, letter)
                                input = TextFieldValue(text, TextRange(start + letter.length))
                            }
                        ) {
                            Text(letter, fontSize = 17.sp, modifier = Modifier.padding(horizontal = 15.dp, vertical = 8.dp))
                        }
                    }
                }
                OutlinedTextField(
                    value = input,
                    onValueChange = {
                        if (it.text != input.text) {
                            check = null
                            voice.errorRu = null
                        }
                        input = it
                    },
                    placeholder = { Text(if (voice.isListening) "Слушаю… говорите" else "Скажите 🎤 или напишите ответ…") },
                    readOnly = voice.isListening,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = { submit() }),
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth().testTag("live_input")
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    TextButton(onClick = { showHint = true }, enabled = !showHint) { Text("💡 Подсказка") }
                    TextButton(onClick = {
                        voice.cancel()
                        revealed = true
                    }) { Text("Показать ответы") }
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    FilledIconButton(
                        onClick = {
                            if (voice.isListening) {
                                voice.stop()
                            } else {
                                onStopSpeaking() // чтобы микрофон не услышал озвучку собеседника
                                check = null
                                input = TextFieldValue("")
                                voice.start()
                            }
                        },
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = if (voice.isListening) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier.size(54.dp).testTag("btn_live_mic")
                    ) {
                        Icon(
                            if (voice.isListening) Icons.Default.Stop else Icons.Default.Mic,
                            contentDescription = if (voice.isListening) "Закончить говорить" else "Ответить голосом"
                        )
                    }
                    MainButton(
                        "Ответить", "btn_live_submit", Modifier.weight(1f),
                        enabled = input.text.isNotBlank() && !voice.isListening, onClick = { submit() }
                    )
                }
            }
        }
    }
}

@Composable
private fun MainButton(text: String, tag: String, modifier: Modifier = Modifier, enabled: Boolean = true, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = CircleShape,
        modifier = modifier.fillMaxWidth().height(50.dp).testTag(tag)
    ) { Text(text, fontSize = 16.sp, fontWeight = FontWeight.Bold) }
}

@Composable
private fun PartnerBubble(
    name: String,
    ro: String,
    ru: String,
    transcription: String,
    showRu: Boolean,
    onSpeak: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth(0.92f)) {
        Text(name, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
        Surface(
            shape = RoundedCornerShape(18.dp, 18.dp, 18.dp, 4.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
            modifier = Modifier.fillMaxWidth()
        ) { SpokenLine(ro, ru.takeIf { showRu }.orEmpty(), transcription, onSpeak, Modifier.padding(12.dp)) }
    }
}

@Composable
private fun OwnBubble(text: String, onSpeak: (String) -> Unit) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
        Surface(
            shape = RoundedCornerShape(18.dp, 18.dp, 4.dp, 18.dp),
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.fillMaxWidth(0.88f)
        ) { SpokenLine(text, "", "", onSpeak, Modifier.padding(12.dp)) }
    }
}

@Composable
private fun ReplyList(title: String, replies: List<LiveReply>, onSpeak: (String) -> Unit) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
        Surface(
            shape = RoundedCornerShape(18.dp, 18.dp, 4.dp, 18.dp),
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.fillMaxWidth(0.94f)
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(title, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                replies.forEach { SpokenLine(it.ro, it.ru, it.transcription, onSpeak) }
            }
        }
    }
}

@Composable
private fun SpokenLine(
    ro: String,
    ru: String,
    transcription: String,
    onSpeak: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(modifier = modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f)) {
            Text(ro, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            if (transcription.isNotBlank()) {
                Text("[$transcription]", fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
            }
            if (ru.isNotBlank()) Text(ru, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        IconButton(
            onClick = { onSpeak(ro) },
            modifier = Modifier.size(40.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surface.copy(alpha = 0.7f))
        ) {
            Icon(
                Icons.Default.VolumeUp,
                contentDescription = "Озвучить реплику",
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
