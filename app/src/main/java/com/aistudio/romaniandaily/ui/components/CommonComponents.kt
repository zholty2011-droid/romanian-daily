package com.aistudio.romaniandaily.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.SlowMotionVideo
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Pets
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aistudio.romaniandaily.data.model.WordForms
import com.aistudio.romaniandaily.data.repository.AdjectiveFullForms
import com.aistudio.romaniandaily.data.repository.RomanianWordForms
import com.aistudio.romaniandaily.ui.theme.*

// ---------------------------------------------------------------------------
// Шапка
// ---------------------------------------------------------------------------

@Composable
fun AppHeader(
    streak: Int,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onTitleClick: () -> Unit,
    coins: Int = 0,
    onPetClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
            .padding(start = 20.dp, end = 14.dp, top = 10.dp, bottom = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .clickable(onClick = onTitleClick)
                .padding(vertical = 4.dp)
                .testTag("header_brand")
        ) {
            BrandMark()
            Column {
                Text(
                    text = "Romanian Daily",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "румынский каждый день",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp),
                modifier = Modifier
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .clickable(onClick = onPetClick)
                    .padding(horizontal = 9.dp, vertical = 6.dp)
                    .testTag("header_coins_badge")
            ) {
                Text(text = "🪙", fontSize = 13.sp)
                Text(
                    text = "$coins",
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    style = MaterialTheme.typography.labelLarge
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.secondaryContainer)
                    .padding(start = 8.dp, end = 10.dp, top = 6.dp, bottom = 6.dp)
                    .testTag("streak_badge")
            ) {
                Icon(
                    imageVector = Icons.Rounded.LocalFireDepartment,
                    contentDescription = "Серия дней",
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "$streak",
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    style = MaterialTheme.typography.labelLarge
                )
            }

            IconButton(
                onClick = onToggleTheme,
                modifier = Modifier
                    .size(40.dp)
                    .testTag("theme_toggle_button")
            ) {
                Icon(
                    imageVector = if (isDarkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                    contentDescription = "Сменить тему",
                    modifier = Modifier.size(22.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/** Логотип: синий скруглённый квадрат с тонкой триколор-полосой снизу. */
@Composable
fun BrandMark(size: Dp = 36.dp) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.3f))
            .background(
                Brush.linearGradient(listOf(AppPalette.heroStart, AppPalette.heroEnd))
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "Ro",
            color = Color.White,
            fontWeight = FontWeight.ExtraBold,
            fontSize = (size.value * 0.4f).sp,
            letterSpacing = (-0.5).sp
        )
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(size * 0.1f)
        ) {
            Box(Modifier.weight(1f).fillMaxHeight().background(FlagBlue))
            Box(Modifier.weight(1f).fillMaxHeight().background(FlagYellow))
            Box(Modifier.weight(1f).fillMaxHeight().background(FlagRed))
        }
    }
}

// ---------------------------------------------------------------------------
// Нижняя навигация
// ---------------------------------------------------------------------------

private data class NavTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val icon: ImageVector,
    val testTag: String
)

private val navTabs = listOf(
    NavTab("home", "Сегодня", Icons.Rounded.Home, Icons.Outlined.Home, "nav_home"),
    NavTab("pet", "Питомец", Icons.Rounded.Pets, Icons.Outlined.Pets, "nav_pet"),
    NavTab("practice", "Практика", Icons.Rounded.FitnessCenter, Icons.Outlined.FitnessCenter, "nav_practice"),
    NavTab("dictionary", "Словарь", Icons.AutoMirrored.Rounded.MenuBook, Icons.AutoMirrored.Rounded.MenuBook, "nav_dictionary"),
    NavTab("stats", "Прогресс", Icons.Rounded.BarChart, Icons.Outlined.BarChart, "nav_stats")
)

