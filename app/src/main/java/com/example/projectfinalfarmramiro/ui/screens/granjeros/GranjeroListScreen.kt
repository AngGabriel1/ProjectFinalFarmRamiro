package com.example.projectfinalfarmramiro.ui.screens.granjeros

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.projectfinalfarmramiro.data.remote.dto.GranjeroDto
import com.example.projectfinalfarmramiro.ui.GranjeroListUiState
import com.example.projectfinalfarmramiro.ui.UiState
import com.example.projectfinalfarmramiro.ui.components.EmptyView
import com.example.projectfinalfarmramiro.ui.components.ErrorView
import com.example.projectfinalfarmramiro.ui.components.GranjeroCard
import com.example.projectfinalfarmramiro.ui.components.LoadingView
import com.example.projectfinalfarmramiro.ui.theme.ProjectFinalFarmRamiroTheme

@Composable
fun GranjeroListScreen(
    onGranjeroClick: (Int) -> Unit,
    viewModel: GranjeroListViewModel = viewModel(factory = GranjeroListViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    GranjeroListContent(
        state = state,
        onGranjeroClick = onGranjeroClick,
        onRefresh = viewModel::refresh,
        onRetry = viewModel::load,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GranjeroListContent(
    state: GranjeroListUiState,
    onGranjeroClick: (Int) -> Unit,
    onRefresh: () -> Unit,
    onRetry: () -> Unit,
) {
    // Búsqueda local por nombre o granja (no vuelve a pedir a la API)
    var query by rememberSaveable { mutableStateOf("") }

    Scaffold(topBar = { TopAppBar(title = { Text("Granjeros") }) }) { padding ->
        Box(Modifier.padding(padding).fillMaxSize()) {
            when (val s = state.granjeros) {
                UiState.Loading -> LoadingView()
                is UiState.Error -> ErrorView(s.message, onRetry = onRetry)
                is UiState.Success -> {
                    val q = query.trim()
                    val visibles = s.data.filter {
                        q.isEmpty() || it.nombre.contains(q, ignoreCase = true) ||
                                it.granja.orEmpty().contains(q, ignoreCase = true)
                    }
                    PullToRefreshBox(isRefreshing = state.isRefreshing, onRefresh = onRefresh) {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxSize(),
                        ) {
                            item {
                                OutlinedTextField(
                                    value = query,
                                    onValueChange = { query = it },
                                    placeholder = { Text("Buscar por nombre o granja") },
                                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                            if (visibles.isEmpty()) {
                                item {
                                    EmptyView(
                                        text = if (s.data.isEmpty()) "No hay granjeros registrados"
                                        else "Ningún granjero coincide con \"$q\"",
                                    )
                                }
                            } else {
                                items(visibles, key = { it.id }) { granjero ->
                                    GranjeroCard(
                                        granjero = granjero,
                                        isCurrentUser = granjero.id == state.currentUserId,
                                        onClick = { onGranjeroClick(granjero.id) },
                                    )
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
private fun GranjeroListPreview() {
    ProjectFinalFarmRamiroTheme(dynamicColor = false) {
        GranjeroListContent(
            state = GranjeroListUiState(
                granjeros = UiState.Success(
                    listOf(
                        GranjeroDto(id = 1, nombre = "Don Chuy", email = "chuy@granja.test", granja = "Rancho El Nopal", animalesCount = 4),
                        GranjeroDto(id = 2, nombre = "Ana López", email = "ana@granja.test", granja = "La Esperanza", animalesCount = 2),
                    ),
                ),
                currentUserId = 1,
            ),
            onGranjeroClick = {}, onRefresh = {}, onRetry = {},
        )
    }
}
