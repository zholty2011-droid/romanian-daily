package com.aistudio.romaniandaily.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aistudio.romaniandaily.ui.theme.QuizletYellowDark
import com.aistudio.romaniandaily.ui.theme.QuizletYellowSoft
import com.aistudio.romaniandaily.util.TtsAvailability

/**
 * Предупреждение, что на телефоне нет голоса для изучаемого языка
 * и озвучка идёт резервным голосом (или не работает вовсе).
 */
@Composable
fun TtsVoiceBanner(
    availability: TtsAvailability,
    detailRu: String,
    onInstallVoice: () -> Unit,
    onRecheck: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (availability != TtsAvailability.READY_FALLBACK && availability != TtsAvailability.NO_ENGINE_OR_DATA) return

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = QuizletYellowSoft,
        border = BorderStroke(1.dp, QuizletYellowDark.copy(alpha = 0.4f)),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .testTag("tts_voice_banner")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = if (availability == TtsAvailability.NO_ENGINE_OR_DATA) "🔇 Озвучка не работает" else "🔈 Нет голоса для этого языка",
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold,
                color = QuizletYellowDark
            )
            Text(
                text = detailRu.ifBlank { "Слова озвучиваются чужим голосом, поэтому произношение может быть неправильным." } +
                    " Установите голосовые данные в настройках синтеза речи (обычно «Речевые сервисы Google» → нужный язык).",
                fontSize = 13.sp,
                lineHeight = 18.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onInstallVoice, shape = RoundedCornerShape(12.dp)) {
                    Text("Установить голос", fontWeight = FontWeight.Bold)
                }
                TextButton(onClick = onRecheck) { Text("Проверить") }
                TextButton(onClick = onDismiss) { Text("Скрыть") }
            }
        }
    }
}