@Composable
fun AppBottomNavigation(
    currentRoute: String,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f), thickness = 0.5.dp)
        NavigationBar(
            containerColor = MaterialTheme.colorScheme.surface,
            tonalElevation = 0.dp,
            windowInsets = WindowInsets(0, 0, 0, 0)
        ) {
            navTabs.forEach { tab ->
                val selected = currentRoute == tab.route
                NavigationBarItem(
                    selected = selected,
                    onClick = { onNavigate(tab.route) },
                    icon = {
                        Icon(
                            imageVector = if (selected) tab.selectedIcon else tab.icon,
                            contentDescription = tab.label
                        )
                    },
                    label = {
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    modifier = Modifier.testTag(tab.testTag)
                )
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Ежедневный урок: индикатор этапов
// ---------------------------------------------------------------------------

val DailySteps = listOf(
    "Слова", "Письмо", "Грамматика", "Глагол", "Аудирование", "Конструктор", "Диалог", "Предложения"
)

@Composable
fun DailyStepper(
    day: Int,
    step: Int,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val total = DailySteps.size
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
            .padding(start = 20.dp, end = 10.dp, top = 6.dp, bottom = 4.dp)
            .testTag("daily_stepper"),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "ДЕНЬ $day · ЭТАП $step ИЗ $total",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = DailySteps.getOrElse(step - 1) { "" },
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
            IconButton(onClick = onClose, modifier = Modifier.testTag("daily_close")) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Выйти из урока",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(end = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            for (i in 1..total) {
                val color by animateColorAsState(
                    targetValue = when {
                        i < step -> MaterialTheme.colorScheme.primary
                        i == step -> MaterialTheme.colorScheme.secondary
                        else -> MaterialTheme.colorScheme.surfaceVariant
                    },
                    animationSpec = tween(300),
                    label = "stepColor"
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(5.dp)
                        .clip(CircleShape)
                        .background(color)
                )
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Базовые элементы
// ---------------------------------------------------------------------------

@Composable
fun SpeakerButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isGhost: Boolean = false
) {
    IconButton(
        onClick = onClick,
        modifier = modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(
                if (isGhost) Color.Transparent
                else MaterialTheme.colorScheme.primaryContainer
            )
            .testTag("speaker_button")
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
            contentDescription = "Прослушать произношение",
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(22.dp)
        )
    }
}

@Composable
fun TopBackButton(
    onBack: () -> Unit,
    title: String = "",
    onSkip: (() -> Unit)? = null,
    skipText: String = "Пропустить",
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
                .clickable(onClick = onBack)
                .testTag("back_button"),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Назад",
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(20.dp)
            )
        }
        if (title.isNotEmpty()) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
        } else if (onSkip != null) {
            Spacer(modifier = Modifier.weight(1f))
        }
        if (onSkip != null) {
            TextButton(
                onClick = onSkip,
                modifier = Modifier.testTag("skip_step_button")
            ) {
                Text(
                    text = skipText,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun ProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary,
    trackColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    height: Dp = 8.dp
) {
    val animated by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(400),
        label = "progress"
    )
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(CircleShape)
            .background(trackColor)
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(animated)
                .clip(CircleShape)
                .background(color)
        )
    }
}

/** Мелкая подпись секции капсом. */
@Composable
fun SectionLabel(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.onSurfaceVariant
) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelSmall,
        color = color,
        modifier = modifier.padding(start = 4.dp, top = 6.dp, bottom = 2.dp)
    )
}

/** Иконка в цветной скруглённой «плашке». */
@Composable
fun IconBadge(
    icon: ImageVector,
    tint: Color,
    background: Color,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.32f))
            .background(background),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(size * 0.52f)
        )
    }
}

/** Плоская карточка с тонкой обводкой — базовый контейнер нового интерфейса. */
@Composable
fun AppCard(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.surface,
    shape: RoundedCornerShape = RoundedCornerShape(22.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val base = modifier
        .clip(shape)
        .background(color)
        .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f), shape)
    Column(
        modifier = if (onClick != null) base.clickable(onClick = onClick) else base,
        content = content
    )
}

/** Строка списка: иконка, заголовок, подзаголовок, шеврон или бейдж. */
@Composable
fun ListRow(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    tint: Color = MaterialTheme.colorScheme.primary,
    iconBackground: Color = MaterialTheme.colorScheme.primaryContainer,
    badge: String? = null,
    badgeColor: Color = MaterialTheme.colorScheme.secondary,
    titleColor: Color = MaterialTheme.colorScheme.onSurface,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = ""
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        IconBadge(icon = icon, tint = tint, background = iconBackground, size = 42.dp)
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = titleColor,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrEmpty()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        if (badge != null) {
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(badgeColor)
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            ) {
                Text(
                    text = badge,
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
            modifier = Modifier.size(22.dp)
        )
    }
}

/** Разделитель между строками внутри AppCard (с отступом под иконку). */
@Composable
fun ListDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(start = 70.dp),
        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f),
        thickness = 0.5.dp
    )
}

// ---------------------------------------------------------------------------
// Буквенная клавиатура
// ---------------------------------------------------------------------------

