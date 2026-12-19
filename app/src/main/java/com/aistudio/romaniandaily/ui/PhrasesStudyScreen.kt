package com.aistudio.romaniandaily.ui

import androidx.compose.foundation.BorderStroke
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aistudio.romaniandaily.data.model.*
import com.aistudio.romaniandaily.data.repository.CitizenshipData
import com.aistudio.romaniandaily.data.repository.RomanianRepository
import com.aistudio.romaniandaily.data.repository.RomanianWordForms
import com.aistudio.romaniandaily.data.repository.StudiedVocabulary
import com.aistudio.romaniandaily.data.repository.NaturalThemes
import com.aistudio.romaniandaily.ui.components.TtsVoiceBanner
import com.aistudio.romaniandaily.data.repository.VerbsData
import com.aistudio.romaniandaily.ui.components.AppBottomNavigation
import com.aistudio.romaniandaily.ui.components.AppHeader
import com.aistudio.romaniandaily.ui.components.DailyStepper
import com.aistudio.romaniandaily.ui.components.IconBadge
import com.aistudio.romaniandaily.ui.components.PetArtwork
import com.aistudio.romaniandaily.ui.components.ProgressBar
import com.aistudio.romaniandaily.ui.components.SpeakerButton
import com.aistudio.romaniandaily.ui.components.TopBackButton
import com.aistudio.romaniandaily.ui.screens.*
import com.aistudio.romaniandaily.ui.theme.AppPalette
import com.aistudio.romaniandaily.ui.theme.RomanianDailyTheme
import com.aistudio.romaniandaily.util.TtsManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun PhrasesStudyScreen(
    phrases: List<Phrase>,
    onSpeak: (String) -> Unit,
    onFinish: () -> Unit,
    onBack: () -> Unit,
    stepTitle: String? = null,
    onSkipStep: (() -> Unit)? = null,
    finishButtonText: String = "Завершить",
    onMarkPhrase: ((Phrase, Boolean) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    if (phrases.isEmpty()) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(18.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            TopBackButton(onBack = onBack, onSkip = onSkipStep)
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Фразы для этого шага не найдены.",
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center
                )
                Button(
                    onClick = if (onSkipStep != null) onFinish else onBack,
                    shape = CircleShape,
                    modifier = Modifier.height(48.dp)
                ) {
                    Text(if (onSkipStep != null) finishButtonText else "Назад")
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
        return
    }

    var idx by remember(phrases) { mutableIntStateOf(0) }
    var isRevealed by remember(phrases) { mutableStateOf(false) }
    var knownCount by remember(phrases) { mutableIntStateOf(0) }

    if (idx >= phrases.size) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Фразы пройдены!",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = if (onMarkPhrase != null) {
                    "Вы повторили ${phrases.size} фраз (уверенно: $knownCount)."
                } else {
                    "Вы изучили ${phrases.size} полезных разговорных фраз."
                },
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(28.dp))
            Button(
                onClick = onFinish,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("btn_phrases_finish"),
                shape = CircleShape
            ) {
                Text(finishButtonText, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
        return
    }

    val phrase = phrases[idx]
    val progress = (idx + 1).toFloat() / phrases.size.toFloat()
    val placeLabel = when (phrase.place) {
        "home" -> "🏠 Дома"
        "custom" -> "✍️ Своя фраза"
        else -> "🚶 На людях"
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(18.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            TopBackButton(onBack = onBack, onSkip = onSkipStep)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (!stepTitle.isNullOrBlank()) "$stepTitle • ${idx + 1}/${phrases.size}" else "Фраза ${idx + 1}/${phrases.size}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            ProgressBar(progress = progress)
        }

        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(vertical = 12.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer)
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = placeLabel,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    Text(
                        text = phrase.ro,
                        style = MaterialTheme.typography.headlineMedium.copy(fontSize = 26.sp, lineHeight = 32.sp),
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    SpeakerButton(onClick = { onSpeak(phrase.ro) })

                    if (isRevealed) {
                        Spacer(modifier = Modifier.height(22.dp))
                        HorizontalDivider(
                            modifier = Modifier.fillMaxWidth(0.75f),
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                        Text(
                            text = phrase.ru,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        if (!isRevealed) {
            Button(
                onClick = {
                    isRevealed = true
                    onSpeak(phrase.ro)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("phrase_reveal_button"),
                shape = CircleShape
            ) {
                Text("Показать перевод", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        } else if (onMarkPhrase != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        onMarkPhrase(phrase, false)
                        idx++
                        isRevealed = false
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("phrase_unknown_button"),
                    shape = CircleShape
                ) {
                    Text("Не помню", fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = {
                        knownCount++
                        onMarkPhrase(phrase, true)
                        idx++
                        isRevealed = false
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("phrase_known_button"),
                    shape = CircleShape
                ) {
                    Text("Знаю", fontWeight = FontWeight.Bold)
                }
            }
        } else {
            Button(
                onClick = {
                    idx++
                    isRevealed = false
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("phrase_next_button"),
                shape = CircleShape
            ) {
                Text(if (idx == phrases.size - 1) finishButtonText else "Далее", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
