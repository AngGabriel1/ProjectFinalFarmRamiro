package com.example.projectfinalfarmramiro.ui.screens.animales

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.projectfinalfarmramiro.data.remote.dto.AnimalDto
import com.example.projectfinalfarmramiro.ui.AnimalListUiState
import com.example.projectfinalfarmramiro.ui.UiState
import com.example.projectfinalfarmramiro.ui.components.AnimalCard
import com.example.projectfinalfarmramiro.ui.components.ESPECIES
import com.example.projectfinalfarmramiro.ui.components.EmptyView
import com.example.projectfinalfarmramiro.ui.components.ErrorView
import com.example.projectfinalfarmramiro.ui.components.LoadingView
import com.example.projectfinalfarmramiro.ui.theme.ProjectFinalFarmRamiroTheme

@Composable
fun AnimalListScreen(
    onAnimalClick: (Int) -> Unit,
    onAddClick: () -> Unit,
    viewModel: AnimalListViewModel = viewModel(factory = AnimalListViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.messages.collect { snackbarHostState.showSnackbar(it) }
    }

    AnimalListContent(
        state = state,
        snackbarHostState = snackbarHostState,
        onAnimalClick = onAnimalClick,
        onAddClick = onAddClick,
        onFiltroChange = viewModel::onFiltroChange,
        onRefresh = viewModel::refresh,
        onRetry = viewModel::load,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnimalListContent(
    state: AnimalListUiState,
    snackbarHostState: SnackbarHostState,
    onAnimalClick: (Int) -> Unit,
    onAddClick: () -> Unit,
    onFiltroChange: (String?) -> Unit,
    onRefresh: () -> Unit,
    onRetry: () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Mis animales")
                        val total = (state.animales as? UiState.Success)?.data?.size
                        if (total != null) {
                            Text(
                                "$total animales en tu granja",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                },
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAddClick,
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Agregar") },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        Box(Modifier.padding(padding).fillMaxSize()) {
            when (val s = state.animales) {
                UiState.Loading -> LoadingView()
                is UiState.Error -> ErrorView(s.message, onRetry = onRetry)
                is UiState.Success -> {
                    if (s.data.isEmpty()) {
                        EmptyView(
                            text = "Aún no tienes animales en tu granja",
                            actionText = "Agregar el primero",
                            onAction = onAddClick,
                        )
                    } else {
                        // Solo se muestran los chips de las especies que el granjero tiene
                        val especies = s.data.map { it.especie }.distinct()
                        val visibles = s.data.filter { state.filtroEspecie == null || it.especie == state.filtroEspecie }

                        PullToRefreshBox(isRefreshing = state.isRefreshing, onRefresh = onRefresh) {
                            LazyColumn(
                                contentPadding = PaddingValues(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.fillMaxSize(),
                            ) {
                                item {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                                    ) {
                                        FilterChip(
                                            selected = state.filtroEspecie == null,
                                            onClick = { onFiltroChange(null) },
                                            label = { Text("Todos") },
                                        )
                                        especies.forEach { especie ->
                                            FilterChip(
                                                selected = state.filtroEspecie == especie,
                                                onClick = { onFiltroChange(especie) },
                                                label = { Text("${ESPECIES[especie] ?: "🐾"} ${especie.replaceFirstChar { it.uppercase() }}") },
                                            )
                                        }
                                    }
                                }
                                items(visibles, key = { it.id }) { animal ->
                                    AnimalCard(animal, onClick = { onAnimalClick(animal.id) })
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun AnimalListPreview() {
    ProjectFinalFarmRamiroTheme(dynamicColor = false) {
        AnimalListContent(
            state = AnimalListUiState(
                animales = UiState.Success(
                    listOf(
                        AnimalDto(id = 1, userId = 1, nombre = "Lola", especie = "vaca", raza = "Holstein", edad = 4, peso = 620.0),
                        AnimalDto(id = 2, userId = 1, nombre = "Clotilde", especie = "gallina", edad = 2, peso = 2.3),
                    ),
                ),
            ),
            snackbarHostState = remember { SnackbarHostState() },
            onAnimalClick = {}, onAddClick = {}, onFiltroChange = {}, onRefresh = {}, onRetry = {},
        )
    }
}