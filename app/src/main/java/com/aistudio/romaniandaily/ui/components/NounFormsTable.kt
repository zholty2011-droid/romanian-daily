package com.aistudio.romaniandaily.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aistudio.romaniandaily.data.model.NounFullForms

/**
 * Таблица существительного: род, ед. и мн. число —
 * без артикля, с неопределённым (un / o, niște) и определённым артиклем,
 * Нажатие на форму озвучивает её.
 */
@Composable
fun NounFormsTable(
    forms: NounFullForms,
    onSpeak: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = scheme.surfaceVariant.copy(alpha = 0.5f),
        border = BorderStroke(1.dp, scheme.outline.copy(alpha = 0.5f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("noun_forms_table")
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Формы существительного",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = scheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                if (forms.genderRu.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(scheme.primaryContainer)
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = forms.genderRu,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = scheme.onPrimaryContainer
                        )
                    }
                }
            }
            Row(modifier = Modifier.fillMaxWidth()) {
                Spacer(modifier = Modifier.weight(0.9f))
                TableHeaderCell("ед. ч.", Modifier.weight(1f))
                TableHeaderCell("мн. ч.", Modifier.weight(1f))
            }
            FormsRow("без артикля", forms.bareSg, forms.barePl, onSpeak)
            FormsRow("неопр. артикль", forms.indefSg, forms.indefPl, onSpeak)
            FormsRow("опр. артикль", forms.defSg, forms.defPl, onSpeak, highlighted = true)
            // Падежи (род./дат.: unei pâini, pâinii) пока не показываем — до них ещё не дошли.
            // Формы считаются в forms.genIndefSg / genDefSg и т. д., вернуть — одна строка на ряд.
            Text(
                text = when (forms.genderRu) {
                    "мужской род" -> "Мужской род: un → niște, артикль -(u)l / -le → -i."
                    "женский род" -> "Женский род: o → niște, артикль -a → -le."
                    "средний род" -> "Средний род: в ед. ч. как мужской (un, -ul), во мн. ч. как женский (niște, -le)."
                    else -> "Неопределённый артикль: un (м.), o (ж.), во мн. ч. niște."
                },
                fontSize = 10.sp,
                lineHeight = 13.sp,
                color = scheme.onSurfaceVariant
            )
        }
    }
}

@Composable
internal fun TableHeaderCell(text: String, modifier: Modifier) {
    Text(
        text = text,
        modifier = modifier,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center
    )
}

/** Строка таблицы: подпись слева, формы ед. и мн. числа. «—», если формы нет. */
@Composable
internal fun FormsRow(
    label: String,
    sg: String,
    pl: String,
    onSpeak: (String) -> Unit,
    highlighted: Boolean = false
) {
    val scheme = MaterialTheme.colorScheme
    HorizontalDivider(color = scheme.outline.copy(alpha = 0.3f))
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            modifier = Modifier.weight(0.9f),
            fontSize = 10.sp,
            lineHeight = 12.sp,
            color = scheme.onSurfaceVariant
        )
        TableFormCell(sg, highlighted, onSpeak, Modifier.weight(1f))
        TableFormCell(pl, highlighted, onSpeak, Modifier.weight(1f))
    }
}

@Composable
private fun TableFormCell(
    text: String,
    highlighted: Boolean,
    onSpeak: (String) -> Unit,
    modifier: Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val empty = text.isEmpty()
    Text(
        text = if (empty) "—" else text,
        modifier = modifier
            .then(if (empty) Modifier else Modifier.clickable { onSpeak(text) })
            .padding(horizontal = 4.dp, vertical = 2.dp),
        fontSize = 14.sp,
        fontWeight = if (highlighted) FontWeight.Normal else FontWeight.SemiBold,
        color = when {
            empty -> scheme.onSurfaceVariant.copy(alpha = 0.5f)
            highlighted -> scheme.primary
            else -> scheme.onSurface
        },
        textAlign = TextAlign.Center
    )
}
