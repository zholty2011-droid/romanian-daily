package com.aistudio.romaniandaily.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Autorenew
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aistudio.romaniandaily.data.model.PetSpecies
import com.aistudio.romaniandaily.data.model.PetState
import com.aistudio.romaniandaily.data.model.Phrase
import com.aistudio.romaniandaily.data.model.Word
import com.aistudio.romaniandaily.ui.components.AppCard
import com.aistudio.romaniandaily.ui.components.DAILY_STUDY_STEPS_COUNT
import com.aistudio.romaniandaily.ui.components.DailySteps
import com.aistudio.romaniandaily.ui.components.IconBadge
import com.aistudio.romaniandaily.ui.components.PetArtwork
import com.aistudio.romaniandaily.ui.components.ProgressBar
import com.aistudio.romaniandaily.ui.components.SectionLabel
import com.aistudio.romaniandaily.ui.theme.*

@Composable
fun HomeScreen(
    currentDay: Int,
    dailyWords: List<Word>,
    dailyPhrases: List<Phrase> = emptyList(),
    allWordsCount: Int,
    learnedCount: Int,
    dueSrsCount: Int,
    allDays: List<Int>,
    onSelectDay: (Int) -> Unit,
    onStartDay: () -> Unit,
    onStartDayFromBeginning: (() -> Unit)? = null,
    savedStep: Int = 1,
    onNavigate: (String) -> Unit,
    onSpeak: (String) -> Unit = {},
    petState: PetState = PetState(),
    onQuickPet: () -> Unit = {},
    modifier: Modifier = Modifier,
    streak: Int = 0,
    wrongCount: Int = 0
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        HeroCard(
            currentDay = currentDay,
            totalDays = allDays.size,
            dailyPhrasesCount = dailyPhrases.size,
            allWordsCount = allWordsCount,
            learnedCount = learnedCount,
            savedStep = savedStep,
            onStartDay = onStartDay,
            onStartDayFromBeginning = onStartDayFromBeginning ?: onStartDay
        )

        HomePetCard(
            petState = petState,
            onQuickPet = onQuickPet,
            onOpenPet = { onNavigate("pet") }
        )

        // Быстрые показатели
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            QuickStat(
                value = "$dueSrsCount",
                label = "к повторению",
                accent = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f),
                onClick = { onNavigate("natural_review") }
            )
            QuickStat(
                value = "$streak",
                label = if (streak == 1) "день подряд" else "дней подряд",
                accent = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.weight(1f),
                onClick = { onNavigate("stats") }
            )
            QuickStat(
                value = "$wrongCount",
                label = "трудных слов",
                accent = AppPalette.danger,
                modifier = Modifier.weight(1f),
                onClick = { onNavigate("practice") }
            )
        }

        // Выбор дня
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SectionLabel("Курс · ${allDays.size} дней")
            DayPicker(
                days = allDays,
                currentDay = currentDay,
                onSelectDay = onSelectDay
            )
        }

        // Слова дня
        if (dailyWords.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    SectionLabel("Слова дня")
                    Text(
                        text = "Все слова",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable { onNavigate("dictionary") }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(end = 4.dp)
                ) {
                    items(dailyWords, key = { it.id }) { w ->
                        WordChip(word = w, onClick = { onSpeak(w.word) })
                    }
                }
            }
        }

        // Фразы дня
        if (dailyPhrases.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    SectionLabel("Фразы дня (${dailyPhrases.size})")
                    Text(
                        text = "Все фразы",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable { onNavigate("phrases") }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(end = 4.dp)
                ) {
                    items(dailyPhrases, key = { it.id }) { phrase ->
                        PhraseChip(phrase = phrase, onClick = { onSpeak(phrase.ro) })
                    }
                }
            }
        }

        // Разделы
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            SectionLabel("Разделы")
            val tiles = listOf(
                HomeTile("friends", "Друзья", "Прогресс и уведомления", Icons.Rounded.Group, TileTone.Primary, "action_friends"),
                HomeTile("citizenship", "Гражданство", "Присяга и вопросы ANC", Icons.Rounded.AccountBalance, TileTone.Primary, "action_citizenship"),
                HomeTile("dialogs", "Диалоги", "Кафе, врач, магазин", Icons.AutoMirrored.Rounded.Chat, TileTone.Tertiary, "action_dialogs"),
                HomeTile("phrases", "Фразы", "100 фраз на каждый день", Icons.Rounded.FormatQuote, TileTone.Secondary, "action_phrases"),
                HomeTile("dictionary", "Словарь", "$allWordsCount слов с озвучкой", Icons.AutoMirrored.Rounded.MenuBook, TileTone.Success, "action_dictionary"),
                HomeTile("natural_hub", "Natural курс", "Истории, цепочки и SRS", Icons.Rounded.AutoAwesome, TileTone.Primary, "action_natural_hub"),
                HomeTile("verbs", "Глаголы", "Спряжение и тест дня", Icons.Rounded.Translate, TileTone.Tertiary, "action_verbs"),
                HomeTile("numbers", "Числа и цены", "Счёт, время и покупки", Icons.Rounded.Calculate, TileTone.Secondary, "action_numbers"),
                HomeTile("pronunciation", "Произношение", "Тренировка с микрофоном", Icons.Rounded.Mic, TileTone.Success, "action_pronunciation"),
                HomeTile("import", "Свои слова", "Импорт своих списков", Icons.Rounded.UploadFile, TileTone.Neutral, "action_custom_words"),
                HomeTile("settings", "Настройки", "Озвучка, тема, сброс", Icons.Rounded.Settings, TileTone.Neutral, "action_settings")
            )
            tiles.chunked(2).forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    row.forEach { tile ->
                        FeatureTile(
                            tile = tile,
                            onClick = { onNavigate(tile.route) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (row.size == 1) Spacer(modifier = Modifier.weight(1f))
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}

// ---------------------------------------------------------------------------

@Composable
private fun HeroCard(
    currentDay: Int,
    totalDays: Int,
    dailyPhrasesCount: Int,
    allWordsCount: Int,
    learnedCount: Int,
    savedStep: Int = 1,
    onStartDay: () -> Unit,
    onStartDayFromBeginning: () -> Unit = onStartDay
) {
    val pct = if (allWordsCount > 0) learnedCount.toFloat() / allWordsCount else 0f
    val onHero = AppPalette.onHero

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(
                Brush.linearGradient(listOf(AppPalette.heroStart, AppPalette.heroEnd))
            )
            .testTag("home_hero_card")
    ) {
        // Декоративные круги
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = 60.dp, y = (-70).dp)
                .size(200.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.07f))
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .offset(x = (-40).dp, y = 50.dp)
                .size(130.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.05f))
        )

        Column(modifier = Modifier.padding(22.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "УРОК НА СЕГОДНЯ",
                        style = MaterialTheme.typography.labelSmall,
                        color = FlagYellow
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "День $currentDay",
                        style = MaterialTheme.typography.displayLarge,
                        color = onHero
                    )
                    Text(
                        text = buildString {
                            append("из $totalDays · 10 слов")
                            if (dailyPhrasesCount > 0) append(" · $dailyPhrasesCount фр.")
                            append(" · ${DailySteps.size} этапов")
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = onHero.copy(alpha = 0.75f)
                    )
                }
                ProgressRing(progress = pct, label = "${(pct * 100).toInt()}%", sub = "курса")
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Этапы урока: сначала изучение, затем проверка
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "1. Изучение: " + DailySteps.take(DAILY_STUDY_STEPS_COUNT).joinToString("  ›  "),
                    style = MaterialTheme.typography.bodySmall,
                    color = onHero.copy(alpha = 0.85f),
                    lineHeight = 17.sp
                )
                Text(
                    text = "2. Проверка: " + DailySteps.drop(DAILY_STUDY_STEPS_COUNT).joinToString("  ›  "),
                    style = MaterialTheme.typography.bodySmall,
                    color = onHero.copy(alpha = 0.7f),
                    lineHeight = 17.sp
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            val isResuming = savedStep in 2..DailySteps.size
            Button(
                onClick = onStartDay,
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 54.dp)
                    .testTag("start_day_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White,
                    contentColor = PrimaryDeepLight
                ),
                shape = RoundedCornerShape(18.dp),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isResuming) {
                        "Продолжить: этап $savedStep (${DailySteps.getOrElse(savedStep - 1) { "" }})"
                    } else {
                        "Начать урок · Этап 1: Слова"
                    },
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            if (isResuming) {
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = onStartDayFromBeginning,
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("start_day_from_beginning_button"),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = Color.White
                    )
                ) {
                    Text(
                        text = "Сначала · Этап 1: Слова (карточки)",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun ProgressRing(progress: Float, label: String, sub: String) {
    val animated by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(700),
        label = "ring"
    )
    Box(modifier = Modifier.size(84.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = 8.dp.toPx()
            drawArc(
                color = Color.White.copy(alpha = 0.18f),
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = stroke)
            )
            drawArc(
                color = FlagYellow,
                startAngle = -90f,
                sweepAngle = 360f * animated.coerceAtLeast(0.01f),
                useCenter = false,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = label,
                fontSize = 17.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White
            )
            Text(
                text = sub,
                fontSize = 10.sp,
                color = Color.White.copy(alpha = 0.7f)
            )
        }
    }
}

