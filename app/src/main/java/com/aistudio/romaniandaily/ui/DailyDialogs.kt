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

/** Диалог: пропущено слишком много этапов, день не засчитан. */
@Composable
fun TooManySkipsDialog(
    skippedCount: Int,
    onCatchUp: () -> Unit,
    onLater: () -> Unit
) {
    val doneCount = TOTAL_DAILY_STEPS - skippedCount
    AlertDialog(
        onDismissRequest = onLater,
        title = { Text("День пока не засчитан", fontWeight = FontWeight.Bold) },
        text = {
            Text(
                "Пройдено этапов: $doneCount из $TOTAL_DAILY_STEPS, пропущено: $skippedCount. " +
                    "Чтобы день засчитался, пройдите хотя бы ${TOTAL_DAILY_STEPS - MAX_SKIPPED_DAILY_STEPS} этапов. " +
                    "Прогресс сохранён — можно вернуться к пропущенным сейчас или позже.",
                style = MaterialTheme.typography.bodyLarge
            )
        },
        confirmButton = {
            Button(onClick = onCatchUp, shape = RoundedCornerShape(14.dp)) {
                Text("К пропущенным этапам", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onLater) { Text("Позже") }
        },
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(28.dp)
    )
}

/** Диалог: все дни курса пройдены. */
@Composable
fun CourseCompleteDialog(
    lastCourseDay: Int,
    onRestart: () -> Unit,
    onPractice: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Курс пройден! 🎓", fontWeight = FontWeight.Bold) },
        text = {
            Text(
                "Вы прошли все $lastCourseDay дней курса. Можно пройти его заново с 1-го дня — " +
                    "выученные слова, серия и питомец сохранятся. Или повторяйте слова в разделе «Практика».",
                style = MaterialTheme.typography.bodyLarge
            )
        },
        confirmButton = {
            Button(onClick = onRestart, shape = RoundedCornerShape(14.dp)) {
                Text("Начать заново с 1 дня", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onPractice) { Text("К практике") }
        },
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(28.dp)
    )
}

/** Поздравление по завершении дня. */
@Composable
fun DayFinishedDialog(
    streak: Int,
    finishedLastCourseDay: Boolean,
    petAdopted: Boolean,
    petName: String,
    onContinue: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onContinue,
        icon = {
            IconBadge(
                icon = Icons.Rounded.EmojiEvents,
                tint = MaterialTheme.colorScheme.secondary,
                background = MaterialTheme.colorScheme.secondaryContainer,
                size = 64.dp
            )
        },
        title = {
            Text(
                "День завершён!",
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Center
            )
        },
        text = {
            val petRewardLine = if (petAdopted) {
                "\nБонус питомцу $petName: +75 XP · +40 🪙 · сытость +15%"
            } else {
                "\nБонус к прогрессу: +75 XP · +40 🪙 (выберите питомца во вкладке «Питомец»!)"
            }
            Text(
                "Отличная работа! Серия: $streak 🔥\n" +
                    (if (finishedLastCourseDay) "Это был последний день курса — вы прошли его целиком! 🎓" else "Следующий день курса уже открыт.") +
                    petRewardLine,
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(
                onClick = onContinue,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Продолжить", fontWeight = FontWeight.Bold)
            }
        },
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(28.dp)
    )
}
