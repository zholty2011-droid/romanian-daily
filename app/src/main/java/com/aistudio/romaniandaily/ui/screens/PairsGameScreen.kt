package com.aistudio.romaniandaily.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aistudio.romaniandaily.data.model.Word
import com.aistudio.romaniandaily.ui.components.TopBackButton
import com.aistudio.romaniandaily.ui.theme.*
import kotlinx.coroutines.delay
import java.util.Locale

private data class MatchTile(
    val id: String,
    val wordId: String,
    val text: String,
    val isRo: Boolean,
    var isMatched: Boolean = false
)

@Composable
fun PairsGameScreen(
    wordsPool: List<Word>,
    onSpeak: (String) -> Unit,
    onBack: () -> Unit,
    durationSeconds: Int = 60,
    stepTitle: String? = null,
    finishButtonText: String = "Вернуться в меню",
    onFinish: (() -> Unit)? = null,
    onSkipStep: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    // Quizlet Match tracks elapsed time in tenths of a second (stopwatch)
    var elapsedMillis by remember { mutableLongStateOf(0L) }
    var isPlaying by remember { mutableStateOf(false) }
    var isCompleted by remember { mutableStateOf(false) }
    var penaltyVisible by remember { mutableStateOf(false) }

    var selectedTileId by remember { mutableStateOf<String?>(null) }
    var wrongTileIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var matchedTileIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var tiles by remember { mutableStateOf<List<MatchTile>>(emptyList()) }

    fun startNewGame() {
        val count = 6.coerceAtMost(wordsPool.size)
        val selectedWords = wordsPool.shuffled().take(count)
        val newTiles = mutableListOf<MatchTile>()
        selectedWords.forEach { w ->
            newTiles.add(MatchTile(id = "${w.id}_term", wordId = w.id, text = w.word, isRo = true))
            newTiles.add(MatchTile(id = "${w.id}_def", wordId = w.id, text = w.translation, isRo = false))
        }
        tiles = newTiles.shuffled()
        selectedTileId = null
        wrongTileIds = emptySet()
        matchedTileIds = emptySet()
        elapsedMillis = 0L
        isCompleted = false
        isPlaying = true
    }

    LaunchedEffect(wordsPool) {
        if (wordsPool.isNotEmpty()) {
            startNewGame()
        }
    }

    // Stopwatch loop
    LaunchedEffect(isPlaying, isCompleted) {
        if (isPlaying && !isCompleted) {
            val startTime = System.currentTimeMillis() - elapsedMillis
            while (isPlaying && !isCompleted) {
                delay(50L)
                elapsedMillis = System.currentTimeMillis() - startTime
            }
        }
    }

    // Penalty toast timer
    LaunchedEffect(penaltyVisible) {
        if (penaltyVisible) {
            delay(1200L)
            penaltyVisible = false
        }
    }

    // Format elapsed time (e.g. 14.8 с)
    val seconds = elapsedMillis / 1000
    val tenths = (elapsedMillis % 1000) / 100
    val formattedTime = String.format(Locale.US, "%d.%d с", seconds, tenths)

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        TopBackButton(onBack = onBack, title = stepTitle ?: "", onSkip = onSkipStep)

        // Quizlet match banner + stopwatch row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Подбор пар",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Соедините слова с переводом на скорость!",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Stopwatch badge
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (penaltyVisible) QuizletCoralSoft else QuizletBlueSoft,
                    border = BorderStroke(1.dp, if (penaltyVisible) QuizletCoral else QuizletBlue.copy(alpha = 0.4f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Timer,
                            contentDescription = "Таймер",
                            tint = if (penaltyVisible) QuizletCoral else QuizletBlue,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = formattedTime,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (penaltyVisible) QuizletCoral else QuizletBlue
                        )
                        if (penaltyVisible) {
                            Text(
                                text = "+1.0 с",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = QuizletCoral
                            )
                        }
                    }
                }

                // Restart button
                IconButton(
                    onClick = { startNewGame() },
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Начать заново",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        if (isCompleted) {
            // Quizlet Match Celebration Screen
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(CircleShape)
                        .background(QuizletYellowSoft),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.EmojiEvents,
                        contentDescription = "Кубок",
                        tint = QuizletYellowDark,
                        modifier = Modifier.size(48.dp)
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = "Отличная скорость!",
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Все пары соединены за",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Text(
                    text = formattedTime,
                    fontSize = 44.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = QuizletBlue
                )

                Spacer(modifier = Modifier.height(32.dp))

                if (onFinish != null) {
                    Button(
                        onClick = onFinish,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("pairs_finish_step_button"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = QuizletBlue)
                    ) {
                        Text(finishButtonText, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedButton(
                        onClick = { startNewGame() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Icon(imageVector = Icons.Default.PlayArrow, contentDescription = null, tint = MaterialTheme.colorScheme.onBackground)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Сыграть ещё раз", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                    }
                } else {
                    Button(
                        onClick = { startNewGame() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = QuizletBlue)
                    ) {
                        Icon(imageVector = Icons.Default.PlayArrow, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Сыграть ещё раз", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedButton(
                        onClick = onBack,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Text("Вернуться в меню", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                    }
                }
            }
        } else {
            // Interactive 2-column Tile Grid
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(vertical = 6.dp)
            ) {
                items(tiles, key = { it.id }) { tile ->
                    val isMatched = matchedTileIds.contains(tile.id)
                    val isSelected = selectedTileId == tile.id
                    val isWrong = wrongTileIds.contains(tile.id)

                    if (!isMatched) {
                        val bgColor = when {
                            isWrong -> QuizletCoralSoft
                            isSelected -> QuizletBlue
                            else -> MaterialTheme.colorScheme.surface
                        }

                        val textColor = when {
                            isWrong -> QuizletCoral
                            isSelected -> Color.White
                            else -> MaterialTheme.colorScheme.onSurface
                        }

                        val borderColor = when {
                            isWrong -> QuizletCoral
                            isSelected -> QuizletBlue
                            else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                        }

                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = bgColor,
                            border = BorderStroke(if (isSelected || isWrong) 2.dp else 1.2.dp, borderColor),
                            shadowElevation = if (isSelected) 4.dp else 1.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(105.dp)
                                .clickable {
                                    if (wrongTileIds.isNotEmpty()) return@clickable

                                    if (selectedTileId == null) {
                                        selectedTileId = tile.id
                                        if (tile.isRo) onSpeak(tile.text)
                                    } else if (selectedTileId == tile.id) {
                                        selectedTileId = null
                                    } else {
                                        val firstTile = tiles.find { it.id == selectedTileId }
                                        if (firstTile != null) {
                                            if (firstTile.wordId == tile.wordId && firstTile.id != tile.id) {
                                                // MATCH!
                                                matchedTileIds = matchedTileIds + setOf(firstTile.id, tile.id)
                                                selectedTileId = null
                                                if (tile.isRo) onSpeak(tile.text)

                                                // Check if all matched
                                                if (matchedTileIds.size == tiles.size) {
                                                    isCompleted = true
                                                    isPlaying = false
                                                }
                                            } else {
                                                // MISMATCH: Shake, coral red flash, +1s penalty
                                                wrongTileIds = setOf(firstTile.id, tile.id)
                                                elapsedMillis += 1000L
                                                penaltyVisible = true
                                                selectedTileId = null
                                            }
                                        }
                                    }
                                }
                                .testTag("match_tile_${tile.id}")
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = tile.text,
                                    fontSize = 15.sp,
                                    fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Bold,
                                    color = textColor,
                                    textAlign = TextAlign.Center,
                                    lineHeight = 20.sp
                                )
                            }
                        }
                    } else {
                        // Empty slot when matched and dissolved
                        Spacer(modifier = Modifier.height(105.dp))
                    }
                }
            }

            // Clear wrong tiles after small delay
            LaunchedEffect(wrongTileIds) {
                if (wrongTileIds.isNotEmpty()) {
                    delay(600L)
                    wrongTileIds = emptySet()
                }
            }
        }
    }
}