@Composable
private fun QuickStat(
    value: String,
    label: String,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    AppCard(modifier = modifier, shape = RoundedCornerShape(18.dp), onClick = onClick) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold,
                color = accent
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun DayPicker(
    days: List<Int>,
    currentDay: Int,
    onSelectDay: (Int) -> Unit
) {
    val startIndex = (days.indexOf(currentDay) - 2).coerceAtLeast(0)
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = startIndex)

    LazyRow(
        state = listState,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("action_toggle_days")
    ) {
        items(days) { day ->
            val selected = day == currentDay
            val passed = day < currentDay
            val shape = RoundedCornerShape(16.dp)
            Column(
                modifier = Modifier
                    .width(52.dp)
                    .clip(shape)
                    .background(
                        when {
                            selected -> MaterialTheme.colorScheme.primary
                            else -> MaterialTheme.colorScheme.surface
                        }
                    )
                    .border(
                        width = 1.dp,
                        color = if (selected) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.outline,
                        shape = shape
                    )
                    .clickable { onSelectDay(day) }
                    .padding(vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "день",
                    fontSize = 10.sp,
                    color = if (selected) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.75f)
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "$day",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (selected) MaterialTheme.colorScheme.onPrimary
                    else MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                if (passed) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = "Пройден",
                        tint = AppPalette.success,
                        modifier = Modifier.size(12.dp)
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(
                                if (selected) FlagYellow
                                else MaterialTheme.colorScheme.outline
                            )
                    )
                }
            }
        }
    }
}

