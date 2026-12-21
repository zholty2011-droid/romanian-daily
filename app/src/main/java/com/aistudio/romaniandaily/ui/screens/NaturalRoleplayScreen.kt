package com.aistudio.romaniandaily.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aistudio.romaniandaily.data.model.*
import com.aistudio.romaniandaily.data.repository.NaturalRoleplayData
import com.aistudio.romaniandaily.ui.components.DualSpeedAudioBar
import com.aistudio.romaniandaily.ui.components.ProgressBar
import com.aistudio.romaniandaily.ui.components.TopBackButton
import com.aistudio.romaniandaily.ui.theme.*
import java.text.Normalizer

private val RoleplayDiacritics = listOf("ă", "â", "î", "ș", "ț")

private enum class RoleplayPracticeMode(val label: String) {
    NATURAL_CHOICE("Естественный ответ"),
    FREE_WRITING("Свой ответ"),
    CHUNK_BUILD("Сборка из блоков"),
    FREE_SPEAKING("Свободная речь")
}

private data class RoleplayReplyEval(
    val submittedText: String,
    val bestReference: String,
    val exactMatch: Boolean,
    val diacriticOnlyDiff: Boolean,
    val matchedWordsCount: Int,
    val referenceWordsCount: Int
) {
    val isStrongMatch: Boolean
        get() = exactMatch || diacriticOnlyDiff || (referenceWordsCount > 0 && matchedWordsCount.toFloat() / referenceWordsCount >= 0.6f)
}

private fun normalizeRo(text: String, stripDiacritics: Boolean): String {
    var s = text.lowercase().trim()
    if (stripDiacritics) {
        s = Normalizer.normalize(s, Normalizer.Form.NFD)
            .replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
            .replace('ș', 's').replace('ş', 's')
            .replace('ț', 't').replace('ţ', 't')
    }
    return s.replace(Regex("[^\\p{L}\\p{N}\\s]"), " ")
        .replace(Regex("\\s+"), " ")
        .trim()
}

