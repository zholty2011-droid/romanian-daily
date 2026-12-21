package com.aistudio.romaniandaily.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Checkroom
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aistudio.romaniandaily.data.model.*
import com.aistudio.romaniandaily.ui.components.AppCard
import com.aistudio.romaniandaily.ui.components.PetArtwork
import com.aistudio.romaniandaily.ui.components.ProgressBar
import com.aistudio.romaniandaily.ui.components.ReminderSettingsCard
import com.aistudio.romaniandaily.ui.components.SectionLabel
import com.aistudio.romaniandaily.ui.theme.AppPalette
import com.aistudio.romaniandaily.ui.theme.FlagYellow

@Composable
fun PetScreen(
    petState: PetState,
    wordsPool: List<Word>,
    onAdoptPet: (PetSpecies, String) -> Unit,
    onRenamePet: (String) -> Unit,
    onPetCompanion: () -> Unit,
    onFeedPet: (PetTreat) -> Boolean,
    onPlayWithPet: (bonusWon: Boolean) -> Boolean,
    onRestPet: () -> Unit,
    onEquipAccessory: (PetAccessory) -> Unit,
    onSpeak: (String) -> Unit,
    onStartDailyLesson: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showSpeciesPicker by remember { mutableStateOf(!petState.isAdopted) }

    LaunchedEffect(petState.isAdopted) {
        if (!petState.isAdopted) showSpeciesPicker = true
    }

    if (showSpeciesPicker || !petState.isAdopted) {
        PetAdoptionScreen(
            currentSpecies = petState.species,
            currentName = petState.name,
            isChangingExisting = petState.isAdopted,
            onConfirm = { species, customName ->
                onAdoptPet(species, customName)
                showSpeciesPicker = false
            },
            onCancel = if (petState.isAdopted) ({ showSpeciesPicker = false }) else null,
            modifier = modifier
        )
        return
    }

    val species = petState.species ?: PetSpecies.URSULET
    val scrollState = rememberScrollState()
    val scheme = MaterialTheme.colorScheme

    var reactionTrigger by remember { mutableIntStateOf(0) }
    var isSleeping by remember { mutableStateOf(false) }
    var showFeedMenu by remember { mutableStateOf(false) }
    var showRenameDialog by remember { mutableStateOf(false) }
    var showMiniGameDialog by remember { mutableStateOf(false) }
    var statusNotice by remember { mutableStateOf<String?>(null) }

    val activePhraseRo = remember(petState.mood, petState.stage, reactionTrigger) {
        if (reactionTrigger > 0 && reactionTrigger % 2 == 1) {
            when (petState.stage) {
                PetStage.LEGEND -> "Suntem o echipă de legendă!"
                PetStage.MASTER -> "Împreună știm tot mai multă română!"
                else -> petState.mood.phraseRo
            }
        } else {
            petState.mood.phraseRo
        }
    }
    val activePhraseRu = remember(activePhraseRo, petState.mood) {
        when (activePhraseRo) {
            "Suntem o echipă de legendă!" -> "Мы — легендарная команда!"
            "Împreună știm tot mai multă română!" -> "Вместе мы знаем всё больше румынского!"
            else -> petState.mood.phraseRu
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Top header bar for Pet
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = petState.name,
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = scheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    IconButton(
                        onClick = { showRenameDialog = true },
                        modifier = Modifier
                            .size(36.dp)
                            .testTag("pet_rename_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = "Переименовать питомца",
                            tint = scheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Text(
                    text = "${species.titleRu} · ${petState.stage.titleRu} (${petState.stage.romanianTitle})",
                    style = MaterialTheme.typography.bodyMedium,
                    color = scheme.onSurfaceVariant
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(scheme.secondaryContainer)
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                        .testTag("pet_coins_badge")
                ) {
                    Text(
                        text = "🪙 ${petState.coins}",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = scheme.onSecondaryContainer
                    )
                }
                IconButton(
                    onClick = { showSpeciesPicker = true },
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(scheme.surfaceVariant)
                        .testTag("pet_change_species_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SwapHoriz,
                        contentDescription = "Сменить животное",
                        tint = scheme.onSurface
                    )
                }
            }
        }

        // Interactive Tamagotchi Stage Card
        Surface(
            shape = RoundedCornerShape(28.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("pet_stage_card"),
            border = BorderStroke(1.dp, scheme.outline.copy(alpha = 0.6f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                AppPalette.heroStart.copy(alpha = 0.16f),
                                AppPalette.successContainer.copy(alpha = 0.55f)
                            )
                        )
                    )
                    .padding(18.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Level + Stage Pill Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(scheme.primary)
                                .padding(horizontal = 12.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = "Уровень ${petState.level}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = scheme.onPrimary
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(scheme.surface.copy(alpha = 0.9f))
                                .padding(horizontal = 12.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = petState.mood.titleRu,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = scheme.primary
                            )
                        }
                    }

                    // Pet Canvas (tap to pet!)
                    PetArtwork(
                        species = species,
                        stage = petState.stage,
                        mood = petState.mood,
                        accessory = petState.equippedAccessory,
                        isSleeping = isSleeping,
                        reactionTrigger = reactionTrigger,
                        onTapPet = {
                            isSleeping = false
                            reactionTrigger++
                            onPetCompanion()
                            statusNotice = "❤️ ${petState.name} радуется! +3 XP"
                        },
                        modifier = Modifier
                            .size(190.dp)
                            .testTag("pet_interactive_canvas")
                    )

                    Text(
                        text = "Нажми на питомца, чтобы погладить",
                        style = MaterialTheme.typography.labelSmall,
                        color = scheme.onSurfaceVariant
                    )

                    // Romanian speech bubble
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = scheme.surface.copy(alpha = 0.92f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSpeak(activePhraseRo) }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "«$activePhraseRo»",
                                    style = MaterialTheme.typography.titleSmall.copy(fontFamily = FontFamily.Serif),
                                    fontWeight = FontWeight.Bold,
                                    color = scheme.onSurface
                                )
                                Text(
                                    text = activePhraseRu,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = scheme.onSurfaceVariant
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = "Озвучить фразу",
                                tint = scheme.primary
                            )
                        }
                    }

                    // XP bar to next level
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Рост до уровня ${petState.level + 1}",
                                style = MaterialTheme.typography.labelMedium,
                                color = scheme.onSurfaceVariant
                            )
                            Text(
                                text = "${petState.xpInCurrentLevel} / ${petState.xpNeededForNextLevel} XP",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = scheme.primary
                            )
                        }
                        ProgressBar(
                            progress = petState.levelProgress,
                            color = FlagYellow,
                            trackColor = scheme.surface.copy(alpha = 0.7f),
                            height = 10.dp
                        )
                    }
                }
            }
        }

        AnimatedVisibility(visible = statusNotice != null) {
            statusNotice?.let { msg ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = AppPalette.successContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = msg,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = AppPalette.success,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    )
                }
            }
        }

        // Vital Stats Bars
        AppCard {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SectionLabel("Состояние питомца")
                VitalMeterRow(
                    label = "🍎 Сытость",
                    value = petState.hunger,
                    color = if (petState.hunger >= 40) AppPalette.success else AppPalette.danger
                )
                VitalMeterRow(
                    label = "💛 Радость",
                    value = petState.happiness,
                    color = if (petState.happiness >= 40) scheme.secondary else AppPalette.danger
                )
                VitalMeterRow(
                    label = "⚡ Энергия",
                    value = petState.energy,
                    color = if (petState.energy >= 30) scheme.primary else AppPalette.danger
                )
            }
        }

        // Interactive Care Actions
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CareActionButton(
                icon = Icons.Rounded.Restaurant,
                label = "Покормить",
                containerColor = scheme.secondaryContainer,
                contentColor = scheme.onSecondaryContainer,
                onClick = {
                    isSleeping = false
                    showFeedMenu = !showFeedMenu
                },
                modifier = Modifier
                    .weight(1f)
                    .testTag("pet_feed_toggle_button")
            )
            CareActionButton(
                icon = Icons.Rounded.Favorite,
                label = "Погладить",
                containerColor = Color(0xFFFFE4EA),
                contentColor = Color(0xFFC2185B),
                onClick = {
                    isSleeping = false
                    reactionTrigger++
                    onPetCompanion()
                    statusNotice = "❤️ ${petState.name} счастлив! +8 Радость, +3 XP"
                },
                modifier = Modifier
                    .weight(1f)
                    .testTag("pet_caress_button")
            )
            CareActionButton(
                icon = Icons.Rounded.SportsEsports,
                label = "Поиграть",
                containerColor = scheme.primaryContainer,
                contentColor = scheme.onPrimaryContainer,
                onClick = {
                    isSleeping = false
                    if (wordsPool.size >= 3) {
                        showMiniGameDialog = true
                    } else if (petState.energy < 10) {
                        statusNotice = "⚡ Питомец устал — дай ему немного отдохнуть!"
                    } else {
                        if (onPlayWithPet(false)) {
                            reactionTrigger++
                            statusNotice = "🎲 Весёлая игра! +20 Радость, +10 XP"
                        }
                    }
                },
                modifier = Modifier
                    .weight(1f)
                    .testTag("pet_play_button")
            )
            CareActionButton(
                icon = Icons.Rounded.Bedtime,
                label = "Отдохнуть",
                containerColor = scheme.tertiaryContainer,
                contentColor = scheme.onTertiaryContainer,
                onClick = {
                    isSleeping = true
                    onRestPet()
                    statusNotice = "🌙 ${petState.name} вздремнул и восстановил силы!"
                },
                modifier = Modifier
                    .weight(1f)
                    .testTag("pet_rest_button")
            )
        }

        // Expandable Treat Menu
        AnimatedVisibility(visible = showFeedMenu) {
            AppCard(color = scheme.surface) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Выберите лакомство",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "У вас 🪙 ${petState.coins}",
                            style = MaterialTheme.typography.labelLarge,
                            color = scheme.secondary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    PetCatalog.treats.forEach { treat ->
                        val canAfford = petState.coins >= treat.costCoins
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (canAfford) scheme.surfaceVariant.copy(alpha = 0.5f) else scheme.surfaceVariant.copy(alpha = 0.25f),
                            border = BorderStroke(1.dp, scheme.outline.copy(alpha = 0.5f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(enabled = canAfford) {
                                    if (onFeedPet(treat)) {
                                        reactionTrigger++
                                        statusNotice = "${treat.emoji} ${petState.name} съел «${treat.nameRu}»! +${treat.xpGain} XP"
                                    }
                                }
                                .testTag("pet_treat_${treat.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(text = treat.emoji, fontSize = 26.sp)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${treat.nameRu} (${treat.nameRo})",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (canAfford) scheme.onSurface else scheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "+${treat.hungerGain} сытость · +${treat.happinessGain} радость · +${treat.xpGain} XP",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = scheme.onSurfaceVariant
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(if (canAfford) scheme.secondary else scheme.outline)
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = "🪙 ${treat.costCoins}",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                    if (petState.coins < 5) {
                        Button(
                            onClick = onStartDailyLesson,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape = CircleShape
                        ) {
                            Text("Заработать монеты в уроке →", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // How to earn bonuses card
        AppCard(color = scheme.primaryContainer.copy(alpha = 0.45f)) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = scheme.primary
                    )
                    Text(
                        text = "Как растить питомца и получать бонусы",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = scheme.onPrimaryContainer
                    )
                }
                Text(
                    text = "• Каждое задание и слово: +2..6 XP и +1..3 🪙\n" +
                        "• Этап ежедневного урока: +15..20 XP и +8..12 🪙\n" +
                        "• Завершённый уровень Natural: +55 XP и +30 🪙\n" +
                        "• Полный день курса: +75 XP, +40 🪙 и сытость!",
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onPrimaryContainer,
                    lineHeight = 19.sp
                )
                Text(
                    text = "Пройдено с питомцем: ${petState.totalDaysRewarded} дн. · ${petState.totalLevelsRewarded} ур. · ${petState.totalTasksRewarded} заданий",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = scheme.primary
                )
            }
        }

        // Accessories Wardrobe & Evolution Stages
        AppCard {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Checkroom,
                        contentDescription = null,
                        tint = scheme.primary
                    )
                    Text(
                        text = "Гардероб и рост (${petState.stage.titleRu})",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Evolution stages chips
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    PetStage.entries.forEach { st ->
                        val reached = petState.level >= st.minLevel
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (petState.stage == st) scheme.primary
                                    else if (reached) scheme.primaryContainer
                                    else scheme.surfaceVariant
                                )
                                .padding(vertical = 6.dp, horizontal = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "Ур.${st.minLevel}",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (petState.stage == st) scheme.onPrimary else scheme.onSurfaceVariant
                                )
                                Text(
                                    text = st.romanianTitle,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    color = if (petState.stage == st) scheme.onPrimary else scheme.onSurface
                                )
                            }
                        }
                    }
                }

                // Accessories list
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    PetAccessory.entries.forEach { acc ->
                        val unlocked = petState.level >= acc.minLevel
                        val equipped = petState.equippedAccessory == acc
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (equipped) scheme.primaryContainer else scheme.surfaceVariant.copy(alpha = 0.45f))
                                .clickable(enabled = unlocked) { onEquipAccessory(acc) }
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = acc.titleRu,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (equipped) FontWeight.Bold else FontWeight.Medium,
                                color = if (unlocked) scheme.onSurface else scheme.onSurfaceVariant
                            )
                            if (!unlocked) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Lock,
                                        contentDescription = null,
                                        modifier = Modifier.size(14.dp),
                                        tint = scheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "Ур. ${acc.minLevel}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = scheme.onSurfaceVariant
                                    )
                                }
                            } else if (equipped) {
                                Text(
                                    text = "Надето",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = scheme.primary
                                )
                            } else {
                                Text(
                                    text = "Надеть",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = scheme.primary
                                )
                            }
                        }
                    }
                }
            }
        }

        // Notifications & Reminders right inside Pet screen
        ReminderSettingsCard(petName = petState.name)

        Spacer(modifier = Modifier.height(12.dp))
    }

    // Rename Dialog
    if (showRenameDialog) {
        var nameInput by remember(petState.name) { mutableStateOf(petState.name) }
        AlertDialog(
            onDismissRequest = { showRenameDialog = false },
            title = { Text("Имя питомца") },
            text = {
                OutlinedTextField(
                    value = nameInput,
                    onValueChange = { if (it.length <= 18) nameInput = it },
                    singleLine = true,
                    label = { Text("Кличка") },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (nameInput.isNotBlank()) {
                            onRenamePet(nameInput)
                        }
                        showRenameDialog = false
                    }
                ) {
                    Text("Сохранить")
                }
            },
            dismissButton = {
                TextButton(onClick = { showRenameDialog = false }) {
                    Text("Отмена")
                }
            }
        )
    }

    // Endless interactive Romanian mini-game with pet (plays until closed)
    if (showMiniGameDialog && wordsPool.size >= 3) {
        var roundIndex by remember(showMiniGameDialog) { mutableIntStateOf(0) }
        var lastTargetId by remember(showMiniGameDialog) { mutableStateOf<String?>(null) }
        var sessionCorrect by remember(showMiniGameDialog) { mutableIntStateOf(0) }
        var sessionTotal by remember(showMiniGameDialog) { mutableIntStateOf(0) }

        val targetWord = remember(showMiniGameDialog, roundIndex) {
            val pool = if (wordsPool.size > 1 && lastTargetId != null) {
                wordsPool.filter { it.id != lastTargetId }
            } else wordsPool
            pool.random()
        }
        val choices = remember(targetWord, roundIndex) {
            val distractors = wordsPool.filter { it.id != targetWord.id }.shuffled().take(2)
            (distractors + targetWord).shuffled()
        }
        var pickedWordId by remember(showMiniGameDialog, roundIndex) { mutableStateOf<String?>(null) }
        var lastWon by remember(showMiniGameDialog, roundIndex) { mutableStateOf(false) }
        var lastRewarded by remember(showMiniGameDialog, roundIndex) { mutableStateOf(true) }

        val closeGame: () -> Unit = {
            if (sessionTotal > 0) {
                statusNotice = "🎲 Сыграно раундов: $sessionTotal · Верно: $sessionCorrect"
            }
            showMiniGameDialog = false
        }

        val nextRound: () -> Unit = {
            lastTargetId = targetWord.id
            roundIndex++
        }

        AlertDialog(
            onDismissRequest = closeGame,
            title = { Text("${species.emoji} Игра с ${petState.name}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Раунд ${roundIndex + 1}",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = scheme.primary
                        )
                        Text(
                            text = "Верно: $sessionCorrect из $sessionTotal",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = scheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = "${petState.name} просит найти румынское слово для:",
                        style = MaterialTheme.typography.bodyMedium,
                        color = scheme.onSurfaceVariant
                    )
                    Text(
                        text = "«${targetWord.translation}»",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = scheme.primary
                    )
                    choices.forEach { w ->
                        val isPicked = pickedWordId == w.id
                        val isRight = w.id == targetWord.id
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = when {
                                pickedWordId == null -> scheme.surfaceVariant
                                isRight -> AppPalette.successContainer
                                isPicked -> AppPalette.dangerContainer
                                else -> scheme.surfaceVariant.copy(alpha = 0.5f)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp)
                                .clickable(enabled = pickedWordId == null) {
                                    pickedWordId = w.id
                                    onSpeak(w.word)
                                    val won = w.id == targetWord.id
                                    lastWon = won
                                    sessionTotal++
                                    if (won) sessionCorrect++
                                    lastRewarded = onPlayWithPet(won)
                                    reactionTrigger++
                                }
                                .testTag("pet_game_option_${w.id}")
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                Text(
                                    text = w.word,
                                    style = MaterialTheme.typography.titleMedium.copy(fontFamily = FontFamily.Serif),
                                    fontWeight = FontWeight.Bold,
                                    color = when {
                                        pickedWordId != null && isRight -> AppPalette.success
                                        pickedWordId != null && isPicked -> AppPalette.danger
                                        else -> scheme.onSurface
                                    }
                                )
                            }
                        }
                    }
                    if (pickedWordId != null) {
                        val feedbackText = when {
                            lastWon && lastRewarded -> "🏆 Верно! +18 XP и +8 🪙"
                            !lastWon && lastRewarded -> "Верно: «${targetWord.word}» (+10 XP)"
                            lastWon -> "🏆 Верно! (Награда после отдыха питомца)"
                            else -> "Верно: «${targetWord.word}» (Награда после отдыха)"
                        }
                        Text(
                            text = feedbackText,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = if (lastWon) AppPalette.success else AppPalette.danger
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = nextRound,
                    modifier = Modifier.testTag("pet_game_next_button")
                ) {
                    Text(if (pickedWordId != null) "Дальше" else "Пропустить")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = closeGame,
                    modifier = Modifier.testTag("pet_game_close_button")
                ) {
                    Text("Завершить")
                }
            }
        )
    }
}

