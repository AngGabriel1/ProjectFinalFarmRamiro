package com.example.projectfinalfarmramiro.ui.navigation

import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.example.projectfinalfarmramiro.di.AppContainer
import com.example.projectfinalfarmramiro.ui.components.GranjaNavigationBar
import com.example.projectfinalfarmramiro.ui.screens.animales.AnimalDetailScreen
import com.example.projectfinalfarmramiro.ui.screens.animales.AnimalFormRoute
import com.example.projectfinalfarmramiro.ui.screens.animales.AnimalListScreen
import com.example.projectfinalfarmramiro.ui.screens.auth.LoginScreen
import com.example.projectfinalfarmramiro.ui.screens.auth.RegisterScreen
import com.example.projectfinalfarmramiro.ui.screens.granjeros.GranjeroDetailScreen
import com.example.projectfinalfarmramiro.ui.screens.granjeros.GranjeroListScreen
import com.example.projectfinalfarmramiro.ui.screens.profile.ProfileRoute
import com.example.projectfinalfarmramiro.ui.screens.splash.SplashScreen

@Composable
fun GranjaNavigation(container: AppContainer) {
    val backStack = rememberNavBackStack(Splash)
    val navigator = remember(backStack) { Navigator(backStack) }
    val activity = LocalActivity.current

    val isLoggedIn by container.authRepository.isLoggedIn.collectAsStateWithLifecycle(initialValue = true)
    LaunchedEffect(isLoggedIn) {
        if (!isLoggedIn && navigator.current !in listOf(Splash, Login, Register)) {
            navigator.replaceAll(Login)
        }
    }

    val currentTab = TopLevelDestination.entries.find { it.key == navigator.current }

    Scaffold(
        bottomBar = {
            if (currentTab != null) GranjaNavigationBar(selected = currentTab, onSelect = navigator::switchTab)
        },
        contentWindowInsets = WindowInsets(0),
    ) { padding ->
        NavDisplay(
            backStack = backStack,
            onBack = { if (!navigator.goBack()) activity?.finish() },
            modifier = Modifier.padding(padding),
            entryDecorators = listOf(
                rememberSaveableStateHolderNavEntryDecorator(),
                rememberViewModelStoreNavEntryDecorator(),
            ),
            entryProvider = entryProvider {
                entry<Splash> {
                    SplashScreen(onResult = { loggedIn ->
                        navigator.replaceAll(if (loggedIn) MyAnimals else Login)
                    })
                }
                entry<Login> {
                    LoginScreen(
                        onLoggedIn = { navigator.replaceAll(MyAnimals) },
                        onRegisterClick = { navigator.navigate(Register) },
                    )
                }
                entry<Register> {
                    RegisterScreen(
                        onBack = { navigator.goBack() },
                        onRegistered = { navigator.replaceAll(MyAnimals) },
                    )
                }
                entry<MyAnimals> {
                    AnimalListScreen(
                        onAnimalClick = { id -> navigator.navigate(AnimalDetail(id)) },
                        onAddClick = { navigator.navigate(CreateAnimal) },
                    )
                }
                entry<CreateAnimal> {
                    AnimalFormRoute(
                        animalId = null,
                        onBack = { navigator.goBack() },
                        onSaved = { id -> navigator.replaceTop(AnimalDetail(id)) },
                    )
                }
                entry<AnimalDetail> { key ->
                    AnimalDetailScreen(
                        id = key.id,
                        onBack = { navigator.goBack() },
                        onEdit = { navigator.navigate(EditAnimal(key.id)) },
                        onGranjeroClick = { farmerId -> navigator.navigate(FarmerDetail(farmerId)) },
                    )
                }
                entry<EditAnimal> { key ->
                    AnimalFormRoute(
                        animalId = key.id,
                        onBack = { navigator.goBack() },
                        onSaved = { navigator.goBack() },
                    )
                }
                entry<Farmers> {
                    GranjeroListScreen(onGranjeroClick = { id -> navigator.navigate(FarmerDetail(id)) })
                }
                entry<FarmerDetail> { key ->
                    GranjeroDetailScreen(
                        id = key.id,
                        onBack = { navigator.goBack() },
                        onAnimalClick = { id -> navigator.navigate(AnimalDetail(id)) },
                        onEditProfile = { navigator.switchTab(TopLevelDestination.PROFILE) },
                    )
                }
                entry<Profile> {
                    ProfileRoute(onSessionClosed = { navigator.replaceAll(Login) })
                }
            },
        )
    }
}
