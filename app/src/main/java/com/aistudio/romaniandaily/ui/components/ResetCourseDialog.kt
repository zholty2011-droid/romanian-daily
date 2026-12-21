package com.aistudio.romaniandaily.ui.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight

/** Вопрос перед полным сбросом курса: он стирает всё, что перечислено в тексте. */
@Composable
fun ResetCourseDialog(onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Сбросить весь прогресс?") },
        text = {
            Text(
                "Курс начнётся с первого дня. Будут удалены выученные слова, ошибки, " +
                    "свои слова и питомец с опытом и монетами. Отменить это нельзя.\n\n" +
                    "Сохранить всё можно заранее: «Настройки» → резервная копия."
            )
        },
        confirmButton = {
            TextButton(onClick = onConfirm, modifier = Modifier.testTag("btn_confirm_reset")) {
                Text("Сбросить", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Отмена") }
        }
    )
}
