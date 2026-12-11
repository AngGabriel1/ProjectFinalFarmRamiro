package com.example.projectfinalfarmramiro.ui.screens.animales

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.projectfinalfarmramiro.data.remote.dto.AnimalDto
import com.example.projectfinalfarmramiro.ui.UiState
import com.example.projectfinalfarmramiro.ui.components.ConfirmDialog
import com.example.projectfinalfarmramiro.ui.components.EdadBadge
import com.example.projectfinalfarmramiro.ui.components.ErrorView
import com.example.projectfinalfarmramiro.ui.components.EspecieChip
import com.example.projectfinalfarmramiro.ui.components.InitialsAvatar
import com.example.projectfinalfarmramiro.ui.components.LoadingView
import com.example.projectfinalfarmramiro.ui.components.edadTexto
import com.example.projectfinalfarmramiro.ui.components.emojiDe
import com.example.projectfinalfarmramiro.ui.components.especieColor
import com.example.projectfinalfarmramiro.ui.components.pesoTexto

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnimalDetailScreen(
    id: Int,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onGranjeroClick: (Int) -> Unit,
    viewModel: AnimalDetailViewModel = viewModel(factory = AnimalDetailViewModel.factory(id)),
    produccionViewModel: ProduccionViewModel = viewModel(factory = ProduccionViewModel.factory(id)),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val produccionState by produccionViewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var confirmarBorrado by remember { mutableStateOf(false) }
    val animal = (state.animal as? UiState.Success)?.data

    LaunchedEffect(Unit) {
        viewModel.messages.collect { snackbarHostState.showSnackbar(it) }
    }
    // Cuando se elimina, regresamos (la lista se actualiza sola con AnimalChange.Deleted)
    LaunchedEffect(state.deleted) {
        if (state.deleted) onBack()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(animal?.nombre ?: "Animal #$id") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                actions = {
                    // Editar y eliminar solo si el animal es del granjero con sesión
                    if (state.isOwner) {
                        IconButton(onClick = onEdit) { Icon(Icons.Default.Edit, contentDescription = "Editar") }
                        IconButton(onClick = { confirmarBorrado = true }, enabled = !state.isDeleting) {
                            Icon(Icons.Default.Delete, contentDescription = "Eliminar")
                        }
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        Box(Modifier.padding(padding).fillMaxSize()) {
            when (val s = state.animal) {
                UiState.Loading -> LoadingView()
                is UiState.Error -> ErrorView(s.message, onRetry = viewModel::load)
                is UiState.Success -> Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    AnimalDetailHeader(s.data)
                    FichaCard(s.data, isOwner = state.isOwner, onToggleActive = viewModel::toggleActive)
                    GranjeroCardDetalle(s.data, onGranjeroClick)
                    ProduccionSection(
                        state = produccionState,
                        isOwner = state.isOwner,
                        onSave = produccionViewModel::save,
                        onDelete = produccionViewModel::delete,
                        onRetry = produccionViewModel::load,
                    )
                }
            }
        }
    }

    if (confirmarBorrado) {
        ConfirmDialog(
            title = "Eliminar animal",
            text = "¿Eliminar a ${animal?.nombre ?: "este animal"} de la granja? Esta acción no se puede deshacer.",
            confirmText = "Eliminar",
            onConfirm = { confirmarBorrado = false; viewModel.delete() },
            onDismiss = { confirmarBorrado = false },
            destructive = true,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AnimalDetailHeader(animal: AnimalDto) {
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier.size(160.dp).background(especieColor(animal.especie).copy(alpha = 0.15f), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text(emojiDe(animal.especie), fontSize = 88.sp)
        }
        Spacer(Modifier.size(12.dp))
        Text(animal.nombre, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            EspecieChip(animal.especie)
            EdadBadge(animal.edad)
        }
    }
}

@Composable
private fun FichaCard(animal: AnimalDto, isOwner: Boolean, onToggleActive: () -> Unit) {
    OutlinedCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            FichaRow("Raza", animal.raza?.takeIf { it.isNotBlank() } ?: "Sin especificar")
            FichaRow("Edad", edadTexto(animal.edad))
            FichaRow("Peso", pesoTexto(animal.peso) ?: "Sin registrar")
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("Activo", style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                Switch(checked = animal.activo, onCheckedChange = { onToggleActive() }, enabled = isOwner)
            }
        }
    }
}

@Composable
private fun FichaRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth()) {
        Text(label, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
        Text(value, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun GranjeroCardDetalle(animal: AnimalDto, onGranjeroClick: (Int) -> Unit) {
    val nombre = animal.user?.nombre ?: "Granjero #${animal.userId}"
    OutlinedCard(onClick = { onGranjeroClick(animal.userId) }, modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            InitialsAvatar(name = nombre, size = 40.dp)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("Granjero", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(nombre, style = MaterialTheme.typography.titleMedium)
                animal.user?.granja?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
        }
    }
}
