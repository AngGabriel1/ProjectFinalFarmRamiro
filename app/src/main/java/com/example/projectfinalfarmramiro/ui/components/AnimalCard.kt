package com.example.projectfinalfarmramiro.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.projectfinalfarmramiro.data.remote.dto.AnimalDto

@Composable
fun AnimalCard(animal: AnimalDto, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val color = especieColor(animal.especie)
    ElevatedCard(modifier = modifier.fillMaxWidth(), onClick = onClick) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier.size(52.dp).background(color.copy(alpha = 0.15f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text(emojiDe(animal.especie), fontSize = 28.sp)
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(animal.nombre, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                val detalle = listOfNotNull(
                    animal.especie.replaceFirstChar { it.uppercase() },
                    animal.raza?.takeIf { it.isNotBlank() },
                    "Inactivo".takeIf { !animal.activo },
                    pesoTexto(animal.peso),
                ).joinToString(" · ")
                Text(
                    detalle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            EdadBadge(animal.edad)
        }
    }
}