@Composable
fun LetterPad(
    currentText: String,
    bankLetters: List<String>,
    onLetterClick: (String) -> Unit,
    onSpaceClick: () -> Unit,
    onBackspace: () -> Unit,
    modifier: Modifier = Modifier
) {
    val diacritics = listOf("ă", "â", "î", "ș", "ț")

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Поле с набранным текстом
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(
                    width = 1.5.dp,
                    color = if (currentText.isEmpty()) MaterialTheme.colorScheme.outline
                    else MaterialTheme.colorScheme.primary,
                    shape = RoundedCornerShape(16.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = currentText.ifEmpty { "слово появится здесь" },
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontFamily = FontFamily.Serif,
                    letterSpacing = 1.sp
                ),
                color = if (currentText.isEmpty()) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(16.dp),
                textAlign = TextAlign.Center
            )
        }

        if (bankLetters.isNotEmpty()) {
            OptFlowRow(letters = bankLetters, onSelect = onLetterClick)
        }

        // Диакритика
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically
        ) {
            diacritics.forEach { ch ->
                PadKey(
                    text = ch,
                    background = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.size(46.dp),
                    onClick = { onLetterClick(ch) }
                )
            }
        }

        // Пробел и удаление
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PadKey(
                text = "пробел",
                background = MaterialTheme.colorScheme.surfaceVariant,
                contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 14.sp,
                modifier = Modifier
                    .weight(1f)
                    .height(46.dp)
                    .testTag("letterpad_space_button"),
                onClick = onSpaceClick
            )
            PadKey(
                text = "⌫",
                background = MaterialTheme.colorScheme.onBackground,
                contentColor = MaterialTheme.colorScheme.background,
                modifier = Modifier
                    .width(72.dp)
                    .height(46.dp)
                    .testTag("letterpad_backspace_button"),
                onClick = onBackspace
            )
        }
    }
}

@Composable
private fun PadKey(
    text: String,
    background: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
    fontSize: androidx.compose.ui.unit.TextUnit = 18.sp,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(background)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontWeight = FontWeight.Bold,
            fontSize = fontSize,
            color = contentColor
        )
    }
}

