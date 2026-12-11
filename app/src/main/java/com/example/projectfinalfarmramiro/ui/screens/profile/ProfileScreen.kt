package com.example.projectfinalfarmramiro.ui.screens.profile

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.projectfinalfarmramiro.ui.ProfileUiState
import com.example.projectfinalfarmramiro.ui.components.ConfirmDialog
import com.example.projectfinalfarmramiro.ui.components.ErrorView
import com.example.projectfinalfarmramiro.ui.components.GranjaField
import com.example.projectfinalfarmramiro.ui.components.InitialsAvatar
import com.example.projectfinalfarmramiro.ui.components.LoadingView
import com.example.projectfinalfarmramiro.ui.theme.ProjectFinalFarmRamiroTheme
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

/** Perfil del granjero. El ViewModel se conecta desde fuera con el estado y los eventos. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    state: ProfileUiState,
    onNombreChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onGranjaChange: (String) -> Unit,
    onSave: () -> Unit,
    onLogout: () -> Unit,
    onDeleteAccount: () -> Unit,
    onRetry: () -> Unit,
) {
    var confirmarSalida by remember { mutableStateOf(false) }
    var confirmarBorrado by remember { mutableStateOf(false) }

    Scaffold(topBar = { TopAppBar(title = { Text("Mi perfil") }) }) { padding ->
        Box(Modifier.padding(padding).fillMaxSize()) {
            when {
                state.isLoading -> LoadingView()
                state.granjero == null && state.errorMessage != null ->
                    ErrorView(state.errorMessage, onRetry = onRetry)
                else -> Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .imePadding()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    InitialsAvatar(name = state.nombre, size = 88.dp)

                    Campo(state.nombre, onNombreChange, "Nombre", state.fieldErrors["nombre"], !state.isSaving)
                    Campo(state.email, onEmailChange, "Correo", state.fieldErrors["email"], !state.isSaving)
                    GranjaField(
                        value = state.granja,
                        onValueChange = onGranjaChange,
                        enabled = !state.isSaving,
                        error = state.fieldErrors["granja"]?.firstOrNull(),
                        modifier = Modifier.fillMaxWidth(),
                    )

                    state.errorMessage?.let { Text(it, color = MaterialTheme.colorScheme.error) }

                    Button(
                        onClick = onSave,
                        // La API exige los tres campos al actualizar
                        enabled = !state.isSaving && state.hasChanges && state.nombre.isNotBlank() &&
                                state.email.isNotBlank() && state.granja.isNotBlank(),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        if (state.isSaving) {
                            CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                        } else {
                            Text("Guardar cambios")
                        }
                    }

                    OutlinedButton(
                        onClick = { confirmarSalida = true },
                        enabled = !state.isSaving,
                        modifier = Modifier.fillMaxWidth(),
                    ) { Text("Cerrar sesión") }

                    TextButton(
                        onClick = { confirmarBorrado = true },
                        enabled = !state.isSaving,
                        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    ) { Text("Eliminar mi cuenta") }
                }
            }
        }
    }

    if (confirmarSalida) {
        ConfirmDialog(
            title = "¿Cerrar sesión?",
            text = "Tendrás que volver a iniciar sesión.",
            confirmText = "Cerrar sesión",
            onConfirm = { confirmarSalida = false; onLogout() },
            onDismiss = { confirmarSalida = false },
        )
    }
    if (confirmarBorrado) {
        ConfirmDialog(
            title = "¿Eliminar tu cuenta?",
            text = "Se borrarán también tus animales y su producción. No se puede deshacer.",
            confirmText = "Eliminar",
            destructive = true,
            onConfirm = { confirmarBorrado = false; onDeleteAccount() },
            onDismiss = { confirmarBorrado = false },
        )
    }
}

@Composable
private fun Campo(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    errores: List<String>?,
    enabled: Boolean,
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
        modifier = Modifier.fillMaxWidth(),
    )
}
@Composable
fun ProfileRoute(
    onSessionClosed: () -> Unit,
    viewModel: ProfileViewModel = viewModel(factory = ProfileViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(state.sessionClosed) {
        if (state.sessionClosed) onSessionClosed()
    }

    ProfileScreen(
        state = state,
        onNombreChange = viewModel::onNombreChange,
        onEmailChange = viewModel::onEmailChange,
        onGranjaChange = viewModel::onGranjaChange,
        onSave = viewModel::save,
        onLogout = viewModel::logout,
        onDeleteAccount = viewModel::deleteAccount,
        onRetry = viewModel::load,
    )
}

@Preview(showBackground = true)
@Composable
private fun ProfilePreview() {
    ProjectFinalFarmRamiroTheme {
        ProfileScreen(
            ProfileUiState(nombre = "Don Chuy", email = "chuy@granja.test", granja = "El Nopal", isLoading = false),
            {}, {}, {}, {}, {}, {}, {},
        )
    }
}
