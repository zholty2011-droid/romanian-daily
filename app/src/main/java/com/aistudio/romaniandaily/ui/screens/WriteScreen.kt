package com.aistudio.romaniandaily.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aistudio.romaniandaily.data.model.AppLanguage
import com.aistudio.romaniandaily.data.model.Example
import com.aistudio.romaniandaily.data.model.VerbConjugation
import com.aistudio.romaniandaily.data.model.Word
import com.aistudio.romaniandaily.data.model.WordForms
import com.aistudio.romaniandaily.data.repository.AdjectiveFullForms
import com.aistudio.romaniandaily.data.repository.RomanianWordForms
import com.aistudio.romaniandaily.data.repository.VerbsData
import com.aistudio.romaniandaily.ui.components.LetterPad
import com.aistudio.romaniandaily.ui.components.ProgressBar
import com.aistudio.romaniandaily.ui.components.SpeakerButton
import com.aistudio.romaniandaily.ui.components.TopBackButton
import com.aistudio.romaniandaily.ui.components.WordFormsPanel
import com.aistudio.romaniandaily.ui.theme.*

private data class WriteTask(
    val id: String,
    val sourceWord: Word,
    val prompt: String,
    val badge: String,
    val target: String,
    val acceptedAnswers: List<String>,
    val speakText: String,
    val forms: WordForms?
)