@Composable
private fun OptFlowRow(
    letters: List<String>,
    onSelect: (String) -> Unit
) {
    val chunks = letters.chunked(7)
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        chunks.forEach { rowLetters ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                rowLetters.forEach { ch ->
                    PadKey(
                        text = ch,
                        background = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        fontSize = 16.sp,
                        modifier = Modifier
                            .size(40.dp)
                            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp)),
                        onClick = { onSelect(ch) }
                    )
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Двойная скорость озвучки и таблицы словоформ (склонение / артикли / числа)
// ---------------------------------------------------------------------------

@Composable
fun DualSpeedAudioBar(
    onSpeakNormal: () -> Unit,
    onSpeakSlow: () -> Unit,
    normalLabel: String = "Обычно",
    slowLabel: String = "Медленно",
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Surface(
            onClick = onSpeakNormal,
            shape = RoundedCornerShape(14.dp),
            color = scheme.primaryContainer,
            modifier = Modifier
                .weight(1f)
                .height(48.dp)
                .testTag("btn_speak_normal")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                    contentDescription = normalLabel,
                    tint = scheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = normalLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = scheme.onPrimaryContainer,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Surface(
            onClick = onSpeakSlow,
            shape = RoundedCornerShape(14.dp),
            color = scheme.surfaceVariant,
            modifier = Modifier
                .weight(1f)
                .height(48.dp)
                .border(1.dp, scheme.outline.copy(alpha = 0.7f), RoundedCornerShape(14.dp))
                .testTag("btn_speak_slow")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.SlowMotionVideo,
                    contentDescription = slowLabel,
                    tint = scheme.onSurface,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = slowLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = scheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun WordFormsPanel(
    forms: WordForms,
    onSpeak: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    // Прилагательные: полная таблица — 3 рода × 2 числа, с артиклем и без
    if (forms.kind == "adj") {
        val full = AdjectiveFullForms.get(forms.singular)
        if (full != null) {
            AdjectiveFormsTable(forms = full, onSpeak = onSpeak, modifier = modifier)
            return
        }
    }
    val scheme = MaterialTheme.colorScheme
    val stackSgPl = forms.kind == "verb" ||
        forms.singular.length > 16 ||
        forms.plural.length > 16
    val showDefSection = forms.kind != "noun"
    val hasDefSg = showDefSection && forms.definiteSg.isNotEmpty()
    val hasDefPl = showDefSection && forms.definitePl.isNotEmpty() && !forms.definitePl.startsWith("—")
    val defSgLabel = when (forms.kind) {
        "adj" -> "${forms.defLabel} (м.р.)"
        "verb", "pron" -> forms.defLabel
        else -> "${forms.defLabel} (ед.)"
    }
    val defPlLabel = if (forms.kind == "adj") {
        "${forms.defLabel} (ж.р.)"
    } else {
        "${forms.defLabel} (мн.)"
    }
    val stackDef = forms.kind == "verb" ||
        forms.definiteSg.length > 16 ||
        forms.definitePl.length > 16

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = scheme.surfaceVariant.copy(alpha = 0.45f),
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, scheme.outline.copy(alpha = 0.7f), RoundedCornerShape(18.dp))
            .testTag("word_forms_panel")
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = forms.headerRu,
                    style = MaterialTheme.typography.labelSmall,
                    color = scheme.primary,
                    modifier = Modifier.weight(1f)
                )
                if (forms.genderRu.isNotEmpty()) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(scheme.primaryContainer)
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = forms.genderRu,
                            style = MaterialTheme.typography.labelSmall,
                            color = scheme.onPrimaryContainer
                        )
                    }
                }
            }

            if (stackSgPl) {
                WordFormCell(
                    label = forms.sgLabel,
                    value = forms.singular,
                    onClick = { onSpeak(forms.singular) },
                    modifier = Modifier.fillMaxWidth()
                )
                if (forms.plural.isNotEmpty()) {
                    WordFormCell(
                        label = forms.plLabel,
                        value = forms.plural,
                        onClick = {
                            if (!forms.plural.startsWith("—")) onSpeak(forms.plural)
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    WordFormCell(
                        label = forms.sgLabel,
                        value = forms.singular,
                        onClick = { onSpeak(forms.singular) },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                    WordFormCell(
                        label = forms.plLabel,
                        value = forms.plural,
                        onClick = {
                            if (!forms.plural.startsWith("—")) onSpeak(forms.plural)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                }
            }

            val caseForms = RomanianWordForms.getCaseDeclensions(forms)

            if (hasDefSg || hasDefPl) {
                if (stackDef || !hasDefSg || !hasDefPl) {
                    if (hasDefSg) {
                        WordFormCell(
                            label = defSgLabel,
                            value = forms.definiteSg,
                            highlighted = true,
                            onClick = { onSpeak(forms.definiteSg) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    if (hasDefPl) {
                        WordFormCell(
                            label = defPlLabel,
                            value = forms.definitePl,
                            highlighted = true,
                            onClick = { onSpeak(forms.definitePl) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        WordFormCell(
                            label = defSgLabel,
                            value = forms.definiteSg,
                            highlighted = true,
                            onClick = { onSpeak(forms.definiteSg) },
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                        WordFormCell(
                            label = defPlLabel,
                            value = forms.definitePl,
                            highlighted = true,
                            onClick = { onSpeak(forms.definitePl) },
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                    }
                }
            }

            if (caseForms != null) {
                val (genSg, genPl) = caseForms
                val stackCase = genSg.length > 16 || genPl.length > 16
                if (stackCase || genSg.isEmpty() || genPl.isEmpty()) {
                    if (genSg.isNotEmpty()) {
                        WordFormCell(
                            label = "Род./Дат. (ед.)",
                            value = genSg,
                            onClick = { onSpeak(genSg) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    if (genPl.isNotEmpty()) {
                        WordFormCell(
                            label = "Род./Дат. (мн.)",
                            value = genPl,
                            onClick = { onSpeak(genPl) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        WordFormCell(
                            label = "Род./Дат. (ед.)",
                            value = genSg,
                            onClick = { onSpeak(genSg) },
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                        WordFormCell(
                            label = "Род./Дат. (мн.)",
                            value = genPl,
                            onClick = { onSpeak(genPl) },
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WordFormCell(
    label: String,
    value: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    highlighted: Boolean = false
) {
    val scheme = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(12.dp)
    Column(
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .clip(shape)
            .background(if (highlighted) scheme.primaryContainer.copy(alpha = 0.55f) else scheme.surface)
            .border(1.dp, scheme.outline.copy(alpha = 0.6f), shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = scheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(
                fontFamily = FontFamily.Serif,
                lineHeight = 20.sp
            ),
            fontWeight = FontWeight.Bold,
            color = if (highlighted) scheme.onPrimaryContainer else scheme.onSurface
        )
    }
}

@Composable
fun WordFormsInlineBar(
    forms: WordForms,
    onSpeak: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val items = buildList {
        add(forms.sgLabel to forms.singular)
        if (forms.plural.isNotEmpty() && !forms.plural.startsWith("—")) {
            add(forms.plLabel to forms.plural)
        }
        if (forms.kind == "adj") {
            if (forms.definiteSg.isNotEmpty()) {
                add("${forms.defLabel} (м.р.)" to forms.definiteSg)
            }
            if (forms.definitePl.isNotEmpty() && !forms.definitePl.startsWith("—")) {
                add("${forms.defLabel} (ж.р.)" to forms.definitePl)
            }
        } else if (forms.kind != "noun" && forms.definiteSg.isNotEmpty()) {
            add(forms.defLabel to forms.definiteSg)
        }
    }
    val useCompactRow = forms.kind != "verb" && items.size <= 3 && items.all { it.second.length <= 14 }

    if (useCompactRow) {
        Row(
            modifier = modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)
        ) {
            items.forEach { (label, formText) ->
                val shape = RoundedCornerShape(12.dp)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .defaultMinSize(minHeight = 48.dp)
                        .clip(shape)
                        .background(scheme.surfaceVariant.copy(alpha = 0.6f))
                        .border(1.dp, scheme.outline.copy(alpha = 0.6f), shape)
                        .clickable { onSpeak(formText) }
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        color = scheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = formText,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = FontFamily.Serif,
                            lineHeight = 17.sp
                        ),
                        fontWeight = FontWeight.Bold,
                        color = scheme.primary,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    } else {
        Column(
            modifier = modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items.forEach { (label, formText) ->
                val shape = RoundedCornerShape(12.dp)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .clip(shape)
                        .background(scheme.surfaceVariant.copy(alpha = 0.6f))
                        .border(1.dp, scheme.outline.copy(alpha = 0.6f), shape)
                        .clickable { onSpeak(formText) }
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        color = scheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = formText,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = FontFamily.Serif,
                            lineHeight = 18.sp
                        ),
                        fontWeight = FontWeight.Bold,
                        color = scheme.primary
                    )
                }
            }
        }
    }
}

@Composable
fun DeclinedSentencesSection(
    word: String,
    forms: WordForms?,
    onSpeak: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val declinedExamples = androidx.compose.runtime.remember(word, forms) {
        RomanianWordForms.getDeclinedSentenceExamples(word, forms)
    }
    if (declinedExamples.isEmpty()) return

    val scheme = MaterialTheme.colorScheme
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "ПРЕДЛОЖЕНИЯ СО СКЛОНЁННЫМИ СЛОВАМИ",
            style = MaterialTheme.typography.labelSmall,
            color = scheme.primary
        )
        declinedExamples.forEach { ex ->
            val shape = RoundedCornerShape(14.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .clip(shape)
                    .background(scheme.surfaceVariant.copy(alpha = 0.45f))
                    .border(1.dp, scheme.outline.copy(alpha = 0.6f), shape)
                    .clickable { onSpeak(ex.ro) }
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = ex.ro,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold,
                            lineHeight = 20.sp
                        ),
                        color = scheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = ex.ru,
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                    contentDescription = "Озвучить предложение",
                    tint = scheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun SentenceWordFormsSection(
    sentence: String,
    onSpeak: (String) -> Unit,
    excludeWordForms: WordForms? = null,
    includeVerbs: Boolean = true,
    modifier: Modifier = Modifier
) {
    val extracted = androidx.compose.runtime.remember(sentence, excludeWordForms, includeVerbs) {
        RomanianWordForms.extractNounsFromSentence(sentence, limit = 5)
            .filter { (_, f) -> excludeWordForms == null || f.singular != excludeWordForms.singular }
            .filter { (_, f) -> includeVerbs || f.kind != "verb" }
    }
    if (extracted.isEmpty()) return

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "СКЛОНЁННЫЕ СЛОВА В ПРЕДЛОЖЕНИИ",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        extracted.forEach { (base, forms) ->
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "$base (${forms.genderRu})",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                val fullAdj = if (forms.kind == "adj") AdjectiveFullForms.get(forms.singular) else null
                if (fullAdj != null) {
                    AdjectiveFormsTable(forms = fullAdj, onSpeak = onSpeak)
                } else {
                    WordFormsInlineBar(forms = forms, onSpeak = onSpeak)
                }
            }
        }
    }
}