@Composable
private fun PetAdoptionScreen(
    currentSpecies: PetSpecies?,
    currentName: String,
    isChangingExisting: Boolean,
    onConfirm: (PetSpecies, String) -> Unit,
    onCancel: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    var selectedSpecies by remember { mutableStateOf(currentSpecies ?: PetSpecies.URSULET) }
    var customName by remember(selectedSpecies) {
        mutableStateOf(
            if (isChangingExisting && currentName.isNotBlank() && selectedSpecies == currentSpecies) {
                currentName
            } else {
                selectedSpecies.defaultName
            }
        )
    }
    val scrollState = rememberScrollState()
    val scheme = MaterialTheme.colorScheme

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = if (isChangingExisting) "Выбери спутника" else "Выбери питомца-тамагочи",
            style = MaterialTheme.typography.displaySmall,
            fontWeight = FontWeight.ExtraBold,
            color = scheme.onBackground
        )
        Text(
            text = "Ухаживай за другом, проходи уроки и уровни — получай монеты и расти вместе с ним!",
            style = MaterialTheme.typography.bodyMedium,
            color = scheme.onSurfaceVariant
        )

        // Live preview card
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = scheme.primaryContainer.copy(alpha = 0.45f),
            border = BorderStroke(1.dp, scheme.primary.copy(alpha = 0.25f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PetArtwork(
                    species = selectedSpecies,
                    stage = PetStage.BABY,
                    mood = PetMood.ECSTATIC,
                    accessory = PetAccessory.SCARF,
                    modifier = Modifier.size(150.dp)
                )
                Text(
                    text = "${selectedSpecies.emoji} ${selectedSpecies.titleRu}",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = scheme.onSurface
                )
                Text(
                    text = selectedSpecies.taglineRu,
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(scheme.secondaryContainer)
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "Бонус: ${selectedSpecies.traitRu}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = scheme.onSecondaryContainer
                    )
                }
            }
        }

        // Species cards 2x2 grid
        PetSpecies.entries.chunked(2).forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                row.forEach { sp ->
                    val isSel = sp == selectedSpecies
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = if (isSel) scheme.primaryContainer else scheme.surface,
                        border = BorderStroke(
                            width = if (isSel) 2.dp else 1.dp,
                            color = if (isSel) scheme.primary else scheme.outline.copy(alpha = 0.7f)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 90.dp)
                            .clickable {
                                selectedSpecies = sp
                                customName = sp.defaultName
                            }
                            .testTag("adopt_species_${sp.key}")
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(text = sp.emoji, fontSize = 30.sp)
                            Text(
                                text = sp.titleRu,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                color = scheme.onSurface
                            )
                            Text(
                                text = sp.defaultName,
                                style = MaterialTheme.typography.bodySmall,
                                color = scheme.primary
                            )
                        }
                    }
                }
            }
        }

        OutlinedTextField(
            value = customName,
            onValueChange = { if (it.length <= 18) customName = it },
            label = { Text("Имя питомца") },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("pet_name_input")
        )

        Button(
            onClick = { onConfirm(selectedSpecies, customName) },
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("confirm_adopt_pet_button"),
            shape = RoundedCornerShape(18.dp)
        ) {
            Text(
                text = if (isChangingExisting) "Сохранить выбор" else "Выбрать питомца и получить +35 🪙",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
        }

        if (onCancel != null) {
            TextButton(
                onClick = onCancel,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Отмена")
            }
        }
    }
}

@Composable
private fun VitalMeterRow(
    label: String,
    value: Int,
    color: Color
) {
    val animated by animateFloatAsState(
        targetValue = (value / 100f).coerceIn(0f, 1f),
        animationSpec = tween(450),
        label = "vital"
    )
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "$value%",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = color
            )
        }
        LinearProgressIndicator(
            progress = { animated },
            modifier = Modifier
                .fillMaxWidth()
                .height(9.dp)
                .clip(CircleShape),
            color = color,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )
    }
}

@Composable
private fun CareActionButton(
    icon: ImageVector,
    label: String,
    containerColor: Color,
    contentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = containerColor,
        modifier = modifier.defaultMinSize(minHeight = 76.dp)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = contentColor,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}