private fun evaluateRoleplayReply(
    userInput: String,
    targetRo: String,
    alternativesRo: List<String>
): RoleplayReplyEval {
    val candidates = (listOf(targetRo) + alternativesRo).filter { it.isNotBlank() }
    val userExact = normalizeRo(userInput, stripDiacritics = false)
    val userLoose = normalizeRo(userInput, stripDiacritics = true)
    val userTokens = userLoose.split(' ').filter { it.length >= 2 }.toSet()

    var bestRef = targetRo
    var bestOverlap = -1
    var bestRefCount = 0
    var exact = false
    var loose = false

    candidates.forEach { ref ->
        val refExact = normalizeRo(ref, stripDiacritics = false)
        val refLoose = normalizeRo(ref, stripDiacritics = true)
        if (userExact == refExact && userExact.isNotEmpty()) {
            exact = true
            bestRef = ref
            val cnt = refLoose.split(' ').count { it.length >= 2 }
            bestOverlap = cnt
            bestRefCount = cnt
            return@forEach
        }
        if (userLoose == refLoose && userLoose.isNotEmpty()) {
            loose = true
            bestRef = ref
            val cnt = refLoose.split(' ').count { it.length >= 2 }
            bestOverlap = cnt
            bestRefCount = cnt
            return@forEach
        }
        val refTokens = refLoose.split(' ').filter { it.length >= 2 }.toSet()
        val overlap = userTokens.intersect(refTokens).size
        if (!exact && !loose && overlap > bestOverlap) {
            bestOverlap = overlap
            bestRef = ref
            bestRefCount = refTokens.size
        }
    }

    return RoleplayReplyEval(
        submittedText = userInput.trim(),
        bestReference = bestRef,
        exactMatch = exact,
        diacriticOnlyDiff = !exact && loose,
        matchedWordsCount = bestOverlap.coerceAtLeast(0),
        referenceWordsCount = bestRefCount
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NaturalRoleplayScreen(
    onSpeakNormal: (String) -> Unit,
    onSpeakSlow: (String) -> Unit,
    onRecordAttempt: (skill: SkillType, itemId: String, isCorrect: Boolean, contextTag: String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scenarios = NaturalRoleplayData.scenarios
    var selectedScenarioId by remember { mutableStateOf<String?>(null) }
    var selectedLevel by remember { mutableStateOf<CefrLevel?>(null) }
    val completedScenarios = remember { mutableStateMapOf<String, Boolean>() }

    val activeScenario = scenarios.find { it.scenarioId == selectedScenarioId }

    if (activeScenario == null) {
        val filtered = remember(scenarios, selectedLevel) {
            if (selectedLevel == null) scenarios else scenarios.filter { it.level == selectedLevel }
        }

        LazyColumn(
            modifier = modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 12.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                TopBackButton(onBack = onBack, title = "Живые диалоги")
            }

            item {
                Column {
                    Text(
                        text = "Коммуникативные сценарии (TBL)",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Реальные задачи на румынском: от кофейни до собеседования ANC. Постепенное уменьшение подсказок от выбора реплики до свободного ответа.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = selectedLevel == null,
                            onClick = { selectedLevel = null },
                            label = { Text("Все (${scenarios.size})", fontWeight = FontWeight.Bold) },
                            modifier = Modifier.testTag("rp_filter_all")
                        )
                    }
                    items(CefrLevel.entries) { lvl ->
                        FilterChip(
                            selected = selectedLevel == lvl,
                            onClick = { selectedLevel = lvl },
                            label = { Text(lvl.code, fontWeight = FontWeight.Bold) },
                            modifier = Modifier.testTag("rp_filter_${lvl.code}")
                        )
                    }
                }
            }

            items(filtered, key = { it.scenarioId }) { sc ->
                val isDone = completedScenarios[sc.scenarioId] == true
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        1.2.dp,
                        if (isDone) QuizletGreen.copy(alpha = 0.6f)
                        else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
                    ),
                    shadowElevation = 1.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { selectedScenarioId = sc.scenarioId }
                        .testTag("rp_card_${sc.scenarioId}")
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(text = sc.emoji, fontSize = 36.sp)
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Surface(shape = RoundedCornerShape(6.dp), color = QuizletBlueSoft) {
                                    Text(
                                        text = "${sc.level.code} • ${sc.turns.size} реплик",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = QuizletBlue,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                                if (isDone) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = "Сценарий пройден",
                                        tint = QuizletGreen,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                            Text(
                                text = sc.titleRu,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = sc.titleRo,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = QuizletBlue
                            )
                            Text(
                                text = sc.settingRu,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }
            }
        }
    } else {
        // Active Roleplay Trainer
        var turnIndex by remember(activeScenario.scenarioId) { mutableIntStateOf(0) }
        var isScenarioDone by remember(activeScenario.scenarioId) { mutableStateOf(false) }
        var practiceMode by remember(activeScenario.scenarioId) { mutableStateOf(RoleplayPracticeMode.NATURAL_CHOICE) }
        var showPartnerTranslation by remember(activeScenario.scenarioId, turnIndex) { mutableStateOf(false) }

        // Mode 1: Natural choice
        var selectedOptionIdx by remember(activeScenario.scenarioId, turnIndex) { mutableStateOf<Int?>(null) }
        var turnSolved by remember(activeScenario.scenarioId, turnIndex) { mutableStateOf(false) }

        // Mode 2: Chunk assembly
        val turn = activeScenario.turns.getOrNull(turnIndex)
        val shuffledChunks = remember(activeScenario.scenarioId, turnIndex) {
            turn?.wordChunks?.shuffled() ?: emptyList()
        }
        var builtChunks by remember(activeScenario.scenarioId, turnIndex) { mutableStateOf<List<String>>(emptyList()) }

        // Mode 3: Free speaking template reveal
        var showFreeModel by remember(activeScenario.scenarioId, turnIndex) { mutableStateOf(false) }

        // Mode 4: Free writing custom reply
        var customReplyDraft by remember(activeScenario.scenarioId, turnIndex) { mutableStateOf("") }
        var customReplyEval by remember(activeScenario.scenarioId, turnIndex) { mutableStateOf<RoleplayReplyEval?>(null) }

        if (isScenarioDone || turn == null) {
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(text = activeScenario.emoji, fontSize = 52.sp)
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Ситуация «${activeScenario.titleRu}» отработана!",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Вы успешно прошли все ${activeScenario.turns.size} диалоговых шагов. Попробуйте переключиться на «Сборку из блоков» или «Свободную речь» для закрепления без подсказок.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(22.dp))
                Button(
                    onClick = { selectedScenarioId = null },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = QuizletBlue),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("btn_rp_finish_back")
                ) {
                    Text("К списку сценариев", fontWeight = FontWeight.Bold)
                }
            }
            return
        }

        LaunchedEffect(activeScenario.scenarioId, turnIndex) {
            onSpeakNormal(turn.partnerRo)
        }

        LazyColumn(
            modifier = modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 12.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                TopBackButton(
                    onBack = { selectedScenarioId = null },
                    title = "${activeScenario.titleRo} • ${turnIndex + 1}/${activeScenario.turns.size}"
                )
            }

            item {
                ProgressBar(progress = (turnIndex + 1).toFloat() / activeScenario.turns.size.toFloat())
            }

            // Partner Speech Bubble
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
                    shadowElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "СОБЕСЕДНИК (${activeScenario.level.code})",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = QuizletBlue,
                            letterSpacing = 0.8.sp
                        )
                        Text(
                            text = turn.partnerRo,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        DualSpeedAudioBar(
                            onSpeakNormal = { onSpeakNormal(turn.partnerRo) },
                            onSpeakSlow = { onSpeakSlow(turn.partnerRo) }
                        )
                        TextButton(
                            onClick = { showPartnerTranslation = !showPartnerTranslation },
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("btn_rp_partner_translate")
                        ) {
                            Icon(Icons.Default.Visibility, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (showPartnerTranslation) "Скрыть перевод" else "Показать перевод")
                        }
                        AnimatedVisibility(visible = showPartnerTranslation) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = QuizletBlueSoft,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = turn.partnerRu,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = QuizletBlue,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Communicative Goal
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = QuizletYellowSoft,
                    border = BorderStroke(1.dp, QuizletYellowDark.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "🎯 ВАША ЗАДАЧА",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = QuizletYellowDark,
                            letterSpacing = 0.8.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = turn.goalRu,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            // 3 Scaffolding Tiers selector (per Section 11.1 #7-8)
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(RoleplayPracticeMode.entries) { mode ->
                        FilterChip(
                            selected = practiceMode == mode,
                            onClick = { practiceMode = mode },
                            label = { Text(mode.label, fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                            modifier = Modifier.testTag("rp_mode_${mode.name}")
                        )
                    }
                }
            }

            when (practiceMode) {
                RoleplayPracticeMode.NATURAL_CHOICE -> {
                    items(turn.options.size) { oIdx ->
                        val opt = turn.options[oIdx]
                        val isSel = selectedOptionIdx == oIdx
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = when {
                                isSel && opt.isNaturalBest -> QuizletGreenSoft
                                isSel && !opt.isNaturalBest -> QuizletCoralSoft
                                else -> MaterialTheme.colorScheme.surface
                            },
                            border = BorderStroke(
                                1.4.dp,
                                when {
                                    isSel && opt.isNaturalBest -> QuizletGreen
                                    isSel && !opt.isNaturalBest -> QuizletCoral
                                    else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
                                }
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    selectedOptionIdx = oIdx
                                    onRecordAttempt(
                                        SkillType.COMPREHENSION,
                                        turn.turnId,
                                        opt.isNaturalBest,
                                        "roleplay_${activeScenario.scenarioId}"
                                    )
                                    if (opt.isNaturalBest) {
                                        turnSolved = true
                                        onSpeakNormal(opt.romanian)
                                    } else {
                                        onSpeakSlow(turn.partnerRo)
                                    }
                                }
                                .testTag("rp_choice_$oIdx")
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = opt.romanian,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if (isSel) {
                                    Text(
                                        text = opt.translationRu,
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = opt.feedbackRu,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (opt.isNaturalBest) QuizletGreenDark else QuizletCoralDark
                                    )
                                }
                            }
                        }
                    }
                }

                RoleplayPracticeMode.FREE_WRITING -> {
                    item {
                        val scheme = MaterialTheme.colorScheme
                        fun submitCustomReply() {
                            val text = customReplyDraft.trim()
                            if (text.isEmpty()) return
                            val eval = evaluateRoleplayReply(text, turn.targetReplyRo, turn.alternativesRo)
                            customReplyEval = eval
                            onSpeakNormal(text)
                            if (eval.isStrongMatch) {
                                turnSolved = true
                                onRecordAttempt(
                                    SkillType.SPEAKING,
                                    turn.turnId,
                                    true,
                                    "roleplay_write_${activeScenario.scenarioId}"
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = scheme.surface,
                            border = BorderStroke(1.2.dp, scheme.primary.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = "Напишите свой ответ по-румынски:",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = scheme.onSurface
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RoleplayDiacritics.forEach { ch ->
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = scheme.surfaceVariant,
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .clip(RoundedCornerShape(8.dp))
                                                .clickable { customReplyDraft += ch }
                                                .testTag("rp_diacritic_$ch")
                                        ) {
                                            Text(
                                                text = ch,
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = scheme.onSurface,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                            )
                                        }
                                    }
                                }

                                OutlinedTextField(
                                    value = customReplyDraft,
                                    onValueChange = { customReplyDraft = it },
                                    placeholder = { Text("Например: ${turn.targetReplyRo.take(28)}…", fontSize = 13.sp) },
                                    maxLines = 4,
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                                    keyboardActions = KeyboardActions(onSend = { submitCustomReply() }),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("rp_custom_input")
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = { submitCustomReply() },
                                        enabled = customReplyDraft.isNotBlank(),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = scheme.primary,
                                            contentColor = scheme.onPrimary
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .defaultMinSize(minHeight = 48.dp)
                                            .testTag("btn_rp_submit_custom")
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.Send,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Отправить", fontWeight = FontWeight.Bold)
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            val text = customReplyDraft.trim()
                                            if (text.isNotEmpty()) onSpeakNormal(text)
                                        },
                                        enabled = customReplyDraft.isNotBlank(),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .defaultMinSize(minHeight = 48.dp)
                                            .testTag("btn_rp_speak_custom")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.VolumeUp,
                                            contentDescription = "Озвучить мой ответ",
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }

                                customReplyEval?.let { eval ->
                                    val okBg = if (eval.isStrongMatch) AppPalette.successContainer else scheme.secondaryContainer
                                    val okFg = if (eval.isStrongMatch) AppPalette.success else scheme.onSecondaryContainer

                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = okBg,
                                        border = BorderStroke(1.dp, okFg.copy(alpha = 0.35f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(12.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = when {
                                                    eval.exactMatch -> "✅ Отлично! Точный естественный ответ!"
                                                    eval.diacriticOnlyDiff -> "✅ Почти идеально! Обратите внимание на диакритики (ă â î ș ț)."
                                                    eval.isStrongMatch -> "✅ Хорошо! Смысл передан верно (${eval.matchedWordsCount}/${eval.referenceWordsCount} ключевых слов)."
                                                    else -> "💬 Ваш вариант сохранён! Сравните с естественным эталоном:"
                                                },
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = okFg
                                            )
                                            Text(
                                                text = "Вы написали: ${eval.submittedText}",
                                                fontSize = 13.sp,
                                                color = scheme.onSurface
                                            )
                                            HorizontalDivider(color = scheme.outline.copy(alpha = 0.3f))
                                            Text(
                                                text = "Эталон: ${eval.bestReference}",
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = scheme.onSurface
                                            )
                                            Text(
                                                text = turn.targetReplyRu,
                                                fontSize = 12.sp,
                                                color = scheme.onSurfaceVariant
                                            )
                                            DualSpeedAudioBar(
                                                onSpeakNormal = { onSpeakNormal(eval.bestReference) },
                                                onSpeakSlow = { onSpeakSlow(eval.bestReference) }
                                            )
                                            if (turn.alternativesRo.isNotEmpty()) {
                                                Text(
                                                    text = "Другие варианты: ${turn.alternativesRo.joinToString(" • ")}",
                                                    fontSize = 12.sp,
                                                    color = scheme.primary
                                                )
                                            }
                                            if (!turnSolved) {
                                                Button(
                                                    onClick = {
                                                        turnSolved = true
                                                        onRecordAttempt(
                                                            SkillType.SPEAKING,
                                                            turn.turnId,
                                                            true,
                                                            "roleplay_write_custom_${activeScenario.scenarioId}"
                                                        )
                                                    },
                                                    shape = RoundedCornerShape(12.dp),
                                                    colors = ButtonDefaults.buttonColors(
                                                        containerColor = AppPalette.success,
                                                        contentColor = Color.White
                                                    ),
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .defaultMinSize(minHeight = 48.dp)
                                                        .testTag("btn_rp_accept_custom")
                                                ) {
                                                    Text("Засчитать мой ответ", fontWeight = FontWeight.Bold)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                RoleplayPracticeMode.CHUNK_BUILD -> {
                    item {
                        val assembledText = builtChunks.joinToString(" ")
                        val isExactMatch = assembledText.trim().equals(turn.targetReplyRo.trim(), ignoreCase = true)

                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.2.dp, QuizletBlue.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = "Соберите естественный ответ из блоков:",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isExactMatch) QuizletGreenSoft else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .defaultMinSize(minHeight = 56.dp)
                                ) {
                                    Text(
                                        text = assembledText.ifEmpty { "Нажимайте на блоки ниже..." },
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (isExactMatch) QuizletGreenDark else MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }

                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    shuffledChunks.forEachIndexed { cIdx, chunk ->
                                        val isUsed = builtChunks.contains(chunk)
                                        FilterChip(
                                            selected = isUsed,
                                            onClick = {
                                                builtChunks = if (isUsed) builtChunks - chunk else builtChunks + chunk
                                                val nowStr = builtChunks.joinToString(" ").trim()
                                                if (nowStr.equals(turn.targetReplyRo.trim(), ignoreCase = true)) {
                                                    turnSolved = true
                                                    onSpeakNormal(turn.targetReplyRo)
                                                    onRecordAttempt(
                                                        SkillType.SPEAKING,
                                                        turn.turnId,
                                                        true,
                                                        "roleplay_build_${activeScenario.scenarioId}"
                                                    )
                                                }
                                            },
                                            label = { Text(chunk, fontWeight = FontWeight.Bold) },
                                            modifier = Modifier.testTag("rp_chunk_$cIdx")
                                        )
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    TextButton(
                                        onClick = { builtChunks = emptyList() },
                                        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                                    ) {
                                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Сбросить")
                                    }
                                    if (isExactMatch) {
                                        Text(
                                            text = "✅ Верно собрано!",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = QuizletGreenDark
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                RoleplayPracticeMode.FREE_SPEAKING -> {
                    item {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.2.dp, QuizletBlue.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = "Попробуйте сформулировать и произнести ответ вслух самостоятельно, затем сверьтесь с естественным эталоном:",
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                OutlinedButton(
                                    onClick = {
                                        showFreeModel = !showFreeModel
                                        if (showFreeModel) onSpeakNormal(turn.targetReplyRo)
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .defaultMinSize(minHeight = 48.dp)
                                        .testTag("btn_rp_reveal_model")
                                ) {
                                    Text(
                                        text = if (showFreeModel) "Скрыть эталон" else "Прослушать и показать эталон",
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                AnimatedVisibility(visible = showFreeModel) {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = QuizletGreenSoft,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(modifier = Modifier.padding(12.dp)) {
                                                Text(
                                                    text = turn.targetReplyRo,
                                                    fontSize = 16.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = QuizletGreenDark
                                                )
                                                Text(
                                                    text = turn.targetReplyRu,
                                                    fontSize = 12.sp,
                                                    color = QuizletGreenDark.copy(alpha = 0.85f)
                                                )
                                            }
                                        }
                                        DualSpeedAudioBar(
                                            onSpeakNormal = { onSpeakNormal(turn.targetReplyRo) },
                                            onSpeakSlow = { onSpeakSlow(turn.targetReplyRo) }
                                        )
                                        if (turn.alternativesRo.isNotEmpty()) {
                                            Text(
                                                text = "Другие естественные варианты:",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            turn.alternativesRo.forEach { alt ->
                                                Text(
                                                    text = "• $alt",
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = QuizletBlue,
                                                    modifier = Modifier.clickable { onSpeakNormal(alt) }
                                                )
                                            }
                                        }
                                        Button(
                                            onClick = {
                                                turnSolved = true
                                                onRecordAttempt(
                                                    SkillType.SPEAKING,
                                                    turn.turnId,
                                                    true,
                                                    "roleplay_free_${activeScenario.scenarioId}"
                                                )
                                            },
                                            shape = RoundedCornerShape(12.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = QuizletGreen),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .defaultMinSize(minHeight = 48.dp)
                                                .testTag("btn_rp_free_confirm")
                                        ) {
                                            Text("Произнёс(ла) вслух — засчитать", fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (turn.culturalTipRu.isNotBlank() && turnSolved) {
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = QuizletBlueSoft,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "🇷🇴 Культурная заметка: ${turn.culturalTipRu}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = QuizletBlue,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }

            if (turnSolved) {
                item {
                    Button(
                        onClick = {
                            if (turnIndex < activeScenario.turns.lastIndex) {
                                turnIndex++
                            } else {
                                completedScenarios[activeScenario.scenarioId] = true
                                isScenarioDone = true
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = QuizletBlue),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 50.dp)
                            .testTag("btn_rp_next_turn")
                    ) {
                        Text(
                            text = if (turnIndex < activeScenario.turns.lastIndex) "Следующая реплика →" else "Завершить диалог 🎉",
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }
    }
}
