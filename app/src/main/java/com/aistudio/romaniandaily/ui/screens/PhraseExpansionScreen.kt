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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aistudio.romaniandaily.data.model.PhraseChain
import com.aistudio.romaniandaily.data.model.SkillType
import com.aistudio.romaniandaily.ui.components.DualSpeedAudioBar
import com.aistudio.romaniandaily.ui.components.SentenceWordFormsSection
import com.aistudio.romaniandaily.ui.components.TopBackButton
import com.aistudio.romaniandaily.ui.theme.*

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PhraseExpansionScreen(
    chains: List<PhraseChain>,
    onSpeakNormal: (String) -> Unit,
    onSpeakSlow: (String) -> Unit,
    onRecordAttempt: (skill: SkillType, itemId: String, isCorrect: Boolean, contextTag: String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedChainId by remember(chains) { mutableStateOf(chains.firstOrNull()?.chainId) }
    val activeChain = chains.find { it.chainId == selectedChainId } ?: chains.firstOrNull()
    val practicedStepKeys = remember { mutableStateMapOf<String, Boolean>() }
    val revealedTranslations = remember { mutableStateMapOf<String, Boolean>() }
    var isBuilderMode by remember { mutableStateOf(false) }

    // Builder state per active chain
    var builderStepIdx by remember(activeChain?.chainId) { mutableIntStateOf(0) }
    var selectedNewPart by remember(activeChain?.chainId, builderStepIdx) { mutableStateOf<String?>(null) }
    var builderSolved by remember(activeChain?.chainId, builderStepIdx) { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            TopBackButton(onBack = onBack, title = "Рост фраз")
        }

        item {
            Column {
                Text(
                    text = "Постепенное развитие фраз",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "От одного знакомого слова к естественной вежливой фразе (~70% знакомого + ~30% нового на каждом шаге).",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (chains.isNotEmpty()) {
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(chains, key = { it.chainId }) { chain ->
                        FilterChip(
                            selected = chain.chainId == activeChain?.chainId,
                            onClick = { selectedChainId = chain.chainId },
                            label = {
                                Text(
                                    text = "${chain.emoji} ${chain.coreWord}",
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            modifier = Modifier.testTag("chain_chip_${chain.chainId}")
                        )
                    }
                }
            }
        }

        if (activeChain != null) {
            val masteredCount = activeChain.steps.count {
                practicedStepKeys["${activeChain.chainId}_${it.levelNumber}"] == true
            }

            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = QuizletBlueSoft,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(text = activeChain.emoji, fontSize = 30.sp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${activeChain.coreWord} — ${activeChain.coreTranslationRu}",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = QuizletBlue
                            )
                            Text(
                                text = "Ситуация: ${activeChain.contextTag} • Освоено $masteredCount/${activeChain.steps.size}",
                                fontSize = 12.sp,
                                color = QuizletBlue.copy(alpha = 0.85f)
                            )
                        }
                    }
                }
            }

            // Mode toggle: Study vs Active Chunk Builder
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = !isBuilderMode,
                        onClick = { isBuilderMode = false },
                        leadingIcon = {
                            Icon(Icons.Default.MenuBook, contentDescription = null, modifier = Modifier.size(16.dp))
                        },
                        label = { Text("Ступени роста", fontWeight = FontWeight.Bold) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tab_chain_study")
                    )
                    FilterChip(
                        selected = isBuilderMode,
                        onClick = { isBuilderMode = true },
                        leadingIcon = {
                            Icon(Icons.Default.Build, contentDescription = null, modifier = Modifier.size(16.dp))
                        },
                        label = { Text("Сборка новой части", fontWeight = FontWeight.Bold) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tab_chain_builder")
                    )
                }
            }

            if (isBuilderMode) {
                val buildableSteps = activeChain.steps.filter { it.newPart.isNotBlank() }.ifEmpty { activeChain.steps }
                val step = buildableSteps.getOrNull(builderStepIdx)

                if (step != null) {
                    item {
                        val distractors = remember(activeChain.chainId, step.levelNumber, chains) {
                            val ownOtherParts = activeChain.steps
                                .map { it.newPart }
                                .filter { it.isNotBlank() && !it.equals(step.newPart, ignoreCase = true) }
                            val globalParts = chains
                                .filter { it.chainId != activeChain.chainId }
                                .flatMap { it.steps }
                                .map { it.newPart }
                                .filter { it.isNotBlank() && !it.equals(step.newPart, ignoreCase = true) }
                            ((ownOtherParts + globalParts).distinct().shuffled().take(2) + step.newPart).shuffled()
                        }

                        LaunchedEffect(activeChain.chainId, builderStepIdx) {
                            onSpeakNormal(step.romanian)
                        }

                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.2.dp, QuizletBlue.copy(alpha = 0.35f)),
                            shadowElevation = 2.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "СТУПЕНЬ ${builderStepIdx + 1}/${buildableSteps.size}",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = QuizletBlue,
                                        letterSpacing = 0.8.sp
                                    )
                                    if (step.grammarPattern.isNotEmpty()) {
                                        Text(
                                            text = step.grammarPattern,
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }

                                Text(
                                    text = "Послушайте расширенную фразу и выберите +30% нового элемента, который добавлен к знакомой основе:",
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    lineHeight = 20.sp
                                )

                                DualSpeedAudioBar(
                                    onSpeakNormal = { onSpeakNormal(step.romanian) },
                                    onSpeakSlow = { onSpeakSlow(step.romanian) }
                                )

                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = QuizletGreenSoft,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text(
                                            text = "Знакомая база (~70%):",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = QuizletGreenDark
                                        )
                                        Text(
                                            text = step.familiarPart.ifEmpty { activeChain.coreWord },
                                            fontSize = 17.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = QuizletGreenDark
                                        )
                                        Text(
                                            text = "Смысл цели: ${step.translationRu}",
                                            fontSize = 12.sp,
                                            color = QuizletGreenDark.copy(alpha = 0.85f),
                                            modifier = Modifier.padding(top = 4.dp)
                                        )
                                    }
                                }

                                distractors.forEachIndexed { idx, candidate ->
                                    val isSelected = selectedNewPart == candidate
                                    val isRight = candidate == step.newPart
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = when {
                                            isSelected && isRight -> QuizletGreenSoft
                                            isSelected && !isRight -> QuizletCoralSoft
                                            else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                                        },
                                        border = BorderStroke(
                                            1.4.dp,
                                            when {
                                                isSelected && isRight -> QuizletGreen
                                                isSelected && !isRight -> QuizletCoral
                                                else -> Color.Transparent
                                            }
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .defaultMinSize(minHeight = 48.dp)
                                            .clickable {
                                                if (!builderSolved) {
                                                    selectedNewPart = candidate
                                                    val stepKey = "${activeChain.chainId}_${step.levelNumber}"
                                                    onRecordAttempt(
                                                        SkillType.SPEAKING,
                                                        stepKey,
                                                        isRight,
                                                        "chain_builder_${activeChain.chainId}"
                                                    )
                                                    if (isRight) {
                                                        builderSolved = true
                                                        practicedStepKeys[stepKey] = true
                                                    } else {
                                                        onSpeakSlow(step.romanian)
                                                    }
                                                }
                                            }
                                            .testTag("chain_builder_opt_$idx")
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 14.dp, vertical = 12.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "+ $candidate",
                                                fontSize = 15.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            if (isSelected && isRight) {
                                                Icon(
                                                    imageVector = Icons.Default.CheckCircle,
                                                    contentDescription = "Верно",
                                                    tint = QuizletGreen
                                                )
                                            }
                                        }
                                    }
                                }

                                if (builderSolved) {
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = QuizletBlueSoft,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Text(
                                                text = "Готовая фраза:",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = QuizletBlue
                                            )
                                            Text(
                                                text = step.romanian,
                                                fontSize = 17.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = QuizletBlue
                                            )
                                        }
                                    }

                                    SentenceWordFormsSection(
                                        sentence = step.romanian,
                                        onSpeak = onSpeakNormal
                                    )

                                    Button(
                                        onClick = {
                                            if (builderStepIdx < buildableSteps.lastIndex) {
                                                builderStepIdx++
                                            } else {
                                                builderStepIdx = 0
                                            }
                                            selectedNewPart = null
                                            builderSolved = false
                                        },
                                        shape = RoundedCornerShape(14.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = QuizletBlue),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .defaultMinSize(minHeight = 48.dp)
                                            .testTag("btn_builder_next")
                                    ) {
                                        Text(
                                            text = if (builderStepIdx < buildableSteps.lastIndex) "Следующая ступень →" else "Пройти цепочку заново",
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                items(activeChain.steps, key = { "${activeChain.chainId}_${it.levelNumber}" }) { step ->
                    val stepKey = "${activeChain.chainId}_${step.levelNumber}"
                    val isPracticed = practicedStepKeys[stepKey] == true
                    val showTrans = revealedTranslations[stepKey] == true

                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            1.2.dp,
                            if (isPracticed) QuizletGreen.copy(alpha = 0.6f)
                            else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
                        ),
                        shadowElevation = 1.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = QuizletBlueSoft
                                ) {
                                    Text(
                                        text = "УРОВЕНЬ ${step.levelNumber}",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = QuizletBlue,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                                if (step.grammarPattern.isNotEmpty()) {
                                    Text(
                                        text = step.grammarPattern,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Text(
                                text = step.romanian,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            // Familiar vs New highlights
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                if (step.familiarPart.isNotEmpty()) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = QuizletGreenSoft
                                    ) {
                                        Text(
                                            text = "Знакомо: ${step.familiarPart}",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = QuizletGreenDark,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                                if (step.newPart.isNotEmpty()) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = QuizletYellowSoft
                                    ) {
                                        Text(
                                            text = "+ Новое: ${step.newPart}",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = QuizletYellowDark,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }

                            DualSpeedAudioBar(
                                onSpeakNormal = { onSpeakNormal(step.romanian) },
                                onSpeakSlow = { onSpeakSlow(step.romanian) }
                            )

                            SentenceWordFormsSection(
                                sentence = step.romanian,
                                onSpeak = onSpeakNormal
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                TextButton(
                                    onClick = { revealedTranslations[stepKey] = !showTrans },
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 48.dp)
                                        .testTag("btn_chain_translate_$stepKey")
                                ) {
                                    Icon(Icons.Default.Visibility, contentDescription = "Перевод", modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(if (showTrans) "Скрыть перевод" else "Показать перевод", fontSize = 13.sp)
                                }

                                OutlinedButton(
                                    onClick = {
                                        if (!isPracticed) {
                                            practicedStepKeys[stepKey] = true
                                            onRecordAttempt(SkillType.SPEAKING, stepKey, true, activeChain.chainId)
                                        }
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, if (isPracticed) QuizletGreen else QuizletBlue),
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 48.dp)
                                        .testTag("btn_chain_practice_$stepKey")
                                ) {
                                    if (isPracticed) {
                                        Icon(Icons.Default.CheckCircle, contentDescription = "Отработано", tint = QuizletGreen, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Освоено", fontSize = 12.sp, color = QuizletGreenDark)
                                    } else {
                                        Text("Повторил вслух", fontSize = 12.sp, color = QuizletBlue)
                                    }
                                }
                            }

                            AnimatedVisibility(visible = showTrans) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = QuizletBlueSoft,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = step.translationRu,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = QuizletBlue,
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

