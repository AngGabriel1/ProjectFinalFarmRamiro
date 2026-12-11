package com.example.projectfinalfarmramiro.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

// Especies que acepta la API, con su emoji (igual que Animal::ESPECIES en Laravel)
val ESPECIES: Map<String, String> = linkedMapOf(
    "vaca" to "🐄",
    "toro" to "🐂",
    "cerdo" to "🐖",
    "gallina" to "🐔",
    "pato" to "🦆",
    "oveja" to "🐑",
    "cabra" to "🐐",
    "caballo" to "🐎",
    "burro" to "🫏",
    "conejo" to "🐇",
    "pavo" to "🦃",
)

fun emojiDe(especie: String?): String = ESPECIES[especie?.trim()?.lowercase()] ?: "🐾"

// Chip de color para la especie ("vaca", "gallina"...)
@Composable
fun EspecieChip(especie: String, modifier: Modifier = Modifier) {
    val color = especieColor(especie)
    Surface(
        shape = RoundedCornerShape(50),
        color = color.copy(alpha = 0.18f),
        modifier = modifier,
    ) {
        Text(
            text = "${emojiDe(especie)} ${especie.replaceFirstChar { it.uppercase() }}",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = color,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
    }
}

// Color de cada especie
fun especieColor(especie: String?): Color = when (especie?.trim()?.lowercase()) {
    "vaca", "toro" -> Color(0xFF6D4C41)
    "cerdo" -> Color(0xFFD81B60)
    "gallina", "pavo" -> Color(0xFFE65100)
    "pato" -> Color(0xFF00897B)
    "oveja" -> Color(0xFF78909C)
    "cabra" -> Color(0xFF8D6E63)
    "caballo", "burro" -> Color(0xFF5D4037)
    "conejo" -> Color(0xFF8E24AA)
    else -> Color(0xFF558B2F)
}
