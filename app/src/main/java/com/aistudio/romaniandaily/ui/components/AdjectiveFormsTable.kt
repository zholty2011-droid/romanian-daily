package com.aistudio.romaniandaily.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aistudio.romaniandaily.data.model.AdjectiveForms
import com.aistudio.romaniandaily.data.model.GenderForms

/**
 * Таблица форм прилагательного: мужской, женский и средний род,
 * единственное и множественное число, без артикля и с определённым артиклем.
 * Нажатие на форму озвучивает её.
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
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = "Формы прилагательного",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(modifier = Modifier.fillMaxWidth()) {
                Spacer(modifier = Modifier.weight(0.9f))
                HeaderCell("ед. ч.", Modifier.weight(1f))
                HeaderCell("мн. ч.", Modifier.weight(1f))
            }
            GenderBlock("Муж. род", forms.m, onSpeak)
            GenderBlock("Жен. род", forms.f, onSpeak)
            GenderBlock("Ср. род", forms.n, onSpeak)
            Text(
                text = "Вторая строка — с определённым артиклем (bunul, buna, bunii, bunele). " +
                    "Средний род: в ед. ч. как мужской, во мн. ч. как женский.",
                fontSize = 10.sp,
                lineHeight = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun HeaderCell(text: String, modifier: Modifier) {
    Text(
        text = text,
        modifier = modifier,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center
    )
}

@Composable
private fun GenderBlock(
    label: String,
    g: GenderForms,
    onSpeak: (String) -> Unit
) {
    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(0.9f)) {
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "с артиклем",
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
            FormCell(g.sg, false, onSpeak)
            FormCell(g.sgDef, true, onSpeak)
        }
        Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
            FormCell(g.pl, false, onSpeak)
            FormCell(g.plDef, true, onSpeak)
        }
    }
}

@Composable
private fun FormCell(text: String, articled: Boolean, onSpeak: (String) -> Unit) {
    if (text.isEmpty()) return
    Text(
        text = text,
        modifier = Modifier
            .clickable { onSpeak(text) }
            .padding(horizontal = 4.dp, vertical = 1.dp),
        fontSize = 14.sp,
        fontWeight = if (articled) FontWeight.Normal else FontWeight.SemiBold,
        color = if (articled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
        textAlign = TextAlign.Center
    )
}
