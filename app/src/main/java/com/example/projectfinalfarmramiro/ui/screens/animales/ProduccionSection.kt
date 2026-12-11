package com.example.projectfinalfarmramiro.ui.screens.animales

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.projectfinalfarmramiro.data.remote.dto.ProduccionDto
import com.example.projectfinalfarmramiro.ui.ProduccionUiState
import com.example.projectfinalfarmramiro.ui.UiState
import com.example.projectfinalfarmramiro.ui.components.ConfirmDialog
import com.example.projectfinalfarmramiro.ui.theme.ProjectFinalFarmRamiroTheme

private val UNIDADES = mapOf("leche" to "L", "huevo" to "pzas", "lana" to "kg")

/** Producción de un animal. onSave recibe id = null cuando es un registro nuevo. */
@Composable
fun ProduccionSection(
    state: ProduccionUiState,
    isOwner: Boolean,
    onSave: (id: Int?, tipo: String, cantidad: Double) -> Unit,
    onDelete: (Int) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showForm by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<ProduccionDto?>(null) }
    var toDelete by remember { mutableStateOf<ProduccionDto?>(null) }

    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Producción", style = MaterialTheme.typography.titleMedium)

        when (val lista = state.producciones) {
            UiState.Loading -> LinearProgressIndicator(Modifier.fillMaxWidth())
            is UiState.Error -> TextButton(onClick = onRetry) { Text("${lista.message}. Reintentar") }
            is UiState.Success -> {
                if (lista.data.isEmpty()) Text("Sin registros todavía")
                lista.data.forEach { registro ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("${registro.tipo.replaceFirstChar { it.uppercase() }}: ${registro.cantidad} ${UNIDADES[registro.tipo].orEmpty()}")
                            registro.createdAt?.let {
                                Text(it.take(10), style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        if (isOwner) {
                            IconButton(onClick = { editing = registro; showForm = true }, enabled = !state.isSaving) {
                                Icon(Icons.Default.Edit, contentDescription = "Editar registro")
                            }
                            IconButton(onClick = { toDelete = registro }, enabled = !state.isSaving) {
                                Icon(Icons.Default.Delete, contentDescription = "Eliminar registro")
                            }
                        }
                    }
                    HorizontalDivider()
                }
            }
        }

        state.errorMessage?.let { Text(it, color = MaterialTheme.colorScheme.error) }

        if (isOwner) {
            FilledTonalButton(onClick = { editing = null; showForm = true }, enabled = !state.isSaving) {
                Text("Registrar producción")
            }
        }
    }

    if (showForm) {
        ProduccionDialog(
            registro = editing,
            onDismiss = { showForm = false },
            onSave = { tipo, cantidad ->
                onSave(editing?.id, tipo, cantidad)
                showForm = false
            },
        )
    }

    toDelete?.let { registro ->
        ConfirmDialog(
            title = "¿Eliminar registro?",
            text = "Esta acción no se puede deshacer.",
            confirmText = "Eliminar",
            destructive = true,
            onConfirm = { onDelete(registro.id); toDelete = null },
            onDismiss = { toDelete = null },
        )
    }
}

@Composable
private fun ProduccionDialog(
    registro: ProduccionDto?,
    onDismiss: () -> Unit,
    onSave: (String, Double) -> Unit,
) {
    var tipo by remember { mutableStateOf(registro?.tipo ?: "leche") }
    var texto by remember { mutableStateOf(registro?.cantidad?.toString().orEmpty()) }
    val cantidad = texto.replace(',', '.').toDoubleOrNull()?.takeIf { it >= 0.01 }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (registro == null) "Nuevo registro" else "Editar registro") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    UNIDADES.keys.forEach { opcion ->
                        FilterChip(selected = tipo == opcion, onClick = { tipo = opcion }, label = { Text(opcion) })
                    }
                }
                OutlinedTextField(
                    value = texto,
                    onValueChange = { texto = it },
                    label = { Text("Cantidad (${UNIDADES[tipo].orEmpty()})") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    isError = texto.isNotBlank() && cantidad == null,
                    singleLine = true,
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { cantidad?.let { onSave(tipo, it) } }, enabled = cantidad != null) { Text("Guardar") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } },
    )
}

@Preview(showBackground = true)
@Composable
private fun ProduccionSectionPreview() {
    ProjectFinalFarmRamiroTheme {
        ProduccionSection(ProduccionUiState(UiState.Success(emptyList())), true, { _, _, _ -> }, {}, {})
    }
}