@Composable
fun WriteScreen(
    words: List<Word>,
    isWriteRussian: Boolean, // false = write Romanian, true = write Russian translation
    stepTitle: String? = null,
    finishButtonText: String = "Далее: Грамматика",
    onSpeak: (String) -> Unit,
    onAnswer: (wordId: String, isCorrect: Boolean) -> Unit,
    onFinish: (() -> Unit)? = null,
    onBack: () -> Unit,
    onSkipStep: (() -> Unit)? = null,
    allWords: List<Word> = emptyList(),
    currentLanguage: AppLanguage = AppLanguage.ROMANIAN,
    targetCount: Int = 20,
    modifier: Modifier = Modifier
) {
    val tasks = remember(words, allWords, isWriteRussian, currentLanguage, targetCount) {
        buildWriteTasks(
            primaryWords = words,
            allWords = allWords,
            isWriteRussian = isWriteRussian,
            currentLanguage = currentLanguage,
            targetCount = targetCount
        )
    }

    if (tasks.isEmpty()) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(text = "Нет слов для упражнения.", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(12.dp))
                Button(onClick = onBack) { Text("Назад") }
            }
        }
        return
    }

    var currentIndex by remember(tasks) { mutableIntStateOf(0) }
    var userText by remember(tasks) { mutableStateOf("") }
    var hintLevel by remember(tasks) { mutableIntStateOf(0) }
    var isChecked by remember(tasks) { mutableStateOf(false) }
    var isSuccess by remember(tasks) { mutableStateOf(false) }
    var showDeclensionHelp by remember(currentIndex, tasks) { mutableStateOf(false) }

    if (currentIndex >= tasks.size) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Упражнение завершено!",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Вы отработали ${tasks.size} слов и форм существительных и прилагательных.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(28.dp))
            if (onFinish != null) {
                Button(
                    onClick = onFinish,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("finish_day_button"),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Text(finishButtonText, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            } else {
                Button(
                    onClick = onBack,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.onBackground,
                        contentColor = MaterialTheme.colorScheme.background
                    )
                ) {
                    Text("К проверке", fontWeight = FontWeight.Bold)
                }
            }
        }
        return
    }

    val task = tasks[currentIndex]
    val word = task.sourceWord
    val target = task.target
    val progress = (currentIndex + 1).toFloat() / tasks.size.toFloat()

    // Bank letters keyed by currentIndex & target so every form/word gets its own letters
    val bankLetters = remember(currentIndex, target, isWriteRussian) {
        val chars = target.filter { it.isLetter() }.map { it.toString() }.toMutableList()
        val extra = if (isWriteRussian) listOf("а", "о", "е", "и", "т", "н", "с", "р")
        else listOf("a", "e", "i", "o", "u", "r", "s", "t", "ă", "â", "î", "ș", "ț")
        chars.addAll(extra.shuffled().take(4))
        chars.shuffled()
    }

    val scrollState = rememberScrollState()
    LaunchedEffect(currentIndex) {
        scrollState.scrollTo(0)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp, vertical = 12.dp)
    ) {
        // Fixed Header
        TopBackButton(onBack = onBack, onSkip = onSkipStep)

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = if (stepTitle != null) "$stepTitle • ${currentIndex + 1}/${tasks.size}"
                else "Слово ${currentIndex + 1}/${tasks.size}",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = if (isWriteRussian) "Перевод" else "По-румынски",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        ProgressBar(progress = progress)

        Spacer(modifier = Modifier.height(10.dp))

        // Scrollable Exercise Content
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Prompt Card
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth(),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (task.badge.isNotEmpty()) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = task.badge,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = task.prompt,
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontSize = if (task.prompt.length > 26) 22.sp else 28.sp,
                                fontWeight = FontWeight.Bold,
                                lineHeight = if (task.prompt.length > 26) 28.sp else 34.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (isWriteRussian) {
                            Spacer(modifier = Modifier.width(8.dp))
                            SpeakerButton(onClick = { onSpeak(task.speakText) })
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    val wordsCount = target.split("\\s+".toRegex()).size
                    val letterCount = target.filter { it.isLetter() }.length
                    val countText = if (wordsCount > 1) "$wordsCount слова • $letterCount букв" else "$letterCount букв"
                    Text(
                        text = countText,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    if (hintLevel > 0) {
                        Spacer(modifier = Modifier.height(8.dp))
                        val hintText = when (hintLevel) {
                            1 -> "Начинается на: ${target.take(1)}..."
                            2 -> "Первые буквы: ${target.take(2)}..."
                            else -> "Полный ответ: $target"
                        }
                        Text(
                            text = hintText,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }

                    val isRomanian = currentLanguage == AppLanguage.ROMANIAN &&
                        !word.id.startsWith("en-") && !word.id.startsWith("de-")
                    val wordForms = (task.forms ?: if (isRomanian) RomanianWordForms.getForms(word.word) else null)
                        ?.takeIf { it.kind != "verb" }
                    if (isRomanian && wordForms != null) {
                        if (!isWriteRussian && !isChecked && !showDeclensionHelp) {
                            Spacer(modifier = Modifier.height(8.dp))
                            TextButton(
                                onClick = { showDeclensionHelp = true },
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("btn_toggle_write_declension")
                            ) {
                                Text(
                                    text = "Подсказка: формы слова",
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        } else {
                            Spacer(modifier = Modifier.height(12.dp))
                            WordFormsPanel(
                                forms = wordForms,
                                onSpeak = onSpeak
                            )
                        }
                    }
                }
            }

            // Input and Letter pad with dedicated space support
            LetterPad(
                currentText = userText,
                bankLetters = bankLetters,
                onLetterClick = { ch ->
                    if (!isChecked) {
                        userText += ch
                    }
                },
                onSpaceClick = {
                    if (!isChecked && userText.isNotEmpty() && !userText.endsWith(" ")) {
                        userText += " "
                    }
                },
                onBackspace = {
                    if (!isChecked && userText.isNotEmpty()) {
                        userText = userText.dropLast(1)
                    }
                }
            )

            // Software text input alternative
            OutlinedTextField(
                value = userText,
                onValueChange = { if (!isChecked) userText = it },
                placeholder = { Text("Или введите с клавиатуры...") },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("write_input_field"),
                singleLine = true,
                enabled = !isChecked
            )

            if (!isChecked && hintLevel < 3) {
                TextButton(
                    onClick = { hintLevel++ },
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .defaultMinSize(minHeight = 48.dp)
                ) {
                    Text(
                        text = "Ещё подсказка",
                        color = MaterialTheme.colorScheme.secondary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (isChecked) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (isSuccess) AppPalette.successContainer else AppPalette.dangerContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (isSuccess) "Правильно!" else "Неверно. Правильный ответ: $target",
                            fontWeight = FontWeight.Bold,
                            color = if (isSuccess) AppPalette.success else AppPalette.danger,
                            fontSize = 15.sp,
                            modifier = Modifier.weight(1f)
                        )
                        if (!isWriteRussian) {
                            Spacer(modifier = Modifier.width(8.dp))
                            SpeakerButton(onClick = { onSpeak(task.speakText) })
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
        }

        // Fixed Bottom Action Dock (always visible regardless of scroll content)
        Spacer(modifier = Modifier.height(8.dp))
        if (!isChecked) {
            Button(
                onClick = {
                    val cleanUser = normalizeAnswer(userText)
                    isSuccess = task.acceptedAnswers.any { normalizeAnswer(it) == cleanUser }
                    isChecked = true
                    onAnswer(word.id, isSuccess)
                    if (!isWriteRussian && isSuccess) {
                        onSpeak(task.speakText)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("write_check_button"),
                shape = CircleShape,
                enabled = userText.isNotEmpty(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Text("Проверить", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        } else {
            Button(
                onClick = {
                    currentIndex++
                    userText = ""
                    isChecked = false
                    hintLevel = 0
                    isSuccess = false
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("write_next_button"),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.onBackground,
                    contentColor = MaterialTheme.colorScheme.background
                )
            ) {
                Text(
                    text = if (currentIndex == tasks.size - 1) "Завершить" else "Далее",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
        }
    }
}

private fun normalizeAnswer(text: String): String {
    return text.trim()
        .replace("\\s+".toRegex(), " ")
        .lowercase()
}

private fun buildWriteTasks(
    primaryWords: List<Word>,
    allWords: List<Word>,
    isWriteRussian: Boolean,
    currentLanguage: AppLanguage,
    targetCount: Int
): List<WriteTask> {
    val topicPool = primaryWords.ifEmpty { allWords }.distinctBy { it.id }.shuffled()
    if (topicPool.isEmpty()) return emptyList()

    if (isWriteRussian || currentLanguage != AppLanguage.ROMANIAN) {
        return topicPool.take(targetCount).shuffled().mapIndexed { idx, w ->
            val target = if (isWriteRussian) w.translation.trim().lowercase() else w.word.trim().lowercase()
            val prompt = if (isWriteRussian) w.word else w.translation
            val wf = (w.forms ?: if (currentLanguage == AppLanguage.ROMANIAN) RomanianWordForms.getForms(w.word) else null)
                ?.takeIf { it.kind != "verb" }
            WriteTask(
                id = "${w.id}_$idx",
                sourceWord = w,
                prompt = prompt,
                badge = if (wf != null) wf.genderRu else "",
                target = target,
                acceptedAnswers = listOf(target),
                speakText = w.word,
                forms = wf
            )
        }
    }

    val candidates = mutableListOf<WriteTask>()
    val usedVerbs = HashSet<String>()
    val usedAdjs = HashSet<String>()
    val usedNouns = HashSet<String>()
    val candidateLimit = targetCount * 6

    fun addVerbBundle(verb: VerbConjugation, sourceWord: Word? = null) {
        if (candidates.size >= candidateLimit) return
        val inf = verb.infinitive.trim().lowercase()
        if (!usedVerbs.add(inf)) return

        val wf = RomanianWordForms.getForms(inf) ?: WordForms(
            singular = "eu ${verb.present.getOrNull(0).orEmpty()}, tu ${verb.present.getOrNull(1).orEmpty()}, el ${verb.present.getOrNull(2).orEmpty()}",
            plural = "noi ${verb.present.getOrNull(3).orEmpty()}, voi ${verb.present.getOrNull(4).orEmpty()}, ei ${verb.present.getOrNull(5).orEmpty()}",
            definiteSg = "${verb.perfectCompus.getOrNull(0).orEmpty()} • ${verb.viitor.getOrNull(0).orEmpty()}",
            definitePl = "",
            genderRu = "глагол",
            sgLabel = "Ед. ч.",
            plLabel = "Мн. ч.",
            defLabel = "Прош. / Буд.",
            headerRu = "СПРЯЖЕНИЕ ГЛАГОЛА",
            kind = "verb"
        )
        val wordObj = sourceWord ?: Word(
            id = "verb_$inf",
            word = verb.infinitive,
            translation = verb.translation,
            examples = if (verb.exampleRo.isNotEmpty()) listOf(Example(verb.exampleRo, verb.exampleRu)) else emptyList(),
            forms = wf
        )

        val verbTasks = mutableListOf<WriteTask>()
        verbTasks.add(
            WriteTask(
                id = "v_base_$inf",
                sourceWord = wordObj,
                prompt = verb.translation,
                badge = "Глагол • Основная форма",
                target = inf,
                acceptedAnswers = listOf(inf),
                speakText = inf,
                forms = null
            )
        )

        // Формы по лицам здесь не спрашиваем: «ед./мн. число» у глагола — это спряжение,
        // его тренирует этап «Глагол» и раздел «Глаголы».

        candidates.addAll(verbTasks.shuffled())
    }

    fun addAdjectiveBundle(wordObj: Word, wf: WordForms) {
        if (candidates.size >= candidateLimit) return
        val sgParts = wf.singular.split("/").map { it.trim().lowercase() }.filter { it.isNotEmpty() }
        val plParts = wf.plural.split("/").map { it.trim().lowercase() }.filter { it.isNotEmpty() }
        val mSg = sgParts.getOrNull(0).orEmpty()
        val fSg = sgParts.getOrNull(1).orEmpty()
        val mPl = plParts.getOrNull(0).orEmpty()
        val fPl = plParts.getOrNull(1).orEmpty()
        if (mSg.isEmpty() || !usedAdjs.add(mSg)) return

        val adjTasks = mutableListOf<WriteTask>()
        adjTasks.add(
            WriteTask(
                id = "adj_msg_$mSg",
                sourceWord = wordObj,
                prompt = "${wordObj.translation} (м.р., ед. ч.)",
                badge = "Основная форма • Мужской род, ед. ч.",
                target = mSg,
                acceptedAnswers = listOf(mSg),
                speakText = mSg,
                forms = wf
            )
        )
        if (fSg.isNotEmpty() && fSg != mSg) {
            adjTasks.add(
                WriteTask(
                    id = "adj_fsg_$mSg",
                    sourceWord = wordObj,
                    prompt = "Женский род, ед. ч. • «$mSg» (${wordObj.translation})",
                    badge = "Женский род • Ед. число",
                    target = fSg,
                    acceptedAnswers = listOf(fSg),
                    speakText = fSg,
                    forms = wf
                )
            )
        }
        if (mPl.isNotEmpty()) {
            adjTasks.add(
                WriteTask(
                    id = "adj_mpl_$mSg",
                    sourceWord = wordObj,
                    prompt = "Мужской род, мн. ч. • «$mSg» (${wordObj.translation})",
                    badge = "Мужской род • Мн. число",
                    target = mPl,
                    acceptedAnswers = listOf(mPl),
                    speakText = mPl,
                    forms = wf
                )
            )
        }
        if (fPl.isNotEmpty() && fPl != mPl) {
            adjTasks.add(
                WriteTask(
                    id = "adj_fpl_$mSg",
                    sourceWord = wordObj,
                    prompt = "Женский род, мн. ч. • «$mSg» (${wordObj.translation})",
                    badge = "Женский род • Мн. число",
                    target = fPl,
                    acceptedAnswers = listOf(fPl),
                    speakText = fPl,
                    forms = wf
                )
            )
        }
        val defMSg = wf.definiteSg.trim().lowercase()
        if (defMSg.isNotEmpty() && defMSg != mSg) {
            adjTasks.add(
                WriteTask(
                    id = "adj_def_m_$mSg",
                    sourceWord = wordObj,
                    prompt = "С определённым артиклем (м.р.) • «$mSg» (${wordObj.translation})",
                    badge = "Прилагательное • Опр. артикль (м.р.)",
                    target = defMSg,
                    acceptedAnswers = listOf(defMSg),
                    speakText = defMSg,
                    forms = wf
                )
            )
        }
        val defFSg = wf.definitePl.trim().lowercase()
        if (defFSg.isNotEmpty() && defFSg != fSg && defFSg != defMSg) {
            adjTasks.add(
                WriteTask(
                    id = "adj_def_f_$mSg",
                    sourceWord = wordObj,
                    prompt = "С определённым артиклем (ж.р.) • «$mSg» (${wordObj.translation})",
                    badge = "Прилагательное • Опр. артикль (ж.р.)",
                    target = defFSg,
                    acceptedAnswers = listOf(defFSg),
                    speakText = defFSg,
                    forms = wf
                )
            )
        }

        // Мн. число с определённым артиклем (bunii / bunele) — из полной таблицы прилагательного
        val full = AdjectiveFullForms.get(mSg)
        if (full != null) {
            val defMPl = full.m.plDef.trim().lowercase()
            val defFPl = full.f.plDef.trim().lowercase()
            if (defMPl.isNotEmpty()) {
                adjTasks.add(
                    WriteTask(
                        id = "adj_def_mpl_$mSg",
                        sourceWord = wordObj,
                        prompt = "С определённым артиклем, м.р., мн. ч. • «$mSg» (${wordObj.translation})",
                        badge = "Прилагательное • Опр. артикль (м.р., мн. ч.)",
                        target = defMPl,
                        acceptedAnswers = listOf(defMPl),
                        speakText = defMPl,
                        forms = wf
                    )
                )
            }
            if (defFPl.isNotEmpty() && defFPl != defMPl) {
                adjTasks.add(
                    WriteTask(
                        id = "adj_def_fpl_$mSg",
                        sourceWord = wordObj,
                        prompt = "С определённым артиклем, ж.р., мн. ч. • «$mSg» (${wordObj.translation})",
                        badge = "Прилагательное • Опр. артикль (ж.р., мн. ч.)",
                        target = defFPl,
                        acceptedAnswers = listOf(defFPl),
                        speakText = defFPl,
                        forms = wf
                    )
                )
            }
        }

        candidates.addAll(adjTasks.shuffled())
    }

    fun addNounBundle(wordObj: Word, wf: WordForms) {
        if (candidates.size >= candidateLimit) return
        val baseSg = wf.singular.removePrefix("un ").removePrefix("o ").trim().lowercase()
        val key = baseSg.ifEmpty { wordObj.word.trim().lowercase() }
        if (!usedNouns.add(key)) return

        val nounTasks = mutableListOf<WriteTask>()
        val rawTarget = wordObj.word.trim().lowercase()
        nounTasks.add(
            WriteTask(
                id = "n_sg_$key",
                sourceWord = wordObj,
                prompt = wordObj.translation,
                badge = "${wf.genderRu} • Основная форма (ед. ч.)",
                target = rawTarget,
                acceptedAnswers = listOf(rawTarget, key, wf.singular.lowercase()).distinct(),
                speakText = wordObj.word,
                forms = wf
            )
        )

        val pl = wf.plural.trim().lowercase()
        if (pl.isNotEmpty() && !pl.startsWith("—") && pl != key) {
            nounTasks.add(
                WriteTask(
                    id = "n_pl_$key",
                    sourceWord = wordObj,
                    prompt = "Множественное число, без артикля • «$key» (${wordObj.translation})",
                    badge = "${wf.genderRu} • Мн. число",
                    target = pl,
                    acceptedAnswers = listOf(pl),
                    speakText = pl,
                    forms = wf
                )
            )
        }

        // Формы с артиклем — как в таблице этапа «Слова»
        val table = RomanianWordForms.getNounTable(wf)
        fun addArticleTask(idPart: String, label: String, badgePart: String, form: String) {
            val target = form.trim().lowercase()
            if (target.isEmpty() || target == key) return
            nounTasks.add(
                WriteTask(
                    id = "n_${idPart}_$key",
                    sourceWord = wordObj,
                    prompt = "$label • «$key» (${wordObj.translation})",
                    badge = "${wf.genderRu} • $badgePart",
                    target = target,
                    acceptedAnswers = listOf(target),
                    speakText = form.trim(),
                    forms = wf
                )
            )
        }
        if (table != null) {
            addArticleTask("indef_sg", "С неопределённым артиклем, ед. ч.", "Неопр. артикль (un / o)", table.indefSg)
            addArticleTask("def_sg", "С определённым артиклем, ед. ч.", "Опр. артикль, ед. ч.", table.defSg)
            addArticleTask("def_pl", "С определённым артиклем, мн. ч.", "Опр. артикль, мн. ч.", table.defPl)
        }

        candidates.addAll(nounTasks.shuffled())
    }

    // Generate tasks strictly from the current day's/topic's words and their own forms
    topicPool.forEach { w ->
        if (candidates.size >= candidateLimit) return@forEach
        val wf = w.forms ?: RomanianWordForms.getForms(w.word)
        val matchedVerb = VerbsData.verbs.find {
            it.infinitive.equals(w.word.trim(), ignoreCase = true) ||
                it.infinitive.removePrefix("a ").equals(w.word.trim(), ignoreCase = true)
        }
        when {
            matchedVerb != null -> addVerbBundle(matchedVerb, w)
            wf?.kind == "verb" -> addWordFormVerbBundle(w, wf, candidates, usedVerbs, candidateLimit)
            wf?.kind == "adj" -> addAdjectiveBundle(w, wf)
            wf?.kind == "noun" -> addNounBundle(w, wf)
            else -> {
                val t = w.word.trim().lowercase()
                if (usedNouns.add(t)) {
                    candidates.add(
                        WriteTask(
                            id = "w_${w.id}",
                            sourceWord = w,
                            prompt = w.translation,
                            badge = "Слово / фраза",
                            target = t,
                            acceptedAnswers = listOf(t),
                            speakText = w.word,
                            forms = wf
                        )
                    )
                }
            }
        }
    }

    // Сначала основная форма каждого слова дня (чтобы ни одно слово не выпало),
    // затем случайные формы — с артиклем и без — до targetCount.
    val unique = candidates.distinctBy { it.id }
    val baseIdPrefixes = listOf("n_sg_", "adj_msg_", "v_base_", "wf_v_base_", "w_")
    val (baseTasks, formTasks) = unique.partition { t -> baseIdPrefixes.any { t.id.startsWith(it) } }
    val picked = baseTasks.shuffled().take(targetCount)
    val selected = (picked + formTasks.shuffled().take((targetCount - picked.size).coerceAtLeast(0)))
        .shuffled()
        .toMutableList()
    // Shuffle all selected tasks and avoid placing two forms of the same word consecutively
    val arranged = mutableListOf<WriteTask>()
    while (selected.isNotEmpty()) {
        val lastWordId = arranged.lastOrNull()?.sourceWord?.id
        val nextIdx = selected.indexOfFirst { it.sourceWord.id != lastWordId }.let {
            if (it >= 0) it else 0
        }
        arranged.add(selected.removeAt(nextIdx))
    }
    return arranged
}

private fun addWordFormVerbBundle(
    w: Word,
    wf: WordForms,
    tasks: MutableList<WriteTask>,
    usedVerbs: MutableSet<String>,
    targetCount: Int
) {
    if (tasks.size >= targetCount) return
    val base = w.word.trim().lowercase()
    if (!usedVerbs.add(base)) return

    val verbTasks = mutableListOf<WriteTask>()
    verbTasks.add(
        WriteTask(
            id = "wf_v_base_$base",
            sourceWord = w,
            prompt = w.translation,
            badge = "Глагол • Основная форма",
            target = base,
            acceptedAnswers = listOf(base),
            speakText = w.word,
            forms = null
        )
    )

    // Только основная форма: у глагольных выражений вроде «am nevoie» нет
    // единственного/множественного числа, а спряжение тренируется на этапе «Глагол».

    tasks.addAll(verbTasks.shuffled())
}
