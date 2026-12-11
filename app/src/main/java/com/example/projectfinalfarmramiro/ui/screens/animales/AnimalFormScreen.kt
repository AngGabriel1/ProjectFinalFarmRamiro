package com.example.projectfinalfarmramiro.ui.screens.animales

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.projectfinalfarmramiro.ui.AnimalFormUiState
import com.example.projectfinalfarmramiro.ui.components.ESPECIES
import com.example.projectfinalfarmramiro.ui.components.EdadBadge
import com.example.projectfinalfarmramiro.ui.components.emojiDe
import com.example.projectfinalfarmramiro.ui.theme.ProjectFinalFarmRamiroTheme
import kotlin.math.roundToInt
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.projectfinalfarmramiro.ui.components.ErrorView
import com.example.projectfinalfarmramiro.ui.components.LoadingView

private const val EDAD_MAX = 30

/** Formulario de animal. El ViewModel se conecta desde fuera con el estado y los eventos. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnimalFormScreen(
    state: AnimalFormUiState,
    onNombreChange: (String) -> Unit,
    onEspecieChange: (String) -> Unit,
    onRazaChange: (String) -> Unit,
    onEdadChange: (Int) -> Unit,
    onPesoChange: (String) -> Unit,
    onSave: () -> Unit,
    onBack: () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (state.isEdit) "Editar animal" else "Nuevo animal") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.Default.Close, contentDescription = "Cerrar") }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Card(Modifier.fillMaxWidth()) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(emojiDe(state.especie), style = MaterialTheme.typography.displayMedium)
                    Column(Modifier.padding(start = 16.dp)) {
                        Text(state.nombre.ifBlank { "Sin nombre" }, style = MaterialTheme.typography.titleMedium)
                        EdadBadge(state.edad)
                    }
                }
            }

            Campo(state.nombre, onNombreChange, "Nombre", state.fieldErrors["nombre"], !state.isSaving)

            Text("Especie", style = MaterialTheme.typography.titleSmall)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ESPECIES.forEach { (especie, emoji) ->
                    FilterChip(
                        selected = state.especie == especie,
                        onClick = { onEspecieChange(especie) },
                        label = { Text("$emoji ${especie.replaceFirstChar { it.uppercase() }}") },
                        enabled = !state.isSaving,
                    )
                }
            }
            MensajeError(state.fieldErrors["especie"]?.firstOrNull())

            Campo(state.raza, onRazaChange, "Raza (opcional)", state.fieldErrors["raza"], !state.isSaving)
            Campo(
                state.peso, onPesoChange, "Peso en kg (opcional)", state.fieldErrors["peso"], !state.isSaving,
                KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Done),
            )

            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Edad", style = MaterialTheme.typography.titleSmall)
                    EdadBadge(state.edad)
                }
                Slider(
                    value = state.edad.toFloat(),
                    onValueChange = { onEdadChange(it.roundToInt()) },
                    valueRange = 0f..EDAD_MAX.toFloat(),
                    steps = EDAD_MAX - 1,
                    enabled = !state.isSaving,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(-1, 1, 5).forEach { n ->
                        OutlinedButton(
                            onClick = { onEdadChange((state.edad + n).coerceIn(0, EDAD_MAX)) },
                            enabled = !state.isSaving,
                        ) { Text(if (n > 0) "+$n" else "$n") }
                    }
                }
                MensajeError(state.fieldErrors["edad"]?.firstOrNull())
            }

            MensajeError(state.errorMessage)

            Button(
                onClick = onSave,
                enabled = !state.isSaving && state.nombre.isNotBlank() &&
                        (state.peso.isBlank() || state.pesoDouble != null) && state.hasChanges,
                modifier = Modifier.fillMaxWidth().height(52.dp),
            ) {
                if (state.isSaving) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                } else {
                    Text(if (state.isEdit) "Guardar cambios" else "Agregar a la granja")
                }
            }
        }
    }
}

@Composable
private fun Campo(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    errores: List<String>?,
    enabled: Boolean,
    keyboard: KeyboardOptions = KeyboardOptions(
        capitalization = KeyboardCapitalization.Words,
        imeAction = ImeAction.Next,
    ),
) {
    val error = errores?.firstOrNull()
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        isError = error != null,
        supportingText = error?.let { { Text(it) } },
        singleLine = true,
        enabled = enabled,
        keyboardOptions = keyboard,
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun MensajeError(message: String?) {
    message?.let {
        Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
fun AnimalFormRoute(
    animalId: Int?,
    onBack: () -> Unit,
    onSaved: (Int) -> Unit,
    viewModel: AnimalFormViewModel = viewModel(factory = AnimalFormViewModel.factory(animalId)),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(state.savedAnimalId) {
        state.savedAnimalId?.let(onSaved)
    }

    when {
        state.isLoading -> LoadingView()
        animalId != null && state.original == null && state.errorMessage != null ->
            ErrorView(state.errorMessage!!, onRetry = viewModel::loadAnimal)
        else -> AnimalFormScreen(
            state = state,
            onNombreChange = viewModel::onNameChange,
            onEspecieChange = viewModel::onSpeciesChange,
            onRazaChange = viewModel::onBreedChange,
            onEdadChange = viewModel::onAgeChange,
            onPesoChange = viewModel::onWeightChange,
            onSave = viewModel::save,
            onBack = onBack,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun AnimalFormPreview() {
    ProjectFinalFarmRamiroTheme {
        AnimalFormScreen(AnimalFormUiState(nombre = "Lola"), {}, {}, {}, {}, {}, {}, {})
    }
}
