package com.aistudio.romaniandaily.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aistudio.romaniandaily.data.model.AppLanguage
import com.aistudio.romaniandaily.data.model.VerbConjugation
import com.aistudio.romaniandaily.data.model.VerbTense
import com.aistudio.romaniandaily.data.repository.VerbsData
import com.aistudio.romaniandaily.ui.components.TopBackButton
import com.aistudio.romaniandaily.ui.components.VerbWriteDrill
import com.aistudio.romaniandaily.ui.components.VerbWriteDrillActionDock
import com.aistudio.romaniandaily.ui.components.rememberVerbWriteDrillState
import com.aistudio.romaniandaily.ui.components.verbTasksForTense
import com.aistudio.romaniandaily.ui.theme.*

@Composable
fun DailyVerbStepScreen(
    currentDay: Int,
    currentLanguage: AppLanguage,
    onSpeak: (String) -> Unit,
    onFinishStep: () -> Unit,
    onSkipStep: () -> Unit,
    onBack: () -> Unit,
    stepLabel: String = "День $currentDay • Глагол дня",
    finishButtonText: String = "Далее: Аудирование ⏩",
    modifier: Modifier = Modifier
) {
    val verb = remember(currentDay, currentLanguage) {
        VerbsData.getVerbForDay(currentDay, currentLanguage)
    }
    var selectedTense by remember { mutableStateOf(VerbTense.PRESENT) }
    val pronouns = remember(currentLanguage) {
        VerbsData.getPronouns(currentLanguage)
    }

    val forms = when (selectedTense) {
        VerbTense.PRESENT -> verb.present
        VerbTense.PERFECT_COMPUS -> verb.perfectCompus
        VerbTense.VIITOR -> verb.viitor
    }

    // Письменная тренировка: все 6 лиц выбранного времени, ответ набирается буквами
    var drillRound by remember { mutableIntStateOf(0) }
    var drillActive by remember(verb, selectedTense) { mutableStateOf(false) }
    var drillDone by remember(verb, selectedTense, drillRound) { mutableStateOf(false) }
    val drillTasks = remember(verb, selectedTense, drillRound) { verbTasksForTense(verb, selectedTense) }
    val drillState = rememberVerbWriteDrillState(
        tasks = drillTasks,
        pronouns = pronouns,
        onSpeak = onSpeak,
        onFinished = { _, _ -> drillDone = true }
    )

    val scrollState = rememberScrollState()
    LaunchedEffect(drillActive, drillState.index) {
        if (drillActive) {
            scrollState.scrollTo(0)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        TopBackButton(
            onBack = {
                if (drillActive && !drillDone) {
                    drillActive = false
                } else {
                    onBack()
                }
            },
            title = if (drillActive && !drillDone) "Письмо • ${selectedTense.titleRo}" else "",
            onSkip = onSkipStep
        )

        Spacer(modifier = Modifier.height(4.dp))

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (!drillActive || drillDone) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = stepLabel,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            letterSpacing = 0.5.sp
                        )
                        Text(
                            text = "Глагол дня: ${verb.infinitive}",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }

                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = "⚡ Глагол дня",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                // Hero Card for the Verb
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                    shadowElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = verb.infinitive,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Значение: ${verb.translation}",
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        IconButton(
                            onClick = { onSpeak(verb.infinitive) },
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer)
                        ) {
                            Icon(
                                imageVector = Icons.Default.VolumeUp,
                                contentDescription = "Озвучить инфинитив",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Tense Tabs
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                            .padding(2.dp)
                    ) {
                        VerbTense.values().forEach { tense ->
                            val isSelected = selectedTense == tense
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (isSelected) MaterialTheme.colorScheme.surface else Color.Transparent,
                                shadowElevation = if (isSelected) 1.dp else 0.dp,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(32.dp)
                                    .clickable { selectedTense = tense }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = tense.getTitle(currentLanguage),
                                        fontSize = 11.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // 2-Column Conjugation Grid (Left: 0,1,2 Singular, Right: 3,4,5 Plural)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        // Left: Singular
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            for (i in 0..2) {
                                if (i < forms.size) {
                                    val pro = pronouns.getOrElse(i) { "" }
                                    val form = forms[i]
                                    val proRu = VerbsData.pronounsRu.getOrElse(i) { "" }
                                    VerbItemCell(
                                        pronoun = pro,
                                        form = form,
                                        pronounRu = proRu,
                                        onClick = { onSpeak("$pro $form") }
                                    )
                                }
                            }
                        }

                        // Right: Plural
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            for (i in 3..5) {
                                if (i < forms.size) {
                                    val pro = pronouns.getOrElse(i) { "" }
                                    val form = forms[i]
                                    val proRu = VerbsData.pronounsRu.getOrElse(i) { "" }
                                    VerbItemCell(
                                        pronoun = pro,
                                        form = form,
                                        pronounRu = proRu,
                                        onClick = { onSpeak("$pro $form") }
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Example Sentence
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSpeak(verb.exampleRo) }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = verb.exampleRo,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = verb.exampleRu,
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Icon(
                                imageVector = Icons.Default.VolumeUp,
                                contentDescription = "Озвучить пример",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
            }

            // Письменная тренировка спряжения
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.12f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (!drillActive || drillDone) {
                        Text(
                            text = "✍️ Напиши формы: ${selectedTense.titleRo} (${selectedTense.titleRu.lowercase()})",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    if (!drillActive) {
                        Text(
                            text = "Таблица спрячется — впиши все 6 форм по памяти. Время можно сменить вкладками выше.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Button(
                            onClick = { drillActive = true },
                            modifier = Modifier.fillMaxWidth().height(46.dp).testTag("btn_verb_drill_start"),
                            shape = CircleShape
                        ) { Text("Начать письмо", fontWeight = FontWeight.Bold) }
                    } else {
                        VerbWriteDrill(
                            state = drillState,
                            onSpeak = onSpeak,
                            onRestart = { drillRound++ },
                            showVerbName = true,
                            showInlineActionDock = false
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (drillActive && !drillDone) {
            VerbWriteDrillActionDock(state = drillState)
        } else {
            // Continue Button
            Button(
                onClick = onFinishStep,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("btn_daily_verb_finish"),
                shape = CircleShape
            ) {
                Text(finishButtonText, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun VerbItemCell(
    pronoun: String,
    form: String,
    pronounRu: String,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 5.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = pronoun,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = form,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Text(
                text = pronounRu,
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
            )
        }
    }
}