@Composable
private fun WordChip(word: Word, onClick: () -> Unit = {}) {
    AppCard(shape = RoundedCornerShape(16.dp), onClick = onClick) {
        Column(
            modifier = Modifier
                .widthIn(min = 96.dp, max = 180.dp)
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Text(
                text = word.word,
                style = MaterialTheme.typography.titleMedium.copy(fontFamily = FontFamily.Serif),
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = word.translation,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun PhraseChip(phrase: Phrase, onClick: () -> Unit = {}) {
    AppCard(shape = RoundedCornerShape(16.dp), onClick = onClick) {
        Column(
            modifier = Modifier
                .widthIn(min = 140.dp, max = 230.dp)
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Text(
                text = phrase.ro,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = phrase.ru,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

// ---------------------------------------------------------------------------

private enum class TileTone { Primary, Secondary, Tertiary, Success, Neutral }

private data class HomeTile(
    val route: String,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val tone: TileTone,
    val testTag: String
)

@Composable
private fun FeatureTile(
    tile: HomeTile,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val (tint, bg) = when (tile.tone) {
        TileTone.Primary -> scheme.primary to scheme.primaryContainer
        TileTone.Secondary -> scheme.secondary to scheme.secondaryContainer
        TileTone.Tertiary -> scheme.tertiary to scheme.tertiaryContainer
        TileTone.Success -> AppPalette.success to AppPalette.successContainer
        TileTone.Neutral -> scheme.onSurfaceVariant to scheme.surfaceVariant
    }
    AppCard(
        modifier = modifier.testTag(tile.testTag),
        shape = RoundedCornerShape(20.dp),
        onClick = onClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 120.dp)
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            IconBadge(icon = tile.icon, tint = tint, background = bg, size = 40.dp)
            Spacer(modifier = Modifier.height(14.dp))
            Column {
                Text(
                    text = tile.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = scheme.onSurface
                )
                Text(
                    text = tile.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun HomePetCard(
    petState: PetState,
    onQuickPet: () -> Unit,
    onOpenPet: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    var tapReact by remember { mutableIntStateOf(0) }

    if (!petState.isAdopted) {
        AppCard(
            color = scheme.secondaryContainer.copy(alpha = 0.55f),
            shape = RoundedCornerShape(22.dp),
            onClick = onOpenPet,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("home_pet_adopt_card")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                IconBadge(
                    icon = Icons.Rounded.Pets,
                    tint = scheme.secondary,
                    background = scheme.surface,
                    size = 48.dp
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Тамагочи-спутник",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = scheme.onSurface
                    )
                    Text(
                        text = "Выбери животное! Проходи задания и дни, получай бонусы и расти вместе с ним.",
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(scheme.primary)
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "Выбрать",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = scheme.onPrimary
                    )
                }
            }
        }
        return
    }

    val species = petState.species ?: PetSpecies.URSULET
    AppCard(
        shape = RoundedCornerShape(22.dp),
        onClick = onOpenPet,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("home_pet_card")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            PetArtwork(
                species = species,
                stage = petState.stage,
                mood = petState.mood,
                accessory = petState.equippedAccessory,
                reactionTrigger = tapReact,
                onTapPet = {
                    tapReact++
                    onQuickPet()
                },
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(scheme.primaryContainer.copy(alpha = 0.45f))
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = petState.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = scheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(scheme.primaryContainer)
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "Ур. ${petState.level}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = scheme.primary
                        )
                    }
                }
                Text(
                    text = "${petState.stage.titleRu} · ${petState.mood.titleRu} · 🪙 ${petState.coins}",
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                ProgressBar(
                    progress = petState.levelProgress,
                    color = FlagYellow,
                    height = 6.dp
                )
                Text(
                    text = "🍎 ${petState.hunger}%  💛 ${petState.happiness}%  ⚡ ${petState.energy}%",
                    style = MaterialTheme.typography.labelSmall,
                    color = scheme.onSurfaceVariant
                )
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(6.dp),
                horizontalAlignment = Alignment.End
            ) {
                FilledTonalButton(
                    onClick = {
                        tapReact++
                        onQuickPet()
                    },
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                    modifier = Modifier
                        .height(34.dp)
                        .testTag("home_quick_pet_button")
                ) {
                    Text("Погладить", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
                Text(
                    text = if (petState.needsCare) "Нужна забота!" else "Ухаживать →",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (petState.needsCare) AppPalette.danger else scheme.primary
                )
            }
        }
    }
}

