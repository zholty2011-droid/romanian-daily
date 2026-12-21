package com.aistudio.romaniandaily.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aistudio.romaniandaily.data.repository.NaturalThemeDay
import com.aistudio.romaniandaily.data.repository.NaturalThemes
import com.aistudio.romaniandaily.ui.theme.*

/** Карточка темы этапа 10: номер темы, уроки темы и список всех примеров. */
@Composable
fun NaturalThemeCard(
    theme: NaturalThemeDay,
    onSpeak: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showExamples by remember(theme.baseLesson.lessonId, theme.part) { mutableStateOf(false) }
    val base = theme.baseLesson

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("natural_theme_card")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "📚 ТЕМА ${theme.themeNumber} ИЗ ${theme.themesTotal}",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary,
                    letterSpacing = 0.8.sp
                )
                Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer) {
                    Text(
                        text = "${base.level.code} · ${base.level.titleRu}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Text(
                text = base.title,
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (base.subtitleRu.isNotBlank()) {
                Text(
                    text = base.subtitleRu.replace(" и команды TPR", ""),
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Уроки темы: пройденные, текущий, следующие
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                (1..theme.partsTotal).forEach { p ->
                    val title = NaturalThemes.PART_TITLES.getOrElse(p - 1) { "Урок $p" }
                    val (mark, color, weight) = when {
                        p < theme.part -> Triple("✓", AppPalette.success, FontWeight.SemiBold)
                        p == theme.part -> Triple("▶", MaterialTheme.colorScheme.primary, FontWeight.ExtraBold)
                        else -> Triple("○", MaterialTheme.colorScheme.onSurfaceVariant, FontWeight.Normal)
                    }
                    Text(
                        text = "$mark  Урок $p — $title" + if (p == theme.part) " (сегодня)" else "",
                        fontSize = 13.sp,
                        fontWeight = weight,
                        color = color
                    )
                }
            }

            TextButton(
                onClick = { showExamples = !showExamples },
                modifier = Modifier
                    .defaultMinSize(minHeight = 40.dp)
                    .testTag("btn_theme_examples")
            ) {
                Text(
                    text = if (showExamples) "Скрыть примеры темы ▲" else "Все примеры темы (${theme.allExamples.size}) ▼",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            AnimatedVisibility(visible = showExamples) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    theme.allExamples.forEach { ex ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSpeak(ex.ro) }
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (ex.emoji.isNotEmpty()) Text(ex.emoji, fontSize = 18.sp)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = ex.ro,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = ex.ru,
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Default.VolumeUp,
                                    contentDescription = "Озвучить",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
