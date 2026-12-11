package com.example.projectfinalfarmramiro.ui.screens.granjeros

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.projectfinalfarmramiro.data.remote.dto.AnimalDto
import com.example.projectfinalfarmramiro.data.remote.dto.GranjeroDto
import com.example.projectfinalfarmramiro.ui.UiState
import com.example.projectfinalfarmramiro.ui.components.AnimalCard
import com.example.projectfinalfarmramiro.ui.components.ErrorView
import com.example.projectfinalfarmramiro.ui.components.InitialsAvatar
import com.example.projectfinalfarmramiro.ui.components.LoadingView
import com.example.projectfinalfarmramiro.ui.theme.ProjectFinalFarmRamiroTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GranjeroDetailScreen(
    id: Int,
    onBack: () -> Unit,
    onAnimalClick: (Int) -> Unit,
    onEditProfile: () -> Unit,
    viewModel: GranjeroDetailViewModel = viewModel(factory = GranjeroDetailViewModel.factory(id)),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val granjero = (state.granjero as? UiState.Success)?.data

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(granjero?.nombre ?: "Granjero #$id") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
            )
        },
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            when (val s = state.granjero) {
                UiState.Loading -> LoadingView()
                is UiState.Error -> ErrorView(s.message, onRetry = viewModel::load)
                is UiState.Success -> GranjeroDetailContent(
                    granjero = s.data,
                    isCurrentUser = state.isCurrentUser,
                    onAnimalClick = onAnimalClick,
                    onEditProfile = onEditProfile,
                )
            }
        }
    }
}

@Composable
private fun GranjeroDetailContent(
    granjero: GranjeroDto,
    isCurrentUser: Boolean,
    onAnimalClick: (Int) -> Unit,
    onEditProfile: () -> Unit,
) {
    val animales = granjero.animales.orEmpty()
    val total = granjero.animalesCount ?: animales.size

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                InitialsAvatar(name = granjero.nombre, size = 72.dp)
                Spacer(Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(granjero.nombre, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text(
                        text = "${granjero.granja ?: "Sin granja"} · $total animales",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (isCurrentUser) {
                        Text("Eres tú", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }

        if (isCurrentUser) {
            item {
                FilledTonalButton(onClick = onEditProfile, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.Edit, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Editar mi perfil")
                }
            }
        }

        item {
            Text("Animales", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        }

        if (animales.isEmpty()) {
            item {
                Text(
                    "Aún sin animales",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            items(animales, key = { it.id }) { animal ->
                AnimalCard(animal, onClick = { onAnimalClick(animal.id) })
            }
        }
    }
}
