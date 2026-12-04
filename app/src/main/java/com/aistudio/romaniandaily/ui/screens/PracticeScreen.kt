package com.aistudio.romaniandaily.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.ShortText
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LinearScale
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Spellcheck
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.aistudio.romaniandaily.ui.components.AppCard
import com.aistudio.romaniandaily.ui.components.ListDivider
import com.aistudio.romaniandaily.ui.components.ListRow
import com.aistudio.romaniandaily.ui.components.SectionLabel
import com.aistudio.romaniandaily.ui.theme.*

@Composable
fun PracticeScreen(
    currentDay: Int,
    wrongCount: Int,
    unknownExamplesCount: Int,
    onStartTestDay: (isRoToRu: Boolean, count: Int, choicesCount: Int) -> Unit,
    onStartTestAllDays: (isRoToRu: Boolean, count: Int, choicesCount: Int) -> Unit,
    onStartCardsDay: () -> Unit,
    onStartExamplesDay: (onlyUnknown: Boolean) -> Unit,
    onStartWrite: (isRussian: Boolean) -> Unit,
    onStartListening: () -> Unit,
    onStartSentenceBuilder: () -> Unit,
    onStartSprint: () -> Unit,
    onStartCitizenship: () -> Unit,
    onStartDialogs: () -> Unit,
    onStartGrammarQuiz: () -> Unit,
    onStartGrammarOverview: () -> Unit,
    onStartPhrases: () -> Unit,
    onStartExam: () -> Unit,
    onRetryWrong: () -> Unit,
    onStartPairs: () -> Unit = {},
    onStartPronunciation: () -> Unit = {},
    onStartVerbs: () -> Unit = {},
    onStartFormsTrainer: () -> Unit = {},
    onStartNumbers: () -> Unit = {},
    onStartNaturalHub: () -> Unit = {},
    onStartStories: () -> Unit = {},
    onStartPhraseExpansion: () -> Unit = {},
    onStartContentPacks: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var isRoToRu by remember { mutableStateOf(true) }
    var selectedCount by remember { mutableIntStateOf(12) }
    var choicesCount by remember { mutableIntStateOf(4) }

    val scheme = MaterialTheme.colorScheme
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = "Практика",
            style = MaterialTheme.typography.displayMedium,
            color = scheme.onBackground
        )
        Text(
            text = "Выберите формат — прогресс по словам сохраняется во всех режимах.",
            style = MaterialTheme.typography.bodyMedium,
            color = scheme.onSurfaceVariant
        )

        // Ошибки — заметный баннер сверху
        if (wrongCount > 0) {
            AppCard(color = AppPalette.dangerContainer) {
                ListRow(
                    icon = Icons.Rounded.Replay,
                    title = "Разобрать ошибки",
                    subtitle = "$wrongCount слов с неверными ответами",
                    tint = Color.White,
                    iconBackground = AppPalette.danger,
                    titleColor = AppPalette.danger,
                    onClick = onRetryWrong,
                    testTag = "btn_retry_wrong"
                )
            }
        }

        // Настройки теста
        SectionLabel("Настройки теста")
        AppCard {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Segmented(
                    options = listOf("RO → RU", "RU → RO"),
                    selectedIndex = if (isRoToRu) 0 else 1,
                    onSelect = { isRoToRu = it == 0 }
                )
                OptionRow(
                    label = "Вопросов",
                    options = listOf(8, 12, 20),
                    selected = selectedCount,
                    onSelect = { selectedCount = it }
                )
                OptionRow(
                    label = "Вариантов ответа",
                    options = listOf(4, 6),
                    selected = choicesCount,
                    onSelect = { choicesCount = it }
                )
            }
        }

        // Тесты
        SectionLabel("Тесты")
        AppCard {
            ListRow(
                icon = Icons.Rounded.Quiz,
                title = "Тест дня",
                subtitle = "День $currentDay · $selectedCount вопросов · $choicesCount варианта",
                onClick = { onStartTestDay(isRoToRu, selectedCount, choicesCount) },
                testTag = "btn_test_day"
            )
            ListDivider()
            ListRow(
                icon = Icons.Rounded.Translate,
                title = "Тест по открытым дням",
                subtitle = "Случайные слова из всех пройденных дней",
                onClick = { onStartTestAllDays(isRoToRu, selectedCount, choicesCount) },
                testTag = "btn_test_all"
            )
            ListDivider()
            ListRow(
                icon = Icons.Rounded.EmojiEvents,
                title = "Экзамен",
                subtitle = "20 слов без подсказок",
                tint = scheme.secondary,
                iconBackground = scheme.secondaryContainer,
                onClick = onStartExam,
                testTag = "btn_exam"
            )
        }

        // Слова
        SectionLabel("Слова и письмо")
        AppCard {
            ListRow(
                icon = Icons.Rounded.Style,
                title = "Карточки дня",
                subtitle = "Слово → перевод, «знаю / не знаю»",
                tint = AppPalette.success,
                iconBackground = AppPalette.successContainer,
                onClick = onStartCardsDay,
                testTag = "btn_cards_day"
            )
            ListDivider()
            ListRow(
                icon = Icons.Rounded.GridView,
                title = "Подбор пар",
                subtitle = "Соедини слова с переводом на время",
                tint = AppPalette.success,
                iconBackground = AppPalette.successContainer,
                onClick = onStartPairs,
                testTag = "btn_pairs_game"
            )
            ListDivider()
            ListRow(
                icon = Icons.Rounded.Spellcheck,
                title = "Написание по-румынски",
                subtitle = "Буквы ă â î ș ț и склонения слов дня",
                tint = AppPalette.success,
                iconBackground = AppPalette.successContainer,
                onClick = { onStartWrite(false) },
                testTag = "btn_write_ro"
            )
            ListDivider()
            ListRow(
                icon = Icons.Rounded.Edit,
                title = "Написать перевод",
                subtitle = "Склонения, формы и перевод",
                tint = AppPalette.success,
                iconBackground = AppPalette.successContainer,
                onClick = { onStartWrite(true) },
                testTag = "btn_write_ru"
            )
            ListDivider()
            ListRow(
                icon = Icons.AutoMirrored.Rounded.ShortText,
                title = "Примеры дня",
                subtitle = "Предложения со склонёнными словами и озвучкой",
                tint = AppPalette.success,
                iconBackground = AppPalette.successContainer,
                onClick = { onStartExamplesDay(false) },
                testTag = "btn_examples_day"
            )
            if (unknownExamplesCount > 0) {
                ListDivider()
                ListRow(
                    icon = Icons.AutoMirrored.Rounded.HelpOutline,
                    title = "Примеры, которые не помню",
                    subtitle = "Повторить отмеченные предложения",
                    tint = AppPalette.success,
                    iconBackground = AppPalette.successContainer,
                    badge = "$unknownExamplesCount",
                    onClick = { onStartExamplesDay(true) },
                    testTag = "btn_examples_unknown"
                )
            }
        }

        // Слух и речь
        SectionLabel("Слух и речь")
        AppCard {
            ListRow(
                icon = Icons.Rounded.Headphones,
                title = "Аудирование",
                subtitle = "18 заданий · слушай и выбирай слово",
                tint = scheme.tertiary,
                iconBackground = scheme.tertiaryContainer,
                onClick = onStartListening,
                testTag = "btn_listening"
            )
            ListDivider()
            ListRow(
                icon = Icons.Rounded.Mic,
                title = "Произношение",
                subtitle = "Говори вслух с проверкой микрофоном",
                tint = scheme.tertiary,
                iconBackground = scheme.tertiaryContainer,
                onClick = onStartPronunciation,
                testTag = "btn_pronunciation"
            )
            ListDivider()
            ListRow(
                icon = Icons.Rounded.Extension,
                title = "Конструктор предложений",
                subtitle = "Собери фразу из блоков",
                tint = scheme.tertiary,
                iconBackground = scheme.tertiaryContainer,
                onClick = onStartSentenceBuilder,
                testTag = "btn_sentence_builder"
            )
            ListDivider()
            ListRow(
                icon = Icons.AutoMirrored.Rounded.Chat,
                title = "Живые диалоги",
                subtitle = "Кафе, аэропорт, врач, магазин",
                tint = scheme.tertiary,
                iconBackground = scheme.tertiaryContainer,
                onClick = onStartDialogs,
                testTag = "btn_dialogs"
            )
            ListDivider()
            ListRow(
                icon = Icons.Rounded.Bolt,
                title = "Блиц-спринт",
                subtitle = "60 секунд: верно или неверно",
                tint = scheme.secondary,
                iconBackground = scheme.secondaryContainer,
                onClick = onStartSprint,
                testTag = "btn_sprint"
            )
        }

        // Грамматика
        SectionLabel("Грамматика")
        AppCard {
            ListRow(
                icon = Icons.Rounded.Psychology,
                title = "Тест по грамматике",
                subtitle = "Вопросы с объяснением правил",
                onClick = onStartGrammarQuiz,
                testTag = "btn_grammar_quiz"
            )
            ListDivider()
            ListRow(
                icon = Icons.AutoMirrored.Rounded.MenuBook,
                title = "Грамматика по дням",
                subtitle = "Справочник правил и по 15 примеров к теме",
                onClick = onStartGrammarOverview,
                testTag = "btn_grammar_rules"
            )
            ListDivider()
            ListRow(
                icon = Icons.Rounded.Translate,
                title = "Глаголы дня",
                subtitle = "Спряжение в настоящем, прошлом и будущем",
                onClick = onStartVerbs,
                testTag = "btn_verbs"
            )
            ListDivider()
            ListRow(
                icon = Icons.Rounded.Tune,
                title = "Формы прилагательных",
                subtitle = "Род, число и артикль: bun → bună, bunii, bunele",
                onClick = onStartFormsTrainer,
                testTag = "btn_forms_trainer"
            )
            ListDivider()
            ListRow(
                icon = Icons.Rounded.Calculate,
                title = "Числа и цены",
                subtitle = "Счёт, время и покупки на рынке",
                onClick = onStartNumbers,
                testTag = "btn_numbers"
            )
        }

        // Romanian Naturally
        SectionLabel("Romanian Naturally")
        AppCard {
            ListRow(
                icon = Icons.Rounded.AutoAwesome,
                title = "Естественный курс (A0–B1)",
                subtitle = "Уроки с контекстом, историями и диагностикой",
                onClick = onStartNaturalHub,
                testTag = "btn_natural_hub"
            )
            ListDivider()
            ListRow(
                icon = Icons.AutoMirrored.Rounded.MenuBook,
                title = "Мини-истории",
                subtitle = "Чтение и понимание на слух по уровням",
                tint = scheme.tertiary,
                iconBackground = scheme.tertiaryContainer,
                onClick = onStartStories,
                testTag = "btn_stories"
            )
            ListDivider()
            ListRow(
                icon = Icons.Rounded.LinearScale,
                title = "Цепочки фраз",
                subtitle = "От короткого ядра к живой фразе",
                tint = AppPalette.success,
                iconBackground = AppPalette.successContainer,
                onClick = onStartPhraseExpansion,
                testTag = "btn_phrase_expansion"
            )
            ListDivider()
            ListRow(
                icon = Icons.Rounded.Inventory2,
                title = "Контент-паки",
                subtitle = "Импорт и управление учебными модулями",
                tint = scheme.secondary,
                iconBackground = scheme.secondaryContainer,
                onClick = onStartContentPacks,
                testTag = "btn_content_packs"
            )
        }

        // Жизнь в Румынии
        SectionLabel("Жизнь в Румынии")
        AppCard {
            ListRow(
                icon = Icons.Rounded.AccountBalance,
                title = "Присяга и гражданство (ANC)",
                subtitle = "Текст присяги, транскрипция, вопросы комиссии",
                onClick = onStartCitizenship,
                testTag = "btn_citizenship"
            )
            ListDivider()
            ListRow(
                icon = Icons.Rounded.FormatQuote,
                title = "100 фраз на каждый день",
                subtitle = "Разговорные фразы для дома и улицы",
                tint = scheme.secondary,
                iconBackground = scheme.secondaryContainer,
                onClick = onStartPhrases,
                testTag = "btn_phrases"
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun Segmented(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        options.forEachIndexed { i, text ->
            val selected = i == selectedIndex
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(11.dp))
                    .background(if (selected) MaterialTheme.colorScheme.surface else Color.Transparent)
                    .clickable { onSelect(i) }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (selected) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun OptionRow(
    label: String,
    options: List<Int>,
    selected: Int,
    onSelect: (Int) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface
        )
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            options.forEach { opt ->
                val isSel = opt == selected
                Box(
                    modifier = Modifier
                        .size(width = 44.dp, height = 34.dp)
                        .clip(CircleShape)
                        .background(
                            if (isSel) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.surfaceVariant
                        )
                        .clickable { onSelect(opt) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "$opt",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (isSel) MaterialTheme.colorScheme.onPrimary
                        else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}
