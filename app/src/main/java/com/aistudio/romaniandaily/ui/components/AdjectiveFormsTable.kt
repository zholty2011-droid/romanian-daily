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
import com.aistudio.romaniandaily.data.model.AdjectiveForms
import com.aistudio.romaniandaily.data.model.GenderForms

/**
 * Таблица форм прилагательного: мужской, женский и средний род,
 * единственное и множественное число — без артикля, с неопределённым
 * (un / o, niște) и с определённым артиклем. Нажатие на форму озвучивает её.
 */
@Composable
fun AdjectiveFormsTable(
    forms: AdjectiveForms,
    onSpeak: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("adjective_forms_table")
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = "Склонение прилагательного",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(modifier = Modifier.fillMaxWidth()) {
                Spacer(modifier = Modifier.weight(0.9f))
                TableHeaderCell("ед. ч.", Modifier.weight(1f))
                TableHeaderCell("мн. ч.", Modifier.weight(1f))
            }
            GenderBlock("Мужской род", forms.m, indefSg = "un", onSpeak = onSpeak)
            GenderBlock("Женский род", forms.f, indefSg = "o", onSpeak = onSpeak)
            GenderBlock("Средний род", forms.n, indefSg = "un", onSpeak = onSpeak)
            Text(
                text = "Неопределённый артикль: un (м., ср.), o (ж.), во мн. ч. niște. " +
                    "Средний род: в ед. ч. как мужской, во мн. ч. как женский. " +
                    "Обычно прилагательное стоит после существительного: un om bun, o zi bună.",
                fontSize = 10.sp,
                lineHeight = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun GenderBlock(
    label: String,
    g: GenderForms,
    indefSg: String,
    onSpeak: (String) -> Unit
) {
    Spacer(modifier = Modifier.height(2.dp))
    Text(
        text = label,
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurface
    )
    FormsRow("без артикля", g.sg, g.pl, onSpeak)
    FormsRow(
        "неопр. артикль",
        if (g.sg.isEmpty()) "" else "$indefSg ${g.sg}",
        if (g.pl.isEmpty()) "" else "niște ${g.pl}",
        onSpeak
    )
    FormsRow("опр. артикль", g.sgDef, g.plDef, onSpeak, highlighted = true)
}
